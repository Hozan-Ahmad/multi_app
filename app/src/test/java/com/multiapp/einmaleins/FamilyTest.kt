package com.multiapp.einmaleins

import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FamilyTest {
    @Test
    fun everyRoundIsOneMarble() {
        var f = Family("Eis essen", 20)
        repeat(19) { f = f.add() }
        assertEquals(19, f.shown)
        assertFalse(f.isFull)
        f = f.add()
        assertTrue(f.isFull)
        assertEquals("20 von 20 Murmeln", f.countText)
    }

    @Test
    fun withoutAGoalNothingCounts() {
        assertEquals(Family(), Family().add())
        assertFalse(Family().isActive)
        assertFalse(Family(size = 20, marbles = 20).isFull)
    }

    @Test
    fun extraMarblesGoIntoTheNextJar() {
        var f = Family("Kino", 20, marbles = 20)
        repeat(3) { f = f.add() }
        assertEquals("20 von 20 Murmeln", f.countText)
        f = f.redeem()
        assertEquals(Family("", 20, marbles = 3, filled = 1), f)
        assertFalse(f.isActive)
        assertEquals(4, f.start("Schwimmbad", 40).add().marbles)
        assertEquals("nicht voll", Family("Kino", 20, 5), Family("Kino", 20, 5).redeem())
    }

    @Test
    fun changingKeepsTheMarbles() {
        assertEquals(Family("Zoo", 60, 12), Family("Kino", 40, 12).start("Zoo", 60))
    }

    @Test
    fun rewardText() {
        assertEquals("Eis essen", Family.cleanReward("  Eis \n  essen "))
        assertNull(Family.cleanReward("   "))
        assertEquals(Family.MAX_REWARD, Family.cleanReward("a".repeat(90))!!.length)
        assertTrue(Family.IDEAS.all { Family.cleanReward(it) == it })
    }

    @Test
    fun cardAfterARound() {
        assertEquals("+1 Murmel fürs Familien-Glas" to "5 von 20 · Kino", Family("Kino", 20, 5).afterRound())
        assertEquals("Das Glas ist voll!" to "Geschafft: Kino", Family("Kino", 20, 20).afterRound())
        assertEquals("Das Glas ist voll!" to "Geschafft: Kino", Family("Kino", 20, 24).afterRound())
    }

    @Test
    fun marblesFitIntoTheJarWithoutOverlap() {
        for (size in Family.SIZES) {
            val (radius, places) = Family.places(size)
            assertEquals(size, places.size)
            for ((x, y) in places) {
                assertTrue("$size: $x, $y", x - radius >= -.01f && x + radius <= Family.INNER_WIDTH + .01f)
                assertTrue("$size: $x, $y", y - radius >= -.01f && y + radius <= Family.INNER_HEIGHT + .01f)
            }
            for (i in places.indices) for (k in 0 until i) {
                val d = hypot(places[i].first - places[k].first, places[i].second - places[k].second)
                assertTrue("$size: $i und $k", d >= 2 * radius - .01f)
            }
            assertEquals("die erste liegt unten", Family.INNER_HEIGHT - radius, places.first().second, .01f)
            assertTrue("volles Glas sieht voll aus", places.last().second - radius < Family.INNER_HEIGHT * .25f)
        }
    }
}
