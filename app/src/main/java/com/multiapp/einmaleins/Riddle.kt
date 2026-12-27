package com.multiapp.einmaleins

import kotlin.random.Random

/**
 * Eine Knobelaufgabe. [show] steht groß unter dem Text (Zahlenreihe oder Rechnungen mit Bildern),
 * [tips] helfen Schritt für Schritt, [why] erklärt am Ende die Lösung.
 */
data class Riddle(val title: String, val text: String, val show: String?, val answer: Int, val tips: List<String>, val why: String) {
    /** Zum Vorlesen; Bilder werden zu Wörtern, die gesuchte Stelle „?“ fällt weg. */
    val spoken: String get() {
        val lines = show.orEmpty().removeSuffix(", ?").replace("🍎", "Apfel").replace("🍐", "Birne").replace("🍌", "Banane")
        return Speech.say(if (lines.isEmpty()) text else "$text\n$lines", Op.PLUS_MINUS)
    }
}

/** Eine laufende Knobelaufgabe: beliebig viele Versuche, bei jedem Fehler ein Tipp mehr. */
class RiddleGame(val riddle: Riddle, var state: RiddleState = RiddleState.OPEN) {
    private var tipsSeen = 0
    var wrong = 0
        private set

    /** Erst nach ein paar eigenen Versuchen darf man die Lösung ansehen. */
    val canShow: Boolean get() = state == RiddleState.OPEN && wrong >= SHOW_AFTER

    fun answer(input: String): Boolean {
        if (state != RiddleState.OPEN) return false
        if (input.toIntOrNull() == riddle.answer) state = RiddleState.SOLVED else wrong++
        return state == RiddleState.SOLVED
    }

    /** Der nächste Tipp; der letzte bleibt stehen. */
    fun tip(): String = riddle.tips[minOf(tipsSeen++, riddle.tips.lastIndex)]

    fun showSolution() {
        if (canShow) state = RiddleState.SHOWN
    }

    companion object {
        const val SHOW_AFTER = 3
    }
}

/** OPEN = noch offen, SOLVED = selbst gelöst, SHOWN = Lösung angesehen. */
enum class RiddleState { OPEN, SOLVED, SHOWN }

/** Stellt für jeden Tag und jede Klasse eine Knobelaufgabe zusammen. */
object Riddles {
    /** Münzen für eine gelöste Aufgabe in der Volksschule. */
    const val COINS = 5

    /** Der gleiche Tag und die gleiche Klasse ergeben immer dieselbe Aufgabe. */
    fun of(day: Long, grade: Grade): Riddle {
        val random = Random(day * 31 + grade.ordinal)
        val level = grade.ordinal % 4 + 1
        val kinds = if (grade.isMiddleSchool) MIDDLE else PRIMARY
        return kinds[(day + grade.ordinal).mod(kinds.size)](level, random).tidy()
    }

    /** Die Karte im Hauptmenü. */
    fun line(state: RiddleState, solved: Int): String = when {
        state == RiddleState.OPEN -> "Heute wartet eine neue"
        state == RiddleState.SHOWN -> "Morgen kommt eine neue"
        else -> "Heute gelöst · ${solvedText(solved)}"
    }

    fun solvedText(solved: Int): String = "$solved insgesamt"

    /** Rechnungen sollen in der Zeile nicht umbrechen. */
    private fun Riddle.tidy(): Riddle {
        fun nb(s: String) = s.replace(Regex("""(?<=\d) ([+−×:=]) (?=\d)"""), "\u00A0$1\u00A0")
        return copy(text = nb(text), tips = tips.map { nb(it) }, why = nb(why))
    }

    private fun Random.of(range: IntRange) = nextInt(range.first, range.last + 1)

    private val PRIMARY = listOf(::pattern, ::fruit, ::legs, ::think, ::queue, ::share, ::outfits, ::trees)
    private val MIDDLE = listOf(::sequence, ::symbols, ::snail, ::backwards, ::pairs, ::cube, ::cleverSum, ::digits, ::lastDigit, ::remainder)

    // --- Volksschule ---

