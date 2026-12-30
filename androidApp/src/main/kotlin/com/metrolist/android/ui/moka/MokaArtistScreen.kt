package com.metrolist.android.ui.moka

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.ui.theme.MokaTokens

/** MOKA artist: bright photography, dark ink, the featured album, then the top songs. */
@Composable
fun MokaArtistScreen(
    name: String,
    meta: String,
    artwork: Any?,
    pageColor: Color,
    featuredTitle: String?,
    featuredSubtitle: String,
    featuredArtwork: Any?,
    topSongs: List<MokaShelfItem>,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onStar: () -> Unit,
    onFollow: () -> Unit,
    onSongClick: (String) -> Unit,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
    onMore: () -> Unit = {},
    onShare: () -> Unit = {},
    onFeaturedClick: () -> Unit = {},
) {
    // Token colours, like every other screen.
    val ink = MokaTokens.colors.text
    val muted = MokaTokens.colors.textMuted
    Column(modifier = modifier.fillMaxWidth().background(pageColor)) {
        Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
            MokaArtwork(model = artwork, modifier = Modifier.fillMaxSize())
            Box(
                modifier =
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.25f),
                            0.55f to Color.Black.copy(alpha = 0.55f),
                            1f to pageColor,
                        ),
                    ),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MokaLightCircle(onClick = onBack, tint = Color.Black.copy(alpha = 0.45f)) { MokaBackGlyph(ink) }
                Spacer(Modifier.weight(1f))
                MokaLightCircle(onClick = onShare, tint = Color.Black.copy(alpha = 0.45f)) { MokaShareGlyph(ink) }
                Spacer(Modifier.width(10.dp))
                MokaLightCircle(onClick = onMore, tint = Color.Black.copy(alpha = 0.45f)) { MokaDotsGlyph(ink) }
            }
        }

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = name,
                color = ink,
                fontSize = 40.sp,
                lineHeight = 44.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.6).sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(text = meta, color = muted, fontSize = 16.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                MokaLightCircle(onClick = onStar, size = 52, tint = Color.White.copy(alpha = 0.12f)) { MokaStarGlyph(ink) }
                Box(
                    modifier = Modifier.size(62.dp).clip(CircleShape).background(Color.White).clickable { onPlay() },
                    contentAlignment = Alignment.Center,
                ) {
                    MokaPlayGlyph(Color.Black)
                }
                MokaLightCircle(onClick = onFollow, size = 52, tint = Color.White.copy(alpha = 0.12f)) { MokaFollowGlyph(ink) }
            }

            Spacer(Modifier.height(20.dp))
            if (featuredTitle != null) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { onFeaturedClick() }
                            .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MokaArtwork(
                        model = featuredArtwork,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(6.dp)),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "FEATURED ALBUM",
                            color = muted,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = featuredTitle,
                            color = ink,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(text = featuredSubtitle, color = muted, fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Top Songs",
                    color = ink,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.6).sp,
                )
                Spacer(Modifier.weight(1f))
                Text(text = "See All", color = muted, fontSize = 15.sp, modifier = Modifier.clickable { onSeeAll() })
            }
            Spacer(Modifier.height(8.dp))

            topSongs.forEach { song ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onSongClick(song.id) }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MokaArtwork(
                        model = song.artwork,
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(3.dp)),
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            color = ink,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = song.subtitle,
                            color = muted,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    MokaDotsGlyph(ink)
                }
                Box(Modifier.fillMaxWidth().padding(start = 66.dp).height(0.5.dp).background(ink.copy(alpha = 0.12f)))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MokaLightCircle(
    onClick: () -> Unit,
    size: Int = 44,
    tint: Color,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier.size(size.dp).clip(CircleShape).background(tint).clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun MokaBackGlyph(tint: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        drawLine(tint, Offset(size.width * 0.62f, size.height * 0.2f), Offset(size.width * 0.32f, size.height * 0.5f), size.minDimension * 0.11f, StrokeCap.Round)
        drawLine(tint, Offset(size.width * 0.32f, size.height * 0.5f), Offset(size.width * 0.62f, size.height * 0.8f), size.minDimension * 0.11f, StrokeCap.Round)
    }
}

@Composable
private fun MokaDotsGlyph(tint: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val r = size.minDimension * 0.09f
        listOf(0.22f, 0.5f, 0.78f).forEach { x ->
            drawCircle(color = tint, radius = r, center = Offset(size.width * x, size.height * 0.5f))
        }
    }
}

@Composable
private fun MokaShareGlyph(tint: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.minDimension * 0.1f
        drawLine(tint, Offset(size.width * 0.5f, size.height * 0.62f), Offset(size.width * 0.5f, size.height * 0.08f), w, StrokeCap.Round)
        val path = Path()
        path.moveTo(size.width * 0.3f, size.height * 0.26f)
        path.lineTo(size.width * 0.5f, size.height * 0.06f)
        path.lineTo(size.width * 0.7f, size.height * 0.26f)
        drawPath(path, color = tint, style = Stroke(width = w))
        drawRect(
            color = tint,
            topLeft = Offset(size.width * 0.24f, size.height * 0.62f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.52f, size.height * 0.3f),
            style = Stroke(width = w),
        )
    }
}

@Composable
private fun MokaPlayGlyph(tint: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val path = Path()
        path.moveTo(size.width * 0.18f, size.height * 0.06f)
        path.lineTo(size.width * 0.92f, size.height * 0.5f)
        path.lineTo(size.width * 0.18f, size.height * 0.94f)
        path.close()
        drawPath(path, color = tint)
    }
}

@Composable
private fun MokaStarGlyph(tint: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val path = Path()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outer = size.minDimension * 0.46f
        val inner = outer * 0.44f
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) outer else inner
            val angle = Math.toRadians((-90 + i * 36).toDouble())
            val x = cx + (radius * kotlin.math.cos(angle)).toFloat()
            val y = cy + (radius * kotlin.math.sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color = tint, style = Stroke(width = size.minDimension * 0.08f))
    }
}

@Composable
private fun MokaFollowGlyph(tint: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.minDimension * 0.09f
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.17f,
            center = Offset(size.width * 0.4f, size.height * 0.34f),
            style = Stroke(width = w),
        )
        drawArc(
            color = tint,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(size.width * 0.12f, size.height * 0.5f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.56f, size.height * 0.46f),
            style = Stroke(width = w),
        )
        drawLine(tint, Offset(size.width * 0.78f, size.height * 0.28f), Offset(size.width * 0.78f, size.height * 0.56f), w, StrokeCap.Round)
        drawLine(tint, Offset(size.width * 0.64f, size.height * 0.42f), Offset(size.width * 0.92f, size.height * 0.42f), w, StrokeCap.Round)
    }
}

