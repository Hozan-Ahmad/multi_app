package com.multiapp.einmaleins

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.multiapp.einmaleins.Profiles.currentProfileId
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.cell
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.label
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row

/**
 * Startbildschirm „Wer übt heute?“: Kind auswählen, neues Kind anlegen, Profil löschen (lange drücken).
 * Heißt weiter MainActivity, damit das App-Symbol auf dem Handy nach Updates erhalten bleibt.
 */
class MainActivity : Activity() {

    override fun onResume() {
        super.onResume()
        render()
        Updater.checkOnce(this)
    }

    private fun render() {
        val profiles = Profiles.all(this)
        val root = column()

        root.addView(label("Einmaleins-Held", 34f, Ui.PURPLE, bold = true))
        root.addView(
            label(if (profiles.isEmpty()) "Willkommen! Lege zuerst ein Profil an." else "Wer übt heute?", 22f),
            fullWidth(12),
        )

        profiles.chunked(2).forEachIndexed { r, pair ->
            val line = row()
            pair.forEachIndexed { c, profile ->
                val color = Ui.TABLE_COLORS[(r * 2 + c + 4) % Ui.TABLE_COLORS.size]
                val button = bigButton("${profile.avatar}\n${profile.name}", color, 24f) { open(profile) }
                button.setOnLongClickListener { confirmDelete(profile); true }
                line.addView(button, cell(heightDp = 130))
            }
            if (pair.size == 1) line.addView(TextView(this), cell(heightDp = 130))
            root.addView(line, fullWidth(0))
        }

        if (profiles.size < ProfileRules.MAX_PROFILES) {
            root.addView(bigButton("➕  Neues Kind", Ui.GREEN) { createDialog() }, fullWidth(18))
        }
        if (profiles.isNotEmpty()) {
            root.addView(label("Profil löschen: lange auf das Bild drücken.", 14f, 0xFF9E9E9E.toInt()), fullWidth(20))
        }
        root.addView(label("Version ${BuildConfig.VERSION_NAME}", 13f, 0xFF9E9E9E.toInt()), fullWidth(8))

        setContentView(ScrollView(this).apply { setBackgroundColor(Ui.BG); addView(root) })
    }

    private fun open(profile: Profile) {
        currentProfileId = profile.id
        startActivity(Intent(this, HubActivity::class.java))
    }

    private fun createDialog() {
        var avatar = ProfileRules.AVATARS[Profiles.all(this).size % ProfileRules.AVATARS.size]
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val nameInput = EditText(this).apply {
            hint = "Name"
            textSize = 22f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
        }
        box.addView(nameInput)
        box.addView(label("Wähle ein Tier:", 16f), fullWidth(12))

        val avatarViews = mutableListOf<TextView>()
        fun refresh() = avatarViews.forEach {
            it.background = if (it.text == avatar) rounded(0xFFFFE082.toInt(), 12) else null
        }
        ProfileRules.AVATARS.chunked(5).forEach { group ->
            val line = row()
            for (a in group) {
                val v = label(a, 30f).apply {
                    setPadding(0, dp(6), 0, dp(6))
                    setOnClickListener { avatar = a; refresh() }
                }
                avatarViews += v
                line.addView(v, cell(marginDp = 2))
            }
            box.addView(line)
        }
        refresh()

        AlertDialog.Builder(this)
            .setTitle("Neues Kind")
            .setView(box)
            .setPositiveButton("Anlegen") { _, _ ->
                val name = ProfileRules.cleanName(nameInput.text.toString())
                if (name == null) {
                    Toast.makeText(this, "Bitte einen Namen eingeben.", Toast.LENGTH_SHORT).show()
                } else {
                    open(Profiles.create(this, name, avatar))
                }
            }
            .setNegativeButton("Abbrechen", null)
            .show()
    }

    private fun confirmDelete(profile: Profile) {
        AlertDialog.Builder(this)
            .setTitle("${profile.avatar} ${profile.name} löschen?")
            .setMessage("Alle Sterne und der Fortschritt von ${profile.name} gehen dabei verloren.")
            .setPositiveButton("Löschen") { _, _ ->
                Profiles.delete(this, profile.id)
                render()
            }
            .setNegativeButton("Abbrechen", null)
            .show()
    }
}
