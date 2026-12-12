package ba.rmas.novcanik.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ba.rmas.novcanik.RmasApp
import ba.rmas.novcanik.ui.expenses.ExpensesViewModel
import ba.rmas.novcanik.ui.login.LoginViewModel
import ba.rmas.novcanik.ui.rates.RatesViewModel
import ba.rmas.novcanik.ui.settings.SettingsViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(app().container.authRepository) }
        initializer {
            val c = app().container
            ExpensesViewModel(c.authRepository, c.expenseRepository, c.ratesRepository, c.settingsRepository)
        }
        initializer { RatesViewModel(app().container.ratesRepository) }
        initializer {
            val c = app().container
            SettingsViewModel(c.authRepository, c.settingsRepository)
        }
    }
}

fun CreationExtras.app(): RmasApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as RmasApp
