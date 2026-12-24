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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** MOKA library: the shelf counts first, then what is downloaded, then what arrived last. */
@Composable
fun MokaLibraryScreen(
    counts: MokaLibraryCounts,
    downloads: List<MokaShelfItem>,
    recentlyAdded: List<MokaShelfItem>,
    onOpenFilter: (MokaLibraryFilter) -> Unit,
    onSearchClick: () -> Unit,
    onSeeAll: (String) -> Unit,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onItemLongClick: (String) -> Unit = {},
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Library",
                color = MokaInk,
                fontSize = 40.sp,
                lineHeight = 46.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.4).sp,
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(3) {
                        Box(Modifier.size(4.dp).clip(CircleShape).background(MokaInk))
                    }
                }
            }
        }

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(14.dp))
                    // MOKA: a hairline field on the page, not a filled Material search box.
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                    .clickable { onSearchClick() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(modifier = Modifier.size(16.dp)) {
                    drawCircle(
                        color = MokaMuted,
                        radius = size.minDimension * 0.34f,
                        center = Offset(size.width * 0.42f, size.height * 0.42f),
                        style = Stroke(width = size.minDimension * 0.12f),
                    )
                    drawLine(
                        color = MokaMuted,
                        start = Offset(size.width * 0.66f, size.height * 0.66f),
                        end = Offset(size.width * 0.95f, size.height * 0.95f),
                        strokeWidth = size.minDimension * 0.12f,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(text = "Artists, Albums, Songs", color = MokaMuted, fontSize = 17.sp)
            }
        }

        Spacer(Modifier.height(14.dp))

        MokaLibraryFilterRow(
            glyphIndex = 0,
            label = "Playlists",
            count = counts.playlists,
            onClick = { onOpenFilter(MokaLibraryFilter.PLAYLISTS) },
        )
        MokaLibraryFilterRow(
            glyphIndex = 1,
            label = "Albums",
            count = counts.albums,
            onClick = { onOpenFilter(MokaLibraryFilter.ALBUMS) },
        )
        MokaLibraryFilterRow(
            glyphIndex = 2,
            label = "Songs",
            count = counts.songs,
            onClick = { onOpenFilter(MokaLibraryFilter.SONGS) },
        )
        MokaLibraryFilterRow(
            glyphIndex = 3,
            label = "Artists",
            count = counts.artists,
            onClick = { onOpenFilter(MokaLibraryFilter.ARTISTS) },
        )

        Spacer(Modifier.height(20.dp))
        MokaSectionHeader(title = "Downloads", actionLabel = "See All", onSeeAll = { onSeeAll("downloads") })
        Spacer(Modifier.height(8.dp))
        downloads.forEach { item ->
            MokaLibraryRow(item = item, trailing = MokaRowTrailing.DOWNLOADED, onClick = { onItemClick(item.id) }, onLongClick = { onItemLongClick(item.id) })
        }

        Spacer(Modifier.height(20.dp))
        MokaSectionHeader(title = "Recently Added", actionLabel = "See All", onSeeAll = { onSeeAll("recent") })
        Spacer(Modifier.height(8.dp))
        recentlyAdded.forEach { item ->
            MokaLibraryRow(item = item, trailing = MokaRowTrailing.NONE, onClick = { onItemClick(item.id) }, onLongClick = { onItemLongClick(item.id) })
        }
    }
}

@Composable
private fun MokaLibraryFilterRow(
    glyphIndex: Int,
    label: String,
    count: Int,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            MokaLibraryGlyph(glyphIndex)
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            color = MokaInk,
            fontSize = 21.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.weight(1f))
        Text(text = count.toString(), color = MokaMuted, fontSize = 17.sp)
    }
}

enum class MokaLibraryFilter { PLAYLISTS, ALBUMS, SONGS, ARTISTS }

enum class MokaRowTrailing { NONE, DOWNLOADED }

data class MokaLibraryCounts(
    val playlists: Int = 0,
    val albums: Int = 0,
    val songs: Int = 0,
    val artists: Int = 0,
)

@Composable
private fun MokaLibraryRow(
    item: MokaShelfItem,
    trailing: MokaRowTrailing,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 20.dp, vertical = 6.dp),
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
                lineHeight = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        when (trailing) {
            MokaRowTrailing.DOWNLOADED -> MokaDownloadedMark()
            MokaRowTrailing.NONE -> Unit
        }
    }
}

@Composable
private fun MokaDownloadedMark() {
    Canvas(modifier = Modifier.size(20.dp)) {
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.12f, size.height * 0.52f),
            end = Offset(size.width * 0.4f, size.height * 0.8f),
            strokeWidth = size.minDimension * 0.1f,
        )
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.4f, size.height * 0.8f),
            end = Offset(size.width * 0.9f, size.height * 0.2f),
            strokeWidth = size.minDimension * 0.1f,
        )
    }
}

@Composable
private fun MokaLibraryGlyph(glyphIndex: Int) {
    Canvas(modifier = Modifier.size(20.dp)) {
        when (glyphIndex) {
            0 -> {
                repeat(3) { index ->
                    val y = size.height * (0.24f + index * 0.26f)
                    drawRect(
                        color = MokaInk,
                        topLeft = Offset(size.width * 0.08f, y),
                        size = Size(size.width * 0.5f, size.height * 0.08f),
                    )
                }
                drawCircle(color = MokaInk, radius = size.minDimension * 0.12f, center = Offset(size.width * 0.78f, size.height * 0.7f))
            }
            1 -> {
                drawCircle(color = MokaInk, radius = size.minDimension * 0.46f, center = center, style = Stroke(width = size.minDimension * 0.09f))
                drawCircle(color = MokaInk, radius = size.minDimension * 0.16f, center = center)
            }
            2 -> {
                drawCircle(color = MokaInk, radius = size.minDimension * 0.16f, center = Offset(size.width * 0.3f, size.height * 0.74f))
                drawRect(
                    color = MokaInk,
                    topLeft = Offset(size.width * 0.42f, size.height * 0.16f),
                    size = Size(size.width * 0.08f, size.height * 0.58f),
                )
            }
            3 -> {
                drawCircle(color = MokaInk, radius = size.minDimension * 0.18f, center = Offset(size.width * 0.5f, size.height * 0.32f))
                drawArc(
                    color = MokaInk,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(size.width * 0.16f, size.height * 0.46f),
                    size = Size(size.width * 0.68f, size.height * 0.52f),
                    style = Stroke(width = size.minDimension * 0.1f),
                )
            }
        }
    }
}
