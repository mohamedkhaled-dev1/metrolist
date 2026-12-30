package com.metrolist.android.ui.moka

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import com.metrolist.shared.ui.haptics.MokaPressable
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.MokaTokens

/**
 * The MOKA page header: the page's own title as the top line, one avatar on the right holding the
 * chrome actions. Home draws the same header inline; Explore uses this one so the two pages read as
 * one app instead of one being a Material screen with a Material bar.
 */
@Composable
fun MokaPageHeader(
    title: String,
    onHistoryClick: () -> Unit = {},
    onListenTogetherClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 14.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = MokaInk,
            fontSize = 36.sp,
            lineHeight = 43.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp,
            modifier = Modifier.weight(1f),
        )
        // The three actions stay out in the open, the same as Home: the title is the top line and
        // the actions are the right edge.
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            MokaHeaderAction(onClick = onHistoryClick, label = "History") { MetrolistIcons.Outlined.MusicHistory }
            MokaHeaderAction(onClick = onListenTogetherClick, label = "Listen together") { MetrolistIcons.Outlined.Group }
            MokaHeaderAction(onClick = onAccountClick, label = "Account") { MetrolistIcons.Outlined.AccountCircle }
        }
    }
}

/**
 * The Explore search entry point. It is a real control, not decoration: one tap opens the Search
 * tab, which is the only place search results are rendered.
 */
@Composable
fun MokaSearchEntry(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Search songs, artists and albums",
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 4.dp, bottom = 8.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(
                    if (MokaTokens.colors.light) {
                        MokaTokens.colors.chip
                    } else {
                        Color.White.copy(alpha = 0.08f)
                    },
                )
                .clickable(onClick = onClick)
                .semantics { contentDescription = label }
                .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = MetrolistIcons.Outlined.Search,
            contentDescription = null,
            tint = MokaMuted,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            color = MokaMuted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

/** A bare header glyph: 20dp, the same size Home uses, with the label read out for accessibility. */
@Composable
fun MokaHeaderAction(
    onClick: () -> Unit,
    label: String,
    icon: () -> androidx.compose.ui.graphics.vector.ImageVector,
) {
    MokaPressable(onClick = onClick) {
        Icon(
            imageVector = icon(),
            contentDescription = label,
            tint = MokaInk,
            modifier = Modifier.size(20.dp),
        )
    }
}
