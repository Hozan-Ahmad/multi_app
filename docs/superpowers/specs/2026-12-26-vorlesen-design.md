# Aufgaben vorlesen – Entwurf

Stand: 26.12.2026. Vom Nutzer gewünscht („weiter mit Aufgaben vorlesen“). Nur Volksschule.

## Ablauf
- Neben „Tipp“ steht ein Lautsprecher. Er liest die Aufgabe vor, dazu die Antworten zum Antippen.
- Steht ein Tipp da, kommt zuerst der Tipp, dann noch einmal die Aufgabe. Nach einer falschen Antwort liest er die Lösung.
- In den Einstellungen: „Jede Aufgabe vorlesen“ (am Anfang aus), dann geht es von selbst.

## Entscheidungen
- Die Sprachausgabe des Handys (`TextToSpeech`): keine neue Bibliothek, keine neue Berechtigung. Fehlt die deutsche Stimme, steht das kurz da.
- Vorgelesen wird Sprache, keine Zeichen: „3 × 4“ wird „Wie viel ist 3 mal 4?“, „9 m = ? cm“ wird „9 Meter sind wie viele Zentimeter?“.
- Die Lösung wird nie verraten: Römische Zahlen werden buchstabiert, Zeichnungen nicht beschrieben.
- Der Knopf geht auch, wenn der Ton in der App aus ist. Von selbst liest die App dann nicht.

## Technik
`Speech.kt`: Regeln (`Speech`) und Stimme (`Reader`). Neuer Eintrag `vorlesen_auto`.
