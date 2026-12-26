package com.multiapp.einmaleins

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExamTest {
    private val today = 20_000L
    private val topics = listOf(Op.EQUATIONS, Op.VOLUME) // je 6 Stufen

    /** Eine Schularbeit mit veränderbarem Stand, wie sie die App nach jeder Runde neu liest. */
    private class Child(val day: Long, val topics: List<Op>) {
        val states = mutableMapOf<ExamStep, LevelState>()
        fun exam() = Exam(day, topics) { states[it] ?: LevelState() }
        fun practise(step: ExamStep, percent: Int, on: Long) {
            val old = states[step] ?: LevelState()
            states[step] = LevelState(maxOf(old.best ?: 0, percent), on, old.stars)
        }
    }

    @Test
    fun readinessIsTheAverageOfAllLevels() {
        val c = Child(today + 5, topics)
        assertEquals(0, c.exam().readiness)
        for (l in 1..6) c.practise(ExamStep(Op.EQUATIONS, l), 100, today)
        assertEquals(50, c.exam().readiness)
        assertEquals(100, c.exam().readiness(Op.EQUATIONS))
        assertEquals(0, c.exam().readiness(Op.VOLUME))
    }

    @Test
    fun oldStarsAreASmallHeadStart() {
        assertEquals(listOf(0, 15, 30, 50), (0..3).map { LevelState(stars = it).value })
        assertEquals(90, LevelState(best = 90, stars = 3).value)
        assertEquals(50, LevelState(best = 20, stars = 3).value)
        assertTrue(LevelState(stars = 3).value < Exam.STRONG)
    }

    @Test
    fun spreadsLevelsOverTheDays() {
        assertEquals(2, Child(today + 6, topics).exam().todo(today).size)
        assertEquals(1, Child(today + 30, topics).exam().todo(today).size)
        assertEquals(4, Child(today + 1, topics).exam().todo(today).size)
        assertTrue(Child(today + 1, topics).exam().tooMuch(today))
        assertFalse(Child(today + 3, topics).exam().tooMuch(today))
    }

    @Test
    fun easyLevelsOfAllTopicsComeFirst() {
        assertEquals(
            listOf(ExamStep(Op.EQUATIONS, 1), ExamStep(Op.VOLUME, 1), ExamStep(Op.EQUATIONS, 2)),
            Child(today + 4, topics).exam().todo(today),
        )
    }

    @Test
    fun aFinishedRoundNeverMakesTheListLonger() {
        for (days in 1L..14L) for (percent in listOf(10, 100)) {
            val c = Child(today + days, topics)
            var left = c.exam().todo(today).size
            while (left > 0) {
                c.practise(c.exam().todo(today).first(), percent, today)
                val now = c.exam().todo(today).size
                assertEquals("$days Tage", left - 1, now)
                left = now
            }
            // Auch freiwilliges Üben macht die Liste nicht länger.
            for (op in topics) for (l in 1..6) {
                c.practise(ExamStep(op, l), percent, today)
                assertEquals(0, c.exam().todo(today).size)
            }
        }
    }

    @Test
    fun freePractiseBeforeThePlanNeverMakesTheListLonger() {
        val c = Child(today + 4, topics)
        for (op in topics) for (l in 6 downTo 1) c.states[ExamStep(op, l)] = LevelState(95, today - 2)
        for (l in 1..5) c.states[ExamStep(Op.EQUATIONS, l)] = LevelState(20, today - 2)
        var left = c.exam().todo(today).size
        for (l in 6 downTo 1) {
            c.practise(ExamStep(Op.VOLUME, l), 95, today)
            val now = c.exam().todo(today).size
            assertTrue(now <= left)
            left = now
        }
    }

    @Test
    fun weakLevelsComeBackTomorrow() {
        val c = Child(today + 3, listOf(Op.VOLUME))
        val first = c.exam().todo(today).first()
        c.practise(first, 40, today)
        assertFalse(first in c.exam().todo(today))
        assertTrue(first in c.exam().doneToday(today))
        assertTrue(first in c.exam().open)
        assertEquals(listOf<ExamStep>(), c.exam().doneToday(today + 1))
        c.practise(first, 90, today + 1)
        assertFalse(first in c.exam().open)
    }

    @Test
    fun followingThePlanGetsEverythingDone() {
        for (days in 3L..20L) {
            val c = Child(today + days, topics)
            for (d in today until today + days) for (step in c.exam().todo(d)) c.practise(step, 90, d)
            assertEquals("$days Tage", 90, c.exam().readiness)
        }
    }

    @Test
    fun whenAllIsStrongTheOldestLevelIsRepeated() {
        val c = Child(today + 5, topics)
        for (op in topics) for (l in 1..6) c.practise(ExamStep(op, l), 90, today - 1)
        c.states[ExamStep(Op.VOLUME, 4)] = LevelState(90, today - 7)
        assertEquals(listOf(ExamStep(Op.VOLUME, 4)), c.exam().todo(today))
        c.practise(ExamStep(Op.VOLUME, 4), 90, today)
        assertEquals(0, c.exam().todo(today).size)
    }

    @Test
    fun noPlanOnTheDayAndAfter() {
        for (day in listOf(today, today - 1, today - 40)) {
            assertEquals(0, Child(day, topics).exam().todo(today).size)
            assertFalse(Child(day, topics).exam().tooMuch(today))
        }
    }

    @Test
    fun texts() {
        fun at(days: Long) = Child(today + days, topics).exam().whenText(today)
        assertEquals(listOf("Vorbei", "Heute", "Morgen", "Noch 2 Tage"), listOf(at(-1), at(0), at(1), at(2)))
        assertEquals("EQUATIONS,VOLUME", Exam.format(topics))
        assertEquals(topics, Exam.parse("EQUATIONS,GIBTESNICHT,VOLUME"))
        assertEquals(listOf<Op>(), Exam.parse(null))
        assertEquals(listOf<Op>(), Exam.parse(""))
        assertEquals(80, Exam.percent(8, 10))
        assertEquals(0, Exam.percent(0, 0))
    }

    @Test
    fun onlyMiddleSchoolTopicsWithTheOwnGradeFirst() {
        assertNull(Exam.topicsFor(Grade.VS4).firstOrNull())
        val ms3 = Exam.topicsFor(Grade.MS3)
        assertEquals(Grade.MS3, ms3.first().grade)
        assertEquals(setOf(Grade.MS1, Grade.MS2, Grade.MS3), ms3.map { it.grade }.toSet())
        assertTrue(ms3.all { it.op.hasLevels })
        assertEquals(4, Grade.entries.count { it.isMiddleSchool })
    }

    @Test
    fun datesSurviveClockChanges() {
        val default = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Europe/Vienna"))
            val c = Calendar.getInstance()
            c.clear()
            c.set(2027, Calendar.JANUARY, 1, 0, 30)
            repeat(400) {
                val day = Exam.epochDay(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
                val now = c.timeInMillis
                assertEquals((now + TimeZone.getDefault().getOffset(now)) / 86_400_000L, day)
                assertEquals(Triple(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)), Exam.date(day))
                c.add(Calendar.DAY_OF_MONTH, 1)
            }
            assertEquals("Freitag, 15. Jänner", Exam.dateText(Exam.epochDay(2027, 0, 15)))
        } finally {
            TimeZone.setDefault(default)
        }
    }
}
