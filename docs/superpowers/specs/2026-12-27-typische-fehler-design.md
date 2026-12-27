# Typische Fehler erkennen – Entwurf

Stand: 27.12.2026. Von mir vorgeschlagen, Nutzer: „mach weiter“. Nur Kinder in der Mittelschule.

## Ablauf
- Passt eine falsche Antwort genau zu einem typischen Fehler, steht dazu ein kurzer Satz da: „2/5 kommt heraus, wenn man auch die Nenner addiert.“
- Der Satz beschreibt die Zahl („Das ist der Umfang.“), nicht das Kind. So stimmt er auch, wenn das Kind anders gerechnet hat.
- Davor steht die eigene Antwort („Zu 10/14: …“), sonst klingt es nach der richtigen Lösung.
- Passt nichts, bleibt alles wie bisher. Lieber kein Hinweis als ein falscher.

## Wo
- Übungsrunde: statt „Die Aufgabe kommt nochmal.“, darunter wie bisher der Rechenweg.
- Abenteuer: beim ersten Fehler statt des Tipps. Verrät der Satz die Lösung, kommt der normale Tipp.
- Duell: eine zweite Zeile unter der Lösung.

## Technik
- `Slips.kt` liest die Zahlen aus Frage und Bild. `SchoolTasks.kt` bleibt gleich, gemerkte Aufgaben ändern sich nicht.
- Es wird nichts gespeichert.

## Nicht dabei
Normale und Parallele, Ablesen am Bild, einige Textaufgaben und alle Themen der Volksschule außer Brüchen.
