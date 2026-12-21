package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PlusMinus1000Test {
    private val op = Op.PLUS_MINUS_1000
    private fun plus(a: Int, b: Int) = Fact(a, b, op)
    private fun minus(a: Int, b: Int) = Fact(a, b, op, minus = true)
    private fun many(level: Int) = Fact.plusMinus1000(level, 500, Random(level))

    @Test
    fun namesAndStars() {
        assertEquals(8, op.units)
        assertEquals(24, op.maxStars)
        assertEquals("stars_pm1000_8", op.starsKey(8))
        assertEquals("Minus mit Übertrag", op.tableTitle(8))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyTaskStaysInRangeAndKeepsItsTopicWhenSaved() {
        for (n in 1..op.units) {
            for (f in many(n)) {
                assertTrue("$f", f.a in 100..1000 && f.b >= 10 && f.result in 1..1000)
                assertEquals(n % 2 == 0, f.minus)
                assertEquals(if (f.minus) f.a - f.b else f.a + f.b, f.result)
                assertEquals(f, Fact.fromKey(f.key))
            }
        }
        for (n in 1..6) for (f in Fact.plusMinus100Level(n)) assertEquals(f, Fact.fromKey(f.key))
    }

    @Test
    fun levelsHaveTheRightDifficulty() {
        fun carries(f: Fact): Boolean = if (f.minus) f.a % 10 < f.b % 10 || f.a % 100 < f.b % 100
        else f.a % 10 + f.b % 10 >= 10 || f.a % 100 + f.b % 100 >= 100
        for (n in 1..2) assertTrue(many(n).all { it.b % 100 == 0 })
        for (n in 3..4) assertTrue(many(n).all { it.b in 10..90 && it.b % 10 == 0 })
        for (n in 5..6) assertTrue(many(n).all { it.b % 10 > 0 && !carries(it) })
        for (n in 7..8) assertTrue(many(n).all { it.b % 10 > 0 && carries(it) })
    }

    @Test
    fun roundsHaveDifferentTasks() {
        for (n in 1..op.units) for (seed in 1..50) {
            assertEquals(10, Fact.forTable(n, Random(seed), op).map { it.key }.toSet().size)
        }
    }

    @Test
    fun mixedUsesPlusAndMinusFromSmallAndBigSteps() {
        val facts = Fact.mixed(15, Random(4), op)
        assertEquals(15, facts.map { it.key }.toSet().size)
        assertTrue(facts.any { it.minus } && facts.any { !it.minus })
        assertTrue(facts.any { it.b % 100 == 0 } && facts.any { it.b % 10 > 0 })
    }

    @Test
    fun hints() {
        assertEquals("Nur die Hunderter ändern sich: 3 Hunderter + 2 Hunderter = 5 Hunderter.", plus(347, 200).hint())
        assertEquals("Nur die Hunderter ändern sich: 5 Hunderter − 2 Hunderter = 3 Hunderter.", minus(547, 200).hint())
        assertEquals("Nur die Zehner ändern sich: 4 Zehner + 3 Zehner = 7 Zehner.", plus(347, 30).hint())
        assertEquals("Rechne in Zehnern: 37 Zehner + 5 Zehner = 42 Zehner.", plus(374, 50).hint())
        assertEquals("Rechne in Zehnern: 40 Zehner − 3 Zehner = 37 Zehner.", minus(405, 30).hint())
        assertEquals("Schritt für Schritt:\n347 + 200 = 547\n547 + 80 = 627\n627 + 5 = 632", plus(347, 285).hint())
        assertEquals("Schritt für Schritt:\n632 − 80 = 552\n552 − 5 = 547", minus(632, 85).hint())
        assertEquals("Schritt für Schritt:\n632 − 200 = 432\n432 − 5 = 427", minus(632, 205).hint())
    }

    @Test
    fun explanationColoursWhatIsAddedOrTakenAway() {
        val s = Explanations.PLUS_MINUS_1000.steps
        assertEquals(Picture.HundredsTensOnes(243, 125), s[1].picture)
        assertEquals(listOf("125"), s[1].formula.filter { it.colored }.map { it.text })
        assertEquals(Picture.HundredsTensOnes(356, 124, minus = true), s[2].picture)
        assertEquals(listOf("124"), s[2].formula.filter { it.colored }.map { it.text })
        assertTrue(Explanations.PLUS_MINUS_1000.tryIt.check(425))
    }
}
