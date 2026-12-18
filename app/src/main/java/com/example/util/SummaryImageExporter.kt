package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import com.example.ui.HeatmapCellData
import com.example.ui.MainUiState
import com.example.ui.YearRewindSummary
import com.example.ui.theme.WeeklyGoldAccentDark
import com.example.ui.theme.WeeklyGoldAccentLight
import java.io.File
import java.io.FileOutputStream

internal data class HeatmapMonthRun(
    val month: Int,
    val label: String,
    val startCol: Int,
    val endCol: Int,
) {
    val spanCols: Int get() = endCol - startCol + 1
}

object SummaryImageExporter {

    internal fun computeVisibleMonthRuns(weeks: List<List<HeatmapCellData>>): List<HeatmapMonthRun> {
        if (weeks.isEmpty()) return emptyList()
        val rawRuns = ArrayList<HeatmapMonthRun>()
        var currentMonth = -1
        var currentLabel = ""
        var runStart = 0

        weeks.forEachIndexed { colIdx, week ->
            val repDay = week.firstOrNull()?.epochDay ?: return@forEachIndexed
            val m = DateHelper.monthOfYear(repDay)
            if (m != currentMonth) {
                if (currentMonth != -1) {
                    rawRuns.add(
                        HeatmapMonthRun(
                            month = currentMonth,
                            label = currentLabel,
                            startCol = runStart,
                            endCol = colIdx - 1,
                        ),
                    )
                }
                currentMonth = m
                currentLabel = DateHelper.shortMonthAbbrev(repDay)
                runStart = colIdx
            }
        }
        if (currentMonth != -1) {
            rawRuns.add(
                HeatmapMonthRun(
                    month = currentMonth,
                    label = currentLabel,
                    startCol = runStart,
                    endCol = weeks.lastIndex,
                ),
            )
        }
        if (rawRuns.isEmpty()) return emptyList()

        val first = rawRuns.first()
        val omitFirst = first.spanCols < 3 ||
            (rawRuns.size > 1 && first.month == rawRuns.last().month && first.spanCols <= 3)

        val candidateRuns = if (omitFirst) rawRuns.drop(1) else rawRuns
        // Avoid trailing 1-col stub colliding if needed, though end month should stay visible
        return candidateRuns
    }

