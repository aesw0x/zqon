package com.aeswox.zqon.data

import com.aeswox.zqon.ui.components.AthleteGender
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

data class OnboardingResult(
    val userName: String = "",
    val athleteGender: AthleteGender = AthleteGender.Male,
    val useMetricUnits: Boolean = true,
    val ageYears: Int = 26,
    val birthdayIso: String? = null,
    val heightCm: Int = 175,
    val bodyWeightKg: Double = 70.0,
    val targetWeightKg: Double = 70.0,
    val goals: Set<OnboardingGoal> = setOf(OnboardingGoal.BuildStrength),
    val goalPace: GoalPace = GoalPace.Steady,
    val weeklyDays: Int = 4,
    val experienceLevel: ExperienceLevel = ExperienceLevel.Intermediate,
    val gymAccessMode: GymAccessMode = GymAccessMode.FullGym,
    val ownedEquipment: Set<String> = emptySet(),
    val selectedMartialArts: Set<MartialArtStyle> = emptySet(),
    val selectedPresetId: String? = null,
    val applySmartNutrition: Boolean = true,
    val scaleMuscleTargets: Boolean = true,
)

object OnboardingLogic {
    val CanonicalHomeEquipment: List<String> = listOf(
        "Dumbbells",
        "Bands",
        "Pull-up Bar",
        "Kettlebells",
        "Barbell",
        "Bench",
        "EZ-Bar",
        "Medicine Ball",
        "Exercise Ball",
        "Foam Roller",
        "Jump Rope",
        "Heavy Bag",
        "Cable",
        "Machine",
    )

    val PopularHomeEquipment: List<String> = listOf(
        "Dumbbells",
        "Bands",
        "Pull-up Bar",
        "Kettlebells",
        "Bench",
        "Jump Rope",
        "Heavy Bag",
    )

    private val equipmentAliases: Map<String, List<String>> = mapOf(
        "Dumbbells" to listOf("db", "dbs", "dumbbell", "dumbells", "dumbell", "adjustable dumbbell", "free weight"),
        "Bands" to listOf("band", "resistance", "resistance band", "loop", "tube", "elastic", "theraband"),
        "Pull-up Bar" to listOf("pullup", "pull up", "pull-up", "chinup", "chin up", "doorway bar", "bar"),
        "Kettlebells" to listOf("kb", "kbs", "kettle", "kettlebell", "kettlebells"),
        "Barbell" to listOf("bb", "barbell", "olympic bar", "plates", "squat rack", "rack", "power rack"),
        "Bench" to listOf("bench", "flat bench", "incline bench", "adjustable bench", "weight bench"),
        "EZ-Bar" to listOf("ez", "ez bar", "ez-bar", "curl bar", "w bar"),
        "Medicine Ball" to listOf("med ball", "medicine", "slam ball", "wall ball"),
        "Exercise Ball" to listOf("swiss", "swiss ball", "stability", "stability ball", "yoga ball", "gym ball"),
        "Foam Roller" to listOf("foam", "roller", "mobility roller"),
        "Jump Rope" to listOf("rope", "skip", "skipping rope", "jump rope"),
        "Heavy Bag" to listOf("bag", "punching bag", "heavy bag", "boxing", "boxing gloves", "gloves", "pads"),
        "Cable" to listOf("cable", "pulley", "functional trainer", "lat pulldown"),
        "Machine" to listOf("machine", "smith", "smith machine", "leg press", "pec deck"),
    )

