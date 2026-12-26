package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class AnglesTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.ANGLES, level, it) }
    private fun numbers(s: String) = Regex("\\d+").findAll(s).map { it.value.toInt() }.toList()
    private fun kind(d: Int) = when { d < 90 -> "spitz"; d == 90 -> "recht"; d < 180 -> "stumpf"; else -> "gestreckt" }

    @Test
    fun namesAndStars() {
        assertEquals("stars_winkel_6", Op.ANGLES.starsKey(6))
        assertEquals("Winkel erkennen", Op.ANGLES.tableTitle(1))
        assertEquals("Besondere Dreiecke", Op.ANGLES.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.ANGLES, level, Random(s)).size)
    }

    @Test
    fun recognizing() {
        for (t in all(1)) {
            val d = (t.picture as Picture.Angles).items.single().degrees
            assertEquals("$t", kind(d), t.answer)
            assertTrue("$t", d == 90 || abs(d - 90) >= 20)
        }
        for (k in listOf("spitz", "recht", "stumpf")) assertTrue(k, all(1).count { it.answer == k } > 300)
    }

    @Test
    fun kinds() {
        for (t in all(2)) assertEquals("$t", kind(numbers(t.question).single()), t.answer)
        assertEquals(4, all(2).map { it.answer }.distinct().size)
    }

    @Test
    fun estimating() {
        for (t in all(3)) {
            val d = (t.picture as Picture.Angles).items.single().degrees
            assertEquals("$t", "$d°", t.answer)
            val c = t.choices!!.map { numbers(it).single() }
            for (x in c) for (y in c) assertTrue("$t", x == y || abs(x - y) >= 30)
            assertTrue("$t", c.all { it in 10..170 })
        }
    }

    @Test
    fun sideAngles() {
        for (t in all(4)) {
            val p = t.picture as Picture.SideAngles
            assertEquals("$t", 180, p.degrees + t.answer.toInt())
            assertEquals("${p.degrees}°", p.first)
            assertEquals("β", p.second)
        }
    }

    @Test
    fun triangles() {
        val searched = mutableSetOf<String>()
        for (level in 5..6) for (t in all(level)) {
            val p = t.picture as Picture.AngleTriangle
            val angles = listOf(p.alpha, p.beta, 180 - p.alpha - p.beta)
            val labels = listOf(p.a, p.b, p.c)
            val greek = if ("γ" in t.question) "γ" else "α"
            assertEquals("$t", angles[labels.indexOf(greek)], t.answer.toInt())
            labels.zip(angles).filter { it.first.endsWith("°") }.forEach { (l, a) -> assertEquals("$t", "$a°", l) }
            assertTrue("$t", angles.all { it >= 30 })
            when (p.equal) {
                2 -> assertEquals("$t", p.alpha, p.beta)
                3 -> assertEquals("$t", listOf(60, 60, 60), angles)
                else -> assertTrue("$t", level == 5 || p.alpha == 90)
            }
            if (level == 6) searched += "${p.equal}$greek"
        }
        assertEquals(setOf("0γ", "2γ", "2α", "3γ"), searched)
    }

    @Test
    fun choicesAndFeedback() {
        for (level in 1..6) for (t in all(level)) {
            t.choices?.let { c -> assertTrue("$t", c.size == 3 && c.distinct().size == 3 && t.answer in c) }
            assertTrue("$t", t.tip.last() in ".!?" && !t.solution.endsWith("."))
            assertTrue("$t", t.question.length <= 62)
        }
    }

    @Test
    fun explanation() {
        val e = Explanations.ANGLES
        assertEquals(listOf(50, 90, 130), (e.steps[0].picture as Picture.Angles).items.map { it.degrees })
        assertEquals(80, e.tryIt.answer)
        assertEquals(Grade.MS2, Topics.byOp(Op.ANGLES).grade)
        assertEquals("Skateboard", Worlds.forOp(Op.ANGLES)!!.sticker)
    }
}
