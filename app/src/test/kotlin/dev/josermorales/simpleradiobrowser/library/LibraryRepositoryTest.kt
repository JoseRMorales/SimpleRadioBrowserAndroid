package dev.josermorales.simpleradiobrowser.library

import dev.josermorales.simpleradiobrowser.stations.Station
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LibraryRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val station = Station("1", "Radio Uno", "https://a.es/1", "https://a.es/1.png")

    private fun repository(content: String? = null): LibraryRepository {
        val file = File(folder.root, "library.json")
        if (content != null) file.writeText(content)
        return LibraryRepository(libraryStore(file))
    }

    @Test
    fun `starts empty and writes the changes to the file`() = runTest {
        val repository = repository()
        assertEquals(Library(), repository.library.first())
        repository.toggleFavourite(station)
        repository.addRecent(station)
        val saved = File(folder.root, "library.json").copyTo(File(folder.root, "copy.json"))
        assertEquals(Library(listOf(station), listOf(station)), LibraryRepository(libraryStore(saved)).library.first())
    }

    @Test
    fun `reads a file with missing or unknown fields`() = runTest {
        val content = """{"favourites":[{"id":"1","name":"Radio Uno","streamUrl":"https://a.es/1","new":1}],"x":2}"""
        val library = repository(content).library.first()
        assertEquals(listOf(station.copy(logoUrl = null)), library.favourites)
        assertTrue(library.playOnStart)
    }

    @Test
    fun `replaces a damaged file and keeps working`() = runTest {
        val repository = repository("{ broken")
        assertEquals(Library(), repository.library.first())
        repository.toggleFavourite(station)
        assertEquals(listOf(station), repository.library.first().favourites)
    }
}
