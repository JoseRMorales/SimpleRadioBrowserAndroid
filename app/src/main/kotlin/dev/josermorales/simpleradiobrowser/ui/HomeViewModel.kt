package dev.josermorales.simpleradiobrowser.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.josermorales.simpleradiobrowser.library.Library
import dev.josermorales.simpleradiobrowser.library.LibraryRepository
import dev.josermorales.simpleradiobrowser.playback.ButtonLog
import dev.josermorales.simpleradiobrowser.playback.ReceivedButton
import dev.josermorales.simpleradiobrowser.stations.CatalogueState
import dev.josermorales.simpleradiobrowser.stations.Genre
import dev.josermorales.simpleradiobrowser.stations.Station
import dev.josermorales.simpleradiobrowser.stations.StationRepository
import dev.josermorales.simpleradiobrowser.stations.StationSearch
import dev.josermorales.simpleradiobrowser.stations.stationsByGenre
import dev.josermorales.simpleradiobrowser.updates.AppUpdater
import dev.josermorales.simpleradiobrowser.updates.UpdateState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val KEEP_ALIVE_MILLIS = 5_000L

/** What the list of stations shows. */
sealed interface StationListState {
    /** The first download is under way. */
    data object Loading : StationListState

    /** There is nothing to show and the driver can try again. */
    data object Failed : StationListState

    /**
     * @property popular every station, most listened first.
     * @property byGenre the popular ones of each genre; genres without stations are missing.
     * @property fetchedAt when they were downloaded, in milliseconds since 1970.
     * @property query what was searched to get [found].
     * @property found stations that match the search; none until something is written.
     */
    data class Ready(
        val popular: List<Station>,
        val byGenre: Map<Genre, List<Station>>,
        val fetchedAt: Long,
        val query: String,
        val found: List<Station>
    ) : StationListState
}

/** How the update asked from the settings is going. */
enum class CatalogueUpdate { IDLE, RUNNING, FAILED }

/** Holds what the lists show, and survives when Android rebuilds the screen. */
class HomeViewModel(
    private val repository: StationRepository,
    private val libraryRepository: LibraryRepository,
    private val appUpdater: AppUpdater,
    buttonLog: ButtonLog
) : ViewModel() {
    var query by mutableStateOf("")
        private set

    var catalogueUpdate by mutableStateOf(CatalogueUpdate.IDLE)
        private set

    private val catalogue =
        repository.state.map { state ->
            val stations = (state as? CatalogueState.Ready)?.stations.orEmpty()
            Triple(state, StationSearch(stations), stationsByGenre(stations))
        }

    val stationList: StateFlow<StationListState> =
        combine(catalogue, snapshotFlow { query }) { (state, search, byGenre), text ->
            when (state) {
                CatalogueState.Loading -> StationListState.Loading

                CatalogueState.Failed -> StationListState.Failed

                is CatalogueState.Ready ->
                    StationListState.Ready(
                        popular = state.stations,
                        byGenre = byGenre,
                        fetchedAt = state.fetchedAt,
                        query = text,
                        found = if (text.isBlank()) emptyList() else search.find(text)
                    )
            }
        }.flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(KEEP_ALIVE_MILLIS), StationListState.Loading)

    /** Favourites and recent stations, or `null` while they are read for the first time. */
    val library: StateFlow<Library?> =
        libraryRepository.library.stateIn(viewModelScope, SharingStarted.WhileSubscribed(KEEP_ALIVE_MILLIS), null)

    /** What is known about new versions of the app. */
    val appUpdate: StateFlow<UpdateState> = appUpdater.state

    /** The last physical buttons that reached the app, newest first. */
    val buttons: StateFlow<List<ReceivedButton>> = buttonLog.buttons

    init {
        viewModelScope.launch {
            repository.state.filterIsInstance<CatalogueState.Ready>().collect {
                libraryRepository.renewLogos(it.stations)
            }
        }
    }

    /** Changes the text of the search. */
    fun search(text: String) {
        query = text
    }

    /** Saves the station as a favourite, or removes it if it was one. */
    fun toggleFavourite(station: Station) {
        viewModelScope.launch { libraryRepository.toggleFavourite(station) }
    }

    /** Moves a favourite one place: -1 towards the start, 1 towards the end. */
    fun moveFavourite(station: Station, step: Int) {
        viewModelScope.launch { libraryRepository.moveFavourite(station.id, step) }
    }

    /** Chooses whether the last station sounds by itself when the app starts. */
    fun setPlayOnStart(isOn: Boolean) {
        viewModelScope.launch { libraryRepository.setPlayOnStart(isOn) }
    }

    /** Downloads the stations again, even if the saved ones are recent. */
    fun updateCatalogue() {
        if (catalogueUpdate == CatalogueUpdate.RUNNING) return
        catalogueUpdate = CatalogueUpdate.RUNNING
        viewModelScope.launch {
            val isDone = repository.refresh(isForced = true)
            catalogueUpdate = if (isDone) CatalogueUpdate.IDLE else CatalogueUpdate.FAILED
        }
    }

    /** Asks for newer stations; nothing is downloaded if the saved ones are recent. */
    fun refresh() {
        viewModelScope.launch { repository.refresh() }
    }

    /** Looks for a new version of the app, unless it was done recently. */
    fun checkAppUpdateIfNeeded() {
        viewModelScope.launch { appUpdater.checkIfNeeded() }
    }

    /** Looks for a new version of the app now. */
    fun checkAppUpdate() {
        viewModelScope.launch { appUpdater.check() }
    }

    /** Downloads and installs the new version of the app. */
    fun installAppUpdate() {
        viewModelScope.launch { appUpdater.install() }
    }

    /** Leaves the new version of the app in the downloads, because this app is not allowed to install it. */
    fun saveAppUpdate() {
        viewModelScope.launch { appUpdater.saveToInstallByHand() }
    }
}
