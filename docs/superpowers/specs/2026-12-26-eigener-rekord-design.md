# Eigener Rekord (Mittelschule) – Entwurf

Stand: 26.12.2026. Vom Nutzer gewünscht.

## Worum es geht
Jugendliche wollen sehen, dass sie besser werden. Sie treten nur gegen sich selbst an, nie gegen Geschwister.

## Regeln
- Jede fertige Runde einer Stufe wird mit Tag und Ergebnis beim ersten Versuch gemerkt, höchstens die letzten 20 je Stufe.
- **Rekord** ist das beste Ergebnis davor. Verglichen wird in Prozent.
- War eine Runde schwächer, steht nur sachlich der Rekord da, kein Tadel.
- **Uhr:** nur wenn man sie in den Einstellungen selbst einschaltet. Sie läuft unsichtbar mit und steht erst im Ergebnis. Pausen zählen nicht.
- **Bestzeit** zählt nur Runden mit mindestens 90 % richtig, damit niemand schnell statt richtig rechnet.

## Was man sieht (nur Mittelschule)
- Ergebnis: Karte mit einem Satz zum Rekord und Balken der letzten Runden.
- Themen-Menü: „Mein Verlauf“ zeigt alle geübten Stufen mit Balken und Rekord.
- Einstellungen: „Zeit messen“ ein oder aus.

## Technik
- `History.kt`: Regeln ohne Android. `HistoryActivity.kt`: Bildschirm und Balken.
- Neue Einträge `verlauf_<Thema>_<Stufe>` und `time_on` in der Datei des Kindes. Bisherige Einträge bleiben gleich.
- Runden der Volksschule werden auch gemerkt, aber dort nicht gezeigt.
