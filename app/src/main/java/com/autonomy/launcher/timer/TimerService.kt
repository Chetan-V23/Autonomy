package com.autonomy.launcher.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.autonomy.launcher.ui.LauncherActivity
import java.util.Locale

class TimerService : Service() {

    companion object {
        const val CHANNEL_ID = "autonomy_timer"
        const val NOTIFICATION_ID = 4242
        const val EXTRA_TIMER_EXPIRED = "EXTRA_TIMER_EXPIRED"
        const val TIMER_DURATION_MS = 10 * 60 * 1000L // 10 minutes
        const val TIMER_INTERVAL_MS = 1000L
    }

    private var countDownTimer: CountDownTimer? = null
    private var floatingTimerView: FloatingTimerView? = null
    private var notificationManager: NotificationManager? = null

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
        floatingTimerView = FloatingTimerView(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (countDownTimer == null) {
            startTimer()
        }
        return START_STICKY
    }

    private fun startTimer() {
        val durationMinutes = com.autonomy.launcher.data.prefs.SettingsPreferences.getTimerDurationMinutes()
        val durationMs = durationMinutes * 60 * 1000L

        // Start Foreground Service with initial notification
        val initialTimeStr = formatTime(durationMs)
        val notification = buildNotification(initialTimeStr)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID, 
                notification, 
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        // Show overlay if overlay permission is granted
        if (Settings.canDrawOverlays(this)) {
            floatingTimerView?.show()
            floatingTimerView?.updateTime(initialTimeStr)
        }

        countDownTimer = object : CountDownTimer(durationMs, TIMER_INTERVAL_MS) {
            override fun onTick(millisUntilFinished: Long) {
                val timeStr = formatTime(millisUntilFinished)
                
                // Update notification
                notificationManager?.notify(NOTIFICATION_ID, buildNotification(timeStr))
                
                // Update overlay if visible, or show if permission granted mid-timer
                if (Settings.canDrawOverlays(this@TimerService)) {
                    floatingTimerView?.show()
                    floatingTimerView?.updateTime(timeStr)
                } else {
                    floatingTimerView?.hide()
                }
            }

            override fun onFinish() {
                onTimerExpired()
            }
        }.start()
    }

    private fun onTimerExpired() {
        val intent = Intent(this@TimerService, LauncherActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_TIMER_EXPIRED, true)
        }
        startActivity(intent)
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Autonomy Timer",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows remaining time for unproductive sessions"
            }
            notificationManager?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(timeStr: String): Notification {
        val intent = Intent(this, LauncherActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Unproductive session active")
            .setContentText("Remaining time: $timeStr")
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun formatTime(millis: Long): String {
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        countDownTimer = null
        floatingTimerView?.hide()
        floatingTimerView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
