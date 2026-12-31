package com.aeswox.zqon.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.aeswox.zqon.MainActivity
import com.aeswox.zqon.R
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.PriorityMuscleGroup
import com.aeswox.zqon.data.UserPreferencesState
import com.aeswox.zqon.data.WeekStartDay
import com.aeswox.zqon.data.ZyqonAppStore
import com.aeswox.zqon.data.computeSweatHydrationBonusMl
import com.aeswox.zqon.data.dayKeyFor
import com.aeswox.zqon.data.formatCommaNumber
import com.aeswox.zqon.data.formatWaterVolume
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit

object ZyqonReminderScheduler {
    const val CHANNEL_ID = "zyqon_reminders"
    private const val WORK_DAILY_REMINDER = "zqon_daily_workout_reminder"
    private const val WORK_WEEKLY_SUMMARY = "zqon_weekly_summary"
    private const val WORK_MEAL_REMINDER = "zqon_meal_reminder"
    private const val WORK_HYDRATION_REMINDER = "zqon_hydration_reminder"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Reminders & Summaries",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Workout, meal logging, hydration reminders and weekly recaps"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun syncReminders(context: Context, preferences: UserPreferencesState) {
        val appContext = context.applicationContext
        ensureChannel(appContext)
        val wm = WorkManager.getInstance(appContext)

        if (preferences.workoutReminders) {
            scheduleNextDailyReminder(wm, preferences.reminderHour, preferences.reminderMinute)
        } else {
            wm.cancelUniqueWork(WORK_DAILY_REMINDER)
        }

        if (preferences.weeklySummaryNotifications) {
            scheduleNextWeeklySummary(wm, preferences.weekStartDay)
        } else {
            wm.cancelUniqueWork(WORK_WEEKLY_SUMMARY)
        }

        if (preferences.mealReminders) {
            scheduleNextMealReminder(wm)
        } else {
            wm.cancelUniqueWork(WORK_MEAL_REMINDER)
        }

        if (preferences.hydrationReminders) {
            scheduleNextHydrationReminder(wm, preferences.hydrationIntervalHours)
        } else {
            wm.cancelUniqueWork(WORK_HYDRATION_REMINDER)
        }
    }

    internal fun computeNextHydrationTrigger(
        now: ZonedDateTime,
        intervalHours: Int,
    ): ZonedDateTime {
        val hours = intervalHours.coerceIn(1, 6).toLong()
        val zone = now.zone
        val candidate = now.plusHours(hours)
        val rawNext = when {
            candidate.hour >= 21 -> candidate.toLocalDate().plusDays(1).atTime(LocalTime.of(9, 0)).atZone(zone)
            candidate.hour < 8 -> candidate.toLocalDate().atTime(LocalTime.of(9, 0)).atZone(zone)
            else -> candidate
        }
        return if (!rawNext.isAfter(now)) {
            now.toLocalDate().plusDays(1).atTime(LocalTime.of(9, 0)).atZone(zone)
        } else {
            rawNext
        }
    }

