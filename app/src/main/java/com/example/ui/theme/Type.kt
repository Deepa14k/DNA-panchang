package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.AppLanguage

val PlayfairFontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal)
)

val JakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal)
)

val RozhaOneFontFamily = FontFamily(
    Font(R.font.rozha_one, FontWeight.Normal)
)

val HindFontFamily = FontFamily(
    Font(R.font.hind, FontWeight.Normal)
)

fun panchangTypography(language: AppLanguage): Typography {
    val isHindi = language == AppLanguage.HINDI
    val displayFamily = if (isHindi) RozhaOneFontFamily else PlayfairFontFamily
    val bodyFamily = if (isHindi) HindFontFamily else JakartaFontFamily
    // Rozha One is naturally bold high-contrast display; avoid synthetic faux-bolding
    val displayWeightLarge = if (isHindi) FontWeight.Normal else FontWeight.Bold
    val displayWeightMedium = if (isHindi) FontWeight.Normal else FontWeight.SemiBold

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = displayWeightLarge,
            fontSize = if (isHindi) 34.sp else 36.sp,
            lineHeight = if (isHindi) 46.sp else 42.sp,
            letterSpacing = if (isHindi) 0.sp else (-0.5).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = displayWeightLarge,
            fontSize = 28.sp,
            lineHeight = if (isHindi) 38.sp else 34.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = displayWeightMedium,
            fontSize = 22.sp,
            lineHeight = if (isHindi) 31.sp else 28.sp
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = displayWeightMedium,
            fontSize = if (isHindi) 20.sp else 19.sp,
            lineHeight = if (isHindi) 28.sp else 26.sp
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = if (isHindi) 24.sp else 22.sp
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = if (isHindi) 21.sp else 20.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = if (isHindi) 24.sp else 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = if (isHindi) 21.sp else 19.sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = if (isHindi) 19.sp else 18.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.5.sp,
            lineHeight = if (isHindi) 17.sp else 16.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = if (isHindi) 15.sp else 14.sp
        )
    )
}
