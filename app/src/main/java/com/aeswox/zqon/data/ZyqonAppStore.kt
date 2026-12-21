package com.aeswox.zqon.data

import android.content.SharedPreferences
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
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
) {
    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<ZyqonAppState> = _state.asStateFlow()

    private val _activeWorkoutDraft = MutableStateFlow(loadActiveWorkoutDraft())
    val activeWorkoutDraft: StateFlow<ActiveWorkoutDraft?> = _activeWorkoutDraft.asStateFlow()

    private fun updateAndPersist(transform: (ZyqonAppState) -> ZyqonAppState) {
        synchronized(storeLock) {
            _state.update(transform)
            persistStateLocked(_state.value)
        }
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
        synchronized(storeLock) {
            val current = _state.value
            if (current.currentDateIso == todayIso) return
            val reconciled = reconcileDerivedFields(current, todayIso)
            _state.value = reconciled
            persistStateLocked(reconciled)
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

            val selectedPreset = result.selectedPresetId?.let { id ->
                current.weeklyPresets.firstOrNull { it.id == id }
            }
            val integratedPreset = selectedPreset?.let { preset ->
                OnboardingLogic.integrateMartialArtsIntoPreset(
                    preset = preset,
                    selectedArts = result.selectedMartialArts,
                    gymAccess = result.gymAccessMode,
                    ownedEquipment = result.ownedEquipment,
                    goals = result.goals,
                    exerciseLibrary = current.exerciseLibrary,
                    experience = result.experienceLevel,
                )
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
                val perMuscle = OnboardingLogic.recommendedWeeklySetsForExperience(result.experienceLevel)
                current.muscleTargets.map { it.copy(targetSets = perMuscle) }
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
                    goalPace = result.goalPace,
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
        synchronized(storeLock) {
            val current = _state.value
            val trimmedName = exercise.name.trim()
            if (trimmedName.isEmpty()) return false
            val duplicate = ZyqonMuscleCatalog.findDuplicateExercises(current.exerciseLibrary, trimmedName)
            if (duplicate.exactMatch != null) return false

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
            return true
        }
    }

    fun updateCustomExercise(updated: ExerciseDefinition): Boolean {
        synchronized(storeLock) {
            val current = _state.value
            val existing = current.exerciseLibrary.firstOrNull { it.id == updated.id && it.isCustom }
                ?: return false
            val trimmedName = updated.name.trim()
            if (trimmedName.isEmpty()) return false
            val duplicate = ZyqonMuscleCatalog.findDuplicateExercises(
                current.exerciseLibrary.filterNot { it.id == updated.id },
                trimmedName,
            )
            if (duplicate.exactMatch != null) return false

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
            return true
        }
    }

    fun deleteCustomExercise(exerciseId: String): Boolean {
        synchronized(storeLock) {
            val current = _state.value
            val updatedLibrary = current.exerciseLibrary.filterNot { it.id == exerciseId && it.isCustom }
            if (updatedLibrary.size == current.exerciseLibrary.size) return false
            val next = current.copy(exerciseLibrary = updatedLibrary)
            _state.value = next
            persistStateLocked(next)
            return true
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
        return ActiveWorkoutDraft(
            routineTitle = o.optString("routineTitle", "Workout"),
            muscles = decodeStringList(o.optJSONArray("muscles")),
            exercises = exercises,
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
        )
    }

    fun saveRoutine(routine: WorkoutRoutine) {
        updateAndPersist { current ->
            val exists = current.routines.any { it.id == routine.id }
            val updatedRoutines = if (exists) {
                current.routines.map { if (it.id == routine.id) routine else it }
            } else {
                listOf(routine) + current.routines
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
                        val derivedMuscles = updatedExercises
                            .mapNotNull { current.exerciseById(it.exerciseId) }
                            .flatMap { it.primaryMuscles.ifEmpty { it.muscles.take(1) } }
                            .distinct()
                            .ifEmpty { routine.muscles }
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
                        day.copy(
                            exercises = updated,
                            focusLabel = buildFocusLabel(day.fullName, updated, current::exerciseById, isRest = false),
                            durationMinutes = estimateRoutineDurationMinutes(updated),
                            isRecoveryOrRest = false,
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
                        val updated = day.exercises.map { ex ->
                            if (ex.id == updatedPlanned.id) updatedPlanned else ex
                        }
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
                        day.copy(exercises = mutable)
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
                        val updated = day.exercises.filterNot { it.id == plannedId }
                        day.copy(
                            exercises = updated,
                            focusLabel = buildFocusLabel(day.fullName, updated, current::exerciseById, day.isRecoveryOrRest),
                            durationMinutes = estimateRoutineDurationMinutes(updated),
                        )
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
        synchronized(storeLock) {
            val trimmedName = name.trim()
            if (trimmedName.isEmpty()) return null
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
            return created
        }
    }

    fun updateWeeklyPreset(
        presetId: String,
        name: String? = null,
        description: String? = null,
    ): Boolean {
        synchronized(storeLock) {
            val current = _state.value
            val existing = current.weeklyPresets.firstOrNull { it.id == presetId && it.isCustom }
                ?: return false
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
            return true
        }
    }

    fun applyWeeklyPreset(
        presetId: String,
        syncWeeklyGoal: Boolean = false,
    ): Boolean {
        synchronized(storeLock) {
            val current = _state.value
            val preset = current.weeklyPresets.firstOrNull { it.id == presetId } ?: return false
            val todayIso = LocalDate.now().toString()
            val resolvedPreset = if (!preset.isCustom && current.preferences.selectedMartialArts.isNotEmpty()) {
                OnboardingLogic.integrateMartialArtsIntoPreset(
                    preset = preset,
                    selectedArts = current.preferences.selectedMartialArts,
                    gymAccess = current.preferences.gymAccessMode,
                    ownedEquipment = current.preferences.ownedEquipment,
                    goals = current.preferences.onboardingGoals,
                    exerciseLibrary = current.exerciseLibrary,
                    experience = current.experienceLevel,
                )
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
            return true
        }
    }

    fun deleteWeeklyPreset(presetId: String): Boolean {
        synchronized(storeLock) {
            val current = _state.value
            val updatedPresets = current.weeklyPresets.filterNot { it.id == presetId && it.isCustom }
            if (updatedPresets.size == current.weeklyPresets.size) return false
            val next = current.copy(
                weeklyPresets = updatedPresets,
                activeWeeklyPresetId = current.activeWeeklyPresetId?.takeUnless { it == presetId },
            )
            _state.value = next
            persistStateLocked(next)
            return true
        }
    }

    fun recordCompletedWorkout(
        summary: CompletedWorkoutLog,
        performances: List<LoggedExercisePerformance> = emptyList(),
    ) {
        val today = LocalDate.now()
        val todayIso = today.toString()
        val dateLabel = today.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))

        updateAndPersist { current ->
            val updatedPbs = current.exercisePbs.toMutableMap()
            performances.forEach { perf ->
                if (perf.maxRepsOrSeconds <= 0) return@forEach
                val prev = updatedPbs[perf.exerciseId]
                val isNewBest = if (prev == null) {
                    true
                } else if (perf.trackingMode == ExerciseTrackingMode.TimeBased) {
                    perf.maxRepsOrSeconds > prev.reps
                } else {
                    perf.maxWeightKg > prev.weightKg ||
                        (perf.maxWeightKg == prev.weightKg && perf.maxRepsOrSeconds > prev.reps)
                }
                if (isNewBest) {
                    updatedPbs[perf.exerciseId] = ExercisePersonalBest(
                        weightKg = perf.maxWeightKg,
                        reps = perf.maxRepsOrSeconds,
                        dateLabel = dateLabel,
                    )
                }
            }

            val updatedHistory = (listOf(summary) + current.history)
                .sortedByDescending { it.dateIso }
            reconcileDerivedFields(
                current.copy(
                    totalLifetimeWorkouts = current.totalLifetimeWorkouts + 1,
                    history = updatedHistory,
                    exercisePbs = updatedPbs,
                ),
                todayIso,
            )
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
            val updatedHistory = current.history.filterNot { it.id == logId }
            val nextLifetime = (current.totalLifetimeWorkouts - 1).coerceAtLeast(updatedHistory.size)
            reconcileDerivedFields(
                current.copy(
                    totalLifetimeWorkouts = nextLifetime,
                    history = updatedHistory,
                ),
                todayIso,
            )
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
        val cleanScore = score.coerceIn(40, 100)
        updateAndPersist { current ->
            val filtered = current.sleep.logs.filterNot { it.dateIso == dateIso }
            val updatedLogs = (filtered + SleepLogEntry(dateIso, cleanDur, cleanScore, bedtime, wakeTime))
                .sortedByDescending { it.dateIso }
            val latest = updatedLogs.firstOrNull()
            val today = runCatching { LocalDate.parse(todayIso) }.getOrElse { LocalDate.now() }
            val weekly = computeWeeklySleepMinutes(updatedLogs, today)
            current.copy(
                sleep = current.sleep.copy(
                    durationMinutes = latest?.durationMinutes ?: cleanDur,
                    score = latest?.score ?: cleanScore,
                    bedtime = latest?.bedtime ?: bedtime,
                    wakeTime = latest?.wakeTime ?: wakeTime,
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
    ) {
        val factor = servings.coerceAtLeast(0.05)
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
            val updatedCatalog = if (current.food.catalog.none { it.id == item.id }) {
                listOf(item) + current.food.catalog
            } else {
                current.food.catalog
            }
            current.copy(
                food = current.food.copy(
                    entries = listOf(entry) + current.food.entries,
                    catalog = updatedCatalog,
                ),
            )
        }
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
                                servings = servings.coerceAtLeast(0.05),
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
    ) {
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
            current.copy(
                food = current.food.copy(
                    entries = duplicates + current.food.entries,
                ),
            )
        }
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

    fun recordRawSensorSteps(
        rawSinceBoot: Int,
        nowDateIso: String = LocalDate.now().toString(),
    ) {
        if (rawSinceBoot < 0) return
        updateAndPersist { current ->
            val updatedSteps = applyRawStepsToState(current.steps, rawSinceBoot, nowDateIso)
            current.copy(
                currentDateIso = nowDateIso,
                steps = updatedSteps,
            )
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

    fun importRawStateJson(rawJson: String): Result<String> = synchronized(storeLock) {
        runCatching {
            val todayIso = LocalDate.now().toString()
            val fallbackPrefs = _state.value.preferences
            val (decoded, _) = decodeState(JSONObject(rawJson), fallbackPrefs, todayIso)
            val reconciled = reconcileDerivedFields(decoded, todayIso).let { restored ->
                restored.copy(
                    preferences = restored.preferences.copy(hasCompletedOnboarding = true),
                )
            }
            _state.value = reconciled
            persistStateLocked(reconciled)
            "Restored ${reconciled.history.size} workouts & ${reconciled.routines.size} routines"
        }
    }

    fun resetAllData() {
        synchronized(storeLock) {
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
                .putBoolean("pref_onboarding_completed", false)
                .apply()
            persistStateLocked(fresh)
        }
    }

    private fun buildFocusLabel(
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

        return state.copy(
            currentDateIso = todayIso,
            ageYears = resolvedAge,
            streakDays = streak,
            lastWorkoutDateIso = lastDateIso,
            muscleTargets = updatedTargets,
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
        val raw = preferences.getString(KEY_APP_STATE_JSON, null)
            ?: return ZyqonInitialData.createDefaultState(initialCatalog, initialFoodCatalog, fallbackPrefs)
        return runCatching {
            val todayIso = LocalDate.now().toString()
            val (decoded, needsMigration) = decodeState(JSONObject(raw), fallbackPrefs, todayIso)
            val reconciled = reconcileDerivedFields(decoded, todayIso)
            if (needsMigration) {
                persistStateLocked(reconciled)
            }
            reconciled
        }.getOrElse {
            ZyqonInitialData.createDefaultState(initialCatalog, initialFoodCatalog, fallbackPrefs)
        }
    }

    private fun persistStateLocked(state: ZyqonAppState) {
        val json = runCatching { encodeState(state).toString() }.getOrNull() ?: return
        preferences.edit()
            .putString(KEY_APP_STATE_JSON, json)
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
                put("workoutReminders", state.preferences.workoutReminders)
                put("weeklySummaryNotifications", state.preferences.weeklySummaryNotifications)
                put("reminderHour", state.preferences.reminderHour)
                put("reminderMinute", state.preferences.reminderMinute)
                put("hydrationReminders", state.preferences.hydrationReminders)
                put("hydrationIntervalHours", state.preferences.hydrationIntervalHours)
                put("weeklyGoal", state.preferences.weeklyGoal)
                put("hasCompletedOnboarding", state.preferences.hasCompletedOnboarding)
                put("trainingFocus", state.preferences.trainingFocus.name)
                put("trainingPhase", state.preferences.trainingPhase.name)
                put("athleteGender", state.preferences.athleteGender.name)
                put("bodyVisualStyle", state.preferences.bodyVisualStyle.name)
                put("onboardingGoals", JSONArray(state.preferences.onboardingGoals.map { it.name }))
                put("gymAccessMode", state.preferences.gymAccessMode.name)
                put("ownedEquipment", JSONArray(state.preferences.ownedEquipment.toList().sorted()))
                put("selectedMartialArts", JSONArray(state.preferences.selectedMartialArts.map { it.name }.sorted()))
                put("goalPace", state.preferences.goalPace.name)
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
                        },
                    )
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
            val o = arr.getJSONObject(i)
            val refreshedExercises = decodePlannedList(o.getJSONArray("exercises")).map { p ->
                p.copy(iconKey = libraryById[p.exerciseId]?.iconKey ?: p.iconKey)
            }
            add(
                WeeklySplitDay(
                    key = o.getString("key"),
                    shortLabel = o.getString("shortLabel"),
                    fullName = o.getString("fullName"),
                    focusLabel = o.getString("focusLabel"),
                    title = o.getString("title"),
                    durationMinutes = o.optInt("durationMinutes", 30),
                    ctaLabel = o.getString("ctaLabel"),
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
            })
        }
    }

    private fun decodePlannedList(arr: JSONArray): List<PlannedExercise> = buildList {
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            add(
                PlannedExercise(
                    id = o.getString("id"),
                    exerciseId = o.getString("exerciseId"),
                    name = o.getString("name"),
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
        var needsMigration = false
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
                defaultRestSeconds = pObj.optInt("defaultRestSeconds", 60),
                healthSync = pObj.optBoolean("healthSync", fallbackPrefs.healthSync),
                healthConnectReadEnabled = pObj.optBoolean("healthConnectReadEnabled", true),
                healthConnectWriteEnabled = pObj.optBoolean("healthConnectWriteEnabled", true),
                lastHealthConnectSyncLabel = pObj.optString("lastHealthConnectSyncLabel").takeIf { it.isNotBlank() },
                workoutReminders = pObj.optBoolean("workoutReminders", true),
                weeklySummaryNotifications = pObj.optBoolean("weeklySummaryNotifications", true),
                reminderHour = pObj.optInt("reminderHour", 18).coerceIn(0, 23),
                reminderMinute = pObj.optInt("reminderMinute", 0).coerceIn(0, 59),
                hydrationReminders = pObj.optBoolean("hydrationReminders", false),
                hydrationIntervalHours = pObj.optInt("hydrationIntervalHours", 2).coerceIn(1, 6),
                weeklyGoal = pObj.optInt("weeklyGoal", fallbackPrefs.weeklyGoal),
                hasCompletedOnboarding = pObj.optBoolean("hasCompletedOnboarding", fallbackPrefs.hasCompletedOnboarding),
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
                goalPace = GoalPace.entries.firstOrNull {
                    it.name == pObj.optString("goalPace")
                } ?: fallbackPrefs.goalPace,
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
                        ),
                    )
                }
            }
        }

        val routinesArr = root.optJSONArray("routines")
        val routines = if (routinesArr != null) {
            buildList {
                for (i in 0 until routinesArr.length()) {
                    val o = routinesArr.getJSONObject(i)
                    val refreshedExercises = decodePlannedList(o.getJSONArray("exercises")).map { p ->
                        p.copy(iconKey = libraryById[p.exerciseId]?.iconKey ?: p.iconKey)
                    }
                    add(
                        WorkoutRoutine(
                            id = o.getString("id"),
                            title = o.getString("title"),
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
                            servings = o.optDouble("servings", 1.0),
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
                            amountMl = o.optInt("amountMl", 250),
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
                    val o = wArr.getJSONObject(i)
                    val dIso = o.optString("dateIso").takeIf { it.isNotBlank() } ?: continue
                    add(
                        WeightLogEntry(
                            dateIso = dIso,
                            weightKg = o.optDouble("weightKg", base.bodyWeightKg),
                        ),
                    )
                }
            }.sortedBy { it.dateIso }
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

        val fgObj = root.optJSONObject("foodGoals")
        val decodedFood = base.food.copy(
            calorieGoal = fgObj?.optInt("calorieGoal", base.food.calorieGoal) ?: base.food.calorieGoal,
            proteinGoalG = fgObj?.optInt("proteinGoalG", base.food.proteinGoalG) ?: base.food.proteinGoalG,
            carbsGoalG = fgObj?.optInt("carbsGoalG", base.food.carbsGoalG) ?: base.food.carbsGoalG,
            fatGoalG = fgObj?.optInt("fatGoalG", base.food.fatGoalG) ?: base.food.fatGoalG,
            entries = foodEntries,
            catalog = customFoods + base.food.catalog,
            currentDateIso = todayIso,
        )
        val decodedHydration = base.hydration.copy(
            goalMl = root.optInt("hydrationGoalMl", base.hydration.goalMl),
            entries = waterEntries,
            currentDateIso = todayIso,
        )

        val state = base.copy(
            currentDateIso = todayIso,
            userName = root.optString("userName", base.userName).ifBlank { base.userName },
            totalLifetimeWorkouts = root.optInt("totalLifetimeWorkouts", base.totalLifetimeWorkouts),
            streakDays = root.optInt("streakDays", base.streakDays),
            lastWorkoutDateIso = root.optString("lastWorkoutDateIso").takeIf { it.isNotBlank() },
            bodyWeightKg = root.optDouble("bodyWeightKg", base.bodyWeightKg),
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
            meditation = meditation,
            cardioFitness = cardioFitness,
            preferences = prefs,
        )
        return state to needsMigration
    }

    companion object {
        const val KEY_APP_STATE_JSON = "zyqon_app_state_v2"
        private const val KEY_ACTIVE_WORKOUT_DRAFT_JSON = "zyqon_active_workout_draft_v1"
        private const val MAX_DRAFT_AGE_MS = 24L * 60L * 60L * 1000L
        private val storeLock = Any()

        internal fun applyRawStepsToState(
            current: StepsState,
            rawSinceBoot: Int,
            nowDateIso: String,
        ): StepsState {
            val prevRaw = current.lastRawSensorSteps
            val delta = when {
                prevRaw == null -> 0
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
            synchronized(storeLock) {
                val rawJson = preferences.getString(KEY_APP_STATE_JSON, null) ?: return
                runCatching {
                    val root = JSONObject(rawJson)
                    val currentSteps = decodeStepsState(root.optJSONObject("steps"), nowDateIso)
                    val nextSteps = applyRawStepsToState(currentSteps, rawSinceBoot, nowDateIso)
                    root.put("steps", encodeStepsState(nextSteps))
                    preferences.edit().putString(KEY_APP_STATE_JSON, root.toString()).apply()
                }
            }
        }
    }
}
