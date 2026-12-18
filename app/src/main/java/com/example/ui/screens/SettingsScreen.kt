package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BorderStyle
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Hexagon
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.ScatterPlot
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityCalendarEntity
import com.example.data.local.CycleTaskEntity
import com.example.data.preferences.AppLauncherIcon
import com.example.data.preferences.BackgroundPattern
import com.example.data.preferences.CardSkin
import com.example.data.preferences.ColorStyle
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UiScalePreset
import com.example.data.preferences.WeekStartDay
import com.example.ui.MainUiState
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.HabitBadge
import com.example.ui.components.HabitIcons
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.LocalExpressiveStyle
import com.example.util.HapticEngine
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetColorStyle: (ColorStyle) -> Unit,
    onSetCustomAccentIndex: (Int) -> Unit,
    onSetPureBlack: (Boolean) -> Unit,
    onSetPureWhiteGlass: (Boolean) -> Unit = {},
    onSetOutlinesEnabled: (Boolean) -> Unit,
    onSetBlurEnabled: (Boolean) -> Unit,
    onSetBackgroundPattern: (BackgroundPattern) -> Unit,
    onSetPatternIntensity: (Float) -> Unit = {},
    onSetShowGreeting: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetWeeklySummaryEnabled: (Boolean) -> Unit = {},
    onSetWeekStartDay: (WeekStartDay) -> Unit,
    onSetUiScale: (Float) -> Unit,
    onSetCardSkin: (CardSkin) -> Unit,
    onSetSurfaceOpacity: (Float) -> Unit,
    onSetAppLauncherIcon: (AppLauncherIcon) -> Unit = {},
    onToggleWidgetVisibility: (ActivityCalendarEntity, Boolean) -> Unit,
    onRestoreArchivedCalendar: (ActivityCalendarEntity) -> Unit,
    onDeleteArchivedCalendar: (ActivityCalendarEntity) -> Unit,
    onRestoreArchivedCycle: (CycleTaskEntity) -> Unit,
    onDeleteArchivedCycle: (CycleTaskEntity) -> Unit,
    onShowOnboarding: () -> Unit,
    onEnterDemoMode: () -> Unit,
    onExitDemoMode: () -> Unit,
    onExportBackupJson: suspend () -> String,
    onImportBackupJson: suspend (String) -> Result<Int>,
    onClearAllData: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    // Double confirmation dialog step: 0 = hidden, 1 = first prompt, 2 = final confirmation
    var clearConfirmStep by remember { mutableIntStateOf(0) }
    var showArchivedDialog by remember { mutableStateOf(false) }

    val weeklyNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            onSetWeeklySummaryEnabled(true)
            onShowMessage("Resumen semanal activado")
        } else {
            onSetWeeklySummaryEnabled(false)
            onShowMessage("Activa notificaciones para recibir el resumen")
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onExportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    onShowMessage("Copia de seguridad guardada")
                }.onFailure {
                    onShowMessage("No se pudo guardar la copia")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader().readText()
                    }
                }.getOrNull()
                if (raw.isNullOrBlank()) {
                    onShowMessage("Archivo inválido o vacío")
                } else {
                    onImportBackupJson(raw)
                        .onSuccess { count -> onShowMessage("Se restauraron $count actividades") }
                        .onFailure { onShowMessage("El archivo no es una copia válida") }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        if (uiState.isDemoMode) {
            item {
                DemoModeBanner(onExitDemoMode = onExitDemoMode)
            }
        }

        item {
            Text(
                text = "Apariencia y ajustes",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        // Section 1: Tema, escala y estilo de color
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(icon = Icons.Rounded.Palette, title = "Tema")

                ExpressiveCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "Modo del tema",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ExpressivePillChoice(
                                icon = Icons.Rounded.PhoneAndroid,
                                label = "Sistema",
                                selected = uiState.appearance.themeMode == ThemeMode.SYSTEM,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSetThemeMode(ThemeMode.SYSTEM)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_system"),
                            )
                            ExpressivePillChoice(
                                icon = Icons.Rounded.LightMode,
                                label = "Claro",
                                selected = uiState.appearance.themeMode == ThemeMode.LIGHT,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSetThemeMode(ThemeMode.LIGHT)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_light"),
                            )
                            ExpressivePillChoice(
                                icon = Icons.Rounded.DarkMode,
                                label = "Oscuro",
                                selected = uiState.appearance.themeMode == ThemeMode.DARK,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSetThemeMode(ThemeMode.DARK)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_dark"),
                            )
                        }

                        Text(
                            text = "Estilo de color",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ExpressivePillChoice(
                                icon = Icons.Rounded.AutoAwesome,
                                label = "Dinámico",
                                selected = uiState.appearance.colorStyle == ColorStyle.MATERIAL_YOU,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSetColorStyle(ColorStyle.MATERIAL_YOU)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("color_style_material_you"),
                            )
                            ExpressivePillChoice(
                                icon = Icons.Rounded.Contrast,
                                label = "Mono",
                                selected = uiState.appearance.colorStyle == ColorStyle.MONOCHROME,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSetColorStyle(ColorStyle.MONOCHROME)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("color_style_monochrome"),
                            )
                            ExpressivePillChoice(
                                icon = Icons.Rounded.Palette,
                                label = "Acento",
                                selected = uiState.appearance.colorStyle == ColorStyle.CUSTOM,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSetColorStyle(ColorStyle.CUSTOM)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("color_style_custom"),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Color de acento",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                HabitPalette.swatches.forEach { swatch ->
                                    val selected = uiState.appearance.colorStyle == ColorStyle.CUSTOM &&
                                        uiState.appearance.customAccentIndex == swatch.index
                                    val color = swatch.color(style.isDark)
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(color)
                                            .then(
                                                if (selected) {
                                                    Modifier.border(
                                                        2.5.dp,
                                                        MaterialTheme.colorScheme.onSurface,
                                                        RoundedCornerShape(11.dp),
                                                    )
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .clickable {
                                                HapticEngine.click(context, style.hapticsEnabled, view)
                                                onSetCustomAccentIndex(swatch.index)
                                            }
                                            .testTag("accent_swatch_${swatch.index}"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = swatch.label,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        // UI Scale selector (Muy compacta 85%, Compacta 92%, Normal 100%, Grande 110%)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FormatSize,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "Escala de interfaz",
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                        Text(
                                            text = "Ajusta tamaño general y densidad",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        text = "${(uiState.appearance.uiScale * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            val scaleRows = UiScalePreset.entries.chunked(2)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                scaleRows.forEach { rowPresets ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        rowPresets.forEach { preset ->
                                            val selected = abs(uiState.appearance.uiScale - preset.scale) < 0.02f
                                            UiScalePill(
                                                preset = preset,
                                                selected = selected,
                                                onClick = {
                                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                                    onSetUiScale(preset.scale)
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("ui_scale_${preset.name.lowercase()}"),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        if (style.isDark) {
                            ExpressiveSwitchRow(
                                icon = Icons.Rounded.DarkMode,
                                title = "Negro puro (AMOLED)",
                                subtitle = "Utiliza fondos realmente negros en modo oscuro",
                                checked = uiState.appearance.pureBlack,
                                onCheckedChange = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSetPureBlack(it)
                                },
                                testTag = "pure_black_switch",
                            )
                        } else {
                            ExpressiveSwitchRow(
                                icon = Icons.Rounded.LightMode,
                                title = "Blanco puro / Cristal luminoso",
                                subtitle = "Fondo blanco puro con tarjetas translúcidas y bordes suaves",
                                checked = uiState.appearance.pureWhiteGlass,
                                onCheckedChange = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSetPureWhiteGlass(it)
                                },
                                testTag = "pure_white_glass_switch",
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        // App Launcher Icon Selector (4 variants)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column {
                                Text(
                                    text = "Ícono de la aplicación",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "Cambia el ícono en tu pantalla de inicio",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AppLauncherIcon.entries.forEach { variant ->
                                    val selected = uiState.appearance.appLauncherIcon == variant
                                    LauncherIconPreviewOption(
                                        variant = variant,
                                        selected = selected,
                                        onClick = {
                                            HapticEngine.click(context, style.hapticsEnabled, view)
                                            onSetAppLauncherIcon(variant)
                                            onShowMessage("Ícono cambiado a ${variant.label}")
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("app_icon_${variant.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Efectos visuales
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(icon = Icons.Rounded.AutoAwesome, title = "Efectos")

                ExpressiveCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        ExpressiveSwitchRow(
                            icon = Icons.Rounded.BorderStyle,
                            title = "Contornos",
                            subtitle = "Dibuja un borde fino alrededor de tarjetas y paneles",
                            checked = uiState.appearance.outlinesEnabled,
                            onCheckedChange = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                onSetOutlinesEnabled(it)
                            },
                            testTag = "outlines_switch",
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        ExpressiveSwitchRow(
                            icon = Icons.Rounded.BlurOn,
                            title = "Desenfoque y transparencias",
                            subtitle = "Aplica translucidez en la barra flotante y encabezados",
                            checked = uiState.appearance.blurEnabled,
                            onCheckedChange = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                onSetBlurEnabled(it)
                            },
                            testTag = "blur_switch",
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        // Card Skins selector
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Style,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column {
                                    Text(
                                        text = "Skin de tarjetas",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "Cambia el acabado visual de paneles y tarjetas",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            val skinOptions = listOf(
                                Triple(CardSkin.CLASSIC, CardSkin.CLASSIC.label, Icons.Rounded.Layers),
                                Triple(CardSkin.GLASS, CardSkin.GLASS.label, Icons.Rounded.BlurOn),
                                Triple(CardSkin.NEON_AMOLED, CardSkin.NEON_AMOLED.label, Icons.Rounded.AutoAwesome),
                                Triple(CardSkin.MINIMAL, CardSkin.MINIMAL.label, Icons.Rounded.BorderStyle),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                skinOptions.chunked(2).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        rowItems.forEach { (skin, label, icon) ->
                                            ExpressivePillChoice(
                                                icon = icon,
                                                label = label,
                                                selected = uiState.appearance.cardSkin == skin,
                                                onClick = {
                                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                                    onSetCardSkin(skin)
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("card_skin_${skin.name.lowercase()}"),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        // Surface Opacity / Transparency Slider
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Opacity,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "Nivel de transparencia",
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                        Text(
                                            text = "Opacidad de tarjetas y barra flotante",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        text = "${(uiState.appearance.surfaceOpacity * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                            .testTag("surface_opacity_badge"),
                                    )
                                }
                            }

                            var lastTickStep by remember(uiState.appearance.surfaceOpacity) {
                                mutableIntStateOf((uiState.appearance.surfaceOpacity * 20f).roundToInt())
                            }
                            Slider(
                                value = uiState.appearance.surfaceOpacity,
                                onValueChange = { raw ->
                                    val snapped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.30f, 1.0f)
                                    val step = (snapped * 20f).roundToInt()
                                    if (step != lastTickStep) {
                                        lastTickStep = step
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                    }
                                    onSetSurfaceOpacity(snapped)
                                },
                                valueRange = 0.30f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                    inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("surface_opacity_slider"),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Translúcido (30%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                Text(
                                    text = "Sólido (100%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GridOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Patrón de fondo",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            }

                            val patternOptions = listOf(
                                Triple(BackgroundPattern.NONE, BackgroundPattern.NONE.label, Icons.Rounded.Block),
                                Triple(BackgroundPattern.DOTS, BackgroundPattern.DOTS.label, Icons.Rounded.Grain),
                                Triple(BackgroundPattern.GRID, BackgroundPattern.GRID.label, Icons.Rounded.GridOn),
                                Triple(BackgroundPattern.WAVES, BackgroundPattern.WAVES.label, Icons.Rounded.Waves),
                                Triple(BackgroundPattern.HEXAGONS, BackgroundPattern.HEXAGONS.label, Icons.Rounded.Hexagon),
                                Triple(BackgroundPattern.MOSAIC, BackgroundPattern.MOSAIC.label, Icons.Rounded.ViewQuilt),
                                Triple(BackgroundPattern.CHECKERBOARD, BackgroundPattern.CHECKERBOARD.label, Icons.Rounded.GridView),
                                Triple(BackgroundPattern.NOISE, BackgroundPattern.NOISE.label, Icons.Rounded.ScatterPlot),
                                Triple(BackgroundPattern.BOTANICAL, BackgroundPattern.BOTANICAL.label, Icons.Rounded.Eco),
                                Triple(BackgroundPattern.BLOBS, BackgroundPattern.BLOBS.label, Icons.Rounded.BubbleChart),
                                Triple(BackgroundPattern.SHAPES, BackgroundPattern.SHAPES.label, Icons.Rounded.Category),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                patternOptions.chunked(2).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        rowItems.forEach { (pattern, label, icon) ->
                                            ExpressivePillChoice(
                                                icon = icon,
                                                label = label,
                                                selected = uiState.appearance.backgroundPattern == pattern,
                                                onClick = {
                                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                                    onSetBackgroundPattern(pattern)
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("pattern_${pattern.name.lowercase()}"),
                                            )
                                        }
                                        if (rowItems.size == 1) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            if (uiState.appearance.backgroundPattern != BackgroundPattern.NONE) {
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Grosor / Visibilidad del patrón",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                    ) {
                                        Text(
                                            text = "${(uiState.appearance.patternIntensity * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                Slider(
                                    value = uiState.appearance.patternIntensity,
                                    onValueChange = { raw ->
                                        onSetPatternIntensity(raw.coerceIn(0.15f, 1.0f))
                                    },
                                    valueRange = 0.15f..1.0f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary,
                                        inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("pattern_intensity_slider"),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Ultra sutil",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "Marcado",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        ExpressiveSwitchRow(
                            icon = Icons.Rounded.WavingHand,
                            title = "Frases de saludo",
                            subtitle = "Muestra un saludo breve en la pantalla principal",
                            checked = uiState.appearance.showGreeting,
                            onCheckedChange = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                onSetShowGreeting(it)
                            },
                            testTag = "greeting_switch",
                        )
                    }
                }
            }
        }

        // Section 3: Preferencias y Widget
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(icon = Icons.Rounded.Tune, title = "Preferencias")

                ExpressiveCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        ExpressiveSwitchRow(
                            icon = Icons.Rounded.Vibration,
                            title = "Respuesta háptica",
                            subtitle = "Vibración sutil al marcar hábitos y contadores",
                            checked = uiState.appearance.hapticsEnabled,
                            onCheckedChange = {
                                HapticEngine.click(context, it, view)
                                onSetHapticsEnabled(it)
                            },
                            testTag = "haptics_switch",
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Inicio de semana",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                SegmentedButton(
                                    selected = uiState.appearance.weekStartDay == WeekStartDay.MONDAY,
                                    onClick = {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                        onSetWeekStartDay(WeekStartDay.MONDAY)
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                    modifier = Modifier.testTag("week_start_monday"),
                                ) {
                                    Text("Lunes", maxLines = 1, softWrap = false)
                                }
                                SegmentedButton(
                                    selected = uiState.appearance.weekStartDay == WeekStartDay.SUNDAY,
                                    onClick = {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                        onSetWeekStartDay(WeekStartDay.SUNDAY)
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                    modifier = Modifier.testTag("week_start_sunday"),
                                ) {
                                    Text("Domingo", maxLines = 1, softWrap = false)
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onShowOnboarding() }
                                .padding(vertical = 6.dp)
                                .testTag("show_onboarding_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircleOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Column {
                                    Text("Mostrar introducción", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Vuelve a ver la guía inicial",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Section 3b: Notificaciones
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(icon = Icons.Rounded.NotificationsActive, title = "Notificaciones")

                ExpressiveCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ExpressiveSwitchRow(
                            icon = Icons.Rounded.NotificationsActive,
                            title = "Resumen semanal inteligente",
                            subtitle = "Recibe cada domingo un balance breve y motivador de tu semana",
                            checked = uiState.appearance.weeklySummaryEnabled,
                            onCheckedChange = { enabled ->
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS,
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        onSetWeeklySummaryEnabled(true)
                                    } else {
                                        weeklyNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    onSetWeeklySummaryEnabled(enabled)
                                }
                            },
                            testTag = "weekly_summary_switch",
                        )
                    }
                }
            }
        }

        // Section 4: Widget
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(icon = Icons.Rounded.Widgets, title = "Widget de inicio")

                ExpressiveCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Elige hasta 3 hábitos prioritarios para ver su semana y marcarlos desde tu escritorio.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (uiState.calendars.isEmpty()) {
                            Text(
                                text = "Aún no tienes actividades creadas",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            uiState.calendars.forEach { item ->
                                val color = HabitPalette.swatchFor(item.entity.colorIndex).color(style.isDark)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            HapticEngine.click(context, style.hapticsEnabled, view)
                                            onToggleWidgetVisibility(item.entity, !item.entity.showInWidget)
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        HabitBadge(entity = item.entity, accent = color, modifier = Modifier.size(36.dp))
                                        Text(
                                            text = item.entity.name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Switch(
                                        checked = item.entity.showInWidget,
                                        onCheckedChange = {
                                            HapticEngine.click(context, style.hapticsEnabled, view)
                                            onToggleWidgetVisibility(item.entity, it)
                                        },
                                        modifier = Modifier.testTag("widget_switch_${item.entity.id}"),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 5: Respaldo y datos
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(icon = Icons.Rounded.Restore, title = "Copia de seguridad y datos")

                ExpressiveCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val archivedCount = uiState.archivedCalendars.size + uiState.archivedCycles.size
                        ActionRowItem(
                            icon = Icons.Rounded.Inventory2,
                            title = if (archivedCount > 0) {
                                "Elementos archivados ($archivedCount)"
                            } else {
                                "Elementos archivados"
                            },
                            subtitle = if (archivedCount > 0) {
                                "Restaura o elimina hábitos y ciclos ocultos"
                            } else {
                                "Aquí aparecerán los hábitos o ciclos que archives"
                            },
                            onClick = { showArchivedDialog = true },
                            testTag = "archived_items_button",
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        ActionRowItem(
                            icon = Icons.Rounded.Upload,
                            title = "Exportar copia (.json)",
                            subtitle = "Guarda tus hábitos e historial en un archivo",
                            onClick = { exportLauncher.launch("one_at_a_time_respaldo.json") },
                            testTag = "export_backup_button",
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        ActionRowItem(
                            icon = Icons.Rounded.Download,
                            title = "Importar copia (.json)",
                            subtitle = "Restaura tus actividades desde un archivo previo",
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            testTag = "import_backup_button",
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        ActionRowItem(
                            icon = Icons.Rounded.Science,
                            title = if (uiState.isDemoMode) "Salir del ejemplo" else "Explorar con datos de prueba",
                            subtitle = if (uiState.isDemoMode) {
                                "Vuelve a tus datos reales sin perder nada"
                            } else {
                                "Prueba las gráficas con actividades de ejemplo sin tocar tus datos"
                            },
                            onClick = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                if (uiState.isDemoMode) onExitDemoMode() else onEnterDemoMode()
                            },
                            testTag = "demo_mode_button",
                        )
                    }
                }
            }
        }

        // Discreet delete all at the bottom with double confirmation
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                TextButton(
                    onClick = { clearConfirmStep = 1 },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                    ),
                    modifier = Modifier.testTag("settings_clear_all_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Borrar todo el historial")
                }
            }
        }

        item {
            Spacer(Modifier.height(120.dp))
        }
    }

    if (showArchivedDialog) {
        val archivedCals = uiState.archivedCalendars
        val archivedCycles = uiState.archivedCycles
        AlertDialog(
            onDismissRequest = { showArchivedDialog = false },
            title = { Text("Elementos archivados") },
            text = {
                if (archivedCals.isEmpty() && archivedCycles.isEmpty()) {
                    Text(
                        text = "No tienes hábitos ni ciclos archivados. Mantén presionada cualquier tarjeta para archivarla sin perder su historial.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        archivedCals.forEach { cal ->
                            val accent = HabitPalette.swatchFor(cal.colorIndex).color(style.isDark)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    HabitBadge(entity = cal, accent = accent, modifier = Modifier.size(32.dp))
                                    Column {
                                        Text(
                                            text = cal.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "Hábito",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onRestoreArchivedCalendar(cal) },
                                        modifier = Modifier.testTag("restore_archived_cal_${cal.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Unarchive,
                                            contentDescription = "Restaurar",
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteArchivedCalendar(cal) },
                                        modifier = Modifier.testTag("delete_archived_cal_${cal.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Eliminar",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                        archivedCycles.forEach { cycle ->
                            val accent = HabitPalette.swatchFor(cycle.colorIndex).color(style.isDark)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        val emoji = cycle.emoji?.takeIf { it.isNotBlank() }
                                        if (emoji != null) {
                                            Text(emoji)
                                        } else {
                                            Icon(
                                                imageVector = HabitIcons.iconFor(cycle.iconKey),
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = cycle.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "Ciclo",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onRestoreArchivedCycle(cycle) },
                                        modifier = Modifier.testTag("restore_archived_cycle_${cycle.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Unarchive,
                                            contentDescription = "Restaurar",
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteArchivedCycle(cycle) },
                                        modifier = Modifier.testTag("delete_archived_cycle_${cycle.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Eliminar",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showArchivedDialog = false }) {
                    Text("Cerrar")
                }
            },
        )
    }

    if (clearConfirmStep == 1) {
        AlertDialog(
            onDismissRequest = { clearConfirmStep = 0 },
            title = { Text("¿Borrar todo el historial?") },
            text = {
                Text("Esta acción eliminará todas tus actividades y días completados guardados en este dispositivo.")
            },
            confirmButton = {
                TextButton(
                    onClick = { clearConfirmStep = 2 },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("clear_step1_continue"),
                ) {
                    Text("Continuar")
                }
            },
            dismissButton = {
                TextButton(onClick = { clearConfirmStep = 0 }) {
                    Text("Cancelar")
                }
            },
        )
    } else if (clearConfirmStep == 2) {
        AlertDialog(
            onDismissRequest = { clearConfirmStep = 0 },
            title = { Text("Confirmación final") },
            text = {
                Text("¿Estás completamente seguro? No podrás deshacer este borrado a menos que tengas una copia en .json.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        clearConfirmStep = 0
                        onClearAllData()
                        onShowMessage("Historial eliminado")
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_clear_all_button"),
                ) {
                    Text("Sí, borrar todo")
                }
            },
            dismissButton = {
                TextButton(onClick = { clearConfirmStep = 0 }) {
                    Text("Conservar datos")
                }
            },
        )
    }
}

@Composable
private fun LauncherIconPreviewOption(
    variant: AppLauncherIcon,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when (variant) {
        AppLauncherIcon.CLASSIC -> Color(0xFF0E1D24)
        AppLauncherIcon.AMOLED -> Color(0xFF000000)
        AppLauncherIcon.NEON -> Color(0xFF0D041E)
        AppLauncherIcon.MONOCHROME -> Color(0xFF141416)
    }
    val tileColor = when (variant) {
        AppLauncherIcon.CLASSIC -> Color(0xFF2D7A68)
        AppLauncherIcon.AMOLED -> Color(0xFF1A4537)
        AppLauncherIcon.NEON -> Color(0xFF9B5DE5)
        AppLauncherIcon.MONOCHROME -> Color(0xFF52525B)
    }
    val heroColor = when (variant) {
        AppLauncherIcon.CLASSIC -> Color(0xFF34D399)
        AppLauncherIcon.AMOLED -> Color(0xFF34D399)
        AppLauncherIcon.NEON -> Color(0xFF00F5D4)
        AppLauncherIcon.MONOCHROME -> Color(0xFFFAFAFA)
    }

    val containerBg = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentFg = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerBg,
        contentColor = contentFg,
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .border(
                            width = 1.dp,
                            color = heroColor.copy(alpha = 0.42f),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                        for (r in 0..2) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
                                for (c in 0..2) {
                                    val isCenter = r == 1 && c == 1
                                    Box(
                                        modifier = Modifier
                                            .size(if (isCenter) 4.8.dp else 3.6.dp)
                                            .clip(CircleShape)
                                            .background(if (isCenter) heroColor else tileColor),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = when (variant) {
                    AppLauncherIcon.AMOLED -> "AMOLED"
                    AppLauncherIcon.MONOCHROME -> "Mono"
                    else -> variant.label
                },
                style = MaterialTheme.typography.labelSmall,
                color = contentFg,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun UiScalePill(
    preset: UiScalePreset,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = preset.percentLabel,
                style = MaterialTheme.typography.titleSmall,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = preset.label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ExpressiveCard(
    content: @Composable () -> Unit,
) {
    val style = LocalExpressiveStyle.current
    val cardBg = style.cardContainerColor()
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = cardBg,
            contentColor = style.cardContentColor(cardBg),
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = style.cardElevation()),
    ) {
        val border = style.cardBorder()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (border != null) Modifier.border(border, RoundedCornerShape(24.dp)) else Modifier),
        ) {
            content()
        }
    }
}

@Composable
private fun ExpressivePillChoice(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ExpressiveSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun ActionRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
