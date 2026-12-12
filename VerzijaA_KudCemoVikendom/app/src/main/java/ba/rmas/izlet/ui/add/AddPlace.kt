package ba.rmas.izlet.ui.add

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.rmas.izlet.data.PlaceSearchRepository
import ba.rmas.izlet.model.Place
import ba.rmas.izlet.ui.AppViewModelProvider
import ba.rmas.izlet.ui.common.IzletTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddPlaceUiState(
    val query: String = "",
    val loading: Boolean = false,
    val results: List<Place> = emptyList(),
    val error: String? = null,
)

class AddPlaceViewModel(private val search: PlaceSearchRepository) : ViewModel() {
    private val _state = MutableStateFlow(AddPlaceUiState())
    val state = _state.asStateFlow()
    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            if (query.trim().length < 2) {
                _state.update { it.copy(results = emptyList(), loading = false, error = null) }
                return@launch
            }
            _state.update { it.copy(loading = true, error = null) }
            search.search(query)
                .onSuccess { found -> _state.update { it.copy(loading = false, results = found) } }
                .onFailure { _state.update { it.copy(loading = false, error = "Pretraga ne radi bez interneta.") } }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlaceScreen(
    onPlacePicked: (Place) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddPlaceViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Dodaj mjesto") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Nazad") } },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    viewModel.onQueryChange(it)
                },
                label = { Text("Pretraži mjesto (npr. Neum)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp))
            }
            SearchResults(state.results, onPlacePicked)
        }
    }
}

@Composable
fun SearchResults(results: List<Place>, onPick: (Place) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier) {
        items(results, key = { it.id }) { place ->
            ListItem(
                headlineContent = { Text(place.name) },
                supportingContent = {
                    Text(listOf(place.region, place.country).filter { it.isNotBlank() }.joinToString(", "))
                },
                modifier = Modifier.clickable { onPick(place) },
            )
            HorizontalDivider()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchResultsPreview() {
    IzletTheme {
        SearchResults(
            listOf(
                Place(1, "Neum", "Federacija Bosne i Hercegovine", "Bosna i Hercegovina"),
                Place(2, "Neumarkt", "Bavaria", "Njemačka"),
            ),
            onPick = {},
        )
    }
}
