# Schularbeit-Trainer (Mittelschule) – Entwurf

Stand: 26.12.2026. Vom Nutzer gewünscht: Motivation für Volksschule und Mittelschule trennen, mit dem Trainer beginnen.

## Worum es geht
Jugendliche üben eher für ein echtes Ziel als für Sticker. Sie geben Datum und Themen der nächsten Schularbeit ein.
Die App zeigt, was heute dran ist und wie weit sie sind.

## Was man sieht
- Startseite (nur Mittelschule): Karte „Schularbeit“ mit Tagen bis dahin und Bereitschaft.
- Einrichten: Datum wählen, Themen antippen (eigene Klasse zuerst, dann frühere Klassen der Mittelschule).
- Plan: Tage, Bereitschaft in Prozent mit einem Satz, was die Zahl bedeutet, „Heute“ mit Stufen zum Antippen, Stand je Thema.

## Regeln
- **Wert einer Stufe:** bestes Ergebnis beim ersten Versuch seit dem Anlegen. Alte Sterne zählen als kleiner Vorsprung: 15, 30 oder 50 %.
- **Bereitschaft:** Durchschnitt über alle Stufen der gewählten Themen.
- **Offen** ist eine Stufe unter 80 %.
- **Heute:** offene und heute geübte Stufen durch die Tage bis zur Schularbeit, höchstens 4 am Tag. Zuerst die schwächsten, dann die leichteren Stufen.
- Der Plan wird immer neu berechnet. Verpasste Tage verteilen sich ohne Vorwurf. Eine fertige Runde macht die Liste von heute nie länger.
- Ist nichts mehr offen, gibt es eine Stufe zum Wiederholen am Tag.
- Geht sich nicht alles aus, sagt die App das ehrlich.
- Am Tag selbst gibt es keinen Plan, nur „Viel Erfolg!“. Danach kann man eine neue Schularbeit anlegen.

## Technik
- `Exam.kt`: Regeln ohne Android, mit Tests. `ExamActivity.kt`: Bildschirm.
- Neue Einträge `exam_day`, `exam_topics`, `exam_best_…`, `exam_last_…` in der Datei des Kindes. Bisherige Einträge bleiben gleich.
- Jede fertige Runde einer Stufe zählt, auch aus dem normalen Menü.

## Nicht dabei
Mehrere Schularbeiten gleichzeitig, gemischte Probe-Schularbeit, Benachrichtigungen, Themen der Volksschule.
Das ruhigere Aussehen für die Mittelschule folgt als eigene kleine Änderung.
