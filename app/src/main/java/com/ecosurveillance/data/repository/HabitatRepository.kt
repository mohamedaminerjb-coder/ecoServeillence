package com.ecosurveillance.data.repository

import android.content.Context
import com.ecosurveillance.data.local.EcoDatabase
import com.ecosurveillance.data.local.entity.Habitat
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class HabitatRepository(context: Context, private val firestore: FirebaseFirestore?) {
    private val db = EcoDatabase.getInstance(context)
    private val dao = db.habitatDao()

    fun observeByEspece(especeId: Long) = dao.observeByEspece(especeId)

    suspend fun upsertLocal(item: Habitat): Long = dao.upsert(item)

    suspend fun syncToRemote(item: Habitat) {
        try {
            val fs = firestore ?: return
            val data = hashMapOf(
                "id" to item.id,
                "especeId" to item.especeId,
                "latitude" to item.latitude,
                "longitude" to item.longitude,
                "adresse" to item.adresse
            )
            fs.collection("habitats").document(item.id.toString()).set(data).await()
        } catch (_: Exception) { /* no-op */ }
    }
}



