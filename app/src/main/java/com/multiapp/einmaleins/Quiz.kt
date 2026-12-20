package com.multiapp.einmaleins

import kotlin.random.Random

/** Die Rechenarten, die man üben kann. */
enum class Op(val title: String, val icon: String, val symbol: String, private val starsPrefix: String, val units: Int) {
    MULTIPLY("Multiplizieren", "✖️", "×", "stars_", 10),
    DIVIDE("Dividieren", "➗", ":", "stars_div_", 10),
    PLUS_MINUS("Plus und Minus", "➕", "+", "stars_pm_", 4);

    /** Name, unter dem die Sterne einer Reihe (bzw. Stufe) gespeichert sind. Nicht ändern, sonst gehen Sterne verloren. */
    fun starsKey(table: Int): String = "$starsPrefix$table"

    /** Höchstens 3 Sterne pro Reihe bzw. Stufe. */
    val maxStars: Int get() = units * 3

    fun tableTitle(n: Int): String = when (this) {
        DIVIDE -> "Geteilt durch $n"
        PLUS_MINUS -> PM_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        MULTIPLY -> "${n}er-Reihe"
    }

    private companion object {
        val PM_LEVELS = listOf("Plus bis 10", "Minus bis 10", "Plus über die 10", "Minus über die 10")
    }
}

/**
 * Eine Aufgabe, z. B. 3 × 7, 28 : 4, 8 + 5 oder 13 − 5 ([minus] nur bei Plus und Minus).
 * Geteilt-Aufgaben gehen immer ohne Rest auf, Minus-Aufgaben werden nie negativ.
 */
data class Fact(val a: Int, val b: Int, val op: Op = Op.MULTIPLY, val minus: Boolean = false) {
    val result: Int get() = when (op) {
        Op.DIVIDE -> a / b
        Op.PLUS_MINUS -> if (minus) a - b else a + b
        Op.MULTIPLY -> a * b
    }

    val question: String get() = "$a ${if (minus) "−" else op.symbol} $b"

    /**
     * Schlüssel zum Speichern. Beim Malnehmen unabhängig von der Reihenfolge, damit 3×7 und 7×3
     * als ein Fehler zählen; 28:4 und 28:7 sind dagegen verschiedene Aufgaben.
     */
    val key: String get() = when (op) {
        Op.DIVIDE -> "$a:$b"
        Op.PLUS_MINUS -> if (minus) "$a-$b" else "$a+$b"
        Op.MULTIPLY -> "${minOf(a, b)}x${maxOf(a, b)}"
    }

    /** Ein kindgerechter Tipp, wie man auf das Ergebnis kommt. */
    fun hint(): String = when (op) {
        Op.DIVIDE -> divideHint()
        Op.PLUS_MINUS -> plusMinusHint()
        Op.MULTIPLY -> multiplyHint()
    }

    /** Über die 10: erst bis zur 10, dann den Rest. Sonst: weiter- oder zurückzählen. */
    private fun plusMinusHint(): String = when {
        !minus && a < 10 && result > 10 -> "$a + ${10 - a} = 10, dann noch ${b - (10 - a)} dazu: $result"
        minus && a > 10 && result < 10 -> "$a − ${a - 10} = 10, dann noch ${b - (a - 10)} weg: $result"
        minus -> "Zähl von $a aus $b zurück."
        else -> "Zähl von $a aus $b weiter."
    }

    private fun divideHint(): String = when (b) {
        1 -> "Geteilt durch 1 ändert die Zahl nicht."
        10 -> "Geteilt durch 10: einfach eine 0 weglassen!"
        else -> "Denk an Malnehmen: $b × ? = $a"
    }

    private fun multiplyHint(): String {
        val small = minOf(a, b)
        val big = maxOf(a, b)
        return when {
            small == 1 -> "Mal 1 ändert nichts: $big bleibt $big."
            small == 10 || big == 10 -> "Mal 10: einfach eine 0 anhängen!"
            small <= 5 -> "$small × $big = " + List(small) { big }.joinToString(" + ")
            else -> {
                val rest = small - 5
                "5 × $big = ${5 * big}, dazu noch $rest × $big = ${rest * big}"
            }
        }
    }

