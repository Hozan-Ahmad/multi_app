package com.multiapp.einmaleins

/**
 * Ein Stück einer Rechnung. Farbige Stücke gehören zu den angemalten Teilen im Bild, [second] zu den pinken.
 * Bei einem Bruch wie „3/8“ ist nur der Zähler farbig; Bruchstrich und Nenner bleiben dunkel.
 */
data class Piece(val text: String, val colored: Boolean = false, val second: Boolean = false)

/** Das Bild eines Erklär-Schritts; gezeichnet wird es von [PictureView]. */
sealed interface Picture {
    /** [rows] Reihen mit je [perRow] Punkten. */
    data class Dots(val rows: Int, val perRow: Int) : Picture

    /** a×b Punkte und daneben dieselben Punkte als b×a. */
    data class DotsSwap(val a: Int, val b: Int) : Picture

    /** Äpfel auf Tellern; der Teller [highlight] ist hervorgehoben (-1 = keiner). */
    data class Plates(val plates: Int, val perPlate: Int, val highlight: Int = -1) : Picture

    /**
     * Zwanzigerfeld (2 Reihen zu 10). Plus: [a] Kästchen und [b] angemalte dazu.
     * Minus: [a] Kästchen, die letzten [b] davon angemalt und durchgestrichen.
     */
    data class Frame20(val a: Int, val b: Int, val minus: Boolean = false) : Picture

    /**
     * Zehnerstäbe und Einerwürfel. Plus: [a] und dazu [b] angemalt.
     * Minus: [a], davon [b] angemalt und durchgestrichen. Nur ohne Übergang über den Zehner.
     */
    data class TensOnes(val a: Int, val b: Int, val minus: Boolean = false) : Picture

    /** Wie [TensOnes], aber mit Hunderterplatten (10×10 Würfel). Nur ohne Übertrag. */
    data class HundredsTensOnes(val a: Int, val b: Int, val minus: Boolean = false) : Picture

    /** Kreis ([round]) oder Balken aus [parts] gleichen Stücken: [first] angemalt, dann [second] in Pink. */
    data class FractionShape(val parts: Int, val first: Int, val second: Int = 0, val round: Boolean = true) : Picture

    /** Gemischte Zahl als Kreise: [whole] ganz angemalte, dann einer mit [n] von [d] Stücken. */
    data class MixedCircles(val whole: Int, val n: Int, val d: Int) : Picture

    /**
     * Kreis (oder mit [part] = 2 ein Halbkreis, 4 ein Viertelkreis) mit eingezeichnetem Radius oder Durchmesser und dem Text [label] daneben.
     * [area]: Die Fläche ist angemalt, sonst ist der Rand dick.
     */
    data class CircleShape(val label: String, val radius: Boolean, val area: Boolean = false, val part: Int = 1) : Picture

    /**
     * Zylinder mit dem Text [label] am Kreis oben ([radius]: null = keine Strecke, sonst Radius oder Durchmesser) und der Höhe [height].
     * [tall] ist Höhe durch Durchmesser, [paint] sagt, was gelb ist.
     */
    data class Cylinder(val label: String, val height: String, val tall: Float, val radius: Boolean?, val paint: Paint = Paint.NONE) : Picture {
        enum class Paint { NONE, BASE, SIDE, ALL }
    }

    /** Aufgerollter Zylinder: zwei Kreise und der Mantel als Rechteck. */
    data object CylinderNet : Picture

    /** Landkarte mit einem Weg von A nach B, darunter ein Lineal: Der Weg ist [cm] lang (höchstens 9). */
    data class MapRoute(val cm: Int) : Picture

    /** Zwei gleich lange Balken untereinander: oben [n1] von [d1] Stücken, unten [n2] von [d2] in Pink. */
    data class TwoBars(val n1: Int, val d1: Int, val n2: Int, val d2: Int) : Picture

    /**
     * Zwei Gruppen mit [left] und [right] Punkten in Fünferreihen (höchstens 20), die rechte in Pink.
     * Mit [mouth] steht dazwischen das Zeichen als Krokodilmaul, offen zur größeren Zahl.
     */
    data class TwoGroups(val left: Int, val right: Int, val mouth: Boolean = false) : Picture

    /** [groups] Kästchen mit je [perGroup] Punkten (höchstens 6), daneben [rest] übrige Punkte in Pink. */
    data class Shared(val groups: Int, val perGroup: Int, val rest: Int) : Picture

