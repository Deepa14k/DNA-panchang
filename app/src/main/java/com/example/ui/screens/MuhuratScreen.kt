package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.*
import com.example.ui.PanchangUiState
import com.example.ui.components.DateFormatter

@Composable
fun MuhuratScreen(
    uiState: PanchangUiState,
    onSelectDayMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val panchang = uiState.panchangDay
    val lang = uiState.language

    if (panchang == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val isToday = panchang.date == uiState.todayDate
    val slots = if (uiState.isDayChoghadiyaSelected) panchang.dayChoghadiya else panchang.nightChoghadiya

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (lang == AppLanguage.HINDI) "शुभ चौघड़िया मुहूर्त" else "Choghadiya & Shubh Muhurat",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "${DateFormatter.formatFullGregorian(panchang.date, lang)} • ${panchang.city.name.get(lang)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                    Text(
                        text = if (lang == AppLanguage.HINDI) {
                            "सूर्योदय: ${panchang.sunriseFormatted}  •  सूर्यास्त: ${panchang.sunsetFormatted}"
                        } else {
                            "Sunrise: ${panchang.sunriseFormatted}  •  Sunset: ${panchang.sunsetFormatted}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 2. Day vs Night Segmented Selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = uiState.isDayChoghadiyaSelected,
                    onClick = { onSelectDayMode(true) },
                    leadingIcon = { Icon(Icons.Filled.WbSunny, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = {
                        Text(if (lang == AppLanguage.HINDI) "दिन चौघड़िया" else "Day Choghadiya")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("choghadiya_day_tab")
                )
                FilterChip(
                    selected = !uiState.isDayChoghadiyaSelected,
                    onClick = { onSelectDayMode(false) },
                    leadingIcon = { Icon(Icons.Filled.NightsStay, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = {
                        Text(if (lang == AppLanguage.HINDI) "रात्रि चौघड़िया" else "Night Choghadiya")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("choghadiya_night_tab")
                )
            }
        }

        // 3. Choghadiya Slots
        itemsIndexed(slots) { index, slot ->
            val currentMinAdjusted = if (!slot.isDay && uiState.currentMinutesInCity < panchang.sunriseMinutes) {
                uiState.currentMinutesInCity + 1440
            } else {
                uiState.currentMinutesInCity
            }
            val isLiveNow = isToday &&
                currentMinAdjusted >= slot.startMinutesFromMidnight &&
                currentMinAdjusted < slot.endMinutesFromMidnight

            ChoghadiyaSlotCard(
                slot = slot,
                index = index + 1,
                isLiveNow = isLiveNow,
                language = lang
            )
        }
    }
}

@Composable
private fun ChoghadiyaSlotCard(
    slot: ChoghadiyaSlot,
    index: Int,
    isLiveNow: Boolean,
    language: AppLanguage
) {
    val accent = when (slot.quality.rank) {
        2 -> MaterialTheme.colorScheme.tertiary // Amrit / Shubh
        1 -> MaterialTheme.colorScheme.secondary // Labh
        0 -> MaterialTheme.colorScheme.primary // Char
        else -> MaterialTheme.colorScheme.error // Udveg / Kaal / Rog
    }

    val badgeText = when (slot.quality.rank) {
        2 -> if (language == AppLanguage.HINDI) "अति शुभ" else "Best"
        1 -> if (language == AppLanguage.HINDI) "शुभ" else "Good"
        0 -> if (language == AppLanguage.HINDI) "सामान्य" else "Neutral"
        else -> if (language == AppLanguage.HINDI) "अशुभ (टालें)" else "Avoid"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isLiveNow) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
        tonalElevation = if (isLiveNow) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isLiveNow) 1.5.dp else 1.dp,
                color = if (isLiveNow) accent else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = index.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = slot.quality.title.get(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = accent.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (isLiveNow) {
                        Surface(
                            color = accent,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (language == AppLanguage.HINDI) "अभी" else "LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = slot.note.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = slot.startTimeFormatted,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "to ${slot.endTimeFormatted}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
