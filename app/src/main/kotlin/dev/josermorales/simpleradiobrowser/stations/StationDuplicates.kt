package dev.josermorales.simpleradiobrowser.stations

private val scheme = Regex("^https?://(www\\.)?")

/**
 * A station with the details that tell whether two of them are the same.
 *
 * @property homepage address of its website, or empty.
 * @property region where it broadcasts from, or empty.
 */
data class StationEntry(val station: Station, val homepage: String = "", val region: String = "")

/**
 * Joins the entries that are the same station and keeps their other addresses as backups.
 *
 * They must have the same name and share the website or the stream. Two entries from different regions are only joined
 * when the stream is the same one, because local programmes differ.
 *
 * @param entries most listened first; the first one of each group gives its name and place on the list.
 */
fun mergeDuplicates(entries: List<StationEntry>): List<Station> {
    val groups = mutableListOf<MutableList<StationEntry>>()
    val groupsByName = mutableMapOf<String, MutableList<MutableList<StationEntry>>>()
    for (entry in entries) {
        val sameName = groupsByName.getOrPut(entry.station.name.replace("+", " plus ").simplified()) { mutableListOf() }
        val group = sameName.find { it.accepts(entry) }
        if (group != null) {
            group += entry
        } else {
            val created = mutableListOf(entry)
            sameName += created
            groups += created
        }
    }
    return groups.map { it.joined() }
}

private fun List<StationEntry>.accepts(entry: StationEntry): Boolean {
    if (any { it.station.streamUrl.address() == entry.station.streamUrl.address() }) return true
    val region = entry.region.simplified()
    val isElsewhere = region.isNotEmpty() && any { it.region.isNotBlank() && it.region.simplified() != region }
    val website = entry.homepage.website()
    return !isElsewhere && website.isNotEmpty() && any { it.homepage.website() == website }
}

private fun List<StationEntry>.joined(): Station {
    val main = first().station
    val addresses = map { it.station.streamUrl }.distinctBy { it.address() }
    return main.copy(
        logoUrl = firstNotNullOfOrNull { it.station.logoUrl },
        backupUrls = addresses.drop(1),
        tags = flatMap { it.station.tags }.distinct()
    )
}

private fun String.address(): String = trim().lowercase().replace(scheme, "").trimEnd('/', ';')

private fun String.website(): String = address().substringBefore('/')
