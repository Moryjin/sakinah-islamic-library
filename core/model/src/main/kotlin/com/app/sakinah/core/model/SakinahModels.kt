package com.app.sakinah.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class SakinahThemeMode {
    LIQUID_GLASS_DARK,
    LIQUID_GLASS_LIGHT,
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
    val themeMode: SakinahThemeMode = SakinahThemeMode.LIQUID_GLASS_DARK,
    val fontSizeSp: Float = 20f,
    val lineHeightMultiplier: Float = 1.75f,
    val mushafFlowMode: Boolean = true,
    val preferredReciterId: String = "ar.alafasy",
    val lastSurahNumber: Int = 1,
    val lastSurahName: String = "سُورَةُ ٱلْفَاتِحَةِ",
    val dailyWardCompletedToday: Boolean = false,
    val dailyWardDateKey: String = "",
    val dailyWardStreak: Int = 0,
    val tasbihTotalToday: Int = 0,
    val tasbihDateKey: String = "",
    val selectedCityId: String = "makkah",
    val customLat: Double? = null,
    val customLon: Double? = null,
    val customLocationLabel: String = "",
    val prayerMethodId: String = "UMM_AL_QURA",
    val asrHanafi: Boolean = false,
    val morningReminderEnabled: Boolean = false,
    val morningHour: Int = 7,
    val eveningReminderEnabled: Boolean = false,
    val eveningHour: Int = 17,
    val salawatReminderEnabled: Boolean = false,
    val wardReminderEnabled: Boolean = false,
    val wardHour: Int = 21,
    val khatmahTargetDays: Int = 30,
    val khatmahCurrentPage: Int = 1,
    val hifzBlurMode: Boolean = false,
)

enum class QuranReciter(
    val editionId: String,
    val arabicName: String,
    val styleLabel: String,
) {
    ALAFASY("ar.alafasy", "مشاري راشد العفاسي", "مرتّل · حفص عن عاصم"),
    ABDULBASIT("ar.abdulbasitmurattal", "عبد الباسط عبد الصمد", "مرتّل · حفص عن عاصم"),
    BASFAR("ar.abdullahbasfar", "عبد الله بصفر", "مرتّل · حفص عن عاصم");

    fun surahAudioUrl(surahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio-surah/128/$editionId/${surahNumber.coerceIn(1, 114)}.mp3"

    companion object {
        fun fromId(id: String): QuranReciter = entries.firstOrNull { it.editionId == id } ?: ALAFASY
    }
}

data class TasbihPreset(
    val id: String,
    val phrase: String,
    val target: Int,
    val virtue: String,
    val sourceLabel: String,
    val sourceUrl: String,
)

val VERIFIED_TASBIH_PRESETS: List<TasbihPreset> = listOf(
    TasbihPreset(
        id = "subhanallah",
        phrase = "سُبْحَانَ اللهِ",
        target = 33,
        virtue = "تُسبِّح الله دبر كل صلاة ثلاثاً وثلاثين",
        sourceLabel = "صحيح مسلم — حديث ٥٩٧",
        sourceUrl = "https://sunnah.com/muslim:597a",
    ),
    TasbihPreset(
        id = "alhamdulillah",
        phrase = "الْحَمْدُ لِلَّهِ",
        target = 33,
        virtue = "وتحمد الله ثلاثاً وثلاثين دبر كل صلاة",
        sourceLabel = "صحيح مسلم — حديث ٥٩٧",
        sourceUrl = "https://sunnah.com/muslim:597a",
    ),
    TasbihPreset(
        id = "allahuakbar",
        phrase = "اللهُ أَكْبَرُ",
        target = 33,
        virtue = "وتكبّر الله ثلاثاً وثلاثين دبر كل صلاة",
        sourceLabel = "صحيح مسلم — حديث ٥٩٧",
        sourceUrl = "https://sunnah.com/muslim:597a",
    ),
    TasbihPreset(
        id = "subhanallah_wabihamdihi",
        phrase = "سُبْحَانَ اللهِ وَبِحَمْدِهِ",
        target = 100,
        virtue = "من قالها في يوم مائة مرة حُطَّت خطاياه وإن كانت مثل زبد البحر",
        sourceLabel = "صحيح البخاري — حديث ٦٤٠٥",
        sourceUrl = "https://sunnah.com/bukhari:6405",
    ),
    TasbihPreset(
        id = "tahlil",
        phrase = "لَا إِلَٰهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
        target = 100,
        virtue = "كانت له عدل عشر رقاب، وكُتبت له مائة حسنة، وكانت له حرزاً من الشيطان",
        sourceLabel = "صحيح البخاري — حديث ٣٢٩٣",
        sourceUrl = "https://sunnah.com/bukhari:3293",
    ),
    TasbihPreset(
        id = "istighfar",
        phrase = "أَسْتَغْفِرُ اللهَ وَأَتُوبُ إِلَيْهِ",
        target = 100,
        virtue = "والله إني لأستغفر الله وأتوب إليه في اليوم أكثر من سبعين مرة",
        sourceLabel = "صحيح البخاري — حديث ٦٣٠٧",
        sourceUrl = "https://sunnah.com/bukhari:6307",
    ),
    TasbihPreset(
        id = "salawat",
        phrase = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَىٰ نَبِيِّنَا مُحَمَّدٍ",
        target = 10,
        virtue = "من صلى عليّ واحدة صلى الله عليه بها عشراً",
        sourceLabel = "صحيح مسلم — حديث ٤٠٨",
        sourceUrl = "https://sunnah.com/muslim:408",
    ),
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

fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0L) {
        String.format(java.util.Locale.US, "%d:%02d:%02d", h, m, s)
    } else {
        String.format(java.util.Locale.US, "%02d:%02d", m, s)
    }
}

