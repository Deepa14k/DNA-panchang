package com.example.domain.jyotish

import com.example.domain.model.*
import com.example.domain.panchang.AstronomyMath
import com.example.domain.panchang.HinduNames
import kotlin.math.*

/**
 * Pure-Kotlin Vedic Jyotish engine for:
 * 1. Sidereal Lagna (Ascendant) & Navagraha longitudes (Lahiri Ayanamsha)
 * 2. Janam Patra / Kundali houses & Avakahada Chakra (Gana, Nadi, Yoni, Varna, Paya, Manglik)
 * 3. Traditional 36-Point Ashtakoot Kundali Milan
 */
object KundaliEngine {

    private const val DEG2RAD = PI / 180.0
    private const val RAD2DEG = 180.0 / PI

    private data class OrbitalElements(
        val n0: Double, val nRate: Double,
        val i0: Double, val iRate: Double,
        val w0: Double, val wRate: Double,
        val a: Double,
        val e0: Double, val eRate: Double,
        val m0: Double, val mRate: Double
    )

    // J2000.0 / 2000-Jan-0.0 Keplerian orbital elements (degrees, AU, per day from J2000.0)
    private val earthElements = OrbitalElements(
        0.0, 0.0,
        0.0, 0.0,
        282.9404, 4.70935e-5,
        1.000000,
        0.016709, -1.151e-9,
        356.0470, 0.9856002585
    )

    private val planetElements = mapOf(
        Graha.BUDHA to OrbitalElements(48.3313, 3.24587e-5, 7.0047, 5.00e-8, 29.1241, 1.01444e-5, 0.387098, 0.205635, 5.59e-10, 168.6562, 4.0923344368),
        Graha.SHUKRA to OrbitalElements(76.6799, 2.46590e-5, 3.3946, 2.75e-8, 54.8910, 1.38374e-5, 0.723330, 0.006773, -1.302e-9, 48.0052, 1.6021302244),
        Graha.MANGAL to OrbitalElements(49.5574, 2.11081e-5, 1.8497, -1.78e-8, 286.5016, 2.92961e-5, 1.523688, 0.093405, 2.516e-9, 18.6021, 0.5240207766),
        Graha.GURU to OrbitalElements(100.4542, 2.76854e-5, 1.3030, -1.557e-7, 273.8777, 1.64505e-5, 5.20256, 0.048498, 4.469e-9, 19.8950, 0.0830853001),
        Graha.SHANI to OrbitalElements(113.6634, 2.38980e-5, 2.4886, -1.081e-7, 339.3939, 2.97661e-5, 9.55475, 0.055546, -9.499e-9, 316.9670, 0.0334442282)
    )

    private fun heliocentricCoords(el: OrbitalElements, d: Double): Triple<Double, Double, Double> {
        val n = AstronomyMath.norm360(el.n0 + el.nRate * d) * DEG2RAD
        val i = (el.i0 + el.iRate * d) * DEG2RAD
        val w = AstronomyMath.norm360(el.w0 + el.wRate * d) * DEG2RAD
        val e = el.e0 + el.eRate * d
        val m = AstronomyMath.norm360(el.m0 + el.mRate * d) * DEG2RAD

        var eccAnom = m + e * sin(m) * (1.0 + e * cos(m))
        repeat(4) {
            val delta = (eccAnom - e * sin(eccAnom) - m) / (1.0 - e * cos(eccAnom))
            eccAnom -= delta
        }

        val xv = el.a * (cos(eccAnom) - e)
        val yv = el.a * sqrt(1.0 - e * e) * sin(eccAnom)
        val v = atan2(yv, xv)
        val r = sqrt(xv * xv + yv * yv)

        val vw = v + w
        val xh = r * (cos(n) * cos(vw) - sin(n) * sin(vw) * cos(i))
        val yh = r * (sin(n) * cos(vw) + cos(n) * sin(vw) * cos(i))
        val zh = r * (sin(vw) * sin(i))
        return Triple(xh, yh, zh)
    }

