/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * MOKA player surface: the whole Now Playing presentation as plain values, so it can be rendered
 * in CI and iterated on without a device. The real screen keeps its view model and feeds this.
 *
 * The cover is the page. It fills the screen edge to edge, dissolves into a tinted gradient taken
 * from the artwork, and the controls sit on that gradient: no artwork square, no panel.
 */

package com.metrolist.shared.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.Icon
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.model.RepeatMode
import com.metrolist.shared.settings.displayName
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.MokaTransportIcons
import com.metrolist.shared.ui.theme.rememberArtworkSeedColor
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay

private val MokaInk = Color(0xFFFFFFFF)
/** The plate behind the contained artwork card while it loads. */
private val MokaChip = Color(0x1FFFFFFF)
private val MokaMuted = Color(0xB8FFFFFF)
private val MokaFaint = Color(0x7AFFFFFF)

/** What the MOKA player shows, with no view model, no connection and no Koin. */
data class OndaPlayerState(
    val title: String,
    val artist: String,
    val artistId: String? = null,
    /** Every credited artist, in order, so each name is its own tap target. */
    val artists: List<com.metrolist.shared.model.ArtistTiny> = emptyList(),
    val album: String? = null,
    val artworkUrl: String? = null,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val isFavorite: Boolean = false,
    val isShuffled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val progress: Float = 0f,
    val positionText: String = "0:00",
    val durationText: String = "0:00",
    val durationMillis: Long = 0L,
    val queue: List<OndaQueueRow> = emptyList(),
)

/** One row of the up-next list. */
data class OndaQueueRow(
    val title: String,
    val artist: String,
    val isCurrent: Boolean = false,
)

/** The page colour the artwork dissolves into: the artwork's own hue, pulled down to a dark tint. */
private fun mokaPageTint(seed: Color?): Color {
    if (seed == null) return Color(0xFF0C0B0A)
    val r = (seed.red * 0.20f + 0.03f).coerceIn(0f, 1f)
    val g = (seed.green * 0.20f + 0.03f).coerceIn(0f, 1f)
    val b = (seed.blue * 0.20f + 0.03f).coerceIn(0f, 1f)
    return Color(r, g, b, 1f)
}

