package com.multiapp.einmaleins

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rechnet jede Aufgabe nur aus Text und Bild noch einmal nach. */
class CylinderTest {
    private fun all(level: Int) = (0 until 3000).map { SchoolTasks.create(Op.CYLINDER, level, it) }
    private fun plain(s: String) = s.replace('\u00A0', ' ')
    private fun String.num() = replace(',', '.').toDouble()
    private val pi = 3.14

    private fun shape(t: SchoolTask) = t.picture as Picture.Cylinder
    private fun radius(t: SchoolTask): Double {
        val (name, n) = Regex("([rd]) = (\\d+) [cd]m").matchEntire(plain(shape(t).label))!!.destructured
        assertEquals("$t", name == "r", shape(t).radius)
        return n.num() / if (name == "r") 1 else 2
    }
    private fun height(t: SchoolTask) = Regex("h = (\\d+) [cd]m").matchEntire(plain(shape(t).height))!!.groupValues[1].num()
    private fun check(t: SchoolTask, expected: Double) = assertEquals("$t", expected, t.answer.num(), 1e-6)

    @Test
    fun everyRoundIsFull() {
        assertEquals("stars_zylinder_6", Op.CYLINDER.starsKey(6))
        assertEquals(Grade.MS4, Topics.byOp(Op.CYLINDER).grade)
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.CYLINDER, level, Random(s)).size)
    }

    @Test
    fun picturesMatchTheAnswers() {
        for (t in all(1)) check(t, Regex("G = (\\d+) ").find(plain(shape(t).label))!!.groupValues[1].num() * height(t))
        for (t in all(2)) check(t, radius(t) * radius(t) * pi * height(t))
        for (t in all(3)) check(t, 2 * radius(t) * pi * height(t))
        for (t in all(4)) check(t, 2 * radius(t) * radius(t) * pi + 2 * radius(t) * pi * height(t))
        for (level in 2..4) for (t in all(level)) assertEquals("$t", (height(t) / (2 * radius(t))).toFloat(), shape(t).tall, .001f)
        for (level in 2..6) for (t in all(level)) assertTrue("$t", t.question.endsWith("Rechne mit π\u00A0=\u00A03,14."))
        for (level in 1..6) for (t in all(level)) assertTrue("$t", t.answer.length <= 7 && ',' !in t.answer.dropLast(3))
    }

    /** Einheiten: Maß, Frage und Ergebnis passen zusammen. */
    @Test
    fun unitsFit() {
        for (level in 1..5) for (t in all(level)) {
            val unit = if ("dm" in shape(t).height || "dm" in shape(t).label) "dm" else "cm"
            assertFalse("$t", (if (unit == "dm") "cm" else "dm") in shape(t).label + shape(t).height + t.question + t.steps)
            val wanted = when (level) { 1, 2 -> "$unit³?"; 3, 4 -> "$unit²?"; else -> "$unit ist die Höhe?" }
            assertTrue("$t", wanted in plain(t.question))
        }
    }

    @Test
    fun searchedHeight() {
        val kinds = mutableSetOf<Boolean>()
        for (t in all(5)) {
            assertEquals("h = ?", plain(shape(t).height))
            val n = Regex("ist ([\\d,]+) ").find(plain(t.question))!!.groupValues[1].num()
            val r = radius(t)
            val volume = "Volumen" in t.question
            assertEquals("$t", n, (if (volume) r * r * pi else 2 * r * pi) * t.answer.num(), 1e-6)
            kinds += volume
        }
        assertEquals(2, kinds.size)
    }

    @Test
    fun everydayTasks() {
        val seen = mutableSetOf<String>()
        for (t in all(6)) {
            val q = plain(t.question)
            val (a, h) = Regex("(\\d+) (?:cm|dm|m)\\b").findAll(q).map { it.groupValues[1].num() }.toList()
            val r = if ("Radius" in q) a else a / 2
            val word = listOf("Etikett", "Turm", "Dose", "Regentonne", "Brunnen", "Kerze").first { it in q }
            check(t, if (word == "Etikett" || word == "Turm") 2 * r * pi * h else r * r * pi * h)
            seen += word
        }
        assertEquals(6, seen.size)
    }

    /** Bei Radius 2 wäre der Mantel so groß wie das Volumen, dann fällt Verwechseln nicht auf. */
    @Test
    fun mixingUpIsNeverRight() {
        for (level in listOf(2, 3, 6)) for (t in all(level)) {
            val steps = plain(t.steps.joinToString())
            assertFalse("$t", "· 3,14 = 12,56 " in steps)
        }
    }

    @Test
    fun calculatorPiIsAlsoRight() {
        val t = all(2).first { it.answer == "785" } // 5 · 5 · 10 · π = 785,398…
        for (ok in listOf("785", "785,0", "785,4", "785,40")) assertTrue(ok, t.isRight(ok))
        for (no in listOf("785,5", "786", "7850", "314")) assertFalse(no, t.isRight(no))
    }

    @Test
    fun typicalMistakes() {
        fun says(level: Int, label: String, high: String, input: String): String {
            val t = all(level).first { plain(shape(it).label).startsWith(label) && plain(shape(it).height).startsWith(high) }
            return Slips.explain(t, input).orEmpty()
        }
        assertTrue("Hier wurde zusammengezählt" in all(1).first().let { t -> Slips.explain(t, "${(Regex("\\d+").find(shape(t).label)!!.value.toInt() + height(t).toInt())}").orEmpty() })
        assertTrue("Mantel" in says(2, "r = 5 ", "h = 10 ", "314"))
        assertTrue("erst die Grundfläche" in says(2, "r = 5 ", "h = 10 ", "78,5"))
        assertTrue("Komma" in says(2, "r = 5 ", "h = 10 ", "78,50".replace("78,50", "7850")))
        assertTrue("Das ist das Volumen" in says(3, "r = 5 ", "h = 10 ", "785"))
        assertTrue("Boden und Deckel fehlen" in says(4, "r = 5 ", "h = 10 ", "314"))
        assertTrue("fehlt ein Kreis" in says(4, "r = 5 ", "h = 10 ", "392,5"))
        for (level in listOf(1, 2, 3, 4, 6)) assertTrue("Stufe $level", all(level).all { Slips.slips(it).isNotEmpty() })
        assertTrue(all(5).count { Slips.slips(it).isNotEmpty() } > 2000)
    }
}
