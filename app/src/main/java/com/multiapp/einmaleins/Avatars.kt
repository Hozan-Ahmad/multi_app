package com.multiapp.einmaleins

/**
 * Gezeichnete Tierbilder zu den gespeicherten Profil-Bildern. Gespeichert bleibt das Emoji
 * (siehe [ProfileRules.AVATARS]), damit vorhandene Profile unverändert weiterlaufen.
 */
object Avatars {
    class Look(val drawable: Int, val background: Int, val name: String)

    private val looks = mapOf(
        "🦊" to Look(R.drawable.animal_fox, 0xFFFFE6D3.toInt(), "Fuchs"),
        "🐼" to Look(R.drawable.animal_panda, 0xFFDCE6FB.toInt(), "Panda"),
        "🦄" to Look(R.drawable.animal_unicorn, 0xFFF6E3F9.toInt(), "Einhorn"),
        "🐸" to Look(R.drawable.animal_frog, 0xFFD6F5E3.toInt(), "Frosch"),
        "🐯" to Look(R.drawable.animal_tiger, 0xFFFFE6CC.toInt(), "Tiger"),
        "🐧" to Look(R.drawable.animal_penguin, 0xFFDCE9F7.toInt(), "Pinguin"),
        "🦁" to Look(R.drawable.animal_lion, 0xFFFFF0C7.toInt(), "Löwe"),
        "🐨" to Look(R.drawable.animal_koala, 0xFFE6E9F0.toInt(), "Koala"),
        "🐰" to Look(R.drawable.animal_rabbit, 0xFFFCE4EE.toInt(), "Hase"),
        "🐬" to Look(R.drawable.animal_dolphin, 0xFFD8ECFF.toInt(), "Delfin"),
    )

    /** Bild für ein unbekanntes oder altes Profil-Bild. */
    val unknown = Look(R.drawable.animal_unknown, 0xFFFFF0C7.toInt(), "Gesicht")

    fun look(avatar: String): Look = looks[avatar] ?: unknown
}
