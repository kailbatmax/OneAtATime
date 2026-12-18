package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.MainUiState
import com.example.ui.ProgressRange
import com.example.ui.components.AccumulatedHeatmapCard
import com.example.ui.components.ConcentricRingsCard
import com.example.ui.components.StackedBarChartCard
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.WeeklyGoldAccentDark
import com.example.ui.theme.WeeklyGoldAccentLight

@Composable
fun ProgressScreen(
    uiState: MainUiState,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    isExpandedLayout: Boolean = false,
    onSelectFilterCalendar: (Long?) -> Unit,
    onSelectRange: (ProgressRange) -> Unit,
    onOpenDaySheet: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val goldAccent = if (isDarkTheme) WeeklyGoldAccentDark else WeeklyGoldAccentLight
    val maxRef = if (uiState.selectedFilterCalendarId == null) {
        uiState.calendars.size
    } else {
        1
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.progress_title),
                    style = MaterialTheme.typography.headlineMedium,
                )

                if (uiState.calendars.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item {
                            FilterChip(
                                selected = uiState.selectedFilterCalendarId == null,
                                onClick = { onSelectFilterCalendar(null) },
                                label = { Text(stringResource(R.string.filter_all)) },
                                modifier = Modifier.testTag("filter_chip_all"),
                            )
                        }
                        items(uiState.calendars, key = { it.entity.id }) { item ->
                            val c = HabitPalette.swatchFor(item.entity.colorIndex).color(isDarkTheme)
                            FilterChip(
                                selected = uiState.selectedFilterCalendarId == item.entity.id,
                                onClick = { onSelectFilterCalendar(item.entity.id) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(c),
                                    )
                                },
                                label = { Text(item.entity.name) },
                                modifier = Modifier.testTag("filter_chip_${item.entity.id}"),
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KpiMiniCard(
                    title = stringResource(R.string.kpi_best_streak),
                    value = "${uiState.progress.bestOverallStreakDays}d",
                    icon = Icons.Rounded.LocalFireDepartment,
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                KpiMiniCard(
                    title = stringResource(R.string.kpi_weekly_goals),
                    value = "${uiState.progress.weeklyGoalsMetCount}/${uiState.progress.totalCalendars}",
                    icon = Icons.Rounded.Star,
                    accent = goldAccent,
                    modifier = Modifier.weight(1f),
                )
                KpiMiniCard(
                    title = stringResource(R.string.kpi_total_marks),
                    value = "${uiState.progress.totalCompletedMarks}",
                    icon = Icons.Rounded.CheckCircle,
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (isExpandedLayout) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    ConcentricRingsCard(
                        summary = uiState.progress,
                        isDarkTheme = isDarkTheme,
                        modifier = Modifier.weight(1f),
                    )
                    StackedBarChartCard(
                        bars = uiState.progress.dailyBars,
                        selectedRange = uiState.selectedRange,
                        maxStackReference = maxRef,
                        isDarkTheme = isDarkTheme,
                        onSelectRange = onSelectRange,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            item {
                ConcentricRingsCard(
                    summary = uiState.progress,
                    isDarkTheme = isDarkTheme,
                )
            }

            item {
                StackedBarChartCard(
                    bars = uiState.progress.dailyBars,
                    selectedRange = uiState.selectedRange,
                    maxStackReference = maxRef,
                    isDarkTheme = isDarkTheme,
                    onSelectRange = onSelectRange,
                )
            }
        }

        item {
            AccumulatedHeatmapCard(
                heatmapWeeks = uiState.progress.heatmapWeeks,
                maxReference = maxRef,
                isDarkTheme = isDarkTheme,
                onOpenDaySheet = onOpenDaySheet,
            )
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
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
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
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
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
