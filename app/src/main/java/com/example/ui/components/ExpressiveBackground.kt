package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.data.preferences.BackgroundPattern
import com.example.ui.theme.LocalExpressiveStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private data class SeededPoint(
    val xFrac: Float,
    val yFrac: Float,
    val scale: Float,
    val angle: Float,
    val variant: Int,
)

@Composable
fun ExpressiveBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val style = LocalExpressiveStyle.current
    val bgColor = MaterialTheme.colorScheme.background
    val primaryGlow = MaterialTheme.colorScheme.primary
    val secondaryGlow = MaterialTheme.colorScheme.tertiary
    val intensity = style.patternIntensity.coerceIn(0.15f, 1.0f)
    // Smooth mapping from ultra-subtle (0.02f) to clearly visible (0.14f / 0.12f)
    val baseAlpha = (if (style.isDark) 0.024f else 0.022f) + intensity * (if (style.isDark) 0.125f else 0.112f)
    val patternColor = MaterialTheme.colorScheme.onSurface.copy(alpha = baseAlpha)
    val softPatternColor = MaterialTheme.colorScheme.onSurface.copy(alpha = baseAlpha * 0.65f)
    val strokeScale = 0.65f + intensity * 0.95f

    // Resolve "Aleatorio al abrir" once per launch/selection from the 10 geometric patterns
    val resolvedPattern = remember(style.backgroundPattern) {
        if (style.backgroundPattern == BackgroundPattern.RANDOM) {
            val pool = BackgroundPattern.entries.filter {
                it != BackgroundPattern.NONE && it != BackgroundPattern.RANDOM
            }
            pool.random()
        } else {
            style.backgroundPattern
        }
    }

    // Fixed-seed deterministic layouts so scrolling/recomposition never flickers
    val noisePoints = remember {
        val rng = Random(42)
        List(260) {
            SeededPoint(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                scale = 0.55f + rng.nextFloat() * 0.95f,
                angle = 0f,
                variant = rng.nextInt(3),
            )
        }
    }
    val blobPoints = remember {
        val rng = Random(108)
        List(14) {
            SeededPoint(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                scale = 0.6f + rng.nextFloat() * 1.1f,
                angle = rng.nextFloat() * 360f,
                variant = rng.nextInt(2),
            )
        }
    }
    val shapePoints = remember {
        val rng = Random(777)
        List(38) {
            SeededPoint(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                scale = 0.65f + rng.nextFloat() * 0.85f,
                angle = rng.nextFloat() * 360f,
                variant = rng.nextInt(5),
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor),
    ) {
        // Crisp radial-gradient ambient glow layer (avoids Modifier.blur border artifacts & keeps full pattern sharpness)
        if (style.effectiveBlurEnabled && !style.pureBlack) {
            val orbAlpha = if (style.isDark) 0.17f else 0.11f
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r1 = size.minDimension * 0.72f
                val c1 = Offset(size.width * 0.18f, size.height * 0.22f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryGlow.copy(alpha = orbAlpha), Color.Transparent),
                        center = c1,
                        radius = r1,
                    ),
                    radius = r1,
                    center = c1,
                )
                val r2 = size.minDimension * 0.64f
                val c2 = Offset(size.width * 0.84f, size.height * 0.68f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(secondaryGlow.copy(alpha = orbAlpha * 0.85f), Color.Transparent),
                        center = c2,
                        radius = r2,
                    ),
                    radius = r2,
                    center = c2,
                )
                val r3 = size.minDimension * 0.50f
                val c3 = Offset(size.width * 0.50f, size.height * 0.92f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryGlow.copy(alpha = orbAlpha * 0.60f), Color.Transparent),
                        center = c3,
                        radius = r3,
                    ),
                    radius = r3,
                    center = c3,
                )
            }
        } else if (style.effectiveBlurEnabled && style.pureBlack && style.surfaceOpacity < 0.98f) {
            // Subtle crisp radial ambient glow behind translucent AMOLED cards
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r1 = size.minDimension * 0.68f
                val c1 = Offset(size.width * 0.22f, size.height * 0.25f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryGlow.copy(alpha = 0.14f), Color.Transparent),
                        center = c1,
                        radius = r1,
                    ),
                    radius = r1,
                    center = c1,
                )
                val r2 = size.minDimension * 0.58f
                val c2 = Offset(size.width * 0.80f, size.height * 0.72f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(secondaryGlow.copy(alpha = 0.10f), Color.Transparent),
                        center = c2,
                        radius = r2,
                    ),
                    radius = r2,
                    center = c2,
                )
            }
        }

        if (resolvedPattern != BackgroundPattern.NONE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val spacing = 24.dp.toPx()
                when (resolvedPattern) {
                    BackgroundPattern.NONE, BackgroundPattern.RANDOM -> Unit

                    BackgroundPattern.DOTS -> {
                        val dotRadius = (1.0f + intensity * 1.25f).dp.toPx()
                        var x = spacing / 2f
                        while (x < size.width) {
                            var y = spacing / 2f
                            while (y < size.height) {
                                drawCircle(
                                    color = patternColor,
                                    radius = dotRadius,
                                    center = Offset(x, y),
                                )
                                y += spacing
                            }
                            x += spacing
                        }
                    }

                    BackgroundPattern.GRID -> {
                        val stroke = (0.65f * strokeScale).dp.toPx()
                        var x = spacing
                        while (x < size.width) {
                            drawLine(
                                color = patternColor,
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = stroke,
                            )
                            x += spacing
                        }
                        var y = spacing
                        while (y < size.height) {
                            drawLine(
                                color = patternColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = stroke,
                            )
                            y += spacing
                        }
                    }

                    BackgroundPattern.WAVES -> {
                        val stroke = (0.9f * strokeScale).dp.toPx()
                        val verticalStep = 34.dp.toPx()
                        val amplitude = (8.5f + intensity * 6f).dp.toPx()
                        val wavelength = 170.dp.toPx().coerceAtLeast(1f)
                        val stepX = 10.dp.toPx().coerceAtLeast(4f)
                        var rowIdx = 0
                        var baseY = verticalStep * 0.5f
                        while (baseY < size.height + amplitude) {
                            val phase = rowIdx * 0.85f
                            val secondaryPhase = rowIdx * 0.35f
                            val path = Path()
                            var x = 0f
                            var first = true
                            while (x <= size.width + stepX) {
                                val angle1 = (2f * PI.toFloat() * x / wavelength) + phase
                                val angle2 = (4f * PI.toFloat() * x / (wavelength * 1.4f)) + secondaryPhase
                                val y = baseY + sin(angle1) * amplitude + sin(angle2) * (amplitude * 0.32f)
                                if (first) {
                                    path.moveTo(x, y)
                                    first = false
                                } else {
                                    path.lineTo(x, y)
                                }
                                x += stepX
                            }
                            drawPath(
                                path = path,
                                color = softPatternColor,
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                            )
                            baseY += verticalStep
                            rowIdx++
                        }
                    }

                    BackgroundPattern.HEXAGONS -> {
                        val r = 20.dp.toPx()
                        val hexH = sqrt(3f) * r
                        val horizStep = 1.5f * r
                        val stroke = (0.75f * strokeScale).dp.toPx()
                        val path = Path()
                        var col = -1
                        var cx = 0f
                        while (cx < size.width + r * 2f) {
                            val yOffset = if ((col and 1) == 0) 0f else hexH / 2f
                            var cy = -hexH + yOffset
                            while (cy < size.height + hexH) {
                                path.reset()
                                for (i in 0 until 6) {
                                    val ang = (PI / 3.0) * i
                                    val vx = cx + r * cos(ang).toFloat()
                                    val vy = cy + r * sin(ang).toFloat()
                                    if (i == 0) path.moveTo(vx, vy) else path.lineTo(vx, vy)
                                }
                                path.close()
                                drawPath(
                                    path = path,
                                    color = softPatternColor,
                                    style = Stroke(width = stroke, join = StrokeJoin.Round),
                                )
                                cy += hexH
                            }
                            col++
                            cx += horizStep
                        }
                    }

                    BackgroundPattern.MOSAIC -> {
                        val tile = 28.dp.toPx()
                        val half = tile / 2f
                        val stroke = (0.75f * strokeScale).dp.toPx()
                        val path = Path()
                        var row = 0
                        var y = 0f
                        while (y < size.height + tile) {
                            var col = 0
                            var x = 0f
                            while (x < size.width + tile) {
                                path.reset()
                                path.moveTo(x + half, y)
                                path.lineTo(x + tile, y + half)
                                path.lineTo(x + half, y + tile)
                                path.lineTo(x, y + half)
                                path.close()
                                if ((row + col) % 3 == 0) {
                                    drawPath(path = path, color = patternColor.copy(alpha = baseAlpha * 0.48f))
                                }
                                drawPath(
                                    path = path,
                                    color = softPatternColor,
                                    style = Stroke(width = stroke, join = StrokeJoin.Round),
                                )
                                col++
                                x += tile
                            }
                            row++
                            y += tile
                        }
                    }

                    BackgroundPattern.CHECKERBOARD -> {
                        val cell = 28.dp.toPx()
                        val checkerColor = patternColor.copy(alpha = baseAlpha * 0.55f)
                        var row = 0
                        var y = 0f
                        while (y < size.height) {
                            var col = 0
                            var x = 0f
                            while (x < size.width) {
                                if ((row + col) % 2 == 0) {
                                    drawRect(
                                        color = checkerColor,
                                        topLeft = Offset(x, y),
                                        size = Size(cell, cell),
                                    )
                                }
                                col++
                                x += cell
                            }
                            row++
                            y += cell
                        }
                    }

                    BackgroundPattern.NOISE -> {
                        val baseR = (0.7f + intensity * 0.85f).dp.toPx()
                        noisePoints.forEach { pt ->
                            val alphaMult = when (pt.variant) {
                                0 -> 0.55f
                                1 -> 0.85f
                                else -> 1.15f
                            }
                            drawCircle(
                                color = patternColor.copy(alpha = (baseAlpha * alphaMult).coerceAtMost(0.22f)),
                                radius = baseR * pt.scale,
                                center = Offset(pt.xFrac * size.width, pt.yFrac * size.height),
                            )
                        }
                    }

                    BackgroundPattern.BOTANICAL -> {
                        val cellX = 56.dp.toPx()
                        val cellY = 62.dp.toPx()
                        val stroke = (0.95f * strokeScale).dp.toPx()
                        val leafLen = 14.dp.toPx()
                        val leafW = 6.5.dp.toPx()
                        val path = Path()
                        var row = 0
                        var y = cellY * 0.4f
                        while (y < size.height + cellY) {
                            val offsetX = if (row % 2 == 0) 0f else cellX * 0.5f
                            var x = -cellX * 0.25f + offsetX
                            var col = 0
                            while (x < size.width + cellX) {
                                val angle = if ((row + col) % 2 == 0) -28f else 26f
                                rotate(degrees = angle, pivot = Offset(x, y)) {
                                    path.reset()
                                    path.moveTo(x, y + leafLen * 0.55f)
                                    path.quadraticTo(
                                        x - leafW,
                                        y,
                                        x,
                                        y - leafLen * 0.55f,
                                    )
                                    path.quadraticTo(
                                        x + leafW,
                                        y,
                                        x,
                                        y + leafLen * 0.55f,
                                    )
                                    drawPath(
                                        path = path,
                                        color = softPatternColor,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
                                    )
                                    drawLine(
                                        color = softPatternColor,
                                        start = Offset(x, y + leafLen * 0.65f),
                                        end = Offset(x, y - leafLen * 0.4f),
                                        strokeWidth = stroke * 0.75f,
                                        cap = StrokeCap.Round,
                                    )
                                }
                                col++
                                x += cellX
                            }
                            row++
                            y += cellY
                        }
                    }

                    BackgroundPattern.BLOBS -> {
                        val baseR = (38f + intensity * 18f).dp.toPx()
                        val path = Path()
                        blobPoints.forEach { pt ->
                            val cx = pt.xFrac * size.width
                            val cy = pt.yFrac * size.height
                            val r = baseR * pt.scale
                            rotate(degrees = pt.angle, pivot = Offset(cx, cy)) {
                                path.reset()
                                path.moveTo(cx, cy - r)
                                path.cubicTo(
                                    cx + r * 0.85f, cy - r * 0.9f,
                                    cx + r * 1.1f, cy + r * 0.25f,
                                    cx + r * 0.35f, cy + r * 0.85f,
                                )
                                path.cubicTo(
                                    cx - r * 0.3f, cy + r * 1.15f,
                                    cx - r * 1.05f, cy + r * 0.4f,
                                    cx - r * 0.75f, cy - r * 0.4f,
                                )
                                path.cubicTo(
                                    cx - r * 0.55f, cy - r * 0.95f,
                                    cx - r * 0.15f, cy - r,
                                    cx, cy - r,
                                )
                                path.close()
                                drawPath(
                                    path = path,
                                    color = patternColor.copy(alpha = baseAlpha * (if (pt.variant == 0) 0.42f else 0.28f)),
                                )
                            }
                        }
                    }

                    BackgroundPattern.SHAPES -> {
                        val stroke = (0.95f * strokeScale).dp.toPx()
                        val baseS = 6.dp.toPx()
                        val path = Path()
                        shapePoints.forEach { pt ->
                            val cx = pt.xFrac * size.width
                            val cy = pt.yFrac * size.height
                            val s = baseS * pt.scale
                            rotate(degrees = pt.angle, pivot = Offset(cx, cy)) {
                                when (pt.variant) {
                                    0 -> drawCircle(
                                        color = patternColor,
                                        radius = s,
                                        center = Offset(cx, cy),
                                        style = Stroke(width = stroke),
                                    )
                                    1 -> {
                                        drawLine(
                                            color = patternColor,
                                            start = Offset(cx - s, cy),
                                            end = Offset(cx + s, cy),
                                            strokeWidth = stroke,
                                            cap = StrokeCap.Round,
                                        )
                                        drawLine(
                                            color = patternColor,
                                            start = Offset(cx, cy - s),
                                            end = Offset(cx, cy + s),
                                            strokeWidth = stroke,
                                            cap = StrokeCap.Round,
                                        )
                                    }
                                    2 -> {
                                        path.reset()
                                        path.moveTo(cx, cy - s)
                                        path.lineTo(cx + s, cy + s * 0.75f)
                                        path.lineTo(cx - s, cy + s * 0.75f)
                                        path.close()
                                        drawPath(
                                            path = path,
                                            color = softPatternColor,
                                            style = Stroke(width = stroke, join = StrokeJoin.Round),
                                        )
                                    }
                                    3 -> {
                                        path.reset()
                                        path.moveTo(cx, cy - s)
                                        path.lineTo(cx + s * 0.8f, cy)
                                        path.lineTo(cx, cy + s)
                                        path.lineTo(cx - s * 0.8f, cy)
                                        path.close()
                                        drawPath(
                                            path = path,
                                            color = patternColor,
                                            style = Stroke(width = stroke, join = StrokeJoin.Round),
                                        )
                                    }
                                    else -> drawCircle(
                                        color = softPatternColor,
                                        radius = s * 0.45f,
                                        center = Offset(cx, cy),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            content()
        }
    }
}
