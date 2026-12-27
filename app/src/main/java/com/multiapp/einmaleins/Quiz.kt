package com.multiapp.einmaleins

import kotlin.random.Random

/** Die Rechenarten, die man üben kann. */
enum class Op(val title: String, val icon: String, val symbol: String, private val starsPrefix: String, val units: Int) {
    MULTIPLY("Multiplizieren", "✖️", "×", "stars_", 10),
    DIVIDE("Dividieren", "➗", ":", "stars_div_", 10),
    PLUS_MINUS("Plus und Minus bis\u00A020", "➕", "+", "stars_pm_", 4),
    PLUS_MINUS_100("Plus und Minus bis\u00A0100", "➕", "+", "stars_pm100_", 6),
    PLUS_MINUS_1000("Plus und Minus bis\u00A01000", "➕", "+", "stars_pm1000_", 8),
    GEOMETRY("Normale und Parallele", "📐", "⊥", "stars_geo_", 3),
    LENGTHS("Längenmaße", "📏", "m", "stars_len_", 4),
    DECIMALS("Dezimalzahlen", "🔢", ",", "stars_dec_", 5),
    DECIMAL_CALC("Rechnen mit Dezimalzahlen", "🧮", "·", "stars_deccalc_", 5),
    FRACTIONS("Brüche", "🍕", "/", "stars_frac_", 5),
    PERCENT("Prozentrechnen", "💯", "%", "stars_pct_", 6),
    CLOCK("Uhrzeit", "🕒", "Uhr", "stars_clock_", 6),
    MONEY("Euro und Cent", "🪙", "€", "stars_money_", 6),
    AREA("Umfang und Fläche", "📐", "m²", "stars_area_", 6),
    METERS("Meter und Zentimeter", "📏", "cm", "stars_meter_", 6),
    NEGATIVES("Negative Zahlen", "🌡️", "−", "stars_neg_", 6),
    PYTHAGORAS("Satz des Pythagoras", "📐", "²", "stars_pyth_", 6),
    COMPARE("Zahlen vergleichen", "🐊", "<", "stars_comp_", 6),
    DOUBLES("Verdoppeln und Halbieren", "🦋", "×2", "stars_dbl_", 6),
    REMAINDER("Teilen mit Rest", "🎡", ":", "stars_rest_", 6),
    LARGE_NUMBERS("Zahlen bis 1\u00A0Million", "🦕", "1\u00A0000", "stars_big_", 6),
    WRITTEN_TIMES("Schriftlich multiplizieren", "⛄", "×", "stars_wmul_", 6),
    WRITTEN_DIVIDE("Schriftlich dividieren", "🏰", ":", "stars_wdiv_", 6),
    WEIGHTS("Gewichte", "🐘", "kg", "stars_gewicht_", 6),
    SHAPES("Formen", "🔺", "", "stars_formen_", 6),
    CALENDAR("Kalender", "📅", "", "stars_kalender_", 6),
    ROMAN("Römische Zahlen", "🏛", "", "stars_roemisch_", 6),
    ANGLES("Winkel", "📐", "°", "stars_winkel_", 6),
    EQUATIONS("Gleichungen", "🔎", "x", "stars_gleichung_", 6),
    DATA("Daten und Zufall", "🏆", "", "stars_daten_", 6),
    DIVISIBILITY("Teilbarkeit", "🏎️", "", "stars_teiler_", 6),
    POWERS("Potenzen", "🔬", "", "stars_potenz_", 6),
    VOLUME("Volumen", "🏊", "", "stars_volumen_", 6),
    EVERYDAY("Mathe im Alltag", "🛒", "", "stars_alltag_", 6),
    FRACTION_CALC("Rechnen mit Brüchen", "🍫", "/", "stars_bruchrechnen_", 6),
    MIXED_NUMBERS("Gemischte Zahlen", "🍨", "", "stars_gemischt_", 6),
    RATIO("Verhältnisse und Maßstab", "🧭", "", "stars_verhaeltnis_", 6),
    CIRCLE("Kreis: Umfang und Fläche", "🚲", "", "stars_kreis_", 6),
    CYLINDER("Zylinder", "🥁", "", "stars_zylinder_", 6);

