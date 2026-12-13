package com.app.sakinah

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.app.sakinah.audio.AudioPlaybackState
import com.app.sakinah.audio.SakinahAudioPlayer
import com.app.sakinah.core.data.SakinahDownloadManager
import com.app.sakinah.core.data.SakinahLibraryLoader
import com.app.sakinah.core.data.SakinahOnlineRepository
import com.app.sakinah.core.data.ShamelaReaderRepository
import com.app.sakinah.core.database.DownloadRecordEntity
import com.app.sakinah.core.database.SakinahStorage
import com.app.sakinah.core.model.BookmarkItem
import com.app.sakinah.core.model.CityPreset
import com.app.sakinah.core.model.DownloadPackId
import com.app.sakinah.core.model.DownloadProgressItem
import com.app.sakinah.core.model.LibraryItem
import com.app.sakinah.core.model.MadhabBookEntry
import com.app.sakinah.core.model.PrayerCalculationMethod
import com.app.sakinah.core.model.QuranReciter
import com.app.sakinah.core.model.ReadingSettings
import com.app.sakinah.core.model.RecitationMeta
import com.app.sakinah.core.model.SakinahLibraryBundle
import com.app.sakinah.core.model.SakinahThemeMode
import com.app.sakinah.reminders.SakinahReminderWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class SakinahViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    val storage = SakinahStorage(appContext)
    val onlineRepo = SakinahOnlineRepository(storage, appContext.filesDir)
    val shamelaRepo = ShamelaReaderRepository(appContext.filesDir)
    val downloadManager = SakinahDownloadManager(appContext, storage)
    val audioPlayer = SakinahAudioPlayer(appContext)

    val bundle: SakinahLibraryBundle = SakinahLibraryLoader.loadFromAssets(appContext)

    private val _isSettingsHydrated = MutableStateFlow(false)
    val isSettingsHydrated: StateFlow<Boolean> = _isSettingsHydrated.asStateFlow()

    val settings: StateFlow<ReadingSettings> = storage.readingSettings
        .onEach { loaded ->
            SakinahLaunchThemeCache.writeThemeMode(appContext, loaded.themeMode)
            _isSettingsHydrated.value = true
        }
        .catch {
            _isSettingsHydrated.value = true
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ReadingSettings(themeMode = SakinahLaunchThemeCache.readThemeMode(appContext)),
        )

    val bookmarks: StateFlow<List<BookmarkItem>> = storage.bookmarks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val savedDownloads: StateFlow<List<DownloadRecordEntity>> = storage.downloads.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val downloadTasks: StateFlow<Map<String, DownloadProgressItem>> = downloadManager.tasks
    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    fun findItemById(id: String): LibraryItem? = bundle.items.firstOrNull { it.id == id }

    fun itemsInSection(kind: String): List<LibraryItem> = bundle.items.filter { it.kind == kind }

    fun searchLibrary(query: String): List<LibraryItem> = SakinahDomainLogic.filterLibraryItems(bundle.items, query)

    fun dailyVerifiedItem(): LibraryItem? {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return SakinahDomainLogic.pickDailyVerifiedItem(bundle.items, dayOfYear)
    }

    fun currentGreeting(): Pair<String, String> {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return SakinahDomainLogic.timeOfDayGreeting(hour)
    }

    fun setThemeMode(mode: SakinahThemeMode) {
        SakinahLaunchThemeCache.writeThemeMode(appContext, mode)
        viewModelScope.launch { storage.updateSettings { it.copy(themeMode = mode) } }
    }

    fun setFontSize(sp: Float) {
        viewModelScope.launch { storage.updateSettings { it.copy(fontSizeSp = sp.coerceIn(15f, 30f)) } }
    }

    fun setLineHeight(mult: Float) {
        viewModelScope.launch { storage.updateSettings { it.copy(lineHeightMultiplier = mult.coerceIn(1.4f, 2.2f)) } }
    }

    fun setMushafFlowMode(enabled: Boolean) {
        viewModelScope.launch { storage.updateSettings { it.copy(mushafFlowMode = enabled) } }
    }

    fun setHifzBlurMode(enabled: Boolean) {
        viewModelScope.launch { storage.updateSettings { it.copy(hifzBlurMode = enabled) } }
    }

    fun setKhatmahPlan(targetDays: Int, currentPage: Int) {
        viewModelScope.launch {
            storage.updateSettings {
                it.copy(
                    khatmahTargetDays = targetDays.coerceIn(7, 365),
                    khatmahCurrentPage = currentPage.coerceIn(1, 604),
                )
            }
        }
    }

    fun setPreferredReciter(reciter: QuranReciter) {
        viewModelScope.launch { storage.updateSettings { it.copy(preferredReciterId = reciter.editionId) } }
    }

    fun saveLastReadSurah(number: Int, name: String) {
        viewModelScope.launch { storage.updateSettings { it.copy(lastSurahNumber = number, lastSurahName = name) } }
    }

    fun toggleDailyWard() {
        val today = todayKey()
        viewModelScope.launch {
            storage.updateSettings { cur -> SakinahDomainLogic.toggleDailyWard(cur, today) }
        }
    }

    fun incrementTasbihToday(delta: Int = 1) {
        val today = todayKey()
        viewModelScope.launch {
            storage.updateSettings { cur -> SakinahDomainLogic.incrementTasbih(cur, today, delta) }
        }
    }

    fun updateReminders(
        morning: Boolean? = null,
        evening: Boolean? = null,
        salawat: Boolean? = null,
        ward: Boolean? = null,
    ) {
        viewModelScope.launch {
            var updated = settings.value
            storage.updateSettings { cur ->
                val next = cur.copy(
                    morningReminderEnabled = morning ?: cur.morningReminderEnabled,
                    eveningReminderEnabled = evening ?: cur.eveningReminderEnabled,
                    salawatReminderEnabled = salawat ?: cur.salawatReminderEnabled,
                    wardReminderEnabled = ward ?: cur.wardReminderEnabled,
                )
                updated = next
                next
            }
            SakinahReminderWorker.syncSchedules(appContext, updated)
        }
    }

    fun toggleBookmark(item: LibraryItem) {
        viewModelScope.launch {
            storage.toggleBookmark(
                BookmarkItem(
                    id = item.id,
                    title = item.title,
                    subtitle = item.subtitle,
                    kind = item.kind,
                    route = "reader/${item.id}",
                    sourceLabel = item.source.label,
                    sourceUrl = item.source.url,
                ),
            )
        }
    }

    fun toggleSurahBookmark(surahNumber: Int, surahName: String) {
        viewModelScope.launch {
            storage.toggleBookmark(
                BookmarkItem(
                    id = "surah-$surahNumber",
                    title = surahName,
                    subtitle = "سورة رقم $surahNumber من المصحف الشريف",
                    kind = "quran",
                    route = "quran/$surahNumber",
                    sourceLabel = "مصحف المدينة النبوية · AlQuran Cloud",
                    sourceUrl = "https://api.alquran.cloud/v1/surah/$surahNumber/quran-uthmani",
                ),
            )
        }
    }

    fun toggleMadhabBookBookmark(book: MadhabBookEntry) {
        viewModelScope.launch {
            storage.toggleBookmark(
                BookmarkItem(
                    id = "madhab-${book.id}",
                    title = book.title,
                    subtitle = "${book.author} · ${book.school.title}",
                    kind = book.school.id,
                    route = "madhabs",
                    sourceLabel = book.sourceSite,
                    sourceUrl = book.sourceUrl,
                ),
            )
        }
    }

    fun toggleShamelaPageBookmark(bookId: Int, pageNumber: Int, bookTitle: String) {
        viewModelScope.launch {
            storage.toggleBookmark(
                BookmarkItem(
                    id = "shamela-$bookId-$pageNumber",
                    title = "$bookTitle — صفحة $pageNumber",
                    subtitle = "قارئ المكتبة الشاملة الداخلي",
                    kind = "shamela",
                    route = "shamela/$bookId/$pageNumber",
                    sourceLabel = "المكتبة الشاملة",
                    sourceUrl = "https://shamela.ws/book/$bookId/$pageNumber",
                ),
            )
        }
    }

    fun selectPrayerCity(city: CityPreset) {
        viewModelScope.launch {
            storage.updateSettings {
                it.copy(
                    selectedCityId = city.id,
                    customLat = null,
                    customLon = null,
                    customLocationLabel = "",
                    prayerMethodId = city.defaultMethod.id,
                )
            }
            SakinahPrayerWidget.syncAndRefresh(appContext, city.id, city.defaultMethod.id, settings.value.asrHanafi)
        }
    }

    fun setCustomGpsLocation(lat: Double, lon: Double, label: String) {
        viewModelScope.launch {
            storage.updateSettings {
                it.copy(customLat = lat, customLon = lon, customLocationLabel = label)
            }
        }
    }

    fun setPrayerMethod(method: PrayerCalculationMethod) {
        viewModelScope.launch {
            storage.updateSettings { it.copy(prayerMethodId = method.id) }
            SakinahPrayerWidget.syncAndRefresh(appContext, settings.value.selectedCityId, method.id, settings.value.asrHanafi)
        }
    }

    fun setAsrHanafi(hanafi: Boolean) {
        viewModelScope.launch {
            storage.updateSettings { it.copy(asrHanafi = hanafi) }
            SakinahPrayerWidget.syncAndRefresh(appContext, settings.value.selectedCityId, settings.value.prayerMethodId, hanafi)
        }
    }

    fun exportBackupJson(): String = SakinahBackupEngine.encode(settings.value, bookmarks.value)

    suspend fun importBackupJson(rawJson: String): Result<Int> = runCatching {
        val snap = SakinahBackupEngine.decode(rawJson).getOrThrow()
        storage.updateSettings { snap.settings }
        snap.bookmarks.forEach { bm -> storage.upsertBookmark(bm) }
        SakinahPrayerWidget.syncAndRefresh(appContext, snap.settings.selectedCityId, snap.settings.prayerMethodId, snap.settings.asrHanafi)
        snap.bookmarks.size
    }

    fun startPackDownload(pack: DownloadPackId) {
        viewModelScope.launch { downloadManager.downloadPack(pack) }
    }

    fun startRecitationDownload(rec: RecitationMeta) {
        viewModelScope.launch { downloadManager.downloadRecitation("${rec.title} — ${rec.reciter}", rec.audioUrl) }
    }

    fun downloadSurahRecitation(surahNumber: Int, surahName: String, reciter: QuranReciter) {
        val url = reciter.surahAudioUrl(surahNumber)
        viewModelScope.launch {
            downloadManager.downloadRecitation("$surahName — ${reciter.arabicName}", url)
        }
    }

    fun cancelDownload(key: String) = downloadManager.cancelDownload(key)

    fun deleteDownload(key: String) {
        viewModelScope.launch { downloadManager.deleteDownload(key) }
    }

    fun playRecitation(rec: RecitationMeta) {
        viewModelScope.launch {
            val local = storage.getValidLocalDownloadFile("audio:${rec.audioUrl}")
            audioPlayer.play(
                title = rec.title,
                reciter = "${rec.reciter} · ${rec.riwayah}",
                remoteUrl = rec.audioUrl,
                localFile = local,
            )
        }
    }

    fun playSurahRecitation(surahNumber: Int, surahName: String, reciter: QuranReciter) {
        val url = reciter.surahAudioUrl(surahNumber)
        viewModelScope.launch {
            val local = storage.getValidLocalDownloadFile("audio:$url")
            audioPlayer.play(
                title = surahName,
                reciter = "${reciter.arabicName} · ${reciter.styleLabel}",
                remoteUrl = url,
                localFile = local,
            )
        }
    }

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    override fun onCleared() {
        super.onCleared()
        // Detach UI controller cleanly while keeping MediaSessionService alive in background
        audioPlayer.releaseControllerOnly()
    }
}

