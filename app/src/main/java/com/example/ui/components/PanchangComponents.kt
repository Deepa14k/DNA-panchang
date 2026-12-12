package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.*
import com.example.domain.panchang.HinduNames
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object DateFormatter {
    private val enMonths = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    private val hiMonths = listOf(
        "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून",
        "जुलाई", "अगस्त", "सितम्बर", "अक्टूबर", "नवम्बर", "दिसम्बर"
    )
    private val enShortMonths = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
    private val enWeekdaysShort = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    private val hiWeekdaysShort = listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि")

    fun weekdayHeaders(language: AppLanguage): List<String> =
        if (language == AppLanguage.HINDI) hiWeekdaysShort else enWeekdaysShort

    fun formatFullGregorian(date: CalendarDate, language: AppLanguage): String {
        val mName = if (language == AppLanguage.HINDI) hiMonths[date.month - 1] else enMonths[date.month - 1]
        return "${date.day} $mName ${date.year}"
    }

    fun formatShortGregorian(date: CalendarDate, language: AppLanguage): String {
        val mName = if (language == AppLanguage.HINDI) hiMonths[date.month - 1] else enShortMonths[date.month - 1]
        return "${date.day} $mName"
    }

    fun formatMonthYear(year: Int, month: Int, language: AppLanguage): String {
        val mName = if (language == AppLanguage.HINDI) hiMonths[month - 1] else enMonths[month - 1]
        return "$mName $year"
    }

    fun relativeLabel(date: CalendarDate, today: CalendarDate, language: AppLanguage): String {
        val diff = today.daysUntil(date)
        return when {
            diff == 0 -> if (language == AppLanguage.HINDI) "आज" else "Today"
            diff == 1 -> if (language == AppLanguage.HINDI) "कल" else "Tomorrow"
            diff == -1 -> if (language == AppLanguage.HINDI) "बीता कल" else "Yesterday"
            diff > 1 -> if (language == AppLanguage.HINDI) "$diff दिन में" else "In $diff days"
            else -> if (language == AppLanguage.HINDI) "${-diff} दिन पहले" else "${-diff} days ago"
        }
    }
}

/**
 * Custom Canvas lunar phase renderer showing waxing/waning Moon with warm golden halo.
 */
