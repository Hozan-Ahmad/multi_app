# Das Tier wächst mit

Stand: 26.12.2026. Vom Nutzer gewünscht („weiter mit Tier wächst mit“). Nur Volksschule.

## Ziel
Das Kind sieht an seinem Tier, wie viel es schon geübt hat. Es zählt das Üben, nicht die Fehler.

## Regeln
- Jede fertige Runde zählt eins. Stufen: Baby (0), Kind (ab 5), Groß (ab 15), Stark (ab 40), Held (ab 90 Runden).
- Baby und Kind sind kleiner gezeichnet, das Baby hat eine Decke. „Groß“ sieht aus wie bisher. „Stark“ trägt eine Medaille, „Held“ einen goldenen Kranz.
- Das Tier wird nie wieder kleiner und nie krank oder traurig, auch nach einer langen Pause.
- Wer schon Sterne hat, fängt nicht bei null an: Gezählt wird die Hälfte der Sterne als Runden. Fest wird die Zahl mit der nächsten fertigen Runde.
- Mittelschule: Das Tier sieht aus wie bisher, es gibt keine Hinweise.

## Umsetzung
- `Growth.kt`: Stufen und Texte. Neuer Eintrag `runden` in der Datei des Kindes.
- `Profile.growth` wird beim Lesen der Profile berechnet; `avatar(profile, size)` zeichnet Kleidung und Stufe überall gleich.
- Im Zimmer steht eine Karte mit allen fünf Stufen. Nach der Runde, in der das Tier wächst, zeigt eine Karte die neue Stufe.

## Verworfen
- Ein Ei am Anfang: Das Kind hat sein Tier selbst ausgesucht und soll es gleich sehen.
- Sterne oder Münzen als Maß: Die gehören schon zu Kleidung und Möbeln.
