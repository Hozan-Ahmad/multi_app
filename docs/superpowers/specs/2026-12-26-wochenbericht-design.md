# Wochenbericht für Eltern – Entwurf

Stand: 26.12.2026. Vom Nutzer gewünscht („weiter mit dem Wochenbericht für Eltern“).

## Ablauf
Startbildschirm → „Wochenbericht“ → Kind wählen, „Diese Woche“ oder „Letzte Woche“ (Montag bis Sonntag):
1. An welchen Tagen geübt wurde, dazu Runden, Aufgaben und wie viele gleich richtig waren
2. Klappt gut / Wird gerade geübt / Braucht noch Hilfe, nach Themen
3. Ein Tipp für die Eltern

## Entscheidungen
- Immer nur ein Kind auf einmal, kein Vergleich zwischen Geschwistern. Die Texte sind so, dass auch das Kind sie lesen darf.
- Gezählt wird nur die erste Antwort auf eine Aufgabe, bei Übungsrunden, Abenteuer und Duell. Auch abgebrochene Runden zählen mit ihren Aufgaben.
- „Schule spielen“ und Memory zählen als Runde, nicht als Aufgabe: Dort wird geschätzt oder gemerkt, nicht nur gerechnet.
- Klappt gut: ab 85 % gleich richtig. Braucht Hilfe: unter 65 %. Unter 8 Aufgaben gibt es kein Urteil.
- Bisher wurde nichts nach Tagen gespeichert. Der Bericht zählt deshalb erst ab dem Update und sagt das auch.
- Keine Übungszeit in Minuten, denn die App misst sie nicht zuverlässig.

## Technik
`Week.kt` (Regeln), `WeekActivity.kt`. Neuer Eintrag `woche_tage` in der Datei des Kindes, mit den Tagen dieser und der letzten Woche.
