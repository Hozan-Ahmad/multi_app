package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MemoryTest {
    private fun game() = Memory((1..6).map { MemoryPair(Fact(it, 2)) }, Random(1))
    private fun Memory.card(pair: Int, isTask: Boolean) = cards.indexOfFirst { it.pair == pairs[pair] && it.isTask == isTask }

    @Test
    fun twelveCardsWithEveryPairOnce() {
        val g = game()
        assertEquals(12, g.cards.size)
        assertEquals(6, g.cards.filter { it.isTask }.map { it.pair }.distinct().size)
        assertEquals(6, g.cards.filter { !it.isTask }.map { it.pair }.distinct().size)
        assertTrue(g.cards.indices.none { g.isOpen(it) })
    }

    @Test
    fun matchStaysOpenInEitherOrder() {
        for (taskFirst in listOf(true, false)) {
            val g = game()
            assertEquals(Tap.OPENED, g.tap(g.card(0, taskFirst)))
            assertEquals(0, g.attempts)
            assertEquals(Tap.MATCH, g.tap(g.card(0, !taskFirst)))
            assertEquals(1, g.attempts)
            assertEquals(1, g.found)
            assertTrue(g.isFound(g.card(0, true)) && g.isFound(g.card(0, false)))
            assertEquals(Tap.IGNORED, g.tap(g.card(0, true)))
        }
    }

    @Test
    fun secondCardOfSameColourStaysClosed() {
        val g = game()
        g.tap(g.card(0, true))
        assertEquals(Tap.SAME_COLOUR, g.tap(g.card(1, true)))
        assertFalse(g.isOpen(g.card(1, true)))
        assertEquals(Tap.IGNORED, g.tap(g.card(0, true)))
        assertEquals(0, g.attempts)
        assertEquals(Tap.MATCH, g.tap(g.card(0, false)))
    }

    @Test
    fun missStaysOpenUntilClosedOrNextCard() {
        val g = game()
        val a = g.card(0, true)
        val b = g.card(1, false)
        g.tap(a)
        assertEquals(Tap.MISS, g.tap(b))
        assertTrue(g.missOpen && g.isOpen(a) && g.isOpen(b))
        assertEquals("1 × 2 ist nicht 4.", g.missText())
        assertEquals(Tap.IGNORED, g.tap(b))
        assertTrue(g.missOpen)
        val next = g.card(2, true)
        assertEquals(Tap.OPENED, g.tap(next))
        assertFalse(g.missOpen || g.isOpen(a) || g.isOpen(b))
        assertTrue(g.isOpen(next))
        g.tap(a) // gleiche Farbe
        g.tap(b)
        g.closeMiss()
        assertTrue(g.cards.indices.none { g.isOpen(it) })
        assertEquals(2, g.attempts)
        g.closeMiss()
        assertNull(g.missText())
    }

    @Test
    fun closeMissKeepsASingleOpenCard() {
        val g = game()
        g.tap(g.card(0, true))
        g.closeMiss()
        assertTrue(g.isOpen(g.card(0, true)))
    }

    @Test
    fun finishedAfterSixPairs() {
        val g = game()
        for (i in 0 until 6) {
            assertFalse(g.isFinished)
            g.tap(g.card(i, true))
            g.tap(g.card(i, false))
        }
        assertTrue(g.isFinished)
        assertEquals(6, g.attempts)
    }

    @Test
    fun everyTopicAndLevelGivesSixUnambiguousPairs() {
        for (op in MemoryTasks.OPS) {
            val usable = (1..MemoryTasks.levelCount(op)).toList()
            for (levels in usable.map { listOf(it) } + listOf(usable)) for (seed in 0 until 100) {
                val pairs = MemoryTasks.draw(op, levels, Random(seed))
                val where = "$op $levels $seed"
                assertEquals(where, 6, pairs.size)
                assertEquals(where, 6, pairs.map { it.answer }.distinct().size)
                for (p in pairs) assertEquals(where, listOf(p), pairs.filter { p.task.isRight(it.answer) })
                val clocks = pairs.mapNotNull { it.task.picture as? Picture.Clock }
                assertEquals(where, clocks.size, clocks.map { it.hour % 12 * 60 + it.minute }.distinct().size)
                assertEquals(where, if (op == Op.CLOCK) 6 else 0, clocks.size)
            }
        }
    }

    @Test
    fun levelsWithStarsAreUsed() {
        assertEquals(listOf(3, 7), MemoryTasks.levels(Op.MULTIPLY) { if (it == 3 || it == 7) 1 else 0 })
        assertEquals(listOf(2), MemoryTasks.levels(Op.DIVIDE) { 0 })
        // Uhrzeit: Stufe 5 und 6 passen nicht auf Karten.
        assertEquals(listOf(4), MemoryTasks.levels(Op.CLOCK) { if (it >= 4) 3 else 0 })
        assertEquals(listOf(1), MemoryTasks.levels(Op.CLOCK) { if (it >= 5) 3 else 0 })
        val pairs = MemoryTasks.draw(Op.MULTIPLY, listOf(3), Random(5))
        assertTrue(pairs.all { val f = it.task as Fact; f.a == 3 || f.b == 3 })
    }

    @Test
    fun clockMissDoesNotNameTheRightTime() {
        val a = SchoolTasks.create(Op.CLOCK, 1, 1)
        val b = generateSequence(2) { it + 1 }.map { SchoolTasks.create(Op.CLOCK, 2, it) }.first()
        val g = Memory(listOf(MemoryPair(a), MemoryPair(b)), Random(1))
        g.tap(g.card(0, true))
        g.tap(g.card(1, false))
        assertEquals("Diese Uhr zeigt nicht „${b.answer}“.", g.missText())
    }

    @Test
    fun recordTexts() {
        assertEquals("Das ist dein erster Rekord!", Memory.recordText(9, null))
        assertEquals("Neuer Rekord! Vorher waren es 9 Versuche.", Memory.recordText(8, 9))
        assertEquals("Genau wie dein Rekord!", Memory.recordText(9, 9))
        assertEquals("Dein Rekord: 8 Versuche", Memory.recordText(9, 8))
    }
}
