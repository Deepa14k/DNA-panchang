package com.example.domain.model

import java.util.Calendar
import java.util.TimeZone

data class CalendarDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<CalendarDate> {

    override fun compareTo(other: CalendarDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    fun isLeapYear(): Boolean = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun lengthOfMonth(): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear()) 29 else 28
        else -> 30
    }

    /** 0 = Sunday, 1 = Monday, ..., 6 = Saturday */
    fun dayOfWeekSundayZero(): Int {
        val cal = Calendar.getInstance().apply {
            set(year, month - 1, day, 12, 0, 0)
        }
        return cal.get(Calendar.DAY_OF_WEEK) - 1
    }

    fun plusDays(days: Int): CalendarDate {
        val cal = Calendar.getInstance().apply {
            set(year, month - 1, day, 12, 0, 0)
            add(Calendar.DAY_OF_MONTH, days)
        }
        return CalendarDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun plusMonths(months: Int): CalendarDate {
        val cal = Calendar.getInstance().apply {
            set(year, month - 1, 1, 12, 0, 0)
            add(Calendar.MONTH, months)
        }
        val newYear = cal.get(Calendar.YEAR)
        val newMonth = cal.get(Calendar.MONTH) + 1
        val maxDay = CalendarDate(newYear, newMonth, 1).lengthOfMonth()
        return CalendarDate(newYear, newMonth, day.coerceAtMost(maxDay))
    }

    fun toEpochDay(): Long {
        val y = year.toLong() - if (month <= 2) 1 else 0
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val m = month.toLong()
        val doy = (153 * (m + if (m > 2) -3 else 9) + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    fun daysUntil(other: CalendarDate): Int = (other.toEpochDay() - this.toEpochDay()).toInt()

    companion object {
        fun today(timeZoneId: String = TimeZone.getDefault().id): CalendarDate {
            val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
            return CalendarDate(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }
    }
}

enum class CalendarTradition {
    PURNIMANTA,
    AMANTA
}

enum class AppLanguage {
    ENGLISH,
    HINDI
}

data class BilingualText(
    val en: String,
    val hi: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> en
        AppLanguage.HINDI -> hi
    }
}

data class CityLocation(
    val id: String,
    val name: BilingualText,
    val region: BilingualText,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

enum class Paksha(val label: BilingualText) {
    SHUKLA(BilingualText("Shukla Paksha", "शुक्ल पक्ष")),
    KRISHNA(BilingualText("Krishna Paksha", "कृष्ण पक्ष"))
}

enum class ChoghadiyaQuality(
    val title: BilingualText,
    val isAuspicious: Boolean,
    val rank: Int
) {
    AMRIT(BilingualText("Amrit", "अमृत"), true, 2),
    SHUBH(BilingualText("Shubh", "शुभ"), true, 2),
    LABH(BilingualText("Labh", "लाभ"), true, 1),
    CHAR(BilingualText("Char", "चर"), true, 0),
    UDVEG(BilingualText("Udveg", "उद्वेग"), false, -1),
    KAAL(BilingualText("Kaal", "काल"), false, -1),
    ROG(BilingualText("Rog", "रोग"), false, -1)
}

data class ChoghadiyaSlot(
    val quality: ChoghadiyaQuality,
    val startTimeFormatted: String,
    val endTimeFormatted: String,
    val startMinutesFromMidnight: Int,
    val endMinutesFromMidnight: Int,
    val isDay: Boolean,
    val note: BilingualText
)

data class TithiInfo(
    val numberInMonth: Int,
    val pakshaTithiNumber: Int,
    val paksha: Paksha,
    val name: BilingualText,
    val endTimeFormatted: String,
    val isPurnima: Boolean,
    val isAmavasya: Boolean,
    val isEkadashi: Boolean
)

data class NakshatraInfo(
    val index: Int,
    val name: BilingualText,
    val lord: BilingualText,
    val endTimeFormatted: String
)

data class YogaInfo(
    val index: Int,
    val name: BilingualText,
    val endTimeFormatted: String
)

data class KaranaInfo(
    val name: BilingualText,
    val endTimeFormatted: String
)

data class TimeWindow(
    val label: BilingualText,
    val startTime: String,
    val endTime: String,
    val isAuspicious: Boolean
)

enum class FestivalCategory(val label: BilingualText) {
    MAJOR(BilingualText("Festivals", "प्रमुख त्यौहार")),
    EKADASHI(BilingualText("Ekadashi", "एकादशी")),
    PURNIMA_AMAVASYA(BilingualText("Purnima & Amavasya", "पूर्णिमा व अमावस्या")),
    VRAT(BilingualText("Vrat & Upvas", "व्रत व उपवास"))
}

data class FestivalEvent(
    val id: String,
    val date: CalendarDate,
    val title: BilingualText,
    val tithiSubtitle: BilingualText,
    val description: BilingualText,
    val category: FestivalCategory
)

data class PanchangDay(
    val date: CalendarDate,
    val city: CityLocation,
    val vara: BilingualText,
    val maas: BilingualText,
    val amantaMaasIndex: Int,
    val isAdhikaMaas: Boolean,
    val vikramSamvat: Int,
    val shakaSamvat: Int,
    val ritu: BilingualText,
    val ayana: BilingualText,
    val tithi: TithiInfo,
    val nakshatra: NakshatraInfo,
    val yoga: YogaInfo,
    val karana: KaranaInfo,
    val suryaRashi: BilingualText,
    val chandraRashi: BilingualText,
    val sunriseFormatted: String,
    val sunsetFormatted: String,
    val sunriseMinutes: Int,
    val sunsetMinutes: Int,
    val moonIlluminationPercent: Int,
    val moonPhaseFraction: Double,
    val abhijitMuhurat: TimeWindow,
    val brahmaMuhurat: TimeWindow,
    val rahuKaal: TimeWindow,
    val yamaganda: TimeWindow,
    val gulikaKaal: TimeWindow,
    val dayChoghadiya: List<ChoghadiyaSlot>,
    val nightChoghadiya: List<ChoghadiyaSlot>,
    val festivals: List<FestivalEvent>
)

data class CalendarDayCell(
    val date: CalendarDate,
    val isCurrentMonth: Boolean,
    val paksha: Paksha,
    val pakshaTithiNumber: Int,
    val shortTithiLabel: BilingualText,
    val isPurnima: Boolean,
    val isAmavasya: Boolean,
    val isEkadashi: Boolean,
    val festivals: List<FestivalEvent>
)
