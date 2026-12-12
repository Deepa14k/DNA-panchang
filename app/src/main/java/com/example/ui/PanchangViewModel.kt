package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesRepository
import com.example.domain.jyotish.KundaliEngine
import com.example.domain.model.*
import com.example.domain.panchang.FestivalEngine
import com.example.domain.panchang.HinduNames
import com.example.domain.panchang.PanchangCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone

data class PanchangUiState(
    val isLoading: Boolean = true,
    val selectedDate: CalendarDate = CalendarDate.today(),
    val todayDate: CalendarDate = CalendarDate.today(),
    val selectedCity: CityLocation = HinduNames.cities[1],
    val tradition: CalendarTradition = CalendarTradition.PURNIMANTA,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val panchangDay: PanchangDay? = null,
    val calendarYear: Int = CalendarDate.today().year,
    val calendarMonth: Int = CalendarDate.today().month,
    val monthCells: List<CalendarDayCell> = emptyList(),
    val calendarSelectedDate: CalendarDate = CalendarDate.today(),
    val calendarSelectedPanchang: PanchangDay? = null,
    val festivalsYear: Int = CalendarDate.today().year,
    val selectedFestivalCategory: FestivalCategory? = null,
    val festivalSearchQuery: String = "",
    val allYearFestivals: List<FestivalEvent> = emptyList(),
    val filteredFestivals: List<FestivalEvent> = emptyList(),
    val currentMinutesInCity: Int = 720,
    val isDayChoghadiyaSelected: Boolean = true,
    val isKundaliMilanMode: Boolean = false,
    val selfBirthDetails: BirthDetails = BirthDetails(
        name = "Aarav Sharma",
        date = CalendarDate(1996, 8, 15),
        hour24 = 8,
        minute = 30,
        city = HinduNames.cities[1]
    ),
    val groomBirthDetails: BirthDetails = BirthDetails(
        name = "Var (Groom)",
        date = CalendarDate(1996, 8, 15),
        hour24 = 8,
        minute = 30,
        city = HinduNames.cities[1]
    ),
    val brideBirthDetails: BirthDetails = BirthDetails(
        name = "Vadhu (Bride)",
        date = CalendarDate(1998, 4, 22),
        hour24 = 14,
        minute = 15,
        city = HinduNames.cities[0]
    ),
    val selfKundali: JanamKundali? = null,
    val kundaliMilanResult: KundaliMilanResult? = null
)

class PanchangViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)

    private val _selectedDate = MutableStateFlow(CalendarDate.today())
    private val _calendarMonthYear = MutableStateFlow(CalendarDate.today().let { it.year to it.month })
    private val _calendarSelectedDate = MutableStateFlow(CalendarDate.today())
    private val _festivalsYear = MutableStateFlow(CalendarDate.today().year)
    private val _festivalCategory = MutableStateFlow<FestivalCategory?>(null)
    private val _festivalQuery = MutableStateFlow("")
    private val _selfBirthDetails = MutableStateFlow(
        BirthDetails("Aarav Sharma", CalendarDate(1996, 8, 15), 8, 30, HinduNames.cities[1])
    )
    private val _groomBirthDetails = MutableStateFlow(
        BirthDetails("Var (Groom)", CalendarDate(1996, 8, 15), 8, 30, HinduNames.cities[1])
    )
    private val _brideBirthDetails = MutableStateFlow(
        BirthDetails("Vadhu (Bride)", CalendarDate(1998, 4, 22), 14, 15, HinduNames.cities[0])
    )

    private val _uiState = MutableStateFlow(PanchangUiState())
    val uiState: StateFlow<PanchangUiState> = _uiState.asStateFlow()

    init {
        val cityAndTraditionFlow = prefsRepo.preferencesFlow.map { prefs ->
            val city = HinduNames.cities.firstOrNull { it.id == prefs.cityId } ?: HinduNames.cities[1]
            Triple(city, prefs.tradition, prefs.language)
        }.distinctUntilChanged()

        // 1. Immediate UI preference sync (zero astronomy cost)
        viewModelScope.launch {
            cityAndTraditionFlow.collectLatest { (city, tradition, language) ->
                val todayInCity = CalendarDate.today(city.timeZoneId)
                val currentMinutes = currentMinutesForZone(city.timeZoneId)
                _uiState.update {
                    it.copy(
                        selectedCity = city,
                        tradition = tradition,
                        language = language,
                        todayDate = todayInCity,
                        currentMinutesInCity = currentMinutes
                    )
                }
            }
        }

        // 2. Daily Panchang slice (only recomputes on date/city/tradition change)
        viewModelScope.launch {
            combine(
                cityAndTraditionFlow.map { it.first to it.second }.distinctUntilChanged(),
                _selectedDate
            ) { (city, tradition), selDate ->
                Triple(city, tradition, selDate)
            }.collectLatest { (city, tradition, selDate) ->
                val dayP = withContext(Dispatchers.Default) {
                    val festMap = FestivalEngine.getFestivalsMapForYearRange(selDate.year, city, tradition)
                    PanchangCalculator.calculateDay(
                        date = selDate,
                        city = city,
                        tradition = tradition,
                        festivalsForDate = festMap[selDate].orEmpty()
                    )
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        selectedDate = selDate,
                        panchangDay = dayP
                    )
                }
            }
        }

        // 3. Monthly Calendar grid slice (only recomputes on month/selected cell/city/tradition)
        viewModelScope.launch {
            combine(
                cityAndTraditionFlow.map { it.first to it.second }.distinctUntilChanged(),
                _calendarMonthYear,
                _calendarSelectedDate
            ) { (city, tradition), calMY, calSelDate ->
                Quad(city, tradition, calMY, calSelDate)
            }.collectLatest { (city, tradition, calMY, calSelDate) ->
                val (cells, calSelP) = withContext(Dispatchers.Default) {
                    val festMap = FestivalEngine.getFestivalsMapForYearRange(calMY.first, city, tradition)
                    val grid = PanchangCalculator.calculateMonthGrid(
                        year = calMY.first,
                        month = calMY.second,
                        city = city,
                        festivalsByDate = festMap
                    )
                    val selDay = PanchangCalculator.calculateDay(
                        date = calSelDate,
                        city = city,
                        tradition = tradition,
                        festivalsForDate = festMap[calSelDate].orEmpty()
                    )
                    grid to selDay
                }
                _uiState.update {
                    it.copy(
                        calendarYear = calMY.first,
                        calendarMonth = calMY.second,
                        monthCells = cells,
                        calendarSelectedDate = calSelDate,
                        calendarSelectedPanchang = calSelP
                    )
                }
            }
        }

        // 4. Yearly Festivals slice (only recomputes year list on year/city/tradition; filters instantaneously)
        val yearFestivalsFlow = combine(
            cityAndTraditionFlow.map { it.first to it.second }.distinctUntilChanged(),
            _festivalsYear
        ) { (city, tradition), year ->
            Triple(city, tradition, year)
        }.mapLatest { (city, tradition, year) ->
            val list = withContext(Dispatchers.Default) {
                FestivalEngine.getFestivalsForYear(year, city, tradition)
            }
            year to list
        }

        viewModelScope.launch {
            combine(
                yearFestivalsFlow,
                _festivalCategory,
                _festivalQuery
            ) { (year, allEvents), category, query ->
                val q = query.trim().lowercase()
                val filtered = if (category == null && q.isEmpty()) {
                    allEvents
                } else {
                    allEvents.filter { ev ->
                        val catMatch = category == null || ev.category == category
                        val queryMatch = q.isEmpty() ||
                            ev.title.en.lowercase().contains(q) ||
                            ev.title.hi.lowercase().contains(q) ||
                            ev.tithiSubtitle.en.lowercase().contains(q) ||
                            ev.tithiSubtitle.hi.lowercase().contains(q)
                        catMatch && queryMatch
                    }
                }
                FestBundle(year, category, query, allEvents, filtered)
            }.collectLatest { bundle ->
                _uiState.update {
                    it.copy(
                        festivalsYear = bundle.year,
                        selectedFestivalCategory = bundle.category,
                        festivalSearchQuery = bundle.query,
                        allYearFestivals = bundle.allEvents,
                        filteredFestivals = bundle.filtered
                    )
                }
            }
        }

        // 5. Self Janam Kundali slice (skips planetary math if only name changed)
        viewModelScope.launch {
            var lastAstroKey: AstroKey? = null
            var lastKundali: JanamKundali? = null

            _selfBirthDetails.collectLatest { details ->
                val key = AstroKey(details.date, details.hour24, details.minute, details.city.id)
                val kundali = if (key == lastAstroKey && lastKundali != null) {
                    lastKundali!!.copy(birthDetails = details)
                } else {
                    withContext(Dispatchers.Default) {
                        KundaliEngine.generateKundali(details)
                    }.also {
                        lastAstroKey = key
                        lastKundali = it
                    }
                }
                _uiState.update {
                    it.copy(selfBirthDetails = details, selfKundali = kundali)
                }
            }
        }

        // 6. Kundali Milan slice
        viewModelScope.launch {
            var lastMilanKey: Pair<AstroKey, AstroKey>? = null
            var lastMilan: KundaliMilanResult? = null

            combine(_groomBirthDetails, _brideBirthDetails) { g, b -> g to b }
                .collectLatest { (groom, bride) ->
                    val gKey = AstroKey(groom.date, groom.hour24, groom.minute, groom.city.id)
                    val bKey = AstroKey(bride.date, bride.hour24, bride.minute, bride.city.id)
                    val combinedKey = gKey to bKey
                    val milan = if (combinedKey == lastMilanKey && lastMilan != null) {
                        lastMilan!!.copy(
                            groomKundali = lastMilan!!.groomKundali.copy(birthDetails = groom),
                            brideKundali = lastMilan!!.brideKundali.copy(birthDetails = bride)
                        )
                    } else {
                        withContext(Dispatchers.Default) {
                            KundaliEngine.matchKundali(groom, bride)
                        }.also {
                            lastMilanKey = combinedKey
                            lastMilan = it
                        }
                    }
                    _uiState.update {
                        it.copy(
                            groomBirthDetails = groom,
                            brideBirthDetails = bride,
                            kundaliMilanResult = milan
                        )
                    }
                }
        }
    }

    fun selectDate(date: CalendarDate) {
        _selectedDate.value = date
        _calendarMonthYear.value = date.year to date.month
        _calendarSelectedDate.value = date
    }

    fun jumpToToday() {
        val today = CalendarDate.today(_uiState.value.selectedCity.timeZoneId)
        selectDate(today)
    }

    fun stepDay(delta: Int) {
        selectDate(_selectedDate.value.plusDays(delta))
    }

    fun stepCalendarMonth(deltaMonths: Int) {
        val (y, m) = _calendarMonthYear.value
        val shifted = CalendarDate(y, m, 1).plusMonths(deltaMonths)
        _calendarMonthYear.value = shifted.year to shifted.month
        _calendarSelectedDate.value = shifted
    }

    fun selectCalendarCellDate(date: CalendarDate) {
        _calendarSelectedDate.value = date
        if (date.year != _calendarMonthYear.value.first || date.month != _calendarMonthYear.value.second) {
            _calendarMonthYear.value = date.year to date.month
        }
    }

    fun openCalendarSelectionInToday() {
        _selectedDate.value = _calendarSelectedDate.value
    }

    fun setFestivalCategory(category: FestivalCategory?) {
        _festivalCategory.value = category
    }

    fun setFestivalSearchQuery(query: String) {
        _festivalQuery.value = query
    }

    fun stepFestivalsYear(delta: Int) {
        _festivalsYear.value = (_festivalsYear.value + delta).coerceIn(1950, 2100)
    }

    fun setChoghadiyaDayMode(isDay: Boolean) {
        _uiState.update { it.copy(isDayChoghadiyaSelected = isDay) }
    }

    fun setKundaliMilanMode(isMilan: Boolean) {
        _uiState.update { it.copy(isKundaliMilanMode = isMilan) }
    }

    fun updateSelfBirth(details: BirthDetails) {
        _selfBirthDetails.value = details
    }

    fun updateGroomBirth(details: BirthDetails) {
        _groomBirthDetails.value = details
    }

    fun updateBrideBirth(details: BirthDetails) {
        _brideBirthDetails.value = details
    }

    fun selectCity(cityId: String) {
        viewModelScope.launch { prefsRepo.setCityId(cityId) }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
        viewModelScope.launch { prefsRepo.setLanguage(next) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setTradition(tradition: CalendarTradition) {
        viewModelScope.launch { prefsRepo.setTradition(tradition) }
    }

    private fun currentMinutesForZone(timeZoneId: String): Int {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    private data class AstroKey(val date: CalendarDate, val hour: Int, val min: Int, val cityId: String)
    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
    private data class FestBundle(
        val year: Int,
        val category: FestivalCategory?,
        val query: String,
        val allEvents: List<FestivalEvent>,
        val filtered: List<FestivalEvent>
    )
}
