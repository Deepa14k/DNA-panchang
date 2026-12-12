package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.*
import com.example.ui.PanchangUiState
import com.example.ui.components.DateFormatter
import com.example.ui.components.MandalaWatermark
import com.example.ui.components.MoonPhaseCanvas

@Composable
fun TodayScreen(
    uiState: PanchangUiState,
    onStepDay: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onOpenDatePicker: () -> Unit,
    onOpenChoghadiya: () -> Unit,
    modifier: Modifier = Modifier
) {
    val panchang = uiState.panchangDay
    val lang = uiState.language

    if (panchang == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Date Navigation Bar
        item {
            DateNavigatorBar(
                date = panchang.date,
                today = uiState.todayDate,
                language = lang,
                onPrevDay = { onStepDay(-1) },
                onNextDay = { onStepDay(1) },
                onPickDate = onOpenDatePicker,
                onJumpToday = onJumpToToday
            )
        }

        // 2. Hero Panchang Card
        item {
            HeroPanchangCard(
                panchang = panchang,
                tradition = uiState.tradition,
                language = lang
            )
        }

        // 3. Sun, Moon & Season Strip
        item {
            SunMoonStrip(panchang = panchang, language = lang)
        }

        // 4. Today's Festivals / Vrats (if any)
        if (panchang.festivals.isNotEmpty()) {
            item {
                TodayFestivalsCard(
                    festivals = panchang.festivals,
                    language = lang
                )
            }
        }

        // 5. Pancha-Anga Section Header
        item {
            SectionTitle(
                title = if (lang == AppLanguage.HINDI) "दैनिक पंचांग (पञ्चाङ्ग)" else "Daily Panchang Elements",
                subtitle = if (lang == AppLanguage.HINDI) "तिथि, नक्षत्र, योग, करण व राशि" else "Five limbs of Vedic timekeeping"
            )
        }

        // 6. Pancha-Anga 2-Column Grid Rows
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PanchangElementCard(
                    icon = Icons.Outlined.Brightness3,
                    label = if (lang == AppLanguage.HINDI) "तिथि" else "Tithi",
                    value = panchang.tithi.name.get(lang),
                    detail = "${panchang.tithi.paksha.label.get(lang)} • " +
                        (if (lang == AppLanguage.HINDI) "समाप्त: " else "Ends ") + panchang.tithi.endTimeFormatted,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                PanchangElementCard(
                    icon = Icons.Outlined.AutoAwesome,
                    label = if (lang == AppLanguage.HINDI) "नक्षत्र" else "Nakshatra",
                    value = panchang.nakshatra.name.get(lang),
                    detail = (if (lang == AppLanguage.HINDI) "स्वामी: " else "Lord: ") +
                        panchang.nakshatra.lord.get(lang) + "\n" +
                        (if (lang == AppLanguage.HINDI) "समाप्त: " else "Ends ") + panchang.nakshatra.endTimeFormatted,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PanchangElementCard(
                    icon = Icons.Outlined.Hub,
                    label = if (lang == AppLanguage.HINDI) "योग" else "Yoga",
                    value = panchang.yoga.name.get(lang),
                    detail = (if (lang == AppLanguage.HINDI) "समाप्त: " else "Ends ") + panchang.yoga.endTimeFormatted,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                PanchangElementCard(
                    icon = Icons.Outlined.Timelapse,
                    label = if (lang == AppLanguage.HINDI) "करण" else "Karana",
                    value = panchang.karana.name.get(lang),
                    detail = (if (lang == AppLanguage.HINDI) "समाप्त: " else "Ends ") + panchang.karana.endTimeFormatted,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PanchangElementCard(
                    icon = Icons.Outlined.WbSunny,
                    label = if (lang == AppLanguage.HINDI) "सूर्य राशि" else "Surya Rashi",
                    value = panchang.suryaRashi.get(lang),
                    detail = panchang.ayana.get(lang),
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                PanchangElementCard(
                    icon = Icons.Outlined.NightsStay,
                    label = if (lang == AppLanguage.HINDI) "चन्द्र राशि" else "Chandra Rashi",
                    value = panchang.chandraRashi.get(lang),
                    detail = panchang.ritu.get(lang),
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 7. Auspicious & Inauspicious Muhurat Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SectionTitle(
                    title = if (lang == AppLanguage.HINDI) "शुभ व अशुभ मुहूर्त" else "Muhurat & Kaal Timings",
                    subtitle = if (lang == AppLanguage.HINDI) "सूर्योदय आधारित समय" else "Based on local sunrise & sunset"
                )
                TextButton(
                    onClick = onOpenChoghadiya,
                    modifier = Modifier.testTag("today_open_choghadiya_btn")
                ) {
                    Text(if (lang == AppLanguage.HINDI) "चौघड़िया →" else "Choghadiya →")
                }
            }
        }

        item {
            MuhuratListCard(
                windows = listOf(
                    panchang.brahmaMuhurat,
                    panchang.abhijitMuhurat,
                    panchang.rahuKaal,
                    panchang.yamaganda,
                    panchang.gulikaKaal
                ),
                language = lang
            )
        }
    }
}

@Composable
private fun DateNavigatorBar(
    date: CalendarDate,
    today: CalendarDate,
    language: AppLanguage,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onPickDate: () -> Unit,
    onJumpToday: () -> Unit
) {
    val isToday = date == today
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPrevDay,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("prev_day_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous day"
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onPickDate)
                    .padding(vertical = 4.dp)
                    .testTag("date_picker_trigger"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = DateFormatter.formatFullGregorian(date, language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = DateFormatter.relativeLabel(date, today, language),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!isToday) {
                AssistChip(
                    onClick = onJumpToday,
                    label = { Text(if (language == AppLanguage.HINDI) "आज" else "Today") },
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .testTag("jump_today_chip")
                )
            }

            IconButton(
                onClick = onNextDay,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("next_day_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next day"
                )
            }
        }
    }
}

@Composable
private fun HeroPanchangCard(
    panchang: PanchangDay,
    tradition: CalendarTradition,
    language: AppLanguage
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF6B1E08))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_panchang_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.38f,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xE68A280A),
                            Color(0xCC5A1704),
                            Color(0xD93E1205)
                        )
                    )
                )
        )
        MandalaWatermark(
            color = Color(0xFFFFD88A),
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Samvat + Tradition row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0x33FFD88A),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (language == AppLanguage.HINDI) {
                            "विक्रम संवत् ${panchang.vikramSamvat} • शक ${panchang.shakaSamvat}"
                        } else {
                            "Vikram Samvat ${panchang.vikramSamvat} • Shaka ${panchang.shakaSamvat}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFFE5AE),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Text(
                    text = if (tradition == CalendarTradition.PURNIMANTA) {
                        if (language == AppLanguage.HINDI) "पूर्णिमान्त" else "Purnimanta"
                    } else {
                        if (language == AppLanguage.HINDI) "अमान्त" else "Amanta"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xCCFFE5AE)
                )
            }

            // Main Tithi + Moon Phase
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${panchang.maas.get(language)} • ${panchang.tithi.paksha.label.get(language)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFFFFD68A)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = panchang.tithi.name.get(language),
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${panchang.vara.get(language)}  •  " +
                            (if (language == AppLanguage.HINDI) "तिथि समाप्त: " else "Till ") +
                            panchang.tithi.endTimeFormatted,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFCE8D5)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MoonPhaseCanvas(
                        phaseFraction = panchang.moonPhaseFraction,
                        size = 76.dp
                    )
                    Text(
                        text = "${panchang.moonIlluminationPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFE5AE)
                    )
                }
            }
        }
    }
}

