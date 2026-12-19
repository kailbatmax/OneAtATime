package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.DayCompletionEntity
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.preferences.WeekStartDay
import com.example.data.repository.HabitCalendarRepository
import com.example.data.repository.WidgetActivityRow
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.WeeklyGoldAccentDark
import com.example.ui.theme.WeeklyGoldAccentLight
import com.example.util.DateHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

val CalendarIdParamKey = ActionParameters.Key<Long>("calendar_id")

class OneAtATimeWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = AppDatabase.getInstance(context).habitDao()
        val repo = HabitCalendarRepository(dao)
        val prefs = ThemePreferencesRepository(context).preferencesFlow.first()
        val startsOnSunday = prefs.weekStartDay == WeekStartDay.SUNDAY
        val today = DateHelper.todayEpochDay()
        val initialRows = withContext(Dispatchers.IO) {
            repo.getWidgetRowsOnce(today, startsOnSunday)
        }
        val palette = WidgetThemeResolver.resolve(context, prefs)
        val localizedCtx = WidgetThemeResolver.localizedContext(context, prefs.appLanguage)

        provideContent {
            val rows by repo.observeWidgetRows(today, startsOnSunday).collectAsState(initial = initialRows)
            GlanceTheme {
                WidgetRootContent(
                    context = localizedCtx,
                    palette = palette,
                    todayEpochDay = today,
                    rows = rows,
                )
            }
        }
    }
}

