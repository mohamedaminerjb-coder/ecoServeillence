package com.ecosurveillance.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.ecosurveillance.data.local.entity.Espece
import com.ecosurveillance.data.repository.SpeciesRepository
import com.ecosurveillance.firebase.FirebaseProvider
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class SpeciesViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = SpeciesRepository(app, FirebaseProvider.getFirestoreOrNull())
    val species: LiveData<List<Espece>> = repo.observeAll()

    fun addDemoData() { /* Désactivé: on ne force pas de données de démo */ }

    private val creationTimesMs = ConcurrentHashMap<Long, Long>()

    fun markCreated(especeId: Long) {
        creationTimesMs[especeId] = System.currentTimeMillis()
    }

    fun canEdit(especeId: Long, isOwner: Boolean): Boolean {
        if (!isOwner) return false
        val createdAt = creationTimesMs[especeId] ?: return true
        val elapsed = System.currentTimeMillis() - createdAt
        return elapsed <= TimeUnit.MINUTES.toMillis(10)
    }
}



