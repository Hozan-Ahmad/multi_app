package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.view.Gravity
import android.widget.LinearLayout
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.avatar
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dashed
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.goalCard
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.iconButton
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.sticker
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.withOp
import com.multiapp.einmaleins.Ui.wrap

/** Hauptmenü eines Kindes: Themen seiner Klasse und „Wiederholen“ (Themen früherer Klassen). */
class HubActivity : Activity() {

    override fun onResume() {
        super.onResume()
        val profile = Profiles.current(this) ?: return finish()
        render(profile)
    }

    private fun render(profile: Profile) {
        val progress = Progress(this)
        val calm = profile.grade.isMiddleSchool // Jugendliche: Schularbeit zuerst, Verspieltes ganz unten
        val root = column()

        root.addView(row().apply {
            addView((if (calm) avatar(profile.avatar, 52) else avatar(profile, 72)).apply {
                contentDescription = "$contentDescription. Kleiderschrank öffnen"
                isClickable = true
                isFocusable = true
                setOnClickListener { openWardrobe() }
            })
            addView(
                LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    addView(text(if (calm) profile.name else "Hallo ${profile.name}!", 30f, Font.TITLE, center = false))
                    if (!calm && profile.outfit.isEmpty() && Outfits.unlocked(progress.totalStars()).isNotEmpty()) {
                        addView(text("Zieh dein Tier an!", 17f, Font.BODY_BOLD, Ui.BLUE, center = false).apply {
                            minHeight = dp(36)
                            setOnClickListener { openWardrobe() }
                        })
                    }
                },
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) },
            )
            addView(iconButton(R.drawable.ic_gear, "Einstellungen") {
                startActivity(Intent(this@HubActivity, SettingsActivity::class.java))
            })
        }, fullWidth(0))

        val goal = progress.dailyGoal()
        val today = progress.today()
        if (calm) root.addView(examCard(progress.exam(), today), fullWidth(22))
        root.addView(goalCard(goal.roundsOn(today), goal.line(today)), fullWidth(if (calm) 16 else 22))
        if (!calm) root.addView(treasureCard("Schatzkarte", progress.treasureMap().line(), play = false), fullWidth(16))
        root.addView(riddleCard(progress), fullWidth(16))
        val album = Worlds.album(profile.grade) { progress.stickers(it) }
        val stickers = if (album.isEmpty()) null else stickerCard(album, album.count { progress.stickers(it.op) > 0 })
        if (!calm && stickers != null) root.addView(stickers, fullWidth(16))
        if (!calm) root.addView(roomCard("Mein Zimmer", Room.coinsText(progress.room().coins)), fullWidth(16))
        if (!calm) monsterCard(progress, profile.grade)?.let { root.addView(it, fullWidth(16)) }
        familyStatusCard()?.let { root.addView(it, fullWidth(16)) }
        root.addView(text("Was möchtest du üben?", 21f, Font.TITLE, center = false), fullWidth(24))

        val (own, review) = Topics.forGrade(profile.grade)
        if (own.isEmpty()) root.addView(soon("Themen für die ${profile.grade.label} kommen bald"), fullWidth(16))
        for (t in own) root.addView(opCard(t.op, progress.totalStars(t.op), if (calm) progress.rank(t.op) else null), fullWidth(16))
        if (review.isNotEmpty()) {
            root.addView(text("Wiederholen", 21f, Font.TITLE, center = false), fullWidth(24))
            for (t in review) root.addView(opCard(t.op, progress.totalStars(t.op), if (calm) progress.rank(t.op) else null), fullWidth(16))
        }

        root.addView(soon("Weitere Übungen kommen bald"), fullWidth(16))
        if (calm) {
            root.addView(text("Extras", 21f, Font.TITLE, center = false), fullWidth(24))
            if (stickers != null) root.addView(stickers, fullWidth(16))
            root.addView(bigButton("Kleiderschrank", Ui.WHITE, Ui.LINE, Ui.INK) { openWardrobe() }, fullWidth(16))
        }

        setContentView(screen(root))
    }

    private fun openWardrobe() = startActivity(Intent(this, WardrobeActivity::class.java))

    /** Öffnet den Schularbeit-Trainer; zeigt, wie viele Tage noch sind und wie weit man ist. */
    private fun examCard(exam: Exam?, today: Long) = pressable(Ui.WHITE, Ui.LINE, 24) {
        startActivity(Intent(this, ExamActivity::class.java))
    }.apply {
        val line = when {
            exam == null -> "Datum eintragen und Plan bekommen"
            exam.day < today -> "Vorbei. Trag die nächste ein."
            else -> "${exam.whenText(today)} · ${exam.readiness}\u00A0% bereit"
        }
        setPadding(dp(16), dp(10), dp(16), dp(16))
        minimumHeight = dp(84)
        contentDescription = "Schularbeit. $line"
        addView(icon(R.drawable.ic_calendar, 40, Ui.BLUE))
        addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(text("Schularbeit", 20f, Font.TITLE, center = false))
            addView(text(line, 16f, Font.BODY_BOLD, center = false))
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
        addView(icon(R.drawable.ic_chevron, 24, Ui.INK))
    }

    /** Öffnet das Sticker-Album; zeigt, wie viele Sticker schon gesammelt sind. */
    private fun stickerCard(album: List<World>, collected: Int) = pressable(Ui.WHITE, Ui.LINE, 24) {
        startActivity(Intent(this, StickersActivity::class.java))
    }.apply {
        setPadding(dp(16), dp(10), dp(16), dp(16))
        contentDescription = "Meine Sticker, $collected von ${album.size}. Album öffnen"
        val shown = album.firstOrNull { Progress(context).stickers(it.op) > 0 }
        addView(sticker(shown ?: album.first(), 52, collected = shown != null))
        addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(text("Meine Sticker", 20f, Font.TITLE, center = false))
            addView(text("$collected von ${album.size}", 16f, Font.BODY_BOLD, center = false))
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
        addView(icon(R.drawable.ic_chevron, 24, Ui.INK))
    }

    /** Öffnet die Monster; erst da, wenn es ein wildes oder zahmes gibt. */
    private fun monsterCard(progress: Progress, grade: Grade): LinearLayout? {
        val wild = progress.wildMonsters(grade).flatMap { it.second }
        val tame = Monster.entries.filter { progress.tamed(it) > 0 }
        if (wild.isEmpty() && tame.isEmpty()) return null
        val line = if (wild.isEmpty()) "${tame.size} von ${Monster.entries.size} gezähmt" else Monsters.wildText(wild.size)
        return pressable(Ui.WHITE, Ui.LINE, 24) { startActivity(Intent(this, MonstersActivity::class.java)) }.apply {
            setPadding(dp(16), dp(10), dp(16), dp(16))
            contentDescription = "Meine Monster, $line. Öffnen"
            addView(icon(if (wild.isEmpty()) tame.first().tame else Monsters.of(wild.first().key).wild, 52))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(text("Meine Monster", 20f, Font.TITLE, center = false))
                addView(text(line, 16f, Font.BODY_BOLD, center = false))
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
            addView(icon(R.drawable.ic_chevron, 24, Ui.INK))
        }
    }

    /** Gestrichelte Karte für Themen, die es noch nicht gibt. */
    private fun soon(message: String) = text(message, 17f, color = Ui.MUTED).apply {
        background = dashed(26)
        minHeight = dp(72)
        setPadding(dp(12), dp(10), dp(12), dp(10))
    }

    private fun opCard(op: Op, stars: Int, rank: Rank?) = pressable(Ui.color(op), Ui.edge(op), 26) {
        startActivity(Intent(this, PracticeActivity::class.java).withOp(op))
    }.apply {
        minimumHeight = dp(118)
        setPadding(dp(18), dp(14), dp(18), dp(20))
        contentDescription = "${op.title}, $stars von ${op.maxStars} Sternen" + if (rank == null) "" else ", Rang ${rank.label}"
        addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER
            background = rounded(Ui.WHITE, 20)
            addView(icon(Ui.symbol(op), 44, Ui.color(op)))
        }, LinearLayout.LayoutParams(dp(68), dp(68)))
        addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(text(op.title, 25f, Font.TITLE, Ui.WHITE, center = false))
            addView(row().apply {
                addView(icon(R.drawable.star_on, 22))
                addView(text("$stars von ${op.maxStars}", 17f, Font.BODY_BOLD, Ui.WHITE), wrap().apply { marginStart = dp(6) })
                // Neben den Sternen, damit lange Themen-Namen nicht umbrechen.
                if (rank != null) {
                    addView(icon(rank.picture, 28), LinearLayout.LayoutParams(dp(28), dp(28)).apply { marginStart = dp(14) })
                }
            }, wrap(4))
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(16) })
        addView(icon(R.drawable.ic_chevron, 28, Ui.WHITE))
    }
}
