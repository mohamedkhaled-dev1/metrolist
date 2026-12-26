/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.mandatorySystemGestures
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidthIn
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.metrolist.shared.api.artwork.CanvasContentSource
import com.metrolist.shared.api.lyrics.LyricsUtils
import com.metrolist.shared.cast.CastState
import com.metrolist.shared.constants.QueuePeekHeight
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.album_art
import com.metrolist.shared.generated.resources.cast
import com.metrolist.shared.generated.resources.collapse
import com.metrolist.shared.generated.resources.expand
import com.metrolist.shared.generated.resources.lyrics
import com.metrolist.shared.generated.resources.menu_seek_backward
import com.metrolist.shared.generated.resources.menu_seek_forward
import com.metrolist.shared.generated.resources.more_lyrics_options
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.now_playing
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.playback_reconnecting
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.queue
import com.metrolist.shared.generated.resources.repeat
import com.metrolist.shared.generated.resources.seek_feedback_description
import com.metrolist.shared.generated.resources.seek_feedback_seconds
import com.metrolist.shared.generated.resources.share
import com.metrolist.shared.generated.resources.sleep_timer
import com.metrolist.shared.generated.resources.small_album_art
import com.metrolist.shared.generated.resources.song
import com.metrolist.shared.generated.resources.switch_to_audio
import com.metrolist.shared.generated.resources.switch_to_video
import com.metrolist.shared.generated.resources.unknown
import com.metrolist.shared.generated.resources.unlike
import com.metrolist.shared.generated.resources.video
import com.metrolist.shared.playback.LocalPlayerSession
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.PlayerBackgroundStyle
import com.metrolist.shared.settings.PlayerThumbnailStyle
import com.metrolist.shared.settings.PlayerType
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.LocalIsInPipMode
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.LocalPlayerImmersiveMode
import com.metrolist.shared.ui.components.BlurredArtworkBackground
import com.metrolist.shared.ui.components.BottomSheet
import com.metrolist.shared.ui.components.BottomSheetState
import com.metrolist.shared.ui.components.COLLAPSED_ANCHOR
import com.metrolist.shared.ui.components.CrossfadeArtwork
import com.metrolist.shared.ui.components.EXPANDED_ANCHOR
import com.metrolist.shared.ui.components.LiquidBackground
import com.metrolist.shared.ui.components.LoadingScreen
import com.metrolist.shared.ui.components.LocalPlayerAdaptiveBackdrop
import com.metrolist.shared.ui.components.LocalPlayerAppColorScheme
import com.metrolist.shared.ui.components.LocalPlayerArtworkPrefetchUrls
import com.metrolist.shared.ui.components.LocalPlayerBackdropIsDark
import com.metrolist.shared.ui.components.LocalPlayerControlBlendMode
import com.metrolist.shared.ui.components.PlayerControlColors
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.components.PlayerPrimaryControls
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.components.SleepTimerDialog
import com.metrolist.shared.ui.components.TopRoundedSurfaceShape
import com.metrolist.shared.ui.components.VintageAudioVideoModeSwitcher
import com.metrolist.shared.ui.components.VintageClassicActionButtons
import com.metrolist.shared.ui.components.VintageClassicBottomBar
import com.metrolist.shared.ui.components.VintageClassicControls
import com.metrolist.shared.ui.components.VintageClassicControlsText
import com.metrolist.shared.ui.components.VintagePlayerControls
import com.metrolist.shared.ui.components.adaptivePlayerControlContainerColor
import com.metrolist.shared.ui.components.adaptivePlayerControlContentColor
import com.metrolist.shared.ui.components.adjacentArtworkUrls
import com.metrolist.shared.ui.components.classicPlayerControlContainerColor
import com.metrolist.shared.ui.components.classicPlayerControlContentColor
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.components.formatSleepTimerRemaining
import com.metrolist.shared.ui.components.hasPreviousTrack
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.isLightPlayerAppTheme
import com.metrolist.shared.ui.components.lyrics.LyricsContrastScrim
import com.metrolist.shared.ui.components.lyrics.LyricsOffsetEditor
import com.metrolist.shared.ui.components.nextArtworkUrl
import com.metrolist.shared.ui.components.playbackMarquee
import com.metrolist.shared.ui.components.playerAccentContainerColor
import com.metrolist.shared.ui.components.playerAccentContentColor
import com.metrolist.shared.ui.components.playerControlBlend
import com.metrolist.shared.ui.components.playerControlContentColor
import com.metrolist.shared.ui.components.playerInactiveControlContainerColor
import com.metrolist.shared.ui.components.playerOnAccentContentColor
import com.metrolist.shared.ui.components.previousArtworkUrl
import com.metrolist.shared.ui.components.rememberBottomSheetState
import com.metrolist.shared.ui.components.rememberTrackMarquee
import com.metrolist.shared.ui.components.sheetBackContent
import com.metrolist.shared.ui.components.usesAdaptiveMonochromePlayerControls
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.NavigationBackHandler
import com.metrolist.shared.ui.navigation.blockInput
import com.metrolist.shared.ui.theme.ComponentShapes
import com.metrolist.shared.ui.theme.LocalPlayerDarkThemeColorScheme
import com.metrolist.shared.ui.utils.supportsNativeBlur
import com.metrolist.shared.utils.Logger
import com.metrolist.shared.viewmodels.PlayerViewModel
import com.metrolist.shared.youtube.playback.PlaybackEventKind
import com.metrolist.shared.youtube.playback.PlaybackEventLog
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import com.metrolist.shared.model.RepeatMode

