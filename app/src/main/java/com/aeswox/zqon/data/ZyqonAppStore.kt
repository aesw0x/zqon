package com.aeswox.zqon.data

import android.content.SharedPreferences
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import com.aeswox.zqon.widget.KEY_WIDGET_SNAPSHOT_JSON
import com.aeswox.zqon.widget.ZyqonWidgetSnapshot
import com.aeswox.zqon.widget.buildWidgetSnapshot
import com.aeswox.zqon.widget.decodeWidgetSnapshot
import com.aeswox.zqon.widget.defaultWidgetSnapshot
import com.aeswox.zqon.widget.encodeWidgetSnapshot
import com.aeswox.zqon.widget.refreshSnapshotForTodayFromRawJson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.lang.ref.WeakReference
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

/**
 * Single source of truth for zqon app state with JSON persistence to SharedPreferences,
 * automatic daily/weekly rollovers, derived workout/muscle stats, and background step sync.
 */
class ZyqonAppStore(
    private val preferences: SharedPreferences,
    private val initialCatalog: List<ExerciseDefinition>,
    private val initialFoodCatalog: List<FoodCatalogItem> = ZyqonInitialData.initialFoodCatalog,
    private val onStatePersisted: ((ZyqonAppState) -> Unit)? = null,
) {
    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<ZyqonAppState> = _state.asStateFlow()

    private val _activeWorkoutDraft = MutableStateFlow(loadActiveWorkoutDraft())
    val activeWorkoutDraft: StateFlow<ActiveWorkoutDraft?> = _activeWorkoutDraft.asStateFlow()

    init {
        synchronized(storeLock) {
            activeStoreRef = WeakReference(this)
            val current = _state.value
            val existingWidget = decodeWidgetSnapshot(preferences.getString(KEY_WIDGET_SNAPSHOT_JSON, null))
            if (existingWidget == null || existingWidget.dateIso != current.currentDateIso) {
                val widgetJson = runCatching { encodeWidgetSnapshot(buildWidgetSnapshot(current)).toString() }.getOrNull()
                if (widgetJson != null) {
                    preferences.edit().putString(KEY_WIDGET_SNAPSHOT_JSON, widgetJson).apply()
                }
            }
        }
    }

    internal fun usesPreferences(prefs: SharedPreferences): Boolean = this.preferences === prefs

    private fun updateAndPersist(transform: (ZyqonAppState) -> ZyqonAppState) {
        val next = synchronized(storeLock) {
            _state.update(transform)
            val updated = _state.value
            persistStateLocked(updated)
            updated
        }
        onStatePersisted?.invoke(next)
    }

    fun reloadFromPreferences() {
        synchronized(storeLock) {
            val reloaded = loadInitialState()
            if (reloaded != _state.value) {
                _state.value = reloaded
            }
        }
    }

    fun refreshCurrentDate() {
        val todayIso = LocalDate.now().toString()
        val persisted = synchronized(storeLock) {
            val current = _state.value
            val allSynced = current.currentDateIso == todayIso &&
                current.food.currentDateIso == todayIso &&
                current.hydration.currentDateIso == todayIso &&
                current.sleep.currentDateIso == todayIso &&
                current.steps.currentDateIso == todayIso
            if (allSynced) return@synchronized null
            val reconciled = reconcileDerivedFields(current, todayIso)
            _state.value = reconciled
            persistStateLocked(reconciled)
            reconciled
        }
        if (persisted != null) {
            onStatePersisted?.invoke(persisted)
        }
    }

    fun updatePreferences(transform: (UserPreferencesState) -> UserPreferencesState) {
        updateAndPersist { current ->
            current.copy(preferences = transform(current.preferences))
        }
    }

    fun setDarkMode(enabled: Boolean) = updatePreferences {
        it.copy(
            darkMode = enabled,
            themeMode = if (enabled) ThemeMode.Dark else ThemeMode.Light,
        )
    }

    fun toggleDarkMode() = updatePreferences {
        val nextDark = !it.darkMode
        it.copy(
            darkMode = nextDark,
            themeMode = if (nextDark) ThemeMode.Dark else ThemeMode.Light,
        )
    }

    fun setThemeMode(mode: ThemeMode) = updatePreferences {
        it.copy(
            themeMode = mode,
            darkMode = mode == ThemeMode.Dark,
        )
    }

    fun setReduceMotion(enabled: Boolean) = updatePreferences { it.copy(reduceMotion = enabled) }

    fun setKeepScreenAwake(enabled: Boolean) = updatePreferences { it.copy(keepScreenAwake = enabled) }

    fun setHapticFeedback(enabled: Boolean) = updatePreferences { it.copy(hapticFeedback = enabled) }

    fun setAutoStartRestTimer(enabled: Boolean) = updatePreferences { it.copy(autoStartRestTimer = enabled) }

    fun setWeightStepKg(stepKg: Double) = updatePreferences {
        it.copy(weightStepKg = stepKg.coerceIn(0.5, 10.0))
    }

    fun setWeekStartDay(day: WeekStartDay) {
        val todayIso = LocalDate.now().toString()
        updateAndPersist { current ->
            reconcileDerivedFields(
                current.copy(preferences = current.preferences.copy(weekStartDay = day)),
                todayIso,
            )
        }
    }

    fun setMealReminders(enabled: Boolean) = updatePreferences { it.copy(mealReminders = enabled) }

    fun markPermissionsPromptSeen() = updatePreferences { it.copy(hasSeenPermissionsPrompt = true) }

    fun setHydrationReminders(enabled: Boolean) = updatePreferences { it.copy(hydrationReminders = enabled) }

    fun setHydrationIntervalHours(hours: Int) = updatePreferences {
        it.copy(hydrationIntervalHours = hours.coerceIn(1, 6))
    }

    fun setHealthConnectReadEnabled(enabled: Boolean) = updatePreferences {
        it.copy(healthConnectReadEnabled = enabled)
    }

    fun setHealthConnectWriteEnabled(enabled: Boolean) = updatePreferences {
        it.copy(healthConnectWriteEnabled = enabled)
    }

    fun toggleMetricUnits() = updatePreferences { it.copy(useMetricUnits = !it.useMetricUnits) }

    fun setDefaultRestSeconds(seconds: Int) = updatePreferences { it.copy(defaultRestSeconds = seconds) }

    fun setAthleteGender(gender: AthleteGender) = updatePreferences { it.copy(athleteGender = gender) }

    fun setBodyVisualStyle(style: BodyVisualStyle) = updatePreferences { it.copy(bodyVisualStyle = style) }

    fun setTrainingFocus(focus: TrainingFocus) = updatePreferences { it.copy(trainingFocus = focus) }

    fun setWeeklyGoal(days: Int) = updatePreferences { it.copy(weeklyGoal = days.coerceIn(1, 7)) }

    fun setReminderTime(hour: Int, minute: Int) = updatePreferences {
        it.copy(
            reminderHour = ((hour % 24) + 24) % 24,
            reminderMinute = minute.coerceIn(0, 59),
        )
    }

    fun completeOnboarding(
        name: String,
        focus: TrainingFocus,
        weeklyTarget: Int,
        athleteGender: AthleteGender,
    ) {
        completeOnboarding(
            OnboardingResult(
                userName = name,
                athleteGender = athleteGender,
                weeklyDays = weeklyTarget,
                goals = setOf(
                    when (focus) {
                        TrainingFocus.BuildStrength -> OnboardingGoal.BuildStrength
                        TrainingFocus.ConditioningHiit -> OnboardingGoal.Endurance
                        TrainingFocus.StayConsistent -> OnboardingGoal.GeneralFitness
                    },
                ),
                applySmartNutrition = false,
                scaleMuscleTargets = false,
            ),
        )
    }

    fun completeOnboarding(result: OnboardingResult) {
        val trimmedName = result.userName.trim()
        val todayIso = LocalDate.now().toString()
        val derivedPhase = OnboardingLogic.deriveTrainingPhase(
            bodyWeightKg = result.bodyWeightKg,
            targetWeightKg = result.targetWeightKg,
            goals = result.goals,
        )
        val derivedFocus = OnboardingLogic.derivePrimaryFocus(result.goals)
        val isRecomp = OnboardingLogic.isRecompSelection(
            bodyWeightKg = result.bodyWeightKg,
            targetWeightKg = result.targetWeightKg,
            goals = result.goals,
        )
        val effectiveDelta = OnboardingLogic.effectiveCalorieDelta(
            bodyWeightKg = result.bodyWeightKg,
            targetWeightKg = result.targetWeightKg,
            phase = derivedPhase,
            pace = result.goalPace,
            goals = result.goals,
        )

        updateAndPersist { current ->
            val newWeight = ((result.bodyWeightKg * 10.0).roundToInt() / 10.0).coerceIn(35.0, 200.0)
            val newTargetWeight = ((result.targetWeightKg * 10.0).roundToInt() / 10.0).coerceIn(35.0, 200.0)
            val newHeight = result.heightCm.coerceIn(120, 230)
            val resolvedBirthday = result.birthdayIso?.takeIf { runCatching { LocalDate.parse(it) }.isSuccess }
                ?: current.birthdayIso
            val newAge = computeAgeFromBirthday(resolvedBirthday, result.ageYears)
            val newWeeklyDays = result.weeklyDays.coerceIn(1, 7)

            val updatedWeightHistory = if (current.weightHistory.isEmpty() || kotlin.math.abs(current.bodyWeightKg - newWeight) >= 0.05) {
                (current.weightHistory.filterNot { it.dateIso == todayIso } + WeightLogEntry(todayIso, newWeight))
                    .sortedBy { it.dateIso }
            } else {
                current.weightHistory
            }

            val effectivePriorityMuscles = if (OnboardingGoal.BuildMuscle in result.goals) {
                result.priorityMuscles.take(OnboardingLogic.MaxPriorityMuscles).toSet()
            } else {
                emptySet()
            }
            val selectedPreset = result.selectedPresetId?.let { id ->
                current.weeklyPresets.firstOrNull { it.id == id }
            }
            val integratedPreset = selectedPreset?.let { preset ->
                if (preset.isCustom) {
                    preset
                } else {
                    val equipmentAdapted = OnboardingLogic.adaptPresetForEquipment(
                        preset = preset,
                        gymAccess = result.gymAccessMode,
                        ownedEquipment = result.ownedEquipment,
                        exerciseLibrary = current.exerciseLibrary,
                    )
                    val withMartialArts = OnboardingLogic.integrateMartialArtsIntoPreset(
                        preset = equipmentAdapted,
                        selectedArts = result.selectedMartialArts,
                        gymAccess = result.gymAccessMode,
                        ownedEquipment = result.ownedEquipment,
                        goals = result.goals,
                        exerciseLibrary = current.exerciseLibrary,
                        experience = result.experienceLevel,
                    )
                    OnboardingLogic.applyPriorityMusclesToPreset(
                        preset = withMartialArts,
                        priorityMuscles = effectivePriorityMuscles,
                        gymAccess = result.gymAccessMode,
                        ownedEquipment = result.ownedEquipment,
                        exerciseLibrary = current.exerciseLibrary,
                        experience = result.experienceLevel,
                    )
                }
            }
            val recommendedRestSec = OnboardingLogic.recommendedRestSecondsForGoals(
                goals = result.goals,
                focus = derivedFocus,
                experience = result.experienceLevel,
            )
            val enableMealReminders = result.goals.isEmpty() || result.goals.any {
                it == OnboardingGoal.Nutrition ||
                    it == OnboardingGoal.FatLoss ||
                    it == OnboardingGoal.BuildMuscle
            }
            val updatedSplit = integratedPreset?.let { cloneSplitDays(it.days, "split") } ?: current.weeklySplit
            val updatedActivePresetId = integratedPreset?.id ?: current.activeWeeklyPresetId

            val updatedFood = if (result.applySmartNutrition) {
                val smart = estimateSmartNutritionGoals(
                    gender = result.athleteGender,
                    ageYears = newAge,
                    heightCm = newHeight,
                    bodyWeightKg = newWeight,
                    targetWeightKg = newTargetWeight,
                    weeklyWorkouts = newWeeklyDays,
                    trainingFocus = derivedFocus,
                    trainingPhase = derivedPhase,
                    overrideCalorieDelta = effectiveDelta,
                    isRecomp = isRecomp,
                )
                current.food.copy(
                    calorieGoal = smart.calorieGoal.coerceIn(1000, 6000),
                    proteinGoalG = smart.proteinGoalG.coerceIn(30, 350),
                    carbsGoalG = smart.carbsGoalG.coerceIn(20, 700),
                    fatGoalG = smart.fatGoalG.coerceIn(15, 250),
                )
            } else {
                current.food
            }

            val updatedHydration = if (result.applySmartNutrition) {
                current.hydration.copy(
                    goalMl = OnboardingLogic.recommendedHydrationMl(
                        bodyWeightKg = newWeight,
                        heightCm = newHeight,
                        weeklyDays = newWeeklyDays,
                    ).coerceIn(750, 6000),
                )
            } else {
                current.hydration
            }

            val updatedTargets = if (result.scaleMuscleTargets) {
                OnboardingLogic.computeMuscleTargetsForOnboarding(
                    baseTargets = current.muscleTargets,
                    experience = result.experienceLevel,
                    priorityMuscles = effectivePriorityMuscles,
                )
            } else {
                current.muscleTargets
            }

            current.copy(
                userName = if (trimmedName.isNotEmpty()) trimmedName else current.userName,
                bodyWeightKg = newWeight,
                heightCm = newHeight,
                ageYears = newAge,
                birthdayIso = resolvedBirthday,
                targetWeightKg = newTargetWeight,
                experienceLevel = result.experienceLevel,
                weightHistory = updatedWeightHistory,
                weeklySplit = updatedSplit,
                activeWeeklyPresetId = updatedActivePresetId,
                food = updatedFood,
                hydration = updatedHydration,
                muscleTargets = updatedTargets,
                preferences = current.preferences.copy(
                    hasCompletedOnboarding = true,
                    athleteGender = result.athleteGender,
                    useMetricUnits = result.useMetricUnits,
                    weeklyGoal = newWeeklyDays,
                    trainingFocus = derivedFocus,
                    trainingPhase = derivedPhase,
                    onboardingGoals = result.goals,
                    gymAccessMode = result.gymAccessMode,
                    ownedEquipment = result.ownedEquipment,
                    selectedMartialArts = result.selectedMartialArts,
                    priorityMuscles = effectivePriorityMuscles,
                    goalPace = result.goalPace,
                    defaultRestSeconds = recommendedRestSec,
                    mealReminders = enableMealReminders,
                ),
            )
        }
    }

    fun skipOnboarding() {
        skipOnboardingWithPartial(null)
    }

    fun skipOnboardingWithPartial(partial: OnboardingResult?) {
        if (partial == null) {
            updatePreferences { it.copy(hasCompletedOnboarding = true) }
            return
        }
        val trimmedName = partial.userName.trim()
        val todayIso = LocalDate.now().toString()
        updateAndPersist { current ->
            val newWeight = ((partial.bodyWeightKg * 10.0).roundToInt() / 10.0).coerceIn(35.0, 200.0)
            val updatedWeightHistory = if (kotlin.math.abs(current.bodyWeightKg - newWeight) >= 0.05) {
                (current.weightHistory.filterNot { it.dateIso == todayIso } + WeightLogEntry(todayIso, newWeight))
                    .sortedBy { it.dateIso }
            } else {
                current.weightHistory
            }
            val resolvedBirthday = partial.birthdayIso?.takeIf { runCatching { LocalDate.parse(it) }.isSuccess }
                ?: current.birthdayIso
            val resolvedAge = computeAgeFromBirthday(resolvedBirthday, partial.ageYears)
            current.copy(
                userName = if (trimmedName.isNotEmpty()) trimmedName else current.userName,
                bodyWeightKg = newWeight,
                heightCm = partial.heightCm.coerceIn(120, 230),
                ageYears = resolvedAge,
                birthdayIso = resolvedBirthday,
                weightHistory = updatedWeightHistory,
                preferences = current.preferences.copy(
                    hasCompletedOnboarding = true,
                    athleteGender = partial.athleteGender,
                    useMetricUnits = partial.useMetricUnits,
                    selectedMartialArts = partial.selectedMartialArts,
                    priorityMuscles = if (OnboardingGoal.BuildMuscle in partial.goals) {
                        partial.priorityMuscles.take(OnboardingLogic.MaxPriorityMuscles).toSet()
                    } else {
                        emptySet()
                    },
                ),
            )
        }
    }

    fun updateUserName(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        updateAndPersist { current ->
            current.copy(userName = trimmed)
        }
    }

    fun updateBodyWeightKg(weightKg: Double) {
        val todayIso = LocalDate.now().toString()
        val rounded = ((weightKg * 10.0).roundToInt() / 10.0).coerceIn(35.0, 200.0)
        updateAndPersist { current ->
            val filtered = current.weightHistory.filterNot { it.dateIso == todayIso }
            val updatedWeights = (filtered + WeightLogEntry(todayIso, rounded))
                .sortedBy { it.dateIso }
            current.copy(
                bodyWeightKg = rounded,
                weightHistory = updatedWeights,
            )
        }
    }

    fun updateHeightCm(heightCm: Int) {
        updateAndPersist { current ->
            current.copy(heightCm = heightCm.coerceIn(120, 230))
        }
    }

    fun updateAgeYears(age: Int) {
        updateAndPersist { current ->
            current.copy(ageYears = age.coerceIn(13, 99))
        }
    }

    fun updateBirthdayIso(birthdayIso: String) {
        val parsed = runCatching { LocalDate.parse(birthdayIso) }.getOrNull() ?: return
        val normalized = parsed.toString()
        updateAndPersist { current ->
            current.copy(
                birthdayIso = normalized,
                ageYears = computeAgeFromBirthday(normalized, current.ageYears),
            )
        }
    }

    fun updateTargetWeightKg(weightKg: Double) {
        updateAndPersist { current ->
            current.copy(targetWeightKg = ((weightKg * 10.0).roundToInt() / 10.0).coerceIn(35.0, 200.0))
        }
    }

    fun setExperienceLevel(level: ExperienceLevel) {
        updateAndPersist { current ->
            current.copy(experienceLevel = level)
        }
    }

    fun setSelectedMartialArts(styles: Set<MartialArtStyle>) {
        updatePreferences { it.copy(selectedMartialArts = styles) }
    }

    fun setEquipmentProfile(mode: GymAccessMode, ownedEquipment: Set<String>) {
        val cleaned = if (mode == GymAccessMode.HomeGear) {
            ownedEquipment.map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        } else {
            emptySet()
        }
        updatePreferences { it.copy(gymAccessMode = mode, ownedEquipment = cleaned) }
    }

    fun setGoalPace(pace: GoalPace) {
        updatePreferences { it.copy(goalPace = pace) }
    }

    fun setTrainingDayFueling(enabled: Boolean) {
        updatePreferences { it.copy(trainingDayFueling = enabled) }
    }

    fun transitionToPhaseAndRecalculate(phase: TrainingPhase): SmartTargetRecalcResult {
        synchronized(storeLock) {
            val current = _state.value
            val updatedTargetWeight = if (phase == TrainingPhase.Maintain) {
                current.bodyWeightKg
            } else {
                current.targetWeightKg
            }
            val staged = current.copy(
                targetWeightKg = updatedTargetWeight,
                preferences = current.preferences.copy(trainingPhase = phase),
            )
            _state.value = staged
            return recalculateSmartTargets()
        }
    }

    fun setPriorityMuscles(
        muscles: Set<PriorityMuscleGroup>,
        rescaleTargets: Boolean = false,
    ) {
        val clamped = muscles.take(OnboardingLogic.MaxPriorityMuscles).toSet()
        updateAndPersist { current ->
            val updatedTargets = if (rescaleTargets) {
                OnboardingLogic.computeMuscleTargetsForOnboarding(
                    baseTargets = current.muscleTargets,
                    experience = current.experienceLevel,
                    priorityMuscles = clamped,
                )
            } else {
                current.muscleTargets
            }
            current.copy(
                muscleTargets = updatedTargets,
                preferences = current.preferences.copy(priorityMuscles = clamped),
            )
        }
    }

    data class SmartTargetRecalcResult(
        val calorieGoal: Int,
        val proteinGoalG: Int,
        val hydrationGoalMl: Int,
    )

    fun recalculateSmartTargets(): SmartTargetRecalcResult {
        return synchronized(storeLock) {
            val current = _state.value
            val prefs = current.preferences
            val effectiveDelta = OnboardingLogic.effectiveCalorieDelta(
                bodyWeightKg = current.bodyWeightKg,
                targetWeightKg = current.targetWeightKg,
                phase = prefs.trainingPhase,
                pace = prefs.goalPace,
                goals = prefs.onboardingGoals,
            )
            val isRecomp = OnboardingLogic.isRecompSelection(
                bodyWeightKg = current.bodyWeightKg,
                targetWeightKg = current.targetWeightKg,
                goals = prefs.onboardingGoals,
            )
            val smart = estimateSmartNutritionGoals(
                gender = prefs.athleteGender,
                ageYears = current.ageYears,
                heightCm = current.heightCm,
                bodyWeightKg = current.bodyWeightKg,
                targetWeightKg = current.targetWeightKg,
                weeklyWorkouts = prefs.weeklyGoal,
                trainingFocus = prefs.trainingFocus,
                trainingPhase = prefs.trainingPhase,
                overrideCalorieDelta = effectiveDelta,
                isRecomp = isRecomp,
            )
            val nextCal = smart.calorieGoal.coerceIn(1000, 6000)
            val nextProtein = smart.proteinGoalG.coerceIn(30, 350)
            val nextCarbs = smart.carbsGoalG.coerceIn(20, 700)
            val nextFat = smart.fatGoalG.coerceIn(15, 250)
            val nextHydration = OnboardingLogic.recommendedHydrationMl(
                bodyWeightKg = current.bodyWeightKg,
                heightCm = current.heightCm,
                weeklyDays = prefs.weeklyGoal,
            ).coerceIn(750, 6000)
            val nextTargets = OnboardingLogic.computeMuscleTargetsForOnboarding(
                baseTargets = current.muscleTargets,
                experience = current.experienceLevel,
                priorityMuscles = prefs.priorityMuscles,
            )
            val next = current.copy(
                food = current.food.copy(
                    calorieGoal = nextCal,
                    proteinGoalG = nextProtein,
                    carbsGoalG = nextCarbs,
                    fatGoalG = nextFat,
                ),
                hydration = current.hydration.copy(goalMl = nextHydration),
                muscleTargets = nextTargets,
            )
            _state.value = next
            persistStateLocked(next)
            next to SmartTargetRecalcResult(
                calorieGoal = nextCal,
                proteinGoalG = nextProtein,
                hydrationGoalMl = nextHydration,
            )
        }.let { (next, result) ->
            onStatePersisted?.invoke(next)
            result
        }
    }

    fun updateNutritionGoals(
        calorieGoal: Int,
        proteinGoalG: Int,
        carbsGoalG: Int,
        fatGoalG: Int,
    ) {
        updateAndPersist { current ->
            current.copy(
                food = current.food.copy(
                    calorieGoal = calorieGoal.coerceIn(1000, 6000),
                    proteinGoalG = proteinGoalG.coerceIn(30, 350),
                    carbsGoalG = carbsGoalG.coerceIn(20, 700),
                    fatGoalG = fatGoalG.coerceIn(15, 250),
                ),
            )
        }
    }

    fun applyWeeklyCalorieCheckIn(
        calorieGoal: Int,
        carbsGoalG: Int,
    ) {
        val todayIso = LocalDate.now().toString()
        updateAndPersist { current ->
            current.copy(
                food = current.food.copy(
                    calorieGoal = calorieGoal.coerceIn(1000, 6000),
                    carbsGoalG = carbsGoalG.coerceIn(20, 700),
                ),
                preferences = current.preferences.copy(
                    lastCalorieCheckInDateIso = todayIso,
                ),
            )
        }
    }

    fun dismissGoalNudge(nudgeId: String) {
        val todayIso = _state.value.currentDateIso.ifBlank { LocalDate.now().toString() }
        val cutoff = runCatching { LocalDate.parse(todayIso) }.getOrElse { LocalDate.now() }.minusDays(14)
        updateAndPersist { current ->
            val pruned = current.preferences.dismissedGoalNudges.filterValues { iso ->
                val parsed = runCatching { LocalDate.parse(iso) }.getOrNull()
                parsed != null && !parsed.isBefore(cutoff)
            }
            current.copy(
                preferences = current.preferences.copy(
                    dismissedGoalNudges = pruned + (nudgeId to todayIso),
                    lastNudgeDismissedDateIso = todayIso,
                ),
            )
        }
    }

    fun updateHydrationGoal(goalMl: Int) {
        updateAndPersist { current ->
            current.copy(
                hydration = current.hydration.copy(
                    goalMl = goalMl.coerceIn(750, 6000),
                ),
            )
        }
    }

    fun updateStepsGoal(goal: Int) {
        updateAndPersist { current ->
            current.copy(
                steps = current.steps.copy(
                    dailyGoal = goal.coerceIn(2000, 30000),
                ),
            )
        }
    }

    fun updateMuscleTargetGoal(targetId: String, delta: Int) {
        updateAndPersist { current ->
            current.copy(
                muscleTargets = current.muscleTargets.map { target ->
                    if (target.id == targetId) {
                        target.copy(targetSets = (target.targetSets + delta).coerceIn(2, 30))
                    } else {
                        target
                    }
                },
            )
        }
    }

    fun toggleExerciseBookmark(exerciseId: String) {
        updateAndPersist { current ->
            current.copy(
                exerciseLibrary = current.exerciseLibrary.map { ex ->
                    if (ex.id == exerciseId) ex.copy(bookmarked = !ex.bookmarked) else ex
                },
            )
        }
    }

    fun addCustomExercise(exercise: ExerciseDefinition): Boolean {
        return synchronized(storeLock) {
            val current = _state.value
            val trimmedName = exercise.name.trim()
            if (trimmedName.isEmpty()) return@synchronized null
            val duplicate = ZyqonMuscleCatalog.findDuplicateExercises(current.exerciseLibrary, trimmedName)
            if (duplicate.exactMatch != null) return@synchronized null

            val primary = exercise.primaryMuscles.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            val secondary = exercise.secondaryMuscles
                .map { it.trim() }
                .filter { it.isNotEmpty() && primary.none { p -> p.equals(it, ignoreCase = true) } }
                .distinct()
            val resolvedPrimary = primary.ifEmpty {
                exercise.muscles.map { it.trim() }.filter { it.isNotEmpty() }.take(1).ifEmpty { listOf("Full Body") }
            }
            val combinedMuscles = (resolvedPrimary + secondary).distinct()

            val normalized = exercise.copy(
                name = trimmedName,
                muscles = combinedMuscles,
                primaryMuscles = resolvedPrimary,
                secondaryMuscles = secondary,
                pbWeightKg = 0.0,
                pbReps = 0,
                pbDate = "—",
                isCustom = true,
            )
            val updatedLibrary = (current.exerciseLibrary + normalized)
                .sortedBy { it.name.lowercase() }
            val next = current.copy(exerciseLibrary = updatedLibrary)
            _state.value = next
            persistStateLocked(next)
            next
        }?.let { next ->
            onStatePersisted?.invoke(next)
            true
        } ?: false
    }

    fun updateCustomExercise(updated: ExerciseDefinition): Boolean {
        return synchronized(storeLock) {
            val current = _state.value
            val existing = current.exerciseLibrary.firstOrNull { it.id == updated.id && it.isCustom }
                ?: return@synchronized null
            val trimmedName = updated.name.trim()
            if (trimmedName.isEmpty()) return@synchronized null
            val duplicate = ZyqonMuscleCatalog.findDuplicateExercises(
                current.exerciseLibrary.filterNot { it.id == updated.id },
                trimmedName,
            )
            if (duplicate.exactMatch != null) return@synchronized null

            val primary = updated.primaryMuscles.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            val secondary = updated.secondaryMuscles
                .map { it.trim() }
                .filter { it.isNotEmpty() && primary.none { p -> p.equals(it, ignoreCase = true) } }
                .distinct()
            val resolvedPrimary = primary.ifEmpty { existing.primaryMuscles.ifEmpty { listOf("Full Body") } }
            val combinedMuscles = (resolvedPrimary + secondary).distinct()

            val normalized = updated.copy(
                id = existing.id,
                name = trimmedName,
                muscles = combinedMuscles,
                primaryMuscles = resolvedPrimary,
                secondaryMuscles = secondary,
                pbWeightKg = existing.pbWeightKg,
                pbReps = existing.pbReps,
                pbDate = existing.pbDate,
                bookmarked = existing.bookmarked,
                isCustom = true,
            )
            val updatedLibrary = current.exerciseLibrary
                .map { if (it.id == existing.id) normalized else it }
                .sortedBy { it.name.lowercase() }
            val updatedRoutines = current.routines.map { routine ->
                routine.copy(
                    exercises = routine.exercises.map { planned ->
                        if (planned.exerciseId == existing.id) {
                            planned.copy(name = normalized.name, iconKey = normalized.iconKey)
                        } else {
                            planned
                        }
                    },
                )
            }
            val updatedSplit = current.weeklySplit.map { day ->
                day.copy(
                    exercises = day.exercises.map { planned ->
                        if (planned.exerciseId == existing.id) {
                            planned.copy(name = normalized.name, iconKey = normalized.iconKey)
                        } else {
                            planned
                        }
                    },
                )
            }
            val next = current.copy(
                exerciseLibrary = updatedLibrary,
                routines = updatedRoutines,
                weeklySplit = updatedSplit,
            )
            _state.value = next
            persistStateLocked(next)
            next
        }?.let { next ->
            onStatePersisted?.invoke(next)
            true
        } ?: false
    }

    fun deleteCustomExercise(exerciseId: String): Boolean {
        val persisted = synchronized(storeLock) {
            val current = _state.value
            val updatedLibrary = current.exerciseLibrary.filterNot { it.id == exerciseId && it.isCustom }
            if (updatedLibrary.size == current.exerciseLibrary.size) return@synchronized null
            val updatedRoutines = current.routines.map { routine ->
                val filtered = normalizeSupersetGroups(routine.exercises.filterNot { it.exerciseId == exerciseId })
                if (filtered.size == routine.exercises.size) {
                    routine
                } else {
                    val derivedMuscles = ZyqonMuscleCatalog.mapToRoutineTargetMuscles(filtered, updatedLibrary)
                    routine.copy(
                        exercises = filtered,
                        muscles = derivedMuscles,
                        durationMinutes = estimateRoutineDurationMinutes(filtered),
                    )
                }
            }
            val updatedSplit = current.weeklySplit.map { day ->
                val filtered = normalizeSupersetGroups(day.exercises.filterNot { it.exerciseId == exerciseId })
                if (filtered.size == day.exercises.size) {
                    day
                } else {
                    val isNowRest = filtered.isEmpty()
                    day.copy(
                        exercises = filtered,
                        focusLabel = buildFocusLabel(day.fullName, filtered, { id -> updatedLibrary.firstOrNull { it.id == id } }, isRest = isNowRest),
                        durationMinutes = if (isNowRest) 0 else estimateRoutineDurationMinutes(filtered),
                        isRecoveryOrRest = isNowRest,
                        ctaLabel = if (isNowRest) "Start Recovery" else day.ctaLabel,
                    )
                }
            }
            val next = current.copy(
                exerciseLibrary = updatedLibrary,
                routines = updatedRoutines,
                weeklySplit = updatedSplit,
                exercisePbs = current.exercisePbs - exerciseId,
                lastExerciseSessions = current.lastExerciseSessions - exerciseId,
                exerciseNotes = current.exerciseNotes - exerciseId,
                exerciseHistory = current.exerciseHistory - exerciseId,
            )
            _state.value = next
            persistStateLocked(next)
            next
        }
        return if (persisted != null) {
            onStatePersisted?.invoke(persisted)
            true
        } else {
            false
        }
    }

    fun setExerciseNote(exerciseId: String, note: String) {
        val clean = note.trim().take(200)
        updateAndPersist { current ->
            val updatedNotes = if (clean.isBlank()) {
                current.exerciseNotes - exerciseId
            } else {
                current.exerciseNotes + (exerciseId to clean)
            }
            current.copy(exerciseNotes = updatedNotes)
        }
    }

    fun saveActiveWorkoutDraft(draft: ActiveWorkoutDraft) {
        synchronized(storeLock) {
            if (draft.exercises.isEmpty()) return
            val json = runCatching { encodeActiveWorkoutDraft(draft).toString() }.getOrNull() ?: return
            preferences.edit().putString(KEY_ACTIVE_WORKOUT_DRAFT_JSON, json).apply()
            _activeWorkoutDraft.value = draft
        }
    }

    fun clearActiveWorkoutDraft() {
        synchronized(storeLock) {
            preferences.edit().remove(KEY_ACTIVE_WORKOUT_DRAFT_JSON).apply()
            _activeWorkoutDraft.value = null
        }
    }

    private fun loadActiveWorkoutDraft(): ActiveWorkoutDraft? {
        val raw = preferences.getString(KEY_ACTIVE_WORKOUT_DRAFT_JSON, null) ?: return null
        val draft = runCatching { decodeActiveWorkoutDraft(JSONObject(raw)) }.getOrNull()
        val now = System.currentTimeMillis()
        if (draft == null || draft.exercises.isEmpty() || (draft.savedAtEpochMs > 0L && now - draft.savedAtEpochMs > MAX_DRAFT_AGE_MS)) {
            preferences.edit().remove(KEY_ACTIVE_WORKOUT_DRAFT_JSON).apply()
            return null
        }
        return draft
    }

    private fun encodeActiveWorkoutDraft(draft: ActiveWorkoutDraft): JSONObject = JSONObject().apply {
        put("routineTitle", draft.routineTitle)
        put("muscles", JSONArray(draft.muscles))
        put("exercises", encodePlannedList(draft.exercises))
        draft.category?.let { put("category", it.name) }
        put("currentIndex", draft.currentIndex)
        put("isPaused", draft.isPaused)
        put("elapsedSeconds", draft.elapsedSeconds)
        put("completedExerciseIds", JSONArray(draft.completedExerciseIds.toList()))
        put("completedSetsByExercise", JSONObject().apply {
            draft.completedSetsByExercise.forEach { (id, sets) ->
                put(id, JSONArray(sets.sorted()))
            }
        })
        put("setWeightsByKey", JSONObject().apply {
            draft.setWeightsByKey.forEach { (k, v) -> put(k, v) }
        })
        put("setRepsByKey", JSONObject().apply {
            draft.setRepsByKey.forEach { (k, v) -> put(k, v) }
        })
        put("timerPhaseByExercise", JSONObject().apply {
            draft.timerPhaseByExercise.forEach { (k, v) -> put(k, v) }
        })
        put("currentRoundByExercise", JSONObject().apply {
            draft.currentRoundByExercise.forEach { (k, v) -> put(k, v) }
        })
        put("phaseRemainingByExercise", JSONObject().apply {
            draft.phaseRemainingByExercise.forEach { (k, v) -> put(k, v) }
        })
        put("phaseTotalByExercise", JSONObject().apply {
            draft.phaseTotalByExercise.forEach { (k, v) -> put(k, v) }
        })
        put("setsRestActive", draft.setsRestActive)
        put("setsRestRemainingSec", draft.setsRestRemainingSec)
        put("savedAtEpochMs", draft.savedAtEpochMs)
        put("completedWarmUpsByExercise", JSONObject().apply {
            draft.completedWarmUpsByExercise.forEach { (id, set) ->
                put(id, JSONArray(set.toList()))
            }
        })
        put("deloadApplied", draft.deloadApplied)
        put("deloadDismissed", draft.deloadDismissed)
        put("completedTimedRoundsByExercise", JSONObject().apply {
            draft.completedTimedRoundsByExercise.forEach { (id, count) -> put(id, count) }
        })
        put("bestTimedWorkSecByExercise", JSONObject().apply {
            draft.bestTimedWorkSecByExercise.forEach { (id, sec) -> put(id, sec) }
        })
    }

    private fun decodeActiveWorkoutDraft(o: JSONObject): ActiveWorkoutDraft? {
        val exercisesArr = o.optJSONArray("exercises") ?: return null
        val exercises = decodePlannedList(exercisesArr)
        if (exercises.isEmpty()) return null
        val completedSetsObj = o.optJSONObject("completedSetsByExercise")
        val completedSets = buildMap<String, Set<Int>> {
            if (completedSetsObj != null) {
                val keys = completedSetsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val arr = completedSetsObj.optJSONArray(key) ?: continue
                    val set = buildSet {
                        for (i in 0 until arr.length()) add(arr.getInt(i))
                    }
                    if (set.isNotEmpty()) put(key, set)
                }
            }
        }
        val weightsObj = o.optJSONObject("setWeightsByKey")
        val weights = buildMap<String, Double> {
            if (weightsObj != null) {
                val keys = weightsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, weightsObj.optDouble(key, 0.0))
                }
            }
        }
        val repsObj = o.optJSONObject("setRepsByKey")
        val reps = buildMap<String, Int> {
            if (repsObj != null) {
                val keys = repsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, repsObj.optInt(key, 0))
                }
            }
        }
        val phasesObj = o.optJSONObject("timerPhaseByExercise")
        val phases = buildMap<String, String> {
            if (phasesObj != null) {
                val keys = phasesObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, phasesObj.optString(key))
                }
            }
        }
        val roundsObj = o.optJSONObject("currentRoundByExercise")
        val rounds = buildMap<String, Int> {
            if (roundsObj != null) {
                val keys = roundsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, roundsObj.optInt(key, 1))
                }
            }
        }
        val remObj = o.optJSONObject("phaseRemainingByExercise")
        val rem = buildMap<String, Int> {
            if (remObj != null) {
                val keys = remObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, remObj.optInt(key, 0))
                }
            }
        }
        val totalObj = o.optJSONObject("phaseTotalByExercise")
        val total = buildMap<String, Int> {
            if (totalObj != null) {
                val keys = totalObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, totalObj.optInt(key, 1))
                }
            }
        }
        val warmUpsObj = o.optJSONObject("completedWarmUpsByExercise")
        val completedWarmUps = buildMap<String, Set<Int>> {
            if (warmUpsObj != null) {
                val keys = warmUpsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val arr = warmUpsObj.optJSONArray(key) ?: continue
                    val set = buildSet {
                        for (i in 0 until arr.length()) add(arr.getInt(i))
                    }
                    if (set.isNotEmpty()) put(key, set)
                }
            }
        }
        val timedRoundsObj = o.optJSONObject("completedTimedRoundsByExercise")
        val timedRounds = buildMap<String, Int> {
            if (timedRoundsObj != null) {
                val keys = timedRoundsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, timedRoundsObj.optInt(key, 0).coerceAtLeast(0))
                }
            }
        }
        val bestTimedObj = o.optJSONObject("bestTimedWorkSecByExercise")
        val bestTimed = buildMap<String, Int> {
            if (bestTimedObj != null) {
                val keys = bestTimedObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, bestTimedObj.optInt(key, 0).coerceAtLeast(0))
                }
            }
        }
        return ActiveWorkoutDraft(
            routineTitle = o.optString("routineTitle", "Workout"),
            muscles = decodeStringList(o.optJSONArray("muscles")),
            exercises = normalizeSupersetGroups(exercises),
            category = WorkoutCategory.entries.firstOrNull { it.name == o.optString("category") },
            currentIndex = o.optInt("currentIndex", 0).coerceIn(0, exercises.lastIndex),
            isPaused = o.optBoolean("isPaused", false),
            elapsedSeconds = o.optInt("elapsedSeconds", 0).coerceAtLeast(0),
            completedExerciseIds = decodeStringList(o.optJSONArray("completedExerciseIds")).toSet(),
            completedSetsByExercise = completedSets,
            setWeightsByKey = weights,
            setRepsByKey = reps,
            timerPhaseByExercise = phases,
            currentRoundByExercise = rounds,
            phaseRemainingByExercise = rem,
            phaseTotalByExercise = total,
            setsRestActive = o.optBoolean("setsRestActive", false),
            setsRestRemainingSec = o.optInt("setsRestRemainingSec", 0).coerceAtLeast(0),
            savedAtEpochMs = o.optLong("savedAtEpochMs", 0L),
            completedWarmUpsByExercise = completedWarmUps,
            deloadApplied = o.optBoolean("deloadApplied", false),
            deloadDismissed = o.optBoolean("deloadDismissed", false),
            completedTimedRoundsByExercise = timedRounds,
            bestTimedWorkSecByExercise = bestTimed,
        )
    }

    fun saveRoutine(routine: WorkoutRoutine) {
        val normalizedRoutine = routine.copy(exercises = normalizeSupersetGroups(routine.exercises))
        updateAndPersist { current ->
            val exists = current.routines.any { it.id == normalizedRoutine.id }
            val updatedRoutines = if (exists) {
                current.routines.map { if (it.id == normalizedRoutine.id) normalizedRoutine else it }
            } else {
                listOf(normalizedRoutine) + current.routines
            }
            current.copy(routines = updatedRoutines)
        }
    }

    fun deleteRoutine(routineId: String) {
        updateAndPersist { current ->
            current.copy(
                routines = current.routines.filterNot { it.id == routineId },
            )
        }
    }

    fun addExerciseToRoutine(routineId: String, planned: PlannedExercise) {
        updateAndPersist { current ->
            current.copy(
                routines = current.routines.map { routine ->
                    if (routine.id == routineId) {
                        val updatedExercises = routine.exercises + planned
                        val derivedMuscles = ZyqonMuscleCatalog.mapToRoutineTargetMuscles(
                            updatedExercises,
                            current.exerciseLibrary,
                        ).ifEmpty { routine.muscles }
                        routine.copy(
                            exercises = updatedExercises,
                            muscles = derivedMuscles,
                            durationMinutes = estimateRoutineDurationMinutes(updatedExercises),
                        )
                    } else {
                        routine
                    }
                },
            )
        }
    }

    fun addExerciseToWeeklyDay(dayKey: String, planned: PlannedExercise) {
        updateAndPersist { current ->
            current.copy(
                weeklySplit = current.weeklySplit.map { day ->
                    if (day.key == dayKey) {
                        val updated = day.exercises + planned
                        val nextFocus = buildFocusLabel(day.fullName, updated, current::exerciseById, isRest = false)
                        val isDefaultRestTitle = day.title.equals("Rest Day", ignoreCase = true) ||
                            day.title.equals("Rest", ignoreCase = true) ||
                            day.title.equals("Active Recovery", ignoreCase = true)
                        day.copy(
                            title = if (day.isRecoveryOrRest && isDefaultRestTitle) nextFocus.ifBlank { "Training Day" } else day.title,
                            exercises = updated,
                            focusLabel = nextFocus,
                            durationMinutes = estimateRoutineDurationMinutes(updated),
                            isRecoveryOrRest = false,
                            ctaLabel = if (day.isRecoveryOrRest || day.ctaLabel.equals("Start Recovery", ignoreCase = true)) {
                                "Start Session"
                            } else {
                                day.ctaLabel
                            },
                        )
                    } else {
                        day
                    }
                },
            )
        }
    }

    fun updateExerciseInWeeklyDay(dayKey: String, updatedPlanned: PlannedExercise) {
        updateAndPersist { current ->
            current.copy(
                weeklySplit = current.weeklySplit.map { day ->
                    if (day.key == dayKey) {
                        val updated = normalizeSupersetGroups(
                            day.exercises.map { ex ->
                                if (ex.id == updatedPlanned.id) updatedPlanned else ex
                            },
                        )
                        day.copy(
                            exercises = updated,
                            focusLabel = buildFocusLabel(day.fullName, updated, current::exerciseById, isRest = day.isRecoveryOrRest),
                            durationMinutes = estimateRoutineDurationMinutes(updated),
                        )
                    } else {
                        day
                    }
                },
            )
        }
    }

    fun moveExerciseInWeeklyDay(dayKey: String, fromIndex: Int, toIndex: Int) {
        updateAndPersist { current ->
            current.copy(
                weeklySplit = current.weeklySplit.map { day ->
                    if (day.key == dayKey && fromIndex in day.exercises.indices && toIndex in day.exercises.indices) {
                        val mutable = day.exercises.toMutableList()
                        val item = mutable.removeAt(fromIndex)
                        mutable.add(toIndex, item)
                        day.copy(exercises = normalizeSupersetGroups(mutable))
                    } else {
                        day
                    }
                },
            )
        }
    }

    fun removeExerciseFromWeeklyDay(dayKey: String, plannedId: String) {
        updateAndPersist { current ->
            current.copy(
                weeklySplit = current.weeklySplit.map { day ->
                    if (day.key == dayKey) {
                        val updated = normalizeSupersetGroups(day.exercises.filterNot { it.id == plannedId })
                        val isNowRest = updated.isEmpty()
                        day.copy(
                            exercises = updated,
                            focusLabel = buildFocusLabel(day.fullName, updated, current::exerciseById, isRest = isNowRest),
                            durationMinutes = if (isNowRest) 0 else estimateRoutineDurationMinutes(updated),
                            isRecoveryOrRest = isNowRest,
                            ctaLabel = if (isNowRest) "Start Recovery" else day.ctaLabel,
                        )
                    } else {
                        day
                    }
                },
            )
        }
    }

    fun clearWeeklyDayExercises(dayKey: String) {
        updateAndPersist { current -> clearWeeklyDayExercisesState(current, dayKey) }
    }

    fun toggleSupersetWithNextInWeeklyDay(dayKey: String, index: Int) {
        updateAndPersist { current ->
            current.copy(
                weeklySplit = current.weeklySplit.map { day ->
                    if (day.key == dayKey) {
                        day.copy(exercises = toggleSupersetLinkBetween(day.exercises, index))
                    } else {
                        day
                    }
                },
            )
        }
    }

    fun unlinkSupersetInWeeklyDay(dayKey: String, index: Int) {
        updateAndPersist { current ->
            current.copy(
                weeklySplit = current.weeklySplit.map { day ->
                    if (day.key == dayKey) {
                        day.copy(exercises = unlinkFromSuperset(day.exercises, index))
                    } else {
                        day
                    }
                },
            )
        }
    }

    fun updateWeeklyDayDetails(dayKey: String, title: String, isRest: Boolean) {
        val cleanTitle = title.trim().ifEmpty { if (isRest) "Rest Day" else "Training Day" }
        updateAndPersist { current ->
            current.copy(
                weeklySplit = current.weeklySplit.map { day ->
                    if (day.key == dayKey) {
                        day.copy(
                            title = cleanTitle,
                            isRecoveryOrRest = isRest,
                            ctaLabel = if (isRest) "Start Recovery" else "Start $cleanTitle",
                            focusLabel = buildFocusLabel(day.fullName, day.exercises, current::exerciseById, isRest),
                        )
                    } else {
                        day
                    }
                },
            )
        }
    }

    private fun cloneSplitDays(
        days: List<WeeklySplitDay>,
        idPrefix: String,
    ): List<WeeklySplitDay> = days.map { day ->
        day.copy(
            exercises = day.exercises.mapIndexed { idx, ex ->
                ex.copy(id = "${idPrefix}_${day.key}_${idx}_${UUID.randomUUID().toString().take(6)}")
            },
        )
    }

    fun saveCurrentWeekAsPreset(
        name: String,
        description: String = "",
    ): WeeklyPlanPreset? {
        return synchronized(storeLock) {
            val trimmedName = name.trim()
            if (trimmedName.isEmpty()) return@synchronized null
            val current = _state.value
            val clonedDays = cloneSplitDays(current.weeklySplit, "preset")
            val activeDays = clonedDays.count { !it.isRecoveryOrRest }
            val created = WeeklyPlanPreset(
                id = "weekly_preset_${UUID.randomUUID().toString().take(8)}",
                name = trimmedName,
                description = description.trim().ifEmpty { "$activeDays training days" },
                days = clonedDays,
                isCustom = true,
            )
            val next = current.copy(
                weeklyPresets = listOf(created) + current.weeklyPresets,
                activeWeeklyPresetId = created.id,
            )
            _state.value = next
            persistStateLocked(next)
            next to created
        }?.let { (next, created) ->
            onStatePersisted?.invoke(next)
            created
        }
    }

    fun updateWeeklyPreset(
        presetId: String,
        name: String? = null,
        description: String? = null,
    ): Boolean {
        return synchronized(storeLock) {
            val current = _state.value
            val existing = current.weeklyPresets.firstOrNull { it.id == presetId && it.isCustom }
                ?: return@synchronized null
            val clonedDays = cloneSplitDays(current.weeklySplit, "preset")
            val updated = existing.copy(
                name = name?.trim()?.takeIf { it.isNotEmpty() } ?: existing.name,
                description = description?.trim()?.takeIf { it.isNotEmpty() } ?: existing.description,
                days = clonedDays,
            )
            val next = current.copy(
                weeklyPresets = current.weeklyPresets.map { if (it.id == presetId) updated else it },
                activeWeeklyPresetId = presetId,
            )
            _state.value = next
            persistStateLocked(next)
            next
        }?.let { next ->
            onStatePersisted?.invoke(next)
            true
        } ?: false
    }

    fun applyWeeklyPreset(
        presetId: String,
        syncWeeklyGoal: Boolean = false,
    ): Boolean {
        return synchronized(storeLock) {
            val current = _state.value
            val preset = current.weeklyPresets.firstOrNull { it.id == presetId } ?: return@synchronized null
            val todayIso = LocalDate.now().toString()
            val resolvedPreset = if (!preset.isCustom) {
                val equipmentAdapted = OnboardingLogic.adaptPresetForEquipment(
                    preset = preset,
                    gymAccess = current.preferences.gymAccessMode,
                    ownedEquipment = current.preferences.ownedEquipment,
                    exerciseLibrary = current.exerciseLibrary,
                )
                val withMartialArts = if (current.preferences.selectedMartialArts.isNotEmpty()) {
                    OnboardingLogic.integrateMartialArtsIntoPreset(
                        preset = equipmentAdapted,
                        selectedArts = current.preferences.selectedMartialArts,
                        gymAccess = current.preferences.gymAccessMode,
                        ownedEquipment = current.preferences.ownedEquipment,
                        goals = current.preferences.onboardingGoals,
                        exerciseLibrary = current.exerciseLibrary,
                        experience = current.experienceLevel,
                    )
                } else {
                    equipmentAdapted
                }
                if (current.preferences.priorityMuscles.isNotEmpty()) {
                    OnboardingLogic.applyPriorityMusclesToPreset(
                        preset = withMartialArts,
                        priorityMuscles = current.preferences.priorityMuscles,
                        gymAccess = current.preferences.gymAccessMode,
                        ownedEquipment = current.preferences.ownedEquipment,
                        exerciseLibrary = current.exerciseLibrary,
                        experience = current.experienceLevel,
                    )
                } else {
                    withMartialArts
                }
            } else {
                preset
            }
            val clonedSplit = cloneSplitDays(resolvedPreset.days, "split")
            val updatedPrefs = if (syncWeeklyGoal) {
                current.preferences.copy(weeklyGoal = resolvedPreset.activeDaysCount.coerceIn(1, 7))
            } else {
                current.preferences
            }
            val next = reconcileDerivedFields(
                current.copy(
                    weeklySplit = clonedSplit,
                    activeWeeklyPresetId = preset.id,
                    preferences = updatedPrefs,
                ),
                todayIso,
            )
            _state.value = next
            persistStateLocked(next)
            next
        }?.let { next ->
            onStatePersisted?.invoke(next)
            true
        } ?: false
    }

    fun deleteWeeklyPreset(presetId: String): Boolean {
        val persisted = synchronized(storeLock) {
            val current = _state.value
            val updatedPresets = current.weeklyPresets.filterNot { it.id == presetId && it.isCustom }
            if (updatedPresets.size == current.weeklyPresets.size) return@synchronized null
            val next = current.copy(
                weeklyPresets = updatedPresets,
                activeWeeklyPresetId = current.activeWeeklyPresetId?.takeUnless { it == presetId },
            )
            _state.value = next
            persistStateLocked(next)
            next
        }
        return if (persisted != null) {
            onStatePersisted?.invoke(persisted)
            true
        } else {
            false
        }
    }

    fun recordCompletedWorkout(
        summary: CompletedWorkoutLog,
        performances: List<LoggedExercisePerformance> = emptyList(),
    ): List<SessionPersonalRecord> {
        val today = LocalDate.now()
        val todayIso = today.toString()
        val dateLabel = today.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))

        return synchronized(storeLock) {
            val current = _state.value
            val brokenPrs = detectSessionPersonalRecords(
                performances = performances,
                previousPbs = current.exercisePbs,
                exerciseLookup = current::exerciseById,
            )
            val updatedPbs = current.exercisePbs.toMutableMap()
            val updatedLastSessions = current.lastExerciseSessions.toMutableMap()
            val updatedExerciseHistory = current.exerciseHistory.toMutableMap()
            val bestLastSessionByExercise = mutableMapOf<String, LoggedExercisePerformance>()
            performances.forEach { perf ->
                if (perf.maxRepsOrSeconds <= 0) return@forEach
                val newPoint = ExerciseSessionPoint(
                    dateIso = todayIso,
                    weightKg = perf.maxWeightKg,
                    repsOrSeconds = perf.maxRepsOrSeconds,
                    trackingMode = perf.trackingMode,
                )
                val existingList = updatedExerciseHistory[perf.exerciseId].orEmpty()
                val sameDay = existingList.firstOrNull { it.dateIso == todayIso }
                val keepNew = if (sameDay == null) {
                    true
                } else if (perf.trackingMode == ExerciseTrackingMode.TimeBased || (perf.maxWeightKg <= 0.0 && sameDay.weightKg <= 0.0)) {
                    newPoint.repsOrSeconds >= sameDay.repsOrSeconds
                } else {
                    estimateOneRepMaxKg(newPoint.weightKg, newPoint.repsOrSeconds) >=
                        estimateOneRepMaxKg(sameDay.weightKg, sameDay.repsOrSeconds)
                }
                if (keepNew) {
                    updatedExerciseHistory[perf.exerciseId] = (existingList.filterNot { it.dateIso == todayIso } + newPoint)
                        .sortedBy { it.dateIso }
                        .takeLast(24)
                }
                val prev = updatedPbs[perf.exerciseId]
                val isNewBest = when {
                    prev == null -> true
                    prev.trackingMode != perf.trackingMode -> false // Don't corrupt PB across tracking modes
                    perf.trackingMode == ExerciseTrackingMode.TimeBased -> perf.maxRepsOrSeconds > prev.reps
                    else -> perf.maxWeightKg > prev.weightKg ||
                        (perf.maxWeightKg == prev.weightKg && perf.maxRepsOrSeconds > prev.reps)
                }
                if (isNewBest) {
                    updatedPbs[perf.exerciseId] = ExercisePersonalBest(
                        weightKg = perf.maxWeightKg,
                        reps = perf.maxRepsOrSeconds,
                        dateLabel = dateLabel,
                        trackingMode = perf.trackingMode,
                    )
                }
                if (perf.trackingMode == ExerciseTrackingMode.SetsReps) {
                    val existingBest = bestLastSessionByExercise[perf.exerciseId]
                    val isStronger = existingBest == null ||
                        perf.maxWeightKg > existingBest.maxWeightKg ||
                        (perf.maxWeightKg == existingBest.maxWeightKg && perf.maxRepsOrSeconds >= existingBest.maxRepsOrSeconds)
                    if (isStronger) {
                        bestLastSessionByExercise[perf.exerciseId] = perf
                    }
                }
            }
            bestLastSessionByExercise.forEach { (exId, perf) ->
                val safeCompleted = perf.completedSets.coerceAtLeast(1)
                val safeTargetSets = perf.targetSets.coerceAtLeast(safeCompleted)
                val safeTargetReps = perf.targetReps.coerceAtLeast(1)
                updatedLastSessions[exId] = ExerciseLastSession(
                    weightKg = perf.maxWeightKg,
                    repsOrSeconds = perf.maxRepsOrSeconds,
                    setsCompleted = safeCompleted,
                    targetSets = safeTargetSets,
                    targetReps = safeTargetReps,
                    dateIso = todayIso,
                    allSetsMetTarget = perf.allSetsMetTarget,
                )
            }

            val updatedHistory = (listOf(summary) + current.history)
                .sortedByDescending { it.dateIso }
            val next = reconcileDerivedFields(
                current.copy(
                    totalLifetimeWorkouts = current.totalLifetimeWorkouts + 1,
                    history = updatedHistory,
                    exercisePbs = updatedPbs,
                    lastExerciseSessions = updatedLastSessions,
                    exerciseHistory = updatedExerciseHistory,
                ),
                todayIso,
            )
            _state.value = next
            persistStateLocked(next)
            next to brokenPrs
        }.let { (next, brokenPrs) ->
            onStatePersisted?.invoke(next)
            brokenPrs
        }
    }

    fun logManualWorkout(
        title: String,
        dateIso: String,
        durationMinutes: Int,
        setsCompleted: Int,
        calories: Int,
        muscles: List<String>,
        category: WorkoutCategory = WorkoutCategory.Strength,
    ) {
        val parsedDate = runCatching { LocalDate.parse(dateIso) }.getOrElse { LocalDate.now() }
        val todayIso = LocalDate.now().toString()
        val dayBadge = parsedDate.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US).uppercase()
        val entry = CompletedWorkoutLog(
            id = "manual_${UUID.randomUUID()}",
            dateIso = parsedDate.toString(),
            dayBadge = dayBadge,
            title = title.trim().ifEmpty { "Manual Workout" },
            durationMinutes = durationMinutes.coerceIn(1, 360),
            setsCompleted = setsCompleted.coerceIn(0, 120),
            calories = calories.coerceIn(0, 4000),
            muscles = muscles.ifEmpty { listOf("Full Body") },
            exerciseSets = emptyMap(),
            category = category,
        )

        updateAndPersist { current ->
            val updatedHistory = (listOf(entry) + current.history)
                .sortedByDescending { it.dateIso }
            reconcileDerivedFields(
                current.copy(
                    totalLifetimeWorkouts = current.totalLifetimeWorkouts + 1,
                    history = updatedHistory,
                ),
                todayIso,
            )
        }
    }

    fun updateWorkoutMood(logId: String, mood: PostWorkoutMood?) {
        updateAndPersist { current ->
            current.copy(
                history = current.history.map { log ->
                    if (log.id == logId) log.copy(mood = mood) else log
                },
            )
        }
    }

    fun setTrainingPhase(phase: TrainingPhase) {
        updatePreferences { it.copy(trainingPhase = phase) }
    }

    fun deleteWorkoutLog(logId: String) {
        val todayIso = LocalDate.now().toString()
        updateAndPersist { current ->
            val deleted = current.history.firstOrNull { it.id == logId } ?: return@updateAndPersist current
            val updatedHistory = current.history.filterNot { it.id == logId }
            val updatedPbs = current.exercisePbs.toMutableMap()
            val updatedLastSessions = current.lastExerciseSessions.toMutableMap()
            val updatedExerciseHistory = current.exerciseHistory.toMutableMap()
            val dateFmt = DateTimeFormatter.ofPattern("MMM d", Locale.US)

            deleted.exerciseSets.keys.forEach { exId ->
                val stillLoggedSameDay = updatedHistory.any {
                    it.dateIso == deleted.dateIso && exId in it.exerciseSets.keys
                }
                if (!stillLoggedSameDay) {
                    val remainingPoints = updatedExerciseHistory[exId].orEmpty()
                        .filterNot { it.dateIso == deleted.dateIso }
                    if (remainingPoints.isEmpty()) {
                        updatedExerciseHistory.remove(exId)
                        if (updatedHistory.none { exId in it.exerciseSets.keys }) {
                            updatedPbs.remove(exId)
                        }
                    } else {
                        updatedExerciseHistory[exId] = remainingPoints
                        val bestPoint = remainingPoints.maxWithOrNull { a, b ->
                            if (a.trackingMode == ExerciseTrackingMode.TimeBased || (a.weightKg <= 0.0 && b.weightKg <= 0.0)) {
                                a.repsOrSeconds.compareTo(b.repsOrSeconds)
                            } else {
                                val wCmp = a.weightKg.compareTo(b.weightKg)
                                if (wCmp != 0) wCmp else a.repsOrSeconds.compareTo(b.repsOrSeconds)
                            }
                        }
                        if (bestPoint != null) {
                            val label = runCatching { LocalDate.parse(bestPoint.dateIso).format(dateFmt) }
                                .getOrDefault(bestPoint.dateIso)
                            updatedPbs[exId] = ExercisePersonalBest(
                                weightKg = bestPoint.weightKg,
                                reps = bestPoint.repsOrSeconds,
                                dateLabel = label,
                                trackingMode = bestPoint.trackingMode,
                            )
                        }
                    }
                    if (updatedLastSessions[exId]?.dateIso == deleted.dateIso) {
                        updatedLastSessions.remove(exId)
                    }
                }
            }
            val nextLifetime = (current.totalLifetimeWorkouts - 1).coerceAtLeast(updatedHistory.size)
            reconcileDerivedFields(
                current.copy(
                    totalLifetimeWorkouts = nextLifetime,
                    history = updatedHistory,
                    exercisePbs = updatedPbs,
                    lastExerciseSessions = updatedLastSessions,
                    exerciseHistory = updatedExerciseHistory,
                ),
                todayIso,
            )
        }
    }

    fun resetExerciseBest(exerciseId: String) {
        updateAndPersist { current ->
            current.copy(
                exercisePbs = current.exercisePbs - exerciseId,
                lastExerciseSessions = current.lastExerciseSessions - exerciseId,
                exerciseHistory = current.exerciseHistory - exerciseId,
            )
        }
    }

    fun logBodyMeasurements(
        waistCm: Double?,
        chestCm: Double?,
        armsCm: Double?,
        thighsCm: Double?,
        hipsCm: Double?,
        dateIso: String = _state.value.currentDateIso,
    ) {
        fun cleanCm(value: Double?): Double? =
            value?.takeIf { !it.isNaN() && it > 0.0 }
                ?.coerceIn(20.0, 220.0)
                ?.let { (it * 10.0).roundToInt() / 10.0 }

        val incoming = BodyMeasurementEntry(
            dateIso = dateIso,
            waistCm = cleanCm(waistCm),
            chestCm = cleanCm(chestCm),
            armsCm = cleanCm(armsCm),
            thighsCm = cleanCm(thighsCm),
            hipsCm = cleanCm(hipsCm),
        )
        updateAndPersist { current ->
            val withoutDate = current.bodyMeasurements.filterNot { it.dateIso == dateIso }
            val updated = if (incoming.hasAnyValue) {
                (withoutDate + incoming)
                    .sortedBy { it.dateIso }
                    .takeLast(365)
            } else {
                withoutDate
            }
            current.copy(bodyMeasurements = updated)
        }
    }

    fun logSleep(
        durationMinutes: Int,
        score: Int,
        bedtime: String,
        wakeTime: String,
        dateIso: String = _state.value.currentDateIso,
    ) {
        val todayIso = LocalDate.now().toString()
        val cleanDur = durationMinutes.coerceIn(60, 960)
        val cleanScore = score.coerceIn(20, 100)
        updateAndPersist { current ->
            val filtered = current.sleep.logs.filterNot { it.dateIso == dateIso }
            val updatedLogs = (filtered + SleepLogEntry(dateIso, cleanDur, cleanScore, bedtime, wakeTime))
                .sortedByDescending { it.dateIso }
            val latest = updatedLogs.firstOrNull()
            val today = runCatching { LocalDate.parse(todayIso) }.getOrElse { LocalDate.now() }
            val weekly = computeWeeklySleepMinutes(updatedLogs, today, current.preferences.weekStartDay.dayOfWeek)
            current.copy(
                sleep = current.sleep.copy(
                    durationMinutes = latest?.durationMinutes ?: cleanDur,
                    score = latest?.score ?: cleanScore,
                    bedtime = latest?.bedtime ?: bedtime,
                    wakeTime = latest?.wakeTime ?: wakeTime,
                    deepPct = latest?.deepPct ?: 0,
                    remPct = latest?.remPct ?: 0,
                    lightPct = latest?.lightPct ?: 0,
                    awakePct = latest?.awakePct ?: 0,
                    weeklyMinutes = weekly,
                    logs = updatedLogs,
                    currentDateIso = todayIso,
                ),
            )
        }
    }

    fun updateSleepTarget(targetMinutes: Int, windDownTime: String) {
        updateAndPersist { current ->
            current.copy(
                sleep = current.sleep.copy(
                    targetMinutes = targetMinutes.coerceIn(300, 660),
                    windDownTime = windDownTime,
                ),
            )
        }
    }

    fun logFood(
        mealType: MealType,
        item: FoodCatalogItem,
        servings: Double,
        dateIso: String = _state.value.currentDateIso,
        gramsLogged: Int? = null,
    ): LoggedFoodEntry {
        val factor = servings.coerceAtLeast(0.005)
        val entry = LoggedFoodEntry(
            id = "food_${UUID.randomUUID()}",
            dateIso = dateIso,
            mealType = mealType,
            name = item.name,
            servings = factor,
            servingLabel = item.servingLabel,
            gramsLogged = gramsLogged,
            calories = (item.caloriesPerServing * factor).roundToInt(),
            proteinG = (item.proteinG * factor).roundToInt(),
            carbsG = (item.carbsG * factor).roundToInt(),
            fatG = (item.fatG * factor).roundToInt(),
        )
        updateAndPersist { current ->
            val existingIdx = current.food.catalog.indexOfFirst { it.id == item.id }
            val updatedCatalog = when {
                existingIdx < 0 -> listOf(item) + current.food.catalog
                item.id.startsWith("off_") || item.id.startsWith("custom_") ->
                    current.food.catalog.toMutableList().apply { set(existingIdx, item) }
                else -> current.food.catalog
            }
            current.copy(
                food = current.food.copy(
                    entries = listOf(entry) + current.food.entries,
                    catalog = updatedCatalog,
                ),
            )
        }
        return entry
    }

    fun updateFoodEntry(
        entryId: String,
        mealType: MealType,
        servings: Double,
        gramsLogged: Int?,
        calories: Int,
        proteinG: Int,
        carbsG: Int,
        fatG: Int,
    ) {
        updateAndPersist { current ->
            current.copy(
                food = current.food.copy(
                    entries = current.food.entries.map { existing ->
                        if (existing.id == entryId) {
                            existing.copy(
                                mealType = mealType,
                                servings = servings.coerceAtLeast(0.005),
                                gramsLogged = gramsLogged,
                                calories = calories.coerceAtLeast(0),
                                proteinG = proteinG.coerceAtLeast(0),
                                carbsG = carbsG.coerceAtLeast(0),
                                fatG = fatG.coerceAtLeast(0),
                            )
                        } else {
                            existing
                        }
                    },
                ),
            )
        }
    }

    fun copyFoodFromDate(
        sourceDateIso: String,
        targetDateIso: String,
        mealType: MealType? = null,
    ): List<LoggedFoodEntry> {
        var copied: List<LoggedFoodEntry> = emptyList()
        updateAndPersist { current ->
            val toCopy = current.food.entries.filter { entry ->
                entry.dateIso == sourceDateIso && (mealType == null || entry.mealType == mealType)
            }
            if (toCopy.isEmpty()) return@updateAndPersist current
            val duplicates = toCopy.map { entry ->
                entry.copy(
                    id = "food_${UUID.randomUUID()}",
                    dateIso = targetDateIso,
                )
            }
            copied = duplicates
            current.copy(
                food = current.food.copy(
                    entries = duplicates + current.food.entries,
                ),
            )
        }
        return copied
    }

    fun removeFoodEntry(entryId: String) {
        updateAndPersist { current ->
            current.copy(
                food = current.food.copy(
                    entries = current.food.entries.filterNot { it.id == entryId },
                ),
            )
        }
    }

    fun restoreFoodEntry(entry: LoggedFoodEntry) {
        updateAndPersist { current ->
            if (current.food.entries.any { it.id == entry.id }) {
                current
            } else {
                current.copy(
                    food = current.food.copy(
                        entries = listOf(entry) + current.food.entries,
                    ),
                )
            }
        }
    }

    fun saveMealCombo(
        name: String,
        defaultMealType: MealType,
        items: List<SavedMealItem>,
    ): SavedMealCombo? {
        val cleanName = name.trim().take(60)
        val cleanItems = items.mapNotNull { item ->
            val itemName = item.name.trim()
            if (itemName.isBlank()) {
                null
            } else {
                item.copy(
                    name = itemName,
                    servings = item.servings.coerceAtLeast(0.05),
                    calories = item.calories.coerceAtLeast(0),
                    proteinG = item.proteinG.coerceAtLeast(0),
                    carbsG = item.carbsG.coerceAtLeast(0),
                    fatG = item.fatG.coerceAtLeast(0),
                )
            }
        }
        if (cleanName.isBlank() || cleanItems.isEmpty()) return null
        val combo = SavedMealCombo(
            id = "meal_${UUID.randomUUID()}",
            name = cleanName,
            defaultMealType = defaultMealType,
            items = cleanItems,
        )
        updateAndPersist { current ->
            current.copy(
                food = current.food.copy(
                    savedMeals = (listOf(combo) + current.food.savedMeals).take(50),
                ),
            )
        }
        return combo
    }

    fun deleteSavedMealCombo(comboId: String) {
        updateAndPersist { current ->
            current.copy(
                food = current.food.copy(
                    savedMeals = current.food.savedMeals.filterNot { it.id == comboId },
                ),
            )
        }
    }

    fun logSavedMealCombo(
        comboId: String,
        mealType: MealType? = null,
        dateIso: String = _state.value.currentDateIso,
    ): List<LoggedFoodEntry> {
        val combo = _state.value.food.savedMeals.firstOrNull { it.id == comboId } ?: return emptyList()
        if (combo.items.isEmpty()) return emptyList()
        val entries = buildSavedMealEntries(
            combo = combo,
            mealType = mealType ?: combo.defaultMealType,
            dateIso = dateIso,
        )
        updateAndPersist { current ->
            current.copy(
                food = current.food.copy(
                    entries = entries + current.food.entries,
                ),
            )
        }
        return entries
    }

    fun addWater(
        amountMl: Int,
        dateIso: String = _state.value.currentDateIso,
    ) {
        val cleanAmount = amountMl.coerceIn(25, 3000)
        val timeLabel = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        val entry = WaterLogEntry(
            id = "water_${UUID.randomUUID()}",
            dateIso = dateIso,
            amountMl = cleanAmount,
            timeLabel = timeLabel,
        )
        updateAndPersist { current ->
            current.copy(
                hydration = current.hydration.copy(
                    entries = listOf(entry) + current.hydration.entries,
                ),
            )
        }
    }

    fun removeWaterEntry(entryId: String) {
        updateAndPersist { current ->
            current.copy(
                hydration = current.hydration.copy(
                    entries = current.hydration.entries.filterNot { it.id == entryId },
                ),
            )
        }
    }

    fun restoreWaterEntry(entry: WaterLogEntry) {
        updateAndPersist { current ->
            if (current.hydration.entries.any { it.id == entry.id }) {
                current
            } else {
                current.copy(
                    hydration = current.hydration.copy(
                        entries = listOf(entry) + current.hydration.entries,
                    ),
                )
            }
        }
    }

    fun recordRawSensorSteps(
        rawSinceBoot: Int,
        nowDateIso: String = LocalDate.now().toString(),
    ) {
        if (rawSinceBoot < 0) return
        updateAndPersist { current ->
            val updatedSteps = applyRawStepsToState(current.steps, rawSinceBoot, nowDateIso)
            val withSteps = current.copy(steps = updatedSteps)
            if (current.currentDateIso != nowDateIso) {
                reconcileDerivedFields(withSteps, nowDateIso)
            } else {
                withSteps
            }
        }
    }

    fun addManualSteps(
        delta: Int,
        dateIso: String = _state.value.currentDateIso,
    ) {
        if (delta == 0) return
        updateAndPersist { current ->
            val existing = current.steps.entries.firstOrNull { it.dateIso == dateIso }
                ?: DailyStepsEntry(dateIso = dateIso)
            val nextManual = (existing.manualSteps + delta).coerceIn(0, 100_000)
            val updatedEntry = existing.copy(manualSteps = nextManual)
            val remaining = current.steps.entries.filterNot { it.dateIso == dateIso }
            current.copy(
                steps = current.steps.copy(
                    entries = (listOf(updatedEntry) + remaining).sortedByDescending { it.dateIso },
                ),
            )
        }
    }

    fun setManualSteps(
        manualSteps: Int,
        dateIso: String = _state.value.currentDateIso,
    ) {
        updateAndPersist { current ->
            val existing = current.steps.entries.firstOrNull { it.dateIso == dateIso }
                ?: DailyStepsEntry(dateIso = dateIso)
            val updatedEntry = existing.copy(manualSteps = manualSteps.coerceIn(0, 100_000))
            val remaining = current.steps.entries.filterNot { it.dateIso == dateIso }
            current.copy(
                steps = current.steps.copy(
                    entries = (listOf(updatedEntry) + remaining).sortedByDescending { it.dateIso },
                ),
            )
        }
    }

    fun updateMeditationSelection(durationMinutes: Int? = null, focus: MeditationFocus? = null) {
        updateAndPersist { current ->
            current.copy(
                meditation = current.meditation.copy(
                    selectedDurationMinutes = durationMinutes ?: current.meditation.selectedDurationMinutes,
                    selectedFocus = focus ?: current.meditation.selectedFocus,
                ),
            )
        }
    }

    fun completeMeditationSession() {
        val today = LocalDate.now()
        val todayIso = today.toString()
        val yesterdayIso = today.minusDays(1).toString()
        val cutoff = today.minusDays(90)

        updateAndPersist { current ->
            val nextStreak = when (current.meditation.lastSessionDateIso) {
                todayIso -> current.meditation.streakDays.coerceAtLeast(1)
                yesterdayIso -> current.meditation.streakDays + 1
                else -> 1
            }
            val newLog = MeditationLogEntry(
                dateIso = todayIso,
                durationMinutes = current.meditation.selectedDurationMinutes,
                focus = current.meditation.selectedFocus,
            )
            val updatedLogs = (listOf(newLog) + current.meditation.recentLogs).filter { entry ->
                val d = runCatching { LocalDate.parse(entry.dateIso) }.getOrNull()
                d == null || !d.isBefore(cutoff)
            }
            current.copy(
                meditation = current.meditation.copy(
                    streakDays = nextStreak,
                    totalSessionsLogged = current.meditation.totalSessionsLogged + 1,
                    lastSessionDateIso = todayIso,
                    recentLogs = updatedLogs,
                ),
            )
        }
    }

    fun mergeHealthConnectData(
        stepsByDate: Map<String, Int>,
        sleepLogs: List<SleepLogEntry>,
        weights: List<WeightLogEntry>,
        cardioFitness: CardioFitnessSnapshot? = null,
        syncTimeLabel: String,
    ) {
        val todayIso = LocalDate.now().toString()
        updateAndPersist { current ->
            val stepsMap = current.steps.entries.associateBy { it.dateIso }.toMutableMap()
            stepsByDate.forEach { (dateIso, hcSteps) ->
                if (hcSteps > 0) {
                    val existing = stepsMap[dateIso] ?: DailyStepsEntry(dateIso = dateIso)
                    stepsMap[dateIso] = existing.copy(
                        healthConnectSteps = maxOf(existing.healthConnectSteps ?: 0, hcSteps),
                    )
                }
            }
            val mergedStepEntries = stepsMap.values.sortedByDescending { it.dateIso }

            val sleepMap = current.sleep.logs.associateBy { it.dateIso }.toMutableMap()
            sleepLogs.forEach { incoming ->
                val existing = sleepMap[incoming.dateIso]
                val incomingHasStages = (incoming.deepPct + incoming.remPct + incoming.lightPct + incoming.awakePct) > 0
                val existingHasStages = existing != null &&
                    (existing.deepPct + existing.remPct + existing.lightPct + existing.awakePct) > 0
                if (existing == null || incomingHasStages || !existingHasStages) {
                    sleepMap[incoming.dateIso] = incoming
                }
            }
            val mergedSleepLogs = sleepMap.values.sortedByDescending { it.dateIso }

            val weightMap = current.weightHistory.associateBy { it.dateIso }.toMutableMap()
            weights.forEach { w ->
                val rounded = ((w.weightKg * 10.0).roundToInt() / 10.0).coerceIn(35.0, 200.0)
                weightMap[w.dateIso] = WeightLogEntry(w.dateIso, rounded)
            }
            val mergedWeights = weightMap.values.sortedBy { it.dateIso }
            val latestWeightKg = mergedWeights.lastOrNull()?.weightKg ?: current.bodyWeightKg

            val mergedCardio = if (cardioFitness != null && cardioFitness.hasAnyData) {
                current.cardioFitness.copy(
                    vo2Max = cardioFitness.vo2Max ?: current.cardioFitness.vo2Max,
                    vo2DateIso = cardioFitness.vo2DateIso ?: current.cardioFitness.vo2DateIso,
                    restingHeartRateBpm = cardioFitness.restingHeartRateBpm ?: current.cardioFitness.restingHeartRateBpm,
                    restingHrDateIso = cardioFitness.restingHrDateIso ?: current.cardioFitness.restingHrDateIso,
                )
            } else {
                current.cardioFitness
            }

            reconcileDerivedFields(
                current.copy(
                    bodyWeightKg = latestWeightKg,
                    steps = current.steps.copy(entries = mergedStepEntries),
                    sleep = current.sleep.copy(logs = mergedSleepLogs),
                    weightHistory = mergedWeights,
                    cardioFitness = mergedCardio,
                    preferences = current.preferences.copy(lastHealthConnectSyncLabel = syncTimeLabel),
                ),
                todayIso,
            )
        }
    }

    fun exportRawStateJson(): String = synchronized(storeLock) {
        encodeState(_state.value).toString(2)
    }

    fun importRawStateJson(rawJson: String): Result<String> {
        var persistedState: ZyqonAppState? = null
        val result = synchronized(storeLock) {
            runCatching {
                val clean = ZyqonBackupManager.preValidateBackupText(rawJson).getOrThrow()
                val root = try {
                    JSONObject(clean)
                } catch (_: org.json.JSONException) {
                    throw ZyqonBackupManager.BackupValidationException("Invalid zqon backup file.")
                }
                ZyqonBackupManager.validateStateJsonObject(root).getOrThrow()
                val todayIso = LocalDate.now().toString()
                val fallbackPrefs = _state.value.preferences
                val (decoded, _) = decodeState(root, fallbackPrefs, todayIso)
                val reconciled = reconcileDerivedFields(decoded, todayIso)
                val sanitized = sanitizeRestoredState(reconciled, todayIso)
                _state.value = sanitized
                _activeWorkoutDraft.value = null
                preferences.edit()
                    .remove(KEY_ACTIVE_WORKOUT_DRAFT_JSON)
                    .apply()
                persistStateLocked(sanitized)
                persistedState = sanitized
                ZyqonBackupManager.formatRestoreSummary(sanitized)
            }
        }
        persistedState?.let { onStatePersisted?.invoke(it) }
        return result
    }

    fun resetAllData() {
        val freshState = synchronized(storeLock) {
            val keepDarkMode = _state.value.preferences.darkMode
            val fresh = ZyqonInitialData.createDefaultState(
                catalog = initialCatalog,
                foodCatalog = initialFoodCatalog,
                preferences = UserPreferencesState(
                    darkMode = keepDarkMode,
                    hasCompletedOnboarding = false,
                ),
            )
            _state.value = fresh
            _activeWorkoutDraft.value = null
            preferences.edit()
                .remove(KEY_APP_STATE_JSON)
                .remove(KEY_ACTIVE_WORKOUT_DRAFT_JSON)
                .remove(KEY_PENDING_WIDGET_WATER_JSON)
                .putBoolean("pref_onboarding_completed", false)
                .apply()
            persistStateLocked(fresh)
            fresh
        }
        onStatePersisted?.invoke(freshState)
    }

    private fun buildFocusLabel(
        fullName: String,
        exercises: List<PlannedExercise>,
        exerciseLookup: (String) -> ExerciseDefinition?,
        isRest: Boolean,
    ): String = buildWeeklyFocusLabel(fullName, exercises, exerciseLookup, isRest)

    private fun reconcileDerivedFields(
        state: ZyqonAppState,
        todayIso: String,
    ): ZyqonAppState {
        val today = runCatching { LocalDate.parse(todayIso) }.getOrElse { LocalDate.now() }
        val firstDayOfWeek = state.preferences.weekStartDay.dayOfWeek
        val updatedTargets = computeWeeklyMuscleTargets(
            baseTargets = state.muscleTargets,
            history = state.history,
            exerciseLookup = state::exerciseById,
            today = today,
            firstDayOfWeek = firstDayOfWeek,
        )
        val (streak, lastDateIso) = computeWorkoutStreak(state.history, today)
        val weeklySleep = if (state.sleep.logs.isNotEmpty()) {
            computeWeeklySleepMinutes(state.sleep.logs, today, firstDayOfWeek)
        } else {
            state.sleep.weeklyMinutes
        }
        val latestSleep = state.sleep.logs.maxByOrNull { it.dateIso }
        val resolvedAge = computeAgeFromBirthday(state.birthdayIso, state.ageYears, today)
        val yesterdayIso = today.minusDays(1).toString()
        val medLastDate = state.meditation.lastSessionDateIso
        val effectiveMedStreak = if (medLastDate == todayIso || medLastDate == yesterdayIso) {
            state.meditation.streakDays
        } else {
            0
        }

        return state.copy(
            currentDateIso = todayIso,
            ageYears = resolvedAge,
            streakDays = streak,
            lastWorkoutDateIso = lastDateIso,
            muscleTargets = updatedTargets,
            meditation = state.meditation.copy(streakDays = effectiveMedStreak),
            food = state.food.copy(currentDateIso = todayIso),
            hydration = state.hydration.copy(currentDateIso = todayIso),
            steps = state.steps.copy(currentDateIso = todayIso),
            sleep = state.sleep.copy(
                currentDateIso = todayIso,
                weeklyMinutes = weeklySleep,
                durationMinutes = latestSleep?.durationMinutes ?: state.sleep.durationMinutes,
                score = latestSleep?.score ?: state.sleep.score,
                bedtime = latestSleep?.bedtime ?: state.sleep.bedtime,
                wakeTime = latestSleep?.wakeTime ?: state.sleep.wakeTime,
                deepPct = latestSleep?.deepPct ?: state.sleep.deepPct,
                remPct = latestSleep?.remPct ?: state.sleep.remPct,
                lightPct = latestSleep?.lightPct ?: state.sleep.lightPct,
                awakePct = latestSleep?.awakePct ?: state.sleep.awakePct,
            ),
        )
    }

    private fun computeWeeklyMuscleTargets(
        baseTargets: List<MuscleTargetProgress>,
        history: List<CompletedWorkoutLog>,
        exerciseLookup: (String) -> ExerciseDefinition?,
        today: LocalDate,
        firstDayOfWeek: DayOfWeek,
    ): List<MuscleTargetProgress> {
        val addByTargetId = mutableMapOf<String, Int>()
        history.filter { it.weekOffsetFrom(today, firstDayOfWeek) == 0 }.forEach { log ->
            if (log.exerciseSets.isNotEmpty()) {
                log.exerciseSets.forEach { (exId, setsDone) ->
                    if (setsDone <= 0) return@forEach
                    val def = exerciseLookup(exId) ?: return@forEach
                    baseTargets.forEach { target ->
                        if (ZyqonMuscleCatalog.matchesMuscleGroupFilter(def, target.muscle)) {
                            addByTargetId[target.id] = (addByTargetId[target.id] ?: 0) + setsDone
                        }
                    }
                }
            } else {
                val musclesLower = log.muscles.map { it.lowercase() }
                if (musclesLower.isNotEmpty() && log.setsCompleted > 0) {
                    val perGroupAdd = (log.setsCompleted / musclesLower.size.coerceAtLeast(1)).coerceAtLeast(1)
                    baseTargets.forEach { target ->
                        val matches = when (target.id) {
                            "chest" -> musclesLower.any { "chest" in it }
                            "back" -> musclesLower.any { "back" in it || "lat" in it || "trap" in it || "rear delt" in it }
                            "shoulders" -> musclesLower.any { "shoulder" in it || "delt" in it }
                            "arms" -> musclesLower.any { "arm" in it || "bicep" in it || "tricep" in it || "forearm" in it }
                            "core" -> musclesLower.any { "core" in it || "ab" in it || "oblique" in it }
                            "legs_glutes" -> musclesLower.any {
                                "leg" in it || "glute" in it || "quad" in it || "hamstring" in it ||
                                    "calv" in it || "calf" in it || "abductor" in it || "adductor" in it
                            }
                            else -> musclesLower.any { target.muscle.lowercase() in it }
                        }
                        if (matches) {
                            addByTargetId[target.id] = (addByTargetId[target.id] ?: 0) + perGroupAdd
                        }
                    }
                }
            }
        }
        return baseTargets.map { target ->
            target.copy(completedSets = addByTargetId[target.id] ?: 0)
        }
    }

    private fun computeWorkoutStreak(
        history: List<CompletedWorkoutLog>,
        today: LocalDate,
    ): Pair<Int, String?> {
        val dates = history.mapNotNull { it.parsedDate() }.toSet()
        if (dates.isEmpty()) return 0 to null
        val latest = dates.maxOrNull()
        val yesterday = today.minusDays(1)
        var cursor = when {
            today in dates -> today
            yesterday in dates -> yesterday
            else -> return 0 to latest?.toString()
        }
        var streak = 0
        while (cursor in dates) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak to latest?.toString()
    }

    private fun computeWeeklySleepMinutes(
        logs: List<SleepLogEntry>,
        today: LocalDate,
        firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    ): List<Int> {
        val weekStart = today.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
        val byDate = logs.associateBy { it.dateIso }
        return (0..6).map { offset ->
            val iso = weekStart.plusDays(offset.toLong()).toString()
            byDate[iso]?.durationMinutes ?: 0
        }
    }

    private fun loadInitialState(): ZyqonAppState {
        val fallbackPrefs = UserPreferencesState(
            darkMode = preferences.getBoolean("dark_mode", false),
            restTimerSound = preferences.getBoolean("pref_rest_timer_sound", true),
            healthSync = preferences.getBoolean("pref_health_sync", true),
            useMetricUnits = preferences.getBoolean("pref_use_metric_units", true),
            weeklyGoal = preferences.getInt("pref_weekly_goal", 4),
            hasCompletedOnboarding = preferences.getBoolean("pref_onboarding_completed", false),
            trainingFocus = TrainingFocus.entries.firstOrNull {
                it.name == preferences.getString("pref_training_focus", null)
            } ?: TrainingFocus.BuildStrength,
            athleteGender = AthleteGender.entries.firstOrNull {
                it.name == preferences.getString("pref_athlete_gender", null)
            } ?: AthleteGender.Male,
            bodyVisualStyle = BodyVisualStyle.entries.firstOrNull {
                it.name == preferences.getString("pref_body_visual_style", null)
            } ?: BodyVisualStyle.MuscleMap,
        )
        val todayIso = LocalDate.now().toString()
        val pendingWater = drainPendingWidgetWaterLocked()
        val raw = preferences.getString(KEY_APP_STATE_JSON, null)
        if (raw == null) {
            val base = ZyqonInitialData.createDefaultState(initialCatalog, initialFoodCatalog, fallbackPrefs)
            return if (pendingWater.isNotEmpty()) {
                val merged = base.copy(
                    hydration = base.hydration.copy(entries = pendingWater + base.hydration.entries),
                )
                persistStateLocked(merged)
                merged
            } else {
                base
            }
        }
        return runCatching {
            val (decoded, needsMigration) = decodeState(JSONObject(raw), fallbackPrefs, todayIso)
            val withPendingWater = if (pendingWater.isNotEmpty()) {
                decoded.copy(
                    hydration = decoded.hydration.copy(entries = pendingWater + decoded.hydration.entries),
                )
            } else {
                decoded
            }
            val reconciled = reconcileDerivedFields(withPendingWater, todayIso)
            if (needsMigration || pendingWater.isNotEmpty()) {
                persistStateLocked(reconciled)
            }
            reconciled
        }.getOrElse {
            val base = ZyqonInitialData.createDefaultState(initialCatalog, initialFoodCatalog, fallbackPrefs)
            if (pendingWater.isNotEmpty()) {
                base.copy(hydration = base.hydration.copy(entries = pendingWater + base.hydration.entries))
            } else {
                base
            }
        }
    }

    private fun drainPendingWidgetWaterLocked(): List<WaterLogEntry> {
        val rawPending = preferences.getString(KEY_PENDING_WIDGET_WATER_JSON, null) ?: return emptyList()
        preferences.edit().remove(KEY_PENDING_WIDGET_WATER_JSON).apply()
        return runCatching {
            val arr = JSONArray(rawPending)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id", "").ifBlank { "water_${UUID.randomUUID()}" }
                    val dateIso = o.optString("dateIso", LocalDate.now().toString())
                    val amountMl = o.optInt("amountMl", 0).coerceIn(0, 5000)
                    if (amountMl <= 0) continue
                    val timeLabel = o.optString("timeLabel", "Today")
                    add(WaterLogEntry(id = id, dateIso = dateIso, amountMl = amountMl, timeLabel = timeLabel))
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persistStateLocked(state: ZyqonAppState) {
        val json = runCatching { encodeState(state).toString() }.getOrNull() ?: return
        val widgetJson = runCatching { encodeWidgetSnapshot(buildWidgetSnapshot(state)).toString() }.getOrNull()
        preferences.edit()
            .putString(KEY_APP_STATE_JSON, json)
            .apply {
                if (widgetJson != null) {
                    putString(KEY_WIDGET_SNAPSHOT_JSON, widgetJson)
                }
            }
            .putBoolean("dark_mode", state.preferences.darkMode)
            .putBoolean("pref_rest_timer_sound", state.preferences.restTimerSound)
            .putBoolean("pref_health_sync", state.preferences.healthSync)
            .putBoolean("pref_use_metric_units", state.preferences.useMetricUnits)
            .putInt("pref_weekly_goal", state.preferences.weeklyGoal)
            .putBoolean("pref_onboarding_completed", state.preferences.hasCompletedOnboarding)
            .putString("pref_training_focus", state.preferences.trainingFocus.name)
            .putString("pref_athlete_gender", state.preferences.athleteGender.name)
            .putString("pref_body_visual_style", state.preferences.bodyVisualStyle.name)
            .apply()
    }

    private fun encodeState(state: ZyqonAppState): JSONObject {
        val today = state.currentDate
        val foodWaterCutoff = today.minusDays(60)
        val yearCutoff = today.minusDays(365)

        val prunedFoodEntries = state.food.entries.filter {
            val d = runCatching { LocalDate.parse(it.dateIso) }.getOrNull()
            d == null || !d.isBefore(foodWaterCutoff)
        }
        val prunedWaterEntries = state.hydration.entries.filter {
            val d = runCatching { LocalDate.parse(it.dateIso) }.getOrNull()
            d == null || !d.isBefore(foodWaterCutoff)
        }
        val prunedStepsEntries = state.steps.entries.filter {
            val d = runCatching { LocalDate.parse(it.dateIso) }.getOrNull()
            d == null || !d.isBefore(yearCutoff)
        }
        val prunedSleepLogs = state.sleep.logs.filter {
            val d = runCatching { LocalDate.parse(it.dateIso) }.getOrNull()
            d == null || !d.isBefore(yearCutoff)
        }
        val prunedWeightHistory = state.weightHistory.filter {
            val d = runCatching { LocalDate.parse(it.dateIso) }.getOrNull()
            d == null || !d.isBefore(yearCutoff)
        }

        return JSONObject().apply {
            put("currentDateIso", state.currentDateIso)
            put("userName", state.userName)
            put("totalLifetimeWorkouts", state.totalLifetimeWorkouts)
            put("streakDays", state.streakDays)
            state.lastWorkoutDateIso?.let { put("lastWorkoutDateIso", it) }
            put("bodyWeightKg", state.bodyWeightKg)
            put("heightCm", state.heightCm)
            put("ageYears", state.ageYears)
            state.birthdayIso?.let { put("birthdayIso", it) }
            put("targetWeightKg", state.targetWeightKg)
            put("experienceLevel", state.experienceLevel.name)
            put("preferences", JSONObject().apply {
                put("darkMode", state.preferences.darkMode)
                put("themeMode", state.preferences.themeMode.name)
                put("reduceMotion", state.preferences.reduceMotion)
                put("useMetricUnits", state.preferences.useMetricUnits)
                put("restTimerSound", state.preferences.restTimerSound)
                put("intervalAudioCues", state.preferences.intervalAudioCues)
                put("hapticFeedback", state.preferences.hapticFeedback)
                put("keepScreenAwake", state.preferences.keepScreenAwake)
                put("autoStartRestTimer", state.preferences.autoStartRestTimer)
                put("weightStepKg", state.preferences.weightStepKg)
                put("weekStartDay", state.preferences.weekStartDay.name)
                put("defaultRestSeconds", state.preferences.defaultRestSeconds)
                put("healthSync", state.preferences.healthSync)
                put("healthConnectReadEnabled", state.preferences.healthConnectReadEnabled)
                put("healthConnectWriteEnabled", state.preferences.healthConnectWriteEnabled)
                state.preferences.lastHealthConnectSyncLabel?.let { put("lastHealthConnectSyncLabel", it) }
                state.preferences.lastCalorieCheckInDateIso?.let { put("lastCalorieCheckInDateIso", it) }
                if (state.preferences.dismissedGoalNudges.isNotEmpty()) {
                    put(
                        "dismissedGoalNudges",
                        JSONObject().apply {
                            state.preferences.dismissedGoalNudges.forEach { (id, dateIso) ->
                                put(id, dateIso)
                            }
                        },
                    )
                }
                state.preferences.lastNudgeDismissedDateIso?.let { put("lastNudgeDismissedDateIso", it) }
                put("workoutReminders", state.preferences.workoutReminders)
                put("weeklySummaryNotifications", state.preferences.weeklySummaryNotifications)
                put("reminderHour", state.preferences.reminderHour)
                put("reminderMinute", state.preferences.reminderMinute)
                put("mealReminders", state.preferences.mealReminders)
                put("hydrationReminders", state.preferences.hydrationReminders)
                put("hydrationIntervalHours", state.preferences.hydrationIntervalHours)
                put("weeklyGoal", state.preferences.weeklyGoal)
                put("hasCompletedOnboarding", state.preferences.hasCompletedOnboarding)
                put("hasSeenPermissionsPrompt", state.preferences.hasSeenPermissionsPrompt)
                put("trainingFocus", state.preferences.trainingFocus.name)
                put("trainingPhase", state.preferences.trainingPhase.name)
                put("athleteGender", state.preferences.athleteGender.name)
                put("bodyVisualStyle", state.preferences.bodyVisualStyle.name)
                put("onboardingGoals", JSONArray(state.preferences.onboardingGoals.map { it.name }))
                put("gymAccessMode", state.preferences.gymAccessMode.name)
                put("ownedEquipment", JSONArray(state.preferences.ownedEquipment.toList().sorted()))
                put("selectedMartialArts", JSONArray(state.preferences.selectedMartialArts.map { it.name }.sorted()))
                put("priorityMuscles", JSONArray(state.preferences.priorityMuscles.map { it.name }.sorted()))
                put("goalPace", state.preferences.goalPace.name)
                put("trainingDayFueling", state.preferences.trainingDayFueling)
            })
            put("bookmarkedExercises", JSONArray(state.exerciseLibrary.filter { it.bookmarked }.map { it.id }))
            put("customExercises", JSONArray().apply {
                state.exerciseLibrary.filter { it.isCustom }.forEach { ex ->
                    put(
                        JSONObject().apply {
                            put("id", ex.id)
                            put("name", ex.name)
                            put("category", ex.category)
                            put("muscles", JSONArray(ex.muscles))
                            put("primaryMuscles", JSONArray(ex.primaryMuscles))
                            put("secondaryMuscles", JSONArray(ex.secondaryMuscles))
                            put("equipment", ex.equipment)
                            put("difficulty", ex.difficulty)
                            put("formCues", JSONArray(ex.formCues))
                            put("defaultTrackingMode", ex.defaultTrackingMode.name)
                            put("defaultSetsOrRounds", ex.defaultSetsOrRounds)
                            put("defaultRepsOrSeconds", ex.defaultRepsOrSeconds)
                            put("defaultWeightKg", ex.defaultWeightKg)
                            put("defaultRestSeconds", ex.defaultRestSeconds)
                            put("iconKey", ex.iconKey)
                            put("bookmarked", ex.bookmarked)
                        },
                    )
                }
            })
            put("exercisePbs", JSONObject().apply {
                state.exercisePbs.forEach { (id, pb) ->
                    put(
                        id,
                        JSONObject().apply {
                            put("weightKg", pb.weightKg)
                            put("reps", pb.reps)
                            put("dateLabel", pb.dateLabel)
                            put("trackingMode", pb.trackingMode.name)
                        },
                    )
                }
            })
            put("lastExerciseSessions", JSONObject().apply {
                state.lastExerciseSessions.forEach { (id, s) ->
                    put(
                        id,
                        JSONObject().apply {
                            put("weightKg", s.weightKg)
                            put("repsOrSeconds", s.repsOrSeconds)
                            put("setsCompleted", s.setsCompleted)
                            put("targetSets", s.targetSets)
                            put("targetReps", s.targetReps)
                            put("dateIso", s.dateIso)
                            put("allSetsMetTarget", s.allSetsMetTarget)
                        },
                    )
                }
            })
            put("exerciseNotes", JSONObject().apply {
                state.exerciseNotes.forEach { (id, note) ->
                    val clean = note.trim().take(200)
                    if (clean.isNotBlank()) put(id, clean)
                }
            })
            put("exerciseHistory", JSONObject().apply {
                state.exerciseHistory.forEach { (id, list) ->
                    if (list.isNotEmpty()) {
                        put(
                            id,
                            JSONArray().apply {
                                list.takeLast(24).forEach { p ->
                                    put(
                                        JSONObject().apply {
                                            put("dateIso", p.dateIso)
                                            put("weightKg", p.weightKg)
                                            put("repsOrSeconds", p.repsOrSeconds)
                                            put("trackingMode", p.trackingMode.name)
                                        },
                                    )
                                }
                            },
                        )
                    }
                }
            })
            put("routines", JSONArray().apply {
                state.routines.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id)
                        put("title", r.title)
                        put("level", r.level)
                        put("category", r.category.name)
                        put("durationMinutes", r.durationMinutes)
                        put("gear", r.gear)
                        put("muscles", JSONArray(r.muscles))
                        put("iconKey", r.iconKey)
                        put("isCustom", r.isCustom)
                        put("exercises", encodePlannedList(r.exercises))
                    })
                }
            })
            put("weeklySplit", encodeWeeklySplitArray(state.weeklySplit))
            state.activeWeeklyPresetId?.let { put("activeWeeklyPresetId", it) }
            put("customWeeklyPresets", JSONArray().apply {
                state.weeklyPresets.filter { it.isCustom }.forEach { preset ->
                    put(
                        JSONObject().apply {
                            put("id", preset.id)
                            put("name", preset.name)
                            put("description", preset.description)
                            put("days", encodeWeeklySplitArray(preset.days))
                        },
                    )
                }
            })
            put("history", JSONArray().apply {
                state.history.forEach { h ->
                    put(JSONObject().apply {
                        put("id", h.id)
                        put("dateIso", h.dateIso)
                        put("dayBadge", h.dayBadge)
                        put("title", h.title)
                        put("durationMinutes", h.durationMinutes)
                        put("setsCompleted", h.setsCompleted)
                        put("calories", h.calories)
                        put("muscles", JSONArray(h.muscles))
                        put("category", h.category.name)
                        if (h.totalVolumeKg > 0.0) {
                            put("totalVolumeKg", h.totalVolumeKg)
                        }
                        h.mood?.let { put("mood", it.name) }
                        if (h.exerciseSets.isNotEmpty()) {
                            put("exerciseSets", JSONObject().apply {
                                h.exerciseSets.forEach { (exId, count) -> put(exId, count) }
                            })
                        }
                    })
                }
            })
            put("muscleTargets", JSONArray().apply {
                state.muscleTargets.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("muscle", t.muscle)
                        put("completedSets", t.completedSets)
                        put("targetSets", t.targetSets)
                    })
                }
            })
            put("sleep", JSONObject().apply {
                put("durationMinutes", state.sleep.durationMinutes)
                put("score", state.sleep.score)
                put("bedtime", state.sleep.bedtime)
                put("wakeTime", state.sleep.wakeTime)
                put("targetMinutes", state.sleep.targetMinutes)
                put("windDownTime", state.sleep.windDownTime)
                put("weeklyMinutes", JSONArray(state.sleep.weeklyMinutes))
                put("logs", JSONArray().apply {
                    prunedSleepLogs.forEach { s ->
                        put(JSONObject().apply {
                            put("dateIso", s.dateIso)
                            put("durationMinutes", s.durationMinutes)
                            put("score", s.score)
                            put("bedtime", s.bedtime)
                            put("wakeTime", s.wakeTime)
                            put("deepPct", s.deepPct)
                            put("remPct", s.remPct)
                            put("lightPct", s.lightPct)
                            put("awakePct", s.awakePct)
                        })
                    }
                })
            })
            put("foodGoals", JSONObject().apply {
                put("calorieGoal", state.food.calorieGoal)
                put("proteinGoalG", state.food.proteinGoalG)
                put("carbsGoalG", state.food.carbsGoalG)
                put("fatGoalG", state.food.fatGoalG)
            })
            put("hydrationGoalMl", state.hydration.goalMl)
            val builtInFoodIds = initialFoodCatalog.map { it.id }.toSet()
            put("customFoodCatalog", JSONArray().apply {
                state.food.catalog.filter { it.id !in builtInFoodIds }.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("servingLabel", c.servingLabel)
                        put("servingGrams", c.servingGrams)
                        put("caloriesPerServing", c.caloriesPerServing)
                        put("proteinG", c.proteinG)
                        put("carbsG", c.carbsG)
                        put("fatG", c.fatG)
                        put("suggestedMeals", JSONArray(c.suggestedMeals.map { it.name }))
                    })
                }
            })
            put("foodEntries", JSONArray().apply {
                prunedFoodEntries.forEach { f ->
                    put(JSONObject().apply {
                        put("id", f.id)
                        put("dateIso", f.dateIso)
                        put("mealType", f.mealType.name)
                        put("name", f.name)
                        put("servings", f.servings)
                        put("servingLabel", f.servingLabel)
                        f.gramsLogged?.let { put("gramsLogged", it) }
                        put("calories", f.calories)
                        put("proteinG", f.proteinG)
                        put("carbsG", f.carbsG)
                        put("fatG", f.fatG)
                    })
                }
            })
            put("savedMeals", JSONArray().apply {
                state.food.savedMeals.forEach { combo ->
                    put(JSONObject().apply {
                        put("id", combo.id)
                        put("name", combo.name)
                        put("defaultMealType", combo.defaultMealType.name)
                        put("items", JSONArray().apply {
                            combo.items.forEach { item ->
                                put(JSONObject().apply {
                                    put("name", item.name)
                                    put("servings", item.servings)
                                    put("servingLabel", item.servingLabel)
                                    item.gramsLogged?.let { put("gramsLogged", it) }
                                    put("calories", item.calories)
                                    put("proteinG", item.proteinG)
                                    put("carbsG", item.carbsG)
                                    put("fatG", item.fatG)
                                })
                            }
                        })
                    })
                }
            })
            put("waterEntries", JSONArray().apply {
                prunedWaterEntries.forEach { w ->
                    put(JSONObject().apply {
                        put("id", w.id)
                        put("dateIso", w.dateIso)
                        put("amountMl", w.amountMl)
                        put("timeLabel", w.timeLabel)
                    })
                }
            })
            put("steps", encodeStepsState(state.steps.copy(entries = prunedStepsEntries)))
            put("weightHistory", JSONArray().apply {
                prunedWeightHistory.forEach { w ->
                    put(JSONObject().apply {
                        put("dateIso", w.dateIso)
                        put("weightKg", w.weightKg)
                    })
                }
            })
            put("bodyMeasurements", JSONArray().apply {
                state.bodyMeasurements.takeLast(365).forEach { m ->
                    if (m.hasAnyValue) {
                        put(JSONObject().apply {
                            put("dateIso", m.dateIso)
                            m.waistCm?.let { put("waistCm", it) }
                            m.chestCm?.let { put("chestCm", it) }
                            m.armsCm?.let { put("armsCm", it) }
                            m.thighsCm?.let { put("thighsCm", it) }
                            m.hipsCm?.let { put("hipsCm", it) }
                        })
                    }
                }
            })
            put("meditation", JSONObject().apply {
                put("streakDays", state.meditation.streakDays)
                put("totalSessionsLogged", state.meditation.totalSessionsLogged)
                put("selectedDurationMinutes", state.meditation.selectedDurationMinutes)
                put("selectedFocus", state.meditation.selectedFocus.name)
                state.meditation.lastSessionDateIso?.let { put("lastSessionDateIso", it) }
                if (state.meditation.recentLogs.isNotEmpty()) {
                    put("recentLogs", JSONArray().apply {
                        state.meditation.recentLogs.forEach { entry ->
                            put(JSONObject().apply {
                                put("dateIso", entry.dateIso)
                                put("durationMinutes", entry.durationMinutes)
                                put("focus", entry.focus.name)
                            })
                        }
                    })
                }
            })
            if (state.cardioFitness.hasAnyData) {
                put("cardioFitness", JSONObject().apply {
                    state.cardioFitness.vo2Max?.let { put("vo2Max", it) }
                    state.cardioFitness.vo2DateIso?.let { put("vo2DateIso", it) }
                    state.cardioFitness.restingHeartRateBpm?.let { put("restingHeartRateBpm", it) }
                    state.cardioFitness.restingHrDateIso?.let { put("restingHrDateIso", it) }
                })
            }
        }
    }

    private fun encodeWeeklySplitArray(days: List<WeeklySplitDay>): JSONArray = JSONArray().apply {
        days.forEach { d ->
            put(
                JSONObject().apply {
                    put("key", d.key)
                    put("shortLabel", d.shortLabel)
                    put("fullName", d.fullName)
                    put("focusLabel", d.focusLabel)
                    put("title", d.title)
                    put("durationMinutes", d.durationMinutes)
                    put("ctaLabel", d.ctaLabel)
                    put("isRecoveryOrRest", d.isRecoveryOrRest)
                    put("exercises", encodePlannedList(d.exercises))
                },
            )
        }
    }

    private fun decodeWeeklySplitArray(
        arr: JSONArray,
        libraryById: Map<String, ExerciseDefinition>,
    ): List<WeeklySplitDay> = buildList {
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val key = o.optString("key", "").takeIf { it.isNotBlank() } ?: continue
            val exercisesArr = o.optJSONArray("exercises") ?: JSONArray()
            val refreshedExercises = normalizeSupersetGroups(
                decodePlannedList(exercisesArr).map { p ->
                    p.copy(iconKey = libraryById[p.exerciseId]?.iconKey ?: p.iconKey)
                },
            )
            add(
                WeeklySplitDay(
                    key = key,
                    shortLabel = o.optString("shortLabel", key.take(3)),
                    fullName = o.optString("fullName", key),
                    focusLabel = o.optString("focusLabel", ""),
                    title = o.optString("title", "Training Day"),
                    durationMinutes = o.optInt("durationMinutes", 30),
                    ctaLabel = o.optString("ctaLabel", "Start"),
                    isRecoveryOrRest = o.optBoolean("isRecoveryOrRest", false),
                    exercises = refreshedExercises,
                ),
            )
        }
    }

    private fun encodePlannedList(list: List<PlannedExercise>): JSONArray = JSONArray().apply {
        list.forEach { p ->
            put(JSONObject().apply {
                put("id", p.id)
                put("exerciseId", p.exerciseId)
                put("name", p.name)
                put("trackingMode", p.trackingMode.name)
                put("sets", p.sets)
                put("reps", p.reps)
                put("weightKg", p.weightKg)
                put("rounds", p.rounds)
                put("workSeconds", p.workSeconds)
                put("restSeconds", p.restSeconds)
                put("iconKey", p.iconKey)
                p.supersetGroupId?.takeIf { it.isNotBlank() }?.let { put("supersetGroupId", it) }
            })
        }
    }

    private fun decodePlannedList(arr: JSONArray): List<PlannedExercise> = buildList {
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optString("id", "").ifBlank { "pe_${UUID.randomUUID()}" }
            val exerciseId = o.optString("exerciseId", "").takeIf { it.isNotBlank() } ?: continue
            val name = o.optString("name", "").takeIf { it.isNotBlank() } ?: continue
            add(
                PlannedExercise(
                    id = id,
                    exerciseId = exerciseId,
                    name = name,
                    trackingMode = ExerciseTrackingMode.entries.firstOrNull {
                        it.name == o.optString("trackingMode")
                    } ?: ExerciseTrackingMode.SetsReps,
                    sets = o.optInt("sets", 3),
                    reps = o.optInt("reps", 12),
                    weightKg = o.optDouble("weightKg", 0.0),
                    rounds = o.optInt("rounds", 4),
                    workSeconds = o.optInt("workSeconds", 45),
                    restSeconds = o.optInt("restSeconds", 60),
                    iconKey = o.optString("iconKey", "fitness_center"),
                    supersetGroupId = o.optString("supersetGroupId", "").takeIf { it.isNotBlank() },
                ),
            )
        }
    }

    private fun decodeStringList(arr: JSONArray?): List<String> = buildList {
        if (arr == null) return@buildList
        for (i in 0 until arr.length()) add(arr.getString(i))
    }

    private fun decodeState(
        root: JSONObject,
        fallbackPrefs: UserPreferencesState,
        todayIso: String,
    ): Pair<ZyqonAppState, Boolean> {
        var needsMigration = root.optString("currentDateIso") != todayIso
        val base = ZyqonInitialData.createDefaultState(initialCatalog, initialFoodCatalog, fallbackPrefs)
        val pObj = root.optJSONObject("preferences")
        val prefs = if (pObj != null) {
            val legacyDark = pObj.optBoolean("darkMode", fallbackPrefs.darkMode)
            val themeMode = if (pObj.has("themeMode")) {
                ThemeMode.entries.firstOrNull { it.name == pObj.optString("themeMode") } ?: ThemeMode.System
            } else {
                if (legacyDark) ThemeMode.Dark else ThemeMode.Light
            }
            UserPreferencesState(
                darkMode = legacyDark,
                themeMode = themeMode,
                reduceMotion = pObj.optBoolean("reduceMotion", false),
                useMetricUnits = pObj.optBoolean("useMetricUnits", fallbackPrefs.useMetricUnits),
                restTimerSound = pObj.optBoolean("restTimerSound", fallbackPrefs.restTimerSound),
                intervalAudioCues = pObj.optBoolean("intervalAudioCues", true),
                hapticFeedback = pObj.optBoolean("hapticFeedback", true),
                keepScreenAwake = pObj.optBoolean("keepScreenAwake", true),
                autoStartRestTimer = pObj.optBoolean("autoStartRestTimer", true),
                weightStepKg = pObj.optDouble("weightStepKg", 2.5).coerceIn(0.5, 10.0),
                weekStartDay = WeekStartDay.entries.firstOrNull {
                    it.name == pObj.optString("weekStartDay")
                } ?: WeekStartDay.Monday,
                defaultRestSeconds = pObj.optInt("defaultRestSeconds", 60).coerceIn(0, 300),
                healthSync = pObj.optBoolean("healthSync", fallbackPrefs.healthSync),
                healthConnectReadEnabled = pObj.optBoolean("healthConnectReadEnabled", true),
                healthConnectWriteEnabled = pObj.optBoolean("healthConnectWriteEnabled", true),
                lastHealthConnectSyncLabel = pObj.optString("lastHealthConnectSyncLabel").takeIf { it.isNotBlank() },
                lastCalorieCheckInDateIso = pObj.optString("lastCalorieCheckInDateIso").takeIf { it.isNotBlank() },
                dismissedGoalNudges = pObj.optJSONObject("dismissedGoalNudges")?.let { mapObj ->
                    buildMap {
                        val keys = mapObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val v = mapObj.optString(k)
                            if (k.isNotBlank() && v.isNotBlank()) put(k, v)
                        }
                    }
                }.orEmpty(),
                lastNudgeDismissedDateIso = pObj.optString("lastNudgeDismissedDateIso").takeIf { it.isNotBlank() },
                workoutReminders = pObj.optBoolean("workoutReminders", true),
                weeklySummaryNotifications = pObj.optBoolean("weeklySummaryNotifications", true),
                reminderHour = pObj.optInt("reminderHour", 18).coerceIn(0, 23),
                reminderMinute = pObj.optInt("reminderMinute", 0).coerceIn(0, 59),
                mealReminders = pObj.optBoolean("mealReminders", true),
                hydrationReminders = pObj.optBoolean("hydrationReminders", true),
                hydrationIntervalHours = pObj.optInt("hydrationIntervalHours", 3).coerceIn(1, 6),
                weeklyGoal = pObj.optInt("weeklyGoal", fallbackPrefs.weeklyGoal).coerceIn(1, 7),
                hasCompletedOnboarding = pObj.optBoolean("hasCompletedOnboarding", fallbackPrefs.hasCompletedOnboarding),
                hasSeenPermissionsPrompt = pObj.optBoolean("hasSeenPermissionsPrompt", false),
                trainingFocus = TrainingFocus.entries.firstOrNull {
                    it.name == pObj.optString("trainingFocus")
                } ?: fallbackPrefs.trainingFocus,
                trainingPhase = TrainingPhase.entries.firstOrNull {
                    it.name == pObj.optString("trainingPhase")
                } ?: fallbackPrefs.trainingPhase,
                athleteGender = AthleteGender.entries.firstOrNull {
                    it.name == pObj.optString("athleteGender")
                } ?: fallbackPrefs.athleteGender,
                bodyVisualStyle = BodyVisualStyle.entries.firstOrNull {
                    it.name == pObj.optString("bodyVisualStyle")
                } ?: fallbackPrefs.bodyVisualStyle,
                onboardingGoals = decodeStringList(pObj.optJSONArray("onboardingGoals")).mapNotNull { raw ->
                    OnboardingGoal.entries.firstOrNull { it.name == raw }
                }.toSet(),
                gymAccessMode = GymAccessMode.entries.firstOrNull {
                    it.name == pObj.optString("gymAccessMode")
                } ?: fallbackPrefs.gymAccessMode,
                ownedEquipment = decodeStringList(pObj.optJSONArray("ownedEquipment")).toSet(),
                selectedMartialArts = decodeStringList(pObj.optJSONArray("selectedMartialArts")).mapNotNull { raw ->
                    MartialArtStyle.entries.firstOrNull { it.name == raw }
                }.toSet(),
                priorityMuscles = decodeStringList(pObj.optJSONArray("priorityMuscles")).mapNotNull { raw ->
                    PriorityMuscleGroup.entries.firstOrNull { it.name == raw }
                }.take(OnboardingLogic.MaxPriorityMuscles).toSet(),
                goalPace = GoalPace.entries.firstOrNull {
                    it.name == pObj.optString("goalPace")
                } ?: fallbackPrefs.goalPace,
                trainingDayFueling = pObj.optBoolean("trainingDayFueling", false),
            )
        } else {
            fallbackPrefs
        }

        val bookmarkedIds = decodeStringList(root.optJSONArray("bookmarkedExercises")).toSet()
        val builtInExerciseIds = base.exerciseLibrary.map { it.id }.toSet()
        val customExercisesArr = root.optJSONArray("customExercises")
        val decodedCustomExercises = if (customExercisesArr != null) {
            buildList {
                for (i in 0 until customExercisesArr.length()) {
                    val o = customExercisesArr.optJSONObject(i) ?: continue
                    val id = o.optString("id").trim()
                    val name = o.optString("name").trim()
                    if (id.isEmpty() || name.isEmpty() || id in builtInExerciseIds) continue
                    val primary = decodeStringList(o.optJSONArray("primaryMuscles"))
                    val secondary = decodeStringList(o.optJSONArray("secondaryMuscles"))
                    val muscles = decodeStringList(o.optJSONArray("muscles"))
                        .ifEmpty { (primary + secondary).distinct() }
                        .ifEmpty { listOf("Full Body") }
                    val resolvedPrimary = primary.ifEmpty { muscles.take(1) }
                    val resolvedSecondary = secondary.ifEmpty {
                        muscles.filterNot { m -> resolvedPrimary.any { p -> p.equals(m, ignoreCase = true) } }
                    }
                    val cues = decodeStringList(o.optJSONArray("formCues")).ifEmpty {
                        listOf("Maintain controlled posture, steady breathing, and full range of motion.")
                    }
                    val mode = ExerciseTrackingMode.entries.firstOrNull {
                        it.name == o.optString("defaultTrackingMode")
                    } ?: ExerciseTrackingMode.SetsReps
                    val bookmarked = id in bookmarkedIds || o.optBoolean("bookmarked", false)
                    add(
                        ExerciseDefinition(
                            id = id,
                            name = name,
                            category = o.optString("category", "Strength · ${resolvedPrimary.first()}"),
                            muscles = (resolvedPrimary + resolvedSecondary).distinct(),
                            equipment = o.optString("equipment", "Bodyweight"),
                            pbWeightKg = 0.0,
                            pbReps = 0,
                            pbDate = "—",
                            formCues = cues,
                            primaryMuscles = resolvedPrimary,
                            secondaryMuscles = resolvedSecondary,
                            difficulty = o.optString("difficulty", "Intermediate"),
                            defaultTrackingMode = mode,
                            defaultSetsOrRounds = o.optInt("defaultSetsOrRounds", 3).coerceIn(1, 20),
                            defaultRepsOrSeconds = o.optInt(
                                "defaultRepsOrSeconds",
                                if (mode == ExerciseTrackingMode.TimeBased) 45 else 12,
                            ).coerceIn(1, 7200),
                            defaultWeightKg = o.optDouble("defaultWeightKg", 0.0).coerceIn(0.0, 300.0),
                            defaultRestSeconds = o.optInt("defaultRestSeconds", 60).coerceIn(0, 300),
                            iconKey = o.optString("iconKey", "fitness_center"),
                            bookmarked = bookmarked,
                            isCustom = true,
                        ),
                    )
                }
            }
        } else {
            emptyList()
        }
        val library = (
            base.exerciseLibrary.map { it.copy(bookmarked = it.id in bookmarkedIds) } +
                decodedCustomExercises
            ).sortedBy { it.name.lowercase() }
        val libraryById = library.associateBy { it.id }

        val pbsObj = root.optJSONObject("exercisePbs")
        val exercisePbs = buildMap<String, ExercisePersonalBest> {
            if (pbsObj != null) {
                val keys = pbsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val o = pbsObj.optJSONObject(key) ?: continue
                    put(
                        key,
                        ExercisePersonalBest(
                            weightKg = o.optDouble("weightKg", 0.0),
                            reps = o.optInt("reps", 0),
                            dateLabel = o.optString("dateLabel", "—"),
                            trackingMode = ExerciseTrackingMode.entries.firstOrNull {
                                it.name == o.optString("trackingMode")
                            } ?: base.exerciseById(key)?.defaultTrackingMode ?: ExerciseTrackingMode.SetsReps,
                        ),
                    )
                }
            }
        }

        val lastSessionsObj = root.optJSONObject("lastExerciseSessions")
        val lastExerciseSessions = buildMap<String, ExerciseLastSession> {
            if (lastSessionsObj != null) {
                val keys = lastSessionsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val o = lastSessionsObj.optJSONObject(key) ?: continue
                    put(
                        key,
                        ExerciseLastSession(
                            weightKg = o.optDouble("weightKg", 0.0),
                            repsOrSeconds = o.optInt("repsOrSeconds", 0),
                            setsCompleted = o.optInt("setsCompleted", 1),
                            targetSets = o.optInt("targetSets", 1),
                            targetReps = o.optInt("targetReps", 1),
                            dateIso = o.optString("dateIso", ""),
                            allSetsMetTarget = o.optBoolean("allSetsMetTarget", true),
                        ),
                    )
                }
            }
        }

        val notesObj = root.optJSONObject("exerciseNotes")
        val exerciseNotes = buildMap<String, String> {
            if (notesObj != null) {
                val keys = notesObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val clean = notesObj.optString(key, "").trim().take(200)
                    if (clean.isNotBlank()) put(key, clean)
                }
            }
        }

        val exHistObj = root.optJSONObject("exerciseHistory")
        val exerciseHistory = buildMap<String, List<ExerciseSessionPoint>> {
            if (exHistObj != null) {
                val keys = exHistObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val arr = exHistObj.optJSONArray(key) ?: continue
                    val list = buildList {
                        for (i in 0 until arr.length()) {
                            val o = arr.optJSONObject(i) ?: continue
                            val dIso = o.optString("dateIso", "").takeIf { it.isNotBlank() } ?: continue
                            val reps = o.optInt("repsOrSeconds", 0)
                            if (reps <= 0) continue
                            add(
                                ExerciseSessionPoint(
                                    dateIso = dIso,
                                    weightKg = o.optDouble("weightKg", 0.0).coerceAtLeast(0.0),
                                    repsOrSeconds = reps,
                                    trackingMode = ExerciseTrackingMode.entries.firstOrNull {
                                        it.name == o.optString("trackingMode")
                                    } ?: ExerciseTrackingMode.SetsReps,
                                ),
                            )
                        }
                    }.sortedBy { it.dateIso }.takeLast(24)
                    if (list.isNotEmpty()) put(key, list)
                }
            }
        }

        val routinesArr = root.optJSONArray("routines")
        val routines = if (routinesArr != null) {
            buildList {
                for (i in 0 until routinesArr.length()) {
                    val o = routinesArr.optJSONObject(i) ?: continue
                    val id = o.optString("id", "").takeIf { it.isNotBlank() } ?: continue
                    val title = o.optString("title", "").takeIf { it.isNotBlank() } ?: continue
                    val exArr = o.optJSONArray("exercises") ?: JSONArray()
                    val refreshedExercises = normalizeSupersetGroups(
                        decodePlannedList(exArr).map { p ->
                            p.copy(iconKey = libraryById[p.exerciseId]?.iconKey ?: p.iconKey)
                        },
                    )
                    add(
                        WorkoutRoutine(
                            id = id,
                            title = title,
                            level = o.optString("level", "Custom Routine"),
                            category = WorkoutCategory.entries.firstOrNull {
                                it.name == o.optString("category")
                            } ?: WorkoutCategory.Strength,
                            durationMinutes = o.optInt("durationMinutes", 20),
                            gear = o.optString("gear", "Bodyweight"),
                            muscles = decodeStringList(o.optJSONArray("muscles")).ifEmpty { listOf("Full Body") },
                            exercises = refreshedExercises,
                            restedLabel = null,
                            iconKey = o.optString("iconKey", "fitness_center"),
                            isCustom = o.optBoolean("isCustom", false),
                        ),
                    )
                }
            }
        } else {
            base.routines
        }

        val splitArr = root.optJSONArray("weeklySplit")
        val weeklySplit = if (splitArr != null && splitArr.length() == 7) {
            decodeWeeklySplitArray(splitArr, libraryById)
        } else {
            base.weeklySplit
        }

        val builtInPresetIds = base.weeklyPresets.map { it.id }.toSet()
        val customPresetsArr = root.optJSONArray("customWeeklyPresets")
        val decodedCustomPresets = if (customPresetsArr != null) {
            buildList {
                for (i in 0 until customPresetsArr.length()) {
                    val o = customPresetsArr.optJSONObject(i) ?: continue
                    val id = o.optString("id").trim()
                    val name = o.optString("name").trim()
                    val daysArr = o.optJSONArray("days") ?: continue
                    if (id.isEmpty() || name.isEmpty() || id in builtInPresetIds || daysArr.length() != 7) continue
                    val days = decodeWeeklySplitArray(daysArr, libraryById)
                    val activeDays = days.count { !it.isRecoveryOrRest }
                    add(
                        WeeklyPlanPreset(
                            id = id,
                            name = name,
                            description = o.optString("description").trim().ifEmpty { "$activeDays training days" },
                            days = days,
                            isCustom = true,
                        ),
                    )
                }
            }
        } else {
            emptyList()
        }
        val weeklyPresets = decodedCustomPresets + base.weeklyPresets
        val rawActivePresetId = root.optString("activeWeeklyPresetId").takeIf { it.isNotBlank() }
        val activeWeeklyPresetId = rawActivePresetId?.takeIf { id -> weeklyPresets.any { it.id == id } }
            ?: base.activeWeeklyPresetId.takeIf { weeklySplit == base.weeklySplit }

        val histArr = root.optJSONArray("history")
        val history = if (histArr != null) {
            buildList {
                for (i in 0 until histArr.length()) {
                    val o = histArr.getJSONObject(i)
                    val exSetsObj = o.optJSONObject("exerciseSets")
                    val exSetsMap = if (exSetsObj != null) {
                        buildMap {
                            val keys = exSetsObj.keys()
                            while (keys.hasNext()) {
                                val k = keys.next()
                                put(k, exSetsObj.optInt(k, 0))
                            }
                        }
                    } else {
                        emptyMap()
                    }
                    val decodedMuscles = decodeStringList(o.optJSONArray("muscles"))
                    val decodedTitle = o.getString("title")
                    val decodedCategory = WorkoutCategory.entries.firstOrNull {
                        it.name == o.optString("category")
                    } ?: inferWorkoutCategory(decodedTitle, decodedMuscles)
                    add(
                        CompletedWorkoutLog(
                            id = o.getString("id"),
                            dateIso = o.optString("dateIso", todayIso).ifBlank { todayIso },
                            dayBadge = o.getString("dayBadge"),
                            title = decodedTitle,
                            durationMinutes = o.optInt("durationMinutes", 20),
                            setsCompleted = o.optInt("setsCompleted", 0),
                            calories = o.optInt("calories", 0),
                            muscles = decodedMuscles,
                            exerciseSets = exSetsMap,
                            category = decodedCategory,
                            totalVolumeKg = o.optDouble("totalVolumeKg", 0.0).coerceAtLeast(0.0),
                            mood = PostWorkoutMood.entries.firstOrNull {
                                it.name == o.optString("mood")
                            },
                        ),
                    )
                }
            }.sortedByDescending { it.dateIso }
        } else {
            base.history
        }

        val targetsArr = root.optJSONArray("muscleTargets")
        val muscleTargets = if (targetsArr != null && targetsArr.length() > 0) {
            buildList {
                for (i in 0 until targetsArr.length()) {
                    val o = targetsArr.getJSONObject(i)
                    add(
                        MuscleTargetProgress(
                            id = o.getString("id"),
                            muscle = o.getString("muscle"),
                            completedSets = o.optInt("completedSets", 0),
                            targetSets = o.optInt("targetSets", 8),
                        ),
                    )
                }
            }
        } else {
            base.muscleTargets
        }

        val sObj = root.optJSONObject("sleep")
        val sleep = if (sObj != null) {
            val wArr = sObj.optJSONArray("weeklyMinutes")
            val wList = if (wArr != null && wArr.length() == 7) {
                List(7) { wArr.getInt(it) }
            } else {
                base.sleep.weeklyMinutes
            }
            val logsArr = sObj.optJSONArray("logs")
            val decodedLogs = if (logsArr != null) {
                buildList {
                    for (i in 0 until logsArr.length()) {
                        val o = logsArr.getJSONObject(i)
                        val dIso = o.optString("dateIso").takeIf { it.isNotBlank() } ?: continue
                        add(
                            SleepLogEntry(
                                dateIso = dIso,
                                durationMinutes = o.optInt("durationMinutes", 420),
                                score = o.optInt("score", 80),
                                bedtime = o.optString("bedtime", "11:00 PM"),
                                wakeTime = o.optString("wakeTime", "6:30 AM"),
                                deepPct = o.optInt("deepPct", 0),
                                remPct = o.optInt("remPct", 0),
                                lightPct = o.optInt("lightPct", 0),
                                awakePct = o.optInt("awakePct", 0),
                            ),
                        )
                    }
                }.sortedByDescending { it.dateIso }
            } else {
                val legacyDur = sObj.optInt("durationMinutes", 0)
                if (legacyDur > 0) {
                    needsMigration = true
                    listOf(
                        SleepLogEntry(
                            dateIso = todayIso,
                            durationMinutes = legacyDur,
                            score = sObj.optInt("score", 80),
                            bedtime = sObj.optString("bedtime", "11:00 PM"),
                            wakeTime = sObj.optString("wakeTime", "6:30 AM"),
                        ),
                    )
                } else {
                    emptyList()
                }
            }
            base.sleep.copy(
                durationMinutes = sObj.optInt("durationMinutes", base.sleep.durationMinutes),
                score = sObj.optInt("score", base.sleep.score),
                bedtime = sObj.optString("bedtime", base.sleep.bedtime),
                wakeTime = sObj.optString("wakeTime", base.sleep.wakeTime),
                targetMinutes = sObj.optInt("targetMinutes", base.sleep.targetMinutes),
                windDownTime = sObj.optString("windDownTime", base.sleep.windDownTime),
                weeklyMinutes = wList,
                logs = decodedLogs,
                currentDateIso = todayIso,
            )
        } else {
            base.sleep
        }

        val customCatalogArr = root.optJSONArray("customFoodCatalog")
        val builtInFoodIds = initialFoodCatalog.map { it.id }.toSet()
        val customFoods = if (customCatalogArr != null) {
            buildList {
                for (i in 0 until customCatalogArr.length()) {
                    val o = customCatalogArr.getJSONObject(i)
                    val id = o.getString("id")
                    if (id in builtInFoodIds) continue
                    val mealNames = decodeStringList(o.optJSONArray("suggestedMeals"))
                    val meals = mealNames.mapNotNull { name ->
                        MealType.entries.firstOrNull { it.name == name }
                    }.ifEmpty { MealType.entries }
                    add(
                        FoodCatalogItem(
                            id = id,
                            name = o.getString("name"),
                            servingLabel = o.optString("servingLabel", "1 serving"),
                            servingGrams = o.optInt("servingGrams", 100).coerceAtLeast(1),
                            caloriesPerServing = o.optInt("caloriesPerServing", 200).coerceAtLeast(0),
                            proteinG = o.optInt("proteinG", 10).coerceAtLeast(0),
                            carbsG = o.optInt("carbsG", 20).coerceAtLeast(0),
                            fatG = o.optInt("fatG", 8).coerceAtLeast(0),
                            suggestedMeals = meals,
                        ),
                    )
                }
            }
        } else {
            emptyList()
        }

        val foodArr = root.optJSONArray("foodEntries")
        val foodEntries = if (foodArr != null) {
            buildList {
                for (i in 0 until foodArr.length()) {
                    val o = foodArr.getJSONObject(i)
                    val rawDate = o.optString("dateIso")
                    val entryDate = if (rawDate.isNotBlank()) {
                        rawDate
                    } else {
                        needsMigration = true
                        todayIso
                    }
                    add(
                        LoggedFoodEntry(
                            id = o.getString("id"),
                            dateIso = entryDate,
                            mealType = MealType.entries.firstOrNull {
                                it.name == o.optString("mealType")
                            } ?: MealType.Breakfast,
                            name = o.getString("name"),
                            servings = o.optDouble("servings", 1.0).coerceAtLeast(0.005),
                            servingLabel = o.optString("servingLabel", "1 serving"),
                            gramsLogged = if (o.has("gramsLogged")) o.optInt("gramsLogged") else null,
                            calories = o.optInt("calories", 150).coerceAtLeast(0),
                            proteinG = o.optInt("proteinG", 10).coerceAtLeast(0),
                            carbsG = o.optInt("carbsG", 15).coerceAtLeast(0),
                            fatG = o.optInt("fatG", 5).coerceAtLeast(0),
                        ),
                    )
                }
            }
        } else {
            base.food.entries
        }

        val waterArr = root.optJSONArray("waterEntries")
        val waterEntries = if (waterArr != null) {
            buildList {
                for (i in 0 until waterArr.length()) {
                    val o = waterArr.getJSONObject(i)
                    val rawDate = o.optString("dateIso")
                    val entryDate = if (rawDate.isNotBlank()) {
                        rawDate
                    } else {
                        needsMigration = true
                        todayIso
                    }
                    add(
                        WaterLogEntry(
                            id = o.getString("id"),
                            dateIso = entryDate,
                            amountMl = o.optInt("amountMl", 250).coerceIn(1, 5000),
                            timeLabel = o.optString("timeLabel", "Today"),
                        ),
                    )
                }
            }
        } else {
            base.hydration.entries
        }

        val decodedSteps = decodeStepsState(root.optJSONObject("steps"), todayIso)

        val wArr = root.optJSONArray("weightHistory")
        val decodedWeightHistory = if (wArr != null) {
            buildList {
                for (i in 0 until wArr.length()) {
                    val o = wArr.optJSONObject(i) ?: continue
                    val dIso = o.optString("dateIso").takeIf { it.isNotBlank() } ?: continue
                    val weightKg = o.optDouble("weightKg", Double.NaN)
                    if (weightKg.isNaN() || weightKg <= 0.0) continue
                    add(
                        WeightLogEntry(
                            dateIso = dIso,
                            weightKg = weightKg,
                        ),
                    )
                }
            }.sortedBy { it.dateIso }
        } else {
            emptyList()
        }

        val bmArr = root.optJSONArray("bodyMeasurements")
        val decodedBodyMeasurements = if (bmArr != null) {
            buildList {
                for (i in 0 until bmArr.length()) {
                    val o = bmArr.optJSONObject(i) ?: continue
                    val dIso = o.optString("dateIso", "").takeIf { it.isNotBlank() } ?: continue
                    fun optPosDouble(key: String): Double? =
                        if (o.has(key)) o.optDouble(key).takeIf { !it.isNaN() && it > 0.0 }?.coerceIn(20.0, 220.0) else null
                    val entry = BodyMeasurementEntry(
                        dateIso = dIso,
                        waistCm = optPosDouble("waistCm"),
                        chestCm = optPosDouble("chestCm"),
                        armsCm = optPosDouble("armsCm"),
                        thighsCm = optPosDouble("thighsCm"),
                        hipsCm = optPosDouble("hipsCm"),
                    )
                    if (entry.hasAnyValue) add(entry)
                }
            }.sortedBy { it.dateIso }.takeLast(365)
        } else {
            emptyList()
        }

        val mObj = root.optJSONObject("meditation")
        val meditation = if (mObj != null) {
            val recentArr = mObj.optJSONArray("recentLogs")
            val decodedRecent = if (recentArr != null) {
                buildList {
                    for (i in 0 until recentArr.length()) {
                        val o = recentArr.optJSONObject(i) ?: continue
                        val dIso = o.optString("dateIso").takeIf { it.isNotBlank() } ?: continue
                        add(
                            MeditationLogEntry(
                                dateIso = dIso,
                                durationMinutes = o.optInt("durationMinutes", 10).coerceIn(1, 120),
                                focus = MeditationFocus.entries.firstOrNull {
                                    it.name == o.optString("focus")
                                } ?: MeditationFocus.Breathwork,
                            ),
                        )
                    }
                }
            } else {
                emptyList()
            }
            MeditationState(
                streakDays = mObj.optInt("streakDays", base.meditation.streakDays),
                totalSessionsLogged = mObj.optInt("totalSessionsLogged", base.meditation.totalSessionsLogged),
                selectedDurationMinutes = mObj.optInt("selectedDurationMinutes", base.meditation.selectedDurationMinutes),
                selectedFocus = MeditationFocus.entries.firstOrNull {
                    it.name == mObj.optString("selectedFocus")
                } ?: base.meditation.selectedFocus,
                lastSessionDateIso = mObj.optString("lastSessionDateIso").takeIf { it.isNotBlank() },
                recentLogs = decodedRecent,
            )
        } else {
            base.meditation
        }

        val cObj = root.optJSONObject("cardioFitness")
        val cardioFitness = if (cObj != null) {
            CardioFitnessSnapshot(
                vo2Max = if (cObj.has("vo2Max")) cObj.optDouble("vo2Max").takeIf { !it.isNaN() && it > 0.0 } else null,
                vo2DateIso = cObj.optString("vo2DateIso").takeIf { it.isNotBlank() },
                restingHeartRateBpm = if (cObj.has("restingHeartRateBpm")) {
                    cObj.optInt("restingHeartRateBpm").takeIf { it in 25..220 }
                } else {
                    null
                },
                restingHrDateIso = cObj.optString("restingHrDateIso").takeIf { it.isNotBlank() },
            )
        } else {
            CardioFitnessSnapshot()
        }

        val savedMealsArr = root.optJSONArray("savedMeals")
        val decodedSavedMeals = if (savedMealsArr != null) {
            buildList {
                for (i in 0 until savedMealsArr.length()) {
                    val o = savedMealsArr.optJSONObject(i) ?: continue
                    val name = o.optString("name", "").trim().take(60)
                    if (name.isBlank()) continue
                    val id = o.optString("id", "").ifBlank { "meal_${UUID.randomUUID()}" }
                    val mealType = MealType.entries.firstOrNull {
                        it.name == o.optString("defaultMealType")
                    } ?: MealType.Breakfast
                    val itemsArr = o.optJSONArray("items") ?: continue
                    val items = buildList {
                        for (j in 0 until itemsArr.length()) {
                            val io = itemsArr.optJSONObject(j) ?: continue
                            val itemName = io.optString("name", "").trim()
                            if (itemName.isBlank()) continue
                            add(
                                SavedMealItem(
                                    name = itemName,
                                    servings = io.optDouble("servings", 1.0).coerceAtLeast(0.05),
                                    servingLabel = io.optString("servingLabel", "serving"),
                                    gramsLogged = if (io.has("gramsLogged")) io.optInt("gramsLogged") else null,
                                    calories = io.optInt("calories", 0).coerceAtLeast(0),
                                    proteinG = io.optInt("proteinG", 0).coerceAtLeast(0),
                                    carbsG = io.optInt("carbsG", 0).coerceAtLeast(0),
                                    fatG = io.optInt("fatG", 0).coerceAtLeast(0),
                                ),
                            )
                        }
                    }
                    if (items.isNotEmpty()) {
                        add(
                            SavedMealCombo(
                                id = id,
                                name = name,
                                defaultMealType = mealType,
                                items = items,
                            ),
                        )
                    }
                }
            }
        } else {
            emptyList()
        }

        val fgObj = root.optJSONObject("foodGoals")
        val decodedFood = base.food.copy(
            calorieGoal = (fgObj?.optInt("calorieGoal", base.food.calorieGoal) ?: base.food.calorieGoal).coerceIn(800, 8000),
            proteinGoalG = (fgObj?.optInt("proteinGoalG", base.food.proteinGoalG) ?: base.food.proteinGoalG).coerceIn(20, 400),
            carbsGoalG = (fgObj?.optInt("carbsGoalG", base.food.carbsGoalG) ?: base.food.carbsGoalG).coerceIn(0, 800),
            fatGoalG = (fgObj?.optInt("fatGoalG", base.food.fatGoalG) ?: base.food.fatGoalG).coerceIn(10, 300),
            entries = foodEntries,
            catalog = customFoods + base.food.catalog,
            savedMeals = decodedSavedMeals,
            currentDateIso = todayIso,
        )
        val decodedHydration = base.hydration.copy(
            goalMl = root.optInt("hydrationGoalMl", base.hydration.goalMl).coerceIn(500, 10000),
            entries = waterEntries,
            currentDateIso = todayIso,
        )

        val state = base.copy(
            currentDateIso = todayIso,
            userName = root.optString("userName", base.userName).ifBlank { base.userName },
            totalLifetimeWorkouts = root.optInt("totalLifetimeWorkouts", base.totalLifetimeWorkouts).coerceAtLeast(history.size),
            streakDays = root.optInt("streakDays", base.streakDays),
            lastWorkoutDateIso = root.optString("lastWorkoutDateIso").takeIf { it.isNotBlank() },
            bodyWeightKg = root.optDouble("bodyWeightKg", base.bodyWeightKg)
                .takeIf { !it.isNaN() }
                ?.coerceIn(30.0, 250.0)
                ?: base.bodyWeightKg,
            heightCm = root.optInt("heightCm", base.heightCm).coerceIn(120, 230),
            ageYears = computeAgeFromBirthday(
                birthdayIso = root.optString("birthdayIso").takeIf { it.isNotBlank() },
                fallbackAge = root.optInt("ageYears", base.ageYears),
                today = runCatching { LocalDate.parse(todayIso) }.getOrElse { LocalDate.now() },
            ),
            birthdayIso = root.optString("birthdayIso").takeIf {
                it.isNotBlank() && runCatching { LocalDate.parse(it) }.isSuccess
            },
            targetWeightKg = root.optDouble("targetWeightKg", base.targetWeightKg).coerceIn(35.0, 200.0),
            experienceLevel = ExperienceLevel.entries.firstOrNull {
                it.name == root.optString("experienceLevel")
            } ?: base.experienceLevel,
            routines = routines,
            exerciseLibrary = library,
            exercisePbs = exercisePbs,
            lastExerciseSessions = lastExerciseSessions,
            exerciseNotes = exerciseNotes,
            exerciseHistory = exerciseHistory,
            weeklySplit = weeklySplit,
            weeklyPresets = weeklyPresets,
            activeWeeklyPresetId = activeWeeklyPresetId,
            history = history,
            muscleTargets = muscleTargets,
            sleep = sleep,
            food = decodedFood,
            hydration = decodedHydration,
            steps = decodedSteps,
            weightHistory = decodedWeightHistory,
            bodyMeasurements = decodedBodyMeasurements,
            meditation = meditation,
            cardioFitness = cardioFitness,
            preferences = prefs,
        )
        return state to needsMigration
    }

    companion object {
        const val KEY_APP_STATE_JSON = "zyqon_app_state_v2"
        private const val KEY_ACTIVE_WORKOUT_DRAFT_JSON = "zyqon_active_workout_draft_v1"
        private const val KEY_PENDING_WIDGET_WATER_JSON = "zyqon_pending_widget_water_v1"
        private const val MAX_DRAFT_AGE_MS = 24L * 60L * 60L * 1000L
        private val storeLock = Any()

        @Volatile
        private var activeStoreRef: WeakReference<ZyqonAppStore>? = null

        internal fun sanitizeRestoredState(
            reconciled: ZyqonAppState,
            todayIso: String,
        ): ZyqonAppState = reconciled.copy(
            routines = reconciled.routines.map { r ->
                r.copy(exercises = normalizeSupersetGroups(r.exercises))
            },
            weeklySplit = reconciled.weeklySplit.map { d ->
                d.copy(exercises = normalizeSupersetGroups(d.exercises))
            },
            steps = reconciled.steps.copy(
                lastRawSensorSteps = null,
                currentDateIso = todayIso,
            ),
            preferences = reconciled.preferences.copy(
                hasCompletedOnboarding = true,
                lastHealthConnectSyncLabel = null,
            ),
        )

        internal fun applyRawStepsToState(
            current: StepsState,
            rawSinceBoot: Int,
            nowDateIso: String,
        ): StepsState {
            val prevRaw = current.lastRawSensorSteps
            val sameDay = current.lastSensorDateIso == null || current.lastSensorDateIso == nowDateIso
            val delta = when {
                prevRaw == null -> 0
                !sameDay -> 0 // Re-baseline on date change so overnight/multi-day steps aren't dumped onto today
                rawSinceBoot < prevRaw -> rawSinceBoot // Device rebooted mid-day
                else -> (rawSinceBoot - prevRaw).coerceIn(0, 100_000)
            }
            val updatedEntries = if (delta > 0) {
                val existing = current.entries.firstOrNull { it.dateIso == nowDateIso }
                    ?: DailyStepsEntry(dateIso = nowDateIso)
                val updated = existing.copy(sensorSteps = (existing.sensorSteps + delta).coerceAtMost(200_000))
                val rest = current.entries.filterNot { it.dateIso == nowDateIso }
                (listOf(updated) + rest).sortedByDescending { it.dateIso }
            } else {
                current.entries
            }
            return current.copy(
                entries = updatedEntries,
                lastRawSensorSteps = rawSinceBoot,
                lastSensorDateIso = nowDateIso,
                currentDateIso = nowDateIso,
            )
        }

        private fun encodeStepsState(steps: StepsState): JSONObject = JSONObject().apply {
            put("dailyGoal", steps.dailyGoal)
            steps.lastRawSensorSteps?.let { put("lastRawSensorSteps", it) }
            steps.lastSensorDateIso?.let { put("lastSensorDateIso", it) }
            put("entries", JSONArray().apply {
                steps.entries.forEach { e ->
                    put(JSONObject().apply {
                        put("dateIso", e.dateIso)
                        put("sensorSteps", e.sensorSteps)
                        put("manualSteps", e.manualSteps)
                        e.healthConnectSteps?.let { put("healthConnectSteps", it) }
                    })
                }
            })
        }

        private fun decodeStepsState(obj: JSONObject?, todayIso: String): StepsState {
            if (obj == null) return StepsState(currentDateIso = todayIso)
            val arr = obj.optJSONArray("entries")
            val entries = if (arr != null) {
                buildList {
                    for (i in 0 until arr.length()) {
                        val e = arr.getJSONObject(i)
                        val date = e.optString("dateIso").takeIf { it.isNotBlank() } ?: continue
                        add(
                            DailyStepsEntry(
                                dateIso = date,
                                sensorSteps = e.optInt("sensorSteps", 0).coerceAtLeast(0),
                                manualSteps = e.optInt("manualSteps", 0).coerceAtLeast(0),
                                healthConnectSteps = if (e.has("healthConnectSteps")) {
                                    e.optInt("healthConnectSteps", 0).coerceAtLeast(0)
                                } else {
                                    null
                                },
                            ),
                        )
                    }
                }.sortedByDescending { it.dateIso }
            } else {
                emptyList()
            }
            return StepsState(
                dailyGoal = obj.optInt("dailyGoal", 8000).coerceIn(2000, 30000),
                entries = entries,
                lastRawSensorSteps = if (obj.has("lastRawSensorSteps")) obj.optInt("lastRawSensorSteps") else null,
                lastSensorDateIso = obj.optString("lastSensorDateIso").takeIf { it.isNotBlank() },
                currentDateIso = todayIso,
            )
        }

        fun applyBackgroundSensorSteps(preferences: SharedPreferences, rawSinceBoot: Int) {
            if (rawSinceBoot < 0) return
            val nowDateIso = LocalDate.now().toString()
            val liveStore = activeStoreRef?.get()?.takeIf { it.usesPreferences(preferences) }
            if (liveStore != null) {
                liveStore.recordRawSensorSteps(rawSinceBoot, nowDateIso)
                return
            }
            synchronized(storeLock) {
                val rawJson = preferences.getString(KEY_APP_STATE_JSON, null) ?: return
                runCatching {
                    val root = JSONObject(rawJson)
                    val currentSteps = decodeStepsState(root.optJSONObject("steps"), nowDateIso)
                    val nextSteps = applyRawStepsToState(currentSteps, rawSinceBoot, nowDateIso)
                    root.put("steps", encodeStepsState(nextSteps))
                    val editor = preferences.edit().putString(KEY_APP_STATE_JSON, root.toString())
                    val existingWidget = decodeWidgetSnapshot(preferences.getString(KEY_WIDGET_SNAPSHOT_JSON, null))
                    val refreshed = refreshSnapshotForTodayFromRawJson(rawJson, existingWidget, nowDateIso)
                        .copy(stepsToday = nextSteps.todaySteps)
                    editor.putString(KEY_WIDGET_SNAPSHOT_JSON, encodeWidgetSnapshot(refreshed).toString())
                    editor.apply()
                }
            }
        }

        fun quickAddWaterFromWidget(
            preferences: SharedPreferences,
            amountMl: Int,
            nowDateIso: String = LocalDate.now().toString(),
        ): ZyqonWidgetSnapshot {
            val cleanAmount = amountMl.coerceIn(25, 3000)
            val liveStore = activeStoreRef?.get()?.takeIf { it.usesPreferences(preferences) }
            if (liveStore != null) {
                liveStore.refreshCurrentDate()
                liveStore.addWater(cleanAmount, nowDateIso)
                val today = runCatching { LocalDate.parse(nowDateIso) }.getOrElse { LocalDate.now() }
                return buildWidgetSnapshot(liveStore.state.value, today)
            }
            val timeLabel = SimpleDateFormat("h:mm a", Locale.US).format(Date())
            val entryObj = JSONObject().apply {
                put("id", "water_${UUID.randomUUID()}")
                put("dateIso", nowDateIso)
                put("amountMl", cleanAmount)
                put("timeLabel", timeLabel)
            }
            synchronized(storeLock) {
                val editor = preferences.edit()
                val rawJson = preferences.getString(KEY_APP_STATE_JSON, null)
                if (rawJson != null) {
                    runCatching {
                        val root = JSONObject(rawJson)
                        val existingWater = root.optJSONArray("waterEntries") ?: JSONArray()
                        val nextWater = JSONArray().apply {
                            put(entryObj)
                            for (i in 0 until existingWater.length()) {
                                put(existingWater.get(i))
                            }
                        }
                        root.put("waterEntries", nextWater)
                        editor.putString(KEY_APP_STATE_JSON, root.toString())
                    }
                } else {
                    val existingPending = runCatching {
                        JSONArray(preferences.getString(KEY_PENDING_WIDGET_WATER_JSON, "[]") ?: "[]")
                    }.getOrElse { JSONArray() }
                    val nextPending = JSONArray().apply {
                        put(entryObj)
                        for (i in 0 until existingPending.length()) {
                            put(existingPending.get(i))
                        }
                    }
                    editor.putString(KEY_PENDING_WIDGET_WATER_JSON, nextPending.toString())
                }
                val existingWidget = decodeWidgetSnapshot(preferences.getString(KEY_WIDGET_SNAPSHOT_JSON, null))
                val updatedWidget = refreshSnapshotForTodayFromRawJson(rawJson, existingWidget, nowDateIso).let { base ->
                    base.copy(waterMl = (base.waterMl + cleanAmount).coerceAtLeast(0))
                }
                editor.putString(KEY_WIDGET_SNAPSHOT_JSON, encodeWidgetSnapshot(updatedWidget).toString())
                editor.apply()
                return updatedWidget
            }
        }
    }
}

private fun buildWeeklyFocusLabel(
    fullName: String,
    exercises: List<PlannedExercise>,
    exerciseLookup: (String) -> ExerciseDefinition?,
    isRest: Boolean,
): String {
    val summary = exercises
        .mapNotNull { exerciseLookup(it.exerciseId) }
        .flatMap { it.primaryMuscles.ifEmpty { it.muscles.take(1) } }
        .distinct()
        .take(2)
        .joinToString(" & ")
        .ifEmpty { if (isRest) "Recovery" else "Full Body" }
    return "$fullName · $summary"
}

internal fun clearWeeklyDayExercisesState(current: ZyqonAppState, dayKey: String): ZyqonAppState =
    current.copy(
        weeklySplit = current.weeklySplit.map { day ->
            if (day.key == dayKey) {
                day.copy(
                    exercises = emptyList(),
                    focusLabel = buildWeeklyFocusLabel(day.fullName, emptyList(), current::exerciseById, isRest = true),
                    durationMinutes = 0,
                    isRecoveryOrRest = true,
                    ctaLabel = "Start Recovery",
                )
            } else {
                day
            }
        },
    )
