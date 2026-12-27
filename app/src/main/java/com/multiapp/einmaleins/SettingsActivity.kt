package com.multiapp.einmaleins

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Toast
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.avatar
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text

/** Einstellungen des Kindes, das gerade übt: Ton und Vibrieren ein/aus, Uhr (Mittelschule), Klasse und Kind wechseln. */
class SettingsActivity : Activity() {
    private val sounds by lazy { Sounds(Progress(this)) }

    override fun onDestroy() {
        sounds.release()
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        val profile = Profiles.current(this) ?: return finish()
        render(profile)
    }

    private fun render(profile: Profile) {
        val progress = Progress(this)
        val root = column()

        root.addView(header("Einstellungen", Ui.INK) { finish() }, fullWidth(0))
        root.addView(card(vertical = false).apply {
            addView(avatar(profile, 72))
            addView(text(profile.name, 25f, Font.TITLE, center = false), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(16) })
        }, fullWidth(24))

        root.addView(switchRow(R.drawable.ic_sound, if (progress.soundOn) "Ton ist an" else "Ton ist aus", progress.soundOn) {
            progress.soundOn = !progress.soundOn
            sounds.play(Sound.RIGHT) // beim Einschalten hört man gleich, wie laut es ist
            render(profile)
        }, fullWidth(26))

        // Von selbst liest die App nur, wenn der Ton an ist; der Lautsprecher in der Aufgabe geht immer.
        if (!profile.grade.isMiddleSchool && progress.soundOn) {
            root.addView(switchRow(R.drawable.ic_speak, if (progress.readAloud) "Jede Aufgabe wird vorgelesen" else "Jede Aufgabe vorlesen", progress.readAloud) {
                progress.readAloud = !progress.readAloud
                render(profile)
            }, fullWidth(20))
        }

        root.addView(switchRow(R.drawable.ic_vibrate, if (progress.vibrateOn) "Vibrieren ist an" else "Vibrieren ist aus", progress.vibrateOn) {
            progress.vibrateOn = !progress.vibrateOn
            // Beim Einschalten spürt man es gleich; geht es nicht, liegt es an den Einstellungen vom Handy.
            if (progress.vibrateOn && !window.decorView.buzz()) {
                Toast.makeText(this, "Am Handy ist das Vibrieren beim Tippen ausgeschaltet.", Toast.LENGTH_LONG).show()
            }
            render(profile)
        }, fullWidth(20))

        if (profile.grade.isMiddleSchool) {
            root.addView(switchRow(R.drawable.ic_clock, if (progress.timeOn) "Zeit messen ist an" else "Zeit messen ist aus", progress.timeOn) {
                progress.timeOn = !progress.timeOn
                render(profile)
            }, fullWidth(20))
        }

        root.addView(settingRow(R.drawable.ic_grid, profile.grade.label) { chooseGrade(profile) }.apply {
            addView(icon(R.drawable.ic_chevron, 26, Ui.INK))
        }, fullWidth(20))

        root.addView(settingRow(R.drawable.ic_kids, "Kind wechseln") { switchChild() }.apply {
            addView(icon(R.drawable.ic_chevron, 26, Ui.INK))
        }, fullWidth(20))

        setContentView(screen(root))
    }

    private fun switchRow(iconRes: Int, title: String, on: Boolean, onClick: () -> Unit) = settingRow(iconRes, title, onClick).apply {
        addView(FrameLayout(context).apply {
            background = rounded(if (on) Ui.GREEN else 0xFF6B76A3.toInt(), 20)
            setPadding(dp(5), dp(5), dp(5), dp(5))
            addView(FrameLayout(context).apply { background = rounded(Ui.WHITE, 15) },
                FrameLayout.LayoutParams(dp(30), dp(30), if (on) Gravity.END else Gravity.START))
        }, LinearLayout.LayoutParams(dp(68), dp(40)))
    }

    private fun settingRow(iconRes: Int, title: String, onClick: () -> Unit) = pressable(Ui.WHITE, Ui.LINE, 24) { onClick() }.apply {
        minimumHeight = dp(86)
        setPadding(dp(18), dp(10), dp(18), dp(16))
        contentDescription = title
        addView(icon(iconRes, 32, Ui.BLUE))
        addView(text(title, 21f, Font.TITLE, center = false).apply { maxLines = 2 }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
    }

    /** Klasse ändern; Sterne und Fortschritt bleiben erhalten. */
    private fun chooseGrade(profile: Profile) {
        var grade = profile.grade
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(gradePicker(grade) { grade = it })
        }
        AlertDialog.Builder(this)
            .setTitle("Klasse")
            .setView(box)
            .setPositiveButton("Speichern") { _, _ ->
                Profiles.setGrade(this, profile.id, grade)
                Profiles.current(this)?.let { render(it) }
            }
            .setNegativeButton("Abbrechen", null)
            .show()
    }

    /** Zurück zu „Wer übt heute?“; das Hauptmenü des bisherigen Kindes wird dabei geschlossen. */
    private fun switchChild() {
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
    }
}
