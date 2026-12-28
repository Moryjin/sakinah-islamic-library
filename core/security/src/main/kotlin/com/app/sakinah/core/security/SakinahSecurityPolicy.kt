package com.app.sakinah.core.security

import com.app.sakinah.core.model.LibraryItem
import java.net.URI
import java.security.MessageDigest
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Sakinah Core Policy Engine — "لا سند، لا نص" (No Source, No Text).
 *
 * Enforces:
 * 1. Strict HTTPS-only allowlisted source domains (zero untrusted redirects or ad domains).
 * 2. Complete citation verification before ANY religious item can be displayed.
 * 3. Safe short filenames for long Wikimedia Commons audio URLs (v1.0.15 stability carry-over).
 * 4. WCAG AA contrast ratio calculation for light/dark/AMOLED theme verification.
 */
object SakinahSecurityPolicy {
    val DEFAULT_ALLOWED_HOSTS: Set<String> = setOf(
        "alquran.cloud",
        "api.alquran.cloud",
        "cdn.islamic.network",
        "qurancomplex.gov.sa",
        "quran.ksu.edu.sa",
        "dorar.net",
        "hisnmuslim.com",
        "www.hisnmuslim.com",
        "sunnah.com",
        "github.com",
        "cdn.jsdelivr.net",
        "shamela.ws",
        "binbaz.org.sa",
        "commons.wikimedia.org",
        "upload.wikimedia.org",
        "creativecommons.org",
    )

