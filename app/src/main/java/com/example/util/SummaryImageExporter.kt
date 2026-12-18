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
import com.example.ui.MainUiState
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.WeeklyGoldAccentDark
import com.example.ui.theme.WeeklyGoldAccentLight
import java.io.File
import java.io.FileOutputStream

object SummaryImageExporter {

    fun shareHeatmapSummary(
        context: Context,
        uiState: MainUiState,
        isDark: Boolean,
        primaryArgb: Int,
    ) {
        val bitmap = renderBitmap(uiState, isDark, primaryArgb)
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
            putExtra(Intent.EXTRA_SUBJECT, "One at a time — Constancia anual")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Guardar o compartir constancia")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun renderBitmap(
        uiState: MainUiState,
        isDark: Boolean,
        primaryArgb: Int,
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
        }
        val statValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryArgb
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        canvas.drawText("Constancia · One at a time", 84f, 120f, titlePaint)
        canvas.drawText("Últimos 12 meses", 84f, 162f, subPaint)

        // Legend "Menos ... Más" in top-right
        val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val legendRight = width - 92f
        val legendY = 128f
        subPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Más", legendRight, legendY + 8f, subPaint)
        val alphas = listOf(1f, 0.72f, 0.42f, 0.18f)
        var cursorX = legendRight - 64f
        alphas.forEach { a ->
            legendPaint.color = withAlpha(primaryArgb, a)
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

        // Annual Heatmap grid with month headers above columns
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
            val maxRef = uiState.calendars.size.coerceAtLeast(1)

            var prevMonth = -1
            var lastLabeledCol = -10
            val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            weeks.forEachIndexed { colIdx, week ->
                val x = startX + colIdx * (cellSize + gap)
                val repDay = week.firstOrNull()?.epochDay
                if (repDay != null) {
                    val m = DateHelper.monthOfYear(repDay)
                    if (m != prevMonth) {
                        if (colIdx - lastLabeledCol >= 3) {
                            canvas.drawText(DateHelper.shortMonthAbbrev(repDay), x, monthHeaderY, monthPaint)
                            lastLabeledCol = colIdx
                        }
                        prevMonth = m
                    }
                }

                val weeklyGoals = week.firstOrNull()?.weeklyGoalsMetInWeek ?: 0
                if (weeklyGoals > 0) {
                    cellPaint.color = goldArgb
                    canvas.drawCircle(x + cellSize / 2f, dotY, if (weeklyGoals >= 2) 5f else 3.5f, cellPaint)
                }

                week.forEachIndexed { rowIdx, cell ->
                    val y = gridTop + rowIdx * (cellSize + gap)
                    val ratioSum = cell.totalRatioSum
                    val count = cell.completedCalendars.size
                    cellPaint.color = when {
                        ratioSum <= 0f -> emptyCellColor
                        count <= 1 && cell.completedCalendars.isNotEmpty() -> {
                            val base = HabitPalette.swatchFor(cell.completedCalendars.first().colorIndex)
                                .color(isDark).toArgb()
                            withAlpha(base, (0.4f + 0.6f * ratioSum.coerceIn(0f, 1f)))
                        }
                        else -> {
                            val ratio = (ratioSum / maxRef.toFloat()).coerceIn(0.35f, 1f)
                            val base = if (cell.weeklyGoalsMetInWeek >= 2) goldArgb else primaryArgb
                            withAlpha(base, 0.35f + 0.65f * ratio)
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
