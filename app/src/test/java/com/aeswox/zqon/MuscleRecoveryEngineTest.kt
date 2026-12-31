package com.aeswox.zqon

import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.computeMuscleRecovery
import com.aeswox.zqon.ui.components.MuscleVolumeGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MuscleRecoveryEngineTest {
    private val today = LocalDate.of(2026, 12, 29)

    private fun makeLog(
        id: String,
        daysAgo: Long,
        muscles: List<String>,
        sets: Int,
    ) = CompletedWorkoutLog(
        id = id,
        dateIso = today.minusDays(daysAgo).toString(),
        dayBadge = "MON",
        title = "Session",
        durationMinutes = 30,
        setsCompleted = sets,
        calories = 200,
        muscles = muscles,
        exerciseSets = emptyMap(),
    )

    @Test
    fun emptyHistoryIsAllFresh() {
        val snapshot = computeMuscleRecovery(
            history = emptyList(),
            exerciseLookup = { null },
            today = today,
        )
        MuscleVolumeGroup.entries.forEach { group ->
            assertEquals(100, snapshot.groupRecovery[group]!!.recoveryPercent)
            assertEquals("Fresh", snapshot.groupRecovery[group]!!.statusLabel)
        }
    }

    @Test
    fun heavyChestTodayFatiguesChestOnly() {
        val snapshot = computeMuscleRecovery(
            history = listOf(makeLog("1", 0, listOf("Chest"), sets = 8)),
            exerciseLookup = { null },
            today = today,
        )
        val chestRec = snapshot.groupRecovery[MuscleVolumeGroup.Chest]!!
        val chest = chestRec.recoveryPercent
        val back = snapshot.groupRecovery[MuscleVolumeGroup.Back]!!.recoveryPercent
        val legs = snapshot.groupRecovery[MuscleVolumeGroup.Legs]!!.recoveryPercent
        assertTrue("Expected chest fatigued (<30%), got $chest%", chest < 30)
        assertEquals(8, chestRec.setsLast72h)
        assertEquals(100, back)
        assertEquals(100, legs)
    }

    @Test
    fun legsDecayOver72HourWindow() {
        val twoDaysAgo = computeMuscleRecovery(
            history = listOf(makeLog("1", 2, listOf("Quads", "Hamstrings", "Glutes", "Calves"), sets = 8)),
            exerciseLookup = { null },
            today = today,
        ).groupRecovery[MuscleVolumeGroup.Legs]!!.recoveryPercent
        assertTrue("Expected partial recovery (55..85%), got $twoDaysAgo%", twoDaysAgo in 55..85)

        val threeDaysAgo = computeMuscleRecovery(
            history = listOf(makeLog("2", 3, listOf("Quads", "Hamstrings", "Glutes", "Calves"), sets = 8)),
            exerciseLookup = { null },
            today = today,
        ).groupRecovery[MuscleVolumeGroup.Legs]!!.recoveryPercent
        assertEquals(100, threeDaysAgo)
    }

    @Test
    fun coreRecoversFullyAfter48Hours() {
        val snapshot = computeMuscleRecovery(
            history = listOf(makeLog("1", 2, listOf("Abs", "Obliques"), sets = 6)),
            exerciseLookup = { null },
            today = today,
        )
        assertEquals(100, snapshot.groupRecovery[MuscleVolumeGroup.Core]!!.recoveryPercent)
    }

    @Test
    fun lightSessionCausesLessFatigueThanHeavy() {
        val light = computeMuscleRecovery(
            history = listOf(makeLog("1", 0, listOf("Chest"), sets = 2)),
            exerciseLookup = { null },
            today = today,
        ).groupRecovery[MuscleVolumeGroup.Chest]!!.recoveryPercent
        val heavy = computeMuscleRecovery(
            history = listOf(makeLog("2", 0, listOf("Chest"), sets = 8)),
            exerciseLookup = { null },
            today = today,
        ).groupRecovery[MuscleVolumeGroup.Chest]!!.recoveryPercent
        assertTrue("Expected light ($light%) > heavy ($heavy%)", light > heavy)
    }
}
