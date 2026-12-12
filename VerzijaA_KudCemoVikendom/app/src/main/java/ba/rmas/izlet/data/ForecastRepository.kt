package ba.rmas.izlet.data

import ba.rmas.izlet.data.local.ForecastDao
import ba.rmas.izlet.data.remote.ForecastApi
import ba.rmas.izlet.model.ForecastDay
import ba.rmas.izlet.model.Place
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import retrofit2.HttpException
import java.io.IOException

/**
 * Prognoza za ekrane: ono što je u Roomu, dopunjeno zadnjim odgovorom s mreže.
 */
class ForecastRepository(
    private val api: ForecastApi,
    private val dao: ForecastDao,
) {

    private val latest = MutableStateFlow<Map<Long, List<ForecastDay>>>(emptyMap())

    /** Sva prognoza, grupisana po id-u mjesta. */
    fun observeAll(): Flow<Map<Long, List<ForecastDay>>> =
        combine(dao.observeAll(), latest) { rows, fresh ->
            rows.map { it.toModel() }.groupBy { it.placeId } + fresh
        }

    suspend fun refresh(place: Place): Result<Unit> {
        return try {
            val response = api.forecast(place.latitude, place.longitude)
            val rows = response.daily.toEntities(place.id, System.currentTimeMillis())
            latest.update { it + (place.id to rows.map { row -> row.toModel() }) }
            Result.success(Unit)
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: HttpException) {
            Result.failure(e)
        }
    }

    suspend fun deleteForPlace(placeId: Long) {
        latest.update { it - placeId }
        dao.deleteForPlace(placeId)
    }
}