    private fun pattern(level: Int, r: Random): Riddle {
        val numbers: List<Int>
        val rule: String
        when (level) {
            1, 2 -> {
                val step = if (level == 1) r.of(2..3) else r.of(4..9)
                val up = r.nextBoolean()
                val low = r.of(1..if (level == 1) 6 else 20)
                numbers = (0..4).map { low + it * step }.let { if (up) it else it.reversed() }
                rule = if (up) "Es werden immer $step mehr" else "Es werden immer $step weniger"
            }
            3 -> {
                val plus = r.of(5..9)
                val minus = r.of(1..3)
                numbers = (1..5).runningFold(r.of(2..30)) { n, i -> if (i % 2 == 1) n + plus else n - minus }
                rule = "Es geht immer abwechselnd plus $plus und minus $minus"
            }
            else -> {
                val step = r.of(2..6)
                numbers = (1..5).runningFold(r.of(1..20)) { n, i -> n + i * step }
                rule = "Es kommt jedes Mal $step mehr dazu als vorher: " + (1..5).joinToString(", ") { "plus ${it * step}" }
            }
        }
        val known = numbers.dropLast(1)
        return Riddle(
            "Muster", "Welche Zahl kommt als Nächstes?", known.joinToString(", ") + ", ?", numbers.last(),
            listOf("Schau, was von einer Zahl zur nächsten passiert.", "Von ${known[0]} zu ${known[1]}: Wie viel ist das? Und dann von ${known[1]} zu ${known[2]}?"),
            "$rule. Nach ${known.last()} kommt ${numbers.last()}.",
        )
    }

    private fun fruit(level: Int, r: Random): Riddle {
        val range = when (level) { 1 -> 1..5; 2 -> 3..20; 3 -> 10..50; else -> 2..20 }
        val apple = r.of(range)
        val pear = generateSequence { if (level == 4) r.of(2..9) else r.of(range) }.first { it != apple }
        val banana = generateSequence { if (level == 4) r.of(2..9) else r.of(range) }.first { it != apple && it != pear }
        val apples = if (level == 4) 3 else 2
        val lines = mutableListOf(List(apples) { "🍎" }.joinToString(" + ") + " = ${apples * apple}", "🍎 + 🍐 = ${apple + pear}")
        val first = if (apples == 2) "Zwei Äpfel sind ${2 * apple}, also ist ein Apfel $apple." else "Drei Äpfel sind ${3 * apple}, also ist ein Apfel $apple."
        val second = "Die Birne ist ${apple + pear} − $apple = $pear."
        val tips = listOf("Fang ganz oben an: Welche Zahl ist ein Apfel?", "Ein Apfel ist $apple. Wie viel fehlt dann bis ${apple + pear}?")
        if (level <= 2) return Riddle("Obst-Rätsel", "Jedes Obst ist eine Zahl. Welche Zahl ist die Birne?", lines.joinToString("\n"), pear, tips, "$first $second")
        lines += if (level == 3) "🍐 + 🍌 = ${pear + banana}" else "🍐 × 🍌 = ${pear * banana}"
        val third = if (level == 3) "Die Banane ist ${pear + banana} − $pear = $banana." else "Die Banane ist ${pear * banana} : $pear = $banana."
        return Riddle("Obst-Rätsel", "Jedes Obst ist eine Zahl. Welche Zahl ist die Banane?", lines.joinToString("\n"), banana, tips, "$first $second $third")
    }

    private fun legs(level: Int, r: Random): Riddle {
        val all = r.of(when (level) { 1 -> 3..5; 2 -> 4..6; 3 -> 6..9; else -> 10..15 })
        val sheep = r.of(1 until all)
        val legs = 2 * all + 2 * sheep
        return Riddle(
            "Wie viele Beine?", "Auf der Wiese stehen $all Tiere: Hühner und Schafe. Zusammen haben sie $legs Beine. Wie viele Schafe sind es?", null, sheep,
            listOf("Ein Huhn hat 2 Beine, ein Schaf hat 4 Beine. Zeichne die Tiere auf!", "Stell dir vor, es wären nur Hühner. Dann wären es ${2 * all} Beine. Wie viele fehlen bis $legs?"),
            "$all Hühner hätten ${2 * all} Beine. Es sind aber ${2 * sheep} mehr. Jedes Schaf hat 2 Beine mehr als ein Huhn, also " +
                if (sheep == 1) "ist es 1 Schaf." else "sind es $sheep Schafe.",
        )
    }

