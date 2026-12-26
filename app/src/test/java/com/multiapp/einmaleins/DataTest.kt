package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DataTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.DATA, level, it) }
    private fun numbers(s: String) = Regex("\\d+").findAll(s).map { it.value.toInt() }.toList()

    @Test
    fun namesAndStars() {
        assertEquals("stars_daten_6", Op.DATA.starsKey(6))
        assertEquals("Mittelwert", Op.DATA.tableTitle(1))
        assertEquals("In Prozent", Op.DATA.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.DATA, level, Random(s)).size)
    }

    @Test
    fun meanMedianRange() {
        for (t in all(1)) { val n = numbers(t.question); assertEquals("$t", n.sum(), t.answer.toInt() * n.size); assertTrue("$t", n.distinct().size > 1) }
        for (t in all(2)) { val n = numbers(t.question); assertEquals("$t", 1, n.size % 2); assertEquals("$t", n.sorted()[n.size / 2], t.answer.toInt()); assertTrue("$t", n != n.sorted()) }
        for (t in all(3)) { val n = numbers(t.question); assertEquals("$t", n.max() - n.min(), t.answer.toInt()) }
    }

    @Test
    fun dice() {
        for (t in all(4)) {
            val q = t.question; val n = numbers(q).firstOrNull() ?: 0
            val hits = (1..6).count {
                when {
                    "ungerade" in q -> it % 2 == 1
                    "gerade" in q -> it % 2 == 0
                    "kleiner" in q -> it < n
                    "größer" in q -> it > n
                    else -> it == n
                }
            }
            assertEquals("$t", "$hits/6", t.answer)
        }
    }

    @Test
    fun balls() {
        for (t in all(5)) {
            val p = t.picture as Picture.Balls
            assertEquals("$t", "${if ("farbige" in t.question) p.colored else p.pale}/${p.colored + p.pale}", t.answer)
        }
        for (part in listOf("farbige", "helle")) assertTrue(all(5).any { part in it.question })
    }

    @Test
    fun percent() {
        for (t in all(6)) {
            val (part, whole) = numbers(t.question)
            assertEquals("$t", part * 100, t.answer.toInt() * whole)
            assertTrue("$t", part in 1 until whole)
        }
    }

    @Test
    fun choicesAndFeedback() {
        for (level in 1..6) for (t in all(level)) {
            t.choices?.let { c -> assertTrue("$t", c.size == 3 && c.distinct().size == 3 && t.answer in c) }
            assertTrue("$t", t.tip.last() in ".!?" && !t.solution.endsWith("."))
            assertTrue("$t", t.question.length <= 62)
        }
    }

    @Test
    fun explanation() {
        val e = Explanations.DATA
        val bars = e.steps[0].picture as Picture.Bars
        assertEquals(bars.values.sum(), bars.mean * bars.values.size)
        assertEquals(5, e.tryIt.answer)
        assertEquals(Grade.MS4, Topics.byOp(Op.DATA).grade)
        assertEquals("Pokal", Worlds.forOp(Op.DATA)!!.sticker)
    }
}
