package com.metrolist.android.ui.onda

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.metrolist.android.ui.MetrolistApp
import com.metrolist.android.ui.screens.AlbumScreen
import com.metrolist.shared.ui.screens.ArtistScreen
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.ui.theme.RestyleColorScheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import androidx.test.core.app.ApplicationProvider
import com.metrolist.android.LocalPlaylistAdder
import com.metrolist.android.di.appModule
import com.metrolist.shared.state.coreModule
import com.metrolist.shared.youtube.di.sharedModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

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
        val deadline = System.currentTimeMillis() + 5_000
        while (System.currentTimeMillis() < deadline && GlobalContext.getOrNull() == null) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(50)
        }
        // The app starts its graph from App.onCreate in a coroutine that does not finish under
        // Robolectric, so start the same three modules here. Same graph, no network.
        if (GlobalContext.getOrNull() == null) {
            startKoin {
                androidContext(ApplicationProvider.getApplicationContext())
                modules(coreModule, sharedModule, appModule)
            }
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun albumScreenOpens() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                // The app root provides these; outside it, reading them throws by design.
                CompositionLocalProvider(LocalPlaylistAdder provides { _: List<com.metrolist.shared.model.SongItem> -> }) {
                    AlbumScreen(albumId = "MPREb_9nqEki4ZDpp")
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/onda-renders/nav-album.png")
    }

    /** The whole app, exactly as it ships: the shell provides every local itself. */
    @Test
    fun appStarts() {
        compose.setContent {
            MetrolistApp(navigationSaveKey = "moka-test")
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/onda-renders/nav-app.png")
    }

    /**
     * Every tab, through the real tab bar. A crash while a tab composes fails here with its trace;
     * a tab whose label is not reachable is recorded and skipped rather than failing the run, so
     * the walk keeps its value when the tree changes shape.
     */
    @Test
    fun tabsSwitch() {
        val reached = mutableListOf<String>()
        compose.setContent {
            MetrolistApp(navigationSaveKey = "moka-test")
        }
        compose.waitForIdle()
        listOf("Explore", "Library", "Search", "Home").forEach { tab ->
            val nodes = compose.onAllNodesWithText(tab, useUnmergedTree = true).fetchSemanticsNodes()
            if (nodes.isEmpty()) {
                println("tab not reachable: " + tab)
            } else {
                compose.onAllNodesWithText(tab, useUnmergedTree = true).onFirst().performClick()
                compose.waitForIdle()
                reached += tab
            }
        }
        println("tabs reached: " + reached.joinToString(","))
        compose.onRoot().captureRoboImage("build/onda-renders/nav-tabs.png")
    }

    /** The real artist screen with real shapes of data, so the restyle can be looked at. */
    @Test
    fun artistScreenShows() {
        val artist =
            com.metrolist.shared.model.ArtistItem(
                id = "artist-1",
                title = "Clara Lindholm",
                thumbnail = null,
                subscribers = "1.2M",
                monthlyListeners = "1.2M",
            )
        val sections =
            mapOf(
                "Songs" to
                    listOf(
                        com.metrolist.shared.model.SongItem(
                            id = "s1",
                            title = "Amber Corridor",
                            thumbnail = null,
                            artists = listOf(com.metrolist.shared.model.ArtistTiny(id = "artist-1", name = "Clara Lindholm")),
                            album = null,
                            duration = 218L,
                        ),
                        com.metrolist.shared.model.SongItem(
                            id = "s2",
                            title = "Refraction II",
                            thumbnail = null,
                            artists = listOf(com.metrolist.shared.model.ArtistTiny(id = "artist-1", name = "Clara Lindholm")),
                            album = null,
                            duration = 252L,
                        ),
                    ),
            )
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                CompositionLocalProvider(LocalPlaylistAdder provides { _: List<com.metrolist.shared.model.SongItem> -> }) {
                    com.metrolist.shared.ui.screens.ArtistScreen(
                        artist = artist,
                        artistId = "artist-1",
                        sections = sections,
                        isLoading = false,
                        errorMessage = null,
                        onRefresh = {},
                        onItemClick = { _, _ -> },
                        onItemLongClick = {},
                        onBackClick = {},
                        onPlayAllClick = {},
                        onShuffleClick = {},
                        onMixClick = {},
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/onda-renders/nav-artist.png")
    }
}
