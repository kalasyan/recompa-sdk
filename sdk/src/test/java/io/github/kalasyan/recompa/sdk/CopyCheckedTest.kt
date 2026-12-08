package io.github.kalasyan.recompa.sdk

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.security.MessageDigest

class CopyCheckedTest {
    private val data = ByteArray(200_000) { (it * 31).toByte() }
    private val sha1 = MessageDigest.getInstance("SHA-1").digest(data).toHex()

    @Test
    fun copiesAndChecksTheHash() {
        val out = ByteArrayOutputStream()
        assertEquals(data.size.toLong(), copyChecked(ByteArrayInputStream(data), out, sha1.uppercase()))
        assertArrayEquals(data, out.toByteArray())
    }

    @Test
    fun failsOnAnotherFile() {
        assertThrows(IOException::class.java) {
            copyChecked(ByteArrayInputStream(data), ByteArrayOutputStream(), "0".repeat(40))
        }
    }

    @Test
    fun withoutAHashItOnlyCopies() {
        val out = ByteArrayOutputStream()
        copyChecked(ByteArrayInputStream(data), out, null)
        assertEquals(data.size, out.size())
    }

    @Test
    fun protocolNamesNeverChange() {
        assertEquals("io.github.kalasyan.recompa.sdk.VERSION", RecompaProtocol.META_DATA_VERSION)
        assertEquals("io.github.kalasyan.recompa.sdk.extra.ASSETS", RecompaProtocol.EXTRA_ASSETS)
        assertEquals("io.github.kalasyan.recompa.sdk.action.PICK_ASSET", RecompaProtocol.ACTION_PICK_ASSET)
        assertEquals("signer_mismatch", RecompaProtocol.ERROR_SIGNER_MISMATCH)
    }
}
