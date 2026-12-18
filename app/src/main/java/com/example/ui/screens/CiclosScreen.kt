package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CycleTaskEntity
import com.example.ui.CycleItemUi
import com.example.ui.CycleUrgency
import com.example.ui.MainUiState
import com.example.ui.components.ContextualHintBanner
import com.example.ui.components.DemoModeBanner
import com.example.ui.components.HabitIcons
import com.example.ui.components.ItemContextMenu
import com.example.ui.theme.LocalExpressiveStyle
import com.example.util.HapticEngine
import java.util.Locale

private enum class CycleFilter(val label: String, val tag: String) {
    ALL("Todos", "ciclos_filter_all"),
    UPCOMING("Próximos", "ciclos_filter_upcoming"),
    OVERDUE("Vencidos", "ciclos_filter_overdue"),
}

@Composable
fun CiclosScreen(
    uiState: MainUiState,
    isExpandedLayout: Boolean = false,
    onCompleteCycleToday: (Long) -> Unit,
    onUndoCycleCompletion: (Long) -> Boolean = { false },
    onCreateCycleClick: () -> Unit,
    onEditCycleClick: (CycleTaskEntity) -> Unit,
    onArchiveCycleClick: (CycleTaskEntity) -> Unit,
    onDeleteCycleClick: (CycleTaskEntity) -> Unit,
    onDismissHint: () -> Unit,
    onEnterDemoMode: () -> Unit,
    onExitDemoMode: () -> Unit,
    onMoveCycleUp: (Long) -> Unit = {},
    onMoveCycleDown: (Long) -> Unit = {},
    onOpenArchivedClick: () -> Unit = {},
    onTestDemoNotification: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    val cycles = uiState.cycles
    var selectedFilter by remember { mutableStateOf(CycleFilter.ALL) }

    if (cycles.isEmpty() && !uiState.isLoading) {
        EmptyCiclosView(
            showHint = !uiState.appearance.hasSeenCiclosHint,
            archivedCount = uiState.archivedCycles.size,
            onDismissHint = onDismissHint,
            onCreateCycleClick = onCreateCycleClick,
            onEnterDemoMode = onEnterDemoMode,
            onOpenArchivedClick = onOpenArchivedClick,
            modifier = modifier,
        )
        return
    }

    val urgentCount = cycles.count {
        it.urgency == CycleUrgency.OVERDUE || it.urgency == CycleUrgency.DUE_TODAY
    }
    val filteredCycles = remember(cycles, selectedFilter) {
        when (selectedFilter) {
            CycleFilter.ALL -> cycles
            CycleFilter.UPCOMING -> cycles.filter { it.daysRemaining >= 0 }
            CycleFilter.OVERDUE -> cycles.filter { it.daysRemaining < 0 }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useTwoColumns = isExpandedLayout || maxWidth >= 560.dp
        val canReorder = selectedFilter == CycleFilter.ALL

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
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

        if (!uiState.appearance.hasSeenCiclosHint) {
            item {
                AnimatedVisibility(
                    visible = !uiState.appearance.hasSeenCiclosHint,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    ContextualHintBanner(
                        text = "Toca el círculo para reiniciar el ciclo, mantenlo pulsado para deshacer o toca la tarjeta para editar.",
                        onDismiss = onDismissHint,
                        dismissTestTag = "dismiss_ciclos_hint",
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ciclos",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Tareas periódicas con reinicio automático",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (urgentCount > 0) {
                        val alertColor = urgencyColor(CycleUrgency.OVERDUE, style.isDark)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = alertColor.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = "$urgentCount por atender",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = alertColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "${cycles.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Compact pill filter bar (Todos · Próximos · Vencidos)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CycleFilter.entries.forEach { filter ->
                    val selected = selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            selectedFilter = filter
                        },
                        shape = RoundedCornerShape(50),
                        label = {
                            Text(
                                text = filter.label,
                                maxLines = 1,
                                softWrap = false,
                            )
                        },
                        modifier = Modifier.testTag(filter.tag),
                    )
                }
            }
        }

        if (filteredCycles.isEmpty()) {
            item {
                val emptyFilteredBg = style.cardContainerColor()
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ciclos_filtered_empty"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = emptyFilteredBg,
                        contentColor = style.cardContentColor(emptyFilteredBg),
                    ),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = style.cardElevation()),
                ) {
                    val border = style.cardBorder()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (border != null) Modifier.border(border, RoundedCornerShape(24.dp)) else Modifier)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = if (selectedFilter == CycleFilter.OVERDUE) {
                                "Sin ciclos vencidos"
                            } else {
                                "No hay ciclos en esta vista"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = if (selectedFilter == CycleFilter.OVERDUE) {
                                "¡Vas al día! Ninguna tarea tiene retraso."
                            } else {
                                "Prueba viendo todos tus ciclos."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        OutlinedButton(
                            onClick = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                selectedFilter = CycleFilter.ALL
                            },
                            modifier = Modifier.testTag("ciclos_show_all_button"),
                        ) {
                            Text("Ver todos", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        } else if (useTwoColumns) {
            val pairs = filteredCycles.withIndex().toList().chunked(2)
            val total = filteredCycles.size
            items(pairs) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    rowItems.forEach { (idx, item) ->
                        CycleTaskCard(
                            item = item,
                            onCompleteClick = { onCompleteCycleToday(item.entity.id) },
                            onUndoClick = { onUndoCycleCompletion(item.entity.id) },
                            onEditClick = { onEditCycleClick(item.entity) },
                            onArchiveClick = { onArchiveCycleClick(item.entity) },
                            onDeleteClick = { onDeleteCycleClick(item.entity) },
                            onMoveUpClick = if (canReorder && idx > 0) ({ onMoveCycleUp(item.entity.id) }) else null,
                            onMoveDownClick = if (canReorder && idx < total - 1) ({ onMoveCycleDown(item.entity.id) }) else null,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else {
            val total = filteredCycles.size
            items(filteredCycles.withIndex().toList(), key = { it.value.entity.id }) { (idx, item) ->
                CycleTaskCard(
                    item = item,
                    onCompleteClick = { onCompleteCycleToday(item.entity.id) },
                    onUndoClick = { onUndoCycleCompletion(item.entity.id) },
                    onEditClick = { onEditCycleClick(item.entity) },
                    onArchiveClick = { onArchiveCycleClick(item.entity) },
                    onDeleteClick = { onDeleteCycleClick(item.entity) },
                    onMoveUpClick = if (canReorder && idx > 0) ({ onMoveCycleUp(item.entity.id) }) else null,
                    onMoveDownClick = if (canReorder && idx < total - 1) ({ onMoveCycleDown(item.entity.id) }) else null,
                )
            }
        }

        item {
            val archivedCyclesCount = uiState.archivedCycles.size
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                TextButton(
                    onClick = {
                        HapticEngine.click(context, style.hapticsEnabled, view)
                        onOpenArchivedClick()
                    },
                    modifier = Modifier.testTag("ciclos_archived_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (archivedCyclesCount > 0) "Ver archivados ($archivedCyclesCount)" else "Ver archivados",
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(140.dp))
        }
        }
    }
}

@Composable
private fun urgencyColor(urgency: CycleUrgency, isDark: Boolean): Color {
    return when (urgency) {
        CycleUrgency.ON_TRACK -> if (isDark) Color(0xFF34D399) else Color(0xFF10B981)
        CycleUrgency.SOON -> if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
        CycleUrgency.DUE_TODAY, CycleUrgency.OVERDUE -> if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CycleTaskCard(
    item: CycleItemUi,
    onCompleteClick: () -> Unit,
    onUndoClick: () -> Boolean,
    onEditClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    onMoveUpClick: (() -> Unit)? = null,
    onMoveDownClick: (() -> Unit)? = null,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    var showMenu by remember { mutableStateOf(false) }
    var inlineFeedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(inlineFeedback) {
        if (inlineFeedback != null) {
            delay(1400L)
            inlineFeedback = null
        }
    }

    val ringColor by animateColorAsState(
        targetValue = urgencyColor(item.urgency, style.isDark),
        label = "cycle_ring_color",
    )
    val animatedRatio by animateFloatAsState(
        targetValue = item.remainingRatio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cycle_ring_progress",
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    val cycleCardBg = style.cardContainerColor()
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cycle_card_${item.entity.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = cycleCardBg,
            contentColor = style.cardContentColor(cycleCardBg),
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = style.cardElevation()),
    ) {
        val border = style.cardBorder()
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (border != null) Modifier.border(border, RoundedCornerShape(24.dp)) else Modifier)
                    .combinedClickable(
                        onClick = {
                            // Tap on card opens edit/details to prevent accidental cycle resets
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            onEditClick()
                        },
                        onLongClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            showMenu = true
                        },
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Circular hourglass progress ring with icon/emoji + exact remaining days inside
                val ringDaysLabel = when {
                    item.daysRemaining < 0 -> "${item.daysRemaining}d"
                    item.daysRemaining == 0 -> "Hoy"
                    else -> "${item.daysRemaining}d"
                }
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .testTag("cycle_ring_${item.entity.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 5.5.dp.toPx()
                        val inset = strokeW / 2f
                        val arcSize = Size(size.width - strokeW, size.height - strokeW)
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = (animatedRatio * 360f).coerceAtLeast(18f),
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        val emoji = item.entity.emoji
                        if (!emoji.isNullOrBlank()) {
                            Text(text = emoji, fontSize = 16.sp, lineHeight = 18.sp)
                        } else {
                            Icon(
                                imageVector = HabitIcons.iconFor(item.entity.iconKey),
                                contentDescription = null,
                                tint = ringColor,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = ringDaysLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ringColor,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = item.entity.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ringColor.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = item.statusText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ringColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = item.intervalLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                        if (item.entity.reminderEnabled) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = String.format(
                                        Locale.getDefault(),
                                        "%02d:%02d",
                                        item.entity.reminderHour,
                                        item.entity.reminderMinute,
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                        if (item.entity.subtitle.isNotBlank()) {
                            Text(
                                text = "· ${item.entity.subtitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // 1-tap complete & reset from today; long-press to undo previous completion (exclusively on button)
                var checkPulse by remember { mutableStateOf(false) }
                LaunchedEffect(checkPulse) {
                    if (checkPulse) {
                        delay(180L)
                        checkPulse = false
                    }
                }
                val checkScale by animateFloatAsState(
                    targetValue = if (checkPulse) 1.16f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "cycle_check_scale",
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ringColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, ringColor),
                        modifier = Modifier
                            .size(48.dp)
                            .scale(checkScale)
                            .clip(CircleShape)
                            .combinedClickable(
                                onClick = {
                                    checkPulse = true
                                    HapticEngine.heavyClick(context, style.hapticsEnabled, view)
                                    onCompleteClick()
                                },
                                onLongClick = {
                                    val undone = onUndoClick()
                                    if (undone) {
                                        checkPulse = true
                                        HapticEngine.doublePulse(context, style.hapticsEnabled, view)
                                        inlineFeedback = "Deshecho"
                                    } else {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                        inlineFeedback = "Sin cambios"
                                    }
                                },
                            )
                            .testTag("cycle_complete_${item.entity.id}"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Completar y reiniciar ciclo (mantener para deshacer)",
                                tint = ringColor,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    AnimatedVisibility(visible = inlineFeedback != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.testTag("cycle_undo_badge_${item.entity.id}"),
                        ) {
                            Text(
                                text = inlineFeedback.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            ItemContextMenu(
                expanded = showMenu,
                onDismiss = { showMenu = false },
                onEdit = onEditClick,
                onArchive = onArchiveClick,
                onDelete = onDeleteClick,
                tagPrefix = "cycle_${item.entity.id}",
                onMoveUp = onMoveUpClick,
                onMoveDown = onMoveDownClick,
            )
        }
    }
}

@Composable
private fun EmptyCiclosView(
    showHint: Boolean,
    archivedCount: Int,
    onDismissHint: () -> Unit,
    onCreateCycleClick: () -> Unit,
    onEnterDemoMode: () -> Unit,
    onOpenArchivedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val accent = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(top = 12.dp, bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showHint) {
            ContextualHintBanner(
                text = "Controla tareas periódicas y reinícialas en un toque.",
                onDismiss = onDismissHint,
                dismissTestTag = "dismiss_ciclos_hint",
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            val emptyCycleBg = style.cardContainerColor()
            ElevatedCard(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = emptyCycleBg,
                    contentColor = style.cardContentColor(emptyCycleBg),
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
                            imageVector = Icons.Rounded.HourglassBottom,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(36.dp),
                        )
                    }

                    Text(
                        text = "Controla tus tareas periódicas",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = "Crea ciclos tipo reloj de arena (cada 7 días, cada mes o cada 2 meses) con avisos estilo alarma y reinicio en un toque.",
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
                            onClick = onCreateCycleClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("empty_create_cycle_button"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Crear ciclo", maxLines = 1, softWrap = false)
                        }

                        OutlinedButton(
                            onClick = onEnterDemoMode,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("empty_demo_cycle_button"),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Explorar datos de prueba", maxLines = 1, softWrap = false)
                        }

                        if (archivedCount > 0) {
                            TextButton(
                                onClick = onOpenArchivedClick,
                                modifier = Modifier.testTag("ciclos_archived_button"),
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
}
