package com.multiapp.einmaleins

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rechnet jede Aufgabe nur aus dem Text noch einmal nach. */
class FractionCalcTest {
    private fun all(level: Int) = (0 until 3000).map { SchoolTasks.create(Op.FRACTION_CALC, level, it) }
    private fun value(s: String) = SchoolTask.fraction(s)!!
    private fun gcd(a: Long, b: Long): Long = if (b == 0L) a else gcd(b, a % b)

    @Test
    fun namesAndStars() {
        assertEquals("stars_bruchrechnen_6", Op.FRACTION_CALC.starsKey(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
        assertEquals(listOf(Op.FRACTION_CALC, Op.MIXED_NUMBERS), Op.entries.filter { it.hasSlash })
        assertFalse(Op.FRACTION_CALC.hasComma || Op.FRACTION_CALC.hasMinus)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.FRACTION_CALC, level, Random(s)).size)
    }

    @Test
    fun calculations() {
        for (level in 3..6) {
            val signs = mutableSetOf<String>()
            for (t in all(level)) {
                val (left, sign, right) = t.question.removeSuffix(" = ?").split(" ")
                val (a, b) = value(left)
                val (c, d) = value(right)
                val (n, m) = when (sign) {
                    "+" -> a * d + c * b to b * d
                    "−" -> a * d - c * b to b * d
                    "·" -> a * c to b * d
                    else -> a * d to b * c
                }
                val (x, y) = value(t.answer)
                assertTrue("$t", n > 0 && n * y == x * m)
                assertEquals("$t nicht gekürzt", 1L, gcd(x, y))
                assertFalse("$t", t.answer.endsWith("/1"))
                assertTrue("$t", t.isRight(t.answer) && t.isRight("$n/$m") && !t.isRight("${x + 1}/$y"))
                assertTrue("$t", t.solution.endsWith(" ${t.answer}"))
                signs += sign
            }
            assertEquals(setOf(listOf("+", "−", "·", ":")[level - 3]), signs)
        }
    }

    @Test
    fun comparing() {
        val seen = mutableMapOf<String, Int>()
        for (t in all(2)) {
            val (a, b) = t.question.split("  ?  ").map { value(it) }
            assertEquals("$t", listOf("<", "=", ">")[(a.first * b.second).compareTo(b.first * a.second) + 1], t.answer)
            assertTrue("$t", a.second != b.second)
            seen[t.answer] = (seen[t.answer] ?: 0) + 1
        }
        assertTrue("$seen", seen.size == 3 && seen.values.all { it > 300 })
    }

    @Test
    fun expandingAndReducing() {
        var choice = 0
        for (t in all(1)) {
            if (t.choices == null) {
                val (a, b) = t.question.replace("?", t.answer).split(" = ").map { value(it) }
                assertEquals("$t", a.first * b.second, b.first * a.second)
                val (given, wanted) = t.question.split(" = ")
                assertTrue("$t", t.isRight(t.answer) && t.isRight(wanted.replace("?", t.answer)))
                assertFalse("$t: nur abgeschrieben", t.isRight(given))
            } else {
                choice++
                val (n, d) = value(Regex("\\d+/\\d+").find(t.question)!!.value)
                assertEquals("$t", 3, t.choices!!.toSet().size)
                val fully = t.choices!!.filter { val (x, y) = value(it); n * y == x * d && gcd(x, y) == 1L }
                assertEquals("$t", listOf(t.answer), fully)
            }
        }
        assertTrue(choice > 500)
    }

    @Test
    fun typingAFraction() {
        assertEquals("", SchoolTask.addSlash(""))
        assertEquals("5/", SchoolTask.addSlash("5"))
        assertEquals("5/6", SchoolTask.addSlash("5/6"))
        for (open in listOf("", "5/", "/6", "5/0", "1/2/3")) assertNull(open, SchoolTask.fraction(open))
        assertEquals(5L to 6L, SchoolTask.fraction("5/6"))
        assertEquals(5L to 1L, SchoolTask.fraction("5"))
    }
}
