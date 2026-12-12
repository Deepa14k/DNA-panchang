package com.example.domain.panchang

import com.example.domain.model.BilingualText
import com.example.domain.model.CityLocation

object HinduNames {

    val varas = listOf(
        BilingualText("Ravivara (Sunday)", "रविवार"),
        BilingualText("Somavara (Monday)", "सोमवार"),
        BilingualText("Mangalavara (Tuesday)", "मंगलवार"),
        BilingualText("Budhavara (Wednesday)", "बुधवार"),
        BilingualText("Guruvara (Thursday)", "गुरुवार"),
        BilingualText("Shukravara (Friday)", "शुक्रवार"),
        BilingualText("Shanivara (Saturday)", "शनिवार")
    )

    // 1..15 for Shukla, and 1..14 + Amavasya for Krishna
    val tithiNamesShukla = listOf(
        BilingualText("Pratipada", "प्रतिपदा"),
        BilingualText("Dwitiya", "द्वितीया"),
        BilingualText("Tritiya", "तृतीया"),
        BilingualText("Chaturthi", "चतुर्थी"),
        BilingualText("Panchami", "पञ्चमी"),
        BilingualText("Shashthi", "षष्ठी"),
        BilingualText("Saptami", "सप्तमी"),
        BilingualText("Ashtami", "अष्टमी"),
        BilingualText("Navami", "नवमी"),
        BilingualText("Dashami", "दशमी"),
        BilingualText("Ekadashi", "एकादशी"),
        BilingualText("Dwadashi", "द्वादशी"),
        BilingualText("Trayodashi", "त्रयोदशी"),
        BilingualText("Chaturdashi", "चतुर्दशी"),
        BilingualText("Purnima", "पूर्णिमा")
    )

    val tithiNamesKrishna = listOf(
        BilingualText("Pratipada", "प्रतिपदा"),
        BilingualText("Dwitiya", "द्वितीया"),
        BilingualText("Tritiya", "तृतीया"),
        BilingualText("Chaturthi", "चतुर्थी"),
        BilingualText("Panchami", "पञ्चमी"),
        BilingualText("Shashthi", "षष्ठी"),
        BilingualText("Saptami", "सप्तमी"),
        BilingualText("Ashtami", "अष्टमी"),
        BilingualText("Navami", "नवमी"),
        BilingualText("Dashami", "दशमी"),
        BilingualText("Ekadashi", "एकादशी"),
        BilingualText("Dwadashi", "द्वादशी"),
        BilingualText("Trayodashi", "त्रयोदशी"),
        BilingualText("Chaturdashi", "चतुर्दशी"),
        BilingualText("Amavasya", "अमावस्या")
    )

    val tithiShortLabels = listOf(
        BilingualText("Prat", "प्र."),
        BilingualText("Dwit", "द्वि."),
        BilingualText("Trit", "तृ."),
        BilingualText("Chat", "च."),
        BilingualText("Panc", "पं."),
        BilingualText("Shas", "ष."),
        BilingualText("Sapt", "स."),
        BilingualText("Asht", "अ."),
        BilingualText("Nava", "न."),
        BilingualText("Dash", "द."),
        BilingualText("Ekad", "एका."),
        BilingualText("Dwad", "द्वा."),
        BilingualText("Tray", "त्र."),
        BilingualText("Chdr", "चतु."),
        BilingualText("Full/New", "पू/अ")
    )