    fun shareHeatmapSummary(
        context: Context,
        uiState: MainUiState,
        isDark: Boolean,
        primaryArgb: Int,
        accentArgb: Int = primaryArgb,
        isSingleHabit: Boolean = false,
        yearLabel: Int = uiState.selectedProgressYear,
    ) {
        val bitmap = renderBitmap(
            uiState = uiState,
            isDark = isDark,
            primaryArgb = primaryArgb,
            accentArgb = accentArgb,
            isSingleHabit = isSingleHabit,
            yearLabel = yearLabel,
        )
        val sharedDir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(sharedDir, "one_at_a_time_constancia.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "One at a time — Constancia $yearLabel")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Guardar o compartir constancia")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun shareRewindCard(
        context: Context,
        rewind: YearRewindSummary,
        cardIndex: Int,
        isDark: Boolean,
        primaryArgb: Int,
    ) {
        val bitmap = renderRewindBitmap(
            rewind = rewind,
            cardIndex = cardIndex,
            isDark = isDark,
            primaryArgb = primaryArgb,
        )
        val sharedDir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(sharedDir, "one_at_a_time_rewind_${rewind.year}_${cardIndex + 1}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "One at a time — Rewind ${rewind.year}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Compartir tarjeta Rewind")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    internal fun renderRewindBitmap(
        rewind: YearRewindSummary,
        cardIndex: Int,
        isDark: Boolean,
        primaryArgb: Int,
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val accent = when (cardIndex) {
            1 -> Color.rgb(52, 211, 153)
            2 -> Color.rgb(245, 158, 11)
            3 -> Color.rgb(56, 189, 248)
            else -> primaryArgb
        }
        val bg = if (isDark) Color.rgb(10, 14, 19) else Color.rgb(16, 21, 28)
        canvas.drawColor(bg)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(20, 26, 35) }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(accent, 0.55f)
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        val rect = RectF(64f, 64f, width - 64f, height - 64f)
        canvas.drawRoundRect(rect, 56f, 56f, cardPaint)
        canvas.drawRoundRect(rect, 56f, 56f, borderPaint)

        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val bigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 160f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 68f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(205, 213, 222)
            textSize = 40f
            textAlign = Paint.Align.CENTER
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(140, 150, 165)
            textSize = 30f
            textAlign = Paint.Align.CENTER
        }

        val cx = width / 2f
        canvas.drawText("REWIND ${rewind.year}", cx, 180f, tagPaint)

        when (cardIndex) {
            0 -> {
                canvas.drawText("TOTAL COMPLETADOS", cx, 420f, tagPaint)
                canvas.drawText("${rewind.totalCompletions}", cx, 620f, bigPaint)
                canvas.drawText("${rewind.consistencyPercent}% constancia anual", cx, 720f, tagPaint)
                canvas.drawText("${rewind.activeDaysCount} días con actividad", cx, 800f, bodyPaint)
                canvas.drawText("${rewind.weeklyGoalsMetTotal} metas semanales logradas", cx, 860f, bodyPaint)
            }
            1 -> {
                canvas.drawText("HÁBITO CON MAYOR CONSTANCIA", cx, 420f, tagPaint)
                val habitLabel = (rewind.topHabitEmoji?.plus(" ") ?: "") + (rewind.topHabitName ?: "Sin registros")
                canvas.drawText(habitLabel.take(24), cx, 570f, titlePaint)
                canvas.drawText("${rewind.topHabitCount} días completados", cx, 665f, bodyPaint)
                if (rewind.miniGridIntensities.isNotEmpty()) {
                    val cell = 38f
                    val gap = 10f
                    val totalW = 13 * cell + 12 * gap
                    val startX = (width - totalW) / 2f
                    val startY = 760f
                    val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG)
                    rewind.miniGridIntensities.take(52).forEachIndexed { idx, intensity ->
                        val col = idx % 13
                        val row = idx / 13
                        cellPaint.color = if (intensity <= 0f) {
                            withAlpha(Color.WHITE, 0.14f)
                        } else {
                            withAlpha(accent, (0.30f + intensity * 0.70f).coerceIn(0.30f, 1f))
                        }
                        val left = startX + col * (cell + gap)
                        val top = startY + row * (cell + gap)
                        canvas.drawRoundRect(RectF(left, top, left + cell, top + cell), 8f, 8f, cellPaint)
                    }
                }
            }
            2 -> {
                canvas.drawText("MEJOR RACHA ALCANZADA", cx, 420f, tagPaint)
                canvas.drawText("${rewind.bestStreakDays}", cx, 630f, bigPaint)
                canvas.drawText("días seguidos cumpliendo", cx, 740f, bodyPaint)
                if (rewind.bestWeekdayName != null) {
                    canvas.drawText("Día más productivo: ${rewind.bestWeekdayName}", cx, 840f, tagPaint)
                }
            }
            else -> {
                canvas.drawText("MES MÁS ACTIVO", cx, 420f, tagPaint)
                canvas.drawText(rewind.bestMonthName ?: "—", cx, 595f, titlePaint)
                canvas.drawText("${rewind.bestMonthCount} hábitos completados", cx, 695f, bodyPaint)
                canvas.drawText("${rewind.consistencyPercent}% constancia · ${rewind.bestWeekdayName ?: "—"}", cx, 795f, tagPaint)
            }
        }

