package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DivisibilityTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.DIVISIBILITY, level, it) }
    private fun numbers(s: String) = Regex("\\d+").findAll(s).map { it.value.toInt() }.toList()
    private fun gcd(a: Int, b: Int) = (1..minOf(a, b)).last { a % it == 0 && b % it == 0 }
    private fun lcm(a: Int, b: Int) = generateSequence(1) { it + 1 }.first { it % a == 0 && it % b == 0 }

    @Test
    fun namesAndStars() {
        assertEquals("stars_teiler_6", Op.DIVISIBILITY.starsKey(6))
        assertEquals("Teilbar?", Op.DIVISIBILITY.tableTitle(1))
        assertEquals("Textaufgaben", Op.DIVISIBILITY.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.DIVISIBILITY, level, Random(s)).size)
    }

    @Test
    fun yesOrNo() {
        for (t in all(1)) { val (n, d) = numbers(t.question); assertEquals("$t", if (n % d == 0) "Ja" else "Nein", t.answer) }
        for (t in all(3)) { val n = numbers(t.question)[0]; assertEquals("$t", if ((1..n).count { n % it == 0 } == 2) "Ja" else "Nein", t.answer) }
        for (level in listOf(1, 3)) assertTrue("Stufe $level", all(level).count { it.answer == "Ja" } in 600..900)
        for (d in listOf(2, 3, 4, 5, 9, 10)) assertTrue("durch $d", all(1).any { numbers(it.question)[1] == d && it.answer == "Ja" })
    }

    @Test
    fun onlyOneChoiceDivides() {
        for (t in all(2)) {
            val n = numbers(t.question)[0]
            assertEquals("$t", listOf(t.answer), t.choices!!.filter { n % it.toInt() == 0 })
            assertTrue("$t", t.answer.toInt() in 2 until n)
        }
    }

    @Test
    fun commonDivisorAndMultiple() {
        for (t in all(4)) { val (a, b) = numbers(t.question); assertEquals("$t", gcd(a, b), t.answer.toInt()); assertTrue("$t", a != b && gcd(a, b) > 1) }
        for (t in all(5)) { val (a, b) = numbers(t.question); assertEquals("$t", lcm(a, b), t.answer.toInt()); assertTrue("$t", a != b && lcm(a, b) <= 60) }
        for (t in all(6)) { val (a, b) = numbers(t.question); assertEquals("$t", if ("Bus" in t.question) lcm(a, b) else gcd(a, b), t.answer.toInt()) }
        assertTrue(all(6).map { "Bus" in it.question }.toSet().size == 2)
    }

    @Test
    fun choicesAndFeedback() {
        for (level in 1..6) for (t in all(level)) {
            t.choices?.let { c -> assertTrue("$t", c.distinct().size == c.size && t.answer in c) }
            assertTrue("$t", t.tip.last() in ".!?" && !t.solution.endsWith("."))
            assertTrue("$t", t.question.length <= if (level == 6) 105 else 62)
        }
    }

    @Test
    fun explanation() {
        assertEquals(6, Explanations.DIVISIBILITY.tryIt.answer)
        assertEquals(Grade.MS2, Topics.byOp(Op.DIVISIBILITY).grade)
        assertEquals("Rennauto", Worlds.forOp(Op.DIVISIBILITY)!!.sticker)
    }
}
