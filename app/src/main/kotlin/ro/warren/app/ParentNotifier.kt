package ro.warren.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Notificările de sistem de pe telefonul părintelui. Textul spune doar copilul și categoria,
 * niciodată ce postări a văzut: exact cât e în `ParentMessage`.
 */
class ParentNotifier(private val context: Context) {

    init {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_SEVERE, "Semnale grave", NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "Când pe telefonul copilului apare un semnal grav, de exemplu autovătămare." },
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_DRIFT, "Derivă în feed", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "Când feed-ul copilului se schimbă susținut, câteva zile la rând." },
        )
    }

    val canNotify: Boolean
        get() = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun show(id: Int, pairId: String, severe: Boolean, title: String, text: String) {
        if (!canNotify) return
        val open = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(EXTRA_CHILD, pairId)
        val pending = PendingIntent.getActivity(
            context, id, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, if (severe) CHANNEL_SEVERE else CHANNEL_DRIFT)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(if (severe) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(id, notification) }
    }

    companion object {
        /** Copilul de deschis când părintele apasă pe notificare. */
        const val EXTRA_CHILD = "ro.warren.extra.CHILD"
        private const val CHANNEL_SEVERE = "severe"
        private const val CHANNEL_DRIFT = "drift"
    }
}
