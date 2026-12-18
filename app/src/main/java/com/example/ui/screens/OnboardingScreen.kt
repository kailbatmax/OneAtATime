package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.LocalExpressiveStyle
import com.example.util.HapticEngine
import kotlinx.coroutines.launch

private data class OnboardingPageData(
    val title: String,
    val description: String,
    val icon: ImageVector?,
    val accentIndex: Int,
    val previewType: Int,
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current

    val pages = listOf(
        OnboardingPageData(
            title = "¡Hola! Qué bueno verte por aquí",
            description = "Construye hábitos reales con calma, un paso a la vez. Prueba marcar tu primer check aquí mismo.",
            icon = null,
            accentIndex = 0,
            previewType = 0,
        ),
        OnboardingPageData(
            title = "Mapas de calor que cobran vida",
            description = "Cada día completado ilumina tus cuadrículas y refleja la intensidad real de tu avance y metas semanales.",
            icon = Icons.Rounded.AutoGraph,
            accentIndex = 4,
            previewType = 1,
        ),
        OnboardingPageData(
            title = "Ciclos, progreso y widget",
            description = "Organiza tus ritmos periódicos, revisa tu Rewind anual y marca tus hábitos desde tu pantalla de inicio.",
            icon = Icons.Rounded.Loop,
            accentIndex = 2,
            previewType = 2,
        ),
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Styled brand badge clearly distinguished from "Omitir"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("onboarding_brand_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .border(1.3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                        }
                        Text(
                            text = "One at a time",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                TextButton(
                    onClick = {
                        HapticEngine.click(context, style.hapticsEnabled, view)
                        onFinish()
                    },
                    modifier = Modifier.testTag("onboarding_skip_button"),
                ) {
                    Text(
                        text = "Omitir",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("onboarding_pager"),
            ) { pageIndex ->
                val page = pages[pageIndex]
                val accent = HabitPalette.swatchFor(page.accentIndex).color(style.isDark)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 6.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    val cardBg = style.cardContainerColor()
                    val cardFg = style.cardContentColor(cardBg)
                    ElevatedCard(
                        shape = RoundedCornerShape(32.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = cardBg,
                            contentColor = cardFg,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (pageIndex == 0) {
                                    Modifier.border(
                                        width = 1.2.dp,
                                        color = accent.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(32.dp),
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            if (pageIndex == 0) {
                                FriendlyWelcomeIllustration(
                                    accent = accent,
                                    isDark = style.isDark,
                                    modifier = Modifier.size(116.dp),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    page.icon?.let {
                                        Icon(
                                            imageVector = it,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(38.dp),
                                        )
                                    }
                                }
                            }

                            Text(
                                text = page.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = cardFg,
                                textAlign = TextAlign.Center,
                            )

                            Text(
                                text = page.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = style.cardSecondaryContentColor(cardBg),
                                textAlign = TextAlign.Center,
                            )

                            if (pageIndex == 0) {
                                InteractiveTrialCheckCard(
                                    accent = accent,
                                    hapticsEnabled = style.hapticsEnabled,
                                )
                            } else {
                                OnboardingVisualPreview(
                                    previewType = page.previewType,
                                    accent = accent,
                                    isDark = style.isDark,
                                )
                            }
                        }
                    }
                }
            }

            // Page indicators
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 12.dp),
            ) {
                repeat(pages.size) { idx ->
                    val selected = pagerState.currentPage == idx
                    val dotColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        label = "onboarding_dot",
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (selected) 26.dp else 8.dp)
                            .clip(CircleShape)
                            .background(dotColor),
                    )
                }
            }

            val isFirst = pagerState.currentPage == 0
            val isLast = pagerState.currentPage == pages.lastIndex
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Button(
                    onClick = {
                        HapticEngine.heavyClick(context, style.hapticsEnabled, view)
                        if (isFirst || isLast) {
                            onFinish()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag(if (isFirst || isLast) "onboarding_start_button" else "onboarding_next_button"),
                ) {
                    Text(
                        text = if (isFirst || isLast) "Empezar" else "Siguiente",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (!isFirst && !isLast) {
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                if (isFirst) {
                    TextButton(
                        onClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            scope.launch { pagerState.animateScrollToPage(1) }
                        },
                        modifier = Modifier.testTag("onboarding_next_button"),
                    ) {
                        Text(
                            text = "Ver cómo funciona",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FriendlyWelcomeIllustration(
    accent: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val faceBg = if (isDark) Color(0xFF0E1D1A) else Color(0xFFE7F9F2)
    val inkColor = if (isDark) Color(0xFFF1F5F3) else Color(0xFF14211D)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val outerR = w * 0.45f

        // Soft ambient halo
        drawCircle(
            color = accent.copy(alpha = if (isDark) 0.16f else 0.22f),
            radius = outerR,
            center = Offset(cx, cy),
        )
        // Thin orbiting ring echoing the redesigned app icon
        drawCircle(
            color = accent.copy(alpha = 0.42f),
            radius = outerR * 0.86f,
            center = Offset(cx, cy),
            style = Stroke(width = 2.dp.toPx()),
        )
        // Small satellite progress dots
        val dotOffsets = listOf(
            Offset(cx - outerR * 0.78f, cy - outerR * 0.42f) to 4.dp.toPx(),
            Offset(cx + outerR * 0.80f, cy - outerR * 0.34f) to 3.dp.toPx(),
            Offset(cx + outerR * 0.68f, cy + outerR * 0.56f) to 4.5.dp.toPx(),
            Offset(cx - outerR * 0.66f, cy + outerR * 0.58f) to 2.8.dp.toPx(),
        )
        dotOffsets.forEach { (pt, r) ->
            drawCircle(color = accent.copy(alpha = 0.78f), radius = r, center = pt)
        }

        // Friendly rounded companion face
        val headR = w * 0.28f
        drawCircle(
            color = faceBg,
            radius = headR,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = accent,
            radius = headR,
            center = Offset(cx, cy),
            style = Stroke(width = 3.dp.toPx()),
        )

        // Warm cheeks
        drawCircle(
            color = accent.copy(alpha = 0.35f),
            radius = headR * 0.16f,
            center = Offset(cx - headR * 0.46f, cy + headR * 0.16f),
        )
        drawCircle(
            color = accent.copy(alpha = 0.35f),
            radius = headR * 0.16f,
            center = Offset(cx + headR * 0.46f, cy + headR * 0.16f),
        )

        // Bright expressive eyes
        drawCircle(
            color = inkColor,
            radius = headR * 0.11f,
            center = Offset(cx - headR * 0.30f, cy - headR * 0.12f),
        )
        drawCircle(
            color = inkColor,
            radius = headR * 0.11f,
            center = Offset(cx + headR * 0.30f, cy - headR * 0.12f),
        )

        // Friendly smile arc
        val smileW = headR * 0.66f
        val smileH = headR * 0.42f
        drawArc(
            color = inkColor,
            startAngle = 18f,
            sweepAngle = 144f,
            useCenter = false,
            topLeft = Offset(cx - smileW / 2f, cy - smileH * 0.12f),
            size = Size(smileW, smileH),
            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun InteractiveTrialCheckCard(
    accent: Color,
    hapticsEnabled: Boolean,
) {
    val context = LocalContext.current
    val view = LocalView.current
    var checked by remember { mutableStateOf(false) }

    val bgColor by animateColorAsState(
        targetValue = if (checked) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainer,
        label = "trial_bg",
    )
    val scale by animateFloatAsState(
        targetValue = if (checked) 1.06f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "trial_check_scale",
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (checked) 1.5.dp else 1.dp,
            color = if (checked) accent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("onboarding_trial_card"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = if (checked) "🎉" else "✨",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (checked) "¡Así de fácil!" else "Mi primer hábito",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (checked) {
                            "Mantén pulsado el check para deshacer"
                        } else {
                            "Toca el círculo para probarlo"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (checked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = if (checked) accent else MaterialTheme.colorScheme.surfaceContainerHigh,
                border = if (!checked) BorderStroke(1.8.dp, accent) else null,
                modifier = Modifier
                    .size(48.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .combinedClickable(
                        onClick = {
                            HapticEngine.heavyClick(context, hapticsEnabled, view)
                            checked = true
                        },
                        onLongClick = {
                            if (checked) {
                                HapticEngine.doublePulse(context, hapticsEnabled, view)
                                checked = false
                            } else {
                                HapticEngine.click(context, hapticsEnabled, view)
                            }
                        },
                    )
                    .testTag("onboarding_trial_check_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AnimatedContent(targetState = checked, label = "trial_check_icon") { done ->
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Probar completar hábito",
                            tint = if (done) Color.White else accent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingVisualPreview(
    previewType: Int,
    accent: Color,
    isDark: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        when (previewType) {
            1 -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val alphas = listOf(
                        listOf(0.2f, 0.5f, 0.9f, 0.4f, 1f, 0.7f, 0.2f),
                        listOf(0.8f, 1f, 0.6f, 0.9f, 0.3f, 1f, 0.8f),
                        listOf(0.4f, 0.9f, 1f, 1f, 0.8f, 0.5f, 1f),
                    )
                    alphas.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            row.forEach { a ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(16.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(accent.copy(alpha = if (isDark) a else a * 0.9f)),
                                )
                            }
                        }
                    }
                }
            }
            else -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf(0, 1, 2).forEach { idx ->
                        val c = HabitPalette.swatchFor(idx).color(isDark)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(c.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(c),
                                )
                            }
                            Text(
                                text = "${3 + idx}/5",
                                style = MaterialTheme.typography.labelSmall,
                                color = c,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}