    private fun think(level: Int, r: Random): Riddle {
        val x: Int
        val story: String
        val end: Int
        val back: String
        if (level <= 2) {
            x = r.of(if (level == 1) 2..9 else 10..50)
            val plus = r.of(if (level == 1) 3..6 else 11..30)
            val minus = generateSequence { r.of(if (level == 1) 1..5 else 5..25) }.first { it != plus }
            end = x + plus - minus
            story = "Ich zähle $plus dazu. Dann nehme ich $minus weg."
            back = "$end + $minus = ${end + minus}, dann ${end + minus} − $plus = $x"
        } else {
            val times = if (level == 3) 2 else r.of(3..9)
            x = r.of(if (level == 3) 6..40 else 4..12)
            val plus = r.of(3..19)
            end = x * times + plus
            story = (if (level == 3) "Ich verdopple sie." else "Ich rechne sie mal $times.") + " Dann zähle ich $plus dazu."
            back = "$end − $plus = ${end - plus}, dann ${end - plus} : $times = $x"
        }
        return Riddle(
            "Welche Zahl?", "Ich denke mir eine Zahl. $story Jetzt habe ich $end. Welche Zahl war es am Anfang?", null, x,
            listOf("Geh den Weg rückwärts! Fang bei $end an.", "Rückwärts ist alles umgekehrt: Aus „dazu“ wird „weg“" + when (level) { 1, 2 -> " und aus „weg“ wird „dazu“."; 3 -> ", aus „verdoppeln“ wird „halbieren“."; else -> ", aus „mal“ wird „geteilt“." }),
            "Rückwärts gerechnet: $back.",
        )
    }

    private fun queue(level: Int, r: Random): Riddle {
        val range = when (level) { 1 -> 2..6; 2 -> 5..20; 3 -> 5..30; else -> 20..90 }
        val a = r.of(range)
        val b = r.of(range)
        if (level <= 2 || r.nextBoolean()) return Riddle(
            "Warteschlange", "Der Igel wartet in einer Reihe. Vor ihm stehen $a Tiere, hinter ihm stehen $b Tiere. Wie viele Tiere stehen in der Reihe?", null, a + b + 1,
            listOf("Zeichne die Reihe mit Punkten auf.", "Hast du an den Igel gedacht?"),
            "$a davor und $b dahinter sind ${a + b}. Der Igel steht auch in der Reihe, also ${a + b} + 1 = ${a + b + 1}.",
        )
        return Riddle(
            "Warteschlange", "In einer Reihe ist der Igel von vorne der $a. und von hinten der $b. Wie viele Tiere stehen in der Reihe?", null, a + b - 1,
            listOf("Probier es mit kleinen Zahlen und zeichne Punkte.", "Vorsicht: Der Igel wird von vorne und von hinten gezählt."),
            "$a + $b = ${a + b}, aber da ist der Igel zweimal dabei. Also ${a + b} − 1 = ${a + b - 1}.",
        )
    }

    private fun share(level: Int, r: Random): Riddle {
        val hare = r.of(when (level) { 1 -> 2..6; 2 -> 5..20; 3 -> 20..60; else -> 60..240 })
        val more = r.of(when (level) { 1 -> 2..5; 2 -> 3..12; 3 -> 6..30; else -> 15..90 })
        val sum = 2 * hare + more
        return Riddle(
            "Nüsse teilen", "Der Hase und der Igel haben zusammen $sum Nüsse. Der Igel hat $more Nüsse mehr als der Hase. Wie viele Nüsse hat der Igel?", null, hare + more,
            listOf("Leg zuerst die $more Nüsse weg, die der Igel mehr hat.", "Jetzt sind es noch ${sum - more} Nüsse. Teil sie gerecht auf. Dann bekommt der Igel seine $more zurück."),
            "$sum − $more = ${sum - more}. Die Hälfte davon ist $hare, so viele hat der Hase. Der Igel hat $hare + $more = ${hare + more}.",
        )
    }

