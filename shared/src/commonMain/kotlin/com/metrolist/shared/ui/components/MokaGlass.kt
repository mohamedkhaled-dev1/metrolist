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
 * The glass on the pill and the bar: a real backdrop blur, a dark tint heavy enough that words
 * behind it cannot be read, and a thin light border. Where the device cannot blur, the same
 * surface is painted almost opaque instead, decided at runtime so one APK behaves on both.
 */
private val MokaGlassFallback = MokaTokens.colors.glassFallback

// One style for every glass surface: the pill, the bar, the floating nav. Two copies of these
// values would drift apart the first time one of them is tuned.
private val MokaGlassStyle =
    HazeBlurStyle {
        blurEnabled(true)
        // 24dp: at 1080x2400 that is a ~63px radius, enough to dissolve body text behind the chrome
        // while keeping the kernel small.
        blurRadius(24.dp)
        // Opaque black, not a translucent one. Haze paints this behind the blurred content, so a
        // translucent value only fills the gaps where the capture had nothing; it never darkens an
        // opaque bright blur. The tint that actually darkens the surface is MokaGlassTint below.
        backgroundColor(MokaTokens.colors.background)
        noiseFactor(0f)
    }

/** The tint that sits over the blur. 70% black: bright artwork behind the chrome reads dark. */
private val MokaGlassTint = MokaTokens.colors.glassTint

/** One hairline for every surface, white at 8%: a hint of an edge, not a lit rim. */
private const val MokaGlassBorderAlpha = 0.08f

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
    val base = this.clip(shape)
    return if (glass) {
        base
            .hazeBlur(input = HazeInput.Backdrop(state!!), style = MokaGlassStyle)
            // The tint goes on top of the effect. This is what keeps a bright cover dark; the
            // style's backgroundColor cannot do it, because it is painted underneath.
            .background(MokaGlassTint, shape)
            .border(1.dp, Color.White.copy(alpha = MokaGlassBorderAlpha), shape)
    } else {
        base
            .background(MokaGlassFallback)
            .border(1.dp, Color.White.copy(alpha = MokaGlassBorderAlpha), shape)
    }
}


