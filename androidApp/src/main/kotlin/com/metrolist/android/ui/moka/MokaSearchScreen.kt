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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.voice_search
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource

/** MOKA search landing: the field, the genres to browse, and what was searched before. */
@Composable
fun MokaSearchScreen(
    genres: List<String>,
    recent: List<String>,
    onGenreClick: (String) -> Unit,
    onRecentClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    voiceSearchEnabled: Boolean = false,
    onVoiceSearchClick: () -> Unit = {},
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    // MOKA: hairline field, not a filled Material search box.
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                    .clickable { onSearchClick() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MokaMagnifier()
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Artists, Songs, Albums",
                    color = MokaMuted,
                    fontSize = 17.sp,
                    modifier = Modifier.weight(1f),
                )
                // Voice search sits in the field itself, where the reference puts it, and only when
                // the setting is on.
                if (voiceSearchEnabled) {
                    Icon(
                        imageVector = MetrolistIcons.Rounded.Mic,
                        contentDescription = stringResource(Res.string.voice_search),
                        tint = MokaMuted,
                        modifier =
                            Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .clickable { onVoiceSearchClick() },
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        MokaSectionHeader(title = "Browse", actionLabel = "", onSeeAll = {})
        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            genres.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { genre ->
                        Box(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .height(76.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                    .clickable { onGenreClick(genre) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Text(
                                text = genre,
                                color = MokaInk,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        if (recent.isNotEmpty()) {
            Spacer(Modifier.height(22.dp))
            MokaSectionHeader(title = "Recent", actionLabel = "", onSeeAll = {})
            Spacer(Modifier.height(6.dp))
        }

        recent.forEach { query ->
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable { onRecentClick(query) }
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MokaClockGlyph()
                Spacer(Modifier.width(16.dp))
                Text(
                    text = query,
                    color = MokaInk,
                    fontSize = 19.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun MokaMagnifier() {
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
}

@Composable
private fun MokaClockGlyph() {
    Canvas(modifier = Modifier.size(18.dp)) {
        drawCircle(
            color = MokaMuted,
            radius = size.minDimension * 0.42f,
            center = center,
            style = Stroke(width = size.minDimension * 0.09f),
        )
        drawLine(
            color = MokaMuted,
            start = center,
            end = Offset(center.x, center.y - size.height * 0.24f),
            strokeWidth = size.minDimension * 0.09f,
        )
    }
}

