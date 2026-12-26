package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ShapesTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.SHAPES, level, it) }
    private fun shapes(t: SchoolTask) = (t.picture as Picture.Shapes).items.map { it.shape }

    @Test
    fun namesAndStars() {
        assertEquals("stars_formen_6", Op.SHAPES.starsKey(6))
        assertEquals("Formen erkennen", Op.SHAPES.tableTitle(1))
        assertEquals("Formen im Alltag", Op.SHAPES.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.SHAPES, level, Random(s)).size)
    }

    @Test
    fun recognising() {
        for (t in all(1)) assertEquals("$t", shapes(t).single().title, t.answer)
        assertEquals(setOf("Kreis", "Dreieck", "Quadrat", "Rechteck"), all(1).map { it.answer }.toSet())
    }

    @Test
    fun corners() {
        assertEquals(listOf(0, 3, 4, 4, 5, 6), Shape.entries.map { it.corners })
        for (t in all(2)) assertEquals("$t", shapes(t).single().corners, t.answer.toInt())
    }

    @Test
    fun counting() {
        for (t in all(3)) {
            val wanted = Shape.entries.single { it.plural == t.question.removePrefix("Wie viele ").removeSuffix(" siehst du?") }
            assertEquals("$t", shapes(t).count { it == wanted }, t.answer.toInt())
            assertTrue("$t", t.answer.toInt() >= 1 && shapes(t).size <= 10)
            if (wanted == Shape.RECTANGLE) assertTrue("$t", Shape.SQUARE !in shapes(t)) // ein Quadrat ist auch ein Rechteck
        }
    }

    /** Das Muster wiederholt sich mindestens einmal ganz, bevor gefragt wird. */
    @Test
    fun patterns() {
        for (t in all(4)) {
            val row = shapes(t).map { it.title }
            assertTrue("$t", (t.picture as Picture.Shapes).next)
            val period = (2..3).first { p -> row.indices.all { it < p || row[it] == row[it - p] } }
            assertTrue("$t", row.size >= 2 * period)
            assertEquals("$t", row[row.size - period], t.answer)
        }
    }

    @Test
    fun oddOneOut() {
        for (t in all(5)) {
            val row = shapes(t)
            assertEquals(4, row.size)
            assertEquals("$t", 1, row.count { it == row[t.answer.toInt() - 1] })
            assertEquals("$t", 2, row.distinct().size)
            assertEquals(listOf("1", "2", "3", "4"), t.choices)
        }
    }

    @Test
    fun choicesAndFeedback() {
        for (level in 1..6) for (t in all(level)) {
            t.choices?.let { c -> assertTrue("$t", c.distinct().size == c.size && c.count { it == t.answer } == 1) }
            assertTrue("$t", t.tip.last() in ".!?…" && !t.solution.endsWith("."))
            assertTrue("$t", t.question.length <= 62)
        }
    }

    @Test
    fun explanation() {
        val e = Explanations.SHAPES
        assertEquals(listOf("Kreis", "Dreieck", "Quadrat", "Rechteck"), (e.steps[0].picture as Picture.Shapes).items.map { it.shape.title })
        assertEquals(3, e.tryIt.answer)
        assertEquals(Grade.VS1, Topics.byOp(Op.SHAPES).grade)
    }
}
