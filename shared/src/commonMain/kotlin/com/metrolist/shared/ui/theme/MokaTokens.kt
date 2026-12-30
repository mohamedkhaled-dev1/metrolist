/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
    val chromeText: Color,
    val chromeOverline: Color,
    val accent: Color,
    val glass: Color,
    val glassBorder: Color,
    val glassTint: Color,
    val glassFallback: Color,
    /** True for the light theme: the glass gets a bright border, a shadow and no dark scrim. */
    val light: Boolean = false,
    /**
     * True for the pure-black theme. The glass draws no stroke there: an 8% white hairline on a true
     * black page reads as a drawn line around the circles instead of the edge of a material.
     */
    val pureBlack: Boolean = false,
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
        chromeText = Color(0xFFC9C9CF),
        chromeOverline = Color(0xFFD9D9DE),
        accent = Color(0xFFFFFFFF),
        glass = Color(0xD91A1A1E),
        glassBorder = Color(0xFF1E1E20),
        // 70% black over the blurred backdrop, the tint that keeps bright artwork dark.
        glassTint = Color(0xB2000000),
        glassFallback = Color(0xF50A0A0C),
        pureBlack = true,
    )

/** Dark: the same roles on a dark grey page instead of black. */
val MokaDarkColors =
    MokaColors(
        background = Color(0xFF121212),
        surface = Color(0xFF1C1C1E),
        surfaceRaised = Color(0xFF2C2C2E),
        surfaceHighest = Color(0xFF3A3A3C),
        chip = Color(0xFF2C2C2E),
        hairline = Color(0xFF333336),
        text = Color(0xFFF2F2F7),
        textMuted = Color(0xFFA1A1A6),
        chromeMuted = Color(0xFFA1A1A6),
        chromeText = Color(0xFFD0D0D6),
        chromeOverline = Color(0xFFE0E0E5),
        accent = Color(0xFFFFFFFF),
        glass = Color(0xD92C2C2E),
        glassBorder = Color(0xFF3A3A3C),
        // Slightly lighter than the black tint: the page behind is grey, not black.
        glassTint = Color(0xB0000000),
        glassFallback = Color(0xF52C2C2E),
    )

/** Light: the same roles on a warm off-white page with dark ink. */
val MokaLightColors =
    MokaColors(
        background = Color(0xFFF6F4F1),
        surface = Color(0xFFFFFFFF),
        surfaceRaised = Color(0xFFFFFFFF),
        surfaceHighest = Color(0xFFEFEDE9),
        chip = Color(0xFFEFEDE9),
        hairline = Color(0xFFDDD9D3),
        text = Color(0xFF14100C),
        textMuted = Color(0xFF57534D),
        chromeMuted = Color(0xFF57534D),
        chromeText = Color(0xFF4A4640),
        chromeOverline = Color(0xFF5A554E),
        accent = Color(0xFF14100C),
        glass = Color(0xD9FFFFFF),
        glassBorder = Color(0x99FFFFFF),
        // Light needs a white tint: a black one over a light page reads as a grey slab.
        glassTint = Color(0xA6FFFFFF),
        glassFallback = Color(0xF5F6F4F1),
        light = true,
    )

/**
 * The palette the app is drawing with. It is a single value the theme sets once per composition,
 * so every screen that reads a token follows a theme switch without being touched.
 */
object MokaTokens {
    var colors: MokaColors by mutableStateOf(PureBlackColors)
        private set

    fun apply(mode: androidx.compose.material3.ColorScheme) {
        colors =
            when (mode) {
                MokaLightScheme -> MokaLightColors
                MokaDarkGreyScheme -> MokaDarkColors
                else -> PureBlackColors
            }
    }
}

/**
 * The same scheme as [RestyleColorScheme], moved onto the dark grey page. Material surfaces read
 * from this, so menus, sheets and settings follow the theme without per-screen work.
 */
val MokaDarkGreyScheme: androidx.compose.material3.ColorScheme =
    androidx.compose.material3.darkColorScheme(
        primary = MokaDarkColors.accent,
        onPrimary = Color.Black,
        primaryContainer = MokaDarkColors.accent,
        onPrimaryContainer = Color.Black,
        inversePrimary = MokaDarkColors.accent,
        secondary = MokaDarkColors.surfaceRaised,
        onSecondary = MokaDarkColors.text,
        secondaryContainer = MokaDarkColors.surfaceRaised,
        onSecondaryContainer = MokaDarkColors.text,
        tertiary = MokaDarkColors.surfaceRaised,
        onTertiary = MokaDarkColors.text,
        tertiaryContainer = MokaDarkColors.surfaceRaised,
        onTertiaryContainer = MokaDarkColors.text,
        background = MokaDarkColors.background,
        onBackground = MokaDarkColors.text,
        surface = MokaDarkColors.background,
        onSurface = MokaDarkColors.text,
        surfaceVariant = MokaDarkColors.surfaceRaised,
        onSurfaceVariant = MokaDarkColors.textMuted,
        surfaceTint = MokaDarkColors.accent,
        surfaceBright = MokaDarkColors.surfaceHighest,
        surfaceDim = MokaDarkColors.background,
        surfaceContainerLowest = MokaDarkColors.background,
        surfaceContainerLow = MokaDarkColors.surface,
        surfaceContainer = MokaDarkColors.surface,
        surfaceContainerHigh = MokaDarkColors.surfaceRaised,
        surfaceContainerHighest = MokaDarkColors.surfaceHighest,
        outline = Color(0xFF5A5A5E),
        outlineVariant = Color(0xFF3A3A3C),
        scrim = Color.Black,
    )

/** Light scheme: the same roles as the others, on the off-white page. */
val MokaLightScheme: androidx.compose.material3.ColorScheme =
    androidx.compose.material3.lightColorScheme(
        primary = MokaLightColors.accent,
        onPrimary = Color.White,
        // A container, not the accent: anything that draws on primaryContainer (the recognition
        // button, chips, the search surfaces) was rendering near-black blocks on the light page.
        primaryContainer = MokaLightColors.chip,
        onPrimaryContainer = MokaLightColors.text,
        secondary = MokaLightColors.chip,
        onSecondary = MokaLightColors.text,
        secondaryContainer = MokaLightColors.chip,
        onSecondaryContainer = MokaLightColors.text,
        tertiary = MokaLightColors.chip,
        onTertiary = MokaLightColors.text,
        background = MokaLightColors.background,
        onBackground = MokaLightColors.text,
        surface = MokaLightColors.background,
        onSurface = MokaLightColors.text,
        surfaceVariant = MokaLightColors.chip,
        onSurfaceVariant = MokaLightColors.textMuted,
        surfaceTint = MokaLightColors.accent,
        surfaceBright = MokaLightColors.surface,
        surfaceDim = MokaLightColors.surfaceHighest,
        surfaceContainerLowest = MokaLightColors.surface,
        surfaceContainerLow = MokaLightColors.background,
        surfaceContainer = MokaLightColors.background,
        surfaceContainerHigh = MokaLightColors.chip,
        surfaceContainerHighest = MokaLightColors.surfaceHighest,
        outline = Color(0xFFB4AEA6),
        outlineVariant = MokaLightColors.hairline,
        scrim = Color.Black,
    )


