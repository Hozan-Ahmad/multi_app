package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PlusMinus100Test {
    private val op = Op.PLUS_MINUS_100
    private fun plus(a: Int, b: Int) = Fact(a, b, op)
    private fun minus(a: Int, b: Int) = Fact(a, b, op, minus = true)

    @Test
    fun namesAndStars() {
        assertEquals(6, op.units)
        assertEquals(18, op.maxStars)
        assertEquals("stars_pm100_6", op.starsKey(6))
        assertEquals("Minus über den Zehner", op.tableTitle(6))
        assertEquals("Plus und Minus bis\u00A020", Op.PLUS_MINUS.title)
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyTaskStaysInRangeAndKeepsItsTopicWhenSaved() {
        for (n in 1..op.units) {
            for (f in Fact.plusMinus100Level(n)) {
                assertTrue("$f", f.result in 1..100 && f.a in 10..100 && f.b >= 1)
                assertEquals(n % 2 == 0, f.minus)
                assertEquals(f, Fact.fromKey(f.key))
            }
        }
        for (n in 1..4) for (f in Fact.plusMinusLevel(n)) assertEquals(f, Fact.fromKey(f.key))
    }

    @Test
    fun levelsHaveTheRightDifficulty() {
        for (n in 1..2) assertTrue(Fact.plusMinus100Level(n).all { it.b % 10 == 0 })
        assertTrue(Fact.plusMinus100Level(3).all { it.b % 10 > 0 && it.a % 10 + it.b % 10 < 10 })
        assertTrue(Fact.plusMinus100Level(4).all { it.b % 10 > 0 && it.a % 10 >= it.b % 10 })
        assertTrue(Fact.plusMinus100Level(5).all { it.a % 10 + it.b % 10 >= 10 })
        assertTrue(Fact.plusMinus100Level(6).all { it.a % 10 < it.b % 10 })
    }

    @Test
    fun roundsHaveDifferentTasks() {
        for (n in 1..op.units) {
            val facts = Fact.forTable(n, Random(n), op)
            assertEquals(10, facts.map { it.key }.toSet().size)
        }
    }

    @Test
    fun mixedUsesEveryLevel() {
        val facts = Fact.mixed(15, Random(4), op)
        assertEquals(15, facts.map { it.key }.toSet().size)
        for (n in 1..op.units) assertTrue("Stufe $n", facts.any { it in Fact.plusMinus100Level(n) })
    }

    @Test
    fun hints() {
        assertEquals("Nur die Zehner ändern sich: 3 Zehner + 2 Zehner = 5 Zehner.", plus(34, 20).hint())
        assertEquals("Nur die Zehner ändern sich: 5 Zehner − 2 Zehner = 3 Zehner.", minus(54, 20).hint())
        assertEquals("47 + 20 = 67, dann noch 5 dazu: 72", plus(47, 25).hint())
        assertEquals("52 − 20 = 32, dann noch 5 weg: 27", minus(52, 25).hint())
        assertEquals("47 + 3 = 50, dann noch 2 dazu: 52", plus(47, 5).hint())
        assertEquals("52 − 2 = 50, dann noch 3 weg: 47", minus(52, 5).hint())
        assertEquals("Mach den Zehner voll: Nach 47 kommt der volle Zehner 50.", plus(47, 3).hint())
        assertEquals("Zähl von 50 aus 3 zurück.", minus(50, 3).hint())
    }

    @Test
    fun explanationColoursWhatIsAddedOrTakenAway() {
        val s = Explanations.PLUS_MINUS_100.steps
        assertEquals(Picture.TensOnes(34, 25), s[1].picture)
        assertEquals(listOf("25"), s[1].formula.filter { it.colored }.map { it.text })
        assertEquals(Picture.TensOnes(58, 23, minus = true), s[2].picture)
        assertEquals(listOf("23"), s[2].formula.filter { it.colored }.map { it.text })
        assertTrue(Explanations.PLUS_MINUS_100.tryIt.check(43))
    }
}
