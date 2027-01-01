package dev.josermorales.simpleradiobrowser.playback

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient

private const val CONNECT_SECONDS = 4L
private const val ANSWER_SECONDS = 20L
private const val SILENCE_SECONDS = 10L

/**
 * Prepares the connections of the stations.
 *
 * Some servers take more than ten seconds to begin, so the first answer gets more time than a silence in the middle of
 * the broadcast.
 *
 * @param client shared client to start from.
 */
fun streamClient(client: OkHttpClient): OkHttpClient = client
    .newBuilder()
    .connectTimeout(CONNECT_SECONDS, TimeUnit.SECONDS)
    .readTimeout(ANSWER_SECONDS, TimeUnit.SECONDS)
    .addInterceptor { chain ->
        chain.proceed(chain.request()).also {
            it.body
                .source()
                .timeout()
                .timeout(SILENCE_SECONDS, TimeUnit.SECONDS)
        }
    }.build()