    /** Stellenwerttafel für eine sechsstellige Zahl; Spalte [marked] (0 = HT … 5 = E) ist farbig, -1 = keine. */
    data class PlaceTable(val number: Int, val marked: Int = -1) : Picture

    /** Schriftliche Multiplikation [a] × [b] mit einstelligem [b]: Merkzahlen, Rechnung, Strich und Ergebnis. */
    data class WrittenTimes(val a: Int, val b: Int) : Picture {
        /** Die Merkzahl über jeder Ziffer von [a], von links nach rechts; 0 = keine. */
        fun carries(): List<Int> {
            var carry = 0
            return "$a".reversed().map { d -> carry.also { carry = (d.digitToInt() * b + carry) / 10 } }.reversed()
        }
    }

    /** Schriftliche Division [n] : [d] mit einstelligem [d] in der kurzen Form. */
    data class WrittenDivide(val n: Int, val d: Int) : Picture {
        /** Was unter der Zahl steht: Spalte der letzten Ziffer und Wert (Rest mit heruntergeholter Ziffer), zuletzt der Rest allein. */
        fun partials(): List<Pair<Int, Int>> {
            val out = mutableListOf<Pair<Int, Int>>()
            var rest = 0; var started = false
            "$n".forEachIndexed { i, digit ->
                val value = rest * 10 + digit.digitToInt()
                if (started) out += i to value
                started = started || value >= d
                rest = value % d
            }
            return out + ("$n".length - 1 to rest)
        }
    }

    /** Balkenwaage. [heavier]: -1 = links schwerer, 0 = gleich schwer, 1 = rechts schwerer. */
    data class Scale(val left: String, val right: String, val heavier: Int = 0) : Picture

    /** Formen in einer oder zwei Reihen; [numbered] = mit Nummern darunter, [next] = am Ende steht ein Fragezeichen. */
    data class Shapes(val items: List<Mark>, val numbered: Boolean = false, val next: Boolean = false) : Picture

    /** Die sieben Wochentage in einer Reihe, das Wochenende farbig. */
    data object Week : Picture

    /** Die zwölf Monate als Balken: hoch und farbig = 31 Tage. */
    data object Months : Picture

    /** Kärtchen in einer Reihe: oben ein Zeichen, darunter sein Wert. */
    data class Cards(val cards: List<Pair<String, String>>) : Picture

    /** Ein Winkel mit [degrees] Grad; der erste Schenkel ist um [turn] Grad gedreht. [label] steht darunter. */
    data class Angle(val degrees: Int, val turn: Int = 0, val label: String = "")

    /** Ein Winkel oder mehrere nebeneinander. */
    data class Angles(val items: List<Angle>) : Picture

    /** Zwei Nebenwinkel an einer Geraden: rechts [degrees] Grad mit [first], links der Rest mit [second]. */
    data class SideAngles(val degrees: Int, val first: String, val second: String) : Picture

    /**
     * Dreieck mit den Winkeln [alpha] links unten und [beta] rechts unten, beschriftet mit [a], [b] und [c] (oben).
     * Ein rechter Winkel ohne Beschriftung bekommt einen Punkt. [equal] Seiten (0, 2 oder 3) sind als gleich lang markiert.
     */
    data class AngleTriangle(val alpha: Int, val beta: Int, val a: String, val b: String, val c: String, val equal: Int = 0) : Picture

    /** Balken mit ihren Werten und eine gestrichelte Linie beim Mittelwert [mean]. */
    data class Bars(val values: List<Int>, val mean: Int) : Picture

    /** Kugeln in Reihen zu höchstens 8: zuerst [colored] farbige, dann [pale] helle. */
    data class Balls(val colored: Int, val pale: Int) : Picture

    /** Quader schräg von vorne: aus kleinen Würfeln ([cubes]) oder mit seinen Maßen in cm beschriftet. */
    data class Cuboid(val width: Int, val depth: Int, val height: Int, val cubes: Boolean = false) : Picture

    /** Hunderterfeld (10×10 Kästchen), die ersten [filled] sind angemalt. */
    data class HundredGrid(val filled: Int) : Picture

    /** Uhr mit Zeigern: der Stundenzeiger ist kurz und farbig, der Minutenzeiger lang und dunkel. */
    data class Clock(val hour: Int, val minute: Int) : Picture

    /** Münzen (bis 2 €) und Scheine (ab 5 €), jeder Wert in Cent. */
    data class Money(val cents: List<Int>) : Picture

