package ba.rmas.novcanik.ui.rates

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.rmas.novcanik.data.RatesRepository
import ba.rmas.novcanik.logic.KM_PER_EUR
import ba.rmas.novcanik.logic.MoneyLogic
import ba.rmas.novcanik.logic.SUPPORTED_CURRENCIES
import ba.rmas.novcanik.model.RatesSnapshot
import ba.rmas.novcanik.ui.AppViewModelProvider
import ba.rmas.novcanik.ui.common.NovcanikTheme
import ba.rmas.novcanik.ui.common.OfflineBanner
import ba.rmas.novcanik.ui.common.formatTimestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RatesUiState(
    val rates: RatesSnapshot? = null,
    val refreshing: Boolean = false,
    val offline: Boolean = false,
)

private data class Flags(val refreshing: Boolean = false, val offline: Boolean = false)

class RatesViewModel(private val ratesRepository: RatesRepository) : ViewModel() {
    private val flags = MutableStateFlow(Flags())

    val uiState: StateFlow<RatesUiState> = combine(ratesRepository.rates, flags) { r, f ->
        RatesUiState(r, f.refreshing, f.offline)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RatesUiState())

    fun refresh() {
        if (flags.value.refreshing) return
        flags.update { it.copy(refreshing = true) }
        viewModelScope.launch {
            val ok = ratesRepository.refresh().isSuccess
            flags.update { Flags(refreshing = false, offline = !ok) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RatesViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Kursna lista") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Nazad") } },
                actions = {
                    TextButton(onClick = viewModel::refresh, enabled = !state.refreshing) { Text("Osvježi") }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (state.refreshing) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (state.offline) {
                OfflineBanner(
                    state.rates?.date?.let { "Nema interneta – kurs od ${MoneyLogic.formatDateLong(it)}" }
                        ?: "Nema interneta – kursna lista nije preuzeta"
                )
            }
            state.rates?.let { RatesContent(it) }
        }
    }
}

@Composable
fun RatesContent(rates: RatesSnapshot, modifier: Modifier = Modifier) {
    Column(modifier.padding(16.dp)) {
        Text(
            rates.date?.let { "Kurs ECB na dan ${MoneyLogic.formatDateLong(it)}" } ?: "Kursna lista još nije preuzeta",
            style = MaterialTheme.typography.titleMedium,
        )
        rates.fetchedAt?.let { Text("Osvježeno: ${formatTimestamp(it)}", style = MaterialTheme.typography.bodySmall) }
        Text(
            "KM nije na listi ECB-a: 1 EUR = $KM_PER_EUR KM (fiksni kurs).",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        LazyColumn {
            items(SUPPORTED_CURRENCIES.filter { it != "EUR" }) { code ->
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                    Text("1 EUR", Modifier.weight(1f))
                    Text(rates.perEur[code]?.let { "%.4f %s".format(it, code) } ?: "– $code")
                }
                HorizontalDivider()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RatesPreview() {
    NovcanikTheme {
        RatesContent(RatesSnapshot(MoneyLogic.withFixedRates(mapOf("HUF" to 410.0, "USD" to 1.05)), "2026-12-08", 0L))
    }
}
