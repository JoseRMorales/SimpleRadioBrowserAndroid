package dev.josermorales.simpleradiobrowser.ui.stations

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import dev.josermorales.simpleradiobrowser.R
import dev.josermorales.simpleradiobrowser.stations.Station
import dev.josermorales.simpleradiobrowser.ui.theme.Dimens

private const val SORT_KEY = "sort"

/**
 * The presets, with a last card to change their order. While sorting, pressing a cover does not change the station.
 *
 * @param selectedId station marked with a border, if any.
 * @param isPlaying whether the marked station is sounding right now.
 * @param onMove receives the station and where it goes: -1 towards the start, 1 towards the end.
 */
@Composable
fun FavouriteGrid(
    stations: List<Station>,
    selectedId: String?,
    isPlaying: Boolean,
    onSelect: (Station) -> Unit,
    onMove: (Station, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val canSort = stations.size > 1
    var wantsToSort by rememberSaveable { mutableStateOf(false) }
    val isSorting = wantsToSort && canSort
    val gridState = rememberLazyGridState()
    DisposableEffect(stations) {
        gridState.requestScrollToItem(gridState.firstVisibleItemIndex, gridState.firstVisibleItemScrollOffset)
        onDispose {}
    }
    CoverGrid(gridState = gridState, modifier = modifier) {
        itemsIndexed(stations, key = { _, station -> station.id }) { index, station ->
            val isSelected = station.id == selectedId
            StationCard(
                station = station,
                isSelected = isSelected,
                modifier = if (isSorting) Modifier else Modifier.clickable(role = Role.Button) { onSelect(station) }
            ) {
                if (isSorting) {
                    MoveButtons(
                        canMoveBack = index > 0,
                        canMoveForward = index < stations.lastIndex,
                        onMove = { onMove(station, it) },
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (isSelected && isPlaying) {
                    PlayingBadge(modifier = Modifier.align(Alignment.BottomEnd))
                }
            }
        }
        if (canSort) {
            item(key = SORT_KEY) { SortCard(isSorting = isSorting, onClick = { wantsToSort = !isSorting }) }
        }
    }
}

@Composable
private fun MoveButtons(
    canMoveBack: Boolean,
    canMoveForward: Boolean,
    onMove: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(Dimens.gap)) {
        MoveButton(R.drawable.ic_move_back, R.string.favourite_move_back, canMoveBack) { onMove(-1) }
        MoveButton(R.drawable.ic_move_forward, R.string.favourite_move_forward, canMoveForward) { onMove(1) }
    }
}

@Composable
private fun MoveButton(@DrawableRes icon: Int, @StringRes description: Int, isEnabled: Boolean, onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        enabled = isEnabled,
        colors =
            IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                disabledContainerColor = MaterialTheme.colorScheme.surface,
                disabledContentColor = MaterialTheme.colorScheme.outline
            ),
        modifier = Modifier.size(Dimens.touchTarget)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = stringResource(description),
            modifier = Modifier.size(Dimens.icon)
        )
    }
}

@Composable
private fun SortCard(isSorting: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Dimens.cardCorner)
    val colors = MaterialTheme.colorScheme
    val content = if (isSorting) colors.onPrimary else colors.onSurface
    Column(
        modifier =
            Modifier
                .aspectRatio(1f)
                .clip(shape)
                .background(if (isSorting) colors.primary else colors.surface)
                .clickable(role = Role.Button, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(Dimens.smallGap, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(if (isSorting) R.drawable.ic_done else R.drawable.ic_sort),
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(Dimens.icon)
        )
        Text(
            text = stringResource(if (isSorting) R.string.favourites_sort_done else R.string.favourites_sort),
            style = MaterialTheme.typography.titleMedium,
            color = content
        )
    }
}
