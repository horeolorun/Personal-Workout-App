package com.example.ui

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class IntervalCueHelper(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        mgr?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private var toneGenerator: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
    }.getOrNull()

    fun playStepTransitionCue(soundEnabled: Boolean) {
        vibratePulse(longArrayOf(0, 90, 60, 120))
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 180) }
        }
    }

    fun playLapTapCue(soundEnabled: Boolean) {
        vibratePulse(longArrayOf(0, 55))
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 100) }
        }
    }

    fun playCompleteCue(soundEnabled: Boolean) {
        vibratePulse(longArrayOf(0, 120, 70, 120, 70, 200))
        if (soundEnabled) {
            runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 260) }
        }
    }

    private fun vibratePulse(timings: LongArray) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        runCatching {
            vib.vibrate(VibrationEffect.createWaveform(timings, -1))
        }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