    private fun geocentricPlanetSidereal(graha: Graha, jd: Double, ayan: Double): Double {
        val d = jd - 2451543.5
        val (xe, ye, ze) = heliocentricCoords(earthElements, d)
        val el = planetElements.getValue(graha)
        val (xp, yp, zp) = heliocentricCoords(el, d)
        val tropLon = AstronomyMath.norm360(atan2(yp - ye, xp - xe) * RAD2DEG)
        return AstronomyMath.norm360(tropLon - ayan)
    }

    fun calculateLagnaSidereal(jd: Double, latitude: Double, longitude: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val gmstDeg = AstronomyMath.norm360(
            280.46061837 + 360.98564736629 * (jd - 2451545.0) +
                0.000387933 * t * t - (t * t * t) / 38710000.0
        )
        val lstRad = AstronomyMath.norm360(gmstDeg + longitude) * DEG2RAD
        val epsRad = (23.439291 - 0.0130042 * t) * DEG2RAD
        val latRad = latitude * DEG2RAD
        val y = cos(lstRad)
        val x = -(sin(lstRad) * cos(epsRad) + tan(latRad) * sin(epsRad))
        val tropAsc = AstronomyMath.norm360(atan2(y, x) * RAD2DEG)
        return AstronomyMath.norm360(tropAsc - AstronomyMath.lahiriAyanamsha(jd))
    }

    fun generateKundali(details: BirthDetails): JanamKundali {
        val localHour = details.hour24 + details.minute / 60.0
        val jd = AstronomyMath.toJulianDay(details.date, localHour, details.city.timeZoneId)
        val ayan = AstronomyMath.lahiriAyanamsha(jd)
        val t = (jd - 2451545.0) / 36525.0

        val lagnaDeg = calculateLagnaSidereal(jd, details.city.latitude, details.city.longitude)
        val lagnaRashi = (floor(lagnaDeg / 30.0).toInt()) % 12

        val rahuTrop = AstronomyMath.norm360(125.04452 - 1934.136261 * t + 0.0020708 * t * t)
        val rahuDeg = AstronomyMath.norm360(rahuTrop - ayan)
        val ketuDeg = AstronomyMath.norm360(rahuDeg + 180.0)

        val rawLongitudes = listOf(
            Graha.LAGNA to lagnaDeg,
            Graha.SURYA to AstronomyMath.sunSiderealLongitude(jd),
            Graha.CHANDRA to AstronomyMath.moonSiderealLongitude(jd),
            Graha.MANGAL to geocentricPlanetSidereal(Graha.MANGAL, jd, ayan),
            Graha.BUDHA to geocentricPlanetSidereal(Graha.BUDHA, jd, ayan),
            Graha.GURU to geocentricPlanetSidereal(Graha.GURU, jd, ayan),
            Graha.SHUKRA to geocentricPlanetSidereal(Graha.SHUKRA, jd, ayan),
            Graha.SHANI to geocentricPlanetSidereal(Graha.SHANI, jd, ayan),
            Graha.RAHU to rahuDeg,
            Graha.KETU to ketuDeg
        )

        val nakWidth = 360.0 / 27.0
        val padaWidth = nakWidth / 4.0

        val positions = rawLongitudes.map { (graha, deg) ->
            val rashi = (floor(deg / 30.0).toInt()) % 12
            val degInRashi = deg - rashi * 30.0
            val nakIdx = (floor(deg / nakWidth).toInt()).coerceIn(0, 26)
            val pada = (floor((deg - nakIdx * nakWidth) / padaWidth).toInt()).coerceIn(0, 3) + 1
            val house = ((rashi - lagnaRashi + 12) % 12) + 1
            GrahaPosition(
                graha = graha,
                siderealDegree = deg,
                rashiIndex = rashi,
                degreeInRashi = degInRashi,
                nakshatraIndex = nakIdx,
                pada = pada,
                houseNumber = house
            )
        }

        val moonPos = positions.first { it.graha == Graha.CHANDRA }
        val marsPos = positions.first { it.graha == Graha.MANGAL }
        val manglikHouses = setOf(1, 4, 7, 8, 12)
        val isManglik = marsPos.houseNumber in manglikHouses

        val paya = when (moonPos.houseNumber) {
            1, 6, 11 -> BilingualText("Swarna (Gold)", "स्वर्ण पाद")
            2, 5, 9 -> BilingualText("Rajata (Silver)", "रजत पाद")
            3, 7, 10 -> BilingualText("Tamra (Copper)", "ताम्र पाद")
            else -> BilingualText("Loha (Iron)", "लौह पाद")
        }

        return JanamKundali(
            birthDetails = details,
            lagnaRashiIndex = lagnaRashi,
            positions = positions,
            janmaRashi = HinduNames.rashis[moonPos.rashiIndex],
            janmaNakshatra = HinduNames.nakshatras[moonPos.nakshatraIndex],
            janmaPada = moonPos.pada,
            gana = ganaLabel(nakshatraGana[moonPos.nakshatraIndex]),
            nadi = nadiLabel(nakshatraNadi[moonPos.nakshatraIndex]),
            yoni = yoniNames[nakshatraYoni[moonPos.nakshatraIndex]],
            varna = varnaLabel(rashiVarna[moonPos.rashiIndex]),
            paya = paya,
            isManglik = isManglik,
            mangalHouse = marsPos.houseNumber
        )
    }

