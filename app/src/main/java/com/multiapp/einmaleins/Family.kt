package com.multiapp.einmaleins

import android.content.Context
import kotlin.math.sqrt

/**
 * Gemeinsames Glas aller Kinder auf diesem Handy: Jede fertige Runde ist eine Murmel, ein volles Glas bringt [reward].
 * Wer wie viele Murmeln gebracht hat, wird bewusst nicht gespeichert.
 */
data class Family(val reward: String = "", val size: Int = DEFAULT_SIZE, val marbles: Int = 0, val filled: Int = 0) {
    val isActive: Boolean get() = reward.isNotEmpty()
    val isFull: Boolean get() = isActive && marbles >= size

    /** Murmeln, die im Glas liegen; was darüber ist, wartet aufs nächste Glas. */
    val shown: Int get() = minOf(marbles, size)
    val countText: String get() = "$shown von $size Murmeln"

    fun add(): Family = if (isActive) copy(marbles = marbles + 1) else this

    /** Neues Ziel oder geändertes Ziel; die Murmeln bleiben. */
    fun start(reward: String, size: Int): Family = copy(reward = reward, size = size)

    /** Belohnung bekommen: Das Glas ist wieder leer, überzählige Murmeln kommen ins nächste. */
    fun redeem(): Family = if (isFull) Family("", size, marbles - size, filled + 1) else this

    /** Titel und Zeile der Karte nach einer Runde. */
    fun afterRound(): Pair<String, String> =
        if (isFull) "Das Glas ist voll!" to "Geschafft: $reward" else "+1 Murmel fürs Familien-Glas" to "$shown von $size · $reward"

    companion object {
        val SIZES = listOf(20, 40, 60)
        const val DEFAULT_SIZE = 40
        const val MAX_REWARD = 40
        val IDEAS = listOf("Eis essen", "Schwimmbad", "Filmabend", "Spieleabend")

        /** Innenraum des Glases in den Maßen der Zeichnung (siehe JarView). */
        const val INNER_WIDTH = 148f
        const val INNER_HEIGHT = 150f

        fun cleanReward(input: String): String? = input.trim().replace(Regex("\\s+"), " ").take(MAX_REWARD).trim().ifEmpty { null }

        /** Radius und Mittelpunkte für [count] Murmeln, von unten nach oben versetzt gestapelt und so groß wie möglich. */
        fun places(count: Int): Pair<Float, List<Pair<Float, Float>>> {
            var columns = 2
            while (true) {
                val radius = INNER_WIDTH / (2 * columns)
                val rows = generateSequence(0) { it + 1 }.map { if (it % 2 == 0) columns else columns - 1 }
                val places = mutableListOf<Pair<Float, Float>>()
                for ((row, inRow) in rows.withIndex()) {
                    val y = INNER_HEIGHT - radius - row * radius * sqrt(3f)
                    val left = if (row % 2 == 0) radius else 2 * radius
                    for (i in 0 until inRow) if (places.size < count) places += left + 2 * radius * i to y
                    if (places.size == count) break
                }
                if (places.last().second >= radius) return radius to places
                columns++
            }
        }
    }
}

/** Speichert das Familien-Ziel in einer eigenen Datei, getrennt von den Daten der Kinder. */
class FamilyStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("family", Context.MODE_PRIVATE)

    fun load() = Family(
        prefs.getString("reward", "")!!, prefs.getInt("size", Family.DEFAULT_SIZE), prefs.getInt("marbles", 0), prefs.getInt("filled", 0),
    )

    fun save(family: Family) = prefs.edit()
        .putString("reward", family.reward).putInt("size", family.size).putInt("marbles", family.marbles).putInt("filled", family.filled)
        .apply()

    fun roundFinished() {
        val family = load()
        if (family.isActive) save(family.add())
    }
}