@Composable
fun OndaPlayerSurface(
    state: OndaPlayerState,
    onBack: () -> Unit,
    onArtistClick: (String) -> Unit = {},
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit,
    onFavorite: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    modifier: Modifier = Modifier,
    onShowQueue: () -> Unit = {},
    onShowLyrics: () -> Unit = {},
    onHideLyrics: () -> Unit = {},
    onShowSleepTimer: () -> Unit = {},
    onShowMenu: () -> Unit = {},
    onSeekHaptic: () -> Unit = {},
    volume: Float = 1f,
    onVolumeChange: (Float) -> Unit = {},
    expandProgress: () -> Float = { 1f },
    lyricsVisible: Boolean = false,
    lyrics: @Composable (Modifier) -> Unit = {},
    onQueuePull: (Float) -> Unit = {},
) {
    val wash = rememberArtworkSeedColor(state.artworkUrl)
    val pageTint = mokaPageTint(wash)
    var barWidth by remember { mutableStateOf(1f) }
    var volWidth by remember { mutableStateOf(1f) }
    var seeking by remember { mutableStateOf(false) }
    var touchingVolume by remember { mutableStateOf(false) }
    // A bar thickens under the finger and eases back when it lets go. The value is read in
    // graphicsLayer, so a scrub never recomposes the page.
    val seekThickness by animateFloatAsState(
        targetValue = if (seeking) 1.9f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "seekThickness",
    )
    val volumeThickness by animateFloatAsState(
        targetValue = if (touchingVolume) 1.9f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "volumeThickness",
    )
    val shownProgress = state.progress.coerceIn(0f, 1f)
    // The queue answers a pull anywhere on the player, not just the bottom strip. The two
    // sliders own their own horizontal drags, so a pull that starts on them is ignored here.
    var seekBounds by remember { mutableStateOf(Rect.Zero) }
    var volBounds by remember { mutableStateOf(Rect.Zero) }
    var queuePull by remember { mutableStateOf(0f) }
    // MOKA: the lyrics are not a layer over the player. The cover recedes and the words take
    // the space it was using, so nothing is ever drawn on top of the title, the bar or the keys.
    val lyricsP by animateFloatAsState(
        targetValue = if (lyricsVisible) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "mokaLyricsCover",
    )

    Box(
        modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                // PointerInputScope is a Density, so the threshold converts here without a
                // LocalDensity import this file does not otherwise need.
                val queueOpenPx = 150.dp.toPx()
                var dragged = 0f
                var blocked = false
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        blocked = seekBounds.contains(offset) || volBounds.contains(offset)
                        dragged = 0f
                    },
                    onDragEnd = {
                        if (!blocked && dragged < -queueOpenPx * 0.35f) onShowQueue()
                        dragged = 0f
                        blocked = false
                        queuePull = 0f
                        onQueuePull(0f)
                    },
                    onDragCancel = {
                        dragged = 0f
                        blocked = false
                        queuePull = 0f
                        onQueuePull(0f)
                    },
                ) { change, dragAmount ->
                    if (!blocked) {
                        dragged = (dragged + dragAmount).coerceAtMost(0f)
                        queuePull = (-dragged / queueOpenPx).coerceIn(0f, 1f)
                        onQueuePull(queuePull)
                        change.consume()
                    }
                }
            },
    ) {
        if (state.artworkUrl != null) {
            AsyncImage(
                url = state.artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .fillMaxSize()
                        // The cover grows out of the mini player instead of arriving with the sheet.
                        // The drag value is read inside graphicsLayer, so the finger moves the draw
                        // and nothing recomposes per frame.
                        .graphicsLayer {
                            val p = expandProgress().coerceIn(0f, 1f)
                            val grow = 0.62f + 0.38f * p
                            val shrink = 1f - 0.45f * lyricsP
                            scaleX = grow * shrink
                            scaleY = grow * shrink
                            alpha = (0.18f + 0.82f * p) * (1f - 0.9f * lyricsP)
                        },
            )
        }

        // The dissolve. The cover keeps its own colours: a thin scrim at the very top for the status
        // bar, nothing at all through the middle, then one ramp into the page that is complete where
        // the words begin. Before this, 60% black covered the top half and the tint started at 40%.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.00f to Color.Black.copy(alpha = 0.22f),
                        0.10f to Color.Black.copy(alpha = 0.12f),
                        0.26f to Color.Black.copy(alpha = 0.03f),
                        0.40f to Color.Transparent,
                        0.48f to pageTint.copy(alpha = 0.55f),
                        0.56f to pageTint.copy(alpha = 0.95f),
                        0.62f to pageTint,
                        1.00f to pageTint,
                    ),
                ),
        )

        // The queue is a swipe up from the bottom edge now, not a button. The strip is invisible
        // and sits over the very bottom of the page so it never steals a tap from a control.
        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(26.dp)
                    .pointerInput(Unit) {
                        var dragged = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dragged = 0f },
                            onDragEnd = {
                                if (dragged < -36f) onShowQueue()
                                dragged = 0f
                            },
                        ) { _, dragAmount ->
                            dragged += dragAmount
                        }
                    },
        )

        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 26.dp),
        ) {
            Spacer(Modifier.height(10.dp))
            MokaPressTarget(onClick = onBack, modifier = Modifier.fillMaxWidth().height(28.dp)) {
                Box(
                    Modifier
                        .size(width = 40.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MokaFaint),
                )
            }

            Spacer(Modifier.height(if (lyricsVisible) 4.dp else 20.dp))

            // The cover's space. With the lyrics open this holds a thumbnail and the words; with
            // them closed it stays empty and the cover behind it does the work.
            Box(Modifier.weight(1f).fillMaxWidth()) {
                // Qualified on purpose: inside a Box the ColumnScope overload is in scope and
                // cannot be called here, so this names the plain one.
                androidx.compose.animation.AnimatedVisibility(
                    visible = lyricsVisible,
                    enter =
                        fadeIn(animationSpec = tween(280)) +
                            expandVertically(
                                animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
                            ),
                    exit =
                        fadeOut(animationSpec = tween(180)) +
                            shrinkVertically(animationSpec = tween(240)),
                ) {
                    // The words get the whole area. The small cover used to sit above them and cost
                    // 62dp of the top; it now sits with the song's name, where it belongs.
                    Column(Modifier.fillMaxSize()) {
                        // Clipped to its own area: no lyric line can ever paint outside it.
                        Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                            lyrics(Modifier.fillMaxSize())
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // The title gets the width, the two actions get the corners: 10dp of air before the
                // star and a 40dp hit target instead of 44dp, and a long name drops a size so it
                // shows more of itself in the same two lines.
                val isLongTitle = state.title.length > 24
                Column(Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = state.title,
                        color = MokaInk,
                        fontSize = if (isLongTitle) 26.sp else 31.sp,
                        lineHeight = if (isLongTitle) 31.sp else 36.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(5.dp))
                    // The artist line opens the artist page, but only when the track actually names
                    // one: a dead tap that lands on an empty page is worse than no tap at all.
                    val artistId = state.artistId
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.artworkUrl != null) {
                            Box(
                                Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White.copy(alpha = 0.08f)),
                            ) {
                                AsyncImage(
                                    url = state.artworkUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                        }
                        // Each credited artist is its own tap target. The line used to be one Text
                        // wired to the first artist's id, so every name opened the same artist.
                        if (state.artists.size > 1) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                state.artists.forEachIndexed { index, credited ->
                                    if (index > 0) {
                                        Text(text = ", ", color = MokaMuted, fontSize = 16.sp)
                                    }
                                    val creditedId = credited.id
                                    Text(
                                        text = credited.displayName,
                                        color = MokaMuted,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier =
                                            if (creditedId.isNullOrBlank()) {
                                                Modifier
                                            } else {
                                                Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .clickable { onArtistClick(creditedId) }
                                                    .padding(vertical = 2.dp, horizontal = 2.dp)
                                            },
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = state.artist,
                                color = MokaMuted,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier =
                                    if (artistId.isNullOrBlank()) {
                                        Modifier
                                    } else {
                                        Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { onArtistClick(artistId) }
                                            .padding(vertical = 2.dp, horizontal = 2.dp)
                                    },
                            )
                        }
                    }
                }
                MokaPressTarget(onClick = onFavorite, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = if (state.isFavorite) MetrolistIcons.Filled.Star else MetrolistIcons.Outlined.Star,
                        contentDescription = "Favourite",
                        tint = if (state.isFavorite) MokaInk else MokaMuted,
                        modifier = Modifier.size(26.dp),
                    )
                }
                // One overflow, as the reference has it. The menu behind it is the player menu the
                // platform already builds, so its actions are the same list the song menu uses.
                MokaPressTarget(onClick = onShowMenu, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = MetrolistIcons.Filled.MoreVert,
                        contentDescription = "More",
                        tint = MokaMuted,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .onSizeChanged { barWidth = it.width.toFloat().coerceAtLeast(1f) }
                        .onGloballyPositioned { seekBounds = it.boundsInRoot() }
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                onSeek((offset.x / barWidth).coerceIn(0f, 1f))
                            }
                        }
                        .pointerInput(Unit) {
                            // One tick when the drag starts and one when it ends. Never per frame:
                            // a haptic on every pixel of a scrub is a buzz, not feedback.
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    seeking = true
                                    onSeekHaptic()
                                },
                                onDragEnd = {
                                    seeking = false
                                    onSeekHaptic()
                                },
                                onDragCancel = { seeking = false },
                            ) { change, _ ->
                                onSeek((change.position.x / barWidth).coerceIn(0f, 1f))
                            }
                        }
                        .graphicsLayer { scaleY = seekThickness },
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0x3DFFFFFF)),
                )
                Box(
                    Modifier
                        .fillMaxWidth(shownProgress)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MokaInk),
                )
            }

            Row(Modifier.fillMaxWidth()) {
                Text(state.positionText, color = MokaFaint, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.weight(1f))
                // Minus-remaining, the way Apple Music counts down.
                Text(
                    text = "-" + ondaTimeText((state.durationMillis - (state.progress * state.durationMillis).toLong()).coerceAtLeast(0L)),
                    color = MokaFaint,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(Modifier.height(26.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Apple Music behaviour: a tap skips, a hold scrubs at 2x in that direction.
                OndaHoldSeekButton(
                    direction = -1,
                    progress = state.progress,
                    durationMillis = state.durationMillis,
                    onTap = onPrevious,
                    onSeek = onSeek,
                ) {
                    Icon(
                        imageVector = MokaTransportIcons.SkipBack,
                        contentDescription = "Previous",
                        tint = MokaInk,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(Modifier.width(24.dp))
                MokaPressTarget(onClick = onPlayPause, modifier = Modifier.size(64.dp)) {
                    // The glyph morphs between play and pause instead of swapping: the outgoing one
                    // shrinks away while the incoming one grows into place.
                    AnimatedContent(
                        targetState = state.isPlaying,
                        transitionSpec = {
                            (
                                fadeIn(tween(140)) +
                                    scaleIn(initialScale = 0.72f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                            ) togetherWith (fadeOut(tween(90)) + scaleOut(targetScale = 0.72f, animationSpec = tween(90)))
                        },
                        contentAlignment = Alignment.Center,
                        label = "mokaPlayMorph",
                    ) { playing ->
                        Icon(
                            imageVector = if (playing) MokaTransportIcons.Pause else MetrolistIcons.Filled.PlayArrow,
                            contentDescription = if (playing) "Pause" else "Play",
                            tint = MokaInk,
                            modifier = Modifier.size(46.dp),
                        )
                    }
                }
                Spacer(Modifier.width(24.dp))
                OndaHoldSeekButton(
                    direction = 1,
                    progress = state.progress,
                    durationMillis = state.durationMillis,
                    onTap = onNext,
                    onSeek = onSeek,
                ) {
                    Icon(
                        imageVector = MokaTransportIcons.SkipForward,
                        contentDescription = "Next",
                        tint = MokaInk,
                        modifier = Modifier.size(38.dp),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Volume: both speaker glyphs, same track as the seek bar.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Drawn rather than borrowed: this icon set has no volume glyph, and a wrong name
                // is a compile error where a small Canvas is not.
                MokaSpeakerGlyph(waves = 1)
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(24.dp)
                            .onSizeChanged { volWidth = it.width.toFloat().coerceAtLeast(1f) }
                            .onGloballyPositioned { volBounds = it.boundsInRoot() }
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragStart = { touchingVolume = true },
                                    onDragEnd = { touchingVolume = false },
                                    onDragCancel = { touchingVolume = false },
                                ) { change, _ ->
                                    onVolumeChange((change.position.x / volWidth).coerceIn(0f, 1f))
                                }
                            }
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    onVolumeChange((offset.x / volWidth).coerceIn(0f, 1f))
                                }
                            }
                            .graphicsLayer { scaleY = volumeThickness },
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(Color(0x3DFFFFFF)),
                    )
                    Box(
                        Modifier
                            .fillMaxWidth(volume.coerceIn(0f, 1f))
                            .height(3.dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(MokaInk),
                    )
                }
                Spacer(Modifier.width(10.dp))
                MokaSpeakerGlyph(waves = 2)
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Four bare glyphs. The queue has its own button now, not only the swipe and the
                // overflow: it is the most used of the four and it was the hardest to reach.
                MokaPressTarget(onClick = onShowSleepTimer, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Bedtime,
                        contentDescription = "Sleep timer",
                        tint = MokaMuted,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(26.dp))
                MokaPressTarget(onClick = onShowQueue, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = MetrolistIcons.AutoMirrored.Outlined.QueueMusic,
                        contentDescription = "Queue",
                        tint = MokaMuted,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(26.dp))
                // A toggle, not a one-way door: the same button closes the lyrics it opened, and
                // the tint says which state it is in.
                MokaPressTarget(onClick = { if (lyricsVisible) onHideLyrics() else onShowLyrics() }, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.Lyrics,
                        contentDescription = if (lyricsVisible) "Lyrics on, tap to hide" else "Lyrics off, tap to show",
                        tint = if (lyricsVisible) MokaInk else MokaMuted,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(26.dp))
                MokaPressTarget(onClick = onRepeat, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = when (state.repeatMode) {
                            RepeatMode.ONE -> MetrolistIcons.Filled.RepeatOne
                            RepeatMode.ALL -> MetrolistIcons.Filled.Repeat
                            else -> MetrolistIcons.Outlined.Repeat
                        },
                        contentDescription =
                            when (state.repeatMode) {
                                RepeatMode.ONE -> "Repeat one, tap to turn repeat off"
                                RepeatMode.ALL -> "Repeat all, tap to repeat one"
                                else -> "Repeat off, tap to repeat all"
                            },
                        tint = if (state.repeatMode == RepeatMode.OFF) MokaMuted else MokaInk,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            // The queue has a handle now. It is always drawn, so the pull is discoverable before
            // he has ever found the gesture, and it lifts with the drag so the pull feels attached.
            Box(
                modifier =
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .graphicsLayer { translationY = -queuePull * 16.dp.toPx() }
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.30f)),
            )

            Spacer(Modifier.height(22.dp))
        }
    }
}

