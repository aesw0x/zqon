package com.aeswox.zqon.sensors

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

/**
 * Wraps Android's hardware TYPE_STEP_COUNTER sensor cleanly, checking hardware
 * availability and runtime ACTIVITY_RECOGNITION permission before registering.
 */
class StepCounterManager(context: Context) {
    private val appContext = context.applicationContext
    private val sensorManager: SensorManager? =
        appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val stepSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private var activeListener: SensorEventListener? = null

    val hasHardwareSensor: Boolean
        get() = stepSensor != null

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACTIVITY_RECOGNITION,
        ) == PackageManager.PERMISSION_GRANTED

    fun startListening(onRawSteps: (Int) -> Unit) {
        if (!hasHardwareSensor || !hasPermission()) return
        val sensor = stepSensor ?: return
        val manager = sensorManager ?: return
        stopListening()

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val raw = event?.values?.firstOrNull()?.roundToInt() ?: return
                if (raw >= 0) {
                    onRawSteps(raw)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        activeListener = listener
        manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
    }

    fun stopListening() {
        val listener = activeListener ?: return
        sensorManager?.unregisterListener(listener)
        activeListener = null
    }
}
