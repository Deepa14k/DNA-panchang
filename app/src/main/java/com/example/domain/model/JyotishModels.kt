package com.example.domain.model

enum class Graha(val title: BilingualText, val shortCode: BilingualText) {
    LAGNA(BilingualText("Lagna (Asc)", "लग्न"), BilingualText("Lg", "ल")),
    SURYA(BilingualText("Surya (Sun)", "सूर्य"), BilingualText("Su", "सू")),
    CHANDRA(BilingualText("Chandra (Moon)", "चन्द्र"), BilingualText("Mo", "चं")),
    MANGAL(BilingualText("Mangal (Mars)", "मंगल"), BilingualText("Ma", "मं")),
    BUDHA(BilingualText("Budha (Mercury)", "बुध"), BilingualText("Me", "बु")),
    GURU(BilingualText("Guru (Jupiter)", "गुरु"), BilingualText("Ju", "गु")),
    SHUKRA(BilingualText("Shukra (Venus)", "शुक्र"), BilingualText("Ve", "शु")),
    SHANI(BilingualText("Shani (Saturn)", "शनि"), BilingualText("Sa", "श")),
    RAHU(BilingualText("Rahu", "राहु"), BilingualText("Ra", "रा")),
    KETU(BilingualText("Ketu", "केतु"), BilingualText("Ke", "के"))
}

data class BirthDetails(
    val name: String,
    val date: CalendarDate,
    val hour24: Int,
    val minute: Int,
    val city: CityLocation
)

data class GrahaPosition(
    val graha: Graha,
    val siderealDegree: Double, // 0..360
    val rashiIndex: Int,        // 0..11 (0 = Mesha)
    val degreeInRashi: Double,  // 0..30
    val nakshatraIndex: Int,    // 0..26
    val pada: Int,              // 1..4
    val houseNumber: Int        // 1..12 from Lagna (Whole Sign)
)

data class JanamKundali(
    val birthDetails: BirthDetails,
    val lagnaRashiIndex: Int,
    val positions: List<GrahaPosition>,
    val janmaRashi: BilingualText,
    val janmaNakshatra: BilingualText,
    val janmaPada: Int,
    val gana: BilingualText,
    val nadi: BilingualText,
    val yoni: BilingualText,
    val varna: BilingualText,
    val paya: BilingualText,
    val isManglik: Boolean,
    val mangalHouse: Int
)

data class KootScore(
    val name: BilingualText,
    val subtitle: BilingualText,
    val obtained: Double,
    val maximum: Double,
    val groomValue: BilingualText,
    val brideValue: BilingualText
)

data class KundaliMilanResult(
    val groomKundali: JanamKundali,
    val brideKundali: JanamKundali,
    val koots: List<KootScore>,
    val totalScore: Double,
    val maxScore: Double, // 36.0
    val verdictTitle: BilingualText,
    val verdictDetail: BilingualText,
    val mangalStatus: BilingualText,
    val isMangalCompatible: Boolean
)