enum class MadhabSchool(
    val id: String,
    val title: String,
    val shortTitle: String,
    val imam: String,
    val summary: String,
    val colorHex: String,
    val categoryUrl: String,
) {
    HANAFI(
        id = "hanafi",
        title = "الفقه الحنفي",
        shortTitle = "الحنفية",
        imam = "الإمام أبو حنيفة النعمان (٨٠ - ١٥٠ هـ)",
        summary = "أقدم المذاهب الفقهية الأربعة تدويناً، اعتنى بظاهر الرواية والأصل والقياس والاستحسان وتخريج الفروع.",
        colorHex = "#0F5B4C",
        categoryUrl = "https://shamela.ws/category/14",
    ),
    MALIKI(
        id = "maliki",
        title = "الفقه المالكي",
        shortTitle = "المالكية",
        imam = "الإمام مالك بن أنس إمام دار الهجرة (٩٣ - ١٧٩ هـ)",
        summary = "مذهب أهل المدينة المنورة، يرتكز على الكتاب والسنة وعمل أهل المدينة والمصالح المرسلة وسد الذرائع.",
        colorHex = "#9A6B2F",
        categoryUrl = "https://shamela.ws/category/15",
    ),
    SHAFII(
        id = "shafii",
        title = "الفقه الشافعي",
        shortTitle = "الشافعية",
        imam = "الإمام محمد بن إدريس الشافعي (١٥٠ - ٢٠٤ هـ)",
        summary = "واضع علم أصول الفقه، جمع بين مدرسة الأثر ومدرسة الرأي، واشتهر بتحرير المنهاج والمجموع والروضة.",
        colorHex = "#1E5A78",
        categoryUrl = "https://shamela.ws/category/16",
    ),
    HANBALI(
        id = "hanbali",
        title = "الفقه الحنبلي",
        shortTitle = "الحنبلية",
        imam = "الإمام أحمد بن حنبل إمام أهل السنة (١٦٤ - ٢٤١ هـ)",
        summary = "يعتمد على النصوص والآثار وفتاوى الصحابة، ويمتاز بموسوعات محررة كالمغني والكافي والروض المربع والشرح الممتع.",
        colorHex = "#5B4B3A",
        categoryUrl = "https://shamela.ws/category/17",
    ),
    SUNNI_SALAFI(
        id = "sunni_salafi",
        title = "العقيدة الأثرية ومنهج السلف",
        shortTitle = "الأثرية والسلف",
        imam = "أئمة الحديث والأثر ومنهج السلف الصالح",
        summary = "مختارات من متون وشروح العقيدة الأثرية ومنهج السلف الصالح والفتاوى المرتبطة بها (تسمية دقيقة مطابقة لمحتوى القسم الحالي).",
        colorHex = "#2D6A4F",
        categoryUrl = "https://shamela.ws/category/1",
    ),
}

data class MadhabBookEntry(
    val id: String,
    val school: MadhabSchool,
    val title: String,
    val author: String,
    val level: String,
    val description: String,
    val sourceSite: String,
    val sourceUrl: String,
)

