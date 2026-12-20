package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DivisionTest {
    private fun div(a: Int, b: Int) = Fact(a, b, Op.DIVIDE)

    @Test
    fun calculatesAndShowsDivision() {
        assertEquals(7, div(28, 4).result)
        assertEquals("28 : 4", div(28, 4).question)
        assertEquals("4 × 7", Fact(4, 7).question)
    }

    @Test
    fun tableHasAllTenTasksWithoutRemainder() {
        for (n in 1..10) {
            val facts = Fact.forTable(n, Random(1), Op.DIVIDE)
            assertEquals((1..10).toSet(), facts.map { it.result }.toSet())
            assertEquals(10, facts.size)
            assertTrue(facts.all { it.b == n && it.a % it.b == 0 })
        }
    }

    @Test
    fun mixedIsUniqueAndWithoutRemainder() {
        val facts = Fact.mixed(15, Random(5), Op.DIVIDE)
        assertEquals(15, facts.map { it.key }.toSet().size)
        assertTrue(facts.all { it.op == Op.DIVIDE && it.a % it.b == 0 && it.b in 2..10 && it.result in 2..10 })
    }

    @Test
    fun keysAreSeparateFromMultiplication() {
        assertEquals("28:4", div(28, 4).key)
        assertNotEquals(div(28, 4).key, div(28, 7).key)
        assertEquals(div(28, 4), Fact.fromKey("28:4"))
        assertEquals(Op.MULTIPLY, Fact.fromKey("3x7")!!.op)
    }

    @Test
    fun brokenKeysAreIgnored() {
        for (key in listOf("", "28", "28:0", "29:4", "a:b", "1:2:3")) assertNull(key, Fact.fromKey(key))
    }

    @Test
    fun hintUsesMultiplicationWithoutTellingTheResult() {
        assertEquals("Denk an Malnehmen: 4 × ? = 28", div(28, 4).hint())
        assertEquals("Geteilt durch 1 ändert die Zahl nicht.", div(7, 1).hint())
        assertEquals("Geteilt durch 10: einfach eine 0 weglassen!", div(70, 10).hint())
    }

    @Test
    fun wrongAnswerIsAskedAgain() {
        val session = QuizSession(listOf(div(28, 4)))
        assertFalse(session.answer(6))
        assertTrue(session.answer(7))
        assertEquals(setOf(div(28, 4)), session.missedFacts)
    }

    @Test
    fun existingStarsKeepTheirName() {
        assertEquals("stars_4", Op.MULTIPLY.starsKey(4))
        assertEquals("stars_div_4", Op.DIVIDE.starsKey(4))
    }
}
