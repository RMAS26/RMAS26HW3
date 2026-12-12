package ba.rmas.izlet.ui.places

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.rmas.izlet.data.AuthRepository
import ba.rmas.izlet.data.ForecastRepository
import ba.rmas.izlet.data.PlacesRepository
import ba.rmas.izlet.data.SettingsRepository
import ba.rmas.izlet.logic.PlaceSort
import ba.rmas.izlet.logic.PlaceSummary
import ba.rmas.izlet.logic.TempUnit
import ba.rmas.izlet.logic.TripLogic
import ba.rmas.izlet.model.Place
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class PlacesUiState(
    val items: List<PlaceSummary> = emptyList(),
    val unit: TempUnit = TempUnit.C,
    val sort: PlaceSort = PlaceSort.NAME,
    val refreshing: Boolean = false,
    val offline: Boolean = false,
    val loaded: Boolean = false,
)

class PlacesViewModel(
    auth: AuthRepository,
    private val placesRepository: PlacesRepository,
    private val forecastRepository: ForecastRepository,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val refreshing = MutableStateFlow(false)
    private val offline = MutableStateFlow(false)
    private val refreshedIds = mutableSetOf<Long>()

    private val uid: String = auth.currentUid.orEmpty()

    private val places: StateFlow<List<Place>?> = placesRepository.observePlaces(uid)
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val uiState: StateFlow<PlacesUiState> = combine(
        places,
        forecastRepository.observeAll(),
        settings.unit,
        settings.sort,
        combine(refreshing, offline) { r, o -> r to o },
    ) { places, forecast, unit, sort, (isRefreshing, isOffline) ->
        val today = LocalDate.now()
        val summaries = places.orEmpty().map { TripLogic.summarize(it, forecast[it.id].orEmpty(), today) }
        PlacesUiState(
            items = TripLogic.sortPlaces(summaries, sort),
            unit = unit,
            sort = sort,
            refreshing = isRefreshing,
            offline = isOffline,
            loaded = places != null,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlacesUiState())

    init {
        // Svako mjesto se automatski osvježi jednom kad se prvi put pojavi u listi.
        viewModelScope.launch {
            places.collect { list ->
                list.orEmpty().filter { it.id !in refreshedIds }.forEach { place ->
                    refreshedIds += place.id
                    launch { offline.value = forecastRepository.refresh(place).isFailure }
                }
            }
        }
    }

    fun refreshAll() {
        if (refreshing.value) return
        refreshing.value = true
        viewModelScope.launch {
            var allOk = true
            places.value.orEmpty().forEach { place ->
                if (forecastRepository.refresh(place).isFailure) allOk = false
            }
            offline.value = !allOk
            refreshing.value = false
        }
    }

    fun addPlace(place: Place) {
        placesRepository.add(uid, place)
    }

    fun deletePlace(place: Place) {
        placesRepository.delete(uid, place.id)
        refreshedIds -= place.id
        viewModelScope.launch { forecastRepository.deleteForPlace(place.id) }
    }
}
