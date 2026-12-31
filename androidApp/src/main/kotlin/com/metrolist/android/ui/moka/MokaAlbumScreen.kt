package com.metrolist.android.ui.moka

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.ui.theme.MokaTokens

data class MokaTrack(
    val id: String,
    val title: String,
    val artist: String,
    val duration: String,
)

/** MOKA album: the artwork bleeds off the top and dissolves into the tinted page that holds the tracks. */
@Composable
fun MokaAlbumScreen(
    kind: String,
    title: String,
    artist: String,
    meta: String,
    artwork: Any?,
    tracks: List<MokaTrack>,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onTrackClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onMore: () -> Unit = {},
    onShare: () -> Unit = {},
    onDownload: () -> Unit = {},
    onTrackMore: (String) -> Unit = {},
    description: String? = null,
    bottomContentPadding: Dp = 0.dp,
    listState: LazyListState = rememberLazyListState(),
) {
    // The page colour comes from the theme, not from a hardcoded black. This screen used to paint
    // itself black while the ink tokens followed the theme, so in Light every title was dark grey on
    // near-black. Now the surface and the ink come from the same place on every theme.
    val pageColor = MokaTokens.colors.background
    // Measured from the artwork itself, then clamped: a light cover in Dark gets pushed dark, a dark
    // one in Light gets pushed light, so the ink stays one colour per theme on every album.
    val artworkInk = ArtworkInk.of(rememberArtworkLuminance(artwork), MokaTokens.colors.light)
    val washAlpha = 0.55f
    // MOKA: the album page is a lazy list, not a scrolling column. The column composed and measured
    // every track row on every frame, which is what a scroll frame on this screen was paying for,
    // and it left AlbumScreen's own list state with nothing to read: pagination never fired and the
    // top bar never took its surface colour. The header stays the first item, so nothing moves.
    LazyColumn(
        modifier = modifier.fillMaxWidth().background(pageColor),
        state = listState,
        flingBehavior = rememberMokaFlingBehavior(),
        contentPadding = PaddingValues(bottom = bottomContentPadding),
    ) {
        item(key = "moka_album_header") {
        Box(modifier = Modifier.fillMaxWidth().height(430.dp)) {
            MokaArtwork(model = artwork, modifier = Modifier.fillMaxSize())
            Box(
                modifier =
                    Modifier.fillMaxSize().background(
                        // The artwork wash fades into the page colour instead of into black: on Light
                        // that keeps the page light so the dark ink stays readable, on Dark and Pure
                        // Black it lands on the same near-black it always did.
                        Brush.verticalGradient(
                            0f to pageColor.copy(alpha = washAlpha),
                            0.55f to pageColor.copy(alpha = washAlpha),
                            1f to pageColor,
                        ),
                    ),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MokaCircleButton(onClick = onBack, scrim = artworkInk.scrim) { MokaBackGlyph(artworkInk.primary) }
                Spacer(Modifier.weight(1f))
                MokaCircleButton(onClick = onShare, scrim = artworkInk.scrim) { MokaShareGlyph(artworkInk.primary) }
                Spacer(Modifier.width(10.dp))
                MokaCircleButton(onClick = onMore, scrim = artworkInk.scrim) { MokaDotsGlyph(artworkInk.primary) }
            }
            Column(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 28.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = kind.uppercase(),
                    color = artworkInk.muted,
                    fontSize = 12.sp,
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = title,
                    color = artworkInk.primary,
                    fontSize = 34.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(text = artist, color = artworkInk.muted, fontSize = 19.sp)
                Spacer(Modifier.height(4.dp))
                Text(text = meta, color = Color.White.copy(alpha = 0.55f), fontSize = 14.sp)
            }
        }
        }

        if (!description.isNullOrBlank()) {
            item(key = "moka_album_description") {
            // The album's own blurb, when the source has one. No header, no empty space when it does not.
            Text(
                text = description,
                color = MokaMuted,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            )
            }
        }

        item(key = "moka_album_actions") {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier =
                    Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(MokaInk)
                        .clickable { onPlay() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MokaPlayGlyph(tint = pageColor)
                Spacer(Modifier.width(10.dp))
                Text(text = "Play", color = pageColor, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
            MokaCircleButton(onClick = onShuffle, size = 52) { MokaShuffleGlyph() }
            MokaCircleButton(onClick = onDownload, size = 52) { MokaDownloadGlyph() }
        }
        }

        itemsIndexed(tracks, key = { index, track -> "${track.id}_$index" }) { index, track ->
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onTrackClick(track.id) }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = (index + 1).toString(),
                        color = MokaMuted,
                        fontSize = 14.sp,
                        modifier = Modifier.width(22.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            color = MokaInk,
                            fontSize = 17.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = track.artist,
                            color = MokaMuted,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(text = track.duration, color = MokaMuted, fontSize = 14.sp)
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.size(24.dp).clickable { onTrackMore(track.id) }, contentAlignment = Alignment.Center) {
                        MokaDotsGlyph()
                    }
                }
                Box(Modifier.fillMaxWidth().padding(start = 28.dp).height(0.5.dp).background(MokaHairline))
            }
        }
    }
}

