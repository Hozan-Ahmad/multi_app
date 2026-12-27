package com.multiapp.einmaleins

import java.math.BigDecimal
import java.math.RoundingMode

/** Ein typisches falsches Ergebnis und ein Satz dazu, der immer stimmt, egal wie das Kind gerechnet hat. */
data class Slip(val answer: String, val text: String)

/** Erkennt typische Fehler der Mittelschule. Alle Zahlen kommen aus Frage und Bild der Aufgabe. */
object Slips {
    /** Der Satz zur falschen Antwort [input]; null, wenn sie zu keinem typischen Fehler passt. */
    fun explain(task: Task, input: String): String? {
        if (task !is SchoolTask || task.isRight(input)) return null
        return slips(task).firstOrNull { same(task, it.answer, input) }?.text
    }

    /** Der Satz für den Bildschirm; „Zu 12:“ davor, sonst liest man ihn als Satz über die richtige Lösung. */
    fun note(task: Task, input: String): String? = explain(task, input)?.let { text ->
        val mine = input.trimEnd(',')
        if (isSign(mine) || plain(text).startsWith("$mine ")) text else "Zu $mine: $text"
    }

    /** Wie [note], aber nur, wenn der Satz die Lösung nicht verrät. */
    fun hint(task: Task, input: String): String? = note(task, input)?.takeIf { !reveals(task as SchoolTask, explain(task, input)!!) }

    /** „Zu <:“ wäre nicht zu lesen. */
    private fun isSign(input: String) = input in listOf("<", "=", ">")

    internal fun reveals(task: SchoolTask, text: String): Boolean =
        Regex("(?<![\\d,/−$WHOLE_GAP])" + Regex.escape(plain(task.answer)) + "(?![\\d/x$WHOLE_GAP⁰¹²³⁴-⁹]|,\\d)").containsMatchIn(plain(text))

    private fun same(task: SchoolTask, slip: String, input: String): Boolean = when {
        task.choices != null -> plain(slip) == plain(input)
        task.op.hasSlash -> SchoolTask.sameFraction(input, slip)
        else -> SchoolTask.number(input)?.let { it.compareTo(SchoolTask.number(slip)) == 0 } ?: false
    }

    private fun plain(s: String) = s.replace('\u00A0', ' ')

    /** Alle typischen Fehler zu einer Aufgabe, der genaueste zuerst. */
    internal fun slips(task: SchoolTask): List<Slip> {
        val found = Finder(task).apply { collect() }.slips
        val minus = task.op.hasMinus || task.choices != null // sonst gibt es keine Minus-Taste
        return found.filter { !task.isRight(it.answer) && (minus || !it.answer.startsWith("−")) }.map { it.copy(text = CALCULATION.replace(it.text, "\u00A0$1\u00A0")) }
    }

    /** Eine Rechnung soll nicht mittendrin umbrechen. */
    private val CALCULATION = Regex("(?<=[\\dx°²]) ([+−·:]) (?=[\\d(−x])")
    private const val ONLY_WHOLES = "Das kommt heraus, wenn man nur die Ganzen malnimmt. Auch der Bruch wird malgenommen."
    private const val HIGH = "⁰¹²³⁴⁵⁶⁷⁸⁹"
    private val MILLIMETERS = mapOf("mm" to 1, "cm" to 10, "dm" to 100, "m" to 1000, "km" to 1_000_000).mapValues { BigDecimal(it.value) }

    private class Finder(private val task: SchoolTask) {
        val slips = mutableListOf<Slip>()
        private val q = plain(task.question)
        private val picture = task.picture
        private val level = task.level

        /** Alle Zahlen der Frage ohne Vorzeichen. */
        private val n: List<BigDecimal> = Regex("\\d+(?:,\\d+)?").findAll(q).map { SchoolTask.number(it.value)!! }.toList()
        private fun match(pattern: String): List<String>? = Regex(pattern).find(q)?.groupValues?.drop(1)

        private fun add(answer: String, text: String) { slips += Slip(answer, text) }
        private fun add(answer: Int, text: String) = add(show(answer), text)
        private fun add(answer: BigDecimal, text: String) = add(show(answer), text)
        private fun show(x: Int) = "$x".replace('-', '−')
        private fun show(x: BigDecimal) = x.stripTrailingZeros().toPlainString().replace('.', ',').replace('-', '−')
        private fun euro(x: BigDecimal) = if (x.stripTrailingZeros().scale() > 0) x.setScale(2).toPlainString().replace('.', ',') else show(x)
        private fun high(x: Int) = "$x".map { HIGH[it.digitToInt()] }.joinToString("")
        private fun low(s: String) = s.map { HIGH.indexOf(it) }.joinToString("").toInt()

        /** a : b, aber nur, wenn es höchstens zwei Kommastellen gibt. */
        private fun divide(a: BigDecimal, b: BigDecimal): BigDecimal? =
            if (b.signum() == 0) null else a.divide(b, 2, RoundingMode.DOWN).takeIf { (it * b).compareTo(a) == 0 }

        fun collect() {
            when (task.op) {
                Op.FRACTION_CALC -> fractionCalc()
                Op.MIXED_NUMBERS -> mixedNumbers()
                Op.RATIO -> { ratio(); if (level >= 4) place("Die Ziffern stimmen, aber nicht die Umrechnung.") }
                Op.CYLINDER -> { cylinder(); if (level != 1 && level != 5) place("Die Ziffern stimmen, aber das Komma steht falsch.") }
                Op.CIRCLE -> { circle(); if (level != 1 && level != 4) place("Die Ziffern stimmen, aber das Komma steht falsch.") }
                Op.FRACTIONS -> fractions()
                Op.NEGATIVES -> negatives()
                Op.EQUATIONS -> equations()
                Op.PERCENT -> percent()
                Op.EVERYDAY -> everyday()
                Op.AREA -> area()
                Op.VOLUME -> volume()
                Op.PYTHAGORAS -> pythagoras()
                Op.ANGLES -> angles()
                Op.DATA -> data()
                Op.DIVISIBILITY -> divisibility()
                Op.POWERS -> powers()
                Op.DECIMALS -> decimals()
                Op.DECIMAL_CALC -> { decimalCalc(); place("Die Ziffern stimmen, aber das Komma steht falsch.") }
                Op.LENGTHS -> { mixedLengths(); place("Die Ziffern stimmen, aber nicht die Umrechnungszahl.") }
                else -> {}
            }
        }

