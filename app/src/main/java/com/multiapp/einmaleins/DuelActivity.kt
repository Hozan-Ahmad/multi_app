package com.multiapp.einmaleins

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.avatar
import com.multiapp.einmaleins.Ui.bar
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.iconButton
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.wrap

/** Duell: Zwei Kinder rechnen an einem Handy abwechselnd, gegeneinander oder zusammen. */
class DuelActivity : Activity() {

    /** Auswahl vor dem Spiel; bleibt für „Nochmal“ erhalten. */
    private class Setup {
        var together = false
        val players = mutableListOf<Int>()

        /** Gewähltes Thema je Kind; fehlt es, ist „Gemischt“ gewählt. */
        val topics = mutableMapOf<Int, Op>()
    }

    private class Game(val duel: Duel, val players: List<Profile>) {
        /** Das Kind hat das Handy und sieht seine Aufgabe. */
        var ready = false

        /** Was jedes Kind bekommen hat; null, solange noch nicht gespeichert ist. */
        var rewards: List<String>? = null
    }

    private var setup = Setup()
    private var game: Game? = null
    private var sounds: List<Sounds> = emptyList()
    private val reader by lazy { Reader(this) }
    private lateinit var profiles: List<Profile>
    private lateinit var scroller: ScrollView
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        profiles = Profiles.all(this)
        if (profiles.size < 2) return finish()
        @Suppress("DEPRECATION") // der einfachste Weg ohne zusätzliche Bibliothek
        val old = lastNonConfigurationInstance as? Pair<*, *>
        (old?.first as? Setup)?.let { setup = it }
        val running = old?.second as? Game
        if (old == null && profiles.size == 2) setup.players += profiles.map { it.id }
        if (running != null) resume(running) else showSetup()
    }

    @Deprecated("Deprecated in Java")
    override fun onRetainNonConfigurationInstance(): Any = setup to game

    override fun onPause() {
        reader.stop()
        super.onPause()
    }

    override fun onDestroy() {
        reader.close()
        handler.removeCallbacksAndMessages(null)
        sounds.forEach { it.release() }
        super.onDestroy()
    }

    // --- Auswahl ---

    private fun showSetup() {
        game = null
        val y = if (::scroller.isInitialized) scroller.scrollY else 0
        val root = column()
        root.addView(header("Duell", Ui.INK) { finish() }, fullWidth(0))
        root.addView(grid(2, listOf(modeTile("Gegeneinander", "Wer schafft mehr?", false), modeTile("Zusammen", "Ein Ziel für beide", true)), 14, 0), fullWidth(20))

        root.addView(text("Wer spielt mit?", 21f, Font.TITLE, center = false), fullWidth(24))
        root.addView(grid(3, profiles.map { childTile(it) }, 10, 12, cellHeightDp = 138), fullWidth(12))

        val chosen = setup.players.map { id -> profiles.first { it.id == id } }
        if (chosen.size == 2) {
            root.addView(text("Was rechnet ihr?", 21f, Font.TITLE, center = false), fullWidth(24))
            chosen.forEach { root.addView(topicRow(it), fullWidth(12)) }
            root.addView(bigButton("Los geht's", Ui.GREEN, Ui.GREEN_EDGE, heightDp = 72, sizeSp = 24f) { start() }, fullWidth(26))
        } else {
            root.addView(text(if (chosen.isEmpty()) "Wählt zwei Kinder aus." else "Wählt noch ein Kind aus.", 17f, Font.BODY_BOLD, Ui.MUTED), fullWidth(24))
        }
        show(root)
        scroller.post { scroller.scrollTo(0, y) }
    }

    private fun modeTile(title: String, line: String, together: Boolean): View {
        val on = setup.together == together
        return pressable(if (on) Ui.YELLOW else Ui.WHITE, if (on) Ui.YELLOW_EDGE else Ui.LINE, 22) {
            setup.together = together
            showSetup()
        }.apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(14), dp(6), dp(20))
            isSelected = on
            contentDescription = "$title. $line"
            addView(text(title, 19f, Font.TITLE))
            addView(text(line, 15f, Font.BODY_BOLD), wrap(4))
        }
    }

    private fun childTile(p: Profile): View {
        val on = p.id in setup.players
        return pressable(if (on) Ui.YELLOW else Ui.WHITE, if (on) Ui.YELLOW_EDGE else Ui.LINE, 22) {
            if (!setup.players.remove(p.id)) {
                if (setup.players.size == 2) setup.players.removeAt(0) // ein drittes Kind ersetzt das zuerst gewählte
                setup.players += p.id
            }
            showSetup()
        }.apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(8), dp(4), dp(14))
            isSelected = on
            contentDescription = p.name
            addView(avatar(p, 68).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS })
            addView(text(p.name, 16f, Font.TITLE).apply { maxLines = 1 }, wrap(6))
        }
    }

    private fun topicRow(p: Profile) = pressable(Ui.WHITE, Ui.LINE, 22) { chooseTopic(p) }.apply {
        val topic = setup.topics[p.id]?.title ?: MIXED
        setPadding(dp(14), dp(10), dp(14), dp(16))
        contentDescription = "${p.name}: $topic. Thema ändern"
        addView(avatar(p.avatar, 48).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS })
        addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(text(topic, 19f, Font.TITLE, center = false))
            addView(text("${p.name}, ${p.grade.label}", 15f, Font.BODY_BOLD, Ui.MUTED, center = false))
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(12) })
        addView(icon(R.drawable.ic_chevron, 24, Ui.INK))
    }

    private fun chooseTopic(p: Profile) {
        val ops = Duel.topics(p.grade)
        AlertDialog.Builder(this)
            .setTitle("Thema für ${p.name}")
            .setItems((listOf(MIXED) + ops.map { it.title }).toTypedArray()) { _, i ->
                if (i == 0) setup.topics.remove(p.id) else setup.topics[p.id] = ops[i - 1]
                showSetup()
            }
            .setNegativeButton("Abbrechen", null)
            .show()
    }

    // --- Spiel ---

    private fun start() {
        val players = setup.players.map { id -> profiles.first { it.id == id } }
        val tasks = players.map { p ->
            val progress = Progress(this, p.id)
            Duel.draw(p.grade, setup.topics[p.id], progress::stars)
        }
        resume(Game(Duel(setup.together, tasks), players))
    }

    private fun resume(g: Game) {
        game = g
        handler.removeCallbacksAndMessages(null)
        sounds.forEach { it.release() }
        sounds = g.players.map { Sounds(Progress(this, it.id)) }
        step(g)
    }

    private fun step(g: Game) = when {
        g.duel.isFinished -> showEnd(g)
        g.ready -> showTask(g)
        else -> showHandover(g)
    }

    private fun color(player: Int) = if (player == 0) Ui.BLUE else Ui.PINK
    private fun edge(player: Int) = if (player == 0) Ui.BLUE_EDGE else Ui.PINK_EDGE

    /** Schließen, beide Kinder mit ihren Punkten; wer dran ist, steht in Farbe. */
    private fun scoreRow(g: Game, active: Int) = row().apply {
        addView(iconButton(R.drawable.ic_close, "Duell beenden") { finish() })
        g.players.forEachIndexed { i, p ->
            addView(LinearLayout(context).apply {
                gravity = Gravity.CENTER
                contentDescription = "${p.name}: ${g.duel.points(i)} Punkte"
                if (i != active) alpha = 0.55f
                addView(avatar(p.avatar, 40).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS })
                addView(text("${g.duel.points(i)}", 26f, Font.TITLE_BOLD, color(i)), wrap().apply { marginStart = dp(10) })
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
    }

    private fun showHandover(g: Game) {
        val i = g.duel.player
        val p = g.players[i]
        val root = column()
        root.addView(scoreRow(g, i), fullWidth(0))
        root.addView(bar(g.duel.turn / g.duel.total.toFloat(), Ui.GREEN), fullWidth(16))
        root.addView(avatar(p, 170), LinearLayout.LayoutParams(dp(170), dp(170)).apply { topMargin = dp(44) })
        root.addView(text("${p.name} ist dran", 32f, Font.TITLE_BOLD, color(i)), fullWidth(20))
        root.addView(text(if (g.duel.turn == 0) "${p.name} fängt an." else "Gib das Handy an ${p.name}.", 19f, Font.BODY_BOLD), fullWidth(8))
        root.addView(text("Aufgabe ${g.duel.turn / 2 + 1} von ${g.duel.perPlayer}", 17f, color = Ui.MUTED), fullWidth(6))
        root.addView(bigButton("Ich bin bereit", color(i), edge(i), heightDp = 76, sizeSp = 24f) {
            g.ready = true
            step(g)
        }, fullWidth(32))
        show(root)
    }

    private fun showTask(g: Game) {
        val i = g.duel.player
        val p = g.players[i]
        val task = g.duel.current
        val progress = Progress(this, p.id)
        val root = column()
        root.setPadding(dp(20), dp(16), dp(20), dp(16))
        root.addView(scoreRow(g, i), fullWidth(0))
        root.addView(text("${p.name}: ${task.op.title}", 18f, Font.TITLE, color(i)), fullWidth(10))
        val next = bigButton("Weiter", color(i), edge(i), heightDp = 72, sizeSp = 24f) { if (game === g) step(g) }.apply { visibility = View.GONE }
        lateinit var taskView: TaskView
        taskView = TaskView(this, task.op, compact = true, reader = reader.takeIf { !p.grade.isMiddleSchool }, readAloud = progress.readAloud && progress.soundOn) { answer ->
            val right = g.duel.answer(answer)
            g.ready = false
            if (task is Fact) progress.record(task, right)
            progress.logAnswer(task.op, right)
            if (!right) progress.addHard(listOf(task))
            // Nach der letzten Antwort sofort speichern, damit nichts verloren geht, wenn gleich jemand schließt.
            if (g.duel.isFinished) save(g)
            taskView.mark(right)
            if (right) {
                sounds[i].play(Sound.RIGHT)
                taskView.showMessage("${TaskView.praise(p.grade.isMiddleSchool)} ${task.solution}", Ui.GREEN_LIGHT, Ui.GREEN_EDGE)
                handler.postDelayed({ step(g) }, TaskView.readingTime(task))
            } else {
                sounds[i].wrong(window.decorView)
                val slip = if (p.grade.isMiddleSchool) Slips.note(task, answer) else null
                taskView.showMessage("Fast! Richtig ist ${task.solution}." + if (slip == null) "" else "\n$slip", Ui.ORANGE_LIGHT, Ui.ORANGE_TEXT)
                taskView.hideInput()
                next.visibility = View.VISIBLE
            }
        }
        taskView.show(task)
        root.addView(taskView, fullWidth(0))
        root.addView(next, fullWidth(12))
        show(root)
        // Lange Fragen oder Zeichnungen: bis zur Tastatur rutschen, sonst wäre „Fertig“ verdeckt.
        scroller.post { scroller.scrollTo(0, scroller.getChildAt(0).height) }
    }

    /** Beide bekommen dasselbe, egal wer gewonnen hat. */
    private fun save(g: Game): List<String> = g.rewards ?: g.players.map { p ->
        val progress = Progress(this, p.id)
        val before = progress.dailyGoal().goalReached(progress.today())
        val goal = progress.roundFinished()
        val reached = goal.goalReached(progress.today())
        val map = progress.treasureMap()
        listOfNotNull(
            if (p.grade.isMiddleSchool) null else "+${Room.earned(!before && reached)} Münzen",
            if (reached) "Tagesziel geschafft" else "Tagesziel: ${goal.roundsOn(progress.today())} von ${DailyGoal.GOAL} Runden",
            if (!p.grade.isMiddleSchool && map.justMoved) map.movedText() else null,
            if (p.grade.isMiddleSchool) null else Growth.reachedWith(progress.rounds())?.news,
        ).joinToString(" · ")
    }.also { g.rewards = it }

    private fun showEnd(g: Game) {
        val rewards = save(g)
        // Nicht noch einmal, wenn Android den Bildschirm nur neu aufbaut.
        @Suppress("DEPRECATION")
        if (lastNonConfigurationInstance == null) {
            // Einmal für beide; jedes Kind hat seinen eigenen Ton-Schalter.
            val on = g.players.indices.firstOrNull { Progress(this, g.players[it].id).soundOn }
            if (on != null) sounds[on].play(Sound.done(g.players.all { it.grade.isMiddleSchool }))
        }
        val duel = g.duel
        val (title, line) = duel.result(g.players.map { it.name })
        val root = column()
        val inFront = duel.winner.takeIf { !duel.together }
        root.addView(row().apply {
            gravity = Gravity.CENTER
            g.players.forEachIndexed { i, p ->
                if (inFront == null || inFront == i) {
                    val size = if (inFront == null) 120 else 160
                    addView(avatar(p, size), LinearLayout.LayoutParams(dp(size), dp(size)).apply { marginStart = dp(8); marginEnd = dp(8) })
                }
            }
        }, fullWidth(12))
        root.addView(text(title, 34f, Font.TITLE_BOLD, inFront?.let { color(it) } ?: Ui.GREEN_EDGE), fullWidth(18))
        root.addView(text(line, 19f, Font.BODY_BOLD), fullWidth(8))
        if (duel.together) root.addView(bar((duel.points(0) + duel.points(1)) / duel.total.toFloat(), Ui.GREEN), fullWidth(14))

        g.players.forEachIndexed { i, p ->
            root.addView(card().apply {
                addView(text("${p.name}: ${duel.points(i)} von ${duel.perPlayer}", 20f, Font.TITLE, color(i)), fullWidth(0))
                addView(text(rewards[i], 16f, Font.BODY_BOLD), fullWidth(4))
                val missed = duel.missed(i)
                if (missed.isNotEmpty()) {
                    addView(text("Das üben wir noch:", 15f, color = Ui.MUTED), fullWidth(10))
                    addView(text(fractions(missed.joinToString("\n") { it.review }), 18f, Font.TITLE, Ui.ORANGE_TEXT), fullWidth(2))
                }
            }, fullWidth(16))
        }
        FamilyStore(this).load().takeIf { it.isActive }?.let {
            val (jar, state) = it.afterRound()
            root.addView(familyCard(if (it.isFull) jar else "+2 Murmeln fürs Familien-Glas", state), fullWidth(16))
        }
        root.addView(bigButton("Nochmal", Ui.GREEN, Ui.GREEN_EDGE, iconRes = R.drawable.ic_again, heightDp = 72, sizeSp = 24f) {
            setup.players.reverse() // beim nächsten Mal fängt das andere Kind an
            start()
        }, fullWidth(26))
        root.addView(bigButton("Andere Auswahl", Ui.WHITE, Ui.LINE, Ui.INK) { showSetup() }, fullWidth(18))
        root.addView(bigButton("Fertig", Ui.WHITE, Ui.LINE, Ui.INK) { finish() }, fullWidth(18))
        show(root)
    }

    private fun show(root: LinearLayout) {
        scroller = screen(root)
        setContentView(scroller)
    }

    private companion object {
        const val MIXED = "Gemischt"
    }
}
