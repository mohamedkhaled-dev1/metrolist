/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.moka

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.toBitmap

/**
 * Average relative luminance of an artwork, 0 (black) to 1 (white), measured from a 16x16 downscale.
 * Null until the image has loaded.
 */
@Composable
fun rememberArtworkLuminance(model: Any?): Float? {
    val painter = rememberAsyncImagePainter(model)
    val state = painter.state
    return remember(state) {
        val success = state as? AsyncImagePainter.State.Success ?: return@remember null
        runCatching {
            val full: Bitmap = success.result.image.toBitmap()
            val small = Bitmap.createScaledBitmap(full, 16, 16, true)
            val pixels = IntArray(16 * 16)
            small.getPixels(pixels, 0, 16, 0, 0, 16, 16)
            var sum = 0.0
            for (pixel in pixels) {
                val r = (pixel shr 16 and 0xFF) / 255.0
                val g = (pixel shr 8 and 0xFF) / 255.0
                val b = (pixel and 0xFF) / 255.0
                sum += 0.2126 * r + 0.7152 * g + 0.0722 * b
            }
            (sum / pixels.size).toFloat()
        }.getOrNull()
    }
}

/**
 * How much of the page colour to lay over an artwork-derived background so the theme's ink always
 * reads on it. The measurement decides the value; the clamp is what makes one rule cover every
 * artwork: a wash never goes below [MIN] (so even a mid-grey cover is pushed to the right side) and
 * never above [MAX] (so the artwork is still visible under it). The ink itself never changes colour.
 */
fun artworkWashAlpha(luminance: Float?, light: Boolean): Float {
    val target = if (light) 0.86f else 0.10f
    val measured = luminance ?: return if (light) DEFAULT_LIGHT else DEFAULT_DARK
    val alpha =
        if (light) {
            // composite = lum + a * (1 - lum) = target
            (target - measured) / (1f - measured).coerceAtLeast(0.01f)
        } else {
            // composite = lum * (1 - a) = target
            1f - target / measured.coerceAtLeast(0.01f)
        }
    return alpha.coerceIn(MIN_WASH, MAX_WASH)
}

private const val MIN_WASH = 0.55f
private const val MAX_WASH = 0.92f
private const val DEFAULT_LIGHT = 0.78f
private const val DEFAULT_DARK = 0.72f
