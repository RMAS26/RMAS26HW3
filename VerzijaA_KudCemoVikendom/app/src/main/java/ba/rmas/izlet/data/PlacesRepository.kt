package ba.rmas.izlet.data

import android.util.Log
import ba.rmas.izlet.model.Place
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** Moja mjesta su u Firestoreu: users/{uid}/places/{id}. */
class PlacesRepository(private val firestore: FirebaseFirestore) {

    private fun places(uid: String) =
        firestore.collection("users").document(uid).collection("places")

    fun observePlaces(uid: String): Flow<List<Place>> = callbackFlow {
        val registration = places(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w("PlacesRepository", "Greška pri čitanju mjesta", error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toObjects(Place::class.java).orEmpty())
        }
        awaitClose { registration.remove() }
    }

    /** Ne čeka se odgovor servera: Firestore odmah javi promjenu listeneru, i bez interneta. */
    fun add(uid: String, place: Place) {
        places(uid).document(place.id.toString()).set(place)
    }

    fun delete(uid: String, placeId: Long) {
        places(uid).document(placeId.toString()).delete()
    }
}
