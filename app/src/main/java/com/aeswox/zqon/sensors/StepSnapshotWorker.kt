package com.aeswox.zqon.sensors

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.aeswox.zqon.data.ZyqonAppStore
import com.aeswox.zqon.widget.ZyqonHomeWidgetProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.math.roundToInt

/**
 * Periodically captures a one-shot reading from TYPE_STEP_COUNTER so daily step totals
 * stay up to date even when the app hasn't been opened recently.
 */
class StepSnapshotWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("zyqon_settings", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("pref_health_sync", true)) return Result.success()

        val granted = ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.ACTIVITY_RECOGNITION,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return Result.success()

        val manager = applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            ?: return Result.success()
        val sensor = manager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) ?: return Result.success()

        val rawSteps = readSingleSensorValue(manager, sensor)
        if (rawSteps != null && rawSteps >= 0) {
            ZyqonAppStore.applyBackgroundSensorSteps(prefs, rawSteps)
            ZyqonHomeWidgetProvider.requestUpdate(applicationContext)
        }
        return Result.success()
    }

    private suspend fun readSingleSensorValue(
        manager: SensorManager,
        sensor: Sensor,
    ): Int? = withTimeoutOrNull(4000L) {
        suspendCancellableCoroutine { cont ->
            val finished = AtomicBoolean(false)
            lateinit var listener: SensorEventListener
            listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    val raw = event?.values?.firstOrNull()?.roundToInt() ?: return
                    if (finished.compareAndSet(false, true)) {
                        manager.unregisterListener(listener)
                        if (cont.isActive) {
                            cont.resume(raw)
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            cont.invokeOnCancellation {
                if (finished.compareAndSet(false, true)) {
                    manager.unregisterListener(listener)
                }
            }
            val registered = manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            if (!registered && finished.compareAndSet(false, true)) {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    companion object {
        private const val WORK_NAME = "zqon_step_snapshot"

        fun syncPeriodicStepSync(context: Context, enabled: Boolean) {
            val wm = WorkManager.getInstance(context.applicationContext)
            if (!enabled) {
                wm.cancelUniqueWork(WORK_NAME)
                return
            }
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION,
            ) == PackageManager.PERMISSION_GRANTED
            val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val hasSensor = manager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null
            if (!granted || !hasSensor) {
                wm.cancelUniqueWork(WORK_NAME)
                return
            }

            val request = PeriodicWorkRequestBuilder<StepSnapshotWorker>(30, TimeUnit.MINUTES)
                .build()
            wm.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        }
    }
}
