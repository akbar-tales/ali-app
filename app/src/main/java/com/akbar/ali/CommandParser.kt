package com.akbar.ali

/**
 * Roman Urdu hukum samajhne wala parser.
 * Akbar jaise bolta hai waisa samjhta hai: "whatsapp kholo", "send dabao",
 * "likho salaam", "neeche karo", "torch jalao", "timer lagao paanch minute".
 */
sealed class AliCommand {
    data class OpenApp(val appName: String) : AliCommand()
    data class TapText(val text: String) : AliCommand()
    data class TypeText(val text: String) : AliCommand()
    data class Scroll(val down: Boolean) : AliCommand()
    data class WhatsAppMessage(val number: String?, val message: String?) : AliCommand()
    data class Call(val number: String) : AliCommand()
    data class Torch(val on: Boolean) : AliCommand()
    data class Timer(val minutes: Int) : AliCommand()
    object GoBack : AliCommand()
    object GoHome : AliCommand()
    object ReadScreen : AliCommand()
    object SwitchToAli : AliCommand()
    object SwitchToRabiya : AliCommand()
    object Stop : AliCommand()
    object Paheli : AliCommand()
    object Joke : AliCommand()
    object Gaana : AliCommand()
    object Coding : AliCommand()
    data class Seekho(val text: String) : AliCommand()
    data class Unknown(val raw: String) : AliCommand()
}

object CommandParser {

    private val numberWords = mapOf(
        "ek" to 1, "do" to 2, "teen" to 3, "char" to 4, "chaar" to 4,
        "paanch" to 5, "panch" to 5, "chhe" to 6, "saat" to 7, "aath" to 8,
        "nau" to 9, "das" to 10, "pandrah" to 15, "bees" to 20, "tees" to 30
    )

    // Urdu (ur-PK) awaaz pehchan Urdu script me likhti hai, Roman me nahi.
    // Is liye pehle Urdu/Devanagari alfaaz ko Roman me badlo, warna har
    // bola hua hukum "samajh nahi aya" ban jata hai.
    private val scriptWords = listOf(
        "واٹس ایپ" to "whatsapp", "व्हाट्सएप" to "whatsapp", "व्हाट्स एप" to "whatsapp",
        "یوٹیوب" to "youtube", "यूट्यूब" to "youtube",
        "فیس بک" to "facebook", "फेसबुक" to "facebook",
        "انسٹاگرام" to "instagram", "इंस्टाग्राम" to "instagram",
        "ٹک ٹاک" to "tiktok", "टिकटॉक" to "tiktok",
        "کیپ کٹ" to "capcut", "कैपकट" to "capcut",
        "کروم" to "chrome", "क्रोम" to "chrome",
        "گیلری" to "gallery", "गैलरी" to "gallery",
        "سیٹنگز" to "settings", "सेटिंग्स" to "settings", "सेटिंग" to "settings",
        "کیمرہ" to "camera", "कैमरा" to "camera",
        "ٹارچ" to "torch", "टॉर्च" to "torch", "बत्ती" to "torch", "بتی" to "torch",
        "جلاؤ" to "jalao", "जलाओ" to "jalao", "چلاؤ" to "kholo", "चलाओ" to "kholo",
        "کھولو" to "kholo", "खोलो" to "kholo", "کھول دو" to "kholo", "खोल दो" to "kholo",
        "بند کرو" to "band karo", "बंद करो" to "band karo", "بند" to "band", "बंद" to "band",
        "بجھاؤ" to "bujao", "बुझाओ" to "bujao",
        "کال" to "call", "कॉल" to "call",
        "پیغام" to "message", "میسج" to "message", "मैसेज" to "message", "संदेश" to "message",
        "بھیجو" to "bhejo", "भेजो" to "bhejo",
        "لکھو" to "likho", "लिखो" to "likho",
        "نیچے" to "neeche", "नीचे" to "neeche", "اوپر" to "upar", "ऊपर" to "upar",
        "واپس" to "wapas", "वापस" to "wapas",
        "اسکرین" to "screen", "स्क्रीन" to "screen",
        "دیکھو" to "dekho", "देखो" to "dekho", "پڑھو" to "parho", "पढ़ो" to "parho",
        "بتاؤ" to "batao", "बताओ" to "batao",
        "پہیلی" to "paheli", "पहेली" to "paheli",
        "لطیفہ" to "latifa", "चुटकुला" to "latifa", "ہنساؤ" to "hasao", "हंसाओ" to "hasao",
        "گانا" to "gaana", "गाना" to "gaana", "نعت" to "naat", "नात" to "naat",
        "کوڈنگ" to "coding", "कोडिंग" to "coding", "کوڈ لکھو" to "code likho",
        "سیکھو" to "seekho", "सीखो" to "seekho", "یاد رکھو" to "yaad rakho", "याद रखो" to "yaad rakho",
        "ربیعہ" to "rabiya", "रबिया" to "rabiya", "علی" to "ali", "अली" to "ali",
        "بلاؤ" to "bulao", "बुलाओ" to "bulao", "بات" to "baat", "बात" to "baat",
        "دباؤ" to "dabao", "दबाओ" to "dabao",
        "ٹائمر" to "timer", "टाइमर" to "timer", "الارم" to "alarm", "अलार्म" to "alarm",
        "رک جاؤ" to "ruk jao", "रुक जाओ" to "ruk jao", "سو جاؤ" to "so jao", "सो जाओ" to "so jao",
        "ٹھیک ہے نا" to "theek hai na", "ठीक है ना" to "theek hai na",
        "ذرا" to "zara", "ज़रा" to "zara", "بھائی" to "bhai", "भाई" to "bhai",
        "پانچ" to "paanch", "पांच" to "paanch", "دس" to "das", "दस" to "das",
        "ایک" to "ek", "एक" to "ek", "دو" to "do", "दो" to "do",
        "تین" to "teen", "तीन" to "teen", "چار" to "chaar", "चार" to "chaar"
    )

