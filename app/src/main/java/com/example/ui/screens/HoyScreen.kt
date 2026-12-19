package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import com.example.data.local.ActivityCalendarEntity
import com.example.data.preferences.WeekStartDay
import com.example.ui.HoyViewMode
import com.example.ui.MainUiState
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.HabitHeatmapCard
import com.example.ui.components.HabitWeeklyStripCard
import com.example.ui.components.IndividualActivityCalendarCard
import com.example.ui.components.MonthSelectorHeader
import com.example.ui.components.WeekSelectorHeader
import com.example.ui.components.tourTarget
import com.example.ui.theme.LocalExpressiveStyle
import com.example.ui.theme.WeeklyGoldAccentDark
import com.example.ui.theme.WeeklyGoldAccentLight
import com.example.util.DateHelper
import com.example.util.HapticEngine

@Composable
fun HoyScreen(
    uiState: MainUiState,
    isExpandedLayout: Boolean = false,
    onViewModeChange: (HoyViewMode) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetToday: () -> Unit,
    onPreviousWeek: () -> Unit = {},
    onNextWeek: () -> Unit = {},
    onResetCurrentWeek: () -> Unit = {},
    onOpenDaySheet: (Long) -> Unit,
    onToggleDay: (calendarId: Long, epochDay: Long) -> Unit,
    onAdjustCounter: (calendarId: Long, epochDay: Long, delta: Int) -> Unit,
    onUndoToday: (calendarId: Long, epochDay: Long) -> Unit = { id, day -> onToggleDay(id, day) },
    onShowFeedback: (String) -> Unit = {},
    onCreateNewClick: () -> Unit,
    onEditCalendarClick: (ActivityCalendarEntity) -> Unit,
    onArchiveCalendarClick: (ActivityCalendarEntity) -> Unit,
    onDeleteCalendarClick: (ActivityCalendarEntity) -> Unit,
    onEnterDemoMode: () -> Unit,
    onExitDemoMode: () -> Unit,
    onSaveDailyNote: (epochDay: Long, note: String) -> Unit = { _, _ -> },
    onMoveCalendarUp: (Long) -> Unit = {},
    onMoveCalendarDown: (Long) -> Unit = {},
    openTodayNoteRequestId: Int = 0,
    onOpenArchivedClick: () -> Unit = {},
    onTestDemoNotification: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    val goldAccent = if (style.isDark) WeeklyGoldAccentDark else WeeklyGoldAccentLight
    val startsOnSunday = uiState.appearance.weekStartDay == WeekStartDay.SUNDAY

    val allDoneToday = uiState.progress.totalCalendars > 0 &&
        uiState.progress.todayCompletedCount >= uiState.progress.totalCalendars

    var previousAllDone by remember { mutableStateOf(allDoneToday) }
    LaunchedEffect(allDoneToday, uiState.progress.totalCalendars) {
        if (allDoneToday && !previousAllDone && uiState.progress.totalCalendars > 0) {
            HapticEngine.doublePulse(context, style.hapticsEnabled, view)
        }
        previousAllDone = allDoneToday
    }

    if (uiState.calendars.isEmpty() && !uiState.isLoading) {
        EmptyHoyView(
            archivedCount = uiState.archivedCalendars.size,
            onCreateNewClick = onCreateNewClick,
            onEnterDemoMode = onEnterDemoMode,
            onOpenArchivedClick = onOpenArchivedClick,
            modifier = modifier,
        )
        return
    }

    val listState = rememberLazyListState()
    LaunchedEffect(openTodayNoteRequestId) {
        if (openTodayNoteRequestId > 0) {
            val lastNoteIdx = (listState.layoutInfo.totalItemsCount - 2).coerceAtLeast(0)
            listState.animateScrollToItem(lastNoteIdx)
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useTwoColumns = isExpandedLayout || maxWidth >= 560.dp
        val count = uiState.calendars.size

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("hoy_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
        if (uiState.isDemoMode) {
            item {
                DemoModeBanner(
                    onExitDemoMode = onExitDemoMode,
                    onTestDemoNotification = onTestDemoNotification,
                )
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
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "Un hábito a la vez",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Text(
                                text = "Hábitos",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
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

                // Celebration micro-reward banner when all daily habits are done
                val celebScale by animateFloatAsState(
                    targetValue = if (allDoneToday) 1f else 0.94f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "all_done_scale",
                )
                AnimatedVisibility(
                    visible = allDoneToday,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        border = style.cardBorder(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(celebScale)
                            .testTag("all_done_today_banner"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Celebration,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "¡Todo listo por hoy!",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // 3-view selector: Mapa / Semana / Mes
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tourTarget("tour_view_selector"),
                ) {
                    SegmentedButton(
                        selected = uiState.hoyViewMode == HoyViewMode.HEATMAP,
                        onClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            onViewModeChange(HoyViewMode.HEATMAP)
                        },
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
                        onClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            onViewModeChange(HoyViewMode.WEEKLY)
                        },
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
                        onClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            onViewModeChange(HoyViewMode.MONTHLY)
                        },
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

                if (uiState.hoyViewMode == HoyViewMode.WEEKLY) {
                    WeekSelectorHeader(
                        weekStartEpochDay = uiState.selectedWeekStartEpochDay,
                        isCurrentWeek = uiState.selectedWeekOffset == 0,
                        onPreviousWeek = onPreviousWeek,
                        onNextWeek = onNextWeek,
                        onResetWeek = onResetCurrentWeek,
                    )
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
                if (useTwoColumns) {
                    val pairs = uiState.calendars.withIndex().toList().chunked(2)
                    items(pairs) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            rowItems.forEach { (idx, item) ->
                                HabitHeatmapCard(
                                    item = item,
                                    todayEpochDay = uiState.todayEpochDay,
                                    startsOnSunday = startsOnSunday,
                                    onToggleToday = { onToggleDay(item.entity.id, uiState.todayEpochDay) },
                                    onAdjustTodayCounter = { d -> onAdjustCounter(item.entity.id, uiState.todayEpochDay, d) },
                                    onOpenDaySheet = onOpenDaySheet,
                                    onEditClick = onEditCalendarClick,
                                    onArchiveClick = onArchiveCalendarClick,
                                    onDeleteClick = onDeleteCalendarClick,
                                    onMoveUpClick = if (idx > 0) ({ onMoveCalendarUp(item.entity.id) }) else null,
                                    onMoveDownClick = if (idx < count - 1) ({ onMoveCalendarDown(item.entity.id) }) else null,
                                    onUndoToday = { onUndoToday(item.entity.id, uiState.todayEpochDay) },
                                    onFeedbackMessage = onShowFeedback,
                                    onTogglePastDay = { d -> onToggleDay(item.entity.id, d) },
                                    onAdjustPastCounter = { d, delta -> onAdjustCounter(item.entity.id, d, delta) },
                                    dailyNotes = uiState.dailyNotes,
                                    isTourTarget = idx == 0,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    items(uiState.calendars.withIndex().toList(), key = { it.value.entity.id }) { (idx, item) ->
                        HabitHeatmapCard(
                            item = item,
                            todayEpochDay = uiState.todayEpochDay,
                            startsOnSunday = startsOnSunday,
                            onToggleToday = { onToggleDay(item.entity.id, uiState.todayEpochDay) },
                            onAdjustTodayCounter = { d -> onAdjustCounter(item.entity.id, uiState.todayEpochDay, d) },
                            onOpenDaySheet = onOpenDaySheet,
                            onEditClick = onEditCalendarClick,
                            onArchiveClick = onArchiveCalendarClick,
                            onDeleteClick = onDeleteCalendarClick,
                            onMoveUpClick = if (idx > 0) ({ onMoveCalendarUp(item.entity.id) }) else null,
                            onMoveDownClick = if (idx < count - 1) ({ onMoveCalendarDown(item.entity.id) }) else null,
                            onUndoToday = { onUndoToday(item.entity.id, uiState.todayEpochDay) },
                            onFeedbackMessage = onShowFeedback,
                            onTogglePastDay = { d -> onToggleDay(item.entity.id, d) },
                            onAdjustPastCounter = { d, delta -> onAdjustCounter(item.entity.id, d, delta) },
                            dailyNotes = uiState.dailyNotes,
                            isTourTarget = idx == 0,
                        )
                    }
                }
            }

            HoyViewMode.WEEKLY -> {
                if (useTwoColumns) {
                    val pairs = uiState.calendars.withIndex().toList().chunked(2)
                    items(pairs) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            rowItems.forEach { (idx, item) ->
                                HabitWeeklyStripCard(
                                    item = item,
                                    todayEpochDay = uiState.todayEpochDay,
                                    startsOnSunday = startsOnSunday,
                                    onToggleDay = { day -> onToggleDay(item.entity.id, day) },
                                    onAdjustCounter = { day, d -> onAdjustCounter(item.entity.id, day, d) },
                                    onEditClick = onEditCalendarClick,
                                    onArchiveClick = onArchiveCalendarClick,
                                    onDeleteClick = onDeleteCalendarClick,
                                    notedDays = uiState.dailyNotes.keys,
                                    onMoveUpClick = if (idx > 0) ({ onMoveCalendarUp(item.entity.id) }) else null,
                                    onMoveDownClick = if (idx < count - 1) ({ onMoveCalendarDown(item.entity.id) }) else null,
                                    weekStartEpochDay = uiState.selectedWeekStartEpochDay,
                                    onUndoToday = { onUndoToday(item.entity.id, uiState.todayEpochDay) },
                                    onFeedbackMessage = onShowFeedback,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    items(uiState.calendars.withIndex().toList(), key = { it.value.entity.id }) { (idx, item) ->
                        HabitWeeklyStripCard(
                            item = item,
                            todayEpochDay = uiState.todayEpochDay,
                            startsOnSunday = startsOnSunday,
                            onToggleDay = { day -> onToggleDay(item.entity.id, day) },
                            onAdjustCounter = { day, d -> onAdjustCounter(item.entity.id, day, d) },
                            onEditClick = onEditCalendarClick,
                            onArchiveClick = onArchiveCalendarClick,
                            onDeleteClick = onDeleteCalendarClick,
                            notedDays = uiState.dailyNotes.keys,
                            onMoveUpClick = if (idx > 0) ({ onMoveCalendarUp(item.entity.id) }) else null,
                            onMoveDownClick = if (idx < count - 1) ({ onMoveCalendarDown(item.entity.id) }) else null,
                            weekStartEpochDay = uiState.selectedWeekStartEpochDay,
                            onUndoToday = { onUndoToday(item.entity.id, uiState.todayEpochDay) },
                            onFeedbackMessage = onShowFeedback,
                        )
                    }
                }
            }

            HoyViewMode.MONTHLY -> {
                if (useTwoColumns) {
                    val pairs = uiState.calendars.withIndex().toList().chunked(2)
                    items(pairs) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            rowItems.forEach { (idx, item) ->
                                IndividualActivityCalendarCard(
                                    item = item,
                                    selectedMonth = uiState.selectedMonth,
                                    todayEpochDay = uiState.todayEpochDay,
                                    startsOnSunday = startsOnSunday,
                                    onToggleDay = onToggleDay,
                                    onAdjustCounter = onAdjustCounter,
                                    onEditClick = onEditCalendarClick,
                                    onArchiveClick = onArchiveCalendarClick,
                                    onDeleteClick = onDeleteCalendarClick,
                                    notedDays = uiState.dailyNotes.keys,
                                    onMoveUpClick = if (idx > 0) ({ onMoveCalendarUp(item.entity.id) }) else null,
                                    onMoveDownClick = if (idx < count - 1) ({ onMoveCalendarDown(item.entity.id) }) else null,
                                    onUndoToday = { onUndoToday(item.entity.id, uiState.todayEpochDay) },
                                    onFeedbackMessage = onShowFeedback,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    items(uiState.calendars.withIndex().toList(), key = { it.value.entity.id }) { (idx, item) ->
                        IndividualActivityCalendarCard(
                            item = item,
                            selectedMonth = uiState.selectedMonth,
                            todayEpochDay = uiState.todayEpochDay,
                            startsOnSunday = startsOnSunday,
                            onToggleDay = onToggleDay,
                            onAdjustCounter = onAdjustCounter,
                            onEditClick = onEditCalendarClick,
                            onArchiveClick = onArchiveCalendarClick,
                            onDeleteClick = onDeleteCalendarClick,
                            notedDays = uiState.dailyNotes.keys,
                            onMoveUpClick = if (idx > 0) ({ onMoveCalendarUp(item.entity.id) }) else null,
                            onMoveDownClick = if (idx < count - 1) ({ onMoveCalendarDown(item.entity.id) }) else null,
                            onUndoToday = { onUndoToday(item.entity.id, uiState.todayEpochDay) },
                            onFeedbackMessage = onShowFeedback,
                        )
                    }
                }
            }
        }

        // Compact Daily Reflection Note card
        item {
            DailyNoteCard(
                savedNote = uiState.dailyNotes[uiState.todayEpochDay].orEmpty(),
                onSaveNote = { text -> onSaveDailyNote(uiState.todayEpochDay, text) },
                expandRequestId = openTodayNoteRequestId,
            )
        }

        // Discreet button to view/restore archived habits
        item {
            val archivedHabitsCount = uiState.archivedCalendars.size
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                TextButton(
                    onClick = {
                        HapticEngine.click(context, style.hapticsEnabled, view)
                        onOpenArchivedClick()
                    },
                    modifier = Modifier.testTag("hoy_archived_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (archivedHabitsCount > 0) "Ver archivados ($archivedHabitsCount)" else "Ver archivados",
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // Extra bottom padding so floating pill nav + FAB never obscure last card
        item {
            Spacer(Modifier.height(140.dp))
        }
        }
    }
}

@Composable
private fun DailyNoteCard(
    savedNote: String,
    onSaveNote: (String) -> Unit,
    expandRequestId: Int = 0,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    var expanded by remember { mutableStateOf(false) }
    var draft by remember(savedNote) { mutableStateOf(savedNote) }

    LaunchedEffect(expandRequestId) {
        if (expandRequestId > 0) {
            expanded = true
        }
    }

    val cardBg = style.cardContainerColor()
    val cardFg = style.cardContentColor(cardBg)
    val secondaryFg = style.cardSecondaryContentColor(cardBg)

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_note_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = cardBg,
            contentColor = cardFg,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = style.cardElevation()),
    ) {
        val border = style.cardBorder()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (border != null) Modifier.border(border, RoundedCornerShape(22.dp)) else Modifier)
                .clickable {
                    HapticEngine.click(context, style.hapticsEnabled, view)
                    expanded = !expanded
                }
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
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
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Nota del día",
                            style = MaterialTheme.typography.titleSmall,
                            color = cardFg,
                        )
                        if (!expanded) {
                            Text(
                                text = savedNote.ifBlank { "Escribe cómo estuvo tu día (máx. 160)" },
                                style = MaterialTheme.typography.bodySmall,
                                color = secondaryFg,
                                maxLines = 2,
                            )
                        }
                    }
                }
                TextButton(
                    onClick = {
                        HapticEngine.click(context, style.hapticsEnabled, view)
                        expanded = !expanded
                    },
                    modifier = Modifier.testTag("daily_note_toggle_btn"),
                ) {
                    Text(
                        text = if (expanded) "Cerrar" else if (savedNote.isBlank()) "Escribir" else "Editar",
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { if (it.length <= 160) draft = it },
                        placeholder = { Text("¿Cómo te fue hoy? (máx. 160 caracteres)") },
                        maxLines = 3,
                        supportingText = {
                            Text("${draft.length}/160")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_note_input"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Button(
                            onClick = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                onSaveNote(draft)
                                expanded = false
                            },
                            modifier = Modifier.testTag("daily_note_save_btn"),
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Guardar nota", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHoyView(
    archivedCount: Int,
    onCreateNewClick: () -> Unit,
    onEnterDemoMode: () -> Unit,
    onOpenArchivedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val accent = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(top = 12.dp, bottom = 104.dp),
        contentAlignment = Alignment.Center,
    ) {
        val emptyBg = style.cardContainerColor()
        ElevatedCard(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = emptyBg,
                contentColor = style.cardContentColor(emptyBg),
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = style.cardElevation()),
        ) {
            val border = style.cardBorder()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (border != null) Modifier.border(border, RoundedCornerShape(28.dp)) else Modifier)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TaskAlt,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(36.dp),
                    )
                }

                Text(
                    text = "Empieza tu primer hábito",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = "Crea hábitos simples o con contador diario y sigue tu avance visual sin distracciones.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .widthIn(min = 220.dp, max = 280.dp)
                        .padding(top = 4.dp),
                ) {
                    Button(
                        onClick = onCreateNewClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("empty_create_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Crear hábito", maxLines = 1, softWrap = false)
                    }

                    OutlinedButton(
                        onClick = onEnterDemoMode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("empty_demo_button"),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Explorar datos de prueba", maxLines = 1, softWrap = false)
                    }

                    if (archivedCount > 0) {
                        TextButton(
                            onClick = onOpenArchivedClick,
                            modifier = Modifier.testTag("hoy_archived_button"),
                        ) {
                            Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ver archivados ($archivedCount)", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}
