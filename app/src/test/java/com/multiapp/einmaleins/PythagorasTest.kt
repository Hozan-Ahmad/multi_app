package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PythagorasTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.PYTHAGORAS, level, it) }
    private fun ints(s: String) = Regex("\\d+").findAll(s).map { it.value.toInt() }.toList()
    private fun rightAngled(a: Int, b: Int, c: Int) = a * a + b * b == c * c

    @Test
    fun namesAndStars() {
        assertEquals("stars_pyth_6", Op.PYTHAGORAS.starsKey(6))
        assertEquals("Hypotenuse", Op.PYTHAGORAS.tableTitle(3))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun squaresAndRootsAreCorrect() {
        for (t in all(1)) {
            val n = t.question.removeSuffix("²").toInt()
            assertEquals("$t", n * n, t.answer.toInt())
        }
        for (t in all(2)) {
            val n = t.question.removePrefix("√").toInt()
            assertEquals("$t", n, t.answer.toInt() * t.answer.toInt())
        }
    }

    @Test
    fun trianglesMatchTheAnswer() {
        for (level in 3..4) for (t in all(level)) {
            val p = t.picture as Picture.RightTriangle
            val labels = listOf(p.a, p.b, p.c)
            assertEquals("$t", 1, labels.count { "?" in it })
            assertTrue("$t", "?" in labels[p.marked])
            assertEquals("$t", level == 3, p.marked == 2)
            val (a, b, c) = labels.map { if ("?" in it) t.answer.toInt() else ints(it).single() }
            assertTrue("$t", rightAngled(a, b, c))
            assertEquals("$t", a.toFloat() / b, p.high / p.wide, 0.001f) // das Bild hat die richtige Form
        }
    }

    @Test
    fun rightAngledOrNot() {
        val answers = mutableSetOf<String>()
        for (t in all(5)) {
            val (a, b, c) = ints(t.question)
            assertTrue("$t", a < b && b < c && a + b > c) // so ein Dreieck gibt es wirklich
            assertEquals("$t", if (rightAngled(a, b, c)) "Ja" else "Nein", t.answer)
            val nb = "\u00A0"
            assertEquals("$a${nb}cm, $b${nb}cm und $c${nb}cm: ${if (t.answer == "Ja") "" else "nicht "}rechtwinklig", t.review)
            answers += t.answer
        }
        assertEquals(setOf("Ja", "Nein"), answers)
    }

    @Test
    fun wordProblemsAreCorrect() {
        val kinds = mutableSetOf<String>()
        for (t in all(6)) {
            val (x, y) = ints(t.question)
            val z = t.answer.toInt()
            val kind = listOf("Leiter", "Diagonale", "Feld", "Drachen", "Norden").single { it in t.question }
            assertTrue("$t", if (kind == "Leiter" || kind == "Drachen") rightAngled(y, z, x) else rightAngled(x, y, z))
            if (kind == "Leiter") assertTrue("$t", y < z && x <= 13)
            kinds += kind
        }
        assertEquals(5, kinds.size)
    }

    /** Die Rückmeldung lautet „Richtig ist …“, darum darf die Lösung nicht mit einem neuen Satz beginnen. */
    @Test
    fun feedbackReadsWell() {
        for (level in listOf(1, 2, 3, 4, 6)) for (t in all(level)) {
            assertTrue("$t", t.solution.first().let { it.isDigit() || it == '√' })
        }
        for (t in all(5)) assertTrue("$t", t.solution.startsWith(t.answer))
    }

    @Test
    fun explanation() {
        val e = Explanations.PYTHAGORAS
        assertEquals("a² + b² = c²", e.steps[0].formula.joinToString("") { it.text })
        assertTrue(e.tryIt.check(10))
    }
}
