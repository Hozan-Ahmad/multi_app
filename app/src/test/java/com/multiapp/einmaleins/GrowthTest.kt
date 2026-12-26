package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GrowthTest {
    @Test
    fun stagesByRounds() {
        assertEquals(Growth.BABY, Growth.of(0))
        assertEquals(Growth.BABY, Growth.of(4))
        assertEquals(Growth.CHILD, Growth.of(5))
        assertEquals(Growth.BIG, Growth.of(39))
        assertEquals(Growth.HERO, Growth.of(5000))
    }

    @Test
    fun everyStageIsAnnouncedExactlyOnce() {
        assertEquals(Growth.entries.drop(1), (0..200).mapNotNull { Growth.reachedWith(it) })
        assertNull(Growth.reachedWith(0))
        for (r in 1..200) assertEquals(Growth.of(r) != Growth.of(r - 1), Growth.reachedWith(r) != null)
        assertTrue(Growth.entries.drop(1).all { it.news.isNotEmpty() })
    }

    @Test
    fun neverShrinks() {
        for (r in 1..200) assertTrue(Growth.of(r) >= Growth.of(r - 1) && Growth.of(r).size >= Growth.of(r - 1).size)
    }

    @Test
    fun oldStarsCount() {
        assertEquals(Growth.BABY, Growth.of(Growth.startRounds(0)))
        assertEquals(Growth.BIG, Growth.of(Growth.startRounds(30)))
    }

    @Test
    fun lineNamesTheNextStage() {
        assertEquals("Noch 5 Runden bis „Kind“", Growth.line(0))
        assertEquals("Noch 1 Runde bis „Kind“", Growth.line(4))
        assertEquals("Noch 25 Runden bis „Stark“", Growth.line(15))
        assertEquals("Dein Tier hat alles geschafft!", Growth.line(90))
    }
}
