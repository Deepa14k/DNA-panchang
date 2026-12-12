package com.example.domain.panchang

import com.example.domain.model.*
import kotlin.math.floor
import kotlin.math.roundToInt

object PanchangCalculator {

    data class DayLunarSnapshot(
        val date: CalendarDate,
        val sunriseJd: Double,
        val sunsetJd: Double,
        val sunriseMinutes: Int,
        val sunsetMinutes: Int,
        val tithiAtSunrise: Int, // 1..30
        val tithiAtSunset: Int,  // 1..30
        val tithiAtMidnight: Int, // 1..30
        val amantaMaasIndex: Int, // 0..11
        val isAdhikaMaas: Boolean,
        val sunRashiAtSunrise: Int,
        val sunRashiAtSunset: Int
    )

    data class MaasWindow(
        val nextNewMoonJd: Double,
        val amantaMaasIndex: Int,
        val isAdhikaMaas: Boolean
    )

    private data class DayCacheKey(
        val date: CalendarDate,
        val cityId: String,
        val tradition: CalendarTradition
    )

    private val dayCache = java.util.concurrent.ConcurrentHashMap<DayCacheKey, PanchangDay>()

    fun computeSnapshot(
        date: CalendarDate,
        city: CityLocation,
        cachedMaasWindow: MaasWindow? = null
    ): Pair<DayLunarSnapshot, MaasWindow> {
        val (sunriseMin, sunsetMin) = AstronomyMath.calculateSunriseSunsetMinutes(
            date, city.latitude, city.longitude, city.timeZoneId
        )
        val sunriseJd = AstronomyMath.toJulianDay(date, sunriseMin / 60.0, city.timeZoneId)
        val sunsetJd = AstronomyMath.toJulianDay(date, sunsetMin / 60.0, city.timeZoneId)
        val midnightJd = AstronomyMath.toJulianDay(date, 23.75, city.timeZoneId)

        val tithiSunrise = tithiNumberAt(sunriseJd)
        val tithiSunset = tithiNumberAt(sunsetJd)
        val tithiMidnight = tithiNumberAt(midnightJd)

        val maasWindow = if (cachedMaasWindow != null && sunriseJd < cachedMaasWindow.nextNewMoonJd - 0.02) {
            cachedMaasWindow
        } else {
            computeAmantaMaasWindow(sunriseJd)
        }
        val sunRashiSunrise = (floor(AstronomyMath.sunSiderealLongitude(sunriseJd) / 30.0).toInt()) % 12
        val sunRashiSunset = (floor(AstronomyMath.sunSiderealLongitude(sunsetJd) / 30.0).toInt()) % 12

        val snap = DayLunarSnapshot(
            date = date,
            sunriseJd = sunriseJd,
            sunsetJd = sunsetJd,
            sunriseMinutes = sunriseMin,
            sunsetMinutes = sunsetMin,
            tithiAtSunrise = tithiSunrise,
            tithiAtSunset = tithiSunset,
            tithiAtMidnight = tithiMidnight,
            amantaMaasIndex = maasWindow.amantaMaasIndex,
            isAdhikaMaas = maasWindow.isAdhikaMaas,
            sunRashiAtSunrise = sunRashiSunrise,
            sunRashiAtSunset = sunRashiSunset
        )
        return snap to maasWindow
    }

