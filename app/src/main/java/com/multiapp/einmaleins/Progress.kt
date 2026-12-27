package com.multiapp.einmaleins

import android.content.Context
import java.util.TimeZone

/** Speichert den Fortschritt eines Kindes, ohne Angabe von dem, das gerade übt (jedes Kind hat seine eigene Datei). */
class Progress(context: Context, profileId: Int = with(Profiles) { context.currentProfileId }) {
    private val prefs = context.getSharedPreferences(ProfileRules.progressFile(profileId), Context.MODE_PRIVATE)

    private val family = FamilyStore(context)

    fun stars(op: Op, table: Int): Int = prefs.getInt(op.starsKey(table), 0)

    fun saveStars(op: Op, table: Int, stars: Int) {
        if (stars > stars(op, table)) prefs.edit().putInt(op.starsKey(table), stars).apply()
    }

    var soundOn: Boolean
        get() = prefs.getBoolean("sound", true)
        set(value) = prefs.edit().putBoolean("sound", value).apply()

    /** Kurz vibrieren, wenn eine Antwort falsch ist. */
    var vibrateOn: Boolean
        get() = prefs.getBoolean("vibrieren", true)
        set(value) = prefs.edit().putBoolean("vibrieren", value).apply()

    /** Jede neue Aufgabe von selbst vorlesen (Volksschule). */
    var readAloud: Boolean
        get() = prefs.getBoolean("vorlesen_auto", false)
        set(value) = prefs.edit().putBoolean("vorlesen_auto", value).apply()

    fun totalStars(op: Op): Int = (1..op.units).sumOf { stars(op, it) }

    /** Alle Sterne aus allen Themen; danach richtet sich, welche Kleidung frei ist. */
    fun totalStars(): Int = Op.entries.sumOf { totalStars(it) }

    // --- Rang (Mittelschule) ---

    /** Meiste richtige beim ersten Versuch in einer gemischten Runde dieses Themas. */
    fun mixBest(op: Op): Int = prefs.getInt("mix_best_${op.name}", 0)

    fun saveMix(op: Op, firstTry: Int) {
        if (firstTry > mixBest(op)) prefs.edit().putInt("mix_best_${op.name}", firstTry).apply()
    }

    fun rank(op: Op): Rank? = Rank.of(totalStars(op), op.maxStars, mixBest(op))

    // --- Sticker aus den Abenteuern ---

    /** Wie oft das Kind im Abenteuer dieses Themas schon am Ziel war. */
    fun stickers(op: Op): Int = prefs.getInt(Worlds.stickerKey(op), 0)

    /** Zählt einmal Ankommen dazu; gibt den neuen Stand zurück. */
    fun addSticker(op: Op): Int {
        val count = stickers(op) + 1
        prefs.edit().putInt(Worlds.stickerKey(op), count).apply()
        return count
    }

    // --- Zimmer des Tiers ---

    fun room(): Room = Room(
        // Beim ersten Mal gibt es Startgeld; fest wird es mit der ersten Runde oder dem ersten Kauf.
        coins = if (prefs.contains("coins")) prefs.getInt("coins", 0) else Room.startCoins(totalStars()),
        owned = Room.parse(prefs.getString("room_owned", null)),
        placed = Room.parse(prefs.getString("room_placed", null)),
    )

    fun saveRoom(room: Room) {
        prefs.edit()
            .putInt("coins", room.coins)
            .putString("room_owned", Room.format(room.owned))
            .putString("room_placed", Room.format(room.placed))
            .apply()
    }

    // --- Das Tier wächst ---

    /** Alle fertigen Runden; vor der ersten gezählten geschätzt aus den Sternen. */
    fun rounds(): Int = if (prefs.contains("runden")) prefs.getInt("runden", 0) else Growth.startRounds(totalStars())

    // --- Memory ---

    /** Die wenigsten Versuche, mit denen das Kind das Memory dieses Themas geschafft hat; null = noch nie gespielt. */
    fun memoryRecord(op: Op): Int? = prefs.getInt("memory_rekord_${op.name}", 0).takeIf { it > 0 }

    /** Merkt sich [attempts], wenn es ein Rekord ist; gibt den Rekord davor zurück. */
    fun saveMemoryRecord(op: Op, attempts: Int): Int? {
        val before = memoryRecord(op)
        if (before == null || attempts < before) prefs.edit().putInt("memory_rekord_${op.name}", attempts).apply()
        return before
    }

