package com.metrolist.android.ui.moka

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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

        Spacer(Modifier.height(14.dp))


        MokaTileRows(items = downloads.ifEmpty { recentlyAdded }, onItemClick = onItemClick)

        MokaLibraryFilterRow(glyphIndex = 0, label = "Playlists", onClick = { onOpenFilter(MokaLibraryFilter.PLAYLISTS) })
        MokaLibraryFilterRow(glyphIndex = 3, label = "Artists", onClick = { onOpenFilter(MokaLibraryFilter.ARTISTS) })
        MokaLibraryFilterRow(glyphIndex = 1, label = "Albums", onClick = { onOpenFilter(MokaLibraryFilter.ALBUMS) })
        MokaLibraryFilterRow(glyphIndex = 2, label = "Songs", onClick = { onOpenFilter(MokaLibraryFilter.SONGS) })
        MokaLibraryFilterRow(glyphIndex = 4, label = "Downloaded", onClick = { onOpenFilter(MokaLibraryFilter.DOWNLOADED) })

        Spacer(Modifier.height(24.dp))
        Text(
            text = "Recently Added",
            color = MokaInk,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 10.dp),
        )
        recentlyAdded.forEach { item ->
            MokaLibraryRow(item = item, trailing = MokaRowTrailing.NONE, onClick = { onItemClick(item.id) }, onLongClick = { onItemLongClick(item.id) })
        }
    }
}

@Composable
private fun MokaLibraryFilterRow(
    glyphIndex: Int,
    label: String,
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
        Canvas(modifier = Modifier.size(14.dp)) {
            drawLine(
                color = MokaMuted,
                start = Offset(size.width * 0.30f, size.height * 0.18f),
                end = Offset(size.width * 0.68f, size.height * 0.50f),
                strokeWidth = size.minDimension * 0.14f,
            )
            drawLine(
                color = MokaMuted,
                start = Offset(size.width * 0.68f, size.height * 0.50f),
                end = Offset(size.width * 0.30f, size.height * 0.82f),
                strokeWidth = size.minDimension * 0.14f,
            )
        }
    }
}

/** Two rows of small square tiles with the name underneath. Content, not navigation. */
@Composable
private fun MokaTileRows(
    items: List<MokaShelfItem>,
    onItemClick: (String) -> Unit,
) {
    val shown = items.take(6)
    if (shown.isEmpty()) return
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        shown.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowItems.forEach { item ->
                    Column(modifier = Modifier.width(96.dp).clickable { onItemClick(item.id) }) {
                        MokaArtwork(model = item.artwork, modifier = Modifier.size(96.dp).clip(RoundedCornerShape(3.dp)))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = item.title,
                            color = MokaInk,
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

enum class MokaLibraryFilter { PLAYLISTS, ALBUMS, SONGS, ARTISTS, DOWNLOADED }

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
            4 -> {
                drawLine(
                    color = MokaInk,
                    start = Offset(size.width * 0.5f, size.height * 0.12f),
                    end = Offset(size.width * 0.5f, size.height * 0.62f),
                    strokeWidth = size.minDimension * 0.11f,
                )
                drawLine(
                    color = MokaInk,
                    start = Offset(size.width * 0.24f, size.height * 0.40f),
                    end = Offset(size.width * 0.5f, size.height * 0.66f),
                    strokeWidth = size.minDimension * 0.11f,
                )
                drawLine(
                    color = MokaInk,
                    start = Offset(size.width * 0.76f, size.height * 0.40f),
                    end = Offset(size.width * 0.5f, size.height * 0.66f),
                    strokeWidth = size.minDimension * 0.11f,
                )
                drawLine(
                    color = MokaInk,
                    start = Offset(size.width * 0.22f, size.height * 0.88f),
                    end = Offset(size.width * 0.78f, size.height * 0.88f),
                    strokeWidth = size.minDimension * 0.11f,
                )
            }
        }
    }
}
