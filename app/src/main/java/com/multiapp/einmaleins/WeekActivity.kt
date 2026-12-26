package com.multiapp.einmaleins

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.avatar
import com.multiapp.einmaleins.Ui.bar
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.outlined
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.wrap

/** Wochenbericht für Eltern: was ein Kind geübt hat, was klappt und wo es Hilfe braucht. Immer nur ein Kind auf einmal. */
class WeekActivity : Activity() {
    private var childId = 0
    private var lastWeek = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        childId = savedInstanceState?.getInt("child") ?: 0
        lastWeek = savedInstanceState?.getBoolean("last") ?: false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("child", childId)
        outState.putBoolean("last", lastWeek)
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val profiles = Profiles.all(this)
        val child = profiles.firstOrNull { it.id == childId } ?: profiles.firstOrNull() ?: return finish()
        val progress = Progress(this, child.id)
        val today = progress.today()
        val report = WeekReport(progress.weekLog(), WeekLog.monday(today) - if (lastWeek) 7 else 0, today)

        val root = column()
        root.addView(header("Wochenbericht", Ui.INK) { finish() }, fullWidth(0))
        if (profiles.size > 1) root.addView(grid(4, profiles.map { childTile(it, it.id == child.id) }, 8, 10, cellHeightDp = 104), fullWidth(18))
        root.addView(grid(2, listOf(weekTile("Diese Woche", false), weekTile("Letzte Woche", true)), 12, 0), fullWidth(16))
        root.addView(text(WeekReport.range(report.monday), 16f, Font.BODY_BOLD, Ui.MUTED), fullWidth(14))

        if (!report.isRecorded) {
            root.addView(text(if (lastWeek) "Für diese Woche gibt es noch keine Aufzeichnung." else "Sobald ${child.name} übt, steht hier das Ergebnis.", 20f, Font.TITLE), fullWidth(28))
            root.addView(text("Aufgeschrieben wird erst, seit es den Wochenbericht gibt. Was davor geübt wurde, steht hier nicht.", 16f, color = Ui.MUTED), fullWidth(8))
            return setContentView(screen(root))
        }
        root.addView(overview(child, report, today), fullWidth(10))
        for (state in listOf(TopicState.GOOD, TopicState.HELP, TopicState.PRACTISING)) {
            val topics = report.topics(state)
            if (topics.isNotEmpty()) root.addView(topicCard(state, topics, progress), fullWidth(16))
        }
        root.addView(card().apply {
            background = rounded(Ui.HINT_BG, 24)
            gravity = Gravity.START
            addView(text("Tipp für dich", 20f, Font.TITLE, center = false), fullWidth(0))
            addView(text(report.tip(child.name), 17f, center = false), fullWidth(4))
        }, fullWidth(16))
        root.addView(text("Gezählt wird, was beim ersten Versuch richtig war. Memory und „Schule spielen“ zählen nur als Runde.", 15f, color = Ui.MUTED, center = false), fullWidth(16))
        setContentView(screen(root))
    }

    private fun childTile(p: Profile, on: Boolean): View = pressable(if (on) Ui.YELLOW else Ui.WHITE, if (on) Ui.YELLOW_EDGE else Ui.LINE, 20) {
        childId = p.id
        render()
    }.apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(3), dp(6), dp(3), dp(12))
        isSelected = on
        contentDescription = p.name
        addView(avatar(p.avatar, 50).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS })
        addView(text(p.name, 14f, Font.TITLE).apply { maxLines = 1 }, wrap(4))
    }

    private fun weekTile(title: String, last: Boolean): View {
        val on = lastWeek == last
        return pressable(if (on) Ui.YELLOW else Ui.WHITE, if (on) Ui.YELLOW_EDGE else Ui.LINE, 20) {
            lastWeek = last
            render()
        }.apply {
            isSelected = on
            addView(text(title, 18f, Font.TITLE))
        }
    }

    private fun overview(child: Profile, report: WeekReport, today: Long) = card().apply {
        addView(text(report.headline(child.name), 22f, Font.TITLE), fullWidth(0))
        addView(grid(7, WeekReport.WEEKDAYS.mapIndexed { i, name -> dayCell(name, report, i, today) }, 4, 0), fullWidth(14))
        if (report.dayCount > 0) {
            val all = report.all
            addView(text(listOfNotNull(
                "${report.rounds} ${if (report.rounds == 1) "Runde" else "Runden"}",
                if (all.total == 0) null else if (all.total == 1) "1 Aufgabe" else "${all.total} Aufgaben",
            ).joinToString(" · "), 18f, Font.BODY_BOLD), fullWidth(14))
            if (all.total > 0) addView(text("${all.right} davon gleich richtig", 18f, Font.BODY_BOLD, Ui.GREEN_EDGE), fullWidth(2))
        }
        report.startedOn?.let { addView(text("Gezählt seit ${Exam.dateText(it)}.", 15f, color = Ui.MUTED), fullWidth(8)) }
    }

    /** Ein Wochentag: Haken = geübt, leer = nicht geübt, blass = kommt noch oder wurde noch nicht gezählt. */
    private fun dayCell(name: String, report: WeekReport, index: Int, today: Long): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        val day = report.monday + index
        val done = report.practised[index]
        contentDescription = "$name: " + if (done) "geübt" else if (day > today) "kommt noch" else if (!report.isCounted(index)) "nicht gezählt" else "nicht geübt"
        if (!report.isCounted(index)) alpha = 0.45f
        addView(text(name, 15f, if (day == today) Font.BODY_BOLD else Font.BODY, if (day == today) Ui.INK else Ui.MUTED).apply {
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        })
        addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER
            background = if (done) rounded(Ui.GREEN, 17) else outlined(Ui.WHITE, if (day == today) Ui.DASH else Ui.LINE, 2, 17)
            if (done) addView(icon(R.drawable.ic_check, 20, Ui.WHITE))
        }, LinearLayout.LayoutParams(dp(34), dp(34)).apply { topMargin = dp(4) })
    }

    private fun topicCard(state: TopicState, topics: List<Pair<Op, Tally>>, progress: Progress) = card().apply {
        gravity = Gravity.START
        val color = when (state) { TopicState.GOOD -> Ui.GREEN; TopicState.HELP -> Ui.ORANGE; TopicState.PRACTISING -> Ui.BLUE }
        addView(text(state.title, 21f, Font.TITLE, if (state == TopicState.HELP) Ui.ORANGE_TEXT else color, center = false), fullWidth(0))
        for ((op, tally) in topics) {
            addView(text(op.title, 18f, Font.BODY_BOLD, center = false), fullWidth(12))
            addView(bar(tally.right / tally.total.toFloat(), color), fullWidth(4))
            val few = if (tally.total < WeekReport.MIN_TASKS) ", noch zu wenig für ein Urteil" else ""
            addView(text("${tally.right} von ${tally.total} gleich richtig$few", 16f, color = Ui.MUTED, center = false), fullWidth(3))
            // Die schwierigen Aufgaben sind der Stand von heute und passen deshalb nur zu dieser Woche.
            val hard = if (state == TopicState.HELP && !lastWeek) progress.hardTasks(op).take(HARD_SHOWN) else emptyList()
            if (hard.isNotEmpty()) addView(text(fractions("Noch schwierig:\n" + hard.joinToString("\n") { it.review }), 16f, color = Ui.ORANGE_TEXT, center = false), fullWidth(3))
        }
    }

    private companion object {
        const val HARD_SHOWN = 3
    }
}
