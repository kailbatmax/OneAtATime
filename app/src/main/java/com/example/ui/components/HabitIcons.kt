package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.local.HabitMode

data class HabitIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
)

data class OfflineHabitTemplate(
    val name: String,
    val subtitle: String,
    val emoji: String,
    val iconKey: String,
    val colorIndex: Int,
    val habitMode: HabitMode,
    val dailyGoalCount: Int,
    val weeklyGoalDays: Int,
)

data class OfflineCycleTemplate(
    val name: String,
    val subtitle: String,
    val emoji: String,
    val iconKey: String,
    val colorIndex: Int,
    val intervalDays: Int,
)

object HabitIcons {
    val options: List<HabitIconOption> = listOf(
        HabitIconOption("fitness", "Gimnasio", Icons.Rounded.FitnessCenter),
        HabitIconOption("hydration", "Agua", Icons.Rounded.WaterDrop),
        HabitIconOption("book", "Lectura", Icons.Rounded.MenuBook),
        HabitIconOption("work", "Enfoque", Icons.Rounded.LaptopMac),
        HabitIconOption("stretch", "Meditar", Icons.Rounded.SelfImprovement),
        HabitIconOption("run", "Correr", Icons.Rounded.DirectionsRun),
        HabitIconOption("bike", "Ciclismo", Icons.Rounded.DirectionsBike),
        HabitIconOption("swim", "Natación", Icons.Rounded.Pool),
        HabitIconOption("walk", "Caminar", Icons.Rounded.DirectionsWalk),
        HabitIconOption("sport", "Deporte", Icons.Rounded.SportsBasketball),
        HabitIconOption("schedule", "Ciclo", Icons.Rounded.Schedule),
        HabitIconOption("bed", "Hogar", Icons.Rounded.Bed),
        HabitIconOption("backup", "Respaldo", Icons.Rounded.PhoneAndroid),
        HabitIconOption("clean", "Limpieza", Icons.Rounded.CleaningServices),
        HabitIconOption("plant", "Plantas", Icons.Rounded.LocalFlorist),
        HabitIconOption("car", "Auto", Icons.Rounded.DirectionsCar),
        HabitIconOption("build", "Mantenimiento", Icons.Rounded.Build),
    )

    val quickEmojis: List<String> = listOf(
        "🏋️", "💧", "📚", "💻", "🧘", "🏃", "🚴", "🏊", "🥗", "😴", "✍️", "🎯",
    )

    val quickCycleEmojis: List<String> = listOf(
        "🛏️", "💾", "🫧", "🗂️", "🪴", "🚗", "🧹", "🧼", "🔧", "📦", "🧺", "⏳",
    )

    val templates: List<OfflineHabitTemplate> = listOf(
        OfflineHabitTemplate(
            name = "Ir al gym",
            subtitle = "Fuerza y resistencia",
            emoji = "🏋️",
            iconKey = "fitness",
            colorIndex = 0,
            habitMode = HabitMode.SIMPLE,
            dailyGoalCount = 1,
            weeklyGoalDays = 4,
        ),
        OfflineHabitTemplate(
            name = "Tomar 8 vasos de agua",
            subtitle = "Hidratación diaria",
            emoji = "💧",
            iconKey = "hydration",
            colorIndex = 4,
            habitMode = HabitMode.COUNTER,
            dailyGoalCount = 8,
            weeklyGoalDays = 7,
        ),
        OfflineHabitTemplate(
            name = "Leer 20 páginas",
            subtitle = "Lectura diaria",
            emoji = "📚",
            iconKey = "book",
            colorIndex = 2,
            habitMode = HabitMode.COUNTER,
            dailyGoalCount = 20,
            weeklyGoalDays = 5,
        ),
        OfflineHabitTemplate(
            name = "Chambear / Estudio profundo",
            subtitle = "Bloque sin distracciones",
            emoji = "💻",
            iconKey = "work",
            colorIndex = 3,
            habitMode = HabitMode.SIMPLE,
            dailyGoalCount = 1,
            weeklyGoalDays = 5,
        ),
        OfflineHabitTemplate(
            name = "Meditar",
            subtitle = "10 min de calma",
            emoji = "🧘",
            iconKey = "stretch",
            colorIndex = 5,
            habitMode = HabitMode.SIMPLE,
            dailyGoalCount = 1,
            weeklyGoalDays = 7,
        ),
        OfflineHabitTemplate(
            name = "Correr",
            subtitle = "Cardio al aire libre",
            emoji = "🏃",
            iconKey = "run",
            colorIndex = 1,
            habitMode = HabitMode.SIMPLE,
            dailyGoalCount = 1,
            weeklyGoalDays = 3,
        ),
    )

    val cycleTemplates: List<OfflineCycleTemplate> = listOf(
        OfflineCycleTemplate(
            name = "Cambiar sábanas",
            subtitle = "Ropa de cama fresca",
            emoji = "🛏️",
            iconKey = "bed",
            colorIndex = 4,
            intervalDays = 14,
        ),
        OfflineCycleTemplate(
            name = "Respaldar teléfono",
            subtitle = "Fotos y archivos importantes",
            emoji = "💾",
            iconKey = "backup",
            colorIndex = 3,
            intervalDays = 60,
        ),
        OfflineCycleTemplate(
            name = "Lavar almohadas",
            subtitle = "Ciclo suave y secado",
            emoji = "🫧",
            iconKey = "clean",
            colorIndex = 8,
            intervalDays = 30,
        ),
        OfflineCycleTemplate(
            name = "Organizar escritorio",
            subtitle = "Despejar espacio y notas",
            emoji = "🗂️",
            iconKey = "work",
            colorIndex = 2,
            intervalDays = 7,
        ),
        OfflineCycleTemplate(
            name = "Regar plantas",
            subtitle = "Humedad y hojas limpias",
            emoji = "🪴",
            iconKey = "plant",
            colorIndex = 0,
            intervalDays = 4,
        ),
        OfflineCycleTemplate(
            name = "Revisar presión de llantas",
            subtitle = "Mantenimiento rápido",
            emoji = "🚗",
            iconKey = "car",
            colorIndex = 1,
            intervalDays = 30,
        ),
    )

    fun iconFor(key: String): ImageVector =
        options.firstOrNull { it.key == key }?.icon ?: Icons.Rounded.FitnessCenter
}