        /** Die richtigen Ziffern an der falschen Stelle: 0,34 oder 340 statt 3,4. */
        private fun place(text: String) {
            val right = SchoolTask.number(task.answer) ?: return
            if (right.signum() == 0) return
            for (k in listOf(-1, 1, -2, 2, -3, 3)) add(right.movePointRight(k), text)
        }

        /** „11 m 5 cm = ? m“: in die andere Einheit umgerechnet (1105) oder einfach 11,5 geschrieben. */
        private fun mixedLengths() {
            val (a, big, b, small, asked) = match("^(\\d+) (\\p{L}+) (\\d+) (\\p{L}+) = \\? (\\p{L}+)$") ?: return
            val total = BigDecimal(a) * MILLIMETERS.getValue(big) + BigDecimal(b) * MILLIMETERS.getValue(small)
            for (unit in listOf(big, small)) if (unit != asked) add(total.divide(MILLIMETERS.getValue(unit)), "Das ist die Länge in $unit. Gefragt ist die Länge in $asked.")
            for (x in listOf("$a,$b", "$a$b")) add(x, "$a und $b stehen nur nebeneinander. Rechne zuerst alles in die gleiche Einheit um.")
        }

        // --- Brüche ---

        private fun fractionCalc() {
            if (level == 1) return expandOrReduce()
            if (level == 2) return compareFractions()
            val (left, o, right) = match("^(\\S+) ([+−·:]) (\\S+) = \\?$") ?: return
            val (a, b) = SchoolTask.fraction(left)!!.let { it.first.toInt() to it.second.toInt() }
            val (c, d) = SchoolTask.fraction(right)!!.let { it.first.toInt() to it.second.toInt() }
            fun slip(top: Int, bottom: Int, text: String) { if (top > 0 && bottom > 0) add("$top/$bottom", text) }
            val common = b * d / gcf(b, d)
            when (o) {
                "+" -> {
                    slip(a + c, b + d, "Das kommt heraus, wenn man auch die Nenner addiert. Mach sie zuerst gleich.")
                    for (e in setOf(common, b * d)) slip(a + c, e, "Das kommt heraus, wenn man nur die Nenner gleich macht. Erweitere auch die Zähler.")
                }
                "−" -> {
                    slip(a - c, b - d, "Das kommt heraus, wenn man auch die Nenner subtrahiert. Mach sie zuerst gleich.")
                    for (e in setOf(common, b * d)) slip(a - c, e, "Das kommt heraus, wenn man nur die Nenner gleich macht. Erweitere auch die Zähler.")
                }
                "·" -> {
                    if (b == 1 || d == 1) slip(a * c, maxOf(b, d) * maxOf(a.takeIf { b == 1 } ?: 1, c.takeIf { d == 1 } ?: 1), "Das kommt heraus, wenn man auch den Nenner malnimmt. Der bleibt aber gleich.")
                    if (b == d) slip(a * c, b, "Das kommt heraus, wenn der Nenner gleich bleibt. Auch die Nenner werden malgenommen.")
                    slip(a * d, b * c, "Das kommt beim Teilen heraus. Beim Malnehmen brauchst du keinen Kehrwert.")
                }
                else -> {
                    slip(a * c, b * d, "Das kommt beim Malnehmen heraus. Beim Teilen nimmst du den Kehrwert.")
                    slip(b * c, a * d, "Zähler und Nenner sind vertauscht. Nur der zweite Bruch wird umgedreht.")
                }
            }
        }

        /** Ganze, Zähler und Nenner von „2 1/2“, „1/2“ oder „3“. */
        private fun parts(s: String): Triple<Int, Int, Int> {
            if ('/' !in s) return Triple(s.toInt(), 0, 1)
            val (n, d) = s.substringAfter(WHOLE_GAP).split("/").map { it.toInt() }
            return Triple(if (WHOLE_GAP in s) s.substringBefore(WHOLE_GAP).toInt() else 0, n, d)
        }

