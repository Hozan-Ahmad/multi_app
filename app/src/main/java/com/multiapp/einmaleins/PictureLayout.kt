package com.multiapp.einmaleins

/** Maße für die Bilder der Erklärungen (ohne Android, damit sie getestet werden können). */
object PictureLayout {
    /** Halbmesser der Teller: so groß wie [maxRadius], aber klein genug, dass alle Teller in [width] passen. */
    fun plateRadius(width: Float, plates: Int, maxRadius: Float, gap: Float): Float =
        minOf(maxRadius, (width - (plates - 1) * gap) / (2 * plates))
}
