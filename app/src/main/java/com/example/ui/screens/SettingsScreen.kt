package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.BorderStyle
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Hexagon
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.ScatterPlot
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tour
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.local.ActivityCalendarEntity
import com.example.data.local.CycleTaskEntity
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppLauncherIcon
import com.example.data.preferences.BackgroundPattern
import com.example.data.preferences.CardSkin
import com.example.data.preferences.ColorStyle
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UiScalePreset
import com.example.data.preferences.WeekStartDay
import com.example.ui.MainUiState
import com.example.ui.components.ArchivedItemsDialog
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.HabitBadge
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
    onSetAppLanguage: (AppLanguage) -> Unit = {},
    onSetWidgetBgOpacity: (Float) -> Unit = {},
    onSetWidgetShowOutlines: (Boolean) -> Unit = {},
    onSetWidgetAccentOverride: (Int) -> Unit = {},
    onStartGuidedTour: () -> Unit = {},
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
    onTestDemoNotification: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    var clearConfirmStep by remember { mutableIntStateOf(0) }
    var showArchivedDialog by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    val normalizedQuery by remember {
        derivedStateOf { searchQuery.trim().lowercase() }
    }
    val isSearching by remember {
        derivedStateOf { normalizedQuery.isNotEmpty() }
    }

    var temaExpanded by remember { mutableStateOf(true) }
    var escalaExpanded by remember { mutableStateOf(false) }
    var efectosExpanded by remember { mutableStateOf(false) }
    var notificacionesExpanded by remember { mutableStateOf(false) }
    var datosExpanded by remember { mutableStateOf(false) }
    var acercaExpanded by remember { mutableStateOf(false) }

    val matchesTema by remember {
        derivedStateOf {
            normalizedQuery.isEmpty() || listOf(
                "tema", "modo", "sistema", "claro", "oscuro", "color", "dinámico",
                "dinamico", "mono", "acento", "negro", "amoled", "blanco", "cristal",
                "icono", "ícono", "app", "aplicación",
            ).any { it.contains(normalizedQuery) }
        }
    }
    val matchesEscala by remember {
        derivedStateOf {
            normalizedQuery.isEmpty() || listOf(
                "escala", "interfaz", "tamaño", "tamano", "densidad", "zoom",
                "compacta", "grande", "saludo", "frases", "háptica", "haptica",
                "vibración", "vibracion", "semana", "lunes", "domingo", "introducción",
                "introduccion", "onboarding", "guía", "guia", "idioma", "language", "tour",
            ).any { it.contains(normalizedQuery) }
        }
    }
    val matchesEfectos by remember {
        derivedStateOf {
            normalizedQuery.isEmpty() || listOf(
                "efecto", "efectos", "contorno", "contornos", "borde", "bordes",
                "desenfoque", "blur", "transparencia", "opacidad", "skin", "tarjeta",
                "tarjetas", "glass", "cristal", "neon", "neón", "minimal", "patrón",
                "patron", "fondo", "aleatorio", "puntos", "rejilla", "ondas", "hexágono",
                "hexagono", "mosaico", "tablero", "ruido", "botánico", "burbujas", "figuras",
                "grosor", "visibilidad",
            ).any { it.contains(normalizedQuery) }
        }
    }
    val matchesNotificaciones by remember {
        derivedStateOf {
            normalizedQuery.isEmpty() || listOf(
                "notificación", "notificacion", "notificaciones", "resumen", "semanal",
                "aviso", "alarma", "demo", "probar", "prueba", "widget", "inicio",
                "escritorio", "hábitos", "opacidad", "contorno", "acento",
            ).any { it.contains(normalizedQuery) }
        }
    }
    val matchesDatos by remember {
        derivedStateOf {
            normalizedQuery.isEmpty() || listOf(
                "datos", "respaldo", "copia", "seguridad", "exportar", "importar",
                "json", "archivo", "archivado", "archivados", "restaurar", "demo",
                "ejemplo", "prueba", "borrar", "eliminar", "historial",
            ).any { it.contains(normalizedQuery) }
        }
    }
    val matchesAcerca by remember {
        derivedStateOf {
            normalizedQuery.isEmpty() || listOf(
                "acerca", "about", "versión", "version", "github", "actualización",
                "actualizacion", "updates", "compilación", "build",
            ).any { it.contains(normalizedQuery) }
        }
    }
    val anyMatch = matchesTema || matchesEscala || matchesEfectos || matchesNotificaciones || matchesDatos || matchesAcerca

    val patternOptions = remember {
        listOf(
            Triple(BackgroundPattern.NONE, BackgroundPattern.NONE.label, Icons.Rounded.Block),
            Triple(BackgroundPattern.RANDOM, BackgroundPattern.RANDOM.label, Icons.Rounded.Shuffle),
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
    }

    val skinOptions = remember {
        listOf(
            Triple(CardSkin.CLASSIC, CardSkin.CLASSIC.label, Icons.Rounded.Layers),
            Triple(CardSkin.GLASS, CardSkin.GLASS.label, Icons.Rounded.BlurOn),
            Triple(CardSkin.NEON_AMOLED, CardSkin.NEON_AMOLED.label, Icons.Rounded.AutoAwesome),
            Triple(CardSkin.MINIMAL, CardSkin.MINIMAL.label, Icons.Rounded.BorderStyle),
        )
    }

    val scaleRows = remember { UiScalePreset.entries.chunked(2) }
    val patternRows = remember(patternOptions) { patternOptions.chunked(2) }
    val skinRows = remember(skinOptions) { skinOptions.chunked(2) }
    val archivedCount = uiState.archivedCalendars.size + uiState.archivedCycles.size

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
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (uiState.isDemoMode) {
            item(key = "demo_banner") {
                DemoModeBanner(
                    onExitDemoMode = onExitDemoMode,
                    onTestDemoNotification = onTestDemoNotification,
                )
            }
        }

        item(key = "header") {
            Text(
                text = "Apariencia y ajustes",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        // Quick Search Bar
        item(key = "search_bar") {
            val cardBg = style.cardContainerColor()
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Buscar ajustes (ej. opacidad, patrón, widget)…",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Buscar",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.testTag("settings_search_clear"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Limpiar búsqueda",
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = cardBg,
                    unfocusedContainerColor = cardBg,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_search_input"),
            )
        }

        if (!anyMatch) {
            item(key = "no_results") {
                ExpressiveCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp),
                        )
                        Text(
                            text = "Sin resultados para \"$searchQuery\"",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        TextButton(onClick = { searchQuery = "" }) {
                            Text("Ver todos los ajustes")
                        }
                    }
                }
            }
        }

        // Accordion 1: Tema y colores
        if (matchesTema) {
            item(key = "accordion_tema") {
                val themeSubtitle = when (uiState.appearance.themeMode) {
                    ThemeMode.SYSTEM -> "Sistema"
                    ThemeMode.LIGHT -> "Claro"
                    ThemeMode.DARK -> "Oscuro"
                } + " · " + uiState.appearance.colorStyle.let {
                    when (it) {
                        ColorStyle.MATERIAL_YOU -> "Dinámico"
                        ColorStyle.MONOCHROME -> "Mono"
                        ColorStyle.CUSTOM -> "Acento"
                    }
                }
                SettingsAccordionSection(
                    icon = Icons.Rounded.Palette,
                    title = "Tema y colores",
                    subtitle = themeSubtitle,
                    expanded = isSearching || temaExpanded,
                    onToggle = {
                        HapticEngine.click(context, style.hapticsEnabled, view)
                        temaExpanded = !temaExpanded
                    },
                    headerTestTag = "settings_accordion_tema",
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

        // Accordion 2: Escala e interfaz
        if (matchesEscala) {
            item(key = "accordion_escala") {
                val weekLabel = if (uiState.appearance.weekStartDay == WeekStartDay.MONDAY) "Lun" else "Dom"
                SettingsAccordionSection(
                    icon = Icons.Rounded.Tune,
                    title = "Escala e interfaz",
                    subtitle = "${(uiState.appearance.uiScale * 100).roundToInt()}% · Semana: $weekLabel",
                    expanded = isSearching || escalaExpanded,
                    onToggle = {
                        HapticEngine.click(context, style.hapticsEnabled, view)
                        escalaExpanded = !escalaExpanded
                    },
                    headerTestTag = "settings_accordion_escala",
                ) {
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

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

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

                    // Language selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.settings_language_label),
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = uiState.appearance.appLanguage == AppLanguage.SYSTEM,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSetAppLanguage(AppLanguage.SYSTEM)
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                                modifier = Modifier.testTag("language_system"),
                            ) {
                                Text(stringResource(R.string.theme_system), maxLines = 1, softWrap = false)
                            }
                            SegmentedButton(
                                selected = uiState.appearance.appLanguage == AppLanguage.ES,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSetAppLanguage(AppLanguage.ES)
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                                modifier = Modifier.testTag("language_es"),
                            ) {
                                Text(stringResource(R.string.language_es), maxLines = 1, softWrap = false)
                            }
                            SegmentedButton(
                                selected = uiState.appearance.appLanguage == AppLanguage.EN,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSetAppLanguage(AppLanguage.EN)
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                                modifier = Modifier.testTag("language_en"),
                            ) {
                                Text(stringResource(R.string.language_en), maxLines = 1, softWrap = false)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    ActionRowItem(
                        icon = Icons.Rounded.Tour,
                        title = stringResource(R.string.settings_start_tour),
                        subtitle = stringResource(R.string.settings_start_tour_desc),
                        onClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            onStartGuidedTour()
                        },
                        testTag = "start_guided_tour_button",
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    ActionRowItem(
                        icon = Icons.Rounded.PlayCircleOutline,
                        title = "Mostrar introducción",
                        subtitle = "Vuelve a ver la guía inicial",
                        onClick = onShowOnboarding,
                        testTag = "show_onboarding_button",
                    )
                }
            }
        }

        // Accordion 3: Efectos y patrones
        if (matchesEfectos) {
            item(key = "accordion_efectos") {
                val effectsSubtitle = "${uiState.appearance.cardSkin.label} · ${uiState.appearance.backgroundPattern.label} · ${(uiState.appearance.surfaceOpacity * 100).roundToInt()}%"
                SettingsAccordionSection(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Efectos y patrones",
                    subtitle = effectsSubtitle,
                    expanded = isSearching || efectosExpanded,
                    onToggle = {
                        HapticEngine.click(context, style.hapticsEnabled, view)
                        efectosExpanded = !efectosExpanded
                    },
                    headerTestTag = "settings_accordion_efectos",
                ) {
                    ExpressiveSwitchRow(
                        icon = Icons.Rounded.BorderStyle,
                        title = "Contornos",
                        subtitle = "Dibuja un borde fino en tarjetas (independiente del skin)",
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
                        title = "Desenfoque y cristal",
                        subtitle = "Aplica halos difuminados y translucidez en paneles y barra",
                        checked = uiState.appearance.blurEnabled,
                        onCheckedChange = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            onSetBlurEnabled(it)
                        },
                        testTag = "blur_switch",
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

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

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            skinRows.forEach { rowItems ->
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

                    // Expanded opacity slider 15%..100%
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
                            value = uiState.appearance.surfaceOpacity.coerceIn(0.15f, 1.0f),
                            onValueChange = { raw ->
                                val snapped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.15f, 1.0f)
                                val step = (snapped * 20f).roundToInt()
                                if (step != lastTickStep) {
                                    lastTickStep = step
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                }
                                onSetSurfaceOpacity(snapped)
                            },
                            valueRange = 0.15f..1.0f,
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
                                text = "Cristal (15%)",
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

                    // 12 balanced pattern options (6 rows x 2 columns) including RANDOM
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

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            patternRows.forEach { rowItems ->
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
                }
            }
        }

        // Accordion 4: Notificaciones y widget
        if (matchesNotificaciones) {
            item(key = "accordion_notificaciones") {
                val widgetCount = uiState.calendars.count { it.entity.showInWidget }
                val notifLabel = if (uiState.appearance.weeklySummaryEnabled) "Resumen activo" else "Resumen apagado"
                SettingsAccordionSection(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Notificaciones y widget",
                    subtitle = "$notifLabel · $widgetCount en widget",
                    expanded = isSearching || notificacionesExpanded,
                    onToggle = {
                        HapticEngine.click(context, style.hapticsEnabled, view)
                        notificacionesExpanded = !notificacionesExpanded
                    },
                    headerTestTag = "settings_accordion_notificaciones",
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

                    if (uiState.isDemoMode && onTestDemoNotification != null) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Modo prueba activo",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Envía una notificación real con botones de \"Marcar hecho\" y \"Posponer 30 min\" para probarlos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onTestDemoNotification()
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("demo_test_notification_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Probar notificación interactiva")
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Widgets,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Column {
                                Text(
                                    text = "Widget de inicio",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "Elige hasta 3 hábitos prioritarios para tu escritorio",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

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

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    // Widget customization controls
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(R.string.settings_widget_opacity),
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "${(uiState.appearance.widgetBgOpacity * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Slider(
                            value = uiState.appearance.widgetBgOpacity,
                            onValueChange = { onSetWidgetBgOpacity(it) },
                            valueRange = 0.25f..1.0f,
                            modifier = Modifier.testTag("widget_opacity_slider"),
                        )

                        ExpressiveSwitchRow(
                            icon = Icons.Rounded.BorderStyle,
                            title = stringResource(R.string.settings_widget_outlines),
                            subtitle = "1dp",
                            checked = uiState.appearance.widgetShowOutlines,
                            onCheckedChange = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                onSetWidgetShowOutlines(it)
                            },
                            testTag = "widget_outlines_switch",
                        )

                        Text(
                            text = stringResource(R.string.settings_widget_accent),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (uiState.appearance.widgetAccentOverride < 0) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            border = if (uiState.appearance.widgetAccentOverride < 0) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSetWidgetAccentOverride(-1)
                                }
                                .testTag("widget_accent_theme"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(R.string.settings_widget_accent_theme),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HabitPalette.swatches.forEachIndexed { idx, swatch ->
                                val swatchColor = swatch.color(style.isDark)
                                val selected = uiState.appearance.widgetAccentOverride == idx
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .then(
                                            if (selected) {
                                                Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                            } else {
                                                Modifier
                                            },
                                        )
                                        .clickable {
                                            HapticEngine.click(context, style.hapticsEnabled, view)
                                            onSetWidgetAccentOverride(idx)
                                        }
                                        .testTag("widget_accent_$idx"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Accordion 5: Datos y respaldos
        if (matchesDatos) {
            item(key = "accordion_datos") {
                val datosSubtitle = buildString {
                    append(if (archivedCount > 0) "$archivedCount archivados" else "Sin archivados")
                    append(" · Copia .json")
                    if (uiState.isDemoMode) append(" · Demo")
                }
                SettingsAccordionSection(
                    icon = Icons.Rounded.Restore,
                    title = "Datos y respaldos",
                    subtitle = datosSubtitle,
                    expanded = isSearching || datosExpanded,
                    onToggle = {
                        HapticEngine.click(context, style.hapticsEnabled, view)
                        datosExpanded = !datosExpanded
                    },
                    headerTestTag = "settings_accordion_datos",
                ) {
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

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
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
            }
        }

        // Accordion 6: Acerca de
        if (matchesAcerca) {
            item(key = "accordion_acerca") {
                val versionLabel = stringResource(
                    R.string.about_version_format,
                    BuildConfig.VERSION_NAME,
                    BuildConfig.VERSION_CODE,
                )
                SettingsAccordionSection(
                    icon = Icons.Rounded.Info,
                    title = stringResource(R.string.settings_section_about),
                    subtitle = "v${BuildConfig.VERSION_NAME}",
                    expanded = isSearching || acercaExpanded,
                    onToggle = {
                        HapticEngine.click(context, style.hapticsEnabled, view)
                        acercaExpanded = !acercaExpanded
                    },
                    headerTestTag = "settings_accordion_acerca",
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = versionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("about_version_text"),
                        )
                        Text(
                            text = stringResource(R.string.about_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    ActionRowItem(
                        icon = Icons.Rounded.OpenInNew,
                        title = stringResource(R.string.check_updates_github),
                        subtitle = "github.com/kailbatmax/OneAtATime",
                        onClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            runCatching {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://github.com/kailbatmax/OneAtATime"),
                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            }
                        },
                        testTag = "check_github_updates_button",
                    )
                }
            }
        }

        item(key = "bottom_spacer") {
            Spacer(Modifier.height(120.dp))
        }
    }

    if (showArchivedDialog) {
        ArchivedItemsDialog(
            archivedCalendars = uiState.archivedCalendars,
            archivedCycles = uiState.archivedCycles,
            onRestoreCalendar = onRestoreArchivedCalendar,
            onDeleteCalendar = onDeleteArchivedCalendar,
            onRestoreCycle = onRestoreArchivedCycle,
            onDeleteCycle = onDeleteArchivedCycle,
            onDismiss = { showArchivedDialog = false },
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
private fun SettingsAccordionSection(
    icon: ImageVector,
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    headerTestTag: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    val style = LocalExpressiveStyle.current
    val cardBg = style.cardContainerColor()
    val border = style.cardBorder()
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "accordion_chevron",
    )

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(durationMillis = 220)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = cardBg,
            contentColor = style.cardContentColor(cardBg),
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = style.cardElevation()),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (border != null) Modifier.border(border, RoundedCornerShape(24.dp)) else Modifier),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag(headerTestTag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Contraer" else "Expandir",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(rotation),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = tween(220)) + fadeIn(animationSpec = tween(180)),
                exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(animationSpec = tween(140)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    content()
                }
            }
        }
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
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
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
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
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
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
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
