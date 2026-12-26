# Schatzkarte der Woche

Stand: 26.12.2026. Vom Nutzer gewünscht („weiter mit der Schatzkarte der Woche“). Nur Volksschule.

## Ziel
Kinder sollen an mehreren Tagen kurz üben statt einmal lang. Wer übt, kommt auf einer Karte weiter; nichts geht verloren.

## Regeln
- Jede Woche (ab Montag) gibt es eine neue Karte mit 5 Feldern: Palmeninsel, Vulkaninsel, Schneeinsel im Wechsel.
- Jeder Tag mit mindestens einer fertigen Runde ist ein Feld. Weitere Runden am selben Tag zählen nicht.
- Verpasste Tage kosten nichts: Es zählt die Zahl der Tage, nicht die Reihenfolge. 5 von 7 Tagen reichen.
- Feld 3: kleiner Fund, 10 Münzen. Feld 5: Schatztruhe, 25 Münzen. Beides kommt von selbst dazu, sobald die Runde fertig ist.
- Geht sich der Schatz nicht mehr aus, steht das nächste erreichbare Ziel da oder „Am Montag kommt eine neue Karte“.

## Umsetzung
- `TreasureMap.kt`: reine Regeln aus dem `WeekLog`, kein neuer gespeicherter Eintrag. Die Belohnung ergibt sich aus der ersten Runde des Tages.
- `Progress.roundFinished()` gibt die Münzen im selben Schritt dazu.
- Karte im Hauptmenü, `TreasureActivity` mit der großen Karte (`TreasureView`), nach der ersten Runde des Tages eine Karte im Ergebnis, im Duell eine Textzeile.

## Verworfen
- Ein Feld pro Wochentag: verpasste Tage wären Lücken und wirken wie eine Strafe.
- Truhe zum Antippen: Wer es bis Montag vergisst, verliert den Schatz.
