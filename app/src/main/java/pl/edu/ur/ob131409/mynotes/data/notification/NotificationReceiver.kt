package pl.edu.ur.ob131409.mynotes.data.notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import pl.edu.ur.ob131409.mynotes.MainActivity


class NotificationReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "NotificationReceiver"
        private const val CHANNEL_ID = "note_reminders_channel"
    }

    override fun onReceive(context: Context, intent: Intent) {
        // 1. Sprawdzamy, czy to sygnał startu systemu (żeby go zignorować)
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d(TAG, "Ignorowanie sygnału BOOT_COMPLETED (nie obsługujemy przywracania po restarcie)")
            return
        }

        // 2. Pobieramy ID. Domyślnie -1L (błąd).
        val noteId = intent.getLongExtra("NOTE_ID", -1L)
        val noteTitle = intent.getStringExtra("NOTE_TITLE") ?: "Reminder"
        val noteContent = intent.getStringExtra("NOTE_CONTENT") ?: ""

        // 3. KLUCZOWE ZABEZPIECZENIE: Jeśli nie ma poprawnego ID, nie rób nic.
        if (noteId == -1L) {
            Log.e(TAG, "Otrzymano puste powiadomienie (brak ID). Ignoruję.")
            return
        }

        Log.d(TAG, "Wyświetlanie powiadomienia dla ID: $noteId")
        createNotificationChannel(context)
        showNotification(context, noteId, noteTitle, noteContent)
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Note Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for note reminders"
                enableVibration(true)
                enableLights(true)
                lightColor = 0xFF00FF00.toInt()
                vibrationPattern = longArrayOf(0, 500, 200, 500)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(context: Context, noteId: Long, title: String, content: String) {
        val notificationIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("NOTE_ID", noteId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            noteId.toInt(),
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val vibrationPattern = longArrayOf(0, 500, 200, 500)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Pamiętaj, żeby zmienić na R.drawable.ic_launcher_foreground jeśli masz
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(vibrationPattern)
            .setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            .setLights(0xFF00FF00.toInt(), 1000, 1000)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(noteId.toInt(), notification)
    }
}