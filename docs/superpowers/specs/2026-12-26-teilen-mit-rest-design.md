# Teilen mit Rest (3. Klasse Volksschule) – Entwurf

Stand: 26.12.2026. Thema selbst gewählt; der Nutzer hat selbstständiges Arbeiten bis „Stop“ erlaubt.

## Worum es geht
Beim Dividieren in der App geht bisher jede Aufgabe auf. In der 3. Klasse bleibt oft etwas übrig. Merksatz: Der Rest ist
immer kleiner als die Zahl, durch die man teilt.

## Stufen
| Stufe | Beispiel | Antwort |
|---|---|---|
| 1. Mit Bild | 14 Äpfel für 4 Kinder: Wie viele bleiben übrig? | Zahl (Auswahl) |
| 2. Wie oft passt es? | Wie oft passt die 4 in die 14? | Zahl |
| 3. Der Rest | 14 : 4 = 3 Rest ? | Zahl |
| 4. Ganze Aufgabe | 14 : 4 | 3 Rest 2 (Auswahl) |
| 5. Probe | ? : 4 = 3 Rest 2 | Zahl |
| 6. Textaufgaben | Wie viele Boote brauchen 14 Kinder? | Zahl |

Stufe 1 hat drei Zahlen zum Antippen, sonst wäre das Abenteuer mit Bild und Tastatur zu hoch. Teiler 2 bis 10. Rest 0 kommt nur in Stufe 3 vor. Schreibweise „3 Rest 2“, weil sie jedes Kind versteht.

## Erklärung
1. Etwas bleibt übrig 2. Die Reihe hilft 3. Der Rest ist immer kleiner, mit Probe 4. Merke, danach „Probier selbst“.

## Abenteuer
Welt Jahrmarkt, Ziel und Sticker Riesenrad.

## Technik
- `Op.REMAINDER` am Ende der Liste, Sterne unter `stars_rest_`, feste Zahl 19 für die Aufgaben. Nicht mehr ändern.
- Neues Bild `Picture.Shared`: Kästchen mit gleich vielen Punkten, daneben der Rest in Pink.
- Kein Memory für dieses Thema. Alle bisherigen Einträge bleiben gleich.
