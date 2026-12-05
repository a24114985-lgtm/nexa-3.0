package com.nexa.assistant.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.nexa.assistant.MainActivity
import com.nexa.assistant.NexaApp
import com.nexa.assistant.R

/**
 * Keeps Nexa alive in the background (so it keeps listening for "Hey Nexa" and keeps finishing tasks
 * after it opens other apps). Android shows a small permanent notification while this runs.
 */
class NexaForegroundService : Service() {

    companion object {
        const val CHANNEL = "nexa_background"
        const val NOTIF_ID = 4201
        const val ACTION_STOP_WAKE = "com.nexa.assistant.STOP_WAKE"

        fun start(ctx: Context) {
            try {
                ContextCompat.startForegroundService(ctx, Intent(ctx, NexaForegroundService::class.java))
            } catch (e: Exception) {
                NexaApp.engine()?.log("Could not start the background service: ${e.message}")
            }
        }

        fun stop(ctx: Context) {
            try {
                ctx.stopService(Intent(ctx, NexaForegroundService::class.java))
            } catch (_: Exception) {
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "Nexa background", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    private fun buildNotification(): Notification {
        val engine = NexaApp.engine()
        val wake = engine?.settings?.value?.wakeEnabled == true
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stop = PendingIntent.getService(
            this, 1, Intent(this, NexaForegroundService::class.java).setAction(ACTION_STOP_WAKE),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val b = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_nexa)
            .setContentTitle(if (wake) "Nexa is listening" else "Nexa is working")
            .setContentText(if (wake) "Say \"Hey Nexa\" any time." else "Finishing your task…")
            .setContentIntent(open)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
        if (wake) b.addAction(0, "Stop listening", stop)
        return b.build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_WAKE) {
            NexaApp.engine()?.setWake(false)
            stopSelf()
            return START_NOT_STICKY
        }
        try {
            ServiceCompat.startForeground(
                this, NOTIF_ID, buildNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
        } catch (e: Exception) {
            NexaApp.engine()?.log("Background service refused to start: ${e.message}")
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

/** Handles the Allow / Deny buttons of the confirmation notification (used when Nexa is not on screen). */
class ConfirmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NexaApp.engine()?.answerConfirm(intent.action == ConfirmNotifier.ACTION_ALLOW)
        ConfirmNotifier.cancel(context)
    }
}

object ConfirmNotifier {
    const val CHANNEL = "nexa_confirm"
    const val ID = 4202
    const val ACTION_ALLOW = "com.nexa.assistant.CONFIRM_ALLOW"
    const val ACTION_DENY = "com.nexa.assistant.CONFIRM_DENY"

    fun show(ctx: Context, title: String, detail: String) {
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.createNotificationChannel(NotificationChannel(CHANNEL, "Nexa confirmations", NotificationManager.IMPORTANCE_HIGH))
            }
            fun pi(action: String, code: Int) = PendingIntent.getBroadcast(
                ctx, code,
                Intent(ctx, ConfirmReceiver::class.java).setAction(action),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val n = NotificationCompat.Builder(ctx, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_nexa)
                .setContentTitle(title)
                .setContentText(detail)
                .setStyle(NotificationCompat.BigTextStyle().bigText(detail))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .addAction(0, "Allow", pi(ACTION_ALLOW, 10))
                .addAction(0, "Deny", pi(ACTION_DENY, 11))
                .build()
            NotificationManagerCompat.from(ctx).notify(ID, n)
        } catch (_: Exception) {
        }
    }

    fun cancel(ctx: Context) {
        try {
            NotificationManagerCompat.from(ctx).cancel(ID)
        } catch (_: Exception) {
        }
    }
}
