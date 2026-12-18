package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ActivityCalendarEntity
import com.example.ui.CalendarItemUi
import com.example.ui.CalendarViewMode
import com.example.ui.MainUiState
import com.example.ui.components.AccumulatedMonthCalendarCard
import com.example.ui.components.HabitIcons
import com.example.ui.components.IndividualActivityCalendarCard
import com.example.ui.components.MonthSelectorHeader
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.WeeklyGoldAccentDark
import com.example.ui.theme.WeeklyGoldAccentLight

@Composable
fun CalendarsScreen(
    uiState: MainUiState,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    isExpandedLayout: Boolean = false,
    onViewModeChange: (CalendarViewMode) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetToday: () -> Unit,
    onOpenDaySheet: (Long) -> Unit,
    onToggleDay: (calendarId: Long, epochDay: Long) -> Unit,
    onCreateNewClick: () -> Unit,
    onEditCalendarClick: (ActivityCalendarEntity) -> Unit,
    onLoadDemoData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (uiState.calendars.isEmpty() && !uiState.isLoading) {
        EmptyCalendarsView(
            onCreateNewClick = onCreateNewClick,
            onLoadDemoData = onLoadDemoData,
            modifier = modifier,
        )
        return
    }

    val goldAccent = if (isDarkTheme) WeeklyGoldAccentDark else WeeklyGoldAccentLight

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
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
                    Column {
                        Text(
                            text = stringResource(R.string.calendars_title),
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Text(
                            text = stringResource(
                                R.string.completed_today_count,
                                uiState.progress.todayCompletedCount,
                                uiState.progress.totalCalendars,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (uiState.progress.weeklyGoalsMetCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = goldAccent.copy(alpha = 0.16f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = goldAccent,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = stringResource(
                                        R.string.weekly_goals_met_count,
                                        uiState.progress.weeklyGoalsMetCount,
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = goldAccent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = uiState.viewMode == CalendarViewMode.COMBINED,
                        onClick = { onViewModeChange(CalendarViewMode.COMBINED) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        modifier = Modifier.testTag("mode_combined_button"),
                    ) {
                        Text(stringResource(R.string.view_mode_combined))
                    }
                    SegmentedButton(
                        selected = uiState.viewMode == CalendarViewMode.INDIVIDUAL,
                        onClick = { onViewModeChange(CalendarViewMode.INDIVIDUAL) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        modifier = Modifier.testTag("mode_individual_button"),
                    ) {
                        Text(stringResource(R.string.view_mode_individual))
                    }
                }

                MonthSelectorHeader(
                    selectedMonth = uiState.selectedMonth,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onResetToday = onResetToday,
                )
            }
        }

        if (uiState.viewMode == CalendarViewMode.COMBINED) {
            if (isExpandedLayout) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        AccumulatedMonthCalendarCard(
                            selectedMonth = uiState.selectedMonth,
                            todayEpochDay = uiState.todayEpochDay,
                            calendars = uiState.calendars,
                            calendarsByDay = uiState.calendarsByDay,
                            weeklyGoalsMetByWeekStart = uiState.weeklyGoalsMetByWeekStart,
                            isDarkTheme = isDarkTheme,
                            onDayClick = onOpenDaySheet,
                            modifier = Modifier.weight(1.2f),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.today_label),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            uiState.calendars.forEach { item ->
                                TodayQuickRowCard(
                                    item = item,
                                    isDarkTheme = isDarkTheme,
                                    onToggleToday = { onToggleDay(item.entity.id, uiState.todayEpochDay) },
                                    onEdit = { onEditCalendarClick(item.entity) },
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    AccumulatedMonthCalendarCard(
                        selectedMonth = uiState.selectedMonth,
                        todayEpochDay = uiState.todayEpochDay,
                        calendars = uiState.calendars,
                        calendarsByDay = uiState.calendarsByDay,
                        weeklyGoalsMetByWeekStart = uiState.weeklyGoalsMetByWeekStart,
                        isDarkTheme = isDarkTheme,
                        onDayClick = onOpenDaySheet,
                    )
                }

                item {
                    Text(
                        text = stringResource(R.string.today_label),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                items(
                    items = uiState.calendars,
                    key = { it.entity.id },
                ) { item ->
                    TodayQuickRowCard(
                        item = item,
                        isDarkTheme = isDarkTheme,
                        onToggleToday = { onToggleDay(item.entity.id, uiState.todayEpochDay) },
                        onEdit = { onEditCalendarClick(item.entity) },
                    )
                }
            }
        } else {
            if (isExpandedLayout) {
                val pairs = uiState.calendars.chunked(2)
                items(pairs) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        rowItems.forEach { item ->
                            IndividualActivityCalendarCard(
                                item = item,
                                selectedMonth = uiState.selectedMonth,
                                todayEpochDay = uiState.todayEpochDay,
                                isDarkTheme = isDarkTheme,
                                onToggleDay = onToggleDay,
                                onEditClick = onEditCalendarClick,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(
                    items = uiState.calendars,
                    key = { it.entity.id },
                ) { item ->
                    IndividualActivityCalendarCard(
                        item = item,
                        selectedMonth = uiState.selectedMonth,
                        todayEpochDay = uiState.todayEpochDay,
                        isDarkTheme = isDarkTheme,
                        onToggleDay = onToggleDay,
                        onEditClick = onEditCalendarClick,
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(76.dp))
        }
    }
}

@Composable
private fun TodayQuickRowCard(
    item: CalendarItemUi,
    isDarkTheme: Boolean,
    onToggleToday: () -> Unit,
    onEdit: () -> Unit,
) {
    val accent = HabitPalette.swatchFor(item.entity.colorIndex).color(isDarkTheme)
    val goldAccent = if (isDarkTheme) WeeklyGoldAccentDark else WeeklyGoldAccentLight
    val containerColor by animateColorAsState(
        targetValue = if (item.todayCompleted) {
            accent.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        label = "quick_row_bg",
    )

    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onEdit() }
            .testTag("today_card_${item.entity.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = HabitIcons.iconFor(item.entity.iconKey),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Column {
                    Text(
                        text = item.entity.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${item.currentWeekCount}/${item.entity.weeklyGoalDays} esta semana",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (item.weeklyGoalMet) goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (item.weeklyGoalMet) FontWeight.Bold else FontWeight.Medium,
                        )
                        if (item.weeklyGoalMet) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = stringResource(R.string.weekly_goal_met),
                                tint = goldAccent,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = if (item.todayCompleted) accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                border = if (!item.todayCompleted) BorderStroke(1.5.dp, accent.copy(alpha = 0.6f)) else null,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onToggleToday() }
                    .testTag("today_check_${item.entity.id}"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AnimatedContent(targetState = item.todayCompleted, label = "check_icon") { done ->
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = stringResource(R.string.mark_completed),
                            tint = if (done) Color.White else accent.copy(alpha = 0.7f),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCalendarsView(
    onCreateNewClick: () -> Unit,
    onLoadDemoData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_habits_1797578527948),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(28.dp)),
            )

            Text(
                text = stringResource(R.string.empty_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(R.string.empty_subtitle),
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
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.empty_cta))
                }

                OutlinedButton(
                    onClick = onLoadDemoData,
                    modifier = Modifier.testTag("empty_demo_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.load_demo_data))
                }
            }
        }
    }
}
