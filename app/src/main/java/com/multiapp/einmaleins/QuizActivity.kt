package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.bar
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.goalCard
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.iconButton
import com.multiapp.einmaleins.Ui.itemPicture
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.stars
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.wrap

/** Übungsrunde mit großer Zahlen-Tastatur, Tipps und Sternen am Ende. */
class QuizActivity : Activity() {

    /** Die laufende Runde mit dem Stand davor; jede Antwort wird sofort gespeichert, darum muss er vorher gemerkt werden. */
    private class Round(val played: List<Task>, val masteryBefore: Map<Fact, Mastery>, val starsBefore: Int, val totalBefore: Int, val rankBefore: Rank?) {
        val session = QuizSession(played)

        /** Neue Herzen und zahme Monster aus dieser Runde. */
        var hearts = 0
        val tamed = mutableListOf<Monster>()

        /** War das Tagesziel schon vor dieser Runde geschafft? null, solange die Runde noch nicht gezählt ist. */
        var goalBefore: Boolean? = null

        /** Verlauf der Stufe vor dieser Runde und ihr Ergebnis; null, solange die Runde läuft oder gemischt ist. */
        var record: Pair<History, RoundResult>? = null

        /** Bisherige Rechenzeit; solange die App im Hintergrund ist, steht die Uhr. */
        var activeMs = 0L
    }

    private var round: Round? = null
    private lateinit var session: QuizSession
    private lateinit var progress: Progress
    private lateinit var sounds: Sounds
    private var mode = MODE_TABLE
    private var table = 0
    private var op = Op.MULTIPLY

    /** Mittelschule: sachliche Texte, keine Figur und keine Kleidung. */
    private var calm = false
    private var reader: Reader? = null
    private var resumedAt = 0L
    private val handler = Handler(Looper.getMainLooper())

    private lateinit var barFill: View
    private lateinit var barRest: View
    private lateinit var counterView: TextView
    private lateinit var taskView: TaskView
    private lateinit var nextButton: View
    private lateinit var monsterView: LinearLayout