    /** Rechteck aus Kästchen: bei [area] sind alle angemalt, sonst ist der Rand farbig (Umfang). */
    data class AreaGrid(val cols: Int, val rows: Int, val area: Boolean) : Picture

    /** Rechteck mit Beschriftung [a] unten und [b] rechts (leer beim Quadrat); farbig ist die Fläche oder der Rand. */
    data class Rectangle(val wide: Float, val high: Float, val a: String, val b: String, val area: Boolean) : Picture

    /** Lineal von 0 bis 12 cm, darüber ein farbiger Streifen von [from] bis [to]. */
    data class Ruler(val from: Int, val to: Int) : Picture

    /**
     * Dreieck mit rechtem Winkel links unten, [wide] breit und [high] hoch. Beschriftung: [a] links, [b] unten,
     * [c] an der Schräge (Hypotenuse). Seite [marked] (0 = a, 1 = b, 2 = c) ist farbig.
     */
    data class RightTriangle(val wide: Float, val high: Float, val a: String, val b: String, val c: String, val marked: Int) : Picture

    /** Thermometer von −10 bis 10 °C, das [degrees] anzeigt. */
    data class Thermometer(val degrees: Int) : Picture

    /** Zahlenstrahl von [from] bis [to] mit 10 Schritten; der Pfeil zeigt auf Strich [mark]. */
    data class NumberLine(val from: String, val to: String, val mark: Int) : Picture

    /** Geraden g und h mit ihren Richtungen in Grad; [square] zeichnet den rechten Winkel ein. */
    data class TwoLines(val g: Int, val h: Int, val square: Boolean = false) : Picture

    /** Punkt P und drei Strecken a, b, c zur Geraden g; nur Strecke [right] steht normal. Das Bild ist um [tilt] Grad gedreht. */
    data class ThreeDistances(val right: Int, val tilt: Int = 0) : Picture

    /** Kästchen mit Gerade g und Punkt P (oder [parallel]: Gerade h) im Abstand [distance]. */
    data class DistanceGrid(val upright: Boolean, val distance: Int, val parallel: Boolean) : Picture

    data object None : Picture
}

/**
 * Ein Schritt der Erklärung. [text] darf **fett** markierte Wörter enthalten;
 * [lines] sind kurze Zeilen, z. B. die drei Tricks.
 */
data class Step(
    val title: String,
    val picture: Picture,
    val formula: List<Piece>,
    val text: String,
    val lines: List<String> = emptyList(),
)

/** Die „Probier selbst“-Aufgabe am Ende einer Erklärung. Mit [labels] sind die [choices] nur Nummern dieser Texte. */
data class TryIt(
    val question: String, val choices: List<Int>, val answer: Int, val right: String, val wrong: String,
    val labels: List<String>? = null,
) {
    fun label(choice: Int): String = labels?.get(choice) ?: "$choice"
    fun check(choice: Int): Boolean = choice == answer
}

/** Eine ebene Figur mit ihrem Namen. */
enum class Shape(val title: String, val plural: String, val corners: Int) {
    CIRCLE("Kreis", "Kreise", 0), TRIANGLE("Dreieck", "Dreiecke", 3), SQUARE("Quadrat", "Quadrate", 4),
    RECTANGLE("Rechteck", "Rechtecke", 4), PENTAGON("Fünfeck", "Fünfecke", 5), HEXAGON("Sechseck", "Sechsecke", 6),
}

/** Eine gezeichnete Form: Farbe 0 bis 3 und Drehung in Grad. */
data class Mark(val shape: Shape, val color: Int, val turn: Int = 0) {
    companion object { const val COLORS = 4 }
}

/** Eine Erklärung: Schritte, dann „Merke!“, dann „Probier selbst“. */
data class Explanation(val steps: List<Step>, val merke: List<String>, val tryIt: TryIt) {
    val pageCount: Int get() = steps.size + 2
}

/** Ein Thema, das ein Kind üben kann, und die Klasse, in die es gehört. */
data class Topic(val id: String, val op: Op, val grade: Grade, val explanation: Explanation) {
    val title: String get() = op.title
}

