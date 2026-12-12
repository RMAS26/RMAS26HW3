package ba.rmas.novcanik

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import ba.rmas.novcanik.data.AuthRepository
import ba.rmas.novcanik.data.ExpenseRepository
import ba.rmas.novcanik.data.RatesRepository
import ba.rmas.novcanik.data.SettingsRepository
import ba.rmas.novcanik.data.local.AppDatabase
import ba.rmas.novcanik.data.remote.Network
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "postavke")

/**
 * Ručno povezivanje zavisnosti (bez Hilta). Jedna instanca po aplikaciji, živi u [RmasApp].
 */
class AppContainer(context: Context) {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val database: AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "novcanik.db").build()

    val authRepository = AuthRepository(FirebaseAuth.getInstance())

    val expenseRepository = ExpenseRepository(FirebaseFirestore.getInstance())

    val ratesRepository = RatesRepository(Network.ratesApi, database.ratesDao())

    val settingsRepository = SettingsRepository(context.dataStore, appScope)
}
