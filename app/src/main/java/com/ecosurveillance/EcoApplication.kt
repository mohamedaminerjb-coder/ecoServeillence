package com.ecosurveillance

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.google.firebase.firestore.FirebaseFirestore
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ecosurveillance.work.ThresholdCheckWorker
import java.util.concurrent.TimeUnit
import com.ecosurveillance.sync.FirestoreSyncManager

class EcoApplication : Application() {
    private var syncManager: FirestoreSyncManager? = null
    override fun onCreate() {
        super.onCreate()
        initNotificationsChannel()
        initFirestore()
        scheduleThresholdChecks()
        startSyncIfAvailable()
    }

    private fun initNotificationsChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "EcoSurveillance Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun initFirestore() { /* optionnel: configuré quand google-services.json est présent */ }

    private fun scheduleThresholdChecks() {
        val work = PeriodicWorkRequestBuilder<ThresholdCheckWorker>(15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "threshold_checks",
            ExistingPeriodicWorkPolicy.UPDATE,
            work
        )
    }

    private fun startSyncIfAvailable() {
        syncManager = FirestoreSyncManager(this)
        val ok = syncManager?.start() ?: false
        if (!ok) syncManager = null
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "eco_alerts"
    }
}


