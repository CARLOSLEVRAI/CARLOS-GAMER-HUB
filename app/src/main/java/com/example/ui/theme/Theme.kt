package com.example.ui.theme

import android.content.res.Configuration
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.util.Locale

private val ViceCityMidnightScheme = darkColorScheme(
    primary = NeonMagenta,
    onPrimary = TextOnNeon,
    primaryContainer = NeonMagentaSubtle,
    onPrimaryContainer = SunsetPink,
    secondary = ElectricPurple,
    onSecondary = SoftWhite,
    secondaryContainer = ElectricPurpleSubtle,
    onSecondaryContainer = MutedLavender,
    tertiary = SunsetOrange,
    onTertiary = TextOnNeon,
    tertiaryContainer = SunsetOrangeSubtle,
    onTertiaryContainer = SunsetOrange,
    background = MidnightBlack,
    onBackground = SoftWhite,
    surface = DeepBlack,
    onSurface = SoftWhite,
    surfaceVariant = DarkPurple,
    onSurfaceVariant = MutedLavender,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = DeepBlack,
    surfaceContainer = DarkPurple,
    surfaceContainerHigh = DarkPurpleElevated,
    surfaceContainerHighest = DeepViolet,
    outline = DeepViolet,
    outlineVariant = DarkPurpleDivider,
    error = StatusDanger,
    onError = SoftWhite,
    errorContainer = StatusDangerContainer,
    onErrorContainer = StatusDanger
)

private val ViceCityDeepPurpleScheme = ViceCityMidnightScheme.copy(
    background = DeepBlack,
    surface = DarkPurple,
    surfaceVariant = DarkPurpleElevated,
    surfaceContainerLowest = MidnightBlack,
    surfaceContainerLow = DarkPurple,
    surfaceContainer = DarkPurpleElevated
)

val CarlosShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CarlosGamerHubTheme(
    languageCode: String = "en",
    oledBlack: Boolean = true,
    content: @Composable () -> Unit
) {
    val isArabic = languageCode == "ar"
    val colorScheme = if (oledBlack) ViceCityMidnightScheme else ViceCityDeepPurpleScheme
    val typography = remember(isArabic) { carlosTypography(isArabic) }
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val localizedContext = remember(baseContext, languageCode) {
        val locale = Locale.forLanguageTag(languageCode)
        val config = Configuration(baseConfiguration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        baseContext.createConfigurationContext(config)
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalContext provides localizedContext
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = CarlosShapes,
            content = content
        )
    }
}
