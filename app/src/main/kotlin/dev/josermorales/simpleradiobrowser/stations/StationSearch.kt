package dev.josermorales.simpleradiobrowser.stations

import java.text.Normalizer

private val accents = Regex("\\p{Mn}+")
private val separators = Regex("[^\\p{L}\\p{N}]+")

/**
 * Finds stations by name while the driver types, without using the network.
 *
 * @param stations most listened first; results keep that order when they match equally well.
 */
class StationSearch(private val stations: List<Station>) {
    private val names = stations.map { it.name.simplified() }

    /**
     * @param query words in any order, with or without accents and capitals.
     * @return every station when the query is empty; otherwise, names that start with it go first.
     */
    fun find(query: String): List<Station> {
        val wanted = query.simplified()
        if (wanted.isEmpty()) return stations
        val words = wanted.split(' ')
        return stations.indices
            .filter { index -> words.all { it in names[index] } }
            .sortedByDescending { index -> names[index].startsWith(wanted) }
            .map(stations::get)
    }
}

/** The text without accents, capitals or symbols, to compare names written in different ways. */
internal fun String.simplified(): String = Normalizer
    .normalize(this, Normalizer.Form.NFD)
    .replace(accents, "")
    .lowercase()
    .replace(separators, " ")
    .trim()
