package dev.josermorales.simpleradiobrowser.stations

import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Keeps the catalogue in a file, so the app can start and search without a connection.
 *
 * @param file where it is saved.
 */
class CatalogueStore(private val file: File) {
    /** @return the saved catalogue, or `null` when there is none or it cannot be read. */
    suspend fun read(): Catalogue? = withContext(Dispatchers.IO) {
        runCatching { Json.decodeFromString<Catalogue>(file.readText()) }.getOrNull()
    }

    /**
     * Replaces the saved catalogue in one go: if the car switches off halfway, the previous one stays.
     *
     * @throws IOException when it cannot be written.
     */
    suspend fun write(catalogue: Catalogue) {
        withContext(Dispatchers.IO) {
            val draft = File(file.path + ".tmp")
            draft.writeText(Json.encodeToString(catalogue))
            if (!draft.renameTo(file)) throw IOException("Could not replace ${file.name}")
        }
    }
}
