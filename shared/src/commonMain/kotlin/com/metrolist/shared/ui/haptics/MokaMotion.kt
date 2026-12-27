package com.metrolist.shared.ui.haptics

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.metrolist.shared.settings.Settings

/**
 * MOKA motion, in one place.
 *
 * Every spring here is an animate*AsState target, so a new target mid-flight retargets the spring
 * instead of restarting an animation: that is what makes a press feel interruptible rather than
 * queued. Nothing bounces hard; the press spring has just enough give to read as physical.
 */
object MokaMotion {
    /** Buttons and icons: 0.96 reads as a press without shrinking the label. */
    const val PRESS_SCALE_BUTTON = 0.96f

    /** Cards and rows: 0.97, because a card at 0.96 looks like it fell over. */
    const val PRESS_SCALE_CARD = 0.97f

    /** A slight dim on press, so the target reads as active even on a still frame. */
    const val PRESS_DIM = 0.06f

    fun <T> press() = spring<T>(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium)

    fun <T> settle() = spring<T>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow)

    fun <T> sheet() = spring<T>(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)
}

/** The four intents the interaction spec names. Nothing else fires feedback. */
enum class MokaHapticIntent { None, Light, Selection, Success }

@Composable
fun rememberMokaHaptics(): (MokaHapticIntent) -> Unit {
    val feedback = LocalHapticFeedback.current
    return remember(feedback) {
        { intent ->
            // Read at fire time, so the settings switch takes effect without a recomposition.
            if (Settings.shared.enableHapticFeedback) {
                when (intent) {
                    MokaHapticIntent.Light -> feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    MokaHapticIntent.Selection -> feedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    MokaHapticIntent.Success -> feedback.performHapticFeedback(HapticFeedbackType.Confirm)
                    MokaHapticIntent.None -> Unit
                }
            }
        }
    }
}

/** True when the platform asks for reduced motion. Press feedback is the only thing this gates. */
@Composable
expect fun rememberReduceMotion(): Boolean

/**
 * The one pressable surface. Press starts on touch-down, not on release; releasing springs back;
 * a scroll that steals the gesture cancels it, because the clickable never fires and the press
 * interaction is cancelled by the parent.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MokaPressable(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    scale: Float = MokaMotion.PRESS_SCALE_BUTTON,
    dim: Float = MokaMotion.PRESS_DIM,
    enabled: Boolean = true,
    haptic: MokaHapticIntent = MokaHapticIntent.None,
    onLongClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable () -> Unit,
) {
    val haptics = rememberMokaHaptics()
    val reduceMotion = rememberReduceMotion()
    // An Animatable driven straight off the interaction flow. Nothing here reads state in
    // composition, so a press animates in the draw phase and never recomposes the row it sits on.
    val pressScale = remember { Animatable(1f) }
    val pressAlpha = remember { Animatable(1f) }
    LaunchedEffect(interactionSource, scale, dim, reduceMotion) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    launch {
                        if (reduceMotion) {
                            pressScale.snapTo(1f)
                        } else {
                            pressScale.animateTo(scale, MokaMotion.press())
                        }
                    }
                    launch { pressAlpha.animateTo(1f - dim, MokaMotion.press()) }
                }

                is PressInteraction.Release,
                is PressInteraction.Cancel,
                -> {
                    launch { pressScale.animateTo(1f, MokaMotion.press()) }
                    launch { pressAlpha.animateTo(1f, MokaMotion.press()) }
                }
            }
        }
    }
    Box(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = pressScale.value
                    scaleY = pressScale.value
                    alpha = pressAlpha.value
                }
                .then(
                    if (onLongClick != null) {
                        Modifier.combinedClickable(
                            enabled = enabled,
                            interactionSource = interactionSource,
                            indication = null,
                            onLongClick = onLongClick,
                            onClick = {
                                haptics(haptic)
                                onClick()
                            },
                        )
                    } else {
                        Modifier.clickable(
                            enabled = enabled,
                            interactionSource = interactionSource,
                            indication = null,
                        ) {
                            haptics(haptic)
                            onClick()
                        }
                    },
                ),
    ) {
        content()
    }
}