val VERIFIED_MADHAB_BOOKS: List<MadhabBookEntry> = listOf(
    // ---- المذهب الحنفي (9 أمهات كتب موثّقة من المكتبة الشاملة) ----
    MadhabBookEntry("hanafi-asl", MadhabSchool.HANAFI, "الأصل لمحمد بن الحسن الشيباني", "الإمام محمد بن الحسن الشيباني (ت ١٨٩ هـ)", "أصل ظاهر الرواية", "أكبر وأول كتب ظاهر الرواية في المذهب الحنفي، جامع لآراء أبي حنيفة وأبي يوسف ومحمد.", "المكتبة الشاملة", "https://shamela.ws/book/6164"),
    MadhabBookEntry("hanafi-kharaj", MadhabSchool.HANAFI, "كتاب الخراج لأبي يوسف", "القاضي أبو يوسف يعقوب بن إبراهيم (ت ١٨٢ هـ)", "فقه مالي وسياسة شرعية", "من أقدم المصنفات في المالية العامة والخراج والأحكام السلطانية في الفقه الإسلامي.", "المكتبة الشاملة", "https://shamela.ws/book/26333"),
    MadhabBookEntry("hanafi-mabsut", MadhabSchool.HANAFI, "المبسوط للسرخسي", "شمس الأئمة السرخسي (ت ٤٨٣ هـ)", "موسوعة فقهية", "شرح جامع لكافي الحاكم الشهيد، من أعظم موسوعات الفقه الحنفي المقارن والتعليل.", "المكتبة الشاملة", "https://shamela.ws/book/5423"),
    MadhabBookEntry("hanafi-badai", MadhabSchool.HANAFI, "بدائع الصنائع في ترتيب الشرائع", "علاء الدين الكاساني (ت ٥٨٧ هـ)", "موسوعة فقهية", "أبدع كتب الحنفية ترتيباً وتنظيماً وتقسيماً للأركان والشروط والأحكام.", "المكتبة الشاملة", "https://shamela.ws/book/8183"),
    MadhabBookEntry("hanafi-hidayah", MadhabSchool.HANAFI, "الهداية في شرح بداية المبتدي", "برهان الدين المرغيناني (ت ٥٩٣ هـ)", "شرح معتمد", "العمدة الدراسية الأولى في المذهب الحنفي، جمع بين مختصر القدوري والجامع الصغير.", "المكتبة الشاملة", "https://shamela.ws/book/11820"),
    MadhabBookEntry("hanafi-ikhtiyar", MadhabSchool.HANAFI, "الاختيار لتعليل المختار", "عبد الله بن محمود الموصلي (ت ٦٨٣ هـ)", "شرح ميسّر", "شرح واضح ومرتب لمتن المختار في الفتوى على مذهب الإمام أبي حنيفة.", "المكتبة الشاملة", "https://shamela.ws/book/1066"),
    MadhabBookEntry("hanafi-tabyin", MadhabSchool.HANAFI, "تبيين الحقائق شرح كنز الدقائق", "فخر الدين الزيلعي (ت ٧٤٣ هـ)", "شرح معتمد", "من أدق شروح كنز الدقائق للنسفي مع تحرير المسائل وحاشية الشلبي.", "المكتبة الشاملة", "https://shamela.ws/book/23023"),
    MadhabBookEntry("hanafi-bahr", MadhabSchool.HANAFI, "البحر الرائق شرح كنز الدقائق", "زين الدين ابن نجيم المصري (ت ٩٧٠ هـ)", "شرح وتحقيق", "شرح حافل بالقواعد والضوابط الفقهية والتفريعات المعتمدة في الفتوى.", "المكتبة الشاملة", "https://shamela.ws/book/12227"),
    MadhabBookEntry("hanafi-radd", MadhabSchool.HANAFI, "حاشية ابن عابدين (رد المحتار على الدر المختار)", "محمد أمين ابن عابدين (ت ١٢٥٢ هـ)", "عمدة المتأخرين", "أشهر مرجع شامل لتحرير المعتمد والراجح للفتوى عند متأخري الحنفية.", "المكتبة الشاملة", "https://shamela.ws/book/21613"),

    // ---- المذهب المالكي (9 أمهات كتب موثّقة من المكتبة الشاملة) ----
    MadhabBookEntry("maliki-mudawwanah", MadhabSchool.MALIKI, "المدونة الكبرى", "الإمام مالك بن أنس — رواية سحنون عن ابن القاسم", "الأم الأولى للمذهب", "أعظم أصول المذهب المالكي على الإطلاق وأصل الفقه المالكي المدوّن.", "المكتبة الشاملة", "https://shamela.ws/book/587"),
    MadhabBookEntry("maliki-risalah", MadhabSchool.MALIKI, "الرسالة الفقهية لابن أبي زيد القيرواني", "الإمام ابن أبي زيد القيرواني (ت ٣٨٦ هـ)", "متن مختصر", "أشهر متن ميسّر لطلاب الفقه المالكي في العقيدة والعبادات والمعاملات.", "المكتبة الشاملة", "https://shamela.ws/book/11373"),
    MadhabBookEntry("maliki-kafi", MadhabSchool.MALIKI, "الكافي في فقه أهل المدينة", "الحافظ أبو عمر ابن عبد البر (ت ٤٦٣ هـ)", "متن وشرح", "كتاب محرر متين يجمع فقه أهل المدينة المنورة بأسلوب علمي رصين.", "المكتبة الشاملة", "https://shamela.ws/book/7367"),
    MadhabBookEntry("maliki-bidayah", MadhabSchool.MALIKI, "بداية المجتهد ونهاية المقتصد", "أبو الوليد ابن رشد الحفيد (ت ٥٩٥ هـ)", "فقه مقارن", "مرجع فريد في أسباب الخلاف الفقهي بين المذاهب ومأخذ الأدلة الشرعية.", "المكتبة الشاملة", "https://shamela.ws/book/21739"),
    MadhabBookEntry("maliki-dhakhirah", MadhabSchool.MALIKI, "الذخيرة للقرافي", "شهاب الدين أحمد بن إدريس القرافي (ت ٦٨٤ هـ)", "موسوعة فقهية", "موسوعة مالكية جامعة للروايات والأقوال ومقرونة بالقواعد الأصولية.", "المكتبة الشاملة", "https://shamela.ws/book/1717"),
    MadhabBookEntry("maliki-mawahib", MadhabSchool.MALIKI, "مواهب الجليل في شرح مختصر خليل", "شمس الدين الحطاب الرعيني (ت ٩٥٤ هـ)", "شرح معتمد", "أوسع شروح مختصر خليل نقلاً عن أئمة المذهب وتحقيقاً للفروع.", "المكتبة الشاملة", "https://shamela.ws/book/569"),
    MadhabBookEntry("maliki-taj", MadhabSchool.MALIKI, "التاج والإكليل لمختصر خليل", "محمد بن يوسف المواق (ت ٨٩٧ هـ)", "شرح معتمد", "يعزو فروع مختصر خليل مباشرة إلى نصوص المدونة وأمهات المذهب.", "المكتبة الشاملة", "https://shamela.ws/book/21611"),
    MadhabBookEntry("maliki-kabir", MadhabSchool.MALIKI, "الشرح الكبير للدردير وحاشية الدسوقي", "الشيخ أحمد الدردير ومحمد الدسوقي", "عمدة الفتوى", "أوثق مرجع محرر للمعتمد والمشهور في الفتوى عند متأخري المالكية.", "المكتبة الشاملة", "https://shamela.ws/book/21604"),
    MadhabBookEntry("maliki-sawi", MadhabSchool.MALIKI, "حاشية الصاوي على الشرح الصغير (بلغة السالك)", "أحمد بن محمد الصاوي (ت ١٢٤١ هـ)", "شرح وتيسير", "تحرير واضح للشرح الصغير لأقرب المسالك إلى مذهب الإمام مالك.", "المكتبة الشاملة", "https://shamela.ws/book/21607"),

    // ---- المذهب الشافعي (10 أمهات كتب موثّقة من المكتبة الشاملة) ----
    MadhabBookEntry("shafii-umm", MadhabSchool.SHAFII, "كتاب الأم للإمام الشافعي", "الإمام محمد بن إدريس الشافعي (ت ٢٠٤ هـ)", "الأم الأولى للمذهب", "الأصل المؤسّس للمذهب الشافعي الجديد بأدلته ومناظرات الإمام العلمية.", "المكتبة الشاملة", "https://shamela.ws/book/1655"),
    MadhabBookEntry("shafii-muzani", MadhabSchool.SHAFII, "مختصر المزني", "الإمام إسماعيل بن يحيى المزني (ت ٢٦٤ هـ)", "متن أصل", "أجلّ مختصرات فقه الإمام الشافعي الذي قامت عليه شروح المذهب الكبرى.", "المكتبة الشاملة", "https://shamela.ws/book/914"),
    MadhabBookEntry("shafii-hawi", MadhabSchool.SHAFII, "الحاوي الكبير للماوردي", "أبو الحسن الماوردي (ت ٤٥٠ هـ)", "موسوعة فقهية", "شرح موسوعي لمختصر المزني حافل بالأدلة والخلاف العالي بين الفقهاء.", "المكتبة الشاملة", "https://shamela.ws/book/6157"),
    MadhabBookEntry("shafii-muhadhdhab", MadhabSchool.SHAFII, "المهذب في فقه الإمام الشافعي", "أبو إسحاق الشيرازي (ت ٤٧٦ هـ)", "متن معتمد", "أحد أبرز أركان التدريس الشافعي وأصل كتاب المجموع للإمام النووي.", "المكتبة الشاملة", "https://shamela.ws/book/11813"),
    MadhabBookEntry("shafii-majmu", MadhabSchool.SHAFII, "المجموع شرح المهذب", "الإمام محيي الدين النووي (ت ٦٧٦ هـ)", "موسوعة فقهية", "أعظم موسوعة حديثية فقهية شافعية في التحرير والتخريج وبيان المذاهب.", "المكتبة الشاملة", "https://shamela.ws/book/2186"),
    MadhabBookEntry("shafii-minhaj", MadhabSchool.SHAFII, "منهاج الطالبين وعمدة المفتين", "الإمام محيي الدين النووي (ت ٦٧٦ هـ)", "عمدة المتون", "المتن المعتمد في المذهب الشافعي الذي تدور عليه الفتوى والشروح الكبرى.", "المكتبة الشاملة", "https://shamela.ws/book/12096"),
    MadhabBookEntry("shafii-rawdah", MadhabSchool.SHAFII, "روضة الطالبين وعمدة المفتين", "الإمام محيي الدين النووي (ت ٦٧٦ هـ)", "موسوعة محررة", "مرجع جليل في تحرير المذهب الشافعي وترجيح الأقوال والأوجه.", "المكتبة الشاملة", "https://shamela.ws/book/499"),
    MadhabBookEntry("shafii-mughni", MadhabSchool.SHAFII, "مغني المحتاج إلى معرفة معاني ألفاظ المنهاج", "الخطيب الشربيني (ت ٩٧٧ هـ)", "شرح معتمد", "أيسر وأوضح شروح المنهاج عبارةً وتدليلاً لطلاب العلم والمفتين.", "المكتبة الشاملة", "https://shamela.ws/book/11444"),
    MadhabBookEntry("shafii-tuhfah", MadhabSchool.SHAFII, "تحفة المحتاج في شرح المنهاج", "ابن حجر الهيتمي (ت ٩٧٤ هـ)", "عمدة الفتوى", "أحد قطبي الفتوى المعتمدين عند متأخري الشافعية مع حاشيتي الشرواني والعبادي.", "المكتبة الشاملة", "https://shamela.ws/book/9059"),
    MadhabBookEntry("shafii-nihayah", MadhabSchool.SHAFII, "نهاية المحتاج إلى شرح المنهاج", "شمس الدين الرملي (ت ١٠٠٤ هـ)", "عمدة الفتوى", "القطب الثاني المعتمد في تحرير الفتوى على منهاج الإمام النووي.", "المكتبة الشاملة", "https://shamela.ws/book/3565"),

    // ---- المذهب الحنبلي (10 أمهات كتب موثّقة من المكتبة الشاملة) ----
    MadhabBookEntry("hanbali-jami", MadhabSchool.HANBALI, "الجامع لعلوم الإمام أحمد — الفقه", "روايات ومسائل الإمام أحمد بن حنبل", "أصل الروايات", "مجموع نصوص الإمام أحمد ومسائله الفقهية المروية عن أصحابه وتلاميذه.", "المكتبة الشاملة", "https://shamela.ws/book/20878"),
    MadhabBookEntry("hanbali-umdah", MadhabSchool.HANBALI, "عمدة الفقه", "موفق الدين ابن قدامة المقدسي (ت ٦٢٠ هـ)", "متن للمبتدئين", "أشهر متن فقهي مختصر للمبتدئين على رواية واحدة في المذهب الحنبلي.", "المكتبة الشاملة", "https://shamela.ws/book/11315"),
    MadhabBookEntry("hanbali-muqni", MadhabSchool.HANBALI, "المقنع في فقه الإمام أحمد", "موفق الدين ابن قدامة المقدسي (ت ٦٢٠ هـ)", "متن للمتوسطين", "المتن المحوري الذي اشتهر عنه الإنصاف والزاد وكشاف القناع.", "المكتبة الشاملة", "https://shamela.ws/book/19233"),
    MadhabBookEntry("hanbali-kafi", MadhabSchool.HANBALI, "الكافي في فقه الإمام أحمد", "موفق الدين ابن قدامة المقدسي (ت ٦٢٠ هـ)", "متن مع الدليل", "يجمع مسائل المذهب الحنبلي مقرونة بأدلتها من الكتاب والسنة.", "المكتبة الشاملة", "https://shamela.ws/book/21731"),
    MadhabBookEntry("hanbali-mughni", MadhabSchool.HANBALI, "المغني لابن قدامة (تحقيق التركي)", "موفق الدين ابن قدامة المقدسي (ت ٦٢٠ هـ)", "موسوعة فقهية", "أعظم موسوعات الفقه المقارن في الإسلام، يجمع المذاهب وأدلتها بإنصاف ورسوخ.", "المكتبة الشاملة", "https://shamela.ws/book/6910"),
    MadhabBookEntry("hanbali-insaf", MadhabSchool.HANBALI, "الإنصاف في معرفة الراجح من الخلاف", "علاء الدين المرداوي (ت ٨٨٥ هـ)", "تحرير المذهب", "المرجع الأهم في تنقيح المذهب الحنبلي ومعرفة الصحيح من الروايات والأوجه.", "المكتبة الشاملة", "https://shamela.ws/book/19228"),
    MadhabBookEntry("hanbali-zad", MadhabSchool.HANBALI, "زاد المستقنع في اختصار المقنع", "شرف الدين الحجاوي (ت ٩٦٨ هـ)", "متن معتمد", "أشهر متن حنبلي للحفظ والتدريس والمدارسة على قول واحد راجح.", "المكتبة الشاملة", "https://shamela.ws/book/11230"),
    MadhabBookEntry("hanbali-rawd", MadhabSchool.HANBALI, "الروض المربع بشرح زاد المستقنع", "منصور بن يونس البهوتي (ت ١٠٥١ هـ)", "شرح معتمد", "أشهر وأبرك شروح زاد المستقنع وعمدة التدريس الحنبلي.", "المكتبة الشاملة", "https://shamela.ws/book/147658"),
    MadhabBookEntry("hanbali-kashshaf", MadhabSchool.HANBALI, "كشاف القناع عن متن الإقناع", "منصور بن يونس البهوتي (ت ١٠٥١ هـ)", "موسوعة محررة", "شرح واسع جامع لفروع متأخري الحنابلة وتصوير المسائل بدقة.", "المكتبة الشاملة", "https://shamela.ws/book/21642"),
    MadhabBookEntry("hanbali-mumti", MadhabSchool.HANBALI, "الشرح الممتع على زاد المستقنع", "الشيخ محمد بن صالح العثيمين (ت ١٤٢١ هـ)", "شرح معاصر مؤصّل", "أشهر شرح معاصر مؤصّل بالأدلة والترجيح على متن زاد المستقنع.", "المكتبة الشاملة", "https://shamela.ws/book/10649"),

    // ---- كتب العقيدة الأثرية ومنهج السلف (11 مرجعاً: 10 من shamela.ws + 1 من binbaz.org.sa) ----
    MadhabBookEntry("salafi-usul-ahmad", MadhabSchool.SUNNI_SALAFI, "أصول السنة للإمام أحمد بن حنبل", "الإمام أحمد بن حنبل (ت ٢٤١ هـ)", "أصل سلفي", "متن جليل موجز يقرر عقيدة أهل السنة والجماعة وأصول الاتباع والتمسك بالسنة.", "المكتبة الشاملة", "https://shamela.ws/book/6418"),
    MadhabBookEntry("salafi-sharh-muzani", MadhabSchool.SUNNI_SALAFI, "شرح السنة للإمام المزني", "الإمام إسماعيل بن يحيى المزني (ت ٢٦٤ هـ)", "أصل سلفي", "رسالة سلفية عريقة في تقرير اعتقاد أهل السنة والأثر من تلميذ الإمام الشافعي.", "المكتبة الشاملة", "https://shamela.ws/book/6484"),
    MadhabBookEntry("salafi-iman-abuubayd", MadhabSchool.SUNNI_SALAFI, "كتاب الإيمان لأبي عبيد", "الإمام أبو عبيد القاسم بن سلام (ت ٢٢٤ هـ)", "أصل سلفي", "من أقدم المصنفات المسندة في حقيقة الإيمان قولاً وعملاً واعتقاداً عند السلف.", "المكتبة الشاملة", "https://shamela.ws/book/11316"),
    MadhabBookEntry("salafi-sunnah-abdullah", MadhabSchool.SUNNI_SALAFI, "السنة لعبد الله بن الإمام أحمد", "الحافظ عبد الله بن أحمد بن حنبل (ت ٢٩٠ هـ)", "مسند في الاعتقاد", "ديوان عظيم للآثار المروية عن أئمة السلف في السنة والرد على البدع.", "المكتبة الشاملة", "https://shamela.ws/book/323"),
    MadhabBookEntry("salafi-tahawiyah", MadhabSchool.SUNNI_SALAFI, "متن العقيدة الطحاوية (بتعليق الألباني)", "الإمام أبو جعفر الطحاوي (ت ٣٢١ هـ)", "متن اعتقادي", "بيان عقيدة أهل السنة والجماعة على مذهب فقهاء الملة مع تعليق وتحقيق حديثي.", "المكتبة الشاملة", "https://shamela.ws/book/9568"),
    MadhabBookEntry("salafi-lumah", MadhabSchool.SUNNI_SALAFI, "لمعة الاعتقاد الهادي إلى سبيل الرشاد", "الإمام ابن قدامة المقدسي (ت ٦٢٠ هـ)", "متن اعتقادي", "مختصر نفيس يجمع أصول اعتقاد السلف في الصفات والقدر والإيمان والصحابة.", "المكتبة الشاملة", "https://shamela.ws/book/30855"),
    MadhabBookEntry("salafi-wasitiyah", MadhabSchool.SUNNI_SALAFI, "العقيدة الواسطية", "شيخ الإسلام أحمد بن تيمية (ت ٧٢٨ هـ)", "عمدة الاعتقاد", "أجمع متن محرر في عقيدة أهل السنة والجماعة بالأدلة القرآنية والنبوية.", "المكتبة الشاملة", "https://shamela.ws/book/22665"),
    MadhabBookEntry("salafi-tadmuriyah", MadhabSchool.SUNNI_SALAFI, "الرسالة التدمرية", "شيخ الإسلام أحمد بن تيمية (ت ٧٢٨ هـ)", "تأصيل علمي", "تقعيد محكم لقواعد الأسماء والصفات والشرع والقدر على منهج السلف الصالح.", "المكتبة الشاملة", "https://shamela.ws/book/22666"),
    MadhabBookEntry("salafi-tawhid", MadhabSchool.SUNNI_SALAFI, "تيسير العزيز الحميد في شرح كتاب التوحيد", "الشيخ سليمان بن عبد الله آل الشيخ (ت ١٢٣٣ هـ)", "شرح كتاب التوحيد", "من أنفس شروح كتاب التوحيد الذي هو حق الله على العبيد بتحقيق الأدلة والآثار.", "المكتبة الشاملة", "https://shamela.ws/book/2378"),
    MadhabBookEntry("salafi-usul-thalathah", MadhabSchool.SUNNI_SALAFI, "شرح الأصول الثلاثة", "الشيخ عبد الرحمن بن ناصر البراك", "شرح ميسّر", "شرح واضح مؤصّل لمتن الأصول الثلاثة وأدلتها في معرفة العبد ربه ودينه ونبيه.", "المكتبة الشاملة", "https://shamela.ws/book/17774"),
    MadhabBookEntry("salafi-binbaz-fiqh", MadhabSchool.SUNNI_SALAFI, "موسوعة فتاوى الشيخ عبد العزيز بن باز", "سماحة الشيخ عبد العزيز بن باز (ت ١٤٢٠ هـ)", "فتاوى وبحوث", "أقسام الفقه والعقيدة ونور على الدرب من الموقع الرسمي المعتمد للشيخ ابن باز.", "موقع الشيخ ابن باز", "https://binbaz.org.sa/categories/fiqhi"),
)

