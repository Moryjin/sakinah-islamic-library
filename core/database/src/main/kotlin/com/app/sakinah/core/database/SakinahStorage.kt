package com.app.sakinah.core.database

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.app.sakinah.core.model.BookmarkItem
import com.app.sakinah.core.model.ReadingSettings
import com.app.sakinah.core.model.SakinahThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

private val Context.sakinahDataStore: DataStore<Preferences> by preferencesDataStore(name = "sakinah_prefs_v2")

class SakinahStorage(context: Context) {
    private val appContext = context.applicationContext
    val db: SakinahDatabase = SakinahDatabase.getInstance(appContext)
    private val dataStore = appContext.sakinahDataStore

    val readingSettings: Flow<ReadingSettings> = dataStore.data.map { p ->
        ReadingSettings(
            themeMode = runCatching {
                SakinahThemeMode.valueOf(p[KEY_THEME] ?: SakinahThemeMode.LIQUID_GLASS_DARK.name)
            }.getOrDefault(SakinahThemeMode.LIQUID_GLASS_DARK),
            fontSizeSp = (p[KEY_FONT_SIZE] ?: 20f).coerceIn(15f, 30f),
            lineHeightMultiplier = (p[KEY_LINE_HEIGHT] ?: 1.75f).coerceIn(1.4f, 2.2f),
            mushafFlowMode = p[KEY_MUSHAF_FLOW] ?: true,
            preferredReciterId = p[KEY_RECITER_ID] ?: "ar.alafasy",
            lastSurahNumber = (p[KEY_LAST_SURAH_NUM] ?: 1).coerceIn(1, 114),
            lastSurahName = p[KEY_LAST_SURAH_NAME] ?: "سُورَةُ ٱلْفَاتِحَةِ",
            dailyWardCompletedToday = p[KEY_WARD_DONE] ?: false,
            dailyWardDateKey = p[KEY_WARD_DATE].orEmpty(),
            dailyWardStreak = p[KEY_WARD_STREAK] ?: 0,
            tasbihTotalToday = p[KEY_TASBIH_TOTAL] ?: 0,
            tasbihDateKey = p[KEY_TASBIH_DATE].orEmpty(),
            selectedCityId = p[KEY_CITY_ID] ?: "makkah",
            customLat = p[KEY_CUSTOM_LAT],
            customLon = p[KEY_CUSTOM_LON],
            customLocationLabel = p[KEY_CUSTOM_LOC_LABEL].orEmpty(),
            prayerMethodId = p[KEY_PRAYER_METHOD] ?: "UMM_AL_QURA",
            asrHanafi = p[KEY_ASR_HANAFI] ?: false,
            morningReminderEnabled = p[KEY_REM_MORNING] ?: false,
            morningHour = p[KEY_REM_MORNING_H] ?: 7,
            eveningReminderEnabled = p[KEY_REM_EVENING] ?: false,
            eveningHour = p[KEY_REM_EVENING_H] ?: 17,
            salawatReminderEnabled = p[KEY_REM_SALAWAT] ?: false,
            wardReminderEnabled = p[KEY_REM_WARD] ?: false,
            wardHour = p[KEY_REM_WARD_H] ?: 21,
            khatmahTargetDays = (p[KEY_KHATMAH_DAYS] ?: 30).coerceIn(7, 365),
            khatmahCurrentPage = (p[KEY_KHATMAH_PAGE] ?: 1).coerceIn(1, 604),
            hifzBlurMode = p[KEY_HIFZ_BLUR] ?: false,
        )
    }

    val bookmarks: Flow<List<BookmarkItem>> = db.bookmarkDao().observeAll().map { rows ->
        rows.map { r ->
            BookmarkItem(
                id = r.id,
                title = r.title,
                subtitle = r.subtitle,
                kind = r.kind,
                route = r.route,
                sourceLabel = r.sourceLabel,
                sourceUrl = r.sourceUrl,
                savedAtMs = r.savedAtMs,
            )
        }
    }

    val downloads: Flow<List<DownloadRecordEntity>> = db.downloadDao().observeAll()