    // --- Ashtakoot Gun Milan Tables (27 Nakshatras 0..26, 12 Rashis 0..11) ---

    // Varna by Rashi: 0=Shudra, 1=Vaishya, 2=Kshatriya, 3=Brahmin
    // Mesha(0)=Ksh(2), Vrish(1)=Vai(1), Mith(2)=Shu(0), Kark(3)=Bra(3), Simh(4)=Ksh(2), Kany(5)=Vai(1),
    // Tula(6)=Shu(0), Vris(7)=Bra(3), Dhan(8)=Ksh(2), Maka(9)=Vai(1), Kumb(10)=Shu(0), Meen(11)=Bra(3)
    private val rashiVarna = intArrayOf(2, 1, 0, 3, 2, 1, 0, 3, 2, 1, 0, 3)

    // Vashya by Rashi: 0=Chatushpada, 1=Manava, 2=Jalachara, 3=Vanachara, 4=Keeta
    private val rashiVashya = intArrayOf(0, 0, 1, 2, 3, 1, 1, 4, 1, 0, 1, 2)

    // Rashi Lord: 0=Sun, 1=Moon, 2=Mars, 3=Mer, 4=Jup, 5=Ven, 6=Sat
    private val rashiLord = intArrayOf(2, 5, 3, 1, 0, 3, 5, 2, 4, 6, 6, 4)

    // Parashari Friendship (0=Sun..6=Sat): 2=Friend, 1=Neutral, 0=Enemy
    private val lordRelations = arrayOf(
        intArrayOf(2, 2, 2, 1, 2, 0, 0), // Sun
        intArrayOf(2, 2, 1, 2, 1, 1, 1), // Moon
        intArrayOf(2, 2, 2, 0, 2, 1, 1), // Mars
        intArrayOf(2, 0, 1, 2, 1, 2, 1), // Mercury
        intArrayOf(2, 2, 2, 0, 2, 0, 1), // Jupiter
        intArrayOf(0, 0, 1, 2, 1, 2, 2), // Venus
        intArrayOf(0, 0, 0, 2, 1, 2, 2)  // Saturn
    )

    // Gana per Nakshatra: 0=Deva, 1=Manushya, 2=Rakshasa
    private val nakshatraGana = intArrayOf(
        0, 1, 2, 1, 0, 1, 0, 0, 2,
        2, 1, 1, 0, 2, 0, 2, 0, 2,
        2, 1, 1, 0, 2, 2, 1, 1, 0
    )

    // Nadi per Nakshatra: 0=Adi, 1=Madhya, 2=Antya
    private val nakshatraNadi = intArrayOf(
        0, 1, 2, 2, 1, 0, 0, 1, 2,
        0, 1, 2, 2, 1, 0, 0, 1, 2,
        0, 1, 2, 2, 1, 0, 0, 1, 2
    )

