package com.multiapp.einmaleins

/** Die Klasse eines Kindes. Die Reihenfolge bestimmt, was eine „frühere Klasse“ ist. */
enum class Grade(val code: String, val label: String, val short: String) {
    VS1("VS1", "1. Klasse Volksschule", "VS 1"),
    VS2("VS2", "2. Klasse Volksschule", "VS 2"),
    VS3("VS3", "3. Klasse Volksschule", "VS 3"),
    VS4("VS4", "4. Klasse Volksschule", "VS 4"),
    MS1("MS1", "1. Klasse Mittelschule", "MS 1"),
    MS2("MS2", "2. Klasse Mittelschule", "MS 2"),
    MS3("MS3", "3. Klasse Mittelschule", "MS 3"),
    MS4("MS4", "4. Klasse Mittelschule", "MS 4");

    val isMiddleSchool: Boolean get() = this >= MS1

    companion object {
        /** Gilt für Kinder ohne gespeicherte Klasse (alle Kinder von vor diesem Update). */
        val DEFAULT = VS2

        /** Liest die gespeicherte Kurzform; fehlt sie oder ist sie unbekannt, gilt [DEFAULT]. */
        fun fromCode(code: String?): Grade = entries.firstOrNull { it.code == code } ?: DEFAULT
    }
}

object GradeRules {
    /** Name des Eintrags in der Datei „profiles“, unter dem die Klasse eines Kindes liegt. */
    fun key(profileId: Int): String = "grade_$profileId"
}
