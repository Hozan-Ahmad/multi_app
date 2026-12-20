# Einmaleins-Held 🦸

Eine einfache Android-App, mit der Kinder (z. B. in der 5. Klasse) das kleine Einmaleins üben.

## Was die App kann

- **Reihen anschauen (1er bis 10er):** jede Reihe mit einem Merk-Tipp (z. B. „Mal 9 ist mal 10 minus einmal“).
  Die Ergebnisse lassen sich verstecken – dann tippt man auf eine Zeile, um sich selbst abzufragen.
- **Üben:** 10 Aufgaben pro Reihe in zufälliger Reihenfolge (auch vertauscht, z. B. 7 × 3 und 3 × 7),
  Eingabe über eine große Zahlen-Tastatur.
- **🔔 Ton bei richtigen Antworten:** ein kurzes Glöckchen; auf der Startseite mit „🔊 Ton ist an“ ein- und ausschaltbar.
- **💡 Tipp-Knopf:** erklärt den Rechenweg, z. B. `3 × 8 = 8 + 8 + 8` oder `7 × 6 = 5 × 6 + 2 × 6`.
- **Fehler werden wiederholt:** Eine falsche Aufgabe kommt drei Fragen später nochmal, bis sie sitzt.
- **Sterne:** 3 Sterne ohne Fehler, 2 Sterne bei höchstens 2 Fehlern. Die besten Sterne pro Reihe werden gespeichert.
- **🎲 Alles gemischt:** 15 zufällige Aufgaben aus dem ganzen Einmaleins.
- **🔁 Schwierige Aufgaben:** Alle Aufgaben, die einmal falsch waren, werden gesammelt und können gezielt geübt werden.
  Wird eine davon ohne Fehler gelöst, verschwindet sie aus der Liste.

Die App braucht kein Internet, keine Werbung, keine Berechtigungen.

## App auf das Handy bringen

1. Auf GitHub im Reiter **Actions** den neuesten Lauf von „APK bauen“ öffnen.
2. Unten bei **Artifacts** `Einmaleins-Held-APK` herunterladen und entpacken.
3. Die Datei `app-debug.apk` aufs Android-Handy kopieren und öffnen
   (beim ersten Mal „Installation aus unbekannten Quellen“ erlauben).

## Selbst bauen

Mit Android Studio den Ordner öffnen und auf ▶ drücken, oder im Terminal:

```
./gradlew assembleDebug
```
