package com.metrolist.android.ui.moka

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** MOKA downloads: what is on the device, counted, then listed by kind. */
@Composable
fun MokaDownloadsScreen(
    summary: String,
    tabs: List<String>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    featured: List<MokaShelfItem>,
    sectionTitle: String,
    rows: List<MokaShelfItem>,
    onBack: () -> Unit,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onItemLongClick: (String) -> Unit = {},
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp),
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
                fontSize = 36.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.2).sp,
            )
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = summary,
            color = MokaMuted,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        Spacer(Modifier.height(16.dp))
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MokaChip)
                    .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            tabs.forEachIndexed { index, label ->
                val selected = index == selectedTab
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) MokaInk else MokaChip)
                            .clickable { onTabSelected(index) }
                            .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (selected) androidx.compose.ui.graphics.Color.Black else MokaMuted,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        if (featured.isNotEmpty()) {
            LazyRow(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(featured, key = { it.id }) { item ->
                    Column(modifier = Modifier.width(116.dp).clickable { onItemClick(item.id) }) {
                        MokaArtwork(
                            model = item.artwork,
                            modifier = Modifier.size(116.dp).clip(RoundedCornerShape(4.dp)),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = item.title,
                            color = MokaInk,
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.subtitle,
                            color = MokaMuted,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
        }

        MokaSectionHeader(title = sectionTitle, actionLabel = "", onSeeAll = {})
        Spacer(Modifier.height(8.dp))

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            rows.forEach { item ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable { onItemClick(item.id) }
                            .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MokaArtwork(
                        model = item.artwork,
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(3.dp)),
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            color = MokaInk,
                            fontSize = 17.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.subtitle,
                            color = MokaMuted,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    MokaCheckMark()
                }
                Box(Modifier.fillMaxWidth().padding(start = 66.dp).height(0.5.dp).background(MokaHairline))
            }
        }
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
