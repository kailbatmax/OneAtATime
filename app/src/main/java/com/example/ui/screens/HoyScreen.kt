package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ActivityCalendarEntity
import com.example.data.preferences.WeekStartDay
import com.example.ui.HoyViewMode
import com.example.ui.MainUiState
import com.example.ui.components.HabitHeatmapCard
import com.example.ui.components.HabitWeeklyStripCard
import com.example.ui.components.IndividualActivityCalendarCard
import com.example.ui.components.MonthSelectorHeader
import com.example.ui.theme.LocalExpressiveStyle
import com.example.ui.theme.WeeklyGoldAccentDark
import com.example.ui.theme.WeeklyGoldAccentLight
import com.example.util.DateHelper

@Composable
fun HoyScreen(
    uiState: MainUiState,
    isExpandedLayout: Boolean = false,
    onViewModeChange: (HoyViewMode) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetToday: () -> Unit,
    onOpenDaySheet: (Long) -> Unit,
    onToggleDay: (calendarId: Long, epochDay: Long) -> Unit,
    onAdjustCounter: (calendarId: Long, epochDay: Long, delta: Int) -> Unit,
    onCreateNewClick: () -> Unit,
    onEditCalendarClick: (ActivityCalendarEntity) -> Unit,
    onEnterDemoMode: () -> Unit,
    onExitDemoMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val goldAccent = if (style.isDark) WeeklyGoldAccentDark else WeeklyGoldAccentLight
    val startsOnSunday = uiState.appearance.weekStartDay == WeekStartDay.SUNDAY

    if (uiState.calendars.isEmpty() && !uiState.isLoading) {
        EmptyHoyView(
            onCreateNewClick = onCreateNewClick,
            onEnterDemoMode = onEnterDemoMode,
            modifier = modifier,
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (uiState.isDemoMode) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = style.cardBorder(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Modo demo activo (datos temporales)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(
                            onClick = onExitDemoMode,
                            modifier = Modifier.testTag("exit_demo_banner_btn"),
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Salir")
                        }
                    }
                }
            }
        }

        // Greeting + compact daily progress pills
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (uiState.appearance.showGreeting) {
                            Text(
                                text = DateHelper.greetingForCurrentHour(),
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Text(
                                text = "Un hábito a la vez",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Text(
                                text = "Hoy",
                                style = MaterialTheme.typography.headlineMedium,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "${uiState.progress.todayCompletedCount}/${uiState.progress.totalCalendars}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                        if (uiState.progress.weeklyGoalsMetCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = goldAccent.copy(alpha = 0.16f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = goldAccent,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "${uiState.progress.weeklyGoalsMetCount}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = goldAccent,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                }

                // 3-view selector: Mapa de calor / Semanal / Mensual
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = uiState.hoyViewMode == HoyViewMode.HEATMAP,
                        onClick = { onViewModeChange(HoyViewMode.HEATMAP) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.GridOn,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        modifier = Modifier.testTag("hoy_view_heatmap"),
                    ) {
                        Text("Mapa", maxLines = 1, softWrap = false)
                    }
                    SegmentedButton(
                        selected = uiState.hoyViewMode == HoyViewMode.WEEKLY,
                        onClick = { onViewModeChange(HoyViewMode.WEEKLY) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.ViewWeek,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        modifier = Modifier.testTag("hoy_view_weekly"),
                    ) {
                        Text("Semana", maxLines = 1, softWrap = false)
                    }
                    SegmentedButton(
                        selected = uiState.hoyViewMode == HoyViewMode.MONTHLY,
                        onClick = { onViewModeChange(HoyViewMode.MONTHLY) },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        modifier = Modifier.testTag("hoy_view_monthly"),
                    ) {
                        Text("Mes", maxLines = 1, softWrap = false)
                    }
                }

                if (uiState.hoyViewMode == HoyViewMode.MONTHLY) {
                    MonthSelectorHeader(
                        selectedMonth = uiState.selectedMonth,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onResetToday = onResetToday,
                    )
                }
            }
        }

        when (uiState.hoyViewMode) {
            HoyViewMode.HEATMAP -> {
                if (isExpandedLayout) {
                    val pairs = uiState.calendars.chunked(2)
                    items(pairs) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            rowItems.forEach { item ->
                                HabitHeatmapCard(
                                    item = item,
                                    todayEpochDay = uiState.todayEpochDay,
                                    startsOnSunday = startsOnSunday,
                                    onToggleToday = { onToggleDay(item.entity.id, uiState.todayEpochDay) },
                                    onAdjustTodayCounter = { d -> onAdjustCounter(item.entity.id, uiState.todayEpochDay, d) },
                                    onOpenDaySheet = onOpenDaySheet,
                                    onEditClick = onEditCalendarClick,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    items(uiState.calendars, key = { it.entity.id }) { item ->
                        HabitHeatmapCard(
                            item = item,
                            todayEpochDay = uiState.todayEpochDay,
                            startsOnSunday = startsOnSunday,
                            onToggleToday = { onToggleDay(item.entity.id, uiState.todayEpochDay) },
                            onAdjustTodayCounter = { d -> onAdjustCounter(item.entity.id, uiState.todayEpochDay, d) },
                            onOpenDaySheet = onOpenDaySheet,
                            onEditClick = onEditCalendarClick,
                        )
                    }
                }
            }

            HoyViewMode.WEEKLY -> {
                items(uiState.calendars, key = { it.entity.id }) { item ->
                    HabitWeeklyStripCard(
                        item = item,
                        todayEpochDay = uiState.todayEpochDay,
                        startsOnSunday = startsOnSunday,
                        onToggleDay = { day -> onToggleDay(item.entity.id, day) },
                        onAdjustCounter = { day, d -> onAdjustCounter(item.entity.id, day, d) },
                        onEditClick = onEditCalendarClick,
                    )
                }
            }

            HoyViewMode.MONTHLY -> {
                if (isExpandedLayout) {
                    val pairs = uiState.calendars.chunked(2)
                    items(pairs) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            rowItems.forEach { item ->
                                IndividualActivityCalendarCard(
                                    item = item,
                                    selectedMonth = uiState.selectedMonth,
                                    todayEpochDay = uiState.todayEpochDay,
                                    startsOnSunday = startsOnSunday,
                                    onToggleDay = onToggleDay,
                                    onAdjustCounter = onAdjustCounter,
                                    onEditClick = onEditCalendarClick,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    items(uiState.calendars, key = { it.entity.id }) { item ->
                        IndividualActivityCalendarCard(
                            item = item,
                            selectedMonth = uiState.selectedMonth,
                            todayEpochDay = uiState.todayEpochDay,
                            startsOnSunday = startsOnSunday,
                            onToggleDay = onToggleDay,
                            onAdjustCounter = onAdjustCounter,
                            onEditClick = onEditCalendarClick,
                        )
                    }
                }
            }
        }

        // Extra bottom padding so floating pill nav + FAB never obscure last card
        item {
            Spacer(Modifier.height(140.dp))
        }
    }
}

@Composable
private fun EmptyHoyView(
    onCreateNewClick: () -> Unit,
    onEnterDemoMode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(top = 16.dp, bottom = 104.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_habits_1797578527948),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .then(
                        style.cardBorder()?.let { Modifier.border(it, RoundedCornerShape(28.dp)) } ?: Modifier,
                    ),
            )

            Text(
                text = "Empieza tu primer hábito",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )

            Text(
                text = "Crea hábitos simples o con contador diario y sigue tu avance visual sin distracciones.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                Button(
                    onClick = onCreateNewClick,
                    modifier = Modifier.testTag("empty_create_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Crear hábito")
                }

                OutlinedButton(
                    onClick = onEnterDemoMode,
                    modifier = Modifier.testTag("empty_demo_button"),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Probar demo")
                }
            }
        }
    }
}
