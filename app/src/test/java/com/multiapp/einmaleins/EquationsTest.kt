package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EquationsTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.EQUATIONS, level, it) }

    /** Rechnet Ausdrücke wie „5x − 12“ oder „x : 4“ von links nach rechts aus. */
    private fun value(term: String, x: Int): Int {
        val parts = term.trim().split(' ')
        fun one(s: String) = when { s == "x" -> x; s.endsWith("x") -> s.dropLast(1).toInt() * x; else -> s.toInt() }
        var v = one(parts[0])
        for (i in 1 until parts.size step 2) {
            val n = one(parts[i + 1])
            v = when (parts[i]) { "+" -> v + n; "−" -> v - n; ":" -> { assertEquals(0, v % n); v / n }; else -> error(term) }
        }
        return v
    }
    private fun plain(s: String) = s.replace('\u00A0', ' ')

    @Test
    fun namesAndStars() {
        assertEquals("stars_gleichung_6", Op.EQUATIONS.starsKey(6))
        assertEquals("Plus und Minus", Op.EQUATIONS.tableTitle(1))
        assertEquals("Zahlenrätsel", Op.EQUATIONS.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.EQUATIONS, level, Random(s)).size)
    }

    /** Die Lösung eingesetzt stimmt, und jede andere Zahl nicht. */
    @Test
    fun exactlyOneSolution() {
        for (level in listOf(1, 2, 3, 5)) for (t in all(level)) {
            val (left, right) = plain(t.question).substringBefore('\n').split(" = ")
            val x = t.answer.toInt()
            assertTrue("$t", x > 0)
            assertEquals("$t", value(left, x), value(right, x))
            if (':' !in left) for (other in 0..60) if (other != x) assertTrue("$t", value(left, other) != value(right, other))
        }
    }

    @Test
    fun simplifying() {
        for (t in all(4)) {
            val term = plain(t.question).substringBefore(" = ?")
            for (x in listOf(2, 3, 7)) {
                assertEquals("$t", value(term, x), value(plain(t.answer), x))
                val same = t.choices!!.filter { '²' !in it }.count { value(plain(it), x) == value(term, x) }
                assertEquals("$t mit $x", 1, same)
            }
        }
    }

    @Test
    fun riddles() {
        for (t in all(6)) {
            val q = t.question; val x = t.answer.toInt(); val n = Regex("\\d+").findAll(q).map { it.value.toInt() }.toList()
            val expected = when {
                "Hälfte" in q -> n[0] * 2
                "Doppelte" in q -> (n[1] - n[0]) / 2
                "mal" in q -> (n[2] - n[1]) / n[0]
                else -> n[1] + n[0]
            }
            assertEquals("$t", expected, x)
        }
    }

    @Test
    fun choicesAndFeedback() {
        for (level in 1..6) for (t in all(level)) {
            t.choices?.let { c -> assertTrue("$t", c.size == 3 && c.distinct().size == 3 && t.answer in c) }
            assertTrue("$t", t.tip.last() in ".!?" && !t.solution.endsWith("."))
            assertTrue("$t", t.question.length <= 62)
            assertEquals(t.solution, t.review)
        }
    }

    @Test
    fun explanation() {
        val e = Explanations.EQUATIONS
        assertTrue(e.steps[0].picture is Picture.Scale)
        assertEquals(4, e.tryIt.answer)
        assertEquals(Grade.MS3, Topics.byOp(Op.EQUATIONS).grade)
        assertEquals("Tresor", Worlds.forOp(Op.EQUATIONS)!!.sticker)
    }
}
