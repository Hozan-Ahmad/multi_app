package com.multiapp.einmaleins

/** Rang in einem Thema (Mittelschule), von unten nach oben. [percent] der Sterne sind nötig; [picture] ist das Abzeichen. */
enum class Rank(val label: String, private val percent: Int, val picture: Int) {
    BRONZE("Bronze", 16, R.drawable.rank_bronze),
    SILVER("Silber", 40, R.drawable.rank_silver),
    GOLD("Gold", 70, R.drawable.rank_gold),
    PLATINUM("Platin", 100, R.drawable.rank_platinum),

    /** Alle Sterne und dazu eine starke gemischte Runde: Dort hilft es nicht, nur eine Stufe zu kennen. */
    DIAMOND("Diamant", 100, R.drawable.rank_diamond);

    fun starsNeeded(maxStars: Int): Int = (percent * maxStars + 99) / 100

    private fun reached(stars: Int, maxStars: Int, mixBest: Int) =
        stars >= starsNeeded(maxStars) && (this != DIAMOND || mixBest >= MIX_NEEDED)

    companion object {
        /** So viele Aufgaben hat „Alles gemischt“, so viele davon müssen für Diamant beim ersten Versuch stimmen. */
        const val MIX_ROUND = 15
        const val MIX_NEEDED = 14

        /** Der höchste erreichte Rang; null = noch keiner. [mixBest] = beste gemischte Runde. */
        fun of(stars: Int, maxStars: Int, mixBest: Int): Rank? = entries.lastOrNull { it.reached(stars, maxStars, mixBest) }

        /** Was zum nächsten Rang fehlt. */
        fun nextText(stars: Int, maxStars: Int, mixBest: Int): String {
            val next = entries.firstOrNull { !it.reached(stars, maxStars, mixBest) } ?: return "Höchster Rang erreicht"
            val missing = next.starsNeeded(maxStars) - stars
            return when {
                missing > 0 -> "Noch $missing ${if (missing == 1) "Stern" else "Sterne"} bis ${next.label}"
                else -> "Für Diamant: „Alles gemischt“ mit mindestens $MIX_NEEDED von $MIX_ROUND richtig" +
                    if (mixBest > 0) ". Bisher: $mixBest" else ""
            }
        }
    }
}
