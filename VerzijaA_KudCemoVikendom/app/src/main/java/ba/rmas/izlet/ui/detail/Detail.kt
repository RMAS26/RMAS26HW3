package ba.rmas.izlet.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.toRoute
import ba.rmas.izlet.data.ForecastRepository
import ba.rmas.izlet.data.SettingsRepository
import ba.rmas.izlet.logic.TempUnit
import ba.rmas.izlet.logic.TripLogic
import ba.rmas.izlet.model.ForecastDay
import ba.rmas.izlet.model.Place
import ba.rmas.izlet.ui.AppViewModelProvider
import ba.rmas.izlet.ui.DetailRoute
import ba.rmas.izlet.ui.common.IzletTheme
import ba.rmas.izlet.ui.common.OfflineBanner
import ba.rmas.izlet.ui.common.RatingChip
import ba.rmas.izlet.ui.common.formatTimestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DetailUiState(
    val place: Place = Place(),
    val days: List<ForecastDay> = emptyList(),
    val unit: TempUnit = TempUnit.C,
    val refreshing: Boolean = false,
    val offline: Boolean = false,
    val recommendation: String? = null,
)

private data class RefreshFlags(val refreshing: Boolean = false, val offline: Boolean = false)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val forecastRepository: ForecastRepository,
    settings: SettingsRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<DetailRoute>()
    private val place = Place(route.id, route.name, route.region, "", route.latitude, route.longitude)
    private val flags = MutableStateFlow(RefreshFlags())

    val uiState: StateFlow<DetailUiState> = combine(
        forecastRepository.observeAll().map { it[place.id].orEmpty() },
        settings.unit,
        flags,
    ) { days, unit, f ->
        val today = LocalDate.now()
        DetailUiState(
            place = place,
            days = days.filter { it.date >= today.toString() },
            unit = unit,
            refreshing = f.refreshing,
            offline = f.offline,
            recommendation = TripLogic.recommendation(days, today),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState(place = place))

    init {
        refresh()
    }

    fun refresh() {
        if (flags.value.refreshing) return
        flags.update { it.copy(refreshing = true) }
        viewModelScope.launch {
            val result = forecastRepository.refresh(place)
            if (result.isSuccess) {
                flags.update { it.copy(refreshing = false, offline = false) }
            } else {
                flags.update { it.copy(offline = true) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val fetchedAt = state.days.maxOfOrNull { it.fetchedAt }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(state.place.name) },
                navigationIcon = { TextButton(onClick = onBack) { Text("Nazad") } },
                actions = {
                    TextButton(onClick = viewModel::refresh, enabled = !state.refreshing) { Text("Osvježi") }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (state.refreshing && state.days.isNotEmpty()) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (state.offline) OfflineBanner(fetchedAt)
            when {
                state.days.isNotEmpty() -> {
                    state.recommendation?.let {
                        Text(it, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                    }
                    ForecastList(state.days, state.unit, Modifier.weight(1f))
                    fetchedAt?.let {
                        Text(
                            "Osvježeno: ${formatTimestamp(it)}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
                state.refreshing -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                else -> Column(
                    Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Prognoza nije dostupna bez interneta.")
                    Spacer(Modifier.padding(8.dp))
                    Button(onClick = viewModel::refresh) { Text("Pokušaj ponovo") }
                }
            }
        }
    }
}

@Composable
fun ForecastList(days: List<ForecastDay>, unit: TempUnit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(days, key = { it.date }) { day -> DayRow(day, unit) }
    }
}

@Composable
fun DayRow(day: ForecastDay, unit: TempUnit, modifier: Modifier = Modifier) {
    val date = LocalDate.parse(day.date)
    Card(modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(TripLogic.weatherIcon(day.weatherCode), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "${TripLogic.dayName(date)} ${date.dayOfMonth}.${date.monthValue}.",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(TripLogic.weatherLabel(day.weatherCode), style = MaterialTheme.typography.bodySmall)
                Text(
                    "${TripLogic.formatTemperature(day.tempMin, unit)} / ${TripLogic.formatTemperature(day.tempMax, unit)}" +
                        " · ${"%.1f".format(day.precipitation)} mm · ${TripLogic.roundHalfUp(day.windMax)} km/h",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            RatingChip(TripLogic.rate(day))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ForecastListPreview() {
    IzletTheme {
        ForecastList(
            listOf(
                ForecastDay(1, "2026-12-12", 0, 22.0, 10.0, 0.0, 12.0, 0L),
                ForecastDay(1, "2026-12-13", 63, 20.0, 12.0, 5.0, 5.0, 0L),
                ForecastDay(1, "2026-12-14", 95, 24.0, 15.0, 0.0, 10.0, 0L),
            ),
            TempUnit.C,
        )
    }
}
