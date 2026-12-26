package com.multiapp.einmaleins

/** So groß ist das Tier (Volksschule), je nach Zahl der fertigen Runden. [size] = Anteil des Tiers am Kreis. */
enum class Growth(val label: String, val rounds: Int, val size: Float, val news: String) {
    BABY("Baby", 0, 0.54f, ""),
    CHILD("Kind", 5, 0.65f, "Dein Tier ist gewachsen!"),
    BIG("Groß", 15, 0.75f, "Dein Tier ist jetzt groß!"),
    STRONG("Stark", 40, 0.75f, "Dein Tier ist jetzt stark!"),
    HERO("Held", 90, 0.75f, "Dein Tier ist jetzt ein Held!");

    companion object {
        fun of(rounds: Int): Growth = entries.last { it.rounds <= rounds }

        /** Die Stufe, die genau mit der letzten Runde erreicht wurde. */
        fun reachedWith(rounds: Int): Growth? = entries.firstOrNull { it.rounds == rounds && rounds > 0 }

        /** Wer schon vorher geübt hat, fängt nicht als Baby an. */
        fun startRounds(stars: Int): Int = stars / 2

        fun line(rounds: Int): String {
            val next = entries.firstOrNull { it.rounds > rounds } ?: return "Dein Tier hat alles geschafft!"
            val missing = next.rounds - rounds
            return "Noch ${if (missing == 1) "1 Runde" else "$missing Runden"} bis „${next.label}“"
        }
    }
}
