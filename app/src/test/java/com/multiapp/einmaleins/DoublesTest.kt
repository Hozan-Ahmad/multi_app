package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DoublesTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.DOUBLES, level, it) }
    private fun numbers(s: String) = Regex("\\d+").findAll(s).map { it.value.toInt() }.toList()

    @Test
    fun namesAndStars() {
        assertEquals("stars_dbl_6", Op.DOUBLES.starsKey(6))
        assertEquals(6, Op.DOUBLES.units)
        assertEquals("Verdoppeln mit Bild", Op.DOUBLES.tableTitle(1))
        assertEquals("Fast verdoppelt", Op.DOUBLES.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    /** Es gibt nur wenige Zahlen; trotzdem darf keine Runde kürzer als 10 Aufgaben sein. */
    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.DOUBLES, level, Random(s)).size)
        assertEquals(15, Tasks.mixed(Op.DOUBLES, 15, Random(1)).size)
    }

    @Test
    fun doubling() {
        for (level in listOf(1, 3)) {
            for (t in all(level)) {
                val n = numbers(t.question).first()
                assertTrue("$t", n in 1..10)
                assertEquals("$t", 2 * n, t.answer.toInt())
                assertEquals("$t", if (level == 1) Picture.TwoGroups(n, n) else Picture.None, t.picture)
            }
            assertEquals((1..10).toSet(), all(level).map { it.answer.toInt() / 2 }.toSet())
        }
    }

    @Test
    fun halving() {
        for (level in listOf(2, 4)) {
            for (t in all(level)) {
                val n = numbers(t.question).first()
                assertTrue("$t", n in 2..20 && n % 2 == 0)
                assertEquals("$t", n / 2, t.answer.toInt())
                assertEquals("$t", if (level == 2) Picture.TwoGroups(n / 2, n / 2) else Picture.None, t.picture)
            }
            assertEquals((1..10).toSet(), all(level).map { it.answer.toInt() }.toSet())
        }
    }

    @Test
    fun evenOrOdd() {
        for (t in all(5)) {
            val n = numbers(t.question).single()
            assertTrue("$t", n in 1..20)
            assertEquals("$t", if (n % 2 == 0) "Gerade" else "Ungerade", t.answer)
            assertEquals(listOf("Gerade", "Ungerade"), t.choices)
        }
        assertTrue(all(5).count { it.answer == "Gerade" } in 600..900)
    }

    @Test
    fun nearDoubles() {
        for (t in all(6)) {
            val (a, b) = numbers(t.question)
            assertEquals("$t", 1, maxOf(a, b) - minOf(a, b))
            assertEquals("$t", a + b, t.answer.toInt())
            assertTrue("$t", a + b < 20)
        }
        val t = all(6).first { it.question == "7 + 6" }
        assertEquals("6 + 6 = 12, dann noch 1 dazu.", t.tip.replace('\u00A0', ' '))
    }

    /** Beim ersten Fehler kommt der Tipp, danach heißt es „Richtig ist …“; in der Liste am Ende steht die Lösung allein. */
    @Test
    fun feedbackReadsWell() {
        for (level in 1..6) for (t in all(level)) {
            assertTrue("$t", t.solution.isNotEmpty() && !t.solution.endsWith("."))
            assertTrue("$t", t.tip.last() in ".!?")
            assertEquals(t.solution, t.review)
            // Der Tipp sagt nie „1 Paare“ oder „0 dazu“.
            assertTrue("$t", !Regex("(^|\\D)0 dazu|(^|\\D)1 (Paare|Kekse|Punkte)").containsMatchIn(t.question + t.tip + t.solution))
        }
        assertEquals("12, denn 6 + 6 = 12", all(1).first { it.answer == "12" }.solution.replace('\u00A0', ' '))
        assertEquals("6, denn 6 + 6 = 12", all(2).first { it.answer == "6" }.solution.replace('\u00A0', ' '))
    }

    @Test
    fun explanation() {
        val e = Explanations.DOUBLES
        assertEquals(Picture.TwoGroups(4, 4), e.steps[0].picture)
        assertEquals("16", e.tryIt.label(e.tryIt.answer))
        assertEquals(Grade.VS1, Topics.byOp(Op.DOUBLES).grade)
    }
}