private const val ARTWORK_TRACK_CHANGE_TIMEOUT_MS = 5_000L
private const val ARTWORK_RESTART_POSITION_DELTA_MS = 1_000L
private const val ARTWORK_FLING_VELOCITY_THRESHOLD_PX_PER_SECOND = 500f

/** Gap between adjacent artwork panes during a swipe. */
private val ARTWORK_SWIPE_PANE_SPACING = 32.dp

/** Shows neighboring artwork during swipes, respecting RTL and optional landscape padding. */
@Composable
internal fun ArtworkSwipeBox(
    enabled: Boolean,
    sensitivity: Float,
    canNavigatePrevious: Boolean,
    canNavigateNext: Boolean,
    previousArtworkUrl: String?,
    nextArtworkUrl: String?,
    trackKey: String?,
    trackArtworkUrl: String?,
    replacementArtworkReady: Boolean,
    currentPositionFlow: StateFlow<Long>,
    playbackTrackKey: () -> String?,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.Center,
    swipeEdgePadding: Dp = 0.dp,
    adjacentArtwork: @Composable BoxScope.(url: String) -> Unit,
    overlay: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val leftPaneUrl = if (isRtl) nextArtworkUrl else previousArtworkUrl
    val rightPaneUrl = if (isRtl) previousArtworkUrl else nextArtworkUrl
    val onSettleFromLeft by rememberUpdatedState(if (isRtl) onNext else onPrevious)
    val onSettleFromRight by rememberUpdatedState(if (isRtl) onPrevious else onNext)
    val currentTrackKey by rememberUpdatedState(trackKey)
    val currentTrackArtworkUrl by rememberUpdatedState(trackArtworkUrl)
    val currentPlaybackTrackKey by rememberUpdatedState(playbackTrackKey)
    val currentReplacementArtworkReady by rememberUpdatedState(replacementArtworkReady)
    // Keep gesture callbacks current across track changes.
    val currentLeftPaneUrl by rememberUpdatedState(leftPaneUrl)
    val currentRightPaneUrl by rememberUpdatedState(rightPaneUrl)
    // Navigation follows queue position even when a neighbor has no distinct artwork.
    val currentCanSettleFromLeft by rememberUpdatedState(if (isRtl) canNavigateNext else canNavigatePrevious)
    val currentCanSettleFromRight by rememberUpdatedState(if (isRtl) canNavigatePrevious else canNavigateNext)

    var containerWidthPx by remember { mutableFloatStateOf(0f) }
    val paneSpacingPx = with(LocalDensity.current) { ARTWORK_SWIPE_PANE_SPACING.toPx() }
    val edgePaddingPx = with(LocalDensity.current) { swipeEdgePadding.toPx() }
    // Width of the artwork's travel lane.
    val paneWidthPx = (containerWidthPx - 2 * edgePaddingPx).coerceAtLeast(0f)
    val offset = remember { Animatable(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    val displayedOffsetPx = if (isDragging) dragOffsetPx else offset.value
    val scope = rememberCoroutineScope()
    val settleSpec =
        remember { spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium) }

    // Freeze neighboring artwork URLs until the track-change animation completes.
    var frozenLeftUrl by remember { mutableStateOf<String?>(null) }
    var frozenRightUrl by remember { mutableStateOf<String?>(null) }
    var freezePanes by remember { mutableStateOf(false) }
    // Hold settled artwork until replacement loads (-1 = left, 1 = right, 0 = none).
    var holdSide by remember { mutableStateOf(0) }
    // Cancel obsolete settles so older swipes cannot reset newer state.
    var settleJob by remember { mutableStateOf<Job?>(null) }
    var settleGeneration by remember { mutableIntStateOf(0) }
    // Block another navigation until playback confirms the requested entry.
    val navigationRequested = remember { mutableStateOf(false) }
    val shownLeftUrl = if (freezePanes) frozenLeftUrl else leftPaneUrl
    val shownRightUrl = if (freezePanes) frozenRightUrl else rightPaneUrl

    Box(
        contentAlignment = contentAlignment,
        modifier =
            modifier
                .then(if (swipeEdgePadding > 0.dp) Modifier.clipToBounds() else Modifier)
                .onSizeChanged { containerWidthPx = it.width.toFloat() }
                .pointerInput(enabled, sensitivity, swipeEdgePadding, isRtl) {
                    if (!enabled) return@pointerInput
                    val velocityTracker = VelocityTracker()

                    fun clampDragOffset(value: Float): Float {
                        val travel = (size.width.toFloat() - 2 * edgePaddingPx).coerceAtLeast(0f) + paneSpacingPx
                        val minOffset = if (currentCanSettleFromRight) -travel else 0f
                        val maxOffset = if (currentCanSettleFromLeft) travel else 0f
                        return value.coerceIn(minOffset, maxOffset)
                    }

                    fun launchSettle(
                        settleDirection: Int,
                        keyAtDragStart: String?,
                        leftAtRelease: String?,
                        rightAtRelease: String?,
                        paneWidth: Float,
                        velocityX: Float,
                        offsetAtRelease: Float,
                    ) {
                        navigationRequested.value = settleDirection != 0
                        val generation = ++settleGeneration
                        settleJob =
                            scope.launch {
                                suspend fun awaitTrackHandoff(
                                    positionBeforeNavigation: Long,
                                    previewUrl: String,
                                ): Boolean? {
                                    // UI queue updates can lag a backend position reset during a skip.
                                    val transition =
                                        withTimeoutOrNull(ARTWORK_TRACK_CHANGE_TIMEOUT_MS) {
                                            combine(
                                                snapshotFlow { currentTrackKey },
                                                currentPositionFlow,
                                            ) { trackKey, position ->
                                                trackKey to position
                                            }.first { (trackKey, position) ->
                                                trackKey != keyAtDragStart ||
                                                    (
                                                        position < positionBeforeNavigation - ARTWORK_RESTART_POSITION_DELTA_MS &&
                                                            currentPlaybackTrackKey() == keyAtDragStart
                                                    )
                                            }
                                        } ?: return false
                                    val handoffTrackKey = transition.first
                                    if (settleGeneration != generation) return null
                                    navigationRequested.value = false
                                    if (handoffTrackKey == keyAtDragStart || currentTrackArtworkUrl != previewUrl) return false
                                    val artworkHandoff =
                                        withTimeoutOrNull(ARTWORK_TRACK_CHANGE_TIMEOUT_MS) {
                                            snapshotFlow { currentTrackKey to currentReplacementArtworkReady }
                                                .first { (trackKey, ready) -> trackKey != handoffTrackKey || ready }
                                        }
                                    return artworkHandoff?.first == handoffTrackKey
                                }

                                try {
                                    offset.snapTo(offsetAtRelease)
                                    if (settleGeneration == generation) isDragging = false
                                    if (settleDirection == 0 || currentPlaybackTrackKey() != keyAtDragStart) {
                                        offset.animateTo(0f, settleSpec)
                                        return@launch
                                    }
                                    val isFromLeft = settleDirection > 0
                                    val previewUrl = if (isFromLeft) leftAtRelease else rightAtRelease
                                    val navigate = if (isFromLeft) onSettleFromLeft else onSettleFromRight
                                    if (previewUrl == null) {
                                        if (currentPlaybackTrackKey() == keyAtDragStart) navigate()
                                        offset.animateTo(0f, settleSpec)
                                        return@launch
                                    }
                                    frozenLeftUrl = leftAtRelease
                                    frozenRightUrl = rightAtRelease
                                    freezePanes = true
                                    offset.animateTo(
                                        settleDirection * (paneWidth + paneSpacingPx),
                                        settleSpec,
                                        initialVelocity =
                                            if (isFromLeft) {
                                                velocityX.coerceIn(0f, paneWidth * 1.5f)
                                            } else {
                                                velocityX.coerceIn(-paneWidth * 1.5f, 0f)
                                            },
                                    )
                                    if (currentPlaybackTrackKey() == keyAtDragStart) {
                                        val positionBeforeNavigation = currentPositionFlow.value
                                        navigate()
                                        holdSide = -settleDirection
                                        offset.snapTo(0f)
                                        if (awaitTrackHandoff(positionBeforeNavigation, previewUrl) == false &&
                                            settleGeneration == generation
                                        ) {
                                            holdSide = 0
                                        }
                                    } else {
                                        // Playback advanced during the gesture; never skip a second track.
                                        offset.snapTo(0f)
                                    }
                                } finally {
                                    // Only the active settle may clear held artwork state.
                                    if (settleGeneration == generation) {
                                        isDragging = false
                                        dragOffsetPx = 0f
                                        navigationRequested.value = false
                                        holdSide = 0
                                        freezePanes = false
                                    }
                                }
                            }
                    }

                    try {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val keyAtDragStart = currentTrackKey
                            velocityTracker.resetTracking()
                            velocityTracker.addPointerInputChange(down)
                            var overSlop = 0f
                            val drag =
                                awaitHorizontalTouchSlopOrCancellation(down.id) { change, amount ->
                                    overSlop = amount
                                    velocityTracker.addPointerInputChange(change)
                                    change.consume()
                                }
                            if (drag == null) {
                                velocityTracker.resetTracking()
                                return@awaitEachGesture
                            }
                            if (navigationRequested.value) {
                                velocityTracker.resetTracking()
                                return@awaitEachGesture
                            }

                            // Apply every pointer delta before handling release, so fast flicks cannot use stale offsets.
                            settleGeneration += 1
                            settleJob?.cancel()
                            settleJob = null
                            navigationRequested.value = false
                            holdSide = 0
                            freezePanes = false
                            isDragging = true
                            dragOffsetPx = 0f
                            var gestureOffsetPx = clampDragOffset(overSlop)
                            dragOffsetPx = gestureOffsetPx
                            val completed =
                                horizontalDrag(drag.id) { change ->
                                    velocityTracker.addPointerInputChange(change)
                                    gestureOffsetPx = clampDragOffset(gestureOffsetPx + change.positionChange().x)
                                    dragOffsetPx = gestureOffsetPx
                                    change.consume()
                                }
                            if (!completed) {
                                velocityTracker.resetTracking()
                                val offsetAtCancel = gestureOffsetPx
                                val generation = settleGeneration
                                settleJob =
                                    scope.launch {
                                        try {
                                            offset.snapTo(offsetAtCancel)
                                            if (settleGeneration == generation) isDragging = false
                                            offset.animateTo(0f, settleSpec)
                                        } finally {
                                            if (settleGeneration == generation) {
                                                isDragging = false
                                                dragOffsetPx = 0f
                                            }
                                        }
                                    }
                                return@awaitEachGesture
                            }

                            // The up event lets the tracker discard movement before a stationary hold.
                            currentEvent.changes.firstOrNull { it.changedToUpIgnoreConsumed() }?.let { release ->
                                velocityTracker.addPointerInputChange(release)
                            }
                            val velocityX = velocityTracker.calculateVelocity().x
                            velocityTracker.resetTracking()
                            val paneWidth = (size.width.toFloat() - 2 * edgePaddingPx).coerceAtLeast(0f)
                            val threshold = artworkSwipeThresholdPx(paneWidth + paneSpacingPx, sensitivity)
                            val isFling =
                                velocityX >= ARTWORK_FLING_VELOCITY_THRESHOLD_PX_PER_SECOND ||
                                    velocityX <= -ARTWORK_FLING_VELOCITY_THRESHOLD_PX_PER_SECOND
                            val canLeftAtRelease = currentCanSettleFromLeft
                            val canRightAtRelease = currentCanSettleFromRight
                            val settleFromLeft =
                                canLeftAtRelease &&
                                    if (isFling) velocityX > 0f else gestureOffsetPx >= threshold
                            val settleFromRight =
                                canRightAtRelease &&
                                    if (isFling) velocityX < 0f else gestureOffsetPx <= -threshold
                            val leftAtRelease = currentLeftPaneUrl
                            val rightAtRelease = currentRightPaneUrl
                            val offsetAtRelease = gestureOffsetPx
                            val settleDirection =
                                when {
                                    settleFromLeft -> 1
                                    settleFromRight -> -1
                                    else -> 0
                                }
                            launchSettle(
                                settleDirection = settleDirection,
                                keyAtDragStart = keyAtDragStart,
                                leftAtRelease = leftAtRelease,
                                rightAtRelease = rightAtRelease,
                                paneWidth = paneWidth,
                                velocityX = velocityX,
                                offsetAtRelease = offsetAtRelease,
                            )
                        }
                    } finally {
                        settleGeneration += 1
                        settleJob?.cancel()
                        settleJob = null
                        isDragging = false
                        dragOffsetPx = 0f
                        navigationRequested.value = false
                        holdSide = 0
                        freezePanes = false
                        frozenLeftUrl = null
                        frozenRightUrl = null
                        withContext(NonCancellable) {
                            offset.snapTo(0f)
                        }
                    }
                },
    ) {
        // Keep neighboring images loaded so they appear immediately during a swipe.
        if (enabled) {
            shownLeftUrl?.let { url ->
                Box(
                    contentAlignment = contentAlignment,
                    modifier =
                        Modifier
                            .matchParentSize()
                            .padding(horizontal = swipeEdgePadding)
                            .zIndex(if (holdSide == -1) 1f else 0f)
                            .graphicsLayer {
                                alpha = if (holdSide == -1 || displayedOffsetPx != 0f) 1f else 0f
                                translationX =
                                    if (holdSide == -1) 0f else displayedOffsetPx - paneWidthPx - paneSpacingPx
                            },
                ) {
                    adjacentArtwork(url)
                }
            }
            shownRightUrl?.let { url ->
                Box(
                    contentAlignment = contentAlignment,
                    modifier =
                        Modifier
                            .matchParentSize()
                            .padding(horizontal = swipeEdgePadding)
                            .zIndex(if (holdSide == 1) 1f else 0f)
                            .graphicsLayer {
                                alpha = if (holdSide == 1 || displayedOffsetPx != 0f) 1f else 0f
                                translationX =
                                    if (holdSide == 1) 0f else displayedOffsetPx + paneWidthPx + paneSpacingPx
                            },
                ) {
                    adjacentArtwork(url)
                }
            }
        }
        Box(
            contentAlignment = contentAlignment,
            modifier = Modifier.graphicsLayer { translationX = displayedOffsetPx },
            content = content,
        )
        Box(
            contentAlignment = contentAlignment,
            modifier = Modifier.matchParentSize().zIndex(2f),
            content = overlay,
        )
    }
}