@Composable
fun MoonPhaseCanvas(
    phaseFraction: Double, // 0.0 (New) -> 0.5 (Full) -> 1.0 (New)
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val radius = this.size.minDimension * 0.38f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        // Outer soft lunar halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x66FFE699),
                    Color(0x00FFE699)
                ),
                center = center,
                radius = radius * 1.45f
            ),
            radius = radius * 1.45f,
            center = center
        )

        // Dark unlit moon base
        drawCircle(
            color = Color(0xFF3E261A),
            radius = radius,
            center = center
        )

        val p = phaseFraction.coerceIn(0.0, 1.0)
        if (p > 0.01 && p < 0.99) {
            val isWaxing = p <= 0.5
            // Lit fraction curve: terminator semi-axis Rx = radius * cos(2 * PI * p)
            val terminatorRx = (radius * cos(2.0 * PI * p)).toFloat()
            val litPath = Path().apply {
                if (isWaxing) {
                    // Right half arc from top to bottom
                    arcTo(
                        rect = Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius),
                        startAngleDegrees = -90f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false
                    )
                    // Terminator arc back from bottom to top
                    val rxAbs = kotlin.math.abs(terminatorRx).coerceAtLeast(0.5f)
                    val sweep = if (terminatorRx >= 0f) -180f else 180f
                    arcTo(
                        rect = Rect(center.x - rxAbs, center.y - radius, center.x + rxAbs, center.y + radius),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = sweep,
                        forceMoveTo = false
                    )
                } else {
                    // Left half arc from top to bottom
                    arcTo(
                        rect = Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius),
                        startAngleDegrees = -90f,
                        sweepAngleDegrees = -180f,
                        forceMoveTo = false
                    )
                    val rxAbs = kotlin.math.abs(terminatorRx).coerceAtLeast(0.5f)
                    val sweep = if (terminatorRx >= 0f) 180f else -180f
                    arcTo(
                        rect = Rect(center.x - rxAbs, center.y - radius, center.x + rxAbs, center.y + radius),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = sweep,
                        forceMoveTo = false
                    )
                }
                close()
            }
            drawPath(
                path = litPath,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF8E1), Color(0xFFF6C65B)),
                    center = center,
                    radius = radius
                )
            )
        }

        // Delicate golden rim
        drawCircle(
            color = Color(0x88FFD97D),
            radius = radius,
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

/**
 * Subtle geometric lotus/mandala watermark drawn behind cards.
 */
@Composable
fun MandalaWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width * 0.86f
        val cy = size.height * 0.25f
        val r = size.minDimension * 0.42f
        for (ring in 1..3) {
            drawCircle(
                color = color.copy(alpha = 0.08f * (4 - ring)),
                radius = r * (ring / 3f),
                center = Offset(cx, cy),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
        val petals = 12
        for (i in 0 until petals) {
            val angle = (i * 360.0 / petals) * (PI / 180.0)
            val end = Offset(
                cx + (r * cos(angle)).toFloat(),
                cy + (r * sin(angle)).toFloat()
            )
            drawLine(
                color = color.copy(alpha = 0.10f),
                start = Offset(cx, cy),
                end = end,
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerSheet(
    selectedCity: CityLocation,
    language: AppLanguage,
    onSelectCity: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = if (language == AppLanguage.HINDI) "शहर चुनें (सूर्योदय व पंचांग हेतु)" else "Select Location for Sunrise & Panchang",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (language == AppLanguage.HINDI) "स्थानीय सूर्योदय, सूर्यास्त व चौघड़िया गणना" else "Computes exact local Sunrise, Sunset & Choghadiya",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HinduNames.cities, key = { it.id }) { city ->
                    val isSelected = city.id == selectedCity.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectCity(city.id)
                                onDismiss()
                            }
                            .testTag("city_option_${city.id}"),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = city.name.get(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = city.region.get(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    language: AppLanguage,
    tradition: CalendarTradition,
    selectedCity: CityLocation,
    onLanguageChange: (AppLanguage) -> Unit,
    onTraditionChange: (CalendarTradition) -> Unit,
    onOpenCityPicker: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (language == AppLanguage.HINDI) "पंचांग सेटिंग्स" else "Panchang Preferences",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            // Language choice
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Language, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.HINDI) "भाषा / Language" else "Language / भाषा",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = language == AppLanguage.ENGLISH,
                        onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                        label = { Text("English") },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("lang_english_chip")
                    )
                    FilterChip(
                        selected = language == AppLanguage.HINDI,
                        onClick = { onLanguageChange(AppLanguage.HINDI) },
                        label = { Text("हिन्दी (Devanagari)") },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("lang_hindi_chip")
                    )
                }
            }

            // Lunar Month Tradition
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (language == AppLanguage.HINDI) "चन्द्र मास परंपरा (Lunar Tradition)" else "Lunar Month System",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    TraditionCard(
                        title = if (language == AppLanguage.HINDI) "पूर्णिमान्त (उत्तर भारत)" else "Purnimanta",
                        subtitle = if (language == AppLanguage.HINDI) "पूर्णिमा पर मास समाप्त" else "North India • Ends on Purnima",
                        selected = tradition == CalendarTradition.PURNIMANTA,
                        onClick = { onTraditionChange(CalendarTradition.PURNIMANTA) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tradition_purnimanta")
                    )
                    TraditionCard(
                        title = if (language == AppLanguage.HINDI) "अमान्त (दक्षिण/पश्चिम)" else "Amanta",
                        subtitle = if (language == AppLanguage.HINDI) "अमावस्या पर मास समाप्त" else "South/West • Ends on Amavasya",
                        selected = tradition == CalendarTradition.AMANTA,
                        onClick = { onTraditionChange(CalendarTradition.AMANTA) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tradition_amanta")
                    )
                }
            }

            // Location button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        onDismiss()
                        onOpenCityPicker()
                    }
                    .testTag("settings_change_city"),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.HINDI) "चयनित स्थान" else "Selected Location",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${selectedCity.name.get(language)} — ${selectedCity.region.get(language)}",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Text(
                        text = if (language == AppLanguage.HINDI) "बदलें" else "Change",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Home Screen Widget Pin
            com.example.ui.screens.HomeWidgetPinCard(
                context = androidx.compose.ui.platform.LocalContext.current,
                language = language
            )
        }
    }
}

@Composable
private fun TraditionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(if (selected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanchangDatePickerDialog(
    initialDate: CalendarDate,
    onDateSelected: (CalendarDate) -> Unit,
    onDismiss: () -> Unit
) {
    val initialMillis = remember(initialDate) {
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(initialDate.year, initialDate.month - 1, initialDate.day, 12, 0, 0)
        }.timeInMillis
    }
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                            timeInMillis = millis
                        }
                        onDateSelected(
                            CalendarDate(
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH) + 1,
                                cal.get(Calendar.DAY_OF_MONTH)
                            )
                        )
                    }
                    onDismiss()
                },
                modifier = Modifier.testTag("date_picker_confirm")
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = pickerState)
    }
}
