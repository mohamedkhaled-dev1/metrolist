/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The app's colour roles. One set of names, one set of values per theme; screens read these and
 * nothing else, so a theme switch is a change here and nowhere else.
 *
 * Pure Black below is not a new palette: every value is what the app already draws today, read out
 * of the code that draws it. Where two screens disagree about a role today (the list rows and the
 * chrome use two different muted greys, and two different near-black surfaces), both values are
 * kept as separate roles so this change moves nothing on screen.
 */
data class MokaColors(
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val surfaceHighest: Color,
    val chip: Color,
    val hairline: Color,
    val text: Color,
    val textMuted: Color,
    val chromeMuted: Color,
    val accent: Color,
    val glass: Color,
    val glassBorder: Color,
    val glassTint: Color,
    val glassFallback: Color,
)

/** Today's app: black page, near-black surfaces, white as the only accent. */
val PureBlackColors =
    MokaColors(
        background = Color(0xFF000000),
        surface = Color(0xFF0C0C0D),
        surfaceRaised = Color(0xFF141416),
        surfaceHighest = Color(0xFF1E1E20),
        chip = Color(0xFF1C1C1E),
        hairline = Color(0xFF232325),
        text = Color(0xFFFFFFFF),
        textMuted = Color(0xFF8C8C8E),
        chromeMuted = Color(0xFF8E8E93),
        accent = Color(0xFFFFFFFF),
        glass = Color(0xD91A1A1E),
        glassBorder = Color(0xFF1E1E20),
        // 70% black over the blurred backdrop, the tint that keeps bright artwork dark.
        glassTint = Color(0xB2000000),
        glassFallback = Color(0xF50A0A0C),
    )

/**
 * The palette the app is drawing with. Only Pure Black exists so far; Dark and Light join it here
 * and every screen picks them up without being touched.
 */
object MokaTokens {
    val colors: MokaColors = PureBlackColors
}
