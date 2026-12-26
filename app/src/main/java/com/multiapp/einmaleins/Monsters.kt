package com.multiapp.einmaleins

import kotlin.random.Random

/** Monster-Arten für schwierige Aufgaben (Volksschule). [id] steht in den gespeicherten Daten und darf sich nie ändern. */
enum class Monster(val id: String, val label: String, val wild: Int, val tame: Int) {
    BLUBB("blubb", "Blubb", R.drawable.monster_blubb_wild, R.drawable.monster_blubb),
    ZOTTEL("zottel", "Zottel", R.drawable.monster_zottel_wild, R.drawable.monster_zottel),
    ZACKI("zacki", "Zacki", R.drawable.monster_zacki_wild, R.drawable.monster_zacki),
    FLAUSCHI("flauschi", "Flauschi", R.drawable.monster_flauschi_wild, R.drawable.monster_flauschi),
    KNUBBEL("knubbel", "Knubbel", R.drawable.monster_knubbel_wild, R.drawable.monster_knubbel),
    GLUPSCHI("glupschi", "Glupschi", R.drawable.monster_glupschi_wild, R.drawable.monster_glupschi),
    GRUMMEL("grummel", "Grummel", R.drawable.monster_grummel_wild, R.drawable.monster_grummel),
    KICHER("kicher", "Kicher", R.drawable.monster_kicher_wild, R.drawable.monster_kicher),
    TUPFI("tupfi", "Tupfi", R.drawable.monster_tupfi_wild, R.drawable.monster_tupfi),
    WACKEL("wackel", "Wackel", R.drawable.monster_wackel_wild, R.drawable.monster_wackel),
}

/** Jede gemerkte schwierige Aufgabe ist ein wildes Monster; mit [HEARTS] Herzen ist es zahm. */
object Monsters {
    const val HEARTS = 3
    const val ROUND = 10

    /** Dieselbe Aufgabe ist immer dasselbe Monster. */
    fun of(taskKey: String): Monster = Monster.entries[Math.floorMod(taskKey.hashCode(), Monster.entries.size)]

    /**
     * Aufgaben einer Runde: zuerst die Monster mit den meisten Herzen, damit bald eines zahm wird. Der Rest kommt aus
     * [fillers] und ist nie selbst ein Monster ([wildKeys]). Leer, wenn es kein Monster gibt.
     */
    fun round(wild: List<Task>, hearts: (Task) -> Int, fillers: List<Task>, wildKeys: Set<String>, random: Random = Random.Default): List<Task> {
        if (wild.isEmpty()) return emptyList()
        val monsters = wild.shuffled(random).sortedByDescending(hearts).take(ROUND)
        val rest = fillers.filter { it.key !in wildKeys }.distinctBy { it.key }.take(ROUND - monsters.size)
        return (monsters + rest).shuffled(random)
    }

    /** Satz nach einem neuen Herz; [hearts] ist der neue Stand. */
    fun heartText(monster: Monster, hearts: Int): String = when (val missing = HEARTS - hearts) {
        in Int.MIN_VALUE..0 -> "${monster.label} ist jetzt zahm!"
        1 -> "${monster.label} mag dich! Noch 1 Herz."
        else -> "${monster.label} mag dich! Noch $missing Herzen."
    }

    /** Satz am Ende einer Runde; null, wenn gar nichts dazugekommen ist. */
    fun roundText(tamed: List<Monster>, hearts: Int): String? = when {
        tamed.isNotEmpty() -> "${Avatars.join(tamed.distinct().map { it.label })} ${if (tamed.distinct().size == 1) "ist" else "sind"} jetzt zahm!"
        hearts > 0 -> "$hearts ${if (hearts == 1) "Herz" else "Herzen"} gesammelt. Mit $HEARTS Herzen wird ein Monster zahm."
        else -> null
    }

    fun wildText(count: Int): String = when (count) {
        0 -> "Keine wilden Monster"
        1 -> "1 wildes Monster"
        else -> "$count wilde Monster"
    }
}