    /** Volksschule: Schwierige Aufgaben sind Monster zum Zähmen. */
    private val taming get() = mode == MODE_HARD && !calm

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        calm = Profiles.current(this)?.grade?.isMiddleSchool == true
        sounds = Sounds(progress)
        reader = Reader.of(this, Profiles.current(this)?.grade)
        mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_TABLE
        table = intent.getIntExtra(EXTRA_TABLE, 1)
        op = intent.op
        @Suppress("DEPRECATION") // der einfachste Weg ohne zusätzliche Bibliothek
        val running = lastNonConfigurationInstance as? Round
        if (running != null) show(running) else startRound()
    }

    /** Stellt sich das Handy um (z. B. auf dunkles Design), baut Android den Bildschirm neu auf; die Runde läuft dann weiter. */
    @Deprecated("Deprecated in Java")
    override fun onRetainNonConfigurationInstance(): Any? = round

    override fun onResume() {
        super.onResume()
        resumedAt = SystemClock.elapsedRealtime()
    }

    override fun onPause() {
        reader?.stop()
        round?.let { it.activeMs += SystemClock.elapsedRealtime() - resumedAt }
        super.onPause()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        sounds.release()
        reader?.close()
        super.onDestroy()
    }

    private fun accent(): Int = Ui.color(op)
    private fun accentEdge(): Int = Ui.edge(op)

    private fun startRound() {
        handler.removeCallbacksAndMessages(null)
        val facts = when (mode) {
            MODE_TABLE -> Tasks.round(op, table)
            MODE_HARD -> if (calm) progress.hardTasks(op).shuffled().take(15) else monsterRound()
            else -> Tasks.mixed(op, Rank.MIX_ROUND)
        }
        if (facts.isEmpty()) {
            finish()
            return
        }
        resumedAt = SystemClock.elapsedRealtime()
        show(Round(facts, masteryNow(facts), if (mode == MODE_TABLE) progress.stars(op, table) else 0, progress.totalStars(), progress.rank(op)))
    }

    /** Ist die Runde nicht voll mit Monstern, kommen Aufgaben aus Stufen dazu, die das Kind schon geschafft hat. */
    private fun monsterRound(): List<Task> {
        val done = (1..op.units).filter { progress.stars(op, it) > 0 }
        val fillers = done.flatMap { Tasks.round(op, it) }.shuffled() + Tasks.mixed(op, 2 * Monsters.ROUND)
        return Monsters.round(progress.hardTasks(op), progress::hearts, fillers, progress.hardKeys())
    }

    private fun show(r: Round) {
        round = r
        session = r.session
        buildQuizScreen()
        showQuestion()
    }

    private fun masteryNow(played: List<Task>): Map<Fact, Mastery> {
        val hard = progress.hardKeys()
        return played.filterIsInstance<Fact>().associateWith { progress.mastery(it, hard) }
    }

    private fun buildQuizScreen() {
        val root = column()
        root.setPadding(dp(20), dp(24), dp(20), dp(24))

        barFill = View(this).apply { background = rounded(Ui.GREEN, 9) }
        barRest = View(this)
        counterView = text("", 17f, Font.BODY_BOLD)
        root.addView(row().apply {
            addView(iconButton(R.drawable.ic_close, "Runde beenden") { finish() })
            addView(LinearLayout(context).apply {
                background = rounded(Ui.TRACK, 9)
                addView(barFill, LinearLayout.LayoutParams(0, dp(18), 0f))
                addView(barRest, LinearLayout.LayoutParams(0, dp(18), 1f))
            }, LinearLayout.LayoutParams(0, dp(18), 1f).apply { marginStart = dp(14); marginEnd = dp(12) })
            addView(counterView)
        }, fullWidth(0))

        val title = when (mode) {
            MODE_TABLE -> op.tableTitle(table)
            MODE_HARD -> "Schwierige Aufgaben"
            else -> "Alles gemischt"
        }
        monsterView = row().apply { gravity = Gravity.CENTER; minimumHeight = dp(60) }
        root.addView(if (taming) monsterView else text(title, 22f, Font.TITLE, accent()), fullWidth(if (taming) 8 else 14))

        taskView = TaskView(this, op, reader = reader, readAloud = progress.readAloud && progress.soundOn) { check(it) }
        root.addView(taskView, fullWidth(0))

        nextButton = bigButton("Weiter", accent(), accentEdge(), heightDp = 72, sizeSp = 24f) { showQuestion() }
        root.addView(nextButton, fullWidth(12))

        setContentView(screen(root))
    }

    private fun showQuestion() {
        val task = session.current ?: return showResult()
        counterView.text = "${session.solved} von ${session.total}"
        val f = session.solved.toFloat() / session.total
        (barFill.layoutParams as LinearLayout.LayoutParams).weight = f
        (barRest.layoutParams as LinearLayout.LayoutParams).weight = 1f - f
        barFill.requestLayout()
        if (taming) showMonster(task, progress.hearts(task))
        taskView.show(task)
        nextButton.visibility = View.GONE
    }

    /** Das Monster dieser Aufgabe mit seinen Herzen; Aufgaben dazwischen haben keines. */
    private fun showMonster(task: Task, hearts: Int) {
        monsterView.removeAllViews()
        if (task.key !in progress.hardKeys() && hearts < Monsters.HEARTS) {
            monsterView.addView(text("Aufgabe zwischendurch", 20f, Font.TITLE, accent()))
            monsterView.contentDescription = null
            return
        }
        val monster = Monsters.of(task.key)
        monsterView.contentDescription = "${monster.label}, $hearts von ${Monsters.HEARTS} Herzen"
        monsterView.addView(icon(if (hearts >= Monsters.HEARTS) monster.tame else monster.wild, 60))
        monsterView.addView(text(monster.label, 22f, Font.TITLE, accent()), wrap().apply { marginStart = dp(10); marginEnd = dp(10) })
        repeat(Monsters.HEARTS) { monsterView.addView(icon(if (it < hearts) R.drawable.heart_on else R.drawable.heart_off, 26)) }
    }

    /** Ein Herz für ein Monster, das gleich beim ersten Versuch gelöst wurde; gibt den Satz dazu zurück. */
    private fun giveHeart(task: Task): String? {
        if (!taming || task in session.missedFacts || task.key !in progress.hardKeys()) return null
        val hearts = progress.addHeart(task)
        val monster = Monsters.of(task.key)
        round?.let {
            it.hearts++
            if (hearts >= Monsters.HEARTS) it.tamed += monster
        }
        showMonster(task, hearts)
        return Monsters.heartText(monster, hearts)
    }

    private fun check(answer: String) {
        val task = session.current ?: return
        val firstTry = task !in session.missedFacts
        val correct = session.answer(answer)
        if (firstTry) progress.logAnswer(op, correct)
        if (task is Fact) progress.record(task, correct)
        if (correct) {
            sounds.play(Sound.RIGHT)
            taskView.mark(true)
            val heart = giveHeart(task)
            taskView.showMessage("${TaskView.praise(calm)} ${task.solution}" + if (heart == null) "" else "\n$heart", Ui.GREEN_LIGHT, Ui.GREEN_EDGE)
            handler.postDelayed({ showQuestion() }, TaskView.readingTime(task) + if (heart == null) 0 else 900)
        } else {
            sounds.wrong(window.decorView)
            taskView.mark(false)
            val explain = calm && task is SchoolTask && task.steps.isNotEmpty()
            val slip = if (calm) Slips.note(task, answer) else null
            val message = if (explain) "Fast! Richtig ist: ${(task as SchoolTask).shortSolution}.\n${slip ?: "Die Aufgabe kommt nochmal."}" // kurz, darunter steht der Rechenweg
            else "Fast! Richtig ist ${task.solution}.\n${slip ?: "Diese Aufgabe kommt gleich nochmal."}"
            taskView.showMessage(message, Ui.ORANGE_LIGHT, Ui.ORANGE_TEXT)
            taskView.hideInput()
            if (explain) taskView.showSteps(task.steps)
            nextButton.visibility = View.VISIBLE
        }
    }

    private fun showResult() {
        val round = round ?: return
        val played = round.played
        val stars = session.stars()
        val missed = session.missedFacts
        // Falsch beantwortete Aufgaben merken; in der Fehler-Runde ohne Fehler gelöste wieder entfernen.
        progress.addHard(missed)
        if (mode == MODE_HARD && calm) { // in der Volksschule entscheiden die Herzen
            val missedKeys = missed.map { it.key }.toSet()
            progress.removeHard(played.filter { it.key !in missedKeys })
        }
        if (mode == MODE_TABLE) progress.saveStars(op, table, stars)
        // Jede Runde zählt nur einmal fürs Tagesziel, auch wenn dieser Bildschirm neu aufgebaut wird.
        val goalBefore = round.goalBefore ?: progress.dailyGoal().goalReached(progress.today()).also {
            round.goalBefore = it
            progress.roundFinished()
            if (mode == MODE_MIX) progress.saveMix(op, session.firstTry)
            if (mode == MODE_TABLE) {
                progress.recordExam(op, table, Exam.percent(session.firstTry, session.total))
                val seconds = if (calm && progress.timeOn) ((round.activeMs + SystemClock.elapsedRealtime() - resumedAt) / 1000).toInt().coerceAtLeast(1) else 0
                val result = RoundResult(progress.today(), session.firstTry, session.total, seconds)
                round.record = progress.history(op, table) to result
                progress.addToHistory(op, table, result)
            }
        }
        // Nicht noch einmal, wenn Android den Bildschirm nur neu aufbaut.
        @Suppress("DEPRECATION")
        if (lastNonConfigurationInstance == null) sounds.play(Sound.done(calm))
        val goal = progress.dailyGoal()
        val today = progress.today()

        val root = column()
        if (!calm) root.addView(icon(R.drawable.hero, 176), Ui.run { wrap(8) })
        root.addView(stars(stars, if (calm) 40 else 64, 8), fullWidth(14))
        val (title, line) = when (stars) {
            3 -> "Perfekt!" to "Alles beim ersten Mal richtig!"
            2 -> "Sehr gut!" to "Fast alles beim ersten Mal richtig."
            else -> "Gut geübt!" to "Mit jeder Runde wirst du besser."
        }
        root.addView(text(if (calm) "${session.firstTry} von ${session.total}" else title, 40f, Font.TITLE_BOLD, accent()), fullWidth(14))
        root.addView(
            text(if (calm) "beim ersten Versuch richtig" else "$line\nBeim ersten Versuch richtig: ${session.firstTry} von ${session.total}", 18f),
            fullWidth(if (calm) 2 else 8),
        )

        val rank = progress.rank(op)
        if (calm && rank != null && rank != round.rankBefore) {
            root.addView(card().apply {
                addView(icon(rank.picture, 84))
                addView(text("Neuer Rang: ${rank.label}", 22f, Font.TITLE), fullWidth(6))
                addView(text(Rank.nextText(progress.totalStars(op), op.maxStars, progress.mixBest(op)), 16f, Font.BODY_BOLD, Ui.MUTED), fullWidth(4))
            }, fullWidth(18))
        }

        if (calm) round.record?.let { (before, now) ->
            root.addView(card().apply {
                addView(text(before.compare(now), 18f, Font.TITLE))
                before.compareTime(now)?.let { addView(text(it, 16f, Font.BODY_BOLD, Ui.MUTED), fullWidth(6)) }
                if (before.rounds.isNotEmpty()) {
                    addView(HistoryView(context, before.add(now), accent()), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(HistoryView.HEIGHT)).apply { topMargin = dp(12) })
                }
            }, fullWidth(18))
        }

        val gain = RoundGain.text(
            known = RoundGain.newlyKnown(round.masteryBefore, masteryNow(played)).map { it.question.replace(' ', '\u00A0') }, // „7 × 8“ nie umbrechen
            hardSolved = if (mode == MODE_HARD && calm) played.size - missed.size else 0,
            oldStars = if (calm) 0 else round.starsBefore, // in der Mittelschule steht der Rekord in einer eigenen Karte
            newStars = if (mode == MODE_TABLE) stars else 0,
            recovered = missed.size,
        )
        if (gain != null) {
            root.addView(card().apply {
                addView(text("Das hast du geschafft", 17f, Font.BODY_BOLD))
                addView(text(gain, 19f, Font.TITLE, Ui.GREEN_EDGE), fullWidth(6))
            }, fullWidth(18))
        }

        if (taming) Monsters.roundText(round.tamed, round.hearts)?.let { line ->
            root.addView(card().apply {
                if (round.tamed.isNotEmpty()) addView(row().apply {
                    gravity = Gravity.CENTER
                    round.tamed.distinct().take(4).forEach { addView(icon(it.tame, 72)) }
                }, fullWidth(0))
                addView(text(line, 20f, Font.TITLE, Ui.GREEN_EDGE), fullWidth(6))
            }, fullWidth(18))
        }

        if (missed.isNotEmpty()) {
            root.addView(card().apply {
                addView(text("Diese Aufgaben üben wir noch:", 17f, Font.BODY_BOLD))
                addView(text(fractions(missed.map { it.review }.distinct().joinToString("\n")), 19f, Font.TITLE, Ui.ORANGE_TEXT).apply {
                    if (op == Op.FRACTIONS || op == Op.PERCENT || op == Op.FRACTION_CALC) setLineSpacing(dp(8).toFloat(), 1f)
                }, fullWidth(6))
                if (!calm) addView(text("Sie warten bei deinen Monstern.", 16f, Font.BODY_BOLD, Ui.MUTED), fullWidth(6))
            }, fullWidth(18))
        }

        if (!calm) Profiles.current(this)?.let { root.addView(wardrobeCard(it.grade, round.totalBefore), fullWidth(18)) }

        grownCard(progress)?.let { root.addView(it, fullWidth(18)) }
        treasureStepCard(progress)?.let { root.addView(it, fullWidth(18)) }
        coinCard(progress, goalBefore)?.let { root.addView(it, fullWidth(18)) }
        familyRoundCard()?.let { root.addView(it, fullWidth(18)) }
        root.addView(goalCard(goal.roundsOn(today), goal.lineAfterRound(today, goalBefore, calm)), fullWidth(20))

        if (!taming || progress.hardTasks(op).isNotEmpty()) root.addView(
            bigButton("Nochmal", accent(), accentEdge(), iconRes = R.drawable.ic_again, heightDp = 72, sizeSp = 24f) { startRound() },
            fullWidth(28),
        )
        root.addView(bigButton("Zum Menü", Ui.WHITE, Ui.LINE, Ui.INK) { finish() }, fullWidth(20))
        setContentView(screen(root))
    }

    /** Neue Kleidung aus dieser Runde oder wie weit es noch bis zum nächsten Teil ist. */
    private fun wardrobeCard(grade: Grade, totalBefore: Int): LinearLayout = card().apply {
        val total = progress.totalStars()
        val gained = total - totalBefore
        if (gained > 0) addView(text("+$gained ${if (gained == 1) "neuer Stern" else "neue Sterne"}", 17f, Font.BODY_BOLD), fullWidth(0))
        val new = Outfits.newItems(totalBefore, total)
        if (new.isNotEmpty()) {
            addView(row().apply {
                gravity = Gravity.CENTER
                new.forEach { addView(itemPicture(it, 64)) }
            }, fullWidth(8))
            addView(text("Neu: ${Avatars.join(new.map { it.label })}!", 22f, Font.TITLE), fullWidth(8))
            addView(bigButton("Anziehen", Ui.GREEN, Ui.GREEN_EDGE) {
                startActivity(Intent(this@QuizActivity, WardrobeActivity::class.java))
            }, fullWidth(12))
            return@apply
        }
        val reachable = Outfits.reachable(grade) { progress.totalStars(it) }
        addView(text(Outfits.goalText(total, reachable), 17f, Font.BODY_BOLD), fullWidth(if (gained > 0) 6 else 0))
        val next = Outfits.next(total)
        if (next != null && next.stars <= reachable) addView(bar(total.toFloat() / next.stars, Ui.YELLOW), fullWidth(10))
    }

    companion object {
        const val EXTRA_MODE = "mode"
        const val EXTRA_TABLE = "table"
        const val MODE_TABLE = "table"
        const val MODE_MIX = "mix"
        const val MODE_HARD = "hard"
    }
}
