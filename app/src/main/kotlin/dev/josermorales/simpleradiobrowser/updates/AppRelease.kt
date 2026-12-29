package dev.josermorales.simpleradiobrowser.updates

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val RELEASES_URL = "https://github.com/JoseRMorales/SimpleRadioBrowserAndroid/releases/latest/download"
private const val MAX_APK_BYTES = 200_000_000L
private val apkName = Regex("[A-Za-z0-9._-]+\\.apk")
private val sha256Text = Regex("[0-9a-f]{64}")
private val json = Json { ignoreUnknownKeys = true }

/** Address of the file that describes the latest published version. */
const val LATEST_RELEASE_URL = "$RELEASES_URL/latest.json"

/**
 * A published version of the app.
 *
 * @property versionCode number that grows with every version.
 * @property versionName version as people read it.
 * @property apk name of the file to install, next to the description.
 * @property size bytes of that file.
 * @property sha256 fingerprint of that file, in lowercase hexadecimal.
 */
@Serializable
data class AppRelease(
    val versionCode: Int,
    val versionName: String,
    val apk: String,
    val size: Long,
    val sha256: String
) {
    val url: String get() = "$RELEASES_URL/$apk"
}

/**
 * Reads and validates the description of a version.
 *
 * @throws IllegalArgumentException when it is not usable.
 */
fun parseRelease(text: String): AppRelease {
    val release = json.decodeFromString<AppRelease>(text)
    require(release.versionCode > 0) { "Wrong version" }
    require(release.versionName.length in 1..20) { "Wrong version name" }
    require(apkName.matches(release.apk)) { "Wrong file name" }
    require(release.size in 1..MAX_APK_BYTES) { "Wrong size" }
    require(sha256Text.matches(release.sha256)) { "Wrong fingerprint" }
    return release
}