// ---- In-App Shamela Book Reader Models ----

data class ShamelaTocItem(
    val title: String,
    val pageNumber: Int,
)

data class ShamelaBookIndex(
    val bookId: Int,
    val title: String,
    val totalPages: Int,
    val toc: List<ShamelaTocItem>,
    val sourceUrl: String,
)

data class ShamelaPageContent(
    val bookId: Int,
    val pageNumber: Int,
    val totalPages: Int,
    val bookTitle: String,
    val paragraphs: List<String>,
    val footnotes: List<String>,
    val sourceUrl: String,
)

// ---- Prayer Times & Qibla Models ----

enum class PrayerCalculationMethod(
    val id: String,
    val arabicName: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaMinutesAfterMaghrib: Int? = null,
) {
    UMM_AL_QURA("UMM_AL_QURA", "تقويم أم القرى (مكة المكرمة)", 18.5, null, 90),
    MUSLIM_WORLD_LEAGUE("MUSLIM_WORLD_LEAGUE", "رابطة العالم الإسلامي", 18.0, 17.0),
    EGYPTIAN("EGYPTIAN", "الهيئة المصرية العامة للمساحة", 19.5, 17.5),
    NORTH_AFRICA("NORTH_AFRICA", "تونس والمغرب العربي", 18.0, 18.0),
    KARACHI("KARACHI", "جامعة العلوم الإسلامية بكراتشي", 18.0, 18.0),
    ISNA("ISNA", "أمريكا الشمالية (ISNA)", 15.0, 15.0);

    companion object {
        fun fromId(id: String): PrayerCalculationMethod = entries.firstOrNull { it.id == id } ?: UMM_AL_QURA
    }
}