    private fun clean(raw: String): String {
        var s = raw.lowercase()
        for ((from, to) in scriptWords) s = s.replace(from, to)
        return s
            .replace(Regex("[.,!?]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            // aam spelling farq
            .replace("watsap", "whatsapp").replace("whats app", "whatsapp")
            .replace("kol do", "kholo").replace("khol do", "kholo")
            .replace("kro", "karo").replace("msg", "message")
            .replace("zara ", "").replace("please ", "").replace("bhai ", "")
            .replace("theek hai na", "").replace("na ", " ")
            .replace("batti", "torch").replace("light", "torch")
            .replace("chalao", "kholo").replace("on karo", "jalao")
    }

    fun parse(rawInput: String): AliCommand {
        val s = clean(rawInput)
        if (s.isEmpty()) return AliCommand.Unknown(rawInput)

        // Kirdaar badlo
        if (s.contains("rabiya") && (s.contains("bulao") || s.contains("baat"))) return AliCommand.SwitchToRabiya
        if (s.contains("ali") && (s.contains("bulao") || s.contains("baat"))) return AliCommand.SwitchToAli

        if (s.startsWith("seekho ") || s.startsWith("yaad rakho ")) return AliCommand.Seekho(s.substringAfter(" ").trim())
        if (s.contains("coding") || s.contains("code likho")) return AliCommand.Coding
        // Zoya andaaz: paheli, joke, gaana
        if (s.contains("paheli")) return AliCommand.Paheli
        if (s.contains("joke") || s.contains("hasao") || s.contains("latifa")) return AliCommand.Joke
        if (s.contains("gaana") || s.contains("gana") || s.contains("naat")) return AliCommand.Gaana

        // Ruko
        if (s == "band karo" || s == "so jao" || s == "ruk jao") return AliCommand.Stop

        // Screen dekho / parho
        if (s.contains("screen") && (s.contains("dekho") || s.contains("parho") || s.contains("batao")))
            return AliCommand.ReadScreen

        // Torch
        if (s.contains("torch") || s.contains("batti")) {
            return AliCommand.Torch(on = !(s.contains("band") || s.contains("buja") || s.contains("off")))
        }

        // Timer
        if (s.contains("timer") || s.contains("alarm")) {
            val mins = Regex("(\\d+)").find(s)?.groupValues?.get(1)?.toIntOrNull()
                ?: numberWords.entries.firstOrNull { s.contains(it.key) }?.value
                ?: 5
            return AliCommand.Timer(mins)
        }

        // Call
        if (s.contains("call")) {
            val number = Regex("[0-9+]{7,}").find(s.replace(" ", ""))?.value
            if (number != null) return AliCommand.Call(number)
        }

        // WhatsApp message: "whatsapp par message bhejo 0300... salaam"
        if (s.contains("whatsapp") && s.contains("message")) {
            val number = Regex("[0-9+]{7,}").find(s.replace(" ", ""))?.value
            val msg = s.substringAfter("bhejo", "").trim()
                .replace(Regex("[0-9+]{7,}"), "").trim()
                .ifEmpty { null }
            return AliCommand.WhatsAppMessage(number, msg)
        }

        // App ka naam aye to khol do, jaise bhi bolo
        for (app in listOf("whatsapp","youtube","facebook","instagram","tiktok","capcut","chrome","gallery","settings","camera")) {
            if (s.contains(app) && !s.contains("message")) return AliCommand.OpenApp(app)
        }
        // Likhna: "likho <baat>"
        if (s.startsWith("likho ") || s.startsWith("type karo ")) {
            val text = s.removePrefix("likho ").removePrefix("type karo ").trim()
            if (text.isNotEmpty()) return AliCommand.TypeText(text)
        }

        // Scroll
        if (s.contains("neeche") || s.contains("scroll down")) return AliCommand.Scroll(down = true)
        if (s.contains("upar") || s.contains("scroll up")) return AliCommand.Scroll(down = false)

        // Wapas / Home
        if (s.contains("wapas") || s.contains("back")) return AliCommand.GoBack
        if (s.contains("home")) return AliCommand.GoHome

        // Dabana: "<lafz> dabao" / "<lafz> par click karo"
        Regex("^(.+?) (dabao|par click karo|click karo)$").find(s)?.let {
            val target = it.groupValues[1].trim()
            if (target.isNotEmpty()) return AliCommand.TapText(target)
        }

        // App kholna: "<app> kholo"
        Regex("^(.+?) kholo$").find(s)?.let {
            val app = it.groupValues[1].trim()
            if (app.isNotEmpty()) return AliCommand.OpenApp(app)
        }

        return AliCommand.Unknown(rawInput)
    }
}
