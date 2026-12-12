package ba.rmas.izlet.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/** https://geocoding-api.open-meteo.com/v1/search?name=Neum&count=10&language=hr */
interface GeoApi {
    @GET("v1/search")
    suspend fun search(
        @Query("name") name: String,
        @Query("count") count: Int = 10,
        @Query("language") language: String = "hr",
    ): GeoResponse
}

/** https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&daily=..&timezone=auto&forecast_days=7 */
interface ForecastApi {
    @GET("v1/forecast")
    suspend fun forecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") daily: String =
            "weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,wind_speed_10m_max",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") days: Int = 7,
    ): ForecastResponse
}