    // --- Verlauf und eigener Rekord ---

    fun history(op: Op, level: Int): History = History.parse(prefs.getString("verlauf_${op.name}_$level", null))

    fun addToHistory(op: Op, level: Int, round: RoundResult) {
        prefs.edit().putString("verlauf_${op.name}_$level", history(op, level).add(round).format()).apply()
    }

    /** Uhr für die Runden; nur an, wenn man sie selbst einschaltet. */
    var timeOn: Boolean
        get() = prefs.getBoolean("time_on", false)
        set(value) = prefs.edit().putBoolean("time_on", value).apply()

    // --- Schularbeit (alle Einträge beginnen mit „exam_“) ---

    /** Die eingetragene Schularbeit mit dem heutigen Stand; null = keine eingetragen. */
    fun exam(): Exam? {
        val topics = Exam.parse(prefs.getString("exam_topics", null))
        if (topics.isEmpty()) return null
        return Exam(prefs.getLong("exam_day", 0), topics) { (op, level) ->
            val best = "exam_best_${op.name}_$level"
            val last = "exam_last_${op.name}_$level"
            LevelState(
                if (prefs.contains(best)) prefs.getInt(best, 0) else null,
                if (prefs.contains(last)) prefs.getLong(last, 0) else null,
                stars(op, level),
            )
        }
    }

    /** Neues Datum oder andere Themen; bisherige Ergebnisse bleiben. */
    fun saveExam(day: Long, topics: List<Op>) {
        prefs.edit().putLong("exam_day", day).putString("exam_topics", Exam.format(topics)).apply()
    }

    /** Löscht nur die Schularbeit; Sterne und alles andere bleiben. */
    fun deleteExam() {
        val edit = prefs.edit()
        prefs.all.keys.filter { it.startsWith("exam_") }.forEach { edit.remove(it) }
        edit.apply()
    }

    /** Merkt sich eine fertige Runde für die Schularbeit, wenn eine eingetragen ist. */
    fun recordExam(op: Op, level: Int, percent: Int) {
        if (!prefs.contains("exam_topics")) return
        val best = "exam_best_${op.name}_$level"
        prefs.edit()
            .putInt(best, maxOf(prefs.getInt(best, 0), percent))
            .putLong("exam_last_${op.name}_$level", today())
            .apply()
    }

    // --- Wochenbericht für Eltern ---

    fun weekLog(): WeekLog = WeekLog.parse(prefs.getString("woche_tage", null))

    /** Zählt die erste Antwort auf eine Aufgabe; Wiederholungen nach einem Fehler zählen nicht. */
    fun logAnswer(op: Op, right: Boolean) {
        prefs.edit().putString("woche_tage", weekLog().answer(today(), op, right).format()).apply()
    }

    // --- Schatzkarte der Woche (Volksschule) ---

    fun treasureMap(): TreasureMap = TreasureMap(weekLog(), today())

    // --- Knobelaufgabe des Tages ---

    /** Wie weit die Knobelaufgabe vom Tag [day] ist. */
    fun riddleState(day: Long): RiddleState = when {
        prefs.getLong("knobel_tag", -1) != day -> RiddleState.OPEN
        prefs.getBoolean("knobel_geloest", false) -> RiddleState.SOLVED
        else -> RiddleState.SHOWN
    }

    /** So viele Knobelaufgaben hat das Kind selbst gelöst. */
    fun riddlesSolved(): Int = prefs.getInt("knobel_zahl", 0)

    /** Merkt sich die erledigte Aufgabe; nur selbst gelöste zählen und bringen [coins]. Jeder Tag zählt nur einmal. */
    fun finishRiddle(day: Long, solved: Boolean, coins: Int) {
        if (riddleState(day) != RiddleState.OPEN) return
        val edit = prefs.edit().putLong("knobel_tag", day).putBoolean("knobel_geloest", solved)
        if (solved) edit.putInt("knobel_zahl", riddlesSolved() + 1)
        if (solved && coins > 0) edit.putInt("coins", room().coins + coins)
        edit.apply()
    }

    // --- Fortschritts-Tafel ---

