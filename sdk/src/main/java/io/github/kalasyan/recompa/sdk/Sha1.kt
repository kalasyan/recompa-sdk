package io.github.kalasyan.recompa.sdk

import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest

/** Copies [input] to [output]; when [expectedSha1] is set, fails if the copy has another SHA-1. */
internal fun copyChecked(input: InputStream, output: OutputStream, expectedSha1: String?): Long {
    val digest = expectedSha1?.let { MessageDigest.getInstance("SHA-1") }
    val buffer = ByteArray(1 shl 16)
    var total = 0L
    while (true) {
        val read = input.read(buffer)
        if (read < 0) break
        digest?.update(buffer, 0, read)
        output.write(buffer, 0, read)
        total += read
    }
    if (digest != null) {
        val actual = digest.digest().toHex()
        if (!actual.equals(expectedSha1, ignoreCase = true)) {
            throw IOException("SHA-1 mismatch: expected $expectedSha1, got $actual")
        }
    }
    return total
}

internal fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
