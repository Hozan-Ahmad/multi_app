package com.multiapp.einmaleins

/** Was in einer Runde wirklich besser geworden ist – für die Karte „Das hast du geschafft“. */
object RoundGain {
    private const val MAX_SHOWN = 5

    /** Aufgaben, die erst seit dieser Runde sitzen (grün auf der Fortschritts-Tafel); 3×7 und 7×3 zählen einmal. */
    fun newlyKnown(before: Map<Fact, Mastery>, after: Map<Fact, Mastery>): List<Fact> =
        after.filter { (fact, now) -> now == Mastery.KNOWN && before[fact] != Mastery.KNOWN }.keys.distinctBy { it.key }

    /** Der erste zutreffende Satz; null, wenn es nichts Wahres zu loben gibt. */
    fun text(known: List<String>, hardSolved: Int, oldStars: Int, newStars: Int, recovered: Int): String? = when {
        known.isNotEmpty() -> {
            val rest = known.size - MAX_SHOWN
            (if (known.size == 1) "Diese Aufgabe kannst du jetzt: " else "Diese Aufgaben kannst du jetzt: ") +
                known.take(MAX_SHOWN).joinToString(", ") + if (rest > 0) " und $rest weitere" else ""
        }
        hardSolved > 0 -> "$hardSolved ${if (hardSolved == 1) "schwierige Aufgabe" else "schwierige Aufgaben"} geschafft!"
        oldStars in 1 until newStars -> "Neuer Rekord: $newStars Sterne!"
        recovered > 0 -> "$recovered ${if (recovered == 1) "Aufgabe" else "Aufgaben"} hast du nach einem Fehler doch noch geschafft."
        else -> null
    }
}