    /** Alle Themen außer dem Einmaleins haben Stufen mit Namen statt der Reihen 1 bis 10. */
    val hasLevels: Boolean get() = this != MULTIPLY && this != DIVIDE

    /** Themen mit [SchoolTask]-Aufgaben (Kommazahlen, Auswahl, Zeichnungen) statt [Fact]. */
    val isSchool: Boolean get() = this == GEOMETRY || this == LENGTHS || this == DECIMALS || this == DECIMAL_CALC ||
        this == FRACTIONS || this == PERCENT || this == CLOCK || this == MONEY ||
        this == AREA || this == METERS || this == NEGATIVES || this == PYTHAGORAS || this == COMPARE ||
        this == DOUBLES || this == REMAINDER || this == LARGE_NUMBERS || this == WRITTEN_TIMES || this == WRITTEN_DIVIDE ||
        this == WEIGHTS || this == SHAPES || this == CALENDAR || this == ROMAN || this == ANGLES ||
        this == EQUATIONS || this == DATA || this == DIVISIBILITY || this == POWERS || this == VOLUME ||
        this == EVERYDAY || this == FRACTION_CALC || this == MIXED_NUMBERS || this == RATIO ||
        this == CIRCLE || this == CYLINDER

    /** Nur diese Themen brauchen die Komma-Taste. */
    val hasComma: Boolean get() = this == LENGTHS || this == DECIMALS || this == DECIMAL_CALC || this == PERCENT ||
        this == AREA || this == EVERYDAY || this == CIRCLE || this == CYLINDER

    /** Nur dieses Thema braucht die Minus-Taste; sie steht dort, wo sonst das Komma ist. */
    val hasMinus: Boolean get() = this == NEGATIVES

    /** Hier tippt man Brüche ein; der Bruchstrich steht dort, wo sonst das Komma ist. */
    val hasSlash: Boolean get() = this == FRACTION_CALC || this == MIXED_NUMBERS

    /** Hier tippt man auch gemischte Zahlen ein; dafür gibt es die Taste „Ganze“. */
    val hasWhole: Boolean get() = this == MIXED_NUMBERS

    /** Name, unter dem die Sterne einer Reihe (bzw. Stufe) gespeichert sind. Nicht ändern, sonst gehen Sterne verloren. */
    fun starsKey(table: Int): String = "$starsPrefix$table"

    /** Höchstens 3 Sterne pro Reihe bzw. Stufe. */
    val maxStars: Int get() = units * 3

    fun tableTitle(n: Int): String = when (this) {
        DIVIDE -> "Geteilt durch $n"
        PLUS_MINUS -> PM_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        PLUS_MINUS_100 -> PM100_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        PLUS_MINUS_1000 -> PM1000_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        GEOMETRY -> GEO_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        LENGTHS -> LENGTH_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        DECIMALS -> DECIMAL_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        DECIMAL_CALC -> CALC_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        FRACTIONS -> FRACTION_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        PERCENT -> PERCENT_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        PYTHAGORAS -> PYTHAGORAS_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        COMPARE -> COMPARE_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        DOUBLES -> DOUBLE_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        REMAINDER -> REMAINDER_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        EVERYDAY -> EVERYDAY_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        FRACTION_CALC -> FRACTION_CALC_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        CYLINDER -> CYLINDER_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        CIRCLE -> CIRCLE_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        RATIO -> RATIO_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        MIXED_NUMBERS -> MIXED_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        VOLUME -> VOLUME_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        POWERS -> POWER_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        DIVISIBILITY -> DIVISIBILITY_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        DATA -> DATA_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        EQUATIONS -> EQUATION_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        ANGLES -> ANGLE_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        ROMAN -> ROMAN_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        CALENDAR -> CALENDAR_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        SHAPES -> SHAPE_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        WEIGHTS -> WEIGHT_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        WRITTEN_DIVIDE -> WRITTEN_DIVIDE_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        WRITTEN_TIMES -> WRITTEN_TIMES_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        LARGE_NUMBERS -> LARGE_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        NEGATIVES -> NEGATIVE_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        METERS -> METER_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        AREA -> AREA_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        CLOCK -> CLOCK_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        MONEY -> MONEY_LEVELS.getOrElse(n - 1) { "Stufe $n" }
        MULTIPLY -> "${n}er-Reihe"
    }

