package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WeightsTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.WEIGHTS, level, it) }
    private val grams = mapOf("g" to 1, "dag" to 10, "kg" to 1000, "t" to 1_000_000)

    /** Rechnet „2 kg 300 g“ in Gramm um. */
    private fun weight(s: String): Int =
        Regex("(\\d+)(kg|dag|g|t)").findAll(s.replace(Regex("[\\s\u00A0]"), "")).sumOf { it.groupValues[1].toInt() * grams.getValue(it.groupValues[2]) }

    @Test
    fun namesAndStars() {
        assertEquals("stars_gewicht_6", Op.WEIGHTS.starsKey(6))
        assertEquals("Schätzen", Op.WEIGHTS.tableTitle(1))
        assertEquals("Textaufgaben", Op.WEIGHTS.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.WEIGHTS, level, Random(s)).size)
    }

    @Test
    fun guesses() {
        for (t in all(1)) {
            assertEquals("$t", 3, t.choices!!.map { weight(it) }.distinct().size)
            assertEquals("$t", 1, t.choices!!.count { it == t.answer })
            // Die falschen Antworten liegen weit daneben, damit Schätzen reicht.
            for (c in t.choices!! - t.answer) assertTrue("$t", weight(c) >= 10 * weight(t.answer) || weight(t.answer) >= 10 * weight(c))
        }
    }

    /** „? kg“ mit der Antwort gefüllt ergibt auf beiden Seiten das gleiche Gewicht. */
    @Test
    fun convertingAndFilling() {
        for (level in 2..4) for (t in all(level)) {
            val (left, right) = t.question.replace("?", t.answer).split(" = ")
            assertEquals("$t", weight(left), weight(right))
            if (level == 4) assertEquals("$t", 1000, weight(right))
            assertTrue("$t", t.answer.toInt() > 0)
        }
        assertTrue(all(3).all { "dag" in it.question })
        assertTrue(all(2).none { "dag" in it.question })
    }

    @Test
    fun comparing() {
        val seen = mutableListOf<String>()
        for (t in all(5)) {
            val (a, b) = t.question.split("  ?  ").map { weight(it) }
            assertEquals("$t", if (a < b) "<" else if (a > b) ">" else "=", t.answer)
            seen += t.answer
        }
        for (s in listOf("<", "=", ">")) assertTrue(s, seen.count { it == s } > 200)
    }

    @Test
    fun stories() {
        for (t in all(6)) {
            assertTrue("$t", t.answer.toInt() > 0 && t.question.length <= 95 && t.question.endsWith("?"))
            assertTrue("$t", t.solution.replace("\u00A0", " ").contains("= ${t.answer}"))
        }
    }

    @Test
    fun feedbackReadsWell() {
        for (level in 1..6) for (t in all(level)) {
            assertTrue("$t", t.solution.isNotEmpty() && !t.solution.endsWith("."))
            assertEquals(t.solution, t.review)
            // Zahl und Einheit dürfen nie getrennt werden.
            for (s in listOf(t.question, t.tip, t.solution)) assertTrue(s, !Regex("[\\d?] (kg|dag|g|t)\\b").containsMatchIn(s))
        }
    }

    @Test
    fun explanation() {
        val e = Explanations.WEIGHTS
        assertEquals(Picture.Scale("1\u00A0kg", "1\u00A0000\u00A0g"), e.steps[0].picture)
        assertEquals(40, e.tryIt.answer)
        assertEquals(Grade.VS3, Topics.byOp(Op.WEIGHTS).grade)
    }
}