    private fun outfits(level: Int, r: Random): Riddle {
        val range = when (level) { 1 -> 2..4; 2 -> 2..5; 3 -> 3..9; else -> 2..5 }
        val hats = r.of(range)
        val scarves = r.of(range)
        if (level < 4) return Riddle(
            "Was zieht der Fuchs an?", "Der Fuchs hat $hats Hüte und $scarves Schals. Er zieht immer einen Hut und einen Schal an. Wie viele verschiedene Möglichkeiten hat er?", null, hats * scarves,
            listOf("Nimm zuerst nur einen Hut. Welche Schals passen dazu?", "Zu jedem Hut gibt es $scarves Möglichkeiten. Der Fuchs hat $hats Hüte."),
            "Zu jedem Hut passen $scarves Schals. " + (if (level == 3) "$hats × $scarves" else List(hats) { scarves }.joinToString(" + ")) + " = ${hats * scarves}.",
        )
        val boots = r.of(2..4)
        return Riddle(
            "Was zieht der Fuchs an?", "Der Fuchs hat $hats Hüte, $scarves Schals und $boots Paar Stiefel. Er zieht immer einen Hut, einen Schal und ein Paar Stiefel an. Wie viele verschiedene Möglichkeiten hat er?",
            null, hats * scarves * boots,
            listOf("Lass die Stiefel zuerst weg. Wie viele Möglichkeiten gibt es mit Hut und Schal?", "Mit Hut und Schal sind es ${hats * scarves}. Und jede davon geht mit jedem Paar Stiefel."),
            "$hats × $scarves = ${hats * scarves} Möglichkeiten mit Hut und Schal. Mal $boots Paar Stiefel: ${hats * scarves} × $boots = ${hats * scarves * boots}.",
        )
    }

    private fun trees(level: Int, r: Random): Riddle {
        val gap = when (level) { 1 -> 2; 2 -> listOf(2, 5, 10).random(r); 3 -> r.of(3..9); else -> r.of(4..9) }
        val gaps = r.of(when (level) { 1 -> 3..9; 2 -> 4..9; 3 -> 5..10; else -> 11..20 })
        return Riddle(
            "Bäume am Weg", "Ein Weg ist ${gap * gaps} Meter lang. Am Anfang steht ein Baum. Dann steht alle $gap Meter wieder ein Baum, bis zum Ende. Wie viele Bäume sind es?", null, gaps + 1,
            listOf("Zeichne den Weg auf und mach für jeden Baum einen Strich.", "Zähl zuerst die Lücken zwischen den Bäumen. Ganz am Anfang steht auch ein Baum!"),
            "Es gibt $gaps Lücken mit je $gap Metern. Am Anfang steht noch ein Baum, also $gaps + 1 = ${gaps + 1}.",
        )
    }

    // --- Mittelschule ---

    private fun sequence(level: Int, r: Random): Riddle {
        val numbers: List<Int>
        val rule: String
        val tip: String
        when (r.nextInt(if (level >= 3) 4 else 3)) {
            0 -> {
                val plus = listOf(1, -1, 3).random(r)
                numbers = (1..5).runningFold(r.of(3..9)) { n, _ -> 2 * n + plus }
                rule = "Jede Zahl wird verdoppelt, dann ${if (plus > 0) "+ $plus" else "− ${-plus}"}"
                tip = "Vergleiche jede Zahl mit dem Doppelten der vorigen."
            }
            1 -> {
                val first = r.of(1..5)
                val plus = r.of(0..12)
                numbers = (0..5).map { (first + it) * (first + it) + plus }
                rule = "Die Abstände sind " + numbers.zipWithNext { a, b -> b - a }.joinToString(", ") + ", sie wachsen immer um 2"
                tip = "Schreib die Abstände zwischen den Zahlen auf. Was fällt dir an ihnen auf?"
            }
            2 -> {
                val a = r.of(1..6)
                val b = r.of(a + 1..10)
                numbers = generateSequence(a to b) { (x, y) -> y to x + y }.map { it.first }.take(6).toList()
                rule = "Jede Zahl ist die Summe der beiden davor"
                tip = "Sieh dir immer zwei Zahlen nebeneinander und die danach an."
            }
            else -> {
                val minus = r.of(1..3)
                numbers = (1..5).runningFold(r.of(2..5)) { n, _ -> 3 * n - minus }
                rule = "Jede Zahl wird verdreifacht, dann − $minus"
                tip = "Vergleiche jede Zahl mit dem Dreifachen der vorigen."
            }
        }
        val known = numbers.dropLast(1)
        return Riddle(
            "Zahlenfolge", "Wie lautet die nächste Zahl?", known.joinToString(", ") + ", ?", numbers.last(),
            listOf("Wie kommt man von einer Zahl zur nächsten? Die Regel gilt überall gleich.", tip), "$rule. Nach ${known.last()} folgt ${numbers.last()}.",
        )
    }

