package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.PreferencesRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.CalendarDate
import com.example.domain.model.PanchangDay
import com.example.domain.panchang.FestivalEngine
import com.example.domain.panchang.HinduNames
import com.example.domain.panchang.PanchangCalculator
import com.example.ui.components.DateFormatter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

object DnaWidgetUpdater {

    const val ACTION_REFRESH = "com.example.widget.ACTION_REFRESH_PANCHANG"

    fun refreshAll(context: Context) {
        CoroutineScope(Dispatchers.Default).launch {
            val manager = AppWidgetManager.getInstance(context)
            val dailyIds = manager.getAppWidgetIds(ComponentName(context, DnaDailyWidgetProvider::class.java))
            val compactIds = manager.getAppWidgetIds(ComponentName(context, DnaCompactWidgetProvider::class.java))
            if (dailyIds.isEmpty() && compactIds.isEmpty()) return@launch

            val (day, lang) = loadTodayData(context)
            val moonBmp = renderMoonBitmap(day.moonPhaseFraction, 128)
            if (dailyIds.isNotEmpty()) {
                DnaDailyWidgetProvider.applyViews(context, manager, dailyIds, day, lang, moonBmp)
            }
            if (compactIds.isNotEmpty()) {
                DnaCompactWidgetProvider.applyViews(context, manager, compactIds, day, lang, moonBmp)
            }
        }
    }

    internal suspend fun loadTodayData(context: Context): Pair<PanchangDay, AppLanguage> {
        val prefs = PreferencesRepository(context.applicationContext).preferencesFlow.first()
        val city = HinduNames.cities.firstOrNull { it.id == prefs.cityId } ?: HinduNames.cities[1]
        val today = CalendarDate.today(city.timeZoneId)
        val festMap = FestivalEngine.getFestivalsMapForYearRange(today.year, city, prefs.tradition)
        val day = PanchangCalculator.calculateDay(
            date = today,
            city = city,
            tradition = prefs.tradition,
            festivalsForDate = festMap[today].orEmpty()
        )
        return day to prefs.language
    }

    internal fun renderMoonBitmap(phaseFraction: Double, sizePx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val radius = sizePx * 0.36f

        // Soft golden halo
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius * 1.4f,
                intArrayOf(0x77FFE699, 0x00FFE699),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius * 1.4f, haloPaint)

