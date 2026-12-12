package ro.warren.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AgeTierTest {
    @Test fun `sub 11 ani e lumea lui Kit`() {
        assertEquals(AgeTier.YOUNG, AgeTier.fromAge(6))
        assertEquals(AgeTier.YOUNG, AgeTier.fromAge(10))
    }

    @Test fun `de la 11 ani e designul calm`() {
        assertEquals(AgeTier.TEEN, AgeTier.fromAge(11))
        assertEquals(AgeTier.TEEN, AgeTier.fromAge(16))
    }

    @Test fun `fara varsta ramane designul obisnuit`() = assertEquals(AgeTier.TEEN, AgeTier.fromAge(null))
}
