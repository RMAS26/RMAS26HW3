package ba.rmas.izlet.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ba.rmas.izlet.RmasApp
import ba.rmas.izlet.ui.add.AddPlaceScreen
import ba.rmas.izlet.ui.detail.DetailScreen
import ba.rmas.izlet.ui.login.LoginScreen
import ba.rmas.izlet.ui.places.PlacesScreen
import ba.rmas.izlet.ui.places.PlacesViewModel
import ba.rmas.izlet.ui.settings.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable object LoginRoute
@Serializable object PlacesRoute
@Serializable object AddPlaceRoute
@Serializable object SettingsRoute
@Serializable data class DetailRoute(
    val id: Long,
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val container = (LocalContext.current.applicationContext as RmasApp).container
    val start: Any = if (container.authRepository.currentUid != null) PlacesRoute else LoginRoute

    // Lista mjesta i ekran za dodavanje dijele isti PlacesViewModel, vezan za aktivnost.
    val activityOwner = checkNotNull(LocalViewModelStoreOwner.current)

    NavHost(navController = navController, startDestination = start) {
        composable<LoginRoute> {
            LoginScreen(
                onLoggedIn = {
                    navController.navigate(PlacesRoute) { popUpTo(LoginRoute) { inclusive = true } }
                },
            )
        }
        composable<PlacesRoute> {
            val placesViewModel: PlacesViewModel =
                viewModel(viewModelStoreOwner = activityOwner, factory = AppViewModelProvider.Factory)
            PlacesScreen(
                viewModel = placesViewModel,
                onAddPlace = { navController.navigate(AddPlaceRoute) },
                onOpenPlace = { place ->
                    navController.navigate(
                        DetailRoute(place.id, place.name, place.region, place.latitude, place.longitude)
                    )
                },
                onOpenSettings = { navController.navigate(SettingsRoute) },
            )
        }
        composable<AddPlaceRoute> {
            val placesViewModel: PlacesViewModel =
                viewModel(viewModelStoreOwner = activityOwner, factory = AppViewModelProvider.Factory)
            AddPlaceScreen(
                onPlacePicked = { place ->
                    placesViewModel.addPlace(place)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable<DetailRoute> {
            DetailScreen(onBack = { navController.popBackStack() })
        }
        composable<SettingsRoute> {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(LoginRoute) { popUpTo(0) { inclusive = true } }
                },
            )
        }
    }
}
