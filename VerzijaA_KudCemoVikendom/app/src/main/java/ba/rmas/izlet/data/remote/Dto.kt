package ba.rmas.izlet.data.remote

import ba.rmas.izlet.data.local.ForecastEntity
import ba.rmas.izlet.model.Place
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeoResponse(
    val results: List<GeoResult> = emptyList(),
)

@Serializable
data class GeoResult(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String = "",
    @SerialName("admin1") val region: String = "",
) {
    fun toPlace() = Place(
        id = id,
        name = name,
        region = region,
        country = country,
        latitude = latitude,
        longitude = longitude,
    )
}

@Serializable
data class ForecastResponse(
    val daily: DailyDto = DailyDto(),
)

/** Paralelne liste: time[i] je datum, a ostale liste na indeksu i su vrijednosti za taj dan. */
@Serializable
data class DailyDto(
    val time: List<String> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int?> = emptyList(),
    @SerialName("temperature_max") val temperatureMax: List<Double?> = emptyList(),
    @SerialName("temperature_2m_min") val temperatureMin: List<Double?> = emptyList(),
    @SerialName("precipitation_sum") val precipitation: List<Double?> = emptyList(),
    @SerialName("wind_speed_10m_max") val windMax: List<Double?> = emptyList(),
) {
    fun toEntities(placeId: Long, fetchedAt: Long): List<ForecastEntity> =
        time.mapIndexed { i, date ->
            ForecastEntity(
                placeId = placeId,
                date = date,
                weatherCode = weatherCode.getOrNull(i) ?: 0,
                tempMax = temperatureMax.getOrNull(i) ?: 0.0,
                tempMin = temperatureMin.getOrNull(i) ?: 0.0,
                precipitation = precipitation.getOrNull(i) ?: 0.0,
                windMax = windMax.getOrNull(i) ?: 0.0,
                fetchedAt = fetchedAt,
            )
        }
}
