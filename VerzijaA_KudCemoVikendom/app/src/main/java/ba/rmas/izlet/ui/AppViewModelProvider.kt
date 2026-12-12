package ba.rmas.izlet.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ba.rmas.izlet.RmasApp
import ba.rmas.izlet.ui.add.AddPlaceViewModel
import ba.rmas.izlet.ui.detail.DetailViewModel
import ba.rmas.izlet.ui.login.LoginViewModel
import ba.rmas.izlet.ui.places.PlacesViewModel
import ba.rmas.izlet.ui.settings.SettingsViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(app().container.authRepository) }
        initializer {
            val c = app().container
            PlacesViewModel(c.authRepository, c.placesRepository, c.forecastRepository, c.settingsRepository)
        }
        initializer { AddPlaceViewModel(app().container.placeSearchRepository) }
        initializer {
            val c = app().container
            DetailViewModel(createSavedStateHandle(), c.forecastRepository, c.settingsRepository)
        }
        initializer {
            val c = app().container
            SettingsViewModel(c.authRepository, c.settingsRepository)
        }
    }
}

fun CreationExtras.app(): RmasApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as RmasApp
