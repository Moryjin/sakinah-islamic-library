package com.app.sakinah.core.data

import com.app.sakinah.core.model.ShamelaBookIndex
import com.app.sakinah.core.model.ShamelaPageContent
import com.app.sakinah.core.model.ShamelaTocItem
import com.app.sakinah.core.security.SakinahSecurityPolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

object ShamelaHtmlParser {
    private val BOOK_URL_REGEX = Regex("""https://shamela\.ws/book/(\d+)""")
    private val TITLE_TAG_REGEX = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val NASS_DIV_REGEX = Regex("""<div[^>]*class="[^"]*nass[^"]*"[^>]*>(.*?)</div>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val BTN_TAG_REGEX = Regex("""<a[^>]*class="[^"]*btn_tag[^"]*"[^>]*>.*?</a>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val HAMESH_P_REGEX = Regex("""<p[^>]*class="[^"]*hamesh[^"]*"[^>]*>(.*?)</p>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val P_TAG_REGEX = Regex("""<p[^>]*>(.*?)</p>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val HTML_TAG_REGEX = Regex("""<[^>]+>""")
    private val MULTI_SPACE_REGEX = Regex("""[ \t]{2,}""")
    private val NUMERIC_ENTITY_REGEX = Regex("""&#(\d+);""")
    private val HEX_ENTITY_REGEX = Regex("""&#x([0-9a-fA-F]+);""")

    fun extractBookId(url: String): Int? = BOOK_URL_REGEX.find(url.trim())?.groupValues?.getOrNull(1)?.toIntOrNull()

    fun decodeHtmlEntities(input: String): String {
        var s = input
            .replace("&nbsp;", " ")
            .replace("&quot;", "\"")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&laquo;", "«")
            .replace("&raquo;", "»")
            .replace("&#039;", "'")
            .replace("&apos;", "'")
        s = NUMERIC_ENTITY_REGEX.replace(s) { m ->
            val code = m.groupValues[1].toIntOrNull() ?: return@replace m.value
            code.toChar().toString()
        }
        s = HEX_ENTITY_REGEX.replace(s) { m ->
            val code = m.groupValues[1].toIntOrNull(16) ?: return@replace m.value
            code.toChar().toString()
        }
        return s
    }

    private fun cleanInlineHtml(fragment: String): String {
        val withoutBtn = BTN_TAG_REGEX.replace(fragment, "")
        val withBreaks = withoutBtn.replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), "\n")
        val stripped = HTML_TAG_REGEX.replace(withBreaks, "")
        return decodeHtmlEntities(stripped)
            .lines()
            .joinToString("\n") { MULTI_SPACE_REGEX.replace(it.trim(), " ") }
            .trim()
    }

