package com.aeswox.zqon

import com.aeswox.zqon.data.ExerciseLastSession
import com.aeswox.zqon.data.ExercisePersonalBest
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.PlannedExercise
import com.aeswox.zqon.data.computeProgressiveOverload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressiveOverloadTest {
    private val benchPlanned = PlannedExercise(
        id = "p1",
        exerciseId = "bench_press",
        name = "Bench Press",
        trackingMode = ExerciseTrackingMode.SetsReps,
        sets = 3,
        reps = 10,
        weightKg = 60.0,
    )

    @Test
    fun newExerciseReturnsNull() {
        val result = computeProgressiveOverload(
            last = null,
            pb = null,
            planned = benchPlanned,
            weightStepKg = 2.5,
            useMetricUnits = true,
        )
        assertNull(result)
    }

    @Test
    fun weightedHitTargetBuildsReps() {
        val last = ExerciseLastSession(
            weightKg = 60.0,
            repsOrSeconds = 10,
            setsCompleted = 3,
            targetSets = 3,
            targetReps = 10,
            dateIso = "2026-12-28",
        )
        val result = computeProgressiveOverload(
            last = last,
            pb = null,
            planned = benchPlanned,
            weightStepKg = 2.5,
            useMetricUnits = true,
        )
        assertNotNull(result)
        assertFalse(result!!.isWeightIncrease)
        assertEquals(60.0, result.suggestedWeightKg, 0.01)
        assertEquals(11, result.suggestedReps)
        assertTrue(result.lastSummary.contains("60"))
        assertTrue(result.targetSummary.contains("Aim for"))
    }

    @Test
    fun weightedTopOfRangeBumpsWeight() {
        val last = ExerciseLastSession(
            weightKg = 60.0,
            repsOrSeconds = 12,
            setsCompleted = 3,
            targetSets = 3,
            targetReps = 10,
            dateIso = "2026-12-28",
        )
        val result = computeProgressiveOverload(
            last = last,
            pb = null,
            planned = benchPlanned,
            weightStepKg = 2.5,
            useMetricUnits = true,
        )
        assertNotNull(result)
        assertTrue(result!!.isWeightIncrease)
        assertEquals(62.5, result.suggestedWeightKg, 0.01)
        assertEquals(8, result.suggestedReps)
        assertTrue(result.targetSummary.contains("Bump to"))
    }

    @Test
    fun bodyweightAlwaysAddsReps() {
        val pushupPlanned = benchPlanned.copy(
            exerciseId = "pushups",
            name = "Pushups",
            weightKg = 0.0,
            reps = 12,
        )
        val last = ExerciseLastSession(
            weightKg = 0.0,
            repsOrSeconds = 15,
            setsCompleted = 3,
            targetSets = 3,
            targetReps = 12,
            dateIso = "2026-12-28",
        )
        val result = computeProgressiveOverload(
            last = last,
            pb = null,
            planned = pushupPlanned,
            weightStepKg = 2.5,
            useMetricUnits = true,
        )
        assertNotNull(result)
        assertFalse(result!!.isWeightIncrease)
        assertEquals(0.0, result.suggestedWeightKg, 0.01)
        assertEquals(16, result.suggestedReps)
        assertTrue(result.targetSummary.contains("BW"))
    }

    @Test
    fun incompleteSessionMatchesLast() {
        val last = ExerciseLastSession(
            weightKg = 60.0,
            repsOrSeconds = 10,
            setsCompleted = 2,
            targetSets = 3,
            targetReps = 10,
            dateIso = "2026-12-28",
        )
        val result = computeProgressiveOverload(
            last = last,
            pb = null,
            planned = benchPlanned,
            weightStepKg = 2.5,
            useMetricUnits = true,
        )
        assertNotNull(result)
        assertFalse(result!!.isWeightIncrease)
        assertEquals(60.0, result.suggestedWeightKg, 0.01)
        assertEquals(10, result.suggestedReps)
        assertTrue(result.targetSummary.contains("Match"))
    }

    @Test
    fun dropOffSetMatchesLastInsteadOfProgressing() {
        val last = ExerciseLastSession(
            weightKg = 60.0,
            repsOrSeconds = 10,
            setsCompleted = 3,
            targetSets = 3,
            targetReps = 10,
            dateIso = "2026-12-28",
            allSetsMetTarget = false,
        )
        val result = computeProgressiveOverload(
            last = last,
            pb = null,
            planned = benchPlanned,
            weightStepKg = 2.5,
            useMetricUnits = true,
        )
        assertNotNull(result)
        assertFalse(result!!.isWeightIncrease)
        assertEquals(60.0, result.suggestedWeightKg, 0.01)
        assertEquals(10, result.suggestedReps)
        assertTrue(result.targetSummary.contains("Match"))
    }

    @Test
    fun stalePbWithoutLastSessionReturnsNull() {
        val pb = ExercisePersonalBest(weightKg = 2.5, reps = 12, dateLabel = "Dec 29")
        val result = computeProgressiveOverload(
            last = null,
            pb = pb,
            planned = benchPlanned.copy(weightKg = 0.0),
            weightStepKg = 2.5,
            useMetricUnits = true,
        )
        assertNull(result)
    }

    @Test
    fun timeBasedExerciseReturnsNull() {
        val plankPlanned = benchPlanned.copy(
            exerciseId = "plank",
            name = "Plank",
            trackingMode = ExerciseTrackingMode.TimeBased,
            rounds = 3,
            workSeconds = 60,
        )
        val pb = ExercisePersonalBest(weightKg = 0.0, reps = 60, dateLabel = "Dec 28")
        val result = computeProgressiveOverload(
            last = null,
            pb = pb,
            planned = plankPlanned,
            weightStepKg = 2.5,
            useMetricUnits = true,
        )
        assertNull(result)
    }
}