    suspend fun updateSettings(transform: (ReadingSettings) -> ReadingSettings) {
        dataStore.edit { p ->
            val current = ReadingSettings(
                themeMode = runCatching { SakinahThemeMode.valueOf(p[KEY_THEME] ?: SakinahThemeMode.LIQUID_GLASS_DARK.name) }
                    .getOrDefault(SakinahThemeMode.LIQUID_GLASS_DARK),
                fontSizeSp = p[KEY_FONT_SIZE] ?: 20f,
                lineHeightMultiplier = p[KEY_LINE_HEIGHT] ?: 1.75f,
                mushafFlowMode = p[KEY_MUSHAF_FLOW] ?: true,
                preferredReciterId = p[KEY_RECITER_ID] ?: "ar.alafasy",
                lastSurahNumber = p[KEY_LAST_SURAH_NUM] ?: 1,
                lastSurahName = p[KEY_LAST_SURAH_NAME] ?: "سُورَةُ ٱلْفَاتِحَةِ",
                dailyWardCompletedToday = p[KEY_WARD_DONE] ?: false,
                dailyWardDateKey = p[KEY_WARD_DATE].orEmpty(),
                dailyWardStreak = p[KEY_WARD_STREAK] ?: 0,
                tasbihTotalToday = p[KEY_TASBIH_TOTAL] ?: 0,
                tasbihDateKey = p[KEY_TASBIH_DATE].orEmpty(),
                selectedCityId = p[KEY_CITY_ID] ?: "makkah",
                customLat = p[KEY_CUSTOM_LAT],
                customLon = p[KEY_CUSTOM_LON],
                customLocationLabel = p[KEY_CUSTOM_LOC_LABEL].orEmpty(),
                prayerMethodId = p[KEY_PRAYER_METHOD] ?: "UMM_AL_QURA",
                asrHanafi = p[KEY_ASR_HANAFI] ?: false,
                morningReminderEnabled = p[KEY_REM_MORNING] ?: false,
                morningHour = p[KEY_REM_MORNING_H] ?: 7,
                eveningReminderEnabled = p[KEY_REM_EVENING] ?: false,
                eveningHour = p[KEY_REM_EVENING_H] ?: 17,
                salawatReminderEnabled = p[KEY_REM_SALAWAT] ?: false,
                wardReminderEnabled = p[KEY_REM_WARD] ?: false,
                wardHour = p[KEY_REM_WARD_H] ?: 21,
                khatmahTargetDays = (p[KEY_KHATMAH_DAYS] ?: 30).coerceIn(7, 365),
                khatmahCurrentPage = (p[KEY_KHATMAH_PAGE] ?: 1).coerceIn(1, 604),
                hifzBlurMode = p[KEY_HIFZ_BLUR] ?: false,
            )
            val next = transform(current)
            p[KEY_THEME] = next.themeMode.name
            p[KEY_FONT_SIZE] = next.fontSizeSp.coerceIn(15f, 30f)
            p[KEY_LINE_HEIGHT] = next.lineHeightMultiplier.coerceIn(1.4f, 2.2f)
            p[KEY_MUSHAF_FLOW] = next.mushafFlowMode
            p[KEY_RECITER_ID] = next.preferredReciterId
            p[KEY_LAST_SURAH_NUM] = next.lastSurahNumber.coerceIn(1, 114)
            p[KEY_LAST_SURAH_NAME] = next.lastSurahName
            p[KEY_WARD_DONE] = next.dailyWardCompletedToday
            p[KEY_WARD_DATE] = next.dailyWardDateKey
            p[KEY_WARD_STREAK] = next.dailyWardStreak
            p[KEY_TASBIH_TOTAL] = next.tasbihTotalToday
            p[KEY_TASBIH_DATE] = next.tasbihDateKey
            p[KEY_CITY_ID] = next.selectedCityId
            val lat = next.customLat
            val lon = next.customLon
            if (lat != null && lon != null) {
                p[KEY_CUSTOM_LAT] = lat
                p[KEY_CUSTOM_LON] = lon
            } else {
                p.remove(KEY_CUSTOM_LAT)
                p.remove(KEY_CUSTOM_LON)
            }
            p[KEY_CUSTOM_LOC_LABEL] = next.customLocationLabel
            p[KEY_PRAYER_METHOD] = next.prayerMethodId
            p[KEY_ASR_HANAFI] = next.asrHanafi
            p[KEY_REM_MORNING] = next.morningReminderEnabled
            p[KEY_REM_MORNING_H] = next.morningHour
            p[KEY_REM_EVENING] = next.eveningReminderEnabled
            p[KEY_REM_EVENING_H] = next.eveningHour
            p[KEY_REM_SALAWAT] = next.salawatReminderEnabled
            p[KEY_REM_WARD] = next.wardReminderEnabled
            p[KEY_REM_WARD_H] = next.wardHour
            p[KEY_KHATMAH_DAYS] = next.khatmahTargetDays.coerceIn(7, 365)
            p[KEY_KHATMAH_PAGE] = next.khatmahCurrentPage.coerceIn(1, 604)
            p[KEY_HIFZ_BLUR] = next.hifzBlurMode
        }
    }

