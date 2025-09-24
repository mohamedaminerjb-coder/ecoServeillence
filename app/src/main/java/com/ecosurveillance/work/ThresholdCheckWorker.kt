package com.ecosurveillance.work

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ecosurveillance.EcoApplication
import com.ecosurveillance.R
import com.ecosurveillance.data.local.EcoDatabase

class ThresholdCheckWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val db = EcoDatabase.getInstance(applicationContext)
        val species = db.especeDao().getAll()
        species.forEach { espece ->
            val observations = db.observationDao().getByEspece(espece.id)
            val last = observations.firstOrNull() ?: return@forEach
            val temp = last.temperature
            val hum = last.humidite
            val overTemp = (temp != null) && (temp < espece.tempMin || temp > espece.tempMax)
            val overHum = if (espece.humiditeMin != null && espece.humiditeMax != null && hum != null) {
                hum < espece.humiditeMin!! || hum > espece.humiditeMax!!
            } else false
            if (overTemp || overHum) {
                notifyWithAdvice(espece.nom, temp, hum, espece)
            }
        }
        return Result.success()
    }

    private fun notifyWithAdvice(name: String, temp: Float?, hum: Float?, espece: com.ecosurveillance.data.local.entity.Espece) {
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val advice = when {
            temp != null && temp > espece.tempMax -> "Température trop élevée: prévoir zone d’ombre/refroidissement."
            temp != null && temp < espece.tempMin -> "Température trop basse: prévoir abri/chauffage."
            hum != null && espece.humiditeMax != null && hum > espece.humiditeMax!! -> "Humidité trop élevée: améliorer la ventilation."
            hum != null && espece.humiditeMin != null && hum < espece.humiditeMin!! -> "Humidité trop faible: augmenter l’humidification."
            else -> "Ajuster les conditions de l'habitat"
        }
        val notif = NotificationCompat.Builder(applicationContext, EcoApplication.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Seuil dépassé: $name")
            .setContentText(advice)
            .build()
        nm.notify(name.hashCode(), notif)
    }
}


