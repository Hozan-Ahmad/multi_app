package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class NegativesTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.NEGATIVES, level, it) }
    private fun value(s: String): BigDecimal = SchoolTask.number(s.trim('(', ')'))!!
    private fun ints(s: String) = Regex("−?\\d+").findAll(s).map { value(it.value).toInt() }.toList()
    private fun SchoolTask.result() = value(answer).toInt()

    @Test
    fun namesAndStars() {
        assertEquals("stars_neg_6", Op.NEGATIVES.starsKey(6))
        assertEquals("Mit Klammern", Op.NEGATIVES.tableTitle(4))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
        assertEquals(listOf(Op.NEGATIVES), Op.entries.filter { it.hasMinus })
        assertFalse(Op.NEGATIVES.hasComma) // Minus und Komma teilen sich einen Platz auf der Tastatur
    }

    @Test
    fun minusKeyTogglesTheSign() {
        assertEquals("−", SchoolTask.toggleMinus(""))
        assertEquals("−5", SchoolTask.toggleMinus("5"))
        assertEquals("5", SchoolTask.toggleMinus("−5"))
    }

    @Test
    fun theSignCounts() {
        val t = all(3).first { it.result() < 0 }
        assertTrue(t.isRight(t.answer))
        assertFalse(t.isRight(t.answer.removePrefix("−")))
        assertFalse(t.isRight("−"))
    }

    @Test
    fun picturesMatchTheAnswer() {
        val kinds = mutableSetOf<String>()
        for (t in all(1)) when (val p = t.picture) {
            is Picture.Thermometer -> {
                kinds += "T"
                assertTrue(p.degrees in -10..10)
                assertEquals(p.degrees, t.result())
            }
            is Picture.NumberLine -> {
                kinds += "Z"
                val from = value(p.from).toInt()
                val step = (value(p.to).toInt() - from) / 10
                assertTrue("$t", step >= 1 && (value(p.to).toInt() - from) % 10 == 0)
                assertEquals("$t", from + p.mark * step, t.result())
            }
            else -> error("$t")
        }
        assertEquals(setOf("T", "Z"), kinds)
    }

    @Test
    fun comparingIsCorrect() {
        val signs = mutableSetOf<String>()
        for (t in all(2)) {
            val (a, b) = t.question.split("  ?  ").map { value(it) }
            assertEquals("$t", if (a < b) "<" else if (a > b) ">" else "=", t.answer)
            signs += t.answer
        }
        assertEquals(setOf("<", "=", ">"), signs)
    }

    @Test
    fun calculatingIsCorrect() {
        for (level in 3..5) {
            val signs = mutableSetOf<String>()
            for (t in all(level)) {
                val (a, sign, b) = t.question.split(" ")
                val x = value(a).toInt()
                val y = value(b).toInt()
                val right = when (sign) { "+" -> x + y; "−" -> x - y; "·" -> x * y; else -> { assertEquals(0, x % y); x / y } }
                assertEquals("$t", right, t.result())
                assertEquals("$t", b.startsWith("("), y < 0) // hinter dem Rechenzeichen stehen negative Zahlen in Klammern
                assertTrue("$t", x < 0 || y < 0 || right < 0)
                if (level == 3) assertTrue("$t", y > 0)
                if (level == 4) assertTrue("$t", y < 0)
                signs += sign
            }
            assertEquals(if (level == 5) setOf("·", ":") else setOf("+", "−"), signs)
        }
    }

    @Test
    fun wordProblemsAreCorrect() {
        val kinds = mutableSetOf<String>()
        for (t in all(6)) {
            val (a, b) = ints(t.question)
            val kind = listOf("kälter", "wärmer", "Unterschied", "hinauf", "hinunter", "bezahlst").single { it in t.question }
            val right = when (kind) { "wärmer", "hinauf" -> a + b; "Unterschied" -> b - a; else -> a - b }
            assertEquals("$t", right, t.result())
            assertTrue("$t", a < 0 || right < 0)
            kinds += kind
        }
        assertEquals(6, kinds.size)
    }

    /** Die Rückmeldung lautet „Richtig ist …“, darum darf die Lösung nicht mit einem neuen Satz beginnen. */
    @Test
    fun textsReadWell() {
        for (level in 1..6) {
            for (t in all(level)) {
                assertTrue("$t", t.solution.first().let { it.isDigit() || it == '−' })
                assertTrue("$t", '-' !in t.question + t.tip + t.solution + t.answer) // immer das richtige Minuszeichen
            }
            assertEquals(10, Tasks.round(Op.NEGATIVES, level).size)
        }
    }

    @Test
    fun explanation() {
        assertEquals(Picture.Thermometer(-4), Explanations.NEGATIVES.steps[0].picture)
        val t = Explanations.NEGATIVES.tryIt
        assertEquals("−4", t.label(t.answer))
    }
}
