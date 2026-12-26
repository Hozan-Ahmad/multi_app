package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldsTest {
    @Test
    fun keyStaysTheSame() {
        assertEquals("sticker_abenteuer_MULTIPLY", Worlds.stickerKey(Op.MULTIPLY))
    }

    @Test
    fun everyTopicHasAtMostOneWorld() {
        assertEquals(Worlds.ALL.size, Worlds.ALL.map { it.op }.distinct().size)
        assertNotNull(Worlds.forOp(Op.CLOCK))
        assertNull(Worlds.forOp(Op.PYTHAGORAS))
    }

    @Test
    fun albumShowsOwnAndEarlierTopics() {
        assertTrue(Worlds.album(Grade.VS1) { 0 }.isEmpty())
        val all = listOf(Op.MULTIPLY, Op.CLOCK, Op.MONEY)
        assertEquals(all, Worlds.album(Grade.VS2) { 0 }.map { it.op })
        assertEquals(all, Worlds.album(Grade.MS4) { 0 }.map { it.op })
    }

    @Test
    fun collectedStickersOfOtherGradesStayVisible() {
        assertEquals(listOf(Op.CLOCK), Worlds.album(Grade.VS1) { if (it == Op.CLOCK) 1 else 0 }.map { it.op })
    }

    @Test
    fun stickerTexts() {
        val w = Worlds.forOp(Op.MULTIPLY)!!
        assertEquals("Neuer Sticker: Baumhaus!", Worlds.stickerText(w, 1))
        assertEquals("Schon 3-mal am Baumhaus!", Worlds.stickerText(w, 3))
        assertEquals("Schon 2-mal am Zug!", Worlds.stickerText(Worlds.forOp(Op.CLOCK)!!, 2))
    }
}
