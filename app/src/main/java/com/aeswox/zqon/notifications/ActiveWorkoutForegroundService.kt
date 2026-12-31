package com.aeswox.zqon.notifications

import android.Manifest
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat

/**
 * Keeps the active workout timer loop and live notification promotion alive
 * while the screen is locked or the app is backgrounded on Android 14–16+.
 */
class ActiveWorkoutForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelfCleanly()
            return START_NOT_STICKY
        }
        val notification = ActiveWorkoutNotificationController.buildLatestNotification(this)
        if (notification == null) {
            stopSelfCleanly()
            return START_NOT_STICKY
        }
        val started = runCatching {
            val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
            } else {
                0
            }
            ServiceCompat.startForeground(
                this,
                ActiveWorkoutNotificationController.NOTIFICATION_ID,
                notification,
                fgsType,
            )
        }.isSuccess
        if (started) {
            isRunning = true
        } else {
            isRunning = false
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        isRunning = false
        super.onDestroy()
    }

    private fun stopSelfCleanly() {
        runCatching {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        }
        isRunning = false
        stopSelf()
    }

    companion object {
        const val ACTION_START_OR_UPDATE = "com.aeswox.zqon.ACTION_FGS_WORKOUT_START"
        const val ACTION_STOP = "com.aeswox.zqon.ACTION_FGS_WORKOUT_STOP"

        @Volatile
        var isRunning: Boolean = false
            private set

        /**
         * On API 34+, FOREGROUND_SERVICE_HEALTH requires at least one health runtime
         * permission (such as ACTIVITY_RECOGNITION). Gate on it to avoid SecurityException
         * if the user skipped activity permission during onboarding.
         */
        fun canStartHealthForegroundService(context: Context): Boolean {
            if (!ActiveWorkoutNotificationController.hasPermission(context)) return false
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION,
            ) == PackageManager.PERMISSION_GRANTED
        }
    }
}
