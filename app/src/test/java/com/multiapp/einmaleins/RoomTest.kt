package com.multiapp.einmaleins

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomTest {
    @Test
    fun everyRoundGivesTheSameCoins() {
        assertEquals(5, Room.earned(goalJustReached = false))
        assertEquals(10, Room.earned(goalJustReached = true))
        assertEquals("+5 Münzen", Room.earnedText(goalJustReached = false))
        assertEquals("+10 Münzen: 5 für die Runde und 5 für dein Tagesziel", Room.earnedText(goalJustReached = true))
    }

    @Test
    fun oldStarsGiveAHeadStart() {
        assertEquals(20, Room.startCoins(0))
        assertEquals(27, Room.startCoins(7))
        assertEquals(80, Room.startCoins(500))
        assertTrue("Jedes Kind kann sofort etwas kaufen", Furniture.entries.any { it.price <= Room.startCoins(0) })
    }

    @Test
    fun buyingCostsOnceAndPutsItInTheRoom() {
        val before = Room(30, emptySet(), emptySet())
        val after = before.buy(Furniture.BASKET)!!
        assertEquals(20, after.coins)
        assertEquals(setOf(Furniture.BASKET), after.owned)
        assertEquals(setOf(Furniture.BASKET), after.placed)
        assertNull("schon gekauft", after.buy(Furniture.BASKET))
        assertNull("zu teuer", after.buy(Furniture.SHIP_BED))
        assertEquals(0, Room(10, emptySet(), emptySet()).buy(Furniture.BASKET)!!.coins)
    }

    @Test
    fun oneThingPerPlaceAndNothingGetsLost() {
        var room = Room(200, emptySet(), emptySet()).buy(Furniture.BASKET)!!.buy(Furniture.BALL)!!.buy(Furniture.BED)!!
        assertEquals(setOf(Furniture.BED, Furniture.BALL), room.placed)
        assertEquals(setOf(Furniture.BASKET, Furniture.BED, Furniture.BALL), room.owned)
        val coins = room.coins
        room = room.toggle(Furniture.BASKET)
        assertEquals(setOf(Furniture.BASKET, Furniture.BALL), room.placed)
        room = room.toggle(Furniture.BASKET)
        assertEquals(setOf(Furniture.BALL), room.placed)
        assertEquals(3, room.owned.size)
        assertEquals("Tauschen ist gratis", coins, room.coins)
        assertEquals("nicht gekauft", room, room.toggle(Furniture.AQUARIUM))
    }

    @Test
    fun savedNamesStayTheSame() {
        assertEquals(
            "koerbchen,ball,blume,lampe,teppich,sonnenbild,streifen,kaktus,zug,mondlampe,regenbogenteppich,weltkarte,bett,regal,sternentapete,aquarium,schiffsbett",
            Room.format(Furniture.entries.toSet()),
        )
        assertEquals(Furniture.entries.toSet(), Room.parse(Room.format(Furniture.entries.toSet())))
        assertEquals(setOf(Furniture.BED), Room.parse("bett,gibtesnicht"))
        assertEquals(emptySet<Furniture>(), Room.parse(null))
    }

    @Test
    fun missingCoins() {
        assertEquals("Dir fehlen noch 5 Münzen", Room(5, emptySet(), emptySet()).missingText(Furniture.BASKET))
        assertEquals("Dir fehlt noch 1 Münze", Room(9, emptySet(), emptySet()).missingText(Furniture.BASKET))
        assertEquals("1 Münze", Room.coinsText(1))
        assertEquals("0 Münzen", Room.coinsText(0))
    }

    @Test
    fun shopIsSortedAndReachable() {
        val prices = Furniture.entries.map { it.price }
        assertEquals(prices.sorted(), prices)
        assertEquals("jeder Platz hat eine Auswahl", RoomSlot.entries.toSet(), Furniture.entries.groupBy { it.slot }.filter { it.value.size >= 2 }.keys)
        // Zwei Runden am Tag bringen 15 Münzen: alles in höchstens sechs Wochen.
        assertTrue(prices.sum() <= 15 * 42)
    }

    @Test
    fun picturesHaveExactlyTheSizeOfTheirPlace() {
        val main = listOf(File("src/main"), File("app/src/main")).first { it.isDirectory }
        val code = File(main, "java/com/multiapp/einmaleins/RoomView.kt").readText()
        for (f in Furniture.entries) {
            val name = Regex("Furniture\\.${f.name} -> R\\.drawable\\.(\\w+)").find(code)!!.groupValues[1]
            val xml = File(main, "res/drawable/$name.xml").readText()
            fun size(what: String) = Regex("android:viewport$what=\"(\\d+)\"").find(xml)!!.groupValues[1].toInt()
            assertEquals(name, f.slot.width to f.slot.height, size("Width") to size("Height"))
        }
        for (s in RoomSlot.entries) assertTrue(s.x >= 0 && s.y >= 0 && s.x + s.width <= Room.WIDTH && s.y + s.height <= Room.HEIGHT)
    }

    @Test
    fun descriptionForReadingAloud() {
        assertEquals("Dein Zimmer ist noch leer", Room(0, emptySet(), emptySet()).describe())
        val all = setOf(Furniture.BALL, Furniture.BED)
        assertEquals("Dein Zimmer mit Ball und Kuschelbett", Room(0, all, all).describe())
        assertFalse(Furniture.entries.any { it.label.isBlank() })
    }
}
