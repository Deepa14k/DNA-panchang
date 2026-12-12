package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.*
import com.example.ui.PanchangUiState
import com.example.ui.components.DateFormatter

@Composable
fun CalendarScreen(
    uiState: PanchangUiState,
    onStepMonth: (Int) -> Unit,
    onSelectDate: (CalendarDate) -> Unit,
    onJumpToday: () -> Unit,
    onOpenSelectedInToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.language
    val cells = uiState.monthCells
    val rows = cells.chunked(7)
    val selectedPanchang = uiState.calendarSelectedPanchang

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Month Switcher Header
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onStepMonth(-1) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("prev_month_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Month")
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = DateFormatter.formatMonthYear(uiState.calendarYear, uiState.calendarMonth, lang),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (selectedPanchang != null) {
                            Text(
                                text = "${selectedPanchang.maas.get(lang)} • ${if (lang == AppLanguage.HINDI) "वि.सं." else "Samvat"} ${selectedPanchang.vikramSamvat}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (uiState.calendarYear != uiState.todayDate.year || uiState.calendarMonth != uiState.todayDate.month) {
                        TextButton(
                            onClick = onJumpToday,
                            modifier = Modifier.testTag("cal_today_button")
                        ) {
                            Text(if (lang == AppLanguage.HINDI) "आज" else "Today")
                        }
                    }

                    IconButton(
                        onClick = { onStepMonth(1) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("next_month_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Month")
                    }
                }
            }
        }

        // 2. Weekday Headers + Grid Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Weekday Header
                    Row(modifier = Modifier.fillMaxWidth()) {
                        DateFormatter.weekdayHeaders(lang).forEachIndexed { idx, dayName ->
                            Text(
                                text = dayName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (idx == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Calendar Rows
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            week.forEach { cell ->
                                CalendarGridCell(
                                    cell = cell,
                                    isSelected = cell.date == uiState.calendarSelectedDate,
                                    isToday = cell.date == uiState.todayDate,
                                    language = lang,
                                    onClick = { onSelectDate(cell.date) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Legend strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, start = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(
                            color = MaterialTheme.colorScheme.secondary,
                            label = if (lang == AppLanguage.HINDI) "पूर्णिमा" else "Purnima"
                        )
                        LegendDot(
                            color = MaterialTheme.colorScheme.onSurface,
                            label = if (lang == AppLanguage.HINDI) "अमावस्या" else "Amavasya"
                        )
                        LegendDot(
                            color = MaterialTheme.colorScheme.tertiary,
                            label = if (lang == AppLanguage.HINDI) "एकादशी" else "Ekadashi"
                        )
                        LegendDot(
                            color = MaterialTheme.colorScheme.primary,
                            label = if (lang == AppLanguage.HINDI) "पर्व" else "Festival"
                        )
                    }
                }
            }
        }

        // 3. Selected Day Summary Sheet Card
        if (selectedPanchang != null) {
            item {
                SelectedDaySummaryCard(
                    panchang = selectedPanchang,
                    language = lang,
                    onOpenFull = onOpenSelectedInToday
                )
            }
        }
    }
}

@Composable
private fun CalendarGridCell(
    cell: CalendarDayCell,
    isSelected: Boolean,
    isToday: Boolean,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        cell.isPurnima && cell.isCurrentMonth -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
        cell.isEkadashi && cell.isCurrentMonth -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
        else -> Color.Transparent
    }
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        cell.date.dayOfWeekSundayZero() == 0 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val subTextColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val borderMod = if (isToday && !isSelected) {
        Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .then(borderMod)
            .clickable(onClick = onClick)
            .alpha(if (cell.isCurrentMonth) 1f else 0.55f)
            .padding(vertical = 5.dp, horizontal = 2.dp)
            .testTag("cal_day_${cell.date.year}_${cell.date.month}_${cell.date.day}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = cell.date.day.toString(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.SemiBold,
            color = textColor
        )

        Text(
            text = cell.shortTithiLabel.get(language),
            fontSize = 9.5.sp,
            lineHeight = 11.sp,
            color = subTextColor,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )

        // Indicator dots row
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(7.dp)
        ) {
            if (cell.isPurnima) {
                Box(
                    Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White else MaterialTheme.colorScheme.secondary)
                )
            } else if (cell.isAmavasya) {
                Box(
                    Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface)
                )
            } else if (cell.isEkadashi) {
                Box(
                    Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White else MaterialTheme.colorScheme.tertiary)
                )
            }
            if (cell.festivals.any { it.category == FestivalCategory.MAJOR }) {
                Box(
                    Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color(0xFFFFE5AE) else MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SelectedDaySummaryCard(
    panchang: PanchangDay,
    language: AppLanguage,
    onOpenFull: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = DateFormatter.formatFullGregorian(panchang.date, language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${panchang.maas.get(language)} • ${panchang.tithi.paksha.label.get(language)} ${panchang.tithi.name.get(language)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                FilledTonalButton(
                    onClick = onOpenFull,
                    modifier = Modifier.testTag("cal_open_full_panchang")
                ) {
                    Text(if (language == AppLanguage.HINDI) "पूरा पंचांग" else "Full View")
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "${if (language == AppLanguage.HINDI) "नक्षत्र:" else "Nakshatra:"} ${panchang.nakshatra.name.get(language)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${if (language == AppLanguage.HINDI) "सूर्योदय:" else "Sunrise:"} ${panchang.sunriseFormatted}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (panchang.festivals.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    panchang.festivals.forEach { ev ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = ev.category.label.get(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = ev.title.get(language),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
