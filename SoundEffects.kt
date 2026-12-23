package com.example.util

import android.media.AudioManager
import android.media.ToneGenerator

class SoundEffects {
    private var toneGenerator: ToneGenerator? = null

    init {
        runCatching {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 42)
        }
    }

    fun playCoin(enabled: Boolean) = playTone(enabled, ToneGenerator.TONE_PROP_ACK, 38)
    fun playLaneShift(enabled: Boolean) = playTone(enabled, ToneGenerator.TONE_PROP_BEEP, 22)
    fun playBoost(enabled: Boolean) = playTone(enabled, ToneGenerator.TONE_SUP_PIP, 140)
    fun playPowerUp(enabled: Boolean) = playTone(enabled, ToneGenerator.TONE_PROP_BEEP2, 95)
    fun playStumble(enabled: Boolean) = playTone(enabled, ToneGenerator.TONE_SUP_ERROR, 110)
    fun playCaught(enabled: Boolean) = playTone(enabled, ToneGenerator.TONE_CDMA_SOFT_ERROR_LITE, 260)
    fun playPurchase(enabled: Boolean) = playTone(enabled, ToneGenerator.TONE_PROP_PROMPT, 120)

    private fun playTone(enabled: Boolean, toneType: Int, durationMs: Int) {
        if (!enabled) return
        runCatching {
            toneGenerator?.startTone(toneType, durationMs)
        }
    }

    fun release() {
        runCatching {
            toneGenerator?.release()
            toneGenerator = null
        }
    }
}
