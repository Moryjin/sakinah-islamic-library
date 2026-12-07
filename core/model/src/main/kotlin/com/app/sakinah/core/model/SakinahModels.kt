package com.app.sakinah.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class SakinahThemeMode {
    LIGHT,
    DARK,
    AMOLED,
}

@Serializable
data class SourceMeta(
    val label: String,
    val reference: String,
    val url: String,
    val site: String,
    val note: String = "",
)

@Serializable
data class HadithMeta(
    val isnad: String,
    val narrator: String,
    val sourceBook: String,
    val chapter: String,
    val number: String,
    val grade: String,
    val grader: String,
    val takhrij: String,
    val verifierUrl: String,
    val isnadUrl: String,
    val reminderEligible: Boolean = true,
)

@Serializable
data class TafsirMeta(
    val tafsirName: String,
    val scholar: String,
    val ayahRange: String,
    val tafsirUrl: String,
)

@Serializable
data class BookMeta(
    val author: String,
    val edition: String,
    val publisher: String? = null,
    val location: String,
)

@Serializable
data class QiraatMeta(
    val qari: String,
    val riwayah: String,
    val tariq: String,
    val locus: String,
    val qiraatSource: String,
)

@Serializable
data class ReminderMeta(
    val category: String,
    val suggestedTime: String,
    val repetitions: String,
)

@Serializable
data class RecitationMeta(
    val title: String,
    val reciter: String,
    val riwayah: String,
    val publisher: String,
    val license: String,
    val licenseUrl: String,
    val sourcePage: String,
    val audioUrl: String,
    val note: String = "",
)

@Serializable
data class LibraryItem(
    val id: String,
    val kind: String,
    val title: String,
    val subtitle: String,
    val excerpt: String,
    val body: String,
    val source: SourceMeta,
    val tags: List<String> = emptyList(),
    val hadith: HadithMeta? = null,
    val tafsir: TafsirMeta? = null,
    val book: BookMeta? = null,
    val qiraat: QiraatMeta? = null,
    val reminder: ReminderMeta? = null,
    val recitations: List<RecitationMeta>? = null,
)

@Serializable
data class SourceDirectoryEntry(
    val id: String,
    val name: String,
    val scope: String,
    val url: String,
    val icon: String = "",
    val allowed: Boolean = true,
)

@Serializable
data class SectionMeta(
    val title: String,
    val shortTitle: String,
    val color: String,
    val icon: String = "",
    val description: String,
)

@Serializable
data class BookCatalogEntry(
    val kind: String,
    val title: String,
    val description: String,
    val catalogLabel: String,
    val catalogUrl: String,
    val localStatus: String = "source-only",
)

@Serializable
data class SakinahLibraryBundle(
    val version: Int = 2,
    val allowedSourceHosts: List<String> = emptyList(),
    val sourceDirectory: List<SourceDirectoryEntry> = emptyList(),
    val sectionMeta: Map<String, SectionMeta> = emptyMap(),
    val bookCatalog: Map<String, BookCatalogEntry> = emptyMap(),
    val items: List<LibraryItem> = emptyList(),
)

// ---- Online Content Models (Quran 114, Bukhari 97, Muslim 57, Hisn Al-Muslim) ----

@Serializable
data class QuranSurahSummary(
    val number: Int,
    val name: String,
    val englishName: String = "",
    val numberOfAyahs: Int = 0,
    val revelationType: String = "Meccan",
)

@Serializable
data class QuranAyah(
    val numberInSurah: Int,
    val text: String,
    val juz: Int = 1,
    val page: Int = 1,
)

@Serializable
data class QuranSurah(
    val number: Int,
    val name: String,
    val englishName: String = "",
    val numberOfAyahs: Int = 0,
    val revelationType: String = "Meccan",
    val ayahs: List<QuranAyah> = emptyList(),
)

data class HadithBookSummary(
    val id: Int,
    val title: String,
    val firstHadith: Int = 0,
    val lastHadith: Int = 0,
)

data class HadithEntry(
    val number: Int,
    val arabicNumber: String,
    val text: String,
    val book: Int,
    val chapterNumber: Int,
    val grade: String? = null,
)

data class HadithSection(
    val title: String,
    val firstHadith: Int,
    val lastHadith: Int,
    val hadiths: List<HadithEntry>,
)

data class AdhkarCategory(
    val id: Int,
    val title: String,
    val sourceUrl: String,
)

data class OnlineDhikr(
    val id: Int,
    val text: String,
    val repeat: String,
)

// ---- Local User State & Settings ----

enum class DownloadPackId(
    val key: String,
    val title: String,
    val subtitle: String,
    val sourceUrl: String,
    val fileName: String,
) {
    QURAN_UTHMANI(
        key = "pack:quran",
        title = "حزمة القرآن الكريم كاملاً (الرسم العثماني)",
        subtitle = "114 سورة كاملة للقراءة والورد اليومي بدون إنترنت",
        sourceUrl = "https://api.alquran.cloud/v1/quran/quran-uthmani",
        fileName = "sakinah-quran-uthmani.json",
    ),
    BUKHARI(
        key = "pack:bukhari",
        title = "حزمة صحيح البخاري كاملاً (٩٧ كتاباً)",
        subtitle = "النص العربي وأرقام الكتب والأحاديث للقراءة دون اتصال",
        sourceUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/ara-bukhari.json",
        fileName = "sakinah-bukhari.json",
    ),
    MUSLIM(
        key = "pack:muslim",
        title = "حزمة صحيح مسلم كاملاً (٥٧ قسماً)",
        subtitle = "النص العربي والمقدمة وأرقام الأحاديث دون اتصال",
        sourceUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/ara-muslim.json",
        fileName = "sakinah-muslim.json",
    ),
}

enum class DownloadStatus {
    IDLE,
    DOWNLOADING,
    COMPLETED,
    FAILED,
}

data class DownloadProgressItem(
    val key: String,
    val title: String,
    val status: DownloadStatus = DownloadStatus.IDLE,
    val progress: Float = 0f,
    val sizeBytes: Long = 0L,
    val localPath: String? = null,
    val error: String? = null,
)

@Serializable
data class ReadingSettings(
    val themeMode: SakinahThemeMode = SakinahThemeMode.LIGHT,
    val fontSizeSp: Float = 20f,
    val lineHeightMultiplier: Float = 1.75f,
    val lastSurahNumber: Int = 1,
    val lastSurahName: String = "سُورَةُ ٱلْفَاتِحَةِ",
    val dailyWardCompletedToday: Boolean = false,
    val dailyWardDateKey: String = "",
    val dailyWardStreak: Int = 0,
    val morningReminderEnabled: Boolean = false,
    val morningHour: Int = 7,
    val eveningReminderEnabled: Boolean = false,
    val eveningHour: Int = 17,
    val salawatReminderEnabled: Boolean = false,
    val wardReminderEnabled: Boolean = false,
    val wardHour: Int = 21,
)

@Serializable
data class BookmarkItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val kind: String,
    val route: String,
    val sourceLabel: String,
    val sourceUrl: String,
    val savedAtMs: Long = System.currentTimeMillis(),
)

fun formatByteSize(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    return when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
        else -> String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    }
}
