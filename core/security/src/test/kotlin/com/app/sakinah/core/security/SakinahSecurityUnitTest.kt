package com.app.sakinah.core.security

import com.app.sakinah.core.model.HadithMeta
import com.app.sakinah.core.model.LibraryItem
import com.app.sakinah.core.model.MadhabSchool
import com.app.sakinah.core.model.QuranReciter
import com.app.sakinah.core.model.SourceMeta
import com.app.sakinah.core.model.VERIFIED_MADHAB_BOOKS
import com.app.sakinah.core.model.VERIFIED_TASBIH_PRESETS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SakinahSecurityUnitTest {

    @Test
    fun trustedHttpsAllowlistBlocksHttpAndUnknownDomains() {
        assertTrue(SakinahSecurityPolicy.isTrustedHttpsUrl("https://qurancomplex.gov.sa/"))
        assertTrue(SakinahSecurityPolicy.isTrustedHttpsUrl("https://api.alquran.cloud/v1/surah"))
        assertTrue(SakinahSecurityPolicy.isTrustedHttpsUrl("https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/ara-bukhari.json"))
        assertTrue(SakinahSecurityPolicy.isTrustedHttpsUrl("https://upload.wikimedia.org/wikipedia/commons/6/6d/test.ogg"))
        assertTrue(SakinahSecurityPolicy.isTrustedHttpsUrl("https://creativecommons.org/publicdomain/zero/1.0/"))

        assertFalse(SakinahSecurityPolicy.isTrustedHttpsUrl("http://qurancomplex.gov.sa/"))
        assertFalse(SakinahSecurityPolicy.isTrustedHttpsUrl("https://ads.example.com/tracker"))
        assertFalse(SakinahSecurityPolicy.isTrustedHttpsUrl("javascript:alert(1)"))
    }

    @Test
    fun sourceFirstPolicyRejectsUncitedOrUntrustedItems() {
        val validItem = LibraryItem(
            id = "h-1",
            kind = "bukhari",
            title = "إنما الأعمال بالنيات",
            subtitle = "صحيح البخاري · حديث ١",
            excerpt = "إنما الأعمال بالنيات",
            body = "إنما الأعمال بالنيات",
            source = SourceMeta(
                label = "صحيح البخاري",
                reference = "كتاب بدء الوحي · حديث ١",
                url = "https://sunnah.com/bukhari:1",
                site = "نصوص الأسانيد",
            ),
            hadith = HadithMeta(
                isnad = "حدثنا الحميدي...",
                narrator = "عمر بن الخطاب رضي الله عنه",
                sourceBook = "صحيح البخاري",
                chapter = "بدء الوحي",
                number = "1",
                grade = "صحيح",
                grader = "الإمام البخاري",
                takhrij = "أخرجه البخاري (1)",
                verifierUrl = "https://dorar.net/hadith",
                isnadUrl = "https://sunnah.com/bukhari:1",
            ),
        )
        assertTrue(SakinahSecurityPolicy.hasCompleteCitation(validItem))

        val missingIsnad = validItem.copy(hadith = validItem.hadith?.copy(isnad = ""))
        assertFalse(SakinahSecurityPolicy.hasCompleteCitation(missingIsnad))

        val untrustedSource = validItem.copy(source = validItem.source.copy(url = "https://unknown-blog.example/hadith"))
        assertFalse(SakinahSecurityPolicy.hasCompleteCitation(untrustedSource))
    }

    @Test
    fun safeAudioFilenameIsShortDeterministicAndValidatesDownloads() {
        val longUrl = "https://upload.wikimedia.org/wikipedia/commons/8/82/" + "a".repeat(250) + ".ogg"
        val file1 = SakinahSecurityPolicy.safeLocalAudioFilename(longUrl)
        val file2 = SakinahSecurityPolicy.safeLocalAudioFilename(longUrl)
        assertEquals(file1, file2)
        assertTrue(file1.length < 40)
        assertTrue(file1.endsWith(".ogg"))

        assertTrue(
            SakinahSecurityPolicy.validateDownload(
                httpStatus = 200,
                contentType = "application/json; charset=utf-8",
                sizeBytes = 5000,
                minBytes = 1024,
                allowedMimePrefixes = listOf("application/json", "text/plain"),
            ).isSuccess,
        )
        assertTrue(
            SakinahSecurityPolicy.validateDownload(
                httpStatus = 200,
                contentType = "text/html",
                sizeBytes = 5000,
                minBytes = 1024,
                allowedMimePrefixes = listOf("application/json"),
            ).isFailure,
        )
    }

    @Test
    fun sakinahLightAndDarkThemesExceedWcagAaContrast() {
        // Light theme: foreground #1D2B2A on ivory background #FAF7F0
        assertTrue(SakinahSecurityPolicy.contrastRatio(0xFF1D2B2AL, 0xFFFAF7F0L) >= 7.0)
        // Dark theme (v1.0.14 high-contrast): foreground #FCFFFC on deep emerald #071511
        assertTrue(SakinahSecurityPolicy.contrastRatio(0xFFFCFFFCL, 0xFF071511L) >= 12.0)
        // Dark primary button: onPrimary #0A2B21 on mint primary #A7EED0
        assertTrue(SakinahSecurityPolicy.contrastRatio(0xFF0A2B21L, 0xFFA7EED0L) >= 8.0)
    }

    @Test
    fun allFourMadhabsBooksTasbihPresetsAndQuranRecitersAreVerifiedHttps() {
        assertEquals(49, VERIFIED_MADHAB_BOOKS.size)
        assertEquals(49, VERIFIED_MADHAB_BOOKS.map { it.id }.toSet().size)
        MadhabSchool.entries.forEach { school ->
            assertTrue("Untrusted school URL: ${school.categoryUrl}", SakinahSecurityPolicy.isTrustedHttpsUrl(school.categoryUrl))
            assertTrue("School must have >= 9 verified books: ${school.id}", VERIFIED_MADHAB_BOOKS.count { it.school == school } >= 9)
        }
        VERIFIED_MADHAB_BOOKS.forEach { book ->
            assertTrue("Blank title: ${book.id}", book.title.isNotBlank())
            assertTrue("Blank author: ${book.id}", book.author.isNotBlank())
            assertTrue("Untrusted book URL: ${book.sourceUrl}", SakinahSecurityPolicy.isTrustedHttpsUrl(book.sourceUrl))
        }
        VERIFIED_TASBIH_PRESETS.forEach { preset ->
            assertTrue("Untrusted tasbih URL: ${preset.sourceUrl}", SakinahSecurityPolicy.isTrustedHttpsUrl(preset.sourceUrl))
        }
        QuranReciter.entries.forEach { reciter ->
            assertTrue(SakinahSecurityPolicy.isTrustedHttpsUrl(reciter.surahAudioUrl(1)))
            assertTrue(SakinahSecurityPolicy.isTrustedHttpsUrl(reciter.surahAudioUrl(114)))
        }
    }
}
