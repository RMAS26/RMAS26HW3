package ba.rmas.izlet.logic

import ba.rmas.izlet.model.ForecastDay
import ba.rmas.izlet.model.Place
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.floor

enum class DayRating(val label: String, val score: Int) {
    EXCELLENT("Odličan", 2),
    GOOD("Dobar", 1),
    BAD("Loš", 0),
}

enum class TempUnit(val symbol: String) { C("°C"), F("°F") }

enum class PlaceSort(val label: String) { NAME("Po imenu"), TEMPERATURE("Po današnjoj temperaturi") }

/** Jedan red liste "Moja mjesta": mjesto + ono što se iz prognoze izračuna za njega. */
data class PlaceSummary(
    val place: Place,
    val today: ForecastDay?,
    val todayRating: DayRating?,
    val recommendation: String?,
    val fetchedAt: Long?,
)

const val NO_GOOD_DAY = "Ove sedmice nema dobrog dana za izlet"

/**
 * Sva pravila aplikacije. Čist Kotlin: nema Android ni Compose importa, pa se testira unit testovima.
 */
object TripLogic {

    /** Pravila se provjeravaju ovim redom: Loš, pa Odličan, inače Dobar. Uvijek u °C. */
    fun rateDay(precipitationMm: Double, windKmh: Double, tempMaxC: Double, weatherCode: Int): DayRating {
        if (precipitationMm >= 5.0 || windKmh >= 50.0 || weatherCode >= 95) return DayRating.BAD
        if (precipitationMm < 1.0 && windKmh <= 30.0 && tempMaxC >= 15.0 && tempMaxC <= 28.0) {
            return DayRating.EXCELLENT
        }
        return DayRating.GOOD
    }

    fun rate(day: ForecastDay): DayRating =
        rateDay(day.precipitation, day.windMax, day.tempMax, day.weatherCode)

    /** Indeks dana s najboljom ocjenom (najraniji kod jednakih), ili null ako su svi dani loši. */
    fun bestDayIndex(ratings: List<DayRating>): Int? {
        if (ratings.isEmpty()) return null
        var best = 0
        for (i in ratings.indices) {
            if (ratings[i].score > ratings[best].score) best = i
        }
        return if (ratings[best] == DayRating.BAD) null else best
    }

    /** Zaokruživanje na cijeli broj, pola naviše: 21.5 -> 22, -2.5 -> -2. */
    fun roundHalfUp(value: Double): Int = floor(value + 0.5).toInt()

    fun toFahrenheit(celsius: Double): Double = celsius * 9.0 / 5.0 + 32.0

    /** °F se računa iz nezaokružene vrijednosti u °C, pa se tek onda zaokružuje. */
    fun displayTemperature(celsius: Double, unit: TempUnit): Int = when (unit) {
        TempUnit.C -> roundHalfUp(celsius)
        TempUnit.F -> roundHalfUp(toFahrenheit(celsius))
    }

    fun formatTemperature(celsius: Double, unit: TempUnit): String =
        "${displayTemperature(celsius, unit)}${unit.symbol}"

    fun dayName(date: LocalDate): String = when (date.dayOfWeek) {
        DayOfWeek.MONDAY -> "ponedjeljak"
        DayOfWeek.TUESDAY -> "utorak"
        DayOfWeek.WEDNESDAY -> "srijeda"
        DayOfWeek.THURSDAY -> "četvrtak"
        DayOfWeek.FRIDAY -> "petak"
        DayOfWeek.SATURDAY -> "subota"
        DayOfWeek.SUNDAY -> "nedjelja"
        null -> ""
    }

    /** Tekst preporuke za dane od danas nadalje (najviše 7). */
    fun recommendation(days: List<ForecastDay>, today: LocalDate): String? {
        val upcoming = days
            .filter { it.date >= today.toString() }
            .sortedBy { it.date }
            .take(7)
        if (upcoming.isEmpty()) return null
        val index = bestDayIndex(upcoming.map { rate(it) }) ?: return NO_GOOD_DAY
        val date = LocalDate.parse(upcoming[index].date)
        return if (date == today) "Najbolji dan: danas" else "Najbolji dan: ${dayName(date)}"
    }

    fun summarize(place: Place, days: List<ForecastDay>, today: LocalDate): PlaceSummary {
        val todayForecast = days.firstOrNull { it.date == today.toString() }
        return PlaceSummary(
            place = place,
            today = todayForecast,
            todayRating = todayForecast?.let { rate(it) },
            recommendation = recommendation(days, today),
            fetchedAt = days.maxOfOrNull { it.fetchedAt },
        )
    }

    /**
     * Po imenu: abecedno, velika i mala slova nisu bitna.
     * Po temperaturi: najtoplije prvo (nezaokružena vrijednost), isto -> po imenu, bez prognoze na kraj.
     */
    fun sortPlaces(items: List<PlaceSummary>, sort: PlaceSort): List<PlaceSummary> = when (sort) {
        PlaceSort.NAME -> items.sortedBy { it.place.name.lowercase() }
        PlaceSort.TEMPERATURE -> items.sortedWith(
            compareBy<PlaceSummary> { it.today == null }
                .thenByDescending { it.today?.tempMax ?: 0.0 }
                .thenBy { it.place.name.lowercase() }
        )
    }

    fun weatherIcon(code: Int): String = when (code) {
        0 -> "☀️"
        in 1..3 -> "⛅"
        45, 48 -> "🌫️"
        in 51..67 -> "🌧️"
        in 71..77 -> "❄️"
        in 80..82 -> "🌦️"
        85, 86 -> "🌨️"
        in 95..99 -> "⛈️"
        else -> "•"
    }

    fun weatherLabel(code: Int): String = when (code) {
        0 -> "vedro"
        in 1..3 -> "djelimično oblačno"
        45, 48 -> "magla"
        in 51..67 -> "kiša"
        in 71..77 -> "snijeg"
        in 80..82 -> "pljuskovi"
        85, 86 -> "snježni pljuskovi"
        in 95..99 -> "grmljavina"
        else -> "nepoznato"
    }
}
