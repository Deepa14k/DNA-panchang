package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppLanguage
import com.example.domain.model.BilingualText
import com.example.widget.DnaDailyWidgetProvider
import kotlin.math.*

private data class VastuDirectionInfo(
    val code: BilingualText,
    val konName: BilingualText,
    val deity: BilingualText,
    val guidance: BilingualText,
    val color: Color
)

private val vastuDirections = listOf(
    VastuDirectionInfo(
        BilingualText("N", "उ"),
        BilingualText("North (Uttar)", "उत्तर दिशा (कुबेर)"),
        BilingualText("Lord Kubera (Wealth)", "कुबेर देव (धन व समृद्धि)"),
        BilingualText("Ideal for treasury, study desk, career focus, and northern entrance.", "तिजोरी, अध्ययन, करियर और उत्तरमुखी पूजा हेतु अत्यंत शुभ।"),
        Color(0xFF1B6B52)
    ),
    VastuDirectionInfo(
        BilingualText("NE", "ई"),
        BilingualText("Northeast (Ishan Kon)", "ईशान कोण (सर्वोत्तम)"),
        BilingualText("Bhagwan Shiva & Guru", "भगवान शिव व बृहस्पति"),
        BilingualText("Most sacred corner for Puja Mandir, Kalash Sthapana, and meditation.", "पूजा घर, मंदिर स्थापना, कलश स्थापना और ध्यान के लिए सर्वश्रेष्ठ दिशा।"),
        Color(0xFFB83B14)
    ),
    VastuDirectionInfo(
        BilingualText("E", "पू"),
        BilingualText("East (Purva)", "पूर्व दिशा (सूर्य/इन्द्र)"),
        BilingualText("Surya Dev & Indra", "सूर्य देव व इन्द्र"),
        BilingualText("Auspicious for Surya Arghya, morning prayers, and living spaces.", "सूर्य अर्घ्य, प्रातः वंदना, मुख्य द्वार व शुभ कार्यों के लिए उत्तम।"),
        Color(0xFF9B6A00)
    ),
    VastuDirectionInfo(
        BilingualText("SE", "आ"),
        BilingualText("Southeast (Agni Kon)", "आग्नेय कोण (अग्नि)"),
        BilingualText("Agni Dev", "अग्नि देव"),
        BilingualText("Best suited for kitchen, Havan Kund, and electrical appliances.", "रसोई घर, हवन कुण्ड और ऊर्जा संबंधी कार्यों के लिए अनुकूल।"),
        Color(0xFFD84315)
    ),
    VastuDirectionInfo(
        BilingualText("S", "द"),
        BilingualText("South (Dakshin)", "दक्षिण दिशा"),
        BilingualText("Yama & Mangal", "यम व मंगल"),
        BilingualText("Avoid placing Puja idols facing South; good for heavy storage.", "पूजा मूर्ति का मुख दक्षिण की ओर न रखें; भारी सामान हेतु उपयुक्त।"),
        Color(0xFF6B5446)
    ),
    VastuDirectionInfo(
        BilingualText("SW", "नै"),
        BilingualText("Southwest (Nairitya)", "नैऋत्य कोण"),
        BilingualText("Pitru & Rahu", "पितृ व नैऋत्य"),
        BilingualText("Recommended for master bedroom and stability; keep light clutter-free.", "गृहस्वामी कक्ष और स्थायित्व के लिए शुभ; पितृ तर्पण हेतु दक्षिण-पश्चिम।"),
        Color(0xFF5D4037)
    ),
    VastuDirectionInfo(
        BilingualText("W", "प"),
        BilingualText("West (Paschim)", "पश्चिम दिशा (वरुण)"),
        BilingualText("Varuna Dev", "वरुण देव"),
        BilingualText("Favorable for dining room, water storage, and evening prayers.", "भोजन कक्ष, जल स्थान और सायंकालीन प्रार्थना के लिए अनुकूल।"),
        Color(0xFF2E5C8A)
    ),
    VastuDirectionInfo(
        BilingualText("NW", "वा"),
        BilingualText("Northwest (Vayavya)", "वायव्य कोण (वायु)"),
        BilingualText("Vayu Dev & Chandra", "वायु देव व चन्द्र"),
        BilingualText("Suitable for guest room, movement, and ventilation.", "अतिथि कक्ष, आवागमन और वायु संचार के लिए उत्तम दिशा।"),
        Color(0xFF4E6E5D)
    )
)

