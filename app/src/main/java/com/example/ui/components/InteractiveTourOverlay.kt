package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import kotlin.math.roundToInt

class TourTargetRegistry {
    val targets = mutableStateMapOf<String, Rect>()

    fun register(key: String, rect: Rect) {
        if (rect.width > 0f && rect.height > 0f) {
            targets[key] = rect
        }
    }
}

val LocalTourRegistry = compositionLocalOf<TourTargetRegistry?> { null }

fun Modifier.tourTarget(key: String): Modifier = composed {
    val registry = LocalTourRegistry.current
    if (registry == null) {
        this
    } else {
        this.onGloballyPositioned { coords ->
            if (coords.isAttached) {
                registry.register(key, coords.boundsInRoot())
            }
        }
    }
}

@Immutable
data class TourStepDef(
    val targetKey: String,
    val titleRes: Int,
    val bodyRes: Int,
)

val defaultGuidedTourSteps = listOf(
    TourStepDef("tour_habit_check", R.string.tour_step_1_title, R.string.tour_step_1_body),
    TourStepDef("tour_habit_grid", R.string.tour_step_2_title, R.string.tour_step_2_body),
    TourStepDef("tour_view_selector", R.string.tour_step_3_title, R.string.tour_step_3_body),
    TourStepDef("tour_nav_ciclos", R.string.tour_step_4_title, R.string.tour_step_4_body),
    TourStepDef("tour_nav_progreso", R.string.tour_step_5_title, R.string.tour_step_5_body),
)

@Composable
fun InteractiveTourOverlay(
    currentStepIndex: Int,
    registry: TourTargetRegistry,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val steps = remember { defaultGuidedTourSteps }
    val safeIndex = currentStepIndex.coerceIn(0, steps.lastIndex)
    val step = steps[safeIndex]
    val rawRect = registry.targets[step.targetKey]
    val density = LocalDensity.current
    val accent = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surfaceContainerHigh
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            // Absorb taps on the dimmed backdrop so user navigates deliberately via the card
            .pointerInput(currentStepIndex) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    }
                }
            }
            .testTag("guided_tour_overlay"),
    ) {
        val screenHeightPx = constraints.maxHeight.toFloat()
        val screenWidthPx = constraints.maxWidth.toFloat()
        val padPx = with(density) { 8.dp.toPx() }
        val cornerPx = with(density) { 18.dp.toPx() }
        val borderPx = with(density) { 1.5.dp.toPx() }

        val spotlightRect = rawRect?.let {
            Rect(
                left = (it.left - padPx).coerceAtLeast(4f),
                top = (it.top - padPx).coerceAtLeast(4f),
                right = (it.right + padPx).coerceAtMost(screenWidthPx - 4f),
                bottom = (it.bottom + padPx).coerceAtMost(screenHeightPx - 4f),
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen),
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.72f))
            if (spotlightRect != null && spotlightRect.width > 0f && spotlightRect.height > 0f) {
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(spotlightRect.left, spotlightRect.top),
                    size = Size(spotlightRect.width, spotlightRect.height),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    blendMode = BlendMode.Clear,
                )
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(spotlightRect.left, spotlightRect.top),
                    size = Size(spotlightRect.width, spotlightRect.height),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    style = Stroke(width = borderPx),
                )
            }
        }

        val estimatedCardHeightPx = with(density) { 196.dp.toPx() }
        val gapPx = with(density) { 18.dp.toPx() }
        val marginPx = with(density) { 20.dp.toPx() }
        val topOffsetPx = when {
            spotlightRect == null -> (screenHeightPx - estimatedCardHeightPx) / 2f
            spotlightRect.bottom + gapPx + estimatedCardHeightPx < screenHeightPx - marginPx ->
                spotlightRect.bottom + gapPx
            spotlightRect.top - gapPx - estimatedCardHeightPx > marginPx ->
                spotlightRect.top - gapPx - estimatedCardHeightPx
            else -> ((screenHeightPx - estimatedCardHeightPx) / 2f).coerceAtLeast(marginPx)
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = surface,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
            shadowElevation = 10.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset { IntOffset(0, topOffsetPx.roundToInt()) }
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .testTag("tour_card"),
        ) {
            AnimatedContent(
                targetState = safeIndex,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tour_step_content",
            ) { idx ->
                val activeStep = steps[idx]
                val isLast = idx == steps.lastIndex
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = stringResource(activeStep.titleRes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(activeStep.bodyRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = onSkip,
                            modifier = Modifier.testTag("tour_skip_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.tour_skip),
                                color = onSurfaceVariant,
                            )
                        }
                        Button(
                            onClick = onNext,
                            modifier = Modifier.testTag("tour_next_button"),
                        ) {
                            Text(
                                text = if (isLast) {
                                    stringResource(R.string.tour_finish)
                                } else {
                                    stringResource(R.string.tour_next, idx + 1, steps.size)
                                },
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
