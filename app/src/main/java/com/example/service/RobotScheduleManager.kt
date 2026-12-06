package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import com.example.data.BtechPreferencesRepository
import com.example.model.RobotScheduleConfig
import com.example.model.RobotScheduleMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object RobotScheduleManager {
    const val ACTION_START_SCHEDULED = "com.example.action.SCHEDULE_START_ROBOT"
    const val ACTION_STOP_SCHEDULED = "com.example.action.SCHEDULE_STOP_ROBOT"

    private const val REQ_START = 9101
    private const val REQ_STOP = 9102

    fun applySchedule(context: Context, config: RobotScheduleConfig) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        cancelAlarms(context, alarmManager)

        if (!config.enabled || config.mode != RobotScheduleMode.AUTO) {
            return
        }

        val nowMs = System.currentTimeMillis()
        val startAtMs = computeNextStartMillis(config, nowMs)
        val stopAtMs = computeNextStopMillis(config, nowMs, startAtMs)

        if (startAtMs != null && startAtMs > nowMs) {
            scheduleAllowWhileIdle(
                alarmManager = alarmManager,
                triggerAtMs = startAtMs,
                pendingIntent = buildPendingIntent(context, ACTION_START_SCHEDULED, REQ_START),
            )
        }
        if (stopAtMs != null && stopAtMs > nowMs) {
            scheduleAllowWhileIdle(
                alarmManager = alarmManager,
                triggerAtMs = stopAtMs,
                pendingIntent = buildPendingIntent(context, ACTION_STOP_SCHEDULED, REQ_STOP),
            )
        }
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        cancelAlarms(context, alarmManager)
    }

    internal fun computeNextStartMillis(config: RobotScheduleConfig, nowMs: Long): Long? {
        val cal = Calendar.getInstance()
        if (!config.repeatDaily && config.specificDateMillis != null) {
            cal.timeInMillis = config.specificDateMillis
            cal.set(Calendar.HOUR_OF_DAY, config.startHour.coerceIn(0, 23))
            cal.set(Calendar.MINUTE, config.startMinute.coerceIn(0, 59))
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return if (cal.timeInMillis > nowMs) cal.timeInMillis else null
        }

        cal.timeInMillis = nowMs
        cal.set(Calendar.HOUR_OF_DAY, config.startHour.coerceIn(0, 23))
        cal.set(Calendar.MINUTE, config.startMinute.coerceIn(0, 59))
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        if (cal.timeInMillis <= nowMs) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    internal fun computeNextStopMillis(
        config: RobotScheduleConfig,
        nowMs: Long,
        computedStartMs: Long?,
    ): Long? {
        val cal = Calendar.getInstance()
        if (!config.repeatDaily && config.specificDateMillis != null) {
            cal.timeInMillis = config.specificDateMillis
            cal.set(Calendar.HOUR_OF_DAY, config.stopHour.coerceIn(0, 23))
            cal.set(Calendar.MINUTE, config.stopMinute.coerceIn(0, 59))
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val startMinOfDay = config.startHour * 60 + config.startMinute
            val stopMinOfDay = config.stopHour * 60 + config.stopMinute
            if (stopMinOfDay <= startMinOfDay) {
                // Overnight window ends the next calendar day
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            return if (cal.timeInMillis > nowMs) cal.timeInMillis else null
        }

        cal.timeInMillis = nowMs
        cal.set(Calendar.HOUR_OF_DAY, config.stopHour.coerceIn(0, 23))
        cal.set(Calendar.MINUTE, config.stopMinute.coerceIn(0, 59))
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        if (cal.timeInMillis <= nowMs) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        if (computedStartMs != null && cal.timeInMillis <= computedStartMs) {
            // Keep daily stop aligned cleanly if both are today and stop <= start
            val diffDays = ((computedStartMs - cal.timeInMillis) / 86_400_000L).toInt()
            if (diffDays >= 1) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return cal.timeInMillis
    }

    fun formatTime(hour: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))
    }

    fun formatDate(millis: Long?): String {
        if (millis == null) return "Every day"
        return SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(millis))
    }

    private fun scheduleAllowWhileIdle(
        alarmManager: AlarmManager,
        triggerAtMs: Long,
        pendingIntent: PendingIntent,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
        }
    }

    private fun cancelAlarms(context: Context, alarmManager: AlarmManager) {
        alarmManager.cancel(buildPendingIntent(context, ACTION_START_SCHEDULED, REQ_START))
        alarmManager.cancel(buildPendingIntent(context, ACTION_STOP_SCHEDULED, REQ_STOP))
    }

    private fun buildPendingIntent(context: Context, action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, RobotScheduleReceiver::class.java).apply {
            this.action = action
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, requestCode, intent, flags)
    }
}

class RobotScheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val appContext = context.applicationContext
        val pm = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wakeLock = runCatching {
            pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "btech:ScheduleWakeLock")?.apply {
                setReferenceCounted(false)
                acquire(15_000L)
            }
        }.getOrNull()

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate).launch {
            try {
                val repo = BtechPreferencesRepository(appContext)
                val saved = repo.dataFlow.first()
                if (!saved.hasRobot || !saved.robotSchedule.enabled || saved.robotSchedule.mode != RobotScheduleMode.AUTO) {
                    return@launch
                }
                when (action) {
                    RobotScheduleManager.ACTION_START_SCHEDULED -> {
                        if (BtechOverlayService.canDrawOverlays(appContext)) {
                            BtechOverlayService.startScheduled(appContext)
                        } else {
                            OverlayStateBus.appendLog(
                                "Auto schedule skipped start: Display Over Other Apps permission is missing.",
                                isError = true,
                            )
                        }
                    }
                    RobotScheduleManager.ACTION_STOP_SCHEDULED -> {
                        BtechOverlayService.stopScheduled(appContext)
                    }
                }
                if (saved.robotSchedule.repeatDaily) {
                    RobotScheduleManager.applySchedule(appContext, saved.robotSchedule)
                } else if (action == RobotScheduleManager.ACTION_STOP_SCHEDULED) {
                    repo.saveRobotSchedule(saved.robotSchedule.copy(enabled = false))
                }
            } finally {
                runCatching {
                    if (wakeLock?.isHeld == true) wakeLock.release()
                }
                pendingResult.finish()
            }
        }
    }
}
