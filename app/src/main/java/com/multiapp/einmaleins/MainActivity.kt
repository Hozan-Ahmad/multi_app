package com.multiapp.einmaleins

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import com.multiapp.einmaleins.Profiles.currentProfileId
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.avatar
import com.multiapp.einmaleins.Ui.chunky
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dashed
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.wrap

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

        root.addView(icon(R.drawable.hero, 140).apply {
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            contentDescription = "Der Mathe-Held, ein Stern mit Maske und Umhang"
        })
        root.addView(text("Mathe-Held", 36f, Font.TITLE_BOLD, Ui.BLUE), fullWidth(4))
        root.addView(
            text(if (profiles.isEmpty()) "Willkommen! Lege zuerst ein Profil an." else "Wer übt heute?", 24f, Font.TITLE),
            fullWidth(16),
        )

        val cards = profiles.map { profileCard(it) }.toMutableList<View>()
        if (profiles.size < ProfileRules.MAX_PROFILES) cards += newChildCard()
        root.addView(grid(2, cards, 14, 18, cellHeightDp = 170), fullWidth(20))

        if (profiles.size >= 2) root.addView(wideCard("Duell", "Zu zweit an einem Handy rechnen", R.drawable.ic_duel, Ui.PINK, DuelActivity::class.java), fullWidth(24))
        if (profiles.isNotEmpty()) {
            root.addView(familyStatusCard() ?: familyCard("Familien-Ziel", "Zusammen üben und eine Belohnung bekommen"), fullWidth(if (profiles.size >= 2) 14 else 24))
            root.addView(wideCard("Wochenbericht", "Für Eltern: Was klappt, wo hilft ihr?", R.drawable.ic_data, Ui.TEAL, WeekActivity::class.java), fullWidth(14))
            root.addView(text("Profil löschen: lange auf das Bild drücken.", 15f, color = Ui.MUTED), fullWidth(24))
        }
        root.addView(text("Version ${BuildConfig.VERSION_NAME}", 14f, color = Ui.MUTED), fullWidth(6))

        setContentView(screen(root))
    }

    private fun profileCard(profile: Profile) = pressable(Ui.WHITE, Ui.LINE, 24) { open(profile) }.apply {
        orientation = LinearLayout.VERTICAL
        contentDescription = profile.name
        addView(avatar(profile.avatar, 92, profile.outfit).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO })
        addView(text(profile.name, 22f, Font.TITLE), wrap(8))
        setOnLongClickListener { confirmDelete(profile); true }
    }

    private fun wideCard(title: String, line: String, iconRes: Int, tint: Int, target: Class<out Activity>) =
        pressable(Ui.WHITE, Ui.LINE, 24) { startActivity(Intent(this, target)) }.apply {
            setPadding(dp(16), dp(10), dp(16), dp(16))
            contentDescription = "$title. $line"
            addView(icon(iconRes, 48, tint))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(title, 20f, Font.TITLE, center = false))
                addView(text(line, 16f, Font.BODY_BOLD, center = false))
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
            addView(icon(R.drawable.ic_chevron, 24, Ui.INK))
        }

    private fun newChildCard() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        background = dashed()
        isClickable = true
        isFocusable = true
        contentDescription = "Neues Kind anlegen"
        setOnClickListener { createDialog() }
        addView(icon(R.drawable.ic_plus, 40, Ui.BLUE))
        addView(text("Neues Kind", 20f, Font.TITLE, Ui.BLUE), wrap(10))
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
        box.addView(text("Wähle ein Tier:", 17f, center = false), fullWidth(14))

        val choices = mutableMapOf<String, View>()
        fun refresh() = choices.forEach { (a, v) ->
            v.background = if (a == avatar) rounded(Ui.YELLOW, 18) else null
            v.isSelected = a == avatar
        }
        val cells = ProfileRules.AVATARS.map { a ->
            LinearLayout(this).apply {
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(4), dp(4), dp(4))
                isClickable = true
                contentDescription = Avatars.look(a).name
                setOnClickListener { avatar = a; refresh() }
                addView(avatar(a, 50).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO })
                choices[a] = this
            }
        }
        box.addView(grid(5, cells, 2, 4), fullWidth(8))
        refresh()
        var grade = Grade.DEFAULT
        box.addView(text("Klasse:", 17f, center = false), fullWidth(16))
        box.addView(gradePicker(grade) { grade = it }, fullWidth(6))

        AlertDialog.Builder(this)
            .setTitle("Neues Kind")
            .setView(ScrollView(this).apply { addView(box) })
            .setPositiveButton("Anlegen") { _, _ ->
                val name = ProfileRules.cleanName(nameInput.text.toString())
                if (name == null) {
                    Toast.makeText(this, "Bitte einen Namen eingeben.", Toast.LENGTH_SHORT).show()
                } else {
                    open(Profiles.create(this, name, avatar, grade))
                }
            }
            .setNegativeButton("Abbrechen", null)
            .show()
    }

    private fun confirmDelete(profile: Profile) {
        AlertDialog.Builder(this)
            .setTitle("${profile.name} löschen?")
            .setMessage("Alle Sterne und der Fortschritt von ${profile.name} gehen dabei verloren.")
            .setPositiveButton("Löschen") { _, _ ->
                Profiles.delete(this, profile.id)
                render()
            }
            .setNegativeButton("Abbrechen", null)
            .show()
    }
}
