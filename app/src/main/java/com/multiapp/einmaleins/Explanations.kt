package com.multiapp.einmaleins

/** Inhalte der Erklärungen (Texte aus dem Design-Dokument vom 21.12.2026). */
object Explanations {
    private fun c(text: String) = Piece(text, colored = true)
    private fun p(text: String) = Piece(text)

    val PLUS_MINUS = Explanation(
        steps = listOf(
            Step(
                "Plus heißt: dazugeben",
                Picture.Frame20(5, 3),
                listOf(p("5 + "), c("3"), p(" = 8")),
                "Zu 5 kommen **3 dazu**. Zähl weiter: 6, 7, 8.",
            ),
            Step(
                "Minus heißt: wegnehmen",
                Picture.Frame20(8, 3, minus = true),
                listOf(p("8 − "), c("3"), p(" = 5")),
                "Von 8 nimmst du **3 weg**. Es bleiben **5**.",
            ),
            Step(
                "Über die 10: erst die 10 voll",
                Picture.Frame20(8, 5),
                listOf(p("8 + 5 = 8 + "), c("2"), p(" + "), c("3"), p(" = 13")),
                "Mach zuerst die **10 voll**: 8 + 2 = 10. Dann noch 3 dazu: **13**.",
            ),
        ),
        merke = listOf("Plus: dazugeben. Minus: wegnehmen.", "Über die 10: erst die 10 voll machen.", "Minus über die 10: erst zurück bis 10."),
        tryIt = TryIt("7 + 6 = ?", listOf(11, 13, 1), 13, "Richtig! 7 + 6 = 13", "Fast! 7 + 3 = 10, dann noch 3 dazu: 13."),
    )

    val PLUS_MINUS_100 = Explanation(
        steps = listOf(
            Step(
                "Zehner und Einer",
                Picture.TensOnes(34, 0),
                listOf(p("34 = 30 + 4")),
                "Ein Stab ist ein **Zehner**, ein Würfel ist ein **Einer**. 34 hat **3 Zehner** und **4 Einer**.",
            ),
            Step(
                "Plus: erst Zehner, dann Einer",
                Picture.TensOnes(34, 25),
                listOf(p("34 + "), c("25"), p(" = 59")),
                "Zuerst die **Zehner**: 34 + 20 = 54. Dann die **Einer**: 54 + 5 = 59.",
                listOf("**Über den Zehner:** erst den Zehner voll machen – 47 + 5 = 47 + 3 + 2 = 52"),
            ),
            Step(
                "Minus: erst Zehner, dann Einer",
                Picture.TensOnes(58, 23, minus = true),
                listOf(p("58 − "), c("23"), p(" = 35")),
                "Zuerst die **Zehner**: 58 − 20 = 38. Dann die **Einer**: 38 − 3 = 35.",
                listOf("**Über den Zehner:** erst zurück zum vollen Zehner – 52 − 5 = 52 − 2 − 3 = 47"),
            ),
        ),
        merke = listOf("Erst die Zehner, dann die Einer.", "Plus über den Zehner: erst den Zehner voll machen.", "Minus über den Zehner: erst zurück zum vollen Zehner."),
        tryIt = TryIt("38 + 5 = ?", listOf(33, 43, 88), 43, "Richtig! 38 + 5 = 43", "Fast! 38 + 2 = 40, dann noch 3 dazu: 43."),
    )