@Composable
private fun WidgetRootContent(
    context: Context,
    palette: WidgetThemePalette,
    todayEpochDay: Long,
    rows: List<WidgetActivityRow>,
) {
    val size = LocalSize.current
    val maxRows = if (size.height < 145.dp) 2 else 3
    val visibleRows = rows.take(maxRows)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(22.dp)
            .background(if (palette.showOutlines) palette.outline else palette.background)
            .padding(if (palette.showOutlines) 1.dp else 0.dp),
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(palette.background)
                .cornerRadius(if (palette.showOutlines) 21.dp else 22.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
        val hasUndo = WidgetUndoStore.getHabitUndo(context) != null
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.Start,
        ) {
            Text(
                text = context.getString(R.string.app_name),
                style = TextStyle(
                    color = palette.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = GlanceModifier.clickable(actionStartActivity<MainActivity>()),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            if (hasUndo) {
                Box(
                    modifier = GlanceModifier
                        .size(28.dp)
                        .cornerRadius(14.dp)
                        .background(palette.accentSoftBg)
                        .clickable(actionRunCallback<UndoHabitWidgetAction>()),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_undo),
                        contentDescription = context.getString(R.string.widget_undo_cd),
                        colorFilter = ColorFilter.tint(palette.accent),
                        modifier = GlanceModifier.size(16.dp),
                    )
                }
                Spacer(modifier = GlanceModifier.width(6.dp))
            }
            Text(
                text = context.getString(R.string.widget_title),
                style = TextStyle(
                    color = palette.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = GlanceModifier.clickable(actionStartActivity<MainActivity>()),
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        if (visibleRows.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = context.getString(R.string.widget_empty),
                    style = TextStyle(
                        color = palette.onSurfaceVariant,
                        fontSize = 12.sp,
                    ),
                )
            }
        } else {
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                visibleRows.forEachIndexed { idx, row ->
                    if (idx > 0) {
                        Spacer(modifier = GlanceModifier.height(6.dp))
                    }
                    WidgetActivityRowItem(
                        context = context,
                        palette = palette,
                        row = row,
                        todayEpochDay = todayEpochDay,
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun WidgetActivityRowItem(
    context: Context,
    palette: WidgetThemePalette,
    row: WidgetActivityRow,
    todayEpochDay: Long,
) {
    val swatch = HabitPalette.swatchFor(row.calendar.colorIndex)
    val accentProvider = ColorProvider(day = swatch.lightColor, night = swatch.darkColor)
    val checkFgProvider = if (palette.isDark) {
        ColorProvider(day = Color(0xFF0F172A), night = Color(0xFF0F172A))
    } else {
        ColorProvider(day = Color.White, night = Color.White)
    }

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(palette.rowBackground)
            .cornerRadius(14.dp)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = GlanceModifier
                .defaultWeight()
                .clickable(actionStartActivity<MainActivity>()),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val emoji = row.calendar.emoji
                if (!emoji.isNullOrBlank()) {
                    Text(
                        text = emoji,
                        style = TextStyle(fontSize = 12.sp),
                    )
                } else {
                    Box(
                        modifier = GlanceModifier
                            .size(8.dp)
                            .cornerRadius(4.dp)
                            .background(accentProvider),
                    ) {}
                }
                Spacer(modifier = GlanceModifier.width(6.dp))
                Text(
                    text = row.calendar.name,
                    maxLines = 1,
                    style = TextStyle(
                        color = palette.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(2.dp))
            val subText = if (row.calendar.isCounterMode) {
                "${row.completedWeekDaysCount}/${row.calendar.weeklyGoalDays} · ${row.todayCount}/${row.calendar.dailyGoalCount}"
            } else {
                "${row.completedWeekDaysCount}/${row.calendar.weeklyGoalDays}"
            }
            Text(
                text = subText,
                style = TextStyle(
                    color = if (row.weeklyGoalMet) palette.gold else palette.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = if (row.weeklyGoalMet) FontWeight.Bold else FontWeight.Normal,
                ),
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            row.weekDays.forEach { day ->
                val dayCount = row.completedWeekCounts[day] ?: 0
                val done = if (row.calendar.isCounterMode) {
                    dayCount >= row.calendar.dailyGoalCount
                } else {
                    dayCount > 0
                }
                val isToday = day == todayEpochDay
                Box(
                    modifier = GlanceModifier
                        .padding(horizontal = 2.dp)
                        .size(if (isToday) 12.dp else 10.dp)
                        .cornerRadius(6.dp)
                        .background(
                            when {
                                done -> accentProvider
                                dayCount > 0 -> ColorProvider(
                                    day = swatch.lightColor.copy(alpha = 0.50f),
                                    night = swatch.darkColor.copy(alpha = 0.45f),
                                )
                                isToday -> palette.emptyOutline
                                else -> palette.mutedDot
                            },
                        ),
                ) {}
            }
        }

        Spacer(modifier = GlanceModifier.width(8.dp))

        Box(
            modifier = GlanceModifier
                .size(34.dp)
                .cornerRadius(17.dp)
                .background(
                    if (row.todayCompleted) accentProvider else palette.accentSoftBg,
                )
                .clickable(
                    actionRunCallback<ToggleTodayAction>(
                        actionParametersOf(CalendarIdParamKey to row.calendar.id),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                provider = ImageProvider(
                    if (row.todayCompleted) R.drawable.ic_widget_check else R.drawable.ic_widget_uncheck,
                ),
                contentDescription = context.getString(R.string.widget_toggle_cd),
                colorFilter = ColorFilter.tint(
                    if (row.todayCompleted) checkFgProvider else accentProvider,
                ),
                modifier = GlanceModifier.size(18.dp),
            )
        }
    }
}

class ToggleTodayAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val calendarId = parameters[CalendarIdParamKey] ?: return
        val today = DateHelper.todayEpochDay()
        withContext(Dispatchers.IO) {
            val dao = AppDatabase.getInstance(context).habitDao()
            val previous = dao.getCompletion(calendarId, today)
            WidgetUndoStore.saveHabitUndo(
                context = context,
                snapshot = HabitWidgetUndoSnapshot(
                    calendarId = calendarId,
                    epochDay = today,
                    hadRow = previous != null,
                    previousCount = previous?.countValue ?: 0,
                ),
            )
            dao.widgetActionToday(calendarId, today)
        }
        OneAtATimeWidget().updateAll(context)
    }
}

class UndoHabitWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val snapshot = WidgetUndoStore.getHabitUndo(context) ?: return
        withContext(Dispatchers.IO) {
            val dao = AppDatabase.getInstance(context).habitDao()
            if (snapshot.hadRow && snapshot.previousCount > 0) {
                dao.insertCompletion(
                    DayCompletionEntity(
                        calendarId = snapshot.calendarId,
                        epochDay = snapshot.epochDay,
                        countValue = snapshot.previousCount,
                    ),
                )
            } else {
                dao.deleteCompletion(snapshot.calendarId, snapshot.epochDay)
            }
            WidgetUndoStore.clearHabitUndo(context)
        }
        OneAtATimeWidget().updateAll(context)
    }
}

class OneAtATimeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = OneAtATimeWidget()
}
