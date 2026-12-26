package com.multiapp.einmaleins

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechTest {
    private fun read(op: Op, question: String, vararg choices: String): String = Speech.question(object : Task {
        override val op = op
        override val key = ""
        override val question = question
        override val solution = ""
        override val choices = choices.toList().ifEmpty { null }
        override fun hint() = ""
        override fun isRight(input: String) = false
    })

    @Test
    fun calculations() {
        assertEquals("Wie viel ist 3 mal 4?", read(Op.MULTIPLY, "3 × 4"))
        assertEquals("Wie viel ist 14 geteilt durch 2?", read(Op.DIVIDE, "14 : 2"))
        assertEquals("Wie viel ist 13 minus 7?", read(Op.PLUS_MINUS, "13 − 7"))
        assertEquals("Wie viel ist 178000 geteilt durch 1000?", read(Op.LARGE_NUMBERS, "178\u00A0000 : 1\u00A0000"))
        assertEquals("83 geteilt durch 8 ist 10 Rest wie viel?", read(Op.REMAINDER, "83 : 8 = 10 Rest ?"))
        assertEquals("Welche Zahl geteilt durch 8 ist 5 Rest 2?", read(Op.REMAINDER, "? : 8 = 5 Rest 2"))
    }

    @Test
    fun units() {
        assertEquals("9 Meter sind wie viele Zentimeter?", read(Op.METERS, "9 m = ? cm"))
        assertEquals("82 Cent plus wie viele Cent ist ein Euro?", read(Op.MONEY, "82 c + ? c = 1 €"))
        assertEquals("4 Wochen und ein Tag sind wie viele Tage?", read(Op.CALENDAR, "4 Wochen und 1 Tag = ? Tage"))
        assertEquals("ein Kilogramm 450 Gramm sind wie viele Gramm?", read(Op.WEIGHTS, "1 kg 450 g = ? g"))
        assertEquals("Wie lang ist ein Käfer? 2 Meter, 20 Zentimeter oder 2 Zentimeter?", read(Op.METERS, "Wie lang ist ein Käfer?", "2 m", "20 cm", "2 cm"))
    }

    @Test
    fun choicesComparingAndTimes() {
        assertEquals("Wo sind mehr Punkte? Links, Gleich viele oder Rechts?", read(Op.COMPARE, "Wo sind mehr Punkte?", "Links", "Gleich viele", "Rechts"))
        assertEquals("Vergleiche: 6 und 7 plus 2. Kleiner, gleich oder größer?", read(Op.COMPARE, "6  ?  7 + 2", "<", "=", ">"))
        assertEquals("Ist 17 gerade oder ungerade?", read(Op.DOUBLES, "Ist 17 gerade oder ungerade?", "Gerade", "Ungerade"))
        assertEquals("Wie spät ist es? 10 Uhr 5, ein Uhr 45 oder 2 Uhr?", read(Op.CLOCK, "Wie spät ist es?", "10:05", "1:45", "2:00"))
        assertEquals("446819: Welche Ziffer steht bei den Tausendern?", read(Op.LARGE_NUMBERS, "446\u00A0819: Welche Ziffer steht bei den Tausendern?"))
    }

    @Test
    fun fractions() {
        assertEquals("3 Viertel plus ein Viertel ist wie viel? 4 Achtel oder ein Halbes?", read(Op.FRACTIONS, "3/4 + 1/4 = ?", "4/8", "1/2"))
    }

    @Test
    fun romanNumbersAreSpelled() {
        assertEquals("Welche Zahl ist X, I, V?", read(Op.ROMAN, "Welche Zahl ist XIV?"))
        assertEquals("Wie schreibt man 9 mit römischen Zeichen? I, X. Oder: X, I?", read(Op.ROMAN, "Wie schreibt man 9 mit römischen Zeichen?", "IX", "XI"))
        assertEquals("X, X, I plus V, I ist wie viel?", read(Op.ROMAN, "XXI + VI = ?"))
    }

    @Test
    fun hintsAndSolutions() {
        assertEquals("Fast! Richtig ist 3 mal 8 ist 24. Diese Aufgabe kommt gleich nochmal.", Speech.say("Fast! Richtig ist 3 × 8 = 24.\nDiese Aufgabe kommt gleich nochmal.", Op.MULTIPLY))
        assertEquals("Samstag ist in einem Tag.", Speech.say("Samstag ist in 1 Tag.", Op.CALENDAR))
        assertEquals("7 ist kleiner als 9", Speech.say("7 < 9", Op.COMPARE))
    }

    @Test
    fun noSignIsLeftInAnyPrimarySchoolTask() {
        val signs = Regex("""[×·:+−=<>≈€/\u00A0\u202F]|\s\?|\b(cm|m|kg|g|dag|c)\b""")
        val (own, review) = Topics.forGrade(Grade.VS4)
        val bad = mutableListOf<String>()
        for (topic in own + review) for (level in 1..topic.op.units) for (task in Tasks.round(topic.op, level, Random(level))) {
            for (spoken in listOf(Speech.question(task), Speech.say(task.solution, task.op), Speech.say(task.hint(), task.op))) {
                val rest = spoken.replace(Regex(""":(?=\s)"""), "") // Doppelpunkt am Satzteil ist nur eine Pause
                if (signs.find(rest) != null) bad += "${task.question} → $spoken"
            }
        }
        assertTrue(bad.distinct().joinToString("\n"), bad.isEmpty())
    }
}