        private fun mixedNumbers() {
            fun slip(w: Int, n: Int, d: Int, text: String) {
                if (w >= 0 && n >= 0 && w + n > 0) add(if (n == 0) "$w" else if (w == 0) "$n/$d" else "$w$WHOLE_GAP$n/$d", text)
            }
            (picture as? Picture.MixedCircles)?.let { (w, n, d) ->
                slip(0, n, d, "Das ist nur der letzte Kreis. Die ganzen Kreise zählen auch.")
                slip(w, d - n, d, "Das ist der Teil, der weiß ist. Gefragt ist der angemalte Teil.")
                slip(w + 1, 0, 1, "Der letzte Kreis ist nicht ganz angemalt.")
                return
            }
            if (level == 2) {
                val (w, n, d) = parts(q.substringBefore(" ="))
                add(w * d, "Das sind nur die Ganzen. Der Zähler kommt noch dazu.")
                add(w + n, "Das kommt heraus, wenn man Ganze und Zähler addiert. Zuerst rechnest du die Ganzen mal den Nenner.")
                add(n, "Das ist nur der Zähler vom Bruch. Die Ganzen fehlen noch.")
                add("$w$n", "$w und $n stehen nur nebeneinander. Rechne zuerst die Ganzen mal den Nenner.")
                return
            }
            if (level == 3) {
                val (top, d) = match("(\\d+)/(\\d+) =")?.map { it.toInt() } ?: return
                add("$top/$d", "Der Wert stimmt. Gefragt sind aber Ganze und ein Bruch, der kleiner als 1 ist.")
                slip(top / d, 0, 1, "Das sind nur die Ganzen. Der Rest fehlt noch.")
                slip(top % d, top / d, d, "Ganze und Rest sind vertauscht.")
                return
            }
            val (x, o, y) = match("^([^ ]+) ([+−·]) ([^ ]+) = \\?$") ?: return
            val (w, a, b) = parts(x)
            val (v, c, d) = parts(y)
            val e = b * d / gcf(b, d)
            val left = a * e / b
            val right = c * e / d
            when (o) {
                "+" -> {
                    if (left + right >= e) slip(w + v, left + right - e, e, "Die Brüche ergeben zusammen ${if (left + right > e) "mehr als" else "genau"} 1 Ganzes. Das kommt noch zu den Ganzen dazu.")
                    slip(w + v, a + c, b + d, "Das kommt heraus, wenn man auch die Nenner addiert. " + if (b == d) "Der Nenner bleibt aber gleich." else "Mach sie zuerst gleich.")
                    slip(w + v, a + c, e, "Das kommt heraus, wenn man nur die Nenner gleich macht. Erweitere auch die Zähler.")
                    slip(w + v, 0, 1, "Das sind nur die Ganzen. Die Brüche kommen noch dazu.")
                }
                "−" -> {
                    if (a == 0) slip(w - v, c, d, "Das kommt heraus, wenn man nur die Ganzen abzieht. Auch der Bruch wird abgezogen.")
                    if (left < right) {
                        slip(w - v, left + e - right, e, "Das kommt heraus, wenn man beim Umwandeln die Ganzen nicht kleiner macht.")
                        slip(w - v, right - left, e, "Das kommt heraus, wenn man die Brüche vertauscht. Wandle zuerst 1 Ganzes um.")
                    }
                    if (a > 0 && a >= c && b > d) slip(w - v, a - c, b - d, "Das kommt heraus, wenn man auch die Nenner subtrahiert. Mach sie zuerst gleich.")
                    if (a > 0 && a >= c) slip(w - v, a - c, e, "Das kommt heraus, wenn man nur die Nenner gleich macht. Erweitere auch die Zähler.")
                    slip(w - v, 0, 1, "Das sind nur die Ganzen. Die Brüche fehlen noch.")
                }
                else -> when {
                    a == 0 || c == 0 -> if (a == 0) slip(w * v, c, d, ONLY_WHOLES) else slip(w * v, a, b, ONLY_WHOLES)
                    w == 0 || v == 0 -> slip(w + v, a * c, b * d, "Das kommt heraus, wenn man nur die Brüche malnimmt. Auch die Ganzen werden malgenommen.")
                    else -> slip(w * v, a * c, b * d, "Ganze und Brüche kann man beim Malnehmen nicht trennen. Wandle zuerst in Brüche um.")
                }
            }
        }

        private fun expandOrReduce() {
            match("^(\\d+)/(\\d+) = \\?/(\\d+)$")?.map { it.toInt() }?.let { (top, from, to) ->
                add(top, "Der Zähler ist gleich geblieben. Er ändert sich genauso wie der Nenner.")
                if (to > from) add(top + to - from, "Beim Erweitern wird malgenommen, nicht addiert.")
                else if (top + to - from > 0) add(top + to - from, "Beim Kürzen wird geteilt, nicht subtrahiert.")
            }
            task.choices?.filter { it != task.answer && SchoolTask.sameFraction(it, task.answer) }
                ?.forEach { add(it, "Der Wert stimmt, aber du kannst noch weiter kürzen.") }
        }

        private fun compareFractions() {
            val (a, b, c, d) = match("^(\\d+)/(\\d+) {2}\\? {2}(\\d+)/(\\d+)$")?.map { it.toInt() } ?: return
            if (a == c && b != d) add(if (b > d) ">" else "<", "Je größer der Nenner, desto kleiner sind die Stücke.")
        }

        private fun fractions() {
            if (level == 2) return compareFractions()
            match("^(\\d+)/(\\d+) [+−] (\\d+)/\\d+ = \\?$")?.map { it.toInt() }?.let { (_, d, _) ->
                task.choices.orEmpty().filter { it.endsWith("/${2 * d}") }.forEach { add(it, "Der Nenner bleibt gleich. Du rechnest nur mit den Zählern.") }
            }
            match("^(\\d+)/(\\d+) von (\\d+) = \\?$")?.map { it.toInt() }?.let { (top, d, all) -> add(all / d, "Das ist erst 1/$d davon. Nimm es noch mal $top.") }
        }

        // --- Negative Zahlen, Gleichungen ---

        private fun negatives() {
            if (level == 2) match("^(−?)(\\d+) {2}\\? {2}(−?)(\\d+)$")?.let { (s, a, t, b) ->
                if (s == "−" && t == "−") for (x in listOf("<", ">")) add(x, "Bei Minuszahlen ist es umgekehrt: Was weiter weg von 0 ist, ist kleiner.")
                else if (a != b || s != t) for (x in listOf("<", ">")) add(x, "Eine Minuszahl ist immer kleiner als eine Pluszahl.")
            }
            val right = SchoolTask.number(task.answer) ?: return
            if (level >= 3) match("^(−?\\d+) ([+−]) \\(?(−?\\d+)\\)?$")?.let { (x, o, y) ->
                val a = x.replace('−', '-').toInt()
                val b = y.replace('−', '-').toInt()
                when {
                    b < 0 && o == "−" -> add(a + b, "Das ist $x − ${-b}. Minus und Minus wird aber Plus.")
                    b < 0 -> add(a - b, "Das ist $x + ${-b}. Plus und Minus wird aber Minus.")
                    a < 0 && o == "+" -> for (s in listOf(1, -1)) add(s * (b - a), "Das kommt heraus, wenn man ${-a} und $b addiert. Von $x geht es aber $b nach rechts.")
                    a < 0 -> add(a + b, "Das ist $x + $b. Von $x geht es aber $b nach links.")
                }
            }
            if (right.signum() != 0 && level >= 3) add(right.negate(), "Die Zahl stimmt, aber das Vorzeichen nicht.")
            if (level == 6 && "Unterschied" in q && n.size == 2) add((n[0] - n[1]).abs(), "Zuerst geht es bis 0, dann noch weiter. Zähl beide Teile zusammen.")
        }

