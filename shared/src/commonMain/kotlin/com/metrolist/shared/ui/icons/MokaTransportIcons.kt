/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * MOKA transport glyphs, drawn the way Apple draws them: solid double triangles for previous and
 * next, and two rounded solid bars for pause. Only the glyph changes; every call site keeps the
 * size, spacing and touch target it already had. Play stays the filled triangle, which already
 * matches the pair.
 */
object MokaTransportIcons {
    val SkipBack: ImageVector by lazy {
        glyph("Moka.SkipBack") {
            moveTo(11.2f, 4.8f)
            lineTo(11.2f, 19.2f)
            lineTo(2.7f, 12f)
            close()
            moveTo(21.3f, 4.8f)
            lineTo(21.3f, 19.2f)
            lineTo(12.8f, 12f)
            close()
        }
    }

    val SkipForward: ImageVector by lazy {
        glyph("Moka.SkipForward") {
            moveTo(12.8f, 4.8f)
            lineTo(12.8f, 19.2f)
            lineTo(21.3f, 12f)
            close()
            moveTo(2.7f, 4.8f)
            lineTo(2.7f, 19.2f)
            lineTo(11.2f, 12f)
            close()
        }
    }

    val Pause: ImageVector by lazy {
        glyph("Moka.Pause") {
            roundedBar(left = 6.4f, top = 4.8f, right = 9.5f, bottom = 19.2f, radius = 1.5f)
            roundedBar(left = 14.5f, top = 4.8f, right = 17.6f, bottom = 19.2f, radius = 1.5f)
        }
    }

    private fun glyph(
        name: String,
        block: PathBuilder.() -> Unit,
    ): ImageVector =
        ImageVector
            .Builder(
                name = name,
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(fill = SolidColor(Color.Black)) { block() }
            }.build()

    private fun PathBuilder.roundedBar(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        radius: Float,
    ) {
        moveTo(left + radius, top)
        lineTo(right - radius, top)
        quadTo(right, top, right, top + radius)
        lineTo(right, bottom - radius)
        quadTo(right, bottom, right - radius, bottom)
        lineTo(left + radius, bottom)
        quadTo(left, bottom, left, bottom - radius)
        lineTo(left, top + radius)
        quadTo(left, top, left + radius, top)
        close()
    }
}
