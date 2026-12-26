package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LargeNumbersTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.LARGE_NUMBERS, level, it) }
    private fun plain(s: String) = s.replace("\u00A0", "")
    private fun numbers(s: String) = Regex("\\d+").findAll(plain(s)).map { it.value.toInt() }.toList()

    @Test
    fun namesAndStars() {
        assertEquals("stars_big_6", Op.LARGE_NUMBERS.starsKey(6))
        assertEquals("Stellenwerte", Op.LARGE_NUMBERS.tableTitle(1))
        assertEquals("Mal und geteilt", Op.LARGE_NUMBERS.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.LARGE_NUMBERS, level, Random(s)).size)
    }

    @Test
    fun grouping() {
        assertEquals("999", SchoolTasks.grouped(999))
        assertEquals("4 500", SchoolTasks.grouped(4500).replace('\u00A0', ' '))
        assertEquals("30 007", SchoolTasks.grouped(30007).replace('\u00A0', ' '))
        assertEquals("1 000 000", SchoolTasks.grouped(1_000_000).replace('\u00A0', ' '))
    }

    @Test
    fun placeValues() {
        val names = listOf("Einern", "Zehnern", "Hundertern", "Tausendern", "Zehntausendern", "Hunderttausendern")
        val seen = mutableSetOf<Int>()
        for (t in all(1)) {
            val n = numbers(t.question).single()
            val place = names.indexOf(t.question.substringAfter("bei den ").removeSuffix("?"))
            assertTrue("$t", place >= 0 && "$n".length > place)
            assertEquals("$t", "${"$n".reversed()[place]}", t.answer)
            seen += place
        }
        assertEquals((0..5).toSet(), seen)
    }

    @Test
    fun putTogether() {
        for (t in all(2)) {
            assertEquals("$t", numbers(t.question).sum(), t.answer.toInt())
            assertTrue("$t", numbers(t.question).size >= 2 && '0' in t.answer)
        }
    }

    @Test
    fun comparing() {
        val seen = mutableListOf<String>()
        for (t in all(3)) {
            val (a, b) = numbers(t.question)
            assertEquals("$t", if (a < b) "<" else if (a > b) ">" else "=", t.answer)
            seen += t.answer
        }
        for (s in listOf("<", "=", ">")) assertTrue(s, seen.count { it == s } in 80..850)
    }

    @Test
    fun neighbours() {
        for (t in all(4)) {
            val n = numbers(t.question).single()
            assertEquals("$t", if ("nach" in t.question) n + 1 else n - 1, t.answer.toInt())
            assertTrue("$t", t.answer.toInt() <= 1_000_000)
        }
        assertTrue(all(4).count { it.answer.endsWith("0") || it.answer.endsWith("9") } > 700) // meist über den Zehner
    }

    @Test
    fun rounding() {
        val places = mapOf("Zehner" to 10, "Hunderter" to 100, "Tausender" to 1000, "Zehntausender" to 10_000)
        for (t in all(5)) {
            val n = numbers(t.question).single()
            val p = places.getValue(t.question.substringAfter("auf ").removeSuffix("."))
            assertEquals("$t", (n + p / 2) / p * p, plain(t.answer).toInt())
            assertEquals("$t", 3, t.choices!!.distinct().size)
            assertEquals("$t", 1, t.choices!!.count { it == t.answer })
            assertTrue("$t", t.choices!!.all { plain(it).toInt() % p == 0 })
        }
    }

    @Test
    fun timesAndDivided() {
        val kinds = mutableSetOf<Boolean>()
        for (t in all(6)) {
            val (a, b) = numbers(t.question)
            assertTrue("$t", b in listOf(10, 100, 1000))
            assertEquals("$t", if ('×' in t.question) a * b else a / b, t.answer.toInt())
            if (':' in t.question) assertEquals("$t", 0, a % b)
            assertTrue("$t", maxOf(a, t.answer.toInt()) <= 1_000_000)
            kinds += '×' in t.question
        }
        assertEquals(2, kinds.size)
    }

    @Test
    fun feedbackReadsWell() {
        for (level in 1..6) for (t in all(level)) {
            assertTrue("$t", t.solution.isNotEmpty() && !t.solution.endsWith("."))
            assertTrue("$t", t.tip.last() in ".!?")
            assertEquals(t.solution, t.review)
            // Eine große Zahl darf nie in der Mitte umbrechen.
            for (s in listOf(t.question, t.tip, t.solution)) assertTrue(s, !Regex("\\d \\d{3}(\\D|$)").containsMatchIn(s))
        }
    }

    @Test
    fun explanation() {
        val e = Explanations.LARGE_NUMBERS
        assertEquals(Picture.PlaceTable(345678), e.steps[0].picture)
        assertEquals("72\u00A0000", e.tryIt.label(e.tryIt.answer))
        assertEquals(Grade.VS4, Topics.byOp(Op.LARGE_NUMBERS).grade)
    }
}