    private companion object {
        val GEO_LEVELS = listOf("Parallel oder normal?", "Normalabstand", "Richtig oder falsch?")
        val LENGTH_LEVELS = listOf("In kleinere Einheit", "In größere Einheit", "Mit Komma", "Zwei Einheiten")
        val DECIMAL_LEVELS = listOf("Stellenwerte", "Zahlenstrahl", "Vergleichen", "Ordnen", "Runden")
        val CALC_LEVELS = listOf("Addition", "Subtraktion", "Mal 10, 100, 1000", "Mal ganze Zahl", "Mal Dezimalzahl")
        val FRACTION_LEVELS = listOf("Brüche erkennen", "Vergleichen", "Brüche plus", "Brüche minus", "Bruchteil berechnen")
        val PERCENT_LEVELS = listOf("Prozente erkennen", "Umwandeln", "Anteil berechnen", "Prozentsatz berechnen", "Grundwert berechnen", "Rabatt")
        val CLOCK_LEVELS = listOf("Volle Stunden", "Halbe Stunden", "Viertel nach, Viertel vor", "Minuten ablesen", "Nachmittag und Abend", "Wie lange?")
        val MONEY_LEVELS = listOf("Cent zählen", "Euro zählen", "Vergleichen", "Auf 1 Euro ergänzen", "Einkaufen", "Rückgeld")
        val AREA_LEVELS = listOf("Kästchen zählen", "Umfang", "Fläche", "Flächenmaße", "Seite gesucht", "Textaufgaben")
        val METER_LEVELS = listOf("Lineal ablesen", "Schätzen", "Umwandeln", "Auf 1 Meter ergänzen", "Vergleichen", "Textaufgaben")
        val NEGATIVE_LEVELS = listOf("Ablesen", "Vergleichen", "Über die Null", "Mit Klammern", "Mal und geteilt", "Textaufgaben")
        val PYTHAGORAS_LEVELS = listOf("Quadratzahlen", "Wurzeln", "Hypotenuse", "Kathete", "Rechtwinklig?", "Textaufgaben")
        val COMPARE_LEVELS = listOf("Wo sind mehr?", "Bis 10", "Bis 20", "Kleinste und größte Zahl", "Nachbarzahlen", "Erst rechnen")
        val DOUBLE_LEVELS = listOf("Verdoppeln mit Bild", "Halbieren mit Bild", "Verdoppeln", "Halbieren", "Gerade oder ungerade?", "Fast verdoppelt")
        val REMAINDER_LEVELS = listOf("Mit Bild", "Wie oft passt es?", "Der Rest", "Ganze Aufgabe", "Probe", "Textaufgaben")
        val EVERYDAY_LEVELS = listOf("Einkaufen", "Angebote", "Rezepte", "Rabatt", "Handy-Tarife", "Sparen und Wege")
        val FRACTION_CALC_LEVELS = listOf("Erweitern und kürzen", "Vergleichen", "Plus", "Minus", "Mal", "Geteilt")
        val CYLINDER_LEVELS = listOf("Grundfläche mal Höhe", "Volumen", "Mantel", "Oberfläche", "Höhe gesucht", "Im Alltag")
        val CIRCLE_LEVELS = listOf("Radius", "Umfang", "Fläche", "Rückwärts", "Kreisteile", "Im Alltag")
        val RATIO_LEVELS = listOf("Kürzen", "Ergänzen", "Aufteilen", "In echt", "Auf der Karte", "Maßstab")
        val MIXED_LEVELS = listOf("Ablesen", "Als Bruch", "Als gemischte Zahl", "Plus", "Minus", "Mal")
        val VOLUME_LEVELS = listOf("Würfel zählen", "Quader", "Würfel", "Oberfläche", "Umwandeln", "Textaufgaben")
        val POWER_LEVELS = listOf("Ausrechnen", "Kurz schreiben", "Nullen zählen", "Mit Minus", "Rechenregeln", "Große Zahlen")
        val DIVISIBILITY_LEVELS = listOf("Teilbar?", "Teiler finden", "Primzahlen", "Größter Teiler", "Kleinstes Vielfaches", "Textaufgaben")
        val DATA_LEVELS = listOf("Mittelwert", "Median", "Spannweite", "Würfeln", "Kugeln ziehen", "In Prozent")
        val EQUATION_LEVELS = listOf("Plus und Minus", "Mal und Geteilt", "Zwei Schritte", "Einfacher schreiben", "x auf beiden Seiten", "Zahlenrätsel")
        val ANGLE_LEVELS = listOf("Winkel erkennen", "Winkelarten", "Winkel schätzen", "Nebenwinkel", "Winkel im Dreieck", "Besondere Dreiecke")
        val ROMAN_LEVELS = listOf("Wie auf der Uhr", "Lesen bis 39", "Lesen bis 100", "Schreiben", "Vergleichen", "Rechnen")
        val CALENDAR_LEVELS = listOf("Wochentage", "Monate", "Der wievielte Monat?", "Wie viele Tage?", "Wochen und Tage", "Mit Datum rechnen")
        val SHAPE_LEVELS = listOf("Formen erkennen", "Ecken zählen", "Formen zählen", "Muster fortsetzen", "Was passt nicht?", "Formen im Alltag")
        val WEIGHT_LEVELS = listOf("Schätzen", "Kilogramm und Gramm", "Dekagramm", "Auf 1\u00A0kg ergänzen", "Vergleichen", "Textaufgaben")
        val WRITTEN_DIVIDE_LEVELS = listOf("Mit Nullen", "Zerlegen", "Stelle für Stelle", "Mit Übertrag", "Mit Rest", "Durch Zehnerzahl")
        val WRITTEN_TIMES_LEVELS = listOf("Mit Nullen", "Zerlegen", "Ohne Übertrag", "Mit Übertrag", "Mal Zehnerzahl", "Zwei Stellen")
        val LARGE_LEVELS = listOf("Stellenwerte", "Zahlen bauen", "Vergleichen", "Nachbarzahlen", "Runden", "Mal und geteilt")
        val PM_LEVELS = listOf("Plus bis 10", "Minus bis 10", "Plus über die 10", "Minus über die 10")
        val PM100_LEVELS = listOf(
            "Zehner dazu", "Zehner weg", "Plus bis 100", "Minus bis 100", "Plus über den Zehner", "Minus über den Zehner",
        )
        val PM1000_LEVELS = listOf(
            "Hunderter dazu", "Hunderter weg", "Zehner dazu", "Zehner weg",
            "Plus ohne Übertrag", "Minus ohne Übertrag", "Plus mit Übertrag", "Minus mit Übertrag",
        )
    }
}

