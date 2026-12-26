package com.multiapp.einmaleins

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.outlined
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text

/** Familien-Ziel: gemeinsames Glas ansehen, Belohnung eintragen und einlösen. */
class FamilyActivity : Activity() {
    private lateinit var store: FamilyStore
    private var editing = false
    private var reward = ""
    private var size = Family.DEFAULT_SIZE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = FamilyStore(this)
        savedInstanceState?.let {
            editing = it.getBoolean("editing")
            reward = it.getString("reward", "")
            size = it.getInt("size", Family.DEFAULT_SIZE)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("editing", editing)
        outState.putString("reward", reward)
        outState.putInt("size", size)
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val family = store.load()
        setContentView(screen(if (!family.isActive || editing) setup(family) else jar(family)))
    }

    // --- Glas ---

    private fun jar(family: Family): LinearLayout = column().apply {
        addView(header("Familien-Ziel", Ui.INK) { finish() }, fullWidth(0))
        addView(JarView(context, family), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(300)).apply { topMargin = dp(16) })
        addView(text(if (family.isFull) "Das Glas ist voll!" else family.countText, 28f, Font.TITLE_BOLD, if (family.isFull) Ui.GREEN else Ui.INK), fullWidth(12))
        addView(card().apply {
            addView(text(if (family.isFull) "Das habt ihr zusammen geschafft:" else "Wenn das Glas voll ist:", 17f, Font.BODY_BOLD, Ui.MUTED))
            addView(text(family.reward, 26f, Font.TITLE), fullWidth(4))
        }, fullWidth(16))
        if (family.isFull) {
            addView(bigButton("Belohnung bekommen", Ui.GREEN, Ui.GREEN_EDGE, heightDp = 72, sizeSp = 22f) { confirmRedeem(family) }, fullWidth(20))
        } else {
            addView(text("Jede fertige Runde ist eine Murmel. Es ist egal, wer übt.", 17f), fullWidth(16))
        }
        if (family.filled > 0) {
            addView(text("Schon ${if (family.filled == 1) "1 Glas" else "${family.filled} Gläser"} geschafft", 17f, Font.BODY_BOLD, Ui.GREEN_EDGE), fullWidth(12))
        }
        if (!family.isFull) addView(bigButton("Ziel ändern", Ui.WHITE, Ui.LINE, Ui.INK) {
            editing = true
            reward = family.reward
            size = family.size
            render()
        }, fullWidth(24))
    }

    private fun confirmRedeem(family: Family) {
        AlertDialog.Builder(this)
            .setTitle("Belohnung bekommen?")
            .setMessage("Tippt erst auf Ja, wenn ihr „${family.reward}“ wirklich hattet. Dann beginnt ein neues Glas.")
            .setPositiveButton("Ja") { _, _ ->
                store.save(store.load().redeem())
                stopEditing()
            }
            .setNegativeButton("Noch nicht", null)
            .show()
    }

    // --- Eintragen ---

    private fun setup(family: Family): LinearLayout = column().apply {
        val input = EditText(context).apply {
            hint = "Zum Beispiel: Eis essen"
            textSize = 21f
            setTextColor(Ui.INK)
            setHintTextColor(Ui.MUTED)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            filters = arrayOf(InputFilter.LengthFilter(Family.MAX_REWARD))
            background = outlined(Ui.WHITE, Ui.DASH, 2, 18)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setText(reward)
        }
        fun choose(newReward: String, newSize: Int) {
            reward = newReward
            size = newSize
            render()
        }
        addView(header("Familien-Ziel", Ui.INK) { if (editing) stopEditing() else finish() }, fullWidth(0))
        addView(text("Alle Kinder füllen zusammen ein Glas. Jede fertige Runde ist eine Murmel. Ist das Glas voll, gibt es eine echte Belohnung.", 17f, center = false), fullWidth(18))
        if (family.marbles > 0 && !family.isActive) {
            val left = if (family.marbles == 1) "1 Murmel liegt" else "${family.marbles} Murmeln liegen"
            addView(text("$left schon im neuen Glas.", 17f, Font.BODY_BOLD, Ui.GREEN_EDGE, center = false), fullWidth(10))
        }

        addView(text("Welche Belohnung gibt es?", 21f, Font.TITLE, center = false), fullWidth(24))
        addView(text("Das tragen am besten die Eltern ein.", 16f, color = Ui.MUTED, center = false), fullWidth(2))
        addView(input, fullWidth(12))
        addView(grid(2, Family.IDEAS.map { idea ->
            option(idea, null, false) { input.setText(idea); input.setSelection(idea.length) }
        }, 10, 10, cellHeightDp = 56), fullWidth(12))

        addView(text("Wie groß ist das Glas?", 21f, Font.TITLE, center = false), fullWidth(26))
        addView(grid(3, Family.SIZES.map { n ->
            option("$n", "Murmeln", n == size) { choose(input.text.toString(), n) }
        }, 10, 0, cellHeightDp = 84), fullWidth(12))
        addView(text("Üben zwei Kinder jeden Tag 2 Runden, sind 20 Murmeln in 5 Tagen da.", 15f, color = Ui.MUTED, center = false), fullWidth(10))

        addView(bigButton(if (family.isActive) "Speichern" else "Los geht's", Ui.BLUE, Ui.BLUE_EDGE, heightDp = 72, sizeSp = 23f) {
            val clean = Family.cleanReward(input.text.toString())
            if (clean == null) Toast.makeText(context, "Bitte eine Belohnung eintragen.", Toast.LENGTH_SHORT).show()
            else {
                store.save(store.load().start(clean, size))
                stopEditing()
            }
        }, fullWidth(28))
        if (family.isActive) addView(bigButton("Ziel beenden", Ui.WHITE, Ui.LINE, Ui.INK) { confirmEnd() }, fullWidth(20))
    }

    private fun option(title: String, line: String?, on: Boolean, onClick: () -> Unit) =
        pressable(if (on) Ui.YELLOW else Ui.WHITE, if (on) Ui.YELLOW_EDGE else Ui.LINE, 18) { onClick() }.apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(4), dp(4), dp(10))
            isSelected = on
            contentDescription = listOfNotNull(title, line).joinToString(" ")
            addView(text(title, if (line == null) 17f else 24f, Font.TITLE))
            if (line != null) addView(text(line, 14f, Font.BODY_BOLD))
        }

    private fun confirmEnd() {
        AlertDialog.Builder(this)
            .setTitle("Ziel beenden?")
            .setMessage("Die Murmeln im Glas gehen dabei verloren. Sterne und Fortschritt der Kinder bleiben.")
            .setPositiveButton("Beenden") { _, _ ->
                store.save(Family(filled = store.load().filled))
                editing = false
                finish()
            }
            .setNegativeButton("Abbrechen", null)
            .show()
    }

    private fun stopEditing() {
        editing = false
        reward = ""
        size = Family.DEFAULT_SIZE
        render()
    }
}