    // Yoni (0..13) per Nakshatra
    // 0:Ashwa, 1:Gaja, 2:Mesha, 3:Sarpa, 4:Shwan, 5:Marjara, 6:Mushaka,
    // 7:Gau, 8:Mahisha, 9:Vyaghra, 10:Mriga, 11:Vanara, 12:Nakula, 13:Simha
    private val nakshatraYoni = intArrayOf(
        0, 1, 2, 3, 3, 4, 5, 2, 5,
        6, 6, 7, 8, 9, 8, 9, 10, 10,
        4, 11, 12, 11, 13, 0, 13, 7, 1
    )

    private val yoniNames = listOf(
        BilingualText("Ashwa (Horse)", "अश्व"),
        BilingualText("Gaja (Elephant)", "गज"),
        BilingualText("Mesha (Sheep)", "मेष"),
        BilingualText("Sarpa (Serpent)", "सर्प"),
        BilingualText("Shwan (Dog)", "श्वान"),
        BilingualText("Marjara (Cat)", "मार्जार"),
        BilingualText("Mushaka (Rat)", "मूषक"),
        BilingualText("Gau (Cow)", "गौ"),
        BilingualText("Mahisha (Buffalo)", "महिष"),
        BilingualText("Vyaghra (Tiger)", "व्याघ्र"),
        BilingualText("Mriga (Deer)", "मृग"),
        BilingualText("Vanara (Monkey)", "वानर"),
        BilingualText("Nakula (Mongoose)", "नकुल"),
        BilingualText("Simha (Lion)", "सिंह")
    )

    // Sworn enemy pairs in Yoni
    private val yoniEnemies = setOf(
        0 to 8, 8 to 0,
        1 to 13, 13 to 1,
        2 to 11, 11 to 2,
        3 to 12, 12 to 3,
        4 to 10, 10 to 4,
        5 to 6, 6 to 5,
        7 to 9, 9 to 7
    )

