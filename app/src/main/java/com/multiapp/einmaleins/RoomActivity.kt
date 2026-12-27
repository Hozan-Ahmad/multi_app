package com.multiapp.einmaleins

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.Gravity
import android.view.View
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.avatar
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.wrap

/** Zimmer des Tiers: oben das Zimmer, darunter die Möbel zum Kaufen, Hinstellen und Wegräumen. */
class RoomActivity : Activity() {
    private var toast: Toast? = null
    private val sounds by lazy { Sounds(Progress(this)) }
    private var list: ScrollView? = null

    override fun onDestroy() {
        sounds.release()
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val profile = Profiles.current(this) ?: return finish()
        val progress = Progress(this)
        val room = progress.room()
        val scrolled = list?.scrollY ?: 0
        val config = resources.configuration
        // Auf kleinen Handys bleibt unter dem Zimmer genug Platz für die Möbel.
        val width = minOf(resources.displayMetrics.widthPixels - dp(40), dp(config.screenHeightDp * 2 / 5) * Room.WIDTH / Room.HEIGHT)
        val tileHeight = (100 + 72 * config.fontScale.coerceAtLeast(1f)).toInt()
        val scroll = ScrollView(this).apply {
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(20), dp(12), dp(20), dp(32))
                if (!profile.grade.isMiddleSchool) addView(growthCard(profile, progress.rounds()), fullWidth(0))
                addView(grid(2, Furniture.entries.map { tile(progress, room, it) }, 14, 14, cellHeightDp = tileHeight), fullWidth(14))
            })
            // Vor dem ersten Zeichnen an die alte Stelle, sonst springt die Liste sichtbar.
            viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    viewTreeObserver.removeOnPreDrawListener(this)
                    scrollTo(0, scrolled)
                    return true
                }
            })
        }
        list = scroll
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Ui.BG)
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(20), dp(28), dp(20), dp(8))
                addView(header("Mein Zimmer", Ui.INK) { finish() }.apply {
                    addView(icon(R.drawable.coin, 28))
                    addView(text("${room.coins}", 24f, Font.TITLE).apply { contentDescription = Room.coinsText(room.coins) }, wrap().apply { marginStart = dp(6) })
                }, fullWidth(0))
                addView(RoomView(context, profile, room, width), wrap(14))
            })
            addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        })
    }

    /** Alle Stufen des Tiers nebeneinander; was noch kommt, ist blass. */
    private fun growthCard(profile: Profile, rounds: Int) = card().apply {
        val now = Growth.of(rounds)
        contentDescription = "Dein Tier wächst mit. Stufe ${now.label}. ${Growth.line(rounds)}"
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        addView(LinearLayout(context).apply {
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            for (stage in Growth.entries) addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                addView(avatar(profile.avatar, 48, growth = stage).apply { if (stage > now) alpha = 0.35f })
                addView(text(stage.label, 14f, Font.BODY_BOLD, if (stage == now) Ui.GREEN_EDGE else if (stage < now) Ui.INK else Ui.MUTED), wrap(4))
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }, fullWidth(0))
        addView(text(Growth.line(rounds), 17f, Font.BODY_BOLD).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }, fullWidth(10))
    }

    private fun tile(progress: Progress, room: Room, item: Furniture): View {
        val owned = item in room.owned
        val placed = item in room.placed
        val affordable = item.price <= room.coins
        val status = when {
            placed -> "Steht im Zimmer"
            owned -> "Hinstellen"
            else -> Room.coinsText(item.price)
        }
        return pressable(if (placed) Ui.GREEN_LIGHT else Ui.WHITE, if (placed) Ui.GREEN else Ui.LINE, 24) {
            when {
                owned -> {
                    progress.saveRoom(room.toggle(item))
                    render()
                    window.decorView.announceForAccessibility("${item.label} ${if (placed) "weggeräumt" else "hingestellt"}")
                }
                affordable -> askToBuy(item)
                else -> {
                    toast?.cancel()
                    toast = Toast.makeText(this, room.missingText(item), Toast.LENGTH_SHORT).also { it.show() }
                }
            }
        }.apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(8), dp(4), dp(14))
            contentDescription = "${item.label}, $status${if (owned || affordable) "" else ", noch zu teuer"}"
            addView(icon(RoomView.drawable(item), 72).apply { if (!owned && !affordable) alpha = 0.45f })
            addView(text(item.label.replace("-", "-\u200B"), 17f, Font.TITLE), wrap(4))
            addView(row().apply {
                if (!owned) addView(icon(R.drawable.coin, 16).apply { (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(4) })
                addView(text(status, 13f, Font.BODY_BOLD, if (placed) Ui.GREEN_EDGE else if (owned || affordable) Ui.BLUE else Ui.MUTED))
            }, wrap(2))
        }
    }

    private fun askToBuy(item: Furniture) {
        AlertDialog.Builder(this)
            .setTitle("${item.label} kaufen?")
            .setMessage("Kostet ${Room.coinsText(item.price)}. Es gehört dann für immer dir.")
            .setPositiveButton("Kaufen") { _, _ ->
                // Neu lesen: So zählt ein doppelter Tipp nur einmal.
                val progress = Progress(this)
                progress.room().buy(item)?.let {
                    progress.saveRoom(it)
                    sounds.play(Sound.COIN)
                    render()
                    window.decorView.announceForAccessibility("${item.label} gekauft und hingestellt")
                }
            }
            .setNegativeButton("Abbrechen", null)
            .show()
    }
}

/** Karte mit Münzen, die ins Zimmer führt: auf der Startseite und nach einer Runde. */
fun Context.roomCard(title: String, line: String): LinearLayout = pressable(Ui.WHITE, Ui.LINE, 24) {
    startActivity(Intent(this, RoomActivity::class.java))
}.apply {
    setPadding(dp(16), dp(10), dp(16), dp(16))
    contentDescription = "$title. $line. Zimmer öffnen"
    addView(icon(R.drawable.coin, 52))
    addView(LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        addView(text(title, 20f, Font.TITLE, center = false))
        addView(text(line, 16f, Font.BODY_BOLD, center = false))
    }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
    addView(icon(R.drawable.ic_chevron, 24, Ui.INK))
}

/** Die Münzen aus einer fertigen Runde; null in der Mittelschule, dort gibt es kein Zimmer. */
fun Context.coinCard(progress: Progress, goalBefore: Boolean): LinearLayout? {
    if (Profiles.current(this)?.grade?.isMiddleSchool != false) return null
    val justReached = !goalBefore && progress.dailyGoal().goalReached(progress.today())
    return roomCard(Room.earnedText(justReached), "Du hast ${Room.coinsText(progress.room().coins)}")
}

/** Nach der Runde, mit der das Tier eine neue Stufe erreicht hat; sonst null, auch in der Mittelschule. */
fun Context.grownCard(progress: Progress): LinearLayout? {
    val profile = Profiles.current(this)?.takeIf { !it.grade.isMiddleSchool } ?: return null
    val stage = Growth.reachedWith(progress.rounds()) ?: return null
    return pressable(Ui.WHITE, Ui.LINE, 24) { startActivity(Intent(this, RoomActivity::class.java)) }.apply {
        orientation = LinearLayout.VERTICAL
        contentDescription = "${stage.news} Zimmer öffnen"
        addView(avatar(profile, 112))
        addView(text(stage.news, 22f, Font.TITLE), fullWidth(10))
    }
}
