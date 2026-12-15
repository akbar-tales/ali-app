package com.akbar.ali

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.media.MediaPlayer
import android.os.Bundle
import android.provider.Settings
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.net.URLEncoder

/**
 * Ali — Akbar ka voice assistant.
 * Bara gola button dabao, bolo, Ali/Rabiya hukum par kaam karega.
 * Ijazat: mic (sunna), accessibility (screen dekhna/dabana), screen capture (tasveer).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var voice: VoiceEngine
    private lateinit var statusText: TextView
    private lateinit var titleText: TextView
    private var recognizer: SpeechRecognizer? = null
    private var listening = false
    private var torchOn = false
    private val handler = Handler(Looper.getMainLooper())

    companion object {
        private const val REQ_MIC = 101
        private const val REQ_CALL = 102
        private const val REQ_SCREEN = 103
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        voice = VoiceEngine(this)
        statusText = findViewById(R.id.statusText)
        titleText = findViewById(R.id.titleText)

        findViewById<Button>(R.id.micButton).setOnClickListener { startListening() }
        findViewById<Button>(R.id.aliButton).setOnClickListener { switchPersona(rabiya = false) }
        findViewById<Button>(R.id.rabiyaButton).setOnClickListener { switchPersona(rabiya = true) }
        findViewById<Button>(R.id.permissionsButton).setOnClickListener { requestPermissionsFlow() }
        // Bara STOP: sab foran band
        findViewById<Button>(R.id.stopButton).setOnClickListener {
            voice.stop(); recognizer?.cancel(); recognizer?.stopListening()
            stopService(Intent(this, FloatingService::class.java))
            statusText.text = "Ruk gaya Boss. Jab chaho phir hukum do."
        }
        // Gemini key: sirf is phone me mehfooz, kahin nahi jati
        val prefs = getSharedPreferences("ali_memory", MODE_PRIVATE)
        val keyInput = findViewById<EditText>(R.id.geminiKeyInput)
        keyInput.setText(prefs.getString("gemini_key", ""))
        keyInput.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) prefs.edit().putString("gemini_key", keyInput.text.toString().trim()).apply()
        }

        // Pehli dafa mic ki ijazat mango
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.RECORD_AUDIO), REQ_MIC
            )
        }
        val commandInput = findViewById<EditText>(R.id.commandInput)
        findViewById<Button>(R.id.sendButton).setOnClickListener {
            val text = commandInput.text.toString().trim()
            if (text.isNotEmpty()) { statusText.text = "Tum ne likha: $text"; execute(CommandParser.parse(text)); commandInput.text.clear() }
        }
        handler.postDelayed({ playClip(R.raw.ali_salam) }, 800)
        // Kaam ke waqt chota gola: overlay ijazat ho to shuru karo
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, FloatingService::class.java))
        } else {
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } catch (e: Exception) { }
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        voice.shutdown()
        super.onDestroy()
    }

    // ---------- Kirdaar: Ali (boy) / Rabiya (girl) ----------
    private fun switchPersona(rabiya: Boolean) {
        voice.setPersona(rabiya)
        titleText.text = if (rabiya) "RABIYA" else "ALI"
        val greeting = getString(if (rabiya) R.string.greeting_rabiya else R.string.greeting_ali)
        statusText.text = greeting
        playClip(if (rabiya) R.raw.rabiya_salam else R.raw.ali_salam)
    }

    // Asli Muse kahani wali awaaz ke clip
    private fun playClip(resId: Int) {
        try {
            val mp = MediaPlayer.create(this, resId)
            mp?.setOnCompletionListener { it.release() }
            mp?.start()
        } catch (e: Exception) { }
    }

    private fun say(text: String) {
        statusText.text = text
        voice.speak(text)
    }

    // ---------- Ijazat (permissions) ----------
    private fun requestPermissionsFlow() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.RECORD_AUDIO), REQ_MIC
            )
            return
        }
        if (!AliAccessibilityService.isRunning()) {
            say("Akbar, Accessibility me Ali ko On karo, phir screen dekh kar kaam karunga.")
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            return
        }
        say("Sab ijazat mil gayi hai Akbar. Hukum do.")
    }

    // ---------- Awaaz sunna (Urdu) ----------
    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            say("Akbar, is phone me awaaz pehchan nahi hai.")
            return
        }
        if (listening) return
        listening = true
        say(if (voice.isRabiya) getString(R.string.sun_rahi) else getString(R.string.sun_raha))

        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK") // Urdu pehchan
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                listening = false
                val heard = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                if (heard.isNullOrBlank()) {
                    say("Maaf karna Akbar, samajh nahi aaya. Phir se kaho.")
                } else {
                    statusText.text = "Tum ne kaha: $heard"
                    execute(CommandParser.parse(heard))
                }
            }

            override fun onError(error: Int) {
                listening = false
                say("Maaf karna Akbar, awaaz saaf nahi aayi. Phir se bolo.")
            }

            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        recognizer?.startListening(intent)
    }

    // ---------- Hukum chalana ----------
    private fun execute(command: AliCommand) {
        val a11y = AliAccessibilityService.instance
        when (command) {
            is AliCommand.SwitchToAli -> switchPersona(rabiya = false)
            is AliCommand.SwitchToRabiya -> switchPersona(rabiya = true)
            is AliCommand.Stop -> {
                voice.stop()
                recognizer?.stopListening()
                say("Theek hai Akbar, ruk gaya.")
            }
            is AliCommand.OpenApp -> openAppByName(command.appName)
            is AliCommand.TapText -> {
                if (a11y == null) needAccessibility()
                else if (a11y.tapByText(command.text)) say("Ho gaya Akbar, ${command.text} daba diya.")
                else say("Akbar, screen par ${command.text} nahi mila. Sahi lafz bolo.")
            }
            is AliCommand.TypeText -> {
                if (a11y == null) needAccessibility()
                else if (a11y.typeText(command.text)) say("Likh diya Akbar.")
                else say("Akbar, likhne ki jagah nahi mili. Pehle wahan dabao jahan likhna hai.")
            }
            is AliCommand.Scroll -> {
                if (a11y == null) needAccessibility()
                else {
                    a11y.scroll(command.down)
                    say(if (command.down) "Neeche kar diya." else "Upar kar diya.")
                }
            }
            is AliCommand.GoBack -> { a11y?.goBack(); say("Wapas aa gaya.") }
            is AliCommand.GoHome -> { a11y?.goHome(); say("Home par aa gaya.") }
            is AliCommand.WhatsAppMessage -> confirmDanger("WhatsApp message bhejun?") { sendWhatsApp(command.number, command.message) }
            is AliCommand.Call -> confirmDanger("Call karun?") { makeCall(command.number) }
            is AliCommand.Torch -> setTorch(command.on)
            is AliCommand.Timer -> setTimer(command.minutes)
            is AliCommand.ReadScreen -> readScreen()
            is AliCommand.Seekho -> {
                val prefs = getSharedPreferences("ali_memory", MODE_PRIVATE)
                val old = prefs.getString("seekha_hua", "") ?: ""
                prefs.edit().putString("seekha_hua", (old + "\n" + command.text).trim()).apply()
                say("Seekh liya Boss, yaad rakh liya hai.")
            }
            is AliCommand.Coding -> {
                try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.programiz.com/python-programming/online-compiler/"))) } catch (e: Exception) { }
                say("Boss, coding ki jagah khol di. Bara code chahiye to Muse chat me bolo, wahan likh dunga.")
            }
            is AliCommand.Paheli -> say("Boss, paheli suno. Woh kya hai jis ke paon nahi, phir bhi chalta rehta hai, haath nahi phir bhi sab pakad leta hai? Jawab hai ghadi, waqt ko pakad leti hai. Ha ha ha! Maza aaya Boss?")
            is AliCommand.Joke -> say("Boss, suno. Teacher ne poocha, sab se tez kya hai? Bachay ne kaha, bijli ka bill, aata hai aur hosh uda deta hai. Ha ha ha!")
            is AliCommand.Gaana -> { openAppByName("youtube"); say("Boss, YouTube khol diya. Gaana ya naat bolo, chala dunga.") }
            is AliCommand.Unknown -> say(
                "Maaf karna Akbar, samajh nahi aaya. Aise bolo: WhatsApp kholo, Send dabao, ya Torch jalao."
            )
        }
    }

    // Khatarnaak kaam se pehle Boss ki haan
    private fun confirmDanger(question: String, action: () -> Unit) {
        say("Boss, $question Haan kaho to karun.")
        android.app.AlertDialog.Builder(this)
            .setTitle("Boss, ijazat do")
            .setMessage(question)
            .setPositiveButton("Haan, karo") { _, _ -> action() }
            .setNegativeButton("Nahi") { _, _ -> say("Theek hai Boss, nahi kiya.") }
            .show()
    }

    private fun needAccessibility() {
        say("Akbar, pehle Accessibility me Ali ko On karo. Ijazat wala button dabao.")
    }

    // ---------- App kholna naam se ----------
    private fun openAppByName(name: String) {
        val known = mapOf(
            "whatsapp" to "com.whatsapp",
            "youtube" to "com.google.android.youtube",
            "facebook" to "com.facebook.katana",
            "instagram" to "com.instagram.android",
            "tiktok" to "com.zhiliaoapp.musically",
            "capcut" to "com.lemon.lvoverseas",
            "chrome" to "com.android.chrome",
            "gmail" to "com.google.android.gm",
            "maps" to "com.google.android.apps.maps",
            "camera" to null,
            "gallery" to null,
            "settings" to null
        )
        when (name) {
            "camera" -> {
                startActivity(Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE))
                say("Camera khol diya Akbar."); return
            }
            "settings" -> {
                startActivity(Intent(Settings.ACTION_SETTINGS))
                say("Settings khol di Akbar."); return
            }
            "gallery" -> {
                startActivity(
                    Intent(Intent.ACTION_VIEW).setType("image/*")
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                say("Gallery khol di Akbar."); return
            }
        }
        val pkg = known[name]
        val launch = if (pkg != null) packageManager.getLaunchIntentForPackage(pkg) else null
        if (launch != null) {
            startActivity(launch)
            say("$name khol diya Akbar.")
            return
        }
        // Naam se dhoondo (phone ki apps me)
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(main, 0)
        val match = apps.firstOrNull {
            it.loadLabel(packageManager).toString().lowercase().contains(name)
        }
        if (match != null) {
            val intent = packageManager.getLaunchIntentForPackage(match.activityInfo.packageName)
            if (intent != null) {
                startActivity(intent)
                say("${match.loadLabel(packageManager)} khol diya Akbar.")
                return
            }
        }
        say("Akbar, $name wali app nahi mili. Play Store par dikha deta hun.")
        openUrl("https://play.google.com/store/search?q=" + URLEncoder.encode(name, "UTF-8") + "&c=apps")
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Link nahi khula", Toast.LENGTH_SHORT).show()
        }
    }

    // ---------- WhatsApp / Call ----------
    private fun sendWhatsApp(number: String?, message: String?) {
        if (number.isNullOrBlank()) {
            say("Akbar, number batao. Aise bolo: WhatsApp par message bhejo, phir number, phir baat.")
            openAppByName("whatsapp")
            return
        }
        val digits = number.filter { it.isDigit() }
        val intl = if (digits.startsWith("0")) "92" + digits.drop(1) else digits
        val text = URLEncoder.encode(message ?: "", "UTF-8")
        openUrl("https://wa.me/$intl?text=$text")
        say("Akbar, WhatsApp khol diya, message likha hua hai. Send ka button tum dabao.")
    }

    private fun makeCall(number: String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), REQ_CALL)
            // Ijazat mile ya na mile, dialer khol do taake kaam na ruke
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
            return
        }
        startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$number")))
        say("Call mila raha hun Akbar.")
    }

    // ---------- Torch / Timer ----------
    private fun setTorch(on: Boolean) {
        try {
            val cameraManager = getSystemService(CameraManager::class.java)
            val cameraId = cameraManager.cameraIdList.firstOrNull {
                cameraManager.getCameraCharacteristics(it)
                    .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (cameraId == null) {
                say("Akbar, is phone me torch nahi mili.")
                return
            }
            cameraManager.setTorchMode(cameraId, on)
            torchOn = on
            say(if (on) "Torch jala di Akbar." else "Torch band kar di Akbar.")
        } catch (e: Exception) {
            say("Akbar, torch nahi chali. Camera ki ijazat check karo.")
        }
    }

    private fun setTimer(minutes: Int) {
        val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
            putExtra(AlarmClock.EXTRA_LENGTH, minutes * 60)
            putExtra(AlarmClock.EXTRA_MESSAGE, "Ali timer")
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
        }
        try {
            startActivity(intent)
            say("$minutes minute ka timer laga diya Akbar.")
        } catch (e: ActivityNotFoundException) {
            // Ghari wali app na ho to andar hi gin lo
            say("$minutes minute ka timer laga diya Akbar.")
            handler.postDelayed({
                voice.speak("Akbar, timer pura ho gaya.")
            }, minutes * 60_000L)
        }
    }

    // ---------- Screen dekhna ----------
    private fun readScreen() {
        val a11yText = AliAccessibilityService.instance?.readScreenText().orEmpty()
        if (a11yText.isNotBlank()) {
            say("Screen par ye likha hai: " + a11yText.take(500))
            return
        }
        // Accessibility se na mile to tasveer + OCR (user ki ijazat se)
        say("Akbar, screen ki tasveer ki ijazat do, phir parh kar sunata hun.")
        val manager = getSystemService(MediaProjectionManager::class.java)
        @Suppress("DEPRECATION")
        startActivityForResult(manager.createScreenCaptureIntent(), REQ_SCREEN)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_SCREEN) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                val service = Intent(this, ScreenCaptureService::class.java).apply {
                    putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
                    putExtra(ScreenCaptureService.EXTRA_DATA, data)
                }
                ContextCompat.startForegroundService(this, service)
                handler.postDelayed({
                    val text = ScreenCaptureService.lastOcrText
                    if (text.isNotBlank()) say("Screen par ye likha hai: " + text.take(500))
                    else say("Akbar, screen par kuch parha nahi gaya.")
                }, 2500)
            } else {
                say("Theek hai Akbar, screen nahi dekhi.")
            }
        }
    }
}
