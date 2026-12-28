package com.app.sakinah

import com.app.sakinah.core.model.LibraryItem
import com.app.sakinah.core.model.ReadingSettings
import com.app.sakinah.core.model.SourceMeta
import com.app.sakinah.core.model.formatDurationMs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SakinahAppUnitTest {
    private val sampleItems = listOf(
        LibraryItem(
            id = "hadith-niyyah",
            kind = "hadith",
            title = "إنما الأعمال بالنيات",
            subtitle = "أصل النية في صحيح البخاري",
            excerpt = "إنما الأعمال بالنيات وإنما لكل امرئ ما نوى",
            body = "عن عمر بن الخطاب رضي الله عنه قال سمعت رسول الله صلى الله عليه وسلم يقول...",
            source = SourceMeta(
                label = "صحيح البخاري",
                reference = "كتاب بدء الوحي — حديث ١",
                url = "https://sunnah.com/bukhari:1",
                site = "Sunnah.com",
            ),
            tags = listOf("النية", "البخاري", "إخلاص"),
        ),
        LibraryItem(
            id = "adhkar-morning",
            kind = "adhkar",
            title = "أذكار الصباح الموثّقة",
            subtitle = "حصن المسلم",
            excerpt = "أصبحنا وأصبح الملك لله",
            body = "أصبحنا وأصبح الملك لله والحمد لله...",
            source = SourceMeta(
                label = "حصن المسلم",
                reference = "أذكار الصباح والمساء",
                url = "https://www.hisnmuslim.com/api/ar/27.json",
                site = "Hisn Al-Muslim",
            ),
            tags = listOf("الصباح", "ذكر"),
        ),
    )

    @Test
    fun `search filters across title tags and source label`() {
        assertEquals(2, SakinahDomainLogic.filterLibraryItems(sampleItems, "").size)
        assertEquals(1, SakinahDomainLogic.filterLibraryItems(sampleItems, "البخاري").size)
        assertEquals(1, SakinahDomainLogic.filterLibraryItems(sampleItems, "إخلاص").size)
        assertEquals(1, SakinahDomainLogic.filterLibraryItems(sampleItems, "حصن المسلم").size)
        assertEquals(0, SakinahDomainLogic.filterLibraryItems(sampleItems, "كلمة غير موجودة").size)
    }

    @Test
    fun `daily ward toggle increments and reverts streak cleanly`() {
        val initial = ReadingSettings(dailyWardCompletedToday = false, dailyWardDateKey = "2026-12-06", dailyWardStreak = 4)
        val completed = SakinahDomainLogic.toggleDailyWard(initial, "2026-12-07")
        assertTrue(completed.dailyWardCompletedToday)
        assertEquals("2026-12-07", completed.dailyWardDateKey)
        assertEquals(5, completed.dailyWardStreak)

        val reverted = SakinahDomainLogic.toggleDailyWard(completed, "2026-12-07")
        assertFalse(reverted.dailyWardCompletedToday)
        assertEquals(4, reverted.dailyWardStreak)

        // Re-toggling ON the same day restores the streak cleanly instead of losing a day
        val retoggled = SakinahDomainLogic.toggleDailyWard(reverted, "2026-12-07")
        assertTrue(retoggled.dailyWardCompletedToday)
        assertEquals(5, retoggled.dailyWardStreak)

        // Multi-day gap resets streak cleanly to 1
        val afterGap = SakinahDomainLogic.toggleDailyWard(retoggled, "2026-12-15")
        assertTrue(afterGap.dailyWardCompletedToday)
        assertEquals(1, afterGap.dailyWardStreak)

        // Year boundary consecutive day increments cleanly
        val dec31 = ReadingSettings(dailyWardCompletedToday = true, dailyWardDateKey = "2026-12-31", dailyWardStreak = 9)
        val jan1 = SakinahDomainLogic.toggleDailyWard(dec31, "2027-01-01")
        assertEquals(10, jan1.dailyWardStreak)
    }

    @Test
    fun `internal route validator and deep link parser accept only valid sakinah routes`() {
        assertTrue(SakinahDomainLogic.isSafeInternalRoute("home"))
        assertTrue(SakinahDomainLogic.isSafeInternalRoute("quran/18"))
        assertTrue(SakinahDomainLogic.isSafeInternalRoute("hadith/bukhari/1"))
        assertTrue(SakinahDomainLogic.isSafeInternalRoute("shamela/6910/12"))
        assertTrue(SakinahDomainLogic.isSafeInternalRoute("reader/hadith-niyyah"))

        assertFalse(SakinahDomainLogic.isSafeInternalRoute(""))
        assertFalse(SakinahDomainLogic.isSafeInternalRoute("quran/115"))
        assertFalse(SakinahDomainLogic.isSafeInternalRoute("quran/0"))
        assertFalse(SakinahDomainLogic.isSafeInternalRoute("hadith/unknown/1"))
        assertFalse(SakinahDomainLogic.isSafeInternalRoute("https://evil.example/x"))
        assertFalse(SakinahDomainLogic.isSafeInternalRoute("../settings"))

        assertEquals("quran/18", SakinahDomainLogic.parseDeepLinkRoute("sakinah://quran/18"))
        assertEquals("shamela/6910/1", SakinahDomainLogic.parseDeepLinkRoute("sakinah://shamela/6910"))
        assertEquals("shamela/6910/42", SakinahDomainLogic.parseDeepLinkRoute("sakinah://shamela/6910/42?ref=share"))
        assertEquals("prayer", SakinahDomainLogic.parseDeepLinkRoute("sakinah://prayer"))
        assertEquals(null, SakinahDomainLogic.parseDeepLinkRoute("https://sakinah.app/quran/18"))
        assertEquals(null, SakinahDomainLogic.parseDeepLinkRoute("sakinah://quran/999"))
    }

    @Test
    fun `tasbih counter increments same day and resets on new day`() {
        val start = ReadingSettings(tasbihTotalToday = 33, tasbihDateKey = "2026-12-06")
        val sameDay = SakinahDomainLogic.incrementTasbih(start, "2026-12-06", 1)
        assertEquals(34, sameDay.tasbihTotalToday)
        assertEquals(1, SakinahDomainLogic.incrementTasbih(sameDay, "2026-12-07", 1).tasbihTotalToday)
    }

    @Test
    fun `backup snapshot roundtrip and prayer widget formatters work cleanly`() {
        val settings = ReadingSettings(selectedCityId = "tripoli", dailyWardStreak = 7, tasbihTotalToday = 100)
        val bm = com.app.sakinah.core.model.BookmarkItem(
            id = "shamela-6910-12",
            title = "المغني — صفحة 12",
            subtitle = "المكتبة الشاملة",
            kind = "shamela",
            route = "shamela/6910/12",
            sourceLabel = "المكتبة الشاملة",
            sourceUrl = "https://shamela.ws/book/6910/12",
        )
        val encoded = SakinahBackupEngine.encode(settings, listOf(bm))
        val decoded = SakinahBackupEngine.decode(encoded).getOrThrow()
        assertEquals("tripoli", decoded.settings.selectedCityId)
        assertEquals(7, decoded.settings.dailyWardStreak)
        assertEquals(1, decoded.bookmarks.size)
        assertEquals("shamela-6910-12", decoded.bookmarks.first().id)

        assertEquals("05:15", SakinahPrayerWidget.formatMinutesClock(315))
        assertEquals("1 س و 20 د", SakinahPrayerWidget.formatRemainingAr(80))
    }

    @Test
    fun `greeting and daily item helpers cover all hours and rotate cleanly`() {
        assertTrue(SakinahDomainLogic.timeOfDayGreeting(7).first.contains("صباح"))
        assertTrue(SakinahDomainLogic.timeOfDayGreeting(14).first.contains("يومك"))
        assertTrue(SakinahDomainLogic.timeOfDayGreeting(19).first.contains("مساء"))
        assertTrue(SakinahDomainLogic.timeOfDayGreeting(23).first.contains("الليل"))

        val day0 = SakinahDomainLogic.pickDailyVerifiedItem(sampleItems, 0)
        val day1 = SakinahDomainLogic.pickDailyVerifiedItem(sampleItems, 1)
        assertNotNull(day0)
        assertNotNull(day1)
        assertEquals("hadith-niyyah", day0?.id)
        assertEquals("adhkar-morning", day1?.id)
    }

    @Test
    fun `share citations and audio duration formatting are accurate`() {
        val text = SakinahDomainLogic.formatShareCitation(sampleItems.first())
        assertTrue(text.contains("إنما الأعمال بالنيات"))
        assertTrue(text.contains("لا سند، لا نص"))
        assertTrue(text.contains("https://sunnah.com/bukhari:1"))

        val ayah = SakinahDomainLogic.formatAyahShare("سورة الفاتحة", 1, 1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ")
        assertTrue(ayah.contains("https://quran.ksu.edu.sa/index.php?l=ar#aya=1_1"))

        assertEquals("00:00", formatDurationMs(0L))
        assertEquals("05:10", formatDurationMs(310_000L))
        assertEquals("1:02:03", formatDurationMs(3_723_000L))
    }

    @Test
    fun `launch theme cache maps every theme mode to exact dark polarity and background color`() {
        assertTrue(SakinahLaunchThemeCache.isDarkTheme(com.app.sakinah.core.model.SakinahThemeMode.LIQUID_GLASS_DARK))
        assertTrue(SakinahLaunchThemeCache.isDarkTheme(com.app.sakinah.core.model.SakinahThemeMode.DARK))
        assertTrue(SakinahLaunchThemeCache.isDarkTheme(com.app.sakinah.core.model.SakinahThemeMode.AMOLED))
        assertFalse(SakinahLaunchThemeCache.isDarkTheme(com.app.sakinah.core.model.SakinahThemeMode.LIGHT))
        assertFalse(SakinahLaunchThemeCache.isDarkTheme(com.app.sakinah.core.model.SakinahThemeMode.LIQUID_GLASS_LIGHT))

        assertEquals(0xFF0B1114.toInt(), SakinahLaunchThemeCache.windowBackgroundArgb(com.app.sakinah.core.model.SakinahThemeMode.LIQUID_GLASS_DARK))
        assertEquals(0xFFF5EFE4.toInt(), SakinahLaunchThemeCache.windowBackgroundArgb(com.app.sakinah.core.model.SakinahThemeMode.LIGHT))
        assertEquals(0xFF0B1114.toInt(), SakinahLaunchThemeCache.windowBackgroundArgb(com.app.sakinah.core.model.SakinahThemeMode.DARK))
        assertEquals(0xFF050708.toInt(), SakinahLaunchThemeCache.windowBackgroundArgb(com.app.sakinah.core.model.SakinahThemeMode.AMOLED))
        assertEquals(0xFFF5EFE4.toInt(), SakinahLaunchThemeCache.windowBackgroundArgb(com.app.sakinah.core.model.SakinahThemeMode.LIQUID_GLASS_LIGHT))
    }
}
