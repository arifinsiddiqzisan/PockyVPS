package app.pockyvps.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import app.pockyvps.MainActivity

/** How visible the foreground-service notification is. Chosen in Settings. */
enum class NotificationMode {
    /** Full notification with Stop All / Open actions. */
    DETAILED,

    /** Silent, low-importance, collapsed by Android. The default. */
    MINIMAL,

    /**
     * As hidden as Android allows. A foreground service must always supply
     * a notification; on Android 13+ the user can revoke the notification
     * permission so it leaves the drawer. The settings UI explains this
     * and deep-links to system settings instead of promising removal.
     */
    HIDDEN,
}

/**
 * Foreground service that keeps script processes alive in the background.
 * Script process management itself lives in the runtime layer; this
 * service owns the foreground state and its notification.
 */
class ScriptService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ALL) {
            app.pockyvps.runtime.ScriptManager.stopAll(this)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        val runningCount = intent?.getIntExtra(EXTRA_RUNNING_COUNT, 0) ?: 0
        val mode = NotificationMode.valueOf(
            intent?.getStringExtra(EXTRA_MODE) ?: NotificationMode.MINIMAL.name
        )
        val notification = buildNotification(runningCount, mode)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        return START_STICKY
    }

    private fun buildNotification(runningCount: Int, mode: NotificationMode): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        val channelId = when (mode) {
            NotificationMode.DETAILED -> CHANNEL_DETAILED
            NotificationMode.MINIMAL, NotificationMode.HIDDEN -> CHANNEL_MINIMAL
        }
        val importance = when (mode) {
            NotificationMode.DETAILED -> NotificationManager.IMPORTANCE_LOW
            NotificationMode.MINIMAL, NotificationMode.HIDDEN ->
                NotificationManager.IMPORTANCE_MIN
        }
        manager.createNotificationChannel(
            NotificationChannel(channelId, "Running scripts", importance).apply {
                description = "Shows while PockyVPS keeps scripts running"
                setShowBadge(false)
            }
        )

        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("PockyVPS")
            .setContentText(
                if (runningCount == 1) "1 script running"
                else "$runningCount scripts running"
            )
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .setShowWhen(false)

        if (mode == NotificationMode.DETAILED) {
            val stopIntent = PendingIntent.getService(
                this,
                1,
                Intent(this, ScriptService::class.java).setAction(ACTION_STOP_ALL),
                PendingIntent.FLAG_IMMUTABLE,
            )
            builder.addAction(0, "Stop all", stopIntent)
            builder.addAction(0, "Open", openIntent)
        }
        return builder.build()
    }

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_DETAILED = "scripts_detailed"
        private const val CHANNEL_MINIMAL = "scripts_minimal"
        const val ACTION_STOP_ALL = "app.pockyvps.STOP_ALL"
        private const val EXTRA_RUNNING_COUNT = "running_count"
        private const val EXTRA_MODE = "notification_mode"

        fun start(context: Context, runningCount: Int, mode: NotificationMode) {
            val intent = Intent(context, ScriptService::class.java)
                .putExtra(EXTRA_RUNNING_COUNT, runningCount)
                .putExtra(EXTRA_MODE, mode.name)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, ScriptService::class.java))
        }
    }
}