    fun calculateDay(
        date: CalendarDate,
        city: CityLocation,
        tradition: CalendarTradition,
        festivalsForDate: List<FestivalEvent> = emptyList()
    ): PanchangDay {
        val cacheKey = DayCacheKey(date, city.id, tradition)
        val cached = dayCache[cacheKey]
        if (cached != null) {
            return if (cached.festivals == festivalsForDate) cached else cached.copy(festivals = festivalsForDate)
        }

        val (snap, _) = computeSnapshot(date, city)
        val jd = snap.sunriseJd

        // 1. Tithi & end time
        val elong = AstronomyMath.moonSunElongation(jd)
        val tithiIdx0 = (floor(elong / 12.0).toInt()).coerceIn(0, 29)
        val tithiNumber = tithiIdx0 + 1
        val paksha = if (tithiNumber <= 15) Paksha.SHUKLA else Paksha.KRISHNA
        val pakshaTithi = if (tithiNumber <= 15) tithiNumber else tithiNumber - 15
        val tithiName = if (paksha == Paksha.SHUKLA) {
            HinduNames.tithiNamesShukla[pakshaTithi - 1]
        } else {
            HinduNames.tithiNamesKrishna[pakshaTithi - 1]
        }
        val tithiEndTarget = ((tithiIdx0 + 1) * 12.0) % 360.0
        val tithiEndJd = AstronomyMath.findCrossingJd(jd, tithiEndTarget, AstronomyMath::moonSunElongation)
        val tithiEndStr = tithiEndJd?.let { AstronomyMath.formatJdToLocalTime(it, date, city.timeZoneId) } ?: "Full Day"

        // 2. Nakshatra & end time
        val moonSid = AstronomyMath.moonSiderealLongitude(jd)
        val nakStep = 360.0 / 27.0
        val nakIndex = (floor(moonSid / nakStep).toInt()).coerceIn(0, 26)
        val nakEndTarget = ((nakIndex + 1) * nakStep) % 360.0
        val nakEndJd = AstronomyMath.findCrossingJd(jd, nakEndTarget, AstronomyMath::moonSiderealLongitude)
        val nakEndStr = nakEndJd?.let { AstronomyMath.formatJdToLocalTime(it, date, city.timeZoneId) } ?: "Full Day"

        // 3. Yoga & end time
        val sunSid = AstronomyMath.sunSiderealLongitude(jd)
        val yogaFn: (Double) -> Double = { j ->
            AstronomyMath.norm360(AstronomyMath.sunSiderealLongitude(j) + AstronomyMath.moonSiderealLongitude(j))
        }
        val yogaSum = AstronomyMath.norm360(sunSid + moonSid)
        val yogaIndex = (floor(yogaSum / nakStep).toInt()).coerceIn(0, 26)
        val yogaEndTarget = ((yogaIndex + 1) * nakStep) % 360.0
        val yogaEndJd = AstronomyMath.findCrossingJd(jd, yogaEndTarget, yogaFn)
        val yogaEndStr = yogaEndJd?.let { AstronomyMath.formatJdToLocalTime(it, date, city.timeZoneId) } ?: "Full Day"

        // 4. Karana & end time
        val karanaIdx = (floor(elong / 6.0).toInt()).coerceIn(0, 59)
        val karanaName = when (karanaIdx) {
            0, 57, 58, 59 -> HinduNames.fixedKaranas.getValue(karanaIdx)
            else -> HinduNames.movableKaranas[(karanaIdx - 1) % 7]
        }
        val karanaEndTarget = ((karanaIdx + 1) * 6.0) % 360.0
        val karanaEndJd = AstronomyMath.findCrossingJd(jd, karanaEndTarget, AstronomyMath::moonSunElongation, maxHours = 24.0)
        val karanaEndStr = karanaEndJd?.let { AstronomyMath.formatJdToLocalTime(it, date, city.timeZoneId) } ?: "Full Day"

        // 5. Maas (Amanta vs Purnimanta), Samvat, Ritu, Ayana
        val maasIndex = if (tradition == CalendarTradition.PURNIMANTA && paksha == Paksha.KRISHNA && !snap.isAdhikaMaas) {
            (snap.amantaMaasIndex + 1) % 12
        } else {
            snap.amantaMaasIndex
        }
        val baseMaas = HinduNames.maasNames[maasIndex]
        val maasDisplay = if (snap.isAdhikaMaas) {
            BilingualText("Adhika ${baseMaas.en}", "अधिक ${baseMaas.hi}")
        } else {
            baseMaas
        }

        // Vikram Samvat starts on Chaitra Shukla Pratipada (amantaMaasIndex == 0)
        // Jan-Mar before Chaitra Shukla is gregorianYear + 56; from Chaitra onwards is gregorianYear + 57
        val isBeforeChaitraInCalendarYear = date.month <= 4 && snap.amantaMaasIndex >= 9
        val vikramSamvat = if (isBeforeChaitraInCalendarYear) date.year + 56 else date.year + 57
        val shakaSamvat = vikramSamvat - 135

        // Ritu (based on Amanta Maas index: Chaitra-Vaishakha = Vasant, etc.)
        val ritu = HinduNames.ritus[(snap.amantaMaasIndex / 2).coerceIn(0, 5)]

        // Ayana (Tropical Sun between 270..360 or 0..90 -> Uttarayana; 90..270 -> Dakshinayana)
        val sunTrop = AstronomyMath.sunTropicalLongitude(jd)
        val ayana = if (sunTrop >= 270.0 || sunTrop < 90.0) {
            BilingualText("Uttarayana", "उत्तरायण")
        } else {
            BilingualText("Dakshinayana", "दक्षिणायन")
        }

        val suryaRashi = HinduNames.rashis[snap.sunRashiAtSunrise]
        val chandraRashi = HinduNames.rashis[(floor(moonSid / 30.0).toInt()) % 12]

        val dow = date.dayOfWeekSundayZero()
        val vara = HinduNames.varas[dow]

        // 6. Muhurat & Kaal windows from actual Sunrise/Sunset
        val dayLen = (snap.sunsetMinutes - snap.sunriseMinutes).coerceAtLeast(360)
        val eighth = dayLen / 8.0
        val fifteenth = dayLen / 15.0

        val midday = snap.sunriseMinutes + dayLen / 2
        val abhijitHalf = (fifteenth / 2.0).roundToInt().coerceAtLeast(18)
        val abhijit = TimeWindow(
            label = BilingualText("Abhijit Muhurat", "अभिजित मुहूर्त"),
            startTime = AstronomyMath.formatMinutesAsTime(midday - abhijitHalf),
            endTime = AstronomyMath.formatMinutesAsTime(midday + abhijitHalf),
            isAuspicious = true
        )
        val brahma = TimeWindow(
            label = BilingualText("Brahma Muhurat", "ब्रह्म मुहूर्त"),
            startTime = AstronomyMath.formatMinutesAsTime(snap.sunriseMinutes - 96),
            endTime = AstronomyMath.formatMinutesAsTime(snap.sunriseMinutes - 48),
            isAuspicious = true
        )

        // Traditional 1/8th day segments (1-based: 1..8) by weekday (0=Sun..6=Sat)
        val rahuSegment = intArrayOf(8, 2, 7, 5, 6, 4, 3)[dow]
        val yamaSegment = intArrayOf(5, 4, 3, 2, 1, 7, 6)[dow]
        val gulikaSegment = intArrayOf(7, 6, 5, 4, 3, 2, 1)[dow]

        val rahuKaal = makeDaySegmentWindow(BilingualText("Rahu Kaal", "राहुकाल"), snap.sunriseMinutes, eighth, rahuSegment)
        val yamaganda = makeDaySegmentWindow(BilingualText("Yamaganda", "यमगण्ड"), snap.sunriseMinutes, eighth, yamaSegment)
        val gulikaKaal = makeDaySegmentWindow(BilingualText("Gulika Kaal", "गुलिक काल"), snap.sunriseMinutes, eighth, gulikaSegment)

        // 7. Day & Night Choghadiya
        val (dayChog, nightChog) = calculateChoghadiya(dow, snap.sunriseMinutes, snap.sunsetMinutes)

        val result = PanchangDay(
            date = date,
            city = city,
            vara = vara,
            maas = maasDisplay,
            amantaMaasIndex = snap.amantaMaasIndex,
            isAdhikaMaas = snap.isAdhikaMaas,
            vikramSamvat = vikramSamvat,
            shakaSamvat = shakaSamvat,
            ritu = ritu,
            ayana = ayana,
            tithi = TithiInfo(
                numberInMonth = tithiNumber,
                pakshaTithiNumber = pakshaTithi,
                paksha = paksha,
                name = tithiName,
                endTimeFormatted = tithiEndStr,
                isPurnima = tithiNumber == 15,
                isAmavasya = tithiNumber == 30,
                isEkadashi = pakshaTithi == 11
            ),
            nakshatra = NakshatraInfo(
                index = nakIndex,
                name = HinduNames.nakshatras[nakIndex],
                lord = HinduNames.nakshatraLords[nakIndex % 9],
                endTimeFormatted = nakEndStr
            ),
            yoga = YogaInfo(
                index = yogaIndex,
                name = HinduNames.yogas[yogaIndex],
                endTimeFormatted = yogaEndStr
            ),
            karana = KaranaInfo(
                name = karanaName,
                endTimeFormatted = karanaEndStr
            ),
            suryaRashi = suryaRashi,
            chandraRashi = chandraRashi,
            sunriseFormatted = AstronomyMath.formatMinutesAsTime(snap.sunriseMinutes),
            sunsetFormatted = AstronomyMath.formatMinutesAsTime(snap.sunsetMinutes),
            sunriseMinutes = snap.sunriseMinutes,
            sunsetMinutes = snap.sunsetMinutes,
            moonIlluminationPercent = AstronomyMath.moonIlluminationPercent(jd),
            moonPhaseFraction = elong / 360.0,
            abhijitMuhurat = abhijit,
            brahmaMuhurat = brahma,
            rahuKaal = rahuKaal,
            yamaganda = yamaganda,
            gulikaKaal = gulikaKaal,
            dayChoghadiya = dayChog,
            nightChoghadiya = nightChog,
            festivals = festivalsForDate
        )
        if (dayCache.size > 250) dayCache.clear()
        dayCache[cacheKey] = result
        return result
    }

