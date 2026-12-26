# Zahlen vergleichen (1. Klasse Volksschule) – Entwurf

Stand: 26.12.2026. Vom Nutzer im Gespräch bestätigt.

## Worum es geht
Die 1. Klasse hatte erst ein Thema. Kinder verwechseln oft < und >. Merksatz: Das Krokodil macht das Maul immer zur
größeren Zahl auf.

## Stufen
| Stufe | Beispiel | Antwort |
|---|---|---|
| 1. Wo sind mehr? | zwei Gruppen mit 1 bis 10 Punkten | Links, Gleich viele, Rechts |
| 2. Bis 10 | 4 ? 7 | <, =, > |
| 3. Bis 20 | 17 ? 12 (mindestens eine Zahl über 10) | <, =, > |
| 4. Kleinste und größte Zahl | drei verschiedene Zahlen bis 20 | Zahl antippen |
| 5. Nachbarzahlen | zwischen 13 und 15, gleich vor 12, gleich nach 9 | Zahl eintippen |
| 6. Erst rechnen | 5 + 3 ? 7 (Zahlen bis 10) | <, =, > |

Stufe 1 kommt ohne Zeichen aus. „=“ und „Gleich viele“ kommen vor, aber seltener.

## Erklärung
1. Mehr, weniger oder gleich viele (Punkte) 2. Das Krokodil frisst die größere Zahl 3. Über 10: zuerst auf den Zehner
schauen 4. Merke, danach „Probier selbst“.

## Abenteuer
Welt Dschungel, Ziel und Sticker Krokodil. Die Bilder zeigt der Bauende zuerst dem Nutzer, erst danach kommen sie in die App.
Ohne Welt zeigt die App für das Thema nur keine Abenteuer-Karte.

## Nicht dabei
Kein Memory (die Antwort „<“ passt zu vielen Karten).

## Technik
- `Op.COMPARE` am Ende der Liste, Sterne unter `stars_comp_`, feste Zahl 17 für die Aufgaben. Nicht mehr ändern.
- Neues Bild `Picture.TwoGroups`: zwei Punktgruppen in Fünferreihen, auf Wunsch mit Krokodilmaul dazwischen.
- Alle bisherigen Einträge bleiben gleich.
