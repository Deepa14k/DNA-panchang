package com.example

import com.example.domain.model.CalendarDate
import com.example.domain.model.CalendarTradition
import com.example.domain.model.Paksha
import com.example.domain.panchang.FestivalEngine
import com.example.domain.panchang.HinduNames
import com.example.domain.panchang.PanchangCalculator
import org.junit.Assert.*
import org.junit.Test

class PanchangEngineTest {

    private val delhi = HinduNames.cities.first { it.id == "delhi" }

    @Test
    fun panchangDay_dec3_2026_hasValidSamvatAndTraditions() {
        val date = CalendarDate(2026, 12, 3)
        val purnimanta = PanchangCalculator.calculateDay(date, delhi, CalendarTradition.PURNIMANTA)
        val amanta = PanchangCalculator.calculateDay(date, delhi, CalendarTradition.AMANTA)

        assertEquals(2083, purnimanta.vikramSamvat)
        assertEquals(1948, purnimanta.shakaSamvat)
        assertEquals(Paksha.KRISHNA, purnimanta.tithi.paksha)
        assertEquals("Margashirsha", purnimanta.maas.en)
        assertEquals("Kartika", amanta.maas.en)
        assertEquals(8, purnimanta.dayChoghadiya.size)
        assertEquals(8, purnimanta.nightChoghadiya.size)
        assertTrue(purnimanta.sunriseMinutes in 360..460)
        assertTrue(purnimanta.sunsetMinutes in 1000..1120)
    }

    @Test
    fun festivals2026_detectsMajorHinduFestivalsAccurately() {
        val festivals = FestivalEngine.getFestivalsForYear(2026, delhi, CalendarTradition.PURNIMANTA)

        val makar = festivals.firstOrNull { it.id.startsWith("makar_sankranti") }
        val holi = festivals.firstOrNull { it.id.startsWith("holi_") }
        val diwali = festivals.firstOrNull { it.id.startsWith("diwali_") }
        val ekadashis = festivals.filter { it.id.startsWith("ekadashi_") }

        assertNotNull("Makar Sankranti should exist in 2026", makar)
        assertEquals(1, makar!!.date.month)
        assertTrue(makar.date.day in 14..15)

        assertNotNull("Holi should exist in 2026", holi)
        assertEquals(3, holi!!.date.month)
        assertTrue(holi.date.day in 3..5)

        assertNotNull("Diwali should exist in 2026", diwali)
        assertEquals(11, diwali!!.date.month)
        assertTrue(diwali.date.day in 7..9)

        assertTrue("Expected at least 22 Ekadashis in a year", ekadashis.size >= 22)
    }

    @Test
    fun monthGrid_returnsValid35Or42Cells() {
        val fMap = FestivalEngine.getFestivalsMapForYearRange(2026, delhi, CalendarTradition.PURNIMANTA)
        val cells = PanchangCalculator.calculateMonthGrid(2026, 12, delhi, fMap)
        assertTrue(cells.size == 35 || cells.size == 42)
        assertEquals(31, cells.count { it.isCurrentMonth })
    }

    @Test
    fun janamKundali_computesLagnaAndAllNavagrahas() {
        val details = com.example.domain.model.BirthDetails(
            name = "Test Native",
            date = CalendarDate(1996, 8, 15),
            hour24 = 8,
            minute = 30,
            city = delhi
        )
        val kundali = com.example.domain.jyotish.KundaliEngine.generateKundali(details)
        assertEquals(10, kundali.positions.size) // Lagna + 9 Grahas
        assertTrue(kundali.lagnaRashiIndex in 0..11)
        assertTrue(kundali.janmaPada in 1..4)
        kundali.positions.forEach { pos ->
            assertTrue(pos.houseNumber in 1..12)
            assertTrue(pos.rashiIndex in 0..11)
            assertTrue(pos.nakshatraIndex in 0..26)
        }
    }

    @Test
    fun kundaliMilan_computesValidAshtakoot36PointScore() {
        val groom = com.example.domain.model.BirthDetails(
            name = "Groom",
            date = CalendarDate(1996, 8, 15),
            hour24 = 8,
            minute = 30,
            city = delhi
        )
        val bride = com.example.domain.model.BirthDetails(
            name = "Bride",
            date = CalendarDate(1998, 4, 22),
            hour24 = 14,
            minute = 15,
            city = HinduNames.cities[0]
        )
        val milan = com.example.domain.jyotish.KundaliEngine.matchKundali(groom, bride)
        assertEquals(8, milan.koots.size)
        assertEquals(36.0, milan.maxScore, 0.01)
        assertTrue(milan.totalScore in 0.0..36.0)
        assertEquals(36.0, milan.koots.sumOf { it.maximum }, 0.01)
    }
}
