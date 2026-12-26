package com.multiapp.einmaleins

import android.content.Context
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

/** Macht aus einer geschriebenen Aufgabe einen Satz zum Vorlesen. */
object Speech {
    private val UNITS = listOf(
        "cm" to "Zentimeter", "dm" to "Dezimeter", "mm" to "Millimeter", "km" to "Kilometer", "m" to "Meter",
        "kg" to "Kilogramm", "dag" to "Dekagramm", "g" to "Gramm", "t" to "Tonnen", "c" to "Cent",
    ).map { (short, long) -> Regex("""(?<![\p{L}\d])$short(?![\p{L}\d])""") to long }
    private val PARTS = mapOf(2 to "Halbe", 3 to "Drittel", 4 to "Viertel", 5 to "Fünftel", 6 to "Sechstel", 7 to "Siebtel", 8 to "Achtel", 9 to "Neuntel", 10 to "Zehntel", 12 to "Zwölftel",
        14 to "Vierzehntel", 15 to "Fünfzehntel", 16 to "Sechzehntel", 18 to "Achtzehntel", 20 to "Zwanzigstel")
    private val SIGNS = listOf("<", "=", ">")

    private val THOUSANDS = Regex("""(?<=\d)[\u00A0\u202F ](?=\d{3}(?!\d))""")
    private val ROMAN = Regex("""\b[IVXLCDM]+\b""")
    private val FRACTION = Regex("""(\d+)/(\d+)""")
    private val TIME = Regex("""\b(\d{1,2}):(\d{2})\b( Uhr)?""")
    private val COMPARE = Regex("""^(.+?) {2}\? {2}(.+)$""")
    private val BLANK = Regex("""(?<!\S)\?(?!\S)""")

    /** Frage und Antworten zum Antippen. */
    fun question(task: Task): String {
        val written = plain(task.question)
        COMPARE.find(written)?.let { (_, left, right) ->
            return "Vergleiche: ${say(left, task.op)} und ${say(right, task.op)}. Kleiner, gleich oder größer?"
        }
        val spoken = words(written, task.op)
        val sentence = when {
            BLANK.containsMatchIn(written) -> blank(spoken)
            written.none { it.isLetter() } -> "Wie viel ist $spoken?"
            else -> spoken
        }
        val choices = task.choices.orEmpty().map { say(it, task.op) }
        if (choices.isEmpty() || choices == SIGNS || choices.all { it.lowercase() in sentence }) return sentence
        // Zwischen buchstabierten Zahlen hört man ein Komma nicht heraus.
        if (task.op == Op.ROMAN) return "$sentence ${choices.joinToString(". Oder: ")}?"
        return "$sentence ${choices.dropLast(1).joinToString(", ")} oder ${choices.last()}?"
    }

    private operator fun MatchResult.component1() = value
    private operator fun MatchResult.component2() = groupValues[1]
    private operator fun MatchResult.component3() = groupValues[2]

    /** Die Lücke „?“ wird zur Frage. */
    private fun blank(text: String): String = text
        .replace(Regex("""ist \? (?=\p{L})"""), "sind wie viele ")
        .replace(Regex("""^\?"""), "Welche Zahl")
        .replace(Regex("""(?<!\S)\? (?=\p{L})"""), "wie viele ")
        .replace(BLANK, "wie viel")
        .trimEnd('.', '?', ' ') + "?"

    private fun plain(text: String) = text.replace(THOUSANDS, "").replace('\u00A0', ' ').replace('\u202F', ' ').replace("\n", ". ").replace(Regex("""([.!?:,])\. """), "$1 ")

    /** Zeichen, Einheiten, Brüche und Uhrzeiten als Wörter. */
    fun say(text: String, op: Op): String = words(text, op).replace(Regex("""(?<!\S)\? (?!(ist|mal|plus|minus|geteilt|Rest)\b)(?=\p{L})"""), "wie viele ").replace(BLANK, "wie viel")

