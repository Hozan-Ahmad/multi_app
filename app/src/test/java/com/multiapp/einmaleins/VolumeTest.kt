package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class VolumeTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.VOLUME, level, it) }
    private fun numbers(s: String) = Regex("\\d+").findAll(s).map { it.value.toInt() }.toList()

    @Test
    fun namesAndStars() {
        assertEquals("stars_volumen_6", Op.VOLUME.starsKey(6))
        assertEquals("Würfel zählen", Op.VOLUME.tableTitle(1))
        assertEquals("Textaufgaben", Op.VOLUME.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.VOLUME, level, Random(s)).size)
    }

    @Test
    fun picturesMatchTheAnswer() {
        for (level in listOf(1, 2)) for (t in all(level)) {
            val p = t.picture as Picture.Cuboid
            assertEquals("$t", p.width * p.depth * p.height, t.answer.toInt())
            assertEquals("$t", level == 1, p.cubes)
        }
        for (t in all(4)) {
            val p = t.picture as Picture.Cuboid
            assertEquals("$t", 2 * (p.width * p.depth + p.width * p.height + p.depth * p.height), t.answer.toInt())
        }
    }

    @Test
    fun cube() {
        for (t in all(3)) { val n = numbers(t.question)[0]; assertEquals("$t", if ("cm³" in t.question) n * n * n else 6 * n * n, t.answer.toInt()) }
    }

    @Test
    fun units() {
        // Alles in cm³
        val size = mapOf("cm³" to 1L, "ml" to 1L, "dm³" to 1000L, "l" to 1000L, "m³" to 1_000_000L)
        for (t in all(5)) {
            val m = Regex("(\\d+) (\\S+) = \\? (\\S+)").matchEntire(t.question.replace('\u00A0', ' '))!!
            assertEquals("$t", m.groupValues[1].toLong() * size.getValue(m.groupValues[2]), t.answer.toLong() * size.getValue(m.groupValues[3]))
        }
    }

    @Test
    fun wordProblems() {
        for (t in all(6)) {
            val n = numbers(t.question)
            assertEquals("$t", if ("Liter" in t.question) n[0] * n[1] * n[2] else n[0] / (n[1] * n[2]), t.answer.toInt())
            if ("Liter" !in t.question) assertEquals("$t", 0, n[0] % (n[1] * n[2]))
        }
    }

    @Test
    fun feedback() {
        for (level in 1..6) for (t in all(level)) {
            assertTrue("$t", t.tip.last() in ".!?" && !t.solution.endsWith("."))
            assertTrue("$t", t.answer.length <= 8 && t.question.length <= if (level == 6) 105 else 62)
        }
    }

    @Test
    fun explanation() {
        assertEquals(24, Explanations.VOLUME.tryIt.answer)
        assertEquals(Grade.MS3, Topics.byOp(Op.VOLUME).grade)
        assertEquals("Wasserrutsche", Worlds.forOp(Op.VOLUME)!!.sticker)
    }
}
