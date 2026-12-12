package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import com.example.MainActivity
import com.example.data.BtechPreferencesRepository
import com.example.model.RobotScheduleConfig
import com.example.model.RobotScheduleMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object RobotScheduleManager {
    const val ACTION_START_SCHEDULED = "com.example.action.SCHEDULE_START_ROBOT"
    const val ACTION_STOP_SCHEDULED = "com.example.action.SCHEDULE_STOP_ROBOT"

    private const val REQ_START = 9101
    private const val REQ_STOP = 9102
    private const val REQ_SHOW_APP = 9103

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return runCatching { am.canScheduleExactAlarms() }.getOrDefault(false)
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val exactIntent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            context.startActivity(exactIntent)
            true
        }.getOrDefault(false)
        if (!launched) {
            val appDetails = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(appDetails) }
        }
    }

    fun isCurrentlyWithinWindow(config: RobotScheduleConfig, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (!config.enabled || config.mode != RobotScheduleMode.AUTO) return false
        val startMin = config.startHour.coerceIn(0, 23) * 60 + config.startMinute.coerceIn(0, 59)
        val stopMin = config.stopHour.coerceIn(0, 23) * 60 + config.stopMinute.coerceIn(0, 59)
        if (startMin == stopMin) return false

        if (!config.repeatDaily && config.specificDateMillis != null) {
            val startCal = Calendar.getInstance().apply {
                timeInMillis = config.specificDateMillis
                set(Calendar.HOUR_OF_DAY, config.startHour.coerceIn(0, 23))
                set(Calendar.MINUTE, config.startMinute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val stopCal = Calendar.getInstance().apply {
                timeInMillis = config.specificDateMillis
                set(Calendar.HOUR_OF_DAY, config.stopHour.coerceIn(0, 23))
                set(Calendar.MINUTE, config.stopMinute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (stopMin <= startMin) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            return nowMs >= startCal.timeInMillis && nowMs < stopCal.timeInMillis
        }

        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return if (stopMin > startMin) {
            nowMin in startMin until stopMin
        } else {
            nowMin >= startMin || nowMin < stopMin
        }
    }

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
            scheduleWakeAlarm(
                context = context,
                alarmManager = alarmManager,
                triggerAtMs = startAtMs,
                pendingIntent = buildPendingIntent(context, ACTION_START_SCHEDULED, REQ_START),
            )
        }
        if (stopAtMs != null && stopAtMs > nowMs) {
            scheduleWakeAlarm(
                context = context,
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

    private fun scheduleWakeAlarm(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMs: Long,
        pendingIntent: PendingIntent,
    ) {
        if (canScheduleExactAlarms(context)) {
            val showIntent = PendingIntent.getActivity(
                context,
                REQ_SHOW_APP,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val usedAlarmClock = runCatching {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAtMs, showIntent),
                    pendingIntent,
                )
                true
            }.getOrDefault(false)
            if (usedAlarmClock) return

            val usedExact = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
                }
                true
            }.getOrDefault(false)
            if (usedExact) return
        }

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
                acquire(20_000L)
            }
        }.getOrNull()

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val repo = BtechPreferencesRepository(appContext)
                val saved = runCatching { repo.dataFlow.first() }.getOrNull() ?: return@launch
                val schedule = saved.robotSchedule
                if (!saved.hasRobot || !schedule.enabled || schedule.mode != RobotScheduleMode.AUTO) {
                    return@launch
                }

                when (action) {
                    RobotScheduleManager.ACTION_START_SCHEDULED -> {
                        startRobotSafely(
                            appContext = appContext,
                            botName = saved.botName,
                            notifyAlerts = saved.allowTradingNotifications && saved.activeRobotAlertsEnabled,
                        )
                    }
                    RobotScheduleManager.ACTION_STOP_SCHEDULED -> {
                        withContext(Dispatchers.Main.immediate) {
                            BtechOverlayService.stopScheduled(appContext)
                        }
                        if (saved.allowTradingNotifications && saved.activeRobotAlertsEnabled) {
                            BtechNotificationHelper.postSignalNotification(
                                context = appContext,
                                title = "${saved.botName} · Schedule Stopped",
                                body = "Robot stopped automatically at ${RobotScheduleManager.formatTime(schedule.stopHour, schedule.stopMinute)}.",
                                channelId = BtechNotificationHelper.CHANNEL_ROBOT_EXECUTION,
                            )
                        }
                    }
                    Intent.ACTION_BOOT_COMPLETED,
                    Intent.ACTION_LOCKED_BOOT_COMPLETED,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED,
                    Intent.ACTION_MY_PACKAGE_REPLACED,
                    AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED -> {
                        val withinWindow = RobotScheduleManager.isCurrentlyWithinWindow(schedule)
                        if (withinWindow && !OverlayStateBus.snapshot.value.isRunning) {
                            startRobotSafely(
                                appContext = appContext,
                                botName = saved.botName,
                                notifyAlerts = saved.allowTradingNotifications && saved.activeRobotAlertsEnabled,
                            )
                        } else if (!withinWindow && OverlayStateBus.snapshot.value.isRunning) {
                            withContext(Dispatchers.Main.immediate) {
                                BtechOverlayService.stopScheduled(appContext)
                            }
                        }
                    }
                }

                if (schedule.repeatDaily) {
                    RobotScheduleManager.applySchedule(appContext, schedule)
                } else if (action == RobotScheduleManager.ACTION_STOP_SCHEDULED) {
                    repo.saveRobotSchedule(schedule.copy(enabled = false))
                } else {
                    RobotScheduleManager.applySchedule(appContext, schedule)
                }
            } finally {
                runCatching {
                    if (wakeLock?.isHeld == true) wakeLock.release()
                }
                pendingResult.finish()
            }
        }
    }

    private suspend fun startRobotSafely(
        appContext: Context,
        botName: String,
        notifyAlerts: Boolean,
    ) {
        if (!BtechOverlayService.canDrawOverlays(appContext)) {
            val msg = "Auto schedule skipped start: Display Over Other Apps permission is missing."
            OverlayStateBus.appendLog(msg, isError = true)
            if (notifyAlerts) {
                BtechNotificationHelper.postSignalNotification(
                    context = appContext,
                    title = "$botName · Schedule Blocked",
                    body = msg,
                    channelId = BtechNotificationHelper.CHANNEL_ROBOT_EXECUTION,
                )
            }
            return
        }

        val startErr = withContext(Dispatchers.Main.immediate) {
            runCatching {
                BtechOverlayService.startScheduled(appContext)
            }.exceptionOrNull()
        }
        if (startErr != null) {
            val msg = "Auto schedule could not start robot while backgrounded (${startErr.javaClass.simpleName}). Allow Exact Alarms & Unrestricted Battery for BTECH FINANCE."
            OverlayStateBus.appendLog(msg, isError = true)
            if (notifyAlerts) {
                BtechNotificationHelper.postSignalNotification(
                    context = appContext,
                    title = "$botName · Schedule Start Blocked",
                    body = msg,
                    channelId = BtechNotificationHelper.CHANNEL_ROBOT_EXECUTION,
                )
            }
        } else if (notifyAlerts) {
            BtechNotificationHelper.postSignalNotification(
                context = appContext,
                title = "$botName · Schedule Started",
                body = "Robot started automatically on schedule.",
                channelId = BtechNotificationHelper.CHANNEL_ROBOT_EXECUTION,
            )
        }
    }
}
