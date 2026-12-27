package com.multiapp.einmaleins

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.random.Random

/** Was der Übungsbildschirm von einer Aufgabe braucht. [Fact] = reine Rechnung, [SchoolTask] = alles andere. */
interface Task {
    val op: Op
    val key: String
    val question: String

    /** Die ganze Lösung zum Anzeigen, z. B. „3 × 4 = 12“. */
    val solution: String

    /** Zeile in der Liste „Diese Aufgaben üben wir noch“ am Ende einer Runde. */
    val review: String get() = solution

    /** Antworten zum Antippen; null = Antwort wird eingetippt. */
    val choices: List<String>? get() = null
    val picture: Picture get() = Picture.None

    /** Der Rechenweg, eine Zeile pro Schritt; am Ende steht die Lösung. Leer = es gibt keinen (die [solution] erklärt es schon). */
    val steps: List<String> get() = emptyList()
    fun hint(): String
    fun isRight(input: String): Boolean
}

/** Eine Aufgabe mit Zeichnung, Kommazahl oder Bruch: Zahl eintippen oder eine Antwort auswählen. */
data class SchoolTask(
    override val op: Op,
    val level: Int,
    val seed: Int,
    override val question: String,
    val answer: String,
    val tip: String,
    override val solution: String,
    override val choices: List<String>? = null,
    override val picture: Picture = Picture.None,
    override val steps: List<String> = emptyList(),
) : Task {
    /** Aus Thema, Stufe und [seed] lässt sich genau diese Aufgabe wieder erzeugen. */
    override val key: String get() = "t|${op.name}|$level|$seed"
    override fun hint(): String = tip

    /** Ohne Zeichnung oder Satz wäre die Lösung allein in der Liste nicht zu verstehen; bei den Themen in [CLEAR] schon. */
    override val review: String get() = when {
        picture != Picture.None && op !in CLEAR -> "${op.tableTitle(level)}: Aufgaben mit Zeichnung"
        op == Op.GEOMETRY -> "$question → $answer"
        op == Op.PYTHAGORAS && choices != null ->
            question.substringAfter("Seiten ").substringBefore(". Ist") + if (answer == "Ja") ": rechtwinklig" else ": nicht rechtwinklig"
        else -> solution
    }

    /** Nur das Ergebnis, wenn darunter der Rechenweg steht; „<“ allein wäre nicht zu verstehen. */
    val shortSolution: String get() = if (choices?.contains("<") == true) solution else answer

    /** Zahlen werden nach dem Wert verglichen: 3,5 und 3,50 sind beide richtig, 2/3 und 4/6 auch. */
    override fun isRight(input: String): Boolean =
        if (choices != null) input == answer else if (op.hasSlash) (sameFraction(input, answer) && (!asksForMixed || isMixed(input))) || isWholeFraction(input) else number(input)?.let { it.compareTo(number(answer)) == 0 || isExactPi(it) } ?: false

    /** Wer bei Kreis und Zylinder mit der π-Taste vom Taschenrechner rechnet und rundet, hat auch recht: 31,42 oder 31,4 bei 10 · π. */
    private fun isExactPi(input: BigDecimal): Boolean {
        if (!(op == Op.CIRCLE && level != 1 && level != 4 || op == Op.CYLINDER && level != 1 && level != 5) || input.scale() !in 1..2) return false
        val exact = number(answer)!!.toDouble() / 3.14 * Math.PI
        return BigDecimal(exact).setScale(input.scale(), RoundingMode.HALF_UP).compareTo(input) == 0
    }

    /** Bei „2/3 = ?/18“ ist auch der ganze Bruch 12/18 richtig, aber nicht der abgeschriebene 2/3. */
    private fun isWholeFraction(input: String): Boolean =
        "?/" in question && input == question.substringAfter(" = ").replace("?", answer)

    /** „Als gemischte Zahl: 11/4 = ?“: Wer nur 11/4 abschreibt, hat noch nichts umgewandelt. */
    private val asksForMixed: Boolean get() = op == Op.MIXED_NUMBERS && level == 3

    companion object {
        private val CLEAR = setOf(Op.COMPARE, Op.DOUBLES, Op.REMAINDER)

        fun number(s: String): BigDecimal? = s.replace(',', '.').replace('−', '-').trimEnd('.').toBigDecimalOrNull()

        /** Zähler und Nenner von „5/6“, „5“ oder der gemischten Zahl „2 1/2“ (= 5/2); null, wenn der Bruch noch nicht fertig ist. */
        fun fraction(s: String): Pair<Long, Long>? {
            if (WHOLE_GAP in s) {
                val whole = s.substringBefore(WHOLE_GAP).toLongOrNull() ?: return null
                val (n, d) = s.substringAfter(WHOLE_GAP).takeIf { '/' in it }?.let { fraction(it) } ?: return null
                return whole * d + n to d
            }
            val parts = s.split("/").map { it.toLongOrNull() ?: return null }
            return when {
                parts.size == 1 -> parts[0] to 1L
                parts.size == 2 && parts[1] > 0 -> parts[0] to parts[1]
                else -> null
            }
        }

        fun sameFraction(a: String, b: String): Boolean {
            val (n, d) = fraction(a) ?: return false
            val (m, e) = fraction(b) ?: return false
            return n * e == m * d
        }

        /** Eine fertige gemischte Zahl: Ganze und ein Bruch, der kleiner als 1 ist. */
        fun isMixed(s: String): Boolean = WHOLE_GAP in s && !s.startsWith("0") &&
            fraction(s.substringAfter(WHOLE_GAP))?.let { (n, d) -> n in 1 until d } ?: false

        /** Die Bruchstrich-Taste: nur einmal und erst nach dem Zähler. */
        fun addSlash(input: String): String = if (input.lastOrNull()?.isDigit() != true || '/' in input) input else "$input/"

        /** Die Taste „Ganze“: Die Zahl davor sind die Ganzen, jetzt kommt der Bruch. */
        fun addWhole(input: String): String = if (input.isEmpty() || !input.all { it.isDigit() }) input else "$input$WHOLE_GAP"

        /** Eingabe zum Anzeigen: Nach den Ganzen steht dort, was noch fehlt, als „?“. */
        fun withGaps(input: String): String {
            if (WHOLE_GAP !in input) return input
            val (n, d) = input.substringAfter(WHOLE_GAP).let { it.substringBefore('/') to it.substringAfter('/', "") }
            return input.substringBefore(WHOLE_GAP) + WHOLE_GAP + n.ifEmpty { "?" } + "/" + d.ifEmpty { "?" }
        }

        /** Die Minus-Taste: setzt das Minus vor die Zahl oder nimmt es wieder weg, egal wann man sie drückt. */
        fun toggleMinus(input: String): String = if (input.startsWith("−")) input.drop(1) else "−$input"
    }
}

/** Stellt Übungsrunden für alle Themen zusammen. */
object Tasks {
    private const val SEEDS = 10_000

    fun round(op: Op, level: Int, random: Random = Random.Default): List<Task> =
        if (op.isSchool) school(op, level, 10, random) else Fact.forTable(level, random, op)

    fun mixed(op: Op, count: Int, random: Random = Random.Default): List<Task> {
        if (!op.isSchool) return Fact.mixed(count, random, op)
        val perLevel = (count + op.units - 1) / op.units
        val levels = (1..op.units).map { school(op, it, perLevel, random) }
        return (0 until perLevel).flatMap { i -> levels.map { it[i] } }.take(count).shuffled(random)
    }

    fun fromKey(key: String): Task? {
        if (!key.startsWith("t|")) return Fact.fromKey(key)
        val parts = key.split("|")
        val op = Op.entries.firstOrNull { it.name == parts.getOrNull(1) && it.isSchool } ?: return null
        val level = parts.getOrNull(2)?.toIntOrNull()?.takeIf { it in 1..op.units } ?: return null
        val seed = parts.getOrNull(3)?.toIntOrNull()?.takeIf { it in 0 until SEEDS } ?: return null
        return SchoolTasks.create(op, level, seed)
    }

    /** Verschiedene Aufgaben einer Stufe (gleiche Frage mit gleicher Lösung und gleichem Bild kommt nur einmal vor). */
    private fun school(op: Op, level: Int, count: Int, random: Random): List<Task> =
        generateSequence { SchoolTasks.create(op, level, random.nextInt(SEEDS)) }
            .take(SEEDS).distinctBy { Triple(it.question, it.solution, it.picture) }.take(count).toList()
}

/** Erzeugt die Aufgaben für Uhrzeit, Geld und Brüche (Volksschule) und den Stoff der Mittelschule. */
object SchoolTasks {
    fun create(op: Op, level: Int, seed: Int): SchoolTask {
        val r = Random(seed * 100 + salt(op) * 10 + level)
        val d = when (op) {
            Op.GEOMETRY -> geometry(level, r)
            Op.LENGTHS -> lengths(level, r)
            Op.DECIMALS -> decimals(level, r)
            Op.DECIMAL_CALC -> calc(level, r)
            Op.FRACTIONS -> fractions(level, r)
            Op.PERCENT -> percent(level, r)
            Op.CLOCK -> clock(level, r)
            Op.MONEY -> money(level, r)
            Op.AREA -> area(level, r)
            Op.METERS -> meters(level, r)
            Op.NEGATIVES -> negatives(level, r)
            Op.PYTHAGORAS -> pythagoras(level, r)
            Op.COMPARE -> compare(level, r)
            Op.DOUBLES -> doubles(level, r)
            Op.REMAINDER -> remainder(level, r)
            Op.LARGE_NUMBERS -> largeNumbers(level, r)
            Op.WRITTEN_TIMES -> writtenTimes(level, r)
            Op.WRITTEN_DIVIDE -> writtenDivide(level, r)
            Op.WEIGHTS -> weights(level, r)
            Op.SHAPES -> shapes(level, r)
            Op.CALENDAR -> calendar(level, r)
            Op.ROMAN -> romans(level, r)
            Op.ANGLES -> angles(level, r)
            Op.EQUATIONS -> equations(level, r)
            Op.DATA -> data(level, r)
            Op.DIVISIBILITY -> divisibility(level, r)
            Op.POWERS -> powers(level, r)
            Op.VOLUME -> volume(level, r)
            Op.EVERYDAY -> everyday(level, r)
            Op.FRACTION_CALC -> fractionCalc(level, r)
            Op.MIXED_NUMBERS -> mixedNumbers(level, r)
            Op.RATIO -> ratio(level, r)
            Op.CIRCLE -> circle(level, r)
            Op.CYLINDER -> cylinder(level, r)
            else -> error("$op hat keine Schulaufgaben")
        }
        // „€“ und „%“ sollen nie allein in der nächsten Zeile stehen.
        fun keep(s: String) = s.replace(" €", "\u00A0€").replace(" %", "\u00A0%").replace(Regex("(\\d) c\\b"), "$1\u00A0c")
        // Im Rechenweg bleibt „8 · 4 = 32“ zusammen und das letzte Wort nie allein.
        // [^ ] statt \S: Am Handy zählt sonst auch das schmale Leerzeichen in „2 1/2“ als Trennung.
        fun line(s: String) = s.replace(Regex("([^ ]+) ([+−·:]) ([^ ]+) = "), "$1\u00A0$2\u00A0$3\u00A0=\u00A0").replace("= ", "=\u00A0").replace(Regex(" (?=\\S+$)"), "\u00A0")
        return SchoolTask(op, level, seed, d.question, d.answer, keep(d.tip), keep(d.solution), d.choices, d.picture, d.steps.map { keep(line(it)) })
    }

    /** Feste Zahl pro Thema. Nicht ändern, sonst werden aus gemerkten schwierigen Aufgaben andere. */
    private fun salt(op: Op): Int = when (op) {
        Op.GEOMETRY -> 5
        Op.LENGTHS -> 6
        Op.DECIMALS -> 7
        Op.DECIMAL_CALC -> 8
        Op.FRACTIONS -> 9
        Op.PERCENT -> 10
        Op.CLOCK -> 11
        Op.MONEY -> 12
        Op.AREA -> 13
        Op.METERS -> 14
        Op.NEGATIVES -> 15
        Op.COMPARE -> 17
        Op.DOUBLES -> 18
        Op.REMAINDER -> 19
        Op.LARGE_NUMBERS -> 20
        Op.WRITTEN_TIMES -> 21
        Op.WRITTEN_DIVIDE -> 22
        Op.WEIGHTS -> 23
        Op.SHAPES -> 24
        Op.CALENDAR -> 25
        Op.ROMAN -> 26
        Op.ANGLES -> 27
        Op.EQUATIONS -> 28
        Op.DATA -> 29
        Op.DIVISIBILITY -> 30
        Op.POWERS -> 31
        Op.VOLUME -> 32
        Op.EVERYDAY -> 33
        Op.FRACTION_CALC -> 34
        Op.MIXED_NUMBERS -> 35
        Op.RATIO -> 36
        Op.CIRCLE -> 37
        Op.CYLINDER -> 38
        else -> 16
    }

    private class Draft(
        val question: String,
        val answer: String,
        val tip: String,
        val solution: String,
        val choices: List<String>? = null,
        val picture: Picture = Picture.None,
    ) {
        var steps: List<String> = emptyList()
            private set

        /** Rechenweg für die Mittelschule. Hier nie [Random] benutzen, sonst ändern sich gemerkte Aufgaben. */
        fun by(vararg lines: String): Draft = apply { steps = lines.toList() }
    }

    fun show(n: BigDecimal): String =
        (if (n.signum() == 0) BigDecimal.ZERO else n.stripTrailingZeros()).toPlainString().replace('.', ',')

    /** Kommazahl mit genau [places] Nachkommastellen (letzte Ziffer nicht 0) und Ganzen aus [whole]. */
    private fun decimal(r: Random, whole: IntRange, places: Int): BigDecimal {
        val scale = BigDecimal.TEN.pow(places).toInt()
        var part = r.nextInt(1, scale)
        if (part % 10 == 0) part += r.nextInt(1, 10)
        return BigDecimal.valueOf(r.nextInt(whole.first, whole.last + 1).toLong() * scale + part, places)
    }

    // --- Brüche (geschrieben als „3/8“, gezeichnet mit Bruchstrich, siehe Fractions.kt) ---

    private val PARTS = listOf(2, 3, 4, 5, 6, 8, 10)

    private fun fractions(level: Int, r: Random): Draft = when (level) {
        1 -> {
            val d = PARTS[r.nextInt(PARTS.size)]
            val n = r.nextInt(1, d)
            Draft(
                "Welcher Teil ist angemalt?", "$n/$d", "Unten: Wie viele Stücke gibt es insgesamt? Oben: Wie viele davon sind angemalt?",
                "$n/$d: $n von $d Stücken ${if (n == 1) "ist" else "sind"} angemalt",
                fractionChoices(n to d, listOf(d - n to d, n to d - n, n to d + 1, n + 1 to d, n to d + 2), r),
                Picture.FractionShape(d, n, round = r.nextBoolean()),
            )
        }
        2 -> compareFractions(r)
        3, 4 -> {
            val d = PARTS[r.nextInt(1, PARTS.size)]
            val plus = level == 3
            val a = if (plus) r.nextInt(1, d) else r.nextInt(2, d + 1)
            val b = if (plus) r.nextInt(1, d - a + 1) else r.nextInt(1, a)
            val n = if (plus) a + b else a - b
            val sign = if (plus) "+" else "−"
            Draft(
                "$a/$d $sign $b/$d = ?", "$n/$d", "Der Nenner bleibt $d. Rechne nur mit den Zählern: $a $sign $b.",
                "$a/$d $sign $b/$d = $n/$d" + if (n == d) " = 1 Ganzes" else "",
                fractionChoices(n to d, listOf(n to 2 * d, n + 1 to d, (if (n > 1) n - 1 else n + 2) to d), r),
            )
        }
        else -> {
            val d = PARTS[r.nextInt(PARTS.size)]
            val n = if (r.nextBoolean()) 1 else r.nextInt(1, d)
            val one = r.nextInt(2, 11)
            Draft(
                "$n/$d von ${d * one} = ?", "${n * one}",
                "Teile zuerst durch den Nenner: ${d * one} : $d = $one." + if (n > 1) " Dann mal den Zähler: $one × $n." else "",
                "$n/$d von ${d * one} = ${n * one}",
            )
        }
    }

    /** Die richtige Antwort und zwei falsche aus [wrong], die auch nicht gleich viel wert sind (1/2 = 2/4). */
    private fun fractionChoices(right: Pair<Int, Int>, wrong: List<Pair<Int, Int>>, r: Random): List<String> =
        (wrong.filter { (n, d) -> n * right.second != right.first * d }.distinct().shuffled(r).take(2) + right)
            .shuffled(r).map { (n, d) -> "$n/$d" }

    private fun compareFractions(r: Random): Draft {
        val x: Pair<Int, Int>
        val y: Pair<Int, Int>
        val tip: String
        when (r.nextInt(3)) {
            0 -> { // gleicher Nenner
                val d = PARTS[r.nextInt(1, PARTS.size)]
                val (a, b) = (1 until d).shuffled(r)
                x = a to d; y = b to d
                tip = "Die Stücke sind gleich groß. Schau, wo es mehr Stücke sind."
            }
            1 -> { // gleicher Zähler
                val (d, e) = PARTS.shuffled(r)
                val n = r.nextInt(1, minOf(d, e))
                x = n to d; y = n to e
                tip = "Gleich viele Stücke. Aber je größer der Nenner, desto kleiner sind die Stücke!"
            }
            else -> { // ein Nenner passt in den anderen, z. B. Halbe und Achtel
                val (d, k) = listOf(2 to 2, 2 to 3, 2 to 4, 2 to 5, 4 to 2, 3 to 2, 5 to 2)[r.nextInt(7)]
                val n = r.nextInt(1, d)
                val other = if (r.nextBoolean()) n * k else r.nextInt(1, d * k)
                x = n to d; y = other to d * k
                tip = "Mach die Stücke gleich groß: $n/$d = ${n * k}/${d * k}. Jetzt kannst du vergleichen."
            }
        }
        val (a, b) = if (r.nextBoolean()) x to y else y to x
        val c = (a.first * b.second).compareTo(b.first * a.second)
        val sign = if (c < 0) "<" else if (c > 0) ">" else "="
        return Draft(
            "${a.first}/${a.second}  ?  ${b.first}/${b.second}", sign, tip,
            "${a.first}/${a.second} $sign ${b.first}/${b.second}", listOf("<", "=", ">"),
        )
    }

    // --- Rechnen mit Brüchen (Mittelschule) ---

    private fun gcf(a: Int, b: Int): Int = if (b == 0) a else gcf(b, a % b)

    /** Ganz gekürzt; ist der Nenner dann 1, bleibt nur die ganze Zahl. */
    private fun reduced(n: Int, d: Int): String = gcf(n, d).let { if (d == it) "${n / it}" else "${n / it}/${d / it}" }

    /** Ein ganz gekürzter Bruch kleiner als 1. */
    private fun properFraction(r: Random, denominators: IntRange): Pair<Int, Int> {
        val d = r.nextInt(denominators.first, denominators.last + 1)
        return (1 until d).filter { gcf(it, d) == 1 }.let { it[r.nextInt(it.size)] } to d
    }

    /** Zwei Brüche mit verschiedenen Nennern, deren gemeinsamer Nenner höchstens 40 ist; der größere zuerst. */
    private fun twoFractions(r: Random): Triple<Pair<Int, Int>, Pair<Int, Int>, Int> {
        while (true) {
            val a = properFraction(r, 2..12)
            val b = properFraction(r, 2..12)
            val common = a.second * b.second / gcf(a.second, b.second)
            if (a.second != b.second && common <= 40) return if (a.first * b.second > b.first * a.second) Triple(a, b, common) else Triple(b, a, common)
        }
    }

    private fun fractionCalc(level: Int, r: Random): Draft = when (level) {
        1 -> expandOrReduce(r)
        2 -> {
            val (big, small, _) = twoFractions(r)
            val (x, y) = when (r.nextInt(5)) {
                0 -> properFraction(r, 2..8).let { (n, d) -> val k = r.nextInt(2, 5); (n to d) to (n * k to d * k) }
                1, 2 -> big to small
                else -> small to big
            }
            val (a, b) = x
            val (c, d) = y
            val common = b * d / gcf(b, d)
            val left = a * common / b
            val right = c * common / d
            val s = sign(left, right)
            Draft(
                "$a/$b  ?  $c/$d", s, "Bring beide Brüche auf den gleichen Nenner. $common passt für $b und $d.",
                "$a/$b $s $c/$d", SIGNS,
            ).by(
                "Gemeinsamer Nenner von $b und $d: $common",
                listOf(Triple(a, b, left), Triple(c, d, right)).filter { it.second != common }.joinToString(" und ") { (n, e, m) -> "$n/$e = $m/$common" },
                "$left/$common $s $right/$common, also $a/$b $s $c/$d",
            )
        }
        3, 4 -> {
            val (big, small, common) = twoFractions(r)
            val plus = level == 3
            val (x, y) = if (plus && r.nextBoolean()) small to big else big to small
            val (a, b) = x
            val (c, d) = y
            val o = if (plus) "+" else "−"
            val left = a * common / b
            val right = c * common / d
            val n = if (plus) left + right else left - right
            Draft(
                "$a/$b $o $c/$d = ?", reduced(n, common), "Bring beide Brüche auf den Nenner $common. Rechne dann nur mit den Zählern.",
                "$a/$b $o $c/$d = " + result(n, common),
            ).by(*listOfNotNull(
                "Gemeinsamer Nenner von $b und $d: $common",
                listOf(Triple(a, b, left), Triple(c, d, right)).filter { it.second != common }.joinToString(" und ") { (m, e, t) -> "$m/$e = $t/$common" },
                "$left/$common $o $right/$common = $n/$common",
                reduceStep(n, common),
            ).toTypedArray())
        }
        5 -> if (r.nextInt(3) == 0) {
            val (n, d) = properFraction(r, 2..10)
            val k = r.nextInt(2, 10)
            Draft(
                (if (r.nextBoolean()) "$k · $n/$d" else "$n/$d · $k") + " = ?", reduced(k * n, d), "Nur der Zähler wird mal $k genommen. Der Nenner bleibt $d.",
                "$k · $n/$d = " + result(k * n, d),
            ).by(*listOfNotNull("Zähler mal $k: $n · $k = ${n * k}", "Der Nenner bleibt $d: ${n * k}/$d", reduceStep(n * k, d)).toTypedArray())
        } else {
            val (a, b) = properFraction(r, 2..9)
            val (c, d) = properFraction(r, 2..9)
            Draft(
                "$a/$b · $c/$d = ?", reduced(a * c, b * d), "Rechne Zähler mal Zähler und Nenner mal Nenner. Kürze am Schluss.",
                "$a/$b · $c/$d = " + result(a * c, b * d),
            ).by(*listOfNotNull("Zähler mal Zähler: $a · $c = ${a * c}", "Nenner mal Nenner: $b · $d = ${b * d}, also ${a * c}/${b * d}", reduceStep(a * c, b * d)).toTypedArray())
        }
        else -> {
            val whole = r.nextInt(2, 7) to 1
            val kind = r.nextInt(4)
            val x = if (kind == 0) whole else properFraction(r, 2..9)
            val y = if (kind == 1) whole else properFraction(r, 2..9)
            val (a, b) = x
            val (c, d) = y
            val left = if (b == 1) "$a" else "$a/$b"
            val right = if (d == 1) "$c" else "$c/$d"
            val turned = if (c == 1) "$d" else "$d/$c"
            Draft(
                "$left : $right = ?", reduced(a * d, b * c), "Nimm mal den Kehrwert. Der Kehrwert von $right ist $turned.",
                "$left : $right = " + result(a * d, b * c),
            ).by(*listOfNotNull(
                "Kehrwert von $right: $turned",
                "Mal statt geteilt: $left · $turned = " + if (b * c == 1) "${a * d}" else "${a * d}/${b * c}",
                reduceStep(a * d, b * c),
            ).toTypedArray())
        }
    }

    /** „10/12 = 5/6“ oder nur „5/7“, wenn man nicht kürzen kann. */
    private fun result(n: Int, d: Int): String = listOf(if (d == 1) "$n" else "$n/$d", reduced(n, d)).distinct().joinToString(" = ")

    private fun reduceStep(n: Int, d: Int): String? =
        gcf(n, d).takeIf { it > 1 && d > 1 }?.let { "Kürzen durch $it: $n/$d = ${reduced(n, d)}" }

    private fun expandOrReduce(r: Random): Draft {
        val (n, d) = properFraction(r, 2..9)
        val k = r.nextInt(2, 8)
        return when (r.nextInt(3)) {
            0 -> Draft(
                "$n/$d = ?/${d * k}", "${n * k}", "Von $d auf ${d * k}: mal wie viel? Nimm den Zähler genauso oft.", "$n/$d = ${n * k}/${d * k}",
            ).by("Der Nenner wird mal $k genommen: $d · $k = ${d * k}", "Der Zähler auch: $n · $k = ${n * k}")
            1 -> Draft(
                "${n * k}/${d * k} = ?/$d", "$n", "Von ${d * k} auf $d: durch wie viel? Teile den Zähler genauso.", "${n * k}/${d * k} = $n/$d",
            ).by("Der Nenner wird durch $k geteilt: ${d * k} : $k = $d", "Der Zähler auch: ${n * k} : $k = $n")
            else -> {
                val (much, part) = listOf(4 to 2, 6 to 2, 6 to 3, 8 to 2, 8 to 4, 9 to 3)[r.nextInt(6)] // nur zum Teil gekürzt bleibt [part]
                val wrong = if (n + 1 < d && gcf(n + 1, d) == 1) "${n + 1}/$d" else "$n/${d + 1}"
                Draft(
                    "Kürze ${n * much}/${d * much} so weit wie möglich.", "$n/$d", "Such die größte Zahl, durch die du Zähler und Nenner teilen kannst.",
                    "${n * much}/${d * much} = $n/$d", listOf("$n/$d", "${n * part}/${d * part}", wrong).shuffled(r),
                ).by("Größte Zahl, die in ${n * much} und ${d * much} passt: $much", "${n * much} : $much = $n und ${d * much} : $much = $d, also $n/$d")
            }
        }
    }

    // --- Gemischte Zahlen (Mittelschule, geschrieben als „2 1/2“ mit [WHOLE_GAP]) ---

    /** Ganze und Bruch, wie sie sind, ohne zu kürzen; was 0 ist, fällt weg. */
    private fun wholeAnd(w: Int, n: Int, d: Int): String = if (n == 0) "$w" else if (w == 0) "$n/$d" else "$w$WHOLE_GAP$n/$d"

    /** Der Wert n/d ganz gekürzt und als gemischte Zahl, wenn er größer als 1 ist. */
    private fun mixed(n: Int, d: Int): String = gcf(n, d).let { g -> wholeAnd(n / d, n % d / g, d / g) }

    /** „15/12 = 1 3/12 = 1 1/4“, ohne doppelte Schritte. */
    private fun toMixed(n: Int, d: Int): List<String> = listOf("$n/$d", wholeAnd(n / d, n % d, d), mixed(n, d)).distinct()

