package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

@Composable
fun FestivalsScreen(
    uiState: PanchangUiState,
    onCategorySelected: (FestivalCategory?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onStepYear: (Int) -> Unit,
    onOpenFestivalDate: (CalendarDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = uiState.language
    var expandedId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Artistic Banner with Year Switcher
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_festivals_banner),
                    contentDescription = "Festivals banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xDD3E1205), Color(0x883E1205))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == AppLanguage.HINDI) "त्यौहार, व्रत एवं पर्व" else "Festivals & Sacred Vrats",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (lang == AppLanguage.HINDI) {
                                "${uiState.filteredFestivals.size} पावन तिथियाँ (${uiState.festivalsYear})"
                            } else {
                                "${uiState.filteredFestivals.size} sacred observances in ${uiState.festivalsYear}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFFFE5AE)
                        )
                    }

                    // Year switcher pill
                    Surface(
                        color = Color(0xCC241108),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.border(1.dp, Color(0x55FFD88A), RoundedCornerShape(50))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onStepYear(-1) },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("fest_prev_year")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous Year",
                                    tint = Color(0xFFFFE5AE)
                                )
                            }
                            Text(
                                text = uiState.festivalsYear.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            IconButton(
                                onClick = { onStepYear(1) },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("fest_next_year")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next Year",
                                    tint = Color(0xFFFFE5AE)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Search Bar
        item {
            OutlinedTextField(
                value = uiState.festivalSearchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        if (lang == AppLanguage.HINDI) "दीपावली, होली, एकादशी खोजें..." else "Search Diwali, Holi, Ekadashi..."
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.festivalSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("festival_search_input")
            )
        }

        // 3. Category Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedFestivalCategory == null,
                    onClick = { onCategorySelected(null) },
                    label = { Text(if (lang == AppLanguage.HINDI) "सभी" else "All") },
                    modifier = Modifier.testTag("fest_filter_all")
                )
                FestivalCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = uiState.selectedFestivalCategory == cat,
                        onClick = {
                            onCategorySelected(if (uiState.selectedFestivalCategory == cat) null else cat)
                        },
                        label = { Text(cat.label.get(lang)) },
                        modifier = Modifier.testTag("fest_filter_${cat.name.lowercase()}")
                    )
                }
            }
        }

        // 4. Empty State or Festival Cards
        if (uiState.filteredFestivals.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                    )
                    Text(
                        text = if (lang == AppLanguage.HINDI) "कोई पर्व नहीं मिला" else "No matching festivals found",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (lang == AppLanguage.HINDI) "खोज शब्द या फ़िल्टर बदलकर देखें" else "Try clearing your search or switching category",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(uiState.filteredFestivals, key = { it.id }) { event ->
                val isExpanded = expandedId == event.id
                FestivalRowCard(
                    event = event,
                    today = uiState.todayDate,
                    language = lang,
                    isExpanded = isExpanded,
                    onToggleExpand = { expandedId = if (isExpanded) null else event.id },
                    onOpenDay = { onOpenFestivalDate(event.date) }
                )
            }
        }
    }
}

@Composable
private fun FestivalRowCard(
    event: FestivalEvent,
    today: CalendarDate,
    language: AppLanguage,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenDay: () -> Unit
) {
    val isPast = event.date < today
    val isToday = event.date == today
    val badgeColor = when (event.category) {
        FestivalCategory.MAJOR -> MaterialTheme.colorScheme.primary
        FestivalCategory.EKADASHI -> MaterialTheme.colorScheme.tertiary
        FestivalCategory.PURNIMA_AMAVASYA -> MaterialTheme.colorScheme.secondary
        FestivalCategory.VRAT -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surface,
        tonalElevation = if (isExpanded) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isToday) 1.5.dp else 1.dp,
                color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("festival_card_${event.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Date badge box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = badgeColor.copy(alpha = if (isPast) 0.08f else 0.14f),
                    modifier = Modifier.width(62.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = event.date.day.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isPast) MaterialTheme.colorScheme.onSurfaceVariant else badgeColor
                        )
                        Text(
                            text = DateFormatter.formatShortGregorian(event.date, language).substringAfter(" "),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = event.category.label.get(language),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                        Text(
                            text = "• ${DateFormatter.relativeLabel(event.date, today, language)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = event.title.get(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = event.tithiSubtitle.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    Text(
                        text = event.description.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FilledTonalButton(
                        onClick = onOpenDay,
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("festival_open_panchang_${event.id}")
                    ) {
                        Icon(Icons.Outlined.EventAvailable, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (language == AppLanguage.HINDI) "इस दिन का पंचांग देखें" else "View Day's Panchang")
                    }
                }
            }
        }
    }
}
