package dev.josermorales.simpleradiobrowser.stations

/** The app's own short list of genres. */
enum class Genre { NEWS, POP, ROCK, DANCE, DECADES, LATIN, SPORTS, CLASSICAL }

private val genresByTerm: Map<String, Set<Genre>> =
    listOf(
        Genre.NEWS to
            "news,noticias,noticies,talk,news talk,local news,actualidad,informacion,information," +
            "noticias locales,radio hablada,spoken word,politics,talk speech,news and current affairs," +
            "spain news,talk show",
        Genre.POP to
            "pop,hits,top 40,exitos,pop rock,pop en espanol,pop espanol,pop latino,latin pop,chr," +
            "popular,top hits,indie pop,adult contemporary,pop en espanol e ingles,pop dance",
        Genre.ROCK to
            "rock,classic rock,pop rock,hard rock,soft rock,heavy metal,metal,indie rock," +
            "alternative rock,alternative,punk",
        Genre.DANCE to
            "dance,electronic,electronica,electro,house,deep house,tech house,afro house," +
            "progressive house,edm,techno,melodic techno,hard techno,trance,eurodance,dance music," +
            "electronic dance music,electronic music,makina,pop dance",
        Genre.DECADES to
            "80s,90s,1980s,1990s,80s 90s,90s y mas,remember,italo disco,italo dance",
        Genre.LATIN to
            "latin,latino,latina,latin music,musica latina,reggaeton,salsa,bachata,cumbia,merengue," +
            "dembow,vallenato,pop latino,latin pop,urbano,musica urbana,latin urban,latino urbano",
        Genre.SPORTS to
            "sports,sport,deportes,live sports,sports news,debates y deportes",
        Genre.CLASSICAL to
            "classical,classical music,clasica,musica clasica,jazz,smooth jazz,blues"
    ).flatMap { (genre, terms) -> terms.split(',').map { it to genre } }
        .groupBy({ it.first }, { it.second })
        .mapValues { it.value.toSet() }

private val genresByName: Map<String, Set<Genre>> =
    mapOf(
        "cope" to setOf(Genre.NEWS),
        "cadena cope" to setOf(Genre.NEWS),
        "cadena ser" to setOf(Genre.NEWS),
        "ser" to setOf(Genre.NEWS),
        "onda cero" to setOf(Genre.NEWS),
        "esradio" to setOf(Genre.NEWS),
        "es radio" to setOf(Genre.NEWS),
        "rne" to setOf(Genre.NEWS),
        "radio nacional" to setOf(Genre.NEWS),
        "radio exterior" to setOf(Genre.NEWS),
        "radio 5" to setOf(Genre.NEWS),
        "rac1" to setOf(Genre.NEWS),
        "catradio" to setOf(Genre.NEWS),
        "catalunya radio" to setOf(Genre.NEWS),
        "catalunya informacio" to setOf(Genre.NEWS),
        "canal sur radio" to setOf(Genre.NEWS),
        "radio euskadi" to setOf(Genre.NEWS),
        "radio galega" to setOf(Genre.NEWS),
        "radio libertad" to setOf(Genre.NEWS),
        "rne radio 3" to setOf(Genre.POP, Genre.ROCK),
        "rne r3" to setOf(Genre.POP, Genre.ROCK),
        "radio 3" to setOf(Genre.POP, Genre.ROCK),
        "rne radio clasica" to setOf(Genre.CLASSICAL),
        "rne clasica" to setOf(Genre.CLASSICAL),
        "radio clasica" to setOf(Genre.CLASSICAL),
        "radio marca" to setOf(Genre.SPORTS),
        "cadena 100" to setOf(Genre.POP),
        "cadena dial" to setOf(Genre.POP),
        "europa fm" to setOf(Genre.POP),
        "canal fiesta" to setOf(Genre.POP),
        "flaixbac" to setOf(Genre.POP),
        "radio flaixbac" to setOf(Genre.POP),
        "das inselradio" to setOf(Genre.POP),
        "kiss fm" to setOf(Genre.POP, Genre.DECADES),
        "los40" to setOf(Genre.POP),
        "los 40" to setOf(Genre.POP),
        "los40 classic" to setOf(Genre.POP, Genre.DECADES),
        "los 40 classic" to setOf(Genre.POP, Genre.DECADES),
        "los40 dance" to setOf(Genre.DANCE),
        "los 40 dance" to setOf(Genre.DANCE),
        "los40 urban" to setOf(Genre.LATIN),
        "los 40 urban" to setOf(Genre.LATIN),
        "80 exitos" to setOf(Genre.DECADES),
        "80 hits" to setOf(Genre.DECADES),
        "rockfm" to setOf(Genre.ROCK),
        "rock fm" to setOf(Genre.ROCK),
        "loca fm" to setOf(Genre.DANCE),
        "loca fm urban" to setOf(Genre.LATIN),
        "flaix fm" to setOf(Genre.DANCE),
        "radioblues" to setOf(Genre.CLASSICAL),
        "radio maria" to emptySet(),
        "cafe del mar" to emptySet(),
        "华夏之声china fm" to emptySet()
    )

/**
 * Decides what a station plays.
 *
 * Tags are missing or wrong in the big networks, so those are known by how their name starts. For the rest, the tags and
 * the words of the name decide.
 *
 * @return its genres, or none when nothing is known.
 */
fun genresOf(station: Station): Set<Genre> {
    val words = station.name.simplified().split(' ')
    for (length in words.size downTo 1) {
        genresByName[words.take(length).joinToString(" ")]?.let { return it }
    }
    return (station.tags.map(String::simplified) + words).flatMapTo(mutableSetOf()) { genresByTerm[it].orEmpty() }
}

/**
 * Makes the list of each genre, in the order of [Genre] and without the empty ones.
 *
 * @param stations every list keeps their order.
 */
fun stationsByGenre(stations: List<Station>): Map<Genre, List<Station>> {
    val genres = stations.associateWith(::genresOf)
    return Genre.entries
        .associateWith { genre -> stations.filter { genre in genres.getValue(it) } }
        .filterValues { it.isNotEmpty() }
}
