package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WallTest {
    private fun s(row: Int, at: Int) = Stone(row, at)
    /** 12 / 5 7 / 2 3 4; es fehlen 5, 3 und 7. */
    private fun small() = Wall(listOf(2, 3, 4), setOf(s(0, 0), s(0, 2), s(1, 0)))
    private fun rounds() = WallTasks.OPS.flatMap { op -> listOf(listOf(1), listOf(1, 2, 3, 4), (1..op.units).toList()).flatMap { l -> (0 until 300).map { Triple(op, l, WallTasks.draw(op, l, Random(it))) } } }

    @Test
    fun rowsAddUp() {
        assertEquals(listOf(listOf(2, 3, 4), listOf(5, 7), listOf(12)), small().rows)
        assertEquals(12, small().top)
        assertEquals(6, small().stones.size)
    }

    @Test
    fun factUsesTheStonesAroundIt() {
        val w = small()
        assertEquals(Fact(2, 3, Op.PLUS_MINUS), w.fact(s(1, 0), setOf(s(0, 0), s(0, 1)), Op.PLUS_MINUS))
        assertEquals(Fact(5, 2, Op.PLUS_MINUS, minus = true), w.fact(s(0, 1), setOf(s(1, 0), s(0, 0)), Op.PLUS_MINUS))
        assertEquals(Fact(5, 3, Op.PLUS_MINUS, minus = true), w.fact(s(0, 0), setOf(s(1, 0), s(0, 1)), Op.PLUS_MINUS))
        assertNull(w.fact(s(2, 0), setOf(s(1, 0), s(0, 0)), Op.PLUS_MINUS))
        assertTrue(w.isSolvable())
        // Ecken und Spitze: Die Mitte müsste man raten.
        assertFalse(Wall(listOf(2, 3, 4), setOf(s(0, 0), s(0, 2), s(2, 0))).isSolvable())
    }

    @Test
    fun wallsAreSolvableAndFitTheTopic() {
        for ((op, levels, walls) in rounds()) {
            assertEquals(WallTasks.WALLS, walls.size)
            assertEquals(walls.size, walls.map { it.rows }.distinct().size)
            walls.forEachIndexed { i, w ->
                val limit = WallTasks.limit(op, levels, i)
                assertTrue("$op ${w.rows}", w.isSolvable() && w.top in limit / 2..limit && w.stones.all { w.value(it) >= 1 })
                assertEquals(if (i == 0) 3 else if (w.rows[0].size == 4) 5 else 3, w.given.size)
                val base = w.stones.filter { it.row == 0 }
                assertEquals("$op ${w.given}", i == 0, w.given.containsAll(base))
                assertTrue(w.stones.all { w.value(it) % WallTasks.step(op, levels, i) == 0 })
            }
        }
        assertEquals(listOf(1, 10, 10, 10), (0..3).map { WallTasks.step(Op.PLUS_MINUS_100, listOf(1, 2), it) })
        assertEquals(listOf(1, 10, 10, 1), (0..3).map { WallTasks.step(Op.PLUS_MINUS_1000, listOf(1, 7), it) })
        assertEquals(10, WallTasks.limit(Op.PLUS_MINUS, listOf(1, 2), 3))
        assertEquals(20, WallTasks.limit(Op.PLUS_MINUS, listOf(1, 3), 3))
    }

    @Test
    fun wallsDiffer() {
        for ((key, group) in rounds().groupBy { it.first to it.second }) for (i in 0 until WallTasks.WALLS) {
            val different = group.map { it.third[i].rows }.distinct().size
            assertTrue("$key Mauer ${i + 1}: $different", different > 20)
        }
        fun height(op: Op, vararg levels: Int) = WallTasks.draw(op, levels.toList(), Random(1)).last().rows.size
        assertEquals(listOf(3, 3, 4, 4), listOf(height(Op.PLUS_MINUS, 1, 4), height(Op.PLUS_MINUS_100, 1), height(Op.PLUS_MINUS_100, 1, 3), height(Op.PLUS_MINUS_1000, 1)))
    }

    @Test
    fun followingTheSelectionFinishesEveryRound() {
        for ((op, _, walls) in rounds()) {
            val g = WallGame(op, walls)
            var typed = 0
            while (!g.isFinished) {
                if (g.wallDone) g.nextWall()
                assertEquals(WallAnswer.RIGHT, g.answer("${g.current.value(g.selected!!)}"))
                typed++
            }
            assertEquals(g.total, typed)
            assertEquals(g.total, g.firstTry)
            assertEquals("$op", if (walls.last().rows.size == 4) 14 else 12, typed)
            assertNull(g.selected)
        }
    }

    @Test
    fun mistakesCountOncePerStone() {
        val g = WallGame(Op.PLUS_MINUS, listOf(small()))
        assertEquals(s(0, 1), g.selected)
        assertEquals("Oben steht 5, daneben 2. Rechne 5\u00A0−\u00A02.", g.hint())
        assertEquals("Oben steht 5, daneben 2. Rechne 5 minus 2.", Speech.say(g.hint(), Op.PLUS_MINUS))
        assertEquals(WallAnswer.WRONG, g.answer("7"))
        assertEquals(WallAnswer.WRONG, g.answer("8"))
        assertEquals(WallAnswer.RIGHT, g.answer("3"))
        assertEquals("Darunter stehen 3 und 4. Rechne 3\u00A0+\u00A04.", g.hint())
        assertEquals("Darunter stehen 3 und 4. Rechne 3 plus 4.", Speech.say(g.hint(), Op.PLUS_MINUS))
        assertEquals(2, g.firstTry)
        assertEquals(3, g.total)
    }

    @Test
    fun stonesCanBeChosenFreely() {
        val g = WallGame(Op.PLUS_MINUS, listOf(small()))
        g.select(s(0, 0)) // steht schon da
        assertEquals(s(0, 1), g.selected)
        g.select(s(2, 0)) // dafür fehlt noch ein Stein
        assertEquals("Hier fehlt noch ein Stein. Such dir zuerst einen anderen aus.", g.hint())
        assertEquals(WallAnswer.EARLY, g.answer("9"))
        assertEquals(3, g.firstTry)
        assertEquals(WallAnswer.RIGHT, g.answer("12")) // vorausgedacht ist auch richtig
        assertEquals(s(0, 1), g.selected)
    }

    @Test
    fun nextWallOnlyWhenDone() {
        val g = WallGame(Op.PLUS_MINUS, listOf(small(), small()))
        g.nextWall()
        assertEquals(0, g.index)
        repeat(3) { g.answer("${g.current.value(g.selected!!)}") }
        assertTrue(g.wallDone && !g.isFinished)
        g.nextWall()
        assertEquals(1, g.index)
        assertFalse(g.wallDone)
        assertEquals(s(0, 1), g.selected)
    }
}
