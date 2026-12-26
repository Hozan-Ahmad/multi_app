package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TreasureMapTest {
    private val monday = WeekLog.monday(20_813)

    /** Eine Runde an jedem dieser Tage, 0 = Montag. */
    private fun log(vararg days: Int) = days.fold(WeekLog()) { log, d -> log.round(monday + d) }
    private fun map(today: Int, vararg days: Int) = TreasureMap(log(*days), monday + today)

    @Test
    fun everyPractisedDayIsOneStep() {
        assertEquals(0, map(0).step)
        assertEquals(1, map(0, 0).step)
        assertEquals(3, map(6, 0, 3, 6).step)
        assertEquals(5, map(6, 0, 1, 2, 3, 4, 5, 6).step)
    }

    @Test
    fun onlyFinishedRoundsCount() {
        val log = WeekLog().answer(monday, Op.entries.first(), true)
        assertEquals(0, TreasureMap(log, monday).step)
        assertFalse(TreasureMap(log, monday).justMoved)
    }

    @Test
    fun secondRoundOnTheSameDayChangesNothing() {
        val twice = map(2, 0, 1, 2, 2)
        assertEquals(3, twice.step)
        assertFalse(twice.justMoved)
        assertEquals(0, twice.found)
    }

    @Test
    fun aWholeWeekPaysEachFindOnce() {
        var log = WeekLog()
        val found = (0..6).flatMap { d -> (1..3).map { log = log.round(monday + d); TreasureMap(log, monday + d).found } }
        assertEquals(listOf(10, 25), found.filter { it > 0 })
    }

    @Test
    fun missedDaysCostNothing() {
        assertEquals(25, map(6, 0, 1, 3, 4, 6).found)
        assertFalse(map(6, 0, 1, 2, 3, 4, 6).justMoved)
    }

    @Test
    fun newMapOnMonday() {
        val log = log(0, 1, 2, 3, 6)
        assertEquals(5, TreasureMap(log, monday + 6).step)
        assertEquals(0, TreasureMap(log, monday + 7).step)
        assertEquals(1, TreasureMap(log.round(monday + 7), monday + 7).step)
    }

    @Test
    fun islandChangesEveryWeekAndStaysDuringIt() {
        val islands = (0..2).map { w -> (0..6).map { TreasureMap(WeekLog(), monday + 7 * w + it).island }.distinct().single() }
        assertEquals(Island.entries.toSet(), islands.toSet())
    }

    @Test
    fun lineNamesOnlyReachableGoals() {
        assertEquals("Noch 5 Tage bis zum Schatz", map(0).line())
        assertEquals("Noch 4 Tage bis zum Schatz", map(0, 0).line())
        assertEquals("Noch 5 Tage bis zum Schatz", map(2).line())
        assertEquals("Noch 3 Tage bis zum kleinen Fund", map(3).line())
        assertEquals("Noch 1 Tag bis zum Schatz", map(6, 0, 1, 2, 3).line())
        assertEquals("Noch 1 Tag bis zum kleinen Fund", map(6, 0, 1).line())
        assertEquals("Am Montag kommt eine neue Karte", map(6).line())
        assertEquals("Am Montag kommt eine neue Karte", map(6, 0, 1, 6).line())
        assertEquals("Schatz gefunden!", map(6, 0, 1, 2, 3, 4).line())
    }

    @Test
    fun movedTextNamesTheCoins() {
        assertEquals("Ein Feld weiter auf der Schatzkarte", map(0, 0).movedText())
        assertEquals("Kleiner Fund: +10 Münzen", map(2, 0, 1, 2).movedText())
        assertEquals("Schatz gefunden: +25 Münzen", map(4, 0, 1, 2, 3, 4).movedText())
        assertTrue(map(1, 0, 1).describe().endsWith("Feld 2 von 5"))
    }
}
