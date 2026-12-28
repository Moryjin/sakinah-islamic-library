package com.app.sakinah.core.data

import android.content.Context
import com.app.sakinah.core.database.SakinahStorage
import com.app.sakinah.core.model.AdhkarCategory
import com.app.sakinah.core.model.DownloadPackId
import com.app.sakinah.core.model.DownloadProgressItem
import com.app.sakinah.core.model.DownloadStatus
import com.app.sakinah.core.model.HadithBookSummary
import com.app.sakinah.core.model.HadithEntry
import com.app.sakinah.core.model.HadithSection
import com.app.sakinah.core.model.OnlineDhikr
import com.app.sakinah.core.model.QuranAyah
import com.app.sakinah.core.model.QuranSurah
import com.app.sakinah.core.model.QuranSurahSummary
import com.app.sakinah.core.model.SakinahLibraryBundle
import com.app.sakinah.core.security.SakinahSecurityPolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Shared hardened OkHttp factory enforcing "لا سند، لا نص" across EVERY network hop,
 * including HTTP 301/302/307/308 redirects, and blocking HTTPS -> HTTP downgrades.
 */
object SakinahTrustedHttp {
    fun newClient(connectTimeoutSec: Long = 20L, readTimeoutSec: Long = 45L): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(connectTimeoutSec, TimeUnit.SECONDS)
            .readTimeout(readTimeoutSec, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(false)
            .addNetworkInterceptor { chain ->
                val targetUrl = chain.request().url.toString()
                if (!SakinahSecurityPolicy.isTrustedHttpsUrl(targetUrl)) {
                    throw IOException("تم حظر تحويل غير موثوق خارج قائمة مصادر سَكينة.")
                }
                chain.proceed(chain.request())
            }
            .build()
}

object SakinahLibraryLoader {
    val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun parseAndVerifyBundle(rawJson: String): SakinahLibraryBundle {
        val raw = json.decodeFromString<SakinahLibraryBundle>(rawJson)
        val verified = raw.items.filter {
            SakinahSecurityPolicy.hasCompleteCitation(it, raw.allowedSourceHosts)
        }
        return raw.copy(items = verified)
    }

    fun loadFromAssets(context: Context): SakinahLibraryBundle {
        val raw = context.assets.open("sakinah_library_v2.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parseAndVerifyBundle(raw)
    }
}

/**
 * Fetches verified Quran (114 Surahs), Sahih Al-Bukhari (97 books), Sahih Muslim (57 sections),
 * and Hisn Al-Muslim Adhkar strictly from allowlisted HTTPS endpoints, transparently preferring
 * locally downloaded offline packs when available.
 */
class SakinahOnlineRepository(
    private val storage: SakinahStorage,
    cacheDir: File? = null,
) {
    private val hisnCacheDir: File? = cacheDir?.let { File(it, "hisn_offline_cache").apply { mkdirs() } }
    private val json = SakinahLibraryLoader.json
    private val http = SakinahTrustedHttp.newClient(connectTimeoutSec = 20L, readTimeoutSec = 45L)

    @Volatile private var cachedSurahs: List<QuranSurahSummary>? = null
    private val surahCache = ConcurrentHashMap<Int, QuranSurah>()
    @Volatile private var cachedBukhariBooks: List<HadithBookSummary>? = null
    @Volatile private var cachedMuslimBooks: List<HadithBookSummary>? = null
    private val hadithSectionCache = ConcurrentHashMap<String, HadithSection>()
    private val offlineJsonCache = ConcurrentHashMap<String, Pair<String, JsonObject>>()
    @Volatile private var cachedAdhkarCategories: List<AdhkarCategory>? = null

    fun invalidateOfflineCaches() {
        cachedSurahs = null
        surahCache.clear()
        cachedBukhariBooks = null
        cachedMuslimBooks = null
        hadithSectionCache.clear()
        offlineJsonCache.clear()
    }

    private fun readCachedOfflineJson(packKey: String, file: File): JsonObject {
        val stamp = "${file.absolutePath}:${file.lastModified()}:${file.length()}"
        offlineJsonCache[packKey]?.let { (cachedStamp, cachedObj) ->
            if (cachedStamp == stamp) return cachedObj
        }
        val parsed = json.parseToJsonElement(file.readText(Charsets.UTF_8)).jsonObject
        offlineJsonCache[packKey] = stamp to parsed
        return parsed
    }

    private fun fetchTrustedText(url: String): String {
        val safeUrl = SakinahSecurityPolicy.trustedUrlOrNull(url)
            ?: error("الرابط غير مدرج في قائمة مصادر سَكينة الموثوقة.")
        val req = Request.Builder()
            .url(safeUrl)
            .header("Accept", "application/json,text/plain;q=0.9,*/*;q=0.1")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("تعذر جلب البيانات من المصدر (HTTP ${resp.code})")
            return resp.body?.string().orEmpty().removePrefix("\uFEFF")
        }
    }

