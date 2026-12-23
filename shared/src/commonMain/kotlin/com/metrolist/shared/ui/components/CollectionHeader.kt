package com.metrolist.shared.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.go_back
import com.metrolist.shared.generated.resources.more_options
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.theme.uiEnhanced
import com.metrolist.shared.ui.tv.tvFocusHighlight
import org.jetbrains.compose.resources.stringResource

val CollectionHeaderHorizontalPadding = 16.dp

internal fun mediumCollectionArtworkSize(
    contentWidth: Dp,
    contentHeight: Dp,
): Dp =
    minOf(
        256.dp,
        (contentWidth - CollectionHeaderHorizontalPadding * 2 - 24.dp) * 0.4f,
        // Lazy headers have unbounded height; use the viewport to leave room for songs.
        contentHeight.coerceAtLeast(0.dp) * 0.4f,
    )

fun collectionCoverShape(): RoundedCornerShape = RoundedCornerShape(uiEnhanced(8.dp, 28.dp))

fun collectionInfoCardShape(): RoundedCornerShape = RoundedCornerShape(uiEnhanced(8.dp, 20.dp))

/** The colour a page falls back to when the artwork gives nothing usable. */
private fun mokaTint(seed: Color?): Color =
    if (seed == null) {
        Color(0xFF000000)
    } else {
        Color(
            (seed.red * 0.20f + 0.03f).coerceIn(0f, 1f),
            (seed.green * 0.20f + 0.03f).coerceIn(0f, 1f),
            (seed.blue * 0.20f + 0.03f).coerceIn(0f, 1f),
            1f,
        )
    }

/**
 * The page colour taken from the artwork itself: the average of a 16x16 sample, darkened, so white
 * type stays legible on it. Returns null when there is nothing to sample yet, and the caller then
 * keeps the plain page colour. Keyed on the painter's intrinsic size so it recomputes once the
 * image has actually loaded.
 */
@Composable
fun rememberArtworkTint(
    painter: Painter?,
    fallback: Color? = null,
): Color? {
    if (painter == null) return fallback
    return remember(painter, painter.intrinsicSize) {
        runCatching {
            val side = 16
            val bitmap = ImageBitmap(side, side)
            val canvas = Canvas(bitmap)
            val extent = Size(side.toFloat(), side.toFloat())
            CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, extent) {
                with(painter) { draw(extent) }
            }
            val pixels = bitmap.toPixelMap()
            var r = 0f
            var g = 0f
            var b = 0f
            var n = 0
            for (y in 0 until side) {
                for (x in 0 until side) {
                    val c = pixels[x, y]
                    if (c.alpha > 0.5f) {
                        r += c.red
                        g += c.green
                        b += c.blue
                        n++
                    }
                }
            }
            if (n == 0) {
                fallback
            } else {
                Color(
                    (r / n * 0.52f + 0.02f).coerceIn(0f, 1f),
                    (g / n * 0.52f + 0.02f).coerceIn(0f, 1f),
                    (b / n * 0.52f + 0.02f).coerceIn(0f, 1f),
                )
            }
        }.getOrNull() ?: fallback
    }
}

/**
 * MOKA: the artwork is the page. It runs edge to edge at the top of the collection with square
 * corners and dissolves into a tint of its own colour; the title, the artist and the controls sit
 * on the page underneath, not in a card.
 */
@Composable
internal fun CollectionHeader(
    isWide: Boolean,
    isMedium: Boolean,
    modifier: Modifier = Modifier,
    mediumArtworkSize: Dp = 176.dp,
    washColor: Color? = null,
    artwork: @Composable (Modifier, Dp) -> Unit,
    actions: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tint = mokaTint(washColor)
    val headerModifier =
        when {
            isWide -> Modifier.fillMaxWidth()
            isMedium -> Modifier.fillMaxWidth().padding(horizontal = CollectionHeaderHorizontalPadding, vertical = 16.dp)
            else -> Modifier.fillMaxWidth()
        }
    Column(modifier.then(headerModifier)) {
        if (isMedium && !isWide) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = CollectionHeaderHorizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                artwork(Modifier.size(mediumArtworkSize), uiEnhanced(8.dp, 16.dp))
                Column(Modifier.weight(1f)) { content() }
            }
        } else {
            // MOKA: the artwork is the page. The title, the artist line, the meta line and the
            // controls sit on the artwork itself, centred, and the artwork fades into the page
            // colour underneath them instead of stopping at a hard edge.
            Box(Modifier.fillMaxWidth().aspectRatio(1.04f)) {
                artwork(Modifier.fillMaxSize(), 0.dp)
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.00f to Color.Black.copy(alpha = 0.34f),
                                0.24f to Color.Transparent,
                                0.50f to tint.copy(alpha = 0.42f),
                                0.76f to tint.copy(alpha = 0.88f),
                                1.00f to tint,
                            ),
                        ),
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    content()
                    actions?.let {
                        Spacer(Modifier.height(18.dp))
                        it()
                    }
                }
            }
        }
        if (isWide || isMedium) {
            actions?.let {
                Spacer(Modifier.height(14.dp))
                it()
            }
        }
    }
}

@Composable
fun CollectionInfoCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = collectionInfoCardShape(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailBackButton(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .padding(start = 12.dp, top = 12.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(onClick = onBackClick)
                .tvFocusHighlight(CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            MetrolistIcons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(Res.string.go_back),
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CollectionHeaderNavigation(
    onBackClick: (() -> Unit)?,
    onMoreOptions: (() -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    selectionControls: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        if (selectionControls != null) {
            Column(Modifier.fillMaxSize()) {
                selectionControls()
                Box(Modifier.weight(1f).fillMaxWidth()) { content() }
            }
        } else {
            Box(Modifier.padding(top = if (onBackClick != null) 64.dp else 0.dp)) { content() }
            if (onBackClick != null) {
                if (title != null) {
                    Box(Modifier.fillMaxWidth().height(64.dp), contentAlignment = Alignment.CenterStart) { title() }
                }
                DetailBackButton(onBackClick)
                if (onMoreOptions != null) {
                    Box(
                        modifier =
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 12.dp, top = 12.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .clickable(onClick = onMoreOptions)
                                .tvFocusHighlight(CircleShape)
                                .navigationPopupSource(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            MetrolistIcons.Default.MoreVert,
                            contentDescription = stringResource(Res.string.more_options),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
