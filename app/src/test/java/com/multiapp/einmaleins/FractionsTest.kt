package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FractionsTest {
    private val op = Op.FRACTIONS
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(op, level, it) }

    /** „3/8“ als Zähler und Nenner. */
    private fun f(s: String) = s.split("/").let { (n, d) -> n.toInt() to d.toInt() }
    private fun compare(a: Pair<Int, Int>, b: Pair<Int, Int>) = (a.first * b.second).compareTo(b.first * a.second)

    @Test
    fun namesAndStars() {
        assertEquals(5, op.units)
        assertEquals("stars_frac_5", op.starsKey(5))
        assertEquals("Bruchteil berechnen", op.tableTitle(5))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun picturesMatchTheAnswerAndOnlyOneChoiceHasThatValue() {
        for (t in all(1)) {
            val p = t.picture as Picture.FractionShape
            assertEquals("${p.first}/${p.parts}", t.answer)
            assertTrue(p.first in 1 until p.parts)
            assertEquals("$t", 1, t.choices!!.count { compare(f(it), f(t.answer)) == 0 })
        }
    }

    @Test
    fun comparingIsCorrect() {
        val signs = mutableSetOf<String>()
        for (t in all(2)) {
            val (a, b) = t.question.split("  ?  ").map { f(it) }
            val c = compare(a, b)
            assertEquals(t.question, if (c < 0) "<" else if (c > 0) ">" else "=", t.answer)
            assertTrue(t.question, a != b && a.first < a.second && b.first < b.second)
            signs += t.answer
        }
        assertEquals(setOf("<", "=", ">"), signs)
    }

    @Test
    fun addingAndTakingAwayKeepTheDenominator() {
        for (level in 3..4) for (t in all(level)) {
            val (a, sign, b) = t.question.removeSuffix(" = ?").split(" ")
            val (x, d) = f(a); val (y, e) = f(b); val (n, r) = f(t.answer)
            assertEquals(d, e)
            assertEquals(d, r)
            assertEquals(t.question, if (sign == "+") x + y else x - y, n)
            assertTrue(t.question, n in 1..d)
            assertEquals("$t", 1, t.choices!!.count { compare(f(it), f(t.answer)) == 0 })
        }
    }

    @Test
    fun partOfANumberIsCorrect() {
        for (t in all(5)) {
            val (a, n) = t.question.removeSuffix(" = ?").split(" von ")
            val (x, d) = f(a)
            assertEquals(0, n.toInt() % d)
            assertEquals(t.question, "${n.toInt() / d * x}", t.answer)
        }
    }

    @Test
    fun explanationColoursTheNumeratorsLikeThePieces() {
        val s = Explanations.FRACTIONS.steps
        assertEquals(Picture.FractionShape(8, 3), s[0].picture)
        assertEquals(listOf("3/8"), s[0].formula.filter { it.colored }.map { it.text })
        assertEquals(Picture.FractionShape(8, 3, 2), s[2].picture)
        assertEquals(listOf("3/8"), s[2].formula.filter { it.colored }.map { it.text })
        assertEquals(listOf("2/8"), s[2].formula.filter { it.second }.map { it.text })
        assertTrue(Explanations.FRACTIONS.tryIt.check(1))
    }

    /** Gemerkte schwierige Aufgaben speichern nur Thema, Stufe und Nummer. Neue Themen dürfen daran nichts ändern. */
    @Test
    fun savedTasksStayTheSame() {
        val saved = listOf("t|GEOMETRY|3|7", "t|LENGTHS|1|7", "t|DECIMALS|5|7", "t|DECIMAL_CALC|1|7")
        assertEquals("Parallele Geraden haben überall den gleichen Normalabstand. / 24 km = ? m / Runde 6,042 auf Hundertstel. / 31,752 + 0,079", saved.joinToString(" / ") { Tasks.fromKey(it)!!.question })
    }
}
