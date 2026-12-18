package com.example.widget

import android.content.Context
import android.content.Intent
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
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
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
import com.example.data.local.CycleTaskEntity
import com.example.notifications.CycleAlarmScheduler
import com.example.util.DateHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

val CycleIdParamKey = ActionParameters.Key<Long>("cycle_id")

data class WidgetCycleItem(
    val entity: CycleTaskEntity,
    val daysRemaining: Int,
    val statusText: String,
    val isUrgent: Boolean,
    val isSoon: Boolean,
)

private fun buildWidgetCycleItems(cycles: List<CycleTaskEntity>, today: Long): List<WidgetCycleItem> {
    return cycles
        .filter { !it.isArchived }
        .map { c ->
            val interval = c.intervalDays.coerceAtLeast(1)
            val dueDay = c.lastCompletedEpochDay + interval
            val daysRemaining = (dueDay - today).toInt()
            val warningThreshold = (interval / 4).coerceIn(1, 5)
            val status = when {
                daysRemaining < -1 -> "${-daysRemaining}d retraso"
                daysRemaining == -1 -> "1d retraso"
                daysRemaining == 0 -> "Vence hoy"
                daysRemaining == 1 -> "Vence mañana"
                else -> "En $daysRemaining días"
            }
            WidgetCycleItem(
                entity = c,
                daysRemaining = daysRemaining,
                statusText = status,
                isUrgent = daysRemaining <= 0,
                isSoon = daysRemaining in 1..warningThreshold,
            )
        }
        .sortedBy { it.daysRemaining }
        .take(3)
}

class CyclesWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = AppDatabase.getInstance(context).cycleDao()
        val today = DateHelper.todayEpochDay()
        val initialItems = withContext(Dispatchers.IO) {
            buildWidgetCycleItems(dao.getCyclesOnce(), today)
        }

        provideContent {
            val items by dao.observeCycles()
                .map { buildWidgetCycleItems(it, today) }
                .collectAsState(initial = initialItems)
            GlanceTheme {
                CyclesWidgetRootContent(
                    context = context,
                    items = items,
                )
            }
        }
    }
}

@Composable
private fun CyclesWidgetRootContent(
    context: Context,
    items: List<WidgetCycleItem>,
) {
    val size = LocalSize.current
    val maxRows = if (size.height < 145.dp) 2 else 3
    val visibleItems = items.take(maxRows)
    val hasUndo = WidgetUndoStore.getCycleUndo(context) != null
    val openCiclosIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(CycleAlarmScheduler.EXTRA_OPEN_TAB, "ciclos")
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surface)
            .cornerRadius(22.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.Start,
        ) {
            Text(
                text = context.getString(R.string.cycles_widget_name),
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = GlanceModifier.clickable(actionStartActivity(openCiclosIntent)),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            if (hasUndo) {
                Box(
                    modifier = GlanceModifier
                        .size(28.dp)
                        .cornerRadius(14.dp)
                        .background(GlanceTheme.colors.secondaryContainer)
                        .clickable(actionRunCallback<UndoCycleWidgetAction>()),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_undo),
                        contentDescription = context.getString(R.string.widget_undo_cd),
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.primary),
                        modifier = GlanceModifier.size(16.dp),
                    )
                }
                Spacer(modifier = GlanceModifier.width(6.dp))
            }
            Text(
                text = "Ciclos",
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = GlanceModifier.clickable(actionStartActivity(openCiclosIntent)),
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        if (visibleItems.isEmpty()) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(actionStartActivity(openCiclosIntent)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = context.getString(R.string.cycles_widget_empty),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 12.sp,
                    ),
                )
            }
        } else {
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                visibleItems.forEachIndexed { idx, item ->
                    if (idx > 0) {
                        Spacer(modifier = GlanceModifier.height(6.dp))
                    }
                    CycleWidgetRowItem(
                        context = context,
                        item = item,
                        openIntent = openCiclosIntent,
                    )
                }
            }
        }
    }
}

