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
    fun everyPrimarySchoolTopicHasAWorld() {
        val missing = Topics.ALL.filter { it.grade <= Grade.VS4 && Worlds.forOp(it.op) == null }
        assertTrue("ohne Welt: $missing", missing.isEmpty())
    }

    @Test
    fun picturesAndStickersAreAllDifferent() {
        for (part in listOf<(World) -> Any>({ it.background }, { it.goal }, { it.sticker })) {
            assertEquals(Worlds.ALL.size, Worlds.ALL.map(part).distinct().size)
        }
    }

    @Test
    fun albumShowsOwnAndEarlierTopics() {
        assertEquals(listOf(Op.PLUS_MINUS, Op.COMPARE, Op.DOUBLES, Op.SHAPES), Worlds.album(Grade.VS1) { 0 }.map { it.op })
        val all = listOf(Op.PLUS_MINUS, Op.COMPARE, Op.DOUBLES, Op.SHAPES, Op.MULTIPLY, Op.DIVIDE, Op.PLUS_MINUS_100, Op.CLOCK, Op.MONEY, Op.METERS, Op.CALENDAR)
        assertEquals(all, Worlds.album(Grade.VS2) { 0 }.map { it.op })
        assertEquals(all + Op.PLUS_MINUS_1000 + Op.REMAINDER + Op.WEIGHTS + Op.ROMAN, Worlds.album(Grade.VS3) { 0 }.map { it.op })
        assertEquals(all + Op.PLUS_MINUS_1000 + Op.REMAINDER + Op.WEIGHTS + Op.ROMAN + Op.FRACTIONS + Op.LARGE_NUMBERS + Op.WRITTEN_TIMES + Op.WRITTEN_DIVIDE, Worlds.album(Grade.VS4) { 0 }.map { it.op })
        assertEquals(all + Op.PLUS_MINUS_1000 + Op.REMAINDER + Op.WEIGHTS + Op.ROMAN + Op.FRACTIONS + Op.LARGE_NUMBERS + Op.WRITTEN_TIMES + Op.WRITTEN_DIVIDE + Op.ANGLES + Op.EQUATIONS + Op.DATA, Worlds.album(Grade.MS4) { 0 }.map { it.op })
    }

    @Test
    fun collectedStickersOfOtherGradesStayVisible() {
        assertEquals(listOf(Op.PLUS_MINUS, Op.COMPARE, Op.DOUBLES, Op.SHAPES, Op.CLOCK), Worlds.album(Grade.VS1) { if (it == Op.CLOCK) 1 else 0 }.map { it.op })
    }

    @Test
    fun stickerTexts() {
        val w = Worlds.forOp(Op.MULTIPLY)!!
        assertEquals("Neuer Sticker: Baumhaus!", Worlds.stickerText(w, 1))
        assertEquals("Schon 3-mal am Baumhaus!", Worlds.stickerText(w, 3))
        assertEquals("Schon 2-mal am Zug!", Worlds.stickerText(Worlds.forOp(Op.CLOCK)!!, 2))
    }
}