    fun matchKundali(groomDetails: BirthDetails, brideDetails: BirthDetails): KundaliMilanResult {
        val groom = generateKundali(groomDetails)
        val bride = generateKundali(brideDetails)

        val gMoon = groom.positions.first { it.graha == Graha.CHANDRA }
        val bMoon = bride.positions.first { it.graha == Graha.CHANDRA }

        // 1. Varna (1)
        val gVarna = rashiVarna[gMoon.rashiIndex]
        val bVarna = rashiVarna[bMoon.rashiIndex]
        val varnaScore = if (gVarna >= bVarna) 1.0 else 0.0

        // 2. Vashya (2)
        val gVashya = rashiVashya[gMoon.rashiIndex]
        val bVashya = rashiVashya[bMoon.rashiIndex]
        val vashyaScore = when {
            gVashya == bVashya -> 2.0
            (gVashya == 1 && bVashya == 0) || (gVashya == 0 && bVashya == 1) -> 1.0
            (gVashya == 1 && bVashya == 2) || (gVashya == 2 && bVashya == 1) -> 0.5
            (gVashya == 0 && bVashya == 2) || (gVashya == 2 && bVashya == 0) -> 1.0
            else -> 0.0
        }

        // 3. Tara (3)
        val distBtoG = ((gMoon.nakshatraIndex - bMoon.nakshatraIndex + 27) % 27) + 1
        val distGtoB = ((bMoon.nakshatraIndex - gMoon.nakshatraIndex + 27) % 27) + 1
        val goodTaras = setOf(1, 2, 4, 6, 8, 0)
        val t1Good = (distBtoG % 9) in goodTaras
        val t2Good = (distGtoB % 9) in goodTaras
        val taraScore = when {
            t1Good && t2Good -> 3.0
            t1Good || t2Good -> 1.5
            else -> 0.0
        }

        // 4. Yoni (4)
        val gYoni = nakshatraYoni[gMoon.nakshatraIndex]
        val bYoni = nakshatraYoni[bMoon.nakshatraIndex]
        val yoniScore = when {
            gYoni == bYoni -> 4.0
            (gYoni to bYoni) in yoniEnemies -> 0.0
            else -> 2.0
        }

        // 5. Graha Maitri (5)
        val gLord = rashiLord[gMoon.rashiIndex]
        val bLord = rashiLord[bMoon.rashiIndex]
        val rel1 = lordRelations[gLord][bLord]
        val rel2 = lordRelations[bLord][gLord]
        val maitriScore = when {
            gLord == bLord -> 5.0
            rel1 == 2 && rel2 == 2 -> 5.0
            (rel1 == 2 && rel2 == 1) || (rel1 == 1 && rel2 == 2) -> 4.0
            rel1 == 1 && rel2 == 1 -> 3.0
            (rel1 == 2 && rel2 == 0) || (rel1 == 0 && rel2 == 2) -> 1.0
            (rel1 == 1 && rel2 == 0) || (rel1 == 0 && rel2 == 1) -> 0.5
            else -> 0.0
        }

        // 6. Gana (6)
        val gGana = nakshatraGana[gMoon.nakshatraIndex]
        val bGana = nakshatraGana[bMoon.nakshatraIndex]
        val ganaScore = when {
            gGana == bGana -> 6.0
            (gGana == 0 && bGana == 1) || (gGana == 1 && bGana == 0) -> 5.5
            gGana == 2 && bGana == 0 -> 1.0
            else -> 0.0
        }

        // 7. Bhakoot (7)
        val rashiDist = ((bMoon.rashiIndex - gMoon.rashiIndex + 12) % 12) + 1
        val badBhakoot = setOf(2, 5, 6, 8, 9, 12)
        val bhakootScore = if (rashiDist in badBhakoot) 0.0 else 7.0

        // 8. Nadi (8)
        val gNadi = nakshatraNadi[gMoon.nakshatraIndex]
        val bNadi = nakshatraNadi[bMoon.nakshatraIndex]
        val nadiScore = if (gNadi != bNadi) 8.0 else 0.0

        val koots = listOf(
            KootScore(
                BilingualText("Varna", "वर्ण"),
                BilingualText("Spiritual & ego compatibility", "स्वभाव व आध्यात्मिक सामंजस्य"),
                varnaScore, 1.0, varnaLabel(gVarna), varnaLabel(bVarna)
            ),
            KootScore(
                BilingualText("Vashya", "वश्य"),
                BilingualText("Mutual attraction & harmony", "पारस्परिक आकर्षण व प्रभाव"),
                vashyaScore, 2.0, vashyaLabel(gVashya), vashyaLabel(bVashya)
            ),
            KootScore(
                BilingualText("Tara", "तारा"),
                BilingualText("Destiny & health well-being", "भाग्य, स्वास्थ्य व दीर्घायु"),
                taraScore, 3.0, groom.janmaNakshatra, bride.janmaNakshatra
            ),
            KootScore(
                BilingualText("Yoni", "योनि"),
                BilingualText("Temperament & intimacy", "प्रकृति, प्रेम व संवेदनशीलता"),
                yoniScore, 4.0, yoniNames[gYoni], yoniNames[bYoni]
            ),
            KootScore(
                BilingualText("Graha Maitri", "ग्रह मैत्री"),
                BilingualText("Mental & intellectual bond", "मानसिक व बौद्धिक मित्रता"),
                maitriScore, 5.0, lordLabel(gLord), lordLabel(bLord)
            ),
            KootScore(
                BilingualText("Gana", "गण"),
                BilingualText("Core nature & temperament", "गुण, व्यवहार व जीवनशैली"),
                ganaScore, 6.0, ganaLabel(gGana), ganaLabel(bGana)
            ),
            KootScore(
                BilingualText("Bhakoot", "भकूट"),
                BilingualText("Family growth & prosperity", "परिवार, संतान व आर्थिक सुख"),
                bhakootScore, 7.0, groom.janmaRashi, bride.janmaRashi
            ),
            KootScore(
                BilingualText("Nadi", "नाड़ी"),
                BilingualText("Vitality & progeny wellness", "स्वास्थ्य, ऊर्जा व वंश वृद्धि"),
                nadiScore, 8.0, nadiLabel(gNadi), nadiLabel(bNadi)
            )
        )

        val total = koots.sumOf { it.obtained }
        val (verdictTitle, verdictDetail) = when {
            total >= 26.0 -> BilingualText("Uttam Milan (Highly Auspicious)", "उत्तम मिलान (अत्यंत शुभ)") to
                BilingualText("Strong Ashtakoot harmony across temperament, mindset, and family prosperity.", "दोनों कुंडलियों में गुण, विचार और पारिवारिक सुख का उत्तम संयोग है।")
            total >= 18.0 -> BilingualText("Shubh Milan (Recommended)", "शुभ मिलान (अनुकूल)") to
                BilingualText("Good overall compatibility meeting the traditional 18-Guna threshold.", "18 से अधिक गुण मिल रहे हैं, जो विवाह के लिए अनुकूल माने जाते हैं।")
            else -> BilingualText("Madhyam / Consult Astrologer", "मध्यम मिलान (ज्योतिष परामर्श लें)") to
                BilingualText("Below 18 Gunas; consider Bhakoot/Nadi cancellation & priest guidance.", "18 से कम गुण हैं; नाड़ी या भकूट परिहार हेतु विद्वान ज्योतिषी से सलाह लें।")
        }

        val isMangalCompatible = groom.isManglik == bride.isManglik
        val mangalStatus = when {
            !groom.isManglik && !bride.isManglik -> BilingualText("Both Non-Manglik (No Dosha)", "दोनों अमांगलिक (दोष रहित)")
            groom.isManglik && bride.isManglik -> BilingualText("Both Manglik (Dosha Cancelled)", "दोनों मांगलिक (दोष परिहार)")
            groom.isManglik -> BilingualText("Groom Manglik (House ${groom.mangalHouse}) • Bride Non-Manglik", "वर मांगलिक (भाव ${groom.mangalHouse}) • वधू अमांगलिक")
            else -> BilingualText("Bride Manglik (House ${bride.mangalHouse}) • Groom Non-Manglik", "वधू मांगलिक (भाव ${bride.mangalHouse}) • वर अमांगलिक")
        }

        return KundaliMilanResult(
            groomKundali = groom,
            brideKundali = bride,
            koots = koots,
            totalScore = total,
            maxScore = 36.0,
            verdictTitle = verdictTitle,
            verdictDetail = verdictDetail,
            mangalStatus = mangalStatus,
            isMangalCompatible = isMangalCompatible
        )
    }

