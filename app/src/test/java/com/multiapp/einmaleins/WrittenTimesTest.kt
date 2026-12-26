package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WrittenTimesTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.WRITTEN_TIMES, level, it) }
    private fun factors(t: SchoolTask) = t.question.split(" × ").map { it.toInt() }

    @Test
    fun namesAndStars() {
        assertEquals("stars_wmul_6", Op.WRITTEN_TIMES.starsKey(6))
        assertEquals("Mit Nullen", Op.WRITTEN_TIMES.tableTitle(1))
        assertEquals("Zwei Stellen", Op.WRITTEN_TIMES.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.WRITTEN_TIMES, level, Random(s)).size)
    }

    @Test
    fun answersAreRight() {
        for (level in 1..6) for (t in all(level)) {
            val (a, b) = factors(t)
            assertEquals("$t", a * b, t.answer.toInt())
            assertTrue("$t", t.choices == null && a * b < 10_000)
            assertTrue("$t", t.solution.replace("\u00A0", "") == "$a×$b=${a * b}")
            assertTrue("$t", t.tip.endsWith("."))
            assertEquals(t.solution, t.review)
        }
    }

    @Test
    fun levelsGetHarder() {
        for (t in all(1)) assertTrue("$t", factors(t).let { (a, b) -> a in 2..9 && (b % 10 == 0 && b in 20..900) })
        for (t in all(2)) assertTrue("$t", factors(t).let { (a, b) -> a in 12..99 && a % 10 != 0 && b in 2..9 })
        for (t in all(3)) assertTrue("$t", factors(t).let { (a, b) -> a in 100..999 && "$a".all { it.digitToInt() * b < 10 } })
        for (t in all(4)) assertTrue("$t", factors(t).let { (a, b) -> a in 100..999 && a % 10 * b >= 10 })
        for (t in all(5)) assertTrue("$t", factors(t).let { (a, b) -> a in 12..99 && a % 10 != 0 && b in 20..90 && b % 10 == 0 })
        for (t in all(6)) assertTrue("$t", factors(t).let { (a, b) -> a in 12..99 && b in 12..49 && b % 10 != 0 })
    }

    @Test
    fun tips() {
        fun tip(level: Int, wanted: (Int, Int) -> Boolean) =
            all(level).first { factors(it).let { (a, b) -> wanted(a, b) } }.let { factors(it) to it.tip.replace('\u00A0', ' ') }
        tip(4) { _, _ -> true }.let { (f, text) ->
            val e = f[0] % 10 * f[1]
            assertEquals("Einer zuerst: ${f[0] % 10} × ${f[1]} = $e. Schreib ${e % 10}, merk dir ${e / 10}.", text)
        }
        tip(6) { _, _ -> true }.let { (f, text) ->
            assertEquals("Zerlege: ${f[0]} × ${f[1] / 10 * 10} und ${f[0]} × ${f[1] % 10}. Zähl beides zusammen.", text)
        }
    }

    /** Merkzahlen stehen über der Stelle, zu der sie dazugezählt werden. */
    @Test
    fun carries() {
        assertEquals(listOf(1, 2, 0), Picture.WrittenTimes(247, 3).carries())
        assertEquals(listOf(0, 0, 0), Picture.WrittenTimes(213, 3).carries())
    }

    @Test
    fun explanation() {
        val e = Explanations.WRITTEN_TIMES
        assertEquals(Picture.WrittenTimes(213, 3), e.steps[0].picture)
        assertEquals(Picture.WrittenTimes(247, 3), e.steps[1].picture)
        assertEquals(256, e.tryIt.answer)
        assertEquals(Grade.VS4, Topics.byOp(Op.WRITTEN_TIMES).grade)
    }
}