        // Dark side base
        val darkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF3E261A.toInt()
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, radius, darkPaint)

        // Illuminated lunar disc
        val p = phaseFraction.coerceIn(0.0, 1.0)
        if (p > 0.01 && p < 0.99) {
            val isWaxing = p <= 0.5
            val terminatorRx = (radius * cos(2.0 * PI * p)).toFloat()
            val rxAbs = abs(terminatorRx).coerceAtLeast(0.5f)
            val circleRect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
            val termRect = RectF(cx - rxAbs, cy - radius, cx + rxAbs, cy + radius)

            val path = Path().apply {
                if (isWaxing) {
                    arcTo(circleRect, -90f, 180f, false)
                    val sweep = if (terminatorRx >= 0f) -180f else 180f
                    arcTo(termRect, 90f, sweep, false)
                } else {
                    arcTo(circleRect, -90f, -180f, false)
                    val sweep = if (terminatorRx >= 0f) 180f else -180f
                    arcTo(termRect, 90f, sweep, false)
                }
                close()
            }
            val litPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx, cy, radius,
                    intArrayOf(0xFFFFF8E1.toInt(), 0xFFF6C65B.toInt()),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawPath(path, litPaint)
        }

        // Golden rim
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xAAFFD97D.toInt()
            style = Paint.Style.STROKE
            strokeWidth = sizePx * 0.025f
        }
        canvas.drawCircle(cx, cy, radius, rimPaint)
        return bmp
    }

    internal fun openAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    internal fun refreshPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, DnaDailyWidgetProvider::class.java).apply {
            action = ACTION_REFRESH
        }
        return PendingIntent.getBroadcast(
            context,
            101,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class DnaDailyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val (day, lang) = DnaWidgetUpdater.loadTodayData(context)
                val moonBmp = DnaWidgetUpdater.renderMoonBitmap(day.moonPhaseFraction, 128)
                applyViews(context, appWidgetManager, appWidgetIds, day, lang, moonBmp)
            } finally {
                pending.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == DnaWidgetUpdater.ACTION_REFRESH) {
            DnaWidgetUpdater.refreshAll(context)
        }
    }

    companion object {
        fun applyViews(
            context: Context,
            manager: AppWidgetManager,
            widgetIds: IntArray,
            day: PanchangDay,
            lang: AppLanguage,
            moonBitmap: Bitmap
        ) {
            val openPi = DnaWidgetUpdater.openAppPendingIntent(context)
            val refreshPi = DnaWidgetUpdater.refreshPendingIntent(context)

            for (id in widgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_dna_daily)
                views.setOnClickPendingIntent(R.id.widget_daily_root, openPi)
                views.setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPi)

                views.setTextViewText(
                    R.id.widget_brand_title,
                    if (lang == AppLanguage.HINDI) "डीएनए पंचांग" else "DNA Panchang"
                )
                views.setTextViewText(
                    R.id.widget_city_date,
                    "${day.city.name.get(lang)} • ${DateFormatter.formatShortGregorian(day.date, lang)}"
                )
                views.setTextViewText(
                    R.id.widget_maas_paksha,
                    "${day.maas.get(lang)} • ${day.tithi.paksha.label.get(lang)}"
                )
                views.setTextViewText(
                    R.id.widget_tithi_title,
                    "${day.tithi.name.get(lang)} (${if (lang == AppLanguage.HINDI) "समाप्त" else "Till"} ${day.tithi.endTimeFormatted})"
                )
                views.setTextViewText(
                    R.id.widget_nakshatra_samvat,
                    if (lang == AppLanguage.HINDI) {
                        "नक्षत्र: ${day.nakshatra.name.get(lang)} • संवत् ${day.vikramSamvat}"
                    } else {
                        "Nakshatra: ${day.nakshatra.name.get(lang)} • Samvat ${day.vikramSamvat}"
                    }
                )

                views.setImageViewBitmap(R.id.widget_moon_img, moonBitmap)
                views.setTextViewText(
                    R.id.widget_moon_pct,
                    if (lang == AppLanguage.HINDI) "चन्द्र ${day.moonIlluminationPercent}%" else "Moon ${day.moonIlluminationPercent}%"
                )

                if (day.festivals.isNotEmpty()) {
                    views.setViewVisibility(R.id.widget_festival_line, View.VISIBLE)
                    views.setTextViewText(
                        R.id.widget_festival_line,
                        "★ ${day.festivals.joinToString(", ") { it.title.get(lang) }}"
                    )
                } else {
                    views.setViewVisibility(R.id.widget_festival_line, View.GONE)
                }

                views.setTextViewText(R.id.widget_sunrise_txt, "☀ ${day.sunriseFormatted}")
                views.setTextViewText(R.id.widget_sunset_txt, "🌇 ${day.sunsetFormatted}")
                views.setTextViewText(
                    R.id.widget_rahu_txt,
                    "${if (lang == AppLanguage.HINDI) "राहु" else "Rahu"}: ${day.rahuKaal.startTime}"
                )

                manager.updateAppWidget(id, views)
            }
        }
    }
}

class DnaCompactWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val (day, lang) = DnaWidgetUpdater.loadTodayData(context)
                val moonBmp = DnaWidgetUpdater.renderMoonBitmap(day.moonPhaseFraction, 96)
                applyViews(context, appWidgetManager, appWidgetIds, day, lang, moonBmp)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        fun applyViews(
            context: Context,
            manager: AppWidgetManager,
            widgetIds: IntArray,
            day: PanchangDay,
            lang: AppLanguage,
            moonBitmap: Bitmap
        ) {
            val openPi = DnaWidgetUpdater.openAppPendingIntent(context)

            for (id in widgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_dna_compact)
                views.setOnClickPendingIntent(R.id.widget_compact_root, openPi)

                views.setTextViewText(
                    R.id.widget_compact_brand,
                    if (lang == AppLanguage.HINDI) "डीएनए पंचांग" else "DNA Panchang"
                )
                views.setImageViewBitmap(R.id.widget_compact_moon_img, moonBitmap)
                views.setTextViewText(
                    R.id.widget_compact_date,
                    "${DateFormatter.formatShortGregorian(day.date, lang)} • 🌙 ${day.moonIlluminationPercent}%"
                )
                views.setTextViewText(
                    R.id.widget_compact_tithi,
                    day.tithi.name.get(lang)
                )
                views.setTextViewText(
                    R.id.widget_compact_maas,
                    "${day.maas.get(lang)} • ${day.tithi.paksha.label.get(lang)}"
                )
                views.setTextViewText(
                    R.id.widget_compact_sun,
                    "☀ ${day.sunriseFormatted}  🌇 ${day.sunsetFormatted}"
                )

                manager.updateAppWidget(id, views)
            }
        }
    }
}
