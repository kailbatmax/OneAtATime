package com.example.ui.theme

import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.data.preferences.BackgroundPattern
import com.example.data.preferences.ColorStyle

data class ExpressiveUiStyle(
    val isDark: Boolean = false,
    val pureBlack: Boolean = false,
    val outlinesEnabled: Boolean = false,
    val effectiveBlurEnabled: Boolean = false,
    val backgroundPattern: BackgroundPattern = BackgroundPattern.NONE,
    val hapticsEnabled: Boolean = true,
    val uiScale: Float = 1.0f,
) {
    @Composable
    fun cardBorder(): BorderStroke? {
        return if (outlinesEnabled) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (pureBlack) 0.75f else 0.65f))
        } else {
            null
        }
    }
}

val LocalExpressiveStyle = staticCompositionLocalOf { ExpressiveUiStyle() }

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = EmeraldPrimaryContainerDark,
    onPrimaryContainer = EmeraldOnPrimaryContainerDark,
    secondary = CobaltSecondaryDark,
    onSecondary = CobaltOnSecondaryDark,
    secondaryContainer = CobaltSecondaryContainerDark,
    onSecondaryContainer = CobaltOnSecondaryContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = AmberOnTertiaryDark,
    tertiaryContainer = AmberTertiaryContainerDark,
    onTertiaryContainer = AmberOnTertiaryContainerDark,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceContainerHighDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = EmeraldOnPrimaryLight,
    primaryContainer = EmeraldPrimaryContainerLight,
    onPrimaryContainer = EmeraldOnPrimaryContainerLight,
    secondary = CobaltSecondaryLight,
    onSecondary = CobaltOnSecondaryLight,
    secondaryContainer = CobaltSecondaryContainerLight,
    onSecondaryContainer = CobaltOnSecondaryContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = AmberOnTertiaryLight,
    tertiaryContainer = AmberTertiaryContainerLight,
    onTertiaryContainer = AmberOnTertiaryContainerLight,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceContainerHighLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
)

private val MonochromeLightColorScheme = lightColorScheme(
    primary = Color(0xFF1F2421),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE1E5E2),
    onPrimaryContainer = Color(0xFF141816),
    secondary = Color(0xFF4B524E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6EAE7),
    onSecondaryContainer = Color(0xFF1A1E1C),
    tertiary = Color(0xFF5F6662),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEAECEB),
    onTertiaryContainer = Color(0xFF1B1F1D),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF141414),
    surface = Color(0xFFFAFAFA),
    onSurface = Color(0xFF141414),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F3F3),
    surfaceContainer = Color(0xFFECECEC),
    surfaceContainerHigh = Color(0xFFE4E4E4),
    onSurfaceVariant = Color(0xFF52525B),
    outline = Color(0xFF71717A),
    outlineVariant = Color(0xFFD4D4D8),
)

private val MonochromeDarkColorScheme = darkColorScheme(
    primary = Color(0xFFF4F4F5),
    onPrimary = Color(0xFF18181B),
    primaryContainer = Color(0xFF27272A),
    onPrimaryContainer = Color(0xFFF4F4F5),
    secondary = Color(0xFFD4D4D8),
    onSecondary = Color(0xFF18181B),
    secondaryContainer = Color(0xFF27272A),
    onSecondaryContainer = Color(0xFFE4E4E7),
    tertiary = Color(0xFFA1A1AA),
    onTertiary = Color(0xFF18181B),
    tertiaryContainer = Color(0xFF27272A),
    onTertiaryContainer = Color(0xFFE4E4E7),
    background = Color(0xFF111113),
    onBackground = Color(0xFFF4F4F5),
    surface = Color(0xFF111113),
    onSurface = Color(0xFFF4F4F5),
    surfaceContainerLowest = Color(0xFF0A0A0C),
    surfaceContainerLow = Color(0xFF18181B),
    surfaceContainer = Color(0xFF1F1F23),
    surfaceContainerHigh = Color(0xFF27272C),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = Color(0xFF71717A),
    outlineVariant = Color(0xFF3F3F46),
)

private fun customAccentColorScheme(
    swatchIndex: Int,
    darkTheme: Boolean,
): ColorScheme {
    val swatch = HabitPalette.swatchFor(swatchIndex)
    val accent = swatch.color(darkTheme)
    val container = swatch.container(darkTheme)
    return if (darkTheme) {
        DarkColorScheme.copy(
            primary = accent,
            onPrimary = Color(0xFF0B0E0D),
            primaryContainer = container,
            onPrimaryContainer = Color.White,
            secondary = accent.copy(alpha = 0.85f),
            secondaryContainer = container.copy(alpha = 0.85f),
        )
    } else {
        LightColorScheme.copy(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = container,
            onPrimaryContainer = Color(0xFF111815),
            secondary = accent.copy(alpha = 0.85f),
            secondaryContainer = container.copy(alpha = 0.85f),
        )
    }
}

private fun ColorScheme.withPureBlack(): ColorScheme = copy(
    background = PureBlackBackground,
    surface = PureBlackBackground,
    surfaceContainerLowest = PureBlackBackground,
    surfaceContainerLow = PureBlackSurfaceLow,
    surfaceContainer = PureBlackSurface,
    surfaceContainerHigh = PureBlackSurfaceHigh,
    surfaceContainerHighest = Color(0xFF24242A),
    outlineVariant = PureBlackOutline,
)

@Composable
fun OneAtATimeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorStyle: ColorStyle = ColorStyle.MATERIAL_YOU,
    customAccentIndex: Int = 0,
    pureBlack: Boolean = false,
    outlinesEnabled: Boolean = false,
    blurEnabled: Boolean = true,
    backgroundPattern: BackgroundPattern = BackgroundPattern.NONE,
    hapticsEnabled: Boolean = true,
    uiScale: Float = 1.0f,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val baseDensity = LocalDensity.current
    val clampedScale = uiScale.coerceIn(0.80f, 1.15f)
    val scaledDensity = remember(baseDensity.density, baseDensity.fontScale, clampedScale) {
        Density(
            density = baseDensity.density * clampedScale,
            fontScale = baseDensity.fontScale,
        )
    }

    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    val isPowerSave = powerManager?.isPowerSaveMode == true
    val effectiveBlur = blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !isPowerSave

    val baseScheme = when (colorStyle) {
        ColorStyle.MATERIAL_YOU -> when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }
        ColorStyle.MONOCHROME -> if (darkTheme) MonochromeDarkColorScheme else MonochromeLightColorScheme
        ColorStyle.CUSTOM -> customAccentColorScheme(customAccentIndex, darkTheme)
    }

    val finalScheme = if (darkTheme && pureBlack) baseScheme.withPureBlack() else baseScheme

    val expressiveStyle = ExpressiveUiStyle(
        isDark = darkTheme,
        pureBlack = darkTheme && pureBlack,
        outlinesEnabled = outlinesEnabled,
        effectiveBlurEnabled = effectiveBlur,
        backgroundPattern = backgroundPattern,
        hapticsEnabled = hapticsEnabled,
        uiScale = clampedScale,
    )

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalExpressiveStyle provides expressiveStyle,
    ) {
        MaterialTheme(
            colorScheme = finalScheme,
            typography = Typography,
            content = content,
        )
    }
}
