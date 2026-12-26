package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WrittenDivideTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.WRITTEN_DIVIDE, level, it) }
    private fun numbers(t: SchoolTask) = t.question.replace("\u00A0", "").split(" : ").map { it.toInt() }
    private fun plain(s: String) = s.replace("\u00A0", "")

    /** Die Reste nach jeder Ziffer, ohne den letzten. */
    private fun between(n: Int, d: Int): List<Int> {
        var rest = 0
        return "$n".map { rest = (rest * 10 + it.digitToInt()) % d; rest }.dropLast(1)
    }

    @Test
    fun namesAndStars() {
        assertEquals("stars_wdiv_6", Op.WRITTEN_DIVIDE.starsKey(6))
        assertEquals("Mit Nullen", Op.WRITTEN_DIVIDE.tableTitle(1))
        assertEquals("Durch Zehnerzahl", Op.WRITTEN_DIVIDE.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.WRITTEN_DIVIDE, level, Random(s)).size)
    }

    @Test
    fun answersAreRight() {
        for (level in 1..6) for (t in all(level)) {
            val (n, d) = numbers(t)
            assertTrue("$t", n < 10_000 && t.tip.endsWith("."))
            assertEquals(t.solution, t.review)
            if (level == 5) {
                assertEquals("$t", "${n / d} Rest ${n % d}", t.answer.replace('\u00A0', ' '))
                assertEquals("$t", "$n:$d=${n / d}Rest${n % d}", plain(t.solution).replace(" ", ""))
            } else {
                assertEquals("$t", 0, n % d)
                assertEquals("$t", n / d, t.answer.toInt())
                assertEquals("$t", "$n:$d=${n / d}", plain(t.solution))
                assertTrue("$t", t.choices == null)
            }
        }
    }

    @Test
    fun levelsGetHarder() {
        for (t in all(1)) numbers(t).let { (n, d) -> assertTrue("$t", d in 2..9 && n / d % 10 == 0 && n / d in 20..900) }
        for (t in all(2)) numbers(t).let { (n, d) -> assertTrue("$t", n in 20..99 && d in 2..9 && n / d in 11..49 && n / d % 10 != 0) }
        for (t in all(3)) numbers(t).let { (n, d) -> assertTrue("$t", n in 200..999 && "$n".all { it.digitToInt() % d == 0 }) }
        for (t in all(4)) numbers(t).let { (n, d) -> assertTrue("$t", n in 100..999 && d in 2..9 && n / d >= 100 && between(n, d).any { it > 0 }) }
        for (t in all(5)) numbers(t).let { (n, d) -> assertTrue("$t", n in 100..999 && d in 2..9 && n / d >= 100 && n % d > 0) }
        for (t in all(6)) numbers(t).let { (n, d) -> assertTrue("$t", d in 20..90 && d % 10 == 0 && n / d in 12..99 && n / d % 10 != 0) }
        // Die Null im Ergebnis (612 : 3 = 204) muss vorkommen, sonst wird sie nie geübt.
        assertTrue(all(4).any { '0' in it.answer })
    }

    @Test
    fun choices() {
        for (t in all(5)) {
            assertEquals("$t", 3, t.choices!!.distinct().size)
            assertEquals("$t", 1, t.choices!!.count { it == t.answer })
        }
        for (i in 0..2) assertTrue(all(5).count { it.choices!!.indexOf(it.answer) == i } > 300)
    }

    /** Unter der Zahl steht nach jeder Ziffer der Rest mit der heruntergeholten Ziffer, zuletzt der Rest allein. */
    @Test
    fun partials() {
        assertEquals(listOf(1 to 14, 2 to 21, 2 to 0), Picture.WrittenDivide(741, 3).partials())
        assertEquals(listOf(1 to 14, 2 to 25, 2 to 1), Picture.WrittenDivide(745, 3).partials())
        assertEquals(listOf(1 to 3, 2 to 9, 2 to 0), Picture.WrittenDivide(639, 3).partials())
    }

    @Test
    fun explanation() {
        val e = Explanations.WRITTEN_DIVIDE
        assertEquals(listOf(Picture.WrittenDivide(639, 3), Picture.WrittenDivide(741, 3), Picture.WrittenDivide(745, 3)), e.steps.map { it.picture })
        assertEquals(126, e.tryIt.answer)
        assertEquals(Grade.VS4, Topics.byOp(Op.WRITTEN_DIVIDE).grade)
    }
}