    suspend fun toggleBookmark(item: BookmarkItem): Boolean {
        val exists = db.bookmarkDao().exists(item.id)
        return if (exists) {
            db.bookmarkDao().deleteById(item.id)
            false
        } else {
            db.bookmarkDao().upsert(
                BookmarkEntity(
                    id = item.id,
                    title = item.title,
                    subtitle = item.subtitle,
                    kind = item.kind,
                    route = item.route,
                    sourceLabel = item.sourceLabel,
                    sourceUrl = item.sourceUrl,
                    savedAtMs = item.savedAtMs,
                ),
            )
            true
        }
    }

    suspend fun upsertBookmark(item: BookmarkItem) {
        db.bookmarkDao().upsert(
            BookmarkEntity(
                id = item.id,
                title = item.title,
                subtitle = item.subtitle,
                kind = item.kind,
                route = item.route,
                sourceLabel = item.sourceLabel,
                sourceUrl = item.sourceUrl,
                savedAtMs = item.savedAtMs,
            ),
        )
    }

    suspend fun getValidLocalDownloadFile(key: String): File? {
        val rec = db.downloadDao().getByKey(key) ?: return null
        val file = File(rec.localPath)
        return if (file.exists() && file.length() > 1024L) file else null
    }

    suspend fun saveDownloadRecord(key: String, title: String, sourceUrl: String, localPath: String, sizeBytes: Long) {
        db.downloadDao().upsert(
            DownloadRecordEntity(
                key = key,
                title = title,
                sourceUrl = sourceUrl,
                localPath = localPath,
                sizeBytes = sizeBytes,
                downloadedAtMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun removeDownloadRecord(key: String) {
        val rec = db.downloadDao().getByKey(key)
        if (rec != null) {
            runCatching { File(rec.localPath).delete() }
        }
        db.downloadDao().deleteByKey(key)
    }

    companion object {
        private val KEY_THEME = stringPreferencesKey("theme_mode")
        private val KEY_FONT_SIZE = floatPreferencesKey("font_size_sp")
        private val KEY_LINE_HEIGHT = floatPreferencesKey("line_height_mult")
        private val KEY_MUSHAF_FLOW = booleanPreferencesKey("mushaf_flow_mode")
        private val KEY_RECITER_ID = stringPreferencesKey("preferred_reciter_id")
        private val KEY_LAST_SURAH_NUM = intPreferencesKey("last_surah_num")
        private val KEY_LAST_SURAH_NAME = stringPreferencesKey("last_surah_name")
        private val KEY_WARD_DONE = booleanPreferencesKey("ward_done_today")
        private val KEY_WARD_DATE = stringPreferencesKey("ward_date_key")
        private val KEY_WARD_STREAK = intPreferencesKey("ward_streak")
        private val KEY_TASBIH_TOTAL = intPreferencesKey("tasbih_total_today")
        private val KEY_TASBIH_DATE = stringPreferencesKey("tasbih_date_key")
        private val KEY_CITY_ID = stringPreferencesKey("prayer_city_id")
        private val KEY_CUSTOM_LAT = doublePreferencesKey("prayer_custom_lat")
        private val KEY_CUSTOM_LON = doublePreferencesKey("prayer_custom_lon")
        private val KEY_CUSTOM_LOC_LABEL = stringPreferencesKey("prayer_custom_label")
        private val KEY_PRAYER_METHOD = stringPreferencesKey("prayer_method_id")
        private val KEY_ASR_HANAFI = booleanPreferencesKey("prayer_asr_hanafi")
        private val KEY_REM_MORNING = booleanPreferencesKey("rem_morning")
        private val KEY_REM_MORNING_H = intPreferencesKey("rem_morning_h")
        private val KEY_REM_EVENING = booleanPreferencesKey("rem_evening")
        private val KEY_REM_EVENING_H = intPreferencesKey("rem_evening_h")
        private val KEY_REM_SALAWAT = booleanPreferencesKey("rem_salawat")
        private val KEY_REM_WARD = booleanPreferencesKey("rem_ward")
        private val KEY_REM_WARD_H = intPreferencesKey("rem_ward_h")
        private val KEY_KHATMAH_DAYS = intPreferencesKey("khatmah_target_days")
        private val KEY_KHATMAH_PAGE = intPreferencesKey("khatmah_current_page")
        private val KEY_HIFZ_BLUR = booleanPreferencesKey("hifz_blur_mode")
    }
}
