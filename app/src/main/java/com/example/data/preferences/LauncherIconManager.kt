package com.example.data.preferences

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

enum class AppLauncherIcon(
    val label: String,
    val aliasClassName: String,
) {
    CLASSIC("Clásico", "com.example.LauncherClassic"),
    AMOLED("Negro AMOLED", "com.example.LauncherAmoled"),
    NEON("Neón", "com.example.LauncherNeon"),
    MONOCHROME("Monocromático", "com.example.LauncherMonochrome"),
}

object LauncherIconManager {
    fun applyIcon(context: Context, selected: AppLauncherIcon) {
        val pm = context.packageManager
        AppLauncherIcon.entries.forEach { variant ->
            val targetState = if (variant == selected) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            val componentName = ComponentName(context.packageName, variant.aliasClassName)
            runCatching {
                val current = pm.getComponentEnabledSetting(componentName)
                if (current != targetState) {
                    pm.setComponentEnabledSetting(
                        componentName,
                        targetState,
                        PackageManager.DONT_KILL_APP,
                    )
                }
            }
        }
    }
}
