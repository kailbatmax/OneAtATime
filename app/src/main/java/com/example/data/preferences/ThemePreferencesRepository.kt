package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "one_at_a_time_prefs")

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class AppLanguage(val code: String) {
    SYSTEM(""),
    ES("es"),
    EN("en"),
}

enum class ColorStyle {
    MATERIAL_YOU,
    MONOCHROME,
    CUSTOM,
}

enum class BackgroundPattern(val label: String) {
    NONE("Ninguno"),
    DOTS("Puntitos"),
    GRID("Cuadrícula"),
    WAVES("Ondas"),
    HEXAGONS("Panal"),
    MOSAIC("Mosaico"),
    CHECKERBOARD("Ajedrez"),
    NOISE("Pizarra"),
    BOTANICAL("Botánico"),
    BLOBS("Orgánico"),
    SHAPES("Formas"),
    RANDOM("Aleatorio"),
}

enum class WeekStartDay {
    MONDAY,
    SUNDAY,
}

enum class UiScalePreset(val scale: Float, val label: String, val percentLabel: String) {
    VERY_COMPACT(0.85f, "Muy compacta", "85%"),
    COMPACT(0.92f, "Compacta", "92%"),
    NORMAL(1.00f, "Normal", "100%"),
    LARGE(1.10f, "Grande", "110%"),
}

enum class CardSkin(val label: String) {
    CLASSIC("Clásico"),
    GLASS("Cristal"),
    NEON_AMOLED("Neón AMOLED"),
    MINIMAL("Minimal"),
}

data class AppearancePreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorStyle: ColorStyle = ColorStyle.MATERIAL_YOU,
    val customAccentIndex: Int = 0,
    val pureBlack: Boolean = false,
    val pureWhiteGlass: Boolean = false,
    val outlinesEnabled: Boolean = false,
    val blurEnabled: Boolean = true,
    val backgroundPattern: BackgroundPattern = BackgroundPattern.NONE,
    val patternIntensity: Float = 0.50f,
    val heatmapVisibleWeeks: Int = 16,
    val showGreeting: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val weeklySummaryEnabled: Boolean = false,
    val weekStartDay: WeekStartDay = WeekStartDay.MONDAY,
    val uiScale: Float = 1.0f,
    val cardSkin: CardSkin = CardSkin.CLASSIC,
    val surfaceOpacity: Float = 1.0f,
    val hasSeenOnboarding: Boolean = false,
    val hasSeenGuidedTour: Boolean = false,
    val hasSeenCiclosHint: Boolean = false,
    val hasSeenProgresoHint: Boolean = false,
    val appLauncherIcon: AppLauncherIcon = AppLauncherIcon.CLASSIC,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val widgetBgOpacity: Float = 0.96f,
    val widgetShowOutlines: Boolean = true,
    val widgetAccentOverride: Int = -1,
)

class ThemePreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_STYLE = stringPreferencesKey("color_style")
        val CUSTOM_ACCENT_INDEX = intPreferencesKey("custom_accent_index")
        val PURE_BLACK = booleanPreferencesKey("pure_black")
        val PURE_WHITE_GLASS = booleanPreferencesKey("pure_white_glass")
        val OUTLINES_ENABLED = booleanPreferencesKey("outlines_enabled")
        val BLUR_ENABLED = booleanPreferencesKey("blur_enabled")
        val BACKGROUND_PATTERN = stringPreferencesKey("background_pattern")
        val PATTERN_INTENSITY = floatPreferencesKey("pattern_intensity")
        val HEATMAP_VISIBLE_WEEKS = intPreferencesKey("heatmap_visible_weeks")
        val SHOW_GREETING = booleanPreferencesKey("show_greeting")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val WEEKLY_SUMMARY_ENABLED = booleanPreferencesKey("weekly_summary_enabled")
        val WEEK_START_DAY = stringPreferencesKey("week_start_day")
        val UI_SCALE = floatPreferencesKey("ui_scale")
        val CARD_SKIN = stringPreferencesKey("card_skin")
        val SURFACE_OPACITY = floatPreferencesKey("surface_opacity")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
        val HAS_SEEN_GUIDED_TOUR = booleanPreferencesKey("has_seen_guided_tour")
        val HAS_SEEN_CICLOS_HINT = booleanPreferencesKey("has_seen_ciclos_hint")
        val HAS_SEEN_PROGRESO_HINT = booleanPreferencesKey("has_seen_progreso_hint")
        val APP_LAUNCHER_ICON = stringPreferencesKey("app_launcher_icon")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val WIDGET_BG_OPACITY = floatPreferencesKey("widget_bg_opacity")
        val WIDGET_SHOW_OUTLINES = booleanPreferencesKey("widget_show_outlines")
        val WIDGET_ACCENT_OVERRIDE = intPreferencesKey("widget_accent_override")
    }

    val preferencesFlow: Flow<AppearancePreferences> = context.dataStore.data.map { prefs ->
        val mode = runCatching {
            ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)
        val style = runCatching {
            ColorStyle.valueOf(prefs[Keys.COLOR_STYLE] ?: ColorStyle.MATERIAL_YOU.name)
        }.getOrDefault(ColorStyle.MATERIAL_YOU)
        val pattern = runCatching {
            BackgroundPattern.valueOf(prefs[Keys.BACKGROUND_PATTERN] ?: BackgroundPattern.NONE.name)
        }.getOrDefault(BackgroundPattern.NONE)
        val weekStart = runCatching {
            WeekStartDay.valueOf(prefs[Keys.WEEK_START_DAY] ?: WeekStartDay.MONDAY.name)
        }.getOrDefault(WeekStartDay.MONDAY)
        val skin = runCatching {
            CardSkin.valueOf(prefs[Keys.CARD_SKIN] ?: CardSkin.CLASSIC.name)
        }.getOrDefault(CardSkin.CLASSIC)
        val launcherIcon = runCatching {
            AppLauncherIcon.valueOf(prefs[Keys.APP_LAUNCHER_ICON] ?: AppLauncherIcon.CLASSIC.name)
        }.getOrDefault(AppLauncherIcon.CLASSIC)
        val language = runCatching {
            AppLanguage.valueOf(prefs[Keys.APP_LANGUAGE] ?: AppLanguage.SYSTEM.name)
        }.getOrDefault(AppLanguage.SYSTEM)

        AppearancePreferences(
            themeMode = mode,
            colorStyle = style,
            customAccentIndex = prefs[Keys.CUSTOM_ACCENT_INDEX] ?: 0,
            pureBlack = prefs[Keys.PURE_BLACK] ?: false,
            pureWhiteGlass = prefs[Keys.PURE_WHITE_GLASS] ?: false,
            outlinesEnabled = prefs[Keys.OUTLINES_ENABLED] ?: false,
            blurEnabled = prefs[Keys.BLUR_ENABLED] ?: true,
            backgroundPattern = pattern,
            patternIntensity = (prefs[Keys.PATTERN_INTENSITY] ?: 0.50f).coerceIn(0.15f, 1.0f),
            heatmapVisibleWeeks = (prefs[Keys.HEATMAP_VISIBLE_WEEKS] ?: 16).coerceIn(8, 52),
            showGreeting = prefs[Keys.SHOW_GREETING] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            weeklySummaryEnabled = prefs[Keys.WEEKLY_SUMMARY_ENABLED] ?: false,
            weekStartDay = weekStart,
            uiScale = (prefs[Keys.UI_SCALE] ?: 1.0f).coerceIn(0.80f, 1.15f),
            cardSkin = skin,
            surfaceOpacity = (prefs[Keys.SURFACE_OPACITY] ?: 1.0f).coerceIn(0.15f, 1.0f),
            hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING] ?: false,
            hasSeenGuidedTour = prefs[Keys.HAS_SEEN_GUIDED_TOUR] ?: false,
            hasSeenCiclosHint = prefs[Keys.HAS_SEEN_CICLOS_HINT] ?: false,
            hasSeenProgresoHint = prefs[Keys.HAS_SEEN_PROGRESO_HINT] ?: false,
            appLauncherIcon = launcherIcon,
            appLanguage = language,
            widgetBgOpacity = (prefs[Keys.WIDGET_BG_OPACITY] ?: 0.96f).coerceIn(0.25f, 1.0f),
            widgetShowOutlines = prefs[Keys.WIDGET_SHOW_OUTLINES] ?: true,
            widgetAccentOverride = prefs[Keys.WIDGET_ACCENT_OVERRIDE] ?: -1,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setColorStyle(style: ColorStyle) {
        context.dataStore.edit { it[Keys.COLOR_STYLE] = style.name }
    }

    suspend fun setCustomAccentIndex(index: Int) {
        context.dataStore.edit {
            it[Keys.CUSTOM_ACCENT_INDEX] = index
            it[Keys.COLOR_STYLE] = ColorStyle.CUSTOM.name
        }
    }

    suspend fun setPureBlack(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PURE_BLACK] = enabled }
    }

    suspend fun setPureWhiteGlass(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PURE_WHITE_GLASS] = enabled }
    }

    suspend fun setOutlinesEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OUTLINES_ENABLED] = enabled }
    }

    suspend fun setBlurEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BLUR_ENABLED] = enabled }
    }

    suspend fun setBackgroundPattern(pattern: BackgroundPattern) {
        context.dataStore.edit { it[Keys.BACKGROUND_PATTERN] = pattern.name }
    }

    suspend fun setPatternIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.PATTERN_INTENSITY] = intensity.coerceIn(0.15f, 1.0f) }
    }

    suspend fun setHeatmapVisibleWeeks(weeks: Int) {
        context.dataStore.edit { it[Keys.HEATMAP_VISIBLE_WEEKS] = weeks.coerceIn(8, 52) }
    }

    suspend fun setShowGreeting(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_GREETING] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setWeeklySummaryEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WEEKLY_SUMMARY_ENABLED] = enabled }
    }

    suspend fun setWeekStartDay(day: WeekStartDay) {
        context.dataStore.edit { it[Keys.WEEK_START_DAY] = day.name }
    }

    suspend fun setUiScale(scale: Float) {
        context.dataStore.edit { it[Keys.UI_SCALE] = scale.coerceIn(0.80f, 1.15f) }
    }

    suspend fun setCardSkin(skin: CardSkin) {
        context.dataStore.edit { it[Keys.CARD_SKIN] = skin.name }
    }

    suspend fun setSurfaceOpacity(opacity: Float) {
        context.dataStore.edit { it[Keys.SURFACE_OPACITY] = opacity.coerceIn(0.15f, 1.0f) }
    }

    suspend fun setHasSeenOnboarding(seen: Boolean) {
        context.dataStore.edit { it[Keys.HAS_SEEN_ONBOARDING] = seen }
    }

    suspend fun setHasSeenGuidedTour(seen: Boolean) {
        context.dataStore.edit { it[Keys.HAS_SEEN_GUIDED_TOUR] = seen }
    }

    suspend fun setHasSeenCiclosHint(seen: Boolean) {
        context.dataStore.edit { it[Keys.HAS_SEEN_CICLOS_HINT] = seen }
    }

    suspend fun setHasSeenProgresoHint(seen: Boolean) {
        context.dataStore.edit { it[Keys.HAS_SEEN_PROGRESO_HINT] = seen }
    }

    suspend fun setAppLauncherIcon(icon: AppLauncherIcon) {
        context.dataStore.edit { it[Keys.APP_LAUNCHER_ICON] = icon.name }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    suspend fun setWidgetBgOpacity(opacity: Float) {
        context.dataStore.edit { it[Keys.WIDGET_BG_OPACITY] = opacity.coerceIn(0.25f, 1.0f) }
    }

    suspend fun setWidgetShowOutlines(show: Boolean) {
        context.dataStore.edit { it[Keys.WIDGET_SHOW_OUTLINES] = show }
    }

    suspend fun setWidgetAccentOverride(accentIndex: Int) {
        context.dataStore.edit { it[Keys.WIDGET_ACCENT_OVERRIDE] = accentIndex }
    }
}
