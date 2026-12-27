package com.multiapp.einmaleins

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.goalCard
import com.multiapp.einmaleins.Ui.iconButton
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.sticker
import com.multiapp.einmaleins.Ui.text

/** Abenteuer: Mit jeder richtigen Antwort läuft das eigene Tier weiter, bis es am Ziel einen Sticker bekommt. */
class AdventureActivity : Activity() {

    /** Das laufende Spiel; bleibt erhalten, wenn Android den Bildschirm neu aufbaut. */
    private class Game(val adventure: Adventure) {
        /** Was am Ziel gespeichert wurde; null, solange das Tier noch unterwegs ist. So zählt jedes Spiel nur einmal. */
        var arrival: Arrival? = null
    }

    private class Arrival(val stickers: Int, val goalBefore: Boolean)

    private var game: Game? = null
    private lateinit var world: World
    private lateinit var profile: Profile
    private lateinit var progress: Progress
    private val calm get() = profile.grade.isMiddleSchool // sachliche Texte
    private lateinit var sounds: Sounds
    private var reader: Reader? = null
    private val handler = Handler(Looper.getMainLooper())

    private lateinit var counterView: TextView
    private lateinit var pathView: PathView
    private lateinit var taskView: TaskView
    private lateinit var nextButton: View
    private lateinit var scroller: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        sounds = Sounds(progress)
        reader = Reader.of(this, Profiles.current(this)?.grade)
        world = Worlds.forOp(intent.op) ?: return finish()
        profile = Profiles.current(this) ?: return finish()
        @Suppress("DEPRECATION") // der einfachste Weg ohne zusätzliche Bibliothek
        val running = lastNonConfigurationInstance as? Game
        if (running != null) show(running) else start()
    }

    @Deprecated("Deprecated in Java")
    override fun onRetainNonConfigurationInstance(): Any? = game

    override fun onPause() {
        reader?.stop()
        super.onPause()
    }

    override fun onDestroy() {
        reader?.close()
        handler.removeCallbacksAndMessages(null)
        sounds.release()
        super.onDestroy()
    }

    private fun start() {
        val levels = AdventureTasks.levels(world.op) { progress.stars(world.op, it) }
        show(Game(Adventure { AdventureTasks.draw(world.op, levels) }))
    }

    private fun show(g: Game) {
        game = g
        if (g.adventure.isFinished) return showGoal(g)
        buildScreen()
        pathView.place(g.adventure.field)
        showTask()
        if (g.adventure.secondTry) showHint(g.adventure.current)
    }

    private fun buildScreen() {
        val root = column()
        root.setPadding(dp(20), dp(16), dp(20), dp(16))
        counterView = text("", 18f, Font.BODY_BOLD)
        root.addView(row().apply {
            addView(iconButton(R.drawable.ic_close, "Spiel beenden") { finish() })
            addView(counterView, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(52) })
        }, fullWidth(0))
        pathView = PathView(this, world, profile)
        root.addView(pathView, fullWidth(10))
        taskView = TaskView(this, world.op, compact = true, reader = reader, readAloud = progress.readAloud && progress.soundOn) { check(it) }
        root.addView(taskView, fullWidth(0))
        nextButton = bigButton("Weiter", Ui.color(world.op), Ui.edge(world.op), heightDp = 72, sizeSp = 24f) { showTask() }
        root.addView(nextButton, fullWidth(12))
        scroller = screen(root)
        setContentView(scroller)
    }

    /**
     * Passt nicht alles auf den Bildschirm (Zeichnung, lange Frage oder Tipp), rutscht er bis zur Tastatur,
     * sonst wäre „Fertig“ verdeckt. Nach einer richtigen Antwort geht es zurück zum Weg.
     */
    private fun scrollTo(input: Boolean) {
        scroller.post { scroller.smoothScrollTo(0, if (input) scroller.getChildAt(0).height else 0) }
    }

    private fun showTask() {
        val g = game ?: return
        if (g.adventure.isFinished) return showGoal(g)
        counterView.text = PathView.label(g.adventure.field)
        taskView.show(g.adventure.current)
        nextButton.visibility = View.GONE
        scrollTo(input = true)
    }

    private fun showHint(task: Task, answer: String? = null) {
        taskView.showMessage("Fast! Versuch es nochmal.\n${(if (calm && answer != null) Slips.hint(task, answer) else null) ?: task.hint()}", Ui.HINT_BG, Ui.INK)
        scrollTo(input = true)
    }

    private fun check(answer: String) {
        val g = game ?: return
        val task = g.adventure.current
        val move = g.adventure.answer(answer)
        if (task is Fact && move.firstTry) progress.record(task, move.right)
        if (move.firstTry) progress.logAnswer(task.op, move.right)
        if (!move.right) {
            sounds.wrong(window.decorView)
            progress.addHard(listOf(task))
            if (move.showSolution) {
                taskView.mark(false)
                taskView.showMessage("Richtig ist ${task.solution}.\n${(if (calm) Slips.note(task, answer) else null) ?: "Diese Aufgabe kommt später nochmal."}", Ui.ORANGE_LIGHT, Ui.ORANGE_TEXT)
                taskView.hideInput()
                nextButton.visibility = View.VISIBLE
                scrollTo(input = true)
            } else {
                taskView.retry(afterMistake = true)
                taskView.mark(false)
                showHint(task, answer)
            }
            return
        }
        // Am Ziel sofort speichern, damit nichts verloren geht, wenn das Kind gleich danach aufhört.
        if (g.adventure.isFinished) arrive(g)
        sounds.play(Sound.RIGHT)
        taskView.mark(true)
        taskView.showMessage(AdventureTexts.right(TaskView.praise(calm), task.solution, move, calm), Ui.GREEN_LIGHT, Ui.GREEN_EDGE)
        counterView.text = PathView.label(move.to)
        pathView.move(move)
        scrollTo(input = false)
        handler.postDelayed({ showTask() }, TaskView.readingTime(task) + if (move.chest || move.jump) 700 else 0)
    }

    private fun arrive(g: Game): Arrival = g.arrival ?: run {
        val goalBefore = progress.dailyGoal().goalReached(progress.today())
        progress.roundFinished()
        Arrival(progress.addSticker(world.op), goalBefore).also { g.arrival = it }
    }

    private fun showGoal(g: Game) {
        val arrival = arrive(g)
        // Nicht noch einmal, wenn Android den Bildschirm nur neu aufbaut.
        @Suppress("DEPRECATION")
        if (lastNonConfigurationInstance == null) sounds.play(Sound.done(calm))
        val goal = progress.dailyGoal()
        val today = progress.today()
        val root = column()
        root.addView(PathView(this, world, profile).apply { place(Adventure.FIELDS) }, fullWidth(0))
        root.addView(text(if (calm) "${g.adventure.firstTry} von ${g.adventure.total}" else "Geschafft!", 40f, Font.TITLE_BOLD, Ui.color(world.op)), fullWidth(18))
        if (calm) root.addView(text("beim ersten Versuch richtig", 18f), fullWidth(2))
        val size = if (calm) 88 else 144
        root.addView(sticker(world, size), LinearLayout.LayoutParams(dp(size), dp(size)).apply { topMargin = dp(12) })
        root.addView(text(Worlds.stickerText(world, arrival.stickers, calm), if (calm) 18f else 24f, Font.TITLE), fullWidth(if (calm) 6 else 12))
        val missed = g.adventure.missed
        if (missed.isNotEmpty()) {
            root.addView(card().apply {
                addView(text("Diese Aufgaben üben wir noch:", 17f, Font.BODY_BOLD))
                addView(text(fractions(missed.map { it.review }.distinct().joinToString("\n")), 19f, Font.TITLE, Ui.ORANGE_TEXT), fullWidth(6))
                if (!calm) addView(text("Sie warten bei deinen Monstern.", 16f, Font.BODY_BOLD, Ui.MUTED), fullWidth(6))
            }, fullWidth(18))
        }
        grownCard(progress)?.let { root.addView(it, fullWidth(18)) }
        treasureStepCard(progress)?.let { root.addView(it, fullWidth(18)) }
        coinCard(progress, arrival.goalBefore)?.let { root.addView(it, fullWidth(18)) }
        familyRoundCard()?.let { root.addView(it, fullWidth(18)) }
        root.addView(goalCard(goal.roundsOn(today), goal.lineAfterRound(today, arrival.goalBefore, calm)), fullWidth(20))
        root.addView(
            bigButton("Nochmal spielen", Ui.color(world.op), Ui.edge(world.op), iconRes = R.drawable.ic_again, heightDp = 72, sizeSp = 24f) { start() },
            fullWidth(28),
        )
        root.addView(bigButton("Zum Menü", Ui.WHITE, Ui.LINE, Ui.INK) { finish() }, fullWidth(20))
        setContentView(screen(root))
    }
}
