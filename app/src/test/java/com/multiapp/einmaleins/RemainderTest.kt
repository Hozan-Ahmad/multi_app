package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RemainderTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.REMAINDER, level, it) }
    private fun numbers(s: String) = Regex("\\d+").findAll(s).map { it.value.toInt() }.toList()

    @Test
    fun namesAndStars() {
        assertEquals("stars_rest_6", Op.REMAINDER.starsKey(6))
        assertEquals(6, Op.REMAINDER.units)
        assertEquals("Mit Bild", Op.REMAINDER.tableTitle(1))
        assertEquals("Textaufgaben", Op.REMAINDER.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.REMAINDER, level, Random(s)).size)
    }

    @Test
    fun pictureMatchesTheTask() {
        val asked = mutableSetOf<Boolean>()
        for (t in all(1)) {
            val p = t.picture as Picture.Shared
            val (a, b) = numbers(t.question)
            assertEquals("$t", a, p.groups * p.perGroup + p.rest)
            assertEquals("$t", b, p.groups)
            assertTrue("$t", p.groups in 2..4 && p.perGroup in 2..5 && p.rest in 1 until p.groups)
            val rest = "übrig" in t.question
            assertEquals("$t", if (rest) p.rest else p.perGroup, t.answer.toInt())
            // Mit Bild und Tastatur wäre das Abenteuer zu hoch für den Bildschirm, darum drei Zahlen zum Antippen.
            assertEquals("$t", 3, t.choices!!.distinct().size)
            assertTrue("$t", t.answer in t.choices!! && t.choices!!.all { it.toInt() >= 1 })
            asked += rest
        }
        assertEquals(2, asked.size)
    }

    @Test
    fun howOften() {
        for (t in all(2)) {
            val (b, a) = numbers(t.question)
            assertTrue("$t", b in 2..10 && a % b != 0 && a / b in 1..10)
            assertEquals("$t", a / b, t.answer.toInt())
        }
    }

    @Test
    fun rest() {
        for (t in all(3)) {
            val (a, b, q) = numbers(t.question)
            assertEquals("$t", a / b, q)
            assertEquals("$t", a % b, t.answer.toInt())
        }
        assertTrue(all(3).count { it.answer == "0" } in 50..300)
    }

    /** Genau eine Auswahl stimmt; eine falsche hat einen Rest, der zu groß ist. */
    @Test
    fun wholeTask() {
        for (t in all(4)) {
            val (a, b) = numbers(t.question)
            assertEquals("$t", "${a / b} Rest ${a % b}", t.answer)
            assertEquals("$t", 3, t.choices!!.distinct().size)
            assertEquals("$t", 1, t.choices!!.count { it == t.answer })
            assertTrue("$t", t.choices!!.any { numbers(it)[1] >= b })
        }
    }

    @Test
    fun check() {
        val kinds = mutableSetOf<Boolean>()
        for (t in all(5)) {
            val n = numbers(t.question)
            val probe = "+" in t.question
            val (b, q, r) = if (probe) Triple(n[1], n[0], n[2]) else Triple(n[0], n[1], n[2])
            assertTrue("$t", r in 1 until b)
            assertEquals("$t", q * b + r, t.answer.toInt())
            kinds += probe
        }
        assertEquals(2, kinds.size)
    }

    @Test
    fun stories() {
        val kinds = mutableSetOf<String>()
        for (t in all(6)) {
            val (a, b) = numbers(t.question)
            assertTrue("$t", a % b != 0 && a / b >= 2)
            val kind = listOf("brauchen", "werden voll", "bleiben übrig").single { it in t.question }
            assertEquals("$t", when (kind) { "brauchen" -> a / b + 1; "werden voll" -> a / b; else -> a % b }, t.answer.toInt())
            kinds += kind
        }
        assertEquals(3, kinds.size)
    }

    @Test
    fun feedbackReadsWell() {
        for (level in 1..6) for (t in all(level)) {
            assertTrue("$t", t.solution.isNotEmpty() && !t.solution.endsWith("."))
            assertTrue("$t", t.tip.last() in ".!?")
            assertEquals(t.solution, t.review)
            assertTrue("zu lang: $t", t.question.length <= 62)
        }
    }

    @Test
    fun explanation() {
        val e = Explanations.REMAINDER
        assertEquals(Picture.Shared(4, 3, 2), e.steps[0].picture)
        assertEquals("3 Rest 2", e.tryIt.label(e.tryIt.answer))
        assertEquals(Grade.VS3, Topics.byOp(Op.REMAINDER).grade)
    }
}
