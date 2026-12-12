package com.example.domain.panchang

import com.example.domain.model.*
import java.util.concurrent.ConcurrentHashMap

object FestivalEngine {

    private data class CacheKey(val year: Int, val cityId: String, val tradition: CalendarTradition)

    private val yearCache = ConcurrentHashMap<CacheKey, List<FestivalEvent>>()
    private val rangeMapCache = ConcurrentHashMap<CacheKey, Map<CalendarDate, List<FestivalEvent>>>()

    fun getFestivalsForYear(
        year: Int,
        city: CityLocation,
        tradition: CalendarTradition
    ): List<FestivalEvent> {
        val key = CacheKey(year, city.id, tradition)
        return yearCache.getOrPut(key) {
            generateFestivalsForYear(year, city, tradition)
        }
    }

    fun getFestivalsMapForYearRange(
        centerYear: Int,
        city: CityLocation,
        tradition: CalendarTradition
    ): Map<CalendarDate, List<FestivalEvent>> {
        val key = CacheKey(centerYear, city.id, tradition)
        return rangeMapCache.getOrPut(key) {
            val all = buildList {
                addAll(getFestivalsForYear(centerYear - 1, city, tradition))
                addAll(getFestivalsForYear(centerYear, city, tradition))
                addAll(getFestivalsForYear(centerYear + 1, city, tradition))
            }
            all.groupBy { it.date }
        }
    }