    private fun words(text: String, op: Op): String {
        var s = plain(text)
        if (s.trim() in SIGNS) return s.trim()
        // Buchstabiert, sonst sagt die Stimme gleich die gesuchte Zahl.
        if (op == Op.ROMAN) s = s.replace(ROMAN) { it.value.toList().joinToString(", ") }
        s = s.replace(TIME) { val (h, m) = it.destructured; "$h Uhr" + if (m == "00") "" else " ${m.toInt()}" }
        s = s.replace(FRACTION) { val (a, b) = it.destructured; part(a.toInt(), b.toInt()) }
        for ((short, long) in UNITS) s = s.replace(short, long)
        return s.replace("€", "Euro")
            .replace(" × ", " mal ").replace(" · ", " mal ").replace(" : ", " geteilt durch ")
            .replace("+", "plus").replace("−", "minus")
            .replace("=", "ist").replace("≈", "ist ungefähr").replace("<", "ist kleiner als").replace(">", "ist größer als")
            .replace(Regex("""(?<![\d,.])1 (?=Tonnen)"""), "eine ").replace("eine Tonnen", "eine Tonne")
            .replace(Regex("""(?<![\d,.])1 (?=Woche\b)"""), "eine ")
            .replace(Regex("""(?<![\d,.])1 (?=(Euro|Cent|Uhr|Tag|Kilogramm|Dekagramm|Gramm|(Zenti|Dezi|Milli|Kilo)?[mM]eter)\b)"""), "ein ")
            .replace("in ein Tag", "in einem Tag")
            .trim()
    }

    private fun part(a: Int, b: Int): String {
        val name = PARTS[b] ?: return "$a durch $b"
        return if (a != 1) "$a $name" else if (b == 2) "ein Halbes" else "ein $name"
    }
}

/** Die Stimme des Handys. Sie wird erst geladen, wenn sie gebraucht wird; [close] gibt sie wieder frei. */
class Reader(context: Context) {
    private enum class State { OFF, LOADING, READY, MISSING }

    private val app = context.applicationContext
    private var tts: TextToSpeech? = null
    private var state = State.OFF

    /** Wird gesprochen, sobald die Stimme geladen ist. */
    private var waiting: String? = null

    /** Darf ein Hinweis kommen, wenn man nichts hört? Beim Lesen von selbst nur einmal, sonst käme er bei jeder Aufgabe. */
    private var mayHint = true

    /** [asked] = das Kind hat auf den Lautsprecher getippt. */
    fun read(text: String, asked: Boolean) {
        waiting = text
        if (asked) mayHint = true
        when (state) {
            State.OFF -> {
                state = State.LOADING
                tts = TextToSpeech(app) { onLoaded(it) }
            }
            State.LOADING -> {}
            State.READY, State.MISSING -> speak()
        }
    }

    private fun onLoaded(status: Int) {
        val voice = tts ?: return
        val german = status == TextToSpeech.SUCCESS && voice.setLanguage(Locale.GERMANY) >= TextToSpeech.LANG_AVAILABLE
        if (german) voice.setSpeechRate(RATE)
        state = if (german) State.READY else State.MISSING
        speak()
    }

    private fun speak() {
        val text = waiting ?: return
        waiting = null
        if (state == State.MISSING) return hint("Auf diesem Handy fehlt die deutsche Stimme.")
        val silent = (app.getSystemService(Context.AUDIO_SERVICE) as AudioManager).getStreamVolume(AudioManager.STREAM_MUSIC) == 0
        if (silent) hint("Mach das Handy lauter, dann hörst du die Aufgabe.")
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "aufgabe")
    }

    private fun hint(message: String) {
        if (mayHint) Toast.makeText(app, message, Toast.LENGTH_LONG).show()
        mayHint = false
    }

    fun stop() {
        waiting = null
        if (state == State.READY) tts?.stop()
    }

    fun close() {
        waiting = null
        tts?.shutdown()
        tts = null
        state = State.OFF
    }

    companion object {
        /** Etwas langsamer als normal, damit Kinder gut mitkommen. */
        private const val RATE = 0.9f

        /** Vorgelesen wird nur in der Volksschule. */
        fun of(context: Context, grade: Grade?): Reader? = if (grade?.isMiddleSchool == false) Reader(context) else null
    }
}
