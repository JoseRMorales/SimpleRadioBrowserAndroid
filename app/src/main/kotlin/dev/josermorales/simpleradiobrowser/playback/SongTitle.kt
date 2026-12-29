package dev.josermorales.simpleradiobrowser.playback

/**
 * Cleans the title a station sends with its audio.
 *
 * @param raw text as it arrives; stations send blanks, dashes or their own name.
 * @return the title, or `null` when it adds nothing to the station's name.
 */
fun songTitle(raw: String?, stationName: String): String? = raw
    ?.trim()
    ?.takeIf { title -> title.any(Char::isLetterOrDigit) }
    ?.takeUnless { title -> title.equals(stationName, ignoreCase = true) }
