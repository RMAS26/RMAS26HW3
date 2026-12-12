package ba.rmas.novcanik.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import ba.rmas.novcanik.RmasApp
import ba.rmas.novcanik.ui.edit.ExpenseEditScreen
import ba.rmas.novcanik.ui.expenses.ExpensesScreen
import ba.rmas.novcanik.ui.login.LoginScreen
import ba.rmas.novcanik.ui.rates.RatesScreen
import ba.rmas.novcanik.ui.settings.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable object LoginRoute
@Serializable object ExpensesRoute
@Serializable object RatesRoute
@Serializable object SettingsRoute

/** [id] je null za novi trošak. */
@Serializable data class EditRoute(val id: String? = null)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val container = (LocalContext.current.applicationContext as RmasApp).container
    val start: Any = if (container.authRepository.currentUid != null) ExpensesRoute else LoginRoute

    NavHost(navController = navController, startDestination = start) {
        composable<LoginRoute> {
            LoginScreen(
                onLoggedIn = {
                    navController.navigate(ExpensesRoute) { popUpTo(LoginRoute) { inclusive = true } }
                },
            )
        }
        composable<ExpensesRoute> {
            ExpensesScreen(
                onAdd = { navController.navigate(EditRoute()) },
                onOpen = { expense -> navController.navigate(EditRoute(expense.id)) },
                onOpenRates = { navController.navigate(RatesRoute) },
                onOpenSettings = { navController.navigate(SettingsRoute) },
            )
        }
        composable<EditRoute> { entry ->
            ExpenseEditScreen(
                expenseId = entry.toRoute<EditRoute>().id,
                onDone = { navController.popBackStack() },
            )
        }
        composable<RatesRoute> {
            RatesScreen(onBack = { navController.popBackStack() })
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
