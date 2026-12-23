package com.multiapp.einmaleins

/** Platz am Tier; pro Platz trägt es höchstens ein Teil. */
enum class Slot { EYES, HEAD, HOME, CAPE }

/**
 * Kleidung und Zuhause fürs Tier, frei ab [stars] Sternen insgesamt.
 * [id] steht in den gespeicherten Profilen und darf sich nie ändern; [until] steht hinter „Noch 3 Sterne bis“.
 */
enum class Item(val id: String, val label: String, val until: String, val slot: Slot, val stars: Int) {
    GLASSES("brille", "Brille", "zur Brille", Slot.EYES, 2),
    PARTY_HAT("partyhut", "Partyhut", "zum Partyhut", Slot.HEAD, 5),
    MEADOW("wiese", "Blumenwiese", "zur Blumenwiese", Slot.HOME, 8),
    RED_CAPE("umhang", "Roter Umhang", "zum roten Umhang", Slot.CAPE, 10),
    SUNGLASSES("sonnenbrille", "Sonnenbrille", "zur Sonnenbrille", Slot.EYES, 25),
    CROWN("krone", "Krone", "zur Krone", Slot.HEAD, 45),
    SPACE("weltraum", "Weltraum", "zum Weltraum", Slot.HOME, 70),
    STAR_CAPE("sternenumhang", "Sternen-Umhang", "zum Sternen-Umhang", Slot.CAPE, 100),
}

/**
 * Regeln fürs Freischalten. Sterne werden nie ausgegeben; was frei ist, ergibt sich immer aus ihrer Summe.
 * So zählen alte Sterne mit, und kein Teil geht wieder verloren.
 */
object Outfits {
    fun unlocked(total: Int): List<Item> = Item.entries.filter { it.stars <= total }

    /** Teile, die durch den Zuwachs von [before] auf [after] Sterne neu frei sind. */
    fun newItems(before: Int, after: Int): List<Item> = Item.entries.filter { it.stars in before + 1..after }

    fun next(total: Int): Item? = Item.entries.firstOrNull { it.stars > total }

    /** So viele Sterne kann das Kind insgesamt haben, wenn es alle Themen im Menü seiner Klasse voll macht. */
    fun reachable(grade: Grade, starsOf: (Op) -> Int): Int {
        val (own, review) = Topics.forGrade(grade)
        return Op.entries.sumOf(starsOf) + (own + review).sumOf { it.op.maxStars - starsOf(it.op) }
    }

    /** „Noch 3 Sterne bis zur Krone“ */
    fun missingText(item: Item, total: Int): String {
        val missing = item.stars - total
        return "Noch $missing ${if (missing == 1) "Stern" else "Sterne"} bis ${item.until}"
    }

    /** Was das Kind als Nächstes bekommt; verspricht nie ein Teil, das es noch gar nicht erreichen kann. */
    fun goalText(total: Int, reachable: Int): String {
        val next = next(total) ?: return "Dein Kleiderschrank ist voll!"
        return if (next.stars > reachable) "Du hast alles geholt, was es gerade gibt!" else missingText(next, total)
    }

    /** Zieht [item] an (statt eines anderen am selben Platz) oder wieder aus. */
    fun toggle(worn: Set<Item>, item: Item): Set<Item> =
        if (item in worn) worn - item else worn.filter { it.slot != item.slot }.toSet() + item

    /** Liest die gespeicherte Kleidung; unbekannte Namen werden übergangen. */
    fun parse(saved: String?): Set<Item> =
        saved.orEmpty().split(",").mapNotNull { id -> Item.entries.firstOrNull { it.id == id } }.toSet()

    fun format(worn: Set<Item>): String = worn.joinToString(",") { it.id }

    /** Name des Eintrags in der Datei „profiles“, unter dem die Kleidung eines Kindes liegt. */
    fun key(profileId: Int): String = "outfit_$profileId"
}
