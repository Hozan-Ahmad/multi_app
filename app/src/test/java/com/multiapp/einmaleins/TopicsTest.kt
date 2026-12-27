package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TopicsTest {
    @Test
    fun topicGrades() {
        assertEquals(listOf(Grade.VS1, Grade.VS1, Grade.VS1, Grade.VS1, Grade.VS2, Grade.VS2, Grade.VS2, Grade.VS2, Grade.VS2, Grade.VS2, Grade.VS2, Grade.VS3, Grade.VS3, Grade.VS3, Grade.VS3, Grade.VS4, Grade.VS4, Grade.VS4, Grade.VS4, Grade.MS1, Grade.MS1, Grade.MS1, Grade.MS1, Grade.MS1, Grade.MS2, Grade.MS2, Grade.MS2, Grade.MS2, Grade.MS2, Grade.MS2, Grade.MS3, Grade.MS3, Grade.MS3, Grade.MS3, Grade.MS4, Grade.MS4, Grade.MS4, Grade.MS4, Grade.MS4), Topics.ALL.map { it.grade })
        assertEquals(Op.PLUS_MINUS, Topics.ALL.first().op)
    }

    @Test
    fun splitPerGrade() {
        val (own2, rev2) = Topics.forGrade(Grade.VS2)
        assertEquals(listOf(Op.MULTIPLY, Op.DIVIDE, Op.PLUS_MINUS_100, Op.CLOCK, Op.MONEY, Op.METERS, Op.CALENDAR), own2.map { it.op })
        assertEquals(listOf(Op.PLUS_MINUS, Op.COMPARE, Op.DOUBLES, Op.SHAPES), rev2.map { it.op })
        val (own1, rev1) = Topics.forGrade(Grade.VS1)
        assertEquals(listOf(Op.PLUS_MINUS, Op.COMPARE, Op.DOUBLES, Op.SHAPES), own1.map { it.op })
        assertTrue(rev1.isEmpty())
        val primary = listOf(Op.PLUS_MINUS, Op.COMPARE, Op.DOUBLES, Op.SHAPES, Op.MULTIPLY, Op.DIVIDE, Op.PLUS_MINUS_100, Op.CLOCK, Op.MONEY, Op.METERS, Op.CALENDAR)
        val school = listOf(Op.GEOMETRY, Op.LENGTHS, Op.DECIMALS, Op.DECIMAL_CALC, Op.AREA)
        val (own3, rev3) = Topics.forGrade(Grade.VS3)
        assertEquals(listOf(Op.PLUS_MINUS_1000, Op.REMAINDER, Op.WEIGHTS, Op.ROMAN), own3.map { it.op })
        assertEquals(primary, rev3.map { it.op })
        val (own4, rev4) = Topics.forGrade(Grade.VS4)
        assertEquals(listOf(Op.FRACTIONS, Op.LARGE_NUMBERS, Op.WRITTEN_TIMES, Op.WRITTEN_DIVIDE), own4.map { it.op })
        assertEquals(primary + Op.PLUS_MINUS_1000 + Op.REMAINDER + Op.WEIGHTS + Op.ROMAN, rev4.map { it.op })
        for (g in listOf(Grade.MS1, Grade.MS2, Grade.MS3, Grade.MS4)) {
            val (own, rev) = Topics.forGrade(g)
            assertEquals(when (g) { Grade.MS1 -> school; Grade.MS2 -> listOf(Op.PERCENT, Op.FRACTION_CALC, Op.MIXED_NUMBERS, Op.EVERYDAY, Op.ANGLES, Op.DIVISIBILITY); Grade.MS3 -> listOf(Op.NEGATIVES, Op.EQUATIONS, Op.VOLUME, Op.RATIO); else -> listOf(Op.PYTHAGORAS, Op.CIRCLE, Op.CYLINDER, Op.DATA, Op.POWERS) }, own.map { it.op })
            assertEquals(primary + Op.PLUS_MINUS_1000 + Op.REMAINDER + Op.WEIGHTS + Op.ROMAN + Op.FRACTIONS + Op.LARGE_NUMBERS + Op.WRITTEN_TIMES + Op.WRITTEN_DIVIDE + (if (g > Grade.MS1) school else emptyList()) + (if (g > Grade.MS2) listOf(Op.PERCENT, Op.FRACTION_CALC, Op.MIXED_NUMBERS, Op.EVERYDAY, Op.ANGLES, Op.DIVISIBILITY) else emptyList()) + (if (g > Grade.MS3) listOf(Op.NEGATIVES, Op.EQUATIONS, Op.VOLUME, Op.RATIO) else emptyList()), rev.map { it.op })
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

    @Test
    fun plusMinusColoursWhatIsAddedOrTakenAway() {
        val steps = Explanations.PLUS_MINUS.steps
        assertEquals(listOf("3"), steps[0].formula.filter { it.colored }.map { it.text })
        assertEquals(listOf("3"), steps[1].formula.filter { it.colored }.map { it.text })
        assertEquals(listOf("2", "3"), steps[2].formula.filter { it.colored }.map { it.text })
        assertEquals(Picture.Frame20(8, 5), steps[2].picture)
        assertTrue(Explanations.PLUS_MINUS.tryIt.check(13))
    }

    /** Längere Wörter passen nicht auf die Kachel und brechen mitten im Wort um. */
    @Test
    fun levelNamesFitOnTheTile() {
        for (op in Op.entries) for (level in 1..op.units) for (word in op.tableTitle(level).split(' ', '-')) {
            assertTrue("$op: $word", word.length <= 13)
        }
    }

    /** „Probier selbst“ am Ende jeder Erklärung: Jede Antwort braucht eine Beschriftung, und genau eine ist richtig. */
    @Test
    fun everyExplanationCanBeTried() {
        for (op in Op.entries) {
            val t = Topics.byOp(op).explanation.tryIt
            assertEquals("$op", t.choices.size, t.choices.map { t.label(it) }.toSet().size)
            assertEquals("$op", 1, t.choices.count { t.check(it) })
        }
        val t = Explanations.MIXED_NUMBERS.tryIt
        assertEquals("2${WHOLE_GAP}1/3", t.label(t.answer))
    }
}
