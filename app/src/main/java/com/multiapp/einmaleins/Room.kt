package com.multiapp.einmaleins

/** Platz im Zimmer in dessen Maßen ([Room.WIDTH] × [Room.HEIGHT]); die Reihenfolge ist auch die beim Zeichnen. Wie PLACES in tools/zeichnungen.py. */
enum class RoomSlot(val x: Int, val y: Int, val width: Int, val height: Int) {
    WALL(0, 0, 360, 186), PICTURE(128, 18, 104, 74), SHELF(266, 64, 88, 140), BED(6, 108, 136, 100), LAMP(226, 84, 36, 118),
    RUG(90, 208, 180, 54), PLANT(8, 206, 48, 62), TOY(286, 204, 66, 58)
}

/** Möbel fürs Tierzimmer, die billigsten zuerst. [id] steht in den gespeicherten Daten und darf sich nie ändern. */
enum class Furniture(val id: String, val label: String, val slot: RoomSlot, val price: Int) {
    BASKET("koerbchen", "Körbchen", RoomSlot.BED, 10),
    BALL("ball", "Ball", RoomSlot.TOY, 10),
    FLOWER("blume", "Blume", RoomSlot.PLANT, 15),
    LAMP("lampe", "Lampe", RoomSlot.LAMP, 20),
    ROUND_RUG("teppich", "Blauer Teppich", RoomSlot.RUG, 20),
    SUN_PICTURE("sonnenbild", "Sonnenbild", RoomSlot.PICTURE, 20),
    STRIPES("streifen", "Streifen-Tapete", RoomSlot.WALL, 25),
    CACTUS("kaktus", "Kaktus", RoomSlot.PLANT, 25),
    TRAIN("zug", "Spielzeugzug", RoomSlot.TOY, 30),
    MOON_LAMP("mondlampe", "Mondlampe", RoomSlot.LAMP, 35),
    RAINBOW_RUG("regenbogenteppich", "Regenbogen-Teppich", RoomSlot.RUG, 35),
    MAP("weltkarte", "Weltkarte", RoomSlot.PICTURE, 35),
    BED("bett", "Kuschelbett", RoomSlot.BED, 40),
    BOOKSHELF("regal", "Bücherregal", RoomSlot.SHELF, 45),
    STARS("sternentapete", "Sternen-Tapete", RoomSlot.WALL, 50),
    AQUARIUM("aquarium", "Aquarium", RoomSlot.SHELF, 60),
    SHIP_BED("schiffsbett", "Schiffsbett", RoomSlot.BED, 80),
}

/** Münzen und Möbel eines Kindes. Gekauftes bleibt für immer; pro Platz steht höchstens ein Möbel im Zimmer. */
data class Room(val coins: Int, val owned: Set<Furniture>, val placed: Set<Furniture>) {
    /** Kauft [item] und stellt es gleich hin; null, wenn es schon da ist oder die Münzen nicht reichen. */
    fun buy(item: Furniture): Room? =
        if (item in owned || item.price > coins) null else Room(coins - item.price, owned + item, put(item))

    /** Stellt ein gekauftes Möbel hin (statt eines anderen am selben Platz) oder räumt es weg. */
    fun toggle(item: Furniture): Room = when (item) {
        !in owned -> this
        in placed -> copy(placed = placed - item)
        else -> copy(placed = put(item))
    }

    private fun put(item: Furniture) = placed.filter { it.slot != item.slot }.toSet() + item

    fun missingText(item: Furniture): String {
        val missing = item.price - coins
        return if (missing == 1) "Dir fehlt noch 1 Münze" else "Dir fehlen noch $missing Münzen"
    }

    /** Text zum Vorlesen. */
    fun describe(): String =
        if (placed.isEmpty()) "Dein Zimmer ist noch leer" else "Dein Zimmer mit " + Avatars.join(placed.sorted().map { it.label })

    companion object {
        const val WIDTH = 360
        const val HEIGHT = 270
        private const val PER_ROUND = 5
        private const val FOR_GOAL = 5

        /** Jede fertige Runde zählt gleich viel, auch mit Fehlern: Belohnt wird das Üben. */
        fun earned(goalJustReached: Boolean): Int = PER_ROUND + if (goalJustReached) FOR_GOAL else 0

        fun earnedText(goalJustReached: Boolean): String =
            "+${earned(goalJustReached)} Münzen" + if (goalJustReached) ": $PER_ROUND für die Runde und $FOR_GOAL für dein Tagesziel" else ""

        /** Geschenk am Anfang; wer schon Sterne hat, bekommt mehr. */
        fun startCoins(stars: Int): Int = 20 + minOf(stars, 60)

        fun coinsText(coins: Int): String = if (coins == 1) "1 Münze" else "$coins Münzen"

        fun parse(saved: String?): Set<Furniture> =
            saved.orEmpty().split(",").mapNotNull { id -> Furniture.entries.firstOrNull { it.id == id } }.toSet()

        fun format(items: Set<Furniture>): String = items.sorted().joinToString(",") { it.id }
    }
}
