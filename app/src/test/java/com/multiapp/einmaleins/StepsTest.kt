package com.multiapp.einmaleins

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rechnet jeden Rechenweg der Mittelschule nach. */
class StepsTest {
    private val ops = Op.entries.filter { op -> op.isSchool && Topics.forGrade(Grade.MS4).let { it.first + it.second }.any { it.op == op && it.grade.isMiddleSchool } }

    /** Stufen, bei denen man abliest oder eine Regel kennt; dort erklärt die Lösung schon alles. */
    private val without = buildSet {
        for (l in 1..Op.GEOMETRY.units) add(Op.GEOMETRY to l)
        for (l in 1..3) add(Op.ANGLES to l)
        for (l in 1..2) add(Op.NEGATIVES to l)
        add(Op.PERCENT to 1)
        add(Op.POWERS to 2)
    }

    private fun tasks() = ops.asSequence().flatMap { op -> (1..op.units).asSequence().flatMap { l -> (0 until 1500).asSequence().map { SchoolTasks.create(op, l, it) } } }

    @Test
    fun everyLevelHasStepsThatEndWithTheAnswer() {
        assertTrue(ops.size >= 15)
        val wrong = mutableMapOf<Pair<Op, Int>, String>()
        for (t in tasks()) {
            val info = "${t.key}: ${t.question} → ${t.steps}"
            if (t.op to t.level in without) {
                assertTrue(info, t.steps.isEmpty())
                continue
            }
            val last = plain(t.steps.lastOrNull().orEmpty())
            val answer = Regex("(?<![\\d,])" + Regex.escape(t.answer.replace('\u00A0', ' ')) + "(?![\\d]|,\\d)")
            val clean = t.steps.none { it.isBlank() || '?' in it || "null" in it || it.endsWith(".") || it.length > 78 }
            if (t.steps.size !in 2..4 || !clean || !answer.containsMatchIn(last)) wrong[t.op to t.level] = info
        }
        assertEquals("", wrong.values.joinToString("\n"))
    }

    @Test
    fun everyCalculationIsCorrect() {
        val checked = mutableMapOf<Op, Int>()
        val wrong = mutableMapOf<Pair<Op, Int>, String>()
        for (t in tasks()) for (step in t.steps) {
            for (problem in problems(step, SchoolTask.number(t.answer)?.toDouble()) { checked[t.op] = (checked[t.op] ?: 0) + 1 }) {
                wrong[t.op to t.level] = "${t.key}: ${t.question} → „$step“: $problem"
            }
            // Jedes „=“ muss auch wirklich nachgerechnet worden sein.
            if (step.count { it == '=' } != equalsSeen) wrong[t.op to t.level] = "${t.key} nicht nachgerechnet: „$step“"
        }
        assertEquals("", wrong.values.joinToString("\n"))
        for (op in ops - Op.GEOMETRY) assertTrue("$op", (checked[op] ?: 0) > 500)
    }

    @Test
    fun checkerFindsMistakes() {
        for (bad in listOf("3 + 4 = 8", "24² = 575", "√900 = 31", "x = 21 − 11 = 9", "17 : 5 = 3 Rest 1", "1 m = 10 cm", "7 : 2 = 3", "0,4 · 100 = 41 %", "−4 − 3 = 7", "2/5 = 41/100"))
            assertTrue(bad, problems(bad, 10.0) {}.isNotEmpty())
        for (good in listOf("3 + 4 = 7", "24² = 576 und 2³ = 8", "√900 = 30", "x = 21 − 11 = 10", "17 : 5 = 3 Rest 2", "1 m = 100 cm", "2 · 10 + 5 = 25", "2/5 = 40/100 = 40 %", "5x = 50"))
            assertEquals(good, emptyList<String>(), problems(good, 10.0) {})
    }

    @Test
    fun examples() {
        fun steps(op: Op, level: Int, question: String) =
            (0 until 10_000).asSequence().map { SchoolTasks.create(op, level, it) }.first { question in it.question.replace('\u00A0', ' ') }.steps.map { it.replace('\u00A0', ' ') }
        assertEquals(listOf("Beide Seiten minus 14: 5x = 45", "Beide Seiten durch 5: x = 9", "Probe: 5 · 9 + 14 = 59"), steps(Op.EQUATIONS, 3, "5x + 14 = 59"))
        assertEquals(listOf("Bis zur 0 sind es 4, übrig bleiben 14 − 4 = 10", "Die gehen ins Plus: −4 + 14 = 10"), steps(Op.NEGATIVES, 3, "−4 + 14"))
        assertEquals(listOf("1 % sind 40 : 100 = 0,4", "20 % sind 20 · 0,4 = 8 kg"), steps(Op.PERCENT, 3, "20 % von 40 kg"))
    }

