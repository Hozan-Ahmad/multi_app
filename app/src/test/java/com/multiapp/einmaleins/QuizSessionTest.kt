package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuizSessionTest {

    @Test
    fun tableContainsAllTenFacts() {
        val facts = Fact.forTable(7, Random(1))
        assertEquals(10, facts.size)
        assertEquals((1..10).map { it * 7 }.toSet(), facts.map { it.result }.toSet())
    }

    @Test
    fun perfectRoundGivesThreeStars() {
        val session = QuizSession(listOf(Fact(2, 3), Fact(4, 5)))
        assertTrue(session.answer(6))
        assertTrue(session.answer(20))
        assertTrue(session.isFinished)
        assertEquals(3, session.stars())
        assertEquals(2, session.firstTry)
    }

    @Test
    fun wrongAnswerIsAskedAgainUntilSolved() {
        val session = QuizSession(listOf(Fact(3, 7), Fact(2, 2)))
        assertFalse(session.answer(20))
        assertEquals(Fact(2, 2), session.current)
        assertTrue(session.answer(4))
        assertEquals(Fact(3, 7), session.current)
        assertTrue(session.answer(21))
        assertTrue(session.isFinished)
        assertEquals(1, session.firstTry)
        assertEquals(2, session.stars())
        assertEquals(setOf(Fact(3, 7)), session.missedFacts)
    }

    @Test
    fun keyIgnoresOrder() {
        assertEquals(Fact(7, 3).key, Fact(3, 7).key)
        assertEquals(Fact(3, 7), Fact.fromKey("3x7"))
    }

    @Test
    fun mixedHasNoDuplicates() {
        val facts = Fact.mixed(15, Random(5))
        assertEquals(15, facts.size)
        assertEquals(15, facts.map { it.key }.toSet().size)
    }

    @Test
    fun hintUsesRepeatedAddition() {
        assertEquals("3 × 8 = 8 + 8 + 8", Fact(8, 3).hint())
    }
}

class ChimeTest {
    @Test
    fun correctChimeIsShortAndAudible() {
        val samples = Chime.samples(Sound.RIGHT)
        val seconds = samples.size.toDouble() / Chime.SAMPLE_RATE
        assertTrue("Ton soll kurz sein, war $seconds s", seconds in 0.3..1.0)
        assertTrue("Ton soll hörbar sein", samples.maxOf { kotlin.math.abs(it.toInt()) } > 3000)
    }
}
