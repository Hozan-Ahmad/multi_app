package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class AreaTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.AREA, level, it) }
    private fun n(s: String) = BigDecimal(s.replace(',', '.'))
    private fun numbers(s: String) = Regex("\\d+(,\\d+)?").findAll(s).map { n(it.value) }.toList()
    private val two = BigDecimal(2)
    private fun same(t: SchoolTask, expected: BigDecimal) = assertEquals("$t", 0, expected.compareTo(n(t.answer)))

    @Test
    fun namesAndStars() {
        assertEquals("stars_area_6", Op.AREA.starsKey(6))
        assertEquals("Flächenmaße", Op.AREA.tableTitle(4))
        assertTrue(Op.AREA.hasComma)
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun countedSquaresMatchThePicture() {
        for (t in all(1)) {
            val g = t.picture as Picture.AreaGrid
            assertEquals("Umfang" in t.question, !g.area)
            same(t, BigDecimal(if (g.area) g.cols * g.rows else 2 * (g.cols + g.rows)))
        }
    }

    @Test
    fun perimeterAndAreaMatchTheLabels() {
        for (level in 2..3) for (t in all(level)) {
            val p = t.picture as Picture.Rectangle
            val a = numbers(p.a).single()
            val square = "Quadrat" in t.question
            assertEquals("$t", square, p.b.isEmpty())
            val b = if (square) a else numbers(p.b).single()
            if (!square) assertTrue("$t", a > b)
            assertEquals(level == 3, p.area)
            same(t, if (level == 2) two * (a + b) else a * b)
            // Die Einheit in der Frage passt zu den Seiten.
            val unit = p.a.substringAfter('\u00A0')
            assertTrue("$t", t.question.endsWith(" in $unit${if (level == 3) "²" else ""}?"))
        }
    }

    @Test
    fun convertingAreasIsCorrect() {
        val factor = listOf("mm²", "cm²", "dm²", "m²", "a", "ha", "km²").withIndex().associate { (i, u) -> u to BigDecimal(100).pow(i) }
        val used = mutableSetOf<String>()
        for (t in all(4)) {
            val (left, right) = t.question.split(" = ?\u00A0")
            val from = left.substringAfter('\u00A0')
            assertEquals(0, (numbers(left)[0] * factor.getValue(from)).compareTo(n(t.answer) * factor.getValue(right)))
            used += from
        }
        assertEquals(factor.keys, used)
    }

    @Test
    fun missingSideIsCorrect() {
        for (t in all(5)) {
            val x = numbers(t.question.replace("²", ""))
            val s = n(t.answer)
            when {
                "Quadrat" in t.question -> assertEquals(t.question, 0, (s * BigDecimal(4)).compareTo(x[0]))
                "Fläche" in t.question -> assertEquals(t.question, 0, (s * x[1]).compareTo(x[0]))
                else -> assertEquals(t.question, 0, (two * (s + x[1])).compareTo(x[0]))
            }
            assertTrue("$t", s.signum() > 0)
        }
    }

    @Test
    fun wordProblemsAreCorrect() {
        val kinds = mutableSetOf<String>()
        for (t in all(6)) {
            val q = t.question.replace("m²", "qm").replace("1\u00A0qm", "qm")
            val x = numbers(q)
            assertTrue("$t", x[0] > x[1])
            same(t, when {
                "Zaun" in q || "Leiste" in q || "läufst" in q -> two * (x[0] + x[1])
                "€" in q -> x[0] * x[1] * x[2]
                else -> x[0] * x[1]
            })
            kinds += t.question.substringBefore(" ist ")
        }
        assertEquals(6, kinds.size)
    }

    @Test
    fun explanation() {
        assertEquals(Picture.AreaGrid(5, 3, area = true), SchoolExplanations.AREA.steps[1].picture)
        assertTrue(SchoolExplanations.AREA.tryIt.check(24))
    }
}
