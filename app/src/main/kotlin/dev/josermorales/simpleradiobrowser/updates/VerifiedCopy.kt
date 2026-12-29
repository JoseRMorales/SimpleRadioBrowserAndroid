package dev.josermorales.simpleradiobrowser.updates

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest

private const val BUFFER_BYTES = 64 * 1024

/**
 * Copies a file and checks that it is complete and is the expected one.
 *
 * @param size bytes it must have.
 * @param sha256 fingerprint it must have, in lowercase hexadecimal.
 * @param onProgress receives the percentage, only when it changes.
 * @throws IOException when it is not the expected file.
 */
fun copyVerified(input: InputStream, output: OutputStream, size: Long, sha256: String, onProgress: (Int) -> Unit) {
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(BUFFER_BYTES)
    var copied = 0L
    var percent = -1
    while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        copied += count
        if (copied > size) throw IOException("The file is too long")
        digest.update(buffer, 0, count)
        output.write(buffer, 0, count)
        val current = (copied * 100 / size).toInt()
        if (current != percent) {
            percent = current
            onProgress(current)
        }
    }
    val found = digest.digest().joinToString("") { "%02x".format(it) }
    if (copied != size || found != sha256) throw IOException("The file is not the expected one")
}
