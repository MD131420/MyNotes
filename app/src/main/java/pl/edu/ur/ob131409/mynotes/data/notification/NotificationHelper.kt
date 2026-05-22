package pl.edu.ur.ob131409.mynotes.data.notification // ✅ Poprawiony pakiet (zgodny z Twoim folderem)

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

object NotificationHelper {

    private const val TAG = "NotificationHelper"

    fun scheduleNotification(
        context: Context,
        noteId: Long,
        noteTitle: String,
        noteContent: String,
        reminderTime: Long
    ) {
        val currentTime = System.currentTimeMillis()

        if (reminderTime <= currentTime + 5000L) {
            Log.d(TAG, "Ignorowanie alarmu dla notatki $noteId - czas jest w przeszłości.")
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.e(TAG, "Brak uprawnień do dokładnych alarmów (SCHEDULE_EXACT_ALARM)")
                return
            }
        }

        // Upewnij się, że NotificationReceiver też jest w tym samym pakiecie
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("NOTE_ID", noteId)
            putExtra("NOTE_TITLE", noteTitle)
            putExtra("NOTE_CONTENT", noteContent)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            noteId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    reminderTime,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    reminderTime,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Błąd bezpieczeństwa: ${e.message}")
        }
    }

    fun cancelNotification(context: Context, noteId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            noteId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }
}