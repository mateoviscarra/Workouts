package com.mateoviscarra.cadence.network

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
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.mateoviscarra.cadence.MainActivity

private const val TAG = "AiAnalysisFgService"

class AiAnalysisForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannels(this)

        when (intent?.action) {
            ACTION_STOP -> {
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_UPDATE -> {
                val status = intent.getStringExtra(EXTRA_STATUS) ?: DEFAULT_STATUS
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(ONGOING_NOTIFICATION_ID, buildOngoingNotification(this, status))
                return START_NOT_STICKY
            }
            else -> {
                val status = intent?.getStringExtra(EXTRA_STATUS) ?: DEFAULT_STATUS
                val notification = buildOngoingNotification(this, status)
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        ServiceCompat.startForeground(
                            this,
                            ONGOING_NOTIFICATION_ID,
                            notification,
                            ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
                        )
                    } else {
                        startForeground(ONGOING_NOTIFICATION_ID, notification)
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Unable to start foreground service: ${e.message}")
                    stopSelf()
                }
                return START_NOT_STICKY
            }
        }
    }

    override fun onTimeout(startId: Int) {
        Log.w(TAG, "Short foreground service timed out (startId=$startId)")
        AiAnalysisCoordinator.onForegroundServiceTimeout(this)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    companion object {
        const val CHANNEL_PROGRESS = "cadence_ai_progress"
        const val CHANNEL_RESULT = "cadence_ai_result"
        const val EXTRA_OPEN_NUTRITION = "extra_open_nutrition"

        private const val ACTION_START = "com.mateoviscarra.cadence.action.AI_FG_START"
        private const val ACTION_UPDATE = "com.mateoviscarra.cadence.action.AI_FG_UPDATE"
        private const val ACTION_STOP = "com.mateoviscarra.cadence.action.AI_FG_STOP"
        private const val EXTRA_STATUS = "extra_status"
        private const val DEFAULT_STATUS = "Analyzing with Gemini AI..."
        private const val ONGOING_NOTIFICATION_ID = 4201
        private const val RESULT_NOTIFICATION_ID = 4202

        fun start(context: Context, statusText: String) {
            val appContext = context.applicationContext
            ensureChannels(appContext)
            val intent = Intent(appContext, AiAnalysisForegroundService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_STATUS, statusText)
            }
            try {
                ContextCompat.startForegroundService(appContext, intent)
            } catch (e: Exception) {
                Log.w(TAG, "startForegroundService failed: ${e.message}")
            }
        }

        fun updateNotification(context: Context, statusText: String) {
            val appContext = context.applicationContext
            ensureChannels(appContext)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(ONGOING_NOTIFICATION_ID, buildOngoingNotification(appContext, statusText))
        }

        fun stop(context: Context) {
            val appContext = context.applicationContext
            try {
                appContext.stopService(Intent(appContext, AiAnalysisForegroundService::class.java))
            } catch (e: Exception) {
                Log.w(TAG, "stopService failed: ${e.message}")
            }
        }

        fun postResultNotification(
            context: Context,
            title: String,
            body: String,
            isError: Boolean = false
        ) {
            val appContext = context.applicationContext
            ensureChannels(appContext)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(appContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            val openIntent = Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_NUTRITION, true)
            }
            val pendingIntent = PendingIntent.getActivity(
                appContext,
                RESULT_NOTIFICATION_ID,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(appContext, CHANNEL_RESULT)
                .setSmallIcon(android.R.drawable.ic_menu_info_details)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(if (isError) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)
                .build()
            NotificationManagerCompat.from(appContext).notify(RESULT_NOTIFICATION_ID, notification)
        }

        private fun ensureChannels(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(CHANNEL_PROGRESS) == null) {
                    val progressChannel = NotificationChannel(
                        CHANNEL_PROGRESS,
                        "AI Analysis Progress",
                        NotificationManager.IMPORTANCE_LOW
                    ).apply {
                        description = "Shows progress while Gemini AI analyzes your meal or menu in the background."
                        setShowBadge(false)
                    }
                    nm.createNotificationChannel(progressChannel)
                }
                if (nm.getNotificationChannel(CHANNEL_RESULT) == null) {
                    val resultChannel = NotificationChannel(
                        CHANNEL_RESULT,
                        "AI Analysis Results",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "Notifies you when a background Gemini AI meal or menu analysis finishes."
                    }
                    nm.createNotificationChannel(resultChannel)
                }
            }
        }

        private fun buildOngoingNotification(context: Context, statusText: String): Notification {
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_NUTRITION, true)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                ONGOING_NOTIFICATION_ID,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            return NotificationCompat.Builder(context, CHANNEL_PROGRESS)
                .setSmallIcon(android.R.drawable.ic_popup_sync)
                .setContentTitle("Cadence AI Analysis")
                .setContentText(statusText)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setProgress(0, 0, true)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build()
        }
    }
}
