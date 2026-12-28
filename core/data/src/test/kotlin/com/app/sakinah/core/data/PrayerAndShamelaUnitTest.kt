package com.app.sakinah.core.data

import com.app.sakinah.core.model.PrayerCalculationMethod
import com.app.sakinah.core.model.formatClockMinutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerAndShamelaUnitTest {

    @Test
    fun qiblaBearingAndDistanceMatchKnownCities() {
        // Riyadh -> Kaaba is roughly West-South-West (~244 deg)
        val riyadhBearing = PrayerAndQiblaEngine.computeQiblaBearing(24.7136, 46.6753)
        assertTrue("Riyadh Qibla expected ~244°, got $riyadhBearing", riyadhBearing in 238.0..250.0)

        // Cairo -> Kaaba is roughly South-East (~136 deg)
        val cairoBearing = PrayerAndQiblaEngine.computeQiblaBearing(30.0444, 31.2357)
        assertTrue("Cairo Qibla expected ~136°, got $cairoBearing", cairoBearing in 130.0..142.0)

        // Tunis -> Kaaba is roughly East-South-East (~112-114 deg)
        val tunisBearing = PrayerAndQiblaEngine.computeQiblaBearing(36.8065, 10.1815)
        assertTrue("Tunis Qibla expected ~113°, got $tunisBearing", tunisBearing in 108.0..118.0)

        // Distance from Riyadh to Mecca is ~790-810 km
        val riyadhDist = PrayerAndQiblaEngine.computeDistanceToKaabaKm(24.7136, 46.6753)
        assertTrue("Riyadh distance expected ~790km, got $riyadhDist", riyadhDist in 750.0..850.0)
    }

    @Test
    fun prayerTimesAreChronologicallyOrderedAndAstronomicallySound() {
        val makkah = PrayerAndQiblaEngine.computePrayerTimes(
            year = 2026,
            month = 12,
            day = 7,
            latDeg = 21.4225,
            lonDeg = 39.8262,
            tzOffsetHours = 3.0,
            method = PrayerCalculationMethod.UMM_AL_QURA,
            asrHanafi = false,
        )
        assertTrue(makkah.fajrMinutes < makkah.sunriseMinutes)
        assertTrue(makkah.sunriseMinutes < makkah.dhuhrMinutes)
        assertTrue(makkah.dhuhrMinutes < makkah.asrMinutes)
        assertTrue(makkah.asrMinutes < makkah.maghribMinutes)
        assertTrue(makkah.maghribMinutes < makkah.ishaMinutes)
        // Umm Al-Qura Isha is ~90 min after Maghrib (within 2 min rounding)
        val diff = makkah.ishaMinutes - makkah.maghribMinutes
        assertTrue("Umm Al-Qura Isha-Maghrib expected ~89-91m, got $diff", diff in 87..93)

        val hanafi = PrayerAndQiblaEngine.computePrayerTimes(
            year = 2026, month = 12, day = 7,
            latDeg = 21.4225, lonDeg = 39.8262, tzOffsetHours = 3.0,
            method = PrayerCalculationMethod.UMM_AL_QURA, asrHanafi = true,
        )
        assertTrue("Hanafi Asr must be later than Standard Asr", hanafi.asrMinutes > makkah.asrMinutes)
        assertEquals("12:00 م", formatClockMinutes(720))
    }

    @Test
    fun shamelaHtmlParserExtractsTocParagraphsAndFootnotesCleanly() {
        assertEquals(6910, ShamelaHtmlParser.extractBookId("https://shamela.ws/book/6910"))
        assertEquals(null, ShamelaHtmlParser.extractBookId("https://binbaz.org.sa/categories/fiqhi"))

        val sampleIndex = """
            <html><head><title>المغني لابن قدامة - المكتبة الشاملة</title></head><body>
            <a href="https://shamela.ws/book/6910/5">مقدمة التحقيق</a>
            <a href="https://shamela.ws/book/6910/68">كتاب الطهارة</a>
            <a href="https://shamela.ws/book/6910/7955">آخر صفحة</a>
            </body></html>
        """.trimIndent()
        val idx = ShamelaHtmlParser.parseIndexHtml(6910, sampleIndex)
        assertEquals("المغني لابن قدامة", idx.title)
        assertEquals(7955, idx.totalPages)
        assertEquals(3, idx.toc.size)
        assertEquals(68, idx.toc[1].pageNumber)

        val samplePage = """
            <html><head><title>المغني لابن قدامة - المكتبة الشاملة</title></head><body>
            <div class="nass margin-top-10">
              <p><span class="anchor"></span>قال أبو القاسم &laquo;رحمه الله&raquo;<a href="#p1" class="btn_tag">نسخ</a></p>
              <p>باب ما تكون به الطهارة (١)<a href="#p2" class="btn_tag">نسخ</a></p>
              <p class="hamesh">(١) أخرجه البخاري في الصحيح.</p>
            </div>
            <a href="https://shamela.ws/book/6910/7955">الأخيرة</a>
            </body></html>
        """.trimIndent()
        val page = ShamelaHtmlParser.parsePageHtml(6910, 68, samplePage)
        assertEquals(2, page.paragraphs.size)
        assertTrue(page.paragraphs[0].contains("«رحمه الله»"))
        assertTrue(!page.paragraphs[0].contains("نسخ"))
        assertEquals(1, page.footnotes.size)
        assertTrue(page.footnotes[0].contains("أخرجه البخاري"))
        assertEquals(7955, page.totalPages)
    }

    @Test
    fun solarSkyStateHandlesDaytimeAndMidnightWraparound() {
        val noon = SakinahKhatmahAndSolarEngine.computeSolarSkyState(
            nowMinutes = 12 * 60,
            fajrMin = 5 * 60,
            sunriseMin = 6 * 60,
            dhuhrMin = 12 * 60,
            asrMin = 15 * 60,
            maghribMin = 18 * 60,
            ishaMin = 19 * 60 + 30,
        )
        assertTrue(noon.isDaytime)
        assertEquals(0.5f, noon.progress, 0.02f)
        assertEquals(SkyPhase.NOON, noon.phase)

        val afterMidnight = SakinahKhatmahAndSolarEngine.computeSolarSkyState(
            nowMinutes = 1 * 60,
            fajrMin = 5 * 60,
            sunriseMin = 6 * 60,
            dhuhrMin = 12 * 60,
            asrMin = 15 * 60,
            maghribMin = 18 * 60,
            ishaMin = 19 * 60 + 30,
        )
        assertTrue(!afterMidnight.isDaytime)
        assertTrue(afterMidnight.progress in 0.5f..0.7f)
        assertEquals(SkyPhase.NIGHT_STARS, afterMidnight.phase)
    }

    @Test
    fun shortestCompassDeltaWrapsCleanlyAcrossZero() {
        assertEquals(2f, SakinahKhatmahAndSolarEngine.shortestCompassDelta(359f, 1f), 0.01f)
        assertEquals(-2f, SakinahKhatmahAndSolarEngine.shortestCompassDelta(1f, 359f), 0.01f)
        assertEquals(0f, SakinahKhatmahAndSolarEngine.shortestCompassDelta(180f, 180f), 0.01f)
    }

    @Test
    fun khatmahPlannerAndHijriDateAreBoundsSafe() {
        val plan = SakinahKhatmahAndSolarEngine.computeKhatmahProgress(currentPage = 1, targetDays = 30)
        assertEquals(21, plan.dailyPagesGoal)
        assertEquals(1, plan.currentJuz)
        assertEquals(603, plan.remainingPages)

        val extreme = SakinahKhatmahAndSolarEngine.computeKhatmahProgress(currentPage = 999, targetDays = 0)
        assertEquals(604, extreme.currentPage)
        assertEquals(7, extreme.targetDays)
        assertEquals(0, extreme.remainingPages)
        assertEquals(30, extreme.currentJuz)

        val hijri = SakinahKhatmahAndSolarEngine.approximateHijriDateAr(2026, 12, 8)
        assertTrue("Expected Arabic Hijri suffix هـ, got: $hijri", hijri.endsWith("هـ"))
    }

    @Test
    fun shamelaEntityDecoderHandlesSupplementaryUnicodeAndTrustedHttpDisablesSslDowngrade() {
        assertEquals("📖", ShamelaHtmlParser.decodeHtmlEntities("&#128214;"))
        assertEquals("📖", ShamelaHtmlParser.decodeHtmlEntities("&#x1F4D6;"))
        assertEquals("&#99999999;", ShamelaHtmlParser.decodeHtmlEntities("&#99999999;"))

        val client = SakinahTrustedHttp.newClient()
        assertTrue(!client.followSslRedirects)
        assertTrue(client.networkInterceptors.isNotEmpty())
    }
}
