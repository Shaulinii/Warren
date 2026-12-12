package ro.warren.feature.pairing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import ro.warren.crypto.WarrenKeys
import java.util.Base64
import java.util.Random
import java.util.UUID

class PairingPayloadTest {
    private fun validPublicKeyBytes(): ByteArray =
        WarrenKeys.encodePublic(WarrenKeys.generate().public)

    private fun validEncodedKey(): String =
        Base64.getUrlEncoder().withoutPadding().encodeToString(validPublicKeyBytes())

    @Test
    fun `encode urmat de decode intoarce aceleasi date`() {
        val original = PairingPayload(
            pairId = UUID.randomUUID().toString(),
            parentPublicKey = validPublicKeyBytes(),
        )

        val decoded = PairingPayload.decode(original.encode())

        assertEquals(original, decoded)
    }

    @Test
    fun `cheia are exact 122 de caractere si nu contine plus, slash sau egal`() {
        repeat(20) {
            val payload = PairingPayload(
                pairId = UUID.randomUUID().toString(),
                parentPublicKey = validPublicKeyBytes(),
            )
            val encoded = payload.encode()
            val pk = encoded.substringAfter("&pk=")

            assertEquals(122, pk.length)
            assertFalse(pk.contains('+'))
            assertFalse(pk.contains('/'))
            assertFalse(pk.contains('='))
        }
    }

    @Test
    fun `decode intoarce null pentru text gol sau oarecare`() {
        assertNull(PairingPayload.decode(""))
        assertNull(PairingPayload.decode("hello"))
    }

    @Test
    fun `decode intoarce null pentru alta schema`() {
        val pk = validEncodedKey()
        assertNull(PairingPayload.decode("https://example.com/pair?v=1&id=abc&pk=$pk"))
    }

    @Test
    fun `decode intoarce null pentru alta versiune`() {
        val pk = validEncodedKey()
        assertNull(PairingPayload.decode("warren://pair?v=2&id=abc&pk=$pk"))
    }

    @Test
    fun `decode intoarce null cand id lipseste sau e gol`() {
        val pk = validEncodedKey()
        assertNull(PairingPayload.decode("warren://pair?v=1&pk=$pk"))
        assertNull(PairingPayload.decode("warren://pair?v=1&id=&pk=$pk"))
        assertNull(PairingPayload.decode("warren://pair?v=1&id=   &pk=$pk"))
    }

    @Test
    fun `decode intoarce null pentru pk care nu e Base64 valid`() {
        val invalidPk = "!" + validEncodedKey().drop(1)
        assertEquals(122, invalidPk.length)
        assertNull(PairingPayload.decode("warren://pair?v=1&id=abc&pk=$invalidPk"))
    }

    @Test
    fun `decode intoarce null pentru pk cu alta lungime decat 91 de bytes`() {
        val pk90 = Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(90) { 1 })
        val pk92 = Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(92) { 1 })

        assertNull(PairingPayload.decode("warren://pair?v=1&id=abc&pk=$pk90"))
        assertNull(PairingPayload.decode("warren://pair?v=1&id=abc&pk=$pk92"))
    }

    @Test
    fun `decode intoarce null pentru 91 de bytes aleatori care nu sunt o cheie P-256 valida`() {
        val randomBytes = ByteArray(91).also { Random(42).nextBytes(it) }
        val pkRandom = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes)
        assertEquals(122, pkRandom.length)

        assertNull(PairingPayload.decode("warren://pair?v=1&id=abc&pk=$pkRandom"))
    }

    @Test
    fun `varsta copilului trece prin QR`() {
        val original = PairingPayload("pereche", validPublicKeyBytes(), age = 8)
        assertEquals(8, PairingPayload.decode(original.encode())?.age)
        assertEquals(original, PairingPayload.decode(original.encode()))
    }

    @Test
    fun `codul fara varsta se citeste in continuare`() {
        val decoded = PairingPayload.decode("warren://pair?v=1&id=abc&pk=${validEncodedKey()}")
        assertNotNull(decoded)
        assertNull(decoded!!.age)
    }

    @Test
    fun `varsta gresita e refuzata`() {
        listOf("x", "0", "40", "").forEach { age ->
            assertNull(age, PairingPayload.decode("warren://pair?v=1&id=abc&pk=${validEncodedKey()}&age=$age"))
        }
    }

    @Test
    fun `demo produce un payload care se decodeaza corect`() {
        val demo = PairingPayload.demo()
        val decoded = PairingPayload.decode(demo.encode())

        assertNotNull(decoded)
        assertEquals(demo, decoded)
    }
}