data class CityPreset(
    val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val tzOffsetHours: Double,
    val defaultMethod: PrayerCalculationMethod,
)

val SAKINAH_CITIES: List<CityPreset> = listOf(
    CityPreset("makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, 3.0, PrayerCalculationMethod.UMM_AL_QURA),
    CityPreset("madinah", "المدينة المنورة", "السعودية", 24.4672, 39.6111, 3.0, PrayerCalculationMethod.UMM_AL_QURA),
    CityPreset("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, 3.0, PrayerCalculationMethod.UMM_AL_QURA),
    CityPreset("jeddah", "جدة", "السعودية", 21.4858, 39.1925, 3.0, PrayerCalculationMethod.UMM_AL_QURA),
    CityPreset("dammam", "الدمام", "السعودية", 26.4207, 50.0888, 3.0, PrayerCalculationMethod.UMM_AL_QURA),
    CityPreset("cairo", "القاهرة", "مصر", 30.0444, 31.2357, 2.0, PrayerCalculationMethod.EGYPTIAN),
    CityPreset("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, 2.0, PrayerCalculationMethod.EGYPTIAN),
    CityPreset("tunis", "تونس", "تونس", 36.8065, 10.1815, 1.0, PrayerCalculationMethod.NORTH_AFRICA),
    CityPreset("sfax", "صفاقس", "تونس", 34.7406, 10.7603, 1.0, PrayerCalculationMethod.NORTH_AFRICA),
    CityPreset("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, 1.0, PrayerCalculationMethod.NORTH_AFRICA),
    CityPreset("rabat", "الرباط", "المغرب", 34.0209, -6.8416, 1.0, PrayerCalculationMethod.NORTH_AFRICA),
    CityPreset("casablanca", "الدار البيضاء", "المغرب", 33.5731, -7.5898, 1.0, PrayerCalculationMethod.NORTH_AFRICA),
    CityPreset("tripoli", "طرابلس", "ليبيا", 32.8872, 13.1913, 2.0, PrayerCalculationMethod.EGYPTIAN),
    CityPreset("jerusalem", "القدس", "فلسطين", 31.7683, 35.2137, 2.0, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE),
    CityPreset("amman", "عمّان", "الأردن", 31.9539, 35.9106, 3.0, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE),
    CityPreset("damascus", "دمشق", "سوريا", 33.5138, 36.2765, 3.0, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE),
    CityPreset("beirut", "بيروت", "لبنان", 33.8938, 35.5018, 2.0, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE),
    CityPreset("baghdad", "بغداد", "العراق", 33.3152, 44.3661, 3.0, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE),
    CityPreset("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, 3.0, PrayerCalculationMethod.UMM_AL_QURA),
    CityPreset("doha", "الدوحة", "قطر", 25.2854, 51.5310, 3.0, PrayerCalculationMethod.UMM_AL_QURA),
    CityPreset("abudhabi", "أبو ظبي", "الإمارات", 24.4539, 54.3773, 4.0, PrayerCalculationMethod.UMM_AL_QURA),
    CityPreset("dubai", "دبي", "الإمارات", 25.2048, 55.2708, 4.0, PrayerCalculationMethod.UMM_AL_QURA),
    CityPreset("muscat", "مسقط", "عُمان", 23.5880, 58.3829, 4.0, PrayerCalculationMethod.UMM_AL_QURA),
    CityPreset("sanaa", "صنعاء", "اليمن", 15.3694, 44.1910, 3.0, PrayerCalculationMethod.UMM_AL_QURA),
    CityPreset("khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, 2.0, PrayerCalculationMethod.EGYPTIAN),
    CityPreset("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, 3.0, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE),
    CityPreset("london", "لندن", "المملكة المتحدة", 51.5072, -0.1276, 0.0, PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE),
)

data class PrayerTimesDay(
    val fajrMinutes: Int,
    val sunriseMinutes: Int,
    val dhuhrMinutes: Int,
    val asrMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int,
) {
    fun asOrderedList(): List<Pair<String, Int>> = listOf(
        "الفجر" to fajrMinutes,
        "الشروق" to sunriseMinutes,
        "الظهر" to dhuhrMinutes,
        "العصر" to asrMinutes,
        "المغرب" to maghribMinutes,
        "العشاء" to ishaMinutes,
    )
}

fun formatClockMinutes(totalMinutes: Int): String {
    val normalized = ((totalMinutes % 1440) + 1440) % 1440
    val h24 = normalized / 60
    val m = normalized % 60
    val period = if (h24 < 12) "ص" else "م"
    val h12 = when {
        h24 == 0 -> 12
        h24 > 12 -> h24 - 12
        else -> h24
    }
    return String.format(java.util.Locale.US, "%d:%02d %s", h12, m, period)
}
