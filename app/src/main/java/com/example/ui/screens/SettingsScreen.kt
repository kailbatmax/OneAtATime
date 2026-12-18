package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.BorderStyle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityCalendarEntity
import com.example.data.preferences.BackgroundPattern
import com.example.data.preferences.ColorStyle
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.WeekStartDay
import com.example.ui.MainUiState
import com.example.ui.components.HabitBadge
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.LocalExpressiveStyle
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetColorStyle: (ColorStyle) -> Unit,
    onSetCustomAccentIndex: (Int) -> Unit,
    onSetPureBlack: (Boolean) -> Unit,
    onSetOutlinesEnabled: (Boolean) -> Unit,
    onSetBlurEnabled: (Boolean) -> Unit,
    onSetBackgroundPattern: (BackgroundPattern) -> Unit,
    onSetShowGreeting: (Boolean) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetWeekStartDay: (WeekStartDay) -> Unit,
    onToggleWidgetVisibility: (ActivityCalendarEntity, Boolean) -> Unit,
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
    val scope = rememberCoroutineScope()

    // Double confirmation dialog step: 0 = hidden, 1 = first prompt, 2 = final confirmation
    var clearConfirmStep by remember { mutableIntStateOf(0) }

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
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Text(
                text = "Apariencia y ajustes",
                style = MaterialTheme.typography.headlineMedium,
            )
        }

        // Section 1: Tema y estilo de color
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
                                onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_system"),
                            )
                            ExpressivePillChoice(
                                icon = Icons.Rounded.LightMode,
                                label = "Claro",
                                selected = uiState.appearance.themeMode == ThemeMode.LIGHT,
                                onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_light"),
                            )
                            ExpressivePillChoice(
                                icon = Icons.Rounded.DarkMode,
                                label = "Oscuro",
                                selected = uiState.appearance.themeMode == ThemeMode.DARK,
                                onClick = { onSetThemeMode(ThemeMode.DARK) },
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
                                label = "Material You",
                                selected = uiState.appearance.colorStyle == ColorStyle.MATERIAL_YOU,
                                onClick = { onSetColorStyle(ColorStyle.MATERIAL_YOU) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("color_style_material_you"),
                            )
                            ExpressivePillChoice(
                                icon = Icons.Rounded.Contrast,
                                label = "Mono",
                                selected = uiState.appearance.colorStyle == ColorStyle.MONOCHROME,
                                onClick = { onSetColorStyle(ColorStyle.MONOCHROME) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("color_style_monochrome"),
                            )
                            ExpressivePillChoice(
                                icon = Icons.Rounded.Palette,
                                label = "Acento",
                                selected = uiState.appearance.colorStyle == ColorStyle.CUSTOM,
                                onClick = { onSetColorStyle(ColorStyle.CUSTOM) },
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
                                            .clickable { onSetCustomAccentIndex(swatch.index) }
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

                        ExpressiveSwitchRow(
                            icon = Icons.Rounded.DarkMode,
                            title = "Negro puro",
                            subtitle = "Utiliza fondos realmente negros en pantallas oscuras",
                            checked = uiState.appearance.pureBlack,
                            onCheckedChange = onSetPureBlack,
                            testTag = "pure_black_switch",
                        )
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
                            onCheckedChange = onSetOutlinesEnabled,
                            testTag = "outlines_switch",
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        ExpressiveSwitchRow(
                            icon = Icons.Rounded.BlurOn,
                            title = "Desenfoque y transparencias",
                            subtitle = "Aplica translucidez en la barra flotante y encabezados",
                            checked = uiState.appearance.blurEnabled,
                            onCheckedChange = onSetBlurEnabled,
                            testTag = "blur_switch",
                        )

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
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                listOf(
                                    BackgroundPattern.NONE to "Ninguno",
                                    BackgroundPattern.DOTS to "Puntitos",
                                    BackgroundPattern.GRID to "Cuadrícula",
                                ).forEachIndexed { idx, (pattern, label) ->
                                    SegmentedButton(
                                        selected = uiState.appearance.backgroundPattern == pattern,
                                        onClick = { onSetBackgroundPattern(pattern) },
                                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                                        modifier = Modifier.testTag("pattern_${pattern.name.lowercase()}"),
                                    ) {
                                        Text(label, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        ExpressiveSwitchRow(
                            icon = Icons.Rounded.WavingHand,
                            title = "Frases de saludo",
                            subtitle = "Muestra un saludo breve en la pantalla principal",
                            checked = uiState.appearance.showGreeting,
                            onCheckedChange = onSetShowGreeting,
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
                            onCheckedChange = onSetHapticsEnabled,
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
                                    onClick = { onSetWeekStartDay(WeekStartDay.MONDAY) },
                                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                    modifier = Modifier.testTag("week_start_monday"),
                                ) {
                                    Text("Lunes", maxLines = 1, softWrap = false)
                                }
                                SegmentedButton(
                                    selected = uiState.appearance.weekStartDay == WeekStartDay.SUNDAY,
                                    onClick = { onSetWeekStartDay(WeekStartDay.SUNDAY) },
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
                                        onCheckedChange = { onToggleWidgetVisibility(item.entity, it) },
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
                            title = if (uiState.isDemoMode) "Salir del modo demo" else "Modo demo reversible",
                            subtitle = if (uiState.isDemoMode) {
                                "Vuelve a tus datos reales sin perder nada"
                            } else {
                                "Explora gráficas con ejemplos temporales en memoria"
                            },
                            onClick = {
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
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (style.pureBlack) 0.dp else 1.dp),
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
