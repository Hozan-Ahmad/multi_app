package com.multiapp.einmaleins

/**
 * Gezeichnete Tierbilder zu den gespeicherten Profil-Bildern. Gespeichert bleibt das Emoji
 * (siehe [ProfileRules.AVATARS]), damit vorhandene Profile unverändert weiterlaufen.
 */
object Avatars {
    /** Stelle am Tier in den Maßen seines Bildes (64 × 64), Größe und Drehung in Grad. */
    class Anchor(val x: Float, val y: Float, val scale: Float, val degrees: Float = 0f)

    /** [eyes] = Mitte der Brille, [head] = unterer Rand des Huts; dieselben Werte wie ANKER in tools/zeichnungen.py. */
    class Look(val drawable: Int, val background: Int, val name: String, val eyes: Anchor, val head: Anchor)

    private val looks = mapOf(
        "🦊" to Look(R.drawable.animal_fox, 0xFFFFE6D3.toInt(), "Fuchs",
            Anchor(32f, 33f, 1.0f), Anchor(32f, 18f, 0.75f, 0f)),
        "🐼" to Look(R.drawable.animal_panda, 0xFFDCE6FB.toInt(), "Panda",
            Anchor(32f, 31f, 1.0f), Anchor(32f, 16f, 0.75f, 0f)),
        "🦄" to Look(R.drawable.animal_unicorn, 0xFFF6E3F9.toInt(), "Einhorn",
            Anchor(32f, 36f, 0.95f), Anchor(45f, 19f, 0.7f, 24f)),
        "🐸" to Look(R.drawable.animal_frog, 0xFFD6F5E3.toInt(), "Frosch",
            Anchor(32f, 17f, 1.35f), Anchor(32f, 18f, 0.5f, 0f)),
        "🐯" to Look(R.drawable.animal_tiger, 0xFFFFE6CC.toInt(), "Tiger",
            Anchor(32f, 32f, 1.0f), Anchor(32f, 17f, 0.75f, 0f)),
        "🐧" to Look(R.drawable.animal_penguin, 0xFFDCE9F7.toInt(), "Pinguin",
            Anchor(32f, 31f, 0.9f), Anchor(32f, 15f, 0.75f, 0f)),
        "🦁" to Look(R.drawable.animal_lion, 0xFFFFF0C7.toInt(), "Löwe",
            Anchor(32f, 33f, 0.9f), Anchor(32f, 17f, 0.75f, 0f)),
        "🐨" to Look(R.drawable.animal_koala, 0xFFE6E9F0.toInt(), "Koala",
            Anchor(32f, 32f, 0.95f), Anchor(32f, 20f, 0.75f, 0f)),
        "🐰" to Look(R.drawable.animal_rabbit, 0xFFFCE4EE.toInt(), "Hase",
            Anchor(32f, 37f, 0.9f), Anchor(32f, 24f, 0.7f, 0f)),
        "🐬" to Look(R.drawable.animal_dolphin, 0xFFD8ECFF.toInt(), "Delfin",
            Anchor(44f, 28f, 0.8f), Anchor(40f, 17f, 0.75f, 12f)),
    )

    /** Bild für ein unbekanntes oder altes Profil-Bild. */
    val unknown = Look(R.drawable.animal_unknown, 0xFFFFF0C7.toInt(), "Gesicht",
        Anchor(32f, 28f, 0.9f), Anchor(32f, 15f, 0.75f, 0f))

    fun look(avatar: String): Look = looks[avatar] ?: unknown

    fun drawable(item: Item): Int = when (item) {
        Item.GLASSES -> R.drawable.wear_glasses
        Item.PARTY_HAT -> R.drawable.wear_party_hat
        Item.MEADOW -> R.drawable.wear_meadow
        Item.RED_CAPE -> R.drawable.wear_red_cape
        Item.SUNGLASSES -> R.drawable.wear_sunglasses
        Item.CROWN -> R.drawable.wear_crown
        Item.SPACE -> R.drawable.wear_space
        Item.STAR_CAPE -> R.drawable.wear_star_cape
    }

    /** Text zum Vorlesen, z. B. „Fuchs. Angezogen: Brille und Krone“. */
    fun describe(avatar: String, outfit: Set<Item>): String {
        val labels = outfit.sorted().map { it.label }
        return look(avatar).name + if (labels.isEmpty()) "" else ". Angezogen: " + join(labels)
    }

    /** „Brille, Krone und Weltraum“ */
    fun join(labels: List<String>): String =
        if (labels.size < 2) labels.joinToString() else labels.dropLast(1).joinToString(", ") + " und " + labels.last()
}
