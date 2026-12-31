package com.aeswox.zqon

import com.aeswox.zqon.notifications.computeLiveNotificationChronometerWhenMs
import com.aeswox.zqon.notifications.computeRemainingDisplaySeconds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ActiveWorkoutNotificationSyncTest {

    @Test
    fun remainingDisplaySecondsMatchesCeilWholeSeconds() {
        assertEquals(0, computeRemainingDisplaySeconds(-500L))
        assertEquals(0, computeRemainingDisplaySeconds(0L))
        assertEquals(1, computeRemainingDisplaySeconds(1L))
        assertEquals(1, computeRemainingDisplaySeconds(999L))
        assertEquals(1, computeRemainingDisplaySeconds(1000L))
        assertEquals(2, computeRemainingDisplaySeconds(1001L))
        assertEquals(59, computeRemainingDisplaySeconds(59_000L))
        assertEquals(60, computeRemainingDisplaySeconds(59_001L))
        assertEquals(60, computeRemainingDisplaySeconds(60_000L))
    }

    @Test
    fun countdownChronometerWhenAlignsWithAndroidFloorTruncation() {
        val nowWallMs = 1_700_000_000_000L
        listOf(1L, 250L, 999L, 1000L, 1001L, 14_500L, 59_123L, 90_000L).forEach { remMs ->
            val whenMs = computeLiveNotificationChronometerWhenMs(
                nowWallMs = nowWallMs,
                isPaused = false,
                isCountdown = true,
                countdownRemainingMs = remMs,
                elapsedMs = 12_345L,
            )!!
            val androidChronometerDisplayedSec = ((whenMs - nowWallMs) / 1000L).toInt()
            assertEquals(
                "Mismatch for remainingMs=$remMs",
                computeRemainingDisplaySeconds(remMs),
                androidChronometerDisplayedSec,
            )
        }
    }

    @Test
    fun chronometerReturnsNullWhenPausedAndExactElapsedWhenCountingUp() {
        val nowWallMs = 1_700_000_000_000L
        assertNull(
            computeLiveNotificationChronometerWhenMs(
                nowWallMs = nowWallMs,
                isPaused = true,
                isCountdown = false,
                countdownRemainingMs = 0L,
                elapsedMs = 45_678L,
            ),
        )
        assertNull(
            computeLiveNotificationChronometerWhenMs(
                nowWallMs = nowWallMs,
                isPaused = true,
                isCountdown = true,
                countdownRemainingMs = 30_000L,
                elapsedMs = 45_678L,
            ),
        )
        assertEquals(
            nowWallMs - 45_678L,
            computeLiveNotificationChronometerWhenMs(
                nowWallMs = nowWallMs,
                isPaused = false,
                isCountdown = false,
                countdownRemainingMs = 0L,
                elapsedMs = 45_678L,
            ),
        )
    }
}
