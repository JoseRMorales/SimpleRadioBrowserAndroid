package dev.josermorales.simpleradiobrowser.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.josermorales.simpleradiobrowser.R
import dev.josermorales.simpleradiobrowser.library.Library
import dev.josermorales.simpleradiobrowser.stations.Genre
import dev.josermorales.simpleradiobrowser.stations.Station
import dev.josermorales.simpleradiobrowser.ui.settings.AppUpdateRow
import dev.josermorales.simpleradiobrowser.ui.settings.SettingsPanel
import dev.josermorales.simpleradiobrowser.ui.stations.FavouriteGrid
import dev.josermorales.simpleradiobrowser.ui.stations.GenreButtons
import dev.josermorales.simpleradiobrowser.ui.stations.ListMessage
import dev.josermorales.simpleradiobrowser.ui.stations.StationGrid
import dev.josermorales.simpleradiobrowser.ui.stations.StationSearchPanel
import dev.josermorales.simpleradiobrowser.ui.theme.Dimens
import dev.josermorales.simpleradiobrowser.ui.theme.LocalScreenSizes
import dev.josermorales.simpleradiobrowser.ui.theme.libraryBackground
import dev.josermorales.simpleradiobrowser.updates.UpdateState

private enum class Tab(@StringRes val label: Int, @DrawableRes val icon: Int? = null) {
    FAVOURITES(R.string.tab_favourites),
    RECENT(R.string.tab_recent),
    POPULAR(R.string.tab_popular),
    SEARCH(R.string.tab_search, R.drawable.ic_search),
    SETTINGS(R.string.tab_settings, R.drawable.ic_settings)
}

/**
 * The right side of the screen: tabs and the stations of the chosen one.
 *
 * @param library favourites and recent stations, or `null` while they are read.
 * @param selectedId station chosen in the player, if any.
 * @param isPlaying whether it is sounding right now.
 * @param onPlay receives the pressed station and the list it belongs to.
 */
@Composable
fun LibraryPanel(
    viewModel: HomeViewModel,
    library: Library?,
    selectedId: String?,
    isPlaying: Boolean,
    onPlay: (List<Station>, Station) -> Unit,
    modifier: Modifier = Modifier
) {
    val catalogue by viewModel.stationList.collectAsStateWithLifecycle()
    val appUpdate by viewModel.appUpdate.collectAsStateWithLifecycle()
    val buttons by viewModel.buttons.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Tab.FAVOURITES) }
    var genre by rememberSaveable { mutableStateOf<Genre?>(null) }
    val popularGridState = rememberLazyGridState()
    val popular: @Composable () -> Unit = {
        CatalogueContent(catalogue, onRetry = viewModel::refresh) { ready ->
            val stations = ready.byGenre[genre] ?: ready.popular
            StationGrid(
                stations = stations,
                selectedId = selectedId,
                isPlaying = isPlaying,
                onSelect = { onPlay(stations, it) },
                gridState = popularGridState
            ) {
                GenreButtons(
                    genres = ready.byGenre.keys,
                    selected = genre?.takeIf(ready.byGenre::containsKey),
                    onSelect = {
                        genre = it
                        popularGridState.requestScrollToItem(0)
                    }
                )
            }
        }
    }
    Column(
        modifier =
            modifier
                .background(libraryBackground, RoundedCornerShape(Dimens.panelCorner))
                .imePadding()
                .padding(LocalScreenSizes.current.panelPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.gap)
    ) {
        TabRow(
            selected = tab,
            hasAppUpdate = appUpdate is UpdateState.Available || appUpdate is UpdateState.Saved,
            onSelect = { tab = it }
        )
        when (tab) {
            Tab.FAVOURITES ->
                if (library != null && library.favourites.isEmpty()) {
                    Text(text = stringResource(R.string.favourites_empty), style = MaterialTheme.typography.bodyLarge)
                    popular()
                } else {
                    val stations = library?.favourites.orEmpty()
                    FavouriteGrid(
                        stations = stations,
                        selectedId = selectedId,
                        isPlaying = isPlaying,
                        onSelect = { onPlay(stations, it) },
                        onMove = viewModel::moveFavourite
                    )
                }

            Tab.RECENT ->
                if (library != null && library.recents.isEmpty()) {
                    ListMessage(stringResource(R.string.recent_empty))
                } else {
                    val stations = library?.recents.orEmpty()
                    val gridState = rememberLazyGridState()
                    LaunchedEffect(stations.firstOrNull()?.id) { gridState.scrollToItem(0) }
                    StationGrid(
                        stations = stations,
                        selectedId = selectedId,
                        isPlaying = isPlaying,
                        onSelect = { onPlay(stations, it) },
                        gridState = gridState
                    )
                }

            Tab.POPULAR -> popular()

            Tab.SEARCH ->
                CatalogueContent(catalogue, onRetry = viewModel::refresh) { ready ->
                    StationSearchPanel(
                        query = viewModel.query,
                        list = ready,
                        selectedId = selectedId,
                        isPlaying = isPlaying,
                        onQueryChange = viewModel::search,
                        onSelect = { onPlay(ready.found, it) }
                    )
                }

            Tab.SETTINGS ->
                SettingsPanel(
                    playOnStart = library?.playOnStart != false,
                    catalogue = catalogue,
                    update = viewModel.catalogueUpdate,
                    buttons = buttons,
                    onPlayOnStartChange = viewModel::setPlayOnStart,
                    onUpdate = viewModel::updateCatalogue
                ) {
                    AppUpdateRow(
                        state = appUpdate,
                        onCheck = viewModel::checkAppUpdate,
                        onInstall = viewModel::installAppUpdate,
                        onNotAllowed = viewModel::saveAppUpdate
                    )
                }
        }
    }
}

