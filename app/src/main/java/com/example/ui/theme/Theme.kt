package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage

private val LightColorScheme = lightColorScheme(
    primary = KumkumSaffron,
    onPrimary = Color.White,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = OnSaffronContainer,
    secondary = TempleGold,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = TulsiEmerald,
    onTertiary = Color.White,
    tertiaryContainer = TulsiContainer,
    onTertiaryContainer = OnTulsiContainer,
    background = ParchmentBg,
    onBackground = InkBrown,
    surface = ParchmentSurface,
    onSurface = InkBrown,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = MutedInk,
    outline = SandstoneOutline,
    outlineVariant = Color(0xFFE9DAC8),
    error = RahuCrimson,
    onError = Color.White,
    errorContainer = RahuContainer,
    onErrorContainer = Color(0xFF410002)
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkSaffron,
    onPrimary = Color(0xFF4D1300),
    primaryContainer = DarkSaffronContainer,
    onPrimaryContainer = DarkOnSaffronContainer,
    secondary = DarkGold,
    onSecondary = Color(0xFF3E2B00),
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = DarkOnGoldContainer,
    tertiary = DarkTulsi,
    onTertiary = Color(0xFF003828),
    tertiaryContainer = DarkTulsiContainer,
    onTertiaryContainer = DarkOnTulsiContainer,
    background = DarkSanctumBg,
    onBackground = DarkInk,
    surface = DarkSanctumSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSanctumVariant,
    onSurfaceVariant = DarkMutedInk,
    outline = DarkOutline,
    outlineVariant = Color(0xFF3A2E26),
    error = DarkRahu,
    onError = Color(0xFF690005),
    errorContainer = DarkRahuContainer,
    onErrorContainer = Color(0xFFFFDAD6)
)

val PanchangShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun PanchangTheme(
    language: AppLanguage = AppLanguage.ENGLISH,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = panchangTypography(language),
        shapes = PanchangShapes,
        content = content
    )
}
