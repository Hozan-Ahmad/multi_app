package com.multiapp.einmaleins

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rechnet jede Aufgabe nur aus Text und Bild noch einmal nach. */
class RatioTest {
    private fun all(level: Int) = (0 until 3000).map { SchoolTasks.create(Op.RATIO, level, it) }
    private fun plain(s: String) = s.replace(Regex("(?<=\\d)\u00A0(?=\\d{3}(?!\\d))"), "").replace('\u00A0', ' ')
    private fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)
    private fun find(pattern: String, s: String) = Regex(pattern).find(s)?.groupValues?.drop(1) ?: throw AssertionError("$pattern: $s")

    /** Länge in cm. */
    private fun cm(n: String, unit: String) = n.toInt() * when (unit) { "cm" -> 1; "m" -> 100; else -> 100_000 }

    @Test
    fun everyRoundIsFull() {
        assertEquals("stars_verhaeltnis_6", Op.RATIO.starsKey(6))
        assertEquals(Grade.MS3, Topics.byOp(Op.RATIO).grade)
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.RATIO, level, Random(s)).size)
    }

    @Test
    fun reducing() {
        for (t in all(1)) {
            val (x, y) = Regex("\\d+").findAll(t.question).map { it.value.toInt() }.toList()
            assertEquals("$t", "${x / gcd(x, y)} : ${y / gcd(x, y)}", plain(t.answer))
            assertEquals("$t", 3, t.choices!!.toSet().size)
        }
    }

    @Test
    fun completing() {
        for (t in all(2)) {
            val (a, b, c, d) = plain(t.question.replace("?", t.answer)).split(" : ", " = ").map { it.toInt() }
            assertEquals("$t", a * d, b * c)
            assertTrue("$t", a != b)
        }
    }

    @Test
    fun sharing() {
        for (t in all(3)) {
            val q = plain(t.question)
            val (a, b) = find("(\\d+) : (\\d+)", q).map { it.toInt() }
            val total = find("(\\d+) (?:€|ml|kg)", q)[0].toInt()
            val first = find("(\\p{L}+) und \\p{L}+", q)[0]
            val asked = find("bekommt (\\p{L}+)|(?:ml|kg) (\\p{L}+) brauchst", q).first { it.isNotEmpty() }
            assertEquals("$t", 0, total % (a + b))
            assertEquals("$t", total / (a + b) * if (asked == first) a else b, t.answer.toInt())
        }
    }

    @Test
    fun scales() {
        val units = mutableSetOf<String>()
        for (t in all(4)) {
            val q = plain(t.question)
            val length = (t.picture as? Picture.MapRoute)?.cm ?: find("(\\d+) cm", q)[0].toInt()
            val unit = find("Wie viele (k?m) ", q)[0]
            assertEquals("$t", length * find("1 : (\\d+)", q)[0].toInt(), cm(t.answer, unit))
            assertTrue("$t", length <= 9 || t.picture == Picture.None)
            units += unit
        }
        assertEquals(setOf("m", "km"), units)
        assertTrue(all(4).count { it.picture is Picture.MapRoute } in 700..1300)
        for (t in all(5)) {
            val q = plain(t.question)
            val (n, unit) = find("(\\d+) (k?m) lang", q)
            assertEquals("$t", cm(n, unit), t.answer.toInt() * find("1 : (\\d+)", q)[0].toInt())
        }
        for (t in all(6)) {
            val q = plain(t.question)
            val (n, unit) = find("(\\d+) (k?m)\\.", q)
            assertEquals("$t", cm(n, unit), t.answer.toInt() * find("(\\d+) cm", q)[0].toInt())
        }
    }

    @Test
    fun typicalMistakes() {
        fun says(level: Int, question: String, input: String): String =
            (0 until 20_000).asSequence().map { SchoolTasks.create(Op.RATIO, level, it) }.first { question in plain(it.question) }.let { Slips.explain(it, input) }.orEmpty()
        assertTrue("weiter kürzen" in all(1).first { "18 : 12" in plain(it.question) }.let { Slips.explain(it, "9\u00A0:\u00A06") ?: Slips.explain(it, "6\u00A0:\u00A04") }.orEmpty())
        assertTrue("nicht addiert" in says(2, "2 : 3 = 8 : ?", "9"))
        assertTrue("Das sind cm" in says(4, "1 : 500 ist ein Schulhof 6 cm", "3000"))
        assertTrue("in cm um" in says(6, "Ein Modellauto ist 8 cm lang, das echte Auto 4 m", "0,5"))
        for (level in 1..6) assertTrue("Stufe $level", all(level).all { Slips.slips(it).isNotEmpty() })
    }
}
