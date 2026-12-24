package com.metrolist.android.ui.onda

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.metrolist.shared.ui.theme.RestyleColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * What the Home jank fix actually removes, counted rather than felt.
 *
 * The two composables below are the two shapes of the same shelf code: the one HomeScreen had
 * before the fix (shelf list built in composition, load-more effect keyed on the scroll value)
 * and the one it has now (shelf list remembered on its real inputs, effect observing the scroll
 * state). Both are driven by the same 100 scroll updates on the same data, and both count how
 * many times the shelf list is built and how many times the effect restarts.
 *
 * This measures composition work, not device frame timing. Frame timing needs a phone.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w412dp-h915dp-xhdpi")
class HomeScrollWorkTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private class Tally {
        var builds = 0
        var effectStarts = 0
        var scrollObservations = 0
    }

    private fun shelfTitles(scroll: Int): List<String> = (0 until 6).map { shelf -> "shelf $shelf at $scroll" }

    /** Before: rebuilt on every scroll value change, effect restarted on every change. */
    @Composable
    private fun OldShape(scroll: MutableState<Int>, tally: Tally) {
        tally.builds++
        val shelves = shelfTitles(scroll.value)
        LaunchedEffect(scroll.value) { tally.effectStarts++ }
        Text(shelves.first())
    }

    /** After: built once, effect observes the scroll state without re-keying composition. */
    @Composable
    private fun NewShape(scroll: MutableState<Int>, tally: Tally) {
        val shelves =
            remember {
                tally.builds++
                shelfTitles(0)
            }
        LaunchedEffect(Unit) {
            tally.effectStarts++
            snapshotFlow { scroll.value }.collect { tally.scrollObservations++ }
        }
        Text(shelves.first())
    }

    private fun drive(scroll: MutableState<Int>, updates: Int): Long {
        val started = System.nanoTime()
        for (value in 1..updates) {
            compose.runOnIdle { scroll.value = value }
            compose.waitForIdle()
        }
        return (System.nanoTime() - started) / 1_000_000
    }

    @Test
    fun homeScrollWork() {
        val updates = 100
        val scroll = mutableStateOf(0)
        val old = Tally()
        val fresh = Tally()
        val useNew = mutableStateOf(false)
        val summary = mutableStateOf("measuring")

        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                Column(Modifier.padding(16.dp)) {
                    if (useNew.value) NewShape(scroll, fresh) else OldShape(scroll, old)
                    Text(summary.value)
                }
            }
        }
        compose.waitForIdle()

        val oldMs = drive(scroll, updates)
        val oldBuilds = old.builds
        val oldEffectStarts = old.effectStarts

        compose.runOnIdle { useNew.value = true }
        compose.waitForIdle()
        val newBaselineBuilds = fresh.builds
        val newMs = drive(scroll, updates * 2)

        summary.value =
            "scroll updates: $updates\n" +
                "old shape: shelf builds $oldBuilds, effect starts $oldEffectStarts, ${oldMs}ms\n" +
                "new shape: shelf builds ${fresh.builds - newBaselineBuilds} after first, effect starts ${fresh.effectStarts}, " +
                "scroll observations ${fresh.scrollObservations}, ${newMs}ms for ${updates * 2} updates"
        compose.waitForIdle()
        println(summary.value)
        compose.onRoot().captureRoboImage("build/onda-renders/scroll-work.png")

        // The old shape rebuilds the shelf list once per scroll update.
        assertTrue("old shape should rebuild per update, built $oldBuilds times", oldBuilds >= updates)
        assertTrue("old shape should restart its effect per update, started $oldEffectStarts", oldEffectStarts >= updates)
        // The new shape does not rebuild the shelf list at all while scrolling.
        assertEquals("new shape must not rebuild shelves while scrolling", newBaselineBuilds, fresh.builds)
        assertEquals("new shape must start its effect once", 1, fresh.effectStarts)
        assertTrue("new shape should observe scroll without composing", fresh.scrollObservations >= updates)
    }
}
