package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MetersTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.METERS, level, it) }
    private fun numbers(s: String) = Regex("\\d+").findAll(s).map { it.value.toInt() }.toList()

    /** Länge in cm für „2 m“, „35 cm“ und „1 m 35 cm“. */
    private fun cm(s: String) = Regex("(\\d+)\\s(cm|m)").findAll(s.replace('\u00A0', ' '))
        .sumOf { it.groupValues[1].toInt() * if (it.groupValues[2] == "m") 100 else 1 }

    @Test
    fun namesAndStars() {
        assertEquals("stars_meter_6", Op.METERS.starsKey(6))
        assertEquals("Schätzen", Op.METERS.tableTitle(2))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun rulerMatchesTheAnswer() {
        for (t in all(1)) {
            val r = t.picture as Picture.Ruler
            assertTrue("$t", r.from in 0..4 && r.to in r.from + 2..12)
            assertEquals(r.to - r.from, t.answer.toInt())
        }
    }

    @Test
    fun estimatesAreFarApart() {
        val questions = mutableSetOf<String>()
        for (t in all(2)) {
            val sizes = t.choices!!.map { cm(it) }.sorted()
            assertEquals("$t", 3, sizes.size)
            assertTrue("$t", t.answer in t.choices!! && sizes[1] >= 4 * sizes[0] && sizes[2] >= 4 * sizes[1])
            assertTrue("$t", t.answer in t.solution)
            questions += t.question
        }
        assertTrue(questions.size >= 15)
    }

    @Test
    fun convertingAndFillingUpIsCorrect() {
        for (t in all(3)) {
            val (left, right) = t.question.split(" = ?\u00A0")
            assertEquals("$t", cm(left), t.answer.toInt() * if (right == "m") 100 else 1)
        }
        for (t in all(4)) assertEquals(100, numbers(t.question)[0] + t.answer.toInt())
    }

    @Test
    fun comparingIsCorrect() {
        val signs = mutableSetOf<String>()
        for (t in all(5)) {
            val (a, b) = t.question.split("  ?  ").map { cm(it) }
            assertEquals("$t", if (a < b) "<" else if (a > b) ">" else "=", t.answer)
            signs += t.answer
        }
        assertEquals(setOf("<", "=", ">"), signs)
    }

    @Test
    fun wordProblemsAreCorrect() {
        val kinds = mutableSetOf<String>()
        for (t in all(6)) {
            val (a, b) = numbers(t.question)
            val kind = listOf("ab.", "drauf", "höher", "dann noch", "Bretter").single { it in t.question }
            assertEquals("$t", when (kind) { "ab." -> a - b; "höher" -> b - a; "Bretter" -> a * b; else -> a + b }, t.answer.toInt())
            assertTrue("$t", t.answer.toInt() in 1..100)
            kinds += kind
        }
        assertEquals(5, kinds.size)
    }

    /** Die Rückmeldung lautet „Richtig ist …“, darum darf die Lösung nicht mit einem neuen Satz beginnen. */
    @Test
    fun feedbackReadsWell() {
        for (level in 1..6) for (t in all(level)) {
            assertTrue("$t", t.solution.first().isDigit())
            assertTrue("$t", !Regex("\\d (cm|m)\\b").containsMatchIn(t.tip + t.solution))
        }
    }

    @Test
    fun explanation() {
        assertEquals(Picture.Ruler(0, 7), Explanations.METERS.steps[0].picture)
        assertTrue(Explanations.METERS.tryIt.check(40))
    }
}