    suspend fun getQuranSurahs(): Result<List<QuranSurahSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            cachedSurahs?.let { return@runCatching it }
            val localFile = storage.getValidLocalDownloadFile(DownloadPackId.QURAN_UTHMANI.key)
            val list = if (localFile != null) {
                val root = readCachedOfflineJson(DownloadPackId.QURAN_UTHMANI.key, localFile)
                val surahsArr = (root["data"]?.jsonObject?.get("surahs") ?: root["surahs"])?.jsonArray.orEmpty()
                surahsArr.mapNotNull { elem ->
                    val o = elem.jsonObject
                    val num = o["number"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
                    QuranSurahSummary(
                        number = num,
                        name = o["name"]?.jsonPrimitive?.contentOrNull ?: "سورة $num",
                        englishName = o["englishName"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                        numberOfAyahs = o["ayahs"]?.jsonArray?.size ?: (o["numberOfAyahs"]?.jsonPrimitive?.intOrNull ?: 0),
                        revelationType = o["revelationType"]?.jsonPrimitive?.contentOrNull ?: "Meccan",
                    )
                }
            } else {
                val raw = fetchTrustedText("https://api.alquran.cloud/v1/surah")
                val data = json.parseToJsonElement(raw).jsonObject["data"]?.jsonArray
                    ?: error("استجابة غير صالحة من مصدر المصحف.")
                data.mapNotNull { elem ->
                    val o = elem.jsonObject
                    val num = o["number"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
                    QuranSurahSummary(
                        number = num,
                        name = o["name"]?.jsonPrimitive?.contentOrNull ?: "سورة $num",
                        englishName = o["englishName"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                        numberOfAyahs = o["numberOfAyahs"]?.jsonPrimitive?.intOrNull ?: 0,
                        revelationType = o["revelationType"]?.jsonPrimitive?.contentOrNull ?: "Meccan",
                    )
                }
            }
            cachedSurahs = list
            list
        }
    }

    suspend fun getQuranSurah(surahNumber: Int): Result<QuranSurah> = withContext(Dispatchers.IO) {
        runCatching {
            require(surahNumber in 1..114) { "رقم السورة غير صحيح" }
            surahCache[surahNumber]?.let { return@runCatching it }

            val localFile = storage.getValidLocalDownloadFile(DownloadPackId.QURAN_UTHMANI.key)
            val surahObj: JsonObject = if (localFile != null) {
                val root = readCachedOfflineJson(DownloadPackId.QURAN_UTHMANI.key, localFile)
                val surahsArr = (root["data"]?.jsonObject?.get("surahs") ?: root["surahs"])?.jsonArray.orEmpty()
                surahsArr.firstOrNull { it.jsonObject["number"]?.jsonPrimitive?.intOrNull == surahNumber }?.jsonObject
                    ?: error("لم يُعثر على السورة في الحزمة المحلية")
            } else {
                val raw = fetchTrustedText("https://api.alquran.cloud/v1/surah/$surahNumber/quran-uthmani")
                json.parseToJsonElement(raw).jsonObject["data"]?.jsonObject
                    ?: error("تعذر جلب السورة من المصدر")
            }

            val ayahs = surahObj["ayahs"]?.jsonArray.orEmpty().mapNotNull { elem ->
                val a = elem.jsonObject
                val text = a["text"]?.jsonPrimitive?.contentOrNull?.trim() ?: return@mapNotNull null
                QuranAyah(
                    numberInSurah = a["numberInSurah"]?.jsonPrimitive?.intOrNull ?: 0,
                    text = text,
                    juz = a["juz"]?.jsonPrimitive?.intOrNull ?: 1,
                    page = a["page"]?.jsonPrimitive?.intOrNull ?: 1,
                )
            }
            val parsed = QuranSurah(
                number = surahObj["number"]?.jsonPrimitive?.intOrNull ?: surahNumber,
                name = surahObj["name"]?.jsonPrimitive?.contentOrNull ?: "سورة $surahNumber",
                englishName = surahObj["englishName"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                numberOfAyahs = ayahs.size,
                revelationType = surahObj["revelationType"]?.jsonPrimitive?.contentOrNull ?: "Meccan",
                ayahs = ayahs,
            )
            surahCache[surahNumber] = parsed
            parsed
        }
    }

    suspend fun getHadithBooks(isBukhari: Boolean): Result<List<HadithBookSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            if (isBukhari) cachedBukhariBooks?.let { return@runCatching it }
            else cachedMuslimBooks?.let { return@runCatching it }

            val packId = if (isBukhari) DownloadPackId.BUKHARI else DownloadPackId.MUSLIM
            val localFile = storage.getValidLocalDownloadFile(packId.key)
            val root = if (localFile != null) {
                readCachedOfflineJson(packId.key, localFile)
            } else {
                val url = if (isBukhari) {
                    "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/ara-bukhari.json"
                } else {
                    "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/ara-muslim.json"
                }
                json.parseToJsonElement(fetchTrustedText(url)).jsonObject
            }
            val sections = root["metadata"]?.jsonObject?.get("sections")?.jsonObject ?: JsonObject(emptyMap())
            val books = sections.entries.mapNotNull { (k, v) ->
                val id = k.toIntOrNull() ?: return@mapNotNull null
                if (isBukhari && id <= 0) return@mapNotNull null
                val title = v.jsonPrimitive.contentOrNull?.trim().orEmpty().ifBlank {
                    if (id == 0) "المقدمة" else "الكتاب $id"
                }
                HadithBookSummary(id = id, title = title)
            }.sortedBy { it.id }

            if (isBukhari) cachedBukhariBooks = books else cachedMuslimBooks = books
            books
        }
    }

    suspend fun getHadithSection(isBukhari: Boolean, bookId: Int): Result<HadithSection> = withContext(Dispatchers.IO) {
        runCatching {
            val cacheKey = "${if (isBukhari) "b" else "m"}:$bookId"
            hadithSectionCache[cacheKey]?.let { return@runCatching it }

            val packId = if (isBukhari) DownloadPackId.BUKHARI else DownloadPackId.MUSLIM
            val localFile = storage.getValidLocalDownloadFile(packId.key)
            if (localFile != null) {
                val root = readCachedOfflineJson(packId.key, localFile)
                val title = root["metadata"]?.jsonObject?.get("sections")?.jsonObject
                    ?.get(bookId.toString())?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                    ?: if (bookId == 0) "المقدمة" else "الكتاب $bookId"
                val hadiths = root["hadiths"]?.jsonArray.orEmpty().mapNotNull { elem ->
                    val o = elem.jsonObject
                    val ref = o["reference"]?.jsonObject ?: return@mapNotNull null
                    if (ref["book"]?.jsonPrimitive?.intOrNull != bookId) return@mapNotNull null
                    val text = o["text"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotBlank() }
                        ?: return@mapNotNull null
                    HadithEntry(
                        number = o["hadithnumber"]?.jsonPrimitive?.intOrNull ?: 0,
                        arabicNumber = o["arabicnumber"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                        text = text,
                        book = bookId,
                        chapterNumber = ref["hadith"]?.jsonPrimitive?.intOrNull ?: 0,
                        grade = o["grades"]?.jsonArray?.firstOrNull()?.jsonObject?.get("grade")?.jsonPrimitive?.contentOrNull,
                    )
                }
                return@runCatching HadithSection(
                    title = title,
                    firstHadith = hadiths.firstOrNull()?.number ?: 0,
                    lastHadith = hadiths.lastOrNull()?.number ?: 0,
                    hadiths = hadiths,
                ).also { hadithSectionCache[cacheKey] = it }
            }

            val edition = if (isBukhari) "ara-bukhari" else "ara-muslim"
            val raw = fetchTrustedText("https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$edition/sections/$bookId.json")
            val root = json.parseToJsonElement(raw).jsonObject
            val meta = root["metadata"]?.jsonObject
            val title = meta?.get("section")?.jsonObject?.get(bookId.toString())?.jsonPrimitive?.contentOrNull
                ?.takeIf { it.isNotBlank() } ?: if (bookId == 0) "المقدمة" else "الكتاب $bookId"
            val detail = meta?.get("section_detail")?.jsonObject?.get(bookId.toString())?.jsonObject
            val hadiths = root["hadiths"]?.jsonArray.orEmpty().mapNotNull { elem ->
                val o = elem.jsonObject
                val text = o["text"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotBlank() }
                    ?: return@mapNotNull null
                val ref = o["reference"]?.jsonObject
                HadithEntry(
                    number = o["hadithnumber"]?.jsonPrimitive?.intOrNull ?: 0,
                    arabicNumber = o["arabicnumber"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                    text = text,
                    book = ref?.get("book")?.jsonPrimitive?.intOrNull ?: bookId,
                    chapterNumber = ref?.get("hadith")?.jsonPrimitive?.intOrNull ?: 0,
                    grade = o["grades"]?.jsonArray?.firstOrNull()?.jsonObject?.get("grade")?.jsonPrimitive?.contentOrNull,
                )
            }
            HadithSection(
                title = title,
                firstHadith = detail?.get("hadithnumber_first")?.jsonPrimitive?.intOrNull ?: (hadiths.firstOrNull()?.number ?: 0),
                lastHadith = detail?.get("hadithnumber_last")?.jsonPrimitive?.intOrNull ?: (hadiths.lastOrNull()?.number ?: 0),
                hadiths = hadiths,
            ).also { hadithSectionCache[cacheKey] = it }
        }
    }

    suspend fun getAdhkarCategories(): Result<List<AdhkarCategory>> = withContext(Dispatchers.IO) {
        runCatching {
            cachedAdhkarCategories?.let { return@runCatching it }
            val cacheFile = hisnCacheDir?.let { File(it, "hisn_categories.json") }
            val raw = cacheFile?.takeIf { it.isFile && it.length() > 32 }?.runCatching { readText(Charsets.UTF_8) }?.getOrNull()
                ?: fetchTrustedText("https://www.hisnmuslim.com/api/ar/husn_ar.json").also { fetched ->
                    if (fetched.length > 32) runCatching { cacheFile?.writeText(fetched, Charsets.UTF_8) }
                }
            val root = json.parseToJsonElement(raw).jsonObject
            val arr = root["العربية"]?.jsonArray ?: root.values.firstOrNull()?.jsonArray.orEmpty()
            val cats = arr.mapNotNull { elem ->
                val o = elem.jsonObject
                val id = o["ID"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
                val title = o["TITLE"]?.jsonPrimitive?.contentOrNull?.trim() ?: return@mapNotNull null
                AdhkarCategory(
                    id = id,
                    title = title,
                    sourceUrl = "https://www.hisnmuslim.com/api/ar/$id.json",
                )
            }
            cachedAdhkarCategories = cats
            cats
        }
    }

    suspend fun getAdhkarCategory(categoryId: Int): Result<Pair<String, List<OnlineDhikr>>> = withContext(Dispatchers.IO) {
        runCatching {
            val cacheFile = hisnCacheDir?.let { File(it, "hisn_cat_$categoryId.json") }
            val raw = cacheFile?.takeIf { it.isFile && it.length() > 16 }?.runCatching { readText(Charsets.UTF_8) }?.getOrNull()
                ?: fetchTrustedText("https://www.hisnmuslim.com/api/ar/$categoryId.json").also { fetched ->
                    if (fetched.length > 16) runCatching { cacheFile?.writeText(fetched, Charsets.UTF_8) }
                }
            val root = json.parseToJsonElement(raw).jsonObject
            val firstEntry = root.entries.firstOrNull() ?: error("تعذر قراءة باب الأذكار")
            val items = firstEntry.value.jsonArray.mapNotNull { elem ->
                val o = elem.jsonObject
                val text = o["ARABIC_TEXT"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotBlank() }
                    ?: return@mapNotNull null
                OnlineDhikr(
                    id = o["ID"]?.jsonPrimitive?.intOrNull ?: 0,
                    text = text,
                    repeat = o["REPEAT"]?.jsonPrimitive?.contentOrNull ?: "١",
                )
            }
            firstEntry.key to items
        }
    }
}

/**
 * Native Offline Content & Licensed Recitation Download Manager (carries forward all v1.0.11–v1.0.15 hardening):
 * - Deletes previous partial/stale files before retry
 * - Validates HTTPS allowlist, HTTP 200, MIME type, size, and JSON parse integrity
 * - Uses short safe filenames for long Wikimedia audio URLs
 * - Supports live progress tracking, cancellation, retry & clean deletion
 */
class SakinahDownloadManager(
    context: Context,
    private val storage: SakinahStorage,
) {
    private val appContext = context.applicationContext
    private val packsDir = File(appContext.filesDir, "sakinah_packs").apply { mkdirs() }
    private val audioDir = File(appContext.filesDir, "sakinah_audio").apply { mkdirs() }
    private val http = SakinahTrustedHttp.newClient(connectTimeoutSec = 25L, readTimeoutSec = 120L)

    private val activeCalls = ConcurrentHashMap<String, Call>()
    private val _tasks = MutableStateFlow<Map<String, DownloadProgressItem>>(emptyMap())
    val tasks: StateFlow<Map<String, DownloadProgressItem>> = _tasks.asStateFlow()

    suspend fun downloadPack(pack: DownloadPackId): Result<File> =
        downloadInternal(
            key = pack.key,
            title = pack.title,
            url = pack.sourceUrl,
            targetFile = File(packsDir, pack.fileName),
            allowedMimePrefixes = listOf("application/json", "text/json", "text/plain", "application/octet-stream"),
            verifyJson = true,
        )

    suspend fun downloadRecitation(title: String, audioUrl: String): Result<File> {
        val safeFile = File(audioDir, SakinahSecurityPolicy.safeLocalAudioFilename(audioUrl))
        return downloadInternal(
            key = "audio:$audioUrl",
            title = title,
            url = audioUrl,
            targetFile = safeFile,
            allowedMimePrefixes = listOf("audio/", "application/ogg", "application/octet-stream"),
            verifyJson = false,
        )
    }

    fun cancelDownload(key: String) {
        activeCalls.remove(key)?.cancel()
        _tasks.update { current ->
            current + (key to (current[key]?.copy(status = DownloadStatus.IDLE, progress = 0f, error = "تم إلغاء التنزيل")
                ?: DownloadProgressItem(key = key, title = key, status = DownloadStatus.IDLE)))
        }
    }

    suspend fun deleteDownload(key: String) {
        cancelDownload(key)
        storage.removeDownloadRecord(key)
        _tasks.update { it - key }
    }

    private suspend fun downloadInternal(
        key: String,
        title: String,
        url: String,
        targetFile: File,
        allowedMimePrefixes: List<String>,
        verifyJson: Boolean,
    ): Result<File> = withContext(Dispatchers.IO) {
        val trustedUrl = SakinahSecurityPolicy.trustedUrlOrNull(url)
            ?: return@withContext Result.failure(IllegalArgumentException("رابط التنزيل غير مدرج ضمن مصادر سَكينة الموثوقة."))

        activeCalls.remove(key)?.cancel()
        val tempFile = File(targetFile.parentFile, "${targetFile.name}.part")
        // v1.0.15 hardening: remove stale target and partial files cleanly before retry
        runCatching { tempFile.delete() }
        runCatching { targetFile.delete() }

        _tasks.update {
            it + (key to DownloadProgressItem(key = key, title = title, status = DownloadStatus.DOWNLOADING, progress = 0.02f))
        }

        val call = http.newCall(Request.Builder().url(trustedUrl).build())
        activeCalls[key] = call

        try {
            call.execute().use { resp ->
                val body = resp.body ?: error("الاستجابة فارغة من المصدر.")
                val contentLength = body.contentLength()
                val mime = resp.header("Content-Type")
                var written = 0L
                var lastEmitMs = 0L

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            written += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmitMs >= 160L) {
                                lastEmitMs = now
                                val ratio = if (contentLength > 0L) (written.toFloat() / contentLength.toFloat()).coerceIn(0.02f, 0.96f) else 0.5f
                                _tasks.update { m ->
                                    m + (key to DownloadProgressItem(key, title, DownloadStatus.DOWNLOADING, ratio, written))
                                }
                            }
                        }
                    }
                }

                val validation = SakinahSecurityPolicy.validateDownload(
                    httpStatus = resp.code,
                    contentType = mime,
                    sizeBytes = written,
                    minBytes = 1024L,
                    allowedMimePrefixes = allowedMimePrefixes,
                )
                if (validation.isFailure) {
                    tempFile.delete()
                    val msg = validation.exceptionOrNull()?.message ?: "فشل التحقق من الملف المنزّل."
                    _tasks.update { it + (key to DownloadProgressItem(key, title, DownloadStatus.FAILED, 0f, error = msg)) }
                    return@withContext Result.failure(IllegalStateException(msg))
                }

                if (verifyJson) {
                    val parsedOk = runCatching {
                        SakinahLibraryLoader.json.parseToJsonElement(tempFile.readText(Charsets.UTF_8))
                        true
                    }.getOrDefault(false)
                    if (!parsedOk) {
                        tempFile.delete()
                        val msg = "ملف الحزمة تالف أو غير مكتمل."
                        _tasks.update { it + (key to DownloadProgressItem(key, title, DownloadStatus.FAILED, 0f, error = msg)) }
                        return@withContext Result.failure(IllegalStateException(msg))
                    }
                }

                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }

                try {
                    storage.saveDownloadRecord(key, title, trustedUrl, targetFile.absolutePath, targetFile.length())
                } catch (saveErr: Exception) {
                    targetFile.delete()
                    throw saveErr
                }

                _tasks.update {
                    it + (key to DownloadProgressItem(key, title, DownloadStatus.COMPLETED, 1f, targetFile.length(), targetFile.absolutePath))
                }
                Result.success(targetFile)
            }
        } catch (e: Exception) {
            runCatching { tempFile.delete() }
            val friendly = when {
                e.message?.contains("ENOSPC", ignoreCase = true) == true -> "مساحة التخزين على الجهاز غير كافية لإكمال التنزيل."
                call.isCanceled() -> "تم إلغاء التنزيل."
                else -> "تعذر إكمال التنزيل: ${e.message ?: "تحقق من اتصال الإنترنت"}"
            }
            _tasks.update {
                it + (key to DownloadProgressItem(key, title, DownloadStatus.FAILED, 0f, error = friendly))
            }
            Result.failure(e)
        } finally {
            activeCalls.remove(key)
        }
    }
}
