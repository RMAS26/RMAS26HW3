package ba.rmas.izlet.data

import ba.rmas.izlet.data.remote.GeoApi
import ba.rmas.izlet.model.Place

class PlaceSearchRepository(private val api: GeoApi) {

    suspend fun search(query: String): Result<List<Place>> {
        if (query.isBlank()) return Result.success(emptyList())
        val found = api.search(query.trim()).results.map { it.toPlace() }
        return Result.success(found)
    }
}
