package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoundGainTest {
    @Test
    fun order() {
        assertEquals("Diese Aufgaben kannst du jetzt: 7 × 8, 6 × 9", RoundGain.text(listOf("7 × 8", "6 × 9"), 2, 1, 2, 3))
        assertEquals("2 schwierige Aufgaben geschafft!", RoundGain.text(emptyList(), 2, 1, 2, 3))
        assertEquals("Neuer Rekord: 2 Sterne!", RoundGain.text(emptyList(), 0, 1, 2, 3))
        assertEquals("3 Aufgaben hast du nach einem Fehler doch noch geschafft.", RoundGain.text(emptyList(), 0, 2, 2, 3))
        assertNull(RoundGain.text(emptyList(), 0, 3, 3, 0))
    }

    @Test
    fun firstStarsAreNoRecord() = assertNull(RoundGain.text(emptyList(), 0, 0, 3, 0))

    @Test
    fun singular() {
        assertEquals("Diese Aufgabe kannst du jetzt: 7 × 8", RoundGain.text(listOf("7 × 8"), 0, 0, 0, 0))
        assertEquals("1 schwierige Aufgabe geschafft!", RoundGain.text(emptyList(), 1, 0, 0, 0))
        assertEquals("1 Aufgabe hast du nach einem Fehler doch noch geschafft.", RoundGain.text(emptyList(), 0, 0, 0, 1))
    }

    @Test
    fun atMostFive() =
        assertTrue(RoundGain.text((1..7).map { "$it × 9" }, 0, 0, 0, 0)!!.endsWith("5 × 9 und 2 weitere"))

    @Test
    fun hardIsNotKnown() {
        val f = Fact(7, 8)
        assertEquals(emptyList<Fact>(), RoundGain.newlyKnown(mapOf(f to Mastery.HARD), mapOf(f to Mastery.HARD)))
        assertEquals(emptyList<Fact>(), RoundGain.newlyKnown(mapOf(f to Mastery.KNOWN), mapOf(f to Mastery.KNOWN)))
        assertEquals(listOf(f), RoundGain.newlyKnown(mapOf(f to Mastery.LEARNING), mapOf(f to Mastery.KNOWN)))
    }

    @Test
    fun swappedTaskCountsOnce() {
        val before = mapOf(Fact(7, 8) to Mastery.LEARNING, Fact(8, 7) to Mastery.LEARNING)
        assertEquals(1, RoundGain.newlyKnown(before, before.mapValues { Mastery.KNOWN }).size)
    }
}
