# Fehler verstehen – Entwurf

Stand: 26.12.2026. Vom Nutzer gewünscht („weiter mit Fehler verstehen“). Nur Mittelschule.

## Ablauf
- Nach einer falschen Antwort in einer Übungsrunde steht oben nur „Fast! Richtig ist: 9.“, darunter die Karte „So geht es“ mit 2 bis 4 Schritten.
- Jeder Schritt ist eine Zeile mit Zwischenergebnis, am Ende steht die Lösung. Bei Gleichungen kommt zuletzt die Probe.
- Kein extra Knopf: Die Karte ist sofort da.

## Entscheidungen
- Es entscheidet die Klasse des Kindes, nicht das Thema. Volksschul-Themen haben keine Schritte und bleiben, wie sie sind.
- Keine Schritte, wo man nur abliest oder eine Regel kennt (Normale und Parallele, Winkel 1–3, Negative Zahlen 1–2, Prozent 1, Potenzen 2).
- Das Duell bleibt kurz: Dort steht weiter nur die Lösung.
- Die App rät nicht, welchen Fehler das Kind gemacht hat.

## Technik
- `Draft.by(…)` in `SchoolTasks.kt` hängt die Schritte dort an, wo die Zahlen entstehen. Dort nie `Random` benutzen: Gemerkte Aufgaben werden aus ihrer Nummer neu gebaut.
- `StepsTest` rechnet jede Gleichung in den Schritten nach.