    fun matchEquipmentQuery(query: String): List<String> {
        val cleaned = query.trim().lowercase()
            .replace(Regex("[^a-z0-9\\s-]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleaned.isEmpty()) return emptyList()

        val exactAndAlias = mutableListOf<String>()
        val substringMatches = mutableListOf<String>()

        CanonicalHomeEquipment.forEach { canonical ->
            val lowerCanonical = canonical.lowercase()
            val aliases = equipmentAliases[canonical].orEmpty()
            when {
                lowerCanonical == cleaned || aliases.any { it == cleaned } -> {
                    exactAndAlias.add(canonical)
                }
                aliases.any { it.startsWith(cleaned) || cleaned.contains(it) && it.length >= 2 } ||
                    lowerCanonical.startsWith(cleaned) -> {
                    exactAndAlias.add(canonical)
                }
                lowerCanonical.contains(cleaned) || aliases.any { it.contains(cleaned) } -> {
                    substringMatches.add(canonical)
                }
            }
        }
        return (exactAndAlias + substringMatches).distinct()
    }

    fun deriveTrainingPhase(
        bodyWeightKg: Double,
        targetWeightKg: Double,
        goals: Set<OnboardingGoal>,
    ): TrainingPhase {
        val delta = targetWeightKg - bodyWeightKg
        return when {
            delta <= -1.0 -> TrainingPhase.Cut
            delta >= 1.0 -> TrainingPhase.Build
            OnboardingGoal.FatLoss in goals && OnboardingGoal.BuildMuscle !in goals -> TrainingPhase.Cut
            OnboardingGoal.BuildMuscle in goals && OnboardingGoal.FatLoss !in goals -> TrainingPhase.Build
            else -> TrainingPhase.Maintain
        }
    }

    fun isRecompSelection(
        bodyWeightKg: Double,
        targetWeightKg: Double,
        goals: Set<OnboardingGoal>,
    ): Boolean =
        abs(targetWeightKg - bodyWeightKg) < 1.0 &&
            OnboardingGoal.BuildMuscle in goals &&
            OnboardingGoal.FatLoss in goals

    fun effectiveCalorieDelta(
        bodyWeightKg: Double,
        targetWeightKg: Double,
        phase: TrainingPhase,
        pace: GoalPace,
        goals: Set<OnboardingGoal> = emptySet(),
    ): Int {
        val delta = targetWeightKg - bodyWeightKg
        return when {
            delta <= -1.0 -> {
                val kgPerWeek = (bodyWeightKg * pace.cutPctPerWeek).coerceIn(0.2, 1.0)
                -((kgPerWeek * 7700.0 / 7.0).roundToInt().coerceIn(200, 750))
            }
            delta >= 1.0 -> pace.buildSurplusKcal
            isRecompSelection(bodyWeightKg, targetWeightKg, goals) -> -150
            else -> phase.calorieDelta
        }
    }

    fun estimateGoalWeeks(
        bodyWeightKg: Double,
        targetWeightKg: Double,
        pace: GoalPace,
    ): Int? {
        val delta = targetWeightKg - bodyWeightKg
        val diff = abs(delta)
        if (diff < 1.0) return null
        val kgPerWeek = if (delta < 0) {
            (bodyWeightKg * pace.cutPctPerWeek).coerceIn(0.2, 1.0)
        } else {
            (pace.buildSurplusKcal * 7.0 / 7700.0).coerceAtLeast(0.1)
        }
        return ceil(diff / kgPerWeek).toInt().coerceIn(1, 156)
    }

    fun derivePrimaryFocus(goals: Set<OnboardingGoal>): TrainingFocus = when {
        OnboardingGoal.MartialArts in goals || OnboardingGoal.Endurance in goals || OnboardingGoal.FatLoss in goals -> {
            if (OnboardingGoal.BuildMuscle in goals || OnboardingGoal.BuildStrength in goals) {
                TrainingFocus.BuildStrength
            } else {
                TrainingFocus.ConditioningHiit
            }
        }
        OnboardingGoal.BuildMuscle in goals || OnboardingGoal.BuildStrength in goals -> TrainingFocus.BuildStrength
        OnboardingGoal.Mobility in goals || OnboardingGoal.MentalHealth in goals -> TrainingFocus.StayConsistent
        else -> TrainingFocus.StayConsistent
    }

    fun recommendedWeeklySetsForExperience(experience: ExperienceLevel): Int = when (experience) {
        ExperienceLevel.Beginner -> 8
        ExperienceLevel.Intermediate -> 12
        ExperienceLevel.Advanced -> 16
    }

    fun recommendedHydrationMl(
        bodyWeightKg: Double,
        heightCm: Int = 175,
        weeklyDays: Int = 4,
    ): Int {
        val refWeight = referenceBodyWeightKg(bodyWeightKg, heightCm)
        val activityBonus = if (weeklyDays >= 5) 250.0 else 0.0
        val raw = (refWeight * 35.0 + activityBonus).coerceIn(1500.0, 4500.0)
        return ((raw + 125.0) / 250.0).toInt() * 250
    }

    fun rankWeeklyPresetsForOnboarding(
        presets: List<WeeklyPlanPreset>,
        experience: ExperienceLevel,
        gymAccess: GymAccessMode,
        ownedEquipment: Set<String>,
        weeklyDays: Int,
        goals: Set<OnboardingGoal>,
    ): List<WeeklyPlanPreset> {
        val normalizedOwned = ownedEquipment.map { it.lowercase() }.toSet()
        val hasDumbbells = "dumbbells" in normalizedOwned
        val wantsCombat = OnboardingGoal.MartialArts in goals

        fun score(preset: WeeklyPlanPreset): Int {
            var s = 0
            val id = preset.id

            // Day-count closeness (strong signal)
            val dayDiff = abs(preset.activeDaysCount - weeklyDays)
            s += (40 - (dayDiff * 12)).coerceAtLeast(-20)

            // Experience fit
            when (experience) {
                ExperienceLevel.Beginner -> {
                    if (id == "preset_beginner_fb_3d") s += 35
                    if (id == "preset_full_body_3d") s += 20
                    if (id == "preset_home_bw_4d") s += 15
                    if (id == "preset_advanced_ppl_6d") s -= 30
                }
                ExperienceLevel.Intermediate -> {
                    if (id == "preset_upper_lower_4d") s += 25
                    if (id == "preset_ppl_5d") s += 25
                    if (id == "preset_home_db_4d") s += 20
                    if (id == "preset_advanced_ppl_6d") s -= 10
                }
                ExperienceLevel.Advanced -> {
                    if (id == "preset_advanced_ppl_6d") s += 35
                    if (id == "preset_ppl_5d") s += 25
                    if (id == "preset_beginner_fb_3d") s -= 25
                }
            }

            // Equipment fit
            when (gymAccess) {
                GymAccessMode.BodyweightOnly -> {
                    if (id == "preset_home_bw_4d") s += 60
                    if (id == "preset_beginner_fb_3d") s += 20
                    if (id == "preset_ppl_5d" || id == "preset_upper_lower_4d" || id == "preset_advanced_ppl_6d") s -= 40
                }
                GymAccessMode.HomeGear -> {
                    if (id == "preset_home_db_4d") s += if (hasDumbbells) 55 else 10
                    if (id == "preset_home_bw_4d") s += if (hasDumbbells) 25 else 45
                    if (id == "preset_combat_5d" && wantsCombat) s += 45
                    if (id == "preset_ppl_5d" || id == "preset_upper_lower_4d" || id == "preset_advanced_ppl_6d") {
                        s += if ("barbell" in normalizedOwned) 10 else -25
                    }
                }
                GymAccessMode.FullGym -> {
                    if (id == "preset_ppl_5d" || id == "preset_upper_lower_4d" || id == "preset_advanced_ppl_6d" || id == "preset_full_body_3d") s += 20
                    if (id == "preset_home_bw_4d") s -= 15
                }
            }

            // Goal fit (avoid Combat dominating when user selects 4+ "all-rounder" goals)
            if (wantsCombat && id == "preset_combat_5d") {
                s += if (goals.size <= 3) 45 else 12
            }
            if (OnboardingGoal.FatLoss in goals || OnboardingGoal.Endurance in goals) {
                if (id == "preset_combat_5d" || id == "preset_home_bw_4d") s += 10
            }
            if (OnboardingGoal.BuildMuscle in goals && (id == "preset_ppl_5d" || id == "preset_advanced_ppl_6d" || id == "preset_home_db_4d")) {
                s += 12
            }
            if (OnboardingGoal.BuildStrength in goals && (id == "preset_upper_lower_4d" || id == "preset_full_body_3d")) {
                s += 12
            }
            return s
        }

        return presets.sortedByDescending { score(it) }
    }

    /**
     * Systematically integrates ALL chosen martial arts into a weekly split preset
     * by matching each style's primary muscle groups with the corresponding training day
     * (never capping at 3 and never assigning randomly).
     */
    fun integrateMartialArtsIntoPreset(
        preset: WeeklyPlanPreset,
        selectedArts: Set<MartialArtStyle>,
        gymAccess: GymAccessMode,
        ownedEquipment: Set<String>,
        goals: Set<OnboardingGoal>,
        exerciseLibrary: List<ExerciseDefinition>,
        experience: ExperienceLevel = ExperienceLevel.Intermediate,
    ): WeeklyPlanPreset {
        if (selectedArts.isEmpty()) return preset
        val hasBagAccess = gymAccess == GymAccessMode.FullGym ||
            ownedEquipment.any { it.equals("Heavy Bag", ignoreCase = true) }
        val libById = exerciseLibrary.associateBy { it.id }
        val orderedArts = MartialArtStyle.entries.filter { it in selectedArts }
        val wantsFatLoss = OnboardingGoal.FatLoss in goals

        fun plannedFor(
            style: MartialArtStyle,
            prescription: TimedPrescription,
            uidSuffix: String,
        ): PlannedExercise {
            val preferredId = if (hasBagAccess && style.bagExerciseId != null && style.bagExerciseId in libById) {
                style.bagExerciseId
            } else {
                style.exerciseId
            }
            val resolvedId = when {
                preferredId in libById -> preferredId
                style.exerciseId in libById -> style.exerciseId
                style.secondaryExerciseId != null && style.secondaryExerciseId in libById -> style.secondaryExerciseId
                else -> preferredId
            }
            val resolvedDef = libById[resolvedId]
            return PlannedExercise(
                id = "ma_${style.name.lowercase()}_$uidSuffix",
                exerciseId = resolvedId,
                name = resolvedDef?.name ?: style.label,
                trackingMode = ExerciseTrackingMode.TimeBased,
                sets = prescription.rounds,
                reps = 10,
                rounds = prescription.rounds,
                workSeconds = prescription.workSeconds,
                restSeconds = prescription.restSeconds,
                iconKey = resolvedDef?.iconKey ?: "sports_mma",
            )
        }

        if (preset.id == "preset_combat_5d") {
            val recoveryArts = orderedArts.filter { it.bucket == MartialArtBucket.RecoveryFlow }
            val activeArts = orderedArts.filter { it.bucket != MartialArtBucket.RecoveryFlow }
            val slotArts = listOf(mutableListOf<MartialArtStyle>(), mutableListOf(), mutableListOf())
            if (activeArts.isNotEmpty()) {
                val grouped = activeArts.sortedBy { it.bucket.ordinal }
                grouped.forEachIndexed { idx, art ->
                    slotArts[idx % 3].add(art)
                }
            }

            val rebuiltDays = preset.days.map { day ->
                when (day.key) {
                    "mon", "thu", "fri" -> {
                        val slotIdx = when (day.key) {
                            "mon" -> 0
                            "thu" -> 1
                            else -> 2
                        }
                        val assigned = slotArts[slotIdx]
                        if (assigned.isEmpty()) {
                            val fallbackArt = activeArts.firstOrNull()
                            val exList = buildList {
                                if (fallbackArt != null && fallbackArt.secondaryExerciseId != null && fallbackArt.secondaryExerciseId in libById) {
                                    val secDef = libById[fallbackArt.secondaryExerciseId]
                                    val rx = TimedWorkoutPrescriptions.martialArtPrescriptionFor(
                                        style = fallbackArt,
                                        experience = experience,
                                        isSharedOrFinisher = true,
                                        wantsFatLoss = wantsFatLoss,
                                    )
                                    add(
                                        PlannedExercise(
                                            id = "ma_${fallbackArt.name.lowercase()}_${day.key}_sec",
                                            exerciseId = fallbackArt.secondaryExerciseId,
                                            name = secDef?.name ?: "${fallbackArt.label} Drills",
                                            trackingMode = ExerciseTrackingMode.TimeBased,
                                            sets = rx.rounds,
                                            reps = 10,
                                            rounds = rx.rounds,
                                            workSeconds = rx.workSeconds,
                                            restSeconds = rx.restSeconds,
                                            iconKey = secDef?.iconKey ?: "sports_mma",
                                        ),
                                    )
                                } else if (fallbackArt != null) {
                                    val rx = TimedWorkoutPrescriptions.martialArtPrescriptionFor(
                                        style = fallbackArt,
                                        experience = experience,
                                        isSharedOrFinisher = true,
                                        wantsFatLoss = wantsFatLoss,
                                    )
                                    add(plannedFor(fallbackArt, prescription = rx, uidSuffix = day.key))
                                }
                                if (wantsFatLoss && "burpees" in libById) {
                                    val bDef = libById["burpees"]
                                    val bRx = TimedWorkoutPrescriptions.prescriptionForArchetype(
                                        archetype = TimedActivityArchetype.BodyweightHiit,
                                        experience = experience,
                                        isSharedOrFinisher = true,
                                        wantsFatLoss = true,
                                        exerciseId = "burpees",
                                    )
                                    add(
                                        PlannedExercise(
                                            id = "ma_cond_burpees_${day.key}",
                                            exerciseId = "burpees",
                                            name = bDef?.name ?: "Burpees",
                                            trackingMode = ExerciseTrackingMode.TimeBased,
                                            sets = bRx.rounds,
                                            reps = 10,
                                            rounds = bRx.rounds,
                                            workSeconds = bRx.workSeconds,
                                            restSeconds = bRx.restSeconds,
                                            iconKey = bDef?.iconKey ?: "flame",
                                        ),
                                    )
                                }
                            }
                            if (exList.isEmpty()) day else day.copy(
                                title = if (wantsFatLoss) "Combat Conditioning" else "Skills & Drills",
                                focusLabel = if (wantsFatLoss) "High-Intensity Fat Burn" else "Footwork & Core",
                                ctaLabel = "Start Session",
                                exercises = exList,
                                durationMinutes = estimateRoutineDurationMinutes(exList),
                            )
                        } else {
                            val isShared = assigned.size >= 2
                            val exList = buildList {
                                assigned.forEachIndexed { i, style ->
                                    val rx = TimedWorkoutPrescriptions.martialArtPrescriptionFor(
                                        style = style,
                                        experience = experience,
                                        isSharedOrFinisher = isShared,
                                        wantsFatLoss = wantsFatLoss,
                                    )
                                    add(
                                        plannedFor(
                                            style = style,
                                            prescription = rx,
                                            uidSuffix = "${day.key}_$i",
                                        ),
                                    )
                                }
                                val finisherId = when {
                                    wantsFatLoss && "burpees" in libById -> "burpees"
                                    "jump_rope" in libById -> "jump_rope"
                                    "plank" in libById -> "plank"
                                    else -> null
                                }
                                if (finisherId != null && assigned.size == 1) {
                                    val fDef = libById[finisherId]
                                    val fArchetype = TimedWorkoutPrescriptions.classifyExercise(
                                        exerciseId = finisherId,
                                        category = fDef?.category.orEmpty(),
                                        name = fDef?.name ?: finisherId,
                                    )
                                    val fRx = TimedWorkoutPrescriptions.prescriptionForArchetype(
                                        archetype = fArchetype,
                                        experience = experience,
                                        isSharedOrFinisher = true,
                                        wantsFatLoss = wantsFatLoss,
                                        exerciseId = finisherId,
                                    )
                                    add(
                                        PlannedExercise(
                                            id = "ma_finisher_${day.key}",
                                            exerciseId = finisherId,
                                            name = fDef?.name ?: finisherId,
                                            trackingMode = ExerciseTrackingMode.TimeBased,
                                            sets = fRx.rounds,
                                            reps = 10,
                                            rounds = fRx.rounds,
                                            workSeconds = fRx.workSeconds,
                                            restSeconds = fRx.restSeconds,
                                            iconKey = fDef?.iconKey ?: "timer",
                                        ),
                                    )
                                }
                            }
                            val label = assigned.joinToString(" + ") { it.label }
                            val suffix = if (wantsFatLoss && day.key == "fri") " · HIIT" else ""
                            day.copy(
                                title = if (label.length <= 26) "$label$suffix" else "${assigned.first().label} + ${assigned.size - 1} more",
                                focusLabel = assigned.joinToString(" · ") { it.primaryMuscleHint },
                                ctaLabel = "Start ${assigned.first().label}",
                                exercises = exList,
                                durationMinutes = estimateRoutineDurationMinutes(exList),
                            )
                        }
                    }
                    "wed" -> {
                        if (recoveryArts.isNotEmpty()) {
                            val exList = buildList {
                                recoveryArts.forEachIndexed { i, style ->
                                    val rx = TimedWorkoutPrescriptions.martialArtPrescriptionFor(
                                        style = style,
                                        experience = experience,
                                        isSharedOrFinisher = false,
                                        wantsFatLoss = false,
                                    )
                                    add(plannedFor(style, prescription = rx, uidSuffix = "wed_$i"))
                                }
                                if ("worlds_greatest_stretch" in libById) {
                                    val sDef = libById["worlds_greatest_stretch"]
                                    val sRx = TimedWorkoutPrescriptions.prescriptionForArchetype(
                                        archetype = TimedActivityArchetype.StretchingMobility,
                                        experience = experience,
                                        isSharedOrFinisher = true,
                                        wantsFatLoss = false,
                                        exerciseId = "worlds_greatest_stretch",
                                    )
                                    add(
                                        PlannedExercise(
                                            id = "ma_stretch_wed",
                                            exerciseId = "worlds_greatest_stretch",
                                            name = sDef?.name ?: "World's Greatest Stretch",
                                            trackingMode = ExerciseTrackingMode.TimeBased,
                                            sets = sRx.rounds,
                                            reps = 10,
                                            rounds = sRx.rounds,
                                            workSeconds = sRx.workSeconds,
                                            restSeconds = sRx.restSeconds,
                                            iconKey = sDef?.iconKey ?: "self_improvement",
                                        ),
                                    )
                                }
                            }
                            day.copy(
                                title = "${recoveryArts.first().label} & Recovery",
                                focusLabel = "Flow & Mobility",
                                exercises = exList,
                                durationMinutes = estimateRoutineDurationMinutes(exList),
                            )
                        } else {
                            val stretchOnly = day.exercises.filterNot { it.exerciseId == "tai_chi" }
                            if (stretchOnly.isNotEmpty()) {
                                day.copy(
                                    exercises = stretchOnly,
                                    durationMinutes = estimateRoutineDurationMinutes(stretchOnly),
                                )
                            } else {
                                day
                            }
                        }
                    }
                    else -> day
                }
            }
            val descSummary = orderedArts.take(3).joinToString(", ") { it.label } +
                (if (orderedArts.size > 3) " +${orderedArts.size - 3} more" else "") +
                " & strength"
            return preset.copy(description = descSummary, days = rebuiltDays)
        }

        // Non-combat splits: bundle EVERY selected martial art onto its best muscle-group day!
        val dayBuckets = preset.days.mapIndexed { idx, day ->
            val t = day.title.lowercase()
            val primaryLower = day.exercises.flatMap { ex ->
                libById[ex.exerciseId]?.primaryMuscles.orEmpty()
            }.map { it.lowercase() }.toSet()
            val isPush = "push" in t || ("upper" in t && "a" in t) || ("chest" in primaryLower || "shoulders" in primaryLower || "triceps" in primaryLower)
            val isPull = "pull" in t || ("upper" in t && "b" in t) || ("lats" in primaryLower || "middle back" in primaryLower || "biceps" in primaryLower)
            val isLegs = "leg" in t || "lower" in t || ("quadriceps" in primaryLower || "hamstrings" in primaryLower || "glutes" in primaryLower)
            Triple(idx, day, Triple(isPush && !day.isRecoveryOrRest, isPull && !day.isRecoveryOrRest, isLegs && !day.isRecoveryOrRest))
        }

        val activeIndices = dayBuckets.filter { !it.second.isRecoveryOrRest && it.second.exercises.isNotEmpty() }.map { it.first }
        val recoveryIndices = dayBuckets.filter { it.second.isRecoveryOrRest && it.second.exercises.isNotEmpty() }.map { it.first }
        val pushIndices = dayBuckets.filter { it.third.first }.map { it.first }
        val pullIndices = dayBuckets.filter { it.third.second }.map { it.first }
        val legIndices = dayBuckets.filter { it.third.third }.map { it.first }

        if (activeIndices.isEmpty()) return preset

        val additionsByDay = mutableMapOf<Int, MutableList<MartialArtStyle>>()
        val bucketCursor = mutableMapOf<MartialArtBucket, Int>()

        fun pickTargetDay(style: MartialArtStyle): Int {
            val candidates = when (style.bucket) {
                MartialArtBucket.UpperPushStriking -> pushIndices.ifEmpty { activeIndices }
                MartialArtBucket.PullGrappling -> pullIndices.ifEmpty { activeIndices }
                MartialArtBucket.LowerKickStriking -> legIndices.ifEmpty { activeIndices }
                MartialArtBucket.HybridFullBody -> activeIndices
                MartialArtBucket.RecoveryFlow -> recoveryIndices.ifEmpty { activeIndices.takeLast(1) }
            }
            val nextIdx = bucketCursor.getOrDefault(style.bucket, 0)
            bucketCursor[style.bucket] = nextIdx + 1
            return candidates[nextIdx % candidates.size]
        }

        orderedArts.forEach { art ->
            val targetIdx = pickTargetDay(art)
            additionsByDay.getOrPut(targetIdx) { mutableListOf() }.add(art)
        }

        val updatedDays = preset.days.mapIndexed { idx, day ->
            val arts = additionsByDay[idx] ?: return@mapIndexed day
            val existingIds = day.exercises.map { it.exerciseId }.toSet()
            val newPlanned = arts.mapIndexedNotNull { i, style ->
                val rx = TimedWorkoutPrescriptions.martialArtPrescriptionFor(
                    style = style,
                    experience = experience,
                    isSharedOrFinisher = true,
                    wantsFatLoss = wantsFatLoss,
                )
                val p = plannedFor(
                    style = style,
                    prescription = rx,
                    uidSuffix = "${day.key}_$i",
                )
                if (p.exerciseId in existingIds) null else p
            }
            if (newPlanned.isEmpty()) return@mapIndexed day
            val combined = day.exercises + newPlanned
            val artTag = arts.joinToString(" & ") { it.label }
            val updatedFocus = if (day.focusLabel.isBlank()) artTag else "${day.focusLabel} · $artTag"
            day.copy(
                exercises = combined,
                focusLabel = updatedFocus,
                durationMinutes = estimateRoutineDurationMinutes(combined).coerceAtMost(180),
            )
        }
        return preset.copy(days = updatedDays)
    }
}
