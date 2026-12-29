package dev.josermorales.simpleradiobrowser.ui.stations

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import dev.josermorales.simpleradiobrowser.R
import dev.josermorales.simpleradiobrowser.stations.Station
import dev.josermorales.simpleradiobrowser.ui.theme.Dimens
import dev.josermorales.simpleradiobrowser.ui.theme.LocalScreenSizes

private const val HEADER_KEY = "header"

/**
 * Covers that start a station with a single press.
 *
 * @param selectedId station marked with a border, if any.
 * @param isPlaying whether the marked station is sounding right now.
 * @param gridState position of the list, to keep it or move it from outside.
 * @param header what goes above the covers and scrolls away with them, if anything.
 */
@Composable
fun StationGrid(
    stations: List<Station>,
    selectedId: String?,
    isPlaying: Boolean,
    onSelect: (Station) -> Unit,
    modifier: Modifier = Modifier,
    gridState: LazyGridState = rememberLazyGridState(),
    header: (@Composable () -> Unit)? = null
) {
    CoverGrid(gridState = gridState, modifier = modifier) {
        if (header != null) item(key = HEADER_KEY, span = { GridItemSpan(maxLineSpan) }) { header() }
        items(stations, key = Station::id) { station ->
            val isSelected = station.id == selectedId
            StationCard(
                station = station,
                isSelected = isSelected,
                modifier = Modifier.clickable(role = Role.Button) { onSelect(station) }
            ) {
                if (isSelected && isPlaying) PlayingBadge(modifier = Modifier.align(Alignment.BottomEnd))
            }
        }
    }
}

/** The columns shared by every list of covers. */
@Composable
internal fun CoverGrid(gridState: LazyGridState, modifier: Modifier = Modifier, content: LazyGridScope.() -> Unit) {
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(LocalScreenSizes.current.cardMinWidth),
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.gap),
        verticalArrangement = Arrangement.spacedBy(Dimens.gap),
        content = content
    )
}

/**
 * Cover and name of a station.
 *
 * @param modifier what the card does when pressed, if anything.
 * @param onCover what is drawn over the cover.
 */
@Composable
internal fun StationCard(
    station: Station,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onCover: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(Dimens.cardCorner)
    val border =
        if (isSelected) {
            Modifier.border(Dimens.selectedBorder, MaterialTheme.colorScheme.tertiaryContainer, shape)
        } else {
            Modifier
        }
    Column(
        modifier =
            Modifier
                .clip(shape)
                .then(modifier)
                .semantics { selected = isSelected },
        verticalArrangement = Arrangement.spacedBy(Dimens.smallGap)
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
            StationLogo(url = station.logoUrl, shape = shape, modifier = Modifier.matchParentSize().then(border))
            onCover()
        }
        Text(
            text = station.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = Dimens.smallGap)
        )
    }
}

/** Marks the station that is sounding with something more than a colour. */
@Composable
internal fun PlayingBadge(modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(R.drawable.ic_playing),
        contentDescription = stringResource(R.string.station_playing),
        tint = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier =
            modifier
                .padding(Dimens.gap)
                .size(Dimens.playingBadge)
                .background(MaterialTheme.colorScheme.tertiaryContainer, CircleShape)
                .padding(Dimens.smallGap)
    )
}
