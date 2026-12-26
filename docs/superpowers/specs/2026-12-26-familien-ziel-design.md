# Familien-Ziel – Entwurf

Stand: 26.12.2026. Vom Nutzer gewünscht.

## Worum es geht
Alle Kinder auf diesem Handy füllen zusammen ein Glas mit Murmeln. Ist es voll, gibt es eine echte Belohnung, die die Eltern eintragen.

## Regeln
- Jede fertige Runde (Übung, Abenteuer, Memory) bringt eine Murmel, egal welches Kind übt und wie viele Fehler dabei waren.
- Ein Glas hat 20, 40 oder 60 Murmeln.
- Kein Vergleich: Die App zeigt nie, wer wie viele Murmeln gebracht hat. Die Farben sind bunt gemischt.
- Ist das Glas voll, zählen weitere Murmeln schon fürs nächste. Nichts verfällt.
- „Belohnung bekommen“ leert das Glas. Danach trägt man die nächste Belohnung ein.
- Gilt für Volksschule und Mittelschule.

## Was man sieht
- „Wer übt heute?“: Karte „Familien-Ziel“ unter den Kindern.
- Startseite eines Kindes und Ergebnis nach einer Runde: Karte mit dem Stand, sobald ein Ziel eingetragen ist.
- Eigener Bildschirm: Glas, Belohnung, Ändern und Beenden.

## Technik
- `Family.kt`: Regeln ohne Android. `FamilyStore` liest und schreibt die neue Datei `family`. Die Dateien der Kinder bleiben gleich.
- Das Glas kommt aus `tools/zeichnungen.py`, die Murmeln zeichnet `JarView`.

## Nicht dabei
Verbindung zwischen mehreren Handys, Eltern-Code.
