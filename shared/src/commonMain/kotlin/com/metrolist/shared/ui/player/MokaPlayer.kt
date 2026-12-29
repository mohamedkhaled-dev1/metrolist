/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * MOKA: the Now Playing page, with the lyrics page and the queue sheet hosted over it.
 *
 * OndaPlayerSurface stays a pure value renderer so it can be rendered in CI without a player.
 * Everything that needs the view model lives here, which is the piece that was missing: the
 * surface's Lyrics and Queue labels set state that nothing rendered, so they looked dead.
 */

package com.metrolist.shared.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import coil3.compose.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.MokaTransportIcons
import com.metrolist.shared.ui.navigation.blockInput
import com.metrolist.shared.viewmodels.PlayerViewModel

/** The scrim the lyrics page and the queue sheet sit on, so the artwork still reads behind them. */
private val MokaOverlayScrim = Color(0xB3000000)

/**
 * A tap target that dips under the finger on a spring and comes back with a little overshoot.
 * The spring is the shared press spec, so every control on this page feels the same.
 */
@Composable
internal fun MokaPressTarget(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "mokaPress",
    )
    Box(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/**
 * The MOKA Now Playing page.
 *
 * The surface is the page; the lyrics and the queue are layered over it, driven by the same
 * uiState flags the stock player used. Haptics live at the call sites here rather than inside the
 * surface, so the surface keeps rendering in CI where there is no settings store.
 */
@Composable
internal fun MokaPlayer(
    state: OndaPlayerState,
    viewModel: PlayerViewModel,
    uiState: PlayerViewModel.PlayerUiState,
    isCasting: Boolean,
    isBuffering: Boolean,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit,
    onFavorite: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onArtistClick: (String) -> Unit,
    onShowSleepTimer: () -> Unit,
    modifier: Modifier = Modifier,
    volume: Float = 1f,
    onVolumeChange: (Float) -> Unit = {},
    expandProgress: () -> Float = { 1f },
) {
    val haptics = rememberMetrolistHaptics()
    // The queue follows the pull before it is open, so the gesture feels attached to the finger.
    var queuePull by remember { mutableStateOf(0f) }
    Box(modifier.fillMaxSize()) {
        OndaPlayerSurface(
            state = state,
            onBack = onBack,
            onArtistClick = { id ->
                haptics.perform(HapticEvent.PRESS)
                onArtistClick(id)
            },
            onPlayPause = {
                haptics.perform(HapticEvent.PRESS)
                onPlayPause()
            },
            onPrevious = {
                haptics.perform(HapticEvent.PRESS)
                onPrevious()
            },
            onNext = {
                haptics.perform(HapticEvent.PRESS)
                onNext()
            },
            onSeek = onSeek,
            onFavorite = {
                haptics.toggle(!state.isFavorite)
                onFavorite()
            },
            onShuffle = {
                haptics.toggle(!state.isShuffled)
                onShuffle()
            },
            onRepeat = {
                haptics.perform(HapticEvent.PRESS)
                onRepeat()
            },
            onShowLyrics = {
                haptics.toggle(true)
                viewModel.setLyricsVisible(!uiState.isLyricsVisible)
            },
            onHideLyrics = {
                haptics.toggle(false)
                viewModel.setLyricsVisible(false)
            },
            onShowQueue = {
                haptics.toggle(true)
                viewModel.setQueueVisible(true)
            },
            onShowSleepTimer = onShowSleepTimer,
            onSeekHaptic = { haptics.perform(HapticEvent.PRESS) },
            volume = volume,
            onVolumeChange = onVolumeChange,
            expandProgress = expandProgress,
            lyricsVisible = uiState.isLyricsVisible,
            onQueuePull = { queuePull = it },
            lyrics = {
                LyricsViewWithPosition(
                    viewModel = viewModel,
                    lyrics = uiState.lyrics,
                    songwriters = uiState.lyricsSongwriters,
                    agents = uiState.lyricsAgents,
                    provider = uiState.lyricsProvider,
                    timingOffsetMs = uiState.lyricsOffsetMs,
                    onSeek = viewModel::seekToPosition,
                    isLoading = uiState.isLyricsLoading,
                    textColor = Color.White,
                    isCasting = isCasting,
                    isBuffering = isBuffering,
                )
            },
            modifier = Modifier.fillMaxSize(),
        )


        MokaQueueSheet(
            visible = uiState.isQueueVisible,
            pull = queuePull,
            viewModel = viewModel,
            onShowSleepTimer = onShowSleepTimer,
            onNavigateToArtist = onArtistClick,
            onClose = { viewModel.setQueueVisible(false) },
        )
    }
}

/**
 * Lyrics take the page, the way the reference does: the artwork's colour stays behind a scrim,
 * the words sit on top, and the chevron puts the player back.
 */
@Composable
private fun MokaLyricsPage(
    visible: Boolean,
    uiState: PlayerViewModel.PlayerUiState,
    viewModel: PlayerViewModel,
    isCasting: Boolean,
    isBuffering: Boolean,
    onClose: () -> Unit,
    artworkUrl: String? = null,
    isPlaying: Boolean = false,
    onPlayPause: () -> Unit = {},
    onPrevious: () -> Unit = {},
    onNext: () -> Unit = {},
) {
    AnimatedVisibility(
        visible = visible,
        enter =
            fadeIn(animationSpec = tween(200)) +
                slideInVertically(
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { height -> height / 8 },
                ),
        exit =
            fadeOut(animationSpec = tween(160)) +
                slideOutVertically(animationSpec = tween(200), targetOffsetY = { height -> height / 10 }),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(MokaOverlayScrim)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 6.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = uiState.currentSong?.title.orEmpty(),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = uiState.currentSong?.artists?.joinToString(", ") { it.name }.orEmpty(),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                MokaPressTarget(onClick = onClose, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = MetrolistIcons.Rounded.KeyboardArrowDown,
                        contentDescription = "Close lyrics",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp)) {
                LyricsViewWithPosition(
                    viewModel = viewModel,
                    lyrics = uiState.lyrics,
                    songwriters = uiState.lyricsSongwriters,
                    agents = uiState.lyricsAgents,
                    provider = uiState.lyricsProvider,
                    timingOffsetMs = uiState.lyricsOffsetMs,
                    onSeek = viewModel::seekToPosition,
                    isLoading = uiState.isLyricsLoading,
                    textColor = Color.White,
                    isCasting = isCasting,
                    isBuffering = isBuffering,
                )
            }

            // The artwork shrinks to a card at the bottom and the transport sits under it, so the
            // words keep the page while the controls stay in reach.
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.08f)),
                ) {
                    if (artworkUrl != null) {
                        AsyncImage(
                            model = artworkUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = uiState.currentSong?.title.orEmpty(),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = uiState.currentSong?.artists?.joinToString(", ") { it.name }.orEmpty(),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MokaPressTarget(onClick = onPrevious, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = MokaTransportIcons.SkipBack,
                        contentDescription = "Previous",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Spacer(Modifier.width(28.dp))
                MokaPressTarget(onClick = onPlayPause, modifier = Modifier.size(56.dp)) {
                    Icon(
                        imageVector = if (isPlaying) MokaTransportIcons.Pause else MetrolistIcons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(44.dp),
                    )
                }
                Spacer(Modifier.width(28.dp))
                MokaPressTarget(onClick = onNext, modifier = Modifier.size(44.dp)) {
                    Icon(
                        imageVector = MokaTransportIcons.SkipForward,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        }
    }
}

/**
 * The queue rides up from the bottom as a sheet. QueueScreen is the same one the stock player
 * used, so drag, swipe, reorder and undo all keep working.
 */
@Composable
private fun MokaQueueSheet(
    visible: Boolean,
    pull: Float = 0f,
    viewModel: PlayerViewModel,
    onShowSleepTimer: () -> Unit,
    onNavigateToArtist: (String) -> Unit,
    onClose: () -> Unit,
) {
    // How far the sheet has been dragged down from its resting place. The grabber owns this, the
    // sheet only reads it, so the drag moves the draw and not a recomposition of the list.
    var sheetDrag by remember { mutableStateOf(0f) }
    AnimatedVisibility(
        visible = visible || pull > 0f,
        enter =
            fadeIn(animationSpec = tween(160)) +
                slideInVertically(
                    animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { height -> height },
                ),
        exit =
            fadeOut(animationSpec = tween(140)) +
                slideOutVertically(animationSpec = tween(200), targetOffsetY = { height -> height }),
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClose,
                    ),
            )
            Surface(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .fillMaxHeight(0.86f)
                        // While the finger is still pulling, the sheet rides with it; once it is
                        // open, the grabber's drag takes over.
                        .graphicsLayer {
                            if (!visible) translationY = size.height * (1f - pull) else translationY = sheetDrag
                        }
                        .blockInput(!visible),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Column(Modifier.fillMaxSize()) {
                    // The queue is a sheet, so it has to be dismissible the way a sheet is: a handle
                    // that drags it down, and a back gesture that closes it before the player.
                    MokaQueueGrabber(
                        visible = visible,
                        onDrag = { sheetDrag = it },
                        onDismiss = onClose,
                    )
                    QueueScreen(
                        onClose = onClose,
                        onShowSleepTimer = onShowSleepTimer,
                        onNavigateToArtist = onNavigateToArtist,
                        modifier = Modifier.fillMaxSize(),
                        viewModel = viewModel,
                        backHandlerEnabled = visible,
                        // The queue is the innermost surface, so it consumes back first: queue, then
                        // lyrics, then the player, which is the order the reference has.
                        handleDismissalBack = true,
                    )
                }
            }
        }
    }
}

/**
 * The queue's handle. It is the only place the sheet listens for a vertical drag, so dragging the
 * list still scrolls it and dragging the handle moves the sheet: one gesture, one owner.
 */
@Composable
private fun MokaQueueGrabber(
    visible: Boolean,
    onDrag: (Float) -> Unit,
    onDismiss: () -> Unit,
) {
    var total by remember { mutableStateOf(0f) }
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(28.dp)
                .pointerInput(visible) {
                    if (!visible) return@pointerInput
                    val dismissAt = 96.dp.toPx()
                    detectVerticalDragGestures(
                        onDragStart = { total = 0f },
                        onDragEnd = {
                            val shouldClose = total > dismissAt
                            total = 0f
                            onDrag(0f)
                            if (shouldClose) onDismiss()
                        },
                        onDragCancel = {
                            total = 0f
                            onDrag(0f)
                        },
                    ) { change, dragAmount ->
                        total = (total + dragAmount).coerceAtLeast(0f)
                        onDrag(total)
                        change.consume()
                    }
                },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(width = 36.dp, height = 4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.30f)),
        )
    }
}
