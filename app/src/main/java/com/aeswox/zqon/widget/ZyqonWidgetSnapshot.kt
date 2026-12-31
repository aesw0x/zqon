package com.aeswox.zqon.widget

import androidx.compose.runtime.Immutable
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.computeDailyFuelingTargets
import com.aeswox.zqon.data.computeWorkoutConsistency
import com.aeswox.zqon.data.dayKeyFor
import com.aeswox.zqon.data.effectiveHydrationGoalMl
import com.aeswox.zqon.data.formatCommaNumber
import com.aeswox.zqon.data.formatWaterGoal
import com.aeswox.zqon.data.formatWaterVolume
import org.json.JSONObject
import java.time.LocalDate

const val KEY_WIDGET_SNAPSHOT_JSON = "zyqon_widget_snapshot_v1"

@Immutable
data class ZyqonWidgetSnapshot(
    val dateIso: String,
    val todayWorkoutTitle: String,
    val todayWorkoutSubtitle: String,
    val todayWorkoutDayKey: String?,
    val isRestDay: Boolean,
    val thisWeekWorkouts: Int,
    val weeklyGoal: Int,
    val weeklyStreak: Int,
    val caloriesLogged: Int,
    val calorieGoal: Int,
    val waterMl: Int,
    val waterGoalMl: Int,
    val stepsToday: Int,
    val stepsGoal: Int,
    val useMetricUnits: Boolean,
)

@Immutable
data class ZyqonWidgetDisplay(
    val workoutTitle: String,
    val workoutSubtitle: String,
    val streakBadge: String,
    val primaryCtaLabel: String,
    val caloriesValue: String,
    val caloriesCaption: String,
    val waterValue: String,
    val waterCaption: String,
    val stepsValue: String,
    val stepsCaption: String,
    val quickWaterAmountMl: Int,
    val quickWaterLabel: String,
)

fun defaultWidgetSnapshot(nowDateIso: String = LocalDate.now().toString()): ZyqonWidgetSnapshot =
    ZyqonWidgetSnapshot(
        dateIso = nowDateIso,
        todayWorkoutTitle = "Today's Workout",
        todayWorkoutSubtitle = "Open zqon to plan",
        todayWorkoutDayKey = null,
        isRestDay = true,
        thisWeekWorkouts = 0,
        weeklyGoal = 4,
        weeklyStreak = 0,
        caloriesLogged = 0,
        calorieGoal = 2200,
        waterMl = 0,
        waterGoalMl = 2500,
        stepsToday = 0,
        stepsGoal = 8000,
        useMetricUnits = true,
    )

fun buildWidgetSnapshot(
    state: ZyqonAppState,
    today: LocalDate = state.currentDate,
): ZyqonWidgetSnapshot {
    val todayIso = today.toString()
    val todayKey = dayKeyFor(today.dayOfWeek)
    val todayDay = state.weeklySplit.firstOrNull { it.key == todayKey }
    val isRest = todayDay == null || todayDay.isRecoveryOrRest || todayDay.exercises.isEmpty()
    val consistency = computeWorkoutConsistency(
        history = state.history,
        weeklyGoal = state.preferences.weeklyGoal,
        weekStartDay = state.preferences.weekStartDay.dayOfWeek,
        today = today,
    )
    val dailyFueling = computeDailyFuelingTargets(state)
    val waterGoal = effectiveHydrationGoalMl(state)
    val waterMl = state.hydration.entries
        .filter { it.dateIso == todayIso }
        .sumOf { it.amountMl }
    val stepsToday = state.steps.entries
        .firstOrNull { it.dateIso == todayIso }
        ?.totalSteps ?: 0

    return ZyqonWidgetSnapshot(
        dateIso = todayIso,
        todayWorkoutTitle = if (isRest) {
            todayDay?.title?.ifBlank { "Rest Day" } ?: "Rest Day"
        } else {
            todayDay.title
        },
        todayWorkoutSubtitle = if (isRest) {
            "Recovery day"
        } else {
            "${todayDay.durationMinutes}m · ${todayDay.exercises.size} exercise${if (todayDay.exercises.size == 1) "" else "s"}"
        },
        todayWorkoutDayKey = if (isRest) null else todayDay.key,
        isRestDay = isRest,
        thisWeekWorkouts = consistency.thisWeekCount,
        weeklyGoal = state.preferences.weeklyGoal.coerceIn(1, 7),
        weeklyStreak = consistency.forgivingWeeklyStreak,
        caloriesLogged = state.food.caloriesOnDate(todayIso),
        calorieGoal = dailyFueling.calorieGoal.coerceAtLeast(1),
        waterMl = waterMl.coerceAtLeast(0),
        waterGoalMl = waterGoal.coerceAtLeast(250),
        stepsToday = stepsToday.coerceAtLeast(0),
        stepsGoal = state.steps.dailyGoal.coerceAtLeast(1000),
        useMetricUnits = state.preferences.useMetricUnits,
    )
}

