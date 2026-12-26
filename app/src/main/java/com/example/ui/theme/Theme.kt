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

private val OledElectricColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = TextOnElectric,
    primaryContainer = ElectricBlueSubtle,
    onPrimaryContainer = ElectricBlueBright,
    secondary = CyanAccent,
    onSecondary = TextOnElectric,
    secondaryContainer = CharcoalElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = StatusSuccess,
    onTertiary = TextOnElectric,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalElevated,
    surfaceContainerHigh = CharcoalCardHigh,
    surfaceContainerHighest = CharcoalStroke,
    outline = CharcoalStroke,
    outlineVariant = CharcoalDivider,
    error = StatusDanger,
    onError = TextPrimary,
    errorContainer = StatusDangerContainer,
    onErrorContainer = StatusDanger
)

private val SlateElectricColorScheme = OledElectricColorScheme.copy(
    background = SlateBackground,
    surface = SlateSurface,
    surfaceVariant = SlateElevated,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateElevated
)

val CarlosShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun CarlosGamerHubTheme(
    languageCode: String = "en",
    oledBlack: Boolean = true,
    content: @Composable () -> Unit
) {
    val isArabic = languageCode == "ar"
    val colorScheme = if (oledBlack) OledElectricColorScheme else SlateElectricColorScheme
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
