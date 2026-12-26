# Zimmer für das Tier (Volksschule) – Entwurf

Stand: 26.12.2026. Vom Nutzer gewünscht.

## Worum es geht
Kleine Kinder sammeln und richten gern ein. Fürs Üben gibt es Münzen, damit kauft das Kind Möbel für sein Tier.

## Regeln
- **Mühe zählt:** Jede fertige Runde (Übung, Abenteuer, Memory) bringt 5 Münzen, egal wie viele Fehler dabei waren. Das Tagesziel bringt einmal am Tag 5 dazu.
- **Startgeld:** 20 Münzen und eine für jeden alten Stern, höchstens 60. So kann jedes Kind sofort etwas kaufen.
- Gekauftes gehört dem Kind für immer. Pro Platz steht ein Möbel; Tauschen kostet nichts.
- Nichts geht verloren, und das Tier wird nie traurig. Es gibt nichts für echtes Geld und keine Zufallskisten.
- Vor dem Kauf fragt die App einmal nach.

## Was man sieht
- Startseite (nur Volksschule): Karte „Mein Zimmer“ mit den Münzen.
- Zimmer: oben das Zimmer mit dem Tier und seiner Kleidung, darunter die Möbel zum Kaufen und Hinstellen.
- Ergebnis nach einer Runde: Karte „+5 Münzen“, ein Tipp öffnet das Zimmer.

## Technik
- `Room.kt`: Möbel, Preise und Regeln ohne Android. `RoomActivity.kt`: Bildschirm. Zeichnungen aus `tools/zeichnungen.py`.
- Zimmer 360 × 270 Einheiten; jeder Platz hat ein festes Rechteck, das Bild eines Möbels ist genau so groß.
- Neue Einträge `coins`, `room_owned`, `room_placed` in der Datei des Kindes. Die Namen der Möbel dürfen sich nie ändern.
- Münzen zählen auch in der Mittelschule mit, werden dort aber nicht gezeigt.
