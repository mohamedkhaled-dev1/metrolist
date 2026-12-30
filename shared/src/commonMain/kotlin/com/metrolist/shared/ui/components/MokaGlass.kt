/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.theme.MokaTokens
import com.metrolist.shared.ui.utils.supportsNativeBlur
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/** The state the player chrome blurs. Null while nothing is being captured. */
val LocalMokaHaze = compositionLocalOf<HazeState?> { null }

/**
 * The glass stays blurred while the page moves; it only gets cheaper. A full 24dp backdrop blur is
 * recomputed every frame of a scroll, which is what he feels as lag, so while a scroll is in flight
 * the radius drops to 6dp and comes back to 24dp when it settles. The tint and the border never
 * change, so the failure mode is a softer bar, never a missing one.
 */
object MokaGlassMotion {
    /** True while a scroll is in flight. Written twice per gesture, never per delta. */
    var scrolling by mutableStateOf(false)

    /** Nanotime of the last scroll delta, so the clear can be proven to happen. */
    @Volatile
    var lastDeltaAt: Long = 0L

    fun onScroll() {
        lastDeltaAt = System.nanoTime()
        if (!scrolling) scrolling = true
    }
}

/**
 * The glass on the pill and the bar: a real backdrop blur, a dark tint heavy enough that words
 * behind it cannot be read, and a thin light border. Where the device cannot blur, the same
 * surface is painted almost opaque instead, decided at runtime so one APK behaves on both.
 */
// The glass values are read per composition, not captured once: a top-level val froze whichever
// theme was active when the object was first touched, which kept the chrome dark in Light.
@Composable
private fun mokaGlassStyle(scrolling: Boolean): HazeBlurStyle {
    val colors = MokaTokens.colors
    return remember(colors, scrolling) {
        HazeBlurStyle {
            blurEnabled(true)
            // 24dp: at 1080x2400 that is a ~63px radius, enough to dissolve body text behind the
            // chrome while keeping the kernel small. While a scroll is in flight it drops to 6dp,
            // about sixteen times less work per frame, and returns when the scroll settles.
            blurRadius(if (scrolling) 6.dp else 24.dp)
            // Painted under the blurred content, so it is the page colour: it fills the gaps the
            // capture leaves and never darkens an opaque bright blur.
            backgroundColor(colors.background)
            noiseFactor(0f)
        }
    }
}

/**
 * Temporary: what the diagnostic overlay reads. Removed once the blur is confirmed on the device.
 */
/** Bounds only feed the log line now: no UI reads these, so writing them costs no recomposition. */
object MokaGlassDiagnostics {
    var sourceSize by mutableStateOf("-")
    var path by mutableStateOf("-")
    var native by mutableStateOf("-")
    var pillBounds by mutableStateOf(Rect.Zero)
    var barBounds by mutableStateOf(Rect.Zero)
}

@Composable
fun Modifier.mokaGlass(shape: Shape): Modifier {
    val state = LocalMokaHaze.current
    val glass = state != null && supportsNativeBlur()
    // One line per surface: which path this device took. Read it with
    //   adb logcat | grep MokaGlass
    // path=blur means the effect ran, path=fallback means the near-opaque surface was painted.
    val logged = remember { mutableStateOf(false) }
    if (!logged.value) {
        logged.value = true
        MokaGlassDiagnostics.path = if (glass) "blur" else "fallback"
        MokaGlassDiagnostics.native = supportsNativeBlur().toString()
        println("MokaGlass path=${if (glass) "blur" else "fallback"} state=${state != null} native=${supportsNativeBlur()}")
    }
    val colors = MokaTokens.colors
    val base = this.clip(shape)
    // Light gets a bright rim and a soft wide shadow, as the reference has it. Pure Black and Dark
    // keep the hairline they were approved with.
    val rim =
        when {
            // Pure Black: no stroke at all. On a true black page the 8% white hairline reads as a
            // drawn line around the Home circle, the pill and the Search circle, not as glass.
            colors.pureBlack -> Modifier
            // Light keeps its white 60% rim, which is what makes the glass read on the pale page.
            colors.light -> Modifier.border(1.dp, colors.glassBorder, shape)
            // Dark is untouched: the same 1dp white 8% hairline it was approved with.
            else -> Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), shape)
        }
    val lift =
        if (colors.light) {
            Modifier.shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.10f),
                spotColor = Color.Black.copy(alpha = 0.12f),
            )
        } else {
            Modifier
        }
    return if (glass) {
        lift
            .then(base)
            .hazeBlur(input = HazeInput.Backdrop(state!!), style = mokaGlassStyle(MokaGlassMotion.scrolling))
            // The tint goes on top of the effect: this is what keeps bright artwork from washing
            // the surface out, and in Light it is the white floor that keeps dark text readable
            // over a dark cover without a scrim.
            .background(colors.glassTint, shape)
            .then(rim)
    } else {
        lift
            .then(base)
            .background(colors.glassFallback)
            .then(rim)
    }
}