    private fun mixedNumbers(level: Int, r: Random): Draft = when (level) {
        1 -> {
            val w = r.nextInt(1, 4)
            val (n, d) = properFraction(r, 2..8)
            Draft(
                "Wie viele Kreise sind angemalt?", wholeAnd(w, n, d), "Zähl zuerst die ganzen Kreise. Schau dann, welcher Teil vom letzten Kreis angemalt ist.",
                "${wholeAnd(w, n, d)}: $w ${if (w == 1) "ganzer Kreis" else "ganze Kreise"} und $n/$d", picture = Picture.MixedCircles(w, n, d),
            ).by("Ganze Kreise: $w", "Im letzten Kreis: $n von $d Stücken, also $n/$d", "Zusammen: ${wholeAnd(w, n, d)}")
        }
        2 -> {
            val w = r.nextInt(1, 7)
            val (n, d) = properFraction(r, 2..10)
            val top = w * d + n
            Draft(
                "${wholeAnd(w, n, d)} = ?/$d", "$top", "Rechne die Ganzen mal den Nenner. Dazu kommt noch der Zähler.", "${wholeAnd(w, n, d)} = $top/$d",
            ).by("Ganze mal Nenner: $w · $d = ${w * d}", "Dazu der Zähler: ${w * d} + $n = $top")
        }
        3 -> {
            val w = r.nextInt(1, 7)
            val (n, d) = properFraction(r, 2..10)
            val top = w * d + n
            Draft(
                "Als gemischte Zahl: $top/$d\u00A0=\u00A0?", wholeAnd(w, n, d), "Wie oft passt $d in $top? Das sind die Ganzen. Der Rest kommt in den Zähler.", "$top/$d = ${wholeAnd(w, n, d)}",
            ).by("Teilen: $top : $d = $w Rest $n", "$w sind die Ganzen, der Rest wird zu $n/$d: ${wholeAnd(w, n, d)}")
        }
        4, 5 -> mixedPlusMinus(level == 4, r)
        else -> mixedTimes(r)
    }

    private fun mixedPlusMinus(plus: Boolean, r: Random): Draft {
        val (f, g, common) = mixedFractions(r)
        val whole = !plus && r.nextInt(4) == 0 // „3 − 1 1/4“
        val (c, d) = g
        val (a, b) = if (whole) 0 to d else f
        val e = if (whole) d else common
        val w2 = r.nextInt(1, 5)
        val left = a * e / b
        val right = c * e / d
        val w1 = if (plus) r.nextInt(1, 6) else w2 + r.nextInt(if (left <= right) 1 else 0, 4)
        val borrow = !plus && left < right
        val o = if (plus) "+" else "−"
        val wholes = if (plus) w1 + w2 else w1 - w2 - if (borrow) 1 else 0
        val first = if (borrow) left + e else left
        val part = if (plus) left + right else first - right
        val x = wholeAnd(w1, a, b)
        val answer = mixed(wholes * e + part, e)
        val chain = toMixed(part, e)
        return Draft(
            "$x $o ${wholeAnd(w2, c, d)} = ?", answer,
            when {
                whole -> "Wandle zuerst 1 Ganzes um: $w1 = ${wholeAnd(w1 - 1, d, d)}."
                borrow -> (if (b == d) "" else "Der gemeinsame Nenner ist $e. ") + "Der erste Bruch ist zu klein. Wandle 1 Ganzes um."
                else -> "Rechne die Ganzen und die Brüche getrennt." + if (b == d) "" else " Die Brüche brauchen zuerst den Nenner $e."
            },
            "$x $o ${wholeAnd(w2, c, d)} = $answer",
        ).by(*listOfNotNull(
            listOf(Triple(a, b, left), Triple(c, d, right)).filter { it.second != e }.joinToString(" und ") { (n, m, t) -> "$n/$m = $t/$e" }
                .takeIf { it.isNotEmpty() }?.let { "Gemeinsamer Nenner $e: $it" },
            if (borrow) "1 Ganzes umwandeln: ${wholeAnd(w1, left, e)} = ${wholeAnd(w1 - 1, first, e)}" else null,
            "Ganze: ${if (borrow) w1 - 1 else w1} $o $w2 = $wholes, Brüche: $first/$e $o $right/$e = $part/$e",
            when {
                part == 0 || chain.size == 1 -> "Ergebnis: $answer"
                wholes == 0 -> "Kürzen: ${chain.joinToString(" = ")}"
                else -> "${chain.joinToString(" = ")}, zusammen $answer"
            },
        ).toTypedArray())
    }

    /** Zwei Brüche mit gemeinsamem Nenner bis 24; manchmal haben beide schon denselben. */
    private fun mixedFractions(r: Random): Triple<Pair<Int, Int>, Pair<Int, Int>, Int> {
        val same = r.nextInt(3) == 0
        while (true) {
            val f = properFraction(r, 2..10)
            val g = properFraction(r, if (same) f.second..f.second else 2..10)
            val common = f.second * g.second / gcf(f.second, g.second)
            if (same || f.second != g.second && common <= 24) return Triple(f, g, common)
        }
    }

    private fun mixedTimes(r: Random): Draft {
        val kind = r.nextInt(4)
        val (n, d) = properFraction(r, 2..if (kind == 3) 5 else 6)
        val w = r.nextInt(1, if (kind == 3) 3 else 5)
        val first = Triple(wholeAnd(w, n, d), w * d + n, d)
        val second = when (kind) {
            0, 1 -> r.nextInt(2, 6).let { Triple("$it", it, 1) }
            2 -> properFraction(r, 2..6).let { (a, b) -> Triple("$a/$b", a, b) }
            else -> r.nextInt(1, 3).let { v -> properFraction(r, 2..5).let { (a, b) -> Triple(wholeAnd(v, a, b), v * b + a, b) } }
        }
        val (x, y) = if (r.nextBoolean()) first to second else second to first
        fun plain(t: Triple<String, Int, Int>) = if (t.third == 1) "${t.second}" else "${t.second}/${t.third}"
        val top = x.second * y.second
        val bottom = x.third * y.third
        val answer = mixed(top, bottom)
        val chain = listOf("$top/$bottom", reduced(top, bottom), answer).distinct()
        return Draft(
            "${x.first} · ${y.first} = ?", answer, "Wandle zuerst in einen Bruch um: ${first.first} = ${plain(first)}.", "${x.first} · ${y.first} = $answer",
        ).by(*listOfNotNull(
            "Als Bruch: " + listOf(x, y).filter { WHOLE_GAP in it.first }.joinToString(" und ") { "${it.first} = ${plain(it)}" },
            (if (kind < 2) "Zähler mal ${second.second}" else "Zähler mal Zähler, Nenner mal Nenner") + ": ${plain(x)} · ${plain(y)} = $top/$bottom",
            if (chain.size > 1) "Ergebnis: ${chain.joinToString(" = ")}" else null,
        ).toTypedArray())
    }

    // --- Verhältnisse und Maßstab (Mittelschule) ---

    /** Was auf einem Plan oder einer Karte 1 : [scale] passt und wie viele cm lang es dort ist. */
    private class Sheet(val scale: Int, val thing: String, val cm: IntRange, val km: Boolean = false) {
        val isMap: Boolean get() = scale >= 10_000
        /** So viele Meter sind 1 cm in echt. */
        val meters: Int get() = scale / 100
    }

    private val SHEETS = listOf(
        Sheet(100, "ein Zimmer", 3..9), Sheet(200, "ein Haus", 4..9), Sheet(500, "ein Schulhof", 4..12),
        Sheet(1000, "ein Sportplatz", 5..12), Sheet(2000, "eine Straße", 4..12),
        Sheet(10_000, "ein Weg", 2..9), Sheet(25_000, "ein Weg", 2..9),
        Sheet(50_000, "ein Weg", 2..9, km = true), Sheet(100_000, "ein Weg", 2..9, km = true), Sheet(200_000, "ein Weg", 2..9, km = true),
    )

    /** Modell in cm und Original in m. */
    private val MODELS = listOf("Ein Modellauto" to "das echte Auto", "Ein Modellflugzeug" to "das echte Flugzeug", "Ein Modellschiff" to "das echte Schiff")
        .zip(listOf(listOf(20 to 4, 40 to 4, 8 to 4, 10 to 5, 25 to 5), listOf(30 to 60, 40 to 20, 50 to 50, 20 to 40), listOf(25 to 50, 50 to 100, 20 to 20, 30 to 30)))

    /** Zwei verschiedene Zahlen von 1 bis [max] ohne gemeinsamen Teiler. */
    private fun ratioOf(r: Random, max: Int): Pair<Int, Int> =
        generateSequence { r.nextInt(1, max + 1) to r.nextInt(1, max + 1) }.first { (a, b) -> a != b && gcf(a, b) == 1 }

    private fun ratio(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        /** 1000 ohne Lücke, 50 000 mit. */
        fun big(n: Int) = if (n < 10_000) "$n" else grouped(n)
        when (level) {
            1 -> {
                val (a, b) = ratioOf(r, 9)
                val g = r.nextInt(2, 10)
                val x = a * g; val y = b * g
                val right = nb("$a : $b")
                val part = (2 until g).firstOrNull { g % it == 0 }
                val other = if (part != null) nb("${a * part} : ${b * part}") else nb("$a : ${b + 1}")
                val question = when (r.nextInt(3)) {
                    0 -> "Im Korb sind $x rote und $y grüne Äpfel. Wie ist das Verhältnis rot zu grün, ganz gekürzt?"
                    1 -> "In der Klasse sind $x Mädchen und $y Buben. Wie ist das Verhältnis Mädchen zu Buben, ganz gekürzt?".takeIf { x + y in 10..30 }
                    else -> null
                } ?: "Kürze ${nb("$x : $y")} so weit wie möglich."
                return Draft(
                    question, right, "Suche die größte Zahl, durch die du $x und $y teilen kannst.", "${nb("$x : $y")} ist gekürzt $right",
                    listOf(right, other, nb("$b : $a")).shuffled(r),
                ).by("Beide Zahlen durch $g: ${nb("$x : $g = $a")} und ${nb("$y : $g = $b")}", "Das Verhältnis ist $right")
            }
            2 -> {
                val (a, b) = ratioOf(r, 9)
                val k = r.nextInt(2, 10)
                val swap = r.nextBoolean()
                val (p, q) = if (swap) b to a else a to b // q fehlt auf einer Seite
                fun pair(known: Int, other: String) = if (swap) "$other : $known" else "$known : $other"
                return if (r.nextInt(3) > 0) Draft(
                    nb("${pair(p, "$q")} = ${pair(p * k, "?")}"), "${q * k}", "Womit wird $p malgenommen, damit ${p * k} herauskommt? Mach das auch mit $q.",
                    nb("$a : $b = ${a * k} : ${b * k}"),
                ).by("Aus $p wird ${p * k}: ${nb("${p * k} : $p = $k")}, also mal $k", "Auch die andere Zahl mal $k: ${nb("$q · $k = ${q * k}")}")
                else Draft(
                    nb("${pair(p * k, "${q * k}")} = ${pair(p, "?")}"), "$q", "Wodurch wird ${p * k} geteilt, damit $p herauskommt? Mach das auch mit ${q * k}.",
                    nb("${a * k} : ${b * k} = $a : $b"),
                ).by("Aus ${p * k} wird $p: ${nb("${p * k} : $p = $k")}, also durch $k", "Auch die andere Zahl durch $k: ${nb("${q * k} : $k = $q")}")
            }
            3 -> {
                val kind = r.nextInt(3)
                val (a, b) = if (kind == 0) ratioOf(r, 5) else 1 to r.nextInt(2, 8)
                val one = when (kind) { 0 -> r.nextInt(2, 13); 1 -> r.nextInt(1, 5) * 50; else -> r.nextInt(2, 11) }
                val total = one * (a + b)
                val second = r.nextBoolean()
                val mine = if (second) b else a
                val (names, unit) = when (kind) {
                    0 -> listOf("Lena" to "Ali", "Tom" to "Sara", "Mia" to "Emre").random(r) to "€"
                    1 -> ("Sirup" to "Wasser") to "ml"
                    else -> ("Zement" to "Sand") to "kg"
                }
                val who = if (second) names.second else names.first
                val sum = nb("$total $unit")
                val ratio = nb("$a : $b")
                return Draft(
                    when (kind) {
                        0 -> "${names.first} und ${names.second} teilen $sum im Verhältnis $ratio. Wie viel Euro bekommt $who?"
                        1 -> "Mische Sirup und Wasser im Verhältnis $ratio. Wie viel ml $who brauchst du für $sum Saft?"
                        else -> "Mörtel ist Zement und Sand im Verhältnis $ratio. Wie viel kg $who brauchst du für $sum Mörtel?"
                    },
                    "${mine * one}", "Zusammen sind es ${nb("$a + $b = ${a + b}")} Teile. Rechne aus, wie viel 1 Teil ist.", "$who: ${nb("$mine · $one = ${mine * one} $unit")}",
                ).by("Alle Teile zusammen: $a + $b = ${a + b}", "1 Teil: $total : ${a + b} = $one $unit", if (mine == 1) "$who ${if (kind == 0) "bekommt" else "ist"} 1 Teil, also $one $unit" else "$who: $mine Teile, also $mine · $one = ${mine * one} $unit")
            }
        }
        val s = SHEETS.random(r)
        val cm = s.cm.filter { !s.km || it * s.meters % 1000 == 0 }.random(r)
        val meters = cm * s.meters
        val unit = if (s.km) "km" else "m"
        val real = if (s.km) meters / 1000 else meters
        val scale = nb("1 : ${big(s.scale)}")
        val sheet = if (s.isMap) "der Karte" else "dem Plan"
        val oneCm = "1 cm sind in echt ${nb("${big(s.scale)} cm = ${s.meters} m")}"
        return when (level) {
            4 -> {
                val drawn = s.isMap && r.nextInt(3) > 0
                Draft(
                    if (drawn) "Maßstab $scale\nWie viele\u00A0$unit sind es in echt von A nach B?"
                    else "Auf $sheet $scale ist ${s.thing} ${nb("$cm cm")} lang. Wie viele\u00A0$unit sind das in echt?",
                    "$real", (if (drawn) "Lies zuerst am Lineal ab. " else "") + "$oneCm.", "${nb("$cm cm")} sind in echt ${nb("$real $unit")}", picture = if (drawn) Picture.MapRoute(cm) else Picture.None,
                ).by(oneCm, nb("$cm cm:") + " " + nb("$cm · ${s.meters} m = $meters m" + if (s.km) " = $real km" else ""))
            }
            5 -> Draft(
                "In echt ist ${s.thing} ${nb("$real $unit")} lang. Wie viele\u00A0cm sind das auf $sheet $scale?", "$cm",
                "$oneCm. Wie oft passt das in ${nb("$real $unit")}?", "${nb("$real $unit")} sind auf $sheet ${nb("$cm cm")}",
            ).by(*listOfNotNull(oneCm, if (s.km) "In m: ${nb("$real km = $meters m")}" else null, "Auf $sheet: ${nb("$meters : ${s.meters} = $cm cm")}").toTypedArray())
            else -> if (r.nextInt(3) == 0) {
                val (names, sizes) = MODELS.random(r)
                val (small, large) = sizes.random(r)
                scaleOf("${names.first} ist ${nb("$small cm")} lang, ${names.second} ${nb("$large m")}.", small, large, "m", ::big)
            } else scaleOf("Auf $sheet ist ${s.thing} ${nb("$cm cm")} lang, in echt ${nb("$real $unit")}.", cm, real, unit, ::big)
        }
    }

    private fun scaleOf(text: String, cm: Int, real: Int, unit: String, big: (Int) -> String): Draft {
        val inCm = real * if (unit == "km") 100_000 else 100
        val scale = inCm / cm
        return Draft(
            "$text Wie ist der Maßstab?\n1\u00A0:\u00A0?", "$scale", "Rechne zuerst alles in cm um: " + "$real $unit = ${big(inCm)} cm.".replace(' ', '\u00A0'),
            "Der Maßstab ist 1\u00A0:\u00A0${big(scale)}",
        ).by("Alles in cm: $real $unit = ${big(inCm)} cm", "${big(inCm)} : $cm = ${big(scale)}, also 1\u00A0:\u00A0${big(scale)}")
    }

    // --- Kreis (Mittelschule, immer mit π = 3,14) ---

    private val PI = BigDecimal("3.14")
    private const val WITH_PI = "Rechne mit π\u00A0=\u00A03,14."

    private fun circle(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun times(n: Int) = show(PI * BigDecimal(n))
        fun half(n: Int) = show(BigDecimal(n).divide(BigDecimal(2)))
        val unit = if (r.nextInt(3) == 0) "m" else "cm"
        return when (level) {
            1 -> {
                val d = r.nextInt(3, 31)
                if (r.nextBoolean()) Draft(
                    "Wie lang ist der Durchmesser in\u00A0$unit?", "$d", "Der Durchmesser geht ganz durch den Kreis. Er ist doppelt so lang wie der Radius.",
                    "Durchmesser: ${nb("2 · ${half(d)} = $d $unit")}", picture = Picture.CircleShape(nb("r = ${half(d)} $unit"), radius = true),
                ).by("Der Durchmesser ist doppelt so lang wie der Radius", "2 · ${half(d)} = $d $unit")
                else Draft(
                    "Wie lang ist der Radius in\u00A0$unit?", half(d), "Der Radius geht nur bis zur Mitte. Er ist halb so lang wie der Durchmesser.",
                    "Radius: ${nb("$d : 2 = ${half(d)} $unit")}", picture = Picture.CircleShape(nb("d = $d $unit"), radius = false),
                ).by("Der Radius ist halb so lang wie der Durchmesser", "$d : 2 = ${half(d)} $unit")
            }
            2 -> {
                val radius = r.nextBoolean()
                val d = if (radius) 2 * (listOf(10, 20, 50) + (1..9)).random(r) else (listOf(20, 30, 40, 50, 100) + (2..15)).random(r)
                Draft(
                    "Wie lang ist der Umfang in\u00A0$unit?\n$WITH_PI", times(d),
                    "Umfang ist Durchmesser mal π." + if (radius) " Der Durchmesser ist ${nb("2 · ${d / 2} = $d $unit")}." else "",
                    "Umfang: ${nb("$d · 3,14 = ${times(d)} $unit")}", picture = Picture.CircleShape(nb(if (radius) "r = ${d / 2} $unit" else "d = $d $unit"), radius),
                ).by(*listOfNotNull(if (radius) "Durchmesser: 2 · ${d / 2} = $d $unit" else null, "Umfang ist Durchmesser mal π", "$d · 3,14 = ${times(d)} $unit").toTypedArray())
            }
            3 -> {
                val radius = r.nextInt(3) > 0
                val n = (listOf(20, 30) + (2..12)).random(r)
                Draft(
                    "Wie groß ist die Fläche in\u00A0$unit²?\n$WITH_PI", times(n * n),
                    "Fläche ist Radius mal Radius mal π." + if (radius) "" else " Der Radius ist ${nb("${2 * n} : 2 = $n $unit")}.",
                    "Fläche: ${nb("$n · $n · 3,14 = ${times(n * n)} $unit²")}", picture = Picture.CircleShape(nb(if (radius) "r = $n $unit" else "d = ${2 * n} $unit"), radius, area = true),
                ).by(*areaSteps(n, unit, if (radius) null else 2 * n))
            }
            4 -> if (r.nextInt(3) > 0) {
                val radius = r.nextBoolean()
                val d = (listOf(20, 30, 40, 50, 100) + (2..15)).random(r)
                Draft(
                    "Der Umfang von einem Kreis ist ${nb("${times(d)} $unit")}. Wie lang ist der ${if (radius) "Radius" else "Durchmesser"} in\u00A0$unit?\n$WITH_PI", if (radius) half(d) else "$d",
                    "Umfang ist Durchmesser mal π. Rückwärts teilst du durch 3,14." + if (radius) " Der Radius ist die Hälfte davon." else "",
                    if (radius) "Radius: ${nb("${times(d)} : 3,14 = $d")} und ${nb("$d : 2 = ${half(d)} $unit")}" else "Durchmesser: ${nb("${times(d)} : 3,14 = $d $unit")}",
                ).by(*listOfNotNull("Umfang ist Durchmesser mal π, rückwärts also durch π", "Durchmesser: ${times(d)} : 3,14 = $d $unit", if (radius) "Radius: $d : 2 = ${half(d)} $unit" else null).toTypedArray())
            } else {
                val n = (2..10).random(r)
                Draft(
                    "Die Fläche von einem Kreis ist ${nb("${times(n * n)} $unit²")}. Wie lang ist der Radius in\u00A0$unit?\n$WITH_PI", "$n",
                    "Teile zuerst durch 3,14. Welche Zahl mal sich selbst ergibt das?", "Radius: ${nb("${times(n * n)} : 3,14 = ${n * n}")} und ${nb("$n · $n = ${n * n}")}, also ${nb("$n $unit")}",
                ).by("Fläche ist Radius mal Radius mal π, rückwärts also durch π", "Radius mal Radius: ${times(n * n)} : 3,14 = ${n * n}", "$n · $n = ${n * n}, also ist der Radius $n $unit")
            }
            5 -> {
                val part = if (r.nextBoolean()) 2 else 4
                val n = if (part == 2) (listOf(20) + (2..12)).random(r) else (1..10).random(r) * 2
                val whole = PI * BigDecimal(n * n)
                val answer = show(whole.divide(BigDecimal(part)))
                val radius = part == 4 || r.nextBoolean()
                Draft(
                    "Wie groß ist die Fläche vom ${if (part == 2) "Halbkreis" else "Viertelkreis"} in\u00A0$unit²?\n$WITH_PI", answer,
                    "Rechne zuerst den ganzen Kreis aus: Radius mal Radius mal π. Dann teile durch $part.",
                    "${nb("${show(whole)} : $part = $answer $unit²")}", picture = Picture.CircleShape(nb(if (radius) "r = $n $unit" else "d = ${2 * n} $unit"), radius, area = true, part = part),
                ).by(*areaSteps(n, unit, if (radius) null else 2 * n), "${if (part == 2) "Die Hälfte" else "Ein Viertel"}: ${show(whole)} : $part = $answer $unit²")
            }
            else -> circleInLife(r)
        }
    }

    /** Fläche mit dem Radius [n]; [d], wenn zuerst der Durchmesser halbiert werden muss. */
    private fun areaSteps(n: Int, unit: String, d: Int? = null): Array<String> = listOfNotNull(
        if (d != null) "Radius: $d : 2 = $n $unit" else null,
        "Radius mal Radius: $n · $n = ${n * n}", "Mal π: ${n * n} · 3,14 = ${show(PI * BigDecimal(n * n))} $unit²",
    ).toTypedArray()

    private fun circleInLife(r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun times(n: Int) = show(PI * BigDecimal(n))
        fun around(text: String, d: Int, unit: String, radius: Boolean = false) = Draft(
            "$text\n$WITH_PI", times(d), "Gefragt ist der Umfang: Durchmesser mal π." + if (radius) " Der Durchmesser ist doppelt so lang wie der Radius." else "",
            "Umfang: ${nb("$d · 3,14 = ${times(d)} $unit")}",
        ).by(if (radius) "Durchmesser: 2 · ${d / 2} = $d $unit" else "Gefragt ist der Umfang, also Durchmesser mal π", "Umfang: $d · 3,14 = ${times(d)} $unit")
        fun area(text: String, n: Int, unit: String, d: Int? = null) = Draft(
            "$text\n$WITH_PI", times(n * n), "Gefragt ist die Fläche: Radius mal Radius mal π." + if (d != null) " Der Radius ist halb so lang wie der Durchmesser." else "",
            "Fläche: ${nb("$n · $n · 3,14 = ${times(n * n)} $unit²")}",
        ).by(*areaSteps(n, unit, d))
        return when (r.nextInt(6)) {
            0 -> listOf(40, 50, 60, 70).random(r).let { around("Ein Rad hat ${nb("$it cm")} Durchmesser. Wie viele\u00A0cm rollt es bei einer Umdrehung?", it, "cm") }
            1 -> {
                val d = listOf(40, 50, 60, 70).random(r)
                val turns = listOf(10, 100).random(r)
                val cm = PI * BigDecimal(d)
                val all = cm * BigDecimal(turns)
                val m = show(all.movePointLeft(2))
                Draft(
                    "Ein Rad hat ${nb("$d cm")} Durchmesser. Wie viele Meter rollt es bei $turns Umdrehungen?\n$WITH_PI", m, "Rechne zuerst 1 Umdrehung aus, das ist der Umfang. Dann mal $turns und in m umrechnen.",
                    "$turns Umdrehungen: ${nb("$turns · ${show(cm)} = ${show(all)} cm")}, also ${nb("$m m")}",
                ).by("1 Umdrehung ist der Umfang: $d · 3,14 = ${show(cm)} cm", "$turns Umdrehungen: $turns · ${show(cm)} = ${show(all)} cm", "In m: ${show(all)} cm = $m m")
            }
            2 -> listOf(20, 30, 40, 50, 60).random(r).let { around("Ein Riesenrad hat ${nb("$it m")} Durchmesser. Wie viele Meter fährst du in einer Runde?", it, "m") }
            3 -> r.nextInt(2, 11).let { around("Ein runder Teich hat ${nb("$it m")} Radius. Wie viele Meter Zaun braucht man rundherum?", 2 * it, "m", radius = true) }
            4 -> listOf(20, 24, 26, 28, 30, 32, 40).random(r).let { area("Eine Pizza hat ${nb("$it cm")} Durchmesser. Wie viele\u00A0cm² ist sie groß?", it / 2, "cm", it) }
            else -> r.nextInt(3, 13).let { area("Ein Rasensprenger spritzt ${nb("$it m")} weit im Kreis. Wie viele\u00A0m² Rasen macht er nass?", it, "m") }
        }
    }

    // --- Zylinder (Mittelschule, immer mit π = 3,14) ---

