package com.metrolist.shared.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.tv.tvFocusHighlight

data class PlayerMenuAction(
    val icon: ImageVector,
    val title: String,
    val description: String? = null,
    val enabled: Boolean = true,
    val selected: Boolean? = null,
    val prominent: Boolean = false,
    val onLongClick: (() -> Unit)? = null,
    val isLoading: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * Optional presentation for the menu rows. Left null, the rows keep the app's Material look; the
 * player provides it so its menu wears the same material as the page it opens from.
 */
data class PlayerMenuStyle(
    val containerColor: Color? = null,
    val contentColor: Color? = null,
    val descriptionColor: Color? = null,
    val titleStyle: TextStyle? = null,
    val descriptionStyle: TextStyle? = null,
    val tileColor: Color? = null,
    val tileContentColor: Color? = null,
    val tileTitleStyle: TextStyle? = null,
    val iconSize: Dp? = null,
    val tileIconSize: Dp? = null,
    val rowGap: Dp? = null,
    val tileGap: Dp? = null,
    val cornerRadius: Dp? = null,
)

val LocalPlayerMenuStyle = staticCompositionLocalOf<PlayerMenuStyle?> { null }

@Composable
fun PlayerMenuActionGroup(
    actions: List<PlayerMenuAction>,
    modifier: Modifier = Modifier,
) {
    if (actions.isEmpty()) return

    val style = LocalPlayerMenuStyle.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(style?.rowGap ?: 2.dp),
    ) {
        actions.forEachIndexed { index, action ->
            val shape =
                style?.cornerRadius?.let { RoundedCornerShape(it) }
                    ?: when {
                        actions.size == 1 -> RoundedCornerShape(28.dp)
                        index == 0 -> RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
                        index == actions.lastIndex -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 28.dp, bottomEnd = 28.dp)
                        else -> RoundedCornerShape(6.dp)
                    }
            Card(
                onClick = action.onClick,
                enabled = action.enabled,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                        .alpha(if (action.enabled) 1f else 0.6f)
                        .tvFocusHighlight(shape)
                        .navigationPopupSource(shape),
                shape = shape,
                colors =
                    CardDefaults.cardColors(
                        containerColor = style?.containerColor ?: MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = style?.contentColor ?: Color.Unspecified,
                    ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerMenuActionIcon(action, Modifier.size(style?.iconSize ?: 24.dp), tint = style?.contentColor)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = action.title,
                            style = style?.titleStyle ?: MaterialTheme.typography.titleMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        action.description?.let { description ->
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = description,
                                style = style?.descriptionStyle ?: MaterialTheme.typography.bodyMedium,
                                color = style?.descriptionColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerMenuPrimaryActions(
    actions: List<PlayerMenuAction>,
    modifier: Modifier = Modifier,
) {
    if (actions.isEmpty()) return

    val appColorScheme = LocalPlayerAppColorScheme.current ?: MaterialTheme.colorScheme
    val style = LocalPlayerMenuStyle.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(style?.tileGap ?: 2.dp),
    ) {
        actions.forEachIndexed { index, action ->
            val shape =
                style?.cornerRadius?.let { RoundedCornerShape(it) }
                    ?: when {
                        actions.size == 1 -> RoundedCornerShape(28.dp)
                        index == 0 -> RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp, topEnd = 6.dp, bottomEnd = 6.dp)
                        index == actions.lastIndex -> RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 28.dp, bottomEnd = 28.dp)
                        else -> RoundedCornerShape(6.dp)
                    }
            Surface(
                shape = shape,
                color = style?.tileColor ?: appColorScheme.secondaryContainer,
                contentColor = style?.tileContentColor ?: appColorScheme.onSecondaryContainer,
                modifier =
                    Modifier
                        .weight(1f)
                        .height(86.dp)
                        .semantics { role = Role.Button }
                        .tvFocusHighlight(shape)
                        .navigationPopupSource(shape)
                        .clip(shape)
                        .then(
                            if (action.enabled) {
                                if (action.onLongClick != null) {
                                    Modifier.combinedClickable(
                                        onClick = action.onClick,
                                        onLongClick = {
                                            action.onLongClick.invoke()
                                        },
                                    )
                                } else {
                                    Modifier.clickable(onClick = action.onClick)
                                }
                            } else {
                                Modifier
                            },
                        ),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    PlayerMenuActionIcon(action, Modifier.size(style?.tileIconSize ?: 28.dp), tint = style?.tileContentColor)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = action.title,
                        style = style?.tileTitleStyle ?: MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerMenuActionIcon(
    action: PlayerMenuAction,
    modifier: Modifier = Modifier,
    tint: Color? = null,
) {
    if (action.isLoading) {
        ContainedLoadingIndicator(modifier)
    } else if (tint != null) {
        Icon(action.icon, contentDescription = null, modifier = modifier, tint = tint)
    } else {
        Icon(action.icon, contentDescription = null, modifier = modifier)
    }
}