    private fun symbols(level: Int, r: Random): Riddle {
        val range = if (level % 2 == 1) 5..40 else 20..90
        val b = r.of(range)
        val a = b + r.of(2..30)
        if (level <= 2) return Riddle(
            "Symbole", "Jedes Symbol steht für eine Zahl. Welche Zahl ist ▲?", "▲ + ● = ${a + b}\n▲ − ● = ${a - b}", a,
            listOf("▲ ist um ${a - b} größer als ●.", "Addiere beide Zeilen: ● fällt weg und es bleibt ▲ + ▲."),
            "Beide Zeilen addiert: ▲ + ▲ = ${a + b} + ${a - b} = ${2 * a}. Also ist ▲ = $a (und ● = $b).",
        )
        val c = r.of(range)
        val sum = 2 * (a + b + c)
        return Riddle(
            "Symbole", "Jedes Symbol steht für eine Zahl. Welche Zahl ist ▲?", "▲ + ● = ${a + b}\n● + ■ = ${b + c}\n▲ + ■ = ${a + c}", a,
            listOf("Addiere alle drei Zeilen. Wie oft kommt jedes Symbol vor?", "Zusammen sind es $sum, das sind alle Symbole doppelt. Also ist ▲ + ● + ■ = ${sum / 2}."),
            "▲ + ● + ■ = $sum : 2 = ${sum / 2}. Davon ● + ■ = ${b + c} abziehen: ${sum / 2} − ${b + c} = $a.",
        )
    }

    private fun backwards(level: Int, r: Random): Riddle {
        while (true) {
            val square = level >= 3
            val x = r.of(if (square) 5..15 else 4..20 * level)
            val times = r.of(3..9)
            val plus = r.of(3..30)
            val divide = r.of(2..6)
            val big = if (square) x * x else x * times
            if ((big + plus) % divide != 0 || divide == times) continue
            val end = (big + plus) / divide
            return Riddle(
                "Rückwärts rechnen",
                "Ich denke mir eine ${if (square) "positive " else ""}Zahl. Ich ${if (square) "quadriere sie" else "multipliziere sie mit $times"}, addiere $plus und dividiere das Ergebnis durch $divide. Ich erhalte $end. Welche Zahl war es?",
                null, x,
                listOf("Beginne beim Ergebnis $end und kehre jeden Schritt um.", "Zuerst $end × $divide = ${end * divide}, dann $plus subtrahieren."),
                "$end × $divide = ${end * divide}, dann ${end * divide} − $plus = $big. " + if (square) "Weil $x × $x = $big ist, war es $x." else "$big : $times = $x.",
            )
        }
    }

    private fun pairs(level: Int, r: Random): Riddle {
        val n = r.of(5..8 + 2 * level)
        if (r.nextBoolean()) return Riddle(
            "Jeder mit jedem", "$n Personen begrüßen sich. Alle geben einander genau einmal die Hand. Wie oft werden Hände geschüttelt?", null, n * (n - 1) / 2,
            listOf("Probiere es mit 3 und 4 Personen. Skizziere die Verbindungen.", "Jede Person gibt ${n - 1} anderen die Hand. So zählst du aber jeden Händedruck doppelt."),
            "$n × ${n - 1} = ${n * (n - 1)}. Jeder Händedruck gehört zu zwei Personen, also ${n * (n - 1)} : 2 = ${n * (n - 1) / 2}.",
        )
        return Riddle(
            "Jeder mit jedem", "In einer Liga spielen $n Mannschaften. Jede spielt gegen jede andere einmal zu Hause und einmal auswärts. Wie viele Spiele gibt es insgesamt?", null, n * (n - 1),
            listOf("Wie viele Heimspiele hat eine einzelne Mannschaft?", "Jede Mannschaft hat ${n - 1} Heimspiele. Jedes Spiel ist für genau eine Mannschaft ein Heimspiel."),
            "$n Mannschaften mit je ${n - 1} Heimspielen: $n × ${n - 1} = ${n * (n - 1)}.",
        )
    }

