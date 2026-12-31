package com.metrolist.android.ui.moka

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.ui.theme.MokaTokens
import coil3.compose.AsyncImage
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.haptics.MokaHapticIntent
import com.metrolist.shared.ui.haptics.MokaMotion
import com.metrolist.shared.ui.haptics.MokaPressable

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
    listState: LazyListState = rememberLazyListState(),
    onItemLongClick: (String) -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onListenTogetherClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(bottom = 96.dp),
    miniPlayer: MokaMiniPlayerState? = null,
    onMiniPlayerToggle: () -> Unit = {},
    onMiniPlayerNext: () -> Unit = {},
    onMiniPlayerClick: () -> Unit = {},
) {
    LazyColumn(
        state = listState,
        flingBehavior = rememberMokaFlingBehavior(),
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
    ) {
        item(key = "home_title", contentType = "title") {
            // The page title is the top line: no wordmark above it. One avatar on the right carries the
            // chrome actions that used to sit beside the wordmark, so nothing that was reachable is lost.
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 16.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Home",
                    color = MokaInk,
                    fontSize = 36.sp,
                    lineHeight = 43.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.6).sp,
                    modifier = Modifier.weight(1f),
                )
                // The three actions stay out in the open, as they were before the wordmark went: the
                // title is the top line, the actions are the right edge.
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    MokaHeaderAction(onClick = onHistoryClick, label = "History") { MetrolistIcons.Outlined.MusicHistory }
                    MokaHeaderAction(onClick = onListenTogetherClick, label = "Listen together") { MetrolistIcons.Outlined.Group }
                    MokaHeaderAction(onClick = onAccountClick, label = "Account") { MetrolistIcons.Outlined.AccountCircle }
                }
            }
        }

        shelves.forEachIndexed { index, shelf ->
            // One rhythm for every shelf: 8dp after the header, 24dp between sections.
            // A header and its cover row travel as one item; song rows are their own items,
            // so a shelf costs the screen only what is visible, not everything it holds.
            item(key = "shelf_${shelf.key}_$index", contentType = "shelf_header") {
                Column {
                    Spacer(Modifier.height(if (index == 0) 8.dp else 24.dp))
                    MokaSectionHeader(
                        title = shelf.title,
                        actionLabel = shelf.actionLabel,
                        onSeeAll = { onSeeAll(shelf.key) },
                    )
                    Spacer(Modifier.height(10.dp))
                    if (shelf.style == MokaShelfStyle.COVERS) {
                        MokaCoverRow(shelf.items, onItemClick, onItemLongClick)
                    }
                }
            }
            if (shelf.style == MokaShelfStyle.ROWS) {
                itemsIndexed(
                    items = shelf.items,
                    key = { row, item -> "row_${shelf.key}_${index}_${row}_${item.id}" },
                    contentType = { _, _ -> "song_row" },
                ) { _, item ->
                    MokaListRow(item, onItemClick, onItemLongClick)
                }
            }
        }

        if (miniPlayer != null) {
            item(key = "mini_player", contentType = "mini_player") {
                MokaMiniPlayer(
                    state = miniPlayer,
                    onToggle = onMiniPlayerToggle,
                    onNext = onMiniPlayerNext,
                    onClick = onMiniPlayerClick,
                )
            }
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
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The title takes what is left and the label never wraps: a long shelf name used to
        // squeeze "See All" to zero width and stack it one letter per line.
        Text(
            text = title,
            color = MokaInk,
            fontSize = 17.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(7.dp))
        if (actionLabel.isNotEmpty()) {
            MokaPressable(onClick = onSeeAll, haptic = MokaHapticIntent.Selection) {
                Text(
                    text = actionLabel,
                    // Was 55% of MokaMuted, about 2.9:1 on black. Full MokaMuted is 5.6:1.
                    color = MokaMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            Spacer(Modifier.width(3.dp))
            Canvas(modifier = Modifier.size(12.dp)) {
                drawLine(
                    color = MokaMuted,
                    start = Offset(size.width * 0.34f, size.height * 0.18f),
                    end = Offset(size.width * 0.68f, size.height * 0.5f),
                    strokeWidth = size.minDimension * 0.22f,
                )
                drawLine(
                    color = MokaMuted,
                    start = Offset(size.width * 0.68f, size.height * 0.5f),
                    end = Offset(size.width * 0.34f, size.height * 0.82f),
                    strokeWidth = size.minDimension * 0.22f,
                )
            }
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
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.5.dp),
    ) {
        items(items, key = { it.id }, contentType = { "cover" }) { item ->
            val displayTitle = remember(item.title, item.subtitle) { titleWithoutArtist(item.title, item.subtitle) }
            MokaPressable(
                onClick = { onItemClick(item.id) },
                onLongClick = { onItemLongClick(item.id) },
                scale = MokaMotion.PRESS_SCALE_CARD,
            ) {
            Box(
                modifier =
                    Modifier
                        .width(120.dp)
                        .height(150.dp)
                        .clip(RoundedCornerShape(8.dp)),
            ) {
                MokaArtwork(model = item.artwork, modifier = Modifier.fillMaxSize())
                // A 3% white wash: the image is untouched, but a cover that is black to the edge now
                // reads as a surface with an edge instead of a hole in the page.
                Box(modifier = Modifier.matchParentSize().background(Color.White.copy(alpha = 0.03f)))
                // The artwork carries the type: a gradient under the caption instead of a panel.
                Box(
                    modifier =
                        Modifier.fillMaxSize().background(
                            // Multi-stop ramp: the floor is reached where the caption starts (49% of
                            // the card) and the ramp is long enough that no step reads as a line.
                            Brush.verticalGradient(
                                // The picture is the point. Nothing over it until two thirds down,
                                // then a short ramp that is solid only in the last strip behind the
                                // caption. Legibility comes from the local scrim below, not from
                                // darkening the whole cover.
                                0f to Color.Transparent,
                                0.55f to Color.Transparent,
                                0.66f to Color.Black.copy(alpha = 0.10f),
                                0.76f to Color.Black.copy(alpha = 0.30f),
                                0.86f to Color.Black.copy(alpha = 0.58f),
                                0.94f to Color.Black.copy(alpha = 0.82f),
                                1f to Color.Black.copy(alpha = 0.92f),
                            ),
                        ),
                )
                // A hairline round the card: covers that are dark at the edge otherwise dissolve into
                // the page, and then two rows of the same 120x150 card look like different sizes.
                Box(
                    modifier =
                        Modifier.matchParentSize().border(
                            0.5.dp,
                            Color.White.copy(alpha = 0.12f),
                            RoundedCornerShape(8.dp),
                        ),
                )
                // A tight scrim right behind the words: the cover keeps its picture, the caption keeps
                // its contrast. This is where the legibility comes from now.
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(58.dp)
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.45f to Color.Black.copy(alpha = 0.42f),
                                    1f to Color.Black.copy(alpha = 0.72f),
                                ),
                            ),
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomStart).padding(start = 6.dp, end = 6.dp, bottom = 5.dp),
                ) {
                    Box(
                        modifier = Modifier.size(17.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.42f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(8.dp)) {
                            val path = Path()
                            path.moveTo(size.width * 0.16f, 0f)
                            path.lineTo(size.width, size.height * 0.5f)
                            path.lineTo(size.width * 0.16f, size.height)
                            path.close()
                            drawPath(path, color = Color.White)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    // White, not the text token: this caption is drawn on the cover, and anything on
                    // artwork stays white in every theme.
                    Text(
                        text = displayTitle,
                        color = Color.White,
                        fontSize = 14.sp,
                        // Explicit lineHeight keeps Arabic diacritics and descenders inside the line.
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.1).sp,
                        // Multiline song titles: three lines when he asks for them, one otherwise.
                        maxLines = if (Settings.shared.multilineSongTitles) 3 else 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = item.subtitle.trim(),
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (item.isPlaying) {
                    MokaPlayingBars(
                        modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
                    )
                }
            }
            }
        }
    }
}


