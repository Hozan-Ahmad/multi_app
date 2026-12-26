package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeekTest {
    /** Montag, 21. Dezember 2026. */
    private val monday = Exam.epochDay(2026, 11, 21)

    private fun WeekLog.answers(day: Long, op: Op, right: Int, wrong: Int): WeekLog {
        var log = this
        repeat(right) { log = log.answer(day, op, true) }
        repeat(wrong) { log = log.answer(day, op, false) }
        return log
    }

    @Test
    fun weekStartsOnMonday() {
        for (i in 0..6) assertEquals(monday, WeekLog.monday(monday + i))
        assertEquals(monday - 7, WeekLog.monday(monday - 1))
        assertEquals(monday + 7, WeekLog.monday(monday + 7))
    }

    @Test
    fun savedAndReadAgain() {
        val log = WeekLog().answers(monday, Op.CLOCK, 3, 1).round(monday).answers(monday + 2, Op.MULTIPLY, 2, 0).round(monday + 3)
        assertEquals(log, WeekLog.parse(log.format()))
        assertEquals(WeekLog(), WeekLog.parse(null))
        assertEquals(WeekLog(), WeekLog.parse(WeekLog().format()))
    }

    @Test
    fun brokenPartsAreSkipped() {
        val log = WeekLog.parse("$monday;$monday|2|CLOCK:4:3,GIBTSNICHT:5:5,MONEY:2:9,MULTIPLY;kaputt;x|1|")
        assertEquals(WeekLog(monday, mapOf(monday to DayLog(2, mapOf(Op.CLOCK to Tally(4, 3))))), log)
    }

    @Test
    fun keepsOnlyThisAndLastWeek() {
        val log = WeekLog().round(monday - 8).round(monday - 7).round(monday - 1).round(monday)
        assertEquals(setOf(monday - 7, monday - 1, monday), log.days.keys)
        assertEquals(monday - 8, log.since)
    }

    @Test
    fun reportAddsUpTheWeek() {
        val log = WeekLog().answers(monday - 1, Op.CLOCK, 9, 0).round(monday - 1)
            .answers(monday, Op.CLOCK, 5, 1).round(monday).answers(monday + 4, Op.CLOCK, 4, 0).answers(monday + 4, Op.MONEY, 3, 7).round(monday + 4)
        val r = WeekReport(log, monday, monday + 5)
        assertEquals(2, r.dayCount)
        assertEquals(2, r.rounds)
        assertEquals(Tally(20, 12), r.all)
        assertEquals(listOf(Op.CLOCK to Tally(10, 9)), r.topics(TopicState.GOOD))
        assertEquals(listOf(Op.MONEY to Tally(10, 3)), r.topics(TopicState.HELP))
        assertEquals("Ada hat an 2 Tagen geübt.", r.headline("Ada"))
        assertTrue("Euro und Cent" in r.tip("Ada"))
        assertEquals(Tally(9, 9), WeekReport(log, monday - 7, monday + 5).all)
    }

    @Test
    fun judgementNeedsEnoughTasks() {
        assertEquals(TopicState.PRACTISING, WeekReport.state(Tally(7, 0)))
        assertEquals(TopicState.HELP, WeekReport.state(Tally(8, 5)))
        assertEquals(TopicState.PRACTISING, WeekReport.state(Tally(20, 13)))
        assertEquals(TopicState.PRACTISING, WeekReport.state(Tally(100, 84)))
        assertEquals(TopicState.GOOD, WeekReport.state(Tally(20, 17)))
    }

    @Test
    fun neverClaimsAChildDidNotPractiseBeforeCounting() {
        val log = WeekLog().round(monday + 2)
        assertFalse(WeekReport(log, monday - 7, monday + 3).isRecorded)
        assertFalse(WeekReport(WeekLog(), monday, monday).isRecorded)
        val now = WeekReport(log, monday, monday + 3)
        assertTrue(now.isRecorded)
        assertEquals(monday + 2, now.startedOn)
        assertNull(WeekReport(log, monday + 7, monday + 8).startedOn)
        assertEquals("Ada hat diese Woche noch nicht geübt.", WeekReport(log, monday + 7, monday + 8).headline("Ada"))
        assertEquals("Ada hat in dieser Woche nicht geübt.", WeekReport(log, monday + 7, monday + 15).headline("Ada"))
    }

    @Test
    fun tips() {
        val good = WeekLog().answers(monday, Op.CLOCK, 10, 0)
        assertTrue("10 von 10" in WeekReport(good, monday, monday).tip("Ada"))
        // Erst ab Freitag kann man sagen, dass es wenige Tage waren.
        assertTrue("öfter" in WeekReport(good, monday, monday + 4).tip("Ada"))
        assertTrue("klein" in WeekReport(WeekLog(monday), monday, monday).tip("Ada"))
        assertTrue("leicht" in WeekReport(WeekLog().round(monday), monday, monday).tip("Ada"))
    }

    @Test
    fun daysBeforeCountingAreNotHeldAgainstTheChild() {
        val r = WeekReport(WeekLog().answers(monday + 5, Op.CLOCK, 10, 0), monday, monday + 5)
        assertEquals(listOf(false, false, false, false, false, true, false), (0..6).map { r.isCounted(it) })
        assertFalse("öfter" in r.tip("Ada"))
    }

    @Test
    fun dateRange() {
        assertEquals("21. bis 27. Dezember", WeekReport.range(monday))
        assertTrue(WeekReport.range(monday + 7).startsWith("28. Dezember bis 3. J"))
    }
}