    /** Merkt sich jede Antwort für die Fortschritts-Tafel. */
    fun record(fact: Fact, correct: Boolean) {
        val key = "s_${fact.key}"
        val old = prefs.getInt(key, 0)
        prefs.edit().putInt(key, MasteryRules.nextStreak(old, correct)).apply()
    }

    fun mastery(fact: Fact, hardKeys: Set<String>): Mastery {
        val key = "s_${fact.key}"
        val streak = if (prefs.contains(key)) prefs.getInt(key, 0) else null
        return MasteryRules.mastery(streak, fact.key in hardKeys)
    }

    fun hardKeys(): Set<String> = prefs.getStringSet("hard", emptySet())!!

    // --- Tagesziel ---

    fun dailyGoal(): DailyGoal = DailyGoal(
        day = prefs.getLong("goal_day", -1),
        roundsToday = prefs.getInt("goal_rounds", 0),
        lastGoalDay = prefs.getLong("goal_last", -10),
        streak = prefs.getInt("goal_streak", 0),
        lastPauseDay = prefs.getLong("goal_pause", DailyGoal.NO_PAUSE),
    )

    /** Zählt eine fertige Runde und gibt Münzen (auch die von der Schatzkarte) und eine Murmel fürs Familien-Glas; gibt den neuen Stand zurück. */
    fun roundFinished(): DailyGoal {
        val today = today()
        val before = dailyGoal()
        val goal = before.onRoundFinished(today)
        val justReached = !before.goalReached(today) && goal.goalReached(today)
        val week = weekLog().round(today)
        prefs.edit()
            .putLong("goal_day", goal.day)
            .putInt("goal_rounds", goal.roundsToday)
            .putLong("goal_last", goal.lastGoalDay)
            .putInt("goal_streak", goal.streak)
            .putLong("goal_pause", goal.lastPauseDay)
            .putInt("coins", room().coins + Room.earned(justReached) + TreasureMap(week, today).found)
            .putInt("runden", rounds() + 1)
            .putString("woche_tage", week.format())
            .apply()
        family.roundFinished()
        return goal
    }

    /** Heutiger Tag als fortlaufende Nummer, in der Zeitzone des Handys. */
    fun today(): Long {
        val now = System.currentTimeMillis()
        return (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L
    }

    fun hardTasks(op: Op): List<Task> =
        prefs.getStringSet("hard", emptySet())!!.mapNotNull { Tasks.fromKey(it) }.filter { it.op == op }

    fun addHard(facts: Collection<Task>) {
        if (facts.isEmpty()) return
        val set = prefs.getStringSet("hard", emptySet())!!.toMutableSet()
        set += facts.map { it.key }
        prefs.edit().putStringSet("hard", set).apply()
    }

    // --- Monster (Volksschule): jede schwierige Aufgabe ist eines ---

    fun hearts(task: Task): Int = prefs.getInt("monster_herz_${task.key}", 0)

    /** Ein Herz mehr; beim letzten ist das Monster zahm und die Aufgabe nicht mehr schwierig. Gibt den neuen Stand zurück. */
    fun addHeart(task: Task): Int {
        val hearts = hearts(task) + 1
        if (hearts < Monsters.HEARTS) {
            prefs.edit().putInt("monster_herz_${task.key}", hearts).apply()
        } else {
            val monster = Monsters.of(task.key)
            prefs.edit()
                .putStringSet("hard", hardKeys() - task.key)
                .remove("monster_herz_${task.key}")
                .putInt("monster_${monster.id}", tamed(monster) + 1)
                .apply()
        }
        return hearts
    }

    /** Wie oft das Kind diese Art schon gezähmt hat. */
    fun tamed(monster: Monster): Int = prefs.getInt("monster_${monster.id}", 0)

    /** Wilde Monster in den Themen dieser und der früheren Klassen. */
    fun wildMonsters(grade: Grade): List<Pair<Op, List<Task>>> {
        val (own, review) = Topics.forGrade(grade)
        return (own + review).map { it.op to hardTasks(it.op) }.filter { it.second.isNotEmpty() }
    }

    fun removeHard(facts: Collection<Task>) {
        if (facts.isEmpty()) return
        val set = prefs.getStringSet("hard", emptySet())!!.toMutableSet()
        set -= facts.map { it.key }.toSet()
        prefs.edit().putStringSet("hard", set).apply()
    }
}
