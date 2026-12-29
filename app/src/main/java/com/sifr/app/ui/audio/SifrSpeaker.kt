package com.sifr.app.ui.audio

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

enum class SpeakerState { Loading, Ready, Unavailable }

/**
 * Joue d'abord le son enregistré hors ligne. S'il n'existe pas (ou échoue),
 * utilise la voix arabe du téléphone (TTS) comme repli.
 */
class SifrSpeaker(context: Context) {
    private val appContext = context.applicationContext
    var state by mutableStateOf(SpeakerState.Loading)
        private set
    private var tts: TextToSpeech? = null
    private var player: MediaPlayer? = null
    private var rate = 0.85f
    private var started = false

    fun start() {
        if (started) return
        started = true
        state = SpeakerState.Loading
        var engine: TextToSpeech? = null
        engine = TextToSpeech(appContext) { status ->
            val current = engine
            if (status == TextToSpeech.SUCCESS && current != null) {
                val result = current.setLanguage(Locale("ar"))
                current.setSpeechRate(rate)
                if (result == TextToSpeech.LANG_MISSING_DATA ||
                    result == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    state = SpeakerState.Unavailable
                } else {
                    tts = current
                    state = SpeakerState.Ready
                }
            } else {
                state = SpeakerState.Unavailable
            }
        }
    }

    fun retry() {
        shutdown()
        start()
    }

    fun setRate(value: Float) {
        rate = value
        try {
            tts?.setSpeechRate(value)
        } catch (_: Exception) {
        }
    }

    fun canPlay(clip: Int?): Boolean = clip != null || state == SpeakerState.Ready

    fun playOrSpeak(clip: Int?, text: String) {
        stop()
        if (playClip(clip)) return
        if (state == SpeakerState.Ready) {
            try {
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sifr")
            } catch (_: Exception) {
            }
        }
    }

    private fun playClip(clip: Int?): Boolean {
        if (clip == null) return false
        return try {
            val mp = MediaPlayer.create(appContext, clip) ?: return false
            mp.setOnCompletionListener { completed ->
                if (player === completed) player = null
                completed.release()
            }
            mp.start()
            player = mp
            true
        } catch (_: Exception) {
            releasePlayer()
            false
        }
    }

    fun stop() {
        try {
            player?.stop()
        } catch (_: Exception) {
        }
        releasePlayer()
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    private fun releasePlayer() {
        try {
            player?.release()
        } catch (_: Exception) {
        }
        player = null
    }

    fun shutdown() {
        stop()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        started = false
        state = SpeakerState.Loading
    }
}

@Composable
fun rememberSifrSpeaker(voiceEnabled: Boolean, speechRate: Float): SifrSpeaker {
    val context = LocalContext.current
    val speaker = remember { SifrSpeaker(context) }
    DisposableEffect(Unit) {
        onDispose { speaker.shutdown() }
    }
    LaunchedEffect(voiceEnabled) {
        if (voiceEnabled) speaker.start() else speaker.shutdown()
    }
    LaunchedEffect(speechRate) {
        speaker.setRate(speechRate)
    }
    return speaker
}
