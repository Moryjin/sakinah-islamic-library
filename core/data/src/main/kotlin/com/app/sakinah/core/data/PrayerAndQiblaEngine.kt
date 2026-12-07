package com.app.sakinah.core.data

import com.app.sakinah.core.model.PrayerCalculationMethod
import com.app.sakinah.core.model.PrayerTimesDay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure offline astronomical Prayer Times & Qibla Direction calculator.
 * Uses Jean Meeus / NOAA solar position equations and spherical great-circle geometry to the Holy Kaaba.
 * Zero network calls, zero tracking, works completely offline anywhere on Earth.
 */
object PrayerAndQiblaEngine {
    const val KAABA_LAT = 21.422487
    const val KAABA_LON = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0088

    private fun degToRad(d: Double): Double = d * PI / 180.0
    private fun radToDeg(r: Double): Double = r * 180.0 / PI
    private fun fixAngle(a: Double): Double = ((a % 360.0) + 360.0) % 360.0
    private fun fixHour(h: Double): Double = ((h % 24.0) + 24.0) % 24.0

    /**
     * Great-circle initial bearing from (latDeg, lonDeg) to the Holy Kaaba in degrees [0, 360),
     * measured clockwise from True North.
     */
    fun computeQiblaBearing(latDeg: Double, lonDeg: Double): Double {
        val phi1 = degToRad(latDeg)
        val phi2 = degToRad(KAABA_LAT)
        val dLambda = degToRad(KAABA_LON - lonDeg)
        val y = sin(dLambda)
        val x = cos(phi1) * tan(phi2) - sin(phi1) * cos(dLambda)
        return fixAngle(radToDeg(atan2(y, x)))
    }

    /**
     * Haversine great-circle distance from (latDeg, lonDeg) to the Holy Kaaba in kilometers.
     */
    fun computeDistanceToKaabaKm(latDeg: Double, lonDeg: Double): Double {
        val dLat = degToRad(KAABA_LAT - latDeg)
        val dLon = degToRad(KAABA_LON - lonDeg)
        val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
            cos(degToRad(latDeg)) * cos(degToRad(KAABA_LAT)) *
            sin(dLon / 2.0) * sin(dLon / 2.0)
        val c = 2.0 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        return EARTH_RADIUS_KM * c
    }

    fun cardinalDirectionAr(bearingDeg: Double): String {
        val b = fixAngle(bearingDeg)
        return when {
            b < 22.5 || b >= 337.5 -> "الشمال"
            b < 67.5 -> "الشمال الشرقي"
            b < 112.5 -> "الشرق"
            b < 157.5 -> "الجنوب الشرقي"
            b < 202.5 -> "الجنوب"
            b < 247.5 -> "الجنوب الغربي"
            b < 292.5 -> "الغرب"
            else -> "الشمال الغربي"
        }
    }

    /**
     * Computes the 6 daily Islamic prayer/sun times in minutes from local midnight [0..1439].
     */
    fun computePrayerTimes(
        year: Int,
        month: Int,
        day: Int,
        latDeg: Double,
        lonDeg: Double,
        tzOffsetHours: Double,
        method: PrayerCalculationMethod = PrayerCalculationMethod.UMM_AL_QURA,
        asrHanafi: Boolean = false,
    ): PrayerTimesDay {
        val jd = julianDate(year, month, day) - lonDeg / (15.0 * 24.0)

        fun sunPosition(julianDay: Double): Pair<Double, Double> {
            val d = julianDay - 2451545.0
            val g = fixAngle(357.529 + 0.98560028 * d)
            val q = fixAngle(280.459 + 0.98564736 * d)
            val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2.0 * g)))
            val e = 23.439 - 0.00000036 * d
            val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
            val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
            val eqT = q / 15.0 - fixHour(ra)
            return decl to eqT
        }

        fun midDay(dayFraction: Double): Double {
            val (_, eqT) = sunPosition(jd + dayFraction)
            return fixHour(12.0 - eqT)
        }

        fun sunAngleTime(angleDeg: Double, dayFraction: Double, ccw: Boolean): Double {
            val (decl, _) = sunPosition(jd + dayFraction)
            val noon = midDay(dayFraction)
            val num = -sin(degToRad(angleDeg)) - sin(degToRad(decl)) * sin(degToRad(latDeg))
            val den = cos(degToRad(decl)) * cos(degToRad(latDeg))
            val ratio = (num / den).coerceIn(-0.9999, 0.9999)
            val t = radToDeg(acos(ratio)) / 15.0
            return noon + if (ccw) -t else t
        }

        fun asrTime(factor: Double, dayFraction: Double): Double {
            val (decl, _) = sunPosition(jd + dayFraction)
            val angle = -radToDeg(atan(1.0 / (factor + tan(degToRad(abs(latDeg - decl))))))
            return sunAngleTime(angle, dayFraction, ccw = false)
        }

        var fajr = 5.0 / 24.0
        var sunrise = 6.0 / 24.0
        var dhuhr = 12.0 / 24.0
        var asr = 15.0 / 24.0
        var maghrib = 18.0 / 24.0
        var isha = 19.5 / 24.0

        val asrFactor = if (asrHanafi) 2.0 else 1.0
        // 2 refinement iterations for sub-minute astronomical accuracy
        repeat(2) {
            fajr = sunAngleTime(method.fajrAngle, fajr, ccw = true) / 24.0
            sunrise = sunAngleTime(0.833, sunrise, ccw = true) / 24.0
            dhuhr = midDay(dhuhr) / 24.0
            asr = asrTime(asrFactor, asr) / 24.0
            maghrib = sunAngleTime(0.833, maghrib, ccw = false) / 24.0
            val ishaAngle = method.ishaAngle
            isha = if (ishaAngle != null) {
                sunAngleTime(ishaAngle, isha, ccw = false) / 24.0
            } else {
                maghrib + (method.ishaMinutesAfterMaghrib ?: 90) / (24.0 * 60.0)
            }
        }

        val tzShift = tzOffsetHours - lonDeg / 15.0
        fun toMinutes(dayFrac: Double, extraMin: Double = 0.0): Int {
            val hrs = fixHour(dayFrac * 24.0 + tzShift + extraMin / 60.0)
            return (hrs * 60.0).roundToInt().coerceIn(0, 1439)
        }

        return PrayerTimesDay(
            fajrMinutes = toMinutes(fajr),
            sunriseMinutes = toMinutes(sunrise),
            dhuhrMinutes = toMinutes(dhuhr, extraMin = 1.0),
            asrMinutes = toMinutes(asr),
            maghribMinutes = toMinutes(maghrib, extraMin = 1.0),
            ishaMinutes = toMinutes(isha),
        )
    }

    /**
     * Returns (Next Prayer Arabic Name, Minutes Remaining) from current minute of day [0..1439].
     */
    fun findNextPrayer(day: PrayerTimesDay, nowMinutesOfDay: Int): Pair<String, Int> {
        val obligatory = listOf(
            "الفجر" to day.fajrMinutes,
            "الظهر" to day.dhuhrMinutes,
            "العصر" to day.asrMinutes,
            "المغرب" to day.maghribMinutes,
            "العشاء" to day.ishaMinutes,
        )
        for ((name, min) in obligatory) {
            if (min > nowMinutesOfDay) {
                return name to (min - nowMinutesOfDay)
            }
        }
        return "الفجر" to ((1440 - nowMinutesOfDay) + day.fajrMinutes)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }
}
