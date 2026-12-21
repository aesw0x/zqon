package com.aeswox.zqon.ui.workouts

import androidx.annotation.StringRes
import com.aeswox.zqon.R

enum class WorkoutCategory(@StringRes val labelRes: Int) {
    All(R.string.workout_category_all),
    Strength(R.string.workout_category_strength),
    HIIT(R.string.workout_category_hiit),
    Core(R.string.workout_category_core),
    Mobility(R.string.workout_category_mobility),
}

object WorkoutsDefaults {
    val creatableCategories: List<WorkoutCategory> = listOf(
        WorkoutCategory.Strength,
        WorkoutCategory.HIIT,
        WorkoutCategory.Core,
        WorkoutCategory.Mobility,
    )
}
