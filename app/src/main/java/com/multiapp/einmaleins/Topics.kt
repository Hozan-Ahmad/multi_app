package com.multiapp.einmaleins

/** Ein Stück einer Rechnung. Farbige Stücke gehören zu den angemalten Teilen im Bild. */
data class Piece(val text: String, val colored: Boolean = false)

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

/** Die „Probier selbst“-Aufgabe am Ende einer Erklärung. */
data class TryIt(val question: String, val choices: List<Int>, val answer: Int, val right: String, val wrong: String) {
    fun check(choice: Int): Boolean = choice == answer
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
        Topic("multiplizieren", Op.MULTIPLY, Grade.VS2, Explanations.MULTIPLY),
        Topic("dividieren", Op.DIVIDE, Grade.VS2, Explanations.DIVIDE),
        Topic("plus-minus-100", Op.PLUS_MINUS_100, Grade.VS2, Explanations.PLUS_MINUS_100),
    )

    fun byOp(op: Op): Topic = ALL.first { it.op == op }

    /** Themen der eigenen Klasse und Themen früherer Klassen („Wiederholen“). */
    fun forGrade(grade: Grade): Pair<List<Topic>, List<Topic>> =
        ALL.filter { it.grade == grade } to ALL.filter { it.grade.ordinal < grade.ordinal }
}
