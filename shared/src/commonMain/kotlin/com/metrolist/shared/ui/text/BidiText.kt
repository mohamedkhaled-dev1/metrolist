/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.text

// Arabic, Hebrew, Syriac, Thaana, NKo, Samaritan, Arabic Supplement/Extended, presentation forms.
// All of these live in the Basic Multilingual Plane, so a Char check covers them.
private val RtlRanges =
    listOf(
        0x0590..0x05FF,
        0x0600..0x06FF,
        0x0700..0x074F,
        0x0750..0x077F,
        0x0780..0x07BF,
        0x07C0..0x07FF,
        0x0800..0x083F,
        0x08A0..0x08FF,
        0xFB1D..0xFB4F,
        0xFB50..0xFDFF,
        0xFE70..0xFEFF,
    )

/** True when the text contains at least one strong right-to-left character. */
fun containsRtl(text: String): Boolean = text.any { ch -> RtlRanges.any { ch.code in it } }

/**
 * Wraps a right-to-left string in a first-strong isolate (U+2068) and a pop isolate (U+2069), which
 * is what android.text.BidiFormatter does: the string then renders right-to-left inside its own
 * field while the surrounding layout keeps its own direction. Latin text and mixed strings with no
 * RTL characters come back unchanged, so this is safe to apply to every title.
 */
fun bidiIsolated(text: String): String {
    if (text.isEmpty() || !containsRtl(text)) return text
    return "\u2068$text\u2069"
}
