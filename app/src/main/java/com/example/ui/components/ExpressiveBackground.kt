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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.preferences.BackgroundPattern
import com.example.ui.theme.LocalExpressiveStyle
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun ExpressiveBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val style = LocalExpressiveStyle.current
    val bgColor = MaterialTheme.colorScheme.background
    val patternColor = MaterialTheme.colorScheme.onSurface.copy(
        alpha = if (style.isDark) 0.06f else 0.055f,
    )
    val waveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.042f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor),
    ) {
        if (style.backgroundPattern != BackgroundPattern.NONE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val spacing = 24.dp.toPx()
                when (style.backgroundPattern) {
                    BackgroundPattern.DOTS -> {
                        val dotRadius = 1.4.dp.toPx()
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
                        val stroke = 0.8.dp.toPx()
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
                        val stroke = 1.dp.toPx()
                        val verticalStep = 34.dp.toPx()
                        val amplitude = 11.dp.toPx()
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
                                color = waveColor,
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                            )
                            baseY += verticalStep
                            rowIdx++
                        }
                    }
                    BackgroundPattern.NONE -> Unit
                }
            }
        }
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
            content()
        }
    }
}
