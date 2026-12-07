package com.app.sakinah.reminders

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
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.app.sakinah.MainActivity
import com.app.sakinah.core.model.ReadingSettings
import java.util.Calendar
import java.util.concurrent.TimeUnit

class SakinahReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "تذكير سَكينة"
        val body = inputData.getString(KEY_BODY) ?: "وقت الذكر والورد اليومي الموثّق."
        val notifId = inputData.getInt(KEY_ID, 1001)

        ensureChannel(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            applicationContext,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(notifId, notification)
        }
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "sakinah-reminders"
        private const val KEY_TITLE = "title"
        private const val KEY_BODY = "body"
        private const val KEY_ID = "notif_id"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "تذكيرات سَكينة (الأذكار والورد)",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "تذكيرات محلية لأذكار الصباح والمساء والصلاة على النبي ﷺ والورد اليومي دون إنترنت."
                }
                mgr.createNotificationChannel(ch)
            }
        }

        fun syncSchedules(context: Context, settings: ReadingSettings) {
            ensureChannel(context)
            val wm = WorkManager.getInstance(context)

            scheduleOrCancelDaily(
                wm = wm,
                uniqueName = "sakinah_morning_adhkar",
                enabled = settings.morningReminderEnabled,
                targetHour = settings.morningHour,
                title = "أذكار الصباح — سَكينة",
                body = "ابدأ يومك بأذكار الصباح الموثّقة من حصن المسلم والصحيحين.",
                notifId = 2001,
            )
            scheduleOrCancelDaily(
                wm = wm,
                uniqueName = "sakinah_evening_adhkar",
                enabled = settings.eveningReminderEnabled,
                targetHour = settings.eveningHour,
                title = "أذكار المساء — سَكينة",
                body = "تذكير لطيف بأذكار المساء الموثّقة قبل الغروب وبعد العصر.",
                notifId = 2002,
            )
            scheduleOrCancelDaily(
                wm = wm,
                uniqueName = "sakinah_daily_ward",
                enabled = settings.wardReminderEnabled,
                targetHour = settings.wardHour,
                title = "وردك اليومي — سَكينة",
                body = "حافظ على سلسلة وردك القرآني اليومي الهادئ.",
                notifId = 2003,
            )
            if (settings.salawatReminderEnabled) {
                val data = Data.Builder()
                    .putString(KEY_TITLE, "الصلاة على النبي ﷺ")
                    .putString(KEY_BODY, "اللهم صلِّ وسلم على نبينا محمد — من صلى عليَّ واحدة صلى الله عليه عشراً (صحيح مسلم ٤٠٨).")
                    .putInt(KEY_ID, 2004)
                    .build()
                val req = PeriodicWorkRequestBuilder<SakinahReminderWorker>(6, TimeUnit.HOURS)
                    .setInputData(data)
                    .build()
                wm.enqueueUniquePeriodicWork("sakinah_salawat", ExistingPeriodicWorkPolicy.UPDATE, req)
            } else {
                wm.cancelUniqueWork("sakinah_salawat")
            }
        }

        private fun scheduleOrCancelDaily(
            wm: WorkManager,
            uniqueName: String,
            enabled: Boolean,
            targetHour: Int,
            title: String,
            body: String,
            notifId: Int,
        ) {
            if (!enabled) {
                wm.cancelUniqueWork(uniqueName)
                return
            }
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, targetHour.coerceIn(0, 23))
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
            }
            val delayMs = (target.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)
            val data = Data.Builder()
                .putString(KEY_TITLE, title)
                .putString(KEY_BODY, body)
                .putInt(KEY_ID, notifId)
                .build()
            val req = PeriodicWorkRequestBuilder<SakinahReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .build()
            wm.enqueueUniquePeriodicWork(uniqueName, ExistingPeriodicWorkPolicy.UPDATE, req)
        }
    }
}
