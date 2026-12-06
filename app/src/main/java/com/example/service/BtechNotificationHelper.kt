package com.example.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.TradeDirection
import java.util.concurrent.atomic.AtomicInteger

object BtechNotificationHelper {

    const val CHANNEL_TRADING_ALERTS = "btech_trading_alerts"
    const val CHANNEL_ROBOT_EXECUTION = "btech_robot_execution"

    private val nextNotificationId = AtomicInteger(4000)

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val tradingAlerts = NotificationChannel(
            CHANNEL_TRADING_ALERTS,
            context.getString(R.string.notif_channel_trading_alerts_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.notif_channel_trading_alerts_desc)
            enableVibration(true)
            setShowBadge(true)
        }

        val robotExecution = NotificationChannel(
            CHANNEL_ROBOT_EXECUTION,
            context.getString(R.string.notif_channel_robot_exec_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.notif_channel_robot_exec_desc)
            enableVibration(true)
            setShowBadge(true)
        }

        manager.createNotificationChannel(tradingAlerts)
        manager.createNotificationChannel(robotExecution)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun formatTradeInformationBody(
        direction: TradeDirection,
        symbol: String,
        takeProfit: String,
        stopLoss: String,
    ): String {
        val dir = direction.label.uppercase()
        val sym = symbol.trim().ifBlank { "XAUUSD" }.uppercase()
        val tp = takeProfit.trim().ifBlank { "0" }
        val sl = stopLoss.trim().ifBlank { "0" }
        return "$dir $sym TP : $tp SL : $sl"
    }

    fun postSignalNotification(
        context: Context,
        title: String,
        body: String,
        channelId: String = CHANNEL_TRADING_ALERTS,
    ): Boolean {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return false
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            nextNotificationId.get(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val largeIcon = loadBrandLargeIcon(context)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_btech_bubble_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setSubText(context.getString(R.string.app_name))
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (largeIcon != null) {
            builder.setLargeIcon(largeIcon)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        return try {
            NotificationManagerCompat.from(context).notify(
                nextNotificationId.getAndIncrement(),
                builder.build(),
            )
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun openAppNotificationSettings(context: Context) {
        ensureChannels(context)
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        runCatching { context.startActivity(intent) }
    }

    fun openChannelNotificationSettings(context: Context, channelId: String) {
        ensureChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val started = runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (started) return
        }
        openAppNotificationSettings(context)
    }

    private fun loadBrandLargeIcon(context: Context): Bitmap? {
        return runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.btech_logo)
        }.getOrNull()
    }
}
