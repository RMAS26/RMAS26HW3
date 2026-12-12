package ba.rmas.novcanik.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.rmas.novcanik.data.AuthRepository
import ba.rmas.novcanik.data.SettingsRepository
import ba.rmas.novcanik.logic.DisplayCurrency
import ba.rmas.novcanik.logic.ExpenseSort
import ba.rmas.novcanik.ui.AppViewModelProvider
import ba.rmas.novcanik.ui.common.NovcanikTheme
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val auth: AuthRepository,
    private val settings: SettingsRepository,
) : ViewModel() {
    val displayCurrency = settings.displayCurrency
    val sort = settings.sort
    val email: String = auth.currentEmail.orEmpty()

    fun setDisplayCurrency(c: DisplayCurrency) {
        viewModelScope.launch { settings.setDisplayCurrency(c) }
    }

    fun setSort(s: ExpenseSort) {
        viewModelScope.launch { settings.setSort(s) }
    }

    fun signOut() = auth.signOut()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val currency by viewModel.displayCurrency.collectAsStateWithLifecycle()
    val sort by viewModel.sort.collectAsStateWithLifecycle()
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Postavke") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Nazad") } },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            SettingsContent(currency, sort, viewModel::setDisplayCurrency, viewModel::setSort)
            HorizontalDivider(Modifier.padding(vertical = 16.dp))
            Text("Prijavljeni ste kao ${viewModel.email}", style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = {
                    viewModel.signOut()
                    onLoggedOut()
                },
                modifier = Modifier.padding(top = 12.dp),
            ) { Text("Odjava") }
        }
    }
}

@Composable
fun SettingsContent(
    currency: DisplayCurrency,
    sort: ExpenseSort,
    onCurrencyChange: (DisplayCurrency) -> Unit,
    onSortChange: (ExpenseSort) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text("Valuta prikaza", style = MaterialTheme.typography.titleMedium)
        DisplayCurrency.entries.forEach { option ->
            RadioRow(option.code, option == currency, onClick = { onCurrencyChange(option) })
        }
        Text("Sortiranje liste", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
        ExpenseSort.entries.forEach { option ->
            RadioRow(option.label, option == sort, onClick = { onSortChange(option) })
        }
    }
}

@Composable
fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().selectable(selected = selected, onClick = onClick),
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label)
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsContentPreview() {
    NovcanikTheme { SettingsContent(DisplayCurrency.EUR, ExpenseSort.LARGEST, {}, {}) }
}
