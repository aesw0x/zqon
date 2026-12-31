package com.aeswox.zqon.health

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HydrationRecord
import androidx.health.connect.client.records.MealType as HcMealType
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.RestingHeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.records.Vo2MaxRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Mass
import androidx.health.connect.client.units.Volume
import com.aeswox.zqon.data.CardioFitnessSnapshot
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.LoggedFoodEntry
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.SleepLogEntry
import com.aeswox.zqon.data.WeightLogEntry
import com.aeswox.zqon.data.formatClock12h
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.roundToInt

enum class HealthConnectAvailability {
    Available,
    UpdateRequired,
    Unavailable,
}

data class HealthConnectSyncResult(
    val stepsByDate: Map<String, Int>,
    val sleepLogs: List<SleepLogEntry>,
    val weights: List<WeightLogEntry>,
    val cardioFitness: CardioFitnessSnapshot = CardioFitnessSnapshot(),
)

class ZyqonHealthConnectManager(private val context: Context) {

    private val appContext = context.applicationContext

    val readPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(WeightRecord::class),
        HealthPermission.getReadPermission(Vo2MaxRecord::class),
        HealthPermission.getReadPermission(RestingHeartRateRecord::class),
    )

    val writePermissions: Set<String> = setOf(
        HealthPermission.getWritePermission(ExerciseSessionRecord::class),
        HealthPermission.getWritePermission(TotalCaloriesBurnedRecord::class),
        HealthPermission.getWritePermission(NutritionRecord::class),
        HealthPermission.getWritePermission(HydrationRecord::class),
        HealthPermission.getWritePermission(WeightRecord::class),
    )

    val allPermissions: Set<String> = readPermissions + writePermissions

    fun checkAvailability(): HealthConnectAvailability {
        return when (HealthConnectClient.getSdkStatus(appContext)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.Available
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.UpdateRequired
            else -> HealthConnectAvailability.Unavailable
        }
    }

    private fun clientOrNull(): HealthConnectClient? {
        if (checkAvailability() != HealthConnectAvailability.Available) return null
        return runCatching { HealthConnectClient.getOrCreate(appContext) }.getOrNull()
    }

    suspend fun getGrantedPermissions(): Set<String> {
        val client = clientOrNull() ?: return emptySet()
        return runCatching {
            client.permissionController.getGrantedPermissions()
        }.getOrDefault(emptySet())
    }

    fun openHealthConnectSettings(activityContext: Context) {
        val intent = if (checkAvailability() == HealthConnectAvailability.UpdateRequired) {
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://details?id=com.google.android.apps.healthdata"),
            ).apply {
                setPackage("com.android.vending")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)
        }
        runCatching { activityContext.startActivity(intent) }
    }

    suspend fun readRecentData(daysBack: Int = 7): Result<HealthConnectSyncResult> = runCatching {
        val client = clientOrNull() ?: return@runCatching HealthConnectSyncResult(
            stepsByDate = emptyMap(),
            sleepLogs = emptyList(),
            weights = emptyList(),
        )
        val granted = getGrantedPermissions()
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        val today = now.toLocalDate()

        val stepsByDate = mutableMapOf<String, Int>()
        val stepsPerm = HealthPermission.getReadPermission(StepsRecord::class)
        if (stepsPerm in granted) {
            for (offset in 0 until daysBack.coerceIn(1, 14)) {
                val day = today.minusDays(offset.toLong())
                val startInstant = day.atStartOfDay(zone).toInstant()
                val endInstant = if (offset == 0) {
                    now.toInstant()
                } else {
                    day.plusDays(1).atStartOfDay(zone).toInstant()
                }
                if (!endInstant.isAfter(startInstant)) continue
                val agg = runCatching {
                    client.aggregate(
                        AggregateRequest(
                            metrics = setOf(StepsRecord.COUNT_TOTAL),
                            timeRangeFilter = TimeRangeFilter.between(startInstant, endInstant),
                        ),
                    )
                }.getOrNull()
                val count = agg?.get(StepsRecord.COUNT_TOTAL)?.toInt() ?: 0
                if (count > 0) {
                    stepsByDate[day.toString()] = count
                }
            }
        }

        val sleepByDate = mutableMapOf<String, SleepLogEntry>()
        val sleepPerm = HealthPermission.getReadPermission(SleepSessionRecord::class)
        if (sleepPerm in granted) {
            val sleepStart = today.minusDays(daysBack.toLong()).atStartOfDay(zone).toInstant()
            val sleepResp = runCatching {
                client.readRecords(
                    ReadRecordsRequest(
                        recordType = SleepSessionRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(sleepStart, now.toInstant()),
                    ),
                )
            }.getOrNull()
            sleepResp?.records?.forEach { session ->
                val durationMin = Duration.between(session.startTime, session.endTime).toMinutes().toInt()
                if (durationMin < 30) return@forEach
                val startZoned = session.startTime.atZone(session.startZoneOffset ?: zone)
                val endZoned = session.endTime.atZone(session.endZoneOffset ?: zone)
                val dateIso = endZoned.toLocalDate().toString()
                val bedtime = formatClock12h(startZoned.hour, startZoned.minute)
                val wakeTime = formatClock12h(endZoned.hour, endZoned.minute)

                var deepSec = 0L
                var remSec = 0L
                var lightSec = 0L
                var awakeSec = 0L
                session.stages.forEach { st ->
                    val sec = Duration.between(st.startTime, st.endTime).seconds.coerceAtLeast(0L)
                    when (st.stage) {
                        SleepSessionRecord.STAGE_TYPE_DEEP -> deepSec += sec
                        SleepSessionRecord.STAGE_TYPE_REM -> remSec += sec
                        SleepSessionRecord.STAGE_TYPE_LIGHT,
                        SleepSessionRecord.STAGE_TYPE_SLEEPING,
                        -> lightSec += sec
                        SleepSessionRecord.STAGE_TYPE_AWAKE,
                        SleepSessionRecord.STAGE_TYPE_AWAKE_IN_BED,
                        SleepSessionRecord.STAGE_TYPE_OUT_OF_BED,
                        -> awakeSec += sec
                    }
                }
                val totalStageSec = (deepSec + remSec + lightSec + awakeSec).toDouble()
                val (deepPct, remPct, lightPct, awakePct) = if (totalStageSec > 0.0) {
                    listOf(
                        ((deepSec / totalStageSec) * 100).roundToInt(),
                        ((remSec / totalStageSec) * 100).roundToInt(),
                        ((lightSec / totalStageSec) * 100).roundToInt(),
                        ((awakeSec / totalStageSec) * 100).roundToInt(),
                    )
                } else {
                    listOf(0, 0, 0, 0)
                }
                val score = ((durationMin / 480f) * 100f).roundToInt().coerceIn(50, 100)
                val candidate = SleepLogEntry(
                    dateIso = dateIso,
                    durationMinutes = durationMin,
                    score = score,
                    bedtime = bedtime,
                    wakeTime = wakeTime,
                    deepPct = deepPct,
                    remPct = remPct,
                    lightPct = lightPct,
                    awakePct = awakePct,
                )
                val prev = sleepByDate[dateIso]
                if (prev == null || candidate.durationMinutes > prev.durationMinutes) {
                    sleepByDate[dateIso] = candidate
                }
            }
        }

        val weightByDate = mutableMapOf<String, Pair<ZonedDateTime, WeightLogEntry>>()
        val weightPerm = HealthPermission.getReadPermission(WeightRecord::class)
        if (weightPerm in granted) {
            val weightStart = today.minusDays(30).atStartOfDay(zone).toInstant()
            val weightResp = runCatching {
                client.readRecords(
                    ReadRecordsRequest(
                        recordType = WeightRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(weightStart, now.toInstant()),
                    ),
                )
            }.getOrNull()
            weightResp?.records?.forEach { rec ->
                val zoned = rec.time.atZone(rec.zoneOffset ?: zone)
                val dateIso = zoned.toLocalDate().toString()
                val entry = WeightLogEntry(dateIso = dateIso, weightKg = rec.weight.inKilograms)
                val prev = weightByDate[dateIso]
                if (prev == null || zoned.isAfter(prev.first)) {
                    weightByDate[dateIso] = zoned to entry
                }
            }
        }

        var latestVo2: Double? = null
        var latestVo2DateIso: String? = null
        val vo2Perm = HealthPermission.getReadPermission(Vo2MaxRecord::class)
        if (vo2Perm in granted) {
            val vo2Start = today.minusDays(90).atStartOfDay(zone).toInstant()
            val vo2Resp = runCatching {
                client.readRecords(
                    ReadRecordsRequest(
                        recordType = Vo2MaxRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(vo2Start, now.toInstant()),
                    ),
                )
            }.getOrNull()
            val newestVo2 = vo2Resp?.records?.maxByOrNull { it.time }
            if (newestVo2 != null && newestVo2.vo2MillilitersPerMinuteKilogram > 0.0) {
                latestVo2 = ((newestVo2.vo2MillilitersPerMinuteKilogram * 10.0).roundToInt() / 10.0)
                latestVo2DateIso = newestVo2.time.atZone(newestVo2.zoneOffset ?: zone).toLocalDate().toString()
            }
        }

        var latestRhr: Int? = null
        var latestRhrDateIso: String? = null
        val rhrPerm = HealthPermission.getReadPermission(RestingHeartRateRecord::class)
        if (rhrPerm in granted) {
            val rhrStart = today.minusDays(30).atStartOfDay(zone).toInstant()
            val rhrResp = runCatching {
                client.readRecords(
                    ReadRecordsRequest(
                        recordType = RestingHeartRateRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(rhrStart, now.toInstant()),
                    ),
                )
            }.getOrNull()
            val newestRhr = rhrResp?.records?.maxByOrNull { it.time }
            val bpm = newestRhr?.beatsPerMinute?.toInt()
            if (newestRhr != null && bpm != null && bpm in 25..220) {
                latestRhr = bpm
                latestRhrDateIso = newestRhr.time.atZone(newestRhr.zoneOffset ?: zone).toLocalDate().toString()
            }
        }

        HealthConnectSyncResult(
            stepsByDate = stepsByDate,
            sleepLogs = sleepByDate.values.sortedByDescending { it.dateIso },
            weights = weightByDate.values.map { it.second }.sortedBy { it.dateIso },
            cardioFitness = CardioFitnessSnapshot(
                vo2Max = latestVo2,
                vo2DateIso = latestVo2DateIso,
                restingHeartRateBpm = latestRhr,
                restingHrDateIso = latestRhrDateIso,
            ),
        )
    }

    suspend fun writeWorkout(summary: CompletedWorkoutLog) {
        val client = clientOrNull() ?: return
        val granted = getGrantedPermissions()
        val zone = ZoneId.systemDefault()
        val logDate = summary.parsedDate() ?: LocalDate.now()
        val endZoned = if (logDate == LocalDate.now()) {
            ZonedDateTime.now(zone)
        } else {
            logDate.atTime(LocalTime.of(18, 0)).atZone(zone)
        }
        val durationMin = summary.durationMinutes.coerceIn(1, 360).toLong()
        val startZoned = endZoned.minusMinutes(durationMin)

        val hcExerciseType = when (summary.category) {
            WorkoutCategory.HIIT -> ExerciseSessionRecord.EXERCISE_TYPE_HIGH_INTENSITY_INTERVAL_TRAINING
            WorkoutCategory.Mobility -> ExerciseSessionRecord.EXERCISE_TYPE_STRETCHING
            WorkoutCategory.Core -> ExerciseSessionRecord.EXERCISE_TYPE_CALISTHENICS
            WorkoutCategory.Strength, WorkoutCategory.All -> ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING
        }
        val recordsToWrite = buildList {
            if (HealthPermission.getWritePermission(ExerciseSessionRecord::class) in granted) {
                add(
                    ExerciseSessionRecord(
                        metadata = Metadata.manualEntry(),
                        startTime = startZoned.toInstant(),
                        startZoneOffset = startZoned.offset,
                        endTime = endZoned.toInstant(),
                        endZoneOffset = endZoned.offset,
                        exerciseType = hcExerciseType,
                        title = summary.title,
                    ),
                )
            }
            if (summary.calories > 0 &&
                HealthPermission.getWritePermission(TotalCaloriesBurnedRecord::class) in granted
            ) {
                add(
                    TotalCaloriesBurnedRecord(
                        metadata = Metadata.manualEntry(),
                        startTime = startZoned.toInstant(),
                        startZoneOffset = startZoned.offset,
                        endTime = endZoned.toInstant(),
                        endZoneOffset = endZoned.offset,
                        energy = Energy.kilocalories(summary.calories.toDouble()),
                    ),
                )
            }
        }
        if (recordsToWrite.isNotEmpty()) {
            runCatching { client.insertRecords(recordsToWrite) }
        }
    }

    suspend fun writeFood(entry: LoggedFoodEntry) {
        val client = clientOrNull() ?: return
        val granted = getGrantedPermissions()
        if (HealthPermission.getWritePermission(NutritionRecord::class) !in granted) return

        val zone = ZoneId.systemDefault()
        val logDate = runCatching { LocalDate.parse(entry.dateIso) }.getOrElse { LocalDate.now() }
        val endZoned = if (logDate == LocalDate.now()) {
            ZonedDateTime.now(zone)
        } else {
            val defaultHour = when (entry.mealType) {
                MealType.Breakfast -> 8
                MealType.Lunch -> 13
                MealType.Snack -> 16
                MealType.Dinner -> 20
            }
            logDate.atTime(LocalTime.of(defaultHour, 0)).atZone(zone)
        }
        val startZoned = endZoned.minusMinutes(10)
        val hcMeal = when (entry.mealType) {
            MealType.Breakfast -> HcMealType.MEAL_TYPE_BREAKFAST
            MealType.Lunch -> HcMealType.MEAL_TYPE_LUNCH
            MealType.Snack -> HcMealType.MEAL_TYPE_SNACK
            MealType.Dinner -> HcMealType.MEAL_TYPE_DINNER
        }

        val record = NutritionRecord(
            metadata = Metadata.manualEntry(clientRecordId = entry.id),
            startTime = startZoned.toInstant(),
            startZoneOffset = startZoned.offset,
            endTime = endZoned.toInstant(),
            endZoneOffset = endZoned.offset,
            name = entry.name,
            mealType = hcMeal,
            energy = Energy.kilocalories(entry.calories.toDouble()),
            protein = Mass.grams(entry.proteinG.toDouble()),
            totalCarbohydrate = Mass.grams(entry.carbsG.toDouble()),
            totalFat = Mass.grams(entry.fatG.toDouble()),
        )
        runCatching { client.insertRecords(listOf(record)) }
    }

    suspend fun deleteFoodByClientId(entryId: String) {
        val client = clientOrNull() ?: return
        val granted = getGrantedPermissions()
        if (HealthPermission.getWritePermission(NutritionRecord::class) !in granted) return
        runCatching {
            client.deleteRecords(
                recordType = NutritionRecord::class,
                recordIdsList = emptyList(),
                clientRecordIdsList = listOf(entryId),
            )
        }
    }

    suspend fun writeHydration(amountMl: Int) {
        if (amountMl <= 0) return
        val client = clientOrNull() ?: return
        val granted = getGrantedPermissions()
        if (HealthPermission.getWritePermission(HydrationRecord::class) !in granted) return

        val zone = ZoneId.systemDefault()
        val endZoned = ZonedDateTime.now(zone)
        val startZoned = endZoned.minusMinutes(1)
        val record = HydrationRecord(
            metadata = Metadata.manualEntry(),
            startTime = startZoned.toInstant(),
            startZoneOffset = startZoned.offset,
            endTime = endZoned.toInstant(),
            endZoneOffset = endZoned.offset,
            volume = Volume.liters(amountMl / 1000.0),
        )
        runCatching { client.insertRecords(listOf(record)) }
    }

    suspend fun writeWeight(weightKg: Double) {
        val client = clientOrNull() ?: return
        val granted = getGrantedPermissions()
        if (HealthPermission.getWritePermission(WeightRecord::class) !in granted) return

        val zone = ZoneId.systemDefault()
        val nowZoned = ZonedDateTime.now(zone)
        val record = WeightRecord(
            metadata = Metadata.manualEntry(),
            time = nowZoned.toInstant(),
            zoneOffset = nowZoned.offset,
            weight = Mass.kilograms(weightKg),
        )
        runCatching { client.insertRecords(listOf(record)) }
    }
}
