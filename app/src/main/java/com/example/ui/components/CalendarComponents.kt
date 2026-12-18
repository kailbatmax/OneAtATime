package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ActivityCalendarEntity
import com.example.ui.CalendarItemUi
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.WeeklyGoldAccentDark
import com.example.ui.theme.WeeklyGoldAccentLight
import com.example.util.DateHelper
import com.example.util.YearMonthKey

@Composable
fun MonthSelectorHeader(
    selectedMonth: YearMonthKey,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetToday: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(
            onClick = onPreviousMonth,
            modifier = Modifier.testTag("prev_month_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.prev_month),
            )
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { onResetToday() }
                .testTag("month_title_button"),
        ) {
            Text(
                text = DateHelper.formatMonthYear(selectedMonth),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        IconButton(
            onClick = onNextMonth,
            modifier = Modifier.testTag("next_month_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.next_month),
            )
        }
    }
}

@Composable
fun AccumulatedMonthCalendarCard(
    selectedMonth: YearMonthKey,
    todayEpochDay: Long,
    calendars: List<CalendarItemUi>,
    calendarsByDay: Map<Long, List<ActivityCalendarEntity>>,
    weeklyGoalsMetByWeekStart: Map<Long, List<ActivityCalendarEntity>>,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    onDayClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val weeks = DateHelper.monthCalendarWeeks(selectedMonth)
    val goldAccent = if (isDarkTheme) WeeklyGoldAccentDark else WeeklyGoldAccentLight
    val totalCalendars = calendars.size.coerceAtLeast(1)

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.tap_day_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = goldAccent,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(R.string.weekly_goal_met),
                        style = MaterialTheme.typography.labelSmall,
                        color = goldAccent,
                    )
                }
            }

            // Weekday headers + week badge column
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DateHelper.weekdayInitialsEs.forEach { initial ->
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
                Box(modifier = Modifier.width(34.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = stringResource(R.string.weekly_goal_label),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            weeks.forEach { weekDays ->
                val sampleDay = weekDays.firstOrNull { it != null }
                val weekStart = sampleDay?.let { DateHelper.startOfWeekEpochDay(it) }
                val weeklyMetList = weekStart?.let { weeklyGoalsMetByWeekStart[it].orEmpty() }.orEmpty()
                val hasMultiGoal = weeklyMetList.size >= 2
                val hasAnyGoal = weeklyMetList.isNotEmpty()

                val rowShape = RoundedCornerShape(14.dp)
                val rowBg = when {
                    hasMultiGoal -> Brush.horizontalGradient(
                        listOf(
                            goldAccent.copy(alpha = 0.16f),
                            HabitPalette.swatchFor(weeklyMetList.first().colorIndex).color(isDarkTheme).copy(alpha = 0.14f),
                        ),
                    )
                    hasAnyGoal -> Brush.horizontalGradient(
                        listOf(
                            goldAccent.copy(alpha = 0.08f),
                            goldAccent.copy(alpha = 0.10f),
                        ),
                    )
                    else -> null
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(rowShape)
                        .then(
                            if (rowBg != null) {
                                Modifier
                                    .background(rowBg, rowShape)
                                    .border(
                                        width = if (hasMultiGoal) 1.dp else 0.5.dp,
                                        color = goldAccent.copy(alpha = if (hasMultiGoal) 0.55f else 0.30f),
                                        shape = rowShape,
                                    )
                            } else {
                                Modifier
                            },
                        )
                        .padding(vertical = 3.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    weekDays.forEach { epochDay ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (epochDay != null) {
                                val completedList = calendarsByDay[epochDay].orEmpty()
                                val isToday = epochDay == todayEpochDay
                                val intensity = (completedList.size.toFloat() / totalCalendars).coerceIn(0f, 1f)
                                val cellColor = when {
                                    completedList.isEmpty() -> Color.Transparent
                                    completedList.size == 1 -> HabitPalette.swatchFor(completedList.first().colorIndex)
                                        .color(isDarkTheme)
                                        .copy(alpha = 0.20f)
                                    else -> {
                                        val primaryLead = HabitPalette.swatchFor(completedList.first().colorIndex)
                                            .color(isDarkTheme)
                                        primaryLead.copy(alpha = 0.16f + intensity * 0.22f)
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .padding(2.dp)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cellColor)
                                        .then(
                                            if (isToday) {
                                                Modifier.border(
                                                    width = 1.8.dp,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    shape = RoundedCornerShape(10.dp),
                                                )
                                            } else {
                                                Modifier
                                            },
                                        )
                                        .clickable { onDayClick(epochDay) }
                                        .testTag("combined_day_$epochDay"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text(
                                            text = "${DateHelper.dayOfMonth(epochDay)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isToday || completedList.isNotEmpty()) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isToday) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        if (completedList.isNotEmpty()) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                completedList.take(4).forEach { cal ->
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                HabitPalette.swatchFor(cal.colorIndex).color(isDarkTheme),
                                                            ),
                                                    )
                                                }
                                            }
                                        } else {
                                            Spacer(Modifier.height(5.dp))
                                        }
                                    }
                                }
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .padding(2.dp)
                                        .aspectRatio(1f),
                                )
                            }
                        }
                    }

                    // Accumulated weekly goal indicator
                    Box(
                        modifier = Modifier.width(34.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (weeklyMetList.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = goldAccent.copy(alpha = if (hasMultiGoal) 0.25f else 0.14f),
                            ) {
                                Text(
                                    text = "${weeklyMetList.size}✓",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = goldAccent,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Legend of active calendars
            if (calendars.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    calendars.take(4).forEach { item ->
                        val color = HabitPalette.swatchFor(item.entity.colorIndex).color(isDarkTheme)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f, fill = false),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(color),
                            )
                            Text(
                                text = item.entity.name,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IndividualActivityCalendarCard(
    item: CalendarItemUi,
    selectedMonth: YearMonthKey,
    todayEpochDay: Long,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    onToggleDay: (calendarId: Long, epochDay: Long) -> Unit,
    onEditClick: (ActivityCalendarEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val swatch = HabitPalette.swatchFor(item.entity.colorIndex)
    val accent = swatch.color(isDarkTheme)
    val goldAccent = if (isDarkTheme) WeeklyGoldAccentDark else WeeklyGoldAccentLight
    val weeks = DateHelper.monthCalendarWeeks(selectedMonth)

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = HabitIcons.iconFor(item.entity.iconKey),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp),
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (item.weeklyGoalMet) {
                                    goldAccent.copy(alpha = 0.18f)
                                } else {
                                    accent.copy(alpha = 0.14f)
                                },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    if (item.weeklyGoalMet) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = goldAccent,
                                            modifier = Modifier.size(12.dp),
                                        )
                                    }
                                    Text(
                                        text = "${item.currentWeekCount}/${item.entity.weeklyGoalDays} sem.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (item.weeklyGoalMet) goldAccent else accent,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            if (item.currentStreakDays > 0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.streak_days_count, item.currentStreakDays),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val todayScale by animateFloatAsState(
                        targetValue = if (item.todayCompleted) 1.05f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "today_quick_btn",
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (item.todayCompleted) accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = if (!item.todayCompleted) BorderStroke(1.dp, accent.copy(alpha = 0.5f)) else null,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .scale(todayScale)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onToggleDay(item.entity.id, todayEpochDay) }
                            .testTag("quick_today_${item.entity.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = stringResource(R.string.mark_completed),
                                tint = if (item.todayCompleted) Color.White else accent,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(R.string.today_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (item.todayCompleted) Color.White else accent,
                            )
                        }
                    }

                    IconButton(
                        onClick = { onEditClick(item.entity) },
                        modifier = Modifier.testTag("edit_calendar_${item.entity.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.edit_activity),
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Weekday header
            Row(modifier = Modifier.fillMaxWidth()) {
                DateHelper.weekdayInitialsEs.forEach { initial ->
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Monthly grid with 1-tap day toggle and weekly-goal highlight
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                weeks.forEach { weekDays ->
                    val weekCount = weekDays.count { day -> day != null && day in item.completedDays }
                    val weekMet = weekCount >= item.entity.weeklyGoalDays
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (weekMet) {
                                    Modifier
                                        .background(accent.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
                                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                } else {
                                    Modifier
                                },
                            )
                            .padding(2.dp),
                    ) {
                        weekDays.forEach { epochDay ->
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (epochDay != null) {
                                    val completed = epochDay in item.completedDays
                                    val isToday = epochDay == todayEpochDay
                                    val cellBg by animateColorAsState(
                                        targetValue = if (completed) accent else Color.Transparent,
                                        label = "cell_bg",
                                    )
                                    val scale by animateFloatAsState(
                                        targetValue = if (completed) 1f else 0.94f,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                        label = "cell_scale",
                                    )

                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .padding(2.dp)
                                            .aspectRatio(1f)
                                            .scale(scale)
                                            .clip(CircleShape)
                                            .background(cellBg)
                                            .then(
                                                if (isToday && !completed) {
                                                    Modifier.border(1.5.dp, accent, CircleShape)
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .clickable { onToggleDay(item.entity.id, epochDay) }
                                            .testTag("ind_day_${item.entity.id}_$epochDay"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "${DateHelper.dayOfMonth(epochDay)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (completed || isToday) FontWeight.Bold else FontWeight.Normal,
                                            color = when {
                                                completed -> Color.White
                                                isToday -> accent
                                                else -> MaterialTheme.colorScheme.onSurface
                                            },
                                        )
                                    }
                                } else {
                                    Spacer(
                                        modifier = Modifier
                                            .padding(2.dp)
                                            .aspectRatio(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