    fun parseIndexHtml(bookId: Int, htmlBody: String, fallbackTitle: String = "كتاب رقم $bookId"): ShamelaBookIndex {
        val pageTitleRaw = TITLE_TAG_REGEX.find(htmlBody)?.groupValues?.getOrNull(1)?.let { cleanInlineHtml(it) }.orEmpty()
        val cleanTitle = pageTitleRaw.substringBefore(" - المكتبة الشاملة").ifBlank { fallbackTitle }

        val linkRegex = Regex("""href="https://shamela\.ws/book/$bookId/(\d+)"[^>]*>(.*?)</a>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val toc = mutableListOf<ShamelaTocItem>()
        val seenPages = mutableSetOf<Int>()
        var maxPage = 1

        linkRegex.findAll(htmlBody).forEach { m ->
            val pNum = m.groupValues[1].toIntOrNull() ?: return@forEach
            if (pNum > maxPage) maxPage = pNum
            val label = cleanInlineHtml(m.groupValues[2])
            if (label.isNotBlank() && label.length >= 2 && !label.all { it.isDigit() } && seenPages.add(pNum)) {
                toc += ShamelaTocItem(title = label, pageNumber = pNum)
            }
        }

        return ShamelaBookIndex(
            bookId = bookId,
            title = cleanTitle,
            totalPages = maxPage.coerceAtLeast(1),
            toc = toc,
            sourceUrl = "https://shamela.ws/book/$bookId",
        )
    }

    fun parsePageHtml(
        bookId: Int,
        pageNumber: Int,
        htmlBody: String,
        fallbackBookTitle: String = "كتاب رقم $bookId",
    ): ShamelaPageContent {
        val titleRaw = TITLE_TAG_REGEX.find(htmlBody)?.groupValues?.getOrNull(1)?.let { cleanInlineHtml(it) }.orEmpty()
        val bookTitle = titleRaw.substringBefore(" - المكتبة الشاملة").ifBlank { fallbackBookTitle }

        val pageNumRegex = Regex("""https://shamela\.ws/book/$bookId/(\d+)""")
        val maxPage = pageNumRegex.findAll(htmlBody)
            .mapNotNull { it.groupValues[1].toIntOrNull() }
            .maxOrNull()
            ?.coerceAtLeast(pageNumber)
            ?: pageNumber

        val nassHtml = NASS_DIV_REGEX.find(htmlBody)?.groupValues?.getOrNull(1).orEmpty()
        val paragraphs = mutableListOf<String>()
        val footnotes = mutableListOf<String>()

        if (nassHtml.isNotBlank()) {
            // Split footnotes if marked by <p class="hamesh"> or <hr>
            val hameshBlocks = HAMESH_P_REGEX.findAll(nassHtml).map { cleanInlineHtml(it.groupValues[1]) }.filter { it.isNotBlank() }.toList()
            footnotes.addAll(hameshBlocks)
            val withoutHamesh = HAMESH_P_REGEX.replace(nassHtml, "")

            val hrSplit = withoutHamesh.split(Regex("""<hr[^>]*>""", RegexOption.IGNORE_CASE), limit = 2)
            val mainHtml = hrSplit[0]
            if (hrSplit.size > 1) {
                val extraFoot = cleanInlineHtml(hrSplit[1])
                if (extraFoot.isNotBlank()) {
                    footnotes.addAll(extraFoot.lines().map { it.trim() }.filter { it.isNotBlank() })
                }
            }

            val pMatches = P_TAG_REGEX.findAll(mainHtml).map { cleanInlineHtml(it.groupValues[1]) }.filter { it.isNotBlank() }.toList()
            if (pMatches.isNotEmpty()) {
                paragraphs.addAll(pMatches)
            } else {
                val fallback = cleanInlineHtml(mainHtml)
                if (fallback.isNotBlank()) paragraphs.add(fallback)
            }
        }

        return ShamelaPageContent(
            bookId = bookId,
            pageNumber = pageNumber,
            totalPages = maxPage,
            bookTitle = bookTitle,
            paragraphs = paragraphs,
            footnotes = footnotes,
            sourceUrl = "https://shamela.ws/book/$bookId/$pageNumber",
        )
    }
}

/**
 * Fetches authentic book indexes and page contents directly from shamela.ws (trusted HTTPS allowlist)
 * so users can read Four Madhabs & Ahl al-Sunnah books comfortably inside Sakinah.
 */
class ShamelaReaderRepository(
    cacheDir: File? = null,
) {
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val diskDir: File? = cacheDir?.let { File(it, "shamela_offline_cache").apply { mkdirs() } }
    private val indexCache = ConcurrentHashMap<Int, ShamelaBookIndex>()
    private val pageCache = ConcurrentHashMap<String, ShamelaPageContent>()

    fun cachedPagesCount(): Int = diskDir?.listFiles { f -> f.isFile && f.name.startsWith("page_") }?.size ?: 0

    private fun readDisk(name: String): String? =
        diskDir?.let { File(it, name) }?.takeIf { it.isFile && it.length() > 64 }?.runCatching { readText(Charsets.UTF_8) }?.getOrNull()

    private fun writeDisk(name: String, content: String) {
        if (content.length < 64) return
        diskDir?.let { dir ->
            runCatching { File(dir, name).writeText(content, Charsets.UTF_8) }
        }
    }

    private fun fetchShamelaHtml(url: String): String {
        val safeUrl = SakinahSecurityPolicy.trustedUrlOrNull(url)
            ?: error("الرابط خارج قائمة مصادر سَكينة الموثوقة.")
        val req = Request.Builder()
            .url(safeUrl)
            .header("User-Agent", "SakinahIslamicLibrary/2.3 (Android; Native Reader)")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("تعذر جلب الصفحة من المكتبة الشاملة (HTTP ${resp.code})")
            return resp.body?.string().orEmpty()
        }
    }

    suspend fun getBookIndex(bookId: Int, fallbackTitle: String): Result<ShamelaBookIndex> = withContext(Dispatchers.IO) {
        runCatching {
            indexCache[bookId]?.let { return@runCatching it }
            val diskName = "index_$bookId.html"
            val html = readDisk(diskName) ?: fetchShamelaHtml("https://shamela.ws/book/$bookId").also { writeDisk(diskName, it) }
            val parsed = ShamelaHtmlParser.parseIndexHtml(bookId, html, fallbackTitle)
            indexCache[bookId] = parsed
            parsed
        }
    }

    suspend fun getBookPage(bookId: Int, pageNumber: Int, fallbackTitle: String): Result<ShamelaPageContent> = withContext(Dispatchers.IO) {
        runCatching {
            val safePage = pageNumber.coerceAtLeast(1)
            val cacheKey = "$bookId:$safePage"
            pageCache[cacheKey]?.let { return@runCatching it }
            val diskName = "page_${bookId}_$safePage.html"
            val html = readDisk(diskName) ?: fetchShamelaHtml("https://shamela.ws/book/$bookId/$safePage").also { writeDisk(diskName, it) }
            val parsed = ShamelaHtmlParser.parsePageHtml(bookId, safePage, html, fallbackTitle)
            pageCache[cacheKey] = parsed
            parsed
        }
    }
}
