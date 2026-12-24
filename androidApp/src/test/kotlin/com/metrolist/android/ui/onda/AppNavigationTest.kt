package com.metrolist.android.ui.onda

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.metrolist.android.ui.screens.AlbumScreen
import com.metrolist.shared.ui.theme.RestyleColorScheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Walks the paths a person actually takes and lets any crash fail the run with its stack trace.
 * The render suite proves a picture; this proves the path.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w412dp-h915dp-xhdpi")
class AppNavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /**
     * The app starts its object graph from App.onCreate in a coroutine, so give it a moment and
     * drain the main looper before composing anything that resolves a bean.
     */
    @Before
    fun waitForObjectGraph() {
        val deadline = System.currentTimeMillis() + 20_000
        while (System.currentTimeMillis() < deadline && GlobalContext.getOrNull() == null) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(50)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun albumScreenOpens() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                AlbumScreen(albumId = "MPREb_9nqEki4ZDpp")
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/onda-renders/nav-album.png")
    }
}