@Composable
private fun CycleWidgetRowItem(
    context: Context,
    item: WidgetCycleItem,
    openIntent: Intent,
) {
    val ringProvider = when {
        item.isUrgent -> ColorProvider(day = Color(0xFFDC2626), night = Color(0xFFF87171))
        item.isSoon -> ColorProvider(day = Color(0xFFD97706), night = Color(0xFFFBBF24))
        else -> ColorProvider(day = Color(0xFF10B981), night = Color(0xFF34D399))
    }
    val whiteProvider = ColorProvider(day = Color.White, night = Color.White)

    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(GlanceTheme.colors.surfaceVariant)
            .cornerRadius(14.dp)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Mini ring badge representing urgency state
        Box(
            modifier = GlanceModifier
                .size(28.dp)
                .cornerRadius(14.dp)
                .background(ringProvider)
                .clickable(actionStartActivity(openIntent)),
            contentAlignment = Alignment.Center,
        ) {
            val badgeText = when {
                item.daysRemaining < 0 -> "${item.daysRemaining}"
                item.daysRemaining == 0 -> "!"
                else -> "${item.daysRemaining}d"
            }
            Text(
                text = badgeText,
                style = TextStyle(
                    color = whiteProvider,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }

        Spacer(modifier = GlanceModifier.width(8.dp))

        Column(
            modifier = GlanceModifier
                .defaultWeight()
                .clickable(actionStartActivity(openIntent)),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val emoji = item.entity.emoji
                if (!emoji.isNullOrBlank()) {
                    Text(
                        text = emoji,
                        style = TextStyle(fontSize = 12.sp),
                    )
                    Spacer(modifier = GlanceModifier.width(4.dp))
                }
                Text(
                    text = item.entity.name,
                    maxLines = 1,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(1.dp))
            Text(
                text = item.statusText,
                style = TextStyle(
                    color = ringProvider,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }

        Spacer(modifier = GlanceModifier.width(8.dp))

        Box(
            modifier = GlanceModifier
                .size(34.dp)
                .cornerRadius(17.dp)
                .background(GlanceTheme.colors.secondaryContainer)
                .clickable(
                    actionRunCallback<CompleteCycleWidgetAction>(
                        actionParametersOf(CycleIdParamKey to item.entity.id),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_check),
                contentDescription = context.getString(R.string.cycles_widget_complete_cd),
                colorFilter = ColorFilter.tint(ringProvider),
                modifier = GlanceModifier.size(18.dp),
            )
        }
    }
}

class CompleteCycleWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val cycleId = parameters[CycleIdParamKey] ?: return
        val today = DateHelper.todayEpochDay()
        withContext(Dispatchers.IO) {
            val dao = AppDatabase.getInstance(context).cycleDao()
            val previous = dao.getCycleByIdOnce(cycleId) ?: return@withContext
            WidgetUndoStore.saveCycleUndo(
                context = context,
                snapshot = CycleWidgetUndoSnapshot(
                    cycleId = cycleId,
                    previousLastCompletedEpochDay = previous.lastCompletedEpochDay,
                    previousCompletedCount = previous.completedCount,
                ),
            )
            val updated = dao.markCycleCompleted(cycleId, today)
            if (updated != null && updated.reminderEnabled) {
                CycleAlarmScheduler.scheduleCycleReminder(context, updated)
            }
        }
        CyclesWidget().updateAll(context)
    }
}

class UndoCycleWidgetAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val snapshot = WidgetUndoStore.getCycleUndo(context) ?: return
        withContext(Dispatchers.IO) {
            val dao = AppDatabase.getInstance(context).cycleDao()
            val current = dao.getCycleByIdOnce(snapshot.cycleId)
            if (current != null) {
                val restored = current.copy(
                    lastCompletedEpochDay = snapshot.previousLastCompletedEpochDay,
                    completedCount = snapshot.previousCompletedCount.coerceAtLeast(0),
                )
                dao.updateCycle(restored)
                if (restored.reminderEnabled && !restored.isArchived) {
                    CycleAlarmScheduler.scheduleCycleReminder(context, restored)
                }
            }
            WidgetUndoStore.clearCycleUndo(context)
        }
        CyclesWidget().updateAll(context)
    }
}

class CyclesWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CyclesWidget()
}
