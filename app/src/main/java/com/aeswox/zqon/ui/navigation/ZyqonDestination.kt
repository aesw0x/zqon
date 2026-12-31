package com.aeswox.zqon.ui.navigation

import com.aeswox.zqon.data.ActiveWorkoutDraft
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.SessionPersonalRecord
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import java.time.LocalDate

sealed interface AddExerciseTarget {
    data object ForDraftWorkout : AddExerciseTarget
    data class ForWeeklyDay(val dayKey: String) : AddExerciseTarget
    data class ForRoutine(val routineId: String) : AddExerciseTarget
}

sealed interface ZyqonDestination {
    data class WeeklyPlanner(val initialDayKey: String = "mon") : ZyqonDestination
    data class WorkoutDetail(val routineId: String) : ZyqonDestination
    data class ExerciseDetail(
        val exerciseId: String,
        val sourceWeeklyDayKey: String? = null,
    ) : ZyqonDestination
    data class ExerciseLibrary(val initialMuscleFilter: String = "All") : ZyqonDestination
    data class CreateWorkout(val editingRoutineId: String? = null) : ZyqonDestination
    data class AddExercise(
        val target: AddExerciseTarget,
        val preselectedExerciseId: String? = null,
    ) : ZyqonDestination
    data class ActiveWorkout(
        val routineTitle: String,
        val muscles: List<String>,
        val exercises: List<PlannedExercise>,
        val category: WorkoutCategory? = null,
        val initialDraft: ActiveWorkoutDraft? = null,
    ) : ZyqonDestination
    data class WorkoutComplete(
        val summary: CompletedWorkoutLog,
        val personalRecords: List<SessionPersonalRecord> = emptyList(),
    ) : ZyqonDestination
    data object WeeklyHistory : ZyqonDestination
    data object Stats : ZyqonDestination
    data object Profile : ZyqonDestination
    data object MuscleTargets : ZyqonDestination
    data object SleepTracking : ZyqonDestination
    data object FoodTracking : ZyqonDestination
    data class AddFood(
        val mealType: MealType,
        val dateIso: String = LocalDate.now().toString(),
    ) : ZyqonDestination
    data object WaterIntake : ZyqonDestination
    data object StepsTracking : ZyqonDestination
    data object Meditation : ZyqonDestination
    data object Settings : ZyqonDestination
}