    fun calculateMonthGrid(
        year: Int,
        month: Int,
        city: CityLocation,
        festivalsByDate: Map<CalendarDate, List<FestivalEvent>>
    ): List<CalendarDayCell> {
        val firstOfMonth = CalendarDate(year, month, 1)
        val firstDow = firstOfMonth.dayOfWeekSundayZero() // 0=Sun..6=Sat
        val daysInMonth = firstOfMonth.lengthOfMonth()
        val totalCells = if (firstDow + daysInMonth > 35) 42 else 35
        val startDate = firstOfMonth.plusDays(-firstDow)

        return (0 until totalCells).map { offset ->
            val d = startDate.plusDays(offset)
            val (srMin, _) = AstronomyMath.calculateSunriseSunsetMinutes(d, city.latitude, city.longitude, city.timeZoneId)
            val jd = AstronomyMath.toJulianDay(d, srMin / 60.0, city.timeZoneId)
            val tNum = tithiNumberAt(jd)
            val paksha = if (tNum <= 15) Paksha.SHUKLA else Paksha.KRISHNA
            val pakshaTithi = if (tNum <= 15) tNum else tNum - 15
            val shortLabel = when {
                tNum == 15 -> BilingualText("Purnima", "पूर्णिमा")
                tNum == 30 -> BilingualText("Amavasya", "अमावस्या")
                else -> HinduNames.tithiShortLabels[pakshaTithi - 1]
            }
            CalendarDayCell(
                date = d,
                isCurrentMonth = d.month == month && d.year == year,
                paksha = paksha,
                pakshaTithiNumber = pakshaTithi,
                shortTithiLabel = shortLabel,
                isPurnima = tNum == 15,
                isAmavasya = tNum == 30,
                isEkadashi = pakshaTithi == 11,
                festivals = festivalsByDate[d].orEmpty()
            )
        }
    }

