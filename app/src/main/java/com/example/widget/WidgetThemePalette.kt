package com.example.widget

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import androidx.glance.color.ColorProvider
import androidx.glance.unit.ColorProvider as GlanceColorProvider
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppearancePreferences
import com.example.data.preferences.ColorStyle
import com.example.data.preferences.ThemeMode
import com.example.ui.theme.HabitPalette
import java.util.Locale

data class WidgetThemePalette(
    val isDark: Boolean,
    val background: GlanceColorProvider,
    val rowBackground: GlanceColorProvider,
    val outline: GlanceColorProvider,
    val onSurface: GlanceColorProvider,
    val onSurfaceVariant: GlanceColorProvider,
    val accent: GlanceColorProvider,
    val accentSoftBg: GlanceColorProvider,
    val mutedDot: GlanceColorProvider,
    val emptyOutline: GlanceColorProvider,
    val gold: GlanceColorProvider,
    val showOutlines: Boolean,
)

object WidgetThemeResolver {
    fun resolve(context: Context, prefs: AppearancePreferences): WidgetThemePalette {
        val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val opacity = prefs.widgetBgOpacity.coerceIn(0.25f, 1.0f)

        val lightBg = Color(0xFFF8FAFC).copy(alpha = opacity)
        val lightRow = Color(0xFFFFFFFF).copy(alpha = (opacity + 0.04f).coerceAtMost(1f))
        val lightOutline = Color(0xFFCBD5E1)
        val lightText = Color(0xFF0F172A)
        val lightSubText = Color(0xFF334155)
        val lightMutedDot = Color(0xFFE2E8F0)

        val darkBgBase = if (prefs.pureBlack) Color(0xFF000000) else Color(0xFF111815)
        val darkRowBase = if (prefs.pureBlack) Color(0xFF121216) else Color(0xFF1B2320)
        val darkBg = darkBgBase.copy(alpha = opacity)
        val darkRow = darkRowBase.copy(alpha = (opacity + 0.04f).coerceAtMost(1f))
        val darkOutline = if (prefs.pureBlack) Color(0xFF2E2E36) else Color(0xFF33413B)
        val darkText = Color(0xFFF8FAFC)
        val darkSubText = Color(0xFFCBD5E1)
        val darkMutedDot = Color(0xFF27302C)

        val (accentLight, accentDark) = when {
            prefs.widgetAccentOverride >= 0 -> {
                val sw = HabitPalette.swatchFor(prefs.widgetAccentOverride)
                sw.lightColor to sw.darkColor
            }
            prefs.colorStyle == ColorStyle.MONOCHROME -> Color(0xFF0F172A) to Color(0xFFF4F4F5)
            prefs.colorStyle == ColorStyle.CUSTOM -> {
                val sw = HabitPalette.swatchFor(prefs.customAccentIndex)
                sw.lightColor to sw.darkColor
            }
            else -> Color(0xFF059669) to Color(0xFF34D399)
        }

        val softBgLight = accentLight.copy(alpha = 0.14f)
        val softBgDark = accentDark.copy(alpha = 0.22f)

        fun fixedOrDynamic(day: Color, night: Color): GlanceColorProvider = when (prefs.themeMode) {
            ThemeMode.LIGHT -> ColorProvider(day = day, night = day)
            ThemeMode.DARK -> ColorProvider(day = night, night = night)
            ThemeMode.SYSTEM -> ColorProvider(day = day, night = night)
        }

        val effectiveDark = when (prefs.themeMode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> systemDark
        }

        return WidgetThemePalette(
            isDark = effectiveDark,
            background = fixedOrDynamic(lightBg, darkBg),
            rowBackground = fixedOrDynamic(lightRow, darkRow),
            outline = fixedOrDynamic(lightOutline, darkOutline),
            onSurface = fixedOrDynamic(lightText, darkText),
            onSurfaceVariant = fixedOrDynamic(lightSubText, darkSubText),
            accent = fixedOrDynamic(accentLight, accentDark),
            accentSoftBg = fixedOrDynamic(softBgLight, softBgDark),
            mutedDot = fixedOrDynamic(lightMutedDot, darkMutedDot),
            emptyOutline = fixedOrDynamic(Color(0xFF94A3B8), Color(0xFF64748B)),
            gold = fixedOrDynamic(Color(0xFFD97706), Color(0xFFFBBF24)),
            showOutlines = prefs.widgetShowOutlines,
        )
    }

    fun localizedContext(base: Context, language: AppLanguage): Context {
        val code = when (language) {
            AppLanguage.SYSTEM -> return base
            AppLanguage.ES -> "es"
            AppLanguage.EN -> "en"
        }
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(code))
        return base.createConfigurationContext(config)
    }
}
