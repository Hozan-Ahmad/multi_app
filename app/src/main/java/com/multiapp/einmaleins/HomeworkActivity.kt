package com.multiapp.einmaleins

import android.app.Activity
import android.graphics.Paint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.avatar
import com.multiapp.einmaleins.Ui.bar
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.goalCard
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.iconButton
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text

/** Schule spielen: Das Tier zeigt seine Hausübung, das Kind findet und verbessert die Fehler. */
class HomeworkActivity : Activity() {

    /** Das laufende Spiel; bleibt erhalten, wenn Android den Bildschirm neu aufbaut. */
    private class Game(val homework: Homework) {
        /** War das Tagesziel vor diesem Spiel schon geschafft? null, solange noch nicht gespeichert ist. */
        var goalBefore: Boolean? = null
        var showEnd = false
    }

    private var game: Game? = null
    private lateinit var op: Op
    private lateinit var profile: Profile
    private lateinit var progress: Progress
    private lateinit var sounds: Sounds
    private var reader: Reader? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        sounds = Sounds(progress)
        reader = Reader.of(this, Profiles.current(this)?.grade)
        op = intent.op
        if (op !in HomeworkTasks.OPS) return finish()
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
        val levels = AdventureTasks.levels(op) { progress.stars(op, it) }
        show(Game(Homework(HomeworkTasks.draw(op, levels))))
    }

    private fun show(g: Game) {
        game = g
        handler.removeCallbacksAndMessages(null)
        if (g.showEnd) return showEnd(g)
        val h = g.homework
        val root = column()
        root.setPadding(dp(20), dp(16), dp(20), dp(16))
        root.addView(row().apply {
            addView(iconButton(R.drawable.ic_close, "Spiel beenden") { finish() })
            addView(bar((h.index + if (h.step == HomeworkStep.DONE) 1 else 0) / h.items.size.toFloat(), Ui.color(op)), LinearLayout.LayoutParams(0, dp(16), 1f).apply { marginStart = dp(14) })
            addView(text("${h.index + 1} von ${h.items.size}", 17f, Font.BODY_BOLD), LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(12) })
        }, fullWidth(0))
        when (h.step) {
            HomeworkStep.JUDGE -> judge(root, g)
            HomeworkStep.FIX -> fix(root, g)
            HomeworkStep.DONE -> done(root, g)
        }
        setContentView(screen(root))
    }

    private fun judge(root: LinearLayout, g: Game) {
        val h = g.homework
        root.addView(speech(if (h.index == 0) "Das ist meine Hausübung. Findest du meine Fehler?" else ASK[h.index % ASK.size]), fullWidth(18))
        root.addView(sheet(h.current, checked = false), fullWidth(18))
        fun button(title: String, icon: Int, face: Int, edge: Int, saysRight: Boolean) = bigButton(title, face, edge, iconRes = icon, heightDp = 84, sizeSp = 22f) {
            if (h.step == HomeworkStep.JUDGE) {
                if (h.judge(saysRight)) sounds.play(Sound.RIGHT) else sounds.wrong(window.decorView)
                afterStep(g)
            }
        }
        root.addView(grid(2, listOf(
            button("Stimmt", R.drawable.ic_check, Ui.GREEN, Ui.GREEN_EDGE, true),
            button("Fehler", R.drawable.ic_close, Ui.POPPY, Ui.POPPY_EDGE, false),
        ), 14, 0, cellHeightDp = 84), fullWidth(26))
    }

    private fun fix(root: LinearLayout, g: Game) {
        val h = g.homework
        val line = if (h.lastJudgement) "Gut aufgepasst! ${h.current.shown} ist falsch. Was ist richtig?" else "Schau genau: ${h.current.shown} stimmt nicht. Hilfst du mir?"
        root.addView(speech(line), fullWidth(10))
        lateinit var taskView: TaskView
        taskView = TaskView(this, op, compact = true, reader = reader, readAloud = progress.readAloud && progress.soundOn) { answer ->
            if (h.fix(answer)) {
                sounds.play(Sound.RIGHT)
                afterStep(g)
            } else {
                sounds.wrong(window.decorView)
                taskView.mark(false)
                taskView.showMessage(h.current.fact.hint(), Ui.ORANGE_LIGHT, Ui.ORANGE_TEXT)
                handler.postDelayed({ taskView.retry() }, RETRY_MS)
            }
        }
        taskView.show(h.current.fact)
        root.addView(taskView, fullWidth(0))
    }

    private fun done(root: LinearLayout, g: Game) {
        val h = g.homework
        val mistake = h.current.mistake
        val line = when {
            mistake != null -> "${mistake.reason} Danke, jetzt weiß ich es!"
            h.lastJudgement -> "${TaskView.praise()} Das habe ich gut gerechnet."
            else -> "Doch, das stimmt. Rechne noch einmal nach!"
        }
        root.addView(speech(line), fullWidth(18))
        root.addView(sheet(h.current, checked = true), fullWidth(18))
        root.addView(bigButton(if (h.isFinished) "Fertig" else "Weiter", Ui.color(op), Ui.edge(op), heightDp = 72, sizeSp = 24f) {
            if (h.isFinished) g.showEnd = true else h.next()
            show(g)
        }, fullWidth(26))
    }

    private fun afterStep(g: Game) {
        // Nach der letzten Rechnung sofort speichern, damit nichts verloren geht, wenn das Kind gleich danach aufhört.
        if (g.homework.isFinished) save(g)
        show(g)
    }

    /** Das Tier mit Sprechblase. */
    private fun speech(line: String) = row().apply {
        addView(avatar(profile, 84).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS })
        addView(text(line, 18f, Font.BODY_BOLD, center = false).apply {
            background = rounded(Ui.WHITE, 20)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            minHeight = dp(76)
            gravity = Gravity.CENTER_VERTICAL
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(12) })
    }

    /** Das Heft mit der Rechnung; [checked]: Falsches ist durchgestrichen, das Richtige steht darunter. */
    private fun sheet(item: HomeworkItem, checked: Boolean) = card(26).apply {
        gravity = Gravity.CENTER
        minimumHeight = dp(180)
        val size = if (item.text.length > 12) 38f else 46f
        val wrong = checked && item.mistake != null
        addView(text(item.text, if (wrong) 32f else size, Font.TITLE_BOLD, if (wrong) Ui.MUTED else if (checked) Ui.GREEN else Ui.INK).apply {
            if (wrong) {
                paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                contentDescription = "Falsch war: ${item.text}"
            }
        }, fullWidth(0))
        if (wrong) addView(text(item.fact.solution, size, Font.TITLE_BOLD, Ui.GREEN), fullWidth(10))
    }

    private fun save(g: Game): Boolean = g.goalBefore ?: run {
        val before = progress.dailyGoal().goalReached(progress.today())
        progress.roundFinished()
        before.also { g.goalBefore = it }
    }

    private fun showEnd(g: Game) {
        val goalBefore = save(g)
        // Nicht noch einmal, wenn Android den Bildschirm nur neu aufbaut.
        @Suppress("DEPRECATION")
        if (lastNonConfigurationInstance == null) sounds.play(Sound.DONE)
        val h = g.homework
        val goal = progress.dailyGoal()
        val today = progress.today()
        val root = column()
        root.gravity = Gravity.CENTER_HORIZONTAL
        root.addView(avatar(profile, 144))
        root.addView(text("Danke für deine Hilfe!", 32f, Font.TITLE_BOLD, Ui.color(op)), fullWidth(18))
        root.addView(text(h.resultText(), 22f, Font.TITLE), fullWidth(8))
        root.addView(text("Richtig geprüft: ${h.judgedWell} von ${h.items.size}", 18f, Font.BODY_BOLD), fullWidth(6))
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

    private companion object {
        const val RETRY_MS = 700L
        val ASK = listOf("Und das hier?", "Habe ich das richtig gerechnet?", "Stimmt das?", "Schau dir das bitte an!")
    }
}
