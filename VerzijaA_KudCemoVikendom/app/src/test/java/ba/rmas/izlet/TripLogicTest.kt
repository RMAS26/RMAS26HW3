package ba.rmas.izlet

import ba.rmas.izlet.logic.DayRating.BAD
import ba.rmas.izlet.logic.DayRating.EXCELLENT
import ba.rmas.izlet.logic.DayRating.GOOD
import ba.rmas.izlet.logic.NO_GOOD_DAY
import ba.rmas.izlet.logic.PlaceSort
import ba.rmas.izlet.logic.PlaceSummary
import ba.rmas.izlet.logic.TempUnit
import ba.rmas.izlet.logic.TripLogic
import ba.rmas.izlet.model.ForecastDay
import ba.rmas.izlet.model.Place
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

/** Referentni primjeri iz uputa (poglavlje "Referentni primjeri, verzija A"). */
class TripLogicTest {

    @Test fun a1_sveUGranicama_odlican() = assertEquals(EXCELLENT, TripLogic.rateDay(0.0, 12.0, 22.0, 1))
    @Test fun a2_petnaestStepeniJeUkljuceno_odlican() = assertEquals(EXCELLENT, TripLogic.rateDay(0.8, 25.0, 15.0, 2))
    @Test fun a3_padavineNisuManjeOdJedan_dobar() = assertEquals(GOOD, TripLogic.rateDay(1.0, 10.0, 20.0, 61))
    @Test fun a4_vjetarNijeManjiOdTrideset_dobar() = assertEquals(GOOD, TripLogic.rateDay(0.0, 30.0, 24.0, 0))
    @Test fun a5_pretoplo_dobar() = assertEquals(GOOD, TripLogic.rateDay(0.0, 8.0, 29.0, 0))
    @Test fun a6_ispodSvihGranicaZaLos_dobar() = assertEquals(GOOD, TripLogic.rateDay(4.9, 49.0, 10.0, 80))
    @Test fun a7_padavine_los() = assertEquals(BAD, TripLogic.rateDay(5.0, 5.0, 20.0, 63))
    @Test fun a8_vjetar_los() = assertEquals(BAD, TripLogic.rateDay(0.2, 50.0, 18.0, 3))
    @Test fun a9_grmljavina_los() = assertEquals(BAD, TripLogic.rateDay(0.0, 10.0, 24.0, 95))

    @Test fun a10_prviOdlican() =
        assertEquals(2, TripLogic.bestDayIndex(listOf(BAD, GOOD, EXCELLENT, GOOD, EXCELLENT, BAD, BAD)))

    @Test fun a11_prviDobar() =
        assertEquals(0, TripLogic.bestDayIndex(listOf(GOOD, BAD, GOOD, BAD, BAD, BAD, BAD)))

    @Test fun a12_sveLose() = assertNull(TripLogic.bestDayIndex(List(7) { BAD }))

    @Test fun preporuka_tekst() {
        val today = LocalDate.of(2026, 12, 12) // subota
        val days = listOf(
            day("2026-12-12", precipitation = 6.0),
            day("2026-12-13", wind = 35.0),
            day("2026-12-14"),
        )
        assertEquals("Najbolji dan: ponedjeljak", TripLogic.recommendation(days, today))
        assertEquals(NO_GOOD_DAY, TripLogic.recommendation(listOf(day("2026-12-12", code = 95)), today))
    }

    @Test fun temperatura_celzijus() {
        val values = listOf(21.5, 21.4, -3.7, -2.5, 0.0, 28.0)
        assertEquals(listOf(22, 21, -4, -2, 0, 28), values.map { TripLogic.displayTemperature(it, TempUnit.C) })
    }

    @Test fun temperatura_farenhajt() {
        val values = listOf(21.5, 21.4, -3.7, -2.5, 0.0, 28.0)
        assertEquals(listOf(71, 71, 25, 28, 32, 82), values.map { TripLogic.displayTemperature(it, TempUnit.F) })
    }

    private val summaries = listOf(
        summary("Jahorina", -2.5), summary("Neum", 14.6), summary("Vlašić", 3.0),
        summary("Bjelašnica", -4.1), summary("Mostar", 12.0), summary("Prokoško jezero", null),
    )

    @Test fun sortiranje_poImenu() = assertEquals(
        listOf("Bjelašnica", "Jahorina", "Mostar", "Neum", "Prokoško jezero", "Vlašić"),
        TripLogic.sortPlaces(summaries, PlaceSort.NAME).map { it.place.name },
    )

    @Test fun sortiranje_poTemperaturi() = assertEquals(
        listOf("Neum", "Mostar", "Vlašić", "Jahorina", "Bjelašnica", "Prokoško jezero"),
        TripLogic.sortPlaces(summaries, PlaceSort.TEMPERATURE).map { it.place.name },
    )

    private fun day(date: String, precipitation: Double = 0.0, wind: Double = 10.0, tMax: Double = 20.0, code: Int = 1) =
        ForecastDay(1, date, code, tMax, 5.0, precipitation, wind, 0L)

    private fun summary(name: String, tMax: Double?) = PlaceSummary(
        place = Place(id = name.hashCode().toLong(), name = name),
        today = tMax?.let { ForecastDay(1, "2026-12-12", 1, it, 0.0, 0.0, 0.0, 0L) },
        todayRating = null,
        recommendation = null,
        fetchedAt = null,
    )
}