object SakinahDomainLogic {
    fun filterLibraryItems(items: List<LibraryItem>, rawQuery: String): List<LibraryItem> {
        val q = rawQuery.trim()
        if (q.isEmpty()) return items
        return items.filter { item ->
            item.title.contains(q, ignoreCase = true) ||
                item.subtitle.contains(q, ignoreCase = true) ||
                item.excerpt.contains(q, ignoreCase = true) ||
                item.body.contains(q, ignoreCase = true) ||
                item.source.label.contains(q, ignoreCase = true) ||
                item.tags.any { it.contains(q, ignoreCase = true) }
        }
    }

    fun toggleDailyWard(current: ReadingSettings, todayDateKey: String): ReadingSettings {
        val alreadyToday = current.dailyWardDateKey == todayDateKey && current.dailyWardCompletedToday
        return if (alreadyToday) {
            current.copy(
                dailyWardCompletedToday = false,
                dailyWardStreak = (current.dailyWardStreak - 1).coerceAtLeast(0),
            )
        } else {
            val nextStreak = if (current.dailyWardDateKey == todayDateKey) {
                current.dailyWardStreak.coerceAtLeast(1)
            } else {
                current.dailyWardStreak + 1
            }
            current.copy(
                dailyWardCompletedToday = true,
                dailyWardDateKey = todayDateKey,
                dailyWardStreak = nextStreak,
            )
        }
    }

