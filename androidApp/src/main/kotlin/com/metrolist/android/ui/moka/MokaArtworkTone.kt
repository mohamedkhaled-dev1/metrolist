/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.ui.moka

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Average relative luminance of an artwork, 0 (black) to 1 (white), measured from a 16x16 downscale.
 * Null until the image has loaded, and null for a model that is not an image at all.
 */
@Composable
fun rememberArtworkLuminance(model: Any?): Float? {
    val painter = rememberAsyncImagePainter(model)
    val state = painter.state
    // MOKA: this used to run inside remember{}, which is composition, which is the main thread: a
    // full-size bitmap conversion every time an artwork resolved, on the very frame that was busy
    // drawing the page. The arithmetic is unchanged; it now runs off the main thread, so the page
    // draws with the theme's ink and switches to the measured ink when the number lands.
    val luminance by produceState<Float?>(initialValue = null, state) {
        val success = state as? AsyncImagePainter.State.Success
        value =
            if (success == null) {
                null
            } else {
                withContext(Dispatchers.Default) {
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
    }
    return luminance
}

/**
 * The colours for content drawn directly on an artwork-derived surface. Measured, not guessed: a dark
 * artwork gets light ink and a light one gets dark ink, whatever the theme is, because the artwork is
 * what the text actually sits on there.
 *
 * The band between [DARK_ARTWORK] and [LIGHT_ARTWORK] is deliberately dead: an artwork near the
 * middle takes the theme's own ink, so it matches the themed page below it and the same album always
 * resolves the same way instead of flickering between two answers.
 */
data class ArtworkInk(
    val primary: Color,
    val muted: Color,
    val scrim: Color,
) {
    companion object {
        fun of(luminance: Float?, lightTheme: Boolean): ArtworkInk {
            val useLightInk =
                when {
                    luminance == null -> !lightTheme
                    luminance < DARK_ARTWORK -> true
                    luminance > LIGHT_ARTWORK -> false
                    else -> !lightTheme
                }
            return if (useLightInk) {
                ArtworkInk(
                    primary = Color(0xFFFFFFFF),
                    muted = Color(0xFFFFFFFF).copy(alpha = 0.72f),
                    // A light glyph needs a dark pad under it to stay readable on a bright cover.
                    scrim = Color.Black.copy(alpha = 0.42f),
                )
            } else {
                ArtworkInk(
                    primary = Color(0xFF0B0B0C),
                    muted = Color(0xFF0B0B0C).copy(alpha = 0.66f),
                    scrim = Color.White.copy(alpha = 0.55f),
                )
            }
        }
    }
}

private const val DARK_ARTWORK = 0.46f
private const val LIGHT_ARTWORK = 0.54f
