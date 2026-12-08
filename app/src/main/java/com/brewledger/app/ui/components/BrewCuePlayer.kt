package com.brewledger.app.ui.components

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class BrewCuePlayer(private val context: Context) {

    fun playPrePourCue() {
        vibrate(durationMs = 70L, amplitude = 110)
        playTone(ToneGenerator.TONE_PROP_BEEP, durationMs = 110)
    }

    fun playPourStartCue() {
        vibrate(durationMs = 150L, amplitude = 190)
        playTone(ToneGenerator.TONE_PROP_ACK, durationMs = 160)
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            }
        }
    }

    private fun playTone(toneType: Int, durationMs: Int) {
        runCatching {
            val generator = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            generator.startTone(toneType, durationMs)
        }
    }
}
