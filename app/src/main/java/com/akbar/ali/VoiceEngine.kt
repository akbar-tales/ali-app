package com.akbar.ali

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Ali / Rabiya ki awaaz (TTS).
 * Ali = larke/mard ki awaaz, Rabiya = larki ki awaaz (unchi pitch).
 * Urdu awaaz ho to Urdu, warna Hindi — alfaz saaf, dheemi raftaar.
 */
class VoiceEngine(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var ready = false

    /** true = Rabiya (girl), false = Ali (boy) */
    var isRabiya: Boolean = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ready = true
            applyVoice()
        }
    }

    private fun applyVoice() {
        val engine = tts ?: return
        // Pehle Urdu, phir Hindi — jo phone me ho
        val urdu = Locale("ur", "PK")
        val hindi = Locale("hi", "IN")
        engine.language = when {
            engine.isLanguageAvailable(urdu) >= TextToSpeech.LANG_AVAILABLE -> urdu
            engine.isLanguageAvailable(hindi) >= TextToSpeech.LANG_AVAILABLE -> hindi
            else -> Locale.getDefault()
        }
        engine.setSpeechRate(0.92f) // saaf, dheemi boli
        engine.setPitch(if (isRabiya) 1.35f else 1.0f)
    }

    fun setPersona(rabiya: Boolean) {
        isRabiya = rabiya
        if (ready) applyVoice()
    }

    fun speak(text: String) {
        if (!ready) return
        applyVoice()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ali-${System.currentTimeMillis()}")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
