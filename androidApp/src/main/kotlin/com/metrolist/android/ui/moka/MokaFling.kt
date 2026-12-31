package com.metrolist.android.ui.moka

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.math.abs

/**
 * One fling for the whole player.
 *
 * The list keeps Compose's own fling machinery and changes one number: friction. A friction
 * multiplier of 0.85 instead of 1.0 means the same flick decays more slowly, so the list travels
 * roughly a quarter further and settles roughly a fifth later. Nothing else moves: the same velocity
 * the gesture produces, the same overscroll, the same snapping and the same stop-at-the-end.
 *
 * Deliberately conservative: 0.85, not 0.5. The lower the number the longer and floatier the glide,
 * and past about 0.6 a small flick starts to read as a jump across the screen.
 */
private const val MOKA_FLING_FRICTION_MULTIPLIER = 0.85f

@Composable
fun rememberMokaFlingBehavior(): FlingBehavior {
    val decay =
        remember {
            exponentialDecay<Float>(
                frictionMultiplier = MOKA_FLING_FRICTION_MULTIPLIER,
                absVelocityThreshold = 0.5f,
            )
        }
    return remember(decay) { MokaFlingBehavior(decay, 1f) }
}

private class MokaFlingBehavior(
    private val decay: DecayAnimationSpec<Float>,
    private val velocityScale: Float,
) : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        if (abs(initialVelocity) < 1f) return initialVelocity
        var lastValue = 0f
        var remaining = initialVelocity
        AnimationState(
            initialValue = 0f,
            initialVelocity = initialVelocity * velocityScale,
        ).animateDecay(decay) {
            val delta = value - lastValue
            val consumed = scrollBy(delta)
            lastValue = value
            if (abs(consumed) < abs(delta)) {
                remaining = velocity
                cancelAnimation()
            }
        }
        return remaining
    }
}
