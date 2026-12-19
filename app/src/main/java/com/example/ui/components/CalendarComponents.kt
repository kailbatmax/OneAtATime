package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Science
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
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
import com.example.ui.theme.LocalExpressiveStyle
import com.example.ui.theme.WeeklyGoldAccentDark
import com.example.ui.theme.WeeklyGoldAccentLight
import com.example.util.DateHelper
import com.example.util.HapticEngine
import com.example.util.YearMonthKey
import kotlin.math.min

@Composable
fun DemoModeBanner(
    onExitDemoMode: () -> Unit,
    onTestDemoNotification: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val bannerBg = style.cardContainerColor(MaterialTheme.colorScheme.tertiaryContainer)
    val bannerFg = style.cardContentColor(bannerBg)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bannerBg,
        contentColor = bannerFg,
        border = style.cardBorder(),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Science,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Estás explorando datos de prueba",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onTestDemoNotification != null) {
                    TextButton(
                        onClick = onTestDemoNotification,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("banner_test_notification_btn"),
                    ) {
                        Text("Probar aviso", maxLines = 1, softWrap = false)
                    }
                }
                TextButton(
                    onClick = onExitDemoMode,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("exit_demo_banner_btn"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Salir del ejemplo", maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

@Composable
fun ContextualHintBanner(
    text: String,
    onDismiss: () -> Unit,
    dismissTestTag: String,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val hintBg = style.cardContainerColor(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
    val hintFg = style.cardContentColor(hintBg)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = hintBg,
        contentColor = hintFg,
        border = style.cardBorder(),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 10.dp, top = 10.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp),
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                TextButton(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag(dismissTestTag),
                ) {
                    Text("Entendido", maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

@Composable
fun ItemContextMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
    tagPrefix: String,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        if (onMoveUp != null) {
            DropdownMenuItem(
                text = { Text("Subir") },
                leadingIcon = { Icon(Icons.Rounded.ArrowUpward, contentDescription = null) },
                onClick = {
                    onDismiss()
                    onMoveUp()
                },
                modifier = Modifier.testTag("${tagPrefix}_menu_move_up"),
            )
        }
        if (onMoveDown != null) {
            DropdownMenuItem(
                text = { Text("Bajar") },
                leadingIcon = { Icon(Icons.Rounded.ArrowDownward, contentDescription = null) },
                onClick = {
                    onDismiss()
                    onMoveDown()
                },
                modifier = Modifier.testTag("${tagPrefix}_menu_move_down"),
            )
        }
        DropdownMenuItem(
            text = { Text("Editar") },
            leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
            onClick = {
                onDismiss()
                onEdit()
            },
            modifier = Modifier.testTag("${tagPrefix}_menu_edit"),
        )
        DropdownMenuItem(
            text = { Text("Archivar") },
            leadingIcon = { Icon(Icons.Rounded.Archive, contentDescription = null) },
            onClick = {
                onDismiss()
                onArchive()
            },
            modifier = Modifier.testTag("${tagPrefix}_menu_archive"),
        )
        DropdownMenuItem(
            text = {
                Text(
                    text = "Eliminar",
                    color = MaterialTheme.colorScheme.error,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            onClick = {
                onDismiss()
                onDelete()
            },
            modifier = Modifier.testTag("${tagPrefix}_menu_delete"),
        )
    }
}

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
                maxLines = 1,
                softWrap = false,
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
fun WeekSelectorHeader(
    weekStartEpochDay: Long,
    isCurrentWeek: Boolean,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onResetWeek: () -> Unit,
) {
    val label = if (isCurrentWeek) {
        "Esta semana · ${DateHelper.formatWeekRange(weekStartEpochDay)}"
    } else {
        DateHelper.formatWeekRange(weekStartEpochDay)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(
            onClick = onPreviousWeek,
            modifier = Modifier.testTag("prev_week_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Semana anterior",
            )
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { onResetWeek() }
                .testTag("week_title_button"),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        IconButton(
            onClick = onNextWeek,
            modifier = Modifier.testTag("next_week_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Semana siguiente",
            )
        }
    }
}

@Composable
fun WeeklyCompactSegments(
    completedCount: Int,
    weeklyGoal: Int,
    accent: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val goldAccent = if (isDark) WeeklyGoldAccentDark else WeeklyGoldAccentLight
    val goalMet = completedCount >= weeklyGoal
    val activeColor = if (goalMet) goldAccent else accent

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(weeklyGoal.coerceIn(1, 7)) { idx ->
                val filled = idx < completedCount
                val segColor by animateColorAsState(
                    targetValue = if (filled) activeColor else MaterialTheme.colorScheme.surfaceContainerHighest,
                    label = "weekly_seg_$idx",
                )
                Box(
                    modifier = Modifier
                        .size(width = 12.dp, height = 6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(segColor),
                )
            }
        }
        Text(
            text = "$completedCount/$weeklyGoal",
            style = MaterialTheme.typography.labelSmall,
            color = if (goalMet) goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HabitCardHeader(
    item: CalendarItemUi,
    onToggleToday: () -> Unit,
    onAdjustTodayCounter: (Int) -> Unit,
    onUndoToday: (() -> Unit)? = null,
    onFeedbackMessage: ((String) -> Unit)? = null,
    isTourTarget: Boolean = false,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    val accent = HabitPalette.swatchFor(item.entity.colorIndex).color(style.isDark)
    var inlineFeedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(inlineFeedback) {
        if (inlineFeedback != null) {
            delay(1400L)
            inlineFeedback = null
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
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
                HabitBadge(entity = item.entity, accent = accent)

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = item.entity.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (item.entity.subtitle.isNotBlank()) {
                        Text(
                            text = item.entity.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!item.entity.isCounterMode) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            WeeklyCompactSegments(
                                completedCount = item.currentWeekCount,
                                weeklyGoal = item.entity.weeklyGoalDays,
                                accent = accent,
                                isDark = style.isDark,
                            )
                            if (item.currentStreakDays > 0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = "${item.currentStreakDays}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            if (item.entity.isCounterMode) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(enabled = item.todayCount > 0) {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                onAdjustTodayCounter(-1)
                            }
                            .testTag("today_dec_${item.entity.id}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Restar",
                                modifier = Modifier.size(16.dp),
                                tint = if (item.todayCount > 0) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                },
                            )
                        }
                    }

                    Text(
                        text = "${item.todayCount}/${item.entity.dailyGoalCount}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (item.todayCompleted) accent else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )

                    Surface(
                        shape = CircleShape,
                        color = if (item.todayCompleted) accent else accent.copy(alpha = 0.16f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .clip(CircleShape)
                            .combinedClickable(
                                onClick = {
                                    HapticEngine.heavyClick(context, style.hapticsEnabled, view)
                                    onAdjustTodayCounter(1)
                                },
                                onLongClick = {
                                    if (item.todayCount > 0) {
                                        HapticEngine.doublePulse(context, style.hapticsEnabled, view)
                                        inlineFeedback = "-1"
                                        onFeedbackMessage?.invoke("Se restó 1 en ${item.entity.name}")
                                        if (onUndoToday != null) onUndoToday() else onAdjustTodayCounter(-1)
                                    } else {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                    }
                                },
                            )
                            .then(if (isTourTarget) Modifier.tourTarget("tour_habit_check") else Modifier)
                            .testTag("today_inc_${item.entity.id}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Sumar (mantener para restar 1)",
                                modifier = Modifier.size(16.dp),
                                tint = if (item.todayCompleted) Color.White else accent,
                            )
                        }
                    }
                }
            } else {
                val todayScale by animateFloatAsState(
                    targetValue = if (item.todayCompleted) 1.06f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "today_quick_btn",
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    inlineFeedback?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.testTag("habit_undo_badge_${item.entity.id}"),
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (item.todayCompleted) accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = if (!item.todayCompleted) BorderStroke(1.dp, accent.copy(alpha = 0.65f)) else null,
                        modifier = Modifier
                            .size(48.dp)
                            .scale(todayScale)
                            .clip(CircleShape)
                            .combinedClickable(
                                onClick = {
                                    HapticEngine.heavyClick(context, style.hapticsEnabled, view)
                                    if (!item.todayCompleted) {
                                        onToggleToday()
                                    }
                                },
                                onLongClick = {
                                    if (item.todayCompleted) {
                                        HapticEngine.doublePulse(context, style.hapticsEnabled, view)
                                        inlineFeedback = "Deshecho"
                                        onFeedbackMessage?.invoke("Deshecho hoy en ${item.entity.name}")
                                        if (onUndoToday != null) onUndoToday() else onToggleToday()
                                    } else {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                        inlineFeedback = "Sin marca"
                                    }
                                },
                            )
                            .then(if (isTourTarget) Modifier.tourTarget("tour_habit_check") else Modifier)
                            .testTag("today_check_${item.entity.id}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedContent(targetState = item.todayCompleted, label = "check_icon") { done ->
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Completar hoy (mantener para deshacer)",
                                    tint = if (done) Color.White else accent.copy(alpha = 0.7f),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // For counter habits, show weekly goal segments full-width underneath so nothing clips next to -/+
        if (item.entity.isCounterMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                WeeklyCompactSegments(
                    completedCount = item.currentWeekCount,
                    weeklyGoal = item.entity.weeklyGoalDays,
                    accent = accent,
                    isDark = style.isDark,
                )
                if (item.currentStreakDays > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "${item.currentStreakDays}d",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
                inlineFeedback?.let { msg ->
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.testTag("habit_undo_badge_${item.entity.id}"),
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HabitHeatmapCard(
    item: CalendarItemUi,
    todayEpochDay: Long,
    startsOnSunday: Boolean,
    onToggleToday: () -> Unit,
    onAdjustTodayCounter: (Int) -> Unit,
    onOpenDaySheet: (Long) -> Unit,
    onEditClick: (ActivityCalendarEntity) -> Unit,
    onArchiveClick: (ActivityCalendarEntity) -> Unit,
    onDeleteClick: (ActivityCalendarEntity) -> Unit,
    modifier: Modifier = Modifier,
    onMoveUpClick: (() -> Unit)? = null,
    onMoveDownClick: (() -> Unit)? = null,
    onUndoToday: (() -> Unit)? = null,
    onFeedbackMessage: ((String) -> Unit)? = null,
    onTogglePastDay: ((Long) -> Unit)? = null,
    onAdjustPastCounter: ((Long, Int) -> Unit)? = null,
    dailyNotes: Map<Long, String> = emptyMap(),
    isTourTarget: Boolean = false,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val accent = HabitPalette.swatchFor(item.entity.colorIndex).color(style.isDark)
    val emptyCellColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val currentWeekStart = DateHelper.startOfWeekEpochDay(todayEpochDay, startsOnSunday)
    var showMenu by remember { mutableStateOf(false) }
    var selectedPastDay by remember { mutableStateOf<Long?>(null) }

    fun handlePrimaryTap() {
        HapticEngine.heavyClick(context, style.hapticsEnabled, view)
        if (item.entity.isCounterMode) {
            onAdjustTodayCounter(1)
        } else if (!item.todayCompleted) {
            onToggleToday()
        }
    }

    val heatCardBg = style.cardContainerColor()
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("habit_card_${item.entity.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = heatCardBg,
            contentColor = style.cardContentColor(heatCardBg),
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = style.cardElevation()),
    ) {
        val border = style.cardBorder()
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (border != null) Modifier.border(border, RoundedCornerShape(24.dp)) else Modifier)
                    .combinedClickable(
                        onClick = { handlePrimaryTap() },
                        onLongClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            showMenu = true
                        },
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HabitCardHeader(
                    item = item,
                    onToggleToday = onToggleToday,
                    onAdjustTodayCounter = onAdjustTodayCounter,
                    onUndoToday = onUndoToday,
                    onFeedbackMessage = onFeedbackMessage,
                    isTourTarget = isTourTarget,
                )

                // Edge-to-edge adaptive heatmap grid with unclipped rounded corners and per-day tap popover
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                        .then(if (isTourTarget) Modifier.tourTarget("tour_habit_grid") else Modifier)
                        .testTag("habit_heatmap_${item.entity.id}"),
                ) {
                    val gapDp = 3.dp
                    val insetDp = 1.dp
                    val heightDp = maxHeight
                    val usableHeightDp = (heightDp - insetDp * 2).coerceAtLeast(16.dp)
                    val cellHeightDp = ((usableHeightDp - gapDp * 6) / 7f).coerceAtLeast(8.dp)
                    val weeksToShow = (((maxWidth - insetDp * 2 + gapDp) / (cellHeightDp + gapDp)).toInt())
                        .coerceIn(10, 32)
                    val startWeek = currentWeekStart - ((weeksToShow - 1) * 7L)

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(heightDp)
                            .pointerInput(weeksToShow, startWeek, todayEpochDay) {
                                val insetPx = with(density) { insetDp.toPx() }
                                val gapPx = with(density) { gapDp.toPx() }
                                detectTapGestures { offset ->
                                    val drawW = (size.width - insetPx * 2f).coerceAtLeast(10f)
                                    val drawH = (size.height - insetPx * 2f).coerceAtLeast(10f)
                                    val cellW = ((drawW - gapPx * (weeksToShow - 1)) / weeksToShow).coerceAtLeast(4f)
                                    val cellH = ((drawH - gapPx * 6) / 7f).coerceAtLeast(4f)
                                    val totalGridH = cellH * 7f + gapPx * 6f
                                    val startY = insetPx + ((drawH - totalGridH) / 2f).coerceAtLeast(0f)

                                    val col = ((offset.x - insetPx) / (cellW + gapPx)).toInt().coerceIn(0, weeksToShow - 1)
                                    val row = ((offset.y - startY) / (cellH + gapPx)).toInt().coerceIn(0, 6)
                                    val tappedDay = startWeek + (col * 7L) + row
                                    if (tappedDay <= todayEpochDay) {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                        selectedPastDay = tappedDay
                                    } else {
                                        onOpenDaySheet(todayEpochDay)
                                    }
                                }
                            },
                    ) {
                        val inset = insetDp.toPx()
                        val gap = gapDp.toPx()
                        val drawW = (size.width - inset * 2f).coerceAtLeast(10f)
                        val drawH = (size.height - inset * 2f).coerceAtLeast(10f)
                        val cellW = ((drawW - gap * (weeksToShow - 1)) / weeksToShow).coerceAtLeast(4f)
                        val cellH = ((drawH - gap * 6) / 7f).coerceAtLeast(4f)
                        val totalGridH = cellH * 7f + gap * 6f
                        val startY = inset + ((drawH - totalGridH) / 2f).coerceAtLeast(0f)

                        for (w in 0 until weeksToShow) {
                            val weekStart = startWeek + (w * 7L)
                            for (d in 0 until 7) {
                                val epochDay = weekStart + d
                                val x = inset + w * (cellW + gap)
                                val y = startY + d * (cellH + gap)
                                val ratio = item.ratioOn(epochDay)
                                val fill = when {
                                    epochDay > todayEpochDay -> emptyCellColor.copy(alpha = 0.35f)
                                    ratio <= 0f -> emptyCellColor
                                    else -> accent.copy(alpha = 0.25f + ratio * 0.75f)
                                }
                                drawRoundRect(
                                    color = fill,
                                    topLeft = Offset(x, y),
                                    size = Size(cellW, cellH),
                                    cornerRadius = CornerRadius(min(cellW, cellH) * 0.28f),
                                )
                            }
                        }
                    }
                }
            }

            ItemContextMenu(
                expanded = showMenu,
                onDismiss = { showMenu = false },
                onEdit = { onEditClick(item.entity) },
                onArchive = { onArchiveClick(item.entity) },
                onDelete = { onDeleteClick(item.entity) },
                tagPrefix = "habit_${item.entity.id}",
                onMoveUp = onMoveUpClick,
                onMoveDown = onMoveDownClick,
            )
        }
    }

    selectedPastDay?.let { day ->
        val dayCount = item.countOn(day)
        val dayDone = item.isCompletedOn(day)
        val dayNote = dailyNotes[day].orEmpty()
        AlertDialog(
            onDismissRequest = { selectedPastDay = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.testTag("past_day_dialog"),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HabitBadge(entity = item.entity, accent = accent, modifier = Modifier.size(36.dp))
                    Column {
                        Text(
                            text = item.entity.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = DateHelper.formatFullDate(day),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val statusLabel = if (item.entity.isCounterMode) {
                        stringResource(R.string.past_day_counter_status, dayCount, item.entity.dailyGoalCount)
                    } else if (dayDone) {
                        stringResource(R.string.past_day_done)
                    } else {
                        stringResource(R.string.past_day_pending)
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (dayDone) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, if (dayDone) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (dayDone) accent else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }

                    if (dayNote.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.past_day_note_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = dayNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    if (item.entity.isCounterMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    onAdjustPastCounter?.invoke(day, -1)
                                },
                                enabled = dayCount > 0,
                                modifier = Modifier.testTag("past_day_dec_btn"),
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Restar", modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "$dayCount / ${item.entity.dailyGoalCount}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 18.dp),
                            )
                            Button(
                                onClick = {
                                    HapticEngine.heavyClick(context, style.hapticsEnabled, view)
                                    onAdjustPastCounter?.invoke(day, 1)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                                modifier = Modifier.testTag("past_day_inc_btn"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Sumar", modifier = Modifier.size(18.dp))
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                HapticEngine.heavyClick(context, style.hapticsEnabled, view)
                                onTogglePastDay?.invoke(day)
                            },
                            colors = if (dayDone) {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                )
                            } else {
                                ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = Color.White,
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("past_day_toggle_btn"),
                        ) {
                            Icon(
                                imageVector = if (dayDone) Icons.Rounded.Close else Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(if (dayDone) R.string.past_day_unmark else R.string.past_day_mark),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { selectedPastDay = null },
                    modifier = Modifier.testTag("past_day_close_btn"),
                ) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HabitWeeklyStripCard(
    item: CalendarItemUi,
    todayEpochDay: Long,
    startsOnSunday: Boolean,
    onToggleDay: (Long) -> Unit,
    onAdjustCounter: (Long, Int) -> Unit,
    onEditClick: (ActivityCalendarEntity) -> Unit,
    onArchiveClick: (ActivityCalendarEntity) -> Unit,
    onDeleteClick: (ActivityCalendarEntity) -> Unit,
    modifier: Modifier = Modifier,
    notedDays: Set<Long> = emptySet(),
    onMoveUpClick: (() -> Unit)? = null,
    onMoveDownClick: (() -> Unit)? = null,
    weekStartEpochDay: Long = DateHelper.startOfWeekEpochDay(todayEpochDay, startsOnSunday),
    onUndoToday: (() -> Unit)? = null,
    onFeedbackMessage: ((String) -> Unit)? = null,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    val accent = HabitPalette.swatchFor(item.entity.colorIndex).color(style.isDark)
    val weekDays = (0L..6L).map { weekStartEpochDay + it }
    val initials = DateHelper.weekdayInitials(startsOnSunday)
    var showMenu by remember { mutableStateOf(false) }

    val stripCardBg = style.cardContainerColor()
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = stripCardBg,
            contentColor = style.cardContentColor(stripCardBg),
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = style.cardElevation()),
    ) {
        val border = style.cardBorder()
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (border != null) Modifier.border(border, RoundedCornerShape(24.dp)) else Modifier)
                    .combinedClickable(
                        onClick = {
                            HapticEngine.heavyClick(context, style.hapticsEnabled, view)
                            if (item.entity.isCounterMode) {
                                onAdjustCounter(todayEpochDay, 1)
                            } else if (!item.todayCompleted) {
                                onToggleDay(todayEpochDay)
                            }
                        },
                        onLongClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            showMenu = true
                        },
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HabitCardHeader(
                    item = item,
                    onToggleToday = { onToggleDay(todayEpochDay) },
                    onAdjustTodayCounter = { delta -> onAdjustCounter(todayEpochDay, delta) },
                    onUndoToday = onUndoToday,
                    onFeedbackMessage = onFeedbackMessage,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    weekDays.forEachIndexed { idx, day ->
                        val ratio = item.ratioOn(day)
                        val completed = item.isCompletedOn(day)
                        val isToday = day == todayEpochDay
                        val chipBg by animateColorAsState(
                            targetValue = when {
                                completed -> accent
                                ratio > 0f -> accent.copy(alpha = 0.25f + ratio * 0.45f)
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            label = "week_chip_bg",
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (!completed) {
                                        HapticEngine.heavyClick(context, style.hapticsEnabled, view)
                                    } else {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                    }
                                    onToggleDay(day)
                                }
                                .padding(vertical = 2.dp)
                                .testTag("week_day_${item.entity.id}_$day"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = initials[idx],
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isToday) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(chipBg)
                                    .then(
                                        if (isToday && !completed) {
                                            Modifier.border(1.5.dp, accent, RoundedCornerShape(12.dp))
                                        } else {
                                            Modifier
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${DateHelper.dayOfMonth(day)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (completed || isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = if (completed) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                if (day in notedDays) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 3.dp)
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(if (completed) Color.White else accent),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            ItemContextMenu(
                expanded = showMenu,
                onDismiss = { showMenu = false },
                onEdit = { onEditClick(item.entity) },
                onArchive = { onArchiveClick(item.entity) },
                onDelete = { onDeleteClick(item.entity) },
                tagPrefix = "habit_${item.entity.id}",
                onMoveUp = onMoveUpClick,
                onMoveDown = onMoveDownClick,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IndividualActivityCalendarCard(
    item: CalendarItemUi,
    selectedMonth: YearMonthKey,
    todayEpochDay: Long,
    startsOnSunday: Boolean,
    onToggleDay: (calendarId: Long, epochDay: Long) -> Unit,
    onAdjustCounter: (calendarId: Long, epochDay: Long, delta: Int) -> Unit,
    onEditClick: (ActivityCalendarEntity) -> Unit,
    onArchiveClick: (ActivityCalendarEntity) -> Unit,
    onDeleteClick: (ActivityCalendarEntity) -> Unit,
    modifier: Modifier = Modifier,
    notedDays: Set<Long> = emptySet(),
    onMoveUpClick: (() -> Unit)? = null,
    onMoveDownClick: (() -> Unit)? = null,
    onUndoToday: (() -> Unit)? = null,
    onFeedbackMessage: ((String) -> Unit)? = null,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    val swatch = HabitPalette.swatchFor(item.entity.colorIndex)
    val accent = swatch.color(style.isDark)
    val weeks = DateHelper.monthCalendarWeeks(selectedMonth, startsOnSunday)
    val initials = DateHelper.weekdayInitials(startsOnSunday)
    var showMenu by remember { mutableStateOf(false) }

    val monthCardBg = style.cardContainerColor()
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = monthCardBg,
            contentColor = style.cardContentColor(monthCardBg),
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = style.cardElevation()),
    ) {
        val border = style.cardBorder()
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (border != null) Modifier.border(border, RoundedCornerShape(24.dp)) else Modifier)
                    .combinedClickable(
                        onClick = {
                            HapticEngine.heavyClick(context, style.hapticsEnabled, view)
                            if (item.entity.isCounterMode) {
                                onAdjustCounter(item.entity.id, todayEpochDay, 1)
                            } else if (!item.todayCompleted) {
                                onToggleDay(item.entity.id, todayEpochDay)
                            }
                        },
                        onLongClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            showMenu = true
                        },
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HabitCardHeader(
                    item = item,
                    onToggleToday = { onToggleDay(item.entity.id, todayEpochDay) },
                    onAdjustTodayCounter = { delta -> onAdjustCounter(item.entity.id, todayEpochDay, delta) },
                    onUndoToday = onUndoToday,
                    onFeedbackMessage = onFeedbackMessage,
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    initials.forEach { initial ->
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    weeks.forEach { weekDays ->
                        val weekCount = weekDays.count { day -> day != null && item.isCompletedOn(day) }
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
                                        val ratio = item.ratioOn(epochDay)
                                        val completed = item.isCompletedOn(epochDay)
                                        val isToday = epochDay == todayEpochDay
                                        val cellBg by animateColorAsState(
                                            targetValue = when {
                                                completed -> accent
                                                ratio > 0f -> accent.copy(alpha = 0.25f + ratio * 0.45f)
                                                else -> Color.Transparent
                                            },
                                            label = "cell_bg",
                                        )

                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .padding(2.dp)
                                                .aspectRatio(1f)
                                                .clip(CircleShape)
                                                .background(cellBg)
                                                .then(
                                                    if (isToday && !completed) {
                                                        Modifier.border(1.5.dp, accent, CircleShape)
                                                    } else {
                                                        Modifier
                                                    },
                                                )
                                                .clickable {
                                                    if (!completed) {
                                                        HapticEngine.heavyClick(context, style.hapticsEnabled, view)
                                                    } else {
                                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                                    }
                                                    onToggleDay(item.entity.id, epochDay)
                                                }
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
                                                maxLines = 1,
                                                softWrap = false,
                                            )
                                            if (epochDay in notedDays) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomCenter)
                                                        .padding(bottom = 3.dp)
                                                        .size(4.dp)
                                                        .clip(CircleShape)
                                                        .background(if (completed) Color.White else accent),
                                                )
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
                        }
                    }
                }
            }

            ItemContextMenu(
                expanded = showMenu,
                onDismiss = { showMenu = false },
                onEdit = { onEditClick(item.entity) },
                onArchive = { onArchiveClick(item.entity) },
                onDelete = { onDeleteClick(item.entity) },
                tagPrefix = "habit_${item.entity.id}",
                onMoveUp = onMoveUpClick,
                onMoveDown = onMoveDownClick,
            )
        }
    }
}
