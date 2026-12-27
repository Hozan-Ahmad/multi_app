package com.multiapp.einmaleins

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rechnet jede Aufgabe nur aus dem Text noch einmal nach. */
class MixedNumbersTest {
    private fun all(level: Int) = (0 until 3000).map { SchoolTasks.create(Op.MIXED_NUMBERS, level, it) }
    private fun m(s: String) = s.replace('_', WHOLE_GAP)

    /** Eigene Umrechnung, unabhängig von [SchoolTask.fraction]. */
    private fun value(s: String): Pair<Long, Long> {
        val z = Regex("\\d+").findAll(s).map { it.value.toLong() }.toList()
        return when (z.size) { 1 -> z[0] to 1L; 2 -> z[0] to z[1]; else -> z[0] * z[2] + z[1] to z[2] }
    }
    private fun gcd(a: Long, b: Long): Long = if (b == 0L) a else gcd(b, a % b)

    /** Gekürzt und, wenn größer als 1, mit Ganzen geschrieben. */
    private fun isTidy(s: String): Boolean {
        val z = Regex("\\d+").findAll(s).map { it.value.toLong() }.toList()
        return if (z.size == 1) '/' !in s else z[z.size - 2] < z.last() && gcd(z[z.size - 2], z.last()) == 1L && z[0] > 0
    }

    @Test
    fun everyRoundIsFull() {
        assertEquals("stars_gemischt_6", Op.MIXED_NUMBERS.starsKey(6))
        assertEquals(listOf(Op.MIXED_NUMBERS), Op.entries.filter { it.hasWhole })
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.MIXED_NUMBERS, level, Random(s)).size)
    }

    @Test
    fun calculations() {
        for ((level, sign) in mapOf(4 to "+", 5 to "−", 6 to "·")) {
            var overOne = 0
            for (t in all(level)) {
                val (x, o, y) = t.question.removeSuffix(" = ?").split(" ")
                assertEquals(sign, o)
                val (a, b) = value(x)
                val (c, d) = value(y)
                val (n, e) = when (o) { "+" -> a * d + c * b to b * d; "−" -> a * d - c * b to b * d; else -> a * c to b * d }
                val (p, q) = value(t.answer)
                assertTrue("$t", n > 0 && n * q == p * e)
                assertTrue("$t", isTidy(t.answer) && t.solution.replace('\u00A0', ' ').endsWith("= ${t.answer}"))
                assertTrue("$t", WHOLE_GAP in x || WHOLE_GAP in y)
                assertTrue("$t", t.isRight(t.answer) && t.isRight("$n/$e") && !t.isRight("${n + 1}/$e"))
                if (level == 4 && value(x.substringAfter(WHOLE_GAP)).let { (f, g) -> value(y.substringAfter(WHOLE_GAP)).let { (h, i) -> f * i + h * g >= g * i } }) overOne++
            }
            if (level == 4) assertTrue("$overOne", overOne in 800..2200)
        }
        assertTrue(all(5).count { it.steps.any { s -> "umwandeln" in s } } in 1000..2500)
    }

    @Test
    fun converting() {
        for (t in all(1)) {
            val p = t.picture as Picture.MixedCircles
            assertEquals("${p.whole}$WHOLE_GAP${p.n}/${p.d}", t.answer)
            assertTrue(p.whole in 1..3 && isTidy(t.answer) && t.isRight("${p.whole * p.d + p.n}/${p.d}"))
        }
        for (t in all(2)) {
            val (left, right) = t.question.replace("?", t.answer).split(" = ")
            assertEquals("$t", value(left), value(right))
            assertTrue("$t", t.isRight(right) && !t.isRight(left))
        }
        for (t in all(3)) {
            assertTrue("$t", t.question.startsWith("Als gemischte Zahl: "))
            val given = Regex("\\d+/\\d+").find(t.question)!!.value
            assertEquals("$t", value(given), value(t.answer))
            assertTrue("$t", isTidy(t.answer) && WHOLE_GAP in t.answer)
            assertFalse("$t: nur abgeschrieben", t.isRight(given))
        }
        val t = all(3).first { "11/4" in it.question && it.question.endsWith(": 11/4\u00A0=\u00A0?") }
        assertTrue(t.isRight(m("2_3/4")) && t.isRight(m("2_6/8")))
        for (wrong in listOf("11/4", m("1_7/4"), m("0_11/4"), "2", m("3_2/4"))) assertFalse(wrong, t.isRight(wrong))
    }

    @Test
    fun typing() {
        assertEquals(m("2_"), SchoolTask.addWhole("2"))
        for (same in listOf("", m("2_"), "3/", "3/4", m("2_1"))) assertEquals(same, SchoolTask.addWhole(same))
        assertEquals(m("2_"), SchoolTask.addSlash(m("2_")))
        assertEquals(m("2_1/"), SchoolTask.addSlash(m("2_1")))
        assertEquals(listOf("2", m("2_?/?"), m("2_1/?"), m("2_1/?"), m("2_1/2"), "5/"), listOf("2", m("2_"), m("2_1"), m("2_1/"), m("2_1/2"), "5/").map { SchoolTask.withGaps(it) })
        for (open in listOf(m("2_"), m("2_1"), m("2_1/"), m("2_1/0"), m("_1/2"))) assertNull(open, SchoolTask.fraction(open))
        assertEquals(5L to 2L, SchoolTask.fraction(m("2_1/2")))
    }

    @Test
    fun typicalMistakes() {
        fun says(level: Int, question: String, input: String): String =
            (0 until 10_000).asSequence().map { SchoolTasks.create(Op.MIXED_NUMBERS, level, it) }.first { it.question.replace('\u00A0', ' ') == m(question) }.let { Slips.explain(it, m(input)) }.orEmpty()
        assertTrue("nur die Ganzen" in says(2, "2_3/4 = ?/4", "8"))
        assertTrue("Der Wert stimmt" in says(3, "Als gemischte Zahl: 11/4 = ?", "11/4"))
        assertTrue("Der Wert stimmt" in says(3, "Als gemischte Zahl: 11/4 = ?", "1_7/4"))
        assertTrue("vertauscht" in says(3, "Als gemischte Zahl: 11/4 = ?", "3_2/4"))
        assertTrue("bleibt aber gleich" in says(4, "1_2/3 + 4_2/3 = ?", "5_4/6"))
        assertTrue("Mach sie zuerst gleich" in says(4, "4_1/10 + 2_1/2 = ?", "6_2/12"))
        assertTrue("nicht kleiner" in says(5, "3_1/4 − 1_3/4 = ?", "2_1/2"))
    }
}
