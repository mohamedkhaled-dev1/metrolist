/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Onda player surface: the whole Now Playing presentation as plain values, so it can be rendered
 * in CI and iterated on without a device. The real screen keeps its view model and feeds this.
 */

package com.metrolist.shared.ui.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.model.RepeatMode
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.components.images.AsyncImage

private val OndaAccent = Color(0xFFF56B3B)
private val OndaMuted = Color(0xFFA0A0A6)

/** What the Onda player shows, with no view model, no connection and no Koin. */
data class OndaPlayerState(
    val title: String,
    val artist: String,
    val album: String? = null,
    val artworkUrl: String? = null,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val isFavorite: Boolean = false,
    val isShuffled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val progress: Float = 0f,
    val positionText: String = "0:00",
    val durationText: String = "0:00",
    val queue: List<OndaQueueRow> = emptyList(),
)

/** One row of the up-next list. */
data class OndaQueueRow(
    val title: String,
    val artist: String,
    val isCurrent: Boolean = false,
)

@Composable
fun OndaPlayerSurface(
    state: OndaPlayerState,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit,
    onFavorite: () -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    modifier: Modifier = Modifier,
    onShowQueue: () -> Unit = {},
    onShowLyrics: () -> Unit = {},
) {
    var queueOpen by remember { mutableStateOf(false) }
    Box(modifier.fillMaxSize().background(Color.Black)) {
        // Blurred, heavily darkened artwork backdrop.
        if (state.artworkUrl != null) {
            AsyncImage(
                url = state.artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().blur(60.dp).padding(0.dp),
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.62f)))
        }

        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(12.dp))

            // Top row: back chevron, the Artwork / Lyrics / Queue control, then the two small actions.
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = MetrolistIcons.Outlined.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp).clickable(onClick = onBack),
                )
                Spacer(Modifier.weight(1f))
                Row(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OndaSegment(label = "Artwork", selected = true) {}
                    OndaSegment(label = "Lyrics", selected = false, onClick = onShowLyrics)
                    OndaSegment(label = "Queue", selected = queueOpen, onClick = { queueOpen = !queueOpen; onShowQueue() })
                }
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = MetrolistIcons.Outlined.Tune,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.size(16.dp))
                Icon(
                    imageVector = MetrolistIcons.Outlined.Info,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(Modifier.weight(1f))

            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .fillMaxWidth(0.78f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f)),
                ) {
                    if (state.artworkUrl != null) {
                        AsyncImage(
                            url = state.artworkUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            Spacer(Modifier.height(34.dp))

            Text(
                text = state.title,
                color = Color.White,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.7).sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = listOfNotNull(state.artist, state.album).joinToString(" \u00B7 "),
                color = OndaMuted,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )

            Spacer(Modifier.weight(1f))

            val sliderState = remember { SliderState(state.progress.coerceIn(0f, 1f), 0) }
            LaunchedEffect(state.progress) {
                val target = state.progress.coerceIn(0f, 1f)
                if (kotlin.math.abs(sliderState.value - target) > 0.002f) sliderState.value = target
            }
            Slider(
                state = sliderState,
                onValueChange = onSeek,
                thumb = {
                    Box(
                        Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                },
                track = {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(sliderState.value.coerceIn(0f, 1f))
                                .height(4.dp)
                                .background(Color.White),
                        )
                    }
                },
                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(24.dp),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(state.positionText, color = OndaMuted, fontSize = 12.sp)
                Text(state.durationText, color = OndaMuted, fontSize = 12.sp)
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(
                    imageVector =
                        if (state.isFavorite) {
                            MetrolistIcons.Filled.Favorite
                        } else {
                            MetrolistIcons.Outlined.FavoriteBorder
                        },
                    contentDescription = null,
                    tint = if (state.isFavorite) OndaAccent else Color.White,
                    modifier = Modifier.size(24.dp).clickable(onClick = onFavorite),
                )
                Icon(
                    imageVector = MetrolistIcons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
                Icon(
                    imageVector = MetrolistIcons.Outlined.Shuffle,
                    contentDescription = null,
                    tint = if (state.isShuffled) OndaAccent else Color.White,
                    modifier = Modifier.size(24.dp).clickable(onClick = onShuffle),
                )
                Icon(
                    imageVector = MetrolistIcons.Rounded.SkipPrevious,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp).clickable(onClick = onPrevious),
                )
                Box(
                    modifier =
                        Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(onClick = onPlayPause),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) MetrolistIcons.Filled.Pause else MetrolistIcons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Icon(
                    imageVector = MetrolistIcons.Rounded.SkipNext,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp).clickable(onClick = onNext),
                )
                Icon(
                    imageVector =
                        if (state.repeatMode == RepeatMode.ONE) {
                            MetrolistIcons.Filled.RepeatOne
                        } else {
                            MetrolistIcons.Filled.Repeat
                        },
                    contentDescription = null,
                    tint = if (state.repeatMode == RepeatMode.OFF) Color.White else OndaAccent,
                    modifier = Modifier.size(24.dp).clickable(onClick = onRepeat),
                )
            }

            Spacer(Modifier.height(28.dp))
        }

        if (queueOpen) {
            Column(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .fillMaxHeight(0.62f)
                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                        .background(Color(0xFF121215))
                        .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Up next",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "Close",
                        color = OndaMuted,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { queueOpen = false },
                    )
                }
                Spacer(Modifier.height(12.dp))
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    if (state.queue.isEmpty()) {
                        Text("Nothing queued", color = OndaMuted, fontSize = 14.sp)
                    }
                    state.queue.take(30).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = row.title,
                                    color = if (row.isCurrent) OndaAccent else Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = row.artist,
                                    color = OndaMuted,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OndaSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) Color.White else Color.Transparent)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else Color.White,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

/** Formats a track position or length in milliseconds as m:ss. */
fun ondaTimeText(millis: Long): String {
    val total = (millis / 1000).coerceAtLeast(0)
    return "${total / 60}:${(total % 60).toString().padStart(2, '0')}"
}
