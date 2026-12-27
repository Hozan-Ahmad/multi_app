package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SlipsTest {
    private val ops = listOf(Op.FRACTIONS) + Op.entries.filter { it.isSchool && Topics.byOp(it).grade.isMiddleSchool }
    private fun tasks() = ops.asSequence().flatMap { op -> (1..op.units).asSequence().flatMap { l -> (0 until 400).asSequence().map { SchoolTasks.create(op, l, it) } } }
    private fun plain(s: String) = s.replace('\u00A0', ' ')
    private fun task(op: Op, level: Int, question: String) =
        (0 until 10_000).asSequence().map { SchoolTasks.create(op, level, it) }.first { plain(it.question).startsWith(question) }
    private fun says(op: Op, level: Int, question: String, input: String) = Slips.explain(task(op, level, question), input)?.let { plain(it) }.orEmpty()

    @Test
    fun rightAnswersHaveNoMistake() {
        for (t in tasks()) {
            assertNull("$t", Slips.explain(t, t.answer))
            for (s in Slips.slips(t)) assertFalse("$t: $s", t.isRight(s.answer))
        }
        assertNull(Slips.explain(Fact(3, 4), "13"))
    }

    @Test
    fun textsAreShortAndClean() {
        for (t in tasks()) for (s in Slips.slips(t)) {
            assertTrue("$t: $s", s.text.length <= 105 && s.text.endsWith(".") && "null" !in s.text && !Regex("(^|\\D)-\\d").containsMatchIn(s.text))
            if (t.choices == null) assertTrue("$t: $s", if (t.op.hasSlash) SchoolTask.fraction(s.answer) != null else SchoolTask.number(s.answer) != null)
        }
    }

    /** „Das ist 7 + 9“ muss genau die Zahl sein, die das Kind getippt hat. */
    @Test
    fun calculationsInTextsGiveTheAnswer() {
        val calc = Regex("^Das ist (?:erst )?(−?[\\d,]+) ([+−·:]) ([\\d,]+)(?: \\+ (\\d+))?\\. ")
        var seen = 0
        for (t in tasks()) for (s in Slips.slips(t)) {
            val (a, o, b, c) = calc.find(plain(s.text))?.destructured ?: continue
            if (t.op == Op.EQUATIONS && t.level == 4) continue // dort ist es die Zahl vor dem x
            val x = SchoolTask.number(a)!!.toDouble(); val y = SchoolTask.number(b)!!.toDouble()
            val value = when (o) { "+" -> x + y + (c.toDoubleOrNull() ?: 0.0); "−" -> x - y; "·" -> x * y; else -> x / y }
            assertEquals("$t: $s", value, SchoolTask.number(s.answer)!!.toDouble(), 0.001)
            seen++
        }
        assertTrue(seen > 3000)
    }

    @Test
    fun hintsNeverRevealTheSolution() {
        val t = task(Op.EQUATIONS, 1, "x + ")
        assertTrue(Slips.reveals(t, "Es sind ${t.answer}."))
        assertFalse(Slips.reveals(t, "Es sind 1${t.answer} oder ${t.answer},5."))
        for (s in tasks()) for (slip in Slips.slips(s)) Slips.hint(s, slip.answer)?.let { assertFalse("$s: $it", Slips.reveals(s, it)) }
    }

    /** Hier liest man ab, wählt aus oder es gibt keinen Fehler, der sicher zu erkennen ist. */
    @Test
    fun levelsWithoutMistakes() {
        val none = ops.flatMap { op -> (1..op.units).filter { l -> (0 until 200).none { Slips.slips(SchoolTasks.create(op, l, it)).isNotEmpty() } }.map { "${op.name} $it" } }
        assertEquals(
            listOf("FRACTIONS 1", "GEOMETRY 1", "GEOMETRY 2", "GEOMETRY 3", "DECIMALS 1", "DECIMALS 2", "DECIMALS 4", "PERCENT 1", "NEGATIVES 1", "PYTHAGORAS 5", "PYTHAGORAS 6",
                "ANGLES 1", "ANGLES 2", "ANGLES 3", "EQUATIONS 6", "DATA 4", "DIVISIBILITY 1", "DIVISIBILITY 2", "DIVISIBILITY 3", "DIVISIBILITY 6", "POWERS 6", "EVERYDAY 2"),
            none,
        )
    }

    @Test
    fun examples() {
        val sum = (0 until 10_000).asSequence().map { SchoolTasks.create(Op.FRACTION_CALC, 3, it) }.first { it.question == "1/2 + 1/3 = ?" }
        assertEquals("Das kommt heraus, wenn man auch die Nenner addiert. Mach sie zuerst gleich.", Slips.explain(sum, "2/5"))
        assertTrue("Erweitere" in Slips.explain(sum, "2/6")!!)
        assertNull(Slips.explain(sum, "7/9"))
        assertEquals("Zu 2/5: Das kommt heraus, wenn man auch die Nenner addiert. Mach sie zuerst gleich.", Slips.note(sum, "2/5"))
        assertEquals("18 ist der Anteil, aber noch nicht in Prozent.", Slips.note(task(Op.PERCENT, 4, "18 kg von 90 kg"), "18"))
        assertEquals("Bei Minuszahlen ist es umgekehrt: Was weiter weg von 0 ist, ist kleiner.", Slips.note(task(Op.NEGATIVES, 2, "−5  ?  −20"), "<"))
        assertEquals("Das ist erst 5x. Teile noch durch 5.", says(Op.EQUATIONS, 3, "5x + 14 = 59", "45"))
        assertEquals("Das ist −6 − 9. Minus und Minus wird aber Plus.", says(Op.NEGATIVES, 4, "−6 − (−9)", "−15"))
        assertEquals("Das ist 15 · 2. 15² heißt aber 15 · 15.", says(Op.PYTHAGORAS, 1, "15²", "30"))
        assertEquals("Das ist der Rabatt. Zieh ihn noch vom Preis ab.", says(Op.PERCENT, 6, "Eine Tasche kostet 100 €. Es gibt 25 %", "25"))
        assertEquals("Das ist das kgV. Gesucht ist ein Teiler, also eine kleinere Zahl.", says(Op.DIVISIBILITY, 4, "Wie groß ist der ggT von 24 und 18", "72"))
    }

    /** Wer richtig angefangen hat, soll nicht hören, dass sein Weg falsch ist. */
    @Test
    fun firstStepsAreRecognized() {
        assertEquals("Das sind Länge und Breite zusammen. Zieh noch die Seite ab, die du kennst.", says(Op.AREA, 5, "Ein Rechteck hat 28 mm Umfang. Eine Seite ist 2 mm", "14"))
        assertEquals("Das sind zwei Seiten zusammen. Gefragt ist nur eine.", says(Op.AREA, 5, "Ein Quadrat hat 32 m Umfang", "16"))
        assertEquals("Das ist erst eine Fläche. Nimm sie noch mal 3.", says(Op.VOLUME, 3, "Ein Würfel hat 3 cm lange Kanten. Wie viele", "9"))
        assertEquals("Das ist erst eine Fläche. Der Würfel hat 6.", says(Op.VOLUME, 3, "Ein Würfel hat 3 cm lange Kanten. Oberfläche", "9"))
        assertEquals("Das ist das Volumen. Gefragt ist die Oberfläche.", says(Op.VOLUME, 3, "Ein Würfel hat 3 cm lange Kanten. Oberfläche", "27"))
        assertEquals("Das ist die Länge in cm. Gefragt ist die Länge in m.", says(Op.LENGTHS, 4, "11 m 5 cm = ? m", "1105"))
        assertEquals("11 und 5 stehen nur nebeneinander. Rechne zuerst alles in die gleiche Einheit um.", says(Op.LENGTHS, 4, "11 m 5 cm = ? m", "11,5"))
        val cube = tasks().first { it.op == Op.VOLUME && it.level == 1 && it.picture == Picture.Cuboid(3, 3, 3, true) }
        assertEquals("Das ist nur eine Schicht. Es gibt 3 davon.", Slips.explain(cube, "9"))
    }

    /** Eine Ausnahme hier würde die App mitten in der Runde beenden. */
    @Test
    fun oddInputsAreHarmless() {
        val odd = listOf("", "−", "1,", ",5", "−,", "0", "00", "/", "1/", "1/0", "0/0", "/5", "99999999", "99999/99999", "<", "=", "x", "Ja")
        for (t in tasks() + Fact(6, 7)) for (input in odd) { Slips.note(t, input); Slips.hint(t, input) }
    }
}
