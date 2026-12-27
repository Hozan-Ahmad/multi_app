package com.multiapp.einmaleins

/** Die Welt, durch die das Tier im Abenteuer eines Themas läuft. Das Ziel ist zugleich der [sticker]. */
data class World(val op: Op, val background: Int, val goal: Int, val sticker: String, val atGoal: String)

/** Alle Welten in der Reihenfolge der Themen. Eine neue Welt braucht nur einen Eintrag hier und zwei Bilder aus tools/zeichnungen.py. */
object Worlds {
    val ALL: List<World> = listOf(
        World(Op.PLUS_MINUS, R.drawable.world_farm, R.drawable.goal_tractor, "Traktor", "am Traktor"),
        World(Op.COMPARE, R.drawable.world_jungle, R.drawable.goal_croc, "Krokodil", "am Krokodil"),
        World(Op.DOUBLES, R.drawable.world_garden, R.drawable.goal_butterfly, "Schmetterling", "am Schmetterling"),
        World(Op.SHAPES, R.drawable.world_playroom, R.drawable.goal_teddy, "Teddybär", "beim Teddybären"),
        World(Op.MULTIPLY, R.drawable.world_forest, R.drawable.goal_treehouse, "Baumhaus", "am Baumhaus"),
        World(Op.DIVIDE, R.drawable.world_island, R.drawable.goal_ship, "Schatzschiff", "am Schatzschiff"),
        World(Op.PLUS_MINUS_100, R.drawable.world_ocean, R.drawable.goal_submarine, "U-Boot", "am U-Boot"),
        World(Op.CLOCK, R.drawable.world_station, R.drawable.goal_train, "Zug", "am Zug"),
        World(Op.MONEY, R.drawable.world_market, R.drawable.goal_stand, "Marktstand", "am Marktstand"),
        World(Op.METERS, R.drawable.world_building, R.drawable.goal_crane, "Kran", "am Kran"),
        World(Op.CALENDAR, R.drawable.world_party, R.drawable.goal_cake, "Torte", "bei der Torte"),
        World(Op.PLUS_MINUS_1000, R.drawable.world_space, R.drawable.goal_rocket, "Rakete", "an der Rakete"),
        World(Op.REMAINDER, R.drawable.world_fair, R.drawable.goal_wheel, "Riesenrad", "am Riesenrad"),
        World(Op.WEIGHTS, R.drawable.world_zoo, R.drawable.goal_elephant, "Elefant", "beim Elefanten"),
        World(Op.ROMAN, R.drawable.world_rome, R.drawable.goal_colosseum, "Kolosseum", "am Kolosseum"),
        World(Op.FRACTIONS, R.drawable.world_pizzeria, R.drawable.goal_oven, "Pizzaofen", "am Pizzaofen"),
        World(Op.LARGE_NUMBERS, R.drawable.world_dino, R.drawable.goal_dino, "Dinosaurier", "am Dinosaurier"),
        World(Op.WRITTEN_TIMES, R.drawable.world_winter, R.drawable.goal_snowman, "Schneemann", "am Schneemann"),
        World(Op.WRITTEN_DIVIDE, R.drawable.world_knights, R.drawable.goal_castle, "Burg", "an der Burg"),
        World(Op.GEOMETRY, R.drawable.world_harbor, R.drawable.goal_lighthouse, "Leuchtturm", "am Leuchtturm"),
        World(Op.LENGTHS, R.drawable.world_airport, R.drawable.goal_plane, "Flugzeug", "am Flugzeug"),
        World(Op.DECIMALS, R.drawable.world_robots, R.drawable.goal_robot, "Roboter", "beim Roboter"),
        World(Op.DECIMAL_CALC, R.drawable.world_stage, R.drawable.goal_guitar, "Gitarre", "bei der Gitarre"),
        World(Op.AREA, R.drawable.world_camp, R.drawable.goal_tent, "Zelt", "am Zelt"),
        World(Op.PERCENT, R.drawable.world_cinema, R.drawable.goal_popcorn, "Popcorn", "beim Popcorn"),
        World(Op.FRACTION_CALC, R.drawable.world_chocolate, R.drawable.goal_chocolate, "Schokolade", "bei der Schokolade"),
        World(Op.MIXED_NUMBERS, R.drawable.world_icecream, R.drawable.goal_sundae, "Eisbecher", "beim Eisbecher"),
        World(Op.EVERYDAY, R.drawable.world_city, R.drawable.goal_scooter, "E-Scooter", "beim E-Scooter"),
        World(Op.ANGLES, R.drawable.world_skate, R.drawable.goal_skateboard, "Skateboard", "beim Skateboard"),
        World(Op.DIVISIBILITY, R.drawable.world_race, R.drawable.goal_racecar, "Rennauto", "beim Rennauto"),
        World(Op.NEGATIVES, R.drawable.world_arctic, R.drawable.goal_igloo, "Iglu", "am Iglu"),
        World(Op.EQUATIONS, R.drawable.world_detective, R.drawable.goal_safe, "Tresor", "am Tresor"),
        World(Op.VOLUME, R.drawable.world_pool, R.drawable.goal_slide, "Wasserrutsche", "an der Wasserrutsche"),
        World(Op.RATIO, R.drawable.world_mountains, R.drawable.goal_compass, "Kompass", "beim Kompass"),
        World(Op.PYTHAGORAS, R.drawable.world_egypt, R.drawable.goal_pyramid, "Pyramide", "an der Pyramide"),
        World(Op.CIRCLE, R.drawable.world_biketour, R.drawable.goal_bike, "Fahrrad", "beim Fahrrad"),
        World(Op.CYLINDER, R.drawable.world_festival, R.drawable.goal_drums, "Schlagzeug", "beim Schlagzeug"),
        World(Op.DATA, R.drawable.world_stadium, R.drawable.goal_cup, "Pokal", "beim Pokal"),
        World(Op.POWERS, R.drawable.world_lab, R.drawable.goal_microscope, "Mikroskop", "beim Mikroskop"),
    )

    /** null = zu diesem Thema gibt es noch kein Abenteuer; neue Themen bekommen gleich eine Welt. */
    fun forOp(op: Op): World? = ALL.firstOrNull { it.op == op }

    /** Welten der eigenen und früherer Klassen; schon gesammelte Sticker bleiben immer sichtbar. */
    fun album(grade: Grade, countOf: (Op) -> Int): List<World> =
        ALL.filter { Topics.byOp(it.op).grade.ordinal <= grade.ordinal || countOf(it.op) > 0 }

    /** Name, unter dem gespeichert ist, wie oft das Ziel erreicht wurde. Nicht ändern, sonst gehen Sticker verloren. */
    fun stickerKey(op: Op): String = "sticker_abenteuer_${op.name}"

    fun stickerText(world: World, count: Int, calm: Boolean = false): String =
        if (calm) (if (count <= 1) "Sticker: ${world.sticker}" else "${world.sticker}: $count-mal erreicht")
        else if (count <= 1) "Neuer Sticker: ${world.sticker}!" else "Schon $count-mal ${world.atGoal}!"
}