/** Karte mit dem Glas, die zum Familien-Ziel führt. */
fun Context.familyCard(title: String, line: String): LinearLayout = pressable(Ui.WHITE, Ui.LINE, 24) {
    startActivity(Intent(this, FamilyActivity::class.java))
}.apply {
    setPadding(dp(16), dp(10), dp(16), dp(16))
    contentDescription = "$title. $line. Familien-Ziel öffnen"
    addView(icon(R.drawable.jar_small, 52))
    addView(LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        addView(text(title, 20f, Font.TITLE, center = false))
        addView(text(line, 16f, Font.BODY_BOLD, center = false))
    }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
    addView(icon(R.drawable.ic_chevron, 24, Ui.INK))
}

/** Stand des Familien-Ziels; null, solange keines eingetragen ist. */
fun Context.familyStatusCard(): LinearLayout? = FamilyStore(this).load().takeIf { it.isActive }?.let {
    familyCard("Familien-Ziel", if (it.isFull) "Das Glas ist voll!" else "${it.shown} von ${it.size} · ${it.reward}")
}

/** Karte nach einer fertigen Runde; null, solange kein Ziel eingetragen ist. */
fun Context.familyRoundCard(): LinearLayout? = FamilyStore(this).load().takeIf { it.isActive }?.afterRound()?.let { (title, line) -> familyCard(title, line) }
