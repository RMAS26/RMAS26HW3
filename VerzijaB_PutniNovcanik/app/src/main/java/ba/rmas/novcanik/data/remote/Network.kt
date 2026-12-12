package ba.rmas.novcanik.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/**
 * Odgovor: { "amount": 1.0, "base": "EUR", "date": "2026-12-08", "rates": { "HUF": 410.0, ... } }
 * rates["HUF"] = 410.0 znači 1 EUR = 410 HUF.
 */
@Serializable
data class RatesDto(
    @SerialName("base") val base: String = "EUR",
    @SerialName("datum") val date: String = "",
    @SerialName("rates") val rates: Map<String, Double> = emptyMap(),
)

/** https://api.frankfurter.dev/v1/latest?from=EUR */
interface RatesApi {
    @GET("latest")
    suspend fun latest(@Query("from") from: String = "EUR"): RatesDto
}

object Network {
    private val json = Json { ignoreUnknownKeys = true }

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val ratesApi: RatesApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.frankfurter.dev/v1/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(RatesApi::class.java)
    }
}
