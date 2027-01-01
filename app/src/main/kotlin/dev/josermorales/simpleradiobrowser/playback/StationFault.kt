package dev.josermorales.simpleradiobrowser.playback

import androidx.annotation.OptIn
import androidx.media3.common.ParserException
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource.InvalidContentTypeException
import androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException

/**
 * Tells a station that answers badly from one that cannot be reached, which is usually poor coverage.
 *
 * @return whether the server answered, but with an error or with something that is not audio.
 */
@OptIn(UnstableApi::class)
fun isStationFault(error: Throwable?): Boolean =
    error is InvalidResponseCodeException || error is InvalidContentTypeException || error is ParserException
