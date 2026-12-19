package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.example.R
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CycleReminderScheduleType
import com.example.data.local.CycleTaskEntity
import com.example.notifications.CycleAlarmScheduler
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.LocalExpressiveStyle
import com.example.util.HapticEngine
import java.util.Locale

private enum class CycleIntervalUnit(val label: String, val multiplierDays: Int) {
    DAYS("Días", 1),
    WEEKS("Semanas", 7),
    MONTHS("Meses", 30),
}

private fun decomposeInterval(intervalDays: Int): Pair<Int, CycleIntervalUnit> {
    return when {
        intervalDays >= 30 && intervalDays % 30 == 0 -> (intervalDays / 30) to CycleIntervalUnit.MONTHS
        intervalDays >= 7 && intervalDays % 7 == 0 -> (intervalDays / 7) to CycleIntervalUnit.WEEKS
        else -> intervalDays.coerceAtLeast(1) to CycleIntervalUnit.DAYS
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateEditCycleSheet(
    editingCycle: CycleTaskEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        subtitle: String,
        iconKey: String,
        emoji: String?,
        colorIndex: Int,
        intervalDays: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int,
        reminderScheduleType: CycleReminderScheduleType,
        reminderDaysBefore: Int,
        reminderWeekdaysMask: Int,
        reminderMessage: String,
        snoozeMinutes: Int,
    ) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    val scrollState = rememberScrollState()

    val initialDecomposed = remember(editingCycle) {
        decomposeInterval(editingCycle?.intervalDays ?: 14)
    }

    var name by remember(editingCycle) { mutableStateOf(editingCycle?.name ?: "") }
    var subtitle by remember(editingCycle) { mutableStateOf(editingCycle?.subtitle ?: "") }
    var nameError by remember { mutableStateOf(false) }

    var intervalUnit by remember(editingCycle) { mutableStateOf(initialDecomposed.second) }
    var intervalCountText by remember(editingCycle) { mutableStateOf(initialDecomposed.first.toString()) }

    var selectedIconKey by remember(editingCycle) { mutableStateOf(editingCycle?.iconKey ?: "schedule") }
    var useEmoji by remember(editingCycle) {
        mutableStateOf(editingCycle == null || !editingCycle.emoji.isNullOrBlank())
    }
    var selectedEmoji by remember(editingCycle) { mutableStateOf(editingCycle?.emoji ?: "🛏️") }
    var selectedColorIndex by remember(editingCycle) { mutableIntStateOf(editingCycle?.colorIndex ?: 4) }

    var reminderEnabled by remember(editingCycle) { mutableStateOf(editingCycle?.reminderEnabled ?: false) }
    var reminderHour by remember(editingCycle) { mutableIntStateOf(editingCycle?.reminderHour ?: 9) }
    var reminderMinute by remember(editingCycle) { mutableIntStateOf(editingCycle?.reminderMinute ?: 0) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var scheduleType by remember(editingCycle) {
        mutableStateOf(editingCycle?.scheduleTypeEnum ?: CycleReminderScheduleType.INTERVAL)
    }
    var daysBefore by remember(editingCycle) { mutableIntStateOf(editingCycle?.reminderDaysBefore ?: 0) }
    var weekdaysMask by remember(editingCycle) {
        mutableIntStateOf(
            if ((editingCycle?.reminderWeekdaysMask ?: 0) == 0) 0b0000001 else editingCycle!!.reminderWeekdaysMask,
        )
    }
    var reminderMessage by remember(editingCycle) { mutableStateOf(editingCycle?.reminderMessage ?: "") }
    var snoozeMinutes by remember(editingCycle) { mutableIntStateOf(editingCycle?.snoozeMinutes ?: 15) }
    var permissionDeniedHint by remember { mutableStateOf(false) }
    var moreOptionsExpanded by remember(editingCycle) { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val initName = editingCycle?.name ?: ""
    val initSubtitle = editingCycle?.subtitle ?: ""
    val initIconKey = editingCycle?.iconKey ?: "schedule"
    val initUseEmoji = editingCycle == null || !editingCycle.emoji.isNullOrBlank()
    val initEmoji = editingCycle?.emoji ?: "🛏️"
    val initColor = editingCycle?.colorIndex ?: 4
    val initReminderEnabled = editingCycle?.reminderEnabled ?: false
    val initHour = editingCycle?.reminderHour ?: 9
    val initMinute = editingCycle?.reminderMinute ?: 0
    val initScheduleType = editingCycle?.scheduleTypeEnum ?: CycleReminderScheduleType.INTERVAL
    val initDaysBefore = editingCycle?.reminderDaysBefore ?: 0
    val initWeekdaysMask = if ((editingCycle?.reminderWeekdaysMask ?: 0) == 0) 0b0000001 else editingCycle!!.reminderWeekdaysMask
    val initReminderMessage = editingCycle?.reminderMessage ?: ""
    val initSnooze = editingCycle?.snoozeMinutes ?: 15

    val hasUnsavedChanges = name != initName ||
        subtitle != initSubtitle ||
        intervalUnit != initialDecomposed.second ||
        intervalCountText != initialDecomposed.first.toString() ||
        selectedIconKey != initIconKey ||
        useEmoji != initUseEmoji ||
        selectedEmoji != initEmoji ||
        selectedColorIndex != initColor ||
        reminderEnabled != initReminderEnabled ||
        reminderHour != initHour ||
        reminderMinute != initMinute ||
        scheduleType != initScheduleType ||
        daysBefore != initDaysBefore ||
        weekdaysMask != initWeekdaysMask ||
        reminderMessage != initReminderMessage ||
        snoozeMinutes != initSnooze

    val requestDismiss = {
        if (hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            onDismiss()
        }
    }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { target ->
            if (target == SheetValue.Hidden && hasUnsavedChanges) {
                showDiscardDialog = true
                false
            } else {
                true
            }
        },
    )

    BackHandler(enabled = hasUnsavedChanges) {
        showDiscardDialog = true
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            reminderEnabled = true
            permissionDeniedHint = false
        } else {
            reminderEnabled = false
            permissionDeniedHint = true
        }
    }

    fun requestOrEnableReminder(enable: Boolean) {
        HapticEngine.click(context, style.hapticsEnabled, view)
        if (!enable) {
            reminderEnabled = false
            permissionDeniedHint = false
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !CycleAlarmScheduler.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            reminderEnabled = true
            permissionDeniedHint = false
        }
    }

    val accent = HabitPalette.swatchFor(selectedColorIndex).color(style.isDark)
    val previewCount = (intervalCountText.toIntOrNull() ?: 1).coerceIn(1, 365)
    val previewTotalDays = (previewCount * intervalUnit.multiplierDays).coerceIn(1, 3650)
    val previewStatus = if (previewTotalDays == 1) "Vence mañana" else "Vence en $previewTotalDays días"
    val previewIntervalLabel = when {
        previewTotalDays == 1 -> "Cada día"
        previewTotalDays % 30 == 0 -> {
            val m = previewTotalDays / 30
            if (m == 1) "Cada mes" else "Cada $m meses"
        }
        previewTotalDays % 7 == 0 -> {
            val w = previewTotalDays / 7
            if (w == 1) "Cada semana" else "Cada $w semanas"
        }
        else -> "Cada $previewTotalDays días"
    }

    ModalBottomSheet(
        onDismissRequest = requestDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = { androidx.compose.material3.BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (editingCycle == null) "Nuevo ciclo" else "Editar ciclo",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Pinned Live Card Preview (always visible at top while scrolling form)
            val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            val ringColor = if (style.isDark) Color(0xFF34D399) else Color(0xFF10B981)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cycle_live_preview"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier.size(58.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 5.dp.toPx()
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
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (useEmoji && selectedEmoji.isNotBlank()) {
                                Text(text = selectedEmoji, fontSize = 15.sp, lineHeight = 16.sp)
                            } else {
                                Icon(
                                    imageVector = HabitIcons.iconFor(selectedIconKey),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = "${previewTotalDays}d",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                lineHeight = 11.sp,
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
                            text = name.trim().ifBlank { "Tu nuevo ciclo" },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (name.isBlank()) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ringColor.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = previewStatus,
                                style = MaterialTheme.typography.labelMedium,
                                color = ringColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = previewIntervalLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                            if (reminderEnabled) {
                                Text(
                                    text = "· ⏰ ${String.format(Locale.getDefault(), "%02d:%02d", reminderHour, reminderMinute)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = "· $subtitle",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {

                if (editingCycle == null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Plantillas sugeridas",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(end = 8.dp),
                            modifier = Modifier.testTag("cycle_templates_row"),
                        ) {
                            items(HabitIcons.cycleTemplates) { tpl ->
                                val tplColor = HabitPalette.swatchFor(tpl.colorIndex).color(style.isDark)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = tplColor.copy(alpha = 0.13f),
                                    border = BorderStroke(1.dp, tplColor.copy(alpha = 0.38f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            HapticEngine.click(context, style.hapticsEnabled, view)
                                            name = tpl.name
                                            subtitle = tpl.subtitle
                                            selectedIconKey = tpl.iconKey
                                            selectedEmoji = tpl.emoji
                                            useEmoji = true
                                            selectedColorIndex = tpl.colorIndex
                                            val (count, unit) = decomposeInterval(tpl.intervalDays)
                                            intervalCountText = count.toString()
                                            intervalUnit = unit
                                            nameError = false
                                        }
                                        .testTag("cycle_template_${tpl.iconKey}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(text = tpl.emoji, fontSize = 16.sp)
                                        Text(
                                            text = tpl.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Essential 1: Name
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (nameError && it.isNotBlank()) nameError = false
                    },
                    label = { Text("Nombre del ciclo") },
                    placeholder = { Text("Ej. Cambiar sábanas, Respaldar teléfono") },
                    singleLine = true,
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("Escribe un nombre para este ciclo") }
                    } else {
                        null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cycle_name_input"),
                )

                // Essential 2: Frequency (Días / Semanas / Meses never truncated!)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = style.cardBorder(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Repetir cada",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            OutlinedTextField(
                                value = intervalCountText,
                                onValueChange = { raw ->
                                    intervalCountText = raw.filter { it.isDigit() }.take(3)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .width(88.dp)
                                    .testTag("cycle_interval_input"),
                            )
                        }

                        // Full-width segmented unit row so "Semanas" always fits on a single line
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            CycleIntervalUnit.entries.forEachIndexed { idx, unit ->
                                SegmentedButton(
                                    selected = intervalUnit == unit,
                                    onClick = {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                        intervalUnit = unit
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = idx,
                                        count = CycleIntervalUnit.entries.size,
                                    ),
                                    icon = {},
                                    modifier = Modifier.testTag("cycle_unit_${unit.name.lowercase()}"),
                                ) {
                                    Text(
                                        text = unit.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Visible,
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                7 to "7d",
                                14 to "14d",
                                30 to "30d",
                                60 to "60d",
                            ).forEach { (presetDays, label) ->
                                val currentTotal = (intervalCountText.toIntOrNull() ?: 0) * intervalUnit.multiplierDays
                                val selected = currentTotal == presetDays
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                        val (c, u) = decomposeInterval(presetDays)
                                        intervalCountText = c.toString()
                                        intervalUnit = u
                                    },
                                    label = { Text(label, maxLines = 1, softWrap = false) },
                                )
                            }
                        }
                    }
                }

                // Essential 3: Symbol selector
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Símbolo",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SingleChoiceSegmentedButtonRow {
                            SegmentedButton(
                                selected = !useEmoji,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    useEmoji = false
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            ) {
                                Text("Ícono", maxLines = 1, softWrap = false)
                            }
                            SegmentedButton(
                                selected = useEmoji,
                                onClick = {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    useEmoji = true
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            ) {
                                Text("Emoji", maxLines = 1, softWrap = false)
                            }
                        }
                    }

                    if (useEmoji) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OutlinedTextField(
                                value = selectedEmoji,
                                onValueChange = { value ->
                                    if (value.length <= 4) selectedEmoji = value
                                },
                                label = { Text("Emoji") },
                                singleLine = true,
                                modifier = Modifier
                                    .width(104.dp)
                                    .testTag("cycle_emoji_input"),
                            )
                            Text(
                                text = "Elige uno o escribe cualquier emoji",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HabitIcons.quickCycleEmojis.forEach { emojiOption ->
                                val selected = selectedEmoji == emojiOption
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = if (selected) BorderStroke(1.dp, accent) else null,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            HapticEngine.click(context, style.hapticsEnabled, view)
                                            selectedEmoji = emojiOption
                                        },
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(text = emojiOption, fontSize = 20.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HabitIcons.options.forEach { option ->
                                val selected = option.key == selectedIconKey
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) accent.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = if (selected) BorderStroke(1.dp, accent) else null,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(role = Role.RadioButton) {
                                            HapticEngine.click(context, style.hapticsEnabled, view)
                                            selectedIconKey = option.key
                                        },
                                ) {
                                    Box(
                                        modifier = Modifier.padding(12.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = option.icon,
                                            contentDescription = option.label,
                                            tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Essential 4: Color grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Color",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        HabitPalette.swatches.forEach { swatch ->
                            val selected = swatch.index == selectedColorIndex
                            val swatchColor = swatch.color(style.isDark)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .then(
                                        if (selected) {
                                            Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .clickable(role = Role.RadioButton) {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                        selectedColorIndex = swatch.index
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = swatch.label,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Progressive Disclosure: "Más opciones" collapsible card (Nota + Alarma)
                val chevronRotation by animateFloatAsState(
                    targetValue = if (moreOptionsExpanded) 180f else 0f,
                    label = "cycle_more_chevron",
                )
                val summaryLine = buildString {
                    append(
                        if (reminderEnabled) {
                            "Recordatorio ${String.format(Locale.getDefault(), "%02d:%02d", reminderHour, reminderMinute)}"
                        } else {
                            "Sin recordatorio"
                        },
                    )
                    if (subtitle.isNotBlank()) append(" · Con nota")
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = style.cardBorder(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    moreOptionsExpanded = !moreOptionsExpanded
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("cycle_more_options_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column {
                                    Text(
                                        text = "Más opciones",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = summaryLine,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = if (moreOptionsExpanded) "Ocultar opciones" else "Mostrar opciones",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.rotate(chevronRotation),
                            )
                        }

                        AnimatedVisibility(
                            visible = moreOptionsExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                                OutlinedTextField(
                                    value = subtitle,
                                    onValueChange = { if (it.length <= 48) subtitle = it },
                                    placeholder = { Text("Nota corta (opcional)...") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("cycle_subtitle_input"),
                                )

                                // Alarm-style Reminder configuration
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { requestOrEnableReminder(!reminderEnabled) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.NotificationsActive,
                                            contentDescription = null,
                                            tint = accent,
                                        )
                                        Column {
                                            Text(
                                                text = "Recordatorio tipo alarma",
                                                style = MaterialTheme.typography.titleSmall,
                                            )
                                            Text(
                                                text = "Aviso con acciones para marcar hecho o posponer",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Switch(
                                        checked = reminderEnabled,
                                        onCheckedChange = { requestOrEnableReminder(it) },
                                        modifier = Modifier.testTag("cycle_reminder_switch"),
                                    )
                                }

                                if (permissionDeniedHint) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = "Necesitamos permiso de notificaciones para mostrarte recordatorios de ciclos.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.padding(10.dp),
                                        )
                                    }
                                }

                                if (reminderEnabled) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Alarm,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Text("Hora del aviso", style = MaterialTheme.typography.labelLarge)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = accent.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                                    showTimePickerDialog = true
                                                }
                                                .testTag("cycle_time_picker_button"),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Schedule,
                                                    contentDescription = null,
                                                    tint = accent,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Text(
                                                    text = String.format(Locale.getDefault(), "%02d:%02d", reminderHour, reminderMinute),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = accent,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "Programación",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                        SegmentedButton(
                                            selected = scheduleType == CycleReminderScheduleType.INTERVAL,
                                            onClick = {
                                                HapticEngine.click(context, style.hapticsEnabled, view)
                                                scheduleType = CycleReminderScheduleType.INTERVAL
                                            },
                                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                            icon = {},
                                            modifier = Modifier.testTag("schedule_type_interval"),
                                        ) {
                                            Text("Por vencimiento", maxLines = 1, softWrap = false)
                                        }
                                        SegmentedButton(
                                            selected = scheduleType == CycleReminderScheduleType.WEEKDAYS,
                                            onClick = {
                                                HapticEngine.click(context, style.hapticsEnabled, view)
                                                scheduleType = CycleReminderScheduleType.WEEKDAYS
                                            },
                                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                            icon = {},
                                            modifier = Modifier.testTag("schedule_type_weekdays"),
                                        ) {
                                            Text("Días exactos", maxLines = 1, softWrap = false)
                                        }
                                    }

                                    if (scheduleType == CycleReminderScheduleType.INTERVAL) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            listOf(
                                                0 to "El día que vence",
                                                1 to "1 día antes",
                                                2 to "2 días antes",
                                                3 to "3 días antes",
                                            ).forEach { (d, label) ->
                                                FilterChip(
                                                    selected = daysBefore == d,
                                                    onClick = {
                                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                                        daysBefore = d
                                                    },
                                                    label = { Text(label, maxLines = 1, softWrap = false) },
                                                    modifier = Modifier.testTag("days_before_$d"),
                                                )
                                            }
                                        }
                                    } else {
                                        val weekdayLabels = listOf(
                                            1 to "Lu",
                                            2 to "Ma",
                                            3 to "Mi",
                                            4 to "Ju",
                                            5 to "Vi",
                                            6 to "Sá",
                                            7 to "Do",
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            weekdayLabels.forEach { (isoDay, shortLabel) ->
                                                val bit = 1 shl (isoDay - 1)
                                                val checked = (weekdaysMask and bit) != 0
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = if (checked) accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .minimumInteractiveComponentSize()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .clickable {
                                                            HapticEngine.click(context, style.hapticsEnabled, view)
                                                            val candidate = weekdaysMask xor bit
                                                            if (candidate != 0) weekdaysMask = candidate
                                                        }
                                                        .testTag("weekday_chip_$isoDay"),
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(vertical = 10.dp),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Text(
                                                            text = shortLabel,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal,
                                                            color = if (checked) Color.White else MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = reminderMessage,
                                        onValueChange = { if (it.length <= 120) reminderMessage = it },
                                        label = { Text("Mensaje personalizado (opcional)") },
                                        placeholder = { Text("Ej. Hora de cambiar las sábanas") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("cycle_reminder_message_input"),
                                    )

                                    Text(
                                        text = "Tiempo al posponer",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                        listOf(
                                            15 to "15 min",
                                            30 to "30 min",
                                            60 to "1 hora",
                                        ).forEachIndexed { idx, (mins, label) ->
                                            SegmentedButton(
                                                selected = snoozeMinutes == mins,
                                                onClick = {
                                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                                    snoozeMinutes = mins
                                                },
                                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                                                icon = {},
                                                modifier = Modifier.testTag("snooze_$mins"),
                                            ) {
                                                Text(label, maxLines = 1, softWrap = false)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (editingCycle != null && onDelete != null) {
                    HorizontalDivider()
                    TextButton(
                        onClick = { onDelete(editingCycle.id) },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_cycle_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Eliminar ciclo")
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = requestDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cancel_cycle_button"),
                ) {
                    Text("Cancelar", maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            nameError = true
                        } else {
                            val parsedCount = (intervalCountText.toIntOrNull() ?: 1).coerceIn(1, 365)
                            val totalDays = (parsedCount * intervalUnit.multiplierDays).coerceIn(1, 3650)
                            onSave(
                                name.trim(),
                                subtitle.trim(),
                                selectedIconKey,
                                if (useEmoji) selectedEmoji.trim().ifEmpty { null } else null,
                                selectedColorIndex,
                                totalDays,
                                reminderEnabled,
                                reminderHour,
                                reminderMinute,
                                scheduleType,
                                daysBefore,
                                weekdaysMask,
                                reminderMessage.trim(),
                                snoozeMinutes,
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_cycle_button"),
                ) {
                    Text("Guardar", maxLines = 1, softWrap = false)
                }
            }
        }
    }

    if (showTimePickerDialog) {
        val timePickerState = rememberTimePickerState(
            initialHour = reminderHour,
            initialMinute = reminderMinute,
            is24Hour = false,
        )
        var useDialMode by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            title = { Text("Hora del recordatorio") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (useDialMode) {
                        TimePicker(state = timePickerState)
                    } else {
                        TimeInput(
                            state = timePickerState,
                            modifier = Modifier.testTag("cycle_time_digital_input"),
                        )
                    }
                    TextButton(
                        onClick = { useDialMode = !useDialMode },
                        modifier = Modifier.testTag("cycle_time_mode_toggle"),
                    ) {
                        Text(
                            text = if (useDialMode) "Usar reloj digital (AM/PM)" else "Usar reloj circular",
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        reminderHour = timePickerState.hour
                        reminderMinute = timePickerState.minute
                        showTimePickerDialog = false
                    },
                    modifier = Modifier.testTag("cycle_time_confirm"),
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerDialog = false }) {
                    Text("Cancelar")
                }
            },
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.testTag("discard_changes_dialog"),
            title = { Text(stringResource(R.string.discard_changes_title)) },
            text = { Text(stringResource(R.string.discard_changes_body)) },
            dismissButton = {
                TextButton(
                    onClick = { showDiscardDialog = false },
                    modifier = Modifier.testTag("discard_keep_editing_btn"),
                ) {
                    Text(stringResource(R.string.keep_editing))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardDialog = false
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.testTag("discard_confirm_btn"),
                ) {
                    Text(stringResource(R.string.discard))
                }
            },
        )
    }
}