    private fun generateFestivalsForYear(
        year: Int,
        city: CityLocation,
        tradition: CalendarTradition
    ): List<FestivalEvent> {
        val events = mutableListOf<FestivalEvent>()
        val seenKeys = mutableSetOf<String>()

        val startDate = CalendarDate(year, 1, 1)
        val totalDays = if (startDate.isLeapYear()) 366 else 365
        var cachedWindow: PanchangCalculator.MaasWindow? = null
        var curDate = startDate
        val snapshots = ArrayList<PanchangCalculator.DayLunarSnapshot>(totalDays)
        for (offset in 0 until totalDays) {
            val (snap, win) = PanchangCalculator.computeSnapshot(curDate, city, cachedWindow)
            cachedWindow = win
            snapshots.add(snap)
            curDate = curDate.plusDays(1)
        }

        fun addOnce(uniqueKey: String, event: FestivalEvent) {
            if (seenKeys.add(uniqueKey)) {
                events.add(event)
            }
        }

        for (i in snapshots.indices) {
            val snap = snapshots[i]
            val prevSnap = if (i > 0) snapshots[i - 1] else null
            val date = snap.date
            val amantaMaas = snap.amantaMaasIndex // 0=Chaitra..11=Phalguna
            val tSun = snap.tithiAtSunrise
            val tSet = snap.tithiAtSunset
            val tMid = snap.tithiAtMidnight

            val displayMaasIdx = if (tradition == CalendarTradition.PURNIMANTA && tSun > 15 && !snap.isAdhikaMaas) {
                (amantaMaas + 1) % 12
            } else {
                amantaMaas
            }
            val maasName = HinduNames.maasNames[displayMaasIdx]
            val paksha = if (tSun <= 15) Paksha.SHUKLA else Paksha.KRISHNA
            val pakshaTithi = if (tSun <= 15) tSun else tSun - 15
            val tithiObjName = if (paksha == Paksha.SHUKLA) {
                HinduNames.tithiNamesShukla[pakshaTithi - 1]
            } else {
                HinduNames.tithiNamesKrishna[pakshaTithi - 1]
            }
            val defaultSubtitle = BilingualText(
                "${maasName.en} ${paksha.label.en}, ${tithiObjName.en}",
                "${maasName.hi} ${paksha.label.hi}, ${tithiObjName.hi}"
            )

            // 1. Solar Sankranti Festivals
            if (prevSnap != null && prevSnap.sunRashiAtSunset != 9 && snap.sunRashiAtSunset == 9) {
                addOnce(
                    "makar_sankranti_$year",
                    FestivalEvent(
                        id = "makar_sankranti_$year",
                        date = date,
                        title = BilingualText("Makar Sankranti / Pongal", "मकर संक्रांति / पोंगल"),
                        tithiSubtitle = BilingualText("Makara Sankranti (Uttarayana)", "मकर संक्रांति (उत्तरायण)"),
                        description = BilingualText(
                            "Marks the Sun's transit into Makara (Capricorn) and the auspicious start of Uttarayana.",
                            "सूर्य के मकर राशि में प्रवेश और उत्तरायण के पावन आरंभ का पर्व।"
                        ),
                        category = FestivalCategory.MAJOR
                    )
                )
            }
            if (prevSnap != null && prevSnap.sunRashiAtSunrise != 0 && snap.sunRashiAtSunrise == 0) {
                addOnce(
                    "baisakhi_$year",
                    FestivalEvent(
                        id = "baisakhi_$year",
                        date = date,
                        title = BilingualText("Mesha Sankranti / Baisakhi", "मेष संक्रांति / बैसाखी"),
                        tithiSubtitle = BilingualText("Solar New Year (Mesha)", "सौर नव वर्ष (मेष संक्रांति)"),
                        description = BilingualText(
                            "The Sun enters Mesha (Aries), celebrated across India as Baisakhi, Vishu, Puthandu, and Pohela Boishakh.",
                            "सूर्य के मेष राशि में प्रवेश का पर्व, जिसे बैसाखी, विशु और नववर्ष के रूप में मनाया जाता है।"
                        ),
                        category = FestivalCategory.MAJOR
                    )
                )
            }

            // Helper to check if a Tithi occurred at sunrise OR skipped between previous sunrise and today's sunrise (Kshaya Tithi)
            fun hasTithi(target: Int): Boolean {
                if (tSun == target) return true
                if (prevSnap == null) return false
                val p = prevSnap.tithiAtSunrise
                return if (target == 30) {
                    p == 29 && tSun == 1
                } else {
                    p == target - 1 && tSun == target + 1
                }
            }

            if (snap.isAdhikaMaas) {
                // Observe Adhika Maas Ekadashi, Purnima, Amavasya
                if (hasTithi(11)) {
                    addOnce(
                        "ekadashi_adhika_shukla_$year",
                        FestivalEvent(
                            id = "ekadashi_adhika_shukla_$year",
                            date = date,
                            title = BilingualText("Padmini Ekadashi (Adhika)", "पद्मिनी एकादशी (अधिक मास)"),
                            tithiSubtitle = defaultSubtitle,
                            description = BilingualText(
                                "Rare and highly auspicious Shukla Ekadashi of Adhika (Purushottam) Maas.",
                                "अधिक (पुरुषोत्तम) मास की अत्यंत पुण्यदायी पद्मिनी एकादशी व्रत।"
                            ),
                            category = FestivalCategory.EKADASHI
                        )
                    )
                }
                if (hasTithi(26)) {
                    addOnce(
                        "ekadashi_adhika_krishna_$year",
                        FestivalEvent(
                            id = "ekadashi_adhika_krishna_$year",
                            date = date,
                            title = BilingualText("Parama Ekadashi (Adhika)", "परमा एकादशी (अधिक मास)"),
                            tithiSubtitle = defaultSubtitle,
                            description = BilingualText(
                                "Sacred Krishna Ekadashi of Adhika (Purushottam) Maas dedicated to Lord Vishnu.",
                                "अधिक (पुरुषोत्तम) मास की पावन परमा एकादशी व्रत।"
                            ),
                            category = FestivalCategory.EKADASHI
                        )
                    )
                }
                if (hasTithi(15)) {
                    addOnce(
                        "purnima_adhika_$year",
                        FestivalEvent(
                            id = "purnima_adhika_$year",
                            date = date,
                            title = BilingualText("Adhika ${maasName.en} Purnima", "अधिक ${maasName.hi} पूर्णिमा"),
                            tithiSubtitle = defaultSubtitle,
                            description = BilingualText(
                                "Full Moon of Adhika Maas sacred for charity and Purushottam Maas worship.",
                                "अधिक मास की पावन पूर्णिमा, दान व पुरुषोत्तम मास आराधना।"
                            ),
                            category = FestivalCategory.PURNIMA_AMAVASYA
                        )
                    )
                }
                if (hasTithi(30)) {
                    addOnce(
                        "amavasya_adhika_$year",
                        FestivalEvent(
                            id = "amavasya_adhika_$year",
                            date = date,
                            title = BilingualText("Adhika ${maasName.en} Amavasya", "अधिक ${maasName.hi} अमावस्या"),
                            tithiSubtitle = defaultSubtitle,
                            description = BilingualText(
                                "New Moon concluding the sacred Adhika (Purushottam) Maas.",
                                "अधिक (पुरुषोत्तम) मास के समापन की पावन अमावस्या।"
                            ),
                            category = FestivalCategory.PURNIMA_AMAVASYA
                        )
                    )
                }
                continue
            }

            // 2. Major Lunar Festivals
            when {
                // Magha (10)
                amantaMaas == 10 && hasTithi(5) -> addOnce(
                    "vasant_panchami_$year",
                    FestivalEvent(
                        "vasant_panchami_$year", date,
                        BilingualText("Vasant Panchami", "वसंत पंचमी"),
                        defaultSubtitle,
                        BilingualText("Dedicated to Goddess Saraswati, wisdom, arts, and the arrival of spring.", "माँ सरस्वती की आराधना और वसंत ऋतु के आगमन का पावन पर्व।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 10 && (tMid == 29 || hasTithi(29)) -> addOnce(
                    "maha_shivaratri_$year",
                    FestivalEvent(
                        "maha_shivaratri_$year", date,
                        BilingualText("Maha Shivaratri", "महाशिवरात्रि"),
                        BilingualText(
                            "${HinduNames.maasNames[if (tradition == CalendarTradition.PURNIMANTA) 11 else 10].en} Krishna Chaturdashi",
                            "${HinduNames.maasNames[if (tradition == CalendarTradition.PURNIMANTA) 11 else 10].hi} कृष्ण चतुर्दशी"
                        ),
                        BilingualText("The Great Night of Lord Shiva, observed with night-long vigil, Rudrabhishekam, and fasting.", "भगवान शिव और माँ पार्वती के पावन मिलन की रात्रि; रात्रि जागरण व रुद्राभिषेक।"),
                        FestivalCategory.MAJOR
                    )
                )

                // Phalguna (11)
                amantaMaas == 11 && tSet == 15 -> {
                    addOnce(
                        "holika_dahan_$year",
                        FestivalEvent(
                            "holika_dahan_$year", date,
                            BilingualText("Holika Dahan", "होलिका दहन"),
                            BilingualText("Phalguna Purnima", "फाल्गुन पूर्णिमा"),
                            BilingualText("Sacred bonfire celebrating the triumph of devotion and righteousness over evil.", "भक्त प्रह्लाद की आस्था और अधर्म पर धर्म की विजय का पावन पर्व।"),
                            FestivalCategory.MAJOR
                        )
                    )
                    if (i + 1 < snapshots.size) {
                        addOnce(
                            "holi_$year",
                            FestivalEvent(
                                "holi_$year", snapshots[i + 1].date,
                                BilingualText("Holi (Rangwali Holi)", "होली (रंगवाली होली)"),
                                BilingualText(
                                    if (tradition == CalendarTradition.PURNIMANTA) "Chaitra Krishna Pratipada" else "Phalguna Krishna Pratipada",
                                    if (tradition == CalendarTradition.PURNIMANTA) "चैत्र कृष्ण प्रतिपदा" else "फाल्गुन कृष्ण प्रतिपदा"
                                ),
                                BilingualText("Festival of colors, joy, spring renewal, and universal harmony.", "रंगों, उल्लास, प्रेम और वसंत के स्वागत का महापर्व।"),
                                FestivalCategory.MAJOR
                            )
                        )
                    }
                }

                // Chaitra (0)
                amantaMaas == 0 && hasTithi(1) -> addOnce(
                    "chaitra_navratri_$year",
                    FestivalEvent(
                        "chaitra_navratri_$year", date,
                        BilingualText("Hindu New Year / Gudi Padwa / Ugadi", "हिन्दू नववर्ष / गुड़ी पड़वा / उगादि"),
                        defaultSubtitle,
                        BilingualText("Marks the start of Vikram Samvat New Year and Chaitra Navratri.", "विक्रम संवत् नववर्ष और चैत्र नवरात्रि घटस्थापना का शुभ आरंभ।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 0 && hasTithi(9) -> addOnce(
                    "ram_navami_$year",
                    FestivalEvent(
                        "ram_navami_$year", date,
                        BilingualText("Rama Navami", "राम नवमी"),
                        defaultSubtitle,
                        BilingualText("Celebrates the sacred birth anniversary of Bhagwan Shri Rama in Ayodhya.", "मर्यादा पुरुषोत्तम भगवान श्री राम के पावन जन्मोत्सव का महापर्व।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 0 && hasTithi(15) -> addOnce(
                    "hanuman_jayanti_$year",
                    FestivalEvent(
                        "hanuman_jayanti_$year", date,
                        BilingualText("Hanuman Jayanti", "हनुमान जयंती"),
                        defaultSubtitle,
                        BilingualText("Birth anniversary of Shri Hanuman, symbol of strength, devotion, and selfless service.", "संकटमोचन श्री हनुमान जी के जन्मोत्सव और भक्ति का पावन दिन।"),
                        FestivalCategory.MAJOR
                    )
                )

                // Vaishakha (1)
                amantaMaas == 1 && hasTithi(3) -> addOnce(
                    "akshaya_tritiya_$year",
                    FestivalEvent(
                        "akshaya_tritiya_$year", date,
                        BilingualText("Akshaya Tritiya", "अक्षय तृतीया"),
                        defaultSubtitle,
                        BilingualText("An Abujha Muhurat day of imperishable prosperity, charity, and new beginnings.", "अक्षय पुण्य, दान और किसी भी शुभ कार्य के लिए स्वयंसिद्ध अबूझ मुहूर्त।"),
                        FestivalCategory.MAJOR
                    )
                )

                // Jyeshtha (2)
                amantaMaas == 2 && hasTithi(10) -> addOnce(
                    "ganga_dussehra_$year",
                    FestivalEvent(
                        "ganga_dussehra_$year", date,
                        BilingualText("Ganga Dussehra", "गंगा दशहरा"),
                        defaultSubtitle,
                        BilingualText("Commemorates the descent of sacred Mother Ganga from heaven to Earth.", "माँ गंगा के पृथ्वी पर पावन अवतरण का पर्व।"),
                        FestivalCategory.MAJOR
                    )
                )

                // Ashadha (3)
                amantaMaas == 3 && hasTithi(2) -> addOnce(
                    "rath_yatra_$year",
                    FestivalEvent(
                        "rath_yatra_$year", date,
                        BilingualText("Jagannath Rath Yatra", "जगन्नाथ रथ यात्रा"),
                        defaultSubtitle,
                        BilingualText("Grand chariot festival of Lord Jagannath, Balabhadra, and Subhadra in Puri.", "पुरी में भगवान जगन्नाथ, बलभद्र और सुभद्रा की भव्य रथ यात्रा।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 3 && hasTithi(15) -> addOnce(
                    "guru_purnima_$year",
                    FestivalEvent(
                        "guru_purnima_$year", date,
                        BilingualText("Guru Purnima", "गुरु पूर्णिमा"),
                        defaultSubtitle,
                        BilingualText("Honoring spiritual teachers and Maharishi Vedavyasa on Ashadha Purnima.", "गुरुओं और महर्षि वेदव्यास के प्रति कृतज्ञता व वंदन का पर्व।"),
                        FestivalCategory.MAJOR
                    )
                )

                // Shravana (4)
                amantaMaas == 4 && hasTithi(5) -> addOnce(
                    "nag_panchami_$year",
                    FestivalEvent(
                        "nag_panchami_$year", date,
                        BilingualText("Nag Panchami", "नाग पंचमी"),
                        defaultSubtitle,
                        BilingualText("Traditional worship of Nag Devtas during the monsoon month of Shravana.", "श्रावण मास में नाग देवताओं के पूजन और प्रकृति सम्मान का पर्व।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 4 && hasTithi(15) -> addOnce(
                    "raksha_bandhan_$year",
                    FestivalEvent(
                        "raksha_bandhan_$year", date,
                        BilingualText("Raksha Bandhan", "रक्षाबंधन"),
                        defaultSubtitle,
                        BilingualText("Celebrates the sacred bond of love, protection, and care between siblings.", "भाई-बहन के अटूट प्रेम, विश्वास और रक्षा के संकल्प का पावन पर्व।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 4 && (tMid == 23 || hasTithi(23)) -> addOnce(
                    "janmashtami_$year",
                    FestivalEvent(
                        "janmashtami_$year", date,
                        BilingualText("Krishna Janmashtami", "श्री कृष्ण जन्माष्टमी"),
                        BilingualText(
                            "${HinduNames.maasNames[if (tradition == CalendarTradition.PURNIMANTA) 5 else 4].en} Krishna Ashtami",
                            "${HinduNames.maasNames[if (tradition == CalendarTradition.PURNIMANTA) 5 else 4].hi} कृष्ण अष्टमी"
                        ),
                        BilingualText("Midnight birth celebration of Bhagwan Shri Krishna in Mathura and Vrindavan.", "योगेश्वर भगवान श्री कृष्ण के पावन जन्मोत्सव का महापर्व।"),
                        FestivalCategory.MAJOR
                    )
                )

                // Bhadrapada (5)
                amantaMaas == 5 && hasTithi(4) -> addOnce(
                    "ganesh_chaturthi_$year",
                    FestivalEvent(
                        "ganesh_chaturthi_$year", date,
                        BilingualText("Ganesh Chaturthi", "गणेश चतुर्थी"),
                        defaultSubtitle,
                        BilingualText("Welcoming Vighnaharta Lord Ganesha with clay murtis, modaks, and aarti.", "विघ्नहर्ता भगवान श्री गणेश के जन्मोत्सव और स्थापन का महापर्व।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 5 && hasTithi(14) -> addOnce(
                    "anant_chaturdashi_$year",
                    FestivalEvent(
                        "anant_chaturdashi_$year", date,
                        BilingualText("Anant Chaturdashi", "अनंत चतुर्दशी"),
                        defaultSubtitle,
                        BilingualText("Sacred worship of Anant Vishnu and Ganesh Visarjan culmination.", "भगवान अनंत विष्णु की आराधना और गणेश विसर्जन का पावन दिवस।"),
                        FestivalCategory.MAJOR
                    )
                )

                // Ashwin (6)
                amantaMaas == 6 && hasTithi(1) -> addOnce(
                    "sharad_navratri_$year",
                    FestivalEvent(
                        "sharad_navratri_$year", date,
                        BilingualText("Sharad Navratri Begins", "शारदीय नवरात्रि आरंभ"),
                        defaultSubtitle,
                        BilingualText("Nine sacred nights honoring Maa Durga and her nine divine forms.", "माँ दुर्गा के नौ पावन स्वरूपों की आराधना और घटस्थापना का आरंभ।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 6 && hasTithi(8) -> addOnce(
                    "maha_ashtami_$year",
                    FestivalEvent(
                        "maha_ashtami_$year", date,
                        BilingualText("Durga Ashtami", "दुर्गा अष्टमी"),
                        defaultSubtitle,
                        BilingualText("Auspicious eighth day of Sharad Navratri with Kanya Pujan and Sandhi Puja.", "शारदीय नवरात्रि की महाअष्टमी, कन्या पूजन व माँ महागौरी की आराधना।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 6 && hasTithi(10) -> addOnce(
                    "dussehra_$year",
                    FestivalEvent(
                        "dussehra_$year", date,
                        BilingualText("Dussehra (Vijayadashami)", "दशहरा (विजयादशमी)"),
                        defaultSubtitle,
                        BilingualText("Victory of Lord Rama and Maa Durga, symbolizing the triumph of Dharma.", "अधर्म पर धर्म की विजय और मर्यादा पुरुषोत्तम श्री राम की विजय का पर्व।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 6 && hasTithi(19) -> addOnce(
                    "karwa_chauth_$year",
                    FestivalEvent(
                        "karwa_chauth_$year", date,
                        BilingualText("Karwa Chauth", "करवा चौथ"),
                        BilingualText(
                            "${HinduNames.maasNames[if (tradition == CalendarTradition.PURNIMANTA) 7 else 6].en} Krishna Chaturthi",
                            "${HinduNames.maasNames[if (tradition == CalendarTradition.PURNIMANTA) 7 else 6].hi} कृष्ण चतुर्थी"
                        ),
                        BilingualText("Sacred day-long fast broken after sighting the rising moon.", "सौभाग्य और दीर्घायु की कामना के साथ चंद्रोदय पर अर्घ्य का पावन व्रत।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 6 && tSet == 28 -> addOnce(
                    "dhanteras_$year",
                    FestivalEvent(
                        "dhanteras_$year", date,
                        BilingualText("Dhanteras (Dhanvantari Jayanti)", "धनतेरस (धन्वंतरि जयंती)"),
                        BilingualText(
                            "${HinduNames.maasNames[if (tradition == CalendarTradition.PURNIMANTA) 7 else 6].en} Krishna Trayodashi",
                            "${HinduNames.maasNames[if (tradition == CalendarTradition.PURNIMANTA) 7 else 6].hi} कृष्ण त्रयोदशी"
                        ),
                        BilingualText("Beginning of the five-day Diwali festival; worship of Lord Dhanvantari & Goddess Lakshmi.", "दीपोत्सव का शुभारंभ; भगवान धन्वंतरि व माँ लक्ष्मी के पूजन का दिन।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 6 && tSet == 30 -> addOnce(
                    "diwali_$year",
                    FestivalEvent(
                        "diwali_$year", date,
                        BilingualText("Diwali (Lakshmi Puja)", "दीपावली (लक्ष्मी पूजन)"),
                        BilingualText(
                            "${HinduNames.maasNames[if (tradition == CalendarTradition.PURNIMANTA) 7 else 6].en} Amavasya",
                            "${HinduNames.maasNames[if (tradition == CalendarTradition.PURNIMANTA) 7 else 6].hi} अमावस्या"
                        ),
                        BilingualText("Festival of Lights celebrating Lord Rama's return to Ayodhya and Maa Lakshmi Puja.", "अंधकार पर प्रकाश की विजय; श्री गणेश व माँ लक्ष्मी के पूजन का महापर्व।"),
                        FestivalCategory.MAJOR
                    )
                )

                // Kartika (7)
                amantaMaas == 7 && hasTithi(1) -> addOnce(
                    "govardhan_puja_$year",
                    FestivalEvent(
                        "govardhan_puja_$year", date,
                        BilingualText("Govardhan Puja / Annakut", "गोवर्धन पूजा / अन्नकूट"),
                        defaultSubtitle,
                        BilingualText("Honoring Govardhan Parvat and Bhagwan Shri Krishna with Annakut offerings.", "भगवान श्री कृष्ण और गोवर्धन पर्वत के पूजन व अन्नकूट का पर्व।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 7 && hasTithi(2) -> addOnce(
                    "bhai_dooj_$year",
                    FestivalEvent(
                        "bhai_dooj_$year", date,
                        BilingualText("Bhai Dooj", "भाई दूज"),
                        defaultSubtitle,
                        BilingualText("Celebrates sibling affection on Yama Dwitiya at the close of Diwali festivities.", "यम द्वितीया पर भाई-बहन के स्नेह व तिलक का पावन पर्व।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 7 && hasTithi(6) -> addOnce(
                    "chhath_puja_$year",
                    FestivalEvent(
                        "chhath_puja_$year", date,
                        BilingualText("Chhath Puja (Sandhya Arghya)", "छठ पूजा (संध्या अर्घ्य)"),
                        defaultSubtitle,
                        BilingualText("Ancient solar festival offering evening and morning Arghya to Surya Dev & Chhathi Maiya.", "सूर्य देव और छठी मैया को संध्या व प्रातः अर्घ्य देने का महापर्व।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 7 && hasTithi(15) -> addOnce(
                    "dev_deepavali_$year",
                    FestivalEvent(
                        "dev_deepavali_$year", date,
                        BilingualText("Dev Deepavali (Kartik Purnima)", "देव दीपावली (कार्तिक पूर्णिमा)"),
                        defaultSubtitle,
                        BilingualText("Sacred Varanasi ghats illuminated with thousands of diyas on Kartik Purnima.", "काशी के घाटों पर दीपदान और देव दीपावली का पावन उत्सव।"),
                        FestivalCategory.MAJOR
                    )
                )

                // Margashirsha (8)
                amantaMaas == 8 && hasTithi(5) -> addOnce(
                    "vivah_panchami_$year",
                    FestivalEvent(
                        "vivah_panchami_$year", date,
                        BilingualText("Vivah Panchami", "विवाह पंचमी"),
                        defaultSubtitle,
                        BilingualText("Commemorating the sacred wedding anniversary of Shri Rama and Mata Sita.", "भगवान श्री राम और माता सीता के पावन विवाहोत्सव का दिवस।"),
                        FestivalCategory.MAJOR
                    )
                )
                amantaMaas == 8 && hasTithi(11) -> addOnce(
                    "gita_jayanti_$year",
                    FestivalEvent(
                        "gita_jayanti_$year", date,
                        BilingualText("Gita Jayanti", "गीता जयंती"),
                        defaultSubtitle,
                        BilingualText("Anniversary of the sacred Bhagavad Gita discourse delivered on Kurukshetra.", "कुरुक्षेत्र में भगवान श्री कृष्ण द्वारा श्रीमद्भगवद्गीता के उपदेश का पावन दिन।"),
                        FestivalCategory.MAJOR
                    )
                )
            }

            // 3. Monthly Ekadashi
            if (hasTithi(11) || hasTithi(26)) {
                val isShukla = hasTithi(11)
                val ekName = if (isShukla) {
                    HinduNames.shuklaEkadashiNames[amantaMaas]
                } else {
                    HinduNames.krishnaEkadashiNames[amantaMaas]
                }
                addOnce(
                    "ekadashi_${amantaMaas}_${isShukla}_$year",
                    FestivalEvent(
                        id = "ekadashi_${amantaMaas}_${isShukla}_$year",
                        date = date,
                        title = ekName,
                        tithiSubtitle = defaultSubtitle,
                        description = BilingualText(
                            "Sacred Ekadashi fast dedicated to Bhagwan Shri Vishnu for spiritual clarity and devotion.",
                            "भगवान श्री विष्णु की आराधना, संयम और भक्ति का पावन एकादशी व्रत।"
                        ),
                        category = FestivalCategory.EKADASHI
                    )
                )
            }

            // 4. Monthly Purnima & Amavasya
            if (hasTithi(15)) {
                addOnce(
                    "purnima_${amantaMaas}_$year",
                    FestivalEvent(
                        id = "purnima_${amantaMaas}_$year",
                        date = date,
                        title = BilingualText("${HinduNames.maasNames[amantaMaas].en} Purnima", "${HinduNames.maasNames[amantaMaas].hi} पूर्णिमा"),
                        tithiSubtitle = defaultSubtitle,
                        description = BilingualText(
                            "Full Moon day sacred for Satyanarayan Puja, charity, and sacred river baths.",
                            "सत्यनारायण कथा, दान-पुण्य और पवित्र स्नान के लिए शुभ पूर्णिमा तिथि।"
                        ),
                        category = FestivalCategory.PURNIMA_AMAVASYA
                    )
                )
            }
            if (hasTithi(30)) {
                val isMonday = date.dayOfWeekSundayZero() == 1
                val title = if (isMonday) {
                    BilingualText("Somvati Amavasya (${maasName.en})", "सोमवती अमावस्या (${maasName.hi})")
                } else {
                    BilingualText("${maasName.en} Amavasya", "${maasName.hi} अमावस्या")
                }
                addOnce(
                    "amavasya_${amantaMaas}_$year",
                    FestivalEvent(
                        id = "amavasya_${amantaMaas}_$year",
                        date = date,
                        title = title,
                        tithiSubtitle = defaultSubtitle,
                        description = BilingualText(
                            "New Moon day observed for Pitru Tarpan, remembrance of ancestors, and meditation.",
                            "पितृ तर्पण, दान और आत्मचिंतन के लिए पावन अमावस्या तिथि।"
                        ),
                        category = FestivalCategory.PURNIMA_AMAVASYA
                    )
                )
            }

            // 5. Pradosh Vrat (Trayodashi at sunset)
            if (tSet == 13 || tSet == 28) {
                val isShukla = tSet == 13
                addOnce(
                    "pradosh_${amantaMaas}_${isShukla}_$year",
                    FestivalEvent(
                        id = "pradosh_${amantaMaas}_${isShukla}_$year",
                        date = date,
                        title = BilingualText("Pradosh Vrat", "प्रदोष व्रत"),
                        tithiSubtitle = BilingualText(
                            "${maasName.en} ${if (isShukla) "Shukla" else "Krishna"} Trayodashi",
                            "${maasName.hi} ${if (isShukla) "शुक्ल" else "कृष्ण"} त्रयोदशी"
                        ),
                        description = BilingualText(
                            "Evening twilight worship of Lord Shiva and Maa Parvati during Trayodashi Pradosh Kaal.",
                            "त्रयोदशी के प्रदोष काल में भगवान शिव व माता पार्वती की पावन आराधना।"
                        ),
                        category = FestivalCategory.VRAT
                    )
                )
            }

            // 6. Sankashti Chaturthi (Krishna Chaturthi)
            if (hasTithi(19)) {
                addOnce(
                    "sankashti_${amantaMaas}_$year",
                    FestivalEvent(
                        id = "sankashti_${amantaMaas}_$year",
                        date = date,
                        title = BilingualText("Sankashti Chaturthi", "संकष्टी चतुर्थी"),
                        tithiSubtitle = defaultSubtitle,
                        description = BilingualText(
                            "Dedicated to Lord Ganesha; fast concludes after moonrise darshan and Arghya.",
                            "भगवान श्री गणेश का संकटनाशन व्रत; चंद्रोदय दर्शन के बाद पारण।"
                        ),
                        category = FestivalCategory.VRAT
                    )
                )
            }

            // 7. Masik Shivaratri (Krishna Chaturdashi)
            if (tMid == 29) {
                addOnce(
                    "masik_shivaratri_${amantaMaas}_$year",
                    FestivalEvent(
                        id = "masik_shivaratri_${amantaMaas}_$year",
                        date = date,
                        title = BilingualText("Masik Shivaratri", "मासिक शिवरात्रि"),
                        tithiSubtitle = BilingualText("${maasName.en} Krishna Chaturdashi", "${maasName.hi} कृष्ण चतुर्दशी"),
                        description = BilingualText(
                            "Monthly Chaturdashi night dedicated to Lord Shiva worship and meditation.",
                            "प्रत्येक माह की कृष्ण चतुर्दशी को भगवान शिव के पूजन व ध्यान का व्रत।"
                        ),
                        category = FestivalCategory.VRAT
                    )
                )
            }
        }

        return events.sortedWith(compareBy<FestivalEvent> { it.date }.thenBy { it.category.ordinal })
    }
}
