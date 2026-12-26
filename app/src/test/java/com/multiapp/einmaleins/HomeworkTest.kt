package com.multiapp.einmaleins

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeworkTest {
    private val right = HomeworkItem(Fact(7, 8), null)
    private val wrong = HomeworkItem(Fact(7, 8), Mistake(63, "Ich habe 7 × 9 gerechnet."))

    private fun reasons(fact: Fact) = Mistakes.all(fact).associate { it.value to it.reason }

    @Test
    fun rightAnswerConfirmed() {
        val h = Homework(listOf(right, wrong))
        assertTrue(h.judge(saysRight = true))
        assertEquals(HomeworkStep.DONE, h.step)
        assertFalse(h.isFinished)
        h.next()
        assertEquals(1, h.index)
        assertEquals(HomeworkStep.JUDGE, h.step)
    }

    @Test
    fun rightAnswerDoubted() {
        val h = Homework(listOf(right))
        assertFalse(h.judge(saysRight = false))
        assertEquals("nichts zu verbessern", HomeworkStep.DONE, h.step)
        assertTrue(h.isFinished)
        assertEquals(0, h.judgedWell)
    }

    @Test
    fun mistakesAreAlwaysCorrected() {
        for (sees in listOf(true, false)) {
            val h = Homework(listOf(wrong))
            assertEquals(sees, h.judge(saysRight = !sees))
            assertEquals(HomeworkStep.FIX, h.step)
            assertFalse(h.fix("63"))
            assertEquals(HomeworkStep.FIX, h.step)
            assertTrue(h.fix("56"))
            assertTrue(h.isFinished)
            assertEquals(if (sees) 1 else 0, h.found)
        }
    }

    @Test
    fun everyTaskIsJudgedOnlyOnce() {
        val h = Homework(listOf(right, right))
        h.judge(true)
        h.judge(true)
        assertEquals(1, h.judgedWell)
        h.next()
        h.next()
        assertEquals(1, h.index)
    }

    @Test
    fun resultText() {
        val h = Homework(listOf(wrong, wrong, wrong))
        repeat(2) { h.judge(false); h.fix("56"); h.next() }
        h.judge(true)
        h.fix("56")
        assertEquals("Du hast 2 von 3 Fehlern gefunden.", h.resultText())
        val all = Homework(listOf(wrong, wrong))
        repeat(2) { all.judge(false); all.fix("56"); all.next() }
        assertEquals("Du hast alle 2 Fehler gefunden!", all.resultText())
    }

    @Test
    fun typicalMistakes() {
        assertEquals(mapOf(63 to "Ich habe 7 × 9 gerechnet.", 49 to "Ich habe 7 × 7 gerechnet.", 15 to "Ich habe plus statt mal gerechnet."), reasons(Fact(7, 8)))
        assertEquals("Ich habe den neuen Zehner vergessen.", reasons(Fact(47, 38, Op.PLUS_MINUS_100))[75])
        assertEquals("Ich habe bei den Einern 8 − 2 gerechnet.", reasons(Fact(52, 38, Op.PLUS_MINUS_100, minus = true))[26])
        assertEquals("Ich habe den Übertrag vergessen.", reasons(Fact(367, 158, Op.PLUS_MINUS_1000))[415])
        assertEquals("Ich habe immer die kleinere Ziffer von der größeren abgezogen.", reasons(Fact(425, 178, Op.PLUS_MINUS_1000, minus = true))[353])
        assertEquals("Ich habe plus statt minus gerechnet.", reasons(Fact(9, 4, Op.PLUS_MINUS, minus = true))[13])
        assertEquals("Ich habe falsch überlegt: 6 × 8 ist 48, nicht 42.", reasons(Fact(42, 6, Op.DIVIDE))[8])
    }

    @Test
    fun everyTaskOfEveryTopicHasWrongButPossibleMistakes() {
        for (op in HomeworkTasks.OPS) for (level in 1..op.units) repeat(30) { seed ->
            for (task in Tasks.round(op, level, Random(seed))) {
                val fact = task as Fact
                val all = Mistakes.all(fact)
                assertTrue("${fact.solution} hat keinen Fehler", all.isNotEmpty())
                assertEquals("jeder Wert nur einmal", all.size, all.map { it.value }.distinct().size)
                for (m in all) {
                    assertNotEquals(fact.solution, fact.result, m.value)
                    assertTrue("${fact.question} = ${m.value}", m.value in 1..Mistakes.largest(fact.op))
                }
            }
        }
    }

    @Test
    fun drawsEightTasksWithThreeToFiveMistakes() {
        val counts = mutableSetOf<Int>()
        for (op in HomeworkTasks.OPS) for (level in 1..op.units) repeat(20) { seed ->
            val items = HomeworkTasks.draw(op, listOf(level), Random(seed))
            assertEquals("$op $level", Homework.TASKS, items.size)
            assertEquals(items.size, items.map { it.fact.key }.distinct().size)
            counts += items.count { it.mistake != null }
        }
        assertEquals(setOf(3, 4, 5), counts)
    }

    @Test
    fun onlyForPrimarySchoolTopics() {
        for (op in HomeworkTasks.OPS) assertFalse("$op", Topics.byOp(op).grade.isMiddleSchool)
    }
}
