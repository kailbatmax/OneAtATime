package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.MainUiState
import com.example.ui.ProgressRange
import com.example.ui.components.AccumulatedHeatmapCard
import com.example.ui.components.ConcentricRingsCard
import com.example.ui.components.ContextualHintBanner
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.RewindDialog
import com.example.ui.components.StackedBarChartCard
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.LocalExpressiveStyle
import com.example.ui.theme.WeeklyGoldAccentDark
import com.example.ui.theme.WeeklyGoldAccentLight
import com.example.util.HapticEngine
import com.example.util.SummaryImageExporter

@Composable
fun ProgressScreen(
    uiState: MainUiState,
    isExpandedLayout: Boolean = false,
    onSelectFilterCalendar: (Long?) -> Unit,
    onSelectRange: (ProgressRange) -> Unit,
    onSelectProgressYear: (Int) -> Unit = {},
    onStepProgressYear: (Int) -> Unit = { delta -> onSelectProgressYear(uiState.selectedProgressYear + delta) },
    onSetHeatmapVisibleWeeks: (Int) -> Unit = {},
    onOpenDaySheet: (Long) -> Unit,
    onDismissHint: () -> Unit,
    onExitDemoMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    var showRewindDialog by remember { mutableStateOf(false) }
    val primaryArgb = MaterialTheme.colorScheme.primary.toArgb()
    val selectedCalendar = uiState.calendars.firstOrNull { it.entity.id == uiState.selectedFilterCalendarId }
    val heatmapAccent = selectedCalendar?.let {
        HabitPalette.swatchFor(it.entity.colorIndex).color(style.isDark)
    } ?: MaterialTheme.colorScheme.primary
    val heatmapAccentArgb = heatmapAccent.toArgb()
    val goldAccent = if (style.isDark) WeeklyGoldAccentDark else WeeklyGoldAccentLight
    val maxRef = if (uiState.selectedFilterCalendarId == null) {
        uiState.calendars.size
    } else {
        1
    }

    val bestStreak = uiState.progress.bestOverallStreakDays
    val streakText = if (bestStreak == 1) "1 día" else "$bestStreak días"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (uiState.isDemoMode) {
            item {
                DemoModeBanner(onExitDemoMode = onExitDemoMode)
            }
        }

        if (!uiState.appearance.hasSeenProgresoHint) {
            item {
                AnimatedVisibility(
                    visible = !uiState.appearance.hasSeenProgresoHint,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    ContextualHintBanner(
                        text = "Consulta tu constancia del año y toca cualquier día para verlo o ajustarlo.",
                        onDismiss = onDismissHint,
                        dismissTestTag = "dismiss_progreso_hint",
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Progreso",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        IconButton(
                            onClick = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                onStepProgressYear(-1)
                            },
                            modifier = Modifier.testTag("prev_year_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Año anterior",
                            )
                        }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f, fill = false),
                        ) {
                            items(uiState.availableYears) { year ->
                                FilterChip(
                                    selected = uiState.selectedProgressYear == year,
                                    onClick = {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                        onSelectProgressYear(year)
                                    },
                                    label = {
                                        Text(
                                            text = "$year",
                                            fontWeight = if (uiState.selectedProgressYear == year) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    },
                                    modifier = Modifier.testTag("year_chip_$year"),
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                onStepProgressYear(1)
                            },
                            modifier = Modifier.testTag("next_year_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Año siguiente",
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        HapticEngine.click(context, style.hapticsEnabled, view)
                        showRewindDialog = true
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_rewind_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Ver mi Rewind ${uiState.selectedProgressYear}",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                if (uiState.calendars.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            FilterChip(
                                selected = uiState.selectedFilterCalendarId == null,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSelectFilterCalendar(null)
                                },
                                label = { Text("Todas", maxLines = 1, softWrap = false) },
                                modifier = Modifier.testTag("filter_chip_all"),
                            )
                        }
                        items(uiState.calendars, key = { it.entity.id }) { item ->
                            val c = HabitPalette.swatchFor(item.entity.colorIndex).color(style.isDark)
                            FilterChip(
                                selected = uiState.selectedFilterCalendarId == item.entity.id,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onSelectFilterCalendar(item.entity.id)
                                },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(c),
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.entity.name,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag("filter_chip_${item.entity.id}"),
                            )
                        }
                    }
                }
            }
        }

        // Hero Section: Annual Constancia first
        item {
            AccumulatedHeatmapCard(
                heatmapWeeks = uiState.progress.heatmapWeeks,
                maxReference = maxRef,
                accentColor = heatmapAccent,
                isSingleHabitFilter = selectedCalendar != null,
                notedDays = uiState.dailyNotes.keys,
                dailyNotes = uiState.dailyNotes,
                subtitleText = "Año ${uiState.selectedProgressYear}",
                visibleWeeks = uiState.appearance.heatmapVisibleWeeks,
                onVisibleWeeksChange = onSetHeatmapVisibleWeeks,
                onOpenDaySheet = onOpenDaySheet,
                onShareImage = {
                    SummaryImageExporter.shareHeatmapSummary(
                        context = context,
                        uiState = uiState,
                        isDark = style.isDark,
                        primaryArgb = primaryArgb,
                        accentArgb = heatmapAccentArgb,
                        isSingleHabit = selectedCalendar != null,
                        yearLabel = uiState.selectedProgressYear,
                    )
                },
            )
        }

        // Clean single-line KPI summary row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KpiMiniCard(
                    title = "Mejor racha",
                    value = streakText,
                    icon = Icons.Rounded.LocalFireDepartment,
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                KpiMiniCard(
                    title = "Metas sem.",
                    value = "${uiState.progress.weeklyGoalsMetCount}/${uiState.progress.totalCalendars}",
                    icon = Icons.Rounded.Star,
                    accent = goldAccent,
                    modifier = Modifier.weight(1f),
                )
                KpiMiniCard(
                    title = "Completados",
                    value = "${uiState.progress.totalCompletedMarks}",
                    icon = Icons.Rounded.CheckCircle,
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Secondary section: Rings & Bars below
        if (isExpandedLayout) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    ConcentricRingsCard(
                        summary = uiState.progress,
                        modifier = Modifier.weight(1f),
                    )
                    StackedBarChartCard(
                        bars = uiState.progress.dailyBars,
                        selectedRange = uiState.selectedRange,
                        maxStackReference = maxRef,
                        onSelectRange = onSelectRange,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            item {
                ConcentricRingsCard(summary = uiState.progress)
            }

            item {
                StackedBarChartCard(
                    bars = uiState.progress.dailyBars,
                    selectedRange = uiState.selectedRange,
                    maxStackReference = maxRef,
                    onSelectRange = onSelectRange,
                )
            }
        }

        item {
            Spacer(Modifier.height(120.dp))
        }
    }

    if (showRewindDialog) {
        RewindDialog(
            rewind = uiState.rewindSummary,
            onStepYear = onStepProgressYear,
            onDismiss = { showRewindDialog = false },
        )
    }
}

@Composable
private fun KpiMiniCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val kpiBg = style.cardContainerColor()
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = kpiBg,
            contentColor = style.cardContentColor(kpiBg),
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = style.cardElevation()),
    ) {
        val border = style.cardBorder()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (border != null) Modifier.border(border, RoundedCornerShape(20.dp)) else Modifier)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
