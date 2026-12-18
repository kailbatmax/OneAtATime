package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light fallback palette — energetic athletic Material 3 tones
val EmeraldPrimaryLight = Color(0xFF006C4C)
val EmeraldOnPrimaryLight = Color(0xFFFFFFFF)
val EmeraldPrimaryContainerLight = Color(0xFF89F8C7)
val EmeraldOnPrimaryContainerLight = Color(0xFF002114)

val CobaltSecondaryLight = Color(0xFF285EA7)
val CobaltOnSecondaryLight = Color(0xFFFFFFFF)
val CobaltSecondaryContainerLight = Color(0xFFD6E3FF)
val CobaltOnSecondaryContainerLight = Color(0xFF001B3E)

val AmberTertiaryLight = Color(0xFF8A5000)
val AmberOnTertiaryLight = Color(0xFFFFFFFF)
val AmberTertiaryContainerLight = Color(0xFFFFDCBE)
val AmberOnTertiaryContainerLight = Color(0xFF2C1600)

val SurfaceLight = Color(0xFFF7FAF8)
val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFF1F5F2)
val SurfaceContainerLight = Color(0xFFEBEFEA)
val SurfaceContainerHighLight = Color(0xFFE5EAE4)
val OnSurfaceLight = Color(0xFF171D1A)
val OnSurfaceVariantLight = Color(0xFF404943)
val OutlineLight = Color(0xFF707973)
val OutlineVariantLight = Color(0xFFBFC9C2)

// Dark fallback palette — crisp midnight surfaces
val EmeraldPrimaryDark = Color(0xFF6CDBAC)
val EmeraldOnPrimaryDark = Color(0xFF003826)
val EmeraldPrimaryContainerDark = Color(0xFF005138)
val EmeraldOnPrimaryContainerDark = Color(0xFF89F8C7)

val CobaltSecondaryDark = Color(0xFFA9C7FF)
val CobaltOnSecondaryDark = Color(0xFF003063)
val CobaltSecondaryContainerDark = Color(0xFF00468C)
val CobaltOnSecondaryContainerDark = Color(0xFFD6E3FF)

val AmberTertiaryDark = Color(0xFFFFB870)
val AmberOnTertiaryDark = Color(0xFF492900)
val AmberTertiaryContainerDark = Color(0xFF693C00)
val AmberOnTertiaryContainerDark = Color(0xFFFFDCBE)

val SurfaceDark = Color(0xFF0F1512)
val SurfaceContainerLowestDark = Color(0xFF0A0F0D)
val SurfaceContainerLowDark = Color(0xFF171D1A)
val SurfaceContainerDark = Color(0xFF1B211E)
val SurfaceContainerHighDark = Color(0xFF252B28)
val OnSurfaceDark = Color(0xFFDFE4DF)
val OnSurfaceVariantDark = Color(0xFFBFC9C2)
val OutlineDark = Color(0xFF89938D)
val OutlineVariantDark = Color(0xFF404943)

val WeeklyGoldAccentLight = Color(0xFFD97706)
val WeeklyGoldAccentDark = Color(0xFFFBBF24)

data class HabitColorSwatch(
    val index: Int,
    val label: String,
    val lightColor: Color,
    val darkColor: Color,
    val containerLight: Color,
    val containerDark: Color,
    val hexLight: Long,
    val hexDark: Long,
) {
    fun color(isDark: Boolean): Color = if (isDark) darkColor else lightColor
    fun container(isDark: Boolean): Color = if (isDark) containerDark else containerLight
}

object HabitPalette {
    val swatches: List<HabitColorSwatch> = listOf(
        HabitColorSwatch(
            index = 0,
            label = "Esmeralda",
            lightColor = Color(0xFF059669),
            darkColor = Color(0xFF34D399),
            containerLight = Color(0xFFD1FAE5),
            containerDark = Color(0xFF064E3B),
            hexLight = 0xFF059669,
            hexDark = 0xFF34D399,
        ),
        HabitColorSwatch(
            index = 1,
            label = "Coral",
            lightColor = Color(0xFFE11D48),
            darkColor = Color(0xFFFB7185),
            containerLight = Color(0xFFFFE4E6),
            containerDark = Color(0xFF881337),
            hexLight = 0xFFE11D48,
            hexDark = 0xFFFB7185,
        ),
        HabitColorSwatch(
            index = 2,
            label = "Índigo",
            lightColor = Color(0xFF4F46E5),
            darkColor = Color(0xFF818CF8),
            containerLight = Color(0xFFE0E7FF),
            containerDark = Color(0xFF312E81),
            hexLight = 0xFF4F46E5,
            hexDark = 0xFF818CF8,
        ),
        HabitColorSwatch(
            index = 3,
            label = "Ámbar",
            lightColor = Color(0xFFD97706),
            darkColor = Color(0xFFFBBF24),
            containerLight = Color(0xFFFEF3C7),
            containerDark = Color(0xFF78350F),
            hexLight = 0xFFD97706,
            hexDark = 0xFFFBBF24,
        ),
        HabitColorSwatch(
            index = 4,
            label = "Turquesa",
            lightColor = Color(0xFF0891B2),
            darkColor = Color(0xFF22D3EE),
            containerLight = Color(0xFFCFFAFE),
            containerDark = Color(0xFF164E63),
            hexLight = 0xFF0891B2,
            hexDark = 0xFF22D3EE,
        ),
        HabitColorSwatch(
            index = 5,
            label = "Violeta",
            lightColor = Color(0xFF9333EA),
            darkColor = Color(0xFFC084FC),
            containerLight = Color(0xFFF3E8FF),
            containerDark = Color(0xFF581C87),
            hexLight = 0xFF9333EA,
            hexDark = 0xFFC084FC,
        ),
        HabitColorSwatch(
            index = 6,
            label = "Lima",
            lightColor = Color(0xFF65A30D),
            darkColor = Color(0xFFA3E635),
            containerLight = Color(0xFFECFCCB),
            containerDark = Color(0xFF365314),
            hexLight = 0xFF65A30D,
            hexDark = 0xFFA3E635,
        ),
        HabitColorSwatch(
            index = 7,
            label = "Naranja",
            lightColor = Color(0xFFEA580C),
            darkColor = Color(0xFFFB923C),
            containerLight = Color(0xFFFFEDD5),
            containerDark = Color(0xFF7C2D12),
            hexLight = 0xFFEA580C,
            hexDark = 0xFFFB923C,
        ),
    )

    fun swatchFor(index: Int): HabitColorSwatch =
        swatches[index.mod(swatches.size)]
}
