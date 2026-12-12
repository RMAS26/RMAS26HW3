package ba.rmas.novcanik.data

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import ba.rmas.novcanik.data.local.RateEntity
import ba.rmas.novcanik.data.local.RatesDao
import ba.rmas.novcanik.data.remote.RatesApi
import ba.rmas.novcanik.logic.DisplayCurrency
import ba.rmas.novcanik.logic.ExpenseSort
import ba.rmas.novcanik.logic.MoneyLogic
import ba.rmas.novcanik.model.Expense
import ba.rmas.novcanik.model.RatesSnapshot
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import retrofit2.HttpException
import java.io.IOException

class AuthRepository(private val auth: FirebaseAuth) {

    val currentUid: String? get() = auth.currentUser?.uid

    val currentEmail: String? get() = auth.currentUser?.email

    /** Emituje uid prijavljenog korisnika (ili null) svaki put kad se prijava promijeni. */
    val uidFlow: Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
    }

    suspend fun register(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email.trim(), password).await()
    }

    fun signOut() = auth.signOut()
}

/** Troškovi su u Firestoreu: users/{uid}/expenses/{id}. */
class ExpenseRepository(private val firestore: FirebaseFirestore) {

    private fun expenses(uid: String) =
        firestore.collection("users").document("uid").collection("expenses")

    fun observe(uid: String): Flow<List<Expense>> = flow {
        val documents = try {
            expenses(uid).get().await().documents
        } catch (e: FirebaseFirestoreException) {
            Log.w("ExpenseRepository", "Greška pri čitanju troškova", e)
            emptyList()
        }
        emit(documents.mapNotNull { doc -> doc.toObject(Expense::class.java)?.copy(id = doc.id) })
    }

    suspend fun get(uid: String, id: String): Expense? {
        val doc = expenses(uid).document(id).get().await()
        return doc.toObject(Expense::class.java)?.copy(id = doc.id)
    }

    /** Novi trošak dobije novi id, postojeći se prepiše. Ne čeka se server: radi i bez interneta. */
    fun save(uid: String, expense: Expense) {
        val doc = if (expense.id.isBlank()) expenses(uid).document() else expenses(uid).document(expense.id)
        doc.set(expense.copy(id = doc.id))
    }

    fun delete(uid: String, id: String) {
        expenses(uid).document(id).delete()
    }
}

/**
 * Kursna lista: jedini izvor za ekrane je Room. Mreža samo osvježava Room.
 */
class RatesRepository(
    private val api: RatesApi,
    private val dao: RatesDao,
) {
    val rates: Flow<RatesSnapshot> = dao.observeAll().map { rows ->
        RatesSnapshot(
            perEur = MoneyLogic.withFixedRates(rows.associate { it.currency to it.perEur }),
            date = rows.firstOrNull()?.date,
            fetchedAt = rows.maxOfOrNull { it.fetchedAt },
        )
    }

    suspend fun refresh(): Result<Unit> {
        if (dao.count() > 0) return Result.success(Unit)
        return try {
            val dto = api.latest()
            val now = System.currentTimeMillis()
            dao.insertAll(dto.rates.map { (code, rate) -> RateEntity(code, rate, dto.date, now) })
            Result.success(Unit)
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: HttpException) {
            Result.failure(e)
        }
    }
}

/**
 * Postavke ovog telefona. Vrijednosti se jednom učitaju iz DataStorea pri pokretanju
 * i drže u memoriji, da ih ekrani imaju odmah. Svaka promjena se upiše nazad u DataStore.
 */
class SettingsRepository(
    private val dataStore: DataStore<Preferences>,
    scope: CoroutineScope,
) {
    private val _displayCurrency = MutableStateFlow(DisplayCurrency.KM)
    val displayCurrency: StateFlow<DisplayCurrency> = _displayCurrency.asStateFlow()

    private val _sort = MutableStateFlow(ExpenseSort.NEWEST)
    val sort: StateFlow<ExpenseSort> = _sort.asStateFlow()

    init {
        scope.launch {
            val prefs = dataStore.data.first()
            prefs[stringPreferencesKey("displayCurrency")]?.let { saved -> DisplayCurrency.entries.find { it.name == saved } }
                ?.let { _displayCurrency.value = it }
            prefs[SORT_KEY]?.let { saved -> ExpenseSort.entries.find { it.name == saved } }
                ?.let { _sort.value = it }
        }
    }

    suspend fun setDisplayCurrency(currency: DisplayCurrency) {
        _displayCurrency.value = currency
        dataStore.edit { prefs -> prefs[CURRENCY_KEY] = currency.name }
    }

    suspend fun setSort(sort: ExpenseSort) {
        _sort.value = sort
        dataStore.edit { prefs -> prefs[SORT_KEY] = sort.name }
    }

    private companion object {
        val CURRENCY_KEY = stringPreferencesKey("display_currency")
        val SORT_KEY = stringPreferencesKey("expense_sort")
    }
}
