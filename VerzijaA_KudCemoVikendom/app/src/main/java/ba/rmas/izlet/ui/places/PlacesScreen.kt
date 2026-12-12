package ba.rmas.izlet.ui.places

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ba.rmas.izlet.logic.DayRating
import ba.rmas.izlet.logic.PlaceSummary
import ba.rmas.izlet.logic.TempUnit
import ba.rmas.izlet.logic.TripLogic
import ba.rmas.izlet.model.ForecastDay
import ba.rmas.izlet.model.Place
import ba.rmas.izlet.ui.common.IzletTheme
import ba.rmas.izlet.ui.common.OfflineBanner
import ba.rmas.izlet.ui.common.RatingChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacesScreen(
    viewModel: PlacesViewModel,
    onAddPlace: () -> Unit,
    onOpenPlace: (Place) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Moja mjesta") },
                actions = {
                    TextButton(onClick = viewModel::refreshAll, enabled = !state.refreshing) { Text("Osvježi") }
                    TextButton(onClick = onOpenSettings) { Text("Postavke") }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddPlace) { Text("+", style = MaterialTheme.typography.headlineSmall) }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (state.refreshing) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (state.offline) OfflineBanner(state.items.mapNotNull { it.fetchedAt }.maxOrNull())
            when {
                !state.loaded -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.items.isEmpty() -> Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("Još nemate mjesta. Dodajte prvo dugmetom +.")
                }
                else -> PlaceList(
                    items = state.items,
                    unit = state.unit,
                    onOpenPlace = onOpenPlace,
                    onDelete = viewModel::deletePlace,
                )
            }
        }
    }
}

@Composable
fun PlaceList(
    items: List<PlaceSummary>,
    unit: TempUnit,
    onOpenPlace: (Place) -> Unit,
    onDelete: (Place) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        items(items, key = { it.place.id }) { item ->
            PlaceCard(item, unit, onClick = { onOpenPlace(item.place) }, onDelete = { onDelete(item.place) })
        }
    }
}

@Composable
fun PlaceCard(
    item: PlaceSummary,
    unit: TempUnit,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = item.today?.let { TripLogic.weatherIcon(it.weatherCode) } ?: "–",
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.place.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    listOf(item.place.region, item.place.country).filter { it.isNotBlank() }.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(item.recommendation ?: "Nema prognoze", style = MaterialTheme.typography.bodyMedium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.today?.let { TripLogic.formatTemperature(it.tempMax, unit) } ?: "–",
                    style = MaterialTheme.typography.titleLarge,
                )
                item.todayRating?.let { RatingChip(it) }
                TextButton(onClick = onDelete) { Text("Obriši") }
            }
        }
    }
}

private val previewItems = listOf(
    PlaceSummary(
        Place(1, "Neum", "Federacija BiH", "Bosna i Hercegovina", 42.92, 17.61),
        ForecastDay(1, "2026-12-12", 1, 14.6, 8.0, 0.0, 12.0, 0L),
        DayRating.GOOD, "Najbolji dan: subota", 0L,
    ),
    PlaceSummary(Place(2, "Prokoško jezero", "Federacija BiH", "Bosna i Hercegovina"), null, null, null, null),
)

@Preview(showBackground = true)
@Composable
private fun PlaceListPreview() {
    IzletTheme { PlaceList(previewItems, TempUnit.C, onOpenPlace = {}, onDelete = {}) }
}
