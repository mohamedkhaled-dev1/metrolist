package com.metrolist.android.ui.moka

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.splineBasedDecay
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.abs

/**
 * One fling for the whole player.
 *
 * The deceleration itself is the platform's own spline decay, so the shape of a fling is the one
 * every Android list has. What changes is the speed the fling is launched at: the same fling started
 * 25% faster travels about 20% further and takes about 10% longer to settle, which is the longer
 * glide, without touching the curve, the overscroll or the snapping behaviour.
 *
 * Deliberately conservative: 1.25, not 2. A bigger number turns a flick into a jump across the feed.
 */
private const val MOKA_FLING_VELOCITY_SCALE = 1.25f

@Composable
fun rememberMokaFlingBehavior(): FlingBehavior {
    val density = LocalDensity.current
    val decay = remember(density) { splineBasedDecay<Float>(density) }
    return remember(decay) { MokaFlingBehavior(decay, MOKA_FLING_VELOCITY_SCALE) }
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
