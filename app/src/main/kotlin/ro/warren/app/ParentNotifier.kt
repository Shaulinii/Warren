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
import ro.warren.model.RiskCategory
import ro.warren.model.WarrenAlert
import kotlin.math.roundToInt

/**
 * Afișează o notificare Android pe telefonul părintelui atunci când sosește o alertă prin releu,
 * respectând politica de cooldown și ID-urile stabile din [NotificationPolicy].
 */
class ParentNotifier(
    private val context: Context,
    private val policy: NotificationPolicy,
) {
    fun notify(alert: WarrenAlert, scopeKey: String = "", childName: String? = null) {
        val decision = synchronized(policy) { policy.evaluate(alert, scopeKey) }
        if (decision == NotificationDecision.SKIP) return

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }

            ensureChannel()

            val notificationId = NotificationPolicy.notificationIdFor(alert, scopeKey)
            val prefix = childName?.takeIf { it.isNotBlank() }?.let { "$it · " }.orEmpty()
            val (icon, title, body) = when (alert) {
                is WarrenAlert.Drift -> Triple(
                    android.R.drawable.ic_dialog_info,
                    "${prefix}Ceva s-a schimbat în feed",
                    "În ultimele ${alert.sustainedDays} zile, ${(alert.currentShare * 100).roundToInt()}% " +
                        "din feed a fost despre ${alert.category.labelRo}.",
                )
                is WarrenAlert.SevereSignal -> Triple(
                    android.R.drawable.ic_dialog_alert,
                    "${prefix}Semnal grav detectat",
                    "Copilul a văzut conținut îngrijorător (${alert.category.labelRo}). " +
                        "Warren i-a arătat resursele de ajutor.",
                )
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(icon)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            if (decision == NotificationDecision.UPDATE_SILENTLY) {
                builder.setSilent(true).setOnlyAlertOnce(true)
            }

            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }

    fun cancel(alert: WarrenAlert, scopeKey: String = "") {
        runCatching {
            NotificationManagerCompat.from(context).cancel(NotificationPolicy.notificationIdFor(alert, scopeKey))
        }
    }

    private fun ensureChannel() {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Alerte Warren",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Notificări când apare o schimbare susținută sau un semnal grav în feed."
        }
        manager.createNotificationChannel(channel)
    }

    private val RiskCategory.labelRo: String
        get() = when (this) {
            RiskCategory.BODY_IMAGE -> "diete extreme și imaginea corpului"
            RiskCategory.SELF_HARM -> "autovătămare"
            RiskCategory.DANGEROUS_CHALLENGES -> "provocări periculoase"
            RiskCategory.VIOLENCE -> "violență"
            RiskCategory.GAMBLING -> "jocuri de noroc și pariuri"
            RiskCategory.SUBSTANCES -> "alcool și droguri"
            RiskCategory.EXTREMISM -> "extremism și discurs de ură"
        }

    private companion object {
        const val CHANNEL_ID = "warren_parent_alerts"
    }
}
