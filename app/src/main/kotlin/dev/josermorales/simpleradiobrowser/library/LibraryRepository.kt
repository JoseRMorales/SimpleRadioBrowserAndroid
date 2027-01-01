package dev.josermorales.simpleradiobrowser.library

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import dev.josermorales.simpleradiobrowser.stations.Station
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

/**
 * The only place where favourites, recent stations and settings are read and changed.
 *
 * A change that cannot be written is dropped, and [library] keeps showing what is really saved.
 */
class LibraryRepository(private val store: DataStore<Library>) {
    val library: Flow<Library> =
        store.data.catch { error -> if (error is IOException) emit(Library()) else throw error }

    /** Saves the station as a favourite, or removes it if it was one. */
    suspend fun toggleFavourite(station: Station) = update { it.toggleFavourite(station) }

    /** Moves a favourite one place: -1 towards the start, 1 towards the end. */
    suspend fun moveFavourite(id: String, step: Int) = update { it.moveFavourite(id, step) }

    /** Notes that the station has just sounded. */
    suspend fun addRecent(station: Station) = update { it.addRecent(station) }

    /** Gives the saved stations the logos that they have now in the catalogue. */
    suspend fun renewLogos(catalogue: List<Station>) {
        val logos = catalogue.mapNotNull { station -> station.logoUrl?.let { station.id to it } }.toMap()
        update { it.withLogos(logos) }
    }

    /** Chooses whether the last station sounds by itself when the app starts. */
    suspend fun setPlayOnStart(isOn: Boolean) = update { it.copy(playOnStart = isOn) }

    private suspend fun update(change: (Library) -> Library) {
        try {
            store.updateData { change(it) }
        } catch (_: IOException) {
            return
        }
    }
}

/**
 * Opens the saved library. Only one can be open for the same file.
 *
 * @param file where it is saved; a damaged one is replaced by an empty library.
 */
fun libraryStore(file: File): DataStore<Library> = DataStoreFactory.create(
    serializer = LibrarySerializer,
    corruptionHandler = ReplaceFileCorruptionHandler { Library() },
    produceFile = { file }
)

private object LibrarySerializer : Serializer<Library> {
    override val defaultValue = Library()

    override suspend fun readFrom(input: InputStream): Library = try {
        json.decodeFromString(input.readBytes().decodeToString())
    } catch (error: SerializationException) {
        throw CorruptionException("Could not read the library", error)
    }

    override suspend fun writeTo(t: Library, output: OutputStream) {
        output.write(json.encodeToString(t).encodeToByteArray())
    }
}
