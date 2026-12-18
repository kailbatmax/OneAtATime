package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.DayBarData
import com.example.ui.HeatmapCellData
import com.example.ui.ProgressRange
import com.example.ui.ProgressSummary
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.LocalExpressiveStyle
import com.example.ui.theme.WeeklyGoldAccentDark
import com.example.ui.theme.WeeklyGoldAccentLight
import com.example.util.DateHelper
import com.example.util.HapticEngine
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun ConcentricRingsCard(
    summary: ProgressSummary,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    var selectedRing by remember { mutableIntStateOf(0) }

    val animToday by animateFloatAsState(
        targetValue = summary.todayRatio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "ring_today",
    )
    val animWeekly by animateFloatAsState(
        targetValue = summary.weeklyGoalsRatio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "ring_weekly",
    )
    val animMonth by animateFloatAsState(
        targetValue = summary.monthConsistencyRatio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "ring_month",
    )

    val ringColors = listOf(
        MaterialTheme.colorScheme.primary,
        if (style.isDark) WeeklyGoldAccentDark else WeeklyGoldAccentLight,
        MaterialTheme.colorScheme.secondary,
    )
    val ringTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    val ringLabels = listOf("Hoy", "Metas sem.", "Mes")
    val ringDetails = listOf(
        "${summary.todayCompletedCount}/${summary.totalCalendars} hábitos hoy (${(summary.todayRatio * 100).roundToInt()}%)",
        "${summary.weeklyGoalsMetCount}/${summary.totalCalendars} metas semanales (${(summary.weeklyGoalsRatio * 100).roundToInt()}%)",
        "${(summary.monthConsistencyRatio * 100).roundToInt()}% de días del mes con actividad",
    )

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (style.pureBlack) 0.dp else 1.dp),
    ) {
        val border = style.cardBorder()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (border != null) Modifier.border(border, RoundedCornerShape(24.dp)) else Modifier)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Anillos de cumplimiento",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                softWrap = false,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(152.dp)
                        .testTag("concentric_rings_canvas"),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val dist = hypot(offset.x - cx, offset.y - cy)
                                    val maxR = min(size.width, size.height) / 2f
                                    selectedRing = when {
                                        dist >= maxR * 0.72f -> 0
                                        dist >= maxR * 0.46f -> 1
                                        else -> 2
                                    }
                                }
                            },
                    ) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxRadius = min(size.width, size.height) / 2f
                        val baseStroke = maxRadius * 0.14f
                        val radii = listOf(maxRadius * 0.86f, maxRadius * 0.62f, maxRadius * 0.38f)
                        val progressValues = listOf(animToday, animWeekly, animMonth)

                        radii.forEachIndexed { idx, radius ->
                            val isSelected = selectedRing == idx
                            val strokeW = if (isSelected) baseStroke * 1.18f else baseStroke * 0.92f
                            drawCircle(
                                color = ringTrackColor,
                                radius = radius,
                                center = center,
                                style = Stroke(width = strokeW),
                            )
                            val sweep = (progressValues[idx] * 360f).coerceAtLeast(if (progressValues[idx] > 0f) 6f else 0f)
                            if (sweep > 0f) {
                                drawArc(
                                    color = ringColors[idx],
                                    startAngle = -90f,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = Offset(center.x - radius, center.y - radius),
                                    size = Size(radius * 2f, radius * 2f),
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round),
                                )
                            }
                        }
                    }

                    val pct = when (selectedRing) {
                        0 -> (animToday * 100).roundToInt()
                        1 -> (animWeekly * 100).roundToInt()
                        else -> (animMonth * 100).roundToInt()
                    }
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.titleMedium,
                        color = ringColors[selectedRing],
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ringLabels.forEachIndexed { idx, label ->
                        val selected = selectedRing == idx
                        val pctValue = when (idx) {
                            0 -> "${summary.todayCompletedCount}/${summary.totalCalendars}"
                            1 -> "${summary.weeklyGoalsMetCount}/${summary.totalCalendars}"
                            else -> "${(summary.monthConsistencyRatio * 100).roundToInt()}%"
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) {
                                ringColors[idx].copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedRing = idx }
                                .testTag("ring_legend_$idx"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(ringColors[idx]),
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = pctValue,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ringColors[idx],
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }

            AnimatedContent(targetState = selectedRing, label = "ring_detail_banner") { idx ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ringColors[idx].copy(alpha = 0.10f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = ringDetails[idx],
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StackedBarChartCard(
    bars: List<DayBarData>,
    selectedRange: ProgressRange,
    maxStackReference: Int,
    onSelectRange: (ProgressRange) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    var selectedBarIndex by remember(bars) {
        mutableIntStateOf((bars.size - 1).coerceAtLeast(0))
    }

    val goldAccent = if (style.isDark) WeeklyGoldAccentDark else WeeklyGoldAccentLight
    val guideLineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val selectedHighlight = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    val emptyBarColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val maxCount = maxOf(
        maxStackReference.coerceAtLeast(1),
        bars.maxOfOrNull { it.completedCalendars.size } ?: 1,
    )

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (style.pureBlack) 0.dp else 1.dp),
    ) {
        val border = style.cardBorder()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (border != null) Modifier.border(border, RoundedCornerShape(24.dp)) else Modifier)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Actividad diaria acumulada",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                softWrap = false,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf(
                    ProgressRange.DAYS_7 to "7 días",
                    ProgressRange.DAYS_14 to "14 días",
                    ProgressRange.DAYS_30 to "30 días",
                )
                options.forEach { (range, label) ->
                    FilterChip(
                        selected = selectedRange == range,
                        onClick = { onSelectRange(range) },
                        label = { Text(label, maxLines = 1, softWrap = false) },
                        modifier = Modifier.testTag("bar_range_${range.days}"),
                    )
                }
            }

            if (bars.isNotEmpty()) {
                val animatedScales = bars.map { bar ->
                    animateFloatAsState(
                        targetValue = bar.completedCalendars.size.toFloat(),
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "bar_height_${bar.epochDay}",
                    ).value
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .testTag("stacked_bar_chart_canvas"),
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(bars.size) {
                                detectTapGestures { offset ->
                                    if (bars.isNotEmpty()) {
                                        val idx = ((offset.x / size.width) * bars.size)
                                            .toInt()
                                            .coerceIn(0, bars.lastIndex)
                                        selectedBarIndex = idx
                                    }
                                }
                            }
                            .pointerInput(bars.size) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    if (bars.isNotEmpty()) {
                                        val idx = ((change.position.x / size.width) * bars.size)
                                            .toInt()
                                            .coerceIn(0, bars.lastIndex)
                                        selectedBarIndex = idx
                                    }
                                }
                            },
                    ) {
                        val slotWidth = size.width / bars.size
                        val barWidth = (slotWidth * 0.62f).coerceAtMost(28.dp.toPx())
                        val topReserve = 18.dp.toPx()
                        val chartHeight = (size.height - topReserve).coerceAtLeast(1f)

                        drawLine(
                            color = guideLineColor,
                            start = Offset(0f, size.height - 1f),
                            end = Offset(size.width, size.height - 1f),
                            strokeWidth = 1.dp.toPx(),
                        )
                        drawLine(
                            color = guideLineColor,
                            start = Offset(0f, topReserve + chartHeight * 0.5f),
                            end = Offset(size.width, topReserve + chartHeight * 0.5f),
                            strokeWidth = 0.8.dp.toPx(),
                        )

                        bars.forEachIndexed { idx, bar ->
                            val xCenter = slotWidth * idx + slotWidth / 2f
                            val barLeft = xCenter - barWidth / 2f

                            if (idx == selectedBarIndex) {
                                drawRoundRect(
                                    color = selectedHighlight,
                                    topLeft = Offset(slotWidth * idx + 2f, 0f),
                                    size = Size((slotWidth - 4f).coerceAtLeast(1f), size.height),
                                    cornerRadius = CornerRadius(10.dp.toPx()),
                                )
                            }

                            if (bar.weeklyGoalsMetInWeek > 0) {
                                drawCircle(
                                    color = if (bar.weeklyGoalsMetInWeek >= 2) goldAccent else goldAccent.copy(alpha = 0.55f),
                                    radius = if (bar.weeklyGoalsMetInWeek >= 2) 3.5.dp.toPx() else 2.3.dp.toPx(),
                                    center = Offset(xCenter, 8.dp.toPx()),
                                )
                            }

                            val list = bar.completedCalendars
                            if (list.isEmpty()) {
                                val stubH = 5.dp.toPx()
                                drawRoundRect(
                                    color = emptyBarColor,
                                    topLeft = Offset(barLeft, size.height - stubH),
                                    size = Size(barWidth, stubH),
                                    cornerRadius = CornerRadius(3.dp.toPx()),
                                )
                            } else {
                                val totalH = (animatedScales[idx] / maxCount.toFloat()) * chartHeight
                                val segGap = 2.dp.toPx()
                                val segHeight = ((totalH - segGap * (list.size - 1)) / list.size).coerceAtLeast(4.dp.toPx())
                                var currentBottom = size.height
                                list.forEach { cal ->
                                    val color = HabitPalette.swatchFor(cal.colorIndex).color(style.isDark)
                                    val topY = (currentBottom - segHeight).coerceAtLeast(topReserve)
                                    drawRoundRect(
                                        color = color,
                                        topLeft = Offset(barLeft, topY),
                                        size = Size(barWidth, (currentBottom - topY).coerceAtLeast(2f)),
                                        cornerRadius = CornerRadius(4.dp.toPx()),
                                    )
                                    currentBottom = topY - segGap
                                }
                            }
                        }
                    }
                }

                val selectedBar = bars.getOrNull(selectedBarIndex)
                if (selectedBar != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = DateHelper.formatFullDate(selectedBar.epochDay),
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                Text(
                                    text = "${selectedBar.completedCalendars.size} completadas",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                            if (selectedBar.completedCalendars.isEmpty()) {
                                Text(
                                    text = "Sin actividades registradas ese día",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    selectedBar.completedCalendars.forEach { cal ->
                                        val c = HabitPalette.swatchFor(cal.colorIndex).color(style.isDark)
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = c.copy(alpha = 0.16f),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(7.dp)
                                                        .clip(CircleShape)
                                                        .background(c),
                                                )
                                                Text(
                                                    text = cal.name,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = c,
                                                    maxLines = 1,
                                                    softWrap = false,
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
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccumulatedHeatmapCard(
    heatmapWeeks: List<List<HeatmapCellData>>,
    maxReference: Int,
    onOpenDaySheet: (Long) -> Unit,
    onShareImage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    var selectedCell by remember(heatmapWeeks) {
        mutableStateOf(heatmapWeeks.lastOrNull()?.lastOrNull())
    }
    val goldAccent = if (style.isDark) WeeklyGoldAccentDark else WeeklyGoldAccentLight
    val emptyColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val baseAccent = MaterialTheme.colorScheme.primary
    val selectedBorderColor = MaterialTheme.colorScheme.onSurface
    val maxCount = maxReference.coerceAtLeast(1)

    val scrollState = rememberScrollState()
    LaunchedEffect(heatmapWeeks.size) {
        scrollState.scrollTo(scrollState.maxValue)
    }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (style.pureBlack) 0.dp else 2.dp),
    ) {
        val border = style.cardBorder()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (border != null) Modifier.border(border, RoundedCornerShape(26.dp)) else Modifier)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Constancia",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        text = "Últimos 12 meses",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                // Single-line "Menos ... Más" legend
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Menos",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                    listOf(0.18f, 0.42f, 0.72f, 1f).forEach { alpha ->
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(baseAccent.copy(alpha = alpha)),
                        )
                    }
                    Text(
                        text = "Más",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            if (heatmapWeeks.isNotEmpty()) {
                val weekCount = heatmapWeeks.size
                val cellSizeDp = 15.dp
                val gapDp = 4.dp
                val colStepDp = cellSizeDp + gapDp
                val totalGridWidthDp = colStepDp * weekCount
                val monthHeaderHeightDp = 18.dp
                val dotsHeightDp = 10.dp
                val gridHeightDp = colStepDp * 7

                // Determine month header labels at week boundaries
                val monthLabels = remember(heatmapWeeks) {
                    val result = ArrayList<Pair<Int, String>>()
                    var prevMonth = -1
                    var lastLabeledIdx = -10
                    heatmapWeeks.forEachIndexed { colIdx, week ->
                        val repDay = week.firstOrNull()?.epochDay ?: return@forEachIndexed
                        val m = DateHelper.monthOfYear(repDay)
                        if (m != prevMonth) {
                            if (colIdx - lastLabeledIdx >= 3) {
                                result.add(colIdx to DateHelper.shortMonthAbbrev(repDay))
                                lastLabeledIdx = colIdx
                            }
                            prevMonth = m
                        }
                    }
                    result
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                        .testTag("heatmap_canvas"),
                ) {
                    Column(modifier = Modifier.width(totalGridWidthDp)) {
                        // Month labels row aligned above columns
                        Box(
                            modifier = Modifier
                                .width(totalGridWidthDp)
                                .height(monthHeaderHeightDp),
                        ) {
                            monthLabels.forEach { (colIdx, label) ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.offset(x = colStepDp * colIdx),
                                )
                            }
                        }

                        Canvas(
                            modifier = Modifier
                                .width(totalGridWidthDp)
                                .height(dotsHeightDp + gridHeightDp)
                                .pointerInput(heatmapWeeks) {
                                    detectTapGestures { offset ->
                                        val topOffset = dotsHeightDp.toPx()
                                        val colW = colStepDp.toPx()
                                        val rowH = colStepDp.toPx()
                                        val colIdx = (offset.x / colW).toInt().coerceIn(0, weekCount - 1)
                                        val rowIdx = ((offset.y - topOffset) / rowH).toInt().coerceIn(0, 6)
                                        HapticEngine.click(context, style.hapticsEnabled, view)
                                        selectedCell = heatmapWeeks[colIdx][rowIdx]
                                    }
                                },
                        ) {
                            val topOffset = dotsHeightDp.toPx()
                            val colW = colStepDp.toPx()
                            val cellPx = cellSizeDp.toPx()

                            heatmapWeeks.forEachIndexed { colIdx, week ->
                                val xLeft = colIdx * colW
                                val weeklyGoals = week.firstOrNull()?.weeklyGoalsMetInWeek ?: 0

                                if (weeklyGoals > 0) {
                                    drawCircle(
                                        color = if (weeklyGoals >= 2) goldAccent else goldAccent.copy(alpha = 0.55f),
                                        radius = if (weeklyGoals >= 2) 3.dp.toPx() else 2.dp.toPx(),
                                        center = Offset(xLeft + cellPx / 2f, 4.dp.toPx()),
                                    )
                                }

                                week.forEachIndexed { rowIdx, cell ->
                                    val yTop = topOffset + rowIdx * colW
                                    val ratioSum = cell.totalRatioSum
                                    val count = cell.completedCalendars.size
                                    val fillColor = when {
                                        ratioSum <= 0f -> emptyColor
                                        count <= 1 && cell.completedCalendars.isNotEmpty() -> {
                                            HabitPalette.swatchFor(cell.completedCalendars.first().colorIndex)
                                                .color(style.isDark)
                                                .copy(alpha = 0.35f + 0.65f * ratioSum.coerceIn(0f, 1f))
                                        }
                                        else -> {
                                            val ratio = (ratioSum / maxCount.toFloat()).coerceIn(0.35f, 1f)
                                            if (cell.weeklyGoalsMetInWeek >= 2) {
                                                goldAccent.copy(alpha = 0.55f + 0.45f * ratio)
                                            } else {
                                                baseAccent.copy(alpha = 0.35f + 0.65f * ratio)
                                            }
                                        }
                                    }

                                    drawRoundRect(
                                        color = fillColor,
                                        topLeft = Offset(xLeft, yTop),
                                        size = Size(cellPx, cellPx),
                                        cornerRadius = CornerRadius(3.5.dp.toPx()),
                                    )

                                    if (selectedCell?.epochDay == cell.epochDay) {
                                        drawRoundRect(
                                            color = selectedBorderColor,
                                            topLeft = Offset(xLeft - 1.5.dp.toPx(), yTop - 1.5.dp.toPx()),
                                            size = Size(cellPx + 3.dp.toPx(), cellPx + 3.dp.toPx()),
                                            cornerRadius = CornerRadius(4.5.dp.toPx()),
                                            style = Stroke(width = 1.6.dp.toPx()),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                selectedCell?.let { cell ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenDaySheet(cell.epochDay) }
                            .testTag("heatmap_selected_summary"),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = DateHelper.formatFullDate(cell.epochDay),
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                if (cell.weeklyGoalsMetInWeek > 0) {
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
                                            text = "${cell.weeklyGoalsMetInWeek}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = goldAccent,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }

                            if (cell.completedCalendars.isEmpty()) {
                                Text(
                                    text = "Toca aquí para marcar o ajustar esta fecha",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    cell.completedCalendars.forEach { cal ->
                                        val c = HabitPalette.swatchFor(cal.colorIndex).color(style.isDark)
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = c.copy(alpha = 0.16f),
                                        ) {
                                            Text(
                                                text = cal.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = c,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FilledTonalButton(
                onClick = onShareImage,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("share_progress_image_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Guardar / Compartir imagen",
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}