fun formatWidgetDisplay(
    snapshot: ZyqonWidgetSnapshot,
    nowDateIso: String = LocalDate.now().toString(),
): ZyqonWidgetDisplay {
    val isCurrentDay = snapshot.dateIso == nowDateIso
    val calories = if (isCurrentDay) snapshot.caloriesLogged else 0
    val water = if (isCurrentDay) snapshot.waterMl else 0
    val steps = if (isCurrentDay) snapshot.stepsToday else 0
    val streakBadge = if (snapshot.weeklyStreak > 0) {
        "${snapshot.weeklyStreak}w streak"
    } else {
        "${snapshot.thisWeekWorkouts}/${snapshot.weeklyGoal.coerceAtLeast(1)} wk"
    }
    val ctaLabel = if (!snapshot.isRestDay && snapshot.todayWorkoutDayKey != null) {
        "Start"
    } else {
        "Workouts"
    }
    val quickWaterAmountMl = if (snapshot.useMetricUnits) 250 else 237
    val quickWaterLabel = if (snapshot.useMetricUnits) "+250 ml" else "+8 oz"

    return ZyqonWidgetDisplay(
        workoutTitle = snapshot.todayWorkoutTitle.ifBlank { "Today's Workout" },
        workoutSubtitle = snapshot.todayWorkoutSubtitle,
        streakBadge = streakBadge,
        primaryCtaLabel = ctaLabel,
        caloriesValue = formatCommaNumber(calories),
        caloriesCaption = "/ ${formatCommaNumber(snapshot.calorieGoal)} kcal",
        waterValue = formatWaterVolume(water, snapshot.useMetricUnits),
        waterCaption = "/ ${formatWaterGoal(snapshot.waterGoalMl, snapshot.useMetricUnits)}",
        stepsValue = formatCommaNumber(steps),
        stepsCaption = "/ ${formatCommaNumber(snapshot.stepsGoal)}",
        quickWaterAmountMl = quickWaterAmountMl,
        quickWaterLabel = quickWaterLabel,
    )
}

fun encodeWidgetSnapshot(snapshot: ZyqonWidgetSnapshot): JSONObject = JSONObject().apply {
    put("dateIso", snapshot.dateIso)
    put("todayWorkoutTitle", snapshot.todayWorkoutTitle)
    put("todayWorkoutSubtitle", snapshot.todayWorkoutSubtitle)
    snapshot.todayWorkoutDayKey?.let { put("todayWorkoutDayKey", it) }
    put("isRestDay", snapshot.isRestDay)
    put("thisWeekWorkouts", snapshot.thisWeekWorkouts)
    put("weeklyGoal", snapshot.weeklyGoal)
    put("weeklyStreak", snapshot.weeklyStreak)
    put("caloriesLogged", snapshot.caloriesLogged)
    put("calorieGoal", snapshot.calorieGoal)
    put("waterMl", snapshot.waterMl)
    put("waterGoalMl", snapshot.waterGoalMl)
    put("stepsToday", snapshot.stepsToday)
    put("stepsGoal", snapshot.stepsGoal)
    put("useMetricUnits", snapshot.useMetricUnits)
}