    val nakshatras = listOf(
        BilingualText("Ashwini", "अश्विनी"),
        BilingualText("Bharani", "भरणी"),
        BilingualText("Krittika", "कृत्तिका"),
        BilingualText("Rohini", "रोहिणी"),
        BilingualText("Mrigashira", "मृगशिरा"),
        BilingualText("Ardra", "आर्द्रा"),
        BilingualText("Punarvasu", "पुनर्वसु"),
        BilingualText("Pushya", "पुष्य"),
        BilingualText("Ashlesha", "आश्लेषा"),
        BilingualText("Magha", "मघा"),
        BilingualText("Purva Phalguni", "पूर्वाफाल्गुनी"),
        BilingualText("Uttara Phalguni", "उत्तराफाल्गुनी"),
        BilingualText("Hasta", "हस्त"),
        BilingualText("Chitra", "चित्रा"),
        BilingualText("Swati", "स्वाति"),
        BilingualText("Vishakha", "विशाखा"),
        BilingualText("Anuradha", "अनुराधा"),
        BilingualText("Jyeshtha", "ज्येष्ठा"),
        BilingualText("Mula", "मूल"),
        BilingualText("Purva Ashadha", "पूर्वाषाढ़ा"),
        BilingualText("Uttara Ashadha", "उत्तराषाढ़ा"),
        BilingualText("Shravana", "श्रवण"),
        BilingualText("Dhanishta", "धनिष्ठा"),
        BilingualText("Shatabhisha", "शतभिषा"),
        BilingualText("Purva Bhadrapada", "पूर्वभाद्रपद"),
        BilingualText("Uttara Bhadrapada", "उत्तरभाद्रपद"),
        BilingualText("Revati", "रेवती")
    )

    val nakshatraLords = listOf(
        BilingualText("Ketu", "केतु"),
        BilingualText("Shukra (Venus)", "शुक्र"),
        BilingualText("Surya (Sun)", "सूर्य"),
        BilingualText("Chandra (Moon)", "चन्द्र"),
        BilingualText("Mangal (Mars)", "मंगल"),
        BilingualText("Rahu", "राहु"),
        BilingualText("Guru (Jupiter)", "गुरु"),
        BilingualText("Shani (Saturn)", "शनि"),
        BilingualText("Budha (Mercury)", "बुध")
    )

    val yogas = listOf(
        BilingualText("Vishkambha", "विष्कुम्भ"),
        BilingualText("Priti", "प्रीति"),
        BilingualText("Ayushman", "आयुष्मान्"),
        BilingualText("Saubhagya", "सौभाग्य"),
        BilingualText("Shobhana", "शोभन"),
        BilingualText("Atiganda", "अतिगण्ड"),
        BilingualText("Sukarma", "सुकर्मा"),
        BilingualText("Dhriti", "धृति"),
        BilingualText("Shula", "शूल"),
        BilingualText("Ganda", "गण्ड"),
        BilingualText("Vriddhi", "वृद्धि"),
        BilingualText("Dhruva", "ध्रुव"),
        BilingualText("Vyaghata", "व्याघात"),
        BilingualText("Harshana", "हर्षण"),
        BilingualText("Vajra", "वज्र"),
        BilingualText("Siddhi", "सिद्धि"),
        BilingualText("Vyatipata", "व्यतीपात"),
        BilingualText("Variyana", "वरीयान्"),
        BilingualText("Parigha", "परिघ"),
        BilingualText("Shiva", "शिव"),
        BilingualText("Siddha", "सिद्ध"),
        BilingualText("Sadhya", "साध्य"),
        BilingualText("Shubha", "शुभ"),
        BilingualText("Shukla", "शुक्ल"),
        BilingualText("Brahma", "ब्रह्म"),
        BilingualText("Indra", "इन्द्र"),
        BilingualText("Vaidhriti", "वैधृति")
    )

    val movableKaranas = listOf(
        BilingualText("Bava", "बव"),
        BilingualText("Balava", "बालव"),
        BilingualText("Kaulava", "कौलव"),
        BilingualText("Taitila", "तैतिल"),
        BilingualText("Gara", "गर"),
        BilingualText("Vanija", "वणिज"),
        BilingualText("Vishti (Bhadra)", "विष्टि (भद्रा)")
    )

    val fixedKaranas = mapOf(
        0 to BilingualText("Kimstughna", "किंस्तुघ्न"),
        57 to BilingualText("Shakuni", "शकुनि"),
        58 to BilingualText("Chatushpada", "चतुष्पद"),
        59 to BilingualText("Naga", "नाग")
    )

