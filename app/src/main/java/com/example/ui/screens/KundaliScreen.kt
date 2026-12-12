package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.*
import com.example.domain.panchang.HinduNames
import com.example.ui.PanchangUiState
import com.example.ui.components.CityPickerSheet
import com.example.ui.components.DateFormatter
import com.example.ui.components.PanchangDatePickerDialog
import kotlin.math.roundToInt

private enum class ActiveTarget { SELF, GROOM, BRIDE }

@Composable
fun KundaliScreen(
    uiState: PanchangUiState,
    onSetMilanMode: (Boolean) -> Unit,
    onUpdateSelfBirth: (BirthDetails) -> Unit,
    onUpdateGroomBirth: (BirthDetails) -> Unit,
    onUpdateBrideBirth: (BirthDetails) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.language
    var pickerTarget by remember { mutableStateOf<ActiveTarget?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showCityPicker by remember { mutableStateOf(false) }

    fun getDetailsFor(target: ActiveTarget): BirthDetails = when (target) {
        ActiveTarget.SELF -> uiState.selfBirthDetails
        ActiveTarget.GROOM -> uiState.groomBirthDetails
        ActiveTarget.BRIDE -> uiState.brideBirthDetails
    }

    fun updateDetailsFor(target: ActiveTarget, details: BirthDetails) {
        when (target) {
            ActiveTarget.SELF -> onUpdateSelfBirth(details)
            ActiveTarget.GROOM -> onUpdateGroomBirth(details)
            ActiveTarget.BRIDE -> onUpdateBrideBirth(details)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Mode Switcher (Janam Patra vs Kundali Milan)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = !uiState.isKundaliMilanMode,
                    onClick = { onSetMilanMode(false) },
                    leadingIcon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = {
                        Text(if (lang == AppLanguage.HINDI) "जन्म पत्रिका" else "Janam Patra")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tab_janam_patra")
                )
                FilterChip(
                    selected = uiState.isKundaliMilanMode,
                    onClick = { onSetMilanMode(true) },
                    leadingIcon = { Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = {
                        Text(if (lang == AppLanguage.HINDI) "कुण्डली मिलान" else "Kundali Milan")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tab_kundali_milan")
                )
            }
        }

        if (!uiState.isKundaliMilanMode) {
            // --- JANAM PATRA VIEW ---
            item {
                BirthInputCard(
                    title = if (lang == AppLanguage.HINDI) "जन्म विवरण (Janam Details)" else "Birth Details",
                    details = uiState.selfBirthDetails,
                    language = lang,
                    showNameField = true,
                    onNameChange = { name -> onUpdateSelfBirth(uiState.selfBirthDetails.copy(name = name)) },
                    onPickDate = {
                        pickerTarget = ActiveTarget.SELF
                        showDatePicker = true
                    },
                    onPickTime = {
                        pickerTarget = ActiveTarget.SELF
                        showTimePicker = true
                    },
                    onPickCity = {
                        pickerTarget = ActiveTarget.SELF
                        showCityPicker = true
                    }
                )
            }

            uiState.selfKundali?.let { kundali ->
                // Avakahada Highlights
                item {
                    AvakahadaCard(kundali = kundali, language = lang)
                }

                // North Indian Diamond Lagna Chart
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (lang == AppLanguage.HINDI) "लग्न कुण्डली (उत्तर भारतीय चक्र)" else "Lagna Kundali (North Indian Chart)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            NorthIndianKundaliCanvas(
                                kundali = kundali,
                                language = lang
                            )
                        }
                    }
                }

                // Planetary Degrees Table
                item {
                    GrahaTableCard(kundali = kundali, language = lang)
                }
            }
        } else {
            // --- KUNDALI MILAN (36-GUN) VIEW ---
            item {
                BirthInputCard(
                    title = if (lang == AppLanguage.HINDI) "वर का विवरण (Groom)" else "Var (Groom) Birth Details",
                    details = uiState.groomBirthDetails,
                    language = lang,
                    showNameField = true,
                    onNameChange = { name -> onUpdateGroomBirth(uiState.groomBirthDetails.copy(name = name)) },
                    onPickDate = {
                        pickerTarget = ActiveTarget.GROOM
                        showDatePicker = true
                    },
                    onPickTime = {
                        pickerTarget = ActiveTarget.GROOM
                        showTimePicker = true
                    },
                    onPickCity = {
                        pickerTarget = ActiveTarget.GROOM
                        showCityPicker = true
                    }
                )
            }

            item {
                BirthInputCard(
                    title = if (lang == AppLanguage.HINDI) "वधू का विवरण (Bride)" else "Vadhu (Bride) Birth Details",
                    details = uiState.brideBirthDetails,
                    language = lang,
                    showNameField = true,
                    onNameChange = { name -> onUpdateBrideBirth(uiState.brideBirthDetails.copy(name = name)) },
                    onPickDate = {
                        pickerTarget = ActiveTarget.BRIDE
                        showDatePicker = true
                    },
                    onPickTime = {
                        pickerTarget = ActiveTarget.BRIDE
                        showTimePicker = true
                    },
                    onPickCity = {
                        pickerTarget = ActiveTarget.BRIDE
                        showCityPicker = true
                    }
                )
            }

            uiState.kundaliMilanResult?.let { milan ->
                item {
                    MilanScoreSummaryCard(milan = milan, language = lang)
                }

                item {
                    AshtakootBreakdownCard(milan = milan, language = lang)
                }
            }
        }
    }

    // Dialogs & Sheets
    val active = pickerTarget
    if (showDatePicker && active != null) {
        val current = getDetailsFor(active)
        PanchangDatePickerDialog(
            initialDate = current.date,
            onDateSelected = { newDate ->
                updateDetailsFor(active, current.copy(date = newDate))
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showTimePicker && active != null) {
        val current = getDetailsFor(active)
        BirthTimePickerDialog(
            initialHour = current.hour24,
            initialMinute = current.minute,
            language = lang,
            onTimeSelected = { h, m ->
                updateDetailsFor(active, current.copy(hour24 = h, minute = m))
            },
            onDismiss = { showTimePicker = false }
        )
    }

    if (showCityPicker && active != null) {
        val current = getDetailsFor(active)
        CityPickerSheet(
            selectedCity = current.city,
            language = lang,
            onSelectCity = { cityId ->
                val city = HinduNames.cities.firstOrNull { it.id == cityId } ?: current.city
                updateDetailsFor(active, current.copy(city = city))
            },
            onDismiss = { showCityPicker = false }
        )
    }
}

@Composable
private fun BirthInputCard(
    title: String,
    details: BirthDetails,
    language: AppLanguage,
    showNameField: Boolean,
    onNameChange: (String) -> Unit,
    onPickDate: () -> Unit,
    onPickTime: () -> Unit,
    onPickCity: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (showNameField) {
                OutlinedTextField(
                    value = details.name,
                    onValueChange = onNameChange,
                    label = { Text(if (language == AppLanguage.HINDI) "नाम" else "Name") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectorPill(
                    icon = Icons.Filled.CalendarToday,
                    label = if (language == AppLanguage.HINDI) "जन्म तिथि" else "Date",
                    value = DateFormatter.formatShortGregorian(details.date, language) + " ${details.date.year}",
                    onClick = onPickDate,
                    modifier = Modifier.weight(1.1f)
                )
                SelectorPill(
                    icon = Icons.Filled.AccessTime,
                    label = if (language == AppLanguage.HINDI) "समय" else "Time",
                    value = formatTime24to12(details.hour24, details.minute),
                    onClick = onPickTime,
                    modifier = Modifier.weight(0.9f)
                )
            }

            SelectorPill(
                icon = Icons.Filled.LocationOn,
                label = if (language == AppLanguage.HINDI) "जन्म स्थान" else "Birth Place",
                value = "${details.city.name.get(language)} (${details.city.region.get(language)})",
                onClick = onPickCity,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SelectorPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AvakahadaCard(
    kundali: JanamKundali,
    language: AppLanguage
) {
    val lagnaRashi = HinduNames.rashis[kundali.lagnaRashiIndex]
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (language == AppLanguage.HINDI) "अवकहड़ा चक्र" else "Janam Patra Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = kundali.birthDetails.name.ifBlank { if (language == AppLanguage.HINDI) "जातक" else "Native" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = if (kundali.isManglik) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (kundali.isManglik) {
                            if (language == AppLanguage.HINDI) "मांगलिक (भाव ${kundali.mangalHouse})" else "Manglik (House ${kundali.mangalHouse})"
                        } else {
                            if (language == AppLanguage.HINDI) "अमांगलिक" else "Non-Manglik"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (kundali.isManglik) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniStat(if (language == AppLanguage.HINDI) "लग्न" else "Lagna", lagnaRashi.get(language), Modifier.weight(1f))
                MiniStat(if (language == AppLanguage.HINDI) "जन्म राशि" else "Janma Rashi", kundali.janmaRashi.get(language), Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniStat(
                    if (language == AppLanguage.HINDI) "नक्षत्र / चरण" else "Nakshatra / Pada",
                    "${kundali.janmaNakshatra.get(language)} (${kundali.janmaPada})",
                    Modifier.weight(1f)
                )
                MiniStat(if (language == AppLanguage.HINDI) "गण / नाड़ी" else "Gana / Nadi", "${kundali.gana.get(language)} • ${kundali.nadi.get(language)}", Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniStat(if (language == AppLanguage.HINDI) "योनि / वर्ण" else "Yoni / Varna", "${kundali.yoni.get(language)} • ${kundali.varna.get(language)}", Modifier.weight(1f))
                MiniStat(if (language == AppLanguage.HINDI) "पाया" else "Paya", kundali.paya.get(language), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

/**
 * Draws traditional North Indian Diamond Kundali with 12 Bhavas, Rashi numbers, and Graha codes.
 */
@Composable
private fun NorthIndianKundaliCanvas(
    kundali: JanamKundali,
    language: AppLanguage
) {
    val textMeasurer = rememberTextMeasurer()
    val lineColor = MaterialTheme.colorScheme.primary
    val bgColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)
    val rashiTextColor = MaterialTheme.colorScheme.secondary
    val planetTextColor = MaterialTheme.colorScheme.onSurface

    // House center coordinates in normalized [0..1] square for North Indian chart
    // House 1 = top diamond, counter-clockwise 2..12
    val houseCenters = remember {
        listOf(
            Offset(0.50f, 0.25f), // 1: Top Diamond
            Offset(0.25f, 0.10f), // 2: Top-Left Upper Triangle
            Offset(0.10f, 0.25f), // 3: Top-Left Side Triangle
            Offset(0.25f, 0.50f), // 4: Left Diamond
            Offset(0.10f, 0.75f), // 5: Bottom-Left Side Triangle
            Offset(0.25f, 0.90f), // 6: Bottom-Left Lower Triangle
            Offset(0.50f, 0.75f), // 7: Bottom Diamond
            Offset(0.75f, 0.90f), // 8: Bottom-Right Lower Triangle
            Offset(0.90f, 0.75f), // 9: Bottom-Right Side Triangle
            Offset(0.75f, 0.50f), // 10: Right Diamond
            Offset(0.90f, 0.25f), // 11: Top-Right Side Triangle
            Offset(0.75f, 0.10f)  // 12: Top-Right Upper Triangle
        )
    }

    val chartFont = if (language == AppLanguage.HINDI) com.example.ui.theme.HindFontFamily else com.example.ui.theme.JakartaFontFamily
    val houseLayouts = remember(kundali.lagnaRashiIndex, kundali.positions, language, rashiTextColor, planetTextColor, chartFont, textMeasurer) {
        (1..12).map { house ->
            val rashiNum = ((kundali.lagnaRashiIndex + house - 1) % 12) + 1
            val planetsInHouse = kundali.positions
                .filter { it.houseNumber == house && it.graha != Graha.LAGNA }
                .joinToString(" ") { it.graha.shortCode.get(language) }
            val rashiLabel = if (house == 1) "$rashiNum (${Graha.LAGNA.shortCode.get(language)})" else "$rashiNum"
            val rMeasure = textMeasurer.measure(
                text = rashiLabel,
                style = TextStyle(fontFamily = chartFont, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = rashiTextColor)
            )
            val pMeasure = if (planetsInHouse.isNotEmpty()) {
                textMeasurer.measure(
                    text = planetsInHouse,
                    style = TextStyle(fontFamily = chartFont, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = planetTextColor)
                )
            } else {
                null
            }
            rMeasure to pMeasure
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(4.dp)
            .testTag("north_indian_kundali_chart")
    ) {
        val w = size.width
        val h = size.height

        drawRect(color = bgColor, size = size)
        // Outer square
        drawRect(color = lineColor, size = size, style = Stroke(width = 2.dp.toPx()))
        // Diagonals
        drawLine(lineColor, Offset(0f, 0f), Offset(w, h), strokeWidth = 1.5.dp.toPx())
        drawLine(lineColor, Offset(w, 0f), Offset(0f, h), strokeWidth = 1.5.dp.toPx())
        // Inner diamond connecting midpoints
        val top = Offset(w / 2f, 0f)
        val right = Offset(w, h / 2f)
        val bottom = Offset(w / 2f, h)
        val left = Offset(0f, h / 2f)
        drawLine(lineColor, top, right, strokeWidth = 1.5.dp.toPx())
        drawLine(lineColor, right, bottom, strokeWidth = 1.5.dp.toPx())
        drawLine(lineColor, bottom, left, strokeWidth = 1.5.dp.toPx())
        drawLine(lineColor, left, top, strokeWidth = 1.5.dp.toPx())

        houseLayouts.forEachIndexed { idx, (rMeasure, pMeasure) ->
            val center = houseCenters[idx]
            val cx = center.x * w
            val cy = center.y * h

            drawText(
                rMeasure,
                topLeft = Offset(cx - rMeasure.size.width / 2f, cy - rMeasure.size.height - 1.dp.toPx())
            )
            if (pMeasure != null) {
                drawText(
                    pMeasure,
                    topLeft = Offset(cx - pMeasure.size.width / 2f, cy + 2.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun GrahaTableCard(
    kundali: JanamKundali,
    language: AppLanguage
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = if (language == AppLanguage.HINDI) "ग्रह स्थिति तालिका (Navagraha)" else "Planetary Positions (Sidereal Lahiri)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))

            kundali.positions.forEachIndexed { idx, pos ->
                val degInt = pos.degreeInRashi.toInt()
                val minInt = ((pos.degreeInRashi - degInt) * 60.0).roundToInt().coerceIn(0, 59)
                val rashiName = HinduNames.rashis[pos.rashiIndex].get(language).substringBefore(" (")
                val nakName = HinduNames.nakshatras[pos.nakshatraIndex].get(language)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = pos.graha.title.get(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1.1f)
                    )
                    Column(modifier = Modifier.weight(1.2f)) {
                        Text(
                            text = "$rashiName ${degInt}°${String.format("%02d", minInt)}'",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "$nakName (${pos.pada})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (language == AppLanguage.HINDI) "भाव ${pos.houseNumber}" else "H-${pos.houseNumber}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (idx < kundali.positions.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
private fun MilanScoreSummaryCard(
    milan: KundaliMilanResult,
    language: AppLanguage
) {
    val ratio = (milan.totalScore / milan.maxScore).toFloat().coerceIn(0f, 1f)
    val gaugeColor = when {
        milan.totalScore >= 26.0 -> MaterialTheme.colorScheme.tertiary
        milan.totalScore >= 18.0 -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.error
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (language == AppLanguage.HINDI) "अष्टकूट गुण मिलान परिणाम" else "Ashtakoot Gun Milan Score",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier.size(148.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 14.dp.toPx()
                    val pad = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = trackColor,
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = gaugeColor,
                        startAngle = 140f,
                        sweepAngle = 260f * ratio,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatScore(milan.totalScore),
                        style = MaterialTheme.typography.displayLarge,
                        color = gaugeColor
                    )
                    Text(
                        text = "/ 36 ${if (language == AppLanguage.HINDI) "गुण" else "Gunas"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = milan.verdictTitle.get(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = gaugeColor,
                textAlign = TextAlign.Center
            )
            Text(
                text = milan.verdictDetail.get(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Surface(
                color = if (milan.isMangalCompatible) MaterialTheme.colorScheme.tertiaryContainer
                else MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = milan.mangalStatus.get(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (milan.isMangalCompatible) MaterialTheme.colorScheme.onTertiaryContainer
                    else MaterialTheme.colorScheme.onErrorContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun AshtakootBreakdownCard(
    milan: KundaliMilanResult,
    language: AppLanguage
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (language == AppLanguage.HINDI) "अष्टकूट विवरण (8 Koot)" else "8-Koot Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            milan.koots.forEachIndexed { idx, koot ->
                val progress = (koot.obtained / koot.maximum).toFloat().coerceIn(0f, 1f)
                val barColor = when {
                    progress >= 0.7f -> MaterialTheme.colorScheme.tertiary
                    progress >= 0.4f -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.error
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = koot.name.get(language),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${koot.groomValue.get(language)}  ×  ${koot.brideValue.get(language)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = barColor.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${formatScore(koot.obtained)} / ${formatScore(koot.maximum)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = barColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        color = barColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }

                if (idx < milan.koots.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    language: AppLanguage,
    onTimeSelected: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (language == AppLanguage.HINDI) "जन्म समय चुनें" else "Select Birth Time") },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(onClick = {
                onTimeSelected(state.hour, state.minute)
                onDismiss()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (language == AppLanguage.HINDI) "रद्द करें" else "Cancel")
            }
        }
    )
}

private fun formatScore(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else String.format("%.1f", value)
}

private fun formatTime24to12(hour24: Int, minute: Int): String {
    val amPm = if (hour24 < 12) "AM" else "PM"
    val h12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return String.format("%d:%02d %s", h12, minute, amPm)
}
