package com.multiapp.einmaleins

/** Erklärungen zum Stoff der 1. Klasse Mittelschule. */
object SchoolExplanations {
    private fun c(text: String) = Piece(text, colored = true)
    private fun p(text: String) = Piece(text)
    private val ABC = listOf(0, 1, 2)

    val GEOMETRY = Explanation(
        steps = listOf(
            Step(
                "Normale: im rechten Winkel", Picture.TwoLines(0, 90, square = true), listOf(p("g ⊥ h")),
                "Eine **Normale** steht im **rechten Winkel (90°)** auf der Geraden. Das Zeichen ist ⊥.",
                listOf("**So zeichnest du sie:** Leg die Mittellinie vom Geodreieck auf die Gerade. Zeichne an der langen Kante."),
            ),
            Step(
                "Parallele: gleicher Abstand", Picture.TwoLines(0, 0), listOf(p("g ∥ h")),
                "**Parallele** Geraden haben überall den **gleichen Abstand**. Sie schneiden einander nie. Das Zeichen ist ∥.",
                listOf("**So zeichnest du sie:** Leg eine Hilfslinie vom Geodreieck, die parallel zur langen Kante ist, auf die Gerade. Zeichne an der langen Kante."),
            ),
            Step(
                "Normalabstand: der kürzeste Weg", Picture.ThreeDistances(1), emptyList(),
                "Der **Normalabstand** von P zu g wird im **rechten Winkel** gemessen. Hier ist es **b**. Die schrägen Strecken a und c sind länger.",
            ),
        ),
        merke = listOf("Normal heißt: rechter Winkel, 90°.", "Parallel heißt: überall gleicher Abstand.", "Der Normalabstand ist die kürzeste Strecke."),
        tryIt = TryIt("Wie viel Grad hat ein rechter Winkel?", listOf(45, 90, 180), 90, "Richtig! Ein rechter Winkel hat 90°.", "Fast! Ein rechter Winkel hat 90°."),
    )

    val AREA = Explanation(
        steps = listOf(
            Step(
                "Umfang: einmal rundherum", Picture.Rectangle(5f, 3f, "5 cm", "3 cm", area = false), listOf(p("U = 2 · (5 + 3) = "), c("16"), p(" cm")),
                "Der **Umfang** ist der Weg **außen herum**. Länge plus Breite, dann **mal 2**.",
                listOf("**Quadrat:** alle Seiten gleich lang – U = 4 · Seite"),
            ),
            Step(
                "Fläche: alles, was innen ist", Picture.AreaGrid(5, 3, area = true), listOf(p("A = 5 · 3 = "), c("15"), p(" cm²")),
                "Die **Fläche** sagt, wie viele Kästchen hineinpassen: **Länge mal Breite**. Ein Kästchen mit 1 cm Seite hat **1 cm²**.",
                listOf("**Quadrat:** A = Seite · Seite"),
            ),
            Step(
                "Flächenmaße: immer mal 100", Picture.None, listOf(p("1 m² = "), c("100"), p(" dm²")),
                "1 m² ist 10 dm lang und 10 dm breit: 10 · 10 = **100**. Darum rutscht das Komma **2 Stellen**.",
                listOf("**1 cm²** = 100 mm²", "**1 dm²** = 100 cm²", "**1 a** = 100 m²", "**1 ha** = 100 a", "**1 km²** = 100 ha"),
            ),
        ),
        merke = listOf("Umfang: außen herum, in cm oder m.", "Fläche: Länge mal Breite, in cm² oder m².", "Bei Flächenmaßen ist jeder Schritt mal 100."),
        tryIt = TryIt("Ein Rechteck ist 6 cm lang und 4 cm breit. Wie viele cm² hat die Fläche?", listOf(10, 20, 24), 24, "Richtig! 6 · 4 = 24 cm²", "Fast! Fläche ist Länge mal Breite: 6 · 4 = 24 cm²."),
    )

