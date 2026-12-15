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
        engine.setSpeechRate(0.85f) // saaf, dheemi boli
        engine.setPitch(if (isRabiya) 1.35f else 1.0f)
    }

    fun setPersona(rabiya: Boolean) {
        isRabiya = rabiya
        if (ready) applyVoice()
    }

    // Roman Urdu ko Urdu haroof me badlo taake alfaz aur naam saaf bole jayen
    private val urduWords = mapOf(
        "assalam-o-alaikum" to "السلام علیکم", "akbar" to "اکبر", "boss" to "باس",
        "ali" to "علی", "rabiya" to "رابعہ", "main" to "میں", "hun" to "ہوں",
        "hukum" to "حکم", "do" to "دو", "sab" to "سب", "kaam" to "کام",
        "kar" to "کر", "dunga" to "دوں گا", "dungi" to "دوں گی",
        "paheli" to "پہیلی", "suno" to "سنو", "joke" to "لطیفہ",
        "whatsapp" to "واٹس ایپ", "youtube" to "یوٹیوب", "torch" to "ٹارچ",
        "screen" to "اسکرین", "dekho" to "دیکھو", "kholo" to "کھولو",
        "khol" to "کھول", "diya" to "دیا", "gaana" to "گانا", "naat" to "نعت",
        "bolo" to "بولو", "chala" to "چلا", "ho" to "ہو", "gaya" to "گیا",
        "maaf" to "معاف", "karna" to "کرنا", "samajh" to "سمجھ", "nahi" to "نہیں",
        "aaya" to "آیا", "aise" to "ایسے", "send" to "سینڈ", "dabao" to "دباؤ",
        "ya" to "یا", "jalao" to "جلاؤ", "pehle" to "پہلے", "me" to "میں",
        "ko" to "کو", "on" to "آن", "karo" to "کرو", "ijazat" to "اجازت",
        "wala" to "والا", "button" to "بٹن", "likh" to "لکھ", "likho" to "لکھو",
        "salaam" to "سلام", "neeche" to "نیچے", "upar" to "اوپر", "wapas" to "واپس",
        "aa" to "آ", "home" to "ہوم", "par" to "پر", "timer" to "ٹائمر",
        "pura" to "پورا", "maza" to "مزہ", "woh" to "وہ", "kya" to "کیا",
        "hai" to "ہے", "jis" to "جس", "ke" to "کے", "paon" to "پاؤں",
        "phir" to "پھر", "bhi" to "بھی", "chalta" to "چلتا", "rehta" to "رہتا",
        "haath" to "ہاتھ", "pakad" to "پکڑ", "leta" to "لیتا", "jawab" to "جواب",
        "ghadi" to "گھڑی", "waqt" to "وقت", "leti" to "لیتی", "ha" to "ہا"
    )

    private fun toUrduScript(text: String): String =
        text.split(" ").joinToString(" ") { word ->
            val clean = word.lowercase().trim('.', ',', '!', '?')
            val urdu = urduWords[clean]
            if (urdu != null) urdu + word.takeLastWhile { it in ".,!?" } else word
        }

    fun speak(text: String) {
        if (!ready) return
        applyVoice()
        tts?.speak(toUrduScript(text), TextToSpeech.QUEUE_FLUSH, null, "ali-${System.currentTimeMillis()}")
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
