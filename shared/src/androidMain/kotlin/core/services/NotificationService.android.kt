package core.services

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import core.utils.AppContextHolder

actual object NotificationService {

    private const val CHANNEL_ID = "doneflow_reminders"
    private const val CHANNEL_NAME = "Task Reminders"
    private const val CHANNEL_DESC = "Reminders for upcoming tasks"

    fun createNotificationChannel() {
        val ctx = AppContextHolder.context ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
            }
            val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    actual fun requestPermission() {
        // On Android 13+ (API 33), POST_NOTIFICATIONS permission is needed.
        // This is declared in AndroidManifest and can be requested from the Activity.
        // We create the channel here which is sufficient for API < 33.
        createNotificationChannel()
    }

    actual fun scheduleReminder(id: Int, title: String, isoDateTime: String) {
        val ctx = AppContextHolder.context ?: return
        val triggerMillis = parseIsoToMillis(isoDateTime) ?: return
        if (triggerMillis <= System.currentTimeMillis()) return

        val intent = Intent(ctx, TaskReminderReceiver::class.java).apply {
            putExtra("notification_id", id)
            putExtra("task_title", title)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            ctx,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            // Fallback for Android 14+ if user hasn't granted SCHEDULE_EXACT_ALARM
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        }
    }

    actual fun cancelReminder(id: Int) {
        val ctx = AppContextHolder.context ?: return
        val intent = Intent(ctx, TaskReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            ctx,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }

    /**
     * Parse "yyyy-MM-dd'T'HH:mm:ss" to epoch millis without java.text (uses simple parsing)
     */
    private fun parseIsoToMillis(iso: String): Long? {
        return try {
            // Format: 2025-07-20T14:30:00
            val parts = iso.split("T")
            if (parts.size != 2) return null
            val dateParts = parts[0].split("-").map { it.toInt() }
            val timeParts = parts[1].split(":").map { it.toInt() }
            val cal = java.util.Calendar.getInstance()
            cal.set(dateParts[0], dateParts[1] - 1, dateParts[2], timeParts[0], timeParts[1], 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            cal.timeInMillis
        } catch (e: Exception) {
            null
        }
    }
}

/**
 * BroadcastReceiver that fires when the alarm triggers and shows the notification.
 */
class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notificationId = intent.getIntExtra("notification_id", 0)
        val taskTitle = intent.getStringExtra("task_title") ?: "Task Reminder"

        val notification = NotificationCompat.Builder(context, "doneflow_reminders")
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Task Reminder ⏰")
            .setContentText(taskTitle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = NotificationManagerCompat.from(context)
        try {
            manager.notify(notificationId, notification)
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}
