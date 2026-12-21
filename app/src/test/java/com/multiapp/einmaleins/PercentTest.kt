package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class PercentTest {
    private val op = Op.PERCENT
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(op, level, it) }
    private fun n(s: String) = BigDecimal(s.replace(',', '.'))
    private fun numbers(s: String) = Regex("\\d+(,\\d+)?").findAll(s).map { n(it.value) }.toList()
    private val hundred = BigDecimal(100)
    private fun same(t: SchoolTask, expected: BigDecimal, actual: BigDecimal) = assertEquals("$t", 0, expected.compareTo(actual))

    @Test
    fun namesAndStars() {
        assertEquals(6, op.units)
        assertEquals("stars_pct_6", op.starsKey(6))
        assertEquals("Rabatt", op.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun gridMatchesTheAnswer() {
        for (t in all(1)) {
            assertEquals("${(t.picture as Picture.HundredGrid).filled}\u00A0%", t.answer)
            assertEquals(3, t.choices!!.size)
            assertTrue("$t", t.choices!!.all { numbers(it).single().toInt() in 1..99 })
        }
    }

    @Test
    fun convertingIsCorrect() {
        fun value(s: String): BigDecimal = when {
            '%' in s -> numbers(s).single().divide(hundred)
            '/' in s -> numbers(s).let { (a, b) -> a.divide(b) }
            else -> numbers(s).single()
        }
        val kinds = mutableSetOf<String>()
        for (t in all(2)) {
            val left = t.question.substringBefore(" als").substringBefore(" =")
            val answer = if (t.question.endsWith("%")) t.answer + "%" else t.answer
            same(t, value(left), value(answer))
            t.choices?.let { c -> assertEquals("$t", 1, c.count { value(it).compareTo(value(left)) == 0 }) }
            kinds += when { "Bruch" in t.question -> "zu Bruch"; "Kommazahl" in t.question -> "zu Kommazahl"; '/' in t.question -> "von Bruch"; else -> "von Kommazahl" }
        }
        assertEquals(4, kinds.size)
    }

    @Test
    fun partRateAndWholeAreCorrect() {
        for (t in all(3)) { val (p, g) = numbers(t.question); same(t, p * g, n(t.answer) * hundred) }
        for (t in all(4)) { val (a, g) = numbers(t.question); same(t, a * hundred, n(t.answer) * g) }
        for (t in all(5)) { val (p, a) = numbers(t.question); same(t, a * hundred, n(t.answer) * p) }
        for (t in all(6)) {
            val (price, p) = numbers(t.question)
            assertTrue("$t", price.toInt() in 10..120)
            same(t, price * (hundred - p), n(t.answer) * hundred)
        }
        for (level in 3..6) for (t in all(level)) assertTrue("$t", n(t.answer).scale() == 0 && n(t.answer).signum() > 0)
    }

    @Test
    fun explanation() {
        assertEquals(Picture.HundredGrid(25), Explanations.PERCENT.steps[0].picture)
        assertTrue(Explanations.PERCENT.tryIt.check(20))
    }
}
