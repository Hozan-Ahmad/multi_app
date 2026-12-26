package com.multiapp.einmaleins

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RankTest {
    @Test
    fun starsForEighteen() {
        assertEquals(listOf(3, 8, 13, 18, 18), Rank.entries.map { it.starsNeeded(18) })
        assertNull(Rank.of(2, 18, 15))
        assertEquals(Rank.BRONZE, Rank.of(3, 18, 0))
        assertEquals(Rank.BRONZE, Rank.of(7, 18, 0))
        assertEquals(Rank.SILVER, Rank.of(8, 18, 0))
        assertEquals(Rank.GOLD, Rank.of(17, 18, 0))
        assertEquals(Rank.PLATINUM, Rank.of(18, 18, 13))
        assertEquals(Rank.DIAMOND, Rank.of(18, 18, 14))
    }

    /** Eine starke gemischte Runde allein reicht nicht für Diamant. */
    @Test
    fun mixAloneIsNotEnough() = assertEquals(Rank.GOLD, Rank.of(17, 18, 15))

    @Test
    fun neverFallsAndFitsEveryTopic() {
        for (max in Op.entries.map { it.maxStars }.toSet()) {
            for (mix in 0..15) {
                val ranks = (0..max).map { Rank.of(it, max, mix)?.ordinal ?: -1 }
                assertEquals(ranks.sorted(), ranks)
            }
            // Jede Zahl im Text stimmt: Mit genau so vielen Sternen mehr ist der genannte Rang erreicht.
            for (stars in 0 until max) {
                val (n, name) = Regex("Noch (\\d+) Sterne? bis (\\w+)").find(Rank.nextText(stars, max, 0))!!.destructured
                assertEquals(name, Rank.of(stars + n.toInt(), max, 0)!!.label)
                assertTrue(Rank.of(stars + n.toInt() - 1, max, 0)?.label != name)
            }
        }
    }

    @Test
    fun texts() {
        assertEquals("Noch 3 Sterne bis Bronze", Rank.nextText(0, 18, 0))
        assertEquals("Noch 1 Stern bis Platin", Rank.nextText(17, 18, 0))
        assertEquals("Für Diamant: „Alles gemischt“ mit mindestens 14 von 15 richtig", Rank.nextText(18, 18, 0))
        assertEquals("Für Diamant: „Alles gemischt“ mit mindestens 14 von 15 richtig. Bisher: 12", Rank.nextText(18, 18, 12))
        assertEquals("Höchster Rang erreicht", Rank.nextText(18, 18, 14))
    }

    /** Sonst wäre Diamant in einem Thema unerreichbar. */
    @Test
    fun mixedRoundsAlwaysHaveFifteenTasks() {
        for (op in Op.entries) for (s in 0 until 20) assertEquals("$op", Rank.MIX_ROUND, Tasks.mixed(op, Rank.MIX_ROUND, Random(s)).size)
    }
}