    internal fun scheduleNextDailyReminder(
        workManager: WorkManager,
        hour: Int,
        minute: Int,
    ) {
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        val targetTime = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        var nextTrigger = now.toLocalDate().atTime(targetTime).atZone(zone)
        if (!nextTrigger.isAfter(now.plusMinutes(1))) {
            nextTrigger = now.toLocalDate().plusDays(1).atTime(targetTime).atZone(zone)
        }
        val delayMs = Duration.between(now, nextTrigger).toMillis().coerceAtLeast(60_000L)
        val request = OneTimeWorkRequestBuilder<WorkoutReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniqueWork(
            WORK_DAILY_REMINDER,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    internal fun scheduleNextWeeklySummary(
        workManager: WorkManager,
        weekStartDay: WeekStartDay = WeekStartDay.Monday,
    ) {
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        val summaryDay = if (weekStartDay == WeekStartDay.Sunday) DayOfWeek.SATURDAY else DayOfWeek.SUNDAY
        var nextSummary = now.toLocalDate()
            .with(TemporalAdjusters.nextOrSame(summaryDay))
            .atTime(LocalTime.of(18, 0))
            .atZone(zone)
        if (!nextSummary.isAfter(now.plusMinutes(1))) {
            nextSummary = nextSummary.toLocalDate().plusWeeks(1).atTime(LocalTime.of(18, 0)).atZone(zone)
        }
        val delayMs = Duration.between(now, nextSummary).toMillis().coerceAtLeast(60_000L)
        val request = OneTimeWorkRequestBuilder<WeeklySummaryWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniqueWork(
            WORK_WEEKLY_SUMMARY,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    internal fun scheduleNextMealReminder(workManager: WorkManager) {
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        val slots = listOf(
            LocalTime.of(9, 0) to "Breakfast",
            LocalTime.of(13, 30) to "Lunch",
            LocalTime.of(20, 0) to "Dinner",
        )
        val today = now.toLocalDate()
        val upcoming = slots
            .map { (time, name) -> today.atTime(time).atZone(zone) to name }
            .firstOrNull { (dt, _) -> dt.isAfter(now.plusMinutes(1)) }
            ?: (today.plusDays(1).atTime(LocalTime.of(9, 0)).atZone(zone) to "Breakfast")
        val delayMs = Duration.between(now, upcoming.first).toMillis().coerceAtLeast(60_000L)
        val request = OneTimeWorkRequestBuilder<MealReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("mealSlot" to upcoming.second))
            .build()
        workManager.enqueueUniqueWork(
            WORK_MEAL_REMINDER,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    internal fun scheduleNextHydrationReminder(
        workManager: WorkManager,
        intervalHours: Int,
    ) {
        val now = ZonedDateTime.now(ZoneId.systemDefault())
        val nextTrigger = computeNextHydrationTrigger(now, intervalHours)
        val delayMs = Duration.between(now, nextTrigger).toMillis().coerceAtLeast(15 * 60_000L)
        val request = OneTimeWorkRequestBuilder<HydrationReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniqueWork(
            WORK_HYDRATION_REMINDER,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    @SuppressLint("MissingPermission")
    internal fun postNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_zqon)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}

internal object ReminderCopyBuilder {
    fun buildWorkoutReminderCopy(
        userName: String,
        splitTitle: String,
        isRest: Boolean,
        priorityHint: String?,
        weeklyDone: Int,
        weeklyGoal: Int,
    ): Pair<String, String> {
        val greeting = userName.trim().takeIf { it.isNotEmpty() }?.let { "$it, " }.orEmpty()
        if (isRest) {
            return "Recovery & Mobility" to "${greeting}take a few minutes for mobility, hydration, or a walk today."
        }
        val title = "Time for $splitTitle"
        val body = buildString {
            if (!priorityHint.isNullOrBlank()) {
                append(priorityHint)
            } else {
                append("${greeting}your scheduled session is ready whenever you are.")
            }
            if (weeklyGoal > 0) {
                append(" ($weeklyDone/$weeklyGoal this week)")
            }
        }
        return title to body
    }

    fun buildMealReminderCopy(
        slot: String,
        loggedCalories: Int,
        calorieGoal: Int,
        loggedProteinG: Int,
        proteinGoalG: Int,
    ): Pair<String, String> {
        val remainingProtein = (proteinGoalG - loggedProteinG).coerceAtLeast(0)
        val remainingCalories = (calorieGoal - loggedCalories).coerceAtLeast(0)
        val title = "Log $slot"
        val body = when {
            loggedCalories > 0 && remainingProtein >= 15 ->
                "${remainingProtein}g protein and ${formatCommaNumber(remainingCalories)} kcal left for today's target."
            loggedCalories > 0 && remainingCalories >= 150 ->
                "${formatCommaNumber(remainingCalories)} kcal left for today — log $slot to stay on track."
            slot == "Breakfast" ->
                "Start strong — log breakfast to track your ${formatCommaNumber(calorieGoal)} kcal and ${proteinGoalG}g protein target."
            slot == "Lunch" ->
                "Midday check-in — log lunch to stay on top of your nutrition goals."
            else ->
                "Wrap up today's intake — log dinner to complete your nutrition log."
        }
        return title to body
    }

    fun buildHydrationReminderCopy(
        todayMl: Int,
        effectiveGoalMl: Int,
        sweatBonusMl: Int,
        useMetric: Boolean,
    ): Pair<String, String> {
        val logged = formatWaterVolume(todayMl, useMetric)
        val target = formatWaterVolume(effectiveGoalMl, useMetric)
        val body = if (sweatBonusMl > 0) {
            "Logged $logged of $target (includes +${formatWaterVolume(sweatBonusMl, useMetric)} for today's workout)."
        } else {
            "You've logged $logged of $target today — grab a glass of water."
        }
        return "Hydration Check" to body
    }

    fun buildWeeklySummaryCopy(
        sessions: Int,
        weeklyGoal: Int,
        minutes: Int,
        sets: Int,
        priorityNote: String?,
    ): Pair<String, String> {
        val title = "Weekly Training Recap"
        val body = if (sessions == 0) {
            "No workouts logged this week yet — check Weekly Plan to schedule your sessions."
        } else {
            buildString {
                append("$sessions/$weeklyGoal workouts · $minutes min · $sets sets logged.")
                if (!priorityNote.isNullOrBlank()) {
                    append(" $priorityNote")
                }
            }
        }
        return title to body
    }
}

class WorkoutReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("zyqon_settings", Context.MODE_PRIVATE)
        val raw = prefs.getString(ZyqonAppStore.KEY_APP_STATE_JSON, null) ?: return Result.success()
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return Result.success()
        val pObj = root.optJSONObject("preferences") ?: return Result.success()
        if (!pObj.optBoolean("workoutReminders", true)) return Result.success()

        val hour = pObj.optInt("reminderHour", 18).coerceIn(0, 23)
        val minute = pObj.optInt("reminderMinute", 0).coerceIn(0, 59)

        val today = LocalDate.now()
        val todayIso = today.toString()
        val histArr = root.optJSONArray("history")
        var trainedToday = false
        if (histArr != null) {
            for (i in 0 until histArr.length()) {
                val item = histArr.optJSONObject(i) ?: continue
                if (item.optString("dateIso") == todayIso) {
                    trainedToday = true
                    break
                }
            }
        }

        if (!trainedToday) {
            val todayKey = dayKeyFor(today.dayOfWeek)
            var splitTitle = "Today's Session"
            var isRest = false
            val splitArr = root.optJSONArray("weeklySplit")
            if (splitArr != null) {
                for (i in 0 until splitArr.length()) {
                    val dayObj = splitArr.optJSONObject(i) ?: continue
                    if (dayObj.optString("key") == todayKey) {
                        splitTitle = dayObj.optString("title", splitTitle)
                        isRest = dayObj.optBoolean("isRecoveryOrRest", false)
                        break
                    }
                }
            }
            val userName = root.optString("userName", "")
            val weeklyGoal = pObj.optInt("weeklyGoal", 4).coerceAtLeast(1)
            val weekStartDay = WeekStartDay.entries.firstOrNull {
                it.name == pObj.optString("weekStartDay")
            }?.dayOfWeek ?: DayOfWeek.MONDAY
            val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(weekStartDay))
            var weeklyDone = 0
            if (histArr != null) {
                for (i in 0 until histArr.length()) {
                    val item = histArr.optJSONObject(i) ?: continue
                    val d = runCatching { LocalDate.parse(item.optString("dateIso")) }.getOrNull() ?: continue
                    val logWeekStart = d.with(TemporalAdjusters.previousOrSame(weekStartDay))
                    if (ChronoUnit.WEEKS.between(logWeekStart, currentWeekStart) == 0L) {
                        weeklyDone++
                    }
                }
            }
            val prioArr = pObj.optJSONArray("priorityMuscles")
            val prioIds = buildSet {
                if (prioArr != null) {
                    for (i in 0 until prioArr.length()) {
                        PriorityMuscleGroup.entries.firstOrNull { it.name == prioArr.optString(i) }?.let { add(it.targetId) }
                    }
                }
            }
            val savedDate = runCatching { LocalDate.parse(root.optString("currentDateIso")) }.getOrNull()
            val sameWeekAsSaved = savedDate != null &&
                ChronoUnit.WEEKS.between(
                    savedDate.with(TemporalAdjusters.previousOrSame(weekStartDay)),
                    currentWeekStart,
                ) == 0L
            var priorityHint: String? = null
            val targetsArr = root.optJSONArray("muscleTargets")
            if (prioIds.isNotEmpty() && targetsArr != null) {
                for (i in 0 until targetsArr.length()) {
                    val t = targetsArr.optJSONObject(i) ?: continue
                    if (t.optString("id") in prioIds) {
                        val done = if (sameWeekAsSaved) t.optInt("completedSets", 0) else 0
                        val goal = t.optInt("targetSets", 0)
                        if (goal > 0) {
                            priorityHint = "${t.optString("muscle")} focus: $done/$goal sets this week."
                            break
                        }
                    }
                }
            }
            val (title, body) = ReminderCopyBuilder.buildWorkoutReminderCopy(
                userName = userName,
                splitTitle = splitTitle,
                isRest = isRest,
                priorityHint = priorityHint,
                weeklyDone = weeklyDone,
                weeklyGoal = weeklyGoal,
            )
            ZyqonReminderScheduler.postNotification(
                context = applicationContext,
                notificationId = 2001,
                title = title,
                body = body,
            )
        }

        ZyqonReminderScheduler.scheduleNextDailyReminder(
            workManager = WorkManager.getInstance(applicationContext),
            hour = hour,
            minute = minute,
        )
        return Result.success()
    }
}

class WeeklySummaryWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("zyqon_settings", Context.MODE_PRIVATE)
        val raw = prefs.getString(ZyqonAppStore.KEY_APP_STATE_JSON, null) ?: return Result.success()
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return Result.success()
        val pObj = root.optJSONObject("preferences") ?: return Result.success()
        if (!pObj.optBoolean("weeklySummaryNotifications", true)) return Result.success()

        val today = LocalDate.now()
        val weekStartPref = WeekStartDay.entries.firstOrNull {
            it.name == pObj.optString("weekStartDay")
        } ?: WeekStartDay.Monday
        val weekStartDay = weekStartPref.dayOfWeek
        val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(weekStartDay))
        val savedDate = runCatching { LocalDate.parse(root.optString("currentDateIso")) }.getOrNull()
        val sameWeekAsSaved = savedDate != null &&
            savedDate.with(TemporalAdjusters.previousOrSame(weekStartDay)) == currentWeekStart
        val histArr = root.optJSONArray("history")
        var sessions = 0
        var minutes = 0
        var sets = 0
        if (histArr != null) {
            for (i in 0 until histArr.length()) {
                val item = histArr.optJSONObject(i) ?: continue
                val d = runCatching { LocalDate.parse(item.optString("dateIso")) }.getOrNull() ?: continue
                val logWeekStart = d.with(TemporalAdjusters.previousOrSame(weekStartDay))
                if (ChronoUnit.WEEKS.between(logWeekStart, currentWeekStart) == 0L) {
                    sessions++
                    minutes += item.optInt("durationMinutes", 0)
                    sets += item.optInt("setsCompleted", 0)
                }
            }
        }

        val weeklyGoal = pObj.optInt("weeklyGoal", 4).coerceAtLeast(1)
        val prioArr = pObj.optJSONArray("priorityMuscles")
        val prioIds = buildSet {
            if (prioArr != null) {
                for (i in 0 until prioArr.length()) {
                    PriorityMuscleGroup.entries.firstOrNull { it.name == prioArr.optString(i) }?.let { add(it.targetId) }
                }
            }
        }
        var priorityNote: String? = null
        val targetsArr = root.optJSONArray("muscleTargets")
        if (sameWeekAsSaved && prioIds.isNotEmpty() && targetsArr != null) {
            for (i in 0 until targetsArr.length()) {
                val t = targetsArr.optJSONObject(i) ?: continue
                if (t.optString("id") in prioIds) {
                    val done = t.optInt("completedSets", 0)
                    val goal = t.optInt("targetSets", 0)
                    if (goal > 0) {
                        priorityNote = "${t.optString("muscle")}: $done/$goal sets."
                        break
                    }
                }
            }
        }
        val (title, body) = ReminderCopyBuilder.buildWeeklySummaryCopy(
            sessions = sessions,
            weeklyGoal = weeklyGoal,
            minutes = minutes,
            sets = sets,
            priorityNote = priorityNote,
        )
        ZyqonReminderScheduler.postNotification(
            context = applicationContext,
            notificationId = 2002,
            title = title,
            body = body,
        )

        ZyqonReminderScheduler.scheduleNextWeeklySummary(
            workManager = WorkManager.getInstance(applicationContext),
            weekStartDay = weekStartPref,
        )
        return Result.success()
    }
}

class HydrationReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("zyqon_settings", Context.MODE_PRIVATE)
        val raw = prefs.getString(ZyqonAppStore.KEY_APP_STATE_JSON, null) ?: return Result.success()
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return Result.success()
        val pObj = root.optJSONObject("preferences") ?: return Result.success()
        if (!pObj.optBoolean("hydrationReminders", true)) return Result.success()

        val intervalHours = pObj.optInt("hydrationIntervalHours", 3).coerceIn(1, 6)
        val useMetric = pObj.optBoolean("useMetricUnits", true)
        val nowHour = LocalDateTime.now().hour
        val todayIso = LocalDate.now().toString()
        val goalMl = root.optInt("hydrationGoalMl", 2500).coerceAtLeast(750)
        val bodyWeightKg = root.optDouble("bodyWeightKg", 70.0)
        val todayLogs = buildList {
            val histArr = root.optJSONArray("history")
            if (histArr != null) {
                for (i in 0 until histArr.length()) {
                    val h = histArr.optJSONObject(i) ?: continue
                    if (h.optString("dateIso") != todayIso) continue
                    val cat = WorkoutCategory.entries.firstOrNull { it.name == h.optString("category") }
                        ?: WorkoutCategory.Strength
                    add(
                        CompletedWorkoutLog(
                            id = h.optString("id", "log_$i"),
                            dateIso = todayIso,
                            dayBadge = "",
                            title = h.optString("title", ""),
                            durationMinutes = h.optInt("durationMinutes", 0),
                            setsCompleted = h.optInt("setsCompleted", 0),
                            calories = h.optInt("calories", 0),
                            muscles = emptyList(),
                            category = cat,
                        ),
                    )
                }
            }
        }
        val sweatBonusMl = computeSweatHydrationBonusMl(todayLogs, bodyWeightKg, todayIso)
        val effectiveGoalMl = (goalMl + sweatBonusMl).coerceIn(750, 6500)

        var todayMl = 0
        val wArr = root.optJSONArray("waterEntries")
        if (wArr != null) {
            for (i in 0 until wArr.length()) {
                val o = wArr.optJSONObject(i) ?: continue
                if (o.optString("dateIso") == todayIso) {
                    todayMl += o.optInt("amountMl", 0)
                }
            }
        }

        if (nowHour in 8..20 && todayMl < effectiveGoalMl) {
            val (title, body) = ReminderCopyBuilder.buildHydrationReminderCopy(
                todayMl = todayMl,
                effectiveGoalMl = effectiveGoalMl,
                sweatBonusMl = sweatBonusMl,
                useMetric = useMetric,
            )
            ZyqonReminderScheduler.postNotification(
                context = applicationContext,
                notificationId = 2003,
                title = title,
                body = body,
            )
        }

        ZyqonReminderScheduler.scheduleNextHydrationReminder(
            workManager = WorkManager.getInstance(applicationContext),
            intervalHours = intervalHours,
        )
        return Result.success()
    }
}

class MealReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("zyqon_settings", Context.MODE_PRIVATE)
        val raw = prefs.getString(ZyqonAppStore.KEY_APP_STATE_JSON, null) ?: return Result.success()
        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return Result.success()
        val pObj = root.optJSONObject("preferences") ?: return Result.success()
        if (!pObj.optBoolean("mealReminders", true)) return Result.success()

        val hour = LocalDateTime.now().hour
        val slot = inputData.getString("mealSlot")?.takeIf { it.isNotBlank() } ?: when {
            hour < 12 -> "Breakfast"
            hour <= 16 -> "Lunch"
            else -> "Dinner"
        }
        val todayIso = LocalDate.now().toString()
        var loggedThisMeal = false
        var loggedCalories = 0
        var loggedProteinG = 0
        val foodGoalsObj = root.optJSONObject("foodGoals")
        val baseCalorieGoal = foodGoalsObj?.optInt("calorieGoal", 2200) ?: 2200
        val proteinGoalG = foodGoalsObj?.optInt("proteinGoalG", 140) ?: 140
        val calorieGoal = if (pObj.optBoolean("trainingDayFueling", false)) {
            val splitArr = root.optJSONArray("weeklySplit")
            val todayKey = dayKeyFor(LocalDate.now().dayOfWeek)
            var activeDays = 0
            var todayIsRest = false
            if (splitArr != null) {
                for (i in 0 until splitArr.length()) {
                    val d = splitArr.optJSONObject(i) ?: continue
                    val isRest = d.optBoolean("isRecoveryOrRest", false)
                    if (!isRest) activeDays++
                    if (d.optString("key") == todayKey) todayIsRest = isRest
                }
            }
            var trainedToday = false
            val histArr = root.optJSONArray("history")
            if (histArr != null) {
                for (i in 0 until histArr.length()) {
                    if (histArr.optJSONObject(i)?.optString("dateIso") == todayIso) {
                        trainedToday = true
                        break
                    }
                }
            }
            if (activeDays in 1..6) {
                val isTrainingDay = !todayIsRest || trainedToday
                val restDays = (7 - activeDays).coerceAtLeast(1)
                val floor = if (pObj.optString("athleteGender") == "Female") 1400 else 1600
                val shift = if (isTrainingDay) {
                    150
                } else {
                    -(((150.0 * activeDays / restDays).toInt() / 25) * 25).coerceIn(50, 250)
                }
                (baseCalorieGoal + shift).coerceIn(floor, 6000)
            } else {
                baseCalorieGoal
            }
        } else {
            baseCalorieGoal
        }
        val foodArr = root.optJSONArray("foodEntries")
        if (foodArr != null) {
            for (i in 0 until foodArr.length()) {
                val entry = foodArr.optJSONObject(i) ?: continue
                if (entry.optString("dateIso") == todayIso) {
                    loggedCalories += entry.optInt("calories", 0)
                    loggedProteinG += entry.optInt("proteinG", 0)
                    if (entry.optString("mealType").equals(slot, ignoreCase = true)) {
                        loggedThisMeal = true
                    }
                }
            }
        }

        if (!loggedThisMeal) {
            val (title, body) = ReminderCopyBuilder.buildMealReminderCopy(
                slot = slot,
                loggedCalories = loggedCalories,
                calorieGoal = calorieGoal,
                loggedProteinG = loggedProteinG,
                proteinGoalG = proteinGoalG,
            )
            ZyqonReminderScheduler.postNotification(
                context = applicationContext,
                notificationId = 2004,
                title = title,
                body = body,
            )
        }

        ZyqonReminderScheduler.scheduleNextMealReminder(
            workManager = WorkManager.getInstance(applicationContext),
        )
        return Result.success()
    }
}
