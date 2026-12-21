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
import com.aeswox.zqon.MainActivity
import com.aeswox.zqon.R
import com.aeswox.zqon.data.UserPreferencesState
import com.aeswox.zqon.data.WeekStartDay
import com.aeswox.zqon.data.ZyqonAppStore
import com.aeswox.zqon.data.dayKeyFor
import com.aeswox.zqon.data.formatWaterVolume
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit

object ZyqonReminderScheduler {
    const val CHANNEL_ID = "zyqon_reminders"
    private const val WORK_DAILY_REMINDER = "zqon_daily_workout_reminder"
    private const val WORK_WEEKLY_SUMMARY = "zqon_weekly_summary"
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
                "Workout Reminders & Summaries",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Daily split training reminders and weekly recap summaries"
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
            scheduleNextWeeklySummary(wm)
        } else {
            wm.cancelUniqueWork(WORK_WEEKLY_SUMMARY)
        }

        if (preferences.hydrationReminders) {
            scheduleNextHydrationReminder(wm, preferences.hydrationIntervalHours)
        } else {
            wm.cancelUniqueWork(WORK_HYDRATION_REMINDER)
        }
    }

    internal fun scheduleNextDailyReminder(
        workManager: WorkManager,
        hour: Int,
        minute: Int,
    ) {
        val now = LocalDateTime.now()
        val targetTime = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        var nextTrigger = now.toLocalDate().atTime(targetTime)
        if (!nextTrigger.isAfter(now.plusMinutes(1))) {
            nextTrigger = nextTrigger.plusDays(1)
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

    internal fun scheduleNextWeeklySummary(workManager: WorkManager) {
        val now = LocalDateTime.now()
        var nextSunday = now.toLocalDate()
            .with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
            .atTime(LocalTime.of(18, 0))
        if (!nextSunday.isAfter(now.plusMinutes(1))) {
            nextSunday = nextSunday.plusWeeks(1)
        }
        val delayMs = Duration.between(now, nextSunday).toMillis().coerceAtLeast(60_000L)
        val request = OneTimeWorkRequestBuilder<WeeklySummaryWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniqueWork(
            WORK_WEEKLY_SUMMARY,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    internal fun scheduleNextHydrationReminder(
        workManager: WorkManager,
        intervalHours: Int,
    ) {
        val hours = intervalHours.coerceIn(1, 6).toLong()
        val now = LocalDateTime.now()
        val candidate = now.plusHours(hours)
        val nextTrigger = when {
            candidate.hour >= 21 -> now.toLocalDate().plusDays(1).atTime(LocalTime.of(9, 0))
            candidate.hour < 8 -> now.toLocalDate().atTime(LocalTime.of(9, 0))
            else -> candidate
        }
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
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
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
            val title = if (isRest) "Recovery & Mobility" else "Time for $splitTitle"
            val body = if (isRest) {
                "Take a few minutes for mobility, hydration, or a walk today."
            } else {
                "Your scheduled session is ready whenever you are."
            }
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
        val weekStartDay = WeekStartDay.entries.firstOrNull {
            it.name == pObj.optString("weekStartDay")
        }?.dayOfWeek ?: DayOfWeek.MONDAY
        val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(weekStartDay))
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

        val body = if (sessions == 0) {
            "No workouts logged this week yet — check Weekly Plan to schedule your sessions."
        } else {
            "$sessions workout${if (sessions == 1) "" else "s"} · $minutes min · $sets sets logged this week."
        }
        ZyqonReminderScheduler.postNotification(
            context = applicationContext,
            notificationId = 2002,
            title = "Weekly Training Recap",
            body = body,
        )

        ZyqonReminderScheduler.scheduleNextWeeklySummary(
            workManager = WorkManager.getInstance(applicationContext),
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
        if (!pObj.optBoolean("hydrationReminders", false)) return Result.success()

        val intervalHours = pObj.optInt("hydrationIntervalHours", 2).coerceIn(1, 6)
        val useMetric = pObj.optBoolean("useMetricUnits", true)
        val nowHour = LocalDateTime.now().hour
        val todayIso = LocalDate.now().toString()
        val goalMl = root.optInt("hydrationGoalMl", 2500).coerceAtLeast(750)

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

        if (nowHour in 8..21 && todayMl < goalMl) {
            val logged = formatWaterVolume(todayMl, useMetric)
            val target = formatWaterVolume(goalMl, useMetric)
            ZyqonReminderScheduler.postNotification(
                context = applicationContext,
                notificationId = 2003,
                title = "Hydration Check",
                body = "You've logged $logged of $target today — grab a glass of water.",
            )
        }

        ZyqonReminderScheduler.scheduleNextHydrationReminder(
            workManager = WorkManager.getInstance(applicationContext),
            intervalHours = intervalHours,
        )
        return Result.success()
    }
}
