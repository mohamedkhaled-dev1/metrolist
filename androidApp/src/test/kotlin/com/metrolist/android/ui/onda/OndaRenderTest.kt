package com.metrolist.android.ui.onda

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.takahirom.roborazzi.captureRoboImage
import com.metrolist.shared.ui.player.OndaPlayerState
import com.metrolist.shared.ui.player.OndaPlayerSurface
import com.metrolist.shared.ui.theme.RestyleColorScheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Renders the Onda components on the JVM so CI can publish what they actually look like. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w412dp-h915dp-xxhdpi")
class OndaRenderTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun home() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                Column(Modifier.fillMaxSize().background(Onda.Background)) {
                    OndaGreeting()
                    OndaHeroCard(
                        overline = "Featured release - Clara Lindholm - 2026",
                        title = "Nocturne in Fluted Glass",
                        description = "Recorded across four amber afternoons in a converted Copenhagen printworks.",
                        thumbnail = null,
                        onPlay = {},
                        onShuffle = {},
                        onOpen = {},
                    )
                    Spacer(Modifier.height(8.dp))
                    OndaSectionHeader(title = "Continue listening", action = "History", onAction = {})
                    OndaTrackRow(
                        title = "Amber Corridor",
                        subtitle = "Clara Lindholm - 3:38",
                        thumbnail = null,
                        playing = true,
                        onClick = {},
                    )
                    OndaTrackRow(
                        title = "Velvet Valve",
                        subtitle = "Okafor Quartet - 4:24",
                        thumbnail = null,
                        onClick = {},
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/onda-renders/home.png")
    }

    @Test
    fun library() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                Column(Modifier.fillMaxSize().background(Onda.Background)) {
                    Spacer(Modifier.height(24.dp))
                    OndaPageTitle(text = "Your Library")
                    Spacer(Modifier.height(6.dp))
                    OndaSubtitle(text = "Saved on this device")
                    Spacer(Modifier.height(18.dp))
                    OndaStatGrid(
                        stats =
                            listOf(
                                "16" to "Songs",
                                "5" to "Albums",
                                "4" to "Playlists",
                                "6" to "Downloads",
                            ),
                    )
                    Spacer(Modifier.height(20.dp))
                    OndaSectionHeader(title = "Saved Albums", action = "See all", onAction = {})
                    OndaTrackRow(
                        title = "Nocturne in Fluted Glass",
                        subtitle = "Clara Lindholm - 2026",
                        thumbnail = null,
                        onClick = {},
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/onda-renders/library.png")
    }

    @Test
    fun player() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                OndaPlayerSurface(
                    state =
                        OndaPlayerState(
                            title = "Amber Corridor",
                            artist = "Clara Lindholm",
                            album = "Nocturne in Fluted Glass",
                            isPlaying = true,
                            isFavorite = true,
                            progress = 0.16f,
                            positionText = "0:34",
                            durationText = "3:38",
                        ),
                    onBack = {},
                    onPlayPause = {},
                    onPrevious = {},
                    onNext = {},
                    onSeek = {},
                    onFavorite = {},
                    onShuffle = {},
                    onRepeat = {},
                )
            }
        }
        compose.onRoot().captureRoboImage("build/onda-renders/player.png")
    }

    @Test
    fun mokaHome() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                Column(Modifier.fillMaxSize().background(Color.Black)) {
                    Text(
                        text = "Home",
                        color = Color.White,
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp),
                    )
                    OndaSectionHeader(title = "Recently played", action = "See All", onAction = {})
                    OndaTrackRow(
                        title = "Amber Corridor",
                        subtitle = "Clara Lindholm \u00b7 3:38",
                        thumbnail = null,
                        playing = true,
                        onClick = {},
                    )
                    OndaTrackRow(
                        title = "Nocturne in Fluted Glass",
                        subtitle = "Clara Lindholm \u00b7 2026",
                        thumbnail = null,
                        onClick = {},
                    )
                    OndaSectionHeader(title = "Made for you", action = "See All", onAction = {})
                    OndaTrackRow(
                        title = "Deep Focus",
                        subtitle = "Playlist \u00b7 2 hours",
                        thumbnail = null,
                        onClick = {},
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/onda-renders/moka-home.png")
    }
}