/** Alle Themen der App. Neue Themen kommen hier dazu. */
object Topics {
    val ALL: List<Topic> = listOf(
        Topic("plus-minus", Op.PLUS_MINUS, Grade.VS1, Explanations.PLUS_MINUS),
        Topic("vergleichen", Op.COMPARE, Grade.VS1, Explanations.COMPARE),
        Topic("verdoppeln", Op.DOUBLES, Grade.VS1, Explanations.DOUBLES),
        Topic("formen", Op.SHAPES, Grade.VS1, Explanations.SHAPES),
        Topic("multiplizieren", Op.MULTIPLY, Grade.VS2, Explanations.MULTIPLY),
        Topic("dividieren", Op.DIVIDE, Grade.VS2, Explanations.DIVIDE),
        Topic("plus-minus-100", Op.PLUS_MINUS_100, Grade.VS2, Explanations.PLUS_MINUS_100),
        Topic("uhrzeit", Op.CLOCK, Grade.VS2, Explanations.CLOCK),
        Topic("geld", Op.MONEY, Grade.VS2, Explanations.MONEY),
        Topic("meter", Op.METERS, Grade.VS2, Explanations.METERS),
        Topic("kalender", Op.CALENDAR, Grade.VS2, Explanations.CALENDAR),
        Topic("plus-minus-1000", Op.PLUS_MINUS_1000, Grade.VS3, Explanations.PLUS_MINUS_1000),
        Topic("teilen-rest", Op.REMAINDER, Grade.VS3, Explanations.REMAINDER),
        Topic("gewichte", Op.WEIGHTS, Grade.VS3, Explanations.WEIGHTS),
        Topic("roemische-zahlen", Op.ROMAN, Grade.VS3, Explanations.ROMAN),
        Topic("brueche", Op.FRACTIONS, Grade.VS4, Explanations.FRACTIONS),
        Topic("grosse-zahlen", Op.LARGE_NUMBERS, Grade.VS4, Explanations.LARGE_NUMBERS),
        Topic("schriftlich-mal", Op.WRITTEN_TIMES, Grade.VS4, Explanations.WRITTEN_TIMES),
        Topic("schriftlich-geteilt", Op.WRITTEN_DIVIDE, Grade.VS4, Explanations.WRITTEN_DIVIDE),
        Topic("normale-parallele", Op.GEOMETRY, Grade.MS1, SchoolExplanations.GEOMETRY),
        Topic("laengenmasse", Op.LENGTHS, Grade.MS1, SchoolExplanations.LENGTHS),
        Topic("dezimalzahlen", Op.DECIMALS, Grade.MS1, SchoolExplanations.DECIMALS),
        Topic("dezimalzahlen-rechnen", Op.DECIMAL_CALC, Grade.MS1, SchoolExplanations.DECIMAL_CALC),
        Topic("umfangflaeche", Op.AREA, Grade.MS1, SchoolExplanations.AREA),
        Topic("prozentrechnen", Op.PERCENT, Grade.MS2, Explanations.PERCENT),
        Topic("bruchrechnen", Op.FRACTION_CALC, Grade.MS2, Explanations.FRACTION_CALC),
        Topic("gemischte-zahlen", Op.MIXED_NUMBERS, Grade.MS2, Explanations.MIXED_NUMBERS),
        Topic("alltag", Op.EVERYDAY, Grade.MS2, Explanations.EVERYDAY),
        Topic("winkel", Op.ANGLES, Grade.MS2, Explanations.ANGLES),
        Topic("teilbarkeit", Op.DIVISIBILITY, Grade.MS2, Explanations.DIVISIBILITY),
        Topic("negative-zahlen", Op.NEGATIVES, Grade.MS3, Explanations.NEGATIVES),
        Topic("gleichungen", Op.EQUATIONS, Grade.MS3, Explanations.EQUATIONS),
        Topic("volumen", Op.VOLUME, Grade.MS3, Explanations.VOLUME),
        Topic("verhaeltnisse", Op.RATIO, Grade.MS3, Explanations.RATIO),
        Topic("pythagoras", Op.PYTHAGORAS, Grade.MS4, Explanations.PYTHAGORAS),
        Topic("kreis", Op.CIRCLE, Grade.MS4, Explanations.CIRCLE),
        Topic("zylinder", Op.CYLINDER, Grade.MS4, Explanations.CYLINDER),
        Topic("daten-zufall", Op.DATA, Grade.MS4, Explanations.DATA),
        Topic("potenzen", Op.POWERS, Grade.MS4, Explanations.POWERS),
    )

    fun byOp(op: Op): Topic = ALL.first { it.op == op }

    /** Themen der eigenen Klasse und Themen früherer Klassen („Wiederholen“). */
    fun forGrade(grade: Grade): Pair<List<Topic>, List<Topic>> =
        ALL.filter { it.grade == grade } to ALL.filter { it.grade.ordinal < grade.ordinal }
}