@Composable
private fun CatalogueContent(
    state: StationListState,
    onRetry: () -> Unit,
    content: @Composable (StationListState.Ready) -> Unit
) {
    when (state) {
        StationListState.Loading -> ListMessage(stringResource(R.string.catalogue_loading))
        StationListState.Failed -> DownloadFailed(onRetry = onRetry)
        is StationListState.Ready -> content(state)
    }
}

@Composable
private fun TabRow(selected: Tab, hasAppUpdate: Boolean, onSelect: (Tab) -> Unit) {
    val isCompact = LocalScreenSizes.current.isCompact
    Row(horizontalArrangement = Arrangement.spacedBy(if (isCompact) Dimens.smallGap else Dimens.gap)) {
        Tab.entries.forEach { tab ->
            TabButton(
                tab = tab,
                isSelected = tab == selected,
                isCompact = isCompact,
                hasNews = tab == Tab.SETTINGS && hasAppUpdate,
                onClick = { onSelect(tab) },
                modifier = if (isCompact && tab.icon == null) Modifier.weight(1f) else Modifier
            )
        }
    }
}

@Composable
private fun TabButton(
    tab: Tab,
    isSelected: Boolean,
    isCompact: Boolean,
    hasNews: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showsText = !isCompact || tab.icon == null
    Button(
        onClick = onClick,
        colors = if (isSelected) ButtonDefaults.buttonColors() else ButtonDefaults.filledTonalButtonColors(),
        contentPadding = PaddingValues(horizontal = if (isCompact) Dimens.tinyGap else Dimens.panelCorner),
        modifier =
            modifier.height(Dimens.touchTarget).widthIn(min = Dimens.touchTarget).semantics {
                role = Role.Tab
                this.selected = isSelected
            }
    ) {
        if (tab.icon != null) {
            BadgedBox(badge = { if (hasNews) NewsDot() }) {
                Icon(
                    painter = painterResource(tab.icon),
                    contentDescription = if (showsText) null else stringResource(tab.label),
                    modifier = Modifier.size(Dimens.smallIcon)
                )
            }
        }
        if (showsText) {
            if (tab.icon != null) Spacer(modifier = Modifier.width(Dimens.smallGap))
            Text(
                text = stringResource(tab.label),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NewsDot() {
    val description = stringResource(R.string.update_badge)
    Badge(modifier = Modifier.size(Dimens.newsDot).semantics { contentDescription = description })
}

@Composable
private fun DownloadFailed(onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.gap)) {
        ListMessage(stringResource(R.string.catalogue_failed))
        FilledTonalButton(onClick = onRetry, modifier = Modifier.heightIn(min = Dimens.touchTarget)) {
            Text(text = stringResource(R.string.catalogue_retry), style = MaterialTheme.typography.titleMedium)
        }
    }
}
