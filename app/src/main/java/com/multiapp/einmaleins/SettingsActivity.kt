package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.widget.ScrollView
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.label

/** Einstellungen des Kindes, das gerade übt: Ton ein/aus und Kind wechseln. */
class SettingsActivity : Activity() {

    override fun onResume() {
        super.onResume()
        val profile = Profiles.current(this) ?: return finish()
        render(profile)
    }

    private fun render(profile: Profile) {
        val progress = Progress(this)
        val root = column()

        root.addView(label("⚙️ Einstellungen", 32f, Ui.PURPLE, bold = true))
        root.addView(label("${profile.avatar} ${profile.name}", 22f), fullWidth(8))

        root.addView(
            bigButton(
                if (progress.soundOn) "🔊  Ton ist an" else "🔇  Ton ist aus",
                if (progress.soundOn) Ui.GREEN else 0xFF757575.toInt(),
            ) {
                progress.soundOn = !progress.soundOn
                render(profile)
            },
            fullWidth(28),
        )
        root.addView(bigButton("👥  Kind wechseln", Ui.PURPLE) { switchChild() }, fullWidth(12))
        root.addView(bigButton("⬅️  Zurück zum Menü", Ui.TEXT, 18f) { finish() }, fullWidth(28))

        setContentView(ScrollView(this).apply { setBackgroundColor(Ui.BG); addView(root) })
    }

    /** Zurück zu „Wer übt heute?“; das Hauptmenü des bisherigen Kindes wird dabei geschlossen. */
    private fun switchChild() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
    }
}
