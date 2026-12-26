# Memory – Entwurf

Stand: 26.12.2026. Art A und die Regeln hat der Nutzer im Gespräch gewählt.

## Worum es geht
Ein zweites Spiel neben dem Abenteuer, das Rechnen und Merken übt. Aufgabe und Ergebnis gehören zusammen.

## Arten, die zur Wahl standen
- **A: Alle Karten verdeckt** – echtes Memory. **Gewählt.**
- B: Aufgaben offen, Ergebnisse verdeckt – leichter, aber weniger Spannung.
- C: Alle Karten offen – reines Zuordnen, kein Memory.

## Regeln
- 12 Karten, 6 Paare. Blau mit „?“ = Aufgabe, gelb mit Stern = Ergebnis.
- Das Kind deckt eine blaue und eine gelbe Karte auf, egal in welcher Reihenfolge. Das ist ein Versuch.
- Eine zweite Karte der gleichen Farbe bleibt zu; ein kurzer Satz sagt, welche Farbe fehlt.
- Richtiges Paar: bleibt offen, die ganze Lösung erscheint.
- Falsches Paar: „3 × 4 ist nicht 15.“ Nach kurzer Zeit gehen beide zu. Wer schon eine andere Karte antippt, spielt gleich weiter.
- Keine Uhr, kein Verlieren.
- Jedes Ergebnis kommt nur einmal vor, damit immer klar ist, was zusammengehört.
- Aufgaben aus Reihen und Stufen mit mindestens einem Stern, sonst aus der leichtesten. Reicht das nicht für
  sechs verschiedene Ergebnisse, kommen die anderen Stufen dazu.
- Am Ende: „Geschafft mit 9 Versuchen“, eigener Rekord je Thema, eine Runde fürs Tagesziel. Keine Sterne, kein Sticker.
- Ein falsches Paar ist kein Rechenfehler: Es ändert weder „Schwierige Aufgaben“ noch die Fortschritts-Tafel.

## Themen
Multiplizieren, Dividieren, Plus und Minus bis 20, 100 und 1000, Uhrzeit. Bei der Uhrzeit nur Stufe 1 bis 4: Stufe 5
braucht „Nachmittag/Abend“ als Text, Stufe 6 hat keine Uhr. Zwei Karten zeigen nie die gleiche Zeigerstellung.

## Einstieg
Eigene Karte „Memory spielen“ unter „Abenteuer spielen“. Das ersetzt die Idee aus dem Abenteuer-Entwurf, dass derselbe
Knopf eine Auswahl öffnet.

## Technik
- `Memory.kt`: Regeln und Auswahl der Paare, ohne Android, mit Tests. `MemoryActivity.kt`: Bildschirm.
- Neuer Eintrag `memory_rekord_<Thema>` in der Fortschritts-Datei (wenigste Versuche). Alles andere bleibt gleich.
- Rekord und Runde werden beim letzten Paar sofort gespeichert, pro Spiel nur einmal, auch wenn Android den Bildschirm neu aufbaut.
- Vorlesen: Verdeckte Karten verraten ihren Inhalt nicht.
