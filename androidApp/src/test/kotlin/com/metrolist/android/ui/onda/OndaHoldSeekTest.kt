package com.metrolist.android.ui.onda

import com.metrolist.shared.ui.player.ondaHoldSeekFraction
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Press-and-hold scrubbing: a tap skips, a hold moves the position at 2x in that direction.
 * The arithmetic is pure, so it is tested here rather than through a player.
 */
class OndaHoldSeekTest {
    @Test
    fun holdingNextMovesForwardAtDoubleSpeed() {
        // A tenth of the way into a 200 second track, held for one second, moves two seconds.
        val moved = ondaHoldSeekFraction(startFraction = 0.10f, elapsedMillis = 1_000L, durationMillis = 200_000L)
        assertEquals(0.11f, moved, 0.0005f)
    }

    @Test
    fun holdingPreviousMovesBackwardAtDoubleSpeed() {
        val moved =
            ondaHoldSeekFraction(
                startFraction = 0.50f,
                elapsedMillis = 1_000L,
                durationMillis = 200_000L,
                speed = -2f,
            )
        assertEquals(0.49f, moved, 0.0005f)
    }

    @Test
    fun aLongHoldStopsAtTheEndOfTheTrack() {
        val moved = ondaHoldSeekFraction(startFraction = 0.99f, elapsedMillis = 60_000L, durationMillis = 200_000L)
        assertEquals(1f, moved, 0.0001f)
    }

    @Test
    fun aLongRewindStopsAtTheStartOfTheTrack() {
        val moved =
            ondaHoldSeekFraction(
                startFraction = 0.02f,
                elapsedMillis = 60_000L,
                durationMillis = 200_000L,
                speed = -2f,
            )
        assertEquals(0f, moved, 0.0001f)
    }

    @Test
    fun aTrackWithNoDurationDoesNotMove() {
        val moved = ondaHoldSeekFraction(startFraction = 0.4f, elapsedMillis = 5_000L, durationMillis = 0L)
        assertEquals(0.4f, moved, 0.0001f)
    }
}