    private fun tithiNumberAt(jd: Double): Int {
        val elong = AstronomyMath.moonSunElongation(jd)
        return (floor(elong / 12.0).toInt()).coerceIn(0, 29) + 1
    }

    /**
     * Returns (amantaMaasIndex 0..11 where 0=Chaitra, isAdhikaMaas).
     * Amanta month is named for the sidereal solar sign (Sankranti) the Sun enters
     * between the previous New Moon and the next New Moon.
     */
    private fun computeAmantaMaasWindow(jd: Double): MaasWindow {
        val elong = AstronomyMath.moonSunElongation(jd)
        val prevNm = if (elong < 5.0) AstronomyMath.findNewMoonNear(jd - 1.5, searchBackward = true)
        else AstronomyMath.findNewMoonNear(jd, searchBackward = true)
        val nextNm = AstronomyMath.findNewMoonNear(prevNm + 27.0, searchBackward = false)

        val r1 = (floor(AstronomyMath.sunSiderealLongitude(prevNm + 0.05) / 30.0).toInt()) % 12
        val r2 = (floor(AstronomyMath.sunSiderealLongitude(nextNm - 0.05) / 30.0).toInt()) % 12
        val isAdhika = (r1 == r2)
        val maasIndex = if (isAdhika) (r1 + 1) % 12 else r2
        return MaasWindow(nextNewMoonJd = nextNm, amantaMaasIndex = maasIndex, isAdhikaMaas = isAdhika)
    }

    private fun makeDaySegmentWindow(
        label: BilingualText,
        sunriseMin: Int,
        segmentLen: Double,
        oneBasedSegment: Int
    ): TimeWindow {
        val start = (sunriseMin + (oneBasedSegment - 1) * segmentLen).roundToInt()
        val end = (sunriseMin + oneBasedSegment * segmentLen).roundToInt()
        return TimeWindow(
            label = label,
            startTime = AstronomyMath.formatMinutesAsTime(start),
            endTime = AstronomyMath.formatMinutesAsTime(end),
            isAuspicious = false
        )
    }

