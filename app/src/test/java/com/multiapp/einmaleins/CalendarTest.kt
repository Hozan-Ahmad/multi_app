package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CalendarTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.CALENDAR, level, it) }
    private val days = listOf("Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag", "Sonntag")
    private val months = listOf("Jänner", "Februar", "März", "April", "Mai", "Juni", "Juli", "August", "September", "Oktober", "November", "Dezember")
    private fun plain(s: String) = s.replace('\u00A0', ' ')
    private fun numbers(s: String) = Regex("\\d+").findAll(s).map { it.value.toInt() }.toList()

    @Test
    fun namesAndStars() {
        assertEquals("stars_kalender_6", Op.CALENDAR.starsKey(6))
        assertEquals("Wochentage", Op.CALENDAR.tableTitle(1))
        assertEquals("Mit Datum rechnen", Op.CALENDAR.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.CALENDAR, level, Random(s)).size)
    }

    private fun next(names: List<String>, t: SchoolTask) {
        val i = names.indexOfFirst { it in t.question }
        val step = if (" nach " in t.question || "morgen" in t.question) 1 else -1
        assertEquals("$t", names[(i + step + names.size) % names.size], t.answer)
    }

    @Test
    fun daysAndMonths() {
        for (t in all(1)) next(days, t)
        for (t in all(2)) next(months, t)
    }

    @Test
    fun monthNumbers() {
        for (t in all(3)) assertEquals("$t", months.indexOfFirst { it in t.question } + 1, t.answer.toInt())
    }

    @Test
    fun monthLengths() {
        for (t in all(4)) {
            val m = months.indexOfFirst { it in t.question } + 1
            assertEquals("$t", if (m == 2) "28 oder 29" else "${java.time.YearMonth.of(2027, m).lengthOfMonth()}", t.answer)
        }
        assertEquals(12, all(4).map { it.question }.distinct().size)
    }

    @Test
    fun weeksAndDays() {
        for (t in all(5)) {
            val q = plain(t.question); val n = numbers(q)
            val expected = when {
                q.endsWith("? Wochen") -> n[0].also { assertEquals(0, it % 7) } / 7
                n.size == 2 -> n[0] * 7 + n[1]
                else -> n[0] * 7
            }
            assertEquals("$t", expected, t.answer.toInt())
        }
    }

    @Test
    fun dates() {
        var weekday = 0; var date = 0; var sameDay = 0
        for (t in all(6)) {
            val q = plain(t.question); val n = numbers(q)
            when {
                "Welcher Tag" in q -> { weekday++; assertEquals("$t", days[(days.indexOfFirst { it in q } + n[0]) % 7], t.answer) }
                "In wie vielen Tagen" in q -> { date++; assertEquals("$t", n[1] - n[0], t.answer.toInt()); assertTrue(n[1] <= 28) }
                else -> { sameDay++; assertEquals("$t", n[0] + 7, t.answer.toInt()); assertTrue(n[0] + 7 <= 28) }
            }
        }
        assertTrue(listOf(weekday, date, sameDay).all { it > 300 })
    }

    @Test
    fun choicesAndFeedback() {
        for (level in 1..6) for (t in all(level)) {
            t.choices?.let { c -> assertTrue("$t", c.size == 3 && c.distinct().size == 3 && t.answer in c) }
            assertTrue("$t", t.tip.last() in ".!?" && !t.solution.endsWith("."))
            assertEquals(t.solution, t.review)
        }
    }

    @Test
    fun explanation() {
        val e = Explanations.CALENDAR
        assertEquals(listOf(Picture.Week, Picture.Months, Picture.None), e.steps.map { it.picture })
        assertEquals(21, e.tryIt.answer)
        assertEquals(Grade.VS2, Topics.byOp(Op.CALENDAR).grade)
    }
}