@Composable
internal fun Modifier.artworkSeekGestures(
    seekEnabled: Boolean,
    stepMs: Long,
    onTap: (() -> Unit)?,
    tapLabel: String?,
    progressive: Boolean = false,
    onSeek: (Long) -> Unit,
): Modifier {
    if (!seekEnabled && onTap != null) {
        return focusOutline(RoundedCornerShape(PlayerArtworkCornerRadius)).clickable(
            interactionSource = null,
            indication = null,
            onClickLabel = tapLabel,
            onClick = onTap,
        )
    }
    if (!seekEnabled) return this
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnSeek by rememberUpdatedState(onSeek)
    val currentProgressive by rememberUpdatedState(progressive)
    var skipMultiplier by remember { mutableStateOf(1) }
    var lastTapMark by remember { mutableStateOf<TimeMark?>(null) }
    return this
        .focusOutline(RoundedCornerShape(PlayerArtworkCornerRadius))
        .semantics {
            if (onTap != null) {
                role = Role.Button
                onClick(label = tapLabel) {
                    onTap()
                    true
                }
            }
        }.onKeyEvent { event ->
            if (onTap != null && (event.key == Key.Enter || event.key == Key.DirectionCenter || event.key == Key.Spacebar)) {
                if (event.type == KeyEventType.KeyUp) onTap()
                true
            } else {
                false
            }
        }.focusable(enabled = onTap != null)
        .pointerInput(stepMs) {
            detectTapGestures(
                onTap = { currentOnTap?.invoke() },
                onDoubleTap = { offset ->
                    val elapsedMs = lastTapMark?.elapsedNow()?.inWholeMilliseconds ?: Long.MAX_VALUE
                    skipMultiplier =
                        if (currentProgressive) nextSeekMultiplier(skipMultiplier, elapsedMs) else 1
                    lastTapMark = TimeSource.Monotonic.markNow()
                    val amount = stepMs * skipMultiplier
                    currentOnSeek(if (offset.x < size.width / 2f) -amount else amount)
                },
            )
        }
}

