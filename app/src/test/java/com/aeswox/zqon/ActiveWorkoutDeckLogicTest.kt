package com.aeswox.zqon

import com.aeswox.zqon.ui.session.canToggleWorkoutSet
import com.aeswox.zqon.ui.session.computeCenteredSetScrollOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActiveWorkoutDeckLogicTest {

    @Test
    fun canToggleWorkoutSetEnforcesSequentialCheckAndLifoUndo() {
        // Fresh exercise: only set 1 may be checked
        assertTrue(canToggleWorkoutSet(1, 3, emptySet()))
        assertFalse(canToggleWorkoutSet(2, 3, emptySet()))
        assertFalse(canToggleWorkoutSet(3, 3, emptySet()))

        // After set 1 is done: set 1 may be undone, set 2 may be checked, set 3 stays locked
        assertTrue(canToggleWorkoutSet(1, 3, setOf(1)))
        assertTrue(canToggleWorkoutSet(2, 3, setOf(1)))
        assertFalse(canToggleWorkoutSet(3, 3, setOf(1)))

        // After sets 1 & 2 are done: set 1 cannot be undone, set 2 may be undone, set 3 may be checked
        assertFalse(canToggleWorkoutSet(1, 3, setOf(1, 2)))
        assertTrue(canToggleWorkoutSet(2, 3, setOf(1, 2)))
        assertTrue(canToggleWorkoutSet(3, 3, setOf(1, 2)))

        // After all 3 sets are done: only set 3 may be undone
        assertFalse(canToggleWorkoutSet(1, 3, setOf(1, 2, 3)))
        assertFalse(canToggleWorkoutSet(2, 3, setOf(1, 2, 3)))
        assertTrue(canToggleWorkoutSet(3, 3, setOf(1, 2, 3)))

        // Out-of-bounds guards
        assertFalse(canToggleWorkoutSet(0, 3, emptySet()))
        assertFalse(canToggleWorkoutSet(4, 3, setOf(1, 2, 3)))
    }

    @Test
    fun computeCenteredSetScrollOffsetCentersAndClamps() {
        // Row at y=300..360 (center 330) in a 200px viewport -> offset 230
        assertEquals(
            230,
            computeCenteredSetScrollOffset(
                rowTopPx = 300,
                rowHeightPx = 60,
                viewportHeightPx = 200,
                maxScrollPx = 500,
            ),
        )
        // Near top clamps to 0
        assertEquals(
            0,
            computeCenteredSetScrollOffset(
                rowTopPx = 20,
                rowHeightPx = 60,
                viewportHeightPx = 200,
                maxScrollPx = 500,
            ),
        )
        // Near bottom clamps to maxScrollPx
        assertEquals(
            400,
            computeCenteredSetScrollOffset(
                rowTopPx = 520,
                rowHeightPx = 60,
                viewportHeightPx = 200,
                maxScrollPx = 400,
            ),
        )
        // Short non-scrolling list always returns 0
        assertEquals(
            0,
            computeCenteredSetScrollOffset(
                rowTopPx = 120,
                rowHeightPx = 60,
                viewportHeightPx = 400,
                maxScrollPx = 0,
            ),
        )
    }
}
