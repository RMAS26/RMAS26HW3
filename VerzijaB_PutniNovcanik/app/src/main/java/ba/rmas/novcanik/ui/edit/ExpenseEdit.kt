package ba.rmas.novcanik.ui.edit

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import ba.rmas.novcanik.data.AuthRepository
import ba.rmas.novcanik.data.ExpenseRepository
import ba.rmas.novcanik.data.RatesRepository
import ba.rmas.novcanik.data.SettingsRepository
import ba.rmas.novcanik.logic.AmountInput
import ba.rmas.novcanik.logic.Category
import ba.rmas.novcanik.logic.MoneyLogic
import ba.rmas.novcanik.logic.SUPPORTED_CURRENCIES
import ba.rmas.novcanik.model.Expense
import ba.rmas.novcanik.RmasApp
import ba.rmas.novcanik.ui.common.NovcanikTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class ExpenseForm(
    val description: String = "",
    val amountText: String = "",
    val currency: String = "EUR",
    val category: Category = Category.FOOD,
    val dateText: String = LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
    val isNew: Boolean = true,
    val createdAt: Long = 0,
    val done: Boolean = false,
) {
    val amount: AmountInput get() = MoneyLogic.parseAmount(amountText)
    val isoDate: String? get() = MoneyLogic.parseDate(dateText)
    val canSave: Boolean get() = description.isNotBlank() && amount is AmountInput.Valid && isoDate != null
}

class ExpenseEditViewModel(
    private val expenseId: String?,
    private val auth: AuthRepository,
    private val expenseRepository: ExpenseRepository,
    ratesRepository: RatesRepository,
    settings: SettingsRepository,
) : ViewModel() {

    private val _form = MutableStateFlow(ExpenseForm(isNew = expenseId == null))
    val form: StateFlow<ExpenseForm> = _form.asStateFlow()

    /** Uživo preračunat iznos, npr. "≈ 183,66 KM". */
    val preview: StateFlow<String?> = combine(_form, ratesRepository.rates, settings.displayCurrency) { f, rates, currency ->
        val amount = f.amount as? AmountInput.Valid ?: return@combine null
        if (f.currency == currency.code) return@combine null
        MoneyLogic.convert(amount.minor, f.currency, currency.code, rates.perEur)
            ?.let { "≈ ${MoneyLogic.format(it, currency.code)}" }
            ?: "Nema kursa za ${f.currency}"
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        val uid = auth.currentUid
        if (expenseId != null && uid != null) {
            viewModelScope.launch {
                val e = runCatching { expenseRepository.get(uid, expenseId) }.getOrNull() ?: return@launch
                _form.update {
                    it.copy(
                        description = e.description,
                        amountText = MoneyLogic.toInput(e.amountMinor),
                        currency = e.currency,
                        category = MoneyLogic.categoryOf(e),
                        dateText = MoneyLogic.formatDateLong(e.date),
                        createdAt = e.createdAt,
                    )
                }
            }
        }
    }

    fun onDescriptionChange(v: String) = _form.update { it.copy(description = v) }
    fun onAmountChange(v: String) = _form.update { it.copy(amountText = v) }
    fun onCurrencyChange(v: String) = _form.update { it.copy(currency = v) }
    fun onCategoryChange(v: Category) = _form.update { it.copy(category = v) }
    fun onDateChange(v: String) = _form.update { it.copy(dateText = v) }

    fun save() {
        val f = _form.value
        val uid = auth.currentUid ?: return
        val amount = f.amount as? AmountInput.Valid ?: return
        val date = f.isoDate ?: return
        if (f.description.isBlank()) return
        expenseRepository.save(
            uid,
            Expense(
                id = expenseId.orEmpty(),
                description = f.description.trim(),
                amountMinor = amount.minor,
                currency = f.currency,
                category = f.category.name,
                date = date,
                createdAt = if (f.createdAt > 0) f.createdAt else System.currentTimeMillis(),
            ),
        )
        _form.update { it.copy(done = true) }
    }

    fun delete() {
        val uid = auth.currentUid ?: return
        expenseId?.let { expenseRepository.delete(uid, it) }
        _form.update { it.copy(done = true) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseEditScreen(
    expenseId: String?,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = (LocalContext.current.applicationContext as RmasApp).container
    val viewModel = remember(expenseId) {
        ExpenseEditViewModel(
            expenseId,
            container.authRepository,
            container.expenseRepository,
            container.ratesRepository,
            container.settingsRepository,
        )
    }
    val form by viewModel.form.collectAsStateWithLifecycle()
    val preview by viewModel.preview.collectAsStateWithLifecycle()
    LaunchedEffect(form.done) {
        if (form.done) onDone()
    }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(if (form.isNew) "Novi trošak" else "Uredi trošak") },
                navigationIcon = { TextButton(onClick = onDone) { Text("Nazad") } },
            )
        },
    ) { padding ->
        ExpenseFormContent(
            form = form,
            preview = preview,
            onDescriptionChange = viewModel::onDescriptionChange,
            onAmountChange = viewModel::onAmountChange,
            onCurrencyChange = viewModel::onCurrencyChange,
            onCategoryChange = viewModel::onCategoryChange,
            onDateChange = viewModel::onDateChange,
            onSave = viewModel::save,
            onDelete = viewModel::delete,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
fun ExpenseFormContent(
    form: ExpenseForm,
    preview: String?,
    onDescriptionChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onCategoryChange: (Category) -> Unit,
    onDateChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val amountError = (form.amount as? AmountInput.Invalid)?.takeIf { form.amountText.isNotEmpty() }?.message
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    ) {
        OutlinedTextField(
            value = form.description,
            onValueChange = onDescriptionChange,
            label = { Text("Opis") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = form.amountText,
            onValueChange = onAmountChange,
            label = { Text("Iznos") },
            singleLine = true,
            isError = amountError != null,
            supportingText = { Text(amountError ?: preview ?: "") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
        )
        Text("Valuta", style = MaterialTheme.typography.titleSmall)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SUPPORTED_CURRENCIES.forEach { code ->
                FilterChip(selected = form.currency == code, onClick = { onCurrencyChange(code) }, label = { Text(code) })
            }
        }
        Text("Kategorija", style = MaterialTheme.typography.titleSmall)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Category.entries.forEach { c ->
                FilterChip(selected = form.category == c, onClick = { onCategoryChange(c) }, label = { Text(c.label) })
            }
        }
        OutlinedTextField(
            value = form.dateText,
            onValueChange = onDateChange,
            label = { Text("Datum (dd.mm.gggg)") },
            singleLine = true,
            isError = form.isoDate == null,
            supportingText = { if (form.isoDate == null) Text("Neispravan datum") },
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onSave, enabled = form.canSave) { Text("Spremi") }
            if (!form.isNew) OutlinedButton(onClick = onDelete) { Text("Obriši") }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpenseFormPreview() {
    NovcanikTheme {
        ExpenseFormContent(
            form = ExpenseForm(description = "Hostel, Budimpešta", amountText = "38500", currency = "HUF", category = Category.LODGING),
            preview = "≈ 183,66 KM",
            onDescriptionChange = {}, onAmountChange = {}, onCurrencyChange = {}, onCategoryChange = {},
            onDateChange = {}, onSave = {}, onDelete = {},
        )
    }
}
