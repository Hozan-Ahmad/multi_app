package com.multiapp.einmaleins

import java.math.BigDecimal
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rechnet jede Aufgabe nur aus Text und Bild noch einmal nach. */
class CircleTest {
    private fun all(level: Int) = (0 until 3000).map { SchoolTasks.create(Op.CIRCLE, level, it) }
    private fun plain(s: String) = s.replace('\u00A0', ' ')
    private val pi = 3.14

    /** Radius aus dem Bild: „r = 4 cm“ oder „d = 8 cm“. */
    private fun radius(t: SchoolTask): Double {
        val p = t.picture as Picture.CircleShape
        val (name, n) = Regex("([rd]) = ([\\d,]+) c?m").matchEntire(plain(p.label))!!.destructured
        assertEquals("$t", name == "r", p.radius)
        return n.replace(',', '.').toDouble() / if (name == "r") 1 else 2
    }
    private fun check(t: SchoolTask, expected: Double) = assertEquals("$t", expected, t.answer.replace(',', '.').toDouble(), 1e-6)

    @Test
    fun everyRoundIsFull() {
        assertEquals("stars_kreis_6", Op.CIRCLE.starsKey(6))
        assertEquals(Grade.MS4, Topics.byOp(Op.CIRCLE).grade)
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.CIRCLE, level, Random(s)).size)
    }

    @Test
    fun picturesMatchTheAnswers() {
        for (t in all(1)) check(t, radius(t) * if ("Durchmesser" in t.question) 2 else 1)
        for (t in all(2)) check(t, radius(t) * 2 * pi)
        for (t in all(3)) check(t, radius(t) * radius(t) * pi)
        for (t in all(5)) check(t, radius(t) * radius(t) * pi / if ("Halbkreis" in t.question) 2 else 4)
        for (level in listOf(3, 5)) assertTrue(all(level).all { (it.picture as Picture.CircleShape).area })
        for (t in all(5)) assertEquals("$t", if ("Halbkreis" in t.question) 2 else 4, (t.picture as Picture.CircleShape).part)
        for (level in 2..6) for (t in all(level)) assertTrue("$t", t.question.endsWith("Rechne mit π\u00A0=\u00A03,14."))
    }

    @Test
    fun backwards() {
        for (t in all(4)) {
            val n = Regex("ist ([\\d,]+) c?m").find(plain(t.question))!!.groupValues[1].replace(',', '.').toDouble()
            val x = t.answer.replace(',', '.').toDouble()
            val back = if ("Fläche" in t.question) x * x * pi else x * pi * if ("Radius" in t.question) 2 else 1
            assertEquals("$t", n, back, 1e-6)
        }
    }

    @Test
    fun everydayTasks() {
        val seen = mutableSetOf<String>()
        for (t in all(6)) {
            val q = plain(t.question)
            val n = Regex("(\\d+) c?m").find(q)!!.groupValues[1].toDouble()
            val word = listOf("Umdrehungen", "Umdrehung", "Riesenrad", "Teich", "Pizza", "Rasensprenger").first { it in q }
            check(t, when (word) {
                "Umdrehungen" -> n * pi * Regex("bei (\\d+)").find(q)!!.groupValues[1].toInt() / 100
                "Umdrehung", "Riesenrad" -> n * pi
                "Teich" -> 2 * n * pi
                "Pizza" -> n / 2 * n / 2 * pi
                else -> n * n * pi
            })
            seen += word
        }
        assertEquals(6, seen.size)
    }

    @Test
    fun calculatorPiIsAlsoRight() {
        val t = all(2).first { it.answer == "31,4" }
        for (ok in listOf("31,4", "31,40", "31,42")) assertTrue(ok, t.isRight(ok))
        for (no in listOf("31", "31,41", "31,5", "31,416", "314", "15,7")) assertFalse(no, t.isRight(no))
        val area = all(3).first { it.answer == "78,5" }
        assertTrue(area.isRight("78,54") && !area.isRight("78,6"))
        assertFalse(all(1).first { it.answer == "10" }.isRight("10,01"))
        // Andere Themen bleiben genau.
        assertFalse(SchoolTasks.create(Op.DECIMAL_CALC, 1, 1).let { it.isRight(SchoolTasks.show(SchoolTask.number(it.answer)!! + BigDecimal("0.01"))) })
    }

    @Test
    fun typicalMistakes() {
        fun says(level: Int, label: String, input: String) =
            all(level).first { (it.picture as? Picture.CircleShape)?.label?.let { l -> plain(l).startsWith(label) } == true }.let { Slips.explain(it, input) }.orEmpty()
        assertTrue("Das ist Radius mal π" in says(2, "r = 5 ", "15,7"))
        assertTrue("Das ist die Fläche" in says(2, "r = 5 ", "78,5"))
        assertTrue("Das ist der Umfang" in says(3, "r = 5 ", "31,4"))
        assertTrue("Komma" in says(3, "r = 5 ", "785"))
        assertTrue("ganze Kreis" in says(5, "r = 4 ", "50,24"))
        for (level in 1..6) assertTrue("Stufe $level", all(level).all { Slips.slips(it).isNotEmpty() })
    }
}
