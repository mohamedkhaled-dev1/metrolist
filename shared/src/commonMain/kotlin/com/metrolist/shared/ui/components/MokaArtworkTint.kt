/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * MOKA: the artwork tint behind the chrome.
 *
 * The mini player and the tab bar both want the current artwork behind their own surface, and
 * neither of them owns the playback state. The mini player publishes the artwork it is already
 * showing, the bar reads it, and nothing else has to be threaded through the app.
 *
 * The tint is the same pre-blurred backdrop the app already builds for a player background: the
 * artwork is fetched at a small size, blurred once per track, and cached by Coil per URL. No
 * RenderEffect on the chrome, which is what stutters on a weak GPU.
 */

package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The artwork the chrome should tint itself with. Published by the mini player. */
object MokaNowPlayingArtwork {
    private val current = MutableStateFlow<String?>(null)
    val url: StateFlow<String?> = current.asStateFlow()

    fun publish(value: String?) {
        if (current.value != value) current.value = value
    }
}

/**
 * Draws the current artwork, blurred and scrimmed, behind whatever it is placed in.
 *
 * [scrimAlpha] darkens it so the chrome's own content keeps its contrast; [blurRadiusPx] is the
 * blur in pixels, kept small because the source bitmap is already tiny.
 */
@Composable
fun MokaArtworkTint(
    modifier: Modifier = Modifier,
    scrimAlpha: Float = 0.55f,
    blurRadiusPx: Float = 60f,
) {
    val artwork by MokaNowPlayingArtwork.url.collectAsState()
    val url = artwork
    if (url.isNullOrBlank()) return
    Box(modifier.clipToBounds()) {
        BlurredArtworkBackground(
            url = url,
            modifier = Modifier.fillMaxSize(),
            blurRadiusPx = blurRadiusPx,
            scrimAlpha = scrimAlpha,
            crossfade = true,
        )
    }
}