        private fun equations() {
            when (level) {
                1 -> match("^x ([+−]) (\\d+) = (\\d+)")?.let { (o, b, c) ->
                    if (o == "+") add(b.toInt() + c.toInt(), "Das ist $c + $b. Das Gegenteil von plus $b ist aber minus $b.")
                    else for (s in listOf(1, -1)) add(s * (c.toInt() - b.toInt()), "Das kommt beim Minusrechnen heraus. Das Gegenteil von minus $b ist aber plus $b.")
                }
                2 -> {
                    match("^(\\d+)x = (\\d+)")?.map { it.toInt() }?.let { (a, c) ->
                        add(c - a, "Das ist $c − $a. ${a}x heißt aber $a mal x, also musst du teilen.")
                        add(c * a, "Das ist $c · $a. Das Gegenteil von mal $a ist aber durch $a.")
                    }
                    match("^x : (\\d+) = (\\d+)")?.map { it.toInt() }?.let { (a, c) ->
                        divide(BigDecimal(c), BigDecimal(a))?.let { add(it, "Das ist $c : $a. Das Gegenteil von durch $a ist aber mal $a.") }
                        add(c + a, "Das ist $c + $a. Das Gegenteil von durch $a ist aber mal $a.")
                    }
                }
                3 -> match("^(\\d+)x ([+−]) (\\d+) = (\\d+)")?.let { (x, o, y, z) ->
                    val a = x.toInt(); val b = y.toInt(); val c = z.toInt()
                    val plus = o == "+"
                    add(if (plus) c - b else c + b, "Das ist erst ${a}x. Teile noch durch $a.")
                    divide(BigDecimal(if (plus) c + b else c - b), BigDecimal(a))?.let { add(it, "Das Gegenteil von ${if (plus) "plus $b ist minus $b" else "minus $b ist plus $b"}.") }
                }
                4 -> terms()
                5 -> {
                    val parts = match("^(\\d+)x = (\\d+)x \\+ (\\d+)") ?: match("^(\\d+)x − (\\d+) = (\\d+)x")?.let { (p, c, r) -> listOf(p, r, c) } ?: return
                    val (p, r, c) = parts.map { it.toInt() }
                    add(c, "Das ist erst ${p - r}x. Teile noch durch ${p - r}.")
                    divide(BigDecimal(c), BigDecimal(p + r))?.let { add(it, "Nimm auf beiden Seiten ${r}x weg, nicht dazu.") }
                }
            }
        }

        private fun terms() {
            val (x, o, y) = match("^(\\d+)x ([+−]) (\\d+)x = \\?$") ?: run {
                task.choices.orEmpty().filter { Regex("\\d+x").matches(it) }.forEach { add(it, "Zahlen mit x und Zahlen ohne x kann man nicht zusammenzählen.") }
                return
            }
            val a = x.toInt(); val b = y.toInt()
            for (c in task.choices.orEmpty()) when {
                c.endsWith("²") -> add(c, "x² gibt es nur bei x mal x. Beim ${if (o == "+") "Addieren" else "Subtrahieren"} bleibt es x.")
                'x' !in c -> add(c, "Die Zahl stimmt, aber das x fehlt.")
                c == "${a * b}x" -> add(c, "Das ist $a · $b. Hier steht aber ${if (o == "+") "plus" else "minus"}.")
                o == "−" && c == "${a + b}x" -> add(c, "Das ist $a + $b. Hier steht aber minus.")
            }
        }

        // --- Prozent und Alltag ---

        private fun percent() {
            when (level) {
                2 -> match("^(\\d+)/(\\d+) = \\? %$")?.let { (a, b) ->
                    add(a + b, "$a/$b ist nicht $a$b %. Mach zuerst Hundertstel daraus.")
                    add(a, "$a ist nur der Zähler. Mach zuerst Hundertstel daraus.")
                }
                3 -> add(n[1] - n[1] * n[0].movePointLeft(2), "Das ist der Rest. Gefragt ist der Anteil von ${show(n[0])} %.")
                4 -> {
                    add(n[0], "${show(n[0])} ist der Anteil, aber noch nicht in Prozent.")
                    SchoolTask.number(task.answer)?.let { add(BigDecimal(100) - it, "Das ist der andere Teil bis 100 %.") }
                }
                5 -> {
                    add(n[1] * n[0].movePointLeft(2), "Das sind ${show(n[0])} % von ${show(n[1])}. ${show(n[1])} ist aber schon der Anteil.")
                    divide(n[1] * BigDecimal(10), n[0])?.let { add(it, "Das sind erst 10 %. Gesucht sind 100 %.") }
                    divide(n[1], n[0])?.let { add(it, "Das ist erst 1 %. Gesucht sind 100 %.") }
                }
                6 -> if (n.size == 2) {
                    add(n[0] * n[1].movePointLeft(2), "Das ist der Rabatt. Zieh ihn noch vom Preis ab.")
                    add(n[0] - n[1], "${show(n[1])} % sind nicht ${show(n[1])} €. Rechne zuerst den Rabatt aus.")
                    add(n[0] + n[0] * n[1].movePointLeft(2), "Rabatt macht es billiger, nicht teurer.")
                }
            }
            if (level in 2..5) place("Die Ziffern stimmen, aber nicht der Stellenwert.")
        }

