package si.whitesmoke.obd.background

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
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
import si.whitesmoke.obd.MainActivity
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.string

/** Obvestila (FS-OZD): tiho stalno obvestilo o povezavi in glasno opozorilo ob nevarni vrednosti. */
object Notifications {
    const val ONGOING_ID = 1
    private const val ALERT_ID = 100
    private const val CH_ONGOING = "connection"
    private const val CH_ALERT = "alerts"

    private fun channels(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CH_ONGOING, string(R.string.bg_channel), NotificationManager.IMPORTANCE_LOW))
        nm.createNotificationChannel(NotificationChannel(CH_ALERT, string(R.string.alert_channel), NotificationManager.IMPORTANCE_HIGH))
    }

    private fun open(ctx: Context): PendingIntent = PendingIntent.getActivity(
        ctx, 0, Intent(ctx, MainActivity::class.java).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE)

    fun ongoing(ctx: Context, text: String): Notification {
        channels(ctx)
        val stop = PendingIntent.getService(ctx, 1, Intent(ctx, ConnectionService::class.java).setAction(ConnectionService.ACTION_STOP), PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(ctx, CH_ONGOING)
            .setSmallIcon(si.whitesmoke.obd.R.drawable.ic_stat_car).setContentTitle(string(R.string.bg_title)).setContentText(text)
            .setContentIntent(open(ctx)).setOngoing(true).setOnlyAlertOnce(true).setSilent(true).setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(0, string(R.string.disconnect), stop).build()
    }

    fun canNotify(ctx: Context) = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission") // preveri canNotify
    fun alert(ctx: Context, title: String, text: String) {
        if (!canNotify(ctx)) return
        channels(ctx)
        val n = NotificationCompat.Builder(ctx, CH_ALERT)
            .setSmallIcon(si.whitesmoke.obd.R.drawable.ic_stat_car).setContentTitle(title).setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text)).setContentIntent(open(ctx)).setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH).setDefaults(NotificationCompat.DEFAULT_ALL).setCategory(NotificationCompat.CATEGORY_ALARM).build()
        NotificationManagerCompat.from(ctx).notify(ALERT_ID + (title.hashCode() and 0xFFFF), n)
    }
}