internal fun nextSeekMultiplier(
    previousMultiplier: Int,
    elapsedMs: Long,
    thresholdMs: Long = 1_000L,
): Int = if (elapsedMs in 0 until thresholdMs) previousMultiplier + 1 else 1

internal data class SeekFeedback(
    val deltaMs: Long,
    val nonce: Int,
)

@Composable
internal fun SeekFeedbackOverlay(
    feedback: SeekFeedback?,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val spatialSpec =
        MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val effectsSpec =
        MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val deltaMs = feedback?.deltaMs ?: 0L
    val forward = deltaMs >= 0L
    val label = stringResource(Res.string.seek_feedback_seconds, (abs(deltaMs) / 1000L).toInt())
    val directionLabel = stringResource(if (forward) Res.string.menu_seek_forward else Res.string.menu_seek_backward)
    val seekDescription = stringResource(Res.string.seek_feedback_description, directionLabel, label)
    val density = LocalDensity.current
    val nudgeDistance = with(density) { 12.dp.toPx() }
    val supportsBlur = supportsNativeBlur()
    val labelShadow =
        remember(density) {
            Shadow(
                color = Color.Black.copy(alpha = 0.55f),
                offset = Offset(0f, with(density) { 1.dp.toPx() }),
                blurRadius = with(density) { 6.dp.toPx() },
            )
        }

    val arrowNudge = remember { Animatable(0f) }
    LaunchedEffect(feedback?.nonce) {
        if (feedback == null) return@LaunchedEffect
        arrowNudge.snapTo(if (forward) nudgeDistance else -nudgeDistance)
        arrowNudge.animateTo(0f, animationSpec = spatialSpec)
    }

    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(initialScale = 0.7f, animationSpec = spatialSpec) + fadeIn(animationSpec = effectsSpec),
        exit = scaleOut(targetScale = 0.9f, animationSpec = spatialSpec) + fadeOut(animationSpec = effectsSpec),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier =
                Modifier
                    .size(96.dp)
                    .semantics(mergeDescendants = true) {
                        contentDescription = seekDescription
                        liveRegion = LiveRegionMode.Polite
                    },
        ) {
            Box(modifier = Modifier.size(32.dp)) {
                if (supportsBlur) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.FastForward,
                        contentDescription = null,
                        tint = Color.Black.copy(alpha = 0.45f),
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .offset(y = 1.dp)
                                .blur(6.dp, BlurredEdgeTreatment.Unbounded)
                                .graphicsLayer {
                                    if (!forward) scaleX = -1f
                                    translationX = arrowNudge.value
                                },
                    )
                }
                Icon(
                    imageVector = MetrolistIcons.Outlined.FastForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                if (!forward) scaleX = -1f
                                translationX = arrowNudge.value
                            },
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, shadow = labelShadow),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    bottomSheetState: BottomSheetState,
    onClose: () -> Unit = {},
    onNavigateToAlbum: (String) -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToListenTogether: () -> Unit = {},
    onNavigateToIntegrations: () -> Unit = {},
    onOpenLyricsSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
    requestPlayPauseFocus: Boolean = false,
    onPlayPauseFocusRequested: () -> Unit = {},
    onLyricsVisibleChange: (Boolean) -> Unit = {},
    isScreenVisible: Boolean = true,
    supportsLandscapeLyricsExpansion: Boolean = false,
) {
    val isPlayerContentVisible by remember(bottomSheetState) {
        derivedStateOf { bottomSheetState.value > bottomSheetState.collapsedBound && !bottomSheetState.isCollapsed }
    }
    val playerContentState =
        resolvePlayerContentState(
            isContentVisible = isPlayerContentVisible,
            isSettledExpanded = bottomSheetState.isSettledExpanded,
            isScreenVisible = isScreenVisible,
            isInPipMode = LocalIsInPipMode.current,
        )
    val uiState by viewModel.uiState.collectWhilePlayerActive(isPlayerContentVisible && isScreenVisible)
    val windowSize = LocalWindowInfo.current.containerSize
    val isLandscape = windowSize.width > windowSize.height
    val isImmersive = Settings.shared.immersivePlayer
    val allowArtworkExpansion = !isImmersive || !isLandscape || uiState.isVideoModeActive
    val isFullscreen = uiState.isFullscreen && allowArtworkExpansion
    val playerThumbnailStyle = Settings.shared.playerThumbnailStyle
    val artworkRequestSize = playerArtworkRequestSize(windowSize, playerThumbnailStyle, isFullscreen)
    val onToggleFullscreen = viewModel::toggleFullscreen.takeIf { allowArtworkExpansion }
    LaunchedEffect(allowArtworkExpansion, uiState.isFullscreen) {
        if (!allowArtworkExpansion && uiState.isFullscreen) viewModel.setFullscreen(false)
    }
    val currentSongs = remember(viewModel) { viewModel.uiState.map { it.currentSong }.distinctUntilChanged() }
    val artworkPrefetchUrls by remember(viewModel) {
        viewModel.uiState.map { it.adjacentArtworkUrls() }.distinctUntilChanged()
    }.collectAsState(viewModel.uiState.value.adjacentArtworkUrls())
    val trackPresentation = rememberPlayerTrackPresentation(currentSongs, artworkRequestSize, artworkPrefetchUrls, isScreenVisible)
    val currentSong = trackPresentation.song
    val currentArtworkUrl = uiState.currentSong?.displayThumbnail
    val replacementArtworkReady =
        uiState.currentSong?.id == uiState.queueItems.getOrNull(uiState.currentQueueIndex)?.id &&
            (
                currentArtworkUrl.isNullOrBlank() ||
                    (!trackPresentation.isArtworkLoading && trackPresentation.artwork.url == currentArtworkUrl)
            )
    val repeatMode = uiState.repeatMode
    val isShuffleOn = uiState.isShuffleOn
    val duration = if (currentSong?.id == uiState.currentSong?.id) uiState.duration else currentSong?.duration ?: 0L
    val queueItems = uiState.queueItems
    val currentQueueIndex = uiState.currentQueueIndex
    val isLiked = currentSong?.isLiked == true
    // While the previous track stays on screen during an artwork load, song actions would target the next track.
    val displaysPlayingSong = currentSong?.id == uiState.currentSong?.id
    val toggleDisplayedLike = { if (displaysPlayingSong) viewModel.toggleLike() }
    val shareDisplayedSong = { if (displaysPlayingSong) viewModel.shareSong() }
    val copyDisplayedSongLink: (() -> Unit) -> Unit = { onCopied ->
        if (displaysPlayingSong && viewModel.copySongLink() != null) onCopied()
    }
    SideEffect { onLyricsVisibleChange(uiState.isLyricsVisible) }

    val platform = LocalPlayerPlatform.current
    val playerConnection = LocalPlayerSession.current
    val isReconnecting by playerConnection?.isReconnecting?.collectWhilePlayerActive(isPlayerContentVisible && isScreenVisible)
        ?: remember { mutableStateOf(false) }
    val isPlaybackLoading by playerConnection?.isPlaybackLoading?.collectWhilePlayerActive(isPlayerContentVisible && isScreenVisible)
        ?: remember { mutableStateOf(false) }
    val wantsPlayback by viewModel.wantsPlaybackState.collectWhilePlayerActive(isPlayerContentVisible && isScreenVisible)
    val volume by playerConnection?.volume?.collectWhilePlayerActive(isPlayerContentVisible && isScreenVisible)
        ?: remember { mutableFloatStateOf(1f) }
    val sleepTimerState by playerConnection?.sleepTimerState?.collectWhilePlayerActive(isPlayerContentVisible && isScreenVisible)
        ?: remember { mutableStateOf(SleepTimerState()) }
    val isPlayerConnected by playerConnection?.isConnected?.collectWhilePlayerActive(isPlayerContentVisible && isScreenVisible)
        ?: remember { mutableStateOf(false) }
    val playbackResource by playerConnection?.currentPlaybackResource?.collectWhilePlayerActive(isPlayerContentVisible && isScreenVisible)
        ?: remember { mutableStateOf(null) }
    val videoPlaybackResource by playerConnection?.videoPlaybackResource?.collectWhilePlayerActive(
        isPlayerContentVisible && isScreenVisible,
    )
        ?: remember { mutableStateOf(null) }

    LaunchedEffect(isPlayerContentVisible, isScreenVisible, playbackResource?.videoId, currentSong?.id) {
        val mediaId = playerConnection?.currentPlaybackResource?.value?.videoId
        val metadataId = currentSong?.id
        if (isPlayerContentVisible && isScreenVisible && mediaId != null && metadataId != null && mediaId != metadataId) {
            PlaybackEventLog.info(
                PlaybackEventKind.PLAYER,
                "Full player media and displayed metadata IDs differ.",
                videoId = mediaId,
                details =
                    mapOf(
                        "mediaId" to mediaId,
                        "metadataId" to metadataId,
                        "viewModelMetadataId" to
                            viewModel.uiState.value.currentSong
                                ?.id
                                .orEmpty(),
                        "isPlaybackLoading" to isPlaybackLoading.toString(),
                    ),
            )
        }
    }

    val isVideoViewerVisible by playerConnection?.isVideoViewerVisible?.collectWhilePlayerActive(isPlayerContentVisible && isScreenVisible)
        ?: remember { mutableStateOf(true) }
    val isListenTogetherGuest = platform.isListenTogetherGuest()
    val castState by playerConnection?.castState?.collectWhilePlayerActive(isPlayerContentVisible && isScreenVisible) ?: remember {
        mutableStateOf(
            CastState(),
        )
    }
    val isPlaying =
        uiState.isPlaying ||
            (wantsPlayback && !castState.isConnected && (isPlaybackLoading || playbackResource == null))

    // MOKA player: the Onda surface is the page, with the lyrics page and the queue sheet over it.
    val ondaPosition by viewModel.currentPosition.collectAsState()
    val ondaRepeatMode =
        when (repeatMode) {
            1 -> RepeatMode.ONE
            2 -> RepeatMode.ALL
            else -> RepeatMode.OFF
        }
    var showSleepTimerDialog by remember { mutableStateOf(false) }

    NavigationBackHandler(enabled = uiState.isLyricsVisible && !uiState.isQueueVisible) {
        viewModel.setLyricsVisible(false)
    }

    MokaPlayer(
        state =
            OndaPlayerState(
                title = currentSong?.title ?: "",
                artist = currentSong?.artists?.joinToString(", ") { it.name } ?: "",
                artistId = currentSong?.artists?.firstOrNull()?.id,
                album = currentSong?.album,
                artworkUrl = currentSong?.displayThumbnail,
                isPlaying = isPlaying,
                isLoading = isPlaybackLoading,
                isFavorite = isLiked,
                isShuffled = isShuffleOn,
                repeatMode = ondaRepeatMode,
                progress = if (duration > 0L) ondaPosition.toFloat() / duration.toFloat() else 0f,
                positionText = ondaTimeText(ondaPosition),
                durationText = ondaTimeText(duration),
                durationMillis = duration,
                queue =
                    uiState.queueItems.mapIndexed { index, item ->
                        OndaQueueRow(
                            title = item.title,
                            artist = item.artists,
                            isCurrent = index == uiState.currentQueueIndex,
                        )
                    },
            ),
        viewModel = viewModel,
        uiState = uiState,
        isCasting = castState.isConnected,
        isBuffering = isPlaybackLoading || castState.isBuffering,
        onBack = {
            when {
                uiState.isQueueVisible -> viewModel.setQueueVisible(false)
                uiState.isLyricsVisible -> viewModel.setLyricsVisible(false)
                else -> onClose()
            }
        },
        onPlayPause = { viewModel.togglePlayPause() },
        onPrevious = { viewModel.previous() },
        onNext = { viewModel.next() },
        onSeek = { fraction -> viewModel.seekTo(fraction, duration, currentSong?.id) },
        onFavorite = { toggleDisplayedLike() },
        onShuffle = { viewModel.toggleShuffle() },
        onRepeat = { viewModel.toggleRepeat() },
        onArtistClick = onNavigateToArtist,
        onShowSleepTimer = { showSleepTimerDialog = true },
        modifier = modifier,
    )

    if (showSleepTimerDialog) {
        SleepTimerDialog(
            state = sleepTimerState,
            onDismiss = { showSleepTimerDialog = false },
            onStart = { durationMs, fadeOut, finishCurrentSong ->
                playerConnection?.startSleepTimer(durationMs, fadeOut, finishCurrentSong)
            },
            onStopAfterCurrentSong = { fadeOut -> playerConnection?.stopAfterCurrentSong(fadeOut) },
            onCancelTimer = { playerConnection?.cancelSleepTimer() },
        )
    }
}

@Composable
private fun FullscreenBackgroundBounds(
    bounds: State<FullscreenTransitionBounds?>,
    content: @Composable (FullscreenTransitionBounds?) -> Unit,
) {
    content(bounds.value)
}

private val MinPortraitPlayerHeight = 420.dp
private val ArtworkBesideTitleMaxHeight = 600.dp
