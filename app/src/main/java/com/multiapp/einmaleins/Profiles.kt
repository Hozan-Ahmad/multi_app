package com.multiapp.einmaleins

import android.content.Context

/** Ein Kind, das mit der App übt. */
data class Profile(val id: Int, val name: String, val avatar: String, val grade: Grade = Grade.DEFAULT,
    val outfit: Set<Item> = emptySet(), val growth: Growth = Growth.BIG)

object ProfileRules {
    const val MAX_NAME = 15
    const val MAX_PROFILES = 8
    val AVATARS = listOf("🦊", "🐼", "🦄", "🐸", "🐯", "🐧", "🦁", "🐨", "🐰", "🐬")

    /** Bereinigt einen eingegebenen Namen; null, wenn er leer ist. */
    fun cleanName(input: String): String? =
        input.trim().replace(Regex("\\s+"), " ").take(MAX_NAME).ifEmpty { null }

    /**
     * Name der Datei, in der der Fortschritt eines Kindes liegt. Das erste Kind nutzt die Datei
     * aus der Zeit vor den Profilen – so bleiben bereits gesammelte Sterne erhalten.
     */
    fun progressFile(id: Int): String = if (id == 1) "progress" else "progress_$id"
}

/** Speichert die Kinder-Profile und welches Kind gerade übt. */
object Profiles {
    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences("profiles", Context.MODE_PRIVATE)

    fun all(context: Context): List<Profile> {
        val p = prefs(context)
        return p.getString("ids", "")!!.split(",").mapNotNull { it.toIntOrNull() }.map { id ->
            val grade = Grade.fromCode(p.getString(GradeRules.key(id), null))
            Profile(
                id, p.getString("name_$id", "?")!!, p.getString("avatar_$id", "🙂")!!, grade,
                Outfits.parse(p.getString(Outfits.key(id), null)),
                if (grade.isMiddleSchool) Growth.BIG else Growth.of(Progress(context, id).rounds()),
            )
        }
    }

    fun create(context: Context, name: String, avatar: String, grade: Grade): Profile {
        val p = prefs(context)
        val id = p.getInt("next_id", 1)
        val ids = all(context).map { it.id } + id
        p.edit()
            .putInt("next_id", id + 1)
            .putString("ids", ids.joinToString(","))
            .putString("name_$id", name)
            .putString("avatar_$id", avatar)
            .putString(GradeRules.key(id), grade.code)
            .apply()
        return Profile(id, name, avatar, grade)
    }

    fun delete(context: Context, id: Int) {
        val ids = all(context).map { it.id } - id
        prefs(context).edit()
            .putString("ids", ids.joinToString(","))
            .remove("name_$id")
            .remove("avatar_$id")
            .remove(GradeRules.key(id))
            .remove(Outfits.key(id))
            .apply()
        context.deleteSharedPreferences(ProfileRules.progressFile(id))
    }

    /** Ändert die Klasse eines Kindes; Sterne und Fortschritt bleiben unverändert. */
    fun setGrade(context: Context, id: Int, grade: Grade) {
        prefs(context).edit().putString(GradeRules.key(id), grade.code).apply()
    }

    fun setOutfit(context: Context, id: Int, outfit: Set<Item>) {
        prefs(context).edit().putString(Outfits.key(id), Outfits.format(outfit)).apply()
    }

    var Context.currentProfileId: Int
        get() = prefs(this).getInt("current", 1)
        set(value) = prefs(this).edit().putInt("current", value).apply()

    fun current(context: Context): Profile? =
        all(context).firstOrNull { it.id == context.currentProfileId }
}
