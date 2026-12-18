package com.example.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

object HapticEngine {

    private fun getVibrator(context: Context): Vibrator? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    /** Crisp single click for taps, counters, and selectors. */
    fun click(context: Context, enabled: Boolean, view: View? = null) {
        if (!enabled) return
        val handled = runCatching {
            val vibrator = getVibrator(context)
            if (vibrator != null && vibrator.hasVibrator()) {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                        vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                        vibrator.vibrate(VibrationEffect.createOneShot(12L, 140))
                    }
                    else -> {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(12L)
                    }
                }
                true
            } else {
                false
            }
        }.getOrDefault(false)

        if (!handled) {
            runCatching {
                view?.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }
        }
    }

    /** Decisive heavy click when completing a habit or resetting a cycle. */
    fun heavyClick(context: Context, enabled: Boolean, view: View? = null) {
        if (!enabled) return
        val handled = runCatching {
            val vibrator = getVibrator(context)
            if (vibrator != null && vibrator.hasVibrator()) {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                        vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                        vibrator.vibrate(VibrationEffect.createOneShot(24L, 230))
                    }
                    else -> {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(24L)
                    }
                }
                true
            } else {
                false
            }
        }.getOrDefault(false)

        if (!handled) {
            runCatching {
                view?.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            }
        }
    }

    /** Celebratory double pulse when all daily habits are completed. */
    fun doublePulse(context: Context, enabled: Boolean, view: View? = null) {
        if (!enabled) return
        val handled = runCatching {
            val vibrator = getVibrator(context)
            if (vibrator != null && vibrator.hasVibrator()) {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                        val composition = VibrationEffect.startComposition()
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.85f)
                            .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 85)
                            .compose()
                        vibrator.vibrate(composition)
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                        vibrator.vibrate(
                            VibrationEffect.createWaveform(
                                longArrayOf(0L, 18L, 75L, 24L),
                                intArrayOf(0, 180, 0, 255),
                                -1,
                            ),
                        )
                    }
                    else -> {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(longArrayOf(0L, 18L, 75L, 24L), -1)
                    }
                }
                true
            } else {
                false
            }
        }.getOrDefault(false)

        if (!handled) {
            runCatching {
                view?.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            }
        }
    }
}
