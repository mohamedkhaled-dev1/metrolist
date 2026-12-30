/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
// The glass values are read per composition, not captured once: a top-level val froze whichever
// theme was active when the object was first touched, which kept the chrome dark in Light.
@Composable
private fun mokaGlassStyle(): HazeBlurStyle {
    val colors = MokaTokens.colors
    return remember(colors) {
        HazeBlurStyle {
            blurEnabled(true)
            // One radius, always. A second, cheaper radius during a scroll was tried and pulled: the
            // change itself read as a glitch, so the glass now draws the same value at every moment.
            // 18dp sits between the 24dp he approved and the cheaper end, chosen by him.
            blurRadius(18.dp)
            // Painted under the blurred content, so it is the page colour: it fills the gaps the
            // capture leaves and never darkens an opaque bright blur.
            backgroundColor(colors.background)
            noiseFactor(0f)
        }
    }
}

@Composable
fun Modifier.mokaGlass(shape: Shape): Modifier {
    val state = LocalMokaHaze.current
    val glass = state != null && supportsNativeBlur()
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
    // TEST BUILD: no shadow in Light. Three glass surfaces each carried an 18dp shadow, and a
    // Compose shadow is its own blurred offscreen draw, so in Light every frame composited three
    // shadows on top of three blurs. Nothing else about the glass changes: same shape, radius,
    // tint and rim. If this does not visibly change how a frame costs, it goes straight back.
    val lift = Modifier
    return if (glass) {
        lift
            .then(base)
            .hazeBlur(input = HazeInput.Backdrop(state!!), style = mokaGlassStyle())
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



