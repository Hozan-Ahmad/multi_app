package com.multiapp.einmaleins

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.Space
import android.widget.TextView
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.avatar
import com.multiapp.einmaleins.Ui.bar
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
import com.multiapp.einmaleins.Ui.outlined
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text

/** Zahlenmauern: Zwei Steine nebeneinander ergeben zusammen den Stein darüber (Volksschule). */
class WallActivity : Activity() {

    /** Das laufende Spiel; bleibt erhalten, wenn Android den Bildschirm neu aufbaut. */
    private class Running(val wall: WallGame) {
        /** War das Tagesziel vor diesem Spiel schon geschafft? null, solange noch nicht gespeichert ist. */
        var goalBefore: Boolean? = null
        var showEnd = false
    }

    private var game: Running? = null
    private var input = ""
    private lateinit var op: Op
    private lateinit var profile: Profile
    private lateinit var progress: Progress
    private lateinit var sounds: Sounds
    private var reader: Reader? = null

    private lateinit var wallBox: LinearLayout
    private lateinit var messageView: TextView
    private lateinit var inputBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        sounds = Sounds(progress)
        reader = Reader.of(this, Profiles.current(this)?.grade)
        op = intent.op
        if (op !in WallTasks.OPS) return finish()
        profile = Profiles.current(this) ?: return finish()
        @Suppress("DEPRECATION") // der einfachste Weg ohne zusätzliche Bibliothek
        val running = lastNonConfigurationInstance as? Running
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
        sounds.release()
        super.onDestroy()
    }

    private fun start() {
        val levels = AdventureTasks.levels(op) { progress.stars(op, it) }
        show(Running(WallGame(op, WallTasks.draw(op, levels))))
        if (progress.readAloud && progress.soundOn) reader?.read(WallGame.RULE, asked = false)
    }

    private fun show(g: Running) {
        game = g
        input = ""
        if (g.showEnd) return showEnd(g)
        val w = g.wall
        val root = column()
        root.setPadding(dp(20), dp(16), dp(20), dp(16))
        root.addView(row().apply {
            addView(iconButton(R.drawable.ic_close, "Spiel beenden") { finish() })
            addView(bar((w.index + if (w.wallDone) 1 else 0) / w.walls.size.toFloat(), Ui.color(op)), LinearLayout.LayoutParams(0, dp(16), 1f).apply { marginStart = dp(14) })
            addView(text("Mauer ${w.index + 1} von ${w.walls.size}", 17f, Font.BODY_BOLD), LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(12) })
        }, fullWidth(0))
        wallBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(wallBox, fullWidth(20))
        messageView = text("", 17f, Font.BODY_BOLD).apply {
            setPadding(dp(14), dp(10), dp(14), dp(10))
            // Platz für den längsten Text, damit die Tasten darunter nicht springen.
            minHeight = dp(116)
            gravity = Gravity.CENTER
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        root.addView(row().apply {
            if (reader != null) addView(sideButton(R.drawable.ic_sound, "Vorlesen", Ui.WHITE, Ui.LINE, Ui.BLUE) { reader?.read(Speech.say("${messageView.text}", op), asked = true) })
            addView(messageView, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(8); marginEnd = dp(8) })
            addView(sideButton(R.drawable.ic_bulb, "Tipp", Ui.YELLOW, Ui.YELLOW_EDGE, Ui.INK) { say(w.hint(), Ui.HINT_BG, Ui.INK) }.apply { if (w.wallDone) visibility = View.INVISIBLE })
        }, fullWidth(16))
        inputBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(inputBox, fullWidth(14))
        if (w.wallDone) wallDone(g) else {
            say(WallGame.RULE, Ui.WHITE, Ui.INK)
            inputBox.addView(keypad(g), fullWidth(0))
        }
        drawWall(w)
        setContentView(screen(root))
    }

    private fun sideButton(iconRes: Int, title: String, face: Int, edge: Int, tint: Int, onClick: () -> Unit) = pressable(face, edge, 18) { onClick() }.apply {
        setPadding(0, 0, 0, dp(6))
        contentDescription = title
        addView(icon(iconRes, 28, tint))
        layoutParams = LinearLayout.LayoutParams(dp(54), dp(58))
    }

    private fun say(message: String, bg: Int, fg: Int) {
        messageView.text = message
        messageView.setTextColor(fg)
        messageView.background = rounded(bg, 20)
    }

    /** Die Mauer von oben nach unten; jede Reihe ist auf beiden Seiten um einen halben Stein schmäler. */
    private fun drawWall(w: WallGame) {
        wallBox.removeAllViews()
        val rows = w.current.rows
        for (r in rows.indices.reversed()) wallBox.addView(LinearLayout(this).apply {
            isBaselineAligned = false
            fun gap() = addView(Space(context), LinearLayout.LayoutParams(0, 1, r / 2f))
            if (r > 0) gap()
            rows[r].indices.forEach { addView(stoneView(w, Stone(r, it)), LinearLayout.LayoutParams(0, dp(if (rows.size > 3) 58 else 66), 1f).apply { marginStart = dp(3); marginEnd = dp(3) }) }
            if (r > 0) gap()
        }, fullWidth(if (r == rows.lastIndex) 0 else 5))
    }

    private fun stoneView(w: WallGame, s: Stone): View {
        val value = "${w.current.value(s)}"
        val place = "Reihe ${s.row + 1} von unten, Stein ${s.at + 1}"
        val size = if (w.current.rows.size > 3) 25f else 30f
        if (s in w.known) {
            val given = s in w.current.given
            return text(value, size, Font.TITLE, if (given) Ui.WHITE else Ui.GREEN_EDGE).apply {
                gravity = Gravity.CENTER
                background = if (given) chunky(Ui.BRICK, Ui.BRICK_EDGE, 12, 5, pressable = false) else chunky(Ui.GREEN_LIGHT, Ui.GREEN, 12, 5, pressable = false)
                setPadding(0, 0, 0, dp(5))
                contentDescription = "$place: $value"
            }
        }
        val on = s == w.selected
        return text(if (on && input.isNotEmpty()) input else "?", size, Font.TITLE, if (on) Ui.INK else Ui.MUTED).apply {
            gravity = Gravity.CENTER
            background = if (on) outlined(Ui.HINT_BG, Ui.YELLOW_EDGE, 4, 12) else outlined(Ui.WHITE, Ui.DASH, 2, 12)
            contentDescription = "$place, leer" + if (on) ", ausgewählt" + (if (input.isEmpty()) "" else ": $input") else ""
            setOnClickListener {
                if (s == w.selected) return@setOnClickListener
                w.select(s)
                input = ""
                // Der alte Tipp gehört zu einem anderen Stein.
                reader?.stop()
                say(WallGame.RULE, Ui.WHITE, Ui.INK)
                drawWall(w)
            }
        }
    }

    private fun keypad(g: Running) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        val keys = listOf("1", "2", "3", "⌫", "4", "5", "6", "", "7", "8", "9", "0").map { key ->
            when (key) {
                "⌫" -> deleteKey { type(g, input.dropLast(1)) }
                "" -> Space(context)
                else -> pressable(Ui.WHITE, Ui.LINE, 20) { if (input.length < 4) type(g, input + key) }.apply {
                    setPadding(0, 0, 0, dp(6))
                    addView(text(key, 30f, Font.TITLE))
                }
            }
        }
        addView(grid(4, keys, 10, 8, cellHeightDp = 56), fullWidth(0))
        addView(doneKey { if (input.isNotEmpty()) check(g) }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(58)).apply { topMargin = dp(10) })
    }

    private fun type(g: Running, text: String) {
        input = text
        drawWall(g.wall)
    }

    private fun check(g: Running) {
        val w = g.wall
        reader?.stop()
        val s = w.selected
        when (w.answer(input)) {
            WallAnswer.RIGHT -> {
                sounds.playCorrect()
                // Nach dem letzten Stein sofort speichern, damit nichts verloren geht, wenn das Kind gleich danach aufhört.
                if (w.isFinished) save(g)
                if (w.wallDone) return show(g)
                say("${TaskView.praise()} ${if (s == null) "" else w.current.value(s)} passt.", Ui.GREEN_LIGHT, Ui.GREEN_EDGE)
            }
            WallAnswer.WRONG -> say("Fast! ${w.hint()}", Ui.ORANGE_LIGHT, Ui.ORANGE_TEXT)
            WallAnswer.EARLY -> say(w.hint(), Ui.HINT_BG, Ui.INK)
        }
        type(g, "")
    }

    private fun wallDone(g: Running) {
        say("${TaskView.praise()} Die Mauer ist fertig.", Ui.GREEN_LIGHT, Ui.GREEN_EDGE)
        inputBox.addView(bigButton(if (g.wall.isFinished) "Fertig" else "Nächste Mauer", Ui.color(op), Ui.edge(op), heightDp = 72, sizeSp = 24f) {
            if (g.wall.isFinished) g.showEnd = true else g.wall.nextWall()
            show(g)
        }, fullWidth(0))
    }

    private fun save(g: Running): Boolean = g.goalBefore ?: run {
        val before = progress.dailyGoal().goalReached(progress.today())
        progress.roundFinished()
        before.also { g.goalBefore = it }
    }

    private fun showEnd(g: Running) {
        val goalBefore = save(g)
        val goal = progress.dailyGoal()
        val today = progress.today()
        val root = column()
        root.gravity = Gravity.CENTER_HORIZONTAL
        root.addView(avatar(profile, 144))
        root.addView(text("${g.wall.walls.size} Mauern gebaut!", 34f, Font.TITLE_BOLD, Ui.color(op)), fullWidth(18))
        root.addView(text("Gleich richtig: ${g.wall.firstTry} von ${g.wall.total} Steinen", 19f, Font.BODY_BOLD), fullWidth(8))
        grownCard(progress)?.let { root.addView(it, fullWidth(20)) }
        treasureStepCard(progress)?.let { root.addView(it, fullWidth(20)) }
        coinCard(progress, goalBefore)?.let { root.addView(it, fullWidth(20)) }
        familyRoundCard()?.let { root.addView(it, fullWidth(20)) }
        root.addView(goalCard(goal.roundsOn(today), goal.lineAfterRound(today, goalBefore)), fullWidth(20))
        root.addView(
            bigButton("Nochmal spielen", Ui.color(op), Ui.edge(op), iconRes = R.drawable.ic_again, heightDp = 72, sizeSp = 24f) { start() },
            fullWidth(28),
        )
        root.addView(bigButton("Zum Menü", Ui.WHITE, Ui.LINE, Ui.INK) { finish() }, fullWidth(20))
        setContentView(screen(root))
    }
}
