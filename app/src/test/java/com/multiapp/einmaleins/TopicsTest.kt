package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TopicsTest {
    @Test
    fun bothTopicsAreSecondGrade() {
        assertEquals(listOf(Grade.VS2, Grade.VS2), Topics.ALL.map { it.grade })
    }

    @Test
    fun splitPerGrade() {
        val (own2, rev2) = Topics.forGrade(Grade.VS2)
        assertEquals(listOf(Op.MULTIPLY, Op.DIVIDE), own2.map { it.op })
        assertTrue(rev2.isEmpty())
        val (own1, rev1) = Topics.forGrade(Grade.VS1)
        assertTrue(own1.isEmpty())
        assertTrue(rev1.isEmpty())
        for (g in listOf(Grade.VS3, Grade.VS4, Grade.MS1, Grade.MS2, Grade.MS3, Grade.MS4)) {
            val (own, rev) = Topics.forGrade(g)
            assertTrue(own.isEmpty())
            assertEquals(listOf(Op.MULTIPLY, Op.DIVIDE), rev.map { it.op })
        }
    }

    @Test
    fun everyExplanationHasFourStepsAndAValidQuestion() {
        for (t in Topics.ALL) {
            val e = t.explanation
            assertEquals(4, e.steps.size + 1) // 3 Schritte + Merke
            assertEquals(5, e.pageCount)
            assertTrue(e.merke.size in 2..3)
            assertEquals(3, e.tryIt.choices.size)
            assertTrue(e.tryIt.answer in e.tryIt.choices)
        }
    }

    @Test
    fun tryItChecksAnswers() {
        val t = Explanations.MULTIPLY.tryIt
        assertFalse(t.check(9))
        assertTrue(t.check(20)) // erst falsch, dann richtig
        assertEquals(listOf(9, 20, 45), t.choices)
        assertEquals(listOf(5, 16, 80), Explanations.DIVIDE.tryIt.choices)
        assertTrue(Explanations.DIVIDE.tryIt.check(5))
    }

    @Test
    fun onlyTheFoursAreColouredInStepOne() {
        val f = Explanations.MULTIPLY.steps[0].formula
        assertEquals("3 × 4 = 4 + 4 + 4 = 12", f.joinToString("") { it.text })
        assertEquals(listOf("4", "4", "4", "4"), f.filter { it.colored }.map { it.text })
        assertTrue(Explanations.MULTIPLY.steps[1].formula.none { it.colored })
    }

    @Test
    fun divisionColoursTheFours() {
        val s = Explanations.DIVIDE.steps
        assertEquals("12 : 3 = 4", s[0].formula.joinToString("") { it.text })
        assertEquals(listOf("4"), s[0].formula.filter { it.colored }.map { it.text })
        assertEquals("12 : 3 = 4, weil 3 × 4 = 12", s[1].formula.joinToString("") { it.text })
        assertEquals(listOf("4", "4"), s[1].formula.filter { it.colored }.map { it.text })
    }

    @Test
    fun tricksHaveThreeLines() {
        assertEquals(3, Explanations.MULTIPLY.steps[2].lines.size)
        assertEquals(3, Explanations.DIVIDE.steps[2].lines.size)
    }

    @Test
    fun byOpFindsTopic() {
        assertEquals(Op.DIVIDE, Topics.byOp(Op.DIVIDE).op)
        assertEquals(Op.MULTIPLY, Topics.byOp(Op.MULTIPLY).op)
    }
}