    companion object {
        fun fromKey(key: String): Fact? {
            for ((sign, minus) in listOf("+" to false, "-" to true)) {
                if (sign !in key) continue
                val parts = key.split(sign)
                if (parts.size != 2) return null
                val a = parts[0].toIntOrNull() ?: return null
                val b = parts[1].toIntOrNull() ?: return null
                if (a < 0 || b < 0 || (minus && b > a)) return null
                return Fact(a, b, Op.PLUS_MINUS, minus)
            }
            val op = if (":" in key) Op.DIVIDE else Op.MULTIPLY
            val parts = key.split(if (op == Op.DIVIDE) ":" else "x")
            if (parts.size != 2) return null
            val a = parts[0].toIntOrNull() ?: return null
            val b = parts[1].toIntOrNull() ?: return null
            if (op == Op.DIVIDE && (b == 0 || a % b != 0)) return null
            return Fact(a, b, op)
        }

        /** Alle 10 Aufgaben einer Reihe, gemischt; Malaufgaben manchmal auch „vertauscht“ (7 × 3 statt 3 × 7). */
        fun forTable(n: Int, random: Random = Random.Default, op: Op = Op.MULTIPLY): List<Fact> =
            if (op == Op.PLUS_MINUS) plusMinusLevel(n).shuffled(random).take(10)
            else (1..10).map { i ->
                when {
                    op == Op.DIVIDE -> Fact(i * n, n, op)
                    random.nextBoolean() -> Fact(i, n)
                    else -> Fact(n, i)
                }
            }.shuffled(random)

        /** Zufällige Aufgaben aus dem ganzen kleinen Einmaleins (ohne die einfache 1er-Reihe). */
        fun mixed(count: Int, random: Random = Random.Default, op: Op = Op.MULTIPLY): List<Fact> {
            if (op == Op.PLUS_MINUS) return (1..4).flatMap { plusMinusLevel(it) }.shuffled(random).take(count)
            val all = (2..10).flatMap { a ->
                (2..10).map { b -> if (op == Op.DIVIDE) Fact(a * b, b, op) else Fact(a, b) }
            }
            return all.shuffled(random).distinctBy { it.key }.take(count)
        }

        /**
         * Alle Aufgaben einer Plus-und-Minus-Stufe: 1 = Plus bis 10, 2 = Minus bis 10,
         * 3 = Plus über die 10, 4 = Minus über die 10 (ohne +0 und −0).
         */
        fun plusMinusLevel(n: Int): List<Fact> = when (n) {
            1 -> (1..9).flatMap { a -> (1..10 - a).map { b -> Fact(a, b, Op.PLUS_MINUS) } }
            2 -> (2..10).flatMap { a -> (1 until a).map { b -> Fact(a, b, Op.PLUS_MINUS, minus = true) } }
            3 -> (2..9).flatMap { a -> (2..9).filter { a + it > 10 }.map { b -> Fact(a, b, Op.PLUS_MINUS) } }
            else -> (11..18).flatMap { a -> (2..9).filter { a - it in 2..9 }.map { b -> Fact(a, b, Op.PLUS_MINUS, minus = true) } }
        }
    }
}

/**
 * Eine Übungsrunde. Falsch beantwortete Aufgaben kommen ein paar Fragen später
 * noch einmal dran, bis sie richtig gelöst sind.
 */
class QuizSession(facts: List<Fact>) {
    private val queue = ArrayDeque(facts)
    private val missed = mutableSetOf<Fact>()

    val total: Int = facts.size
    var solved: Int = 0
        private set
    var firstTry: Int = 0
        private set
    var mistakes: Int = 0
        private set

    val current: Fact? get() = queue.firstOrNull()
    val isFinished: Boolean get() = queue.isEmpty()
    val missedFacts: Set<Fact> get() = missed

    /** Prüft die Antwort auf die aktuelle Aufgabe. */
    fun answer(value: Int): Boolean {
        val fact = queue.removeFirst()
        return if (value == fact.result) {
            solved++
            if (fact !in missed) firstTry++
            true
        } else {
            mistakes++
            missed += fact
            queue.add(minOf(REPEAT_AFTER, queue.size), fact)
            false
        }
    }

    /** 3 Sterne ohne Fehler, 2 Sterne bei höchstens 2 Fehlern, sonst 1 Stern. */
    fun stars(): Int = when {
        mistakes == 0 -> 3
        mistakes <= 2 -> 2
        else -> 1
    }

    companion object {
        const val REPEAT_AFTER = 3
    }
}
