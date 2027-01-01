package dev.josermorales.simpleradiobrowser.stations

import java.io.File
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

private const val HOUR = 60 * 60 * 1000L

class StationRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()
    private lateinit var file: File
    private lateinit var store: CatalogueStore
    private var downloads = 0
    private val old = listOf(Station("1", "Old", "https://a.es/1"))
    private val fresh = listOf(Station("2", "Fresh", "https://a.es/2"))

    @Before
    fun setUp() {
        file = File(folder.root, "catalogue.json")
        store = CatalogueStore(file)
    }

    @Test
    fun `downloads and saves the stations the first time`() = runTest {
        val repository = repository()
        repository.refresh()
        assertEquals(CatalogueState.Ready(fresh, 100 * HOUR), repository.state.value)
        assertEquals(Catalogue(100 * HOUR, fresh), store.read())
    }

    @Test
    fun `does not download again within a day`() = runTest {
        store.write(Catalogue(100 * HOUR - 23 * HOUR, old))
        val repository = repository()
        repository.refresh()
        repository.refresh()
        assertEquals(CatalogueState.Ready(old, 77 * HOUR), repository.state.value)
        assertEquals(0, downloads)
    }

    @Test
    fun `replaces the stations after a day, or if their date is in the future`() = runTest {
        for (fetchedAt in listOf(100 * HOUR - 24 * HOUR, 101 * HOUR)) {
            store.write(Catalogue(fetchedAt, old))
            val repository = repository()
            repository.refresh()
            assertEquals(CatalogueState.Ready(fresh, 100 * HOUR), repository.state.value)
        }
    }

    @Test
    fun `keeps the old stations when the download fails`() = runTest {
        store.write(Catalogue(0, old))
        val repository = repository(download = { throw IOException() })
        repository.refresh()
        assertEquals(CatalogueState.Ready(old, 0), repository.state.value)
        assertEquals(Catalogue(0, old), store.read())
    }

    @Test
    fun `keeps the last chosen logos when they cannot be downloaded`() = runTest {
        val logos = mapOf("2" to "https://a.es/2.png")
        store.write(Catalogue(0, old, logos))
        StationRepository(store, download = { fresh }, now = { 100 * HOUR }).refresh()
        assertEquals(Catalogue(100 * HOUR, fresh.withLogos(logos), logos), store.read())
    }

    @Test
    fun `can try again after failing with nothing saved`() = runTest {
        var isOnline = false
        val repository = repository(download = { if (isOnline) fresh else throw IOException() })
        repository.refresh()
        assertEquals(CatalogueState.Failed, repository.state.value)
        isOnline = true
        repository.refresh()
        assertEquals(CatalogueState.Ready(fresh, 100 * HOUR), repository.state.value)
    }

    @Test
    fun `downloads recent stations again when asked`() = runTest {
        store.write(Catalogue(99 * HOUR, old))
        val repository = repository()
        assertTrue(repository.refresh())
        assertEquals(0, downloads)
        assertTrue(repository.refresh(isForced = true))
        assertEquals(CatalogueState.Ready(fresh, 100 * HOUR), repository.state.value)
    }

    @Test
    fun `says that the update failed and keeps the stations`() = runTest {
        store.write(Catalogue(99 * HOUR, old))
        val repository = repository(download = { throw IOException() })
        assertFalse(repository.refresh(isForced = true))
        assertEquals(CatalogueState.Ready(old, 99 * HOUR), repository.state.value)
    }

    @Test
    fun `ignores a damaged file`() = runTest {
        file.writeText("{\"fetchedAt\": 1, \"stat")
        val repository = repository()
        repository.refresh()
        assertEquals(CatalogueState.Ready(fresh, 100 * HOUR), repository.state.value)
    }

    private fun repository(
        download: suspend () -> List<Station> = {
            downloads++
            fresh
        }
    ) = StationRepository(store, download, now = { 100 * HOUR })
}
