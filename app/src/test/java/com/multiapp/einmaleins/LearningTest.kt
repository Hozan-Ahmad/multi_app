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

    @Test
    fun missedDayBreaksStreak() {
        var g = DailyGoal()
        repeat(2) { g = g.onRoundFinished(100) }
        assertEquals(0, g.currentStreak(102))
        repeat(2) { g = g.onRoundFinished(102) }
        assertEquals(1, g.currentStreak(102))
    }
}
