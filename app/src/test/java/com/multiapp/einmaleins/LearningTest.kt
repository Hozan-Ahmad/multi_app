package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MasteryTest {
    @Test
    fun threeCorrectInARowMeansKnown() {
        var s = 0
        repeat(3) { s = MasteryRules.nextStreak(s, true) }
        assertEquals(Mastery.KNOWN, MasteryRules.mastery(s, isHard = false))
    }

    @Test
    fun wrongAnswerResetsStreak() {
        assertEquals(0, MasteryRules.nextStreak(4, false))
        assertEquals(Mastery.LEARNING, MasteryRules.mastery(0, isHard = false))
    }

    @Test
    fun hardWinsAndUnpractisedIsNew() {
        assertEquals(Mastery.HARD, MasteryRules.mastery(5, isHard = true))
        assertEquals(Mastery.NEW, MasteryRules.mastery(null, isHard = false))
    }
}

class DailyGoalTest {
    @Test
    fun goalNeedsTwoRounds() {
        val one = DailyGoal().onRoundFinished(100)
        assertFalse(one.goalReached(100))
        assertEquals(1, one.roundsOn(100))
        val two = one.onRoundFinished(100)
        assertTrue(two.goalReached(100))
        assertEquals(1, two.currentStreak(100))
    }

    @Test
    fun streakGrowsOnConsecutiveDaysAndCountsOnlyOncePerDay() {
        var g = DailyGoal()
        for (day in 100L..102L) repeat(3) { g = g.onRoundFinished(day) }
        assertEquals(3, g.currentStreak(102))
        assertEquals(3, g.currentStreak(103)) // heute noch nicht geübt: Serie gilt noch
        assertEquals(0, g.roundsOn(103))
    }

    /** Schafft an jedem der [days] das Tagesziel. */
    private fun after(vararg days: Long): DailyGoal {
        var g = DailyGoal()
        for (day in days) repeat(DailyGoal.GOAL) { g = g.onRoundFinished(day) }
        return g
    }

    @Test
    fun oneMissedDayIsAPause() {
        val g = after(100, 101)
        assertFalse(g.isPausing(102))
        assertTrue(g.isPausing(103)) // Tag 102 verpasst
        assertEquals(2, g.currentStreak(103))
        assertEquals(3, after(100, 101, 103).currentStreak(103)) // der Pausentag selbst zählt nicht mit
    }

    @Test
    fun twoMissedDaysBreakStreak() {
        assertEquals(0, after(100, 101).currentStreak(104))
        assertFalse(after(100, 101).isPausing(104))
        assertEquals(1, after(100, 101, 104).currentStreak(104))
    }

    @Test
    fun onlyOnePausePerWeek() {
        // Pause an Tag 101; Tag 107 wäre zu früh, Tag 108 ist wieder frei.
        val soon = after(100, 102, 103, 104, 105, 106)
        assertEquals(0, soon.currentStreak(108))
        assertEquals(1, after(100, 102, 103, 104, 105, 106, 108).currentStreak(108))
        assertEquals(8, after(100, 102, 103, 104, 105, 106, 107, 109).currentStreak(109))
    }

    @Test
    fun oneRoundAloneDoesNotUseUpThePause() {
        val g = after(100, 101).onRoundFinished(103)
        assertTrue(g.isPausing(103))
        assertEquals(2, g.currentStreak(103))
        assertEquals(3, g.onRoundFinished(103).currentStreak(103))
    }

    @Test
    fun newStreakAfterABreakKeepsThePauseRule() {
        // Pause an Tag 101, Serie endet, neuer Anfang an Tag 105: vor Tag 108 gibt es keine zweite Pause.
        assertEquals(0, after(100, 102, 105).currentStreak(107))
    }

    @Test
    fun lines() {
        assertEquals("Schaffe dein Ziel heute und starte eine Serie!", DailyGoal().line(100))
        assertEquals("Tagesziel geschafft! Serie: 1 Tag", after(100).line(100))
        assertEquals("Serie: 2 Tage", after(100, 101).line(102))
        assertEquals("Gestern war dein Pausentag. Schaffe heute dein Ziel, dann geht deine Serie weiter!", after(100, 101).line(103))
        assertEquals("Tagesziel geschafft! Serie: 3 Tage", after(100, 101, 103).line(103))
    }

    @Test
    fun linesAfterARound() {
        assertEquals("Noch 1 Runde bis zum Tagesziel!", DailyGoal().onRoundFinished(100).lineAfterRound(100, reachedBefore = false))
        assertEquals("Tagesziel geschafft! Serie: 1 Tag", after(100).lineAfterRound(100, reachedBefore = false))
        assertEquals("Tagesziel heute schon geschafft – super fleißig!", after(100).lineAfterRound(100, reachedBefore = true))
        assertEquals("Tagesziel geschafft! Serie: 1 Tag", after(100).lineAfterRound(100, reachedBefore = true, calm = true))
    }
}
