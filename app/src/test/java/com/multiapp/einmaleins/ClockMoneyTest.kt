package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockMoneyTest {
    private fun all(op: Op, level: Int) = (0 until 1500).map { SchoolTasks.create(op, level, it) }
    private fun numbers(s: String) = Regex("\\d+").findAll(s).map { it.value.toInt() }.toList()

    @Test
    fun namesAndStars() {
        assertEquals("stars_clock_6", Op.CLOCK.starsKey(6))
        assertEquals("stars_money_6", Op.MONEY.starsKey(6))
        assertEquals("Wie lange?", Op.CLOCK.tableTitle(6))
        assertEquals("Rückgeld", Op.MONEY.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    /** Minuten seit 0 (bzw. 12) Uhr für „3 Uhr“, „halb 4“, „Viertel nach 3“, „Viertel vor 4“ und „3:25“. */
    private fun minutes(s: String): Int {
        val n = numbers(s)
        val m = when {
            ':' in s -> n[0] * 60 + n[1]
            s.startsWith("halb") -> n[0] * 60 - 30
            "nach" in s -> n[0] * 60 + 15
            "vor" in s -> n[0] * 60 - 15
            else -> n[0] * 60
        }
        return m % 720
    }

    @Test
    fun clockAnswersMatchTheHands() {
        for (level in 1..5) for (t in all(Op.CLOCK, level)) {
            val c = t.picture as Picture.Clock
            assertTrue(c.hour in 1..12 && c.minute in 0..55)
            assertEquals("$t", (c.hour * 60 + c.minute) % 720, minutes(t.answer))
            assertEquals("$t", 3, t.choices!!.size)
            if (level < 5) assertEquals("$t", 1, t.choices!!.count { minutes(it) == minutes(t.answer) })
            else assertTrue("$t", numbers(t.answer)[0] in 13..23)
        }
    }

    @Test
    fun durationsAreCorrect() {
        for (t in all(Op.CLOCK, 6)) {
            val (h1, m1, h2, m2) = numbers(t.question)
            assertEquals(t.question, h2 * 60 + m2 - h1 * 60 - m1, t.answer.toInt())
            assertTrue(t.answer.toInt() in 5..60 && m1 < 60 && m2 < 60)
        }
    }

    @Test
    fun countedMoneyMatchesThePicture() {
        for (level in 1..2) for (t in all(Op.MONEY, level)) {
            val unit = if (level == 1) 1 else 100
            val m = t.picture as Picture.Money
            assertEquals("$t", m.cents.sum(), t.answer.toInt() * unit)
            assertTrue("$t", t.answer.toInt() in 3..100 && m.cents.size in 3..6)
        }
    }

    @Test
    fun comparingAndCalculatingMoneyIsCorrect() {
        fun cents(s: String) = Regex("(\\d+)\\s(€|c)").findAll(s).sumOf { it.groupValues[1].toInt() * if (it.groupValues[2] == "€") 100 else 1 }
        val signs = mutableSetOf<String>()
        for (t in all(Op.MONEY, 3)) {
            val (a, b) = t.question.replace('\u00A0', ' ').split("  ?  ").map { cents(it) }
            assertEquals(t.question, if (a < b) "<" else if (a > b) ">" else "=", t.answer)
            signs += t.answer
        }
        assertEquals(setOf("<", "=", ">"), signs)
        for (t in all(Op.MONEY, 4)) assertEquals(100, numbers(t.question)[0] + t.answer.toInt())
        for (t in all(Op.MONEY, 5)) assertEquals(numbers(t.question).sum(), t.answer.toInt())
        for (t in all(Op.MONEY, 6)) numbers(t.question).let { (price, paid) -> assertEquals(t.question, paid - price, t.answer.toInt()) }
        for (level in 5..6) for (t in all(Op.MONEY, level)) assertTrue("$t", t.answer.toInt() in 1..100)
    }

    @Test
    fun onlyTopicsWithDecimalsNeedTheComma() {
        for (op in Op.entries.filter { it.isSchool && !it.hasComma }) for (level in 1..op.units) {
            assertTrue(all(op, level).none { it.choices == null && ',' in it.answer })
        }
    }
}
