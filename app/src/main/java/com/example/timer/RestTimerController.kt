package com.example.timer

import android.os.SystemClock
import com.example.ui.RestTimerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.ceil

/**
 * Process-wide, monotonic-clock rest timer controller shared between
 * GymBroViewModel (Compose UI) and RestTimerForegroundService (background notifications).
 *
 * Uses elapsedRealtime timestamps so countdown remains exact even when the app
 * is backgrounded or the phone screen is locked.
 */
object RestTimerController {

    private val _state = MutableStateFlow(RestTimerState())
    val state: StateFlow<RestTimerState> = _state.asStateFlow()

    @Volatile
    internal var elapsedRealtimeProvider: () -> Long = { SystemClock.elapsedRealtime() }

    @Volatile
    internal var wallClockProvider: () -> Long = { System.currentTimeMillis() }

    private val lastAlertedCompletion = AtomicInteger(0)

    fun start(exerciseName: String, seconds: Int) {
        val safeSeconds = seconds.coerceIn(15, 600)
        val nowElapsed = elapsedRealtimeProvider()
        val nowWall = wallClockProvider()
        val durationMs = safeSeconds * 1000L
        _state.update { prev ->
            prev.copy(
                isVisible = true,
                exerciseName = exerciseName,
                totalSeconds = safeSeconds,
                remainingSeconds = safeSeconds,
                isRunning = true,
                endElapsedRealtimeMs = nowElapsed + durationMs,
                endWallClockMs = nowWall + durationMs
            )
        }
    }

    fun toggleAlerts() {
        _state.update { it.copy(alertEnabled = !it.alertEnabled) }
    }

    fun toggleRunning() {
        val current = _state.value
        if (!current.isVisible) return

        // Re-sync remaining seconds before pausing/resuming
        val syncedRemaining = if (current.isRunning && current.endElapsedRealtimeMs != null) {
            computeRemainingSeconds(current.endElapsedRealtimeMs, elapsedRealtimeProvider())
        } else {
            current.remainingSeconds
        }

        if (syncedRemaining <= 0) {
            reset()
            return
        }

        if (current.isRunning) {
            _state.update {
                it.copy(
                    remainingSeconds = syncedRemaining,
                    isRunning = false,
                    endElapsedRealtimeMs = null,
                    endWallClockMs = null
                )
            }
        } else {
            val nowElapsed = elapsedRealtimeProvider()
            val nowWall = wallClockProvider()
            val durationMs = syncedRemaining * 1000L
            _state.update {
                it.copy(
                    remainingSeconds = syncedRemaining,
                    isRunning = true,
                    endElapsedRealtimeMs = nowElapsed + durationMs,
                    endWallClockMs = nowWall + durationMs
                )
            }
        }
    }

    /**
     * Adjusts remaining rest seconds (e.g. +15s). Returns true if the timer finished immediately.
     */
    fun addSeconds(delta: Int): Boolean {
        var finishedNow = false
        val nowElapsed = elapsedRealtimeProvider()
        val nowWall = wallClockProvider()
        _state.update { state ->
            if (!state.isVisible) return@update state
            val baseRemaining = if (state.isRunning && state.endElapsedRealtimeMs != null) {
                computeRemainingSeconds(state.endElapsedRealtimeMs, nowElapsed)
            } else {
                state.remainingSeconds
            }
            val updatedRemaining = (baseRemaining + delta).coerceIn(0, 600)
            val updatedTotal = maxOf(state.totalSeconds, updatedRemaining)
            if (updatedRemaining == 0 && state.isRunning) {
                finishedNow = true
                state.copy(
                    totalSeconds = updatedTotal,
                    remainingSeconds = 0,
                    isRunning = false,
                    endElapsedRealtimeMs = null,
                    endWallClockMs = null,
                    completionCount = state.completionCount + 1
                )
            } else if (state.isRunning) {
                val durationMs = updatedRemaining * 1000L
                state.copy(
                    totalSeconds = updatedTotal,
                    remainingSeconds = updatedRemaining,
                    endElapsedRealtimeMs = nowElapsed + durationMs,
                    endWallClockMs = nowWall + durationMs
                )
            } else {
                state.copy(
                    totalSeconds = updatedTotal,
                    remainingSeconds = updatedRemaining
                )
            }
        }
        return finishedNow
    }

    fun reset() {
        val current = _state.value
        if (!current.isVisible) return
        val safeTotal = current.totalSeconds.coerceIn(15, 600)
        val nowElapsed = elapsedRealtimeProvider()
        val nowWall = wallClockProvider()
        val durationMs = safeTotal * 1000L
        _state.update {
            it.copy(
                remainingSeconds = safeTotal,
                isRunning = true,
                endElapsedRealtimeMs = nowElapsed + durationMs,
                endWallClockMs = nowWall + durationMs
            )
        }
    }

    fun dismiss() {
        _state.update {
            RestTimerState(
                alertEnabled = it.alertEnabled,
                completionCount = it.completionCount
            )
        }
    }

    /**
     * Synchronizes remainingSeconds against the monotonic clock.
     * Returns true ONLY on the exact transition from running -> 00:00 finished.
     */
    fun syncTick(): Boolean {
        val current = _state.value
        if (!current.isVisible || !current.isRunning) return false
        val endMs = current.endElapsedRealtimeMs ?: return false
        val remaining = computeRemainingSeconds(endMs, elapsedRealtimeProvider())

        if (remaining <= 0) {
            var transitioned = false
            _state.update { latest ->
                if (!latest.isRunning || latest.endElapsedRealtimeMs != endMs) {
                    latest
                } else {
                    transitioned = true
                    latest.copy(
                        remainingSeconds = 0,
                        isRunning = false,
                        endElapsedRealtimeMs = null,
                        endWallClockMs = null,
                        completionCount = latest.completionCount + 1
                    )
                }
            }
            return transitioned
        }

        if (remaining != current.remainingSeconds) {
            _state.update { latest ->
                if (latest.isRunning && latest.endElapsedRealtimeMs == endMs) {
                    latest.copy(remainingSeconds = remaining)
                } else {
                    latest
                }
            }
        }
        return false
    }

    /**
     * Atomically marks a completionCount as alerted so sound/vibration never double-fires
     * between RestTimerForegroundService and the foreground Compose UI.
     */
    fun consumeAlertIfNeeded(completionCount: Int): Boolean {
        if (completionCount <= 0) return false
        while (true) {
            val prev = lastAlertedCompletion.get()
            if (completionCount <= prev) return false
            if (lastAlertedCompletion.compareAndSet(prev, completionCount)) return true
        }
    }

    internal fun computeRemainingSeconds(endElapsedMs: Long, nowElapsedMs: Long): Int {
        val diffMs = endElapsedMs - nowElapsedMs
        if (diffMs <= 0L) return 0
        return ceil(diffMs / 1000.0).toInt().coerceAtLeast(0)
    }

    internal fun resetForTest(
        elapsedProvider: () -> Long,
        wallProvider: () -> Long = { 1_700_000_000_000L }
    ) {
        elapsedRealtimeProvider = elapsedProvider
        wallClockProvider = wallProvider
        lastAlertedCompletion.set(0)
        _state.value = RestTimerState()
    }
}