    private fun calculateChoghadiya(
        dowSundayZero: Int,
        sunriseMin: Int,
        sunsetMin: Int
    ): Pair<List<ChoghadiyaSlot>, List<ChoghadiyaSlot>> {
        // Order of planets for Day: Sun, Ven, Mer, Moon, Sat, Jup, Mar (repeat)
        val dayCycle = listOf(
            ChoghadiyaQuality.UDVEG,
            ChoghadiyaQuality.CHAR,
            ChoghadiyaQuality.LABH,
            ChoghadiyaQuality.AMRIT,
            ChoghadiyaQuality.KAAL,
            ChoghadiyaQuality.SHUBH,
            ChoghadiyaQuality.ROG
        )
        // Starting index in dayCycle for Sun..Sat (0..6): 0, 3, 6, 2, 5, 1, 4
        val dayStartIdx = intArrayOf(0, 3, 6, 2, 5, 1, 4)[dowSundayZero]

        // Night cycle: Shubh, Amrit, Char, Rog, Kaal, Labh, Udveg
        val nightCycle = listOf(
            ChoghadiyaQuality.SHUBH,
            ChoghadiyaQuality.AMRIT,
            ChoghadiyaQuality.CHAR,
            ChoghadiyaQuality.ROG,
            ChoghadiyaQuality.KAAL,
            ChoghadiyaQuality.LABH,
            ChoghadiyaQuality.UDVEG
        )
        // Night start index for Sun..Sat: 0, 2, 4, 6, 1, 3, 5
        val nightStartIdx = intArrayOf(0, 2, 4, 6, 1, 3, 5)[dowSundayZero]

        val dayDur = (sunsetMin - sunriseMin) / 8.0
        val daySlots = (0 until 8).map { i ->
            val q = dayCycle[(dayStartIdx + i) % 7]
            val s = (sunriseMin + i * dayDur).roundToInt()
            val e = (sunriseMin + (i + 1) * dayDur).roundToInt()
            ChoghadiyaSlot(
                quality = q,
                startTimeFormatted = AstronomyMath.formatMinutesAsTime(s),
                endTimeFormatted = AstronomyMath.formatMinutesAsTime(e),
                startMinutesFromMidnight = s,
                endMinutesFromMidnight = e,
                isDay = true,
                note = choghadiyaNote(q)
            )
        }

        val nextSunriseMin = sunriseMin + 1440
        val nightDur = (nextSunriseMin - sunsetMin) / 8.0
        val nightSlots = (0 until 8).map { i ->
            val q = nightCycle[(nightStartIdx + i) % 7]
            val s = (sunsetMin + i * nightDur).roundToInt()
            val e = (sunsetMin + (i + 1) * nightDur).roundToInt()
            ChoghadiyaSlot(
                quality = q,
                startTimeFormatted = AstronomyMath.formatMinutesAsTime(s),
                endTimeFormatted = AstronomyMath.formatMinutesAsTime(e),
                startMinutesFromMidnight = s,
                endMinutesFromMidnight = e,
                isDay = false,
                note = choghadiyaNote(q)
            )
        }

        return daySlots to nightSlots
    }

    private fun choghadiyaNote(quality: ChoghadiyaQuality): BilingualText = when (quality) {
        ChoghadiyaQuality.AMRIT -> BilingualText("Best for all auspicious beginnings & rituals", "सभी शुभ कार्यों व पूजा के लिए सर्वोत्तम")
        ChoghadiyaQuality.SHUBH -> BilingualText("Ideal for ceremonies, marriage & learning", "विवाह, संस्कार व नए कार्य के लिए उत्तम")
        ChoghadiyaQuality.LABH -> BilingualText("Favorable for business, study & gains", "व्यापार, शिक्षा व लाभकारी कार्यों के लिए शुभ")
        ChoghadiyaQuality.CHAR -> BilingualText("Good for travel and dynamic tasks", "यात्रा व गतिशील कार्यों के लिए अनुकूल")
        ChoghadiyaQuality.UDVEG -> BilingualText("Avoid new ventures; routine tasks only", "नए कार्य टालें; केवल नियमित कार्य करें")
        ChoghadiyaQuality.KAAL -> BilingualText("Inauspicious; avoid important decisions", "अशुभ समय; महत्वपूर्ण निर्णय न लें")
        ChoghadiyaQuality.ROG -> BilingualText("Avoid auspicious ceremonies & travel", "मांगलिक कार्य व यात्रा से बचें")
    }
}
