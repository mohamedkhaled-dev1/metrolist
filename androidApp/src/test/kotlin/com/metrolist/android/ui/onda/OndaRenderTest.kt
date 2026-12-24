package com.metrolist.android.ui.onda

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.metrolist.android.ui.moka.MokaHomeScreen
import com.metrolist.android.ui.moka.MokaLibraryCounts
import com.metrolist.android.ui.moka.MokaAlbumScreen
import com.metrolist.android.ui.moka.MokaArtistScreen
import com.metrolist.android.ui.moka.MokaDownloadsScreen
import com.metrolist.android.ui.moka.MokaLibraryScreen
import com.metrolist.android.ui.moka.MokaSearchScreen
import com.metrolist.android.ui.moka.MokaTrack
import com.metrolist.android.ui.moka.MokaMiniPlayerState
import com.metrolist.android.ui.moka.MokaShelf
import com.metrolist.android.ui.moka.MokaShelfItem
import com.metrolist.android.ui.moka.MokaShelfStyle
import com.metrolist.shared.ui.player.OndaPlayerState
import com.metrolist.shared.ui.player.OndaPlayerSurface
import com.metrolist.android.ui.OndaBottomBar
import com.metrolist.android.ui.OndaTab
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.ui.screens.AlbumContentText
import com.metrolist.shared.ui.screens.AlbumContent
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.ArtistTiny
import com.metrolist.shared.ui.components.AlbumHeader
import com.metrolist.shared.ui.components.PlaylistHeaderActions
import com.metrolist.shared.ui.theme.RestyleColorScheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Renders the MOKA screens on the JVM so CI can publish what they actually look like. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w412dp-h915dp-xhdpi")
class OndaRenderTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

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
                Column(Modifier.fillMaxSize().background(Color.Black).verticalScroll(rememberScrollState())) {
                    MokaHomeScreen(
                        shelves =
                            listOf(
                                MokaShelf(
                                    key = "recently",
                                    title = "Recently Played",
                                    style = MokaShelfStyle.COVERS,
                                    items =
                                        listOf(
                                            MokaShelfItem("a", "Nocturne in Flute...", "Clara Lindholm", cover(0xFF7B5AA6, 0xFF2B1B3F)),
                                            MokaShelfItem("b", "Late Night Drive", "Playlist", cover(0xFF2E4A5C, 0xFF101E27)),
                                            MokaShelfItem("c", "Amber Corridor", "Clara Lindholm", cover(0xFFD9A05B, 0xFF3A2415)),
                                        ),
                                ),
                                MokaShelf(
                                    key = "made",
                                    title = "Made for You",
                                    style = MokaShelfStyle.ROWS,
                                    items =
                                        listOf(
                                            MokaShelfItem("d", "Deep Focus", "Playlist \u00b7 2 hours", cover(0xFF3E5B63, 0xFF15242A)),
                                            MokaShelfItem("e", "Late Night Drive", "Playlist \u00b7 48 songs", cover(0xFF2E4A5C, 0xFF101E27)),
                                        ),
                                ),
                                MokaShelf(
                                    key = "new",
                                    title = "New Releases",
                                    style = MokaShelfStyle.COVERS,
                                    items =
                                        listOf(
                                            MokaShelfItem("f", "Amber Corridor", "Clara Lindholm", cover(0xFFD9A05B, 0xFF3A2415)),
                                            MokaShelfItem("g", "Snowfield", "Soren Halvorsen", cover(0xFFB9C4CC, 0xFF4A5A66)),
                                        ),
                                ),
                                MokaShelf(
                                    key = "because",
                                    title = "Because You Like Clara",
                                    style = MokaShelfStyle.COVERS,
                                    items =
                                        listOf(
                                            MokaShelfItem("h", "Nocturne in Fluted Glass", "Clara Lindholm", cover(0xFF7B5AA6, 0xFF2B1B3F)),
                                            MokaShelfItem("i", "Quiet Rooms", "Clara Lindholm", cover(0xFF5C5A56, 0xFF1D1C1A)),
                                        ),
                                ),
                            ),
                        onItemClick = {},
                        onSeeAll = {},
                        miniPlayer =
                            MokaMiniPlayerState(
                                title = "Amber Corridor",
                                subtitle = "Clara Lindholm",
                                artwork = cover(0xFFD9A05B, 0xFF3A2415),
                                isPlaying = true,
                            ),
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/onda-renders/moka-home.png")
    }

    @Test
    fun mokaLibrary() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                Column(Modifier.fillMaxSize().background(Color.Black).verticalScroll(rememberScrollState())) {
                    MokaLibraryScreen(
                        counts = MokaLibraryCounts(playlists = 12, albums = 38, songs = 642, artists = 96),
                        downloads =
                            listOf(
                                MokaShelfItem("d1", "Deep Focus", "Playlist \u00b7 96 MB", cover(0xFF3E5B63, 0xFF15242A)),
                                MokaShelfItem("d2", "Late Night Drive", "Playlist \u00b7 148 MB", cover(0xFF2E4A5C, 0xFF101E27)),
                                MokaShelfItem("d3", "Nocturne in Fluted Glass", "Album \u00b7 88 MB", cover(0xFF7B5AA6, 0xFF2B1B3F)),
                            ),
                        recentlyAdded =
                            listOf(
                                MokaShelfItem("r1", "Snowfield", "Soren Halvorsen \u00b7 Album", cover(0xFFB9C4CC, 0xFF4A5A66)),
                                MokaShelfItem("r2", "Amber Corridor", "Clara Lindholm \u00b7 Song", cover(0xFFD9A05B, 0xFF3A2415)),
                            ),
                        onOpenFilter = {},
                        onSearchClick = {},
                        onSeeAll = {},
                        onItemClick = {},
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/onda-renders/library.png")
    }

    @Test
    fun mokaSearch() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                Column(Modifier.fillMaxSize().background(Color.Black).verticalScroll(rememberScrollState())) {
                    MokaSearchScreen(
                        genres = listOf("Pop", "Hip-Hop", "Classical", "Electronic", "Jazz", "Arabic", "Rock", "Focus"),
                        recent = listOf("clara lindholm", "nocturne in fluted glass"),
                        onGenreClick = {},
                        onRecentClick = {},
                        onSearchClick = {},
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/onda-renders/search.png")
    }

    @Test
    fun mokaDownloads() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                Column(Modifier.fillMaxSize().background(Color.Black).verticalScroll(rememberScrollState())) {
                    MokaDownloadsScreen(
                        summary = "3 albums \u00b7 12 songs \u00b7 412 MB",
                        tabs = listOf("Playlists", "Albums", "Songs", "Artists"),
                        selectedTab = 0,
                        onTabSelected = {},
                        featured =
                            listOf(
                                MokaShelfItem("f1", "Nocturne in Flute...", "Clara Lindholm", cover(0xFF7B5AA6, 0xFF2B1B3F)),
                                MokaShelfItem("f2", "Late Night Drive", "Playlist", cover(0xFF2E4A5C, 0xFF101E27)),
                                MokaShelfItem("f3", "Amber Corridor", "Clara Lindholm", cover(0xFFD9A05B, 0xFF3A2415)),
                            ),
                        sectionTitle = "Downloaded Playlists",
                        rows =
                            listOf(
                                MokaShelfItem("p1", "Deep Focus", "2 hours \u00b7 34 songs", cover(0xFF3E5B63, 0xFF15242A)),
                                MokaShelfItem("p2", "Late Night Drive", "48 songs", cover(0xFF2E4A5C, 0xFF101E27)),
                                MokaShelfItem("p3", "Quiet Hours", "22 songs", cover(0xFF7B5AA6, 0xFF2B1B3F)),
                            ),
                        onBack = {},
                        onItemClick = {},
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/onda-renders/downloads.png")
    }

    @Test
    fun mokaAlbum() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                Column(Modifier.fillMaxSize().background(Color.Black).verticalScroll(rememberScrollState())) {
                    MokaAlbumScreen(
                        kind = "Album",
                        title = "Nocturne in Fluted Glass",
                        artist = "Clara Lindholm",
                        meta = "2026 \u00b7 8 songs \u00b7 34 minutes",
                        artwork = cover(0xFF7B5AA6, 0xFF2B1B3F),
                        tracks =
                            listOf(
                                MokaTrack("t1", "Amber Corridor", "Clara Lindholm", "3:38"),
                                MokaTrack("t2", "Refraction II", "Clara Lindholm", "4:12"),
                                MokaTrack("t3", "Plaster & Oak", "Clara Lindholm", "4:47"),
                                MokaTrack("t4", "Close the Shutter", "Clara Lindholm", "3:21"),
                                MokaTrack("t5", "Long Exposure", "Clara Lindholm", "5:02"),
                                MokaTrack("t6", "Tuning Fork", "Clara Lindholm", "4:28"),
                            ),
                        onBack = {},
                        onPlay = {},
                        onShuffle = {},
                        onTrackClick = {},
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/onda-renders/album.png")
    }

    @Test
    fun mokaArtist() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    MokaArtistScreen(
                        name = "Clara Lindholm",
                        meta = "Modern Classical \u00b7 1.2M monthly listeners",
                        artwork = cover(0xFFF0D3A8, 0xFFD9A05B),
                        pageColor = Color(0xFFF2DCC0),
                        featuredTitle = "Amber Corridor",
                        featuredSubtitle = "17 songs \u00b7 2026",
                        featuredArtwork = cover(0xFFD9A05B, 0xFF3A2415),
                        topSongs =
                            listOf(
                                MokaShelfItem("s1", "Amber Corridor", "OCTANE \u00b7 2026", cover(0xFFD9A05B, 0xFF3A2415)),
                                MokaShelfItem("s2", "Refraction II", "OCTANE \u00b7 2026", cover(0xFF7B5AA6, 0xFF2B1B3F)),
                                MokaShelfItem("s3", "Plaster & Oak", "OCTANE \u00b7 2026", cover(0xFF2E4A5C, 0xFF101E27)),
                            ),
                        onBack = {},
                        onPlay = {},
                        onStar = {},
                        onFollow = {},
                        onSongClick = {},
                        onSeeAll = {},
                    )
                }
            }
        }
        compose.onRoot().captureRoboImage("build/onda-renders/artist.png")
    }

    /** The real album header the app ships: AlbumHeader inside the shared CollectionHeader. */
    @Test
    fun albumHeader() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.Black, contentColor = Color.White) {
                    Column(Modifier.fillMaxSize().background(Color.Black)) {
                    AlbumHeader(
                        album =
                            AlbumItem(
                                id = "album-1",
                                title = "Nocturne in Fluted Glass",
                                thumbnail = null,
                                artists = listOf(ArtistTiny(id = "artist-1", name = "Clara Lindholm")),
                                year = "2026",
                                type = "Album",
                                songCount = 8,
                            ),
                        songs = emptyList(),
                        isWide = false,
                        onArtistClick = {},
                        description = null,
                        showMoreLabel = "Show more",
                        showLessLabel = "Show less",
                        actions = {
                            PlaylistHeaderActions(
                                onPlayAll = {},
                                onShuffle = {},
                                playLabel = "Play",
                                shuffleLabel = "Shuffle",
                                showPlayback = true,
                                isFavorite = false,
                                onFavorite = {},
                                buttonHeight = 52.dp,
                            )
                        },
                        artworkPainter = artPainter("art1.b64"),
                    )
                    Spacer(Modifier.height(28.dp))
                    }
                }
            }
        }
        compose.waitForIdle()
        Thread.sleep(2500)
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/onda-renders/album-header.png")
    }

    /** The whole album page: header on the artwork, rows on the tint the header sampled. */
    @Test
    fun albumPage() {
        val album =
            AlbumItem(
                id = "album-1",
                title = "Nocturne in Fluted Glass",
                thumbnail = null,
                artists = listOf(ArtistTiny(id = "artist-1", name = "Clara Lindholm")),
                year = "2026",
                type = "Album",
                songCount = 6,
            )
        val songs =
            listOf(
                "Amber Corridor" to "3:38",
                "Refraction II" to "4:12",
                "Plaster & Oak" to "4:47",
                "Close the Shutter" to "3:21",
                "Long Exposure" to "5:02",
                "Tuning Fork" to "4:28",
            ).mapIndexed { index, (title, length) ->
                SongItem(
                    id = "song-$index",
                    title = title,
                    thumbnail = null,
                    artists = listOf(ArtistTiny(id = "artist-1", name = "Clara Lindholm")),
                    album = null,
                    // duration is in SECONDS; these match the printed lengths above.
                    duration = listOf(218L, 252L, 287L, 201L, 302L, 268L)[index],
                )
            }
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.Black, contentColor = Color.White) {
                    AlbumContent(
                        album = album,
                        songs = songs,
                        text = AlbumContentText("Play", "Shuffle", "Songs", "Other versions", "Show more", "Show less"),
                        onPlayAll = {},
                        onShuffle = {},
                        onArtistClick = {},
                        onTrackClick = { _, _, _ -> },
                        onTrackMenuClick = {},
                        artworkPainter = artPainter("art1.b64"),
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/onda-renders/album-page.png")
    }

    /**
     * The shell he actually sees: MOKA content, the real mini player, and the real OndaBottomBar.
     * Artwork is a real photograph over the network, not a drawn placeholder, so the wash and the
     * contrast are exercised on photography.
     */
    @Test
    fun appShell() {
        compose.setContent {
            MaterialTheme(colorScheme = RestyleColorScheme) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.Black, contentColor = Color.White) {
                    Column(Modifier.fillMaxSize().background(Color.Black)) {
                        Box(Modifier.weight(1f)) {
                            MokaHomeScreen(
                                shelves =
                                    listOf(
                                        MokaShelf(
                                            key = "recently",
                                            title = "Recently Played",
                                            style = MokaShelfStyle.COVERS,
                                            items =
                                                listOf(
                                                    MokaShelfItem("a", "Nocturne in Fluted Glass", "Clara Lindholm", artPainter("art1.b64")),
                                                    MokaShelfItem("b", "Late Night Drive", "Playlist", artPainter("art2.b64")),
                                                    MokaShelfItem("c", "Amber Corridor", "Clara Lindholm", artPainter("art3.b64")),
                                                ),
                                        ),
                                        MokaShelf(
                                            key = "made",
                                            title = "Made for You",
                                            style = MokaShelfStyle.ROWS,
                                            items =
                                                listOf(
                                                    MokaShelfItem("d", "Deep Focus", "Playlist \u00b7 2 hours", artPainter("art2.b64")),
                                                    MokaShelfItem("e", "Quiet Hours, Long Evenings", "Soren Halvorsen \u00b7 22 songs", artPainter("art3.b64")),
                                                ),
                                        ),
                                        MokaShelf(
                                            key = "new",
                                            title = "New Releases",
                                            style = MokaShelfStyle.COVERS,
                                            items =
                                                listOf(
                                                    MokaShelfItem("f", "Snowfield", "Soren Halvorsen", artPainter("art1.b64")),
                                                    MokaShelfItem("g", "Plaster & Oak", "Clara Lindholm", artPainter("art2.b64")),
                                                ),
                                        ),
                                    ),
                                onItemClick = {},
                                onSeeAll = {},
                            )
                        }
                        OndaBottomBar(selected = OndaTab.Library, onSelect = {})
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/onda-renders/shell-home.png")
    }
}


/**
 * Artwork fixtures. The photograph is embedded as base64 and decoded at test time, so the render
 * shows real photography without depending on the network: the image loader does not fetch in
 * this harness, and a drawn gradient would not exercise the wash.
 */
private fun artBytes(name: String): ByteArray {
    val stream = OndaRenderTest::class.java.classLoader!!.getResourceAsStream("moka/$name")
        ?: error("missing artwork fixture moka/$name")
    val text = stream.bufferedReader().use { it.readText() }.trim()
    return android.util.Base64.decode(text, android.util.Base64.DEFAULT)
}

private fun artPainter(name: String): Painter {
    val bytes = artBytes(name)
    val bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    return BitmapPainter(bitmap.asImageBitmap())
}

private fun artFile(
    context: android.content.Context,
    name: String,
): String {
    val file = java.io.File(context.cacheDir, name.removeSuffix(".b64") + ".jpg")
    if (!file.exists()) file.writeBytes(artBytes(name))
    return file.absolutePath
}

private fun cover(
    top: Long,
    bottom: Long,
): Painter = object : Painter() {
    override val intrinsicSize: Size = Size.Unspecified

    override fun DrawScope.onDraw() {
        drawRect(Brush.verticalGradient(listOf(Color(top), Color(bottom))))
        drawCircle(
            color = Color.White.copy(alpha = 0.10f),
            radius = size.minDimension * 0.34f,
            center = Offset(size.width * 0.32f, size.height * 0.42f),
        )
        drawRect(
            color = Color.Black.copy(alpha = 0.18f),
            topLeft = Offset(0f, size.height * 0.72f),
            size = Size(size.width, size.height * 0.28f),
        )
    }
}