        private fun everyday() {
            when (level) {
                1, 3 -> if (n.size == 3) {
                    val (count, amount, wanted) = n
                    val unit = if (level == 1) "Stück" else "Person"
                    divide(amount, count)?.let { add(it, "Das ist erst für 1 $unit. Nimm es noch mal ${show(wanted)}.") }
                    add(amount * wanted, "${if (level == 1) "${euro(amount)} €" else show(amount)} ist für ${show(count)}, nicht für 1. Teile zuerst durch ${show(count)}.")
                }
                4 -> if (n.size == 2 && "gekostet" in q) {
                    add(n[0] - n[1], "Das ist der Rabatt in Euro. Gefragt sind Prozent.")
                    divide(n[1] * BigDecimal(100), n[0])?.let { add(it, "So viel Prozent zahlst du noch. Der Rabatt ist der Rest bis 100 %.") }
                } else if (n.size == 3 && "Rabatt" in q) {
                    val (price, percent, have) = n
                    add(price - price * percent.movePointLeft(2), "Das ist der neue Preis. Zieh ihn noch von ${show(have)} € ab.")
                    add(have - price, "Da fehlt noch der Rabatt.")
                }
                5 -> if (n.size == 2 && "sparst du in einem Jahr" in q) add(n[0] - n[1], "Das sparst du in 1 Monat. Ein Jahr hat 12 Monate.")
                6 -> if (n.size == 3 && "sparst jede Woche" in q) {
                    val (price, have, weekly) = n
                    add(price - have, "So viel Euro fehlen noch. Teile sie noch durch ${show(weekly)}.")
                    divide(price, weekly)?.let { add(it, "Vergiss nicht die ${show(have)} €, die du schon hast.") }
                }
            }
        }

        private fun ratio() {
            // „50 000“ zählt hier als eine Zahl.
            val s = Regex("(?<=\\d) (?=\\d{3}(?!\\d))").replace(q, "")
            fun numbers(pattern: String) = Regex(pattern).find(s)?.groupValues?.drop(1)?.map { it.toInt() }
            when (level) {
                1 -> {
                    val (a, b) = plain(task.answer).split(" : ").map { it.toInt() }
                    for (choice in task.choices!! - task.answer) {
                        val (c, d) = plain(choice).split(" : ").map { it.toInt() }
                        if (c == b && d == a) add(choice, "Die Reihenfolge ist vertauscht.")
                        else if (c * b == d * a) add(choice, "Der Wert stimmt, aber du kannst noch weiter kürzen.")
                    }
                }
                2 -> {
                    val (a, b, c, d) = Regex("[\\d?]+").findAll(s).map { it.value.toIntOrNull() }.toList()
                    val (from, to, other) = if (d == null) Triple(a!!, c!!, b!!) else Triple(b!!, d, a!!)
                    if (other + to - from > 0) add(other + to - from, if (to > from) "Hier wird nicht addiert. Beide Zahlen werden mit derselben Zahl malgenommen." else "Hier wird nicht subtrahiert. Beide Zahlen werden durch dieselbe Zahl geteilt.")
                    add(other, "Die Zahl ist gleich geblieben. Sie ändert sich genauso wie die andere.")
                }
                3 -> {
                    val (a, b) = numbers("(\\d+) : (\\d+)")!!
                    val (total) = numbers("(\\d+) (?:€|ml|kg)")!!
                    val one = total / (a + b)
                    val mine = task.answer.toInt() / one
                    add(one, "Das ist erst 1 Teil. Gefragt sind $mine Teile.")
                    add(total - task.answer.toInt(), "Das ist der andere Anteil. Lies noch einmal, was gefragt ist.")
                    if (mine > 1) divide(BigDecimal(total), BigDecimal(mine))?.let { add(it, "Zähl zuerst alle Teile zusammen: $a + $b.") }
                }
                4 -> {
                    val (scale) = numbers("1 : (\\d+)")!!
                    val cm = (picture as? Picture.MapRoute)?.cm ?: numbers("(\\d+) cm")!![0]
                    add(cm * scale, "Das sind cm. Rechne noch in ${if ("km" in q) "km" else "m"} um.")
                    if ("km" in q) add(cm * scale / 100, "Das sind m. Gefragt sind km.")
                    add(cm, "Das ist die Länge auf ${if (scale >= 10_000) "der Karte" else "dem Plan"}. Gefragt ist die Länge in echt.")
                }
                6 -> {
                    val (cm) = numbers("(\\d+) cm")!!
                    val (real) = numbers("(\\d+) k?m[ .]")!!
                    divide(BigDecimal(real), BigDecimal(cm))?.let { add(it, "Rechne zuerst alles in cm um.") }
                    if ("km" in q) add(real * 1000 / cm, "So viele m sind 1 cm. Rechne alles in cm um.")
                    add(real * if ("km" in q) 100_000 else 100, "Das ist die Länge in cm. Teile sie noch durch $cm.")
                }
            }
        }

        // --- Geometrie ---

        private fun cylinder() {
            fun first(s: String) = SchoolTask.number(Regex("\\d+(?:,\\d+)?").find(s)!!.value)!!
            val shape = picture as? Picture.Cylinder
            val pi = BigDecimal("3.14")
            val two = BigDecimal(2)
            if (level == 1) {
                add(first(shape!!.label) + first(shape.height), "Hier wurde zusammengezählt. Das Volumen ist Grundfläche mal Höhe.")
                return
            }
            // In den Textaufgaben steht zuerst das Maß vom Kreis und dann die Höhe.
            val numbers = Regex("\\d+(?:,\\d+)?").findAll(q).map { SchoolTask.number(it.value)!! }.toList()
            val given = if (shape != null) first(shape.label) else numbers[0]
            val hasRadius = shape?.radius ?: ("Radius" in q)
            val r = if (hasRadius) given else given.divide(two)
            val d = r * two
            if (level == 5) {
                if ("Volumen" in q) {
                    divide(numbers[0], r * pi)?.let { add(it, "Hier fehlt einmal der Radius. Die Grundfläche ist Radius mal Radius mal π.") }
                    divide(numbers[0], d * pi)?.let { add(it, "Hier wurde durch den Umfang geteilt. Teile das Volumen durch die Grundfläche.") }
                } else {
                    divide(numbers[0], r * pi)?.let { add(it, "Hier wurde mit dem Radius geteilt. Für den Umfang brauchst du den Durchmesser.") }
                    divide(numbers[0], r * r * pi)?.let { add(it, "Hier wurde durch die Grundfläche geteilt. Teile den Mantel durch den Umfang.") }
                }
                return
            }
            val h = if (shape != null) first(shape.height) else numbers[1]
            val base = r * r * pi
            val volume = base * h
            val side = d * pi * h
            when {
                level == 4 -> {
                    add(side, "Das ist nur der Mantel. Boden und Deckel fehlen noch.")
                    add(side + base, "Hier fehlt ein Kreis. Boden und Deckel sind zwei Kreise.")
                    add(base * two, "Das sind nur Boden und Deckel. Der Mantel fehlt noch.")
                    add(volume, "Das ist das Volumen. Gefragt ist die Oberfläche.")
                }
                level == 3 || "Etikett" in q || "Wand" in q -> {
                    add(volume, "Das ist das Volumen. Der Mantel ist Umfang mal Höhe.")
                    add(r * pi * h, "Hier wurde mit dem Radius gerechnet. Für den Umfang brauchst du den Durchmesser.")
                    add(d * pi, "Das ist erst der Umfang. Nimm ihn noch mal die Höhe.")
                    add(d * h, "Hier fehlt π. Der Umfang ist Durchmesser mal π.")
                    add(side + base * two, "Das ist die ganze Oberfläche. Gefragt ist nur der Mantel.")
                }
                else -> {
                    if (!hasRadius) add(d * d * pi * h, "Hier wurde mit dem Durchmesser gerechnet. Für die Grundfläche brauchst du den Radius.")
                    add(side, "Das ist der Mantel. Das Volumen ist Grundfläche mal Höhe.")
                    add(r * pi * h, "Hier fehlt einmal der Radius. Die Grundfläche ist Radius mal Radius mal π.")
                    add(base, "Das ist erst die Grundfläche. Nimm sie noch mal die Höhe.")
                    add(r * r * h, "Hier fehlt π. Die Grundfläche ist Radius mal Radius mal π.")
                }
            }
        }

