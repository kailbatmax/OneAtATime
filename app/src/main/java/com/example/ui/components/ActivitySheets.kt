package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ActivityCalendarEntity
import com.example.data.local.HabitMode
import com.example.ui.CalendarItemUi
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.LocalExpressiveStyle
import com.example.ui.theme.WeeklyGoldAccentDark
import com.example.ui.theme.WeeklyGoldAccentLight
import com.example.util.DateHelper
import com.example.util.HapticEngine
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateEditActivitySheet(
    editingCalendar: ActivityCalendarEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        subtitle: String,
        iconKey: String,
        emoji: String?,
        colorIndex: Int,
        weeklyGoalDays: Int,
        habitMode: HabitMode,
        dailyGoalCount: Int,
        showInWidget: Boolean,
    ) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    var name by remember(editingCalendar) { mutableStateOf(editingCalendar?.name ?: "") }
    var subtitle by remember(editingCalendar) { mutableStateOf(editingCalendar?.subtitle ?: "") }
    var nameError by remember { mutableStateOf(false) }
    var selectedIconKey by remember(editingCalendar) { mutableStateOf(editingCalendar?.iconKey ?: "fitness") }
    var useEmoji by remember(editingCalendar) {
        mutableStateOf(editingCalendar == null || !editingCalendar.emoji.isNullOrBlank())
    }
    var selectedEmoji by remember(editingCalendar) { mutableStateOf(editingCalendar?.emoji ?: "🏋️") }
    var selectedColorIndex by remember(editingCalendar) { mutableIntStateOf(editingCalendar?.colorIndex ?: 0) }
    var weeklyGoalDays by remember(editingCalendar) { mutableIntStateOf(editingCalendar?.weeklyGoalDays ?: 4) }
    var habitMode by remember(editingCalendar) {
        mutableStateOf(
            if (editingCalendar?.isCounterMode == true) HabitMode.COUNTER else HabitMode.SIMPLE,
        )
    }
    var dailyGoalText by remember(editingCalendar) {
        mutableStateOf((editingCalendar?.dailyGoalCount ?: 8).coerceAtLeast(2).toString())
    }
    var showInWidget by remember(editingCalendar) { mutableStateOf(editingCalendar?.showInWidget ?: true) }
    var moreOptionsExpanded by remember(editingCalendar) { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val initName = editingCalendar?.name ?: ""
    val initSubtitle = editingCalendar?.subtitle ?: ""
    val initIconKey = editingCalendar?.iconKey ?: "fitness"
    val initUseEmoji = editingCalendar == null || !editingCalendar.emoji.isNullOrBlank()
    val initEmoji = editingCalendar?.emoji ?: "🏋️"
    val initColor = editingCalendar?.colorIndex ?: 0
    val initWeeklyGoal = editingCalendar?.weeklyGoalDays ?: 4
    val initMode = if (editingCalendar?.isCounterMode == true) HabitMode.COUNTER else HabitMode.SIMPLE
    val initDailyGoal = (editingCalendar?.dailyGoalCount ?: 8).coerceAtLeast(2).toString()
    val initShowWidget = editingCalendar?.showInWidget ?: true

    val hasUnsavedChanges = name != initName ||
        subtitle != initSubtitle ||
        selectedIconKey != initIconKey ||
        useEmoji != initUseEmoji ||
        selectedEmoji != initEmoji ||
        selectedColorIndex != initColor ||
        weeklyGoalDays != initWeeklyGoal ||
        habitMode != initMode ||
        dailyGoalText != initDailyGoal ||
        showInWidget != initShowWidget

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

    val scrollState = rememberScrollState()
    val accent = HabitPalette.swatchFor(selectedColorIndex).color(style.isDark)
    val parsedDailyPreview = (dailyGoalText.toIntOrNull() ?: 8).coerceIn(2, 999)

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
                text = if (editingCalendar == null) "Nueva actividad" else "Editar actividad",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Pinned Live Card Preview (always visible at top while scrolling form)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activity_live_preview"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        HabitBadge(
                            entity = ActivityCalendarEntity(
                                name = name,
                                iconKey = selectedIconKey,
                                emoji = if (useEmoji) selectedEmoji.trim().ifEmpty { null } else null,
                                colorIndex = selectedColorIndex,
                                weeklyGoalDays = weeklyGoalDays,
                                createdAtEpochDay = 0L,
                            ),
                            accent = accent,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = name.trim().ifBlank { "Tu nuevo hábito" },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (name.isBlank()) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            WeeklyCompactSegments(
                                completedCount = 0,
                                weeklyGoal = weeklyGoalDays,
                                accent = accent,
                                isDark = style.isDark,
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    if (habitMode == HabitMode.COUNTER) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = "0/$parsedDailyPreview",
                                style = MaterialTheme.typography.labelLarge,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .border(1.5.dp, accent.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = accent.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp),
                            )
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
                // Offline Quick Templates (when creating)
                if (editingCalendar == null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Plantillas sugeridas",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(end = 8.dp),
                            modifier = Modifier.testTag("templates_row"),
                        ) {
                            items(HabitIcons.templates) { tpl ->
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
                                            habitMode = tpl.habitMode
                                            dailyGoalText = tpl.dailyGoalCount.coerceAtLeast(2).toString()
                                            weeklyGoalDays = tpl.weeklyGoalDays
                                            nameError = false
                                        }
                                        .testTag("template_chip_${tpl.iconKey}"),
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
                    label = { Text("Nombre de la actividad") },
                    placeholder = { Text("Ej. Ir al gym, Tomar agua, Leer") },
                    singleLine = true,
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("Escribe un nombre para la actividad") }
                    } else {
                        null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("activity_name_input"),
                )

                // Essential 2: Measurement Mode ("¿Cómo lo mides?") right below Name
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "¿Cómo lo mides?",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = habitMode == HabitMode.SIMPLE,
                            onClick = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                habitMode = HabitMode.SIMPLE
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            icon = {},
                            modifier = Modifier.testTag("mode_simple_btn"),
                        ) {
                            Text("Una vez al día", maxLines = 1, softWrap = false)
                        }
                        SegmentedButton(
                            selected = habitMode == HabitMode.COUNTER,
                            onClick = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                habitMode = HabitMode.COUNTER
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            icon = {},
                            modifier = Modifier.testTag("mode_counter_btn"),
                        ) {
                            Text("Varias veces al día", maxLines = 1, softWrap = false)
                        }
                    }

                    if (habitMode == HabitMode.COUNTER) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = style.cardBorder(),
                            modifier = Modifier.fillMaxWidth(),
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
                                        text = "Meta diaria",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    OutlinedTextField(
                                        value = dailyGoalText,
                                        onValueChange = { raw ->
                                            dailyGoalText = raw.filter { it.isDigit() }.take(3)
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .width(92.dp)
                                            .testTag("daily_goal_count_input"),
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    listOf(3, 5, 8, 10, 20).forEach { preset ->
                                        val selected = dailyGoalText.toIntOrNull() == preset
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                HapticEngine.click(context, style.hapticsEnabled, view)
                                                dailyGoalText = preset.toString()
                                            },
                                            label = {
                                                Text(
                                                    text = "$preset",
                                                    color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Essential 3: Weekly Goal with Material 3 Slider (1 to 7 days)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = style.cardBorder(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Meta semanal",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = accent.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = "$weeklyGoalDays/7 días",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                        .testTag("weekly_goal_counter"),
                                )
                            }
                        }

                        Slider(
                            value = weeklyGoalDays.toFloat(),
                            onValueChange = { raw ->
                                val snapped = raw.roundToInt().coerceIn(1, 7)
                                if (snapped != weeklyGoalDays) {
                                    HapticEngine.click(context, style.hapticsEnabled, view)
                                    weeklyGoalDays = snapped
                                }
                            },
                            valueRange = 1f..7f,
                            steps = 5,
                            colors = SliderDefaults.colors(
                                thumbColor = accent,
                                activeTrackColor = accent,
                                inactiveTrackColor = accent.copy(alpha = 0.22f),
                                activeTickColor = Color.White.copy(alpha = 0.7f),
                                inactiveTickColor = accent.copy(alpha = 0.55f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("weekly_goal_slider"),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "1 día",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                            Text(
                                text = "Todos los días (7)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }

                // Essential 4: Symbol (Icon OR Custom Emoji)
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
                                    .testTag("custom_emoji_input"),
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
                            HabitIcons.quickEmojis.forEach { emojiOption ->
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
                                        }
                                        .testTag("icon_option_${option.key}"),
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

                // Essential 5: Color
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
                                    }
                                    .testTag("color_option_${swatch.index}"),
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

                // Progressive Disclosure: "Más opciones" collapsible card (Nota corta + Widget)
                val chevronRotation by animateFloatAsState(
                    targetValue = if (moreOptionsExpanded) 180f else 0f,
                    label = "more_options_chevron",
                )
                val summaryLine = buildString {
                    append(if (showInWidget) "Visible en el widget" else "Oculto en el widget")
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
                                .testTag("more_options_toggle"),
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
                                        .testTag("activity_subtitle_input"),
                                )

                                // Show in widget
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            HapticEngine.click(context, style.hapticsEnabled, view)
                                            showInWidget = !showInWidget
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Mostrar en el widget",
                                            style = MaterialTheme.typography.titleSmall,
                                        )
                                        Text(
                                            text = "Destaca hasta 3 actividades en tu pantalla de inicio",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Switch(
                                        checked = showInWidget,
                                        onCheckedChange = {
                                            HapticEngine.click(context, style.hapticsEnabled, view)
                                            showInWidget = it
                                        },
                                        modifier = Modifier.testTag("show_in_widget_switch"),
                                    )
                                }
                            }
                        }
                    }
                }

                if (editingCalendar != null && onDelete != null) {
                    HorizontalDivider()
                    TextButton(
                        onClick = { onDelete(editingCalendar.id) },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_activity_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Eliminar actividad")
                    }
                }
            } // end inner verticalScroll

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = requestDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cancel_activity_button"),
                ) {
                    Text("Cancelar", maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = {
                        if (name.isBlank()) {
                            nameError = true
                        } else {
                            val parsedDaily = (dailyGoalText.toIntOrNull() ?: 8).coerceIn(2, 999)
                            onSave(
                                name.trim(),
                                subtitle.trim(),
                                selectedIconKey,
                                if (useEmoji) selectedEmoji.trim().ifEmpty { null } else null,
                                selectedColorIndex,
                                weeklyGoalDays,
                                habitMode,
                                if (habitMode == HabitMode.COUNTER) parsedDaily else 1,
                                showInWidget,
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_activity_button"),
                ) {
                    Text("Guardar", maxLines = 1, softWrap = false)
                }
            }
        }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayQuickToggleSheet(
    epochDay: Long,
    calendars: List<CalendarItemUi>,
    weeklyMetInWeek: List<ActivityCalendarEntity>,
    initialNote: String = "",
    onToggleDay: (calendarId: Long, epochDay: Long) -> Unit,
    onAdjustCounter: (calendarId: Long, epochDay: Long, delta: Int) -> Unit,
    onSaveNote: (epochDay: Long, note: String) -> Unit = { _, _ -> },
    onDismiss: () -> Unit,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val goldAccent = if (style.isDark) WeeklyGoldAccentDark else WeeklyGoldAccentLight
    var noteDraft by remember(epochDay, initialNote) { mutableStateOf(initialNote) }
    var noteSavedFeedback by remember(epochDay) { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = DateHelper.formatFullDate(epochDay),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "Marca o ajusta tu avance en esta fecha",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (weeklyMetInWeek.isNotEmpty()) {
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
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${weeklyMetInWeek.size}",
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

            calendars.forEach { item ->
                val count = item.countOn(epochDay)
                val completed = item.isCompletedOn(epochDay)
                val swatchColor = HabitPalette.swatchFor(item.entity.colorIndex).color(style.isDark)
                val bgColor by animateColorAsState(
                    targetValue = if (completed) {
                        swatchColor.copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    label = "day_toggle_bg",
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = bgColor,
                    border = if (completed) BorderStroke(1.dp, swatchColor) else style.cardBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .then(
                            if (!item.entity.isCounterMode) {
                                Modifier.clickable {
                                    HapticEngine.heavyClick(context, style.hapticsEnabled, view)
                                    onToggleDay(item.entity.id, epochDay)
                                }
                            } else {
                                Modifier
                            },
                        )
                        .testTag("day_sheet_toggle_${item.entity.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            HabitBadge(entity = item.entity, accent = swatchColor)
                            Column {
                                Text(
                                    text = item.entity.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                )
                                if (item.entity.subtitle.isNotBlank()) {
                                    Text(
                                        text = item.entity.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        if (item.entity.isCounterMode) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                IconButton(
                                    onClick = {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                        onAdjustCounter(item.entity.id, epochDay, -1)
                                    },
                                    enabled = count > 0,
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Restar")
                                }
                                Text(
                                    text = "$count/${item.entity.dailyGoalCount}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (completed) swatchColor else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                IconButton(
                                    onClick = {
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                        onAdjustCounter(item.entity.id, epochDay, 1)
                                    },
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Sumar")
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (completed) swatchColor else MaterialTheme.colorScheme.surfaceContainerHighest,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (completed) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Completado",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Daily note editor for this date
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = style.cardBorder(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Nota del día",
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = {
                            if (it.length <= 160) {
                                noteDraft = it
                                noteSavedFeedback = false
                            }
                        },
                        placeholder = { Text("Reflexión breve del día (máx. 160)...") },
                        maxLines = 3,
                        supportingText = { Text("${noteDraft.length}/160") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_daily_note_input"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (noteSavedFeedback) "Nota guardada" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Button(
                            onClick = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                onSaveNote(epochDay, noteDraft)
                                noteSavedFeedback = true
                            },
                            modifier = Modifier.testTag("sheet_daily_note_save_btn"),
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
fun HabitBadge(
    entity: ActivityCalendarEntity,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        val emoji = entity.emoji
        if (!emoji.isNullOrBlank()) {
            Text(text = emoji, fontSize = 20.sp)
        } else {
            Icon(
                imageVector = HabitIcons.iconFor(entity.iconKey),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
