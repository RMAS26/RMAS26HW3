package ba.rmas.izlet.model

/**
 * Mjesto za izlet. Prazne default vrijednosti trebaju Firestoreu za toObject().
 * [id] je id iz Open-Meteo Geocoding API-ja i koristi se kao id dokumenta.
 */
data class Place(
    val id: Long = 0,
    val name: String = "",
    val region: String = "",
    val country: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
)

/** Prognoza za jedan dan jednog mjesta. Temperature u °C, vjetar u km/h, padavine u mm. */
data class ForecastDay(
    val placeId: Long,
    val date: String,
    val weatherCode: Int,
    val tempMax: Double,
    val tempMin: Double,
    val precipitation: Double,
    val windMax: Double,
    val fetchedAt: Long,
)