    private var equalsSeen = 0

    /** Ohne feste Leerzeichen; „50 000“ wird zu einer Zahl. */
    private fun plain(s: String) = s.replace(Regex("(?<=\\d)\u00A0(?=\\d{3}(?!\\d))"), "").replace('\u00A0', ' ')

    /** Prüft alle Gleichungsketten „a = b = c“ in einem Schritt; [x] ist die Lösung der Gleichung. */
    private fun problems(step: String, x: Double?, onChecked: () -> Unit): List<String> {
        equalsSeen = 0
        val s = plain(step)
        val found = mutableListOf<String>()
        for (m in CHAIN.findAll(s)) {
            val sides = m.value.split(" = ")
            equalsSeen += sides.size - 1
            onChecked()
            val rest = Regex("^ Rest (\\d+)").find(s.substring(m.range.last + 1))
            if (rest != null) {
                val (n, d) = sides[0].split(" : ").map { it.toInt() }
                if (sides[1].toInt() != n / d || rest.groupValues[1].toInt() != n % d) found += m.value
                continue
            }
            val units = sides.map { side -> UNIT.find(side)?.value?.trim() }
            val convert = units.all { it != null && it in SIZE }
            val values = sides.mapIndexed { i, side -> value(side.replace(UNIT, ""), x) * if (convert) SIZE.getValue(units[i]!!) else 1.0 }
            val percent = units.any { it == "%" }
            for (v in values.drop(1)) if (!same(v, values[0]) && !(percent && (same(v, values[0] * 100) || same(v * 100, values[0])))) found += "${m.value} ($values)"
        }
        return found
    }

    private fun same(a: Double, b: Double) = abs(a - b) < 1e-9 * maxOf(1.0, abs(a))

    private fun value(side: String, x: Double?): Double {
        val parts = side.trim().split(" ")
        val terms = mutableListOf(number(parts[0], x))
        for (i in 1 until parts.size step 2) {
            val n = number(parts[i + 1], x)
            when (parts[i]) {
                "+" -> terms += n
                "−" -> terms += -n
                "·" -> terms += terms.removeAt(terms.lastIndex) * n
                ":" -> terms += terms.removeAt(terms.lastIndex) / n
                else -> error(side)
            }
        }
        return terms.sum()
    }

    private fun number(token: String, x: Double?): Double {
        val t = token.trimEnd('°')
        val high = t.takeLastWhile { it in HIGH }
        return when {
            t.startsWith("−") -> -number(t.drop(1), x)
            t.startsWith("√") -> sqrt(number(t.drop(1), x))
            t.endsWith("x") -> (if (t == "x") 1.0 else t.dropLast(1).toDouble()) * x!!
            WHOLE_GAP in t -> number(t.substringBefore(WHOLE_GAP), x) + number(t.substringAfter(WHOLE_GAP), x)
            '/' in t -> t.substringBefore('/').toDouble() / t.substringAfter('/').toDouble()
            high.isNotEmpty() -> number(t.dropLast(high.length), x).pow(high.map { HIGH.indexOf(it) }.joinToString("").toInt())
            else -> t.replace(',', '.').toDouble()
        }
    }

    private companion object {
        const val HIGH = "⁰¹²³⁴⁵⁶⁷⁸⁹"
        const val WORD = "(?: (?:%|€|GB|(?:mm|cm|dm|km|m)[²³]?|ha|a|kg|g|ml|l)(?![\\p{L}²³]))?"
        const val NUM = "−?√?(?:(?:\\d+$WHOLE_GAP)?\\d+(?:,\\d+)?(?:/\\d+)?[$HIGH]*°?x?|x(?!\\p{L}))"
        const val EXPR = "$NUM(?: [+−·:] $NUM)*$WORD"
        val CHAIN = Regex("(?<![\\p{L}\\d,])$EXPR(?: = $EXPR)+")
        val UNIT = Regex(" (?:%|€|GB|(?:mm|cm|dm|km|m)[²³]?|ha|a|kg|g|ml|l)$")
        val SIZE = mapOf(
            "mm" to 0.001, "cm" to 0.01, "dm" to 0.1, "m" to 1.0, "km" to 1000.0,
            "mm²" to 1e-6, "cm²" to 1e-4, "dm²" to 0.01, "m²" to 1.0, "a" to 100.0, "ha" to 1e4, "km²" to 1e6,
        )
    }
}
