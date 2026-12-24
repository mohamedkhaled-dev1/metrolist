@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.metrolist.shared.model.PlaylistSongSort
import com.metrolist.shared.model.SortDirection
import com.metrolist.shared.model.allowsReordering
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.ExpressiveSelectionMenu
import com.metrolist.shared.ui.menu.trackPressPosition
import com.metrolist.shared.ui.tv.tvFocusHighlight

data class PlaylistOrderControlsText(
    val sortLabels: Map<PlaylistSongSort, String>,
    val sortOptions: String,
    val ascending: String,
    val descending: String,
    val reorder: String,
    val lock: String = reorder,
)

@Composable
fun PlaylistOrderControls(
    text: PlaylistOrderControlsText,
    sort: PlaylistSongSort,
    sortDirection: SortDirection,
    reorderMode: Boolean,
    canReorder: Boolean,
    onSortChange: (PlaylistSongSort) -> Unit,
    onSortDirectionChange: (SortDirection) -> Unit,
    onReorderModeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var sortMenuOffset by remember { mutableStateOf(IntOffset.Zero) }
    val leadingFocusRequester = remember { FocusRequester() }
    val trailingFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.trackPressPosition { sortMenuOffset = it.round() }) {
            // MOKA: a line of text, not a filled Material split button.
            Row(
                modifier =
                    Modifier
                        .focusRequester(leadingFocusRequester)
                        .tvFocusHighlight(RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = !reorderMode) {
                            // Touch-mode buttons reject focus; release the search field in that case.
                            if (!leadingFocusRequester.requestFocus()) focusManager.clearFocus()
                            sortMenuExpanded = true
                        }.menuAnchorSemantics(sortMenuExpanded)
                        .semantics { contentDescription = text.sortOptions }
                        .padding(horizontal = 4.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = text.sortLabels.getValue(sort),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (reorderMode) 0.38f else 0.72f),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
                if (sort != PlaylistSongSort.ORIGINAL) {
                    val rotation by animateFloatAsState(
                        targetValue = if (sortDirection == SortDirection.ASCENDING) 180f else 0f,
                        label = "Playlist sort direction icon rotation",
                    )
                    Icon(
                        imageVector = MetrolistIcons.Outlined.KeyboardArrowDown,
                        contentDescription = if (sortDirection == SortDirection.ASCENDING) text.descending else text.ascending,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (reorderMode) 0.38f else 0.72f),
                        modifier =
                            Modifier
                                .size(18.dp)
                                .graphicsLayer { rotationZ = rotation }
                                .clickable(enabled = !reorderMode) {
                                    onSortDirectionChange(
                                        if (sortDirection == SortDirection.ASCENDING) {
                                            SortDirection.DESCENDING
                                        } else {
                                            SortDirection.ASCENDING
                                        },
                                    )
                                },
                    )
                }
            }
            ExpressiveSelectionMenu(
                expanded = sortMenuExpanded,
                onDismissRequest = { sortMenuExpanded = false },
                anchorOffset = sortMenuOffset,
                options = text.sortLabels.keys.toList(),
                selectedOption = sort,
                optionLabel = { text.sortLabels.getValue(it) },
                onOptionSelected = { option -> onSortChange(option) },
            )
        }
        Spacer(Modifier.weight(1f))
        if (canReorder) {
            Text(
                text = if (reorderMode) text.lock else text.reorder,
                style = MaterialTheme.typography.labelLarge,
                color =
                    if (reorderMode) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    },
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = reorderMode || sort.allowsReordering()) {
                            onReorderModeChange(!reorderMode)
                        }.tvFocusHighlight(RoundedCornerShape(8.dp))
                        .semantics { selected = reorderMode }
                        .padding(horizontal = 4.dp, vertical = 10.dp),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
