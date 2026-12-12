package ba.rmas.novcanik.ui.expenses

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.rmas.novcanik.data.AuthRepository
import ba.rmas.novcanik.data.ExpenseRepository
import ba.rmas.novcanik.data.RatesRepository
import ba.rmas.novcanik.data.SettingsRepository
import ba.rmas.novcanik.logic.Category
import ba.rmas.novcanik.logic.MoneyLogic
import ba.rmas.novcanik.logic.Totals
import ba.rmas.novcanik.model.Expense
import ba.rmas.novcanik.model.RatesSnapshot
import ba.rmas.novcanik.ui.AppViewModelProvider
import ba.rmas.novcanik.ui.common.NovcanikTheme
import ba.rmas.novcanik.ui.common.OfflineBanner
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExpenseRow(val expense: Expense, val converted: Int?)

data class ExpensesUiState(
    val loaded: Boolean = false,
    val rows: List<ExpenseRow> = emptyList(),
    val totals: Totals = Totals(0, emptyMap()),
    val displayCurrency: String = "KM",
    val ratesDate: String? = null,
    val offline: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class ExpensesViewModel(
    auth: AuthRepository,
    expenseRepository: ExpenseRepository,
    private val ratesRepository: RatesRepository,
    settings: SettingsRepository,
) : ViewModel() {

    private val offline = MutableStateFlow(false)

    // Lista ostaje "živa" dok god postoji ViewModel (i dok je otvoren ekran za uređivanje).
    private val expenses: StateFlow<List<Expense>?> = auth.uidFlow
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else expenseRepository.observe(uid) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val uiState: StateFlow<ExpensesUiState> = combine(
        expenses,
        ratesRepository.rates,
        settings.displayCurrency,
        settings.sort,
        offline,
    ) { loadedList, rates, currency, sort, isOffline ->
        val list = loadedList.orEmpty()
        val target = currency.code
        val sorted = MoneyLogic.sortExpenses(list, sort, target, rates.perEur)
        ExpensesUiState(
            loaded = loadedList != null,
            rows = sorted.map { ExpenseRow(it, MoneyLogic.convert(it.amountMinor, it.currency, target, rates.perEur)) },
            totals = MoneyLogic.totals(list, target, rates.perEur),
            displayCurrency = target,
            ratesDate = rates.date,
            offline = isOffline,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpensesUiState())

    init {
        viewModelScope.launch { offline.value = ratesRepository.refresh().isFailure }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(
    onAdd: () -> Unit,
    onOpen: (Expense) -> Unit,
    onOpenRates: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExpensesViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Troškovi") },
                actions = {
                    TextButton(onClick = onOpenRates) { Text("Kurs") }
                    TextButton(onClick = onOpenSettings) { Text("Postavke") }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Text("+", style = MaterialTheme.typography.headlineSmall) }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (state.offline) {
                OfflineBanner(
                    state.ratesDate?.let { "Nema interneta – kurs od ${MoneyLogic.formatDateLong(it)}" }
                        ?: "Nema interneta – kursna lista nije preuzeta"
                )
            }
            if (!state.loaded) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                TotalsCard(state.totals, state.displayCurrency, Modifier.padding(12.dp))
                if (state.rows.isEmpty()) {
                    Text("Još nema troškova. Dodajte prvi dugmetom +.", Modifier.padding(24.dp))
                } else {
                    ExpenseList(state.rows, state.displayCurrency, onOpen)
                }
            }
        }
    }
}

@Composable
fun TotalsCard(totals: Totals, currency: String, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Ukupno", style = MaterialTheme.typography.labelLarge)
            Text(
                text = totals.total?.let { MoneyLogic.format(it, currency) } ?: "Za preračunavanje treba kursna lista",
                style = if (totals.total != null) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
            )
            totals.byCategory.forEach { (category, amount) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(category.label)
                    Text(MoneyLogic.format(amount, currency))
                }
            }
        }
    }
}

@Composable
fun ExpenseList(rows: List<ExpenseRow>, currency: String, onOpen: (Expense) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(rows, key = { it.expense.id }) { row ->
            ExpenseCard(row, currency, onClick = { onOpen(row.expense) })
        }
    }
}

@Composable
fun ExpenseCard(row: ExpenseRow, currency: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val e = row.expense
    Card(modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(e.description, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${MoneyLogic.formatDateShort(e.date)} · ${MoneyLogic.categoryOf(e).label}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(row.converted?.let { MoneyLogic.format(it, currency) } ?: "–", style = MaterialTheme.typography.titleMedium)
                if (e.currency != currency) {
                    Text(MoneyLogic.format(e.amountMinor, e.currency), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

private val previewRates = RatesSnapshot(MoneyLogic.withFixedRates(mapOf("HUF" to 410.0)), "2026-12-08", 0L)

@Preview(showBackground = true)
@Composable
private fun ExpensesPreview() {
    val list = listOf(
        Expense("1", "Hostel, Budimpešta", 3850000, "HUF", Category.LODGING.name, "2026-07-03"),
        Expense("2", "Gorivo, Sarajevo", 6000, "KM", Category.TRANSPORT.name, "2026-07-01"),
    )
    NovcanikTheme {
        Column {
            TotalsCard(MoneyLogic.totals(list, "KM", previewRates.perEur), "KM")
            ExpenseList(list.map { ExpenseRow(it, MoneyLogic.convert(it.amountMinor, it.currency, "KM", previewRates.perEur)) }, "KM", onOpen = {})
        }
    }
}
