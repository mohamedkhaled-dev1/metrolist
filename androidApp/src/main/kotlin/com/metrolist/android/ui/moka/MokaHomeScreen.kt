package com.metrolist.android.ui.moka

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

/**
 * MOKA home. Monochrome chrome, artwork carries the colour: square covers on a plain black page,
 * no cards, no rounded boxes around rows, nothing but hairline separators between list rows.
 */
@Composable
fun MokaHomeScreen(
    shelves: List<MokaShelf>,
    onItemClick: (String) -> Unit,
    onSeeAll: (String) -> Unit,
    modifier: Modifier = Modifier,
    onItemLongClick: (String) -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(bottom = 96.dp),
    miniPlayer: MokaMiniPlayerState? = null,
    onMiniPlayerToggle: () -> Unit = {},
    onMiniPlayerNext: () -> Unit = {},
    onMiniPlayerClick: () -> Unit = {},
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Home",
                color = MokaInk,
                fontSize = 40.sp,
                lineHeight = 46.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.4).sp,
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(MokaChip).clickable { onSeeAll("menu") },
                contentAlignment = Alignment.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(3) {
                        Box(Modifier.size(4.dp).clip(CircleShape).background(MokaInk))
                    }
                }
            }
        }

        shelves.forEach { shelf ->
            Spacer(Modifier.height(18.dp))
            MokaSectionHeader(
                title = shelf.title,
                actionLabel = shelf.actionLabel,
                onSeeAll = { onSeeAll(shelf.key) },
            )
            Spacer(Modifier.height(12.dp))
            when (shelf.style) {
                MokaShelfStyle.COVERS -> MokaCoverRow(shelf.items, onItemClick, onItemLongClick)
                MokaShelfStyle.ROWS -> MokaListRows(shelf.items, onItemClick, onItemLongClick)
            }
        }

        Spacer(Modifier.height(contentPadding.calculateBottomPadding()))

        if (miniPlayer != null) {
            MokaMiniPlayer(
                state = miniPlayer,
                onToggle = onMiniPlayerToggle,
                onNext = onMiniPlayerNext,
                onClick = onMiniPlayerClick,
            )
        }
    }
}

@Composable
internal fun MokaSectionHeader(
    title: String,
    actionLabel: String,
    onSeeAll: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The title takes what is left and the label never wraps: a long shelf name used to
        // squeeze "See All" to zero width and stack it one letter per line.
        Text(
            text = title,
            color = MokaInk,
            fontSize = 23.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        Spacer(Modifier.width(12.dp))
        if (actionLabel.isNotEmpty()) {
            Text(
                text = actionLabel,
                color = MokaMuted,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.clickable { onSeeAll() },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MokaCoverRow(
    items: List<MokaShelfItem>,
    onItemClick: (String) -> Unit,
    onItemLongClick: (String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items, key = { it.id }) { item ->
            Column(
                modifier =
                    Modifier.width(116.dp).combinedClickable(
                        onClick = { onItemClick(item.id) },
                        onLongClick = { onItemLongClick(item.id) },
                    ),
            ) {
                Box {
                    MokaArtwork(
                        model = item.artwork,
                        modifier = Modifier.size(116.dp).clip(RoundedCornerShape(4.dp)),
                    )
                    if (item.isPlaying) {
                        MokaPlayingBars(
                            modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                        )
                    }
                }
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
                    lineHeight = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MokaListRows(
    items: List<MokaShelfItem>,
    onItemClick: (String) -> Unit,
    onItemLongClick: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        items.forEach { item ->
            Row(
                modifier =
                    Modifier.fillMaxWidth().combinedClickable(
                        onClick = { onItemClick(item.id) },
                        onLongClick = { onItemLongClick(item.id) },
                    ).padding(vertical = 8.dp),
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
                Spacer(Modifier.width(10.dp))
                if (item.isPlaying) {
                    MokaPlayingBars()
                    Spacer(Modifier.width(12.dp))
                }
                Text(text = "\u203A", color = MokaMuted, fontSize = 20.sp)
            }
            Box(Modifier.fillMaxWidth().padding(start = 66.dp).height(0.5.dp).background(MokaHairline))
        }
    }
}

@Composable
fun MokaArtwork(
    model: Any?,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.background(MokaChip)) {
        when {
            model is Painter -> Image(
                painter = model,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            model != null -> AsyncImage(
                model = model,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun MokaMiniPlayer(
    state: MokaMiniPlayerState,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MokaChip)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MokaArtwork(
            model = state.artwork,
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = state.title,
                color = MokaInk,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(1.dp))
            Text(
                text = state.subtitle,
                color = MokaMuted,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).clickable { onToggle() },
            contentAlignment = Alignment.Center,
        ) {
            MokaTransportGlyph(kind = if (state.isPlaying) MokaGlyph.PAUSE else MokaGlyph.PLAY)
        }
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).clickable { onNext() },
            contentAlignment = Alignment.Center,
        ) {
            MokaTransportGlyph(kind = MokaGlyph.NEXT)
        }
    }
}

@Composable
fun MokaPlayingBars(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(14.dp)) {
        val heights = listOf(0.45f, 1f, 0.7f)
        val barWidth = size.width * 0.22f
        heights.forEachIndexed { index, fraction ->
            val x = size.width * (0.06f + index * 0.32f)
            drawRect(
                color = MokaInk,
                topLeft = Offset(x, size.height * (1f - fraction)),
                size = Size(barWidth, size.height * fraction),
            )
        }
    }
}

enum class MokaGlyph { PLAY, PAUSE, NEXT }

@Composable
fun MokaTransportGlyph(kind: MokaGlyph) {
    Canvas(modifier = Modifier.size(20.dp)) {
        when (kind) {
            MokaGlyph.PLAY -> triangle(0.15f, 0.85f)
            MokaGlyph.PAUSE -> {
                bar(0.18f, 0.42f)
                bar(0.58f, 0.82f)
            }
            MokaGlyph.NEXT -> {
                triangle(0.05f, 0.55f)
                bar(0.68f, 0.85f)
            }
        }
    }
}

private fun DrawScope.triangle(fromX: Float, toX: Float) {
    val path = Path()
    path.moveTo(size.width * fromX, size.height * 0.08f)
    path.lineTo(size.width * toX, size.height * 0.5f)
    path.lineTo(size.width * fromX, size.height * 0.92f)
    path.close()
    drawPath(path, color = MokaInk)
}

private fun DrawScope.bar(fromX: Float, toX: Float) {
    drawRect(
        color = MokaInk,
        topLeft = Offset(size.width * fromX, size.height * 0.08f),
        size = Size(size.width * (toX - fromX), size.height * 0.84f),
    )
}

data class MokaShelfItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val artwork: Any? = null,
    val isPlaying: Boolean = false,
)

data class MokaShelf(
    val key: String,
    val title: String,
    val style: MokaShelfStyle,
    val items: List<MokaShelfItem>,
    val actionLabel: String = "See All",
)

enum class MokaShelfStyle { COVERS, ROWS }

data class MokaMiniPlayerState(
    val title: String,
    val subtitle: String,
    val artwork: Any? = null,
    val isPlaying: Boolean = false,
)

val MokaInk = Color(0xFFFFFFFF)
val MokaMuted = Color(0xFF8C8C8E)
val MokaChip = Color(0xFF1C1C1E)
val MokaHairline = Color(0xFF232325)