    val PLUS_MINUS_1000 = Explanation(
        steps = listOf(
            Step(
                "Hunderter, Zehner, Einer",
                Picture.HundredsTensOnes(243, 0),
                listOf(p("243 = 200 + 40 + 3")),
                "Eine Platte ist ein **Hunderter**, ein Stab ein **Zehner**, ein Würfel ein **Einer**. 243 hat **2 Hunderter**, **4 Zehner** und **3 Einer**.",
            ),
            Step(
                "Plus: Schritt für Schritt",
                Picture.HundredsTensOnes(243, 125),
                listOf(p("243 + "), c("125"), p(" = 368")),
                "Zuerst die **Hunderter**: 243 + 100 = 343. Dann die **Zehner**: 343 + 20 = 363. Dann die **Einer**: 363 + 5 = 368.",
                listOf("**Übertrag:** 10 Einer sind 1 Zehner, 10 Zehner sind 1 Hunderter."),
            ),
            Step(
                "Minus: Schritt für Schritt",
                Picture.HundredsTensOnes(356, 124, minus = true),
                listOf(p("356 − "), c("124"), p(" = 232")),
                "Zuerst die **Hunderter**: 356 − 100 = 256. Dann die **Zehner**: 256 − 20 = 236. Dann die **Einer**: 236 − 4 = 232.",
                listOf("**Mit Übertrag:** erst zum vollen Zehner zurück – 432 − 5 = 432 − 2 − 3 = 427"),
            ),
        ),
        merke = listOf("Erst die Hunderter, dann die Zehner, dann die Einer.", "10 Einer sind 1 Zehner.", "10 Zehner sind 1 Hunderter."),
        tryIt = TryIt("380 + 45 = ?", listOf(325, 425, 830), 425, "Richtig! 380 + 45 = 425", "Fast! 380 + 40 = 420, dann noch 5 dazu: 425."),
    )

    val FRACTIONS = Explanation(
        steps = listOf(
            Step(
                "Was ist ein Bruch?",
                Picture.FractionShape(8, 3),
                listOf(c("3/8")),
                "Der **Nenner** steht unten: Das Ganze hat **8** gleich große Stücke. Der **Zähler** steht oben: **3** Stücke davon sind angemalt.",
            ),
            Step(
                "Brüche vergleichen",
                Picture.TwoBars(1, 3, 1, 4),
                listOf(c("1/3"), p(" > "), Piece("1/4", second = true)),
                "Je **größer der Nenner**, desto **kleiner** sind die Stücke. Bei gleichem Nenner zählt, wo es mehr Stücke sind.",
                listOf("**Gleich groß:** 1/2 = 2/4 = 4/8"),
            ),
            Step(
                "Mit Brüchen rechnen",
                Picture.FractionShape(8, 3, 2),
                listOf(c("3/8"), p(" + "), Piece("2/8", second = true), p(" = 5/8")),
                "Zähl nur die **Zähler** zusammen. Der **Nenner bleibt gleich**. Beim Wegnehmen ist es genauso.",
                listOf("**Bruchteil:** 3/4 von 20 – 20 : 4 = 5, dann 5 × 3 = 15"),
            ),
        ),
        merke = listOf("Nenner unten: so viele Stücke hat das Ganze.", "Zähler oben: so viele Stücke sind gemeint.", "Beim Rechnen bleibt der Nenner gleich."),
        tryIt = TryIt("1/8 + 2/8 = ?", listOf(0, 1, 2), 1, "Richtig! 1/8 + 2/8 = 3/8", "Fast! Der Nenner bleibt 8: 1/8 + 2/8 = 3/8.", listOf("3/16", "3/8", "2/8")),
    )

