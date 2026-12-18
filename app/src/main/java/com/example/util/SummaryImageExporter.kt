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
        val height = 1920 // Vertical 9:16 Instagram Stories format
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val accent = when (cardIndex) {
            1 -> Color.rgb(52, 211, 153)
            2 -> Color.rgb(245, 158, 11)
            3 -> Color.rgb(56, 189, 248)
            else -> primaryArgb
        }

        // Vertical gradient backdrop matching RewindDialog in-app aesthetic
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.LinearGradient(
                0f,
                0f,
                0f,
                height.toFloat(),
                intArrayOf(
                    Color.rgb(9, 13, 18),
                    Color.rgb(
                        (Color.red(accent) * 0.24f + 9f * 0.76f).toInt(),
                        (Color.green(accent) * 0.24f + 13f * 0.76f).toInt(),
                        (Color.blue(accent) * 0.24f + 18f * 0.76f).toInt(),
                    ),
                    Color.rgb(5, 7, 9),
                ),
                floatArrayOf(0f, 0.5f, 1f),
                android.graphics.Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 4-step Story progress bar at top
        val segGap = 14f
        val segLeft = 72f
        val segW = (width - 144f - segGap * 3f) / 4f
        val segPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 4) {
            segPaint.color = if (i <= cardIndex) Color.WHITE else withAlpha(Color.WHITE, 0.24f)
            val l = segLeft + i * (segW + segGap)
            canvas.drawRoundRect(RectF(l, 96f, l + segW, 108f), 6f, 6f, segPaint)
        }

        // Inner Story Card with subtle radial glow & accent border
        val rect = RectF(64f, 176f, width - 64f, height - 140f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(16, 21, 28) }
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.RadialGradient(
                width / 2f,
                height * 0.46f,
                620f,
                intArrayOf(withAlpha(accent, 0.24f), Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                android.graphics.Shader.TileMode.CLAMP,
            )
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(accent, 0.55f)
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        canvas.drawRoundRect(rect, 68f, 68f, cardPaint)
        canvas.drawRoundRect(rect, 68f, 68f, glowPaint)
        canvas.drawRoundRect(rect, 68f, 68f, borderPaint)

        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
        }
        val bigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 210f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 78f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(214, 222, 232)
            textSize = 44f
            textAlign = Paint.Align.CENTER
        }
        val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(188, 198, 210)
            textSize = 34f
            textAlign = Paint.Align.CENTER
        }
        val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = withAlpha(accent, 0.18f) }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(Color.WHITE, 0.48f)
            textSize = 32f
            textAlign = Paint.Align.CENTER
        }
        val iconSymbolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 86f
            textAlign = Paint.Align.CENTER
        }

        val cx = width / 2f
        canvas.drawText("✦ REWIND ${rewind.year}", cx, 290f, tagPaint)

        // Hero icon circle/rounded badge matching in-app RewindStoryCard
        val badgeY = 580f
        if (cardIndex == 1) {
            canvas.drawRoundRect(RectF(cx - 105f, badgeY - 105f, cx + 105f, badgeY + 105f), 58f, 58f, badgePaint)
            canvas.drawText(rewind.topHabitEmoji?.takeIf { it.isNotBlank() } ?: "🏆", cx, badgeY + 32f, iconSymbolPaint)
        } else {
            canvas.drawCircle(cx, badgeY, 102f, badgePaint)
            val glyph = when (cardIndex) {
                0 -> "✓"
                2 -> "🔥"
                else -> "📅"
            }
            canvas.drawText(glyph, cx, badgeY + 30f, iconSymbolPaint)
        }

        when (cardIndex) {
            0 -> {
                canvas.drawText("TOTAL DE HÁBITOS COMPLETADOS", cx, 810f, tagPaint)
                canvas.drawText("${rewind.totalCompletions}", cx, 1050f, bigPaint)
                canvas.drawText("marcas completadas en ${rewind.year}", cx, 1140f, bodyPaint)

                // Accent pill
                pillBgPaint.color = withAlpha(accent, 0.22f)
                val pillRect = RectF(cx - 290f, 1215f, cx + 290f, 1300f)
                canvas.drawRoundRect(pillRect, 45f, 45f, pillBgPaint)
                canvas.drawText("${rewind.consistencyPercent}% constancia anual", cx, 1272f, tagPaint)

                // Soft summary box
                pillBgPaint.color = withAlpha(Color.WHITE, 0.08f)
                val boxRect = RectF(130f, 1365f, width - 130f, 1495f)
                canvas.drawRoundRect(boxRect, 36f, 36f, pillBgPaint)
                canvas.drawText("${rewind.activeDaysCount} días con actividad", cx, 1420f, smallPaint)
                canvas.drawText("${rewind.weeklyGoalsMetTotal} metas semanales logradas", cx, 1468f, smallPaint)
            }
            1 -> {
                canvas.drawText("HÁBITO CON MAYOR CONSTANCIA", cx, 810f, tagPaint)
                canvas.drawText((rewind.topHabitName ?: "Sin actividad registrada").take(24), cx, 945f, titlePaint)
                canvas.drawText(
                    if (rewind.topHabitName != null) "${rewind.topHabitCount} días cumplidos en ${rewind.year}"
                    else "Marca hábitos para ver tu favorito",
                    cx,
                    1040f,
                    bodyPaint,
                )
                if (rewind.miniGridIntensities.isNotEmpty()) {
                    val cell = 44f
                    val gap = 12f
                    val totalW = 13 * cell + 12 * gap
                    val totalH = 4 * cell + 3 * gap
                    val startX = (width - totalW) / 2f
                    val startY = 1190f
                    pillBgPaint.color = withAlpha(Color.WHITE, 0.07f)
                    canvas.drawRoundRect(
                        RectF(startX - 38f, startY - 38f, startX + totalW + 38f, startY + totalH + 38f),
                        34f,
                        34f,
                        pillBgPaint,
                    )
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
                        canvas.drawRoundRect(RectF(left, top, left + cell, top + cell), 10f, 10f, cellPaint)
                    }
                }
            }
            2 -> {
                canvas.drawText("MEJOR RACHA ALCANZADA", cx, 810f, tagPaint)
                canvas.drawText("${rewind.bestStreakDays}", cx, 1060f, bigPaint)
                canvas.drawText(
                    if (rewind.bestStreakDays == 1) "día seguido imparable" else "días seguidos imparable",
                    cx,
                    1150f,
                    bodyPaint,
                )
                canvas.drawText("La constancia diaria construye resultados duraderos.", cx, 1250f, smallPaint)
                if (rewind.bestWeekdayName != null) {
                    pillBgPaint.color = withAlpha(accent, 0.18f)
                    val pillRect = RectF(cx - 340f, 1340f, cx + 340f, 1432f)
                    canvas.drawRoundRect(pillRect, 46f, 46f, pillBgPaint)
                    canvas.drawText(
                        "Día fuerte: ${rewind.bestWeekdayName} (${rewind.bestWeekdayCount})",
                        cx,
                        1400f,
                        tagPaint,
                    )
                }
            }
            else -> {
                canvas.drawText("MES MÁS ACTIVO", cx, 810f, tagPaint)
                canvas.drawText(rewind.bestMonthName ?: "Sin datos aún", cx, 975f, titlePaint)
                canvas.drawText(
                    if (rewind.bestMonthName != null) "${rewind.bestMonthCount} hábitos completados"
                    else "Cada paso cuenta en tu historial",
                    cx,
                    1075f,
                    bodyPaint,
                )
                // Two KPI tiles matching in-app slide 3
                val tileTop = 1230f
                val tileH = 210f
                pillBgPaint.color = withAlpha(Color.WHITE, 0.08f)
                val leftTile = RectF(126f, tileTop, cx - 22f, tileTop + tileH)
                val rightTile = RectF(cx + 22f, tileTop, width - 126f, tileTop + tileH)
                canvas.drawRoundRect(leftTile, 38f, 38f, pillBgPaint)
                canvas.drawRoundRect(rightTile, 38f, 38f, pillBgPaint)
                val kpiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    textSize = 68f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                val kpiWhitePaint = Paint(kpiPaint).apply { color = Color.WHITE; textSize = 54f }
                canvas.drawText("${rewind.consistencyPercent}%", leftTile.centerX(), tileTop + 106f, kpiPaint)
                canvas.drawText("Constancia", leftTile.centerX(), tileTop + 162f, smallPaint)
                canvas.drawText(rewind.bestWeekdayName ?: "—", rightTile.centerX(), tileTop + 104f, kpiWhitePaint)
                canvas.drawText("Día fuerte", rightTile.centerX(), tileTop + 162f, smallPaint)
            }
        }

        canvas.drawText("One at a time · ${rewind.year}", cx, rect.bottom - 68f, footerPaint)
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