/**
 * Eine Aufgabe, z. B. 3 × 7, 28 : 4, 8 + 5 oder 13 − 5 ([minus] nur bei Plus und Minus).
 * Geteilt-Aufgaben gehen immer ohne Rest auf, Minus-Aufgaben werden nie negativ.
 */
data class Fact(val a: Int, val b: Int, override val op: Op = Op.MULTIPLY, val minus: Boolean = false) : Task {
    val result: Int get() = when (op) {
        Op.DIVIDE -> a / b
        Op.PLUS_MINUS, Op.PLUS_MINUS_100, Op.PLUS_MINUS_1000 -> if (minus) a - b else a + b
        else -> a * b
    }

    override val solution: String get() = "$question = $result"
    override fun isRight(input: String): Boolean = input.toIntOrNull() == result

    override val question: String get() = "$a ${if (minus) "−" else op.symbol} $b"

    /**
     * Schlüssel zum Speichern. Beim Malnehmen unabhängig von der Reihenfolge, damit 3×7 und 7×3
     * als ein Fehler zählen; 28:4 und 28:7 sind dagegen verschiedene Aufgaben.
     */
    override val key: String get() = when (op) {
        Op.DIVIDE -> "$a:$b"
        Op.PLUS_MINUS, Op.PLUS_MINUS_100, Op.PLUS_MINUS_1000 -> if (minus) "$a-$b" else "$a+$b"
        else -> "${minOf(a, b)}x${maxOf(a, b)}"
    }

