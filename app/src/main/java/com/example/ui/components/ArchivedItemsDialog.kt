package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityCalendarEntity
import com.example.data.local.CycleTaskEntity
import com.example.ui.theme.HabitPalette
import com.example.ui.theme.LocalExpressiveStyle

@Composable
fun ArchivedItemsDialog(
    archivedCalendars: List<ActivityCalendarEntity>,
    archivedCycles: List<CycleTaskEntity>,
    onRestoreCalendar: (ActivityCalendarEntity) -> Unit,
    onDeleteCalendar: (ActivityCalendarEntity) -> Unit,
    onRestoreCycle: (CycleTaskEntity) -> Unit,
    onDeleteCycle: (CycleTaskEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    val style = LocalExpressiveStyle.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Elementos archivados") },
        text = {
            if (archivedCalendars.isEmpty() && archivedCycles.isEmpty()) {
                Text(
                    text = "No tienes hábitos ni ciclos archivados. Mantén presionada cualquier tarjeta para archivarla sin perder su historial.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    archivedCalendars.forEach { cal ->
                        val accent = HabitPalette.swatchFor(cal.colorIndex).color(style.isDark)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                HabitBadge(entity = cal, accent = accent, modifier = Modifier.size(32.dp))
                                Column {
                                    Text(
                                        text = cal.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Hábito",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onRestoreCalendar(cal) },
                                    modifier = Modifier.testTag("restore_archived_cal_${cal.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Unarchive,
                                        contentDescription = "Restaurar",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteCalendar(cal) },
                                    modifier = Modifier.testTag("delete_archived_cal_${cal.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Eliminar",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                    archivedCycles.forEach { cycle ->
                        val accent = HabitPalette.swatchFor(cycle.colorIndex).color(style.isDark)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    val emoji = cycle.emoji?.takeIf { it.isNotBlank() }
                                    if (emoji != null) {
                                        Text(emoji)
                                    } else {
                                        Icon(
                                            imageVector = HabitIcons.iconFor(cycle.iconKey),
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = cycle.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Ciclo",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onRestoreCycle(cycle) },
                                    modifier = Modifier.testTag("restore_archived_cycle_${cycle.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Unarchive,
                                        contentDescription = "Restaurar",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteCycle(cycle) },
                                    modifier = Modifier.testTag("delete_archived_cycle_${cycle.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Eliminar",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        },
    )
}
