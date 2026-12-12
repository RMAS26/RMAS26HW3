package ba.rmas.izlet.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import ba.rmas.izlet.logic.PlaceSort
import ba.rmas.izlet.logic.TempUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Postavke ovog telefona. Vrijednosti se jednom učitaju iz DataStorea pri pokretanju
 * i drže u memoriji, da ih ekrani imaju odmah. Svaka promjena se upiše nazad u DataStore.
 */
class SettingsRepository(
    private val dataStore: DataStore<Preferences>,
    scope: CoroutineScope,
) {
    private val _unit = MutableStateFlow(TempUnit.C)
    val unit: StateFlow<TempUnit> = _unit.asStateFlow()

    private val _sort = MutableStateFlow(PlaceSort.NAME)
    val sort: StateFlow<PlaceSort> = _sort.asStateFlow()

    init {
        scope.launch {
            val prefs = dataStore.data.first()
            prefs[stringPreferencesKey("temperature_unit")]?.let { saved -> TempUnit.entries.find { it.name == saved } }?.let { _unit.value = it }
            prefs[SORT_KEY]?.let { saved -> PlaceSort.entries.find { it.name == saved } }?.let { _sort.value = it }
        }
    }

    suspend fun setUnit(unit: TempUnit) {
        _unit.value = unit
        dataStore.edit { prefs -> prefs[UNIT_KEY] = unit.name }
    }

    suspend fun setSort(sort: PlaceSort) {
        _sort.value = sort
        dataStore.edit { prefs -> prefs[SORT_KEY] = sort.name }
    }

    private companion object {
        val UNIT_KEY = stringPreferencesKey("temp_unit")
        val SORT_KEY = stringPreferencesKey("place_sort")
    }
}
