package com.example.timer

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.ui.RestTimerFeedbackHelper
import com.example.ui.RestTimerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Foreground Service keeping the GymBro rest timer accurate in the background
 * and on the lock screen, with interactive notification controls (+15s, Pause/Resume, Stop)
 * and a completion notification + haptic/sound alert at 00:00.
 */
class RestTimerForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannels(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureNotificationChannels(this)

        when (intent?.action) {
            ACTION_ADD_15 -> {
                val finishedNow = RestTimerController.addSeconds(15)
                if (finishedNow) {
                    handleCompletion(RestTimerController.state.value)
                    stopTimerService()
                    return START_NOT_STICKY
                }
            }
            ACTION_TOGGLE_PAUSE -> {
                RestTimerController.toggleRunning()
            }
            ACTION_STOP -> {
                RestTimerController.dismiss()
                cancelCompletionNotification(this)
                stopTimerService()
                return START_NOT_STICKY
            }
            else -> {
                // ACTION_START_OR_SYNC: cancel stale completion banner if restarting
                if (RestTimerController.state.value.isRunning) {
                    cancelCompletionNotification(this)
                }
            }
        }

        val current = RestTimerController.state.value
        if (!current.isVisible || current.isFinished) {
            stopTimerService()
            return START_NOT_STICKY
        }

        val started = startOrUpdateForeground(current)
        if (!started) {
            stopSelf()
            return START_NOT_STICKY
        }

        if (current.isRunning) {
            startBackgroundTicker()
        } else {
            tickJob?.cancel()
        }

        return START_STICKY
    }

    private fun startOrUpdateForeground(state: RestTimerState): Boolean {
        val notification = buildOngoingNotification(state)
        return runCatching {
            val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            } else {
                0
            }
            ServiceCompat.startForeground(this, ONGOING_NOTIFICATION_ID, notification, fgsType)
            true
        }.getOrDefault(false)
    }

    private fun startBackgroundTicker() {
        tickJob?.cancel()
        tickJob = serviceScope.launch {
            while (isActive) {
                delay(350L)
                val finished = RestTimerController.syncTick()
                val latest = RestTimerController.state.value
                if (finished) {
                    handleCompletion(latest)
                    stopTimerService()
                    break
                }
                if (!latest.isVisible || !latest.isRunning) {
                    if (!latest.isVisible) {
                        stopTimerService()
                    } else {
                        updateOngoingNotification(latest)
                    }
                    break
                }
            }
        }
    }

    private fun updateOngoingNotification(state: RestTimerState) {
        if (!hasNotificationPermission(this)) return
        runCatching {
            NotificationManagerCompat.from(this)
                .notify(ONGOING_NOTIFICATION_ID, buildOngoingNotification(state))
        }
    }

    private fun handleCompletion(state: RestTimerState) {
        if (!state.alertEnabled) return
        if (RestTimerController.consumeAlertIfNeeded(state.completionCount)) {
            RestTimerFeedbackHelper.triggerRestComplete(applicationContext)
        }
        if (hasNotificationPermission(this)) {
            val exerciseLabel = state.exerciseName.ifBlank { getString(R.string.timer_title) }
            val notif = NotificationCompat.Builder(this, CHANNEL_COMPLETED_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(getString(R.string.timer_notif_done_title, exerciseLabel))
                .setContentText(getString(R.string.timer_done))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setContentIntent(buildOpenAppIntent())
                .build()
            runCatching {
                NotificationManagerCompat.from(this).notify(COMPLETED_NOTIFICATION_ID, notif)
            }
        }
    }

    private fun buildOngoingNotification(state: RestTimerState): Notification {
        val exerciseLabel = state.exerciseName.ifBlank { getString(R.string.timer_title) }
        val formatted = formatSeconds(state.remainingSeconds)
        val title = if (state.isRunning) {
            getString(R.string.timer_notif_running_title, exerciseLabel)
        } else {
            getString(R.string.timer_notif_paused_title, exerciseLabel)
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ONGOING_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(buildOpenAppIntent())
            .addAction(
                0,
                getString(R.string.timer_add_15),
                buildServiceActionIntent(ACTION_ADD_15, REQ_ADD_15)
            )
            .addAction(
                0,
                if (state.isRunning) {
                    getString(R.string.timer_notif_action_pause)
                } else {
                    getString(R.string.timer_notif_action_resume)
                },
                buildServiceActionIntent(ACTION_TOGGLE_PAUSE, REQ_TOGGLE_PAUSE)
            )
            .addAction(
                0,
                getString(R.string.timer_notif_action_stop),
                buildServiceActionIntent(ACTION_STOP, REQ_STOP)
            )

        val endWallMs = state.endWallClockMs
        if (state.isRunning && endWallMs != null) {
            builder
                .setWhen(endWallMs)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setContentText(getString(R.string.timer_title) + " • " + formatted)
        } else {
            builder
                .setShowWhen(false)
                .setUsesChronometer(false)
                .setContentText(formatted)
        }

        return builder.build()
    }

    private fun buildOpenAppIntent(): PendingIntent {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            this,
            REQ_OPEN_APP,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildServiceActionIntent(action: String, requestCode: Int): PendingIntent {
        val actionIntent = Intent(this, RestTimerForegroundService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            requestCode,
            actionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun stopTimerService() {
        tickJob?.cancel()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        tickJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_OR_SYNC = "com.example.timer.ACTION_START_OR_SYNC"
        const val ACTION_ADD_15 = "com.example.timer.ACTION_ADD_15"
        const val ACTION_TOGGLE_PAUSE = "com.example.timer.ACTION_TOGGLE_PAUSE"
        const val ACTION_STOP = "com.example.timer.ACTION_STOP"

        private const val CHANNEL_ONGOING_ID = "gymbro_rest_timer_ongoing"
        private const val CHANNEL_COMPLETED_ID = "gymbro_rest_timer_done"
        private const val ONGOING_NOTIFICATION_ID = 4201
        private const val COMPLETED_NOTIFICATION_ID = 4202

        private const val REQ_OPEN_APP = 100
        private const val REQ_ADD_15 = 101
        private const val REQ_TOGGLE_PAUSE = 102
        private const val REQ_STOP = 103

        fun syncWithService(context: Context) {
            val appCtx = context.applicationContext
            val state = RestTimerController.state.value
            if (!state.isVisible || state.isFinished) {
                runCatching {
                    appCtx.stopService(Intent(appCtx, RestTimerForegroundService::class.java))
                }
                if (!state.isVisible) {
                    cancelCompletionNotification(appCtx)
                }
                return
            }

            val intent = Intent(appCtx, RestTimerForegroundService::class.java).apply {
                action = ACTION_START_OR_SYNC
            }
            runCatching {
                ContextCompat.startForegroundService(appCtx, intent)
            }
        }

        fun hasNotificationPermission(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        }

        private fun cancelCompletionNotification(context: Context) {
            runCatching {
                NotificationManagerCompat.from(context).cancel(COMPLETED_NOTIFICATION_ID)
            }
        }

        private fun ensureNotificationChannels(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(NotificationManager::class.java) ?: return

            if (manager.getNotificationChannel(CHANNEL_ONGOING_ID) == null) {
                val ongoing = NotificationChannel(
                    CHANNEL_ONGOING_ID,
                    context.getString(R.string.timer_notif_channel_ongoing),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    setShowBadge(false)
                    setSound(null, null)
                    enableVibration(false)
                }
                manager.createNotificationChannel(ongoing)
            }

            if (manager.getNotificationChannel(CHANNEL_COMPLETED_ID) == null) {
                val defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                val audioAttrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val done = NotificationChannel(
                    CHANNEL_COMPLETED_ID,
                    context.getString(R.string.timer_notif_channel_done),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0L, 180L, 110L, 260L)
                    setSound(defaultSound, audioAttrs)
                }
                manager.createNotificationChannel(done)
            }
        }

        private fun formatSeconds(totalSeconds: Int): String {
            val safe = totalSeconds.coerceAtLeast(0)
            val mins = safe / 60
            val secs = safe % 60
            return "%02d:%02d".format(mins, secs)
        }
    }
}
