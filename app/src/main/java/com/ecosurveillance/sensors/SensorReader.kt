package com.ecosurveillance.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class SensorReader(private val context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    suspend fun readOnce(): Pair<Float?, Float?> {
        val temp = readSingle(Sensor.TYPE_AMBIENT_TEMPERATURE)
        val hum = readSingle(Sensor.TYPE_RELATIVE_HUMIDITY)
        return temp to hum
    }

    private suspend fun readSingle(type: Int): Float? = suspendCancellableCoroutine { cont ->
        val sensor = sensorManager.getDefaultSensor(type)
        if (sensor == null) {
            cont.resume(null)
            return@suspendCancellableCoroutine
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: android.hardware.SensorEvent?) {
                if (event?.sensor?.type == type && event.values.isNotEmpty()) {
                    sensorManager.unregisterListener(this)
                    cont.resume(event.values[0])
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        cont.invokeOnCancellation { sensorManager.unregisterListener(listener) }
    }
}