/** The MOKA wordmark: three rounded bars, then the name. */
@Composable
private fun MokaWordmark() {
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MokaListRow(
    item: MokaShelfItem,
    onItemClick: (String) -> Unit,
    onItemLongClick: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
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
                    maxLines = if (Settings.shared.multilineSongTitles) 3 else 1,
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

@Immutable
data class MokaShelfItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val artwork: String? = null,
    val isPlaying: Boolean = false,
)

@Immutable
data class MokaShelf(
    val key: String,
    val title: String,
    val style: MokaShelfStyle,
    val items: List<MokaShelfItem>,
    val actionLabel: String = "See All",
)

enum class MokaShelfStyle { COVERS, ROWS }

@Immutable
data class MokaMiniPlayerState(
    val title: String,
    val subtitle: String,
    val artwork: Any? = null,
    val isPlaying: Boolean = false,
)

// Composable getters, not top-level vals: a val captured the Pure Black value once at class load,
// which is why the app stayed black and white after switching to Light or Dark.
val MokaInk: Color
    get() = MokaTokens.colors.text

val MokaMuted: Color
    get() = MokaTokens.colors.textMuted

val MokaChip: Color
    get() = MokaTokens.colors.chip

val MokaHairline: Color
    get() = MokaTokens.colors.hairline

/**
 * Covers often carry "<title> - <artist>" while the artist is already shown on its own line under
 * the title. Strip the repeated tail for display only: the item's own title is never modified.
 */
private fun titleWithoutArtist(title: String, artist: String): String {
    if (artist.isBlank()) return title
    val artists = artist.split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }
    for (separator in listOf(" - ", " – ", " — ", " | ")) {
        val index = title.lastIndexOf(separator)
        if (index <= 0) continue
        val head = title.substring(0, index).trim()
        val tail = title.substring(index + separator.length).trim()
        if (head.isEmpty() || tail.isEmpty()) continue
        if (tail.lowercase() == artist.trim().lowercase() || tail.lowercase() in artists) return head
    }
    return title
}










