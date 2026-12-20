# Mathe-Held für alle Klassen – Schritt 1: Klasse pro Kind und Erklärungen

Stand: 21.12.2026 · Branch `erklaeren-grundlage`

**Entwürfe zum Anschauen:** Claude-Design-Projekt „Mathe-Held: Entwürfe“ (https://claude.ai/artifact/8XHcsTWzoFiDDFkb7dKfLU), dritte Reihe. Gemeint sind dort `Thema.dc.html` (gelbe Karte „So geht's“), `ErklaerA.dc.html` (Erklär-Bildschirm, gewählt) und `ErklaerB.dc.html` (Vorlage für „Probier selbst“). Die Entwürfe zeigen Brüche als Beispiel. Aufbau, Farben und Abstände gelten genauso für Multiplizieren und Dividieren.

## Worum es geht

Die App soll künftig jedes Kind in der **Volksschule (1.–4. Klasse)** und der **Mittelschule (1.–4. Klasse)** begleiten. Sie soll nicht nur üben lassen, sondern neue Themen auch **erklären**.

Das ganze Vorhaben ist zu groß für einen Schritt. Es wird deshalb in Schritten gebaut. Jeder Schritt hat einen eigenen Pull Request, den die Familie am Handy ausprobiert.

**Dieses Dokument beschreibt nur Schritt 1, die Grundlage:**
1. Für jedes Kind wird eine **Klasse** eingestellt.
2. Das Menü zeigt die **Themen dieser Klasse**.
3. Es gibt einen **Erklär-Bildschirm** nach dem gewählten Entwurf A. Die beiden vorhandenen Themen, **Multiplizieren und Dividieren**, bekommen damit eine Erklärung.

Spätere Schritte (nicht hier): ein neues Thema pro Pull Request, zum Beispiel Plus/Minus bis 20 (VS 1), Zahlen bis 1000 (VS 3) oder Brüche (MS 2) mit eigener Tastatur. Erst diese späteren Schritte brauchen die Themen-Seite mit „Stufen“ und die Bruch-Tastatur aus den Entwürfen.

## Ziele

- Ein Kind öffnet sein Menü und sieht die Themen, die zu seiner Klasse passen.
- Bei jedem Thema kann das Kind über **„So geht's“** eine kurze Erklärung in 4 Schritten ansehen, bevor oder während es übt.
- Neue Themen lassen sich später hinzufügen, indem man nur Inhalt ergänzt (Titel, Klasse, Erklär-Schritte, Übungen). Die Bildschirme müssen dafür nicht neu gebaut werden.

## Nicht-Ziele (kommen später oder gar nicht)

- Keine neuen Rechenthemen in diesem Schritt.
- Keine neue Tastatur (Komma, Minus, Brüche).
- Kein Laden von Erklärungen aus dem Internet. Alles ist fest in der App gespeichert (**Weg 1**, vom Vater gewählt).
- Keine Videos, keine Vorlese-Stimme.

## Was auf keinen Fall passieren darf

- **Sterne und Fortschritt der Kinder gehen verloren.** Die Dateinamen `progress`, `progress_<id>` und `profiles` und die Namen der vorhandenen Einträge bleiben unverändert. Die Klasse kommt als **neuer, zusätzlicher Eintrag** dazu.
- `MainActivity` wird nicht umbenannt, und der Signierschlüssel wird nicht angefasst.
- Keine neuen Bibliotheken, keine Werbung, keine neuen Berechtigungen.
- Die Erklärung wird zur Textwand. Pro Schritt gibt es höchstens 2–3 kurze Sätze und immer ein Bild.

## Wege, die wir angeschaut haben

| Weg | Vorteil | Nachteil | Entscheidung |
|-----|---------|----------|--------------|
| **1. Erklärungen fest in der App** | geht ohne Internet, keine neue Berechtigung, einfach | neue Erklärung = App-Update (kommt automatisch über GitHub) | **gewählt** |
| 2. Erklärungen aus dem Internet laden | Änderungen ohne neue App | Kinder brauchen Internet, App wird komplizierter | verworfen |

Für das Aussehen der Erklärung gab es drei Entwürfe: A = Schritt für Schritt, B = alles auf einer Seite, C = der Held erklärt in Sprechblasen. **Gewählt ist A**, ergänzt um die kleine „Probier selbst“-Aufgabe aus B am Ende.

Zur Reihenfolge: Zuerst kommt die Grundlage mit Erklärungen für die vorhandenen Themen, dann ein neues Thema nach dem anderen. Diese Reihenfolge hat der Vater bestätigt.

## Wie es aussieht und sich verhält

### 1. Klasse einstellen

- **Neues Kind anlegen** (Startbildschirm): Der Dialog bekommt unter dem Namen und den Tieren eine Auswahl **„Klasse“**. Sie zeigt zwei Reihen mit je vier Knöpfen:
  - Volksschule: 1 · 2 · 3 · 4
  - Mittelschule: 1 · 2 · 3 · 4

  Vorausgewählt ist **2. Klasse Volksschule**.
- **Einstellungen**: Eine neue Zeile **„Klasse“** zeigt die aktuelle Klasse, zum Beispiel „2. Klasse Volksschule“. Antippen öffnet dieselbe Auswahl. Die Änderung gilt sofort.
- **Vorhandene Kinder** haben noch keine Klasse gespeichert. Für sie gilt automatisch **2. Klasse Volksschule**. Ihre Sterne bleiben unverändert.
- Gespeichert wird die Klasse in der Datei `profiles` unter dem neuen Eintrag `grade_<id>`, als Kurzform `VS1` … `VS4`, `MS1` … `MS4`. Beim Löschen eines Kindes wird auch dieser Eintrag entfernt.

### 2. Menü des Kindes

- Die Überschrift „Was möchtest du üben?“ bleibt.
- Darunter stehen zuerst die **Themen der eigenen Klasse**, als die großen farbigen Karten wie bisher.
- Danach kommt ein Abschnitt **„Wiederholen“** mit den Themen früherer Klassen, in derselben Kartenform.
- Themen späterer Klassen werden nicht gezeigt.
- Wenn es für die eigene Klasse noch keine Themen gibt, steht dort eine gestrichelte Karte: **„Themen für die 1. Klasse Volksschule kommen bald“**.
- Die gestrichelte Karte „Weitere Übungen kommen bald“ am Ende bleibt.

Nach Schritt 1 gibt es nur zwei Themen, beide in der **2. Klasse Volksschule**: Multiplizieren und Dividieren. Damit sieht das Menü so aus:

- **2. Klasse VS:** wie heute (Multiplizieren, Dividieren).
- **3. und 4. Klasse VS und alle Klassen der MS:** „Themen … kommen bald“, darunter „Wiederholen“ mit Multiplizieren und Dividieren.
- **1. Klasse VS:** nur „Themen für die 1. Klasse Volksschule kommen bald“.

### 3. „So geht's“ auf der Seite eines Themas

- Auf der vorhandenen Seite von Multiplizieren bzw. Dividieren kommt direkt unter die Überschrift eine **gelbe Karte „So geht's“**. Sie hat das Glühbirnen-Symbol und den Untertitel „Erklärung in 4 kurzen Schritten“, wie im Entwurf „Thema“.
- Alles andere auf dieser Seite (Reihen, Alles gemischt, Schwierige Aufgaben, Tafel) bleibt gleich.

### 4. Der Erklär-Bildschirm (Entwurf A)

- **Oben:** ein X zum Schließen, vier Fortschritts-Striche (bereits gesehene Schritte sind in der Farbe des Themas) und „1 von 4“.
- **In der Mitte:** eine weiße Karte mit Titel, **Bild**, **Rechnung** und **höchstens 2–3 kurzen Sätzen**. Wichtige Wörter sind fett.
- **Farbregel in Rechnungen:** Zahlen, die zu angemalten Teilen im Bild gehören, haben die Farbe dieser Teile (blau bzw. pink). Alles andere ist dunkel. Bei Brüchen später heißt das: **Zähler farbig, Nenner dunkel**. Welche Zahlen genau farbig sind, steht unten bei jedem Schritt: Sie sind dort **fett und mit (farbig) markiert**. Rechnungen werden deshalb im Code so gespeichert, dass einzelne Zahlen eine Farbe bekommen können, nicht als einfacher Text. *(Entscheidung des Bauenden, vom Vater noch zu prüfen.)*
- **Schritt 4** ist immer die gelbe **„Merke!“-Karte** mit dem Mathe-Held und 2–3 Regeln.
- **Danach** folgt als fünfte Seite die Karte **„Probier selbst“**: eine Aufgabe mit drei Antwort-Knöpfen.
  - Richtige Antwort: grüne Meldung „Richtig! …“.
  - Falsche Antwort: orange Meldung „Fast! …“ mit dem Lösungsweg. Das Kind darf noch einmal wählen.
  - Oben sind dann alle vier Striche gefüllt, und statt „x von 4“ steht „Probier selbst“.
- **Unten:** „Zurück“ und „Weiter“. Nur auf der Seite „Probier selbst“ steht statt „Weiter“ der grüne Knopf **„Jetzt üben!“**. Er ist immer antippbar, auch ohne richtige Antwort, damit kein Kind hängen bleibt. Er führt zurück auf die Seite des Themas, wo das Kind eine Reihe oder „Alles gemischt“ wählt. *(Entscheidung des Bauenden.)*
- „Zurück“ von „Probier selbst“ und wieder „Weiter“ lässt die gewählte Antwort stehen. Erst beim neuen Öffnen der Erklärung ist sie wieder leer.
- Die Erklärung bringt **keine Sterne** und zählt nicht zum Tagesziel. Sie lässt sich jederzeit wieder öffnen.
- Die Bilder werden in der App gezeichnet (Punkte, Äpfel, Balken). Es gibt keine Fotos und keine neuen Bibliotheken.

### 5. Inhalt der Erklärungen

**Multiplizieren**

1. **Mal heißt: gleich viel, mehrmals.** Bild: 3 Reihen mit je 4 blauen Punkten. Rechnung: 3 × **4 (farbig)** = **4 (farbig)** + **4 (farbig)** + **4 (farbig)** = 12. Jede blaue 4 steht für eine Reihe Punkte. Text: „3 × 4 heißt: 3-mal die 4. Zähl alle Punkte – es sind 12.“
2. **Tauschen erlaubt.** Bild: dieselben 12 Punkte, einmal als 3 Reihen zu 4 und einmal als 4 Reihen zu 3. Rechnung: 3 × 4 = 4 × 3 = 12, alles dunkel (hier geht es um das Tauschen, nicht um einzelne Punkte). Text: „Du darfst die Zahlen tauschen. Das Ergebnis bleibt gleich. Nimm die Aufgabe, die du leichter findest.“
3. **Tricks.** Kein großes Bild, dafür drei kleine Zeilen:
   - „Mal 10: eine 0 anhängen – 7 × 10 = 70“
   - „Mal 5: die Hälfte von mal 10 – 7 × 5 = 35“
   - „Mal 9: mal 10, dann einmal weniger – 7 × 9 = 70 − 7 = 63“
4. **Merke!**
   - Mal heißt: gleich viel, mehrmals.
   - Tauschen ist erlaubt.
   - Mal 10 → 0 anhängen.

Probier selbst: **4 × 5 = ?** Antworten 9 · **20** · 45.
- Bei falscher Antwort: „Fast! 4 × 5 heißt 5 + 5 + 5 + 5 = 20.“

**Dividieren**

1. **Teilen heißt: gerecht verteilen.** Bild: 12 Äpfel, verteilt auf 3 Teller mit je 4 Äpfeln. Rechnung: 12 : 3 = **4 (farbig)**. Die pinke 4 sind die Äpfel auf einem Teller, den das Bild hervorhebt. Text: „12 Äpfel für 3 Kinder. Jedes Kind bekommt gleich viele: 4.“
2. **Die Mal-Aufgabe hilft.** Bild: dieselben 3 Teller zu 4. Rechnung: 12 : 3 = **4 (farbig)**, weil 3 × **4 (farbig)** = 12. Text: „Frag dich: Wie oft passt die 3 in die 12? Die Einmaleins-Reihe verrät es dir.“
3. **Tricks.** Drei kleine Zeilen:
   - „Durch 10: die 0 wegnehmen – 70 : 10 = 7“
   - „Durch 2: die Hälfte – 16 : 2 = 8“
   - „Durch 1: die Zahl bleibt – 9 : 1 = 9“
4. **Merke!**
   - Teilen heißt gerecht verteilen.
   - Rechne mit der Mal-Aufgabe zurück.
   - Durch 10 → 0 wegnehmen.

Probier selbst: **20 : 4 = ?** Antworten **5** · 16 · 80.
- Bei falscher Antwort: „Fast! Frag dich: 4 × ? = 20. Es ist 5.“

Farben: Multiplizieren in Blau, Dividieren in Pink, wie überall in der App.

## Aufbau für spätere Themen

Damit neue Themen nur „Inhalt dazuschreiben“ bedeuten, gibt es im Code eine feste Liste der Themen. Jedes Thema hat:

- einen Titel,
- die Klasse, in die es gehört,
- seine Farbe,
- seine Erklärung (4 Schritte, Probier-Aufgabe),
- den Bildschirm, auf dem geübt wird. Für Multiplizieren und Dividieren ist das die vorhandene Seite.

Die Klassen sind eine feste Liste in der Reihenfolge VS1 … VS4, MS1 … MS4. Daraus ergibt sich, was „frühere Klasse“ heißt.

## Prüfung

- Automatische Tests (`./gradlew test`) prüfen:
  - Wer keine Klasse gespeichert hat, gilt als VS2.
  - Die Klasse wird gespeichert und gelesen, und beim Löschen wird sie entfernt.
  - Welche Themen in „eigene Klasse“ und welche in „Wiederholen“ landen, für alle 8 Klassen.
  - Jede Erklärung hat genau 4 Schritte, und die richtige Antwort ist unter den drei Antworten der Probier-Aufgabe.
  - Alle bisherigen Tests laufen weiter.
- Am Handy (mit einem Probe-Kind, das danach wieder gelöscht wird):
  - Klasse beim Anlegen wählen und in den Einstellungen ändern.
  - Das Menü in VS1, VS2 und MS2 ansehen.
  - Die Erklärungen für Multiplizieren und Dividieren ganz durchtippen, mit einer falschen und einer richtigen Probier-Antwort.
  - Prüfen, dass die echten Kinder ihre Sterne behalten haben und in der 2. Klasse VS stehen.

## Dem Bauenden überlassen

- Wie die Bilder genau gezeichnet werden (eigene Zeichenfläche im Code oder einfache Formen), solange sie ohne neue Bibliothek auskommen und zum bisherigen Stil passen.
- Wie der Code für Themen und Klassen genau heißt und aufgeteilt ist.
- Kleine Abstände und Schriftgrößen, passend zu den bisherigen Bildschirmen.

## Entscheidungen nach der Prüfung (vom Bauenden getroffen)

- **Tests für die Klasse ohne neue Bibliothek:** Robolectric oder Ähnliches wird nicht hinzugefügt, auch nicht nur für Tests. Die Regeln für die Klasse (Kurzform lesen und schreiben, Standard VS2, Name des Eintrags `grade_<id>`, eigene Klasse oder „Wiederholen“) kommen in reine Kotlin-Funktionen ohne Android, so wie heute `ProfileRules`, und werden dort getestet. `Profiles` ruft diese Funktionen nur auf. Der Teil von `Profiles`, der die Sterne betrifft (`progressFile`), bleibt unverändert.
- **Farbige Zahlen und „Probier selbst“:** siehe Abschnitt 4 und 5.
