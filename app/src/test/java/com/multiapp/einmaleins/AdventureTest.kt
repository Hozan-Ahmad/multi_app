package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class AdventureTest {
    private fun game() = Adventure { (1..10).map { Fact(it, 2) } }
    private fun Adventure.right(): Move = answer("${(current as Fact).result}")
    private fun Adventure.wrong(): Move = answer("999")

    @Test
    fun perfectGameTakesEightTasks() {
        val g = game()
        val steps = List(8) { g.right() }
        assertEquals(listOf(1, 2, 4, 5, 6, 8, 9, 10), steps.map { it.to })
        assertEquals(listOf(3, 6), steps.indices.filter { steps[it].jump }.map { it + 1 })
        assertTrue(steps.all { it.firstTry })
        assertTrue(g.isFinished)
        assertTrue(g.missed.isEmpty())
    }

    @Test
    fun firstMistakeKeepsTaskAndField() {
        val g = game()
        g.right()
        g.right()
        val task = g.current
        val miss = g.wrong()
        assertFalse(miss.right)
        assertTrue(miss.firstTry)
        assertFalse(miss.showSolution)
        assertEquals(task, g.current)
        assertEquals(2, g.field)
        val second = g.right()
        assertFalse(second.firstTry)
        assertFalse(second.jump)
        assertEquals(3, second.to)
        assertEquals(setOf(task), g.missed)
        // Danach wird für den Super-Sprung neu gezählt.
        assertEquals(listOf(false, false, true), List(3) { g.right().jump })
    }

    @Test
    fun secondMistakeShowsSolutionAndTaskReturnsAfterThreeOthers() {
        val g = game()
        val task = g.current
        g.wrong()
        val step = g.wrong()
        assertTrue(step.showSolution)
        assertFalse(step.firstTry)
        assertEquals(0, g.field)
        repeat(3) {
            assertNotEquals(task, g.current)
            g.right()
        }
        assertEquals(task, g.current)
    }

    @Test
    fun chestOpensOnceEvenWhenJumpedOver() {
        val g = game()
        g.wrong()
        g.right() // Feld 1 im zweiten Versuch
        val steps = List(8) { if (g.isFinished) null else g.right() }.filterNotNull()
        assertEquals(listOf(2, 3, 5), steps.take(3).map { it.to })
        assertEquals(1, steps.count { it.chest })

        val over = game()
        over.wrong()
        over.right()
        over.wrong()
        over.right() // Feld 2, dann 3, 4 und Sprung auf 6
        val jump = List(3) { over.right() }.last()
        assertEquals(4 to 6, jump.from to jump.to)
        assertTrue(jump.chest)
        assertFalse(over.right().chest)
    }

    @Test
    fun neverBeyondTheGoal() {
        val g = game()
        repeat(4) { // vier Aufgaben im zweiten Versuch: Feld 4, dann 5, 6, 8, 9 …
            g.wrong()
            g.right()
        }
        repeat(3) { g.right() } // Feld 8
        g.wrong()
        g.right() // Feld 9
        assertEquals(9, g.field)
        assertEquals(10, g.right().to)
        assertTrue(g.isFinished)

        // Sprung von Feld 9: 7 Felder einzeln, dann drei hintereinander.
        val h = game()
        repeat(7) {
            h.wrong()
            h.right()
        }
        val last = List(3) { h.right() }.last()
        assertEquals(Triple(9, 10, true), Triple(last.from, last.to, last.jump))
        assertTrue(h.isFinished)
    }

    @Test
    fun supplyIsRefilled() {
        val g = Adventure { listOf(Fact(1, 2), Fact(2, 2)) }
        repeat(30) {
            val before = g.current
            if (g.wrong().showSolution) assertNotEquals(before, g.current)
        }
        assertEquals(0, g.field)
        assertFalse(g.isFinished)
    }

    @Test
    fun levelsWithStarsOnly() {
        assertEquals(listOf(3, 7), AdventureTasks.levels(Op.MULTIPLY) { if (it == 3 || it == 7) 1 else 0 })
        assertEquals(listOf(2), AdventureTasks.levels(Op.MULTIPLY) { 0 })
        assertEquals(listOf(2), AdventureTasks.levels(Op.DIVIDE) { 0 })
        assertEquals(listOf(1), AdventureTasks.levels(Op.CLOCK) { 0 })
    }

    @Test
    fun drawUsesOnlyChosenLevels() {
        for (op in Op.entries) {
            for (levels in listOf(AdventureTasks.levels(op) { 0 }, listOf(1, op.units), (1..op.units).toList())) {
                val tasks = AdventureTasks.draw(op, levels, Random(5))
                assertTrue("$op $levels: ${tasks.size}", tasks.map { it.key }.distinct().size >= 10)
                assertEquals("$op $levels", tasks.size, tasks.map { it.key }.distinct().size)
                for (t in tasks) if (t is SchoolTask) assertTrue(t.level in levels)
                if (op == Op.DIVIDE) assertTrue(tasks.all { (it as Fact).b in levels })
                if (op == Op.MULTIPLY) assertTrue(tasks.all { t -> (t as Fact).a in levels || t.b in levels })
            }
        }
    }

    @Test
    fun countsTasksSolvedAtTheFirstTry() {
        val perfect = game()
        repeat(8) { perfect.right() }
        assertEquals(8 to 8, perfect.firstTry to perfect.total)
        val g = game()
        g.wrong()
        g.wrong() // diese Aufgabe kommt später nochmal, zählt aber nur einmal
        while (!g.isFinished) g.right()
        assertEquals(1, g.missed.size)
        assertEquals(g.total - 1, g.firstTry)
        assertTrue(g.total <= 10)
    }

    @Test
    fun textsAfterARightAnswer() {
        fun say(calm: Boolean, from: Int, to: Int, jump: Boolean = false, chest: Boolean = false) =
            AdventureTexts.right("Richtig.", "3 × 4 = 12", Move(true, from, to, true, jump, chest), calm)
        assertEquals("Richtig. 3 × 4 = 12", say(false, 0, 1))
        assertEquals("Super-Sprung! 3 × 4 = 12\nHalbzeit! Noch 4 Felder.", say(false, 4, 6, jump = true, chest = true))
        assertEquals("Richtig. 3 × 4 = 12", say(true, 0, 1))
        assertEquals("Richtig. 3 × 4 = 12\n3 in Folge: 2 Felder weiter.", say(true, 2, 4, jump = true))
        assertEquals("Richtig. 3 × 4 = 12\nNoch 5 Felder bis zum Ziel.", say(true, 4, 5, chest = true))
        assertEquals("Richtig. 3 × 4 = 12\n3 in Folge: 2 Felder weiter.\nNoch 4 Felder bis zum Ziel.", say(true, 4, 6, jump = true, chest = true))
        assertEquals("Richtig. 3 × 4 = 12\n3 in Folge.", say(true, 9, 10, jump = true))
    }
}
