package com.app.sakinah.core.data

import kotlin.math.ceil
import kotlin.math.floor

enum class SkyPhase(val labelAr: String) {
    FAJR_DAWN("سكون الفجر"),
    MORNING("إشراق الضحى"),
    NOON("ذروة الظهر"),
    ASR_GOLDEN("أصيل العصر"),
    MAGHRIB_DUSK("شفق المغرب"),
    NIGHT_STARS("سكينة الليل"),
}

data class SolarSkyState(
    val progress: Float,
    val isDaytime: Boolean,
    val phase: SkyPhase,
)

data class KhatmahProgress(
    val currentPage: Int,
    val totalPages: Int,
    val targetDays: Int,
    val dailyPagesGoal: Int,
    val currentJuz: Int,
    val remainingPages: Int,
    val estimatedDaysLeft: Int,
    val percent: Float,
)

/**
 * Pure-Kotlin Astronomical Solar Sky Dome, Magnetic Compass Math, Hijri Calendar
 * & Quran Khatmah Planner for Sakinah v3.0.
 */
object SakinahKhatmahAndSolarEngine {
    const val TOTAL_MUSHAF_PAGES = 604

    fun computeSolarSkyState(
        nowMinutes: Int,
        fajrMin: Int,
        sunriseMin: Int,
        dhuhrMin: Int,
        asrMin: Int,
        maghribMin: Int,
        ishaMin: Int,
    ): SolarSkyState {
        val safeNow = ((nowMinutes % 1440) + 1440) % 1440
        val isDaytime = safeNow in sunriseMin..maghribMin
        val progress = if (isDaytime) {
            val span = (maghribMin - sunriseMin).coerceAtLeast(1)
            ((safeNow - sunriseMin).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        } else {
            val nightSpan = ((1440 - maghribMin) + sunriseMin).coerceAtLeast(1)
            val elapsedNight = if (safeNow > maghribMin) safeNow - maghribMin else (1440 - maghribMin) + safeNow
            (elapsedNight.toFloat() / nightSpan.toFloat()).coerceIn(0f, 1f)
        }
        val phase = when {
            safeNow in fajrMin until sunriseMin -> SkyPhase.FAJR_DAWN
            safeNow in sunriseMin until dhuhrMin -> SkyPhase.MORNING
            safeNow in dhuhrMin until asrMin -> SkyPhase.NOON
            safeNow in asrMin until maghribMin -> SkyPhase.ASR_GOLDEN
            safeNow in maghribMin until ishaMin -> SkyPhase.MAGHRIB_DUSK
            else -> SkyPhase.NIGHT_STARS
        }
        return SolarSkyState(progress = progress, isDaytime = isDaytime, phase = phase)
    }

    /**
     * Shortest signed angular delta in [-180, +180] so compass rotation never spins backwards across 359 <-> 0.
     */
    fun shortestCompassDelta(currentDeg: Float, targetDeg: Float): Float {
        var delta = (targetDeg - currentDeg) % 360f
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        return delta
    }

    fun computeKhatmahProgress(currentPage: Int, targetDays: Int): KhatmahProgress {
        val safeDays = targetDays.coerceIn(7, 365)
        val safePage = currentPage.coerceIn(1, TOTAL_MUSHAF_PAGES)
        val dailyGoal = ceil(TOTAL_MUSHAF_PAGES.toDouble() / safeDays.toDouble()).toInt().coerceAtLeast(1)
        val remaining = (TOTAL_MUSHAF_PAGES - safePage).coerceAtLeast(0)
        val daysLeft = if (remaining == 0) 0 else ceil(remaining.toDouble() / dailyGoal.toDouble()).toInt()
        val juz = (((safePage - 1) / 20) + 1).coerceIn(1, 30)
        val pct = (safePage.toFloat() / TOTAL_MUSHAF_PAGES.toFloat()).coerceIn(0f, 1f)
        return KhatmahProgress(
            currentPage = safePage,
            totalPages = TOTAL_MUSHAF_PAGES,
            targetDays = safeDays,
            dailyPagesGoal = dailyGoal,
            currentJuz = juz,
            remainingPages = remaining,
            estimatedDaysLeft = daysLeft,
            percent = pct,
        )
    }

    /**
     * Offline tabular Islamic (Kuwaiti) Hijri date formatter with Arabic month names.
     */
    fun approximateHijriDateAr(gregorianYear: Int, gregorianMonth1Based: Int, gregorianDay: Int): String {
        val months = listOf(
            "محرّم", "صفر", "ربيع الأول", "ربيع الآخر",
            "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
            "رمضان", "شوّال", "ذو القعدة", "ذو الحجة",
        )
        var y = gregorianYear
        var m = gregorianMonth1Based
        if (m < 3) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        val jd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + gregorianDay + b - 1524.5
        val z = jd + 0.5
        val iyear = 10631.0 / 30.0
        val epochAstro = 1948084.0
        val shift1 = 8.01 / 60.0
        var zRem = z - epochAstro
        val cyc = floor(zRem / 10631.0)
        zRem -= 10631.0 * cyc
        val j = floor((zRem - shift1) / iyear)
        val hijriYear = (30 * cyc + j).toInt()
        zRem -= floor(j * iyear + shift1)
        var hijriMonth = floor((zRem + 28.5001) / 29.5).toInt()
        if (hijriMonth == 13) hijriMonth = 12
        val hijriDay = (zRem - floor(29.5001 * hijriMonth - 29.0)).toInt().coerceIn(1, 30)
        val monthName = months[(hijriMonth - 1).coerceIn(0, 11)]
        return "$hijriDay $monthName $hijriYear هـ"
    }
}
