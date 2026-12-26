# Schule spielen: das Kind prüft die Hausübung – Entwurf

Stand: 26.12.2026. Vom Nutzer gewünscht („Kind ist Lehrer“).

## Worum es geht
Wer etwas erklärt oder verbessert, lernt es selbst besser. Das Tier zeigt seine Hausübung, das Kind sucht die Fehler und verbessert sie.

## Regeln
- 8 Rechnungen, davon 3 bis 5 falsch. Wie viele, sagt die App vorher nicht.
- Zu jeder Rechnung: „Stimmt“ oder „Fehler“.
- Ist die Rechnung falsch, tippt das Kind immer das richtige Ergebnis ein, auch wenn es den Fehler übersehen hat. So bleibt nie ein falsches Ergebnis stehen.
- Die Fehler sind typisch und das Tier erklärt sie nachher: Nachbar in der Malreihe, plus statt mal, Übertrag vergessen, kleinere von größerer Ziffer abgezogen, um 1 verzählt.
- Kein Verlieren, keine Uhr. Ein Spiel zählt als eine Runde (Tagesziel, Münzen, Familien-Glas).

## Wo
Themen-Menü in der Volksschule, unter Abenteuer und Memory, für Plus und Minus (20, 100, 1000), Malnehmen und Teilen. In der Mittelschule erscheint es nicht.

## Technik
- `Homework.kt`: Regeln ohne Android. `HomeworkActivity.kt`: Bildschirm, zum Verbessern mit `TaskView`.
- Es wird nichts Neues gespeichert, nur die fertige Runde.
