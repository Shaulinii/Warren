package ro.warren.crypto

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.security.GeneralSecurityException

class EciesCipherTest {
    private val parent = WarrenKeys.generate()
    private val message = "Drift BODY_IMAGE 3% -> 32%, 7 zile".toByteArray()

    /** Ce are telefonul copilului: doar cheia publică din QR. */
    private val childSide = EciesCipher(parent.public, pairId = "pair-1")

    /** Ce are telefonul părintelui: și cheia privată. */
    private val parentSide = EciesCipher(parent.public, parent.private, pairId = "pair-1")

    @Test fun `parintele decripteaza ce a criptat copilul`() {
        assertArrayEquals(message, parentSide.decrypt(childSide.encrypt(message)))
    }

    @Test fun `mesajul gol merge si el`() {
        assertArrayEquals(ByteArray(0), parentSide.decrypt(childSide.encrypt(ByteArray(0))))
    }

    @Test fun `acelasi mesaj criptat de doua ori arata diferit`() {
        assertFalse(childSide.encrypt(message).contentEquals(childSide.encrypt(message)))
    }

    @Test fun `textul criptat nu contine textul original`() {
        val sealed = String(childSide.encrypt(message), Charsets.ISO_8859_1)
        assertFalse(sealed.contains("BODY_IMAGE"))
        assertFalse(sealed.contains("32%"))
    }

    @Test fun `lungimea e mesajul plus 120 de octeti`() {
        assertEquals(message.size + 1 + 91 + 12 + 16, childSide.encrypt(message).size)
    }

    @Test fun `orice octet modificat pe drum e detectat`() {
        val sealed = childSide.encrypt(message)
        for (i in sealed.indices) {
            val tampered = sealed.copyOf().also { it[i] = (it[i].toInt() xor 0x01).toByte() }
            assertThrows("octetul $i") { parentSide.decrypt(tampered) }
        }
    }

    @Test fun `mesaj trunchiat e refuzat`() {
        val sealed = childSide.encrypt(message)
        assertThrows { parentSide.decrypt(sealed.copyOf(sealed.size - 1)) }
        assertThrows { parentSide.decrypt(ByteArray(10)) }
    }

    @Test fun `copilul nu poate decripta`() {
        assertThrows { childSide.decrypt(childSide.encrypt(message)) }
    }

    @Test fun `alta pereche nu poate decripta`() {
        val otherPair = EciesCipher(parent.public, parent.private, pairId = "pair-2")
        assertThrows { otherPair.decrypt(childSide.encrypt(message)) }
    }

    @Test fun `alt parinte nu poate decripta`() {
        val stranger = WarrenKeys.generate()
        val strangerSide = EciesCipher(stranger.public, stranger.private, pairId = "pair-1")
        assertThrows { strangerSide.decrypt(childSide.encrypt(message)) }
    }

    @Test fun `cheile se salveaza si se refac`() {
        val public = WarrenKeys.decodePublic(WarrenKeys.encodePublic(parent.public))
        val private = WarrenKeys.decodePrivate(WarrenKeys.encodePrivate(parent.private))
        assertNotNull(public); assertNotNull(private)
        assertEquals(WarrenKeys.PUBLIC_KEY_SIZE, WarrenKeys.encodePublic(parent.public).size)
        val restored = EciesCipher(public!!, private!!, pairId = "pair-1")
        assertArrayEquals(message, restored.decrypt(childSide.encrypt(message)))
    }

    @Test fun `cheie publica invalida e refuzata`() {
        assertNull(WarrenKeys.decodePublic(ByteArray(91)))
        assertNull(WarrenKeys.decodePublic(ByteArray(32) { 7 }))
        assertNull(WarrenKeys.decodePrivate(ByteArray(20)))
    }

    private fun assertThrows(label: String = "", block: () -> Unit) {
        try {
            block()
        } catch (_: GeneralSecurityException) {
            return
        }
        throw AssertionError("Trebuia să arunce GeneralSecurityException $label")
    }
}