    private fun cylinder(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        if (level > 5) return cylinderInLife(r)
        val unit = if (r.nextInt(4) == 0) "dm" else "cm"
        if (level == 1) {
            val base = r.nextInt(5, 61); val h = r.nextInt(2, 13)
            return Draft(
                "G ist die Grundfläche.\nWie groß ist das Volumen in\u00A0$unit³?", "${base * h}", "Rechne Grundfläche mal Höhe. Die Grundfläche ist der Kreis.", nb("$base · $h = ${base * h} $unit³"),
                picture = Picture.Cylinder(nb("G = $base $unit²"), nb("h = $h $unit"), h / 6f, null, Picture.Cylinder.Paint.BASE),
            ).by("Volumen ist Grundfläche mal Höhe", "$base · $h = ${base * h} $unit³")
        }
        val n = (listOf(1) + (3..10)).random(r) // bei Radius 2 wären Volumen und Mantel gleich, dann fällt Verwechseln nicht auf
        val h = r.nextInt(2, 13)
        val radius = level == 5 || r.nextInt(3) > 0
        val d = if (radius) null else 2 * n
        fun picture(paint: Picture.Cylinder.Paint, high: String = nb("h = $h $unit")) =
            Picture.Cylinder(nb(if (radius) "r = $n $unit" else "d = ${2 * n} $unit"), high, h / (2f * n), radius, paint)
        val base = PI * BigDecimal(n * n)
        val around = PI * BigDecimal(2 * n)
        return when (level) {
            2 -> show(base * BigDecimal(h)).let { v ->
                Draft(
                    "Wie groß ist das Volumen in\u00A0$unit³?\n$WITH_PI", v, "Volumen ist Grundfläche mal Höhe. Die Grundfläche ist Radius mal Radius mal π.", nb("${show(base)} · $h = $v $unit³"),
                    picture = picture(Picture.Cylinder.Paint.NONE),
                ).by(*volumeSteps(n, h, unit, d))
            }
            3 -> show(around * BigDecimal(h)).let { m ->
                Draft(
                    "Wie groß ist der Mantel in\u00A0$unit²?\n$WITH_PI", m, "Aufgerollt ist der Mantel ein Rechteck: Umfang mal Höhe. Der Umfang ist Durchmesser mal π.", "Mantel: ${nb("${show(around)} · $h = $m $unit²")}",
                    picture = picture(Picture.Cylinder.Paint.SIDE),
                ).by(*sideSteps(n, h, unit, radius))
            }
            4 -> {
                val two = base * BigDecimal(2); val side = around * BigDecimal(h); val all = show(two + side)
                Draft(
                    "Wie groß ist die Oberfläche in\u00A0$unit²?\n$WITH_PI", all, "Rechne Boden, Deckel und Mantel zusammen. Boden und Deckel sind gleich große Kreise.",
                    "Oberfläche: ${nb("${show(two)} + ${show(side)} = $all $unit²")}", picture = picture(Picture.Cylinder.Paint.ALL),
                ).by(*listOfNotNull(
                    if (d != null) "Radius: $d : 2 = $n $unit" else null, "Boden und Deckel: ${nb("2 · $n · $n · 3,14 = ${show(two)} $unit²")}",
                    "Mantel: ${nb("${2 * n} · 3,14 · $h = ${show(side)} $unit²")}", "Zusammen: ${show(two)} + ${show(side)} = $all $unit²",
                ).toTypedArray())
            }
            else -> {
                val open = nb("h = ?")
                if (r.nextInt(3) > 0) show(base * BigDecimal(h)).let { v ->
                    Draft(
                        "Das Volumen ist ${nb("$v $unit³")}. Wie viele\u00A0$unit ist die\u00A0Höhe?\n$WITH_PI", "$h", "Rechne zuerst die Grundfläche aus. Teile dann das Volumen dadurch.",
                        "Höhe: ${nb("$v : ${show(base)} = $h $unit")}", picture = picture(Picture.Cylinder.Paint.NONE, open),
                    ).by("Grundfläche: ${nb("$n · $n · 3,14 = ${show(base)} $unit²")}", "Höhe: $v : ${show(base)} = $h $unit")
                } else show(around * BigDecimal(h)).let { m ->
                    Draft(
                        "Der Mantel ist ${nb("$m $unit²")}. Wie viele\u00A0$unit ist die\u00A0Höhe?\n$WITH_PI", "$h", "Rechne zuerst den Umfang aus. Teile dann den Mantel dadurch.",
                        "Höhe: ${nb("$m : ${show(around)} = $h $unit")}", picture = picture(Picture.Cylinder.Paint.SIDE, open),
                    ).by("Umfang: 2 · $n · 3,14 = ${show(around)} $unit", "Höhe: $m : ${show(around)} = $h $unit")
                }
            }
        }
    }

    /** Volumen mit dem Radius [n]; [d], wenn zuerst der Durchmesser halbiert werden muss. */
    private fun volumeSteps(n: Int, h: Int, unit: String, d: Int?): Array<String> {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        val base = PI * BigDecimal(n * n)
        return listOfNotNull(
            if (d != null) "Radius: $d : 2 = $n $unit" else null, "Grundfläche: ${nb("$n · $n · 3,14 = ${show(base)} $unit²")}",
            "Mal Höhe: ${show(base)} · $h = ${show(base * BigDecimal(h))} $unit³",
        ).toTypedArray()
    }

    private fun sideSteps(n: Int, h: Int, unit: String, radius: Boolean): Array<String> {
        val around = PI * BigDecimal(2 * n)
        return listOfNotNull(
            if (radius) "Durchmesser: 2 · $n = ${2 * n} $unit" else null, "Umfang: ${2 * n} · 3,14 = ${show(around)} $unit",
            "Mal Höhe: ${show(around)} · $h = ${show(around * BigDecimal(h))} $unit²",
        ).toTypedArray()
    }

    private fun cylinderInLife(r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun inside(text: String, n: Int, h: Int, unit: String, radius: Boolean, result: String = "$unit³", hint: String? = null): Draft {
            val base = PI * BigDecimal(n * n); val v = show(base * BigDecimal(h))
            return Draft(
                "$text\n$WITH_PI", v, "Gefragt ist das Volumen: Radius mal Radius mal π mal Höhe." + if (hint != null) " $hint." else "", "Volumen: ${nb("${show(base)} · $h = $v $unit³")}" + if (hint != null) ", also ${nb("$v $result")}" else "",
            ).by(*volumeSteps(n, h, unit, if (radius) null else 2 * n), *listOfNotNull(hint?.let { "$it, also $v $result" }).toTypedArray())
        }
        fun around(text: String, n: Int, h: Int, unit: String, radius: Boolean): Draft {
            val side = PI * BigDecimal(2 * n)
            return Draft(
                "$text\n$WITH_PI", show(side * BigDecimal(h)), "Gefragt ist der Mantel: Durchmesser mal π mal Höhe.", "Mantel: ${nb("${show(side)} · $h = ${show(side * BigDecimal(h))} $unit²")}",
            ).by(*sideSteps(n, h, unit, radius))
        }
        return when (r.nextInt(6)) {
            0 -> { val n = r.nextInt(3, 6); val h = r.nextInt(8, 16)
                inside("Eine Dose hat ${nb("$n cm")} Radius und ist ${nb("$h cm")} hoch. Wie viele\u00A0ml passen hinein?", n, h, "cm", true, "ml", "1 cm³ ist 1 ml") }
            1 -> { val n = r.nextInt(3, 6); val h = r.nextInt(8, 16)
                around("Eine Dose hat ${nb("${2 * n} cm")} Durchmesser und ist ${nb("$h cm")} hoch. Wie viele\u00A0cm² Papier braucht man für das Etikett rundherum?", n, h, "cm", false) }
            2 -> { val n = r.nextInt(3, 6); val h = r.nextInt(8, 13)
                inside("Eine Regentonne hat ${nb("$n dm")} Radius und ist ${nb("$h dm")} hoch. Wie viele Liter passen hinein?", n, h, "dm", true, "l", "1 dm³ ist 1 Liter") }
            3 -> { val n = listOf(1, 3).random(r); val h = r.nextInt(2, 7)
                inside("Ein Brunnen hat ${nb("${2 * n} m")} Durchmesser. Das Wasser ist ${nb("$h m")} tief. Wie viele\u00A0m³ Wasser sind das?", n, h, "m", false) }
            4 -> { val n = r.nextInt(3, 7); val h = r.nextInt(8, 21)
                inside("Eine Kerze hat ${nb("${2 * n} cm")} Durchmesser und ist ${nb("$h cm")} hoch. Wie viele\u00A0cm³ Wachs sind das?", n, h, "cm", false) }
            else -> { val n = listOf(1, 3).random(r); val h = r.nextInt(3, 7)
                around("Ein runder Turm hat ${nb("$n m")} Radius und ist ${nb("$h m")} hoch. Die Wand wird rundherum gestrichen. Wie viele\u00A0m² sind das?", n, h, "m", true) }
        }
    }

    // --- Zahlen vergleichen ---

    private val SIGNS = listOf("<", "=", ">")
    private fun sign(a: Int, b: Int) = SIGNS[a.compareTo(b) + 1]

    private fun compare(level: Int, r: Random): Draft = when (level) {
        1 -> {
            val a = r.nextInt(1, 11)
            val b = if (r.nextInt(5) == 0) a else r.nextInt(1, 11)
            val answer = if (a > b) "Links" else if (a < b) "Rechts" else "Gleich viele"
            Draft(
                "Wo sind mehr Punkte?", answer, "Zähl die Punkte links. Zähl dann die Punkte rechts.",
                if (a == b) "Gleich viele: links $a und rechts $b" else "$answer: ${maxOf(a, b)} ist mehr als ${minOf(a, b)}",
                listOf("Links", "Gleich viele", "Rechts"), Picture.TwoGroups(a, b),
            )
        }
        2, 3 -> {
            val big = if (level == 2) r.nextInt(1, 11) else r.nextInt(11, 21)
            val small = when {
                r.nextInt(5) == 0 -> big
                level == 3 && big > 11 && r.nextInt(3) > 0 -> r.nextInt(10, big)
                else -> r.nextInt(0, minOf(big, 11))
            }
            val (a, b) = if (r.nextBoolean()) big to small else small to big
            Draft("$a  ?  $b", sign(a, b), compareTip(small, big), "$a ${sign(a, b)} $b", SIGNS)
        }
        4 -> {
            val n = (0..if (r.nextBoolean()) 10 else 20).shuffled(r).take(3)
            val sorted = n.sorted()
            val largest = r.nextBoolean()
            Draft(
                "Welche Zahl ist am ${if (largest) "größten" else "kleinsten"}?", "${if (largest) sorted[2] else sorted[0]}",
                "Vergleiche zuerst ${n[0]} und ${n[1]}. Die ${if (largest) "größere" else "kleinere"} Zahl vergleichst du dann mit ${n[2]}.",
                "${if (largest) sorted[2] else sorted[0]}, denn ${sorted.joinToString(" < ")}", n.map { "$it" },
            )
        }
        5 -> {
            val n = r.nextInt(1, 20)
            when (r.nextInt(3)) {
                0 -> Draft("Welche Zahl kommt zwischen ${n - 1} und ${n + 1}?", "$n", "Zähl von ${n - 1} um eins weiter.", "$n: ${n - 1}, $n, ${n + 1}")
                1 -> Draft("Welche Zahl kommt gleich vor $n?", "${n - 1}", "Zähl von $n um eins zurück.", "${n - 1}: Zuerst kommt ${n - 1}, dann $n")
                else -> Draft("Welche Zahl kommt gleich nach $n?", "${n + 1}", "Zähl von $n um eins weiter.", "${n + 1}: Zuerst kommt $n, dann ${n + 1}")
            }
        }
        else -> {
            val a = r.nextInt(1, 10)
            val minus = a > 1 && r.nextBoolean()
            val b = if (minus) r.nextInt(1, a) else r.nextInt(1, 11 - a)
            val result = if (minus) a - b else a + b
            val sum = "$a ${if (minus) "−" else "+"} $b"
            val other = if (r.nextInt(4) == 0) result else generateSequence { result + r.nextInt(-3, 4) }.first { it != result && it in 0..10 }
            val left = r.nextBoolean()
            val s = if (left) sign(result, other) else sign(other, result)
            Draft(
                if (left) "$sum  ?  $other" else "$other  ?  $sum", s,
                "Rechne zuerst: $sum = $result. Vergleiche dann ${if (left) "$result und $other" else "$other und $result"}.",
                (if (left) "$sum $s $other" else "$other $s $sum") + ", denn " + "$sum = $result".replace(' ', '\u00A0'), SIGNS,
            )
        }
    }

    /** Hilft beim Vergleichen, ohne das Zeichen zu nennen. */
    private fun doubles(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0') // eine Rechnung soll nicht mittendrin umbrechen
        val n = r.nextInt(1, 11)
        val twice = nb("$n + $n = ${2 * n}")
        return when (level) {
            1 -> Draft("Was ist das Doppelte von $n?", "${2 * n}", "Zähl die Punkte auf beiden Seiten.", "${2 * n}, denn $twice", picture = Picture.TwoGroups(n, n))
            2 -> Draft("Was ist die Hälfte von ${2 * n}?", "$n", "Beide Seiten sind gleich. Zähl nur eine Seite.", "$n, denn $twice", picture = Picture.TwoGroups(n, n))
            3 -> Draft(
                when (if (n == 1) r.nextInt(2) else r.nextInt(4)) {
                    0 -> "$n + $n"
                    1 -> "Was ist das Doppelte von $n?"
                    2 -> "$n Punkte auf jedem Flügel. Wie viele Punkte hat der Schmetterling?"
                    else -> "$n Blumen in jeder Hand. Wie viele Blumen sind es zusammen?"
                },
                "${2 * n}",
                when {
                    n <= 5 -> "Nimm die $n zweimal: ${nb("$n + $n")}."
                    n == 10 -> "Zwei Zehner zusammen: ${nb("10 + 10")}."
                    else -> "${nb("5 + 5 = 10")} und ${nb("${n - 5} + ${n - 5} = ${2 * n - 10}")}. Rechne beides zusammen."
                },
                "${2 * n}, denn $twice",
            )
            4 -> Draft(
                when (r.nextInt(3)) {
                    0 -> "Was ist die Hälfte von ${2 * n}?"
                    1 -> "${2 * n} Kekse für zwei Kinder, gerecht geteilt. Wie viele bekommt jedes Kind?"
                    else -> "${2 * n} Punkte, auf beiden Flügeln gleich viele. Wie viele sind auf einem Flügel?"
                },
                "$n",
                when {
                    n <= 5 -> "Welche Zahl musst du zweimal nehmen, damit ${2 * n} herauskommt?"
                    n == 10 -> "20 sind zwei Zehner. Einer davon ist die Hälfte."
                    else -> "Teil zuerst die 10: 5 und 5. Teil dann die ${2 * n - 10}: ${n - 5} und ${n - 5}."
                },
                "$n, denn $twice",
            )
            5 -> {
                val x = r.nextInt(1, 21)
                val half = x / 2
                Draft(
                    "Ist $x gerade oder ungerade?", if (x % 2 == 0) "Gerade" else "Ungerade",
                    when {
                        x == 1 -> "Kannst du einen Punkt auf zwei Seiten gerecht verteilen?"
                        x <= 10 -> "Verteil $x Punkte auf zwei Seiten. Bleibt einer übrig?"
                        else -> "Schau auf die Einer: ${x % 10}. Bei 0, 2, 4, 6 und 8 ist die Zahl gerade."
                    },
                    when {
                        x == 1 -> "Ungerade: 1 bleibt allein"
                        x % 2 == 0 -> "Gerade: ${nb("$x = $half + $half")}"
                        else -> "Ungerade: ${nb("$x = $half + $half + 1")}"
                    },
                    listOf("Gerade", "Ungerade"),
                )
            }
            else -> {
                val low = r.nextInt(1, 10)
                val (a, b) = if (r.nextBoolean()) low to low + 1 else low + 1 to low
                Draft("$a + $b", "${a + b}", "${nb("$low + $low = ${2 * low}")}, dann noch 1 dazu.", nb("$a + $b = ${a + b}"))
            }
        }
    }

    /** Große Zahl in Dreiergruppen, z. B. 345 678. Der Abstand bricht nie um. */
    fun grouped(n: Int): String = "$n".reversed().chunked(3).joinToString("\u00A0").reversed()

    private val PLACE_NAMES = listOf("Einer", "Zehner", "Hunderter", "Tausender", "Zehntausender", "Hunderttausender")

    private fun largeNumbers(level: Int, r: Random): Draft {
        fun g(n: Int) = grouped(n)
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun tenTo(e: Int) = (1..e).fold(1) { x, _ -> x * 10 }
        val digits = r.nextInt(4, 7)
        val n = r.nextInt(tenTo(digits - 1), tenTo(digits))
        return when (level) {
            1 -> {
                val place = if (r.nextBoolean()) digits - 1 - r.nextInt(2) else r.nextInt(digits)
                val digit = n / tenTo(place) % 10
                Draft(
                    "${g(n)}: Welche Ziffer steht bei den ${PLACE_NAMES[place]}n?", "$digit",
                    if (place == 0) "Die Einer stehen ganz rechts." else "Geh von rechts nach links: ${PLACE_NAMES.take(place + 1).joinToString(", ")}.",
                    "$digit, denn ${g(n)} hat $digit ${PLACE_NAMES[place]}",
                )
            }
            2 -> {
                // Die erste Stelle zählt immer, dazu ein bis drei weitere; mindestens eine Stelle bleibt leer.
                val rest = (0 until digits - 1).shuffled(r).take(r.nextInt(1, minOf(4, digits - 1)))
                val parts = (rest + (digits - 1)).sortedDescending().map { r.nextInt(1, 10) * tenTo(it) }
                val sum = parts.sum()
                Draft(
                    parts.joinToString(" + ") { g(it) }, "$sum",
                    "Schreib jede Ziffer an ihren Platz. Wo nichts steht, kommt eine 0 hin.", g(sum),
                )
            }
            3 -> {
                val kind = r.nextInt(8)
                val other = when (kind) {
                    0 -> n
                    1 -> if (digits == 6) n / 10 else n * 10
                    else -> { // erst ab einer Stelle weiter hinten verschieden
                        val e = tenTo(r.nextInt(1, digits))
                        generateSequence { n / e * e + r.nextInt(e) }.first { it != n }
                    }
                }
                val (a, b) = if (r.nextBoolean()) n to other else other to n
                val at = "$a".zip("$b").indexOfFirst { it.first != it.second }
                Draft(
                    "${g(a)}  ?  ${g(b)}", sign(a, b),
                    when (kind) {
                        0 -> "Vergleiche von links nach rechts. Findest du einen Unterschied?"
                        1 -> "Zähl die Ziffern: Mehr Ziffern heißt größere Zahl."
                        else -> "Vergleiche von links nach rechts. Der erste Unterschied zählt: ${"$a"[at]} und ${"$b"[at]}."
                    },
                    nb("${g(a)} ${sign(a, b)}") + " ${g(b)}", SIGNS,
                )
            }
            4 -> {
                val after = r.nextBoolean()
                val e = tenTo(r.nextInt(1, digits))
                val round = (n / e + 1) * e // z. B. 40 000
                val x = if (r.nextInt(3) == 0) n else if (after) round - 1 else round
                val y = if (after) x + 1 else x - 1
                Draft(
                    "Welche Zahl kommt gleich ${if (after) "nach" else "vor"} ${g(x)}?", "$y",
                    when {
                        after && x % 10 == 9 -> "Zähl um eins weiter. Aus 9 Einern und 1 dazu wird ein neuer Zehner."
                        !after && x % 10 == 0 -> "Zähl um eins zurück. Hinten steht dann eine 9."
                        else -> "Zähl um eins ${if (after) "weiter" else "zurück"}. Nur die Einer ändern sich."
                    },
                    if (after) "${g(y)}: Zuerst kommt ${g(x)}, dann ${g(y)}" else "${g(y)}: Zuerst kommt ${g(y)}, dann ${g(x)}",
                )
            }
            5 -> {
                val place = r.nextInt(1, minOf(5, digits - 1))
                val p = tenTo(place)
                val x = if (n % p == 0) n + p / 10 * 3 else n
                val down = x / p * p
                val next = x / (p / 10) % 10
                val right = if (next >= 5) down + p else down
                val third = if (r.nextBoolean()) down + 2 * p else down - p
                Draft(
                    "Runde ${g(x)} auf ${PLACE_NAMES[place]}.", g(right),
                    "Schau auf die Ziffer rechts daneben: $next. Bei 0 bis 4 abrunden, bei 5 bis 9 aufrunden.",
                    nb("${g(x)} ≈ ${g(right)}"), listOf(down, down + p, third).shuffled(r).map { g(it) },
                )
            }
            else -> {
                val zeros = r.nextInt(1, 4)
                val f = tenTo(zeros)
                val small = r.nextInt(2, 1000)
                val big = small * f
                val many = if (zeros == 1) "eine Null" else "$zeros Nullen"
                if (r.nextBoolean()) {
                    Draft("${g(small)} × ${g(f)}", "$big", "Mal ${g(f)}: Häng $many an.", nb("${g(small)} × ${g(f)} = ${g(big)}"))
                } else {
                    Draft("${g(big)} : ${g(f)}", "$small", "Geteilt durch ${g(f)}: Nimm $many weg.", nb("${g(big)} : ${g(f)} = ${g(small)}"))
                }
            }
        }
    }

    /** Schriftlich multiplizieren: das Kind rechnet auf Papier und tippt das Ergebnis ein. */
    private fun writtenTimes(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun draft(a: Int, b: Int, tip: String) = Draft("$a × $b", "${a * b}", tip, nb("$a × $b = ${grouped(a * b)}"))
        fun twoDigits() = generateSequence { r.nextInt(12, 100) }.first { it % 10 != 0 }
        return when (level) {
            1 -> {
                val a = r.nextInt(2, 10); val digit = r.nextInt(2, 10); val hundreds = r.nextBoolean()
                val zeros = if (hundreds) "zwei Nullen" else "eine Null"
                draft(a, digit * if (hundreds) 100 else 10, "Rechne ${nb("$a × $digit = ${a * digit}")} und häng $zeros an.")
            }
            2 -> {
                val a = twoDigits(); val b = r.nextInt(2, 10); val tens = a / 10 * 10; val ones = a % 10
                draft(a, b, "Zerlege: ${nb("$tens × $b = ${tens * b}")} und ${nb("$ones × $b = ${ones * b}")}. Zähl beides zusammen.")
            }
            3 -> {
                val b = r.nextInt(2, 5); val max = 9 / b
                val a = generateSequence { r.nextInt(1, max + 1) * 100 + r.nextInt(0, max + 1) * 10 + r.nextInt(0, max + 1) }.first { it % 100 != 0 }
                draft(a, b, "Rechne von rechts nach links. Einer zuerst: ${nb("${a % 10} × $b = ${a % 10 * b}")}.")
            }
            4 -> {
                val (a, b) = generateSequence { r.nextInt(112, 1000) to r.nextInt(2, 10) }.first { (a, b) -> a % 10 * b >= 10 }
                val e = a % 10 * b
                draft(a, b, "Einer zuerst: ${nb("${a % 10} × $b = $e")}. Schreib ${e % 10}, merk dir ${e / 10}.")
            }
            5 -> {
                val a = twoDigits(); val digit = r.nextInt(2, 10)
                draft(a, digit * 10, "Rechne zuerst ${nb("$a × $digit = ${a * digit}")}. Häng dann eine Null an.")
            }
            else -> {
                val a = twoDigits(); val b = generateSequence { r.nextInt(12, 50) }.first { it % 10 != 0 }
                draft(a, b, "Zerlege: ${nb("$a × ${b / 10 * 10}")} und ${nb("$a × ${b % 10}")}. Zähl beides zusammen.")
            }
        }
    }

    /** Schriftlich dividieren: das Kind rechnet auf Papier und tippt das Ergebnis ein. */
    private fun writtenDivide(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun draft(n: Int, d: Int, tip: String) = Draft("${grouped(n)} : $d", "${n / d}", tip, nb("${grouped(n)} : $d = ${n / d}"))
        fun twoDigits(until: Int) = generateSequence { r.nextInt(11, until) }.first { it % 10 != 0 }
        /** Der Anfang der Rechnung: erste Ziffer teilen, dann die nächste herunterholen. */
        fun start(n: Int, d: Int): String {
            val first = n / 100; val rest = first % d; val next = n / 10 % 10
            val zero = if ('0' in "${n / d}") " Passt es nicht hinein, schreib eine 0." else ""
            return if (rest > 0) "Fang links an: ${nb("$first : $d = ${first / d} Rest $rest")}. Mit der $next wird daraus ${rest * 10 + next}.$zero"
            else "Fang links an: ${nb("$first : $d = ${first / d}")}. Hol dann die $next herunter.$zero"
        }
        return when (level) {
            1 -> {
                val d = r.nextInt(2, 10); val digit = r.nextInt(2, 10); val hundreds = r.nextBoolean()
                val zeros = if (hundreds) "zwei Nullen" else "eine Null"
                draft(d * digit * if (hundreds) 100 else 10, d, "Rechne ${nb("${d * digit} : $d = $digit")} und häng $zeros an.")
            }
            2 -> {
                val d = r.nextInt(2, 9); val q = twoDigits(99 / d + 1); val tens = q / 10 * 10 * d
                draft(q * d, d, "Zerlege ${q * d} in $tens und ${q * d - tens}. Teil beides durch $d.")
            }
            3 -> {
                val d = r.nextInt(2, 5); val max = 9 / d
                val q = generateSequence { r.nextInt(1, max + 1) * 100 + r.nextInt(0, max + 1) * 10 + r.nextInt(0, max + 1) }.first { it % 100 != 0 }
                draft(q * d, d, start(q * d, d))
            }
            4 -> {
                val (q, d) = generateSequence { r.nextInt(2, 10).let { d -> r.nextInt(100, 999 / d + 1) to d } }
                    .first { (q, d) -> q * d / 100 % d > 0 || q * d / 10 % d > 0 }
                draft(q * d, d, start(q * d, d))
            }
            5 -> {
                val d = r.nextInt(3, 10); val rest = r.nextInt(1, d); val q = r.nextInt(100, (999 - rest) / d + 1); val n = q * d + rest
                val wrong = generateSequence { r.nextInt(1, d) }.first { it != rest }
                Draft(
                    "$n : $d", "$q Rest $rest", "${start(n, d)} Der Rest muss kleiner sein als $d.", nb("$n : $d = $q Rest $rest"),
                    listOf("$q Rest $rest", "${q - 1} Rest ${rest + d}", "$q Rest $wrong").shuffled(r),
                )
            }
            else -> {
                val tens = r.nextInt(2, 10); val q = generateSequence { twoDigits(100) }.first { it > 11 }
                draft(q * tens * 10, tens * 10, "Streich bei beiden Zahlen eine Null: ${nb("${q * tens} : $tens")}.")
            }
        }
    }

    /** Euro aus Cent: 450 → „4,50“, 600 → „6“. */
    private fun euros(cents: Int) = if (cents % 100 == 0) "${cents / 100}" else "${cents / 100},${(cents % 100).toString().padStart(2, '0')}"

    /** Ware mit Einzahl und Mehrzahl und dem üblichen Preis in Zehn-Cent-Stücken. */
    private class Ware(val one: String, val many: String, val from: Int, val to: Int)

    private val WARES = listOf(
        Ware("Heft", "Hefte", 8, 20), Ware("Semmel", "Semmeln", 4, 9), Ware("Riegel", "Riegel", 6, 15),
        Ware("Saft", "Säfte", 12, 25), Ware("Joghurt", "Joghurts", 6, 13), Ware("Kinokarte", "Kinokarten", 70, 110),
    )

