package ro.warren.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PairedChildCodecTest {
    @Test
    fun `encode urmat de decode pastreaza numele cu spatii si diacritice`() {
        val children = listOf(
            PairedChild("uuid-1", "Ana Maria"),
            PairedChild("uuid-2", "Ștefan Jr."),
        )

        val decoded = PairedChildCodec.decode(PairedChildCodec.encode(children))

        assertEquals(children, decoded)
    }

    @Test
    fun `decode ignora liniile goale sau invalide`() {
        assertTrue(PairedChildCodec.decode(null).isEmpty())
        assertTrue(PairedChildCodec.decode("").isEmpty())

        val decoded = PairedChildCodec.decode("\ninvalid-no-tab\nuuid-1\tMatei\n\t\n")
        assertEquals(listOf(PairedChild("uuid-1", "Matei")), decoded)
    }
}
