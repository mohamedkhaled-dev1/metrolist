package com.metrolist.android.ui.moka

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.haptics.MokaHapticIntent
import com.metrolist.shared.ui.haptics.MokaMotion
import com.metrolist.shared.ui.haptics.MokaPressable
import com.metrolist.shared.ui.screens.LibraryAutoPlaylist

/**
 * MOKA library, to the 29376 layout: wordmark and chrome actions, the title, a search field, the
 * five counts as one stack of cards, then recently added as artwork cards with their own overflow.
 */
@Composable
fun MokaLibraryScreen(
    counts: MokaLibraryCounts,
    @Suppress("UNUSED_PARAMETER") downloads: List<MokaShelfItem>,
    recentlyAdded: List<MokaShelfItem>,
    onOpenFilter: (MokaLibraryFilter) -> Unit,
    autoPlaylists: List<LibraryAutoPlaylist> = emptyList(),
    onAutoPlaylistClick: (String) -> Unit = {},
    onSearchClick: () -> Unit,
    onSeeAll: (String) -> Unit,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onItemLongClick: (String) -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onListenTogetherClick: () -> Unit = {},
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 18.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MokaLibraryWordmark()
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                // One set, one order, on every page: history, people, account. Search is the field
                // under the title on this page, so it does not need a header slot as well.
                MokaLibraryHeaderAction(onClick = onHistoryClick) { MetrolistIcons.Outlined.MusicHistory }
                MokaLibraryHeaderAction(onClick = onListenTogetherClick) { MetrolistIcons.Outlined.Group }
                MokaLibraryHeaderAction(onClick = onAccountClick) { MetrolistIcons.Outlined.AccountCircle }
            }
        }
        Text(
            text = "Library",
            color = MokaInk,
            fontSize = 35.sp,
            lineHeight = 42.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.8).sp,
            modifier = Modifier.padding(start = 14.dp, top = 18.dp),
        )
        Row(
            modifier =
                Modifier
                    .padding(start = 14.dp, end = 14.dp, top = 14.dp)
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MokaChip)
                    .clickable { onSearchClick() }
                    .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = MetrolistIcons.Outlined.Search,
                contentDescription = null,
                tint = MokaMuted,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(9.dp))
            Text(text = "Search in Library...", color = MokaMuted, fontSize = 15.sp)
        }

        Spacer(Modifier.height(16.dp))
        MokaCountCard(glyphIndex = 0, label = "Playlists", count = counts.playlists) { onOpenFilter(MokaLibraryFilter.PLAYLISTS) }
        MokaCountCard(glyphIndex = 3, label = "Artists", count = counts.artists) { onOpenFilter(MokaLibraryFilter.ARTISTS) }
        MokaCountCard(glyphIndex = 1, label = "Albums", count = counts.albums) { onOpenFilter(MokaLibraryFilter.ALBUMS) }
        MokaCountCard(glyphIndex = 2, label = "Songs", count = counts.songs) { onOpenFilter(MokaLibraryFilter.SONGS) }
        MokaCountCard(glyphIndex = 4, label = "Downloaded", count = counts.downloaded) { onOpenFilter(MokaLibraryFilter.DOWNLOADED) }

        if (autoPlaylists.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Playlists",
                color = MokaInk,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                modifier = Modifier.padding(start = 14.dp),
            )
            Spacer(Modifier.height(6.dp))
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
                autoPlaylists.forEach { playlist ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { onAutoPlaylistClick(playlist.type) }
                                .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MokaChip),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = playlist.icon,
                                contentDescription = null,
                                tint = MokaInk,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = playlist.title,
                                color = MokaInk,
                                fontSize = 17.sp,
                                lineHeight = 21.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = playlist.subtitle,
                                color = MokaMuted,
                                fontSize = 14.sp,
                                lineHeight = 18.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        MokaChevron()
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Recently Added",
                color = MokaInk,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "See All",
                color = MokaMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onSeeAll("recent") },
            )
            Spacer(Modifier.width(4.dp))
            MokaChevron()
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            items(recentlyAdded, key = { it.id }) { item ->
                MokaPressable(
                    onClick = { onItemClick(item.id) },
                    scale = MokaMotion.PRESS_SCALE_CARD,
                    modifier = Modifier.width(86.dp),
                ) {
                Column {
                    Box {
                        MokaArtwork(
                            model = item.artwork,
                            modifier = Modifier.size(86.dp).clip(RoundedCornerShape(7.dp)),
                        )
                        Box(
                            modifier =
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(5.dp)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(3) {
                                    Box(Modifier.size(2.5.dp).clip(CircleShape).background(MokaInk))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.title,
                        color = MokaInk,
                        fontSize = 13.5.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = if (Settings.shared.multilineSongTitles) 3 else 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = item.subtitle,
                        color = MokaMuted,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun MokaCountCard(
    glyphIndex: Int,
    label: String,
    count: Int,
    onClick: () -> Unit,
) {
    MokaPressable(
        onClick = onClick,
        haptic = MokaHapticIntent.Selection,
        scale = MokaMotion.PRESS_SCALE_CARD,
        modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
    ) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MokaChip)
                .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MokaLibraryGlyph(glyphIndex)
        Spacer(Modifier.width(15.dp))
        Text(text = label, color = MokaInk, fontSize = 17.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Text(text = count.toString(), color = MokaMuted, fontSize = 16.sp)
        Spacer(Modifier.width(10.dp))
        MokaChevron()
    }
    }
}

@Composable
private fun MokaChevron() {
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
private fun MokaLibraryHeaderAction(
    onClick: () -> Unit,
    icon: () -> ImageVector,
) {
    Icon(
        imageVector = icon(),
        contentDescription = null,
        tint = MokaInk,
        modifier = Modifier.size(16.dp).clickable { onClick() },
    )
}

/** The MOKA wordmark: three rounded bars, then the name. */
@Composable
private fun MokaLibraryWordmark() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(width = 22.dp, height = 22.dp)) {
            val barWidth = size.width * 0.15f
            val fractions = listOf(0.52f, 1f, 0.78f)
            fractions.forEachIndexed { index, fraction ->
                drawRoundRect(
                    color = MokaInk,
                    topLeft = Offset(size.width * (0.08f + index * 0.34f), size.height * (1f - fraction)),
                    size = Size(barWidth, size.height * fraction),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                )
            }
        }
        Spacer(Modifier.width(9.dp))
        Text(
            text = "MOKA",
            color = MokaInk,
            fontSize = 26.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
        )
    }
}

enum class MokaLibraryFilter { PLAYLISTS, ALBUMS, SONGS, ARTISTS, DOWNLOADED }

enum class MokaRowTrailing { NONE, DOWNLOADED }

data class MokaLibraryCounts(
    val playlists: Int = 0,
    val albums: Int = 0,
    val songs: Int = 0,
    val artists: Int = 0,
    val downloaded: Int = 0,
)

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