@Composable
private fun MokaCircleButton(
    onClick: () -> Unit,
    size: Int = 44,
    scrim: Color = MokaTokens.colors.background.copy(alpha = 0.55f),
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier.size(size.dp).clip(CircleShape).background(scrim).clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun MokaBackGlyph(tint: Color = MokaInk) {
    Canvas(modifier = Modifier.size(18.dp)) {
        drawLine(
            color = tint,
            start = Offset(size.width * 0.62f, size.height * 0.2f),
            end = Offset(size.width * 0.32f, size.height * 0.5f),
            strokeWidth = size.minDimension * 0.11f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.32f, size.height * 0.5f),
            end = Offset(size.width * 0.62f, size.height * 0.8f),
            strokeWidth = size.minDimension * 0.11f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun MokaDotsGlyph(tint: Color = MokaInk) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val r = size.minDimension * 0.09f
        listOf(0.22f, 0.5f, 0.78f).forEach { x ->
            drawCircle(color = tint, radius = r, center = Offset(size.width * x, size.height * 0.5f))
        }
    }
}

@Composable
private fun MokaShareGlyph(tint: Color = MokaInk) {
    Canvas(modifier = Modifier.size(18.dp)) {
        drawLine(
            color = tint,
            start = Offset(size.width * 0.5f, size.height * 0.62f),
            end = Offset(size.width * 0.5f, size.height * 0.08f),
            strokeWidth = size.minDimension * 0.1f,
            cap = StrokeCap.Round,
        )
        val path = Path()
        path.moveTo(size.width * 0.3f, size.height * 0.26f)
        path.lineTo(size.width * 0.5f, size.height * 0.06f)
        path.lineTo(size.width * 0.7f, size.height * 0.26f)
        drawPath(path, color = tint, style = Stroke(width = size.minDimension * 0.1f))
        drawRect(
            color = tint,
            topLeft = Offset(size.width * 0.24f, size.height * 0.62f),
            size = Size(size.width * 0.52f, size.height * 0.3f),
            style = Stroke(width = size.minDimension * 0.1f),
        )
    }
}

@Composable
private fun MokaPlayGlyph(tint: Color = MokaInk) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val path = Path()
        path.moveTo(size.width * 0.16f, size.height * 0.06f)
        path.lineTo(size.width * 0.92f, size.height * 0.5f)
        path.lineTo(size.width * 0.16f, size.height * 0.94f)
        path.close()
        drawPath(path, color = tint)
    }
}

@Composable
private fun MokaShuffleGlyph() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.minDimension * 0.085f
        fun arrow(tipX: Float, tipY: Float, dir: Float) {
            val path = Path()
            val back = size.width * 0.14f
            path.moveTo(tipX, tipY)
            path.lineTo(tipX - back, tipY - size.height * 0.13f * dir)
            path.lineTo(tipX - back, tipY + size.height * 0.13f * dir)
            path.close()
            drawPath(path, color = MokaInk)
        }
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.08f, size.height * 0.74f),
            end = Offset(size.width * 0.58f, size.height * 0.26f),
            strokeWidth = w,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.58f, size.height * 0.26f),
            end = Offset(size.width * 0.84f, size.height * 0.26f),
            strokeWidth = w,
            cap = StrokeCap.Round,
        )
        arrow(size.width * 0.94f, size.height * 0.26f, -1f)
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.08f, size.height * 0.26f),
            end = Offset(size.width * 0.58f, size.height * 0.74f),
            strokeWidth = w,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.58f, size.height * 0.74f),
            end = Offset(size.width * 0.84f, size.height * 0.74f),
            strokeWidth = w,
            cap = StrokeCap.Round,
        )
        arrow(size.width * 0.94f, size.height * 0.74f, 1f)
    }
}

@Composable
private fun MokaDownloadGlyph() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.minDimension * 0.09f
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.5f, size.height * 0.12f),
            end = Offset(size.width * 0.5f, size.height * 0.66f),
            strokeWidth = w,
            cap = StrokeCap.Round,
        )
        val path = Path()
        path.moveTo(size.width * 0.28f, size.height * 0.46f)
        path.lineTo(size.width * 0.5f, size.height * 0.68f)
        path.lineTo(size.width * 0.72f, size.height * 0.46f)
        drawPath(path, color = MokaInk, style = Stroke(width = w))
        drawLine(
            color = MokaInk,
            start = Offset(size.width * 0.24f, size.height * 0.86f),
            end = Offset(size.width * 0.76f, size.height * 0.86f),
            strokeWidth = w,
            cap = StrokeCap.Round,
        )
    }
}


