package com.app.sakinah

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.app.sakinah.core.data.PrayerAndQiblaEngine
import com.app.sakinah.core.model.PrayerCalculationMethod
import com.app.sakinah.core.model.SAKINAH_CITIES
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class SakinahPrayerWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cityId = prefs.getString(KEY_CITY_ID, "makkah") ?: "makkah"
        val methodId = prefs.getString(KEY_METHOD_ID, PrayerCalculationMethod.UMM_AL_QURA.id) ?: PrayerCalculationMethod.UMM_AL_QURA.id
        val asrHanafi = prefs.getBoolean(KEY_ASR_HANAFI, false)
        val hasCustomLoc = prefs.getBoolean(KEY_HAS_CUSTOM_LOC, false)
        val city = SAKINAH_CITIES.firstOrNull { it.id == cityId } ?: SAKINAH_CITIES.first()
        val method = PrayerCalculationMethod.fromId(methodId)

        val lat = if (hasCustomLoc) java.lang.Double.longBitsToDouble(prefs.getLong(KEY_CUSTOM_LAT, 0L)) else city.latitude
        val lon = if (hasCustomLoc) java.lang.Double.longBitsToDouble(prefs.getLong(KEY_CUSTOM_LON, 0L)) else city.longitude
        val tzOffsetHours = if (hasCustomLoc) {
            TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
        } else {
            city.tzOffsetHours
        }
        val locationLabel = if (hasCustomLoc) {
            prefs.getString(KEY_CUSTOM_LABEL, "").orEmpty().ifBlank { "موقعي الحالي" }
        } else {
            city.nameAr
        }

        val cal = Calendar.getInstance()
        val day = PrayerAndQiblaEngine.computePrayerTimes(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latDeg = lat,
            lonDeg = lon,
            tzOffsetHours = tzOffsetHours,
            method = method,
            asrHanafi = asrHanafi,
        )
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val (nextName, remainingMin) = PrayerAndQiblaEngine.findNextPrayer(day, nowMin)
        val nextClockMin = when (nextName) {
            "الفجر" -> day.fajrMinutes
            "الظهر" -> day.dhuhrMinutes
            "العصر" -> day.asrMinutes
            "المغرب" -> day.maghribMinutes
            else -> day.ishaMinutes
        }
        val clockStr = formatMinutesClock(nextClockMin)
        val remStr = formatRemainingAr(remainingMin)

        for (widgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_sakinah_prayer)
            views.setTextViewText(R.id.widget_sakinah_city, "سَكينة · $locationLabel")
            views.setTextViewText(R.id.widget_sakinah_next_name, "الصلاة القادمة: $nextName")
            views.setTextViewText(R.id.widget_sakinah_next_time, clockStr)
            views.setTextViewText(R.id.widget_sakinah_remaining, "المتبقي $remStr")

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pending = PendingIntent.getActivity(
                context,
                201,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_sakinah_root, pending)
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    companion object {
        private const val PREFS_NAME = "sakinah_prayer_widget_prefs"
        private const val KEY_CITY_ID = "city_id"
        private const val KEY_METHOD_ID = "method_id"
        private const val KEY_ASR_HANAFI = "asr_hanafi"
        private const val KEY_HAS_CUSTOM_LOC = "has_custom_loc"
        private const val KEY_CUSTOM_LAT = "custom_lat_bits"
        private const val KEY_CUSTOM_LON = "custom_lon_bits"
        private const val KEY_CUSTOM_LABEL = "custom_label"

        fun formatMinutesClock(totalMinutes: Int): String {
            val safe = ((totalMinutes % 1440) + 1440) % 1440
            val h = safe / 60
            val m = safe % 60
            return String.format(Locale.US, "%02d:%02d", h, m)
        }

        fun formatRemainingAr(remainingMinutes: Int): String {
            val h = remainingMinutes / 60
            val m = remainingMinutes % 60
            return when {
                h > 0 && m > 0 -> "$h س و $m د"
                h > 0 -> "$h ساعة"
                else -> "$m دقيقة"
            }
        }

        fun syncAndRefresh(
            context: Context,
            cityId: String,
            methodId: String,
            asrHanafi: Boolean,
            customLat: Double? = null,
            customLon: Double? = null,
            customLabel: String = "",
        ) {
            runCatching {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_CITY_ID, cityId)
                    .putString(KEY_METHOD_ID, methodId)
                    .putBoolean(KEY_ASR_HANAFI, asrHanafi)
                    .apply {
                        if (customLat != null && customLon != null) {
                            putBoolean(KEY_HAS_CUSTOM_LOC, true)
                            putLong(KEY_CUSTOM_LAT, java.lang.Double.doubleToRawLongBits(customLat))
                            putLong(KEY_CUSTOM_LON, java.lang.Double.doubleToRawLongBits(customLon))
                            putString(KEY_CUSTOM_LABEL, customLabel)
                        } else {
                            putBoolean(KEY_HAS_CUSTOM_LOC, false)
                            remove(KEY_CUSTOM_LAT)
                            remove(KEY_CUSTOM_LON)
                            remove(KEY_CUSTOM_LABEL)
                        }
                    }
                    .apply()
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, SakinahPrayerWidget::class.java))
                if (ids.isNotEmpty()) {
                    val intent = Intent(context, SakinahPrayerWidget::class.java).apply {
                        action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                    }
                    context.sendBroadcast(intent)
                }
            }
        }
    }
}