        private fun circle() {
            val pi = BigDecimal("3.14")
            val two = BigDecimal(2)
            val shape = picture as? Picture.CircleShape
            val given = SchoolTask.number(Regex("\\d+(?:,\\d+)?").find(shape?.label ?: q)!!.value)!!
            val hasRadius = shape?.radius ?: ("Radius" in q || "weit" in q)
            val r = if (hasRadius) given else given.divide(two)
            val d = r * two
            val area = r * r * pi
            when (level) {
                1 -> if (hasRadius) add(r.divide(two), "Hier wurde halbiert. Der Durchmesser ist aber doppelt so lang wie der Radius.")
                else add(d * two, "Hier wurde verdoppelt. Der Radius ist aber nur halb so lang wie der Durchmesser.")
                4 -> if ("Umfang" in q) {
                    val whole = given.divide(pi)
                    if ("Radius" in q) add(whole, "Das ist der Durchmesser. Gefragt ist der Radius.")
                    else add(whole.divide(two), "Das ist der Radius. Gefragt ist der Durchmesser.")
                } else {
                    val square = given.divide(pi)
                    add(square, "Das ist Radius mal Radius. Such die Zahl, die mal sich selbst so viel ergibt.")
                    add(square.divide(two), "Hier wird nicht halbiert. Such die Zahl, die mal sich selbst ${show(square)} ergibt.")
                }
                5 -> {
                    add(area, "Das ist der ganze Kreis. Gefragt ist nur ein Teil davon.")
                    if (shape!!.part == 4) add(area.divide(two), "Das ist ein Halbkreis. Gefragt ist nur ein Viertel.")
                    if (!hasRadius) add(d * d * pi / BigDecimal(shape.part), "Hier wurde mit dem Durchmesser gerechnet. Für die Fläche brauchst du den Radius.")
                }
                else -> if ("Umdrehungen" in q) {
                    add(d * pi, "Das sind die cm bei 1 Umdrehung. Gefragt sind mehr Umdrehungen und Meter.")
                } else if (level == 3 || "²" in q) {
                    add(d * pi, "Das ist der Umfang. Für die Fläche rechnest du Radius mal Radius mal π.")
                    if (!hasRadius) add(d * d * pi, "Hier wurde mit dem Durchmesser gerechnet. Für die Fläche brauchst du den Radius.")
                    add(r * r, "Das ist Radius mal Radius. Nimm es noch mal π.")
                } else {
                    add(r * pi, "Das ist Radius mal π. Für den Umfang brauchst du den Durchmesser.")
                    add(area, "Das ist die Fläche. Der Umfang ist Durchmesser mal π.")
                    add(d * two * pi, "Das ist doppelt so viel. Der Umfang ist nur Durchmesser mal π.")
                }
            }
        }

        private fun area() {
            (picture as? Picture.AreaGrid)?.let { g ->
                if (g.area) add(2 * (g.cols + g.rows), "Das ist der Umfang. Zähl alle Kästchen innen.")
                else {
                    add(g.cols * g.rows, "Das ist die Fläche. Der Umfang geht außen herum.")
                    add(g.cols + g.rows, "Das sind erst zwei Seiten. Es gibt vier.")
                }
            }
            (picture as? Picture.Rectangle)?.let { p ->
                val a = side(p.a) ?: return
                val b = side(p.b) ?: a
                if (p.area) {
                    add((a + b) * BigDecimal(2), "Das ist der Umfang. Für die Fläche rechnest du mal.")
                    add(a + b, "Das ist ${show(a)} + ${show(b)}. Für die Fläche rechnest du mal.")
                } else {
                    add(a + b, "Das sind erst zwei Seiten. Es gibt vier.")
                    add(a * b, "Das ist die Fläche. Der Umfang geht außen herum.")
                }
            }
            if (level == 4) place("Die Ziffern stimmen. Bei Flächen ist aber jeder Schritt mal 100 oder durch 100.")
            if (level == 5 && n.size == 2) {
                val (all, one) = n
                if ("Umfang" in q) {
                    divide(all, BigDecimal(2))?.let { add(it, "Das sind Länge und Breite zusammen. Zieh noch die Seite ab, die du kennst.") }
                    add(all - one, "Das sind noch drei Seiten zusammen.")
                    add(all - one - one, "Das sind zwei Seiten zusammen. Gefragt ist nur eine.")
                    divide(all, one)?.let { add(it, "Teilen passt bei der Fläche. Hier geht es um den Umfang.") }
                } else add(all - one, "Fläche heißt Länge mal Breite. Du musst also teilen.")
            }
            if (level == 5 && n.size == 1 && "Umfang" in q) divide(n[0], BigDecimal(2))?.let { add(it, "Das sind zwei Seiten zusammen. Gefragt ist nur eine.") }
            if (level == 6 && n.size == 2) {
                val (a, b) = n
                if ("m²" in q) add((a + b) * BigDecimal(2), "Das ist der Umfang. Gefragt ist die Fläche.")
                else {
                    add(a * b, "Das ist die Fläche. Gefragt ist der Weg rundherum.")
                    add(a + b, "Das sind erst zwei Seiten. Es gibt vier.")
                }
            }
        }