    private fun everyday(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun money(cents: Int) = nb("${euros(cents)} €")
        return when (level) {
            1 -> {
                val ware = WARES.random(r); val one = r.nextInt(ware.from, ware.to + 1) * 10
                val n = r.nextInt(2, 7); val wanted = (2..10).filter { it != n }.random(r)
                Draft(
                    "$n ${ware.many} kosten ${money(n * one)}. Wie viel Euro kosten $wanted ${ware.many}?", euros(wanted * one),
                    "Rechne zuerst den Preis für 1: ${nb("${euros(n * one)} : $n = ${euros(one)}")}. Dann mal $wanted.",
                    "$wanted ${ware.many}: ${nb("$wanted · ${euros(one)} = ${euros(wanted * one)} €")}",
                ).by("1 ${ware.one}: ${euros(n * one)} : $n = ${euros(one)} €", "$wanted ${ware.many}: $wanted · ${euros(one)} = ${euros(wanted * one)} €")
            }
            2 -> {
                val ware = WARES.random(r)
                // Mehr Stück kosten zusammen immer mehr, sonst sieht man die Antwort ohne Rechnen.
                val (a, b) = generateSequence { List(2) { r.nextInt(2, 11) to r.nextInt(ware.from, ware.to + 1) * 10 } }
                    .first { (a, b) -> a.first != b.first && a.second != b.second && (a.first > b.first) == (a.first * a.second > b.first * b.second) && a.first * a.second != b.first * b.second }
                val best = if (a.second < b.second) "Angebot A" else "Angebot B"
                val (low, high) = listOf(a.second, b.second).sorted()
                fun offer(o: Pair<Int, Int>) = "${o.first} ${ware.many} um ${money(o.first * o.second)}"
                Draft(
                    "A: ${offer(a)}\nB: ${offer(b)}\nWo ist ${nb("1 ${ware.one}")} billiger?", best,
                    "Rechne bei beiden den Preis für 1 aus: ${nb("${euros(a.first * a.second)} : ${a.first}")} und ${nb("${euros(b.first * b.second)} : ${b.first}")}.",
                    "$best: 1 ${ware.one} um ${money(low)} statt ${money(high)}", listOf("Angebot A", "Angebot B"),
                ).by("A: ${euros(a.first * a.second)} : ${a.first} = ${euros(a.second)} € für 1 ${ware.one}", "B: ${euros(b.first * b.second)} : ${b.first} = ${euros(b.second)} € für 1 ${ware.one}", "${euros(low)} € ist weniger, also $best")
            }
            3 -> {
                val (unit, food, step) = listOf(Triple("g", "Mehl", 25), Triple("g", "Nudeln", 25), Triple("g", "Reis", 20), Triple("g", "Käse", 10), Triple("g", "Zucker", 10), Triple("ml", "Milch", 25)).random(r)
                val each = step * r.nextInt(2, 7); val people = listOf(2, 3, 4, 6).random(r); val wanted = (1..10).filter { it != people }.random(r)
                Draft(
                    "Ein Rezept für $people Personen braucht ${nb("${people * each} $unit")} $food. Wie viel $unit brauchst du für $wanted ${if (wanted == 1) "Person" else "Personen"}?", "${wanted * each}",
                    "Rechne zuerst für 1 Person: ${nb("${people * each} : $people = $each")}." + if (wanted > 1) " Dann mal $wanted." else "",
                    "$food für $wanted: ${nb("$wanted · $each = ${wanted * each} $unit")}",
                ).by(if (wanted == 1) "Das Rezept ist für $people, du brauchst es für 1" else "1 Person: ${people * each} : $people = $each $unit", if (wanted == 1) "${people * each} : $people = $each $unit" else "$wanted Personen: $wanted · $each = ${wanted * each} $unit")
            }
            4 -> {
                val thing = listOf("Eine Jacke", "Ein Spiel", "Ein Rucksack", "Eine Hose", "Ein Ball", "Eine Tasche").random(r)
                val p = listOf(10, 20, 25, 30, 40, 50).random(r); val price = whole(p, r, max = 120); val off = price * p / 100
                if (r.nextBoolean()) {
                    val rest = r.nextInt(1, 21); val have = price - off + rest
                    Draft(
                        "$thing kostet ${nb("$price €")}. Es gibt ${pct(p)} Rabatt. Du hast ${nb("$have €")}. Wie viel Euro bleiben dir übrig?", "$rest",
                        "Rechne zuerst den neuen Preis aus: ${pct(p)} von $price sind $off, also ${nb("$price − $off")}.",
                        "Neuer Preis ${price - off} €, es bleiben ${nb("$have − ${price - off} = $rest €")}",
                    ).by("Rabatt: ${percentOf(p, price, "")[0]}", percentOf(p, price, " €")[1], "Neuer Preis: $price − $off = ${price - off} €", "Es bleiben $have − ${price - off} = $rest €")
                } else Draft(
                    "$thing hat ${nb("$price €")} gekostet. Jetzt sind es ${nb("${price - off} €")}. Wie viel Prozent Rabatt sind das?", "$p",
                    "Du sparst ${nb("$price − ${price - off} = $off €")}. Teile das durch den alten Preis und rechne mal 100.",
                    "${nb("$off : $price")} = ${pct(p)} Rabatt",
                ).by("Gespart: $price − ${price - off} = $off €", "Durch den alten Preis: $off : $price = ${show(BigDecimal.valueOf(p.toLong(), 2))}", "Mal 100: ${show(BigDecimal.valueOf(p.toLong(), 2))} · 100 = $p %")
            }
            5 -> {
                val base = r.nextInt(3, 13); val perGb = r.nextInt(1, 4); val gb = r.nextInt(2, 11); val cost = base + perGb * gb
                val plan = "${nb("$base €")} im Monat und ${nb("$perGb €")} pro GB"
                val sum = nb("$base + $gb · $perGb")
                when (r.nextInt(4)) {
                    0 -> Draft(
                        "Dein Tarif kostet $plan. Du brauchst ${nb("$gb GB")}. Wie viel Euro zahlst du im Monat?", "$cost",
                        "Rechne zuerst die GB: ${nb("$gb · $perGb = ${gb * perGb}")}. Dann kommen die ${nb("$base €")} dazu.", "$sum = ${nb("$cost €")}",
                    ).by("Für die GB: $gb · $perGb = ${gb * perGb} €", "Mit dem Grundpreis: $base + ${gb * perGb} = $cost €")
                    1 -> {
                        val new = r.nextInt(6, 20); val old = new + r.nextInt(2, 11)
                        Draft(
                            "Dein Tarif kostet ${nb("$old €")} im Monat, ein neuer nur ${nb("$new €")}. Wie viel Euro sparst du in einem Jahr?", "${(old - new) * 12}",
                            "Im Monat sparst du ${nb("$old − $new = ${old - new} €")}. Ein Jahr hat zwölf Monate.", "Im Jahr: ${nb("12 · ${old - new} = ${(old - new) * 12} €")}",
                        ).by("In einem Monat: $old − $new = ${old - new} €", "In 12 Monaten: 12 · ${old - new} = ${(old - new) * 12} €")
                    }
                    else -> {
                        val flat = cost + listOf(-4, -3, -2, -1, 1, 2, 3, 4).filter { cost + it > base }.random(r)
                        val best = if (cost < flat) "Tarif A" else "Tarif B"
                        Draft(
                            "Tarif A: $plan\nTarif B: ${nb("$flat €")} im Monat, alles dabei\nDu brauchst ${nb("$gb GB")}. Was ist billiger?", best,
                            "Rechne aus, was Tarif A kostet: $sum.", "$best: A kostet $cost €, B kostet $flat €", listOf("Tarif A", "Tarif B"),
                        ).by("Bei A für die GB: $gb · $perGb = ${gb * perGb} €", "A kostet $base + ${gb * perGb} = $cost €, B kostet $flat €", "${minOf(cost, flat)} € ist weniger, also $best")
                    }
                }
            }
            else -> if (r.nextBoolean()) {
                val thing = listOf("Ein Skateboard", "Ein Spiel", "Ein Ball", "Eine Uhr", "Ein Rucksack", "Eine Jacke").random(r)
                val weekly = r.nextInt(3, 16); val weeks = r.nextInt(3, 13); val have = r.nextInt(2, 13) * 5; val price = have + weekly * weeks
                Draft(
                    "$thing kostet ${nb("$price €")}. Du hast schon ${nb("$have €")} und sparst jede Woche ${nb("$weekly €")}. Nach wie vielen Wochen reicht es?", "$weeks",
                    "Dir fehlen noch ${nb("$price − $have = ${price - have} €")}. Teile das durch $weekly.", "${nb("${price - have} : $weekly = $weeks")} Wochen",
                ).by("Es fehlen noch $price − $have = ${price - have} €", "${price - have} : $weekly = $weeks Wochen")
            } else {
                val (by, speed) = listOf("dem Rad" to 10, "dem Rad" to 12, "dem Rad" to 15, "dem Rad" to 20, "dem E-Scooter" to 20, "dem Bus" to 30).random(r)
                val each = 60 / speed; val km = (2..speed * 3 / 2).filter { it != speed }.random(r)
                Draft(
                    "Mit $by kommst du in ${nb("1 Stunde")} ${nb("$speed km")} weit. Wie viele Minuten brauchst du für ${nb("$km km")}?", "${km * each}",
                    "Eine Stunde hat 60 Minuten. Für ${nb("1 km")} brauchst du ${nb("60 : $speed = $each")} Minuten.", "$km km: ${nb("$km · $each = ${km * each}")} Minuten",
                ).by("Für 1 km: 60 : $speed = $each Minuten", "Für $km km: $km · $each = ${km * each} Minuten")
            }
        }
    }

    private fun volume(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        return when (level) {
            1 -> {
                val w = r.nextInt(2, 6); val d = r.nextInt(2, 4); val h = r.nextInt(1, 5)
                Draft(
                    "Aus wie vielen kleinen Würfeln besteht der Quader?", "${w * d * h}", "Eine Schicht hat ${nb("$w · $d")} Würfel. Es gibt $h ${if (h == 1) "Schicht" else "Schichten"}.",
                    nb("$w · $d · $h = ${w * d * h}"), picture = Picture.Cuboid(w, d, h, cubes = true),
                ).by("Eine Schicht: $w · $d = ${w * d} Würfel", "$h ${if (h == 1) "Schicht" else "Schichten"}: $h · ${w * d} = ${w * d * h}")
            }
            2 -> {
                val w = r.nextInt(3, 11); val d = r.nextInt(2, 6); val h = r.nextInt(2, 7)
                Draft(
                    "Volumen in cm³?", "${w * d * h}", "Rechne Länge mal Breite mal Höhe.",
                    nb("$w · $d · $h = ${w * d * h}") + nb(" cm³"), picture = Picture.Cuboid(w, d, h),
                ).by("Länge mal Breite: $w · $d = ${w * d}", "Mal Höhe: ${w * d} · $h = ${w * d * h} cm³")
            }
            3 -> {
                val a = r.nextInt(2, 11)
                if (r.nextBoolean()) Draft(
                    "Ein Würfel hat $a\u00A0cm lange Kanten. Wie viele cm³ hat er?", "${a * a * a}", "Alle Kanten sind gleich lang. Rechne ${nb("$a · $a · $a")}.",
                    nb("$a · $a · $a = ${a * a * a} cm³"),
                ).by("$a · $a = ${a * a}", "${a * a} · $a = ${a * a * a} cm³") else Draft(
                    "Ein Würfel hat $a\u00A0cm lange Kanten. Oberfläche in cm²?", "${6 * a * a}", "Der Würfel hat 6 gleiche Flächen. Eine hat ${nb("$a · $a")} cm².",
                    nb("6 · $a · $a = ${6 * a * a} cm²"),
                ).by("Eine Fläche: $a · $a = ${a * a} cm²", "Alle 6 Flächen: 6 · ${a * a} = ${6 * a * a} cm²")
            }
            4 -> {
                val w = r.nextInt(3, 9); val d = r.nextInt(2, 5); val h = r.nextInt(2, 7); val v = 2 * (w * d + w * h + d * h)
                Draft(
                    "Oberfläche in cm²?", "$v", "Je zwei Flächen sind gleich: ${nb("$w · $d")}, ${nb("$w · $h")} und ${nb("$d · $h")}.",
                    nb("2 · (${w * d} + ${w * h} + ${d * h}) = $v cm²"), picture = Picture.Cuboid(w, d, h),
                ).by("Drei Flächen: $w · $d = ${w * d}, $w · $h = ${w * h}, $d · $h = ${d * h}", "${w * d} + ${w * h} + ${d * h} = ${w * d + w * h + d * h}", "Jede gibt es zweimal: 2 · ${w * d + w * h + d * h} = $v cm²")
            }
            5 -> {
                val (big, small, factor) = listOf(
                    Triple("dm³", "cm³", 1000), Triple("m³", "dm³", 1000), Triple("l", "cm³", 1000), Triple("l", "ml", 1000), Triple("m³", "l", 1000), Triple("l", "dm³", 1), Triple("cm³", "ml", 1),
                ).random(r)
                val n = r.nextInt(2, 40)
                val down = factor == 1 || r.nextBoolean()
                val tip = "1\u00A0$big hat ${if (factor == 1) "genau 1" else "$factor"}\u00A0$small."
                if (down) Draft(nb("$n $big = ? $small"), "${n * factor}", tip, nb("$n $big = ${n * factor} $small")).by(tip.removeSuffix("."), "$n · $factor = ${n * factor} $small")
                else Draft(nb("${n * factor} $small = ? $big"), "$n", tip, nb("${n * factor} $small = $n $big")).by(tip.removeSuffix("."), "${n * factor} : $factor = $n $big")
            }
            else -> if (r.nextBoolean()) {
                val w = r.nextInt(4, 13); val d = r.nextInt(3, 7); val h = r.nextInt(3, 7)
                Draft(
                    "Ein Aquarium ist $w\u00A0dm lang, $d\u00A0dm breit und $h\u00A0dm hoch. Wie viele Liter passen hinein?", "${w * d * h}",
                    "1\u00A0dm³ ist 1\u00A0Liter. Rechne Länge mal Breite mal Höhe.", nb("$w · $d · $h = ${w * d * h}") + nb(" l"),
                ).by("Länge mal Breite: $w · $d = ${w * d}", "Mal Höhe: ${w * d} · $h = ${w * d * h} dm³", "1 dm³ ist 1 Liter, also ${w * d * h} l")
            } else {
                val w = r.nextInt(5, 13); val d = r.nextInt(3, 7); val h = r.nextInt(2, 8)
                Draft(
                    "Eine Schachtel hat ${w * d * h}\u00A0cm³. Sie ist $w\u00A0cm lang und $d\u00A0cm breit. Wie viele cm ist sie hoch?", "$h",
                    "Rechne zuerst ${nb("$w · $d")}. Teile dann das Volumen dadurch.", nb("${w * d * h} : (${w} · $d) = ${w * d * h} : ${w * d}") + nb(" = $h cm"),
                ).by("Länge mal Breite: $w · $d = ${w * d}", "${w * d * h} : ${w * d} = $h cm")
            }
        }
    }

    private fun powers(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun high(e: Int) = "$e".map { "⁰¹²³⁴⁵⁶⁷⁸⁹"[it - '0'] }.joinToString("")
        fun pow(b: Int, e: Int): Int = (1..e).fold(1) { v, _ -> v * b }
        fun product(b: String, e: Int) = List(e) { b }.joinToString(" · ")
        return when (level) {
            1 -> {
                val b = r.nextInt(2, 11); val e = (2..6).filter { pow(b, it) <= if (b == 10) 100_000 else 260 }.random(r)
                Draft("$b${high(e)} = ?", "${pow(b, e)}", "Nimm die $b genau $e-mal: ${nb(product("$b", e))}.", nb("$b${high(e)} = ${product("$b", e)}") + nb(" = ${pow(b, e)}")).by("$b${high(e)} = ${product("$b", e)}", "${(2..e).joinToString(", ") { "${pow(b, it - 1)} · $b = ${pow(b, it)}" }}")
            }
            2 -> {
                val (b, e) = generateSequence { r.nextInt(2, 10) to r.nextInt(2, 6) }
                    .first { (b, e) -> b != e && pow(b, e) != pow(e, b) && pow(b, e) != b * e }
                Draft(
                    nb(product("$b", e)) + " = ?", "$b${high(e)}", "Unten steht die Zahl, die mal genommen wird. Oben steht, wie oft sie vorkommt.",
                    nb("${product("$b", e)} = $b${high(e)}"), listOf("$b${high(e)}", "$e${high(b)}", nb("$b · $e")).shuffled(r),
                )
            }
            3 -> {
                val a = r.nextInt(2, 10); val e = r.nextInt(2, 6)
                Draft("$a · 10${high(e)} = ?", "${a * pow(10, e)}", "10${high(e)} ist eine 1 mit $e Nullen.", nb("$a · 10${high(e)} = $a · ${pow(10, e)}") + nb(" = ${a * pow(10, e)}")).by("10${high(e)} = ${pow(10, e)}, eine 1 mit $e Nullen", "$a · ${pow(10, e)} = ${a * pow(10, e)}")
            }
            4 -> {
                val (b, e) = generateSequence { r.nextInt(2, 7) to r.nextInt(2, 5) }.first { (b, e) -> pow(b, e) <= 130 && pow(b, e) != b * e }
                val v = pow(b, e); val even = e % 2 == 0
                val right = if (even) "$v" else "−$v"
                Draft(
                    "(−$b)${high(e)} = ?", right, "Zähl die Minus: Es sind $e. Bei einer geraden Anzahl wird es plus, bei einer ungeraden minus.",
                    nb("(−$b)${high(e)} = ${product("(−$b)", e)}") + nb(" = $right"), listOf(right, if (even) "−$v" else "$v", "−${b * e}").shuffled(r),
                ).by("Ohne Minus: ${product("$b", e)} = $v", "Es sind $e Minus, das ist eine ${if (even) "gerade" else "ungerade"} Anzahl", "Das Ergebnis ist ${if (even) "positiv" else "negativ"}: $right")
            }
            5 -> {
                val b = r.nextInt(2, 10); val times = r.nextBoolean()
                val y = r.nextInt(2, 5); val x = if (times) r.nextInt(2, 6) else y + r.nextInt(2, 5)
                val right = if (times) x + y else x - y
                // Typische Fehler: Hochzahlen mal nehmen, beim Teilen plus rechnen oder die Hochzahl um 1 verfehlen.
                val wrong = listOf(if (times) x * y else x + y, right + 1, right - 1).filter { it != right }.distinct().take(2)
                Draft(
                    "$b${high(x)} ${if (times) "·" else ":"} $b${high(y)} = ?", "$b${high(right)}",
                    if (times) "Die Basis bleibt gleich. Rechne die Hochzahlen plus." else "Die Basis bleibt gleich. Rechne die Hochzahlen minus.",
                    nb("$b${high(x)} ${if (times) "·" else ":"} $b${high(y)} = $b${high(right)}") + ", denn " + nb("$x ${if (times) "+" else "−"} $y = $right"),
                    (wrong + right).shuffled(r).map { "$b${high(it)}" },
                ).by("Die Basis $b bleibt gleich", "${if (times) "Bei mal die Hochzahlen plus" else "Bei geteilt die Hochzahlen minus"}: $x ${if (times) "+" else "−"} $y = $right", "Also $b${high(right)}")
            }
            else -> {
                val a = r.nextInt(1, 10); val c = r.nextInt(1, 10); val e = r.nextInt(3, 7)
                val n = (10 * a + c) * pow(10, e - 1)
                fun short(k: Int) = nb("$a,$c · 10${high(k)}")
                Draft(
                    "Wie schreibt man $n kurz?", short(e), "Setz das Komma nach der ersten Ziffer. Zähl, um wie viele Stellen es gerutscht ist.",
                    nb("$n = ") + short(e), listOf(e - 1, e, e + 1).map { short(it) },
                ).by("Komma nach der ersten Ziffer: $a,$c", "Bis $n sind es $e Stellen", "Also ${short(e)}")
            }
        }
    }

