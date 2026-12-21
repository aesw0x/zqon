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

    fun effectiveCalorieDelta(
        bodyWeightKg: Double,
        targetWeightKg: Double,
        phase: TrainingPhase,
        pace: GoalPace,
    ): Int {
        val delta = targetWeightKg - bodyWeightKg
        return when {
            abs(delta) >= 1.0 -> if (delta < 0) -pace.calorieDeltaAbs else pace.calorieDeltaAbs
            else -> phase.calorieDelta
        }
    }

    fun estimateGoalWeeks(
        bodyWeightKg: Double,
        targetWeightKg: Double,
        pace: GoalPace,
    ): Int? {
        val diff = abs(targetWeightKg - bodyWeightKg)
        if (diff < 1.0) return null
        return ceil(diff / pace.kgPerWeek.coerceAtLeast(0.1)).toInt().coerceIn(1, 156)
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

    fun recommendedHydrationMl(bodyWeightKg: Double): Int {
        val raw = (bodyWeightKg * 35.0).coerceIn(1500.0, 4500.0)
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

            // Goal fit
            if (wantsCombat && id == "preset_combat_5d") {
                s += 50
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
}
