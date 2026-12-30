package com.metrolist.android.ui.moka

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.text.bidiIsolated
import com.metrolist.shared.ui.haptics.MokaHapticIntent
import com.metrolist.shared.ui.haptics.MokaMotion
import com.metrolist.shared.ui.haptics.MokaPressable

/**
 * MOKA downloads, to the 29376 layout: a summary card, a segmented control that actually filters,
 * then the downloaded content with duration, the downloaded mark and its own overflow.
 */
@Composable
fun MokaDownloadsScreen(
    summary: String,
    @Suppress("UNUSED_PARAMETER") tabs: List<String>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    @Suppress("UNUSED_PARAMETER") featured: List<MokaShelfItem>,
    @Suppress("UNUSED_PARAMETER") sectionTitle: String,
    rows: List<MokaShelfItem>,
    onBack: () -> Unit,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onItemLongClick: (String) -> Unit = {},
    summaryDetail: String = "",
) {
    val tabLabels = listOf("All", "Songs", "Albums", "Playlists")
    val shown =
        when (selectedTab) {
            1 -> rows
            2 -> emptyList()
            3 -> emptyList()
            else -> rows
        }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MokaChip).clickable { onBack() },
                contentAlignment = Alignment.Center,
            ) {
                MokaChevronLeft()
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text = "Downloads",
                color = MokaInk,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.7).sp,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier =
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(1.dp, MokaHairline, CircleShape)
                        .clickable { onItemLongClick("") },
                contentAlignment = Alignment.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(3) {
                        Box(Modifier.size(3.dp).clip(CircleShape).background(MokaInk))
                    }
                }
            }
        }

        Row(
            modifier =
                Modifier
                    .padding(start = 14.dp, end = 14.dp, top = 16.dp)
                    .fillMaxWidth()
                    .height(76.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MokaChip)
                    .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).border(1.5.dp, MokaInk, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                MokaDownloadGlyph()
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(text = summary, color = MokaInk, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (summaryDetail.isNotEmpty()) "$summaryDetail \u00b7 Manage Storage" else "Manage Storage",
                    color = MokaMuted,
                    fontSize = 13.sp,
                )
            }
            MokaSmallChevron()
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier =
                Modifier
                    .padding(horizontal = 14.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MokaChip)
                    .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabLabels.forEachIndexed { index, label ->
                val selected = index == selectedTab
                MokaPressable(
                    onClick = { onTabSelected(index) },
                    haptic = MokaHapticIntent.Selection,
                    modifier = Modifier.weight(1f),
                ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) MokaInk else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (selected) Color.Black else MokaMuted,
                        fontSize = 15.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "Downloaded Content",
            color = MokaInk,
            fontSize = 22.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            modifier = Modifier.padding(horizontal = 14.dp),
        )
        Spacer(Modifier.height(10.dp))

        if (shown.isEmpty()) {
            Text(
                text = if (selectedTab == 2) "No albums downloaded yet" else "No playlists downloaded yet",
                color = MokaMuted,
                fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            )
        } else {
            shown.forEach { item ->
                MokaPressable(
                    onClick = { onItemClick(item.id) },
                    scale = MokaMotion.PRESS_SCALE_CARD,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MokaArtwork(
                        model = item.artwork,
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(7.dp)),
                    )
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = bidiIsolated(item.title),
                            color = MokaInk,
                            fontSize = 17.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = if (Settings.shared.multilineSongTitles) 3 else 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = bidiIsolated(item.subtitle),
                            color = MokaMuted,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    MokaCheckMark()
                    Spacer(Modifier.width(11.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
                        repeat(3) {
                            Box(Modifier.size(2.5.dp).clip(CircleShape).background(MokaMuted))
                        }
                    }
                }
                }
                Box(Modifier.fillMaxWidth().padding(start = 79.dp, end = 14.dp).height(0.5.dp).background(MokaHairline))
            }
        }
    }
}

@Composable
private fun MokaDownloadGlyph() {
    Canvas(modifier = Modifier.size(22.dp)) {
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.5f, size.height * 0.12f),
            end = Offset(size.width * 0.5f, size.height * 0.62f),
            strokeWidth = size.minDimension * 0.11f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.26f, size.height * 0.42f),
            end = Offset(size.width * 0.5f, size.height * 0.66f),
            strokeWidth = size.minDimension * 0.11f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.74f, size.height * 0.42f),
            end = Offset(size.width * 0.5f, size.height * 0.66f),
            strokeWidth = size.minDimension * 0.11f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.22f, size.height * 0.88f),
            end = Offset(size.width * 0.78f, size.height * 0.88f),
            strokeWidth = size.minDimension * 0.11f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun MokaSmallChevron() {
    Canvas(modifier = Modifier.size(13.dp)) {
        drawLine(
            color = MokaMuted,
            start = Offset(size.width * 0.34f, size.height * 0.16f),
            end = Offset(size.width * 0.7f, size.height * 0.5f),
            strokeWidth = size.minDimension * 0.2f,
        )
        drawLine(
            color = MokaMuted,
            start = Offset(size.width * 0.7f, size.height * 0.5f),
            end = Offset(size.width * 0.34f, size.height * 0.84f),
            strokeWidth = size.minDimension * 0.2f,
        )
    }
}

@Composable
private fun MokaChevronLeft() {
    Canvas(modifier = Modifier.size(18.dp)) {
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.62f, size.height * 0.2f),
            end = Offset(size.width * 0.32f, size.height * 0.5f),
            strokeWidth = size.minDimension * 0.11f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.32f, size.height * 0.5f),
            end = Offset(size.width * 0.62f, size.height * 0.8f),
            strokeWidth = size.minDimension * 0.11f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun MokaCheckMark() {
    Canvas(modifier = Modifier.size(20.dp)) {
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.12f, size.height * 0.52f),
            end = Offset(size.width * 0.4f, size.height * 0.8f),
            strokeWidth = size.minDimension * 0.1f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.4f, size.height * 0.8f),
            end = Offset(size.width * 0.9f, size.height * 0.2f),
            strokeWidth = size.minDimension * 0.1f,
            cap = StrokeCap.Round,
        )
    }
}