    /** Ein kindgerechter Tipp, wie man auf das Ergebnis kommt. */
    override fun hint(): String = when (op) {
        Op.DIVIDE -> divideHint()
        Op.PLUS_MINUS -> plusMinusHint()
        Op.PLUS_MINUS_100 -> plusMinus100Hint()
        Op.PLUS_MINUS_1000 -> plusMinus1000Hint()
        else -> multiplyHint()
    }

    /** Über die 10: erst bis zur 10, dann den Rest. Sonst: weiter- oder zurückzählen. */
    private fun plusMinusHint(): String = when {
        !minus && a < 10 && result > 10 -> "$a + ${10 - a} = 10, dann noch ${b - (10 - a)} dazu: $result"
        minus && a > 10 && result < 10 -> "$a − ${a - 10} = 10, dann noch ${b - (a - 10)} weg: $result"
        minus -> "Zähl von $a aus $b zurück."
        else -> "Zähl von $a aus $b weiter."
    }

    /** Zweistellig: erst die Zehner, dann die Einer. Einstellig: erst bis zum vollen Zehner. */
    private fun plusMinus100Hint(): String {
        val sign = if (minus) "−" else "+"
        val end = if (minus) "weg" else "dazu"
        val tens = b / 10 * 10
        val ones = b % 10
        val toTen = if (minus) a % 10 else 10 - a % 10
        fun step(first: Int) = "$a $sign $first = ${if (minus) a - first else a + first}, dann noch ${b - first} $end: $result"
        return when {
            ones == 0 -> "Nur die Zehner ändern sich: ${a / 10} Zehner $sign ${b / 10} Zehner = ${result / 10} Zehner."
            tens > 0 -> step(tens)
            toTen in 1 until b -> step(toTen)
            minus -> "Zähl von $a aus $b zurück."
            else -> "Mach den Zehner voll: Nach $a kommt der volle Zehner $result."
        }
    }

    /** Erst die Hunderter, dann die Zehner, dann die Einer – jeder Schritt in einer eigenen Zeile. */
    private fun plusMinus1000Hint(): String {
        val sign = if (minus) "−" else "+"
        fun places(unit: String, size: Int, x: Int, y: Int, z: Int) = "${x / size} $unit $sign ${y / size} $unit = ${z / size} $unit."
        if (b % 100 == 0) return "Nur die Hunderter ändern sich: " + places("Hunderter", 100, a, b, result)
        if (b % 10 == 0 && b < 100) {
            return if (a / 100 == result / 100) "Nur die Zehner ändern sich: " + places("Zehner", 10, a % 100, b, result % 100)
            else "Rechne in Zehnern: " + places("Zehner", 10, a, b, result)
        }
        var now = a
        val steps = listOf(b / 100 * 100, b % 100 / 10 * 10, b % 10).filter { it > 0 }.map { part ->
            val next = if (minus) now - part else now + part
            "$now $sign $part = $next".also { now = next }
        }
        return "Schritt für Schritt:\n" + steps.joinToString("\n")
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
                // Die Themen überschneiden sich nie: Die größte Zahl der Aufgabe bestimmt das Thema.
                val largest = if (minus) a else a + b
                val op = when {
                    largest > 100 -> Op.PLUS_MINUS_1000
                    largest > 20 -> Op.PLUS_MINUS_100
                    else -> Op.PLUS_MINUS
                }
                return Fact(a, b, op, minus)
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
            else if (op == Op.PLUS_MINUS_100) plusMinus100Level(n).shuffled(random).take(10)
            else if (op == Op.PLUS_MINUS_1000) plusMinus1000(n, 10, random)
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
            if (op == Op.PLUS_MINUS_100) { // aus jeder Stufe gleich viele, sonst kämen die kleinen Stufen kaum vor
                val perLevel = (count + op.units - 1) / op.units
                val levels = (1..op.units).map { plusMinus100Level(it).shuffled(random).take(perLevel) }
                return (0 until perLevel).flatMap { i -> levels.map { it[i] } }.take(count).shuffled(random)
            }
            if (op == Op.PLUS_MINUS_1000) {
                val levels = (1..op.units).map { plusMinus1000(it, (count + op.units - 1) / op.units, random) }
                return levels.flatten().shuffled(random).distinctBy { it.key }.take(count)
            }
            val all = (2..10).flatMap { a ->
                (2..10).map { b -> if (op == Op.DIVIDE) Fact(a * b, b, op) else Fact(a, b) }
            }
            return all.shuffled(random).distinctBy { it.key }.take(count)
        }

