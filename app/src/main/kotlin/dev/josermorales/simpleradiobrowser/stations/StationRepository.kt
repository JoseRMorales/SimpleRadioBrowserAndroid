package dev.josermorales.simpleradiobrowser.stations

import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** What is known about the catalogue right now. */
sealed interface CatalogueState {
    /** Nothing to show yet. */
    data object Loading : CatalogueState

    /** There is no saved catalogue and the download failed. */
    data object Failed : CatalogueState

    /**
     * Stations ready to use, most listened first.
     *
     * @property fetchedAt when they were downloaded, in milliseconds since 1970.
     */
    data class Ready(val stations: List<Station>, val fetchedAt: Long) : CatalogueState
}

/**
 * The only source of stations: shows the saved ones at once and downloads new ones when they are old.
 *
 * @param download gets the stations from the internet, or throws [IOException].
 * @param downloadLogos gets the chosen logos by station id, or an empty map when it fails.
 * @param now current time, in milliseconds since 1970.
 */
class StationRepository(
    private val store: CatalogueStore,
    private val download: suspend () -> List<Station>,
    private val downloadLogos: suspend () -> Map<String, String> = { emptyMap() },
    private val now: () -> Long = System::currentTimeMillis
) {
    private val mutex = Mutex()
    private val mutableState = MutableStateFlow<CatalogueState>(CatalogueState.Loading)
    private var current: Catalogue? = null

    val state: StateFlow<CatalogueState> = mutableState.asStateFlow()

    /**
     * Loads the saved catalogue the first time and downloads it again if needed. Safe to call often.
     *
     * @param isForced whether to download even if the saved one is recent.
     * @return `false` when a download was needed and failed.
     */
    suspend fun refresh(isForced: Boolean = false): Boolean = mutex.withLock {
        val saved = current ?: store.read()?.takeIf { it.stations.isNotEmpty() }
        if (saved != null) publish(saved)
        val isNeeded = isForced || saved == null || saved.isStale(now())
        !isNeeded || downloadCatalogue(hasSaved = saved != null)
    }

    private suspend fun downloadCatalogue(hasSaved: Boolean): Boolean {
        if (!hasSaved) mutableState.value = CatalogueState.Loading
        return try {
            val stations = download()
            val logos = downloadLogos().ifEmpty { current?.logos.orEmpty() }
            val fresh = Catalogue(fetchedAt = now(), stations = stations.withLogos(logos), logos = logos)
            publish(fresh)
            store.write(fresh)
            true
        } catch (_: IOException) {
            if (current == null) mutableState.value = CatalogueState.Failed
            false
        }
    }

    private fun publish(catalogue: Catalogue) {
        current = catalogue
        mutableState.value = CatalogueState.Ready(catalogue.stations, catalogue.fetchedAt)
    }
}
