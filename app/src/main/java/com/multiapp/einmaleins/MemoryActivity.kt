package com.multiapp.einmaleins

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.avatar
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.chunky
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.goalCard
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.iconButton
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text

/** Memory: eine blaue Karte (Aufgabe) und eine gelbe Karte (Ergebnis) gehören zusammen. */
class MemoryActivity : Activity() {

    /** Das laufende Spiel; bleibt erhalten, wenn Android den Bildschirm neu aufbaut. */
    private class Game(val memory: Memory) {
        /** Was am Ende gespeichert wurde; null, solange noch Paare fehlen. So zählt jedes Spiel nur einmal. */
        var end: End? = null
    }

    private class End(val recordBefore: Int?, val goalBefore: Boolean)

    private var game: Game? = null
    private lateinit var op: Op
    private lateinit var profile: Profile
    private lateinit var progress: Progress
    private lateinit var sounds: Sounds
    private val handler = Handler(Looper.getMainLooper())
    private var missSince = 0L

    private lateinit var counterView: TextView
    private lateinit var messageView: TextView
    private lateinit var cardViews: List<LinearLayout>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        sounds = Sounds(progress)
        op = intent.op
        if (op !in MemoryTasks.OPS) return finish()
        profile = Profiles.current(this) ?: return finish()
        @Suppress("DEPRECATION") // der einfachste Weg ohne zusätzliche Bibliothek
        val running = lastNonConfigurationInstance as? Game
        if (running != null) show(running) else start()
    }

    @Deprecated("Deprecated in Java")
    override fun onRetainNonConfigurationInstance(): Any? = game

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        sounds.release()
        super.onDestroy()
    }

    private fun start() {
        val levels = MemoryTasks.levels(op) { progress.stars(op, it) }
        show(Game(Memory(MemoryTasks.draw(op, levels))))
    }

    private fun show(g: Game) {
        game = g
        if (g.memory.isFinished) return showEnd(g)
        buildScreen(g.memory)
        if (g.memory.missOpen) showMiss(g.memory) else showNext(g.memory)
    }

    private fun buildScreen(m: Memory) {
        val root = column()
        root.setPadding(dp(20), dp(16), dp(20), dp(16))
        counterView = text("", 18f, Font.BODY_BOLD)
        root.addView(row().apply {
            addView(iconButton(R.drawable.ic_close, "Spiel beenden") { finish() })
            addView(counterView, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(52) })
        }, fullWidth(0))
        messageView = text("", 17f, Font.BODY_BOLD).apply {
            // Platz für drei Zeilen, damit die Karten nicht verrutschen.
            minimumHeight = dp(92)
            minHeight = dp(92)
            setPadding(dp(14), dp(8), dp(14), dp(8))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        root.addView(messageView, fullWidth(10))
        cardViews = m.cards.indices.map { i -> pressable(Ui.WHITE, Ui.LINE, 18) { tap(i) } }
        root.addView(grid(3, cardViews, 10, 10, cellHeightDp = CARD_DP), fullWidth(14))
        cardViews.indices.forEach { draw(m, it) }
        updateCounter(m)
        setContentView(screen(root))
    }

    private fun updateCounter(m: Memory) {
        counterView.text = "${m.found} von ${m.pairs.size} Paaren"
    }

    /** Zeichnet die Karte [i] so, wie sie gerade liegt. */
    private fun draw(m: Memory, i: Int) {
        val card = m.cards[i]
        val colour = if (card.isTask) "Blaue Karte" else "Gelbe Karte"
        val view = cardViews[i]
        view.removeAllViews()
        view.setPadding(dp(4), dp(2), dp(4), dp(8))
        if (!m.isOpen(i)) {
            view.background = if (card.isTask) chunky(Ui.BLUE, Ui.BLUE_EDGE, 18) else chunky(Ui.YELLOW, Ui.YELLOW_EDGE, 18)
            view.addView(if (card.isTask) text("?", 44f, Font.TITLE_BOLD, Ui.WHITE) else icon(R.drawable.star_on, 48, Ui.WHITE))
            view.contentDescription = "$colour ${i + 1}, verdeckt"
            return
        }
        val edge = if (m.isFound(i)) Ui.GREEN else if (card.isTask) Ui.BLUE else Ui.YELLOW_EDGE
        view.background = chunky(if (m.isFound(i)) Ui.GREEN_LIGHT else if (card.isTask) Ui.WHITE else Ui.HINT_BG, edge, 18, pressable = false)
        val picture = card.pair.task.picture
        // „Viertel vor 6“ soll nach „Viertel“ umbrechen, nicht vor der 6.
        val value = if (card.isTask) card.pair.task.question else card.pair.answer.replace("vor ", "vor\u00A0").replace("nach ", "nach\u00A0")
        if (card.isTask && picture != Picture.None) {
            view.addView(PictureView(this, picture, Ui.color(op), CLOCK_SCALE), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        } else {
            view.addView(text(value, if (value.length <= 6) 26f else if (value.length <= 7) 22f else 19f, Font.TITLE_BOLD))
        }
        val state = if (m.isFound(i)) ", gefunden" else ""
        view.contentDescription = "$colour ${i + 1}: ${if (card.isTask && picture != Picture.None) "eine Uhr" else value}$state"
    }

    /** Karten, die sich geändert haben, drehen sich kurz auf. */
    private fun turn(m: Memory, changed: List<Int>) {
        for (i in changed) {
            draw(m, i)
            cardViews[i].scaleX = 0f
            cardViews[i].animate().scaleX(1f).setDuration(160).start()
        }
    }

    private fun tap(i: Int) {
        val m = game?.memory ?: return
        if (m.isFinished) return
        // Ein schneller Doppeltipp soll das falsche Paar nicht gleich wieder schließen.
        if (m.missOpen && SystemClock.uptimeMillis() - missSince < MISS_LOCK) return
        val before = m.cards.indices.filter { m.isOpen(it) }
        val result = m.tap(i)
        if (result == Tap.IGNORED) return
        handler.removeCallbacksAndMessages(null)
        turn(m, m.cards.indices.filter { m.isOpen(it) != it in before })
        when (result) {
            Tap.MATCH -> match(m, i)
            Tap.MISS -> showMiss(m)
            Tap.SAME_COLOUR -> showMessage(if (m.waitingIsTask == true) "Jetzt brauchst du eine gelbe Karte." else "Jetzt brauchst du eine blaue Karte.", Ui.HINT_BG, Ui.INK)
            else -> showNext(m)
        }
    }

    private fun match(m: Memory, i: Int) {
        val g = game ?: return
        // Beim letzten Paar sofort speichern, damit nichts verloren geht, wenn das Kind gleich danach aufhört.
        if (m.isFinished) end(g)
        sounds.play(Sound.RIGHT)
        val pair = m.cards[i].pair
        // Auch die erste Karte des Paars wird jetzt grün.
        m.cards.indices.filter { m.cards[it].pair == pair }.forEach { draw(m, it) }
        updateCounter(m)
        showMessage("${TaskView.praise()} ${pair.task.solution}", Ui.GREEN_LIGHT, Ui.GREEN_EDGE)
        if (m.isFinished) handler.postDelayed({ showEnd(g) }, TaskView.readingTime(pair.task) + 500)
    }

    private fun showMiss(m: Memory) {
        missSince = SystemClock.uptimeMillis()
        sounds.play(Sound.WRONG) // ohne Vibrieren: Zwei falsche Karten gehören hier zum Spiel
        showMessage("${m.missText()}\nMerk dir die zwei Karten!", Ui.ORANGE_LIGHT, Ui.ORANGE_TEXT)
        handler.postDelayed({
            val open = m.cards.indices.filter { m.isOpen(it) && !m.isFound(it) }
            m.closeMiss()
            turn(m, open)
            showNext(m)
        }, MISS_TIME)
    }

    private fun showNext(m: Memory) = showMessage(
        when (m.waitingIsTask) {
            null -> "Decke eine blaue und\neine gelbe Karte auf."
            true -> "Wo ist das Ergebnis?\nDecke eine gelbe Karte auf."
            false -> "Wo ist die Aufgabe?\nDecke eine blaue Karte auf."
        },
        Ui.WHITE, Ui.INK,
    )

    private fun showMessage(message: String, bg: Int, fg: Int) {
        messageView.text = message
        messageView.setTextColor(fg)
        messageView.background = rounded(bg, 20)
    }

    private fun end(g: Game): End = g.end ?: run {
        val goalBefore = progress.dailyGoal().goalReached(progress.today())
        progress.roundFinished()
        End(progress.saveMemoryRecord(op, g.memory.attempts), goalBefore).also { g.end = it }
    }

    private fun showEnd(g: Game) {
        val end = end(g)
        // Nicht noch einmal, wenn Android den Bildschirm nur neu aufbaut.
        @Suppress("DEPRECATION")
        if (lastNonConfigurationInstance == null) sounds.play(Sound.DONE)
        val goal = progress.dailyGoal()
        val today = progress.today()
        val root = column()
        root.gravity = Gravity.CENTER_HORIZONTAL
        root.addView(avatar(profile, 144))
        root.addView(text("Geschafft!", 40f, Font.TITLE_BOLD, Ui.color(op)), fullWidth(18))
        root.addView(text("Mit ${g.memory.attempts} Versuchen", 26f, Font.TITLE), fullWidth(6))
        root.addView(text(Memory.recordText(g.memory.attempts, end.recordBefore), 19f, Font.BODY_BOLD), fullWidth(8))
        grownCard(progress)?.let { root.addView(it, fullWidth(20)) }
        treasureStepCard(progress)?.let { root.addView(it, fullWidth(20)) }
        coinCard(progress, end.goalBefore)?.let { root.addView(it, fullWidth(20)) }
        familyRoundCard()?.let { root.addView(it, fullWidth(20)) }
        root.addView(goalCard(goal.roundsOn(today), goal.lineAfterRound(today, end.goalBefore)), fullWidth(24))
        root.addView(
            bigButton("Nochmal spielen", Ui.color(op), Ui.edge(op), iconRes = R.drawable.ic_again, heightDp = 72, sizeSp = 24f) { start() },
            fullWidth(28),
        )
        root.addView(bigButton("Zum Menü", Ui.WHITE, Ui.LINE, Ui.INK) { finish() }, fullWidth(20))
        setContentView(screen(root))
    }

    private companion object {
        const val CARD_DP = 112
        const val CLOCK_SCALE = 0.57f
        const val MISS_TIME = 2600L
        const val MISS_LOCK = 600L
    }
}
