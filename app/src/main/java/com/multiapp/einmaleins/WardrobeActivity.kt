package com.multiapp.einmaleins

import android.app.Activity
import android.view.Gravity
import android.view.View
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.avatar
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.itemPicture
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.wrap

/** Kleiderschrank: Das Kind zieht sein Tier mit den Teilen an, die es sich mit Sternen freigespielt hat. */
class WardrobeActivity : Activity() {
    private var list: ScrollView? = null
    private var toast: Toast? = null

    // Bei jeder Rückkehr neu lesen, damit nie eine veraltete Kleidung gespeichert wird.
    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val profile = Profiles.current(this) ?: return finish()
        val progress = Progress(this)
        val total = progress.totalStars()
        val reachable = Outfits.reachable(profile.grade) { progress.totalStars(it) }
        val scrolled = list?.scrollY ?: 0

        val config = resources.configuration
        val animal = if (config.screenHeightDp < 600) 104 else 168
        val tileHeight = (96 + 72 * config.fontScale.coerceAtLeast(1f)).toInt() // wächst mit der eingestellten Schriftgröße
        val tiles = Item.entries.map { tile(profile, it, total, reachable) }
        val scroll = ScrollView(this).apply {
            addView(grid(2, tiles, 14, 14, cellHeightDp = tileHeight).apply { setPadding(dp(20), dp(12), dp(20), dp(32)) })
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

        // Das Tier bleibt oben stehen, damit das Kind beim Anziehen gleich sieht, wie es aussieht.
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Ui.BG)
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(20), dp(28), dp(20), dp(8))
                addView(header("Kleider\u00ADschrank", Ui.INK) { finish() }, fullWidth(0))
                addView(avatar(profile.avatar, animal, profile.outfit), LinearLayout.LayoutParams(dp(animal), dp(animal)).apply { topMargin = dp(12) })
                addView(text(Outfits.goalText(total, reachable), 17f, Font.BODY_BOLD), fullWidth(10))
            })
            addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        })
    }

    private fun tile(profile: Profile, item: Item, total: Int, reachable: Int): View {
        val free = item.stars <= total
        val worn = item in profile.outfit
        val status = when {
            worn -> "Angezogen"
            free -> "Anziehen"
            item.stars <= reachable -> "Ab ${item.stars} Sternen"
            else -> "Kommt später"
        }
        return pressable(if (worn) Ui.GREEN_LIGHT else Ui.WHITE, if (worn) Ui.GREEN else Ui.LINE, 24) {
            if (free) {
                Profiles.setOutfit(this, profile.id, Outfits.toggle(profile.outfit, item))
                render()
                // Für die Vorlesefunktion: Der Bildschirm wird neu aufgebaut, darum sagt sie die Änderung nicht selbst an.
                window.decorView.announceForAccessibility("${item.label} ${if (worn) "ausgezogen" else "angezogen"}")
            } else {
                toast?.cancel()
                val message = if (item.stars <= reachable) Outfits.missingText(item, total) else status
                toast = Toast.makeText(this, message, Toast.LENGTH_SHORT).also { it.show() }
            }
        }.apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(8), dp(4), dp(14))
            contentDescription = "${item.label}, ${if (free) "" else "gesperrt, "}$status"
            addView(itemPicture(item, 68).apply { if (!free) alpha = 0.4f })
            addView(text(item.label.replace("-", "-\u200B"), 18f, Font.TITLE), wrap(4))
            addView(text(status, 13f, Font.BODY_BOLD, if (worn) Ui.GREEN_EDGE else if (free) Ui.BLUE else Ui.MUTED), wrap(2))
        }
    }
}
