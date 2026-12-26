package com.multiapp.einmaleins

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DuelTest {
    private val names = listOf("Ada", "Ben")
    private val none: (Op, Int) -> Int = { _, _ -> 0 }
    private val a = (2..6).map { Fact(it, 7) }
    private val b = (2..6).map { Fact(it, 9) }

    /** Spielt ein ganzes Duell; [right] sagt je Zug, ob richtig geantwortet wird. */
    private fun play(together: Boolean, right: (Int) -> Boolean) = Duel(together, listOf(a, b)).apply {
        while (!isFinished) {
            val t = current as Fact
            answer(if (right(turn)) "${t.a * t.b}" else "1")
        }
    }

    @Test
    fun childrenTakeTurnsWithTheirOwnTasks() {
        val d = Duel(false, listOf(a, b))
        val seen = List(2) { mutableListOf<Task>() }
        while (!d.isFinished) {
            assertEquals(d.turn % 2, d.player)
            seen[d.player] += d.current
            d.answer("1")
        }
        assertEquals(listOf(a, b), seen)
        assertEquals(10, d.total)
        assertEquals(a, d.missed(0))
        assertEquals(b, d.missed(1))
    }

    @Test
    fun results() {
        val won = play(false) { it % 2 == 1 || it < 4 }
        assertEquals(1, won.winner)
        assertEquals("Ben gewinnt!" to "5 zu 2. Gut gespielt, ihr zwei!", won.result(names))
        val tie = play(false) { it < 6 }
        assertNull(tie.winner)
        assertEquals("Unentschieden!" to "3 zu 3. Ihr seid gleich stark.", tie.result(names))
        assertEquals("Ziel geschafft!" to "Ihr habt zusammen 8 von 10 richtig.", play(true) { it < 8 }.result(names))
        assertEquals("Gut gerechnet!" to "Ihr habt zusammen 7 von 10 richtig. Euer Ziel: 8", play(true) { it < 7 }.result(names))
    }

    @Test
    fun onlyOneTry() {
        val d = Duel(false, listOf(a, b))
        assertFalse(d.answer("1"))
        assertEquals(1, d.player)
        assertEquals(0, d.points(0))
    }

    @Test
    fun everyTopicOfEveryGradeGivesFiveDifferentTasks() {
        for (grade in Grade.entries) for (op in Duel.topics(grade) + null) for (s in 0 until 5) {
            val tasks = Duel.draw(grade, op, none, Random(s))
            assertEquals("$grade $op", Duel.TASKS, tasks.map { it.key }.toSet().size)
            if (op != null) assertTrue(tasks.all { it.op == op })
        }
    }

    @Test
    fun topicsAreNeverAboveTheGrade() {
        for (grade in Grade.entries) assertTrue(Duel.topics(grade).all { Topics.byOp(it).grade <= grade })
    }

    @Test
    fun mixedUsesPractisedTopics() {
        assertEquals(listOf(Op.CLOCK, Op.MONEY), Duel.mixedOps(Grade.VS2) { op, l -> if ((op == Op.CLOCK || op == Op.MONEY || op == Op.PLUS_MINUS) && l == 1) 2 else 0 })
        // Nichts aus der eigenen Klasse geübt: dann aus früheren Klassen.
        assertEquals(listOf(Op.PLUS_MINUS), Duel.mixedOps(Grade.VS2) { op, l -> if (op == Op.PLUS_MINUS && l == 1) 1 else 0 })
        assertEquals(1, Duel.mixedOps(Grade.VS2, none).size)
        val drawn = Duel.draw(Grade.VS2, null, { op, l -> if (op in listOf(Op.CLOCK, Op.MONEY) && l == 1) 3 else 0 }, Random(1))
        assertEquals(setOf(Op.CLOCK, Op.MONEY), drawn.map { it.op }.toSet())
    }
}
