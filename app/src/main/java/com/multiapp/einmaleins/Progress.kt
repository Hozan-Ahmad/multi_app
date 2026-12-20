package com.multiapp.einmaleins

import android.content.Context

/** Speichert Sterne pro Reihe und die Aufgaben, die noch schwerfallen. */
class Progress(context: Context) {
    private val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)

    fun stars(table: Int): Int = prefs.getInt("stars_$table", 0)

    fun saveStars(table: Int, stars: Int) {
        if (stars > stars(table)) prefs.edit().putInt("stars_$table", stars).apply()
    }

    var soundOn: Boolean
        get() = prefs.getBoolean("sound", true)
        set(value) = prefs.edit().putBoolean("sound", value).apply()

    fun totalStars(): Int = (1..10).sumOf { stars(it) }

    fun hardFacts(): List<Fact> =
        prefs.getStringSet("hard", emptySet())!!.mapNotNull { Fact.fromKey(it) }

    fun addHard(facts: Collection<Fact>) {
        if (facts.isEmpty()) return
        val set = prefs.getStringSet("hard", emptySet())!!.toMutableSet()
        set += facts.map { it.key }
        prefs.edit().putStringSet("hard", set).apply()
    }

    fun removeHard(facts: Collection<Fact>) {
        if (facts.isEmpty()) return
        val set = prefs.getStringSet("hard", emptySet())!!.toMutableSet()
        set -= facts.map { it.key }.toSet()
        prefs.edit().putStringSet("hard", set).apply()
    }
}
