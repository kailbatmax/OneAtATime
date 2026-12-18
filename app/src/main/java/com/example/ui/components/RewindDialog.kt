package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.YearRewindSummary
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.LocalExpressiveStyle
import com.example.util.HapticEngine
import com.example.util.SummaryImageExporter
import kotlinx.coroutines.launch

@Composable
fun RewindDialog(
    rewind: YearRewindSummary,
    onStepYear: (Int) -> Unit = {},
    onDismiss: () -> Unit,
) {
    val style = LocalExpressiveStyle.current
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { 4 })
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryArgb = primaryColor.toArgb()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        BackHandler { onDismiss() }

        val slideAccents = listOf(
            primaryColor,
            rewind.topHabitName?.let {
                HabitPalette.swatchFor(rewind.topHabitColorIndex).color(true)
            } ?: Color(0xFF34D399),
            Color(0xFFF59E0B),
            Color(0xFF38BDF8),
        )
        val activeAccent = slideAccents[pagerState.currentPage]

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF090D12),
                            activeAccent.copy(alpha = 0.24f),
                            Color(0xFF050709),
                        ),
                    ),
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .align(Alignment.Center),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 4-step Wrapped Story Progress Segments
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    repeat(4) { idx ->
                        val active = idx <= pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) Color.White else Color.White.copy(alpha = 0.24f),
                                )
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                },
                        )
                    }
                }

                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        IconButton(
                            onClick = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                onStepYear(-1)
                            },
                            modifier = Modifier.testTag("rewind_prev_year_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Año anterior",
                                tint = Color.White,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = activeAccent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Rewind ${rewind.year}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                        IconButton(
                            onClick = {
                                HapticEngine.click(context, style.hapticsEnabled, view)
                                onStepYear(1)
                            },
                            modifier = Modifier.testTag("rewind_next_year_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Año siguiente",
                                tint = Color.White,
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("close_rewind_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar resumen",
                            tint = Color.White,
                        )
                    }
                }

                // 4 Swipeable Wrapped Cards
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("rewind_pager"),
                    pageSpacing = 14.dp,
                ) { page ->
                    RewindStoryCard(
                        page = page,
                        rewind = rewind,
                        accent = slideAccents[page],
                    )
                }

                // Bottom Controls: Prev / Share / Next
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            scope.launch {
                                pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
                            }
                        },
                        enabled = pagerState.currentPage > 0,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Anterior",
                        )
                    }

                    Button(
                        onClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            SummaryImageExporter.shareRewindCard(
                                context = context,
                                rewind = rewind,
                                cardIndex = pagerState.currentPage,
                                isDark = true,
                                primaryArgb = primaryArgb,
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = activeAccent,
                            contentColor = Color(0xFF07110D),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_rewind_card_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Compartir esta tarjeta",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            HapticEngine.click(context, style.hapticsEnabled, view)
                            scope.launch {
                                pagerState.animateScrollToPage((pagerState.currentPage + 1).coerceAtMost(3))
                            }
                        },
                        enabled = pagerState.currentPage < 3,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Siguiente",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RewindStoryCard(
    page: Int,
    rewind: YearRewindSummary,
    accent: Color,
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("rewind_card_$page"),
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFF10151C),
        contentColor = Color.White,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.5.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(30.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                    ),
                )
                .padding(28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                when (page) {
                    0 -> {
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                        Text(
                            text = "TOTAL DE HÁBITOS COMPLETADOS",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "${rewind.totalCompletions}",
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1,
                        )
                        Text(
                            text = "marcas completadas en ${rewind.year}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = "${rewind.consistencyPercent}% constancia anual",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.08f),
                        ) {
                            Text(
                                text = "${rewind.activeDaysCount} días con actividad · ${rewind.weeklyGoalsMetTotal} metas semanales logradas",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }

                    1 -> {
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .background(accent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!rewind.topHabitEmoji.isNullOrBlank()) {
                                Text(text = rewind.topHabitEmoji, fontSize = 40.sp)
                            } else {
                                Icon(
                                    imageVector = rewind.topHabitIconKey?.let { HabitIcons.iconFor(it) }
                                        ?: Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(42.dp),
                                )
                            }
                        }
                        Text(
                            text = "HÁBITO CON MAYOR CONSTANCIA",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = rewind.topHabitName ?: "Sin actividad registrada",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (rewind.topHabitName != null) {
                                "${rewind.topHabitCount} días cumplidos durante ${rewind.year}"
                            } else {
                                "Marca hábitos para desbloquear tu favorito"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.82f),
                            textAlign = TextAlign.Center,
                        )
                        // Mini 13x4 annual heatmap summary grid (52 weeks)
                        if (rewind.miniGridIntensities.isNotEmpty()) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("rewind_mini_grid"),
                            ) {
                                val rows = rewind.miniGridIntensities.take(52).chunked(13)
                                rows.forEach { rowVals ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        rowVals.forEach { intensity ->
                                            val cellColor = if (intensity <= 0f) {
                                                Color.White.copy(alpha = 0.12f)
                                            } else {
                                                accent.copy(alpha = (0.28f + intensity * 0.72f).coerceIn(0.28f, 1f))
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(11.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(cellColor),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                        Text(
                            text = "MEJOR RACHA ALCANZADA",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "${rewind.bestStreakDays}",
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1,
                        )
                        Text(
                            text = if (rewind.bestStreakDays == 1) "día seguido imparable" else "días seguidos imparable",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "La constancia diaria construye resultados duraderos, un día a la vez.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.68f),
                            textAlign = TextAlign.Center,
                        )
                        if (rewind.bestWeekdayName != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = accent.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = "Día más productivo: ${rewind.bestWeekdayName} (${rewind.bestWeekdayCount})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    else -> {
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                        Text(
                            text = "MES MÁS ACTIVO",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = rewind.bestMonthName ?: "Sin datos aún",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = if (rewind.bestMonthName != null) {
                                "${rewind.bestMonthCount} hábitos completados en tu mejor mes"
                            } else {
                                "Cada paso cuenta en tu historial anual"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.84f),
                            textAlign = TextAlign.Center,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.08f),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                ) {
                                    Text(
                                        text = "${rewind.consistencyPercent}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accent,
                                    )
                                    Text(
                                        text = "Constancia",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.7f),
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.08f),
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                ) {
                                    Text(
                                        text = rewind.bestWeekdayName ?: "—",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = "Día fuerte",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.7f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "One at a time · ${rewind.year}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.45f),
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}