        /**
         * Alle Aufgaben einer Stufe bis 100: 1/2 = ganze Zehner dazu/weg, 3/4 = zweistellig ohne
         * Übergang, 5/6 = über den Zehner. Die größte Zahl ist immer über 20 (siehe [fromKey]).
         */
        fun plusMinus100Level(n: Int): List<Fact> {
            val minus = n % 2 == 0
            return (10..100).flatMap { a -> (2..90).map { b -> Fact(a, b, Op.PLUS_MINUS_100, minus) } }.filter { f ->
                val x = f.a % 10
                val y = f.b % 10
                val inRange = f.result in 1..100 && (if (minus) f.a else f.result) > 20
                inRange && when (n) {
                    1, 2 -> y == 0
                    3 -> f.b > 10 && x > 0 && y > 0 && x + y < 10
                    4 -> f.b > 10 && y > 0 && x >= y
                    5 -> x + y >= 10
                    else -> x < y
                }
            }
        }

        /**
         * [count] verschiedene Aufgaben einer Stufe bis 1000: 1/2 = ganze Hunderter, 3/4 = ganze Zehner,
         * 5/6 = ohne Übertrag, 7/8 = mit Übertrag (ungerade = plus, gerade = minus). Es gibt zu viele, um alle
         * aufzuzählen, darum wird gewürfelt. Die größte Zahl ist immer über 100 (siehe [fromKey]).
         */
        fun plusMinus1000(n: Int, count: Int, random: Random = Random.Default): List<Fact> {
            val minus = n % 2 == 0
            val found = LinkedHashSet<Fact>()
            while (found.size < count) {
                val a = random.nextInt(100, 1001)
                val b = when (n) {
                    1, 2 -> random.nextInt(1, 10) * 100
                    3, 4 -> random.nextInt(1, 10) * 10
                    else -> if (random.nextBoolean()) random.nextInt(11, 100) else random.nextInt(101, 900)
                }
                val f = Fact(a, b, Op.PLUS_MINUS_1000, minus)
                if (f.result !in 1..1000 || (minus && a == 100)) continue
                val carry = if (minus) a % 10 < b % 10 || a % 100 < b % 100 else a % 10 + b % 10 >= 10 || a % 100 + b % 100 >= 100
                if (n < 5 || (b % 10 > 0 && carry == (n > 6))) found += f
            }
            return found.toList()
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
class QuizSession(facts: List<Task>) {
    private val queue = ArrayDeque(facts)
    private val missed = mutableSetOf<Task>()

    val total: Int = facts.size
    var solved: Int = 0
        private set
    var firstTry: Int = 0
        private set
    var mistakes: Int = 0
        private set

    val current: Task? get() = queue.firstOrNull()
    val isFinished: Boolean get() = queue.isEmpty()
    val missedFacts: Set<Task> get() = missed

    /** Prüft die Antwort auf die aktuelle Aufgabe. */
    fun answer(value: Int): Boolean = answer("$value")

    fun answer(input: String): Boolean {
        val fact = queue.removeFirst()
        return if (fact.isRight(input)) {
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