    fun incrementTasbih(current: ReadingSettings, todayDateKey: String, delta: Int = 1): ReadingSettings {
        val base = if (current.tasbihDateKey == todayDateKey) current.tasbihTotalToday else 0
        return current.copy(
            tasbihDateKey = todayDateKey,
            tasbihTotalToday = (base + delta).coerceAtLeast(0),
        )
    }

    fun pickDailyVerifiedItem(items: List<LibraryItem>, dayOfYear: Int): LibraryItem? {
        if (items.isEmpty()) return null
        val index = (dayOfYear.coerceAtLeast(0)) % items.size
        return items[index]
    }

    fun timeOfDayGreeting(hourOfDay: Int): Pair<String, String> = when (hourOfDay.coerceIn(0, 23)) {
        in 4..11 -> "صباح السكينة والذكر" to "ابدأ صباحك بأذكار الصباح ووردك القرآني الموثّق"
        in 12..16 -> "طاب يومك بذكر الله" to "تصفّح المصحف والصحيحين بهدوء ودون تشويش"
        in 17..20 -> "مساء الطمأنينة والسكينة" to "وقت أذكار المساء وتلاوة هادئة في الخلفية"
        else -> "سكون الليل وقيامه" to "شغّل تلاوة خاشعة بالخلفية مع مؤقت النوم التلقائي"
    }

    fun formatShareCitation(item: LibraryItem): String = buildString {
        appendLine(item.title)
        if (item.subtitle.isNotBlank()) appendLine(item.subtitle)
        appendLine()
        appendLine(item.body)
        appendLine()
        appendLine("— المصدر الموثّق (سَكينة · لا سند، لا نص):")
        appendLine("${item.source.label} — ${item.source.reference}")
        appendLine(item.source.url)
    }

    fun formatAyahShare(surahName: String, surahNumber: Int, ayahNumber: Int, ayahText: String): String =
        "﴿$ayahText﴾\n— $surahName (آية $ayahNumber)\nhttps://quran.ksu.edu.sa/index.php?l=ar#aya=${surahNumber}_${ayahNumber}"
}