    val PERCENT = Explanation(
        steps = listOf(
            Step(
                "Prozent heißt: von hundert",
                Picture.HundredGrid(25),
                listOf(c("25"), p(" % = "), c("25/100"), p(" = 0,25")),
                "Von **100** Kästchen sind **25** angemalt. Das sind **25 Prozent**, also ein Viertel.",
                listOf("**Gut zu wissen:** 1/2 = 50 %, 1/4 = 25 %, 1/5 = 20 %, 1/10 = 10 %"),
            ),
            Step(
                "Den Anteil berechnen",
                Picture.FractionShape(10, 2, round = false),
                listOf(c("20 %"), p(" von 50 € = 10 €")),
                "Rechne zuerst **1 %** aus: 50 : 100 = 0,50. Dann **mal 20**: 0,50 · 20 = 10.",
                listOf("**Rabatt:** den Anteil vom Preis abziehen – 50 € − 10 € = 40 €"),
            ),
            Step(
                "Prozentsatz und Grundwert",
                Picture.None,
                emptyList(),
                "Der **Grundwert** ist das Ganze, also **100 %**. Der **Prozentsatz** sagt, wie viel Prozent der Anteil ist.",
                listOf(
                    "**Prozentsatz:** 10 € von 50 € – 10 : 50 = 0,2 und 0,2 · 100 = 20 %",
                    "**Grundwert:** 20 % sind 10 € – 1 % = 10 : 20 = 0,50 € und 100 % = 50 €",
                ),
            ),
        ),
        merke = listOf("Prozent heißt Hundertstel.", "Rechne zuerst 1 % aus, dann mal.", "Das Ganze ist immer 100 %."),
        tryIt = TryIt("10 % von 200 € = ?", listOf(2, 20, 190), 20, "Richtig! 200 : 10 = 20, also 20 €.", "Fast! 10 % ist ein Zehntel: 200 : 10 = 20 €."),
    )

    val MULTIPLY = Explanation(
        steps = listOf(
            Step(
                "Mal heißt: gleich viel, mehrmals",
                Picture.Dots(3, 4),
                listOf(p("3 × "), c("4"), p(" = "), c("4"), p(" + "), c("4"), p(" + "), c("4"), p(" = 12")),
                "3 × 4 heißt: **3-mal die 4**. Zähl alle Punkte – es sind **12**.",
            ),
            Step(
                "Tauschen erlaubt",
                Picture.DotsSwap(3, 4),
                listOf(p("3 × 4 = 4 × 3 = 12")),
                "Du darfst die Zahlen **tauschen**. Das Ergebnis bleibt gleich. Nimm die Aufgabe, die du leichter findest.",
            ),
            Step(
                "Tricks",
                Picture.None,
                emptyList(),
                "",
                listOf(
                    "**Mal 10:** eine 0 anhängen – 7 × 10 = 70",
                    "**Mal 5:** die Hälfte von mal 10 – 7 × 5 = 35",
                    "**Mal 9:** mal 10, dann einmal weniger – 7 × 9 = 70 − 7 = 63",
                ),
            ),
        ),
        merke = listOf("Mal heißt: gleich viel, mehrmals.", "Tauschen ist erlaubt.", "Mal 10 → 0 anhängen."),
        tryIt = TryIt("4 × 5 = ?", listOf(9, 20, 45), 20, "Richtig! 4 × 5 = 20", "Fast! 4 × 5 heißt 5 + 5 + 5 + 5 = 20."),
    )

    val DIVIDE = Explanation(
        steps = listOf(
            Step(
                "Teilen heißt: gerecht verteilen",
                Picture.Plates(3, 4, highlight = 0),
                listOf(p("12 : 3 = "), c("4")),
                "12 Äpfel für 3 Kinder. Jedes Kind bekommt **gleich viele: 4**.",
            ),
            Step(
                "Die Mal-Aufgabe hilft",
                Picture.Plates(3, 4, highlight = 0),
                listOf(p("12 : 3 = "), c("4"), p(", weil 3 × "), c("4"), p(" = 12")),
                "Frag dich: **Wie oft passt die 3 in die 12?** Die Einmaleins-Reihe verrät es dir.",
            ),
            Step(
                "Tricks",
                Picture.None,
                emptyList(),
                "",
                listOf(
                    "**Durch 10:** die 0 wegnehmen – 70 : 10 = 7",
                    "**Durch 2:** die Hälfte – 16 : 2 = 8",
                    "**Durch 1:** die Zahl bleibt – 9 : 1 = 9",
                ),
            ),
        ),
        merke = listOf("Teilen heißt gerecht verteilen.", "Rechne mit der Mal-Aufgabe zurück.", "Durch 10 → 0 wegnehmen."),
        tryIt = TryIt("20 : 4 = ?", listOf(5, 16, 80), 5, "Richtig! 20 : 4 = 5", "Fast! Frag dich: 4 × ? = 20. Es ist 5."),
    )
}
