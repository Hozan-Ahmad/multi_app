package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import kotlin.random.Random

class PowersTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.POWERS, level, it) }
    private val high = "⁰¹²³⁴⁵⁶⁷⁸⁹"

    /** Rechnet Ausdrücke wie „(−2)³“, „3 · 10⁴“ oder „2⁵ : 2³“ von links nach rechts aus. */
    private fun value(s: String): BigDecimal {
        val parts = s.removeSuffix("= ?").replace('\u00A0', ' ').trim().split(' ')
        fun one(p: String): BigDecimal {
            val e = p.takeLastWhile { it in high }
            val base = p.dropLast(e.length).trim('(', ')').replace('−', '-').replace(',', '.').toBigDecimal()
            return if (e.isEmpty()) base else base.pow(e.map { high.indexOf(it) }.joinToString("").toInt())
        }
        var v = one(parts[0])
        for (i in 1 until parts.size step 2) v = if (parts[i] == "·") v * one(parts[i + 1]) else v.divide(one(parts[i + 1]))
        return v
    }

    @Test
    fun namesAndStars() {
        assertEquals("stars_potenz_6", Op.POWERS.starsKey(6))
        assertEquals("Ausrechnen", Op.POWERS.tableTitle(1))
        assertEquals("Große Zahlen", Op.POWERS.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.POWERS, level, Random(s)).size)
    }

    @Test
    fun answersAreRight() {
        for (level in 1..5) for (t in all(level)) assertEquals("$t", 0, value(t.question).compareTo(value(t.answer)))
        for (t in all(6)) assertEquals("$t", 0, BigDecimal(Regex("\\d+").find(t.question)!!.value).compareTo(value(t.answer)))
    }

    @Test
    fun onlyOneChoiceIsRight() {
        for (level in listOf(2, 4, 5, 6)) for (t in all(level)) {
            assertEquals("$t", 3, t.choices!!.map { value(it).stripTrailingZeros() }.distinct().size)
            assertTrue("$t", t.answer in t.choices!!)
        }
    }

    @Test
    fun bothRulesAndBothSigns() {
        assertTrue(all(5).any { ':' in it.question } && all(5).any { '·' in it.question })
        assertTrue(all(4).any { it.answer.startsWith("−") } && all(4).any { !it.answer.startsWith("−") })
    }

    @Test
    fun feedback() {
        for (level in 1..6) for (t in all(level)) {
            assertTrue("$t", t.tip.last() in ".!?" && !t.solution.endsWith("."))
            assertTrue("$t", t.question.length <= 62)
        }
    }

    @Test
    fun explanation() {
        assertEquals(9, Explanations.POWERS.tryIt.answer)
        assertEquals(Grade.MS4, Topics.byOp(Op.POWERS).grade)
        assertEquals("Mikroskop", Worlds.forOp(Op.POWERS)!!.sticker)
    }
}