fun decodeWidgetSnapshot(raw: String?): ZyqonWidgetSnapshot? {
    if (raw.isNullOrBlank()) return null
    return runCatching {
        val o = JSONObject(raw)
        ZyqonWidgetSnapshot(
            dateIso = o.optString("dateIso", LocalDate.now().toString()),
            todayWorkoutTitle = o.optString("todayWorkoutTitle", "Today's Workout"),
            todayWorkoutSubtitle = o.optString("todayWorkoutSubtitle", "Open zqon to plan"),
            todayWorkoutDayKey = o.optString("todayWorkoutDayKey", "").takeIf { it.isNotBlank() },
            isRestDay = o.optBoolean("isRestDay", true),
            thisWeekWorkouts = o.optInt("thisWeekWorkouts", 0).coerceAtLeast(0),
            weeklyGoal = o.optInt("weeklyGoal", 4).coerceIn(1, 7),
            weeklyStreak = o.optInt("weeklyStreak", 0).coerceAtLeast(0),
            caloriesLogged = o.optInt("caloriesLogged", 0).coerceAtLeast(0),
            calorieGoal = o.optInt("calorieGoal", 2200).coerceAtLeast(1),
            waterMl = o.optInt("waterMl", 0).coerceAtLeast(0),
            waterGoalMl = o.optInt("waterGoalMl", 2500).coerceAtLeast(250),
            stepsToday = o.optInt("stepsToday", 0).coerceAtLeast(0),
            stepsGoal = o.optInt("stepsGoal", 8000).coerceAtLeast(1000),
            useMetricUnits = o.optBoolean("useMetricUnits", true),
        )
    }.getOrNull()
}

/**
 * Resolves today's split day metadata and resets stale daily counters when crossing midnight
 * without needing a full ZyqonAppStore instance in memory.
 */
