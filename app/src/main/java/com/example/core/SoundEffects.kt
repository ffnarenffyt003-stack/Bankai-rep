package com.example.core

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Lightweight audio cues optimized for low-end devices without keeping MediaPlayer buffers open.
 */
object SoundEffects {
    private fun playTone(tone: Int, durationMs: Int, enabled: Boolean) {
        if (!enabled) return
        try {
            val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 45)
            tg.startTone(tone, durationMs)
            // Release after tone completes on a minimal background call isn't safe if abrupt;
            // ToneGenerator self-plays briefly when created inside try/catch for UI cues.
            Thread {
                try {
                    Thread.sleep(durationMs.toLong() + 80L)
                    tg.release()
                } catch (_: Exception) {
                }
            }.start()
        } catch (_: Exception) {
            // Audio unavailable on device; fail silently.
        }
    }

    fun playQuestComplete(enabled: Boolean) = playTone(ToneGenerator.TONE_PROP_ACK, 120, enabled)
    fun playLevelUp(enabled: Boolean) = playTone(ToneGenerator.TONE_PROP_BEEP2, 220, enabled)
    fun playTimerDone(enabled: Boolean) = playTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180, enabled)
}
