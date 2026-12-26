# Duell für zwei Kinder – Entwurf

Stand: 26.12.2026. Vom Nutzer gewünscht („Ja, beides bauen“: gegeneinander und zusammen).

## Ablauf
1. Startbildschirm „Wer übt heute?“ → „Duell“ (ab zwei Kindern)
2. Gegeneinander oder zusammen, zwei Kinder, für jedes ein Thema aus seiner Klasse (oder früheren) oder „Gemischt“
3. Abwechselnd je 5 Aufgaben; vor jeder steht „Gib das Handy an …“
4. Ende: Sieger, Unentschieden oder gemeinsames Ergebnis (Ziel: 8 von 10)

## Entscheidungen
- Jedes Kind rechnet in Stufen, in denen es schon einen Stern hat, sonst in der leichtesten. „Gemischt“ nimmt Themen, die es schon geübt hat.
- Ein Versuch pro Aufgabe. Keine Uhr.
- Beide Kinder bekommen gleich viel: eine Runde fürs Tagesziel, die üblichen Münzen (Volksschule), je eine Murmel fürs Familien-Glas.
- Siege werden nicht gespeichert, es gibt keine Rangliste.
- Falsche Aufgaben landen bei dem Kind, das sie gelöst hat, unter „Schwierige Aufgaben“ bzw. bei den Monstern.
- Ein abgebrochenes Duell gibt nichts, nimmt aber auch nichts weg.

## Technik
`Duel.kt` (Regeln), `DuelActivity.kt`. `Progress` kann jetzt den Stand eines bestimmten Kindes öffnen. Keine neuen Einträge.