private const val HOLD_SEEK_SPEED = 2f
private const val HOLD_SEEK_TICK_MILLIS = 200L
private const val HOLD_SEEK_START_MILLIS = 350L

/**
 * Where a press-and-hold scrub lands. Kept as a pure function so the behaviour can be tested
 * without a player: [elapsedMillis] of holding at [speed]x moves the position that many times
 * faster than real time, and the result never leaves the track.
 */
fun ondaHoldSeekFraction(
    startFraction: Float,
    elapsedMillis: Long,
    durationMillis: Long,
    speed: Float = HOLD_SEEK_SPEED,
): Float {
    if (durationMillis <= 0L) return startFraction.coerceIn(0f, 1f)
    val advanced = (elapsedMillis.toFloat() * speed) / durationMillis.toFloat()
    return (startFraction + advanced).coerceIn(0f, 1f)
}

/**
 * A transport button that skips on tap and scrubs while held.
 *
 * The scrub is driven by elapsed hold time rather than by fighting the player's position updates,
 * and it updates five times a second: at 2x that is a fifth of a second of movement per tick, which
 * is smooth to the eye and costs almost nothing on a weak GPU. Releasing, cancelling, or the
 * gesture being disposed all stop it, because the job is cancelled in the press block's finally.
 */
@Composable
private fun OndaHoldSeekButton(
    direction: Int,
    progress: Float,
    durationMillis: Long,
    onTap: () -> Unit,
    onSeek: (Float) -> Unit,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    Box(
        modifier =
            Modifier
                .size(38.dp)
                .pointerInput(direction, durationMillis) {
                    detectTapGestures(
                        onPress = {
                            var scrubbing = false
                            val start = progress
                            val job =
                                scope.launch {
                                    var elapsed = 0L
                                    while (isActive) {
                                        delay(HOLD_SEEK_TICK_MILLIS)
                                        elapsed += HOLD_SEEK_TICK_MILLIS
                                        if (elapsed < HOLD_SEEK_START_MILLIS) continue
                                        scrubbing = true
                                        onSeek(
                                            ondaHoldSeekFraction(
                                                startFraction = start,
                                                elapsedMillis = elapsed,
                                                durationMillis = durationMillis,
                                                speed = HOLD_SEEK_SPEED * direction,
                                            ),
                                        )
                                    }
                                }
                            try {
                                awaitRelease()
                            } finally {
                                job.cancel()
                                if (!scrubbing) onTap()
                            }
                        },
                    )
                },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun MokaSpeakerGlyph(waves: Int) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val bodyLeft = size.width * 0.12f
        val bodyRight = size.width * 0.42f
        val path = Path()
        path.moveTo(bodyLeft, size.height * 0.36f)
        path.lineTo(bodyRight, size.height * 0.36f)
        path.lineTo(size.width * 0.62f, size.height * 0.16f)
        path.lineTo(size.width * 0.62f, size.height * 0.84f)
        path.lineTo(bodyRight, size.height * 0.64f)
        path.lineTo(bodyLeft, size.height * 0.64f)
        path.close()
        drawPath(path, color = MokaMuted)
        repeat(waves) { index ->
            val inset = size.width * (0.16f + index * 0.18f)
            drawArc(
                color = MokaMuted,
                startAngle = -50f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(size.width * 0.52f + inset * 0.2f, size.height * 0.5f - inset),
                size = Size(inset * 2f, inset * 2f),
                style = Stroke(width = size.minDimension * 0.09f),
            )
        }
    }
}

fun ondaTimeText(millis: Long): String {
    if (millis <= 0L) return "0:00"
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${if (seconds < 10) "0$seconds" else "$seconds"}"
}











