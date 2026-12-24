package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * MOKA: a row in a grouped list sits on the page. The Material grouped-list surface (a filled,
 * rounded card per row with gaps between them) is gone; separation comes from the hairline each
 * row draws for itself.
 */
@Composable
fun GroupedListItem(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    isCurrent: Boolean = false,
    content: @Composable () -> Unit,
) {
    val wash =
        when {
            isSelected -> Color.White.copy(alpha = 0.10f)
            isCurrent -> Color.White.copy(alpha = 0.06f)
            else -> Color.Transparent
        }
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .background(wash),
    ) {
        content()
    }
}
