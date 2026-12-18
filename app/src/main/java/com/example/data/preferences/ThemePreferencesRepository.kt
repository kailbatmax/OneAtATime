package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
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

enum class ColorStyle {
    MATERIAL_YOU,
    MONOCHROME,
    CUSTOM,
}

enum class BackgroundPattern {
    NONE,
    DOTS,
    GRID,
}

enum class WeekStartDay {
    MONDAY,
    SUNDAY,
}

data class AppearancePreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorStyle: ColorStyle = ColorStyle.MATERIAL_YOU,
    val customAccentIndex: Int = 0,
    val pureBlack: Boolean = false,
    val outlinesEnabled: Boolean = false,
    val blurEnabled: Boolean = true,
    val backgroundPattern: BackgroundPattern = BackgroundPattern.NONE,
    val showGreeting: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val weekStartDay: WeekStartDay = WeekStartDay.MONDAY,
    val hasSeenOnboarding: Boolean = false,
)

class ThemePreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_STYLE = stringPreferencesKey("color_style")
        val CUSTOM_ACCENT_INDEX = intPreferencesKey("custom_accent_index")
        val PURE_BLACK = booleanPreferencesKey("pure_black")
        val OUTLINES_ENABLED = booleanPreferencesKey("outlines_enabled")
        val BLUR_ENABLED = booleanPreferencesKey("blur_enabled")
        val BACKGROUND_PATTERN = stringPreferencesKey("background_pattern")
        val SHOW_GREETING = booleanPreferencesKey("show_greeting")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val WEEK_START_DAY = stringPreferencesKey("week_start_day")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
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

        AppearancePreferences(
            themeMode = mode,
            colorStyle = style,
            customAccentIndex = prefs[Keys.CUSTOM_ACCENT_INDEX] ?: 0,
            pureBlack = prefs[Keys.PURE_BLACK] ?: false,
            outlinesEnabled = prefs[Keys.OUTLINES_ENABLED] ?: false,
            blurEnabled = prefs[Keys.BLUR_ENABLED] ?: true,
            backgroundPattern = pattern,
            showGreeting = prefs[Keys.SHOW_GREETING] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            weekStartDay = weekStart,
            hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING] ?: false,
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

    suspend fun setOutlinesEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OUTLINES_ENABLED] = enabled }
    }

    suspend fun setBlurEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BLUR_ENABLED] = enabled }
    }

    suspend fun setBackgroundPattern(pattern: BackgroundPattern) {
        context.dataStore.edit { it[Keys.BACKGROUND_PATTERN] = pattern.name }
    }

    suspend fun setShowGreeting(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_GREETING] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setWeekStartDay(day: WeekStartDay) {
        context.dataStore.edit { it[Keys.WEEK_START_DAY] = day.name }
    }

    suspend fun setHasSeenOnboarding(seen: Boolean) {
        context.dataStore.edit { it[Keys.HAS_SEEN_ONBOARDING] = seen }
    }
}
