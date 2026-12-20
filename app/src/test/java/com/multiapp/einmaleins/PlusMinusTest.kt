package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PlusMinusTest {
    private fun level(n: Int, seed: Int = 1) = Fact.forTable(n, Random(seed), Op.PLUS_MINUS)

    @Test
    fun plusAndMinusResultsAndQuestions() {
        assertEquals(13, Fact(8, 5, Op.PLUS_MINUS).result)
        assertEquals("8 + 5", Fact(8, 5, Op.PLUS_MINUS).question)
        assertEquals(8, Fact(13, 5, Op.PLUS_MINUS, minus = true).result)
        assertEquals("13 − 5", Fact(13, 5, Op.PLUS_MINUS, minus = true).question)
    }

    @Test
    fun keysRoundTripAndDoNotClashWithOtherOps() {
        val plus = Fact(8, 5, Op.PLUS_MINUS)
        val minus = Fact(13, 5, Op.PLUS_MINUS, minus = true)
        assertEquals("8+5", plus.key)
        assertEquals("13-5", minus.key)
        assertEquals(plus, Fact.fromKey("8+5"))
        assertEquals(minus, Fact.fromKey("13-5"))
        assertEquals(Op.MULTIPLY, Fact.fromKey("3x7")!!.op)
        assertEquals(Op.DIVIDE, Fact.fromKey("28:4")!!.op)
        assertNull(Fact.fromKey("5-9")) // Ergebnis wäre negativ
        assertNull(Fact.fromKey("+5"))
    }

    @Test
    fun plusUpToTen() {
        for (seed in 1..20) for (f in level(1, seed)) {
            assertTrue(!f.minus && f.a >= 1 && f.b >= 1 && f.result <= 10)
        }
    }

    @Test
    fun minusUpToTen() {
        for (seed in 1..20) for (f in level(2, seed)) {
            assertTrue(f.minus && f.a <= 10 && f.b >= 1 && f.result >= 1)
        }
    }

    @Test
    fun plusOverTen() {
        for (seed in 1..20) for (f in level(3, seed)) {
            assertTrue(!f.minus && f.a in 2..9 && f.b in 2..9 && f.result in 11..18)
        }
    }

    @Test
    fun minusOverTen() {
        for (seed in 1..20) for (f in level(4, seed)) {
            assertTrue(f.minus && f.a in 11..18 && f.b in 2..9 && f.result in 2..9)
        }
    }

    @Test
    fun roundsHaveTenDifferentTasks() {
        for (n in 1..4) {
            val facts = level(n)
            assertEquals(10, facts.size)
            assertEquals(10, facts.map { it.key }.toSet().size)
        }
    }

    @Test
    fun mixedTakesAllLevels() {
        val facts = Fact.mixed(15, Random(3), Op.PLUS_MINUS)
        assertEquals(15, facts.size)
        assertEquals(15, facts.map { it.key }.toSet().size)
        assertTrue(facts.all { it.op == Op.PLUS_MINUS && it.result in 0..20 })
    }

    @Test
    fun levelsAndStars() {
        assertEquals(4, Op.PLUS_MINUS.units)
        assertEquals(12, Op.PLUS_MINUS.maxStars)
        assertEquals(30, Op.MULTIPLY.maxStars)
        assertEquals("Minus über die 10", Op.PLUS_MINUS.tableTitle(4))
        assertEquals("stars_pm_2", Op.PLUS_MINUS.starsKey(2))
        assertEquals("stars_3", Op.MULTIPLY.starsKey(3)) // alte Schlüssel bleiben
        assertEquals("stars_div_3", Op.DIVIDE.starsKey(3))
    }

    @Test
    fun hintsUseTheTen() {
        assertEquals("8 + 2 = 10, dann noch 3 dazu: 13", Fact(8, 5, Op.PLUS_MINUS).hint())
        assertEquals("13 − 3 = 10, dann noch 2 weg: 8", Fact(13, 5, Op.PLUS_MINUS, minus = true).hint())
    }
}