        private fun side(label: String): BigDecimal? = SchoolTask.number(plain(label).substringBefore(' '))

        private fun volume() {
            (picture as? Picture.Cuboid)?.let { (w, d, h) ->
                val volume = w * d * h
                val half = w * d + w * h + d * h
                if (level == 4) {
                    add(half, "Das sind erst 3 Flächen. Jede gibt es zweimal.")
                    add(volume, "Das ist das Volumen. Die Oberfläche besteht aus 6 Flächen.")
                } else {
                    add(2 * half, "Das ist die Oberfläche. Für das Volumen rechnest du Länge mal Breite mal Höhe.")
                    add(w * d, "Das ist nur eine Schicht. Es gibt $h davon.")
                    add(w + d + h, "Das ist $w + $d + $h. Für das Volumen rechnest du mal.")
                }
            }
            if (level == 3 && n.size == 1) {
                val a = n[0]
                if ("Oberfläche" in q) {
                    add(a * a, "Das ist erst eine Fläche. Der Würfel hat 6.")
                    add(a * a * BigDecimal(4), "Das sind erst 4 Flächen. Der Würfel hat 6.")
                    add(a * a * a, "Das ist das Volumen. Gefragt ist die Oberfläche.")
                } else {
                    add(a * a, "Das ist erst eine Fläche. Nimm sie noch mal ${show(a)}.")
                    add(a * BigDecimal(3), "Das ist 3 mal ${show(a)}. Beim Würfel rechnest du Kante mal Kante mal Kante.")
                    add(a * a * BigDecimal(6), "Das ist die Oberfläche. Gefragt ist das Volumen.")
                }
            }
            if (level == 5) place(if (n[0].compareTo(SchoolTask.number(task.answer)) == 0) "Die Ziffern stimmen. Schau die Einheiten an: Beide sind genau gleich groß."
                else "Die Ziffern stimmen. Bei Raummaßen ist aber jeder Schritt mal 1000 oder durch 1000.")
            if (level == 6 && "Schachtel" in q && n.size == 3) for ((x, y) in listOf(n[1] to n[2], n[2] to n[1]))
                divide(n[0], x)?.let { add(it, "Das ist erst ${show(n[0])} : ${show(x)}. Teile noch durch ${show(y)}.") }
        }

        private fun pythagoras() {
            match("^(\\d+)²$")?.let { (a) -> add(2 * a.toInt(), "Das ist $a · 2. $a² heißt aber $a · $a.") }
            match("^√(\\d+)$")?.let { (a) -> divide(BigDecimal(a), BigDecimal(2))?.let { add(it, "Das ist die Hälfte. Gesucht ist die Zahl, die mal sich selbst $a ergibt.") } }
            (picture as? Picture.RightTriangle)?.let { p ->
                val sides = listOf(p.a, p.b, p.c).mapNotNull { side(it) }
                if (sides.size != 2) return
                val (x, y) = sides
                if (p.marked == 2) {
                    add(x + y, "Das ist ${show(x)} + ${show(y)}. Du musst zuerst beide Seiten quadrieren.")
                    add(x * x + y * y, "Das ist erst c². Zieh noch die Wurzel.")
                } else {
                    add(y - x, "Das ist ${show(y)} − ${show(x)}. Du musst zuerst beide Seiten quadrieren.")
                    add(y * y - x * x, "Das ist erst das Quadrat der Seite. Zieh noch die Wurzel.")
                    add(y * y + x * x, "Die längste Seite kennst du schon. Du musst also minus rechnen.")
                }
            }
        }

        private fun angles() {
            (picture as? Picture.SideAngles)?.let { p ->
                val known = if (p.first.any { it.isDigit() }) p.degrees else 180 - p.degrees
                if (known < 90) add(90 - known, "Das ist der Rest bis 90°. Nebenwinkel haben zusammen aber 180°.")
                add(360 - known, "Das ist der Rest bis 360°. Nebenwinkel haben zusammen aber 180°.")
                add(known, "Nebenwinkel sind nur bei 90° gleich groß. Zusammen haben sie 180°.")
            }
            (picture as? Picture.AngleTriangle)?.takeIf { level >= 5 }?.let { p ->
                val gamma = 180 - p.alpha - p.beta
                if (level == 5) {
                    add(p.alpha + p.beta, "Das sind die beiden anderen Winkel zusammen. Zieh sie noch von 180° ab.")
                    add(360 - p.alpha - p.beta, "Im Dreieck sind es zusammen 180°, nicht 360°.")
                } else if (p.equal == 2) {
                    if ("γ" in q) add(180 - p.alpha, "Den Winkel mit ${p.alpha}° gibt es zweimal.")
                    else add(180 - gamma, "Das sind beide Winkel unten zusammen. Sie sind gleich groß.")
                } else if (p.equal == 0) listOf(p.a, p.b, p.c).firstNotNullOfOrNull { it.trimEnd('°').toIntOrNull() }?.let { add(180 - it, "Vergiss den rechten Winkel nicht. Er hat 90°.") }
            }
        }

        // --- Daten, Teiler, Potenzen ---

