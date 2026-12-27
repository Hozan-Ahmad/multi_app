package com.multiapp.einmaleins

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text

/** Die Schatzkarte der Woche in groß (Volksschule). */
class TreasureActivity : Activity() {
    private var playStep = false
    private lateinit var sounds: Sounds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sounds = Sounds(Progress(this))
        playStep = savedInstanceState == null && intent.getBooleanExtra(EXTRA_PLAY, false)
    }

    override fun onDestroy() {
        sounds.release()
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        val profile = Profiles.current(this) ?: return finish()
        val map = Progress(this).treasureMap()
        val root = column()
        root.addView(header("Schatzkarte", Ui.INK) { finish() }, fullWidth(0))
        root.addView(TreasureView(this, map, profile).apply { if (playStep) playLastStep { arrived(map.step) } }, fullWidth(18))
        playStep = false
        root.addView(text(map.island.label, 18f, Font.BODY_BOLD, Ui.MUTED), fullWidth(12))
        root.addView(text(map.line(), 26f, Font.TITLE), fullWidth(4))
        root.addView(text("Übe an einem Tag eine Runde, dann geht dein Tier ein Feld weiter.", 18f), fullWidth(16))
        root.addView(prize(R.drawable.coin, "Feld ${TreasureMap.SMALL}: ${TreasureMap.reward(TreasureMap.SMALL)} Münzen"), fullWidth(18))
        root.addView(prize(R.drawable.chest_closed, "Schatz: ${TreasureMap.reward(TreasureMap.STEPS)} Münzen"), fullWidth(10))
        root.addView(text("Jeden Montag gibt es eine neue Insel.", 17f, color = Ui.MUTED), fullWidth(18))
        setContentView(screen(root))
    }

    private fun arrived(step: Int) {
        if (step == TreasureMap.STEPS) sounds.play(Sound.TREASURE) else if (step == TreasureMap.SMALL) sounds.play(Sound.COIN)
    }

    private fun prize(picture: Int, line: String) = row().apply {
        addView(icon(picture, 40))
        addView(text(line, 19f, Font.BODY_BOLD, center = false), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
    }

    companion object {
        const val EXTRA_PLAY = "play"
    }
}

/** Karte, die zur Schatzkarte führt; mit [play] hüpft das Tier dort den letzten Schritt. */
fun Context.treasureCard(title: String, line: String, play: Boolean, picture: Int = R.drawable.map_small): LinearLayout = pressable(Ui.WHITE, Ui.LINE, 24) {
    startActivity(Intent(this, TreasureActivity::class.java).putExtra(TreasureActivity.EXTRA_PLAY, play))
}.apply {
    setPadding(dp(16), dp(10), dp(16), dp(16))
    contentDescription = "$title. $line. Schatzkarte öffnen"
    addView(icon(picture, 52))
    addView(LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        addView(text(title, 20f, Font.TITLE, center = false))
        addView(text(line, 16f, Font.BODY_BOLD, center = false))
    }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
    addView(icon(R.drawable.ic_chevron, 24, Ui.INK))
}

/** Der Schritt nach der ersten Runde des Tages; null danach und in der Mittelschule. */
fun Context.treasureStepCard(progress: Progress): LinearLayout? {
    if (Profiles.current(this)?.grade?.isMiddleSchool != false) return null
    val map = progress.treasureMap()
    if (!map.justMoved) return null
    val chest = map.step == TreasureMap.STEPS
    return treasureCard(map.movedText(), if (chest) "Schau dir die Truhe an" else map.line(), play = true, picture = if (chest) R.drawable.chest_open else R.drawable.map_small)
}
