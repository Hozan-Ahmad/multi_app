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

    val COMPARE = Explanation(
        steps = listOf(
            Step(
                "Mehr, weniger oder gleich viele",
                Picture.TwoGroups(3, 5),
                listOf(c("3"), p(" ist weniger als "), Piece("5", colored = true, second = true)),
                "Links sind **3** Punkte, rechts sind **5**. Rechts sind **mehr**.",
            ),
            Step(
                "Das Krokodil ist hungrig",
                Picture.TwoGroups(4, 7, mouth = true),
                listOf(c("4"), p(" < "), Piece("7", colored = true, second = true)),
                "Das Krokodil frisst immer die **größere Zahl**. Sein Maul ist zur 7 offen.",
                listOf("**4 < 7:** 4 ist kleiner als 7", "**7 > 4:** 7 ist größer als 4", "**4 = 4:** beide sind gleich"),
            ),
            Step(
                "Zahlen über 10",
                Picture.TwoGroups(9, 14, mouth = true),
                listOf(c("9"), p(" < "), Piece("14", colored = true, second = true)),
                "Schau zuerst auf den **Zehner**: 14 hat einen Zehner, 9 hat keinen. Also ist **14 größer**.",
                listOf("**Beide haben einen Zehner?** Dann schau auf die Einer: 17 > 12, denn 7 > 2."),
            ),
        ),
        merke = listOf("Das Krokodil frisst die größere Zahl.", "Was beim Zählen später kommt, ist größer.", "Über 10: zuerst der Zehner, dann die Einer."),
        tryIt = TryIt("8 ? 6", listOf(0, 1, 2), 2, "Richtig! 8 > 6: Das Krokodil frisst die 8.", "Fast! 8 ist größer. Das Maul muss zur 8 offen sein: 8 > 6.", labels = listOf("<", "=", ">")),
    )

    val DOUBLES = Explanation(
        steps = listOf(
            Step(
                "Verdoppeln: zweimal das Gleiche",
                Picture.TwoGroups(4, 4),
                listOf(c("4"), p(" + "), Piece("4", colored = true, second = true), p(" = 8")),
                "Beim Schmetterling sind beide Flügel **gleich**. Links sind 4 Punkte, rechts auch. Das **Doppelte** von 4 ist **8**.",
            ),
            Step(
                "Halbieren: gerecht teilen",
                Picture.TwoGroups(6, 6),
                listOf(p("12 = "), c("6"), p(" + "), Piece("6", colored = true, second = true)),
                "12 Punkte, auf jeder Seite gleich viele. Die **Hälfte** von 12 ist **6**.",
            ),
            Step(
                "Gerade oder ungerade?",
                Picture.TwoGroups(4, 3),
                listOf(p("7 = 3 + 3 + 1")),
                "7 Punkte kann man nicht gerecht teilen: **Einer bleibt übrig**. Darum ist 7 **ungerade**.",
                listOf("**Gerade:** 2, 4, 6, 8, 10 …", "**Ungerade:** 1, 3, 5, 7, 9 …"),
            ),
        ),
        merke = listOf("Verdoppeln heißt: zweimal das Gleiche.", "Halbieren heißt: in zwei gleiche Teile teilen.", "6 + 7 ist fast 6 + 6: 12 und noch 1 dazu."),
        tryIt = TryIt("Das Doppelte von 8", listOf(10, 16, 18), 16, "Richtig! 8 + 8 = 16.", "Fast! Nimm die 8 zweimal: 8 + 8 = 16."),
    )

    val SHAPES = Explanation(
        steps = listOf(
            Step(
                "Vier Formen",
                Picture.Shapes(listOf(Mark(Shape.CIRCLE, 0), Mark(Shape.TRIANGLE, 1), Mark(Shape.SQUARE, 2), Mark(Shape.RECTANGLE, 3)), numbered = true),
                emptyList(),
                "Jede Form hat einen Namen. Die Farbe ist dabei egal.",
                listOf("**1:** Kreis", "**2:** Dreieck", "**3:** Quadrat, alle Seiten sind gleich lang", "**4:** Rechteck, 2 lange und 2 kurze Seiten"),
            ),
            Step(
                "Ecken zählen",
                Picture.Shapes(listOf(Mark(Shape.TRIANGLE, 1))),
                listOf(c("3"), p(" Ecken")),
                "Ein **Drei**eck hat **3** Ecken. Der Name verrät es dir!",
                listOf("**Fünfeck:** 5 Ecken", "**Kreis:** keine Ecke"),
            ),
            Step(
                "Muster",
                Picture.Shapes(listOf(Mark(Shape.CIRCLE, 0), Mark(Shape.SQUARE, 2), Mark(Shape.CIRCLE, 0)), next = true),
                emptyList(),
                "Ein Muster kommt **immer wieder**. Sag es laut: Kreis, Quadrat, Kreis … Jetzt kommt das **Quadrat**.",
            ),
        ),
        merke = listOf("Zähl zuerst die Ecken.", "Beim Quadrat sind alle Seiten gleich lang.", "Farbe und Drehung sind egal."),
        tryIt = TryIt("Wie viele Ecken hat ein Dreieck?", listOf(0, 3, 4), 3, "Richtig! Ein Dreieck hat 3 Ecken.", "Fast! Der Name verrät es: Ein Dreieck hat 3 Ecken."),
    )

    val REMAINDER = Explanation(
        steps = listOf(
            Step(
                "Etwas bleibt übrig",
                Picture.Shared(4, 3, 2),
                listOf(p("14 : 4 = "), c("3"), p(" Rest "), Piece("2", colored = true, second = true)),
                "14 Äpfel für 4 Kinder: Jedes Kind bekommt **3**. Es bleiben **2** Äpfel übrig, das ist der **Rest**.",
            ),
            Step(
                "Die Reihe hilft",
                Picture.Shared(4, 3, 2),
                listOf(p("3 × 4 = 12")),
                "Frag dich: **Wie oft passt die 4 in die 14?** 3 × 4 = 12 passt noch. 4 × 4 = 16 ist zu groß.",
                listOf("**Von 12 bis 14** fehlen noch 2. Also: Rest 2."),
            ),
            Step(
                "Der Rest ist immer kleiner",
                Picture.None,
                emptyList(),
                "Teilst du durch 4, kann der Rest nur **0, 1, 2 oder 3** sein. Ist er größer, bekommt jedes Kind noch einen Apfel.",
                listOf("**Probe:** 3 × 4 + 2 = 14. Stimmt!"),
            ),
        ),
        merke = listOf("Der Rest ist das, was übrig bleibt.", "Der Rest ist immer kleiner als die Zahl, durch die du teilst.", "Mach die Probe: malnehmen und den Rest dazu."),
        tryIt = TryIt("17 : 5", listOf(0, 1, 2), 1, "Richtig! 3 × 5 = 15, dann fehlen noch 2 bis 17.", "Fast! 3 × 5 = 15 passt in die 17. Es bleiben 2 übrig: 3 Rest 2.", labels = listOf("2 Rest 7", "3 Rest 2", "3 Rest 1")),
    )

    val LARGE_NUMBERS = Explanation(
        steps = listOf(
            Step(
                "Jede Stelle hat einen Namen",
                Picture.PlaceTable(345678),
                listOf(p("345\u00A0678")),
                "**HT** heißt Hunderttausender, **ZT** Zehntausender und **T** Tausender. Dann kommen Hunderter, Zehner und Einer.",
                listOf("Nach je **drei Ziffern** ist ein kleiner Abstand. So liest man die Zahl leichter."),
            ),
            Step(
                "Vergleichen: von links nach rechts",
                Picture.PlaceTable(345678, marked = 3),
                listOf(p("345\u00A0"), c("6"), p("78 < 345\u00A0"), c("8"), p("76")),
                "Vergleiche Ziffer für Ziffer. Der **erste Unterschied** zählt: 6 ist kleiner als 8.",
            ),
            Step(
                "Runden",
                Picture.PlaceTable(345678, marked = 3),
                listOf(p("345\u00A0"), c("6"), p("78 ≈ 346\u00A0000")),
                "Runde auf Tausender: Schau auf die Ziffer **rechts daneben**. Das ist die 6, also aufrunden.",
                listOf("**0 bis 4:** abrunden", "**5 bis 9:** aufrunden"),
            ),
        ),
        merke = listOf("Mehr Ziffern heißt größere Zahl.", "Beim Runden entscheidet die Ziffer rechts daneben.", "Mal 10: eine Null anhängen. Durch 10: eine Null weg."),
        tryIt = TryIt("Runde 72\u00A0400 auf Tausender", listOf(0, 1, 2), 0, "Richtig! Rechts daneben steht eine 4, also abrunden.", "Fast! Rechts neben den Tausendern steht die 4. Also abrunden: 72\u00A0000.", labels = listOf("72\u00A0000", "73\u00A0000", "70\u00A0000")),
    )

    val WRITTEN_TIMES = Explanation(
        steps = listOf(
            Step(
                "Von rechts nach links",
                Picture.WrittenTimes(213, 3),
                listOf(p("213 × 3 = "), c("639")),
                "Fang bei den **Einern** an. Dann kommen die Zehner und die Hunderter.",
                listOf("**Einer:** 3 × 3 = 9", "**Zehner:** 1 × 3 = 3", "**Hunderter:** 2 × 3 = 6"),
            ),
            Step(
                "Mit Übertrag",
                Picture.WrittenTimes(247, 3),
                listOf(p("247 × 3 = "), c("741")),
                "Ist ein Ergebnis größer als 9, merkst du dir die **Zehner**. Zähl sie bei der nächsten Stelle dazu.",
                listOf("7 × 3 = 21: schreib **1**, merk dir **2**", "4 × 3 = 12, plus 2 ist 14: schreib **4**, merk dir **1**", "2 × 3 = 6, plus 1 ist 7: schreib **7**"),
            ),
            Step(
                "Zwei Stellen: zerlegen",
                Picture.None,
                listOf(p("23 × 14 = "), c("322")),
                "Zerlege die 14 in **10** und **4**. Rechne zweimal und zähl zusammen.",
                listOf("23 × 10 = **230**", "23 × 4 = **92**", "230 + 92 = **322**"),
            ),
        ),
        merke = listOf("Rechne von rechts nach links.", "Vergiss die Merkzahl nicht.", "Mal 20: erst mal 2, dann eine Null anhängen."),
        tryIt = TryIt("128 × 2", listOf(246, 256, 2416), 256, "Richtig! 8 × 2 = 16: schreib 6, merk dir 1. Dann 2 × 2 + 1 = 5.", "Fast! 8 × 2 = 16: schreib 6, merk dir 1. Dann 2 × 2 + 1 = 5 und 1 × 2 = 2: 256."),
    )

    val WRITTEN_DIVIDE = Explanation(
        steps = listOf(
            Step(
                "Von links nach rechts",
                Picture.WrittenDivide(639, 3),
                listOf(p("639 : 3 = "), c("213")),
                "Beim Dividieren fängst du **links** an. Hol dann immer die nächste Ziffer herunter.",
                listOf("6 : 3 = **2**", "3 : 3 = **1**", "9 : 3 = **3**"),
            ),
            Step(
                "Der Rest geht mit",
                Picture.WrittenDivide(741, 3),
                listOf(p("741 : 3 = "), c("247")),
                "Bleibt ein Rest, schreib ihn auf. Hol die nächste Ziffer **daneben** herunter.",
                listOf("7 : 3 = **2** Rest 1, mit der 4 wird daraus 14", "14 : 3 = **4** Rest 2, mit der 1 wird daraus 21", "21 : 3 = **7**"),
            ),
            Step(
                "Am Ende bleibt ein Rest",
                Picture.WrittenDivide(745, 3),
                listOf(p("745 : 3 = "), c("248 Rest 1")),
                "Gibt es keine Ziffer mehr, bleibt der **Rest** stehen. Er ist immer kleiner als die Zahl, durch die du teilst.",
                listOf("Probe: 248 × 3 = 744, plus 1 ist **745**"),
            ),
        ),
        merke = listOf("Rechne von links nach rechts.", "Passt es nicht hinein, schreib eine 0 ins Ergebnis.", "Mach die Probe mit Malnehmen."),
        tryIt = TryIt("378 : 3", listOf(122, 126, 162), 126, "Richtig! 7 : 3 = 2 Rest 1. Mit der 8 wird daraus 18, und 18 : 3 = 6.", "Fast! 3 : 3 = 1. Dann 7 : 3 = 2 Rest 1. Mit der 8 wird daraus 18, und 18 : 3 = 6: 126."),
    )

    val WEIGHTS = Explanation(
        steps = listOf(
            Step(
                "Kilogramm und Gramm",
                Picture.Scale("1\u00A0kg", "1\u00A0000\u00A0g"),
                listOf(p("1 kg = "), c("1\u00A0000"), p(" g")),
                "Leichte Sachen wiegst du in **Gramm**, schwere in **Kilogramm**.",
                listOf("**1 g:** eine Büroklammer", "**1 kg:** eine Packung Milch"),
            ),
            Step(
                "Dekagramm",
                Picture.Scale("1\u00A0kg", "100\u00A0dag"),
                listOf(p("1 dag = "), c("10"), p(" g")),
                "Beim Einkaufen hörst du oft **Deka**. Das ist die Abkürzung für Dekagramm.",
                listOf("**10 dag Käse** sind 100 g", "**1 kg** hat 100 dag"),
            ),
            Step(
                "Vergleichen",
                Picture.Scale("2\u00A0kg", "1\u00A0500\u00A0g", heavier = -1),
                listOf(p("2 kg "), c(">"), p(" 1\u00A0500 g")),
                "Mach zuerst beides zu **Gramm**: 2 kg = 2\u00A0000 g. Das ist mehr als 1\u00A0500 g.",
                listOf("**1 t** (Tonne) hat 1\u00A0000 kg. So viel wiegt ein kleines Auto."),
            ),
        ),
        merke = listOf("1 kg = 1\u00A0000 g.", "1 dag = 10 g und 1 kg = 100 dag.", "Zum Vergleichen alles in Gramm umwandeln."),
        tryIt = TryIt("60 dag + ? dag = 1 kg", listOf(30, 40, 940), 40, "Richtig! 60 dag + 40 dag = 100 dag = 1 kg", "Fast! 1 kg hat 100 dag. Von 60 bis 100 fehlen 40."),
    )

    val ROMAN = Explanation(
        steps = listOf(
            Step(
                "Fünf Zeichen",
                Picture.Cards(listOf("I" to "1", "V" to "5", "X" to "10", "L" to "50", "C" to "100")),
                emptyList(),
                "Die Römer hatten keine Ziffern wie wir. Sie schrieben Zahlen mit **Buchstaben**.",
                listOf("Du findest sie auf **Uhren** und an alten Häusern"),
            ),
            Step(
                "Zusammenzählen",
                Picture.Cards(listOf("X" to "10", "V" to "5", "I" to "1", "I" to "1")),
                listOf(p("XVII = "), c("17")),
                "Steht das größere Zeichen **vorne**, zählst du alles zusammen: 10\u00A0+\u00A05\u00A0+\u00A01\u00A0+\u00A01\u00A0=\u00A017.",
            ),
            Step(
                "Kleiner vor größer: abziehen",
                Picture.Cards(listOf("I" to "1", "V" to "5")),
                listOf(p("IV = 5 − 1 = "), c("4")),
                "Vier gleiche Zeichen gibt es nicht. Darum steht das **I vor dem V**: eins weniger als 5.",
                listOf("**IX** ist 9: eins weniger als 10", "**XL** ist 40: zehn weniger als 50"),
            ),
        ),
        merke = listOf("I\u00A0=\u00A01, V\u00A0=\u00A05, X\u00A0=\u00A010, L\u00A0=\u00A050, C\u00A0=\u00A0100.", "Größeres Zeichen vorne: zusammenzählen.", "Kleineres Zeichen vorne: abziehen."),
        tryIt = TryIt("Welche Zahl ist XIV?", listOf(14, 16, 15), 14, "Richtig! X ist 10 und IV ist 4, zusammen 14.", "Fast! X ist 10. Bei IV steht das I vorne, das ist 4. Zusammen 14."),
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

    val FRACTION_CALC = Explanation(
        steps = listOf(
            Step(
                "Gleicher Wert, andere Zahlen",
                Picture.TwoBars(2, 3, 4, 6),
                listOf(c("2/3"), p(" = "), Piece("4/6", second = true)),
                "**Erweitern:** Zähler und Nenner mal dieselbe Zahl. **Kürzen:** beide durch dieselbe Zahl. Der Wert bleibt gleich.",
            ),
            Step(
                "Plus und Minus",
                Picture.FractionShape(6, 3, 2),
                listOf(c("1/2"), p(" + "), Piece("1/3", second = true), p(" = 5/6")),
                "Zuerst brauchen beide den **gleichen Nenner**: 1/2 = 3/6 und 1/3 = 2/6. Dann rechnest du nur mit den **Zählern**.",
                listOf("**Vergleichen:** auch zuerst auf den gleichen Nenner bringen"),
            ),
            Step(
                "Mal und geteilt",
                Picture.None,
                listOf(c("2/3"), p(" · "), Piece("4/5", second = true), p(" = 8/15")),
                "**Mal:** Zähler mal Zähler, Nenner mal Nenner. **Geteilt:** mal den **Kehrwert** nehmen, also den zweiten Bruch umdrehen.",
                listOf("**Geteilt:** 2/3 : 4/5 = 2/3 · 5/4 = 10/12 = 5/6"),
            ),
        ),
        merke = listOf("Plus, Minus und Vergleichen: zuerst gleicher Nenner.", "Mal: Zähler mal Zähler, Nenner mal Nenner.", "Geteilt: mal den Kehrwert."),
        tryIt = TryIt("1/2 + 1/4 = ?", listOf(0, 1, 2), 1, "Richtig! 2/4 + 1/4 = 3/4", "Fast! 1/2 sind 2/4. Dann ist 2/4 + 1/4 = 3/4.", listOf("2/6", "3/4", "1/8")),
    )

    val MIXED_NUMBERS = Explanation(
        steps = listOf(
            Step(
                "Ganze und ein Bruch",
                Picture.MixedCircles(2, 3, 4),
                listOf(c("2\u202F3/4")),
                "**2\u202F3/4** heißt: 2 Ganze **und** 3/4 dazu.",
                listOf("**So tippst du es ein:** 2, dann „Ganze“, dann 3, Bruchstrich, 4"),
            ),
            Step(
                "Umwandeln",
                Picture.None,
                listOf(c("2\u202F3/4"), p(" = "), Piece("11/4", second = true)),
                "**In einen Bruch:** Ganze mal Nenner, dann der Zähler dazu: 2\u00A0·\u00A04\u00A0=\u00A08 und 8\u00A0+\u00A03\u00A0=\u00A011.",
                listOf("**Zurück:** 11 : 4 = 2 Rest 3, also 2 Ganze und 3/4"),
            ),
            Step(
                "Rechnen",
                Picture.None,
                listOf(c("2\u202F1/2"), p(" + "), Piece("1\u202F1/4", second = true), p(" = 3\u202F3/4")),
                "**Plus und Minus:** Ganze und Brüche getrennt rechnen. Die Brüche brauchen den gleichen Nenner.",
                listOf("**Minus, wenn der erste Bruch zu klein ist:** 1 Ganzes umwandeln: 3\u202F1/4\u00A0=\u00A02\u202F5/4", "**Mal:** zuerst alles in Brüche umwandeln"),
            ),
        ),
        merke = listOf("Eine gemischte Zahl besteht aus Ganzen und einem Bruch.", "In einen Bruch: Ganze mal Nenner plus Zähler.", "Beim Malnehmen zuerst in Brüche umwandeln."),
        tryIt = TryIt(
            "7/3 = ?", listOf(0, 1, 2), 1, "Richtig! 7 : 3 = 2 Rest 1, also 2\u202F1/3.", "Fast! 3 passt 2-mal in 7, Rest 1: 2\u202F1/3.",
            labels = listOf("1\u202F2/3", "2\u202F1/3", "3\u202F1/2"),
        ),
    )

    val RATIO = Explanation(
        steps = listOf(
            Step(
                "Was ist ein Verhältnis?",
                Picture.FractionShape(5, 2, 3, round = false),
                listOf(c("2"), p(" : "), Piece("3", second = true)),
                "**2 : 3** heißt „2 zu 3“: Auf **2 Teile** kommen **3 andere Teile**.",
                listOf("**Kürzen und erweitern** geht wie beim Bruch: 2\u00A0:\u00A03 = 4\u00A0:\u00A06 = 6\u00A0:\u00A09"),
            ),
            Step(
                "Aufteilen",
                Picture.Cards(listOf("5" to "20 €", "1" to "4 €", "3" to "12 €")),
                listOf(p("3 · 4 = "), c("12")),
                "Teile 20\u00A0€ im Verhältnis 2\u00A0:\u00A03. Das sind **5 Teile**. **1 Teil** ist 20\u00A0:\u00A05\u00A0=\u00A04\u00A0€.",
                listOf("**So wird geteilt:** 2 Teile sind 8\u00A0€, 3 Teile sind 12\u00A0€"),
            ),
            Step(
                "Maßstab",
                Picture.MapRoute(3),
                listOf(p("1 : 50\u00A0000")),
                "**1 cm auf der Karte** sind 50\u00A0000\u00A0cm in echt, also **500\u00A0m**. 3\u00A0cm sind 3\u00A0·\u00A0500\u00A0m\u00A0=\u00A01500\u00A0m.",
                listOf("**Umrechnen:** 100\u00A0cm sind 1\u00A0m, 1000\u00A0m sind 1\u00A0km"),
            ),
        ),
        merke = listOf("Im Verhältnis beide Zahlen gleich ändern: mal oder geteilt.", "Beim Aufteilen zuerst alle Teile zusammenzählen, dann 1 Teil ausrechnen.", "1 : 100 heißt: 1 cm auf dem Plan sind 100 cm in echt."),
        tryIt = TryIt("1 : 2 = 4 : ?", listOf(5, 8, 6), 8, "Richtig! Aus 1 wird 4, also mal 4: 2 · 4 = 8.", "Fast! Aus 1 wird 4, also mal 4. Dann auch 2 mal 4: Das sind 8."),
    )

    val CIRCLE = Explanation(
        steps = listOf(
            Step(
                "Radius und Durchmesser",
                Picture.CircleShape("d\u00A0=\u00A010\u00A0cm", radius = false),
                listOf(p("r = 5 cm")),
                "Der **Durchmesser d** geht ganz durch den Kreis. Der **Radius r** geht nur bis zur Mitte. Er ist **halb so lang**.",
                listOf("**π (Pi)** ist bei jedem Kreis gleich: ungefähr 3,14"),
            ),
            Step(
                "Der Umfang",
                Picture.CircleShape("d\u00A0=\u00A010\u00A0cm", radius = false),
                listOf(p("10 · 3,14 = "), c("31,4")),
                "Der Umfang ist der **Rand** vom Kreis. **Umfang = Durchmesser mal π**. Hier sind es 31,4\u00A0cm.",
            ),
            Step(
                "Die Fläche",
                Picture.CircleShape("r\u00A0=\u00A05\u00A0cm", radius = true, area = true),
                listOf(p("5 · 5 · 3,14 = "), c("78,5")),
                "**Fläche = Radius mal Radius mal π**. Hier sind es 78,5\u00A0cm².",
                listOf("**Halbkreis:** die Fläche durch 2", "**Viertelkreis:** die Fläche durch 4"),
            ),
        ),
        merke = listOf("Der Durchmesser ist doppelt so lang wie der Radius.", "Umfang: Durchmesser mal\u00A0π.", "Fläche: Radius mal Radius mal\u00A0π."),
        tryIt = TryIt(
            "Ein Kreis hat d\u00A0=\u00A02\u00A0cm. Umfang = ? cm", listOf(0, 1, 2), 1, "Richtig! 2 · 3,14 = 6,28.", "Fast! Der Umfang ist Durchmesser mal π: 2 · 3,14 = 6,28.",
            labels = listOf("3,14", "6,28", "12,56"),
        ),
    )

    val CYLINDER = Explanation(
        steps = listOf(
            Step(
                "Das Volumen",
                Picture.Cylinder("r\u00A0=\u00A05\u00A0cm", "h\u00A0=\u00A010\u00A0cm", 1f, radius = true),
                listOf(p("78,5 · 10 = "), c("785")),
                "**Volumen = Grundfläche mal Höhe**. Die Grundfläche ist ein Kreis: 5\u00A0·\u00A05\u00A0·\u00A03,14\u00A0=\u00A078,5\u00A0cm². Hinein passen 785\u00A0cm³.",
                listOf("**1\u00A0cm³** = 1\u00A0ml", "**1\u00A0dm³** = 1\u00A0Liter"),
            ),
            Step(
                "Der Mantel",
                Picture.Cylinder("d\u00A0=\u00A010\u00A0cm", "h\u00A0=\u00A010\u00A0cm", 1f, radius = false, paint = Picture.Cylinder.Paint.SIDE),
                listOf(p("10 · 3,14 · 10 = "), c("314")),
                "Der Mantel ist die Fläche rundherum, wie das Etikett einer Dose. **Mantel = Umfang mal Höhe**. Hier sind es 314\u00A0cm².",
            ),
            Step(
                "Die Oberfläche",
                Picture.CylinderNet,
                listOf(p("157 + 314 = "), c("471")),
                "Aufgerollt ist der Mantel ein Rechteck. Dazu kommen **Boden und Deckel**: 2\u00A0·\u00A078,5\u00A0=\u00A0157\u00A0cm². Zusammen sind es 471\u00A0cm².",
            ),
        ),
        merke = listOf("Volumen: Grundfläche mal Höhe.", "Mantel: Umfang mal Höhe.", "Oberfläche: zwei Kreise und der Mantel."),
        tryIt = TryIt("Grundfläche: 20\u00A0cm², Höhe: 5\u00A0cm. Volumen = ? cm³", listOf(25, 100, 200), 100, "Richtig! 20 · 5 = 100.", "Fast! Rechne Grundfläche mal Höhe: 20 · 5 = 100."),
    )

    val EVERYDAY = Explanation(
        steps = listOf(
            Step(
                "Zuerst für 1",
                Picture.Cards(listOf("3" to "4,50", "1" to "1,50", "5" to "7,50")),
                listOf(p("5 · 1,50 = "), c("7,50")),
                "3 Hefte kosten 4,50\u00A0€. Was kosten 5? Rechne **zuerst den Preis für 1** aus: 4,50\u00A0:\u00A03\u00A0=\u00A01,50. Dann mal 5.",
                listOf("**Rezepte:** zuerst für 1 Person", "**Angebote:** bei beiden den Preis für 1 vergleichen"),
            ),
            Step(
                "Rabatt",
                Picture.HundredGrid(20),
                listOf(p("60 − 12 = "), c("48")),
                "Eine Jacke kostet 60\u00A0€ und es gibt **20\u00A0% Rabatt**. 20\u00A0% von 60 sind 12. Du zahlst also 48\u00A0€.",
            ),
            Step(
                "Fest und dazu",
                Picture.Cards(listOf("A" to "13 €", "B" to "15 €")),
                listOf(p("5 + 4 · 2 = "), c("13")),
                "Tarif A kostet 5\u00A0€ im Monat und 2\u00A0€ pro GB. Bei 4\u00A0GB sind das 13\u00A0€. Tarif B kostet immer 15\u00A0€.",
                listOf("**Fest:** zahlst du immer", "**Dazu:** hängt davon ab, wie viel du brauchst"),
            ),
        ),
        merke = listOf("Rechne zuerst für 1, dann mal.", "Rabatt ausrechnen und vom Preis abziehen.", "Erst rechnen, dann vergleichen."),
        tryIt = TryIt("4 Semmeln kosten 2 €. Wie viel Euro kosten 10 Semmeln?", listOf(5, 8, 20), 5, "Richtig! 1 Semmel kostet 0,50 €, 10 kosten 5 €.", "Fast! 1 Semmel kostet 0,50 €. 10 · 0,50 = 5 €."),
    )

    val ANGLES = Explanation(
        steps = listOf(
            Step(
                "Drei Winkelarten",
                Picture.Angles(listOf(Picture.Angle(50, 0, "spitz"), Picture.Angle(90, 0, "recht"), Picture.Angle(130, 0, "stumpf"))),
                emptyList(),
                "Winkel misst man in **Grad (°)**. Der rechte Winkel hat genau **90°**, wie die Ecke von einem Blatt Papier.",
                listOf("**Spitz:** kleiner als 90°", "**Stumpf:** größer als 90°, kleiner als 180°", "**Gestreckt:** genau 180°, eine gerade Linie"),
            ),
            Step(
                "Nebenwinkel",
                Picture.SideAngles(60, "60°", "β"),
                listOf(p("180° − 60° = "), c("120°")),
                "Zwei Winkel nebeneinander an einer geraden Linie haben **zusammen 180°**.",
            ),
            Step(
                "Winkel im Dreieck",
                Picture.AngleTriangle(70, 50, "70°", "50°", "γ"),
                listOf(p("180° − 70° − 50° = "), c("60°")),
                "Die drei Winkel in jedem Dreieck haben **zusammen 180°**.",
                listOf("**Zwei Seiten gleich lang:** auch zwei Winkel sind gleich groß", "**Alle Seiten gleich lang:** jeder Winkel hat 60°"),
            ),
        ),
        merke = listOf("Ein rechter Winkel hat 90°.", "Nebenwinkel haben zusammen 180°.", "Die Winkel im Dreieck haben zusammen 180°."),
        tryIt = TryIt("Ein Dreieck hat 40° und 60°. Wie groß ist der dritte Winkel?", listOf(80, 100, 260), 80, "Richtig! 180° − 40° − 60° = 80°", "Fast! Alle drei haben zusammen 180°: 180° − 40° − 60° = 80°."),
    )

    val DIVISIBILITY = Explanation(
        steps = listOf(
            Step(
                "Ist eine Zahl teilbar?",
                Picture.Cards(listOf("3" to "", "5" to "", "4" to "")),
                listOf(p("3 + 5 + 4 = "), c("12")),
                "Das ist die **Ziffernsumme** von 354. 12 ist durch 3 teilbar, also ist auch **354 durch 3 teilbar**.",
                listOf("**Durch 3 oder 9:** Schau auf die Ziffernsumme.", "**Durch 2, 5 oder 10:** Schau auf die letzte Ziffer.", "**Durch 4:** Schau auf die letzten zwei Ziffern."),
            ),
            Step(
                "Teiler und Primzahlen",
                Picture.Cards(listOf("1" to "", "2" to "", "3" to "", "6" to "")),
                listOf(p("6 : 3 = "), c("2")),
                "Das sind alle **Teiler** von 6: Beim Teilen bleibt kein Rest.",
                listOf("**Primzahl:** hat genau zwei Teiler, 1 und sich selbst. Zum Beispiel 2, 3, 5, 7, 11 und\u00A013."),
            ),
            Step(
                "ggT und kgV",
                Picture.Cards(listOf("4" to "", "8" to "", "12" to "kgV", "16" to "")),
                emptyList(),
                "Die Reihe von 4: **12** ist die erste Zahl, die auch durch 6 teilbar ist. Das ist das **kleinste gemeinsame Vielfache** von 4 und 6.",
                listOf("**ggT:** der größte gemeinsame Teiler. Von 12 und 18 ist das die 6."),
            ),
        ),
        merke = listOf("Teilbar heißt: Es bleibt kein Rest.", "ggT: die größte Zahl, die beide teilt.", "kgV: die kleinste Zahl, die in beiden Reihen steht."),
        tryIt = TryIt("Wie groß ist das kgV von 2 und 3?", listOf(1, 6, 12), 6, "Richtig! 6 : 2 = 3 und 6 : 3 = 2", "Fast! Die Reihe von 3 ist 3, 6, 9. Die 6 ist zuerst auch durch 2 teilbar."),
    )

    val NEGATIVES = Explanation(
        steps = listOf(
            Step(
                "Zahlen unter null",
                Picture.Thermometer(-4),
                listOf(c("−4"), p(" °C")),
                "Zahlen **unter 0** heißen **negative Zahlen**. Sie haben ein **Minus** davor. Hier hat es 4 Grad unter null.",
                listOf("**Weiter unten ist kleiner:** −7 ist kleiner als −3, denn −7 Grad ist kälter."),
            ),
            Step(
                "Plus und minus",
                Picture.NumberLine("−5", "5", 2),
                listOf(p("2 − 5 = "), c("−3")),
                "Am Zahlenstrahl gehst du bei **plus nach rechts** und bei **minus nach links**. Von 2 aus 5 nach links: Du landest bei\u00A0−3.",
                listOf("**Plus eine negative Zahl:** 5\u00A0+\u00A0(−3)\u00A0=\u00A05\u00A0−\u00A03\u00A0=\u00A02", "**Minus eine negative Zahl:** 5\u00A0−\u00A0(−3)\u00A0=\u00A05\u00A0+\u00A03\u00A0=\u00A08"),
            ),
            Step(
                "Mal und geteilt",
                Picture.None,
                emptyList(),
                "Rechne zuerst **ohne Vorzeichen**. Dann schaust du, ob die Vorzeichen **gleich** oder **verschieden** sind.",
                listOf(
                    "**Gleich, also positiv:** −4\u00A0·\u00A0(−3)\u00A0=\u00A012 und −12\u00A0:\u00A0(−3)\u00A0=\u00A04",
                    "**Verschieden, also negativ:** −4\u00A0·\u00A03\u00A0=\u00A0−12 und 12\u00A0:\u00A0(−3)\u00A0=\u00A0−4",
                ),
            ),
        ),
        merke = listOf("Weiter links am Zahlenstrahl ist kleiner.", "Minus und minus wird plus: 5 − (−3) = 5 + 3.", "Mal und geteilt: gleiche Vorzeichen plus, verschiedene minus."),
        tryIt = TryIt("2 − 6 = ?", listOf(0, 1, 2), 1, "Richtig! Von 2 aus 6 nach links: Du landest bei −4.", "Fast! Geh von 2 aus 6 Schritte nach links, über die 0: −4.", labels = listOf("4", "−4", "−8")),
    )

    val EQUATIONS = Explanation(
        steps = listOf(
            Step(
                "Wie eine Waage",
                Picture.Scale("x + 3", "8"),
                listOf(p("x + 3 = 8 → x = "), c("5")),
                "Links und rechts ist **gleich viel**. Nimmst du auf beiden Seiten 3 weg, bleibt die Waage gerade.",
                listOf("**Das Gegenteil von plus** ist minus", "**Das Gegenteil von mal** ist geteilt"),
            ),
            Step(
                "3x heißt 3 mal x",
                Picture.Scale("3x", "12"),
                listOf(p("x = 12 : 3 = "), c("4")),
                "Zwischen Zahl und x steht ein **unsichtbares Mal**. Teile also auf beiden Seiten durch 3.",
                listOf("**Zusammenfassen:** 2x + 3x = 5x, wie 2 Äpfel und 3 Äpfel"),
            ),
            Step(
                "Zwei Schritte",
                Picture.Scale("2x + 3", "11"),
                listOf(p("2x + 3 = 11 → x = "), c("4")),
                "Zuerst weg mit der Zahl **ohne x**, dann teilen.",
                listOf("**Schritt 1:** 11 − 3 = 8, also 2x = 8", "**Schritt 2:** 8 : 2 = 4, also x = 4", "**Probe:** 2 · 4 + 3 = 11"),
            ),
        ),
        merke = listOf("Auf beiden Seiten immer das Gleiche tun.", "Zuerst plus und minus weg, dann teilen.", "Setz x am Ende ein. Stimmt es?"),
        tryIt = TryIt("3x + 2 = 14. Wie groß ist x?", listOf(4, 5, 12), 4, "Richtig! 14 − 2 = 12 und 12 : 3 = 4", "Fast! Zuerst 14 − 2 = 12, dann 12 : 3 = 4."),
    )

    val VOLUME = Explanation(
        steps = listOf(
            Step(
                "Das Volumen",
                Picture.Cuboid(4, 2, 3, cubes = true),
                listOf(p("4 · 2 · 3 = "), c("24")),
                "Das Volumen sagt, **wie viel hineinpasst**. In jeder Schicht liegen 4\u00A0·\u00A02\u00A0=\u00A08 kleine Würfel, und es gibt 3 Schichten.",
                listOf("**Quader:** Länge mal Breite mal Höhe", "**cm³:** ein kleiner Würfel mit 1\u00A0cm langen Kanten"),
            ),
            Step(
                "Die Oberfläche",
                Picture.Cuboid(4, 2, 3),
                listOf(p("2 · (8 + 12 + 6) = "), c("52")),
                "Die Oberfläche sind **alle 6 Flächen zusammen**. Je zwei sind gleich groß. Das Ergebnis sind cm².",
            ),
            Step(
                "Raummaße und Liter",
                Picture.Cuboid(1, 1, 1, cubes = true),
                listOf(p("1 dm³ = "), c("1 Liter")),
                "Ein Würfel mit **10\u00A0cm** langen Kanten fasst genau **1\u00A0Liter**.",
                listOf("**1\u00A0dm³** = 1000\u00A0cm³", "**1\u00A0m³** = 1000\u00A0dm³ = 1000\u00A0l", "**1\u00A0cm³** = 1\u00A0ml"),
            ),
        ),
        merke = listOf("Volumen vom Quader: Länge mal Breite mal Höhe.", "Oberfläche: alle 6 Flächen zusammen.", "1 dm³ ist 1 Liter."),
        tryIt = TryIt("Ein Quader ist 2 cm, 3 cm und 4 cm groß. Wie viele cm³ hat er?", listOf(9, 24, 52), 24, "Richtig! 2 · 3 · 4 = 24", "Fast! Rechne mal: 2 · 3 · 4 = 24."),
    )

    val PYTHAGORAS = Explanation(
        steps = listOf(
            Step(
                "Das rechtwinklige Dreieck",
                Picture.RightTriangle(4f, 3f, "a", "b", "c", 2),
                listOf(p("a² + b² = "), c("c²")),
                "Die Seite gegenüber vom **rechten Winkel** ist die längste. Sie heißt **Hypotenuse**. Die zwei anderen heißen **Katheten**.",
                listOf("**a² heißt a mal a:** 3²\u00A0=\u00A03\u00A0·\u00A03\u00A0=\u00A09"),
            ),
            Step(
                "Die Hypotenuse berechnen",
                Picture.RightTriangle(4f, 3f, "3\u00A0cm", "4\u00A0cm", "c\u00A0=\u00A0?", 2),
                listOf(p("3² + 4² = 25")),
                "9 + 16 = 25. Welche Zahl mal sich selbst ist 25? Das ist die **Wurzel**: √25\u00A0=\u00A0**5**. Also ist c = 5 cm.",
            ),
            Step(
                "Eine Kathete berechnen",
                Picture.RightTriangle(8f, 6f, "6\u00A0cm", "b\u00A0=\u00A0?", "10\u00A0cm", 1),
                listOf(p("10² − 6² = 64")),
                "Kennst du die Hypotenuse schon, dann rechnest du **minus**: 100\u00A0−\u00A036\u00A0=\u00A064 und √64\u00A0=\u00A0**8**. Also ist b = 8 cm.",
                listOf("**Rechtwinklig?** Prüfe, ob a² + b² gleich c² ist."),
            ),
        ),
        merke = listOf("a² + b² = c² gilt nur im rechtwinkligen Dreieck.", "Hypotenuse gesucht: plus. Kathete gesucht: minus.", "Am Ende die Wurzel ziehen."),
        tryIt = TryIt("Katheten: 6 cm und 8 cm. Hypotenuse = ? cm", listOf(10, 14, 100), 10, "Richtig! 36 + 64 = 100 und √100 = 10.", "Fast! Rechne 6² + 8² = 100 und zieh die Wurzel: 10."),
    )

    val DATA = Explanation(
        steps = listOf(
            Step(
                "Der Mittelwert",
                Picture.Bars(listOf(2, 6, 4), 4),
                listOf(p("(2 + 6 + 4) : 3 = "), c("4")),
                "Zähl alles zusammen und **teile durch die Anzahl**. So hoch wären die Balken, wenn alle gleich hoch wären.",
            ),
            Step(
                "Median und Spannweite",
                Picture.Cards(listOf("2" to "", "4" to "", "5" to "Mitte", "7" to "", "9" to "")),
                emptyList(),
                "Ordne die Zahlen zuerst nach der **Größe**.",
                listOf("**Median:** die Zahl in der Mitte, hier\u00A05", "**Spannweite:** größte minus kleinste, hier 9 − 2 = 7"),
            ),
            Step(
                "Wahrscheinlichkeit",
                Picture.Balls(3, 5),
                listOf(p("farbig: "), c("3/8")),
                "Oben steht, wie viele Kugeln **passen**. Unten steht, wie viele es **insgesamt** sind.",
                listOf("**In Prozent:** 3/10 = 30/100 = 30\u00A0%"),
            ),
        ),
        merke = listOf("Mittelwert: zusammenzählen, dann teilen.", "Median: ordnen, dann die Mitte nehmen.", "Wahrscheinlichkeit: passende durch alle."),
        tryIt = TryIt("Wie groß ist der Mittelwert von 2, 4 und 9?", listOf(4, 5, 15), 5, "Richtig! 2 + 4 + 9 = 15 und 15 : 3 = 5", "Fast! Zähl zusammen, das sind 15. Teile dann durch 3."),
    )

    val POWERS = Explanation(
        steps = listOf(
            Step(
                "Was ist eine Potenz?",
                Picture.Cards(listOf("2" to "", "2" to "", "2" to "")),
                listOf(p("2 · 2 · 2 = "), c("2³")),
                "Eine Potenz ist eine **kurze Schreibweise** für malnehmen mit derselben Zahl.",
                listOf("**Basis:** die Zahl unten, hier 2", "**Hochzahl:** steht oben und sagt, wie oft, hier 3", "**Mit Minus:** (−2)² = 4, aber (−2)³\u00A0=\u00A0−8"),
            ),
            Step(
                "Gleiche Basis",
                Picture.Cards(listOf("2³" to "", "2⁴" to "")),
                listOf(p("2³ · 2⁴ = "), c("2⁷")),
                "Beim **Malnehmen** rechnest du die Hochzahlen **plus**. Die Basis bleibt gleich.",
                listOf("**Beim Teilen** rechnest du die Hochzahlen minus: 2⁵ : 2³ = 2²"),
            ),
            Step(
                "Zehnerpotenzen",
                Picture.Cards(listOf("1" to "", "0" to "", "0" to "", "0" to "", "0" to "")),
                listOf(p("10⁴ = "), c("10000")),
                "Die Hochzahl sagt, **wie viele Nullen** nach der 1 kommen.",
                listOf("**Große Zahlen kurz:** 45000 = 4,5\u00A0·\u00A010⁴"),
            ),
        ),
        merke = listOf("Die Hochzahl sagt, wie oft die Basis vorkommt.", "Mal: Hochzahlen plus. Geteilt: Hochzahlen minus.", "10 hoch 4 ist eine 1 mit 4 Nullen."),
        tryIt = TryIt("Wie viel ist 3²?", listOf(6, 9, 5), 9, "Richtig! 3 · 3 = 9", "Fast! 3² heißt 3 · 3, das ist 9."),
    )

    val CLOCK = Explanation(
        steps = listOf(
            Step(
                "Volle Stunden",
                Picture.Clock(3, 0),
                listOf(c("3"), p(" Uhr")),
                "Der **kleine Zeiger** zeigt die **Stunde**. Der **große Zeiger** zeigt die **Minuten**. Steht er auf 12, ist es eine volle Stunde.",
            ),
            Step(
                "Halb und Viertel",
                Picture.Clock(3, 30),
                listOf(p("halb 4")),
                "Der große Zeiger steht auf **6**: Die Stunde bis **4 Uhr** ist **halb** vorbei.",
                listOf("**Großer Zeiger auf 3:** Viertel nach 3 – Manche sagen: viertel 4", "**Großer Zeiger auf 9:** Viertel vor 4 – Manche sagen: drei viertel 4"),
            ),
            Step(
                "Minuten und Nachmittag",
                Picture.Clock(3, 25),
                listOf(c("3"), p(":25")),
                "Von Zahl zu Zahl sind es **5 Minuten**. Der große Zeiger steht auf 5: 5, 10, 15, 20, **25**.",
                listOf("**Nachmittag:** 12 dazurechnen – 3 Uhr am Nachmittag ist 15 Uhr"),
            ),
        ),
        merke = listOf("Kleiner Zeiger: Stunde. Großer Zeiger: Minuten.", "Halb 4 ist eine halbe Stunde vor 4 Uhr.", "1 Stunde hat 60 Minuten."),
        tryIt = TryIt("Wie sagt man zu 7:30?", listOf(0, 1, 2), 1, "Richtig! 7:30 ist halb 8.", "Fast! Die Stunde bis 8 Uhr ist halb vorbei: halb 8.", listOf("halb 7", "halb 8", "8 Uhr")),
    )

    val METERS = Explanation(
        steps = listOf(
            Step(
                "Messen mit dem Lineal",
                Picture.Ruler(0, 7),
                listOf(c("7"), p(" cm")),
                "Leg das Lineal bei **0** an, nicht am Rand. Dann liest du ab, wo der Streifen **aufhört**.",
                listOf("**1 cm** ist ungefähr so breit wie dein Finger."),
            ),
            Step(
                "Meter und Zentimeter",
                Picture.None,
                listOf(p("1 m = "), c("100"), p(" cm")),
                "Kurze Sachen misst du in **Zentimetern**, lange in **Metern**. Ein Meter ist ungefähr ein großer Schritt von einem Erwachsenen.",
                listOf("**In cm:** Bleistift, Heft, Löffel", "**In m:** Tür, Auto, Haus"),
            ),
            Step(
                "Umwandeln",
                Picture.None,
                listOf(p("1 m 35 cm = "), c("135"), p(" cm")),
                "Mach zuerst aus den Metern Zentimeter: 1 m = 100 cm. Dann zählst du die **35 cm dazu**.",
                listOf("**Vergleichen:** erst beides in cm umwandeln – 1 m 20 cm ist mehr als 95 cm"),
            ),
        ),
        merke = listOf("1 m = 100 cm.", "Beim Messen bei 0 anfangen.", "Zum Vergleichen alles in cm umwandeln."),
        tryIt = TryIt("60 cm + ? cm = 1 m", listOf(30, 40, 50), 40, "Richtig! 60 cm + 40 cm = 100 cm = 1 m", "Fast! 1 m hat 100 cm. Von 60 bis 100 fehlen 40."),
    )

    val CALENDAR = Explanation(
        steps = listOf(
            Step(
                "Die Woche",
                Picture.Week,
                listOf(p("1 Woche = "), c("7"), p(" Tage")),
                "Die Woche beginnt mit **Montag**. Samstag und Sonntag sind das **Wochenende**. Danach fängt alles von vorne an.",
                listOf("**Gestern** ist der Tag davor", "**Morgen** ist der Tag danach"),
            ),
            Step(
                "Die Monate",
                Picture.Months,
                listOf(p("1 Jahr = "), c("12"), p(" Monate")),
                "Die hohen Balken haben **31 Tage**. April, Juni, September und November haben **30 Tage**.",
                listOf("Der **Februar** ist am kürzesten: 28 Tage, manchmal 29"),
            ),
            Step(
                "Wochen und Tage",
                Picture.None,
                listOf(p("2 Wochen = "), c("14"), p(" Tage")),
                "Jede Woche hat 7 Tage. Rechne also **mal 7**.",
                listOf("**2 Wochen und 3 Tage:** 14 + 3 = 17 Tage", "**In 7 Tagen** ist wieder der gleiche Wochentag"),
            ),
        ),
        merke = listOf("1 Woche hat 7 Tage.", "1 Jahr hat 12 Monate.", "In 7 Tagen ist wieder der gleiche Wochentag."),
        tryIt = TryIt("3 Wochen = ? Tage", listOf(10, 21, 30), 21, "Richtig! 3 × 7 = 21 Tage", "Fast! Eine Woche hat 7 Tage: 3 × 7 = 21."),
    )

    val MONEY = Explanation(
        steps = listOf(
            Step(
                "Münzen zählen",
                Picture.Money(listOf(50, 20, 10, 5)),
                listOf(p("50 + 20 + 10 + 5 = 85 c")),
                "Fang mit der **größten** Münze an und zähl Schritt für Schritt dazu: 50, 70, 80, **85**.",
            ),
            Step(
                "Euro und Cent",
                Picture.Money(listOf(1000, 500, 200)),
                listOf(p("10 + 5 + 2 = 17 €")),
                "Ab 5 € gibt es **Scheine**. **1 €** hat **100 c**. Darum ist 1 € mehr als 85 c.",
            ),
            Step(
                "Einkaufen und Rückgeld",
                Picture.None,
                emptyList(),
                "Beim Einkaufen rechnest du die Preise **zusammen**. Zahlst du zu viel, bekommst du **Rückgeld**.",
                listOf("**Zusammen:** 12 € und 5 € – 12 + 5 = 17 €", "**Rückgeld:** Es kostet 17 €, du zahlst mit 20 € – 20 − 17 = 3 €"),
            ),
        ),
        merke = listOf("1 € = 100 c.", "Fang beim Zählen mit dem größten Wert an.", "Rückgeld: bezahlt minus Preis."),
        tryIt = TryIt("70 c + ? c = 1 €", listOf(20, 30, 40), 30, "Richtig! 70 c + 30 c = 100 c = 1 €", "Fast! 1 € hat 100 c. Von 70 bis 100 fehlen 30."),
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
