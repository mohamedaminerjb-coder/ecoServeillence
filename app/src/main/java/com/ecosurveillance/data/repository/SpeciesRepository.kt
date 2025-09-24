package com.ecosurveillance.data.repository

import android.content.Context
import com.ecosurveillance.data.local.EcoDatabase
import com.ecosurveillance.data.local.entity.Espece
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class SpeciesRepository(context: Context, private val firestore: FirebaseFirestore?) {
    private val db = EcoDatabase.getInstance(context)
    private val especeDao = db.especeDao()

    fun observeAll() = especeDao.observeAll()

    suspend fun getById(id: Long): Espece? = especeDao.getById(id)

    suspend fun upsertLocal(item: Espece): Long = especeDao.upsert(item)

    suspend fun syncToRemote(item: Espece) {
        try {
            val fs = firestore ?: return
            val data = hashMapOf(
                "id" to item.id,
                "nom" to item.nom,
                "statutConservation" to item.statutConservation,
                "populationEstimee" to item.populationEstimee,
                "tempMin" to item.tempMin,
                "tempMax" to item.tempMax,
                "humiditeMin" to item.humiditeMin,
                "humiditeMax" to item.humiditeMax,
                "ownerUserId" to item.ownerUserId,
                "createdAtMillis" to item.createdAtMillis
            )
            fs.collection("especes").document(item.id.toString()).set(data).await()
        } catch (_: Exception) { /* no-op si Firestore indispo */ }
    }

    suspend fun pullRemoteOnce() {
        try {
            val fs = firestore ?: return
            val snapshot = fs.collection("especes").get().await()
            snapshot.documents.mapNotNull { doc ->
                val id = doc.getLong("id") ?: return@mapNotNull null
                Espece(
                    id = id,
                    nom = doc.getString("nom") ?: "",
                    statutConservation = doc.getString("statutConservation"),
                    populationEstimee = doc.getLong("populationEstimee")?.toInt(),
                    tempMin = (doc.getDouble("tempMin") ?: 0.0).toFloat(),
                    tempMax = (doc.getDouble("tempMax") ?: 0.0).toFloat(),
                    humiditeMin = (doc.getDouble("humiditeMin") ?: 0.0).toFloat().let { if (it == 0f && !doc.contains("humiditeMin")) null else it },
                    humiditeMax = (doc.getDouble("humiditeMax") ?: 0.0).toFloat().let { if (it == 0f && !doc.contains("humiditeMax")) null else it },
                    ownerUserId = doc.getString("ownerUserId") ?: "",
                    createdAtMillis = doc.getLong("createdAtMillis") ?: System.currentTimeMillis()
                )
            }.forEach { especeDao.upsert(it) }
        } catch (_: Exception) { /* no-op */ }
    }
}



