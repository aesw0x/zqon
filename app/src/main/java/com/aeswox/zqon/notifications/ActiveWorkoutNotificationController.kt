package com.aeswox.zqon.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.aeswox.zqon.MainActivity
import com.aeswox.zqon.R
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlin.math.abs

enum class ActiveWorkoutNotificationAction {
    CompleteSet,
    Add15Sec,
    SkipRest,
    TogglePause,
}

data class LiveWorkoutNotificationState(
    val routineTitle: String,
    val exerciseName: String,
    val currentSetLabel: String,
    val completedSets: Int,
    val totalPlannedSets: Int,
    val exerciseSetCounts: List<Int>,
    val currentExerciseIndex: Int,
    val isPaused: Boolean,
    val isResting: Boolean,
    val isWorkCountdown: Boolean,
    val countdownRemainingMs: Long,
    val elapsedMs: Long,
    val canCompleteSet: Boolean,
    val isDarkSurface: Boolean = false,
)

/**
 * Matches whole-second countdown rounding used by the in-app workout screen:
 * 1..1000 ms displays as 1s, 1001..2000 ms displays as 2s, 0 or negative displays as 0s.
 */
fun computeRemainingDisplaySeconds(remainingMs: Long): Int =
    if (remainingMs <= 0L) 0 else ((remainingMs + 999L) / 1000L).toInt()

/**
 * Computes the wall-clock `setWhen(...)` timestamp so Android's system `Chronometer`
 * stays aligned to the millisecond with the in-app workout clock.
 *
 * For countdowns, Android's `Chronometer` truncates `(base - now) / 1000` downward,
 * so adding `999ms` aligns it with [computeRemainingDisplaySeconds].
 */
fun computeLiveNotificationChronometerWhenMs(
    nowWallMs: Long,
    isPaused: Boolean,
    isCountdown: Boolean,
    countdownRemainingMs: Long,
    elapsedMs: Long,
): Long? = when {
    isPaused -> null
    isCountdown && countdownRemainingMs > 0L -> nowWallMs + countdownRemainingMs + 999L
    else -> nowWallMs - elapsedMs.coerceAtLeast(0L)
}

object ActiveWorkoutNotificationBus {
    private val _actions = MutableSharedFlow<ActiveWorkoutNotificationAction>(extraBufferCapacity = 8)
    val actions: SharedFlow<ActiveWorkoutNotificationAction> = _actions.asSharedFlow()

    fun emit(action: ActiveWorkoutNotificationAction) {
        _actions.tryEmit(action)
    }
}

class ActiveWorkoutNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = when (intent.action) {
            ActiveWorkoutNotificationController.ACTION_COMPLETE_SET -> ActiveWorkoutNotificationAction.CompleteSet
            ActiveWorkoutNotificationController.ACTION_ADD_15S -> ActiveWorkoutNotificationAction.Add15Sec
            ActiveWorkoutNotificationController.ACTION_SKIP_REST -> ActiveWorkoutNotificationAction.SkipRest
            ActiveWorkoutNotificationController.ACTION_TOGGLE_PAUSE -> ActiveWorkoutNotificationAction.TogglePause
            else -> return
        }
        ActiveWorkoutNotificationBus.emit(action)
    }
}

object ActiveWorkoutNotificationController {
    // IMPORTANCE_DEFAULT is required by Android 16 for Live Update promotion (IMPORTANCE_LOW is disqualified).
    const val CHANNEL_ID = "zyqon_live_workout"
    const val NOTIFICATION_ID = 4101
    const val ACTION_COMPLETE_SET = "com.aeswox.zqon.ACTION_WORKOUT_COMPLETE_SET"
    const val ACTION_ADD_15S = "com.aeswox.zqon.ACTION_WORKOUT_ADD_15S"
    const val ACTION_SKIP_REST = "com.aeswox.zqon.ACTION_WORKOUT_SKIP_REST"
    const val ACTION_TOGGLE_PAUSE = "com.aeswox.zqon.ACTION_WORKOUT_TOGGLE_PAUSE"

    private const val COLOR_INK_CHARCOAL = 0xFF141414.toInt()
    private const val COLOR_ACTIVE_SLATE = 0xFF2B2A28.toInt()
    private const val COLOR_UPCOMING_STONE = 0xFFC8C5C0.toInt()
    private const val COLOR_ACTIVE_SLATE_DARK = 0xFFE6E3DE.toInt()
    private const val COLOR_UPCOMING_STONE_DARK = 0xFF474542.toInt()