        private fun data() {
            val sorted = n.sorted()
            val sum = n.fold(BigDecimal.ZERO) { a, b -> a + b }
            when (level) {
                1 -> {
                    add(sum, "Das ist die Summe. Teile sie noch durch ${n.size}.")
                    if (n.size % 2 == 1) add(sorted[n.size / 2], "Das ist der Median. Für den Mittelwert brauchst du die Summe.")
                }
                2 -> {
                    if (n.size % 2 == 1) add(n[n.size / 2], "${show(n[n.size / 2])} steht nur in der Frage in der Mitte. Ordne zuerst nach der Größe.")
                    divide(sum, BigDecimal(n.size))?.let { add(it, "Das ist der Mittelwert. Der Median steht in der Mitte der Reihe.") }
                }
                3 -> {
                    add(sorted.last(), "Das ist die größte Zahl. Zieh noch die kleinste ab.")
                    add((n.last() - n.first()).abs(), "Das ist der Abstand von der ersten zur letzten Zahl. Nimm die größte und die kleinste.")
                }
                5 -> (picture as? Picture.Balls)?.let { (colored, pale) ->
                    val (mine, other) = if ("helle" in q) pale to colored else colored to pale
                    add("$mine/$other", "Unten gehören alle Kugeln hin, nicht nur die anderen.")
                    add("$other/${mine + other}", "Das passt für die anderen Kugeln.")
                }
                6 -> {
                    add(n[0], "${show(n[0])} ist die Anzahl. Gefragt sind Prozent.")
                    SchoolTask.number(task.answer)?.let { add(BigDecimal(100) - it, "Das sind die anderen Kugeln.") }
                }
            }
        }

        private fun divisibility() {
            if (level != 4 && level != 5 || n.size != 2) return
            val (a, b) = n.map { it.toInt() }
            val t = gcf(a, b)
            val v = a * b / t
            if (level == 4) {
                add(v, "Das ist das kgV. Gesucht ist ein Teiler, also eine kleinere Zahl.")
                for (x in 1 until t) if (t % x == 0) add(x, "$x teilt beide Zahlen. Es gibt aber einen größeren Teiler.")
            } else {
                add(t, "Das ist der ggT. Gesucht ist ein Vielfaches, also eine größere Zahl.")
                for (k in 2..maxOf(t, 5)) add(v * k, "${v * k} ist ein Vielfaches von beiden. Es gibt aber ein kleineres.")
                for ((x, y) in listOf(a to b, b to a)) if (x % y != 0) add(x, "$x ist kein Vielfaches von $y.")
            }
        }

        private fun powers() {
            when (level) {
                1 -> match("^(\\d+)([$HIGH]+) = \\?$")?.let { (x, e) ->
                    add(x.toInt() * low(e), "Das ist $x · ${low(e)}. $x$e heißt aber ${List(low(e)) { x }.joinToString(" · ")}.")
                }
                2 -> {
                    val factors = q.removeSuffix(" = ?").split(" · ")
                    val base = factors[0]
                    add("$base · ${factors.size}", "Das ist plus: ${List(factors.size) { base }.joinToString(" + ")}. Hier steht aber mal.")
                    add("${factors.size}${high(base.toInt())}", "Grundzahl und Hochzahl sind vertauscht.")
                }
                3 -> place("Die Ziffern stimmen. Zähl die Nullen: Die Hochzahl sagt, wie viele es sind.")
                4 -> match("^\\(−(\\d+)\\)([$HIGH]+) = \\?$")?.let { (x, e) ->
                    add(-x.toInt() * low(e), "Das ist −$x · ${low(e)}. Die Hochzahl sagt aber, wie oft −$x malgenommen wird.")
                    val flipped = if (task.answer.startsWith("−")) task.answer.drop(1) else "−${task.answer}"
                    add(flipped, "Die Zahl stimmt, aber das Vorzeichen nicht. Zähl, wie oft das Minus vorkommt.")
                }
                5 -> match("^(\\d+)([$HIGH]+) ([·:]) \\d+([$HIGH]+) = \\?$")?.let { (x, e, o, f) ->
                    val a = low(e); val b = low(f)
                    if (o == "·") add(x + high(a * b), "Hier sind die Hochzahlen malgenommen. Beim Malnehmen werden sie addiert.")
                    else add(x + high(a + b), "Hier sind die Hochzahlen addiert. Beim Teilen werden sie subtrahiert.")
                }
            }
        }

        // --- Dezimalzahlen ---

        private fun decimals() {
            if (level == 3) match("^(\\S+) {2}\\? {2}(\\S+)$")?.let { (a, b) ->
                fun digits(s: String) = s.substringAfter(',', "").length
                if (digits(a) != digits(b)) add(if (digits(a) > digits(b)) ">" else "<", "Mehr Stellen heißt nicht größer. Vergleich von links, Stelle für Stelle.")
            }
            if (level == 5) {
                val places = listOf("Einer", "Zehntel", "Hundertstel").indexOfFirst { q.endsWith("auf $it.") }.takeIf { it >= 0 } ?: return
                add(n[0], "Das ist noch nicht gerundet.")
                add(n[0].setScale(places, RoundingMode.DOWN), "Schau auf die Ziffer rechts daneben. Ab 5 wird aufgerundet.")
                add(n[0].setScale(places, RoundingMode.UP), "Schau auf die Ziffer rechts daneben. Bei 0 bis 4 wird abgerundet.")
                for (other in 0..2) if (other != places) add(n[0].setScale(other, RoundingMode.HALF_UP), "Das ist auf ${listOf("Einer", "Zehntel", "Hundertstel")[other]} gerundet.")
            }
        }

        private fun decimalCalc() {
            if (level > 2) return
            val (x, o, y) = match("^(\\S+) ([+−]) (\\S+)") ?: return
            if (x.substringAfter(',', "").length == y.substringAfter(',', "").length) return
            // Ganz rechts untereinander geschrieben, als wären es ganze Zahlen.
            val a = x.replace(",", "").toBigDecimal(); val b = y.replace(",", "").toBigDecimal()
            val whole = if (o == "+") a + b else a - b
            for (p in listOf(x, y)) add(whole.movePointLeft(p.substringAfter(',', "").length), "So kommt es heraus, wenn die Kommas nicht untereinander stehen.")
        }

        private fun gcf(a: Int, b: Int): Int = if (b == 0) a else gcf(b, a % b)
    }
}
