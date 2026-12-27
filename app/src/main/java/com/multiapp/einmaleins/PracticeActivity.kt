package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.bar
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.stars
import com.multiapp.einmaleins.Ui.sticker
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.withOp
import com.multiapp.einmaleins.Ui.wrap

/** Menü einer Rechenart (Plus und Minus, Multiplizieren oder Dividieren): Reihe bzw. Stufe auswählen, gemischt üben, Fehler wiederholen, Fortschritts-Tafel. */
class PracticeActivity : Activity() {

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val op = intent.op
        val progress = Progress(this)
        val total = progress.totalStars(op)
        val root = column()

        root.addView(header(op.title, Ui.color(op)) { finish() }, fullWidth(0))
        root.addView(explainCard(op), fullWidth(20))
        root.addView(row().apply {
            addView(bar(total / op.maxStars.toFloat(), Ui.YELLOW_EDGE), LinearLayout.LayoutParams(0, dp(18), 1f))
            addView(icon(R.drawable.star_on, 22).apply { (layoutParams as LinearLayout.LayoutParams).marginStart = dp(12) })
            addView(text("$total von ${op.maxStars}", 17f, Font.BODY_BOLD), wrap().apply { marginStart = dp(6) })
        }, fullWidth(22))
        // In der Mittelschule sind die Spiele ein Zusatz und stehen unter den Stufen.
        val calm = Profiles.current(this)?.grade?.isMiddleSchool == true
        if (calm) root.addView(rankCard(op, progress), fullWidth(18))
        fun games() {
            Worlds.forOp(op)?.let { root.addView(adventureCard(it), fullWidth(22)) }
            if (op in MemoryTasks.OPS) root.addView(memoryCard(op, progress.memoryRecord(op)), fullWidth(14))
        }
        if (!calm) {
            games()
            if (op in WallTasks.OPS) root.addView(wallCard(op), fullWidth(14))
            if (op in HomeworkTasks.OPS) root.addView(homeworkCard(op), fullWidth(14))
        }
        root.addView(
            text(
                when (op) {
                    Op.DIVIDE -> "Durch welche Zahl möchtest du teilen?"
                    Op.MULTIPLY -> "Welche Reihe möchtest du üben?"
                    else -> "Was möchtest du üben?"
                },
                21f, Font.TITLE, center = false),
            fullWidth(22),
        )

        if (op.hasLevels) root.addView(levelGrid(op, progress), fullWidth(18))
        else root.addView(tableGrid(op, progress), fullWidth(18))

        root.addView(
            bigButton("Alles gemischt", Ui.color(op), Ui.edge(op), iconRes = R.drawable.ic_mix, heightDp = 72, sizeSp = 23f) {
                startQuiz(op, QuizActivity.MODE_MIX, 0)
            },
            fullWidth(28),
        )
        val hard = progress.hardTasks(op).size
        if (hard > 0) {
            root.addView(
                bigButton(if (calm) "Schwierige Aufgaben ($hard)" else "Monster zähmen ($hard)", Ui.WHITE, Ui.LINE, Ui.INK, if (calm) R.drawable.ic_again else R.drawable.ic_monster) {
                    startQuiz(op, QuizActivity.MODE_HARD, 0)
                },
                fullWidth(20),
            )
        }
        if (calm) {
            root.addView(
                bigButton("Mein Verlauf", Ui.WHITE, Ui.LINE, Ui.INK, R.drawable.ic_data) {
                    startActivity(Intent(this, HistoryActivity::class.java).withOp(op))
                },
                fullWidth(20),
            )
            games()
        }
        // Die Fortschritts-Tafel ist eine 10×10-Tafel und passt nur zum Einmaleins.
        if (!op.hasLevels) {
            root.addView(
                bigButton("Meine Fortschritts-Tafel", Ui.WHITE, Ui.LINE, Ui.INK, R.drawable.ic_grid) {
                    startActivity(Intent(this, ProgressActivity::class.java).withOp(op))
                },
                fullWidth(20),
            )
        }