    val maasNames = listOf(
        BilingualText("Chaitra", "चैत्र"),
        BilingualText("Vaishakha", "वैशाख"),
        BilingualText("Jyeshtha", "ज्येष्ठ"),
        BilingualText("Ashadha", "आषाढ़"),
        BilingualText("Shravana", "श्रावण"),
        BilingualText("Bhadrapada", "भाद्रपद"),
        BilingualText("Ashwin", "आश्विन"),
        BilingualText("Kartika", "कार्तिक"),
        BilingualText("Margashirsha", "मार्गशीर्ष"),
        BilingualText("Pausha", "पौष"),
        BilingualText("Magha", "माघ"),
        BilingualText("Phalguna", "फाल्गुन")
    )

    val rashis = listOf(
        BilingualText("Mesha (Aries)", "मेष"),
        BilingualText("Vrishabha (Taurus)", "वृषभ"),
        BilingualText("Mithuna (Gemini)", "मिथुन"),
        BilingualText("Karka (Cancer)", "कर्क"),
        BilingualText("Simha (Leo)", "सिंह"),
        BilingualText("Kanya (Virgo)", "कन्या"),
        BilingualText("Tula (Libra)", "तुला"),
        BilingualText("Vrishchika (Scorpio)", "वृश्चिक"),
        BilingualText("Dhanu (Sagittarius)", "धनु"),
        BilingualText("Makara (Capricorn)", "मकर"),
        BilingualText("Kumbha (Aquarius)", "कुम्भ"),
        BilingualText("Meena (Pisces)", "मीन")
    )

    val ritus = listOf(
        BilingualText("Vasant (Spring)", "वसन्त ऋतु"),
        BilingualText("Grishma (Summer)", "ग्रीष्म ऋतु"),
        BilingualText("Varsha (Monsoon)", "वर्षा ऋतु"),
        BilingualText("Sharad (Autumn)", "शरद ऋतु"),
        BilingualText("Hemanta (Pre-Winter)", "हेमन्त ऋतु"),
        BilingualText("Shishira (Winter)", "शिशिर ऋतु")
    )

    val shuklaEkadashiNames = listOf(
        BilingualText("Kamada Ekadashi", "कामदा एकादशी"),
        BilingualText("Mohini Ekadashi", "मोहिनी एकादशी"),
        BilingualText("Nirjala Ekadashi", "निर्जला एकादशी"),
        BilingualText("Devshayani Ekadashi", "देवशयनी एकादशी"),
        BilingualText("Shravana Putrada Ekadashi", "श्रावण पुत्रदा एकादशी"),
        BilingualText("Parivartini Ekadashi", "परिवर्तिनी एकादशी"),
        BilingualText("Papankusha Ekadashi", "पापांकुशा एकादशी"),
        BilingualText("Devutthana Ekadashi", "देवोत्थान एकादशी"),
        BilingualText("Mokshada Ekadashi", "मोक्षदा एकादशी"),
        BilingualText("Pausha Putrada Ekadashi", "पौष पुत्रदा एकादशी"),
        BilingualText("Jaya Ekadashi", "जया एकादशी"),
        BilingualText("Amalaki Ekadashi", "आमलकी एकादशी")
    )

    val krishnaEkadashiNames = listOf(
        BilingualText("Papmochani Ekadashi", "पापमोचनी एकादशी"),
        BilingualText("Varuthini Ekadashi", "वरूथिनी एकादशी"),
        BilingualText("Apara Ekadashi", "अपरा एकादशी"),
        BilingualText("Yogini Ekadashi", "योगिनी एकादशी"),
        BilingualText("Kamika Ekadashi", "कामिका एकादशी"),
        BilingualText("Aja Ekadashi", "अजा एकादशी"),
        BilingualText("Indira Ekadashi", "इन्दिरा एकादशी"),
        BilingualText("Rama Ekadashi", "रमा एकादशी"),
        BilingualText("Utpanna Ekadashi", "उत्पन्ना एकादशी"),
        BilingualText("Saphala Ekadashi", "सफला एकादशी"),
        BilingualText("Shattila Ekadashi", "षटतिला एकादशी"),
        BilingualText("Vijaya Ekadashi", "विजया एकादशी")
    )