fun refreshSnapshotForTodayFromRawJson(
    rawStateJson: String?,
    existing: ZyqonWidgetSnapshot?,
    nowDateIso: String = LocalDate.now().toString(),
): ZyqonWidgetSnapshot {
    val base = existing ?: defaultWidgetSnapshot(nowDateIso)
    if (base.dateIso == nowDateIso && existing != null) return base
    val today = runCatching { LocalDate.parse(nowDateIso) }.getOrElse { LocalDate.now() }
    val todayKey = dayKeyFor(today.dayOfWeek)
    val parsed = rawStateJson?.let { runCatching { JSONObject(it) }.getOrNull() }
    if (parsed == null) {
        return base.copy(
            dateIso = nowDateIso,
            caloriesLogged = 0,
            waterMl = 0,
            stepsToday = 0,
        )
    }
    var title = "Rest Day"
    var subtitle = "Recovery day"
    var isRest = true
    var dayKeyOut: String? = null
    val splitArr = parsed.optJSONArray("weeklySplit")
    if (splitArr != null) {
        for (i in 0 until splitArr.length()) {
            val d = splitArr.optJSONObject(i) ?: continue
            if (d.optString("key") == todayKey) {
                val exLen = d.optJSONArray("exercises")?.length() ?: 0
                val restFlag = d.optBoolean("isRecoveryOrRest", false) || exLen == 0
                isRest = restFlag
                title = if (restFlag) {
                    d.optString("title", "Rest Day").ifBlank { "Rest Day" }
                } else {
                    d.optString("title", "Workout").ifBlank { "Workout" }
                }
                val dur = d.optInt("durationMinutes", 30)
                subtitle = if (restFlag) {
                    "Recovery day"
                } else {
                    "${dur}m · $exLen exercise${if (exLen == 1) "" else "s"}"
                }
                dayKeyOut = if (restFlag) null else todayKey
                break
            }
        }
    }

    var caloriesToday = 0
    val foodArr = parsed.optJSONArray("foodEntries")
    if (foodArr != null) {
        for (i in 0 until foodArr.length()) {
            val f = foodArr.optJSONObject(i) ?: continue
            if (f.optString("dateIso") == nowDateIso) {
                caloriesToday += f.optInt("calories", 0).coerceAtLeast(0)
            }
        }
    }

    var waterToday = 0
    val waterArr = parsed.optJSONArray("waterEntries")
    if (waterArr != null) {
        for (i in 0 until waterArr.length()) {
            val w = waterArr.optJSONObject(i) ?: continue
            if (w.optString("dateIso") == nowDateIso) {
                waterToday += w.optInt("amountMl", 0).coerceAtLeast(0)
            }
        }
    }

    var stepsToday = 0
    val stepsArr = parsed.optJSONObject("steps")?.optJSONArray("entries")
    if (stepsArr != null) {
        for (i in 0 until stepsArr.length()) {
            val s = stepsArr.optJSONObject(i) ?: continue
            if (s.optString("dateIso") == nowDateIso) {
                val localSteps = s.optInt("sensorSteps", 0).coerceAtLeast(0) +
                    s.optInt("manualSteps", 0).coerceAtLeast(0)
                val hcSteps = if (s.has("healthConnectSteps") && !s.isNull("healthConnectSteps")) {
                    s.optInt("healthConnectSteps", 0).coerceAtLeast(0)
                } else {
                    0
                }
                stepsToday = maxOf(localSteps, hcSteps)
                break
            }
        }
    }

    val pObj = parsed.optJSONObject("preferences")
    val weeklyGoal = pObj?.optInt("weeklyGoal", base.weeklyGoal)?.coerceIn(1, 7) ?: base.weeklyGoal
    val weekStartDay = com.aeswox.zqon.data.WeekStartDay.entries.firstOrNull {
        it.name == pObj?.optString("weekStartDay")
    }?.dayOfWeek ?: java.time.DayOfWeek.MONDAY
    val trainingDayFueling = pObj?.optBoolean("trainingDayFueling", false) ?: false

    val parsedHistory = buildList {
        val histArr = parsed.optJSONArray("history")
        if (histArr != null) {
            for (i in 0 until histArr.length()) {
                val h = histArr.optJSONObject(i) ?: continue
                val dIso = h.optString("dateIso").takeIf { it.isNotBlank() } ?: continue
                add(
                    com.aeswox.zqon.data.CompletedWorkoutLog(
                        id = h.optString("id", "h_$i"),
                        dateIso = dIso,
                        dayBadge = "",
                        title = h.optString("title", ""),
                        durationMinutes = h.optInt("durationMinutes", 0),
                        setsCompleted = h.optInt("setsCompleted", 0),
                        calories = h.optInt("calories", 0),
                        muscles = emptyList(),
                    ),
                )
            }
        }
    }
    val consistency = computeWorkoutConsistency(
        history = parsedHistory,
        weeklyGoal = weeklyGoal,
        weekStartDay = weekStartDay,
        today = today,
    )

    val foodGoals = parsed.optJSONObject("foodGoals")
    val baseCalGoal = foodGoals?.optInt("calorieGoal", base.calorieGoal)?.coerceAtLeast(800) ?: base.calorieGoal
    val calGoal = if (trainingDayFueling) {
        val trainedToday = parsedHistory.any { it.dateIso == nowDateIso }
        val isTrainingDay = !isRest || trainedToday
        (baseCalGoal + if (isTrainingDay) 150 else -150).coerceIn(1000, 6000)
    } else {
        baseCalGoal
    }
    val waterGoal = parsed.optInt("hydrationGoalMl", base.waterGoalMl).coerceAtLeast(250)
    val stepsGoal = parsed.optJSONObject("steps")?.optInt("dailyGoal", base.stepsGoal)?.coerceAtLeast(1000) ?: base.stepsGoal
    val useMetric = pObj?.optBoolean("useMetricUnits", base.useMetricUnits) ?: base.useMetricUnits

    return base.copy(
        dateIso = nowDateIso,
        todayWorkoutTitle = title,
        todayWorkoutSubtitle = subtitle,
        todayWorkoutDayKey = dayKeyOut,
        isRestDay = isRest,
        thisWeekWorkouts = consistency.thisWeekCount,
        weeklyGoal = weeklyGoal,
        weeklyStreak = consistency.forgivingWeeklyStreak,
        caloriesLogged = caloriesToday,
        calorieGoal = calGoal,
        waterMl = waterToday,
        waterGoalMl = waterGoal,
        stepsToday = stepsToday,
        stepsGoal = stepsGoal,
        useMetricUnits = useMetric,
    )
}