    val LENGTHS = Explanation(
        steps = listOf(
            Step(
                "Die Längenmaße", Picture.None, emptyList(), "Von einer Einheit zur nächsten ist es **mal 10**. Nur von km zu m ist es **mal 1000**.",
                listOf("**1 km** = 1000 m", "**1 m** = 10 dm = 100 cm = 1000 mm", "**1 dm** = 10 cm = 100 mm", "**1 cm** = 10 mm"),
            ),
            Step(
                "In die kleinere Einheit: mal", Picture.None, listOf(p("3,5 m = "), c("350"), p(" cm")),
                "1 m = 100 cm, also rechnest du **mal 100**. Das Komma rutscht **2 Stellen nach rechts**.",
            ),
            Step(
                "In die größere Einheit: durch", Picture.None, listOf(p("45 mm = "), c("4,5"), p(" cm")),
                "10 mm = 1 cm, also rechnest du **durch 10**. Das Komma rutscht **1 Stelle nach links**.",
                listOf("**Zwei Einheiten:** erst alles in die kleine Einheit – 3 m 5 cm = 305 cm = 3,05 m"),
            ),
        ),
        merke = listOf("Kleinere Einheit: mal rechnen.", "Größere Einheit: durch rechnen.", "1 km = 1000 m, sonst immer Zehnerschritte."),
        tryIt = TryIt("2,5 m = ? cm", listOf(25, 250, 2500), 250, "Richtig! 2,5 m = 250 cm", "Fast! 1 m = 100 cm, also 2,5 · 100 = 250."),
    )

    val DECIMALS = Explanation(
        steps = listOf(
            Step(
                "Stellenwerte", Picture.None, listOf(p("4,"), c("725")), "Nach dem Komma kommen **Zehntel**, **Hundertstel** und **Tausendstel**.",
                listOf("**7 Zehntel** = 0,7", "**2 Hundertstel** = 0,02", "**5 Tausendstel** = 0,005"),
            ),
            Step(
                "Zahlenstrahl und Vergleichen", Picture.NumberLine("3", "4", 5), listOf(p("3,45 < "), c("3,5")),
                "Von 3 bis 4 sind es 10 Schritte zu **0,1**. Der Pfeil zeigt auf **3,5**. Vergleiche Zahlen von **links nach rechts**: 4 Zehntel sind weniger als 5 Zehntel.",
                listOf("**Achtung:** Mehr Ziffern heißt nicht größer! – 3,45 < 3,5, denn 3,5 = 3,50"),
            ),
            Step(
                "Runden", Picture.None, emptyList(), "Schau auf die Ziffer **rechts neben** der Stelle, auf die du rundest.",
                listOf("**0 bis 4:** abrunden – 3,42 ≈ 3,4", "**5 bis 9:** aufrunden – 3,47 ≈ 3,5"),
            ),
        ),
        merke = listOf("Zehntel, Hundertstel, Tausendstel.", "Vergleiche Stelle für Stelle von links.", "Ab 5 wird aufgerundet."),
        tryIt = TryIt("Runde 2,68 auf Zehntel", ABC, 1, "Richtig! 2,68 ≈ 2,7", "Fast! Rechts neben der 6 steht eine 8, also aufrunden: 2,7.", listOf("2,6", "2,7", "3")),
    )

    val DECIMAL_CALC = Explanation(
        steps = listOf(
            Step(
                "Plus und Minus: Komma unter Komma", Picture.None, listOf(p("4,75 + 2,6"), c("0"), p(" = 7,35")),
                "Schreib die Zahlen so, dass **Komma unter Komma** steht. Fehlt hinten eine Stelle, schreib eine **0** dazu.",
            ),
            Step(
                "Mal 10, 100, 1000", Picture.None, emptyList(), "Das Komma rutscht **nach rechts**, für jede Null eine Stelle.",
                listOf("3,47 · 10 = 34,7", "3,47 · 100 = 347", "3,47 · 1000 = 3470"),
            ),
            Step(
                "Kommazahl mal Kommazahl", Picture.None, listOf(p("2,4 · 0,3 = "), c("0,72")),
                "Rechne zuerst **ohne Komma**: 24 · 3 = 72. Zähl dann die **Nachkommastellen** beider Zahlen: 1 + 1 = 2. So viele bekommt das Ergebnis.",
            ),
        ),
        merke = listOf("Plus und Minus: Komma unter Komma.", "Mal 10: Komma 1 Stelle nach rechts.", "Mal: Nachkommastellen zusammenzählen."),
        tryIt = TryIt("0,4 · 0,2 = ?", ABC, 1, "Richtig! 0,4 · 0,2 = 0,08", "Fast! 4 · 2 = 8, und das Ergebnis hat 2 Nachkommastellen: 0,08.", listOf("0,8", "0,08", "8")),
    )
}