    val cities = listOf(
        CityLocation("varanasi", BilingualText("Varanasi", "वाराणसी"), BilingualText("Uttar Pradesh, India", "उत्तर प्रदेश, भारत"), 25.3176, 82.9739, "Asia/Kolkata"),
        CityLocation("delhi", BilingualText("New Delhi", "नई दिल्ली"), BilingualText("Delhi NCR, India", "दिल्ली, भारत"), 28.6139, 77.2090, "Asia/Kolkata"),
        CityLocation("mumbai", BilingualText("Mumbai", "मुम्बई"), BilingualText("Maharashtra, India", "महाराष्ट्र, भारत"), 19.0760, 72.8777, "Asia/Kolkata"),
        CityLocation("ayodhya", BilingualText("Ayodhya", "अयोध्या"), BilingualText("Uttar Pradesh, India", "उत्तर प्रदेश, भारत"), 26.7922, 82.1998, "Asia/Kolkata"),
        CityLocation("ujjain", BilingualText("Ujjain", "उज्जैन"), BilingualText("Madhya Pradesh, India", "मध्य प्रदेश, भारत"), 23.1765, 75.7885, "Asia/Kolkata"),
        CityLocation("jaipur", BilingualText("Jaipur", "जयपुर"), BilingualText("Rajasthan, India", "राजस्थान, भारत"), 26.9124, 75.7873, "Asia/Kolkata"),
        CityLocation("bengaluru", BilingualText("Bengaluru", "बेंगलुरु"), BilingualText("Karnataka, India", "कर्नाटक, भारत"), 12.9716, 77.5946, "Asia/Kolkata"),
        CityLocation("chennai", BilingualText("Chennai", "चेन्नई"), BilingualText("Tamil Nadu, India", "तमिलनाडु, भारत"), 13.0827, 80.2707, "Asia/Kolkata"),
        CityLocation("kolkata", BilingualText("Kolkata", "कोलकाता"), BilingualText("West Bengal, India", "पश्चिम बंगाल, भारत"), 22.5726, 88.3639, "Asia/Kolkata"),
        CityLocation("haridwar", BilingualText("Haridwar", "हरिद्वार"), BilingualText("Uttarakhand, India", "उत्तराखंड, भारत"), 29.9457, 78.1642, "Asia/Kolkata"),
        CityLocation("ahmedabad", BilingualText("Ahmedabad", "अहमदाबाद"), BilingualText("Gujarat, India", "गुजरात, भारत"), 23.0225, 72.5714, "Asia/Kolkata"),
        CityLocation("tirupati", BilingualText("Tirupati", "तिरुपति"), BilingualText("Andhra Pradesh, India", "आंध्र प्रदेश, भारत"), 13.6288, 79.4192, "Asia/Kolkata"),
        CityLocation("kathmandu", BilingualText("Kathmandu", "काठमांडू"), BilingualText("Nepal", "नेपाल"), 27.7172, 85.3240, "Asia/Kathmandu"),
        CityLocation("london", BilingualText("London", "लंदन"), BilingualText("United Kingdom", "यूनाइटेड किंगडम"), 51.5074, -0.1278, "Europe/London"),
        CityLocation("new_york", BilingualText("New York", "न्यूयॉर्क"), BilingualText("USA", "अमेरिका"), 40.7128, -74.0060, "America/New_York"),
        CityLocation("sydney", BilingualText("Sydney", "सिडनी"), BilingualText("Australia", "ऑस्ट्रेलिया"), -33.8688, 151.2093, "Australia/Sydney")
    )
}
