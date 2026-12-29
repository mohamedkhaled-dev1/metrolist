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
private val MokaGlassFallback = Color(0xF50A0A0C)

// 24dp: at 1080x2400 that is a ~63px radius, enough to dissolve body text behind the chrome while
// keeping the kernel small. Cost grows with the radius, and the radius was 120dp while it shuddered.
private val MokaGlassStyle =
    HazeBlurStyle {
        blurEnabled(true)
        blurRadius(24.dp)
        // 65% black: text behind is a smudge, not a word, and the surface does not read as a slab.
        backgroundColor(Color(0xA6000000))
        noiseFactor(0f)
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
fun Modifier.mokaGlass(
    shape: Shape,
    borderAlpha: Float = 0.14f,
): Modifier {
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
            .border(1.dp, Color.White.copy(alpha = borderAlpha), shape)
    } else {
        base
            .background(MokaGlassFallback)
            .border(1.dp, Color.White.copy(alpha = borderAlpha), shape)
    }
}
