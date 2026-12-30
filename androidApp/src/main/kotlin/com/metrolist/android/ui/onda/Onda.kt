/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Onda restyle: the layout vocabulary for the app's main screens.
 * Every value here is fixed on purpose - no artwork or wallpaper seed reaches these surfaces.
 */

package com.metrolist.android.ui.onda

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.ui.theme.MokaTokens
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import java.util.Calendar

/** Bumped whenever the Onda layout changes; CI greps the shipped DEX for this literal. */
const val OndaLayoutMarker = "metrolist-onda-layout-v4"

object Onda {
    // MOKA chrome. Composable getters, not vals: a val would freeze whichever theme was active
    // when the object was first touched.
    val Background: Color
        @Composable get() = MokaTokens.colors.background
    val Card: Color
        @Composable get() = MokaTokens.colors.surface
    val Raised: Color
        @Composable get() = MokaTokens.colors.surfaceRaised

    /** The one glass for floating chrome: the tab capsule and the mini player both use it. */
    val Glass: Color
        @Composable get() = MokaTokens.colors.glass
    val Border: Color
        @Composable get() = MokaTokens.colors.surfaceHighest
    val Accent: Color
        @Composable get() = MokaTokens.colors.accent
    val Text: Color
        @Composable get() = MokaTokens.colors.text
    val Muted: Color
        @Composable get() = MokaTokens.colors.chromeMuted

    val PagePadding = 20.dp
    val CardRadius = 18.dp
    val ArtRadius = 10.dp
}

@Composable
fun ondaGreeting(): String {
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    return when {
        hour < 5 -> "Good night"
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
}

/** Big page title, e.g. "Good evening", "Discover", "Your Library". */
@Composable
fun OndaPageTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = Onda.Text,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1.1).sp,
        modifier = modifier.padding(horizontal = Onda.PagePadding),
    )
}

@Composable
fun OndaSubtitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = Onda.Muted,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.1).sp,
        modifier = modifier.padding(horizontal = Onda.PagePadding),
    )
}

@Composable
fun OndaGreeting(modifier: Modifier = Modifier) {
    OndaPageTitle(text = ondaGreeting(), modifier = modifier.padding(top = 8.dp, bottom = 18.dp))
}

/** Small caps-ish overline used above hero titles and section labels. */
@Composable
fun OndaOverline(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Onda.Muted,
) {
    Text(
        text = text,
        color = color,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.3.sp,
        modifier = modifier,
    )
}

/** Large featured card: artwork, overline, title, description and a white primary action. */
@Composable
fun OndaHeroCard(
    overline: String,
    title: String,
    description: String,
    thumbnail: String?,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier =
            modifier
                .padding(horizontal = Onda.PagePadding)
                .fillMaxWidth()
                .height(300.dp)
                .clip(shape)
                .background(Onda.Card)
                .border(1.dp, Onda.Border, shape),
    ) {
        if (thumbnail != null) {
            AsyncImage(
                model = thumbnail,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.30f),
                            0.45f to Color.Black.copy(alpha = 0.62f),
                            1f to Color.Black.copy(alpha = 0.90f),
                        ),
                    ),
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
        ) {
            OndaOverline(text = overline, color = MokaTokens.colors.chromeOverline)
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                color = Onda.Text,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = description,
                color = MokaTokens.colors.chromeText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White)
                            .clickable(onClick = onPlay)
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = com.metrolist.shared.ui.icons.MetrolistIcons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Play",
                        color = Color.Black,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.2).sp,
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable(onClick = onShuffle)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Icon(
                        imageVector = com.metrolist.shared.ui.icons.MetrolistIcons.Outlined.Shuffle,
                        contentDescription = null,
                        tint = Onda.Text,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Row(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                            .clickable(onClick = onOpen)
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = "Open",
                        color = Onda.Text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.2).sp,
                    )
                }
            }
        }
    }
}

/** Section header: bold title on the left, a small muted action on the right. */
@Composable
fun OndaSectionHeader(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(start = Onda.PagePadding, end = Onda.PagePadding, top = 26.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = Onda.Text,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp,
            modifier = Modifier.weight(1f),
        )
        if (action != null) {
            Text(
                text = action,
                color = Onda.Muted,
                fontSize = 14.sp,
                modifier = Modifier.clickable(enabled = onAction != null) { onAction?.invoke() },
            )
        }
    }
}

/** Full-width listening row: 56dp artwork, title, "artist · duration", optional equaliser. */
@Composable
fun OndaTrackRow(
    title: String,
    subtitle: String,
    thumbnail: String?,
    playing: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier =
            modifier
                .padding(horizontal = Onda.PagePadding, vertical = 4.dp)
                .fillMaxWidth()
                .clip(shape)
                .background(if (playing) Onda.Raised else Onda.Card)
                .border(1.dp, Onda.Border, shape)
                .clickable(onClick = onClick)
                .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(Onda.ArtRadius))
                    .background(Onda.Raised),
        ) {
            if (thumbnail != null) {
                AsyncImage(
                    model = thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (playing) Onda.Accent else Onda.Text,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.3).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = Onda.Muted,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (playing) {
            OndaEqualiser()
        }
    }
}

/** The tiny three-bar equaliser shown on the playing row. */
@Composable
fun OndaEqualiser(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(start = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        listOf(8.dp, 14.dp, 10.dp).forEach { barHeight ->
            Box(
                Modifier
                    .width(3.dp)
                    .height(barHeight)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Onda.Accent),
            )
        }
    }
}

/** 2x2 stat block with thin dividers, used at the top of the library. */
@Composable
fun OndaStatGrid(
    stats: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = Onda.PagePadding)) {
        stats.chunked(2).forEachIndexed { rowIndex, row ->
            if (rowIndex > 0) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(Onda.Border))
            }
            Row(Modifier.fillMaxWidth()) {
                row.forEachIndexed { columnIndex, stat ->
                    if (columnIndex > 0) {
                        Box(Modifier.width(1.dp).height(84.dp).background(Onda.Border))
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 18.dp, vertical = 18.dp)) {
                        Text(
                            text = stat.first,
                            color = Onda.Text,
                            fontSize = 38.sp,
                            lineHeight = 42.sp,
                            fontWeight = FontWeight.Normal,
                            letterSpacing = (-1.2).sp,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stat.second,
                            color = Onda.Muted,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
    }
}

/** Outlined pill used for quick searches and filters. */
@Composable
fun OndaChip(
    label: String,
    selected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier =
            modifier
                .clip(shape)
                .background(if (selected) Onda.Raised else Color.Transparent)
                .border(1.dp, if (selected) Onda.Raised else Onda.Border, shape)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            color = if (selected) Onda.Text else MokaTokens.colors.chromeText,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

/** Row of the "Menu" sheet: outlined tile with an accent icon and a label. */
@Composable
fun OndaMenuTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier =
            modifier
                .clip(shape)
                .background(Onda.Card)
                .border(1.dp, Onda.Border, shape)
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Onda.Accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            color = Onda.Text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Formats a track length in milliseconds as m:ss. */
fun formatOndaDuration(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}


