package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RomanTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.ROMAN, level, it) }
    private val values = mapOf('I' to 1, 'V' to 5, 'X' to 10, 'L' to 50, 'C' to 100)

    private fun read(s: String): Int =
        s.indices.sumOf { i -> val v = values.getValue(s[i]); if (i + 1 < s.length && values.getValue(s[i + 1]) > v) -v else v }
    private fun romans(s: String) = Regex("\\b[IVXLC]+\\b").findAll(s).map { it.value }.toList()

    @Test
    fun namesAndStars() {
        assertEquals("stars_roemisch_6", Op.ROMAN.starsKey(6))
        assertEquals("Wie auf der Uhr", Op.ROMAN.tableTitle(1))
        assertEquals("Rechnen", Op.ROMAN.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun writing() {
        val known = mapOf(1 to "I", 4 to "IV", 9 to "IX", 14 to "XIV", 19 to "XIX", 40 to "XL", 49 to "XLIX", 64 to "LXIV", 88 to "LXXXVIII", 90 to "XC", 99 to "XCIX", 100 to "C")
        for ((n, s) in known) assertEquals(s, SchoolTasks.roman(n))
        for (n in 1..100) assertEquals(n, read(SchoolTasks.roman(n)))
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.ROMAN, level, Random(s)).size)
    }

    @Test
    fun reading() {
        val ranges = mapOf(1 to 1..12, 2 to 1..39, 3 to 40..100)
        for ((level, range) in ranges) for (t in all(level)) {
            val s = romans(t.question).single()
            assertEquals("$t", read(s), t.answer.toInt())
            assertEquals("$t", s, SchoolTasks.roman(t.answer.toInt()))
            assertTrue("$t", t.answer.toInt() in range)
        }
    }

    @Test
    fun choosing() {
        for (t in all(4)) {
            val n = Regex("\\d+").find(t.question)!!.value.toInt()
            assertEquals("$t", SchoolTasks.roman(n), t.answer)
            assertEquals("$t", 3, t.choices!!.distinct().size)
            assertEquals("$t", 1, t.choices!!.count { it == t.answer })
        }
    }

    @Test
    fun comparing() {
        val seen = mutableListOf<String>()
        for (t in all(5)) {
            val (a, b) = t.question.split("  ?  ").map { read(it) }
            assertEquals("$t", if (a < b) "<" else if (a > b) ">" else "=", t.answer)
            seen += t.answer
        }
        for (s in listOf("<", "=", ">")) assertTrue(s, seen.count { it == s } > 100)
    }

    @Test
    fun calculating() {
        for (t in all(6)) {
            val (a, b) = romans(t.question).map { read(it) }
            assertEquals("$t", if ('+' in t.question) a + b else a - b, t.answer.toInt())
            assertTrue("$t", t.answer.toInt() in 1..60)
        }
        assertTrue(all(6).any { '−' in it.question } && all(6).any { '+' in it.question })
    }

    @Test
    fun feedback() {
        for (level in 1..6) for (t in all(level)) {
            assertTrue("$t", t.tip.last() in ".!?" && !t.solution.endsWith("."))
            assertEquals(t.solution, t.review)
        }
    }

    @Test
    fun explanation() {
        val e = Explanations.ROMAN
        assertEquals(5, (e.steps[0].picture as Picture.Cards).cards.size)
        assertEquals(14, e.tryIt.answer)
        assertEquals(Grade.VS3, Topics.byOp(Op.ROMAN).grade)
    }

    /** Nur römische Zahlen bekommen Abstand, kein Wort aus einem anderen Thema. */
    @Test
    fun spacingOnlyForRomanNumbers() {
        for (n in 1..100) assertEquals(SchoolTasks.roman(n).length > 1, ROMAN_NUMBER.matches(SchoolTasks.roman(n)))
        for (op in Op.entries.filter { it.isSchool && it != Op.ROMAN }) for (level in 1..op.units) for (i in 0 until 200) {
            val t = SchoolTasks.create(op, level, i)
            for (s in listOf(t.question, t.tip, t.solution) + t.choices.orEmpty()) assertTrue("$op: $s", !ROMAN_NUMBER.containsMatchIn(s))
        }
    }
}
