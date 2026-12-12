package ba.rmas.izlet

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import ba.rmas.izlet.data.AuthRepository
import ba.rmas.izlet.data.ForecastRepository
import ba.rmas.izlet.data.PlaceSearchRepository
import ba.rmas.izlet.data.PlacesRepository
import ba.rmas.izlet.data.SettingsRepository
import ba.rmas.izlet.data.local.AppDatabase
import ba.rmas.izlet.data.remote.Network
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
        Room.databaseBuilder(context, AppDatabase::class.java, "izlet.db").build()

    val authRepository = AuthRepository(FirebaseAuth.getInstance())

    val placesRepository = PlacesRepository(FirebaseFirestore.getInstance())

    val forecastRepository = ForecastRepository(Network.forecastApi, database.forecastDao())

    val placeSearchRepository = PlaceSearchRepository(Network.geoApi)

    val settingsRepository = SettingsRepository(context.dataStore, appScope)
}
