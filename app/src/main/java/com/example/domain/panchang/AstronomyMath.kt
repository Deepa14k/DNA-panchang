package com.example.domain.panchang

import com.example.domain.model.CalendarDate
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

/**
 * Pure-Kotlin astronomical ephemeris for Hindu Panchang calculations:
 * - Julian Day (UT)
 * - Solar & Lunar apparent ecliptic longitudes (Jean Meeus)
 * - Lahiri (Chitra Paksha) Ayanamsha for sidereal (Nirayana) coordinates
 * - Sunrise & Sunset with atmospheric refraction (-0.833 deg)
 * - Exact transition root-finding for Tithi, Nakshatra, Yoga, Karana
 */
object AstronomyMath {

    private const val DEG2RAD = PI / 180.0
    private const val RAD2DEG = 180.0 / PI

    fun norm360(deg: Double): Double {
        val r = deg % 360.0
        return if (r < 0.0) r + 360.0 else r
    }

    /** Julian Day at 0h UT for the given Gregorian date + fractional day offset */
    fun toJulianDay(year: Int, month: Int, day: Int, utHour: Double = 0.0): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + (a / 4)
        return floor(365.25 * (y + 4716)) +
            floor(30.6001 * (m + 1)) +
            day + (utHour / 24.0) + b - 1524.5
    }

    fun toJulianDay(date: CalendarDate, localHour: Double, timeZoneId: String): Double {
        val tzOffsetHours = getTimeZoneOffsetHours(date, timeZoneId)
        return toJulianDay(date.year, date.month, date.day, localHour - tzOffsetHours)
    }

    fun getTimeZoneOffsetHours(date: CalendarDate, timeZoneId: String): Double {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            set(date.year, date.month - 1, date.day, 12, 0, 0)
        }
        return tz.getOffset(cal.timeInMillis) / 3_600_000.0
    }

    /** Lahiri (Chitra Paksha) Ayanamsha in degrees for Julian Day */
    fun lahiriAyanamsha(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0 // Julian centuries since J2000.0
        // At J2000.0, Lahiri Ayanamsha ≈ 23.8570° + 50.29"/year precession
        return 23.8570 + 1.39697 * t + 0.000308 * t * t
    }

    /** Tropical Sun apparent ecliptic longitude in degrees [0, 360) */
    fun sunTropicalLongitude(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val l0 = norm360(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
        val m = norm360(357.52911 + 35999.05029 * t - 0.0001537 * t * t) * DEG2RAD
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(m) +
            (0.019993 - 0.000101 * t) * sin(2 * m) +
            0.000289 * sin(3 * m)
        val trueLong = l0 + c
        val omega = (125.04 - 1934.136 * t) * DEG2RAD
        return norm360(trueLong - 0.00569 - 0.00478 * sin(omega))
    }

    /** Sidereal (Nirayana) Sun longitude using Lahiri Ayanamsha */
    fun sunSiderealLongitude(jd: Double): Double =
        norm360(sunTropicalLongitude(jd) - lahiriAyanamsha(jd))

    /** Tropical Moon apparent ecliptic longitude in degrees [0, 360) */
    fun moonTropicalLongitude(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val lPrime = norm360(
            218.3164477 + 481267.88123421 * t - 0.0015786 * t * t +
                t * t * t / 538841.0 - t * t * t * t / 65194000.0
        )
        val d = norm360(
            297.8501921 + 445267.1114034 * t - 0.0018819 * t * t +
                t * t * t / 545868.0 - t * t * t * t / 113065000.0
        ) * DEG2RAD
        val m = norm360(
            357.5291092 + 35999.0502909 * t - 0.0001536 * t * t +
                t * t * t / 24490000.0
        ) * DEG2RAD
        val mPrime = norm360(
            134.9633964 + 477198.8675055 * t + 0.0087414 * t * t +
                t * t * t / 69699.0 - t * t * t * t / 14712000.0
        ) * DEG2RAD
        val f = norm360(
            93.2720950 + 483202.0175233 * t - 0.0036539 * t * t -
                t * t * t / 3526000.0 + t * t * t * t / 863310000.0
        ) * DEG2RAD

        val e = 1.0 - 0.002516 * t - 0.0000074 * t * t
        val a1 = norm360(119.75 + 131.849 * t) * DEG2RAD
        val a2 = norm360(53.09 + 479264.290 * t) * DEG2RAD

        // Sum of major periodic terms (Meeus Table 47.A) in 1e-6 degrees
        var sumL = 0.0
        sumL += 6288774.0 * sin(mPrime)
        sumL += 1274027.0 * sin(2 * d - mPrime)
        sumL += 658314.0 * sin(2 * d)
        sumL += 213618.0 * sin(2 * mPrime)
        sumL += -185116.0 * e * sin(m)
        sumL += -114332.0 * sin(2 * f)
        sumL += 58793.0 * sin(2 * d - 2 * mPrime)
        sumL += 57066.0 * e * sin(2 * d - m - mPrime)
        sumL += 53322.0 * sin(2 * d + mPrime)
        sumL += 45758.0 * e * sin(2 * d - m)
        sumL += -40923.0 * e * sin(m - mPrime)
        sumL += -34720.0 * sin(d)
        sumL += -30383.0 * e * sin(m + mPrime)
        sumL += 15327.0 * sin(2 * d - 2 * f)
        sumL += -12528.0 * sin(mPrime + 2 * f)
        sumL += 10980.0 * sin(mPrime - 2 * f)
        sumL += 10675.0 * sin(4 * d - mPrime)
        sumL += 10034.0 * sin(3 * mPrime)
        sumL += 8548.0 * sin(4 * d - 2 * mPrime)
        sumL += -7888.0 * e * sin(2 * d + m - mPrime)
        sumL += -6766.0 * e * sin(2 * d + m)
        sumL += -5163.0 * sin(d - mPrime)
        sumL += 4987.0 * e * sin(d + m)
        sumL += 4036.0 * e * sin(2 * d - m + mPrime)
        sumL += 3994.0 * sin(2 * d + 2 * mPrime)
        sumL += 3861.0 * sin(4 * d)
        sumL += 3665.0 * sin(2 * d - 3 * mPrime)
        sumL += -2689.0 * e * sin(m - 2 * mPrime)
        sumL += -2602.0 * sin(2 * d - mPrime + 2 * f)
        sumL += 2390.0 * e * sin(2 * d - m - 2 * mPrime)
        sumL += -2348.0 * sin(d + mPrime)
        sumL += 2236.0 * e * e * sin(2 * d - 2 * m)
        sumL += -2120.0 * e * sin(m + 2 * mPrime)
        sumL += -2069.0 * e * e * sin(2 * m)
        sumL += 2048.0 * e * e * sin(2 * d - 2 * m - mPrime)
        sumL += -1773.0 * sin(2 * d + mPrime - 2 * f)
        sumL += -1595.0 * sin(2 * d + 2 * f)
        sumL += 1215.0 * e * sin(4 * d - m - mPrime)
        sumL += -1110.0 * sin(2 * mPrime + 2 * f)
        sumL += 3958.0 * sin(a1)
        sumL += 1962.0 * sin((lPrime * DEG2RAD) - f)
        sumL += 318.0 * sin(a2)

        val omega = (125.04 - 1934.136 * t) * DEG2RAD
        val nutation = -0.00478 * sin(omega)
        return norm360(lPrime + sumL / 1_000_000.0 + nutation)
    }

    /** Sidereal (Nirayana) Moon longitude using Lahiri Ayanamsha */
    fun moonSiderealLongitude(jd: Double): Double =
        norm360(moonTropicalLongitude(jd) - lahiriAyanamsha(jd))

    /** Moon-Sun elongation [0, 360) */
    fun moonSunElongation(jd: Double): Double =
        norm360(moonTropicalLongitude(jd) - sunTropicalLongitude(jd))

    /** Moon illumination percentage [0..100] */
    fun moonIlluminationPercent(jd: Double): Int {
        val elongRad = moonSunElongation(jd) * DEG2RAD
        val illum = (1.0 - cos(elongRad)) / 2.0 * 100.0
        return illum.roundToInt().coerceIn(0, 100)
    }

    /**
     * Sunrise & Sunset in local minutes from midnight (0..1439) for the given date & location.
     * Uses NOAA / Meeus solar position equations.
     */
    fun calculateSunriseSunsetMinutes(
        date: CalendarDate,
        latitude: Double,
        longitude: Double,
        timeZoneId: String
    ): Pair<Int, Int> {
        val tzOffset = getTimeZoneOffsetHours(date, timeZoneId)
        val jdNoon = toJulianDay(date.year, date.month, date.day, 12.0 - tzOffset)
        val n = jdNoon - 2451545.0
        val t = n / 36525.0

        val l0 = norm360(280.46646 + 36000.76983 * t)
        val m = norm360(357.52911 + 35999.05029 * t) * DEG2RAD
        val e = 0.016708634 - 0.000042037 * t
        val c = (1.914602 - 0.004817 * t) * sin(m) + 0.019993 * sin(2 * m)
        val lambda = (l0 + c) * DEG2RAD
        val obliquity = (23.439291 - 0.0130042 * t) * DEG2RAD

        val decl = asin(sin(obliquity) * sin(lambda))
        val y = tan(obliquity / 2.0).pow(2)
        val l0Rad = l0 * DEG2RAD
        val eqTime = 4.0 * RAD2DEG * (
            y * sin(2 * l0Rad) -
                2.0 * e * sin(m) +
                4.0 * e * y * sin(m) * cos(2 * l0Rad) -
                0.5 * y * y * sin(4 * l0Rad) -
                1.25 * e * e * sin(2 * m)
            )

        val zenith = 90.833 * DEG2RAD
        val latRad = latitude * DEG2RAD
        val cosH = (cos(zenith) / (cos(latRad) * cos(decl))) - tan(latRad) * tan(decl)
        val clampedCosH = cosH.coerceIn(-0.999, 0.999)
        val hourAngleDeg = acos(clampedCosH) * RAD2DEG

        val solarNoonMin = 720.0 - 4.0 * longitude - eqTime + tzOffset * 60.0
        val sunriseMin = (solarNoonMin - hourAngleDeg * 4.0).roundToInt().coerceIn(60, 720)
        val sunsetMin = (solarNoonMin + hourAngleDeg * 4.0).roundToInt().coerceIn(721, 1380)
        return sunriseMin to sunsetMin
    }

    /**
     * Find exact Julian Day after `startJd` when `valueFn(jd)` crosses `targetIndex * stepDeg`.
     * Uses linear scanning + 18-iteration binary search (accurate to < 5 seconds).
     */
    fun findCrossingJd(
        startJd: Double,
        targetValueDeg: Double,
        valueFn: (Double) -> Double,
        maxHours: Double = 40.0
    ): Double? {
        val stepHours = 1.0
        var prevJd = startJd
        var prevDiff = signedAngularDiff(valueFn(prevJd), targetValueDeg)
        var h = stepHours
        while (h <= maxHours) {
            val curJd = startJd + h / 24.0
            val curDiff = signedAngularDiff(valueFn(curJd), targetValueDeg)
            if (prevDiff < 0.0 && curDiff >= 0.0) {
                var lo = prevJd
                var hi = curJd
                repeat(18) {
                    val mid = (lo + hi) * 0.5
                    if (signedAngularDiff(valueFn(mid), targetValueDeg) < 0.0) {
                        lo = mid
                    } else {
                        hi = mid
                    }
                }
                return (lo + hi) * 0.5
            }
            prevJd = curJd
            prevDiff = curDiff
            h += stepHours
        }
        return null
    }

    private fun signedAngularDiff(angle: Double, target: Double): Double {
        var diff = norm360(angle - target)
        if (diff > 180.0) diff -= 360.0
        return diff
    }

    /**
     * Find the nearest New Moon (elongation = 0) before or after `aroundJd`.
     */
    fun findNewMoonNear(aroundJd: Double, searchBackward: Boolean): Double {
        var jd = aroundJd
        val dir = if (searchBackward) -1.0 else 1.0
        // Coarse step: 0.5 day
        for (i in 0 until 70) {
            val nextJd = jd + dir * 0.5
            val e1 = moonSunElongation(jd)
            val e2 = moonSunElongation(nextJd)
            val crossed = if (searchBackward) (e1 < 30.0 && e2 > 330.0) else (e1 > 330.0 && e2 < 30.0)
            if (crossed) {
                var lo = min(jd, nextJd)
                var hi = max(jd, nextJd)
                repeat(20) {
                    val mid = (lo + hi) * 0.5
                    val em = signedAngularDiff(moonSunElongation(mid), 0.0)
                    if (em < 0.0) lo = mid else hi = mid
                }
                return (lo + hi) * 0.5
            }
            jd = nextJd
        }
        return aroundJd
    }

    fun formatMinutesAsTime(totalMinutes: Int): String {
        val wrapped = ((totalMinutes % 1440) + 1440) % 1440
        val h24 = wrapped / 60
        val m = wrapped % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format("%d:%02d %s", h12, m, amPm)
    }

    fun formatJdToLocalTime(jd: Double, baseDate: CalendarDate, timeZoneId: String): String {
        val tzOffsetHours = getTimeZoneOffsetHours(baseDate, timeZoneId)
        val jdMidnight = toJulianDay(baseDate.year, baseDate.month, baseDate.day, -tzOffsetHours)
        val hoursFromMidnight = (jd - jdMidnight) * 24.0
        val totalMinutes = (hoursFromMidnight * 60.0).roundToInt()
        val timeStr = formatMinutesAsTime(totalMinutes)
        return when {
            totalMinutes >= 1440 -> "$timeStr (+1)"
            totalMinutes < 0 -> "$timeStr (-1)"
            else -> timeStr
        }
    }
}
