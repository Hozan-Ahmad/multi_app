# Monster zähmen (Volksschule) – Entwurf

Stand: 26.12.2026. Vom Nutzer gewünscht („weiter mit Monster zähmen“).

## Worum es geht
Schwierige Aufgaben fühlen sich wie Versagen an. Hier werden sie zu Monstern, die man zähmen will. Üben, was schwerfällt, wird so zum Sammeln.

## Regeln
- Jede gemerkte schwierige Aufgabe ist ein wildes Monster. Aus der Aufgabe folgt immer dieselbe von 10 Arten.
- Beim ersten Versuch richtig: 1 Herz, höchstens eines pro Runde und Monster. Bei 3 Herzen ist es zahm und kommt in die Sammlung.
- Ein Fehler nimmt nie ein Herz weg.
- Eine Runde hat 10 Aufgaben: zuerst die Monster mit den meisten Herzen, der Rest sind normale Aufgaben ohne Herz. So kommt dieselbe Aufgabe nicht dreimal hintereinander.
- Keine Extra-Münzen fürs Zähmen, sonst lohnen sich absichtliche Fehler.

## Wo
- Start: „Meine Monster“ (sobald es eines gibt), dort Themen mit wilden Monstern und die Sammlung
- Im Thema: „Monster zähmen“ statt „Schwierige Aufgaben“
- Mittelschule: alles bleibt wie bisher

## Technik
`Monsters.kt` (Regeln), `MonstersActivity`, Einträge `monster_herz_<Aufgabe>` und `monster_<Art>`. Die Liste `hard` bleibt die Quelle, darum werden bisherige schwierige Aufgaben von selbst zu Monstern.
