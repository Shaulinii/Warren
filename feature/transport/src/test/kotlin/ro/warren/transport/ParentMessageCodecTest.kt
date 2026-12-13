package ro.warren.transport

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.model.DailySummary
import ro.warren.model.ParentMessage
import ro.warren.model.Platform
import ro.warren.model.RiskCategory
import ro.warren.model.Topic
import ro.warren.model.WarrenAlert
import java.time.LocalDate

class ParentMessageCodecTest {
    private fun roundTrip(message: ParentMessage) =
        assertEquals(message, ParentMessageCodec.decode(ParentMessageCodec.encode(message)))

    @Test fun `alerta de deriva`() =
        roundTrip(ParentMessage.Alert(WarrenAlert.Drift(RiskCategory.BODY_IMAGE, 0.031, 0.3245, 7, 1_765_000_000_000)))

    @Test fun `semnal grav`() =
        roundTrip(ParentMessage.Alert(WarrenAlert.SevereSignal(RiskCategory.SELF_HARM, 42)))

    @Test fun `raport zilnic`() = roundTrip(
        ParentMessage.DailyReport(
            listOf(
                DailySummary(LocalDate.of(2026, 12, 11), 40, mapOf(RiskCategory.BODY_IMAGE to 13), mapOf(Topic.HUMOR to 7, Topic.MUSIC to 5)),
                DailySummary(LocalDate.of(2026, 12, 12), 0, emptyMap(), emptyMap()),
            ),
        ),
    )

    @Test fun `raport zilnic cu platforme si noapte`() = roundTrip(
        ParentMessage.DailyReport(
            listOf(
                DailySummary(
                    LocalDate.of(2026, 12, 12), 40, mapOf(RiskCategory.BODY_IMAGE to 13), mapOf(Topic.FITNESS to 20),
                    platformCounts = mapOf(Platform.TIKTOK to 30, Platform.INSTAGRAM to 10),
                    lateNightItems = 9,
                    diversity = 0.6371,
                ),
                DailySummary(LocalDate.of(2026, 12, 13), 3, emptyMap(), emptyMap(), mapOf(Platform.YOUTUBE to 3), 0, diversity = null),
            ),
        ),
    )

    @Test fun `raport zilnic cu numaratoarea pe ore`() = roundTrip(
        ParentMessage.DailyReport(
            listOf(
                DailySummary(
                    LocalDate.of(2026, 12, 12), 24, emptyMap(), emptyMap(),
                    lateNightItems = 8, diversity = 0.5, hourCounts = List(DailySummary.HOURS) { 1 },
                ),
            ),
        ),
    )

    @Test fun `raportul fara ore se citeste in continuare`() {
        val decoded = ParentMessageCodec.decode("WARREN1\nDAY 2026-12-12 40 BODY_IMAGE=13 HUMOR=7 TIKTOK=40 9 0.5".toByteArray())
        assertEquals(emptyList<Int>(), (decoded as ParentMessage.DailyReport).summaries.single().hourCounts)
    }

    @Test fun `raportul in formatul vechi se citeste in continuare`() {
        val decoded = ParentMessageCodec.decode("WARREN1\nDAY 2026-12-12 40 BODY_IMAGE=13 HUMOR=7".toByteArray())
        assertEquals(
            ParentMessage.DailyReport(listOf(DailySummary(LocalDate.of(2026, 12, 12), 40, mapOf(RiskCategory.BODY_IMAGE to 13), mapOf(Topic.HUMOR to 7)))),
            decoded,
        )
    }

    @Test fun `cerere de ajutor`() = roundTrip(ParentMessage.ChildRequest(ChildRequestKind.HELP, 1_765_000_000_000))

    @Test fun `vreau sa vorbim`() = roundTrip(ParentMessage.ChildRequest(ChildRequestKind.TALK, 7))

    @Test fun `starea impartita de copil`() =
        roundTrip(ParentMessage.ChildRequest(ChildRequestKind.MOOD, 9, ChildMood.SAD))

    @Test fun `cererea contine doar tipul si ora`() = assertEquals(
        "WARREN1\nREQUEST HELP 5",
        ParentMessageCodec.encode(ParentMessage.ChildRequest(ChildRequestKind.HELP, 5)).toString(Charsets.UTF_8),
    )

    @Test fun `raport gol`() = roundTrip(ParentMessage.DailyReport(emptyList()))

    @Test fun `nu contine nimic in afara de categorii si cifre`() {
        val text = ParentMessageCodec.encode(
            ParentMessage.Alert(WarrenAlert.Drift(RiskCategory.BODY_IMAGE, 0.03, 0.32, 7, 1)),
        ).toString(Charsets.UTF_8)
        assertEquals("WARREN1\nDRIFT BODY_IMAGE 0.03 0.32 7 1", text)
    }

    @Test fun `mesajele gresite intorc null`() {
        listOf(
            "",
            "salut",
            "WARREN2\nSEVERE SELF_HARM 1",
            "WARREN1\nSEVERE NECUNOSCUT 1",
            "WARREN1\nDRIFT BODY_IMAGE x 0.3 7 1",
            "WARREN1\nSEVERE SELF_HARM 1\nSEVERE SELF_HARM 2",
            "WARREN1\nDAY 2026-13-01 4 - -",
            "WARREN1\nDAY 2026-12-01 4 BODY_IMAGE - extra",
            "WARREN1\nPING",
            "WARREN1\nREQUEST MOOD 1",
            "WARREN1\nREQUEST HELP 1 SAD",
            "WARREN1\nREQUEST PANIC 1",
        ).forEach { assertNull(it, ParentMessageCodec.decode(it.toByteArray())) }
    }
}