    private fun divisibility(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)
        /** Zwei verschiedene Zahlen mit einem gemeinsamen Teiler größer als 1. */
        fun withDivisor(): Pair<Int, Int> {
            val g = r.nextInt(2, 10); val x = r.nextInt(1, 7)
            val y = (1..6).filter { it != x && gcd(it, x) == 1 }.random(r)
            return g * x to g * y
        }
        /** Zwei verschiedene Zahlen, deren kleinstes gemeinsames Vielfaches höchstens 60 ist. */
        fun withMultiple(): Pair<Int, Int> {
            val a = r.nextInt(3, 13)
            return a to (3..12).filter { it != a && a * it / gcd(a, it) <= 60 }.random(r)
        }
        val yesNo = listOf("Ja", "Nein")
        fun divided(n: Int, d: Int) = "$n : $d = ${n / d}" + if (n % d == 0) "" else " Rest ${n % d}"
        fun divisors(n: Int) = (1..n).filter { n % it == 0 }.joinToString(", ")
        fun gcdSteps(a: Int, b: Int) = arrayOf("Teiler von $a: ${divisors(a)}", "Teiler von $b: ${divisors(b)}", "Der größte gemeinsame ist ${gcd(a, b)}")
        fun lcmSteps(a: Int, b: Int): Array<String> {
            val m = a * b / gcd(a, b); val big = maxOf(a, b)
            return arrayOf("Die Reihe von $big: ${(1..m / big).joinToString(", ") { "${it * big}" }}", "Zuerst durch ${minOf(a, b)} teilbar ist $m")
        }
        return when (level) {
            1 -> {
                val d = listOf(2, 3, 4, 5, 9, 10).random(r); val yes = r.nextBoolean()
                val n = generateSequence { r.nextInt(30, 1000) }.first { (it % d == 0) == yes }
                val tip = when (d) {
                    2 -> "Schau auf die letzte Ziffer. Ist sie gerade?"
                    5 -> "Schau auf die letzte Ziffer. Ist sie 0 oder 5?"
                    10 -> "Schau auf die letzte Ziffer. Ist sie 0?"
                    4 -> "Schau nur auf die letzten zwei Ziffern. Sind sie durch 4 teilbar?"
                    else -> "Rechne die Ziffernsumme: ${nb("$n".toList().joinToString(" + "))}. Ist sie durch $d teilbar?"
                }
                val so = if (yes) "also Ja" else "also Nein"
                val sum = "$n".sumOf { it - '0' }
                val rule = when (d) {
                    2 -> listOf("Die letzte Ziffer ist ${n % 10}", "Sie ist ${if (yes) "gerade" else "ungerade"}, $so")
                    5 -> listOf("Die letzte Ziffer ist ${n % 10}", "Sie ist ${if (yes) "" else "nicht "}0 oder 5, $so")
                    10 -> listOf("Die letzte Ziffer ist ${n % 10}", "Sie ist ${if (yes) "" else "nicht "}0, $so")
                    4 -> listOf("Die letzten zwei Ziffern: ${"$n".takeLast(2)}", "${divided(n % 100, 4)}, $so")
                    else -> listOf("Ziffernsumme: ${"$n".toList().joinToString(" + ")} = $sum", "${divided(sum, d)}, $so")
                }
                Draft("Ist $n durch $d teilbar?", if (yes) "Ja" else "Nein", tip, (if (yes) "Ja, " else "Nein, ") + nb("$n : $d = ${n / d}") + if (yes) "" else nb(" Rest ${n % d}"), yesNo).by(*rule.toTypedArray())
            }
            2 -> {
                val n = listOf(12, 16, 18, 20, 24, 27, 28, 30, 32, 35, 36, 40, 42, 45, 48, 50, 54, 56, 60, 63, 64, 72).random(r)
                val right = (2..minOf(12, n - 1)).filter { n % it == 0 }.random(r)
                val wrong = (2..12).filter { n % it != 0 }.shuffled(r).take(2)
                Draft(
                    "Welche Zahl ist ein Teiler von $n?", "$right", "Teile $n durch jede Zahl. Bei einem Teiler bleibt kein Rest.",
                    "$right, denn " + nb("$n : $right = ${n / right}"), (wrong + right).sorted().map { "$it" },
                ).by(divided(n, wrong[0]), divided(n, wrong[1]), "${divided(n, right)}, ohne Rest: $right ist ein Teiler")
            }
            3 -> {
                val primes = (2..60).filter { n -> (2 until n).none { n % it == 0 } }
                val yes = r.nextBoolean()
                // Bei „Nein“ öfter ungerade Zahlen, sonst wäre es zu leicht.
                val n = if (yes) primes.random(r) else (4..60).filter { it !in primes && (it % 2 == 1 || it % 6 == 4) }.random(r)
                val d = (2..n).first { n % it == 0 }
                val small = primes.filter { it * it <= n }.let { if (it.isEmpty()) "Zwischen 1 und $n gibt es keinen Teiler" else "Bei der Teilung durch ${it.joinToString(", ")} bleibt immer ein Rest" }
                Draft(
                    "Ist $n eine Primzahl?", if (yes) "Ja" else "Nein", "Eine Primzahl ist nur durch 1 und sich selbst teilbar. Probier 2, 3, 5 und 7.",
                    if (yes) "Ja, $n ist nur durch 1 und $n teilbar" else "Nein, " + nb("$n = $d · ${n / d}"), yesNo,
                ).by(*(if (!yes) arrayOf("$n : $d = ${n / d}, ohne Rest", "$n hat also noch andere Teiler als 1 und $n: Nein") else arrayOf(small, "$n ist nur durch 1 und $n teilbar, also Ja")))
            }
            4 -> {
                val (a, b) = withDivisor(); val g = gcd(a, b)
                Draft(
                    "Wie groß ist der ggT von $a und\u00A0$b?", "$g", "Schreib alle Teiler von ${minOf(a, b)} auf. Welcher ist der größte, der auch ${maxOf(a, b)} teilt?",
                    "$g, denn " + nb("$a : $g = ${a / g}") + " und " + nb("$b : $g = ${b / g}"),
                ).by(*gcdSteps(a, b))
            }
            5 -> {
                val (a, b) = withMultiple(); val m = a * b / gcd(a, b); val big = maxOf(a, b)
                Draft(
                    "Wie groß ist das kgV von $a und\u00A0$b?", "$m", "Geh die Reihe von $big durch: $big, ${2 * big}, ${3 * big} … Welche Zahl ist zuerst durch ${minOf(a, b)} teilbar?",
                    "$m, denn " + nb("$m : $a = ${m / a}") + " und " + nb("$m : $b = ${m / b}"),
                ).by(*lcmSteps(a, b))
            }
            else -> if (r.nextBoolean()) {
                val (a, b) = withMultiple(); val m = a * b / gcd(a, b)
                Draft(
                    "Bus\u00A0A fährt alle $a\u00A0min, Bus\u00A0B alle $b\u00A0min. Jetzt fahren beide. Nach wie vielen Minuten wieder beide?", "$m",
                    "Gesucht ist das kgV von $a und $b.", "$m, das kgV von $a und $b",
                ).by("Gesucht ist das kleinste gemeinsame Vielfache", *lcmSteps(a, b))
            } else {
                val (a, b) = withDivisor(); val g = gcd(a, b)
                Draft(
                    "Aus $a roten und $b blauen Perlen machst du gleiche Ketten. Nichts bleibt übrig. Wie viele höchstens?", "$g",
                    "Gesucht ist der ggT von $a und $b.", "$g, der ggT von $a und $b",
                ).by("Gesucht ist der größte gemeinsame Teiler", *gcdSteps(a, b))
            }
        }
    }

    private fun data(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun list(n: List<Int>) = n.dropLast(1).joinToString(", ") + " und\u00A0${n.last()}"
        return when (level) {
            1 -> {
                val size = r.nextInt(3, 5); val mean = r.nextInt(4, 13)
                // Immer paarweise verschieben, dann bleibt der Mittelwert eine ganze Zahl.
                val n = MutableList(size) { mean }
                for (i in 1 until size) { val d = r.nextInt(1, 4); if (n[0] - d < 1 || r.nextBoolean()) { n[0] += d; n[i] -= d } else { n[0] -= d; n[i] += d } }
                if (n.distinct().size == 1) { n[0] += 1; n[1] -= 1 }
                n.shuffle(r)
                Draft(
                    "Wie groß ist der Mittelwert von ${list(n)}?", "$mean", "Zähl alle Zahlen zusammen. Teile dann durch $size, denn es sind $size Zahlen.",
                    nb("(${n.joinToString(" + ")}) : $size = ${n.sum()} : $size") + nb(" = $mean"),
                ).by("${n.joinToString(" + ")} = ${n.sum()}", "Es sind $size Zahlen: ${n.sum()} : $size = $mean")
            }
            2 -> {
                val sorted = (1..20).shuffled(r).take(5).sorted()
                val n = generateSequence { sorted.shuffled(r) }.first { it != sorted }
                Draft(
                    "Wie groß ist der Median von ${list(n)}?", "${sorted[2]}", "Ordne die Zahlen zuerst nach der Größe. Der Median steht in der Mitte.",
                    "${sorted[2]}, die Mitte von " + nb(sorted.joinToString(", ")),
                ).by("Der Größe nach: ${sorted.joinToString(", ")}", "In der Mitte steht ${sorted[2]}")
            }
            3 -> {
                val n = (1..40).shuffled(r).take(4)
                Draft(
                    "Wie groß ist die Spannweite von ${list(n)}?", "${n.max() - n.min()}", "Such die größte und die kleinste Zahl. Rechne größte minus kleinste.",
                    nb("${n.max()} − ${n.min()} = ${n.max() - n.min()}"),
                ).by("Größte Zahl: ${n.max()}, kleinste Zahl: ${n.min()}", "${n.max()} − ${n.min()} = ${n.max() - n.min()}")
            }
            4 -> {
                val k = r.nextInt(1, 7)
                val (what, hits) = when (r.nextInt(5)) {
                    0 -> "eine gerade Zahl" to listOf(2, 4, 6)
                    1 -> "eine ungerade Zahl" to listOf(1, 3, 5)
                    2 -> r.nextInt(2, 7).let { "eine Zahl kleiner als $it" to (1 until it).toList() }
                    3 -> r.nextInt(1, 6).let { "eine Zahl größer als $it" to (it + 1..6).toList() }
                    else -> "eine $k" to listOf(k)
                }
                val h = hits.size
                val others = (1..5).filter { it != h }.shuffled(r).take(2)
                Draft(
                    "Wie wahrscheinlich würfelst du $what?", "$h/6", "Der Würfel hat 6 Zahlen. Wie viele davon passen?",
                    "$h/6, es ${if (h == 1) "passt" else "passen"} ${hits.joinToString(", ")}", (others + h).sorted().map { "$it/6" },
                ).by("Der Würfel hat 6 Zahlen. Die 6 kommt nach unten", "Es ${if (h == 1) "passt ${hits[0]}. Das ist 1 Zahl" else "passen ${hits.joinToString(", ")}. Das sind $h Zahlen"}", "Die $h kommt nach oben: $h/6")
            }
            5 -> {
                val a = r.nextInt(2, 9); val b = (2..8).filter { it != a }.random(r); val colored = r.nextBoolean()
                val hit = if (colored) a else b; val miss = if (colored) b else a; val all = a + b
                Draft(
                    "Wie wahrscheinlich ziehst du eine ${if (colored) "farbige" else "helle"} Kugel?", "$hit/$all", "Unten stehen alle Kugeln, oben nur die ${if (colored) "farbigen" else "hellen"}.",
                    "$hit/$all, denn $hit von $all Kugeln sind ${if (colored) "farbig" else "hell"}", listOf("$hit/$all", "$miss/$all", "$hit/$miss").shuffled(r), Picture.Balls(a, b),
                ).by("Alle Kugeln: $a + $b = $all. Die $all kommt nach unten", "$hit davon sind ${if (colored) "farbig" else "hell"}. Die $hit kommt nach oben: $hit/$all")
            }
            else -> {
                val whole = listOf(4, 5, 10, 20, 25, 50).random(r); val part = r.nextInt(1, whole)
                val c = listOf("blau", "rot", "gelb", "grün").random(r)
                Draft(
                    "$part von $whole Kugeln ${if (part == 1) "ist" else "sind"} $c. Wie viel Prozent sind das?", "${part * 100 / whole}",
                    "Mach aus $whole die 100: Nimm beide Zahlen mal ${100 / whole}.", nb("$part/$whole = ${part * 100 / whole}/100") + nb(" = ${part * 100 / whole} %"),
                ).by("100 : $whole = ${100 / whole}, also beide Zahlen mal ${100 / whole}", "$part · ${100 / whole} = ${part * 100 / whole}", "${part * 100 / whole}/100 = ${part * 100 / whole} %")
            }
        }
    }

    private fun equations(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        /** Gleichung, darunter „x = ?“. Die Lösung zeigt x und die Probe. */
        fun find(equation: String, x: Int, tip: String, check: String, vararg way: String) =
            Draft(nb(equation) + "\n" + nb("x = ?"), "$x", tip, nb("x = $x") + ", denn " + nb(check)).by(*way, "Probe: $check")
        return when (level) {
            1 -> {
                val x = r.nextInt(3, 21); val a = r.nextInt(2, 16)
                if (r.nextBoolean()) find("x + $a = ${x + a}", x, "Das Gegenteil von plus ist minus. Rechne ${nb("${x + a} − $a")}.", "$x + $a = ${x + a}", "Beide Seiten minus $a", "x = ${x + a} − $a = $x")
                else (x + a).let { find("x − $a = ${it - a}", it, "Das Gegenteil von minus ist plus. Rechne ${nb("${it - a} + $a")}.", "$it − $a = ${it - a}", "Beide Seiten plus $a", "x = ${it - a} + $a = $it") }
            }
            2 -> {
                val x = r.nextInt(2, 13); val a = r.nextInt(2, 10)
                if (r.nextInt(3) > 0) find("${a}x = ${a * x}", x, "${a}x heißt ${nb("$a mal x")}. Rechne ${nb("${a * x} : $a")}.", "$a · $x = ${a * x}", "Beide Seiten durch $a", "x = ${a * x} : $a = $x")
                else find("x : $a = $x", a * x, "Das Gegenteil von geteilt ist mal. Rechne ${nb("$x · $a")}.", "${a * x} : $a = $x", "Beide Seiten mal $a", "x = $x · $a = ${a * x}")
            }
            3 -> {
                val x = r.nextInt(2, 11); val a = r.nextInt(2, 8); val plus = r.nextBoolean()
                val b = if (plus) r.nextInt(1, 16) else r.nextInt(1, minOf(a * x, 16))
                val s = if (plus) "+" else "−"; val back = if (plus) "−" else "+"; val e = if (plus) a * x + b else a * x - b
                find("${a}x $s $b = $e", x, "Rechne zuerst ${nb("$e $back $b")}. Teile dann durch $a.", "$a · $x $s $b = $e", "${if (plus) "Beide Seiten minus $b" else "Beide Seiten plus $b"}: ${a}x = ${a * x}", "Beide Seiten durch $a: x = $x")
            }
            4 -> {
                val a = r.nextInt(3, 10); val b = r.nextInt(2, 10)
                when (r.nextInt(3)) {
                    0 -> Draft(
                        nb("${a}x + ${b}x = ?"), "${a + b}x", "Stell dir x als Apfel vor: $a Äpfel und $b Äpfel.",
                        nb("${a}x + ${b}x = ${a + b}x"), listOf("${a + b}x", "${a * b}x", "${a + b}x²").shuffled(r),
                    ).by("$a + $b = ${a + b}", "Das x bleibt, wie es ist: ${a + b}x")
                    1 -> (a + b).let {
                        Draft(
                            nb("${it}x − ${b}x = ?"), "${a}x", "Stell dir x als Apfel vor: $it Äpfel, $b davon kommen weg.",
                            nb("${it}x − ${b}x = ${a}x"), listOf("${a}x", "$a", "${it + b}x").shuffled(r),
                        ).by("$it − $b = $a", "Das x bleibt, wie es ist: ${a}x")
                    }
                    else -> {
                        val n = r.nextInt(2, 10)
                        Draft(
                            nb("${a}x + $n + ${b}x = ?"), nb("${a + b}x + $n"), "Zähl nur die x zusammen. Die Zahl ohne x bleibt allein.",
                            nb("${a}x + $n + ${b}x = ${a + b}x + $n"), listOf(nb("${a + b}x + $n"), "${a + b + n}x", nb("${a}x + ${b + n}")).shuffled(r),
                        ).by("Nur die x zusammenzählen: $a + $b = ${a + b}, also ${a + b}x", "Die $n hat kein x und bleibt allein: ${a + b}x + $n")
                    }
                }
            }
            5 -> {
                val x = r.nextInt(2, 11); val b = r.nextInt(2, 6); val d = r.nextInt(2, 6); val a = b + d
                if (r.nextBoolean()) find("${a}x = ${b}x + ${d * x}", x, "Nimm auf beiden Seiten ${b}x weg. Dann bleibt ${nb("${d}x = ${d * x}")}.", "$a · $x = $b · $x + ${d * x}", "Beide Seiten minus ${b}x: ${d}x = ${d * x}", "Beide Seiten durch $d: x = $x")
                else find("${a}x − ${d * x} = ${b}x", x, "Nimm auf beiden Seiten ${b}x weg. Dann muss ${nb("${d}x = ${d * x}")} sein.", "$a · $x − ${d * x} = $b · $x", "Beide Seiten minus ${b}x: ${d}x − ${d * x} = 0", "Beide Seiten plus ${d * x}: ${d}x = ${d * x}", "Beide Seiten durch $d: x = $x")
            }
            else -> {
                val x = r.nextInt(3, 13); val b = r.nextInt(2, 13)
                fun riddle(text: String, x: Int, tip: String, check: String, vararg way: String) = Draft("$text Wie heißt sie?", "$x", tip, "$x, denn " + nb(check)).by(*way, "Probe: $check")
                when (r.nextInt(4)) {
                    0 -> riddle("Die Hälfte einer Zahl ist $x.", 2 * x, "Die Hälfte ist $x. Nimm das mal 2.", "${2 * x} : 2 = $x", "Als Gleichung: x : 2 = $x", "Beide Seiten mal 2: x = ${2 * x}")
                    1 -> riddle("Das Doppelte einer Zahl plus $b ergibt ${2 * x + b}.", x, "Schreib ${nb("2x + $b = ${2 * x + b}")}. Rechne zuerst ${nb("${2 * x + b} − $b")}.", "2 · $x + $b = ${2 * x + b}", "Als Gleichung: 2x + $b = ${2 * x + b}", "Beide Seiten minus $b: 2x = ${2 * x}", "Beide Seiten durch 2: x = $x")
                    2 -> riddle("Eine Zahl minus $b ergibt $x.", x + b, "Schreib ${nb("x − $b = $x")}. Rechne ${nb("$x + $b")}.", "${x + b} − $b = $x", "Als Gleichung: x − $b = $x", "Beide Seiten plus $b: x = ${x + b}")
                    else -> {
                        val a = r.nextInt(3, 7)
                        riddle("Eine Zahl mal $a plus $b ergibt ${a * x + b}.", x, "Schreib ${nb("${a}x + $b = ${a * x + b}")}. Rechne zuerst ${nb("${a * x + b} − $b")}.", "$a · $x + $b = ${a * x + b}", "Als Gleichung: ${a}x + $b = ${a * x + b}", "Beide Seiten minus $b: ${a}x = ${a * x}", "Beide Seiten durch $a: x = $x")
                    }
                }
            }
        }
    }

    private fun angles(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun kind(d: Int) = when { d < 90 -> "spitz"; d == 90 -> "recht"; d < 180 -> "stumpf"; else -> "gestreckt" }
        fun why(d: Int) = when (kind(d)) {
            "spitz" -> "kleiner als 90°"; "recht" -> "genau 90°"; "stumpf" -> "größer als 90°, aber kleiner als 180°"; else -> "genau 180°, eine gerade Linie"
        }
        return when (level) {
            1 -> {
                val d = when (r.nextInt(3)) { 0 -> r.nextInt(5, 15) * 5; 1 -> 90; else -> r.nextInt(22, 32) * 5 }.let { if (it in 71..89) 70 else it }
                Draft(
                    "Welcher Winkel ist das?", kind(d), "Vergleich ihn mit der Ecke von einem Blatt Papier. Die Ecke hat genau 90°.",
                    "${kind(d)}: ${why(d)}", listOf("spitz", "recht", "stumpf"), Picture.Angles(listOf(Picture.Angle(d, r.nextInt(12) * 30))),
                )
            }
            2 -> {
                val d = when (r.nextInt(8)) { 0 -> 90; 1 -> 180; 2, 3, 4 -> r.nextInt(5, 90); else -> r.nextInt(91, 180) }
                val names = listOf("spitz", "recht", "stumpf", "gestreckt")
                val leave = names.filter { it != kind(d) }.random(r)
                Draft(
                    "Ein Winkel hat $d°. Wie heißt er?", kind(d), "Ein rechter Winkel hat genau 90°, ein gestreckter genau 180°.",
                    "$d° ist ${kind(d)}: ${why(d)}", names - leave,
                )
            }
            3 -> {
                val d = r.nextInt(2, 17) * 10
                val others = generateSequence { r.nextInt(1, 18) * 10 }.filter { it != d && kotlin.math.abs(it - d) >= 30 }
                val first = others.first()
                val second = (1..17).map { it * 10 }.filter { kotlin.math.abs(it - d) >= 30 && kotlin.math.abs(it - first) >= 30 }.random(r)
                Draft(
                    "Wie groß ist der Winkel ungefähr?", "$d°",
                    if (d == 90) "Schau auf die Ecke von einem Blatt Papier. Sie hat 90°." else "Ein rechter Winkel hat 90°. Ist dieser Winkel kleiner oder größer?",
                    "$d°, der Winkel ist ${kind(d)}", listOf(d, first, second).sorted().map { "$it°" }, Picture.Angles(listOf(Picture.Angle(d, r.nextInt(12) * 30))),
                )
            }
            4 -> {
                val d = r.nextInt(30, 151)
                Draft(
                    "Wie viel Grad hat β?", "${180 - d}", "Beide Winkel haben zusammen 180°. Rechne ${nb("180 − $d")}.",
                    nb("180° − $d° = ${180 - d}°"), picture = Picture.SideAngles(d, "$d°", "β"),
                ).by("Beide Winkel zusammen haben 180°", "180° − $d° = ${180 - d}°")
            }
            5 -> {
                val a = r.nextInt(8, 15) * 5; val b = r.nextInt(8, 15) * 5; val c = 180 - a - b
                Draft(
                    "Wie viel Grad hat γ?", "$c", "Alle drei Winkel im Dreieck ergeben 180°. Zähl zuerst ${nb("$a + $b")} zusammen.",
                    nb("180° − $a° − $b° = $c°"), picture = Picture.AngleTriangle(a, b, "$a°", "$b°", "γ"),
                ).by("Die zwei bekannten Winkel: $a° + $b° = ${a + b}°", "Alle drei haben 180°: 180° − ${a + b}° = $c°")
            }
            else -> when (r.nextInt(10)) {
                0 -> Draft(
                    "Drei gleich lange Seiten: Wie viel Grad hat γ?", "60", "Alle drei Winkel sind gleich groß. Teile 180 durch 3.",
                    nb("180° : 3 = 60°"), picture = Picture.AngleTriangle(60, 60, "", "", "γ", 3),
                ).by("Alle drei Winkel sind gleich groß und haben zusammen 180°", "180° : 3 = 60°")
                in 1..3 -> {
                    val b = r.nextInt(30, 61)
                    Draft(
                        "Rechtwinkliges Dreieck: Wie viel Grad hat γ?", "${90 - b}", "Der Punkt heißt 90°. Für die anderen zwei bleiben zusammen 90°.",
                        nb("180° − 90° − $b° = ${90 - b}°"), picture = Picture.AngleTriangle(90, b, "", "$b°", "γ"),
                    ).by("Der Punkt heißt 90°: 90° + $b° = ${90 + b}°", "Alle drei haben 180°: 180° − ${90 + b}° = ${90 - b}°")
                }
                in 4..6 -> {
                    val a = r.nextInt(40, 71)
                    Draft(
                        "Zwei gleich lange Seiten: Wie viel Grad hat γ?", "${180 - 2 * a}", "Die zwei Winkel unten sind gleich groß: beide haben $a°.",
                        nb("180° − $a° − $a° = ${180 - 2 * a}°"), picture = Picture.AngleTriangle(a, a, "$a°", "", "γ", 2),
                    ).by("Unten sind beide Winkel gleich: $a° + $a° = ${2 * a}°", "Alle drei haben 180°: 180° − ${2 * a}° = ${180 - 2 * a}°")
                }
                else -> {
                    val a = r.nextInt(40, 71); val c = 180 - 2 * a
                    Draft(
                        "Zwei gleich lange Seiten: Wie viel Grad hat α?", "$a", "Rechne ${nb("180 − $c")}. Teile dann durch 2, denn unten sind beide Winkel gleich.",
                        nb("180° − $c° = ${2 * a}°") + ", " + nb("${2 * a}° : 2 = $a°"), picture = Picture.AngleTriangle(a, a, "α", "", "$c°", 2),
                    ).by("Für beide Winkel unten: 180° − $c° = ${2 * a}°", "Beide sind gleich groß: ${2 * a}° : 2 = $a°")
                }
            }
        }
    }

    private val ROMAN_PARTS = listOf(100 to "C", 90 to "XC", 50 to "L", 40 to "XL", 10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I")

    /** Die Teile einer römischen Zahl von links nach rechts, z. B. 14 = X und IV. */
    private fun romanParts(n: Int): List<Pair<Int, String>> {
        var rest = n
        return ROMAN_PARTS.flatMap { part -> List(rest / part.first) { part }.also { rest %= part.first } }
    }

    fun roman(n: Int): String = romanParts(n).joinToString("") { it.second }

    private fun romans(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun sum(n: Int) = romanParts(n).joinToString(" + ") { "${it.first}" }
        fun because(n: Int) = if (romanParts(n).size > 1) nb("${roman(n)} = ${sum(n)} = $n") else nb("${roman(n)} = $n")
        return when (level) {
            1, 2, 3 -> {
                val n = when (level) { 1 -> r.nextInt(1, 13); 2 -> r.nextInt(1, 40); else -> r.nextInt(40, 101) }
                val pair = romanParts(n).firstOrNull { it.second.length == 2 }
                Draft(
                    "Welche Zahl ist ${roman(n)}?", "$n",
                    if (pair != null) "Schau auf ${pair.second}: Das kleinere Zeichen steht vorne. Zieh es ab, das sind ${pair.first}."
                    else if (level == 3) "Zähl die Zeichen zusammen: L ist 50, X ist 10, V ist 5, I ist 1." else "Zähl die Zeichen zusammen: X ist 10, V ist 5, I ist 1.",
                    because(n),
                )
            }
            4 -> {
                val n = r.nextInt(3, 40)
                // Typische Fehler: vier gleiche Zeichen, vertauschte Reihenfolge, um eins daneben.
                val plain = roman(n).replace("IX", "VIIII").replace("IV", "IIII")
                val turned = if ("IX" in roman(n)) roman(n).replace("IX", "XI") else if ("IV" in roman(n)) roman(n).replace("IV", "VI") else roman(n + 2)
                val wrong = listOf(plain, turned, roman(n + 1), roman(n - 1)).distinct().filter { it != roman(n) }.take(2)
                Draft(
                    "Wie schreibt man $n mit römischen Zeichen?", roman(n),
                    if (n % 10 == 4 || n % 10 == 9) "Vier gleiche Zeichen gibt es nicht. Stell das I vor das größere Zeichen." else "Beginn mit dem größten Zeichen: X ist 10, V ist 5, I ist 1.",
                    because(n), (wrong + roman(n)).shuffled(r),
                )
            }
            5 -> {
                val a = r.nextInt(1, 40)
                val b = if (r.nextInt(6) == 0) a else generateSequence { (a + r.nextInt(-6, 7)).coerceIn(1, 39) }.first { it != a }
                Draft(
                    "${roman(a)}  ?  ${roman(b)}", sign(a, b), "Schreib beide als normale Zahl. Links steht $a.",
                    nb("${roman(a)} ${sign(a, b)} ${roman(b)}") + ", denn " + nb("$a ${sign(a, b)} $b"), SIGNS,
                )
            }
            else -> {
                val a = r.nextInt(2, 31); val plus = r.nextBoolean()
                val b = if (plus) r.nextInt(1, 21) else r.nextInt(1, a)
                val s = if (plus) "+" else "−"; val result = if (plus) a + b else a - b
                Draft("${roman(a)} $s ${roman(b)} = ?", "$result", "Rechne mit normalen Zahlen: ${roman(a)} ist $a und ${roman(b)} ist $b.", nb("$a $s $b = $result"))
            }
        }
    }

    private val DAYS = listOf("Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag", "Sonntag")
    private val MONTHS = listOf("Jänner", "Februar", "März", "April", "Mai", "Juni", "Juli", "August", "September", "Oktober", "November", "Dezember")

    private fun calendar(level: Int, r: Random): Draft {
        fun days(n: Int) = if (n == 1) "1\u00A0Tag" else "$n\u00A0Tage"
        fun weeks(n: Int) = if (n == 1) "1\u00A0Woche" else "$n\u00A0Wochen"
        fun nb(s: String) = s.replace(' ', '\u00A0')
        /** Die richtige Antwort und zwei aus der Nähe, [near] = Abstand zur richtigen. */
        fun choices(names: List<String>, right: Int, near: List<Int>) = (near.shuffled(r).take(2) + 0).map { names[(right + it + names.size) % names.size] }.shuffled(r)
        return when (level) {
            1, 2 -> {
                val names = if (level == 1) DAYS else MONTHS
                val i = r.nextInt(names.size); val after = r.nextBoolean(); val step = if (after) 1 else -1
                val right = (i + step + names.size) % names.size
                val question = when {
                    level == 2 -> "Welcher Monat kommt ${if (after) "nach" else "vor"} ${names[i]}?"
                    r.nextBoolean() -> "Welcher Tag kommt ${if (after) "nach" else "vor"} ${names[i]}?"
                    after -> "Heute ist ${names[i]}. Welcher Tag ist morgen?"
                    else -> "Heute ist ${names[i]}. Welcher Tag war gestern?"
                }
                val (first, second) = if (after) i to right else right to i
                Draft(
                    question, names[right],
                    if (level == 1) "Sag die Woche laut auf: Montag, Dienstag, Mittwoch und so weiter." else "Sag die Monate laut auf: Jänner, Februar, März und so weiter.",
                    "${names[right]}: Zuerst kommt ${names[first]}, dann ${names[second]}", choices(names, right, listOf(-step, step, 2 * step, -2 * step)),
                )
            }
            3 -> {
                val i = r.nextInt(12)
                Draft(
                    if (r.nextBoolean()) "Der wievielte Monat ist der ${MONTHS[i]}?" else "Welche Zahl hat der ${MONTHS[i]} im Datum?", "${i + 1}",
                    "Zähl mit den Fingern ab Jänner. Jänner ist 1.", "${i + 1}: ${MONTHS[i]} ist der ${i + 1}. Monat im Jahr",
                )
            }
            4 -> {
                val i = r.nextInt(12)
                val answer = if (i == 1) "28 oder 29" else if (i in listOf(3, 5, 8, 10)) "30" else "31"
                Draft(
                    "Wie viele Tage hat der ${MONTHS[i]}?", answer, "April, Juni, September und November haben 30 Tage. Der Februar ist am kürzesten.",
                    "$answer, denn der ${MONTHS[i]} hat $answer Tage", listOf("28 oder 29", "30", "31"),
                )
            }
            5 -> {
                val w = r.nextInt(1, 11)
                when (r.nextInt(3)) {
                    0 -> Draft("${weeks(w)} = ?\u00A0Tage", "${w * 7}", "Eine Woche hat ${days(7)}. Rechne ${nb("$w × 7")}.", "${weeks(w)} = ${days(w * 7)}")
                    1 -> Draft("${days(w * 7)} = ?\u00A0Wochen", "$w", "Eine Woche hat ${days(7)}. Wie oft passt die 7 in ${w * 7}?", "${days(w * 7)} = ${weeks(w)}")
                    else -> {
                        val v = r.nextInt(1, 5); val d = r.nextInt(1, 7)
                        Draft("${weeks(v)} und ${days(d)} = ?\u00A0Tage", "${v * 7 + d}", "${weeks(v)} sind ${days(v * 7)}. Dann ${if (d == 1) "kommt" else "kommen"} noch ${days(d)} dazu.", "${weeks(v)} und ${days(d)} = ${days(v * 7 + d)}")
                    }
                }
            }
            else -> {
                val i = r.nextInt(7); val month = MONTHS[r.nextInt(12)]
                when (r.nextInt(3)) {
                    0 -> {
                        val n = r.nextInt(2, 9); val right = (i + n) % 7
                        Draft(
                            "Heute ist ${DAYS[i]}. Welcher Tag ist in $n Tagen?", DAYS[right],
                            if (n >= 7) "Nach 7 Tagen ist wieder ${DAYS[i]}." else "Zähl weiter: ${DAYS[(i + 1) % 7]} ist in 1 Tag.",
                            "${DAYS[right]}, $n Tage nach ${DAYS[i]}", choices(DAYS, right, listOf(-1, 1, 2)),
                        )
                    }
                    1 -> {
                        val a = r.nextInt(1, 20); val b = r.nextInt(a + 2, minOf(a + 15, 29))
                        Draft("Heute ist der $a.\u00A0$month. In wie vielen Tagen ist der $b.\u00A0$month?", "${b - a}", "Zähl von $a bis $b. Oder rechne ${nb("$b − $a")}.", nb("$b − $a = ${b - a}"))
                    }
                    else -> {
                        val a = r.nextInt(1, 22)
                        Draft(
                            "Heute ist ${DAYS[i]}, der $a.\u00A0$month. Der wievielte ist am nächsten ${DAYS[i]}?", "${a + 7}",
                            "Bis zum nächsten ${DAYS[i]} vergehen 7 Tage.", nb("$a + 7 = ${a + 7}"),
                        )
                    }
                }
            }
        }
    }

    /** Formen aus dem Alltag, nach der Frage „Welche Form hat …?“. */
    private val EVERYDAY = listOf(
        "ein Rad" to Shape.CIRCLE, "eine Münze" to Shape.CIRCLE, "eine ganze Pizza" to Shape.CIRCLE, "ein Teller" to Shape.CIRCLE,
        "eine Tür" to Shape.RECTANGLE, "ein Heft" to Shape.RECTANGLE, "ein Geldschein" to Shape.RECTANGLE, "ein Fußballfeld" to Shape.RECTANGLE,
        "ein Schachbrett" to Shape.SQUARE, "eine Seite vom Würfel" to Shape.SQUARE, "ein Feld im Rechenheft" to Shape.SQUARE,
        "ein Stück Pizza" to Shape.TRIANGLE, "ein Achtung-Schild" to Shape.TRIANGLE, "ein Zelt von vorne" to Shape.TRIANGLE,
    )

    private fun shapes(level: Int, r: Random): Draft {
        val basic = listOf(Shape.CIRCLE, Shape.TRIANGLE, Shape.SQUARE, Shape.RECTANGLE)
        fun mark(s: Shape) = Mark(s, r.nextInt(Mark.COLORS), r.nextInt(-4, 5) * 5)
        fun names(right: Shape, from: List<Shape> = basic) = ((from - right).shuffled(r).take(2) + right).shuffled(r).map { it.title }
        fun why(s: Shape) = when (s) {
            Shape.CIRCLE -> "rund und ohne Ecken"
            Shape.SQUARE -> "4 Ecken und alle Seiten gleich lang"
            Shape.RECTANGLE -> "4 Ecken, 2 lange und 2 kurze Seiten"
            else -> "${s.corners} Ecken"
        }
        return when (level) {
            1 -> {
                val s = basic[r.nextInt(basic.size)]
                Draft("Wie heißt diese Form?", s.title, "Zähl die Ecken. Schau dann, ob alle Seiten gleich lang sind.", "${s.title}: ${why(s)}", names(s), Picture.Shapes(listOf(mark(s))))
            }
            2 -> {
                val s = Shape.entries[r.nextInt(Shape.entries.size)]
                Draft(
                    "Wie viele Ecken hat die Form?", "${s.corners}", if (s == Shape.CIRCLE) "Fahr mit dem Finger rundherum. Spürst du eine Ecke?" else "Tipp auf jede Ecke und zähl mit.",
                    "${s.corners}. Diese Form heißt ${s.title}", picture = Picture.Shapes(listOf(mark(s))),
                )
            }
            3 -> {
                val wanted = basic[r.nextInt(basic.size)]; val n = r.nextInt(1, 7)
                // Ein Quadrat ist auch ein Rechteck: Wer Rechtecke zählt, soll darüber nicht stolpern.
                val rest = basic - wanted - if (wanted == Shape.RECTANGLE) setOf(Shape.SQUARE) else emptySet()
                val others = List(r.nextInt(2, minOf(6, 11 - n))) { rest[r.nextInt(rest.size)] }
                Draft(
                    "Wie viele ${wanted.plural} siehst du?", "$n", "Schau dir jede Form einzeln an. Die Farbe ist egal.",
                    "$n, denn du siehst $n ${if (n == 1) wanted.title else wanted.plural}", picture = Picture.Shapes((List(n) { wanted } + others).shuffled(r).map { mark(it) }),
                )
            }
            4 -> {
                val (a, b, c) = basic.shuffled(r)
                val unit = when (r.nextInt(4)) { 0 -> listOf(a, b); 1 -> listOf(a, b, c); 2 -> listOf(a, a, b); else -> listOf(a, b, b) }
                val shown = List(if (unit.size == 2) r.nextInt(4, 7) else r.nextInt(6, 8)) { unit[it % unit.size] }
                val next = unit[shown.size % unit.size]
                val colors = basic.shuffled(r) // jede Form hat in der Reihe immer dieselbe Farbe
                Draft(
                    "Welche Form kommt als Nächstes?", next.title, "Sag die Reihe laut: ${shown.take(unit.size + 1).joinToString(", ") { it.title }} …",
                    "${next.title}. Immer wieder kommt: ${unit.joinToString(", ") { it.title }}", names(next, (unit.distinct() + basic).distinct().take(3)),
                    Picture.Shapes(shown.map { Mark(it, colors.indexOf(it), 0) }, next = true),
                )
            }
            5 -> {
                val (same, odd) = basic.shuffled(r); val at = r.nextInt(4)
                Draft(
                    "Eine Form passt nicht dazu. Welche Nummer?", "${at + 1}", "Farbe und Drehung sind egal. Zähl die Ecken und schau auf die Seiten.",
                    "${at + 1}: ${odd.title}. Die anderen heißen ${same.plural}", listOf("1", "2", "3", "4"),
                    Picture.Shapes(List(4) { mark(if (it == at) odd else same) }, numbered = true),
                )
            }
            else -> {
                val (thing, s) = EVERYDAY[r.nextInt(EVERYDAY.size)]
                // Quadrat und Rechteck stehen nie zusammen: Ohne Bild sind sie nicht sicher zu unterscheiden.
                val from = when (s) { Shape.SQUARE -> basic - Shape.RECTANGLE; Shape.RECTANGLE -> basic - Shape.SQUARE; else -> basic - Shape.SQUARE }
                Draft("Welche Form hat $thing?", s.title, "Stell es dir vor. Ist es rund? Wie viele Ecken hat es?", "${s.title}: ${why(s)}", names(s, from))
            }
        }
    }

    /** Was wiegt ungefähr wie viel: Sache, richtige Antwort, zwei falsche. */
    private val WEIGHT_GUESSES = listOf(
        listOf("ein Apfel", "150 g", "15 kg", "150 kg"), listOf("ein kleines Auto", "1 t", "10 kg", "100 g"),
        listOf("ein Elefant", "5 t", "50 kg", "500 g"), listOf("eine Katze", "4 kg", "40 g", "400 kg"),
        listOf("ein Packerl Mehl", "1 kg", "10 g", "100 kg"), listOf("eine Tafel Schokolade", "100 g", "10 kg", "100 kg"),
        listOf("ein Brief", "20 g", "2 kg", "20 kg"), listOf("ein Fahrrad", "15 kg", "15 g", "15 t"),
        listOf("ein Kind in der 3. Klasse", "30 kg", "300 g", "3 t"), listOf("ein Ei", "60 g", "6 kg", "60 kg"),
        listOf("ein Lastwagen", "10 t", "10 kg", "100 g"), listOf("eine volle Schultasche", "4 kg", "40 g", "400 kg"),
        listOf("eine Maus", "20 g", "2 kg", "20 kg"), listOf("ein großer Hund", "30 kg", "30 g", "3 t"),
        listOf("ein Blatt Papier", "5 g", "500 g", "5 kg"), listOf("eine Wassermelone", "5 kg", "50 g", "500 kg"),
    )

    private fun weights(level: Int, r: Random): Draft {
        fun g(n: Int) = "${grouped(n)}\u00A0g"
        fun dag(n: Int) = "$n\u00A0dag"
        fun kg(n: Int) = "$n\u00A0kg"
        fun nb(s: String) = s.replace(' ', '\u00A0')
        fun mixed(n: Int) = listOfNotNull((n / 1000).takeIf { it > 0 }?.let { kg(it) }, (n % 1000).takeIf { it > 0 }?.let { g(it) }).joinToString("\u00A0")
        return when (level) {
            1 -> {
                val guess = WEIGHT_GUESSES[r.nextInt(WEIGHT_GUESSES.size)]; val right = nb(guess[1])
                Draft(
                    "Wie schwer ist ${guess[0]} ungefähr?", right,
                    "Eine Büroklammer wiegt ${g(1)}, eine Packung Milch ${kg(1)}. ${nb("1 t")} hat ${nb("1 000 kg")}.",
                    "$right. So viel wiegt ${guess[0]} ungefähr", guess.drop(1).map { nb(it) }.shuffled(r),
                )
            }
            2 -> {
                val n = r.nextInt(1, 10)
                when (r.nextInt(4)) {
                    0 -> Draft("${kg(n)} = ?\u00A0g", "${n * 1000}", "${kg(1)} hat ${g(1000)}. Wie viel sind $n Tausender?", "${kg(n)} = ${g(n * 1000)}")
                    1 -> Draft("${g(n * 1000)} = ?\u00A0kg", "$n", "${g(1000)} sind ${kg(1)}. Wie viele Tausender sind es?", "${g(n * 1000)} = ${kg(n)}")
                    else -> {
                        val w = r.nextInt(1, 5) * 1000 + r.nextInt(1, 20) * 50
                        Draft("${mixed(w)} = ?\u00A0g", "$w", "${kg(w / 1000)} = ${g(w / 1000 * 1000)}. Dann kommen noch ${g(w % 1000)} dazu.", "${mixed(w)} = ${g(w)}")
                    }
                }
            }
            3 -> when (r.nextInt(4)) {
                0 -> r.nextInt(2, 51).let { n -> Draft("${dag(n)} = ?\u00A0g", "${n * 10}", "${dag(1)} hat ${g(10)}. Rechne ${nb("$n × 10")}.", "${dag(n)} = ${g(n * 10)}") }
                1 -> r.nextInt(2, 51).let { n -> Draft("${g(n * 10)} = ?\u00A0dag", "$n", "${g(10)} sind ${dag(1)}. Rechne ${nb("${n * 10} : 10")}.", "${g(n * 10)} = ${dag(n)}") }
                2 -> r.nextInt(1, 10).let { n -> Draft("${kg(n)} = ?\u00A0dag", "${n * 100}", "${kg(1)} hat ${dag(100)}. Wie viel sind $n Hunderter?", "${kg(n)} = ${dag(n * 100)}") }
                else -> r.nextInt(1, 10).let { n -> Draft("${dag(n * 100)} = ?\u00A0kg", "$n", "${dag(100)} sind ${kg(1)}. Wie viele Hunderter sind es?", "${dag(n * 100)} = ${kg(n)}") }
            }
            4 -> if (r.nextInt(3) > 0) {
                val n = r.nextInt(1, 20) * 50
                Draft("${g(n)} + ?\u00A0g = ${kg(1)}", "${1000 - n}", "${kg(1)} hat ${g(1000)}. Wie viel fehlt von $n bis ${grouped(1000)}?", "${g(n)} + ${g(1000 - n)} = ${kg(1)}")
            } else {
                val n = r.nextInt(1, 20) * 5
                Draft("${dag(n)} + ?\u00A0dag = ${kg(1)}", "${100 - n}", "${kg(1)} hat ${dag(100)}. Wie viel fehlt von $n bis 100?", "${dag(n)} + ${dag(100 - n)} = ${kg(1)}")
            }
            5 -> {
                val a = r.nextInt(10, 51) * 100
                val b = if (r.nextInt(4) == 0) a else (a + r.nextInt(1, 10) * 100 * if (r.nextBoolean()) 1 else -1)
                val x = mixed(a) to a; val y = g(b) to b
                val (left, right) = if (r.nextBoolean()) x to y else y to x
                val s = sign(left.second, right.second)
                Draft("${left.first}  ?  ${right.first}", s, "Mach beides zu Gramm: ${mixed(a)} = ${g(a)}.", "${left.first} $s ${right.first}", SIGNS)
            }
            else -> when (r.nextInt(5)) {
                0 -> {
                    val a = r.nextInt(2, 10) * 50; val b = r.nextInt(2, 10) * 50
                    Draft("Du kaufst ${g(a)} Käse und ${g(b)} Wurst. Wie viele Gramm sind das zusammen?", "${a + b}", "Beides zusammen: Rechne ${nb("$a + $b")}.", nb("$a + $b = ${a + b} g"))
                }
                1 -> {
                    val used = r.nextInt(2, 19) * 50
                    Draft("In der Packung ist ${kg(1)} Mehl. Du brauchst ${g(used)}. Wie viele Gramm bleiben übrig?", "${1000 - used}", "${kg(1)} hat ${g(1000)}. Rechne minus.", nb("1000 − $used = ${1000 - used} g"))
                }
                2 -> {
                    val child = r.nextInt(24, 40); val bag = r.nextInt(3, 8)
                    Draft("Ein Kind wiegt ${kg(child)}. Mit der Schultasche sind es ${kg(child + bag)}. Wie viele kg hat die Tasche?", "$bag", "Gesucht ist der Unterschied. Rechne ${nb("${child + bag} − $child")}.", nb("${child + bag} − $child = $bag kg"))
                }
                3 -> {
                    val n = r.nextInt(3, 10); val each = r.nextInt(2, 11)
                    Draft("$n Säcke Erdäpfel, jeder wiegt ${kg(each)}. Wie viele kg sind das zusammen?", "${n * each}", "$n-mal das gleiche Gewicht. Rechne ${nb("$n × $each")}.", nb("$n × $each = ${n * each} kg"))
                }
                else -> {
                    val n = r.nextInt(2, 9); val each = r.nextInt(2, 10) * 10
                    Draft("$n gleiche Muffins wiegen zusammen ${g(n * each)}. Wie viele Gramm wiegt ein Muffin?", "$each", "Teil das Gewicht gerecht auf: ${nb("${n * each} : $n")}.", nb("${n * each} : $n = $each g"))
                }
            }
        }
    }

    /** a : b = q Rest r */
    private fun remainder(level: Int, r: Random): Draft {
        fun nb(s: String) = s.replace(' ', '\u00A0') // eine Rechnung soll nicht mittendrin umbrechen
        val b = when (level) { 1 -> r.nextInt(2, 5); 4 -> r.nextInt(3, 11); 6 -> r.nextInt(3, 7); else -> r.nextInt(2, 11) }
        val q = when (level) { 1 -> r.nextInt(2, 6); 2 -> r.nextInt(1, 11); else -> r.nextInt(2, 11) }
        val rest = if (level == 3 && r.nextInt(10) == 0) 0 else r.nextInt(1, b)
        val a = b * q + rest
        val full = nb("$a : $b = $q Rest $rest")
        val row = "Denk an die ${b}er-Reihe: ${b * q} passt noch, ${b * (q + 1)} ist zu groß."
        return when (level) {
            1 -> {
                val left = r.nextBoolean()
                val choices = (listOf(rest, q) + (1..6).shuffled(r)).distinct().take(3).shuffled(r).map { "$it" }
                Draft(
                    "$a Äpfel für $b Kinder. Wie viele ${if (left) "bleiben übrig" else "bekommt jedes Kind"}?", "${if (left) rest else q}",
                    if (left) "Die pinken Äpfel passen in kein Kästchen mehr." else "Jedes Kästchen gehört einem Kind. Zähl eines davon.",
                    "${if (left) rest else q}, denn $full", choices, Picture.Shared(b, q, rest),
                )
            }
            2 -> Draft("Wie oft passt die $b in die $a?", "$q", row, "$q-mal, denn ${nb("$q × $b = ${b * q}")}")
            3 -> Draft("$a : $b = $q Rest ?", "$rest", "Rechne ${nb("$q × $b = ${b * q}")}. Wie viel fehlt noch bis $a?", full)
            4 -> {
                val wrong = generateSequence { r.nextInt(1, b) }.first { it != rest }
                Draft(
                    "$a : $b", "$q Rest $rest", "$row Der Rest muss kleiner sein als $b.", full,
                    listOf("$q Rest $rest", "${q - 1} Rest ${rest + b}", "$q Rest $wrong").shuffled(r),
                )
            }
            5 -> Draft(
                if (r.nextBoolean()) "? : $b = $q Rest $rest" else "$q × $b + $rest", "$a",
                "Rechne zuerst ${nb("$q × $b = ${b * q}")}, dann noch $rest dazu.", "$a, denn ${nb("$q × $b + $rest = $a")}",
            )
            else -> when (r.nextInt(3)) {
                0 -> Draft(
                    "$a Kinder, $b pro Boot. Wie viele Boote brauchen sie?", "${q + 1}",
                    "$q Boote sind voll. Der Rest will auch mitfahren.", "${q + 1} Boote, denn $full",
                )
                1 -> Draft(
                    "$a Eier, $b pro Schachtel. Wie viele Schachteln werden voll?", "$q",
                    "Wie oft passt die $b in die $a? Der Rest macht keine Schachtel voll.", "$q Schachteln, denn $full",
                )
                else -> Draft(
                    "$a Sticker für $b Kinder. Wie viele bleiben übrig?", "$rest",
                    "Jedes Kind bekommt $q. Zusammen sind das ${b * q}.", "$rest, denn $full",
                )
            }
        }
    }

    private fun compareTip(small: Int, big: Int): String = when {
        small == big -> "Schau genau: Ist eine Zahl größer, oder sind beide gleich?"
        big - small <= 4 -> "Zähl weiter: ${(small..big).joinToString(", ")}. Die $big kommt später, also ist sie größer."
        big == 20 -> "20 hat zwei Zehner. Das ist mehr als $small."
        small >= 10 -> "Beide haben einen Zehner. Schau auf die Einer: ${small % 10} und ${big % 10}."
        big > 10 -> "$big hat einen Zehner, $small hat keinen."
        else -> "Beim Zählen kommt die $small vor der $big. Was später kommt, ist größer."
    }

    // --- Satz des Pythagoras ---

    /** Ganzzahlige rechtwinklige Dreiecke: Kathete, Kathete, Hypotenuse. */
    private val TRIPLES = listOf(
        Triple(3, 4, 5), Triple(6, 8, 10), Triple(5, 12, 13), Triple(9, 12, 15), Triple(8, 15, 17), Triple(12, 16, 20),
        Triple(7, 24, 25), Triple(15, 20, 25), Triple(10, 24, 26), Triple(20, 21, 29), Triple(18, 24, 30), Triple(30, 40, 50),
    )

    private fun pythagoras(level: Int, r: Random): Draft {
        fun len(n: Int, unit: String) = "$n\u00A0$unit"
        fun nb(s: String) = s.replace(' ', '\u00A0') // eine Rechnung soll nicht mittendrin umbrechen
        fun longSide(a: Int, b: Int, c: Int, unit: String) =
            "${len(c, unit)}, denn ${nb("$a² + $b² = ${c * c}")} und ${nb("√${c * c} = $c")}"
        fun shortSide(c: Int, known: Int, x: Int, unit: String) =
            "${len(x, unit)}, denn ${nb("$c² − $known² = ${x * x}")} und ${nb("√${x * x} = $x")}"
        fun longTip(a: Int, b: Int) = "Gesucht ist die längste Seite. Rechne ${nb("$a² + $b²")} und zieh dann die Wurzel."
        fun shortTip(c: Int, known: Int) = "Die längste Seite kennst du schon. Rechne ${nb("$c² − $known²")} und zieh dann die Wurzel."
        fun square(n: Int) = if (n <= 10 || n % 10 == 0) arrayOf("$n² heißt: $n mal sich selbst", "$n · $n = ${n * n}")
        else arrayOf("$n² heißt $n · $n", "10 · $n = ${10 * n}", "${n - 10} · $n = ${(n - 10) * n}", "${10 * n} + ${(n - 10) * n} = ${n * n}")
        fun longSteps(a: Int, b: Int, c: Int, unit: String) =
            arrayOf("Gesucht ist die längste Seite, also plus: $a² + $b²", "$a² = ${a * a} und $b² = ${b * b}", "${a * a} + ${b * b} = ${c * c}", "√${c * c} = $c, also $c $unit")
        fun shortSteps(c: Int, known: Int, x: Int, unit: String) =
            arrayOf("Die längste Seite ist bekannt, also minus: $c² − $known²", "$c² = ${c * c} und $known² = ${known * known}", "${c * c} − ${known * known} = ${x * x}", "√${x * x} = $x, also $x $unit")
        return when (level) {
            1, 2 -> {
                val n = if (r.nextInt(5) == 0) r.nextInt(3, 11) * 10 else r.nextInt(2, 21)
                if (level == 1) Draft("$n²", "${n * n}", "$n² heißt ${nb("$n · $n")}.", "$n² = ${n * n}").by(*square(n))
                else Draft("√${n * n}", "$n", "Welche Zahl mal sich selbst ist ${n * n}?", "√${n * n} = $n").by("Gesucht ist die Zahl, die mal sich selbst ${n * n} ergibt", "$n · $n = ${n * n}, also √${n * n} = $n")
            }
            3, 4 -> {
                val (p, q, c) = TRIPLES[r.nextInt(TRIPLES.size)]
                val (a, b) = if (r.nextBoolean()) p to q else q to p
                val unit = listOf("cm", "m")[r.nextInt(2)]
                val marked = if (level == 3) 2 else r.nextInt(2)
                val names = listOf("a", "b", "c")
                val sides = listOf(a, b, c)
                fun name(i: Int) = if (i == marked) nb("${names[i]} = ?") else len(sides[i], unit)
                val known = sides[1 - minOf(marked, 1)]
                Draft(
                    "Wie viele $unit hat ${names[marked]}?", "${sides[marked]}",
                    if (level == 3) longTip(a, b) else shortTip(c, known),
                    if (level == 3) longSide(a, b, c, unit) else shortSide(c, known, sides[marked], unit),
                    picture = Picture.RightTriangle(b.toFloat(), a.toFloat(), name(0), name(1), name(2), marked),
                ).by(*(if (level == 3) longSteps(a, b, c, unit) else shortSteps(c, known, sides[marked], unit)))
            }
            5 -> {
                val (a, b, c) = TRIPLES[r.nextInt(TRIPLES.size)]
                // Falsche Dreiecke liegen knapp daneben, damit man wirklich nachrechnen muss.
                val long = if (r.nextBoolean()) c else if (c - 1 > b && r.nextBoolean()) c - 1 else c + 1
                val yes = long == c
                Draft(
                    "Ein Dreieck hat die Seiten ${len(a, "cm")}, ${len(b, "cm")} und ${len(long, "cm")}. Ist es rechtwinklig?", if (yes) "Ja" else "Nein",
                    "Rechne ${nb("$a² + $b²")} und vergleiche mit ${nb("$long²")}. Ist es gleich, dann ist das Dreieck rechtwinklig.",
                    "${if (yes) "Ja" else "Nein"}, denn ${nb("$a² + $b² = ${c * c}")} und ${nb("$long² = ${long * long}")}", listOf("Ja", "Nein"),
                ).by("$a² + $b² = ${a * a} + ${b * b} = ${c * c}", "$long² = ${long * long}", "${if (yes) "Beides ist gleich, also Ja" else "Das ist nicht gleich, also Nein"}")
            }
            else -> {
                fun triple(count: Int) = TRIPLES[r.nextInt(count)]
                when (r.nextInt(5)) {
                    0 -> {
                        val (a, b, c) = triple(3) // höchstens 13 m, längere Leitern gibt es kaum
                        Draft(
                            "Eine Leiter ist ${len(c, "m")} lang. Unten steht sie ${len(a, "m")} von der Wand weg. Wie viele Meter hoch reicht sie?",
                            "$b", shortTip(c, a), shortSide(c, a, b, "m"),
                        ).by(*shortSteps(c, a, b, "m"))
                    }
                    1 -> {
                        val (a, b, c) = triple(TRIPLES.size)
                        Draft(
                            "Ein Rechteck ist ${len(b, "cm")} lang und ${len(a, "cm")} breit. Wie viele cm lang ist die Diagonale?",
                            "$c", longTip(b, a), longSide(b, a, c, "cm"),
                        ).by(*longSteps(b, a, c, "cm"))
                    }
                    2 -> {
                        val (a, b, c) = triple(6).let { Triple(it.first * 10, it.second * 10, it.third * 10) }
                        Draft(
                            "Ein Feld ist ${len(b, "m")} lang und ${len(a, "m")} breit. Du gehst quer von Ecke zu Ecke. Wie viele Meter sind das?",
                            "$c", longTip(b, a), longSide(b, a, c, "m"),
                        ).by(*longSteps(b, a, c, "m"))
                    }
                    3 -> {
                        val (a, b, c) = TRIPLES[r.nextInt(7, TRIPLES.size)]
                        Draft(
                            "Eine gespannte Drachenschnur ist ${len(c, "m")} lang. Der Drachen fliegt über einem Baum, ${len(a, "m")} von dir weg. Wie viele Meter hoch ist er?",
                            "$b", shortTip(c, a), shortSide(c, a, b, "m"),
                        ).by(*shortSteps(c, a, b, "m"))
                    }
                    else -> {
                        val (a, b, c) = triple(6)
                        Draft(
                            "Du gehst ${len(a, "km")} nach Norden und dann ${len(b, "km")} nach Osten. Wie viele km bist du in gerader Linie vom Start entfernt?",
                            "$c", longTip(a, b), longSide(a, b, c, "km"),
                        ).by(*longSteps(a, b, c, "km"))
                    }
                }
            }
        }
    }

    // --- Negative Zahlen ---

    private fun negatives(level: Int, r: Random): Draft {
        fun n(x: Int) = if (x < 0) "−${-x}" else "$x"
        fun p(x: Int) = if (x < 0) "(${n(x)})" else "$x" // hinter einem Rechenzeichen in Klammern
        fun deg(x: Int) = "${n(x)}\u00A0°C"
        /** Rechenweg für [a] plus [d]: über die 0 oder auf einer Seite davon. */
        fun walk(a: Int, d: Int): Array<String> {
            val end = a + d; val sum = "${n(a)} ${if (d < 0) "−" else "+"} ${abs(d)} = ${n(end)}"
            return when {
                a >= 0 && end >= 0 -> arrayOf(sum)
                a == 0 -> arrayOf("Von 0 geht es ${-d} nach links: ${n(end)}")
                a < 0 && d < 0 -> arrayOf("Es geht noch weiter ins Minus: ${-a} + ${-d} = ${-end}", sum)
                a > 0 -> arrayOf("Bis zur 0 sind es $a, übrig bleiben ${-d} − $a = ${-end}", "Die gehen ins Minus: $sum")
                end > 0 -> arrayOf("Bis zur 0 sind es ${-a}, übrig bleiben $d − ${-a} = $end", "Die gehen ins Plus: $sum")
                end == 0 -> arrayOf("Bis zur 0 sind es ${-a}, also genau $d", sum)
                else -> arrayOf("Es reicht nicht bis zur 0: ${-a} − $d = ${-end} fehlen", sum)
            }
        }
        return when (level) {
            1 -> if (r.nextBoolean()) {
                val d = if (r.nextInt(4) == 0) r.nextInt(1, 11) else -r.nextInt(1, 11)
                Draft(
                    "Wie viel °C zeigt es an?", n(d),
                    if (d < 0) "Es steht unter 0. Zähl von 0 aus nach unten." else "Es steht über 0. Zähl von 0 aus nach oben.",
                    if (d < 0) "${deg(d)}, also ${-d} Grad unter null" else "${deg(d)}, also $d Grad über null", picture = Picture.Thermometer(d),
                )
            } else {
                val (from, to) = listOf(-10 to 0, -5 to 5, -8 to 2, -20 to 0, -30 to 20, -50 to 50)[r.nextInt(6)]
                val step = (to - from) / 10
                val mark = r.nextInt(1, 10).let { if (from + it * step == 0) it - 1 else it }
                Draft(
                    "Auf welche Zahl zeigt der Pfeil?", n(from + mark * step),
                    "Von ${n(from)} bis ${n(to)} sind es 10 Schritte. Ein Schritt ist $step.",
                    "${n(from + mark * step)}. Ein Schritt ist $step", picture = Picture.NumberLine(n(from), n(to), mark),
                )
            }
            2 -> {
                val equal = r.nextInt(8) == 0
                val a = -r.nextInt(1, 21)
                val b = generateSequence { if (r.nextInt(3) == 0) r.nextInt(0, 21) else -r.nextInt(1, 21) }.first { it != a }
                val (x, y) = when {
                    equal -> "${n(a)},5" to "${n(a)},50"
                    r.nextBoolean() -> n(a) to n(b)
                    else -> n(b) to n(a)
                }
                val sign = SchoolTask.number(x)!!.compareTo(SchoolTask.number(y)!!).let { if (it < 0) "<" else if (it > 0) ">" else "=" }
                Draft(
                    "$x  ?  $y", sign, "Denk an den Zahlenstrahl: Was weiter links steht, ist kleiner.",
                    "$x $sign $y", listOf("<", "=", ">"),
                )
            }
            3 -> {
                val x = r.nextInt(1, 16)
                val y = r.nextInt(1, 16)
                val kind = r.nextInt(3)
                val a = if (kind == 0) minOf(x, y) else -x
                val b = if (kind == 0) maxOf(x, y) + 1 else y
                val plus = kind == 1
                val result = if (plus) a + b else a - b
                Draft(
                    "${n(a)} ${if (plus) "+" else "−"} $b", n(result),
                    "Starte am Zahlenstrahl bei ${n(a)} und geh $b nach ${if (plus) "rechts" else "links"}.",
                    "${n(a)} ${if (plus) "+" else "−"} $b = ${n(result)}",
                ).by(*walk(a, if (plus) b else -b))
            }
            4 -> {
                val a = r.nextInt(1, 16) * if (r.nextBoolean()) 1 else -1
                val b = r.nextInt(1, 16)
                val plus = r.nextBoolean()
                val sign = if (plus) "+" else "−"
                val short = "${n(a)} ${if (plus) "−" else "+"} $b"
                val result = n(if (plus) a - b else a + b)
                Draft(
                    "${n(a)} $sign ${p(-b)}", result,
                    if (plus) "Eine negative Zahl dazuzählen heißt wegnehmen. Rechne $short" else "Minus und minus wird plus. Rechne $short",
                    "${n(a)} $sign ${p(-b)} = $short = $result",
                ).by(if (plus) "Plus eine negative Zahl heißt minus: $short" else "Minus und minus wird plus: $short", *walk(a, if (plus) -b else b))
            }
            5 -> {
                val x = r.nextInt(2, 11)
                val y = r.nextInt(2, 11)
                val signs = r.nextInt(3) // 0: − und +, 1: + und −, 2: − und −
                val b = if (signs == 0) y else -y
                val times = r.nextBoolean()
                val a = (if (times) x else x * y) * if (signs == 1) 1 else -1
                val op = if (times) "·" else ":"
                val result = if (times) a * b else a / b
                Draft(
                    "${n(a)} $op ${p(b)}", n(result),
                    "Rechne zuerst ohne Vorzeichen: ${abs(a)} $op ${abs(b)}. " +
                        if (signs == 2) "Zwei gleiche Vorzeichen: Das Ergebnis ist positiv." else "Verschiedene Vorzeichen: Das Ergebnis ist negativ.",
                    "${n(a)} $op ${p(b)} = ${n(result)}",
                ).by("Ohne Vorzeichen: ${abs(a)} $op ${abs(b)} = ${abs(result)}", "${if (signs == 2) "Gleiche Vorzeichen, also positiv" else "Verschiedene Vorzeichen, also negativ"}: ${n(result)}")
            }
            else -> when (r.nextInt(6)) {
                0 -> {
                    val a = r.nextInt(-4, 9)
                    val b = r.nextInt(maxOf(a, 0) + 2, maxOf(a, 0) + 10)
                    Draft(
                        "Am Nachmittag hat es ${deg(a)}. In der Nacht wird es um $b Grad kälter. Wie viel °C hat es dann?", n(a - b),
                        "Kälter heißt minus. Rechne ${n(a)} − $b", "${deg(a - b)}, denn ${n(a)} − $b = ${n(a - b)}",
                    ).by("Kälter heißt minus: ${n(a)} − $b", *walk(a, -b))
                }
                1 -> {
                    val a = -r.nextInt(2, 13)
                    val b = r.nextInt(2, 16)
                    Draft(
                        "In der Früh hat es ${deg(a)}. Zu Mittag ist es um $b Grad wärmer. Wie viel °C hat es dann?", n(a + b),
                        "Wärmer heißt plus. Rechne ${n(a)} + $b", "${deg(a + b)}, denn ${n(a)} + $b = ${n(a + b)}",
                    ).by("Wärmer heißt plus: ${n(a)} + $b", *walk(a, b))
                }
                2 -> {
                    val a = -r.nextInt(2, 16)
                    val b = r.nextInt(1, 13)
                    Draft(
                        "Am Berg hat es ${deg(a)}, im Tal ${deg(b)}. Wie viel Grad Unterschied sind das?", "${b - a}",
                        "Von ${n(a)} bis 0 sind es ${-a} Grad. Dann noch $b Grad bis $b.", "${b - a} Grad, denn ${-a} + $b = ${b - a}",
                    ).by("Von ${n(a)} bis 0 sind es ${-a} Grad, von 0 bis $b sind es $b Grad", "${-a} + $b = ${b - a} Grad")
                }
                3 -> {
                    val a = -r.nextInt(1, 5)
                    val b = r.nextInt(2, 9)
                    Draft(
                        "Der Lift steht im Stock ${n(a)}. Du fährst $b Stockwerke hinauf. In welchem Stock bist du dann?", n(a + b),
                        "Hinauf heißt plus. Stock 0 ist das Erdgeschoß. Rechne ${n(a)} + $b", "${n(a + b)}, denn ${n(a)} + $b = ${n(a + b)}",
                    ).by("Hinauf heißt plus: ${n(a)} + $b", *walk(a, b))
                }
                4 -> {
                    val a = r.nextInt(1, 7)
                    val b = a + r.nextInt(1, 5)
                    Draft(
                        "Der Lift steht im Stock $a. Du fährst $b Stockwerke hinunter. In welchem Stock bist du dann?", n(a - b),
                        "Hinunter heißt minus. Stock 0 ist das Erdgeschoß. Rechne $a − $b", "${n(a - b)}, denn $a − $b = ${n(a - b)}",
                    ).by("Hinunter heißt minus: $a − $b", *walk(a, -b))
                }
                else -> {
                    val a = r.nextInt(1, 13) * 5
                    val b = a + r.nextInt(1, 9) * 5
                    Draft(
                        "Auf dem Konto sind $a\u00A0€. Du bezahlst $b\u00A0€ mit der Karte. Wie viel Euro zeigt das Konto dann?", n(a - b),
                        "Du bezahlst mehr, als da ist. Das Konto geht ins Minus: $a − $b", "${n(a - b)} €, denn $a − $b = ${n(a - b)}",
                    ).by("Bezahlen heißt minus: $a − $b", *walk(a, -b))
                }
            }
        }
    }

    // --- Meter und Zentimeter ---

    /** Frage, Satzanfang und -ende der Lösung, richtige Länge und zwei Längen, die weit daneben liegen. */
    private class Guess(val question: String, val start: String, val end: String, val right: String, vararg val wrong: String)

    private val GUESSES = listOf(
        Guess("Wie lang ist ein Bleistift?", "Ein Bleistift", "lang", "18 cm", "2 cm", "2 m"),
        Guess("Wie hoch ist eine Tür?", "Eine Tür", "hoch", "2 m", "20 cm", "20 m"),
        Guess("Wie lang ist ein Bett?", "Ein Bett", "lang", "2 m", "20 cm", "10 m"),
        Guess("Wie lang ist ein Auto?", "Ein Auto", "lang", "4 m", "40 cm", "40 m"),
        Guess("Wie breit ist ein Finger?", "Ein Finger", "breit", "1 cm", "10 cm", "1 m"),
        Guess("Wie hoch ist ein Tisch?", "Ein Tisch", "hoch", "70 cm", "7 cm", "7 m"),
        Guess("Wie lang ist ein Schulheft?", "Ein Schulheft", "lang", "30 cm", "3 cm", "3 m"),
        Guess("Wie lang ist ein Löffel?", "Ein Löffel", "lang", "15 cm", "2 cm", "1 m"),
        Guess("Wie lang ist ein Bus?", "Ein Bus", "lang", "12 m", "1 m", "60 m"),
        Guess("Wie hoch ist ein Haus?", "Ein Haus", "hoch", "8 m", "80 cm", "80 m"),
        Guess("Wie lang ist ein Käfer?", "Ein Käfer", "lang", "2 cm", "20 cm", "2 m"),
        Guess("Wie hoch ist ein Trinkglas?", "Ein Trinkglas", "hoch", "12 cm", "1 cm", "1 m"),
        Guess("Wie lang ist eine Zahnbürste?", "Eine Zahnbürste", "lang", "18 cm", "3 cm", "1 m"),
        Guess("Wie lang ist eine Banane?", "Eine Banane", "lang", "20 cm", "2 cm", "2 m"),
        Guess("Wie hoch ist ein Sessel?", "Ein Sessel", "hoch", "90 cm", "9 cm", "9 m"),
        Guess("Wie lang ist dein Fuß?", "Ein Kinderfuß", "lang", "20 cm", "2 cm", "2 m"),
        Guess("Wie groß ist ein Kind in der 2. Klasse?", "Ein Kind", "groß", "1 m 30 cm", "30 cm", "6 m"),
        Guess("Wie lang ist ein Klassenzimmer?", "Ein Klassenzimmer", "lang", "9 m", "90 cm", "90 m"),
    )

    private fun meters(level: Int, r: Random): Draft {
        fun cm(n: Int) = "$n\u00A0cm"
        fun m(n: Int) = "$n\u00A0m"
        fun mixed(n: Int) = listOfNotNull((n / 100).takeIf { it > 0 }?.let { m(it) }, (n % 100).takeIf { it > 0 }?.let { cm(it) }).joinToString("\u00A0")
        return when (level) {
            1 -> {
                val from = if (r.nextInt(3) == 0) r.nextInt(1, 5) else 0
                val to = r.nextInt(from + 2, 13)
                Draft(
                    "Wie viele cm ist der Streifen lang?", "${to - from}",
                    if (from == 0) "Der Streifen beginnt bei 0. Lies ab, wo er aufhört." else "Der Streifen beginnt nicht bei 0! Zähl die Schritte von $from bis $to.",
                    if (from == 0) "${cm(to)}, von 0 bis $to" else "${cm(to - from)}, von $from bis $to", picture = Picture.Ruler(from, to),
                )
            }
            2 -> GUESSES[r.nextInt(GUESSES.size)].let { g ->
                fun fix(s: String) = s.replace(' ', '\u00A0')
                Draft(
                    g.question, fix(g.right), "${cm(1)} ist so breit wie dein Finger. ${m(1)} ist ein großer Schritt von einem Erwachsenen.",
                    "${fix(g.right)}. So ${g.end} ist ungefähr ${g.start.replaceFirstChar { it.lowercase() }}", (g.wrong.toList() + g.right).map { fix(it) }.shuffled(r),
                )
            }
            3 -> {
                val n = r.nextInt(1, 10)
                when (r.nextInt(4)) {
                    0 -> Draft("${m(n)} = ?\u00A0cm", "${n * 100}", "${m(1)} hat ${cm(100)}. Wie viel sind $n Hunderter?", "${m(n)} = ${cm(n * 100)}")
                    1 -> Draft("${cm(n * 100)} = ?\u00A0m", "$n", "${cm(100)} sind ${m(1)}. Wie oft steckt 100 in ${n * 100}?", "${cm(n * 100)} = ${m(n)}")
                    else -> {
                        val c = r.nextInt(1, 3) * 100 + r.nextInt(1, 20) * 5
                        Draft("${mixed(c)} = ?\u00A0cm", "$c", "${m(c / 100)} = ${cm(c / 100 * 100)}. Dann kommen noch ${cm(c % 100)} dazu.", "${mixed(c)} = ${cm(c)}")
                    }
                }
            }
            4 -> {
                val c = if (r.nextBoolean()) r.nextInt(1, 20) * 5 else r.nextInt(1, 100)
                Draft("${cm(c)} + ?\u00A0cm = ${m(1)}", "${100 - c}", "${m(1)} hat ${cm(100)}. Wie viel fehlt von $c bis 100?", "${cm(c)} + ${cm(100 - c)} = ${m(1)}")
            }
            5 -> {
                val a = r.nextInt(20, 61) * 5
                val b = if (r.nextInt(4) == 0) a else (a + (r.nextInt(1, 11) * 5).let { if (r.nextBoolean()) it else -it })
                val x = mixed(a) to a
                val y = cm(b) to b
                val (left, right) = if (r.nextBoolean()) x to y else y to x
                val sign = if (left.second < right.second) "<" else if (left.second > right.second) ">" else "="
                Draft(
                    "${left.first}  ?  ${right.first}", sign, "Mach beides zu cm: ${mixed(a)} = ${cm(a)}",
                    "${left.first} $sign ${right.first}", listOf("<", "=", ">"),
                )
            }
            else -> when (r.nextInt(5)) {
                0 -> {
                    val a = r.nextInt(6, 20) * 5
                    val b = r.nextInt(5, a - 4)
                    Draft(
                        "Ein Band ist ${cm(a)} lang. Du schneidest ${cm(b)} ab. Wie viele cm bleiben übrig?", "${a - b}",
                        "Es wird weniger. Rechne minus: $a − $b", "$a − $b = ${cm(a - b)}",
                    )
                }
                1 -> {
                    val a = r.nextInt(12, 60)
                    val b = r.nextInt(5, 41)
                    Draft(
                        "Dein Turm ist ${cm(a)} hoch. Du baust noch ${cm(b)} drauf. Wie viele cm ist er jetzt hoch?", "${a + b}",
                        "Es wird mehr. Rechne plus: $a + $b", "$a + $b = ${cm(a + b)}",
                    )
                }
                2 -> {
                    val a = r.nextInt(12, 50)
                    val b = a + r.nextInt(5, 50)
                    Draft(
                        "Eine Blume ist ${cm(a)} hoch, ein Strauch ${cm(b)}. Wie viele cm ist der Strauch höher?", "${b - a}",
                        "Gesucht ist der Unterschied. Rechne minus: $b − $a", "$b − $a = ${cm(b - a)}",
                    )
                }
                3 -> {
                    val a = r.nextInt(2, 11) * 5
                    val b = r.nextInt(5, 50)
                    Draft(
                        "Du gehst ${m(a)} bis zur Ecke und dann noch ${m(b)}. Wie viele Meter gehst du insgesamt?", "${a + b}",
                        "Beide Wege zusammen. Rechne plus: $a + $b", "$a + $b = ${m(a + b)}",
                    )
                }
                else -> {
                    val a = r.nextInt(2, 10)
                    val b = r.nextInt(2, 11)
                    Draft(
                        "$a Bretter liegen nebeneinander. Jedes ist ${cm(b)} breit. Wie viele cm sind das zusammen?", "${a * b}",
                        "$a-mal die gleiche Breite. Rechne mal: $a × $b", "$a × $b = ${cm(a * b)}",
                    )
                }
            }
        }
    }

    // --- Umfang und Fläche ---

    private val AREA_UNITS = listOf("mm²", "cm²", "dm²", "m²", "a", "ha", "km²")

    private fun area(level: Int, r: Random): Draft {
        fun u(value: Any, unit: String) = "$value\u00A0$unit"
        val unit = listOf("mm", "cm", "dm", "m")[r.nextInt(4)]
        return when (level) {
            1 -> {
                val a = r.nextInt(3, 10)
                val b = r.nextInt(2, 6)
                if (r.nextBoolean()) Draft(
                    "1 Kästchen = 1\u00A0cm². Wie viele cm² hat die Fläche?", "${a * b}",
                    "In einer Reihe sind $a Kästchen. Es gibt $b Reihen.", "$b · $a = ${u(a * b, "cm²")}", picture = Picture.AreaGrid(a, b, area = true),
                ).by("In einer Reihe sind $a Kästchen, es gibt $b Reihen", "$b · $a = ${a * b} cm²") else Draft(
                    "1 Kästchen ist 1\u00A0cm breit. Wie viele cm hat der Umfang?", "${2 * (a + b)}",
                    "Geh einmal außen herum und zähl alle vier Seiten zusammen: $a + $b + $a + $b.",
                    "$a + $b + $a + $b = ${u(2 * (a + b), "cm")}", picture = Picture.AreaGrid(a, b, area = false),
                ).by("Länge plus Breite: $a + $b = ${a + b}", "Alles zweimal: 2 · ${a + b} = ${2 * (a + b)} cm")
            }
            2, 3 -> {
                val perimeter = level == 2
                // Jede dritte Aufgabe hat eine Seite mit Komma.
                val half = if (r.nextInt(3) == 0) BigDecimal("0.5") else BigDecimal.ZERO
                val b = r.nextInt(2, 10)
                val square = r.nextInt(3) == 0
                val a = (if (square) b else r.nextInt(b + 1, 13)).toBigDecimal() + if (square && !perimeter) BigDecimal.ZERO else half
                val bb = if (square) a else b.toBigDecimal()
                val shape = if (square) "Quadrat" else "Rechteck"
                val picture = Picture.Rectangle(a.toFloat(), bb.toFloat(), u(show(a), unit), if (square) "" else u(b, unit), area = !perimeter)
                if (perimeter) {
                    val answer = show((a + bb) * BigDecimal(2))
                    Draft(
                        "Wie lang ist der Umfang vom $shape in $unit?", answer,
                        if (square) "Alle 4 Seiten sind gleich lang: 4 · ${show(a)}" else "Zähl Länge und Breite zusammen: ${show(a)} + $b. Nimm das mal 2.",
                        if (square) "U = 4 · ${show(a)} = ${u(answer, unit)}" else "U = 2 · (${show(a)} + $b) = ${u(answer, unit)}", picture = picture,
                    ).by(*(if (square) arrayOf("Alle 4 Seiten sind gleich lang", "4 · ${show(a)} = $answer $unit") else arrayOf("Länge plus Breite: ${show(a)} + $b = ${show(a + bb)}", "Alles zweimal: 2 · ${show(a + bb)} = $answer $unit")))
                } else {
                    val answer = show(a * bb)
                    Draft(
                        "Wie groß ist die Fläche vom $shape in $unit²?", answer,
                        if (square) "Seite mal Seite: ${show(a)} · ${show(a)}" else "Länge mal Breite: ${show(a)} · $b",
                        "A = ${show(a)} · ${show(bb)} = ${u(answer, "$unit²")}", picture = picture,
                    ).by("${if (square) "Fläche heißt Seite mal Seite" else "Fläche heißt Länge mal Breite"}", "${show(a)} · ${show(bb)} = $answer $unit²")
                }
            }
            4 -> {
                val steps = if (r.nextInt(3) == 0) 2 else 1
                val small = r.nextInt(AREA_UNITS.size - steps)
                val lower = AREA_UNITS[small]
                val upper = AREA_UNITS[small + steps]
                val places = r.nextInt(3)
                val big = BigDecimal.valueOf(r.nextLong(1, if (steps == 2) 20 else 60) * listOf(1, 10, 100)[places] + if (places == 0) 0 else r.nextLong(1, 10), places)
                val little = big.movePointRight(2 * steps)
                val times = if (steps == 2) 10_000 else 100
                val factor = if (steps == 2) "mal 100 und noch einmal mal 100" else "mal 100"
                if (r.nextBoolean()) Draft(
                    "${u(show(big), upper)} = ?\u00A0$lower", show(little),
                    "In die kleinere Einheit: $factor. Das Komma rutscht ${2 * steps} Stellen nach rechts.", "${u(show(big), upper)} = ${u(show(little), lower)}",
                ).by("1 $upper = $times $lower, also mal $times", "${show(big)} · $times = ${show(little)} $lower") else Draft(
                    "${u(show(little), lower)} = ?\u00A0$upper", show(big),
                    "In die größere Einheit: ${factor.replace("mal 100", "durch 100")}. Das Komma rutscht ${2 * steps} Stellen nach links.",
                    "${u(show(little), lower)} = ${u(show(big), upper)}",
                ).by("$times $lower = 1 $upper, also durch $times", "${show(little)} : $times = ${show(big)} $upper")
            }
            5 -> {
                val a = r.nextInt(2, 13)
                val b = r.nextInt(2, 13)
                when (r.nextInt(3)) {
                    0 -> Draft(
                        "Ein Rechteck hat ${u(a * b, "$unit²")} Fläche. Eine Seite ist ${u(a, unit)} lang. Wie lang ist die andere in $unit?", "$b",
                        "Fläche = Seite mal Seite. Rechne also ${a * b} : $a.", "${a * b} : $a = ${u(b, unit)}",
                    ).by("Die Fläche ist Seite mal Seite", "${a * b} : $a = $b $unit")
                    1 -> (a * 2 + r.nextInt(2)).let {
                        Draft(
                            "Ein Quadrat hat ${u(4 * it, unit)} Umfang. Wie lang ist eine Seite in $unit?", "$it",
                            "Ein Quadrat hat 4 gleich lange Seiten. Rechne ${4 * it} : 4.", "${4 * it} : 4 = ${u(it, unit)}",
                        ).by("Der Umfang ist 4 mal die Seite", "${4 * it} : 4 = $it $unit")
                    }
                    else -> Draft(
                        "Ein Rechteck hat ${u(2 * (a + b), unit)} Umfang. Eine Seite ist ${u(a, unit)} lang. Wie lang ist die andere in $unit?", "$b",
                        "Der halbe Umfang ist Länge plus Breite: ${2 * (a + b)} : 2 = ${a + b}. Zieh dann $a ab.",
                        "${2 * (a + b)} : 2 = ${a + b} und ${a + b} − $a = ${u(b, unit)}",
                    ).by("Länge plus Breite: ${2 * (a + b)} : 2 = ${a + b}", "${a + b} − $a = $b $unit")
                }
            }
            else -> {
                fun around(a: Int, b: Int, unit: String, thing: String, ask: String) = Draft(
                    "$thing ist ${u(a, unit)} lang und ${u(b, unit)} breit. $ask", "${2 * (a + b)}",
                    "Es geht einmal rundherum. Du brauchst also den Umfang: 2 · ($a + $b)", "Umfang: 2 · ($a + $b) = ${u(2 * (a + b), unit)}",
                ).by("Einmal rundherum ist der Umfang", "Länge plus Breite: $a + $b = ${a + b}", "Alles zweimal: 2 · ${a + b} = ${2 * (a + b)} $unit")
                fun inside(a: Int, b: Int, thing: String, side: String, ask: String) = Draft(
                    "$thing ist ${u(a, "m")} lang und ${u(b, "m")} $side. $ask", "${a * b}",
                    "Es geht um alles, was innen ist. Du brauchst also die Fläche: $a · $b", "Fläche: $a · $b = ${u(a * b, "m²")}",
                ).by("Alles innen ist die Fläche: Länge mal ${if (side == "hoch") "Höhe" else "Breite"}", "$a · $b = ${a * b} m²")
                val b = r.nextInt(3, 9)
                val a = r.nextInt(b + 1, 13)
                when (r.nextInt(6)) {
                    0 -> around(a + 5, b + 5, "m", "Ein Garten", "Wie viele Meter Zaun braucht man rundherum?")
                    1 -> around(a * 5, b * 5, "cm", "Ein Bild", "Wie viele cm Leiste braucht man für den Rahmen?")
                    2 -> around(a * 10, b * 10, "m", "Ein Sportplatz", "Du läufst einmal rundherum. Wie viele Meter sind das?")
                    3 -> inside(a, b, "Ein Zimmer", "breit", "Wie viele m² Teppich braucht man?")
                    4 -> inside(a, 3, "Eine Wand", "hoch", "Wie viele m² werden gestrichen?")
                    else -> {
                        val price = r.nextInt(2, 6) * 5
                        Draft(
                            "Ein Boden ist ${u(a, "m")} lang und ${u(b, "m")} breit. 1\u00A0m² Holz kostet ${u(price, "€")}. Wie viel Euro kostet der Boden?", "${a * b * price}",
                            "Rechne zuerst die Fläche aus: $a · $b. Nimm sie dann mal $price.", "$a · $b = ${u(a * b, "m²")} und ${a * b} · $price = ${a * b * price} €",
                        ).by("Fläche: $a · $b = ${a * b} m²", "Preis: ${a * b} · $price = ${a * b * price} €")
                    }
                }
            }
        }
    }

    // --- Uhrzeit ---

    private fun time(h: Int, m: Int) = "$h:${"$m".padStart(2, '0')}"

    private fun clock(level: Int, r: Random): Draft {
        val h = r.nextInt(1, 13)
        val next = h % 12 + 1
        fun read(minute: Int, answer: String, wrong: List<String>, tip: String, solution: String, question: String = "Wie spät ist es?") = Draft(
            question, answer, tip, solution, (wrong.filter { it != answer }.distinct().shuffled(r).take(2) + answer).shuffled(r), Picture.Clock(h, minute),
        )
        return when (level) {
            1 -> read(
                0, "$h Uhr", listOf("$next Uhr", "${(h + 10) % 12 + 1} Uhr", "${(h + 5) % 12 + 1} Uhr"),
                "Der große Zeiger steht auf 12: volle Stunde. Der kleine Zeiger zeigt die Stunde.", "$h Uhr",
            )
            2 -> read(
                30, "halb $next", listOf("halb $h", "halb ${next % 12 + 1}", "$h Uhr"),
                "Der große Zeiger steht auf 6: halbe Stunde. Der kleine Zeiger ist auf dem Weg zur nächsten Zahl.",
                "halb $next: Die Stunde bis $next Uhr ist halb vorbei",
            )
            3 -> if (r.nextBoolean()) read(
                15, "Viertel nach $h", listOf("Viertel vor $h", "Viertel nach $next", "Viertel vor $next"),
                "Der große Zeiger steht auf 3: Es ist eine Viertelstunde nach der vollen Stunde.", "Viertel nach $h, also ${time(h, 15)}",
            ) else read(
                45, "Viertel vor $next", listOf("Viertel vor $h", "Viertel nach $next", "Viertel nach $h"),
                "Der große Zeiger steht auf 9: Es fehlt noch eine Viertelstunde bis zur vollen Stunde.", "Viertel vor $next, also ${time(h, 45)}",
            )
            4 -> {
                val m = r.nextInt(1, 12) * 5
                read(
                    m, time(h, m), listOf(time(m / 5, h * 5 % 60), time(next, m), time(h, (m + 5) % 60), time(h, m - 5)),
                    "Der kleine Zeiger zeigt die Stunde. Beim großen Zeiger zählst du in Fünferschritten ab der 12.",
                    "${time(h, m)}: Der große Zeiger steht auf ${m / 5}, das sind $m Minuten",
                )
            }
            5 -> {
                val hour = r.nextInt(1, 12)
                val m = r.nextInt(4) * 15
                val part = if (hour < 6) "Nachmittag" else "Abend"
                val answer = time(hour + 12, m)
                val wrong = listOf(time(hour, m), time(hour + 10, m), time(if (hour < 11) hour + 13 else hour + 11, m)).shuffled(r).take(2)
                Draft(
                    "Es ist $part. Wie spät ist es?", answer, "Nach 12 Uhr mittags zählst du weiter: 1 Uhr ist 13 Uhr. Rechne also 12 dazu.",
                    "$answer Uhr: $hour + 12 = ${hour + 12}", (wrong + answer).shuffled(r), Picture.Clock(hour, m),
                )
            }
            else -> {
                val start = r.nextInt(7 * 12, 19 * 12) * 5
                val length = r.nextInt(1, 13) * 5
                val end = start + length
                val from = time(start / 60, start % 60)
                val to = time(end / 60, end % 60)
                val toHour = 60 - start % 60
                Draft(
                    "Wie viele Minuten sind es von $from bis $to?", "$length",
                    when {
                        length == 60 -> "Das ist genau 1 Stunde. Wie viele Minuten hat eine Stunde?"
                        start / 60 == end / 60 -> "Es ist die gleiche Stunde. Rechne ${end % 60} − ${start % 60}."
                        end % 60 == 0 -> "Wie viele Minuten fehlen von $from bis zur vollen Stunde?"
                        else -> "Bis ${time(end / 60, 0)} sind es $toHour Minuten, dann noch ${end % 60} Minuten."
                    },
                    "$length Minuten, von $from bis $to",
                )
            }
        }
    }

    // --- Geld ---

    /** Dinge zum Einkaufen mit passenden Preisen in Euro. */
    private val SHOP = listOf(
        "Ein Heft" to 1..4, "Ein Eis" to 2..4, "Ein Ball" to 8..20, "Ein Buch" to 9..25,
        "Eine Kappe" to 8..20, "Ein Spiel" to 12..35, "Eine Puppe" to 15..40, "Eine Tasche" to 20..45,
    )

    private fun money(level: Int, r: Random): Draft = when (level) {
        1, 2 -> {
            val unit = if (level == 1) "c" else "€"
            val values = generateSequence { List(r.nextInt(3, 7)) { listOf(1, 2, 5, 10, 20, 50)[r.nextInt(6)] } }.first { it.sum() <= 100 }.sortedDescending()
            val sum = values.joinToString(" + ")
            Draft(
                if (level == 1) "Wie viel Cent sind das?" else "Wie viel Euro sind das?", "${values.sum()}",
                "Fang mit dem größten Wert an: $sum", "$sum = ${values.sum()}\u00A0$unit",
                picture = Picture.Money(values.map { if (level == 1) it else it * 100 }),
            )
        }
        3 -> {
            fun show(cents: Int) = listOfNotNull((cents / 100).takeIf { it > 0 }?.let { "$it\u00A0€" }, (cents % 100).takeIf { it > 0 }?.let { "$it\u00A0c" }).joinToString(" ")
            val e = r.nextInt(1, 10)
            val (a, b, tip) = when (r.nextInt(4)) {
                0 -> r.nextInt(1, 4).let { Triple("${it * 100}\u00A0c" to it * 100, "$it\u00A0€" to it * 100, "1 € hat 100 c.") }
                1 -> (r.nextInt(2, 20) * 5).let { Triple("$it\u00A0c" to it, "1\u00A0€" to 100, "1 € hat 100 c.") }
                2 -> {
                    val (x, y) = (1..19).shuffled(r).map { e * 100 + it * 5 }
                    Triple(show(x) to x, show(y) to y, "Die Euro sind gleich. Schau auf die Cent.")
                }
                else -> (e * 100 + r.nextInt(1, 20) * 5).let { Triple(show(it) to it, show(e * 100 + 100) to e * 100 + 100, "Schau zuerst auf die Euro.") }
            }
            val (left, right) = if (r.nextBoolean()) a to b else b to a
            val sign = if (left.second < right.second) "<" else if (left.second > right.second) ">" else "="
            Draft("${left.first}  ?  ${right.first}", sign, tip, "${left.first} $sign ${right.first}", listOf("<", "=", ">"))
        }
        4 -> {
            val c = if (r.nextBoolean()) r.nextInt(1, 20) * 5 else r.nextInt(1, 100)
            Draft("$c c + ? c = 1 €", "${100 - c}", "1 € hat 100 c. Wie viel fehlt von $c bis 100?", "$c c + ${100 - c} c = 1 €")
        }
        5 -> {
            val (x, y) = SHOP.shuffled(r)
            val a = r.nextInt(x.second.first, x.second.last + 1)
            val b = r.nextInt(y.second.first, y.second.last + 1)
            Draft(
                "${x.first} kostet $a\u00A0€, ${y.first.replaceFirstChar { it.lowercase() }} kostet $b\u00A0€. Wie viel Euro kostet beides zusammen?", "${a + b}",
                "Rechne plus: $a + $b. ${Fact.fromKey("$a+$b")!!.hint()}", "$a € + $b € = ${a + b} €",
            )
        }
        else -> {
            val (thing, prices) = SHOP[r.nextInt(SHOP.size)]
            val price = r.nextInt(prices.first, prices.last + 1)
            val paid = listOf(5, 10, 20, 50, 100).filter { it > price }.take(2).let { it[r.nextInt(it.size)] }
            Draft(
                "$thing kostet $price\u00A0€. Du zahlst mit $paid\u00A0€. Wie viel Euro bekommst du zurück?", "${paid - price}",
                "Rechne minus: $paid − $price. Oder zähl von $price bis $paid weiter.", "$paid € − $price € = ${paid - price} €",
            )
        }
    }

    // --- Prozente ---

    private fun pct(p: Any) = "$p\u00A0%"

    /** Prozente, die ein einfacher Bruch sind. */
    private val PERCENT_FRACTIONS = listOf(
        10 to "1/10", 20 to "1/5", 25 to "1/4", 30 to "3/10", 40 to "2/5", 50 to "1/2", 60 to "3/5", 70 to "7/10", 75 to "3/4", 80 to "4/5", 90 to "9/10",
    )

    /** Ein Grundwert (10 bis höchstens etwa [max]), bei dem [p] Prozent eine ganze Zahl sind. */
    private fun whole(p: Int, r: Random, max: Int = 400): Int {
        val step = (1..100).first { it * p % 100 == 0 }
        return step * r.nextInt((10 + step - 1) / step, minOf(max / step, 40) + 1)
    }

    /** Rechenweg für „[p] % von [all]“: einfache Prozente über den Bruch, sonst über 1 %. */
    private fun percentOf(p: Int, all: Int, unit: String): Array<String> {
        val part = all * p / 100
        val easy = mapOf(1 to ("ein Hundertstel" to 100), 10 to ("ein Zehntel" to 10), 25 to ("ein Viertel" to 4), 50 to ("die Hälfte" to 2))[p]
        if (easy != null) return arrayOf("$p % ist ${easy.first}, also durch ${easy.second}", "$all : ${easy.second} = $part$unit")
        val one = show(BigDecimal.valueOf(all.toLong(), 2))
        return arrayOf("1 % sind $all : 100 = $one", "$p % sind $p · $one = $part$unit")
    }

    private fun percent(level: Int, r: Random): Draft = when (level) {
        1 -> {
            val p = if (r.nextBoolean()) r.nextInt(1, 20) * 5 else r.nextInt(1, 100)
            val wrong = listOf(100 - p, p + 10, p - 10, p + 5, p - 5).filter { it in 1..99 && it != p }.distinct().shuffled(r).take(2)
            Draft(
                "Wie viel Prozent sind angemalt?", pct(p), "Es sind 100 Kästchen. Eine volle Reihe sind 10 %, ein Kästchen ist 1 %.",
                "${pct(p)}: $p von 100 Kästchen", (wrong + p).shuffled(r).map { pct(it) }, Picture.HundredGrid(p),
            )
        }
        2 -> {
            val (fp, fraction) = PERCENT_FRACTIONS[r.nextInt(PERCENT_FRACTIONS.size)]
            val p = r.nextInt(1, 100)
            val decimal = show(BigDecimal.valueOf(p.toLong(), 2))
            when (r.nextInt(4)) {
                0 -> Draft(
                    "${pct(fp)} als Bruch?", fraction, "${pct(fp)} = $fp/100. Diesen Bruch kannst du kürzen.", "${pct(fp)} = $fraction",
                    (PERCENT_FRACTIONS.filter { it.first != fp }.shuffled(r).take(2).map { it.second } + fraction).shuffled(r),
                ).by("$fp % = $fp/100", "Kürzen durch ${100 / fraction.substringAfter('/').toInt()}: $fp/100 = $fraction")
                1 -> Draft("$fraction = ? %", "$fp", "Erweitere den Bruch auf Hundertstel: $fraction = ?/100", "$fraction = ${pct(fp)}").by("Nenner auf 100: 100 : ${fraction.substringAfter('/')} = ${100 / fraction.substringAfter('/').toInt()}, also beide Zahlen mal ${100 / fraction.substringAfter('/').toInt()}", "$fraction = $fp/100 = $fp %")
                2 -> Draft("${pct(p)} als Kommazahl?", decimal, "Prozent heißt Hundertstel: Teile $p durch 100. Das Komma rutscht 2 Stellen nach links.", "${pct(p)} = $decimal").by("$p % heißt $p/100", "$p : 100 = $decimal")
                else -> Draft("$decimal = ? %", "$p", "Rechne mal 100: Das Komma rutscht 2 Stellen nach rechts.", "$decimal = ${pct(p)}").by("Von der Kommazahl zu Prozent: mal 100", "$decimal · 100 = $p, also $p %")
            }
        }
        6 -> {
            val (thing, it) = listOf("Eine Hose" to "sie", "Ein Pullover" to "er", "Ein Spiel" to "es", "Eine Jacke" to "sie", "Ein Rucksack" to "er", "Eine Tasche" to "sie")[r.nextInt(6)]
            val p = listOf(10, 20, 25, 30, 40, 50)[r.nextInt(6)]
            val price = whole(p, r, max = 120)
            val off = price * p / 100
            Draft(
                "$thing kostet $price\u00A0€. Es gibt ${pct(p)} Rabatt. Wie viel Euro kostet $it jetzt?", "${price - off}",
                "Rechne zuerst den Rabatt aus: ${pct(p)} von $price €. Zieh ihn dann vom Preis ab.",
                "${pct(p)} Rabatt auf $price €: $price − $off = ${price - off} €",
            ).by("Rabatt: ${percentOf(p, price, "")[0]}", percentOf(p, price, " €")[1], "Neuer Preis: $price − $off = ${price - off} €")
        }
        else -> {
            val p = listOf(1, 5, 10, 15, 20, 25, 30, 40, 50, 60, 75, 80, 90)[r.nextInt(13)]
            val all = whole(p, r)
            val part = all * p / 100
            val unit = "\u00A0" + listOf("€", "kg", "m")[r.nextInt(3)]
            val one = show(BigDecimal.valueOf(all.toLong(), 2))
            when (level) {
                3 -> Draft(
                    "${pct(p)} von $all$unit = ?$unit", "$part",
                    when (p) {
                        1 -> "1 % ist ein Hundertstel: Teile $all durch 100."
                        10 -> "10 % ist ein Zehntel: Teile $all durch 10."
                        25 -> "25 % ist ein Viertel: Teile $all durch 4."
                        50 -> "50 % ist die Hälfte von $all."
                        else -> "Zuerst 1 %: $all : 100 = $one. Dann mal $p."
                    },
                    "${pct(p)} von $all$unit = $part$unit",
                ).by(*percentOf(p, all, unit))
                4 -> Draft(
                    "$part$unit von $all$unit = ? %", "$p", "Teile den Anteil durch das Ganze: $part : $all. Rechne dann mal 100.",
                    "$part$unit von $all$unit = ${pct(p)}",
                ).by("Anteil durch Ganzes: $part : $all = ${show(BigDecimal.valueOf(p.toLong(), 2))}", "Mal 100: ${show(BigDecimal.valueOf(p.toLong(), 2))} · 100 = $p %")
                else -> Draft(
                    "${pct(p)} sind $part$unit.\nWie viel$unit sind ${pct(100)}?", "$all",
                    if (p == 1) "100 % sind 100-mal so viel wie 1 %." else "Zuerst 1 %: $part : $p = $one. Dann mal 100.",
                    "${pct(100)} = $all$unit, wenn ${pct(p)} = $part$unit",
                ).by(if (p == 1) "100 % sind 100-mal so viel wie 1 %" else "1 % sind $part : $p = $one$unit", "100 % sind 100 · $one = $all$unit")
            }
        }
    }

    // --- Dezimalzahlen ---

    private val PLACES = listOf("Einer", "Zehntel", "Hundertstel", "Tausendstel")

    private fun decimals(level: Int, r: Random): Draft = when (level) {
        1 -> placeValue(r)
        2 -> numberLine(r)
        3 -> compare(r)
        4 -> order(r)
        else -> rounding(r)
    }

    private fun placeValue(r: Random): Draft {
        val digits = (1..9).shuffled(r).take(4)
        val number = "${digits[0]},${digits[1]}${digits[2]}${digits[3]}"
        val i = r.nextInt(1, 4)
        val order = "Nach dem Komma kommen Zehntel, Hundertstel, Tausendstel."
        return when (r.nextInt(3)) {
            0 -> Draft(
                "Welche Ziffer steht in $number bei den ${PLACES[i]}n?", "${digits[i]}", order,
                "${digits[i]}: In $number steht die ${digits[i]} bei den ${PLACES[i]}n",
            ).by("Nach dem Komma: ${(1..3).joinToString(", ") { "${digits[it]} ${PLACES[it]}" }}", "Bei den ${PLACES[i]}n steht ${digits[i]}")
            1 -> Draft(
                "Welchen Stellenwert hat die ${digits[i]} in $number?", PLACES[i], order,
                "${PLACES[i]}: Die ${digits[i]} steht an der $i. Stelle nach dem Komma", PLACES.drop(1),
            ).by("Nach dem Komma: ${(1..3).joinToString(", ") { "${digits[it]} ${PLACES[it]}" }}", "Die ${digits[i]} steht an der $i. Stelle: ${PLACES[i]}")
            else -> {
                // Eine Stelle fehlt oft – dort muss eine 0 hin.
                val used = listOf(0) + (1..3).shuffled(r).take(2).sorted()
                val value = used.fold(BigDecimal.ZERO) { sum, p -> sum + BigDecimal.valueOf(digits[p].toLong(), p) }
                val words = used.joinToString(" + ") { "${digits[it]} ${PLACES[it]}" }
                Draft("$words = ?", show(value), "Fehlt eine Stelle, schreibst du dort eine 0.", "$words = ${show(value)}").by("Vor dem Komma: ${digits[0]}", "Nach dem Komma: ${(1..used.last()).joinToString(", ") { "${if (it in used) digits[it] else 0} ${PLACES[it]}" }}", "Also ${show(value)}")
            }
        }
    }

    private fun numberLine(r: Random): Draft {
        val fine = r.nextBoolean()
        val step = if (fine) BigDecimal("0.01") else BigDecimal("0.1")
        val from = if (fine) BigDecimal.valueOf(r.nextInt(1, 99).toLong(), 1) else BigDecimal(r.nextInt(0, 20))
        val mark = r.nextInt(1, 10)
        val value = from + step * BigDecimal(mark)
        return Draft(
            "Welche Zahl zeigt der Pfeil?", show(value),
            "Zwischen ${show(from)} und ${show(from + step * BigDecimal.TEN)} sind 10 Schritte. Ein Schritt ist ${show(step)}.",
            "${show(value)}: $mark Schritte zu ${show(step)} nach ${show(from)}",
            picture = Picture.NumberLine(show(from), show(from + step * BigDecimal.TEN), mark),
        ).by("Von ${show(from)} bis ${show(from + step * BigDecimal.TEN)} sind es 10 Schritte: 1 Schritt ist ${show(step)}", "$mark · ${show(step)} = ${show(step * BigDecimal(mark))}", "${show(from)} + ${show(step * BigDecimal(mark))} = ${show(value)}")
    }

    private fun compare(r: Random): Draft {
        val whole = r.nextInt(0, 20)
        val a = decimal(r, whole..whole, r.nextInt(1, 4))
        val kind = r.nextInt(5)
        val right = when (kind) {
            0 -> show(a) + "0" // gleich groß, nur eine 0 angehängt
            1 -> show(decimal(r, whole + 1..whole + 1, r.nextInt(1, 3)))
            else -> show(decimal(r, whole..whole, r.nextInt(1, 4)))
        }
        val (x, y) = if (r.nextBoolean()) show(a) to right else right to show(a)
        val c = SchoolTask.number(x)!!.compareTo(SchoolTask.number(y)!!)
        val sign = if (c < 0) "<" else if (c > 0) ">" else "="
        val places = maxOf(x.substringAfter(',').length, y.substringAfter(',').length)
        fun fill(s: String) = s + "0".repeat(places - s.substringAfter(',').length)
        return Draft(
            "$x  ?  $y", sign, "Mach beide gleich lang: ${fill(x)} und ${fill(y)}. Vergleiche von links nach rechts.",
            "$x $sign $y", listOf("<", "=", ">"),
        ).by("Gleich lang machen: ${fill(x)} und ${fill(y)}", "Von links nach rechts vergleichen: ${fill(x)} $sign ${fill(y)}")
    }

    private fun order(r: Random): Draft {
        val whole = r.nextInt(0, 10)
        val numbers = generateSequence { decimal(r, whole..whole, r.nextInt(1, 4)) }.distinct().take(3).toList()
        val up = r.nextBoolean()
        fun line(l: List<BigDecimal>) = l.joinToString(if (up) " < " else " > ") { show(it) }
        val sorted = if (up) numbers.sorted() else numbers.sortedDescending()
        val wrong = listOf(
            listOf(sorted[1], sorted[0], sorted[2]), listOf(sorted[0], sorted[2], sorted[1]), listOf(sorted[2], sorted[1], sorted[0]),
        ).shuffled(r).take(2)
        return Draft(
            if (up) "Ordne: die kleinste Zahl zuerst." else "Ordne: die größte Zahl zuerst.", line(sorted),
            "Vergleiche zuerst die Zehntel, dann die Hundertstel. Mehr Ziffern heißt nicht größer!",
            line(sorted), (wrong + listOf(sorted)).shuffled(r).map { line(it) },
        ).by(
            "Gleich lang machen: ${numbers.joinToString(" und ") { it.setScale(numbers.maxOf { n -> n.scale() }).toPlainString().replace('.', ',') }}",
            "Der Größe nach: ${line(sorted)}",
        )
    }

    private fun rounding(r: Random): Draft {
        val to = r.nextInt(0, 3)
        val n = decimal(r, 0..30, r.nextInt(to + 1, 4))
        val result = n.setScale(to, RoundingMode.HALF_UP).toPlainString().replace('.', ',')
        val next = show(n).substringAfter(',')[to]
        return Draft(
            "Runde ${show(n)} auf ${PLACES[to]}.", result,
            "Schau auf die Ziffer rechts daneben: $next. Bei 0 bis 4 abrunden, bei 5 bis 9 aufrunden.",
            "${show(n)} ≈ $result",
        ).by("Rechts neben den ${PLACES[to]}n steht die $next", "${if (next < '5') "$next ist kleiner als 5, also abrunden" else "$next ist 5 oder mehr, also aufrunden"}", "${show(n)} ≈ $result")
    }

    // --- Rechnen mit Dezimalzahlen ---

    private fun calc(level: Int, r: Random): Draft {
        /** „21,50 = 21,5“: Nullen am Ende fallen weg. */
        fun short(long: String, n: BigDecimal) = if (long == show(n)) long else "$long = ${show(n)}"
        when (level) {
            1, 2 -> {
                var a = decimal(r, 1..40, r.nextInt(1, 4))
                var b = decimal(r, 0..40, r.nextInt(1, 4))
                if (level == 2 && a < b) { val t = a; a = b; b = t }
                if (a.compareTo(b) == 0) a += BigDecimal.ONE
                val sign = if (level == 1) "+" else "−"
                val result = if (level == 1) a + b else a - b
                val places = maxOf(a.scale(), b.scale())
                fun fill(n: BigDecimal) = n.setScale(places).toPlainString().replace('.', ',')
                val q = "${show(a)} $sign ${show(b)}"
                return Draft(q, show(result), "Schreib Komma unter Komma und fülle mit Nullen auf: ${fill(a)} $sign ${fill(b)}", "$q = ${show(result)}")
                    .by("Komma unter Komma, mit Nullen auffüllen: ${fill(a)} und ${fill(b)}", "${fill(a)} $sign ${fill(b)} = ${short(fill(result), result)}")
            }
            3 -> {
                val a = decimal(r, 0..20, r.nextInt(1, 4))
                val zeros = r.nextInt(1, 4)
                val factor = BigDecimal.TEN.pow(zeros)
                val q = "${show(a)} · ${factor.toPlainString()}"
                return Draft(
                    q, show(a * factor), "Das Komma rutscht $zeros ${if (zeros == 1) "Stelle" else "Stellen"} nach rechts. Fehlt eine Ziffer, kommt eine 0 dazu.",
                    "$q = ${show(a * factor)}",
                ).by("Mal ${factor.toPlainString()}: Das Komma rutscht $zeros ${if (zeros == 1) "Stelle" else "Stellen"} nach rechts", "$q = ${show(a * factor)}")
            }
            else -> {
                val a = decimal(r, 0..9, if (level == 4) r.nextInt(1, 3) else 1)
                val b = if (level == 4) BigDecimal(r.nextInt(2, 10)) else decimal(r, 0..2, r.nextInt(1, 3))
                val places = a.scale() + b.scale()
                val q = "${show(a)} · ${show(b)}"
                return Draft(
                    q, show(a * b),
                    "Rechne zuerst ohne Komma: ${a.unscaledValue()} · ${b.unscaledValue()}. Das Ergebnis bekommt $places ${if (places == 1) "Nachkommastelle" else "Nachkommastellen"}.",
                    "$q = ${show(a * b)}",
                ).by("Ohne Komma: ${a.unscaledValue()} · ${b.unscaledValue()} = ${a.unscaledValue() * b.unscaledValue()}", "Mit $places ${if (places == 1) "Nachkommastelle" else "Nachkommastellen"}: ${short((a * b).toPlainString().replace('.', ','), a * b)}")
            }
        }
    }

    // --- Längenmaße ---

    private class Units(val big: String, val small: String, val factor: Int)

    private val UNITS = listOf(
        Units("cm", "mm", 10), Units("dm", "cm", 10), Units("m", "dm", 10), Units("dm", "mm", 100),
        Units("m", "cm", 100), Units("m", "mm", 1000), Units("km", "m", 1000),
    )

    private fun lengths(level: Int, r: Random): Draft {
        val u = UNITS[r.nextInt(UNITS.size)]
        val f = BigDecimal(u.factor)
        val rule = "1 ${u.big} = ${u.factor} ${u.small}."
        fun toSmall(n: BigDecimal) = Draft(
            "${show(n)} ${u.big} = ? ${u.small}", show(n * f), "$rule In die kleinere Einheit rechnest du mal ${u.factor}.",
            "${show(n)} ${u.big} = ${show(n * f)} ${u.small}",
        ).by("1 ${u.big} = ${u.factor} ${u.small}, also mal ${u.factor}", "${show(n)} · ${u.factor} = ${show(n * f)} ${u.small}")
        fun toBig(n: BigDecimal) = Draft(
            "${show(n * f)} ${u.small} = ? ${u.big}", show(n), "$rule In die größere Einheit rechnest du durch ${u.factor}.",
            "${show(n * f)} ${u.small} = ${show(n)} ${u.big}",
        ).by("${u.factor} ${u.small} = 1 ${u.big}, also durch ${u.factor}", "${show(n * f)} : ${u.factor} = ${show(n)} ${u.big}")
        return when (level) {
            1 -> toSmall(BigDecimal(r.nextInt(2, 40)))
            2 -> toBig(BigDecimal(r.nextInt(2, 40)))
            3 -> {
                val n = decimal(r, 0..12, r.nextInt(1, u.factor.toString().length))
                if (r.nextBoolean()) toSmall(n) else toBig(n)
            }
            else -> {
                val big = r.nextInt(1, 13)
                val small = r.nextInt(1, u.factor)
                val total = big * u.factor + small
                val left = "$big ${u.big} $small ${u.small}"
                if (r.nextBoolean()) Draft("$left = ? ${u.small}", "$total", "$rule Also $big ${u.big} = ${big * u.factor} ${u.small}, dann noch $small ${u.small} dazu.", "$left = $total ${u.small}").by("$big ${u.big} = ${big * u.factor} ${u.small}", "${big * u.factor} + $small = $total ${u.small}")
                else {
                    val n = show(BigDecimal(total).divide(f))
                    Draft("$left = ? ${u.big}", n, "$rule Rechne zuerst alles in ${u.small}: $total ${u.small}. Dann durch ${u.factor}.", "$left = $n ${u.big}").by("$big ${u.big} = ${big * u.factor} ${u.small}", "${big * u.factor} + $small = $total ${u.small}", "$total : ${u.factor} = $n ${u.big}")
                }
            }
        }
    }

    // --- Normale, Parallele, Normalabstand ---

    private fun geometry(level: Int, r: Random): Draft = when (level) {
        1 -> {
            val angle = r.nextInt(0, 12) * 15
            val kind = r.nextInt(3)
            val turn = when (kind) { 0 -> 0; 1 -> 90; else -> listOf(35, 50, 65, 115, 130, 145)[r.nextInt(6)] }
            val answers = listOf("parallel", "normal", "weder noch")
            val why = listOf(
                "Sie haben überall den gleichen Abstand", "Sie schneiden einander im rechten Winkel", "Sie schneiden einander, aber nicht im rechten Winkel",
            )
            Draft(
                "Wie liegen g und h zueinander?", answers[kind],
                "Parallel: überall gleicher Abstand. Normal: rechter Winkel (90°). Sonst: weder noch.",
                "„${answers[kind]}“. ${why[kind]}", answers, Picture.TwoLines(angle, angle + turn),
            )
        }
        2 -> if (r.nextInt(3) == 0) {
            val right = r.nextInt(3)
            val names = listOf("a", "b", "c")
            Draft(
                "Welche Strecke ist der Normalabstand von P zu g?", names[right],
                "Der Normalabstand steht im rechten Winkel auf g und ist die kürzeste Strecke.",
                "${names[right]}: Diese Strecke steht im rechten Winkel auf g", names,
                Picture.ThreeDistances(right, listOf(-20, -10, 0, 10, 20)[r.nextInt(5)]),
            )
        } else {
            val upright = r.nextBoolean()
            val distance = r.nextInt(2, if (upright) 8 else 6)
            val lines = r.nextBoolean()
            Draft(
                (if (lines) "Wie groß ist der Normalabstand von g und h?" else "Wie groß ist der Normalabstand von P zu g?") + "\n1 Kästchen = 1 cm",
                "$distance cm", "Zähl die Kästchen im rechten Winkel zu g, nicht schräg.", "$distance cm",
                (maxOf(1, distance - r.nextInt(0, 3)).let { it..it + 2 }).map { "$it cm" },
                picture = Picture.DistanceGrid(upright, distance, lines),
            )
        }
        else -> {
            val s = STATEMENTS[r.nextInt(STATEMENTS.size)]
            val answer = if (s.second) "richtig" else "falsch"
            Draft(s.first, answer, "Mach dir eine kleine Skizze oder schau bei „So geht's“ nach.", "„$answer“. ${s.third}", listOf("richtig", "falsch"))
        }
    }

    val STATEMENTS = listOf(
        Triple("Eine Normale steht im rechten Winkel auf die Gerade.", true, "Normal heißt: im Winkel von 90°"),
        Triple("Parallele Geraden schneiden einander.", false, "Parallele Geraden schneiden einander nie"),
        Triple("Ein rechter Winkel hat 90°.", true, "Zwei normale Geraden bilden 90°-Winkel"),
        Triple("Der Normalabstand ist die kürzeste Entfernung von einem Punkt zu einer Geraden.", true, "Jede schräge Strecke ist länger"),
        Triple("Parallele Geraden haben überall den gleichen Normalabstand.", true, "Darum treffen sie einander nie"),
        Triple("Der Normalabstand wird schräg zur Geraden gemessen.", false, "Er wird im rechten Winkel gemessen"),
        Triple("Das Zeichen ∥ bedeutet „ist parallel zu“.", true, "g ∥ h heißt: g ist parallel zu h"),
        Triple("Das Zeichen ⊥ bedeutet „ist parallel zu“.", false, "⊥ heißt „ist normal auf“"),
        Triple("Zwei Geraden, die beide normal auf g stehen, sind zueinander parallel.", true, "Beide stehen im gleichen Winkel auf g"),
        Triple("Ist g parallel zu h und h parallel zu k, dann ist g auch parallel zu k.", true, "Alle drei haben die gleiche Richtung"),
        Triple("Normale Geraden schneiden einander im Winkel von 45°.", false, "Es sind 90°"),
        Triple("Liegt ein Punkt auf der Geraden, dann ist sein Normalabstand 0 cm.", true, "Er ist ja schon auf der Geraden"),
        Triple("Zu einer Geraden gibt es nur eine einzige Normale.", false, "Durch jeden Punkt der Geraden geht eine Normale"),
        Triple("Parallele Geraden müssen waagrecht sein.", false, "Sie können in jede Richtung gehen, nur beide gleich"),
        Triple("Ist g parallel zu h und k normal auf g, dann ist k auch normal auf h.", true, "g und h haben die gleiche Richtung"),
    )
}