    private fun cleverSum(level: Int, r: Random): Riddle {
        val n = if (level <= 2) r.of(5..10 * level) * 2 else r.of(10..30)
        return when (level) {
            1, 2 -> Riddle(
                "Geschickt addieren", "Wie groß ist die Summe? Es geht schneller, als alles einzeln zu addieren.", "1 + 2 + 3 + … + $n", n * (n + 1) / 2,
                listOf("Addiere die erste und die letzte Zahl, dann die zweite und die vorletzte. Was fällt dir auf?", "Jedes Paar ergibt ${n + 1}. Wie viele Paare gibt es?"),
                "Es gibt ${n / 2} Paare, jedes ergibt ${n + 1}: ${n / 2} × ${n + 1} = ${n * (n + 1) / 2}.",
            )
            3 -> Riddle(
                "Geschickt addieren", "Wie groß ist die Summe aller geraden Zahlen bis ${2 * n}?", "2 + 4 + 6 + … + ${2 * n}", n * (n + 1),
                listOf("Es sind $n Zahlen. Bilde Paare: die erste mit der letzten, die zweite mit der vorletzten.", "Im Schnitt ist jede Zahl halb so groß wie ${2 * n + 2}, also ${n + 1}."),
                "$n Zahlen, im Schnitt ${n + 1}: $n × ${n + 1} = ${n * (n + 1)}.",
            )
            else -> Riddle(
                "Geschickt addieren", "Wie groß ist die Summe aller ungeraden Zahlen bis ${2 * n - 1}?", "1 + 3 + 5 + … + ${2 * n - 1}", n * n,
                listOf("Rechne kleine Fälle: 1, dann 1 + 3, dann 1 + 3 + 5. Was sind das für Zahlen?", "Es entstehen Quadratzahlen. Wie viele ungerade Zahlen gibt es bis ${2 * n - 1}?"),
                "Die Summe der ersten n ungeraden Zahlen ist n × n. Bis ${2 * n - 1} sind es $n Zahlen: $n × $n = ${n * n}.",
            )
        }
    }

    private fun lastDigit(level: Int, r: Random): Riddle {
        val base = listOf(2, 3, 7, 8).random(r)
        val times = r.of(if (level == 1) 6..16 else 15..40 + 10 * level)
        val cycle = generateSequence(base) { it * base % 10 }.take(4).toList()
        val rest = times % 4
        val answer = cycle[(times - 1) % 4]
        return Riddle(
            "Die letzte Ziffer", "Die Zahl $base wird $times-mal als Faktor geschrieben und alles multipliziert. Welche Ziffer steht beim Ergebnis ganz hinten?", "$base × $base × $base × … × $base", answer,
            listOf("Du brauchst nur die Einerziffer. Rechne die ersten Schritte: $base, dann $base × $base, …", "Die Einerziffern wiederholen sich: ${cycle.joinToString(", ")} und dann von vorne."),
            "Die Einerziffern wiederholen sich alle 4 Schritte: ${cycle.joinToString(", ")}. $times : 4 = ${times / 4} Rest $rest, also ist es die ${if (rest == 0) 4 else rest}. Ziffer davon: $answer.",
        )
    }

    private fun digits(level: Int, r: Random): Riddle {
        val count = r.of(3..if (level == 1) 4 else 5)
        val set = (1..9).shuffled(r).take(count).sorted()
        val once = r.nextBoolean()
        val choices = if (once) listOf(count, count - 1, count - 2) else listOf(count, count, count)
        val answer = choices.fold(1) { a, b -> a * b }
        return Riddle(
            "Zahlen bilden",
            "Wie viele verschiedene dreistellige Zahlen kannst du aus den Ziffern ${set.dropLast(1).joinToString(", ")} und ${set.last()} bilden? " +
                if (once) "Jede Ziffer darf in einer Zahl nur einmal vorkommen." else "Ziffern dürfen auch mehrmals vorkommen.",
            null, answer,
            listOf("Wie viele Ziffern kommen für die Hunderterstelle in Frage?", "Hunderterstelle: $count Möglichkeiten. " + if (once) "Für die Zehnerstelle ist eine Ziffer schon verbraucht." else "Für die Zehnerstelle sind es wieder $count."),
            "Für die drei Stellen gibt es ${choices[0]}, ${choices[1]} und ${choices[2]} Möglichkeiten: ${choices.joinToString(" × ")} = $answer.",
        )
    }

