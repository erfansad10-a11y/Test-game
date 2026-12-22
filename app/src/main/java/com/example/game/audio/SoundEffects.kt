package com.example.game.audio

import android.media.AudioManager
import android.media.ToneGenerator
import com.example.game.engine.GameEngine

/**
 * Lightweight procedural sound cues via ToneGenerator so the game has tactile audio
 * offline without requiring external MP3 assets or permissions.
 */
class SoundEffects {
    private var generator: ToneGenerator? = null

    init {
        runCatching {
            generator = ToneGenerator(AudioManager.STREAM_MUSIC, 38)
        }
    }

    fun play(event: GameEngine.EngineEvent, enabled: Boolean) {
        if (!enabled) return
        val g = generator ?: return
        runCatching {
            when (event) {
                GameEngine.EngineEvent.ABILITY_CAST -> g.startTone(ToneGenerator.TONE_PROP_BEEP2, 90)
                GameEngine.EngineEvent.WAVE_VICTORY -> g.startTone(ToneGenerator.TONE_PROP_ACK, 160)
                GameEngine.EngineEvent.BOSS_SPAWN -> g.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180)
                GameEngine.EngineEvent.UPGRADE -> g.startTone(ToneGenerator.TONE_PROP_BEEP, 75)
                GameEngine.EngineEvent.GOLD_GAIN -> g.startTone(ToneGenerator.TONE_PROP_BEEP, 55)
                GameEngine.EngineEvent.DEFEAT -> g.startTone(ToneGenerator.TONE_CDMA_SOFT_ERROR_LITE, 220)
                else -> Unit // keep rapid arrow/hit ticks silent to avoid clipping
            }
        }
    }

    fun release() {
        runCatching { generator?.release() }
        generator = null
    }
}