    private fun varnaLabel(v: Int) = when (v) {
        3 -> BilingualText("Brahmin", "ब्राह्मण")
        2 -> BilingualText("Kshatriya", "क्षत्रिय")
        1 -> BilingualText("Vaishya", "वैश्य")
        else -> BilingualText("Shudra", "शूद्र")
    }

    private fun vashyaLabel(v: Int) = when (v) {
        0 -> BilingualText("Chatushpada", "चतुष्पद")
        1 -> BilingualText("Manava", "मानव")
        2 -> BilingualText("Jalachara", "जलचर")
        3 -> BilingualText("Vanachara", "वनचर")
        else -> BilingualText("Keeta", "कीट")
    }

    private fun ganaLabel(g: Int) = when (g) {
        0 -> BilingualText("Deva", "देव")
        1 -> BilingualText("Manushya", "मनुष्य")
        else -> BilingualText("Rakshasa", "राक्षस")
    }

    private fun nadiLabel(n: Int) = when (n) {
        0 -> BilingualText("Adi", "आदि")
        1 -> BilingualText("Madhya", "मध्य")
        else -> BilingualText("Antya", "अन्त्य")
    }

    private fun lordLabel(l: Int) = when (l) {
        0 -> BilingualText("Surya", "सूर्य")
        1 -> BilingualText("Chandra", "चन्द्र")
        2 -> BilingualText("Mangal", "मंगल")
        3 -> BilingualText("Budha", "बुध")
        4 -> BilingualText("Guru", "गुरु")
        5 -> BilingualText("Shukra", "शुक्र")
        else -> BilingualText("Shani", "शनि")
    }
}
