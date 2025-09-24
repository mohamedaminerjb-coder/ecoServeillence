package com.ecosurveillance.sync

import android.content.Context
import com.ecosurveillance.data.local.EcoDatabase
import com.ecosurveillance.data.local.entity.Espece
import com.ecosurveillance.data.local.entity.Habitat
import com.ecosurveillance.data.local.entity.Observation
import com.google.firebase.Firebase
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Date

class FirestoreSyncManager(private val context: Context) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val localDb = EcoDatabase.getInstance(context)

    private var regEspeces: ListenerRegistration? = null
    private var regHabitats: ListenerRegistration? = null
    private var regObservations: ListenerRegistration? = null

    fun start(): Boolean {
        return try {
            val fs = Firebase.firestore
            // Remote -> Local snapshot listeners
            regEspeces = fs.collection("especes").addSnapshotListener { snaps, _ ->
                if (snaps == null) return@addSnapshotListener
                scope.launch {
                    snaps.documents.mapNotNull { doc ->
                        val id = doc.getLong("id") ?: return@mapNotNull null
                        Espece(
                            id = id,
                            nom = doc.getString("nom") ?: return@mapNotNull null,
                            statutConservation = doc.getString("statutConservation"),
                            populationEstimee = doc.getLong("populationEstimee")?.toInt(),
                            tempMin = (doc.getDouble("tempMin") ?: 0.0).toFloat(),
                            tempMax = (doc.getDouble("tempMax") ?: 0.0).toFloat(),
                            humiditeMin = (doc.getDouble("humiditeMin") ?: Double.NaN).toFloat().let { if (it.isNaN()) null else it },
                            humiditeMax = (doc.getDouble("humiditeMax") ?: Double.NaN).toFloat().let { if (it.isNaN()) null else it },
                            ownerUserId = doc.getString("ownerUserId") ?: "",
                            createdAtMillis = doc.getLong("createdAtMillis") ?: System.currentTimeMillis()
                        )
                    }.forEach { localDb.especeDao().upsert(it) }
                }
            }

            regHabitats = fs.collection("habitats").addSnapshotListener { snaps, _ ->
                if (snaps == null) return@addSnapshotListener
                scope.launch {
                    snaps.documents.mapNotNull { doc ->
                        val id = doc.getLong("id") ?: return@mapNotNull null
                        Habitat(
                            id = id,
                            especeId = doc.getLong("especeId") ?: return@mapNotNull null,
                            latitude = doc.getDouble("latitude"),
                            longitude = doc.getDouble("longitude"),
                            adresse = doc.getString("adresse")
                        )
                    }.forEach { localDb.habitatDao().upsert(it) }
                }
            }

            regObservations = fs.collection("observations").addSnapshotListener { snaps, _ ->
                if (snaps == null) return@addSnapshotListener
                scope.launch {
                    snaps.documents.mapNotNull { doc ->
                        val id = doc.getLong("id") ?: return@mapNotNull null
                        Observation(
                            id = id,
                            especeId = doc.getLong("especeId") ?: return@mapNotNull null,
                            date = doc.getLong("date") ?: 0L,
                            temperature = (doc.getDouble("temperature") ?: Double.NaN).toFloat().let { if (it.isNaN()) null else it },
                            humidite = (doc.getDouble("humidite") ?: Double.NaN).toFloat().let { if (it.isNaN()) null else it }
                        )
                    }.forEach { localDb.observationDao().upsert(it) }
                }
            }
            true
        } catch (_: Exception) {
            stop()
            false
        }
    }

    fun stop() {
        regEspeces?.remove(); regEspeces = null
        regHabitats?.remove(); regHabitats = null
        regObservations?.remove(); regObservations = null
    }
}