    private fun snail(level: Int, r: Random): Riddle {
        while (true) {
            val up = r.of(3..6)
            val down = r.of(1 until up)
            val depth = r.of(8..12 + 4 * level)
            val gain = up - down
            val before = (depth - up + gain - 1) / gain // ganze Tage mit Nacht, bis der nächste Aufstieg reicht
            // Nur Aufgaben, bei denen die schnelle Rechnung „Tiefe durch Gewinn“ nicht stimmt.
            if (before < 2 || before + 1 == (depth + gain - 1) / gain) continue
            return Riddle(
                "Die Schnecke im Brunnen", "Eine Schnecke sitzt am Boden eines $depth m tiefen Brunnens. Am Tag klettert sie $up m hinauf, in der Nacht rutscht sie $down m zurück. Am wievielten Tag kommt sie oben an?",
                null, before + 1,
                listOf("Schreib für die ersten Tage auf, wie hoch die Schnecke am Abend und am Morgen ist.", "Pro Tag und Nacht gewinnt sie $gain m. Aber wenn sie oben ist, rutscht sie nicht mehr zurück."),
                "Nach $before Tagen und Nächten ist sie auf ${before * gain} m. Am ${before + 1}. Tag klettert sie bis zu $up m und erreicht den Rand bei $depth m.",
            )
        }
    }

    private fun cube(level: Int, r: Random): Riddle {
        val n = r.of(if (level <= 2) 3..5 else 4..4 + level)
        val inner = n - 2
        val faces = r.nextInt(3)
        val (answer, why) = when (faces) {
            2 -> 12 * inner to "Genau 2 rote Seiten haben die Würfel an den Kanten ohne die Ecken. 12 Kanten mit je $inner: 12 × $inner = ${12 * inner}."
            1 -> 6 * inner * inner to "Genau 1 rote Seite haben die Würfel in der Mitte der Flächen. 6 Flächen mit je $inner × $inner = ${inner * inner}: 6 × ${inner * inner} = ${6 * inner * inner}."
            else -> inner * inner * inner to "Ohne rote Seite sind nur die Würfel im Inneren. Außen fällt ringsum eine Schicht weg: $inner × $inner × $inner = ${inner * inner * inner}."
        }
        val asked = when (faces) { 2 -> "genau 2 rote Seiten"; 1 -> "genau 1 rote Seite"; else -> "keine rote Seite" }
        return Riddle(
            "Der bemalte Würfel", "Ein Holzwürfel wird außen rot bemalt und dann in $n × $n × $n gleich große kleine Würfel zersägt. Wie viele kleine Würfel haben $asked?", null, answer,
            listOf("Skizziere eine Fläche mit $n × $n Feldern. Unterscheide Ecken, Kanten, Flächen und das Innere.", when (faces) {
                2 -> "Sie liegen an den Kanten, aber nicht an den Ecken. Ein Würfel hat 12 Kanten."
                1 -> "Sie liegen in der Mitte einer Fläche. Ein Würfel hat 6 Flächen."
                else -> "Nimm ringsum die äußere Schicht weg. Wie groß ist der Würfel, der übrig bleibt?"
            }), why,
        )
    }

    private fun remainder(level: Int, r: Random): Riddle {
        while (true) {
            val by = (2..5 + level).shuffled(r).take(3).sorted()
            val rest = r.of(1 until by.first().coerceAtLeast(2))
            val common = generateSequence(by.last()) { it + by.last() }.first { m -> by.all { m % it == 0 } }
            if (common > 60 * level) continue
            val names = "${by[0]}, ${by[1]} und ${by[2]}"
            return Riddle(
                "Immer derselbe Rest", "Gesucht ist die kleinste Zahl über $rest, die beim Dividieren durch $names jedes Mal den Rest $rest hat.", null, common + rest,
                listOf("Welche Zahl wäre es, wenn kein Rest bleiben dürfte?", "Suche die kleinste Zahl, die durch $names teilbar ist. Dann fehlt nur noch der Rest."),
                "Durch $names teilbar ist zuerst $common. Mit Rest $rest: $common + $rest = ${common + rest}.",
            )
        }
    }
}