        canvas.drawText("One at a time", cx, height - 130f, footerPaint)
        return bmp
    }

    internal fun renderBitmap(
        uiState: MainUiState,
        isDark: Boolean,
        primaryArgb: Int,
        accentArgb: Int = primaryArgb,
        isSingleHabit: Boolean = false,
        yearLabel: Int = uiState.selectedProgressYear,
    ): Bitmap {
        val width = 1480
        val height = 740
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgColor = if (isDark) Color.rgb(12, 16, 14) else Color.rgb(247, 250, 248)
        val cardColor = if (isDark) Color.rgb(24, 30, 27) else Color.WHITE
        val textPrimary = if (isDark) Color.rgb(232, 238, 234) else Color.rgb(23, 29, 26)
        val textSecondary = if (isDark) Color.rgb(168, 178, 172) else Color.rgb(92, 102, 96)
        val emptyCellColor = if (isDark) Color.rgb(42, 50, 46) else Color.rgb(229, 235, 231)
        val goldArgb = (if (isDark) WeeklyGoldAccentDark else WeeklyGoldAccentLight).toArgb()

        canvas.drawColor(bgColor)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardColor }
        canvas.drawRoundRect(RectF(40f, 40f, width - 40f, height - 40f), 42f, 42f, cardPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 26f
        }
        val monthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val statValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val selectedCal = uiState.selectedFilterCalendarId?.let { id ->
            uiState.calendars.firstOrNull { it.entity.id == id }
        }
        val headerTitle = if (selectedCal != null) {
            "Constancia · ${selectedCal.entity.name}"
        } else {
            "Constancia · One at a time"
        }
        canvas.drawText(headerTitle, 84f, 120f, titlePaint)
        canvas.drawText("Año $yearLabel", 84f, 162f, subPaint)

        // Legend "Menos •••• Más" in top-right matching exact 4 levels: 0 (empty), 30%, 60%, 100%
        val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val legendRight = width - 92f
        val legendY = 128f
        subPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Más", legendRight, legendY + 8f, subPaint)
        val legendColors = listOf(
            accentArgb,
            withAlpha(accentArgb, 0.60f),
            withAlpha(accentArgb, 0.30f),
            emptyCellColor,
        )
        var cursorX = legendRight - 64f
        legendColors.forEach { swatchColor ->
            legendPaint.color = swatchColor
            canvas.drawRoundRect(RectF(cursorX - 22f, legendY - 12f, cursorX, legendY + 10f), 5f, 5f, legendPaint)
            cursorX -= 28f
        }
        canvas.drawText("Menos", cursorX - 6f, legendY + 8f, subPaint)
        subPaint.textAlign = Paint.Align.LEFT

        // KPI Row
        val kpis = listOf(
            "Mejor racha" to "${uiState.progress.bestOverallStreakDays} días",
            "Metas sem." to "${uiState.progress.weeklyGoalsMetCount}/${uiState.progress.totalCalendars}",
            "Días marcados" to "${uiState.progress.totalCompletedMarks}",
        )
        val kpiWidth = (width - 168f) / 3f
        kpis.forEachIndexed { idx, (label, value) ->
            val x = 84f + idx * kpiWidth
            canvas.drawText(value, x, 240f, statValPaint)
            canvas.drawText(label, x, 276f, subPaint)
        }

        // Annual Heatmap grid with centered month headers above week spans
        val weeks = uiState.progress.heatmapWeeks
        if (weeks.isNotEmpty()) {
            val gridLeft = 84f
            val monthHeaderY = 342f
            val dotY = 358f
            val gridTop = 374f
            val gridW = width - 168f
            val cols = weeks.size
            val gap = 5f
            val cellSize = minOf((gridW - gap * (cols - 1)) / cols, 28f)
            val totalW = cols * cellSize + (cols - 1) * gap
            val startX = gridLeft + (gridW - totalW) / 2f

            val monthRuns = computeVisibleMonthRuns(weeks)
            monthRuns.forEach { run ->
                val runStartX = startX + run.startCol * (cellSize + gap)
                val runEndX = startX + run.endCol * (cellSize + gap) + cellSize
                val centerX = (runStartX + runEndX) / 2f
                canvas.drawText(run.label, centerX, monthHeaderY, monthPaint)
            }

            val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            weeks.forEachIndexed { colIdx, week ->
                val x = startX + colIdx * (cellSize + gap)

                val weeklyGoals = week.firstOrNull()?.weeklyGoalsMetInWeek ?: 0
                if (weeklyGoals > 0) {
                    cellPaint.color = goldArgb
                    canvas.drawCircle(x + cellSize / 2f, dotY, if (weeklyGoals >= 2) 5f else 3.5f, cellPaint)
                }

                week.forEachIndexed { rowIdx, cell ->
                    val y = gridTop + rowIdx * (cellSize + gap)
                    val completedCount = cell.completedCalendars.size
                    val ratioSum = cell.totalRatioSum

                    cellPaint.color = if (isSingleHabit) {
                        when {
                            ratioSum <= 0f -> emptyCellColor
                            completedCount > 0 || ratioSum >= 0.99f -> accentArgb
                            ratioSum >= 0.5f -> withAlpha(accentArgb, 0.60f)
                            else -> withAlpha(accentArgb, 0.30f)
                        }
                    } else {
                        when {
                            completedCount >= 3 -> accentArgb
                            completedCount == 2 -> withAlpha(accentArgb, 0.60f)
                            completedCount == 1 || ratioSum > 0f -> withAlpha(accentArgb, 0.30f)
                            else -> emptyCellColor
                        }
                    }

                    canvas.drawRoundRect(
                        RectF(x, y, x + cellSize, y + cellSize),
                        6f,
                        6f,
                        cellPaint,
                    )
                }
            }
        }

        // Footer
        canvas.drawText(
            DateHelper.formatFullDate(uiState.todayEpochDay),
            84f,
            height - 68f,
            subPaint,
        )

        return bmp
    }

    private fun withAlpha(argb: Int, alphaFraction: Float): Int {
        val alpha = (alphaFraction.coerceIn(0f, 1f) * 255).toInt()
        return Color.argb(alpha, Color.red(argb), Color.green(argb), Color.blue(argb))
    }
}
