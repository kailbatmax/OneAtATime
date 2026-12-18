package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

data class HabitIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
)

object HabitIcons {
    val options: List<HabitIconOption> = listOf(
        HabitIconOption("fitness", "Gimnasio", Icons.Rounded.FitnessCenter),
        HabitIconOption("run", "Correr", Icons.Rounded.DirectionsRun),
        HabitIconOption("stretch", "Movilidad", Icons.Rounded.SelfImprovement),
        HabitIconOption("bike", "Ciclismo", Icons.Rounded.DirectionsBike),
        HabitIconOption("swim", "Natación", Icons.Rounded.Pool),
        HabitIconOption("walk", "Caminar", Icons.Rounded.DirectionsWalk),
        HabitIconOption("sport", "Deporte", Icons.Rounded.SportsBasketball),
        HabitIconOption("hydration", "Hidratación", Icons.Rounded.WaterDrop),
    )

    fun iconFor(key: String): ImageVector =
        options.firstOrNull { it.key == key }?.icon ?: Icons.Rounded.FitnessCenter
}
