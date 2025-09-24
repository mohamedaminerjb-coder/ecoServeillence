package com.ecosurveillance.data.repository

import android.content.Context
import com.ecosurveillance.data.local.EcoDatabase
import com.ecosurveillance.data.local.entity.Observation
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ObservationRepository(context: Context, private val firestore: FirebaseFirestore?) {
    private val db = EcoDatabase.getInstance(context)
    private val dao = db.observationDao()

    fun observeByEspece(especeId: Long) = dao.observeByEspece(especeId)

    suspend fun upsertLocal(item: Observation): Long = dao.upsert(item)

    suspend fun syncToRemote(item: Observation) {
        try {
            val fs = firestore ?: return
            val data = hashMapOf(
                "id" to item.id,
                "especeId" to item.especeId,
                "date" to item.date,
                "temperature" to item.temperature,
                "humidite" to item.humidite
            )
            fs.collection("observations").document(item.id.toString()).set(data).await()
        } catch (_: Exception) { /* no-op */ }
    }
}