    @Volatile
    private var latestState: LiveWorkoutNotificationState? = null

    private var lastPostedKey: String? = null
    private var lastPostedWhenMs: Long? = null

    fun hasPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Active workout live activity",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Live workout progress, rest countdown, and quick actions on lock screen and status bar"
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun actionPendingIntent(context: Context, action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, ActiveWorkoutNotificationReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun buildLatestNotification(context: Context): Notification? {
        val state = latestState ?: return null
        return buildNotification(context, state)
    }

    fun buildNotification(
        context: Context,
        state: LiveWorkoutNotificationState,
        nowMs: Long = System.currentTimeMillis(),
    ): Notification {
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val safeTotal = state.totalPlannedSets.coerceAtLeast(1)
        val safeCompleted = state.completedSets.coerceIn(0, safeTotal)
        val isRestCountdown = !state.isPaused && state.isResting && state.countdownRemainingMs > 0L
        val isWorkCountdown = !state.isPaused && !state.isResting && state.isWorkCountdown && state.countdownRemainingMs > 0L
        val isCountdown = isRestCountdown || isWorkCountdown

        val shortChipText = when {
            state.isPaused -> "Paused"
            isRestCountdown -> "Rest"
            isWorkCountdown -> "Work"
            else -> "$safeCompleted/$safeTotal".take(7)
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_zqon)
            .setColor(COLOR_INK_CHARCOAL)
            .setSubText(state.routineTitle)
            .setOngoing(true)
            .setRequestPromotedOngoing(true)
            .setShortCriticalText(shortChipText)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_WORKOUT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(contentIntent)
            .setContentText(state.currentSetLabel)

        val progressStyle = NotificationCompat.ProgressStyle()
            .setStyledByProgress(true)
            .setProgress(safeCompleted)

        val doneColor = if (state.isDarkSurface) 0xFFF4F2EE.toInt() else COLOR_INK_CHARCOAL
        val activeColor = if (state.isDarkSurface) COLOR_ACTIVE_SLATE_DARK else COLOR_ACTIVE_SLATE
        val upcomingColor = if (state.isDarkSurface) COLOR_UPCOMING_STONE_DARK else COLOR_UPCOMING_STONE

        if (state.exerciseSetCounts.isNotEmpty()) {
            state.exerciseSetCounts.forEachIndexed { idx, count ->
                val color = when {
                    idx < state.currentExerciseIndex -> doneColor
                    idx == state.currentExerciseIndex -> activeColor
                    else -> upcomingColor
                }
                progressStyle.addProgressSegment(
                    NotificationCompat.ProgressStyle.Segment(count.coerceAtLeast(1))
                        .setColor(color),
                )
            }
        } else {
            progressStyle.addProgressSegment(
                NotificationCompat.ProgressStyle.Segment(safeTotal)
                    .setColor(activeColor),
            )
        }
        builder.setStyle(progressStyle)

        val chronometerWhenMs = computeLiveNotificationChronometerWhenMs(
            nowWallMs = nowMs,
            isPaused = state.isPaused,
            isCountdown = isCountdown,
            countdownRemainingMs = state.countdownRemainingMs,
            elapsedMs = state.elapsedMs,
        )

        when {
            state.isPaused -> {
                builder
                    .setContentTitle("Paused · ${state.exerciseName}")
                    .setUsesChronometer(false)
                    .setShowWhen(false)
            }
            isRestCountdown && chronometerWhenMs != null -> {
                builder
                    .setContentTitle("Rest · Next: ${state.exerciseName}")
                    .setUsesChronometer(true)
                    .setChronometerCountDown(true)
                    .setShowWhen(true)
                    .setWhen(chronometerWhenMs)
            }
            isWorkCountdown && chronometerWhenMs != null -> {
                builder
                    .setContentTitle("Work · ${state.exerciseName}")
                    .setUsesChronometer(true)
                    .setChronometerCountDown(true)
                    .setShowWhen(true)
                    .setWhen(chronometerWhenMs)
            }
            else -> {
                builder
                    .setContentTitle(state.exerciseName)
                    .setUsesChronometer(true)
                    .setChronometerCountDown(false)
                    .setShowWhen(true)
                    .setWhen(chronometerWhenMs ?: nowMs)
            }
        }

        when {
            state.isPaused -> {
                builder.addAction(
                    0,
                    "Resume",
                    actionPendingIntent(context, ACTION_TOGGLE_PAUSE, 103),
                )
            }
            state.isResting -> {
                builder.addAction(
                    0,
                    "+15s",
                    actionPendingIntent(context, ACTION_ADD_15S, 101),
                )
                builder.addAction(
                    0,
                    "Skip rest",
                    actionPendingIntent(context, ACTION_SKIP_REST, 102),
                )
                builder.addAction(
                    0,
                    "Pause",
                    actionPendingIntent(context, ACTION_TOGGLE_PAUSE, 103),
                )
            }
            state.canCompleteSet -> {
                builder.addAction(
                    0,
                    "Log set",
                    actionPendingIntent(context, ACTION_COMPLETE_SET, 104),
                )
                builder.addAction(
                    0,
                    "Pause",
                    actionPendingIntent(context, ACTION_TOGGLE_PAUSE, 103),
                )
            }
            else -> {
                builder.addAction(
                    0,
                    "+15s",
                    actionPendingIntent(context, ACTION_ADD_15S, 101),
                )
                builder.addAction(
                    0,
                    "Pause",
                    actionPendingIntent(context, ACTION_TOGGLE_PAUSE, 103),
                )
            }
        }

        return builder.build()
    }

    @SuppressLint("MissingPermission")
    fun showOrUpdate(
        context: Context,
        state: LiveWorkoutNotificationState,
        allowStartForegroundService: Boolean = false,
    ) {
        if (!hasPermission(context)) return
        latestState = state

        val nowMs = System.currentTimeMillis()
        val isCountdown = !state.isPaused && (state.isResting || state.isWorkCountdown) && state.countdownRemainingMs > 0L
        val whenMs = computeLiveNotificationChronometerWhenMs(
            nowWallMs = nowMs,
            isPaused = state.isPaused,
            isCountdown = isCountdown,
            countdownRemainingMs = state.countdownRemainingMs,
            elapsedMs = state.elapsedMs,
        )
        val payloadKey = buildString {
            append(state.routineTitle).append('|')
            append(state.exerciseName).append('|')
            append(state.currentSetLabel).append('|')
            append(state.completedSets).append('/').append(state.totalPlannedSets).append('|')
            append(state.currentExerciseIndex).append('|')
            append(state.isPaused).append('|')
            append(state.isResting).append('|')
            append(state.isWorkCountdown).append('|')
            append(state.canCompleteSet).append('|')
            append(state.isDarkSurface).append('|')
            append(state.exerciseSetCounts)
        }
        val shouldStartFgs = allowStartForegroundService &&
            !ActiveWorkoutForegroundService.isRunning &&
            ActiveWorkoutForegroundService.canStartHealthForegroundService(context)
        val prevKey = lastPostedKey
        val prevWhen = lastPostedWhenMs
        val isDuplicate = !shouldStartFgs &&
            payloadKey == prevKey &&
            (whenMs == null && prevWhen == null || (whenMs != null && prevWhen != null && abs(whenMs - prevWhen) < 250L))
        if (isDuplicate) return

        val notification = buildNotification(context, state, nowMs)
        lastPostedKey = payloadKey
        lastPostedWhenMs = whenMs

        if (shouldStartFgs) {
            runCatching {
                val intent = Intent(context, ActiveWorkoutForegroundService::class.java).apply {
                    action = ActiveWorkoutForegroundService.ACTION_START_OR_UPDATE
                }
                ContextCompat.startForegroundService(context, intent)
            }
        }

        // Post directly too so every state change hits SystemUI immediately without waiting for service dispatch.
        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    fun cancel(context: Context) {
        latestState = null
        lastPostedKey = null
        lastPostedWhenMs = null
        if (ActiveWorkoutForegroundService.isRunning) {
            val stopIntent = Intent(context, ActiveWorkoutForegroundService::class.java).apply {
                action = ActiveWorkoutForegroundService.ACTION_STOP
            }
            val stopped = runCatching { context.startService(stopIntent) }.isSuccess
            if (!stopped) {
                runCatching { context.stopService(Intent(context, ActiveWorkoutForegroundService::class.java)) }
            }
        }
        runCatching {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }
}