@Composable
fun CompassScreen(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }

    var hasHardwareSensor by remember { mutableStateOf(true) }
    var sensorAzimuth by remember { mutableFloatStateOf(0f) }
    var manualAzimuth by remember { mutableFloatStateOf(45f) } // Default pointing Ishan Kon in manual mode

    DisposableEffect(sensorManager) {
        if (sensorManager == null) {
            hasHardwareSensor = false
            return@DisposableEffect onDispose {}
        }

        val rotSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotSensor == null && (accelSensor == null || magSensor == null)) {
            hasHardwareSensor = false
            return@DisposableEffect onDispose {}
        }

        hasHardwareSensor = true
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rotMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var hasGravity = false
        var hasMag = false
        var smoothSin = 0.0
        var smoothCos = 1.0

        fun updateSmoothedAngle(rawDeg: Float) {
            val rad = Math.toRadians(rawDeg.toDouble())
            val alpha = 0.18
            smoothSin = smoothSin * (1 - alpha) + sin(rad) * alpha
            smoothCos = smoothCos * (1 - alpha) + cos(rad) * alpha
            val deg = (Math.toDegrees(atan2(smoothSin, smoothCos)) + 360.0) % 360.0
            sensorAzimuth = deg.toFloat()
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        updateSmoothedAngle(deg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                    }
                }
                if (rotSensor == null && hasGravity && hasMag) {
                    if (SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        updateSmoothedAngle(deg)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (rotSensor != null) {
            sensorManager.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_GAME)
        } else {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_GAME)
            sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val activeAzimuth = if (hasHardwareSensor) sensorAzimuth else manualAzimuth
    val sectorIdx = (((activeAzimuth + 22.5f) % 360f) / 45f).toInt().coerceIn(0, 7)
    val currentVastu = vastuDirections[sectorIdx]

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (language == AppLanguage.HINDI) "वास्तु एवं पूजा दिशासूचक" else "Vastu & Puja Compass",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = if (language == AppLanguage.HINDI) "पूजा मंदिर, कलश स्थापना व वास्तु दिशा ज्ञान" else "Align your Puja Mandir, Havan & Vastu directions",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (!hasHardwareSensor) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (language == AppLanguage.HINDI) {
                                    "इस डिवाइस में मैग्नेटोमीटर सेंसर नहीं है — मैनुअल मोड सक्रिय"
                                } else {
                                    "No compass sensor detected on device — Manual Dial Mode"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Slider(
                            value = manualAzimuth,
                            onValueChange = { manualAzimuth = it },
                            valueRange = 0f..359f,
                            modifier = Modifier.testTag("compass_manual_slider")
                        )
                    }
                }
            }
        }

        // Compass Dial Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Degree Badge
                    Surface(
                        color = currentVastu.color.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${activeAzimuth.roundToInt()}°  •  ${currentVastu.konName.get(language)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = currentVastu.color,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }

                    VastuCompassDialCanvas(
                        azimuth = activeAzimuth,
                        language = language,
                        primaryColor = MaterialTheme.colorScheme.primary,
                        goldColor = MaterialTheme.colorScheme.secondary,
                        surfaceVariant = MaterialTheme.colorScheme.surfaceVariant,
                        inkColor = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = currentVastu.deity.get(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = currentVastu.guidance.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Home Screen Widget Pin Card
        item {
            HomeWidgetPinCard(context = context, language = language)
        }

        // Quick 8-Direction Vastu Reference
        item {
            Text(
                text = if (language == AppLanguage.HINDI) "अष्ट-दिशा वास्तु संदर्भ" else "8 Vastu Directions Guide",
                style = MaterialTheme.typography.titleLarge
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    vastuDirections.forEachIndexed { idx, dir ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                color = dir.color.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.width(42.dp)
                            ) {
                                Text(
                                    text = dir.code.get(language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = dir.color,
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${dir.konName.get(language)} • ${dir.deity.get(language)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = dir.guidance.get(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (idx < vastuDirections.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VastuCompassDialCanvas(
    azimuth: Float,
    language: AppLanguage,
    primaryColor: Color,
    goldColor: Color,
    surfaceVariant: Color,
    inkColor: Color
) {
    val textMeasurer: TextMeasurer = rememberTextMeasurer()
    val dialFont = if (language == AppLanguage.HINDI) com.example.ui.theme.HindFontFamily else com.example.ui.theme.JakartaFontFamily
    val measuredLabels = remember(language, primaryColor, inkColor, dialFont, textMeasurer) {
        vastuDirections.mapIndexed { idx, dir ->
            textMeasurer.measure(
                text = dir.code.get(language),
                style = TextStyle(
                    fontFamily = dialFont,
                    fontSize = if (idx % 2 == 0) 14.sp else 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (idx == 0) primaryColor else inkColor
                )
            )
        }
    }

    Box(
        modifier = Modifier.size(260.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = size.minDimension * 0.45f
            val innerR = size.minDimension * 0.31f

            // Fixed top pointer triangle (Phone heading)
            val pointerPath = Path().apply {
                moveTo(center.x, center.y - outerR - 14.dp.toPx())
                lineTo(center.x - 8.dp.toPx(), center.y - outerR - 2.dp.toPx())
                lineTo(center.x + 8.dp.toPx(), center.y - outerR - 2.dp.toPx())
                close()
            }
            drawPath(pointerPath, color = primaryColor)

            // Rotating dial
            rotate(degrees = -azimuth, pivot = center) {
                drawCircle(
                    color = surfaceVariant.copy(alpha = 0.55f),
                    radius = outerR,
                    center = center
                )
                drawCircle(
                    color = goldColor.copy(alpha = 0.55f),
                    radius = outerR,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = goldColor.copy(alpha = 0.35f),
                    radius = innerR,
                    center = center,
                    style = Stroke(width = 1.2.dp.toPx())
                )

                // Degree ticks
                for (deg in 0 until 360 step 10) {
                    val isMajor = deg % 45 == 0
                    val rad = Math.toRadians((deg - 90).toDouble())
                    val tickStart = outerR - if (isMajor) 12.dp.toPx() else 6.dp.toPx()
                    drawLine(
                        color = if (deg == 0) primaryColor else inkColor.copy(alpha = if (isMajor) 0.7f else 0.3f),
                        start = Offset(
                            center.x + (tickStart * cos(rad)).toFloat(),
                            center.y + (tickStart * sin(rad)).toFloat()
                        ),
                        end = Offset(
                            center.x + (outerR * cos(rad)).toFloat(),
                            center.y + (outerR * sin(rad)).toFloat()
                        ),
                        strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.dp.toPx()
                    )
                }

                // 8 Direction labels inside dial (pre-measured for 60fps zero-allocation)
                measuredLabels.forEachIndexed { idx, measured ->
                    val angleDeg = idx * 45.0 - 90.0
                    val rad = Math.toRadians(angleDeg)
                    val labelR = outerR - 26.dp.toPx()
                    val lx = center.x + (labelR * cos(rad)).toFloat() - measured.size.width / 2f
                    val ly = center.y + (labelR * sin(rad)).toFloat() - measured.size.height / 2f
                    drawText(measured, topLeft = Offset(lx, ly))
                }

                // North & South Needle
                val northNeedle = Path().apply {
                    moveTo(center.x, center.y - innerR + 6.dp.toPx())
                    lineTo(center.x - 10.dp.toPx(), center.y)
                    lineTo(center.x + 10.dp.toPx(), center.y)
                    close()
                }
                drawPath(northNeedle, color = primaryColor)

                val southNeedle = Path().apply {
                    moveTo(center.x, center.y + innerR - 6.dp.toPx())
                    lineTo(center.x - 10.dp.toPx(), center.y)
                    lineTo(center.x + 10.dp.toPx(), center.y)
                    close()
                }
                drawPath(southNeedle, color = goldColor.copy(alpha = 0.65f))
            }

            // Center cap
            drawCircle(color = Color.White, radius = 9.dp.toPx(), center = center)
            drawCircle(color = primaryColor, radius = 6.dp.toPx(), center = center)
        }
    }
}

@Composable
fun HomeWidgetPinCard(
    context: Context,
    language: AppLanguage
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Widgets,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (language == AppLanguage.HINDI) "होम स्क्रीन विजेट लगाएं" else "Home Screen Panchang Widget",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (language == AppLanguage.HINDI) {
                        "फोन की होम स्क्रीन पर रोज़ाना तिथि, सूर्योदय व मुहूर्त देखें"
                    } else {
                        "Pin DNA Panchang Daily or Compact card to your Home screen"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val awm = AppWidgetManager.getInstance(context)
                        val provider = ComponentName(context, DnaDailyWidgetProvider::class.java)
                        if (awm.isRequestPinAppWidgetSupported) {
                            awm.requestPinAppWidget(provider, null, null)
                        } else {
                            Toast.makeText(
                                context,
                                "Long-press Home Screen -> Widgets -> DNA Panchang",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            context,
                            "Long-press Home Screen -> Widgets -> DNA Panchang",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                },
                modifier = Modifier.testTag("pin_home_widget_btn")
            ) {
                Text(if (language == AppLanguage.HINDI) "जोड़ें" else "Pin")
            }
        }
    }
}
