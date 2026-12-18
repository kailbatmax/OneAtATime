package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light fallback palette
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

// Dark fallback palette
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

// AMOLED Pure Black surface tokens
val PureBlackBackground = Color(0xFF000000)
val PureBlackSurfaceLow = Color(0xFF09090B)
val PureBlackSurface = Color(0xFF111114)
val PureBlackSurfaceHigh = Color(0xFF1A1A1F)
val PureBlackOutline = Color(0xFF2E2E36)

val WeeklyGoldAccentLight = Color(0xFFD97706)
val WeeklyGoldAccentDark = Color(0xFFFBBF24)

data class HabitColorSwatch(
    val index: Int,
    val label: String,
    val lightColor: Color,
    val darkColor: Color,
    val containerLight: Color,
    val containerDark: Color,
) {
    fun color(isDark: Boolean): Color = if (isDark) darkColor else lightColor
    fun container(isDark: Boolean): Color = if (isDark) containerDark else containerLight
}

object HabitPalette {
    val swatches: List<HabitColorSwatch> = listOf(
        HabitColorSwatch(0, "Esmeralda", Color(0xFF059669), Color(0xFF34D399), Color(0xFFD1FAE5), Color(0xFF064E3B)),
        HabitColorSwatch(1, "Coral", Color(0xFFE11D48), Color(0xFFFB7185), Color(0xFFFFE4E6), Color(0xFF881337)),
        HabitColorSwatch(2, "Índigo", Color(0xFF4F46E5), Color(0xFF818CF8), Color(0xFFE0E7FF), Color(0xFF312E81)),
        HabitColorSwatch(3, "Ámbar", Color(0xFFD97706), Color(0xFFFBBF24), Color(0xFFFEF3C7), Color(0xFF78350F)),
        HabitColorSwatch(4, "Turquesa", Color(0xFF0891B2), Color(0xFF22D3EE), Color(0xFFCFFAFE), Color(0xFF164E63)),
        HabitColorSwatch(5, "Violeta", Color(0xFF9333EA), Color(0xFFC084FC), Color(0xFFF3E8FF), Color(0xFF581C87)),
        HabitColorSwatch(6, "Lima", Color(0xFF65A30D), Color(0xFFA3E635), Color(0xFFECFCCB), Color(0xFF365314)),
        HabitColorSwatch(7, "Naranja", Color(0xFFEA580C), Color(0xFFFB923C), Color(0xFFFFEDD5), Color(0xFF7C2D12)),
        HabitColorSwatch(8, "Carmesí", Color(0xFFDC2626), Color(0xFFF87171), Color(0xFFFEE2E2), Color(0xFF7F1D1D)),
        HabitColorSwatch(9, "Menta", Color(0xFF0D9488), Color(0xFF2DD4BF), Color(0xFFCCFBF1), Color(0xFF134E4A)),
        HabitColorSwatch(10, "Azul cielo", Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFFE0F2FE), Color(0xFF0C4A6E)),
        HabitColorSwatch(11, "Cobalto", Color(0xFF2563EB), Color(0xFF60A5FA), Color(0xFFDBEAFE), Color(0xFF1E3A8A)),
        HabitColorSwatch(12, "Fucsia", Color(0xFFDB2777), Color(0xFFF472B6), Color(0xFFFCE7F3), Color(0xFF831843)),
        HabitColorSwatch(13, "Orquídea", Color(0xFFC026D3), Color(0xFFE879F9), Color(0xFFFAE8FF), Color(0xFF701A75)),
        HabitColorSwatch(14, "Terracota", Color(0xFFB45309), Color(0xFFF59E0B), Color(0xFFFEF3C7), Color(0xFF78350F)),
        HabitColorSwatch(15, "Pizarra", Color(0xFF475569), Color(0xFF94A3B8), Color(0xFFE2E8F0), Color(0xFF1E293B)),
    )

    fun swatchFor(index: Int): HabitColorSwatch =
        swatches[index.mod(swatches.size)]
}
