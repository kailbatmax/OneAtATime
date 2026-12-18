package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.example.data.preferences.BackgroundPattern
import com.example.ui.theme.LocalExpressiveStyle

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
                    BackgroundPattern.NONE -> Unit
                }
            }
        }
        content()
    }
}