    fun isTrustedHttpsUrl(
        rawUrl: String,
        extraAllowedHosts: Collection<String> = emptyList(),
    ): Boolean {
        val trimmed = rawUrl.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) return false
        return runCatching {
            val uri = URI(trimmed)
            val host = uri.host?.lowercase() ?: return false
            if (uri.userInfo != null) return false
            if (uri.port != -1 && uri.port != 443) return false
            val allHosts = if (extraAllowedHosts.isEmpty()) {
                DEFAULT_ALLOWED_HOSTS
            } else {
                DEFAULT_ALLOWED_HOSTS + extraAllowedHosts.map { it.lowercase() }
            }
            uri.scheme.equals("https", ignoreCase = true) && host in allHosts
        }.getOrDefault(false)
    }

    fun trustedUrlOrNull(
        rawUrl: String,
        extraAllowedHosts: Collection<String> = emptyList(),
    ): String? = if (isTrustedHttpsUrl(rawUrl, extraAllowedHosts)) rawUrl.trim() else null

    /**
     * Enforces "لا سند، لا نص": every item MUST carry a complete source card with an allowlisted HTTPS URL,
     * plus specialized verification fields for Hadith, Tafsir, Books, Qiraat, and Licensed Recitations.
     */
    fun hasCompleteCitation(
        item: LibraryItem,
        extraAllowedHosts: Collection<String> = emptyList(),
    ): Boolean {
        val basic = item.source.label.isNotBlank() &&
            item.source.reference.isNotBlank() &&
            item.source.site.isNotBlank() &&
            isTrustedHttpsUrl(item.source.url, extraAllowedHosts)
        if (!basic) return false

        val hadith = item.hadith
        if (hadith != null) {
            val ok = hadith.isnad.isNotBlank() &&
                hadith.narrator.isNotBlank() &&
                hadith.sourceBook.isNotBlank() &&
                hadith.chapter.isNotBlank() &&
                hadith.number.isNotBlank() &&
                hadith.grade.isNotBlank() &&
                hadith.grader.isNotBlank() &&
                hadith.takhrij.isNotBlank() &&
                isTrustedHttpsUrl(hadith.verifierUrl, extraAllowedHosts) &&
                isTrustedHttpsUrl(hadith.isnadUrl, extraAllowedHosts)
            if (!ok) return false
        }

        val tafsir = item.tafsir
        if (tafsir != null) {
            val ok = tafsir.tafsirName.isNotBlank() &&
                tafsir.scholar.isNotBlank() &&
                tafsir.ayahRange.isNotBlank() &&
                isTrustedHttpsUrl(tafsir.tafsirUrl, extraAllowedHosts)
            if (!ok) return false
        }

        val book = item.book
        if (book != null) {
            val ok = book.author.isNotBlank() &&
                book.edition.isNotBlank() &&
                book.location.isNotBlank()
            if (!ok) return false
        }

        val qiraat = item.qiraat
        if (qiraat != null) {
            val ok = qiraat.qari.isNotBlank() &&
                qiraat.riwayah.isNotBlank() &&
                qiraat.tariq.isNotBlank() &&
                qiraat.locus.isNotBlank() &&
                isTrustedHttpsUrl(qiraat.qiraatSource, extraAllowedHosts)
            if (!ok) return false
        }

        val recitations = item.recitations
        if (recitations != null) {
            val ok = recitations.all { rec ->
                rec.title.isNotBlank() &&
                    rec.reciter.isNotBlank() &&
                    rec.riwayah.isNotBlank() &&
                    rec.publisher.isNotBlank() &&
                    rec.license.isNotBlank() &&
                    rec.note.isNotBlank() &&
                    isTrustedHttpsUrl(rec.sourcePage, extraAllowedHosts) &&
                    isTrustedHttpsUrl(rec.audioUrl, extraAllowedHosts) &&
                    rec.licenseUrl.startsWith("https://creativecommons.org/")
            }
            if (!ok) return false
        }

        return true
    }

    /**
     * Generates a deterministic, short, filesystem-safe filename for long Wikimedia/CDN audio URLs
     * (carries forward the v1.0.15 fix preventing ENAMETOOLONG on Android filesystems).
     */
    fun safeLocalAudioFilename(audioUrl: String): String {
        val ext = audioUrl.substringBefore('?').substringAfterLast('.', "ogg")
            .lowercase()
            .filter { it.isLetterOrDigit() }
            .take(5)
            .ifBlank { "ogg" }
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(audioUrl.toByteArray(Charsets.UTF_8))
            .take(10)
            .joinToString("") { "%02x".format(it) }
        return "recitation_$hash.$ext"
    }

    /**
     * Validates downloaded pack/audio metadata before committing it to local storage.
     */
    fun validateDownload(
        httpStatus: Int,
        contentType: String?,
        sizeBytes: Long,
        minBytes: Long,
        allowedMimePrefixes: List<String>,
    ): Result<Unit> {
        if (httpStatus !in 200..299) {
            return Result.failure(IllegalStateException("فشل الخادم برمز الاستجابة HTTP $httpStatus"))
        }
        if (sizeBytes < minBytes) {
            return Result.failure(IllegalStateException("الملف المنزّل غير مكتمل ($sizeBytes بايت)"))
        }
        val cleanMime = contentType?.substringBefore(';')?.trim()?.lowercase().orEmpty()
        if (cleanMime.isNotEmpty() && allowedMimePrefixes.none { cleanMime.startsWith(it) }) {
            return Result.failure(IllegalStateException("نوع الملف غير متوقع ($cleanMime)"))
        }
        return Result.success(Unit)
    }

    /**
     * Computes WCAG 2.1 contrast ratio between two 0xAARRGGBB or 0xRRGGBB colors (target >= 4.5 for AA body text).
     */
    fun contrastRatio(fgArgb: Long, bgArgb: Long): Double {
        val l1 = relativeLuminance(fgArgb)
        val l2 = relativeLuminance(bgArgb)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Long): Double {
        val r = linearize(((color shr 16) and 0xFF) / 255.0)
        val g = linearize(((color shr 8) and 0xFF) / 255.0)
        val b = linearize((color and 0xFF) / 255.0)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun linearize(channel: Double): Double =
        if (channel <= 0.03928) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)
}