@Composable
private fun SunMoonStrip(
    panchang: PanchangDay,
    language: AppLanguage
) {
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
                .padding(vertical = 14.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SunMoonMetric(
                icon = Icons.Filled.WbTwilight,
                label = if (language == AppLanguage.HINDI) "सूर्योदय" else "Sunrise",
                value = panchang.sunriseFormatted,
                tint = MaterialTheme.colorScheme.primary
            )
            VerticalDivider(modifier = Modifier.height(34.dp), color = MaterialTheme.colorScheme.outlineVariant)
            SunMoonMetric(
                icon = Icons.Filled.WbSunny,
                label = if (language == AppLanguage.HINDI) "सूर्यास्त" else "Sunset",
                value = panchang.sunsetFormatted,
                tint = MaterialTheme.colorScheme.secondary
            )
            VerticalDivider(modifier = Modifier.height(34.dp), color = MaterialTheme.colorScheme.outlineVariant)
            SunMoonMetric(
                icon = Icons.Filled.Eco,
                label = if (language == AppLanguage.HINDI) "ऋतु" else "Ritu",
                value = panchang.ritu.get(language).substringBefore(" ("),
                tint = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

@Composable
private fun SunMoonMetric(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun TodayFestivalsCard(
    festivals: List<FestivalEvent>,
    language: AppLanguage
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Celebration,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (language == AppLanguage.HINDI) "आज का पर्व / व्रत" else "Today's Festivals & Vrats",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            festivals.forEach { ev ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "• ${ev.title.get(language)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = ev.description.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PanchangElementCard(
    icon: ImageVector,
    label: String,
    value: String,
    detail: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
            .heightIn(min = 112.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MuhuratListCard(
    windows: List<TimeWindow>,
    language: AppLanguage
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
            windows.forEachIndexed { idx, w ->
                val badgeBg = if (w.isAuspicious) MaterialTheme.colorScheme.tertiaryContainer
                else MaterialTheme.colorScheme.errorContainer
                val badgeText = if (w.isAuspicious) MaterialTheme.colorScheme.onTertiaryContainer
                else MaterialTheme.colorScheme.onErrorContainer

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (w.isAuspicious) MaterialTheme.colorScheme.tertiary
                                    else MaterialTheme.colorScheme.error
                                )
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = w.label.get(language),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (w.isAuspicious) {
                                    if (language == AppLanguage.HINDI) "शुभ समय" else "Auspicious"
                                } else {
                                    if (language == AppLanguage.HINDI) "अशुभ समय (टालें)" else "Inauspicious (Avoid)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (w.isAuspicious) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "${w.startTime} – ${w.endTime}",
                            style = MaterialTheme.typography.labelLarge,
                            color = badgeText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                if (idx < windows.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
