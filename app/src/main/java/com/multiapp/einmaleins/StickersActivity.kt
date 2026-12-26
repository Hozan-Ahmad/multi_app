package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.widget.LinearLayout
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.sticker
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.withOp
import com.multiapp.einmaleins.Ui.wrap

/** Sticker-Album: ein Platz für jedes Abenteuer; Antippen öffnet das Thema. */
class StickersActivity : Activity() {

    override fun onResume() {
        super.onResume()
        val profile = Profiles.current(this) ?: return finish()
        val progress = Progress(this)
        val album = Worlds.album(profile.grade) { progress.stickers(it) }
        val root = column()
        root.addView(header("Meine Sticker", Ui.INK) { finish() }, fullWidth(0))
        root.addView(text("Spiel ein Abenteuer bis ans Ziel, dann bekommst du den Sticker.", 17f), fullWidth(14))
        val height = (124 + 96 * resources.configuration.fontScale.coerceAtLeast(1f)).toInt() // wächst mit der eingestellten Schriftgröße
        root.addView(grid(2, album.map { tile(it, progress.stickers(it.op)) }, 14, 14, cellHeightDp = height), fullWidth(18))
        setContentView(screen(root))
    }

    private fun tile(world: World, count: Int) = pressable(Ui.WHITE, Ui.LINE, 24) {
        startActivity(Intent(this, PracticeActivity::class.java).withOp(world.op))
    }.apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(6), dp(12), dp(6), dp(16))
        val status = if (count > 0) "$count-mal geschafft" else "Noch nicht gesammelt"
        contentDescription = "${world.sticker}, ${world.op.title}, $status"
        addView(sticker(world, 104, collected = count > 0))
        addView(text(if (count > 0) world.sticker else world.op.title, 18f, Font.TITLE, if (count > 0) Ui.INK else Ui.MUTED), wrap(6))
        addView(text(status, 14f, Font.BODY_BOLD, if (count > 0) Ui.GREEN_EDGE else Ui.MUTED), wrap(2))
    }
}
