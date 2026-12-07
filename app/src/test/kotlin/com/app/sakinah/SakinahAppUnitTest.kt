package com.app.sakinah

import com.app.sakinah.core.model.LibraryItem
import com.app.sakinah.core.model.ReadingSettings
import com.app.sakinah.core.model.SourceMeta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    }

    @Test
    fun `share citation always appends verified source URL`() {
        val text = SakinahDomainLogic.formatShareCitation(sampleItems.first())
        assertTrue(text.contains("إنما الأعمال بالنيات"))
        assertTrue(text.contains("لا سند، لا نص"))
        assertTrue(text.contains("https://sunnah.com/bukhari:1"))
    }
}
