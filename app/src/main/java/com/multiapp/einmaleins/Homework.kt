package com.multiapp.einmaleins

import kotlin.math.abs
import kotlin.random.Random

/** Ein falsches Ergebnis und wie es dazu kam, in den Worten des Tiers. */
data class Mistake(val value: Int, val reason: String)

/** Eine Rechnung in der Hausübung des Tiers; [mistake] = null, wenn sie stimmt. */
data class HomeworkItem(val fact: Fact, val mistake: Mistake?) {
    val shown: Int get() = mistake?.value ?: fact.result
    val text: String get() = "${fact.question} = $shown"
}

/** JUDGE = stimmt das?, FIX = richtiges Ergebnis eintippen, DONE = Rechnung ist fertig geprüft. */
enum class HomeworkStep { JUDGE, FIX, DONE }

/** Schule spielen: Das Kind prüft die Hausübung des Tiers. Falsche Ergebnisse werden immer verbessert. */
class Homework(val items: List<HomeworkItem>) {
    var index = 0
        private set
    var step = HomeworkStep.JUDGE
        private set

    /** So viele Rechnungen hat das Kind gleich richtig beurteilt. */
    var judgedWell = 0
        private set

    /** So viele Fehler hat das Kind selbst entdeckt. */
    var found = 0
        private set

    /** Hat das Kind die aktuelle Rechnung richtig beurteilt? */
    var lastJudgement = false
        private set

    val current: HomeworkItem get() = items[index]
    val isLast: Boolean get() = index == items.lastIndex
    val isFinished: Boolean get() = isLast && step == HomeworkStep.DONE
    val mistakes: Int get() = items.count { it.mistake != null }

    /** Das Kind sagt „Stimmt“ ([saysRight]) oder „Fehler“; true, wenn es damit recht hat. */
    fun judge(saysRight: Boolean): Boolean {
        if (step != HomeworkStep.JUDGE) return false
        val isWrong = current.mistake != null
        lastJudgement = saysRight != isWrong
        if (lastJudgement) judgedWell++
        if (lastJudgement && isWrong) found++
        step = if (isWrong) HomeworkStep.FIX else HomeworkStep.DONE
        return lastJudgement
    }

    /** Das Kind verbessert; true, wenn das Ergebnis jetzt stimmt. */
    fun fix(input: String): Boolean {
        if (step != HomeworkStep.FIX || !current.fact.isRight(input)) return false
        step = HomeworkStep.DONE
        return true
    }

    fun next() {
        if (step != HomeworkStep.DONE || isLast) return
        index++
        step = HomeworkStep.JUDGE
    }

    fun resultText(): String =
        if (found == mistakes) "Du hast alle $mistakes Fehler gefunden!" else "Du hast $found von $mistakes Fehlern gefunden."

    companion object {
        const val TASKS = 8
    }
}

/** Typische Rechenfehler, wie Kinder sie wirklich machen. */
object Mistakes {
    /** Größtes Ergebnis, das im Thema noch glaubhaft aussieht. */
    fun largest(op: Op): Int = when (op) {
        Op.PLUS_MINUS -> 20
        Op.PLUS_MINUS_1000 -> 1000
        Op.MULTIPLY -> 110
        else -> 100
    }

    /** Alle passenden Fehler zu [fact], jeder Wert nur einmal; die typischen stehen vorne. */
    fun all(fact: Fact): List<Mistake> = when (fact.op) {
        Op.MULTIPLY -> multiply(fact)
        Op.DIVIDE -> listOf(1, -1).map { fact.result + it }.map { Mistake(it, "Ich habe falsch überlegt: ${fact.b} × $it ist ${fact.b * it}, nicht ${fact.a}.") }
        else -> plusMinus(fact)
    }.filter { it.value != fact.result && it.value in 1..largest(fact.op) }.distinctBy { it.value }

    private fun multiply(f: Fact) = listOf(f.b + 1, f.b - 1).map { Mistake(f.a * it, "Ich habe ${f.a} × $it gerechnet.") } +
        Mistake(f.a + f.b, "Ich habe plus statt mal gerechnet.")

    private fun plusMinus(f: Fact): List<Mistake> {
        val swapped = if (f.minus) Mistake(f.a + f.b, "Ich habe plus statt minus gerechnet.") else Mistake(f.a - f.b, "Ich habe minus statt plus gerechnet.")
        val one = off(f, 1, "Ich habe mich um 1 verzählt.")
        val ten = off(f, 10, "Ich habe mich um einen Zehner geirrt.")
        val hundred = off(f, 100, "Ich habe mich um einen Hunderter geirrt.")
        return when {
            f.op == Op.PLUS_MINUS -> one + swapped
            f.op == Op.PLUS_MINUS_100 -> digits(f) + ten + if (f.b % 10 != 0) one else emptyList()
            f.b % 100 == 0 -> hundred
            else -> digits(f) + ten
        }
    }

    private fun off(f: Fact, by: Int, reason: String) = listOf(by, -by).map { Mistake(f.result + it, reason) }

    /** Jede Stelle für sich gerechnet: ohne Übertrag bzw. immer „größere minus kleinere Ziffer“. */
    private fun digits(f: Fact): Mistake {
        val small = f.op == Op.PLUS_MINUS_100
        val value = listOf(1, 10, 100).sumOf { place ->
            val x = f.a / place % 10
            val y = f.b / place % 10
            place * if (f.minus) abs(x - y) else (x + y) % 10
        }
        return Mistake(value, when {
            !f.minus -> if (small) "Ich habe den neuen Zehner vergessen." else "Ich habe den Übertrag vergessen."
            small -> "Ich habe bei den Einern ${f.b % 10} − ${f.a % 10} gerechnet."
            else -> "Ich habe immer die kleinere Ziffer von der größeren abgezogen."
        })
    }

    private operator fun Mistake.plus(others: List<Mistake>) = listOf(this) + others
}

/** Stellt die Hausübung zusammen. */
object HomeworkTasks {
    val OPS = listOf(Op.PLUS_MINUS, Op.PLUS_MINUS_100, Op.PLUS_MINUS_1000, Op.MULTIPLY, Op.DIVIDE)

    fun draw(op: Op, levels: List<Int>, random: Random = Random.Default): List<HomeworkItem> {
        val facts = AdventureTasks.draw(op, levels, random).filterIsInstance<Fact>().take(Homework.TASKS)
        val wrong = facts.indices.shuffled(random).take(random.nextInt(3, 6)).toSet()
        return facts.mapIndexed { i, fact -> HomeworkItem(fact, if (i in wrong) Mistakes.all(fact).random(random) else null) }
    }
}