        setContentView(screen(root))
    }

    /** Alle Abzeichen, die erreichten in Farbe, und was zum nächsten fehlt. */
    private fun rankCard(op: Op, progress: Progress): LinearLayout = card().apply {
        val rank = progress.rank(op)
        val title = if (rank == null) "Noch kein Rang" else "Rang: ${rank.label}"
        val next = Rank.nextText(progress.totalStars(op), op.maxStars, progress.mixBest(op))
        contentDescription = "$title. $next"
        addView(text(title, 20f, Font.TITLE), fullWidth(0))
        addView(row().apply {
            gravity = Gravity.CENTER
            Rank.entries.forEach { r ->
                val size = dp(if (r == rank) 54 else 40)
                addView(icon(r.picture, 40).apply { if (rank == null || r > rank) alpha = 0.25f }, LinearLayout.LayoutParams(size, size).apply { marginStart = dp(5); marginEnd = dp(5) })
            }
        }, fullWidth(10))
        addView(text(next, 16f, Font.BODY_BOLD, Ui.MUTED), fullWidth(8))
    }

    /** 10 Reihen (1 bis 10); ein Tipp öffnet die Reihe zum Ansehen. */
    private fun tableGrid(op: Op, progress: Progress): LinearLayout {
        val tiles = (1..10).map { n ->
            val stars = progress.stars(op, n)
            val full = stars == 3
            pressable(if (full) Ui.YELLOW else Ui.WHITE, if (full) Ui.YELLOW_EDGE else Ui.LINE, 18) { openTable(op, n) }.apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(6), 0, dp(12))
                contentDescription = "${op.tableTitle(n)}, $stars von 3 Sternen"
                addView(text(if (op == Op.DIVIDE) ": $n" else "$n", if (op == Op.DIVIDE && n == 10) 23f else 27f, Font.TITLE_BOLD))
                addView(if (full) text("3 Sterne", 13f, Font.BODY_BOLD) else stars(stars, 16, 0), wrap(6))
            }
        }
        return grid(5, tiles, 8, 16, cellHeightDp = 92)
    }

    /** Stufen mit Namen; ein Tipp startet gleich eine Runde mit 10 Aufgaben. */
    private fun levelGrid(op: Op, progress: Progress): LinearLayout {
        val tiles = (1..op.units).map { n ->
            val stars = progress.stars(op, n)
            val full = stars == 3
            pressable(if (full) Ui.YELLOW else Ui.WHITE, if (full) Ui.YELLOW_EDGE else Ui.LINE, 18) {
                startQuiz(op, QuizActivity.MODE_TABLE, n)
            }.apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(8), dp(10), dp(8), dp(14))
                contentDescription = "${op.tableTitle(n)}, $stars von 3 Sternen"
                addView(text(op.tableTitle(n), 20f, Font.TITLE_BOLD).apply { maxLines = 2 })
                addView(if (full) text("3 Sterne", 13f, Font.BODY_BOLD) else stars(stars, 18, 0), wrap(6))
            }
        }
        return grid(2, tiles, 12, 12, cellHeightDp = 110)
    }

    /** Gelbe Karte „So geht's“: öffnet die Erklärung des Themas. */
    private fun explainCard(op: Op) = pressable(Ui.YELLOW, Ui.YELLOW_EDGE, 26) {
        startActivity(Intent(this, ExplainActivity::class.java).withOp(op))
    }.apply {
        setPadding(dp(18), dp(14), dp(18), dp(20))
        contentDescription = "So geht's: Erklärung in 4 kurzen Schritten"
        addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER
            background = rounded(Ui.WHITE, 20)
            addView(icon(R.drawable.ic_bulb, 40, Ui.YELLOW_EDGE))
        }, LinearLayout.LayoutParams(dp(64), dp(64)))
        addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(text("So geht's", 23f, Font.TITLE, center = false))
            addView(text("Erklärung in 4 kurzen Schritten", 16f, center = false), wrap(2))
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(16) })
        addView(icon(R.drawable.ic_chevron, 26, Ui.INK))
    }

    /** Bunte Karte „Abenteuer spielen“ mit dem Ziel der Welt. */
    private fun adventureCard(world: World) =
        gameCard("Abenteuer spielen", "Ziel: ${world.sticker}", sticker(world, 56), Ui.GREEN, Ui.GREEN_EDGE) {
            startActivity(Intent(this, AdventureActivity::class.java).withOp(world.op))
        }

    private fun memoryCard(op: Op, record: Int?): LinearLayout {
        val line = if (record == null) "Finde ${Memory.PAIRS} Paare" else "Dein Rekord: $record Versuche"
        return gameCard("Memory spielen", line, gamePicture(R.drawable.ic_memory, Ui.INDIGO), Ui.INDIGO, Ui.INDIGO_EDGE) {
            startActivity(Intent(this, MemoryActivity::class.java).withOp(op))
        }
    }

    private fun wallCard(op: Op) =
        gameCard("Zahlenmauern", "Baue ${WallTasks.WALLS} Mauern fertig", gamePicture(R.drawable.ic_wall, Ui.BRICK), Ui.BRICK, Ui.BRICK_EDGE) {
            startActivity(Intent(this, WallActivity::class.java).withOp(op))
        }

    private fun homeworkCard(op: Op) =
        gameCard("Schule spielen", "Finde die Fehler deines Tiers", gamePicture(R.drawable.ic_homework, Ui.OCHRE), Ui.OCHRE, Ui.OCHRE_EDGE) {
            startActivity(Intent(this, HomeworkActivity::class.java).withOp(op))
        }

    private fun gamePicture(iconRes: Int, tint: Int) = LinearLayout(this).apply {
        gravity = Gravity.CENTER
        background = rounded(Ui.WHITE, 28)
        addView(icon(iconRes, 36, tint))
        layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
    }

    private fun gameCard(title: String, line: String, picture: View, face: Int, edge: Int, open: () -> Unit) =
        pressable(face, edge, 26) { open() }.apply {
            setPadding(dp(18), dp(14), dp(18), dp(20))
            contentDescription = "$title. $line"
            addView(picture)
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(title, 21f, Font.TITLE, Ui.WHITE, center = false))
                addView(text(line, 16f, Font.BODY_BOLD, Ui.WHITE, center = false), wrap(2))
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(16) })
            addView(icon(R.drawable.ic_chevron, 26, Ui.WHITE))
        }

    private fun openTable(op: Op, n: Int) {
        startActivity(Intent(this, TableActivity::class.java).withOp(op).putExtra(TableActivity.EXTRA_TABLE, n))
    }

    private fun startQuiz(op: Op, mode: String, table: Int) {
        startActivity(
            Intent(this, QuizActivity::class.java)
                .withOp(op)
                .putExtra(QuizActivity.EXTRA_MODE, mode)
                .putExtra(QuizActivity.EXTRA_TABLE, table),
        )
    }
}
