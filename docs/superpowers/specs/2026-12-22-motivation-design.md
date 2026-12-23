# Motivation: Tier anziehen und „Das hast du geschafft“

Stand: 22.12.2026 · freigegeben am 22.12.2026

## Worum es geht

Kinder sollen gern weiterüben, weil sie sehen, dass sich das Üben lohnt. Heute werden Sterne nur gezählt, und eine
Runde mit vielen Fehlern sieht nach wenig aus. Neu sind deshalb:

1. **Tier anziehen:** Sterne schalten Kleidung und ein Zuhause für das eigene Tier frei. Das Kind sucht selbst aus.
2. **„Das hast du geschafft“:** Nach der Runde steht dort, was wirklich besser geworden ist.

## Was auf keinen Fall passieren darf

- Sterne oder Fortschritt gehen verloren. Alle vorhandenen Einträge behalten Namen und Bedeutung.
- Ein freigeschaltetes Teil verschwindet wieder.
- Die App verspricht ein Teil, das das Kind mit seinen Themen gar nicht erreichen kann.
- Die App lobt etwas, das nicht stimmt.

## Nicht dabei

Serie mit Pausentag, Familienziel, Ranglisten, Zeitdruck, Zufallsbelohnungen, Käufe, neue Bibliotheken oder
Berechtigungen, nachträgliches Wechseln des Tieres.

## Wege

| Weg | Vorteil | Nachteil | Entscheidung |
|---|---|---|---|
| **1. Freischalten ab einer Sternen-Summe** | alte Sterne zählen sofort, nichts geht verloren | Reihenfolge der Teile ist fest | **gewählt** |
| 2. Mit Sternen bezahlen | Kind entscheidet, was es zuerst bekommt | Sterne werden weniger; falsche Käufe ärgern | verworfen |
| 3. Neue Münzen für jede Runde | auch Wiederholen bringt etwas | leichte Runden würden zum Münzensammeln wiederholt | verworfen |

## 1. Tier anziehen

### Teile

Es zählt die Summe der Sterne aus allen Themen, auch aus denen anderer Klassen. Sie kann nie sinken.

| Ab Sternen | Teil | Platz |
|---|---|---|
| 2 | Brille | Augen |
| 5 | Partyhut | Kopf |
| 8 | Blumenwiese | Zuhause |
| 10 | Roter Umhang | Umhang |
| 25 | Sonnenbrille | Augen |
| 45 | Krone | Kopf |
| 70 | Weltraum | Zuhause |
| 100 | Sternen-Umhang | Umhang |

**Grund für die kleinen Schritte am Anfang:** Pro Reihe oder Stufe gibt es höchstens 3 Sterne. So viele sind je Klasse
insgesamt möglich (eigene Themen und Wiederholen):

| VS 1 | VS 2 | VS 3 | VS 4 | MS 1 | ab MS 2 |
|---|---|---|---|---|---|
| 12 | 126 | 150 | 165 | 216 | 234 |

In der 1. Klasse sind also vier Teile möglich, eines für jeden Platz. Ab der 2. Klasse sind alle acht erreichbar.

### Kleiderschrank (neuer Bildschirm)

- Öffnet sich durch Tippen auf das Tier im Hauptmenü oder über „Anziehen“ nach einer Runde.
- Oben steht das große Tier, darunter alle Teile. Tippen zieht an, nochmal Tippen zieht aus.
- Pro Platz trägt das Tier höchstens ein Teil. Verschiedene Plätze sind frei kombinierbar.
- Gesperrte Teile sind blass und zeigen, ab wie vielen Sternen es sie gibt. Antippen sagt, wie viele noch fehlen.
  Nicht erreichbare Teile zeigen stattdessen „Kommt später“.
- Jede Änderung ist sofort gespeichert.

### Wo man es sieht

Angezogen erscheint das Tier im Hauptmenü, bei „Wer übt heute?“ und in den Einstellungen. Beim Anlegen eines Kindes
bleiben die Tiere ohne Kleidung. Unter dem Namen im Hauptmenü steht „Zieh dein Tier an!“, solange etwas freigeschaltet
ist und das Tier nichts trägt.

## 2. Nach der Runde

### Karte „Das hast du geschafft“

Gezeigt wird nur der erste zutreffende Punkt:

1. **Aufgaben sitzen neu:** „Diese Aufgaben kannst du jetzt: 7 × 8, 6 × 9“. Es gilt dieselbe Regel wie beim Grün der
   Fortschritts-Tafel: dreimal hintereinander richtig und nicht mehr bei den schwierigen Aufgaben.
2. **Schwierige Aufgaben geschafft:** „2 schwierige Aufgaben geschafft!“ (nur in der Runde „Schwierige Aufgaben“)
3. **Mehr Sterne als bisher:** „Neuer Rekord: 2 Sterne!“ (nur, wenn es in dieser Reihe schon Sterne gab)
4. **Nach einem Fehler gelöst:** „3 Aufgaben hast du nach einem Fehler doch noch geschafft.“ Nur die Anzahl, weil die
   Aufgaben schon unter „Diese Aufgaben üben wir noch“ stehen.

Trifft nichts zu, fehlt die Karte. Bei Punkt 1 stehen höchstens 5 Aufgaben, danach „und 2 weitere“.

**Grenze:** Punkt 1 kommt vor allem bei Mal und Geteilt vor. Bei Plus und Minus wird aus sehr vielen Aufgaben gelost,
und für Themen wie Uhrzeit oder Brüche gibt es keine Tafel. Dort greifen die Punkte 2 bis 4.

### Karte „Nächstes Teil“

- Neues Teil: Bild, „Neu: Partyhut!“ und Knopf „Anziehen“. Mehrere neue Teile stehen zusammen auf der Karte.
- Sonst: „Noch 3 Sterne bis zur Krone“ mit Balken.
- Nächstes Teil mit den Themen der Klasse nicht erreichbar: „Du hast alles geholt, was es gerade gibt!“
- Alle acht Teile: „Dein Kleiderschrank ist voll!“

Nur Reihen und Stufen bringen Sterne. „Alles gemischt“, „Schwierige Aufgaben“ und bereits volle Reihen ändern die Summe
nicht. Ein neues Teil erscheint deshalb nur, wenn die Summe in dieser Runde wirklich gestiegen ist. Bei echtem Zuwachs
steht zusätzlich „+2 neue Sterne“.

Beim ersten Start nach dem Update können schon Teile frei sein. Dann weist nur das Hauptmenü darauf hin.

## Technik

- **Regeln** (`Outfits.kt`, ohne Android, testbar): Teile mit fester Text-ID, Platz und Schwelle; freigeschaltet,
  neu freigeschaltet, nächstes erreichbares Teil. „Freigeschaltet“ wird aus der Summe berechnet und nicht gespeichert.
- **Erreichbar:** aktuelle Summe plus die noch offenen Sterne der Themen aus `Topics.forGrade`.
- **Speichern:** neuer Eintrag `outfit_<id>` in `profiles` (Liste der IDs), Feld in `Profile` mit leerem Standardwert,
  Entfernen in `Profiles.delete`. Er liegt dort, weil „Wer übt heute?“ alle Kinder zeigt. Unbekannte IDs werden ignoriert.
- **Vergleich vor und nach der Runde:** Stand in `startRound()` merken, weil `check()` jede Antwort sofort speichert.
  Den neuen Stand erst nach `addHard`, `removeHard` und `saveStars` lesen. Verglichen wird `mastery` samt schwieriger
  Aufgaben. Die Auswahl des Textes ist eine eigene Funktion ohne Android.
- **Bilder** aus `tools/zeichnungen.py`. Reihenfolge: Zuhause, Umhang, Tier, Brille, Hut. Das Tier füllt drei Viertel des
  Kreises, darum haben Hut und Umhang außen Platz; das Zuhause wird rund zugeschnitten.
- **Ankerpunkte je Tier** für Augen, Kopf und Umhang, auch für das Ersatzbild. Sonderfälle: Hut zwischen Hasenohren und
  Froschaugen, Hut neben dem Horn des Einhorns, Brille für das eine Auge des Delfins.
- **Bedienhilfe:** Vorlesetexte für Tier, Teile, „angezogen“ und „gesperrt“.

## Prüfen

1. Zuerst die Zeichnungen: ein Übersichtsbild mit allen Tieren und allen Teilen. Es wird gemeinsam angeschaut, bevor die
   Bildschirme gebaut werden.
2. Tests: Schwellen und Grenzen, 12 Sterne in VS 1, erreichbar und nicht erreichbar, mehrere Teile auf einmal, ein Teil pro
   Platz, unbekannte IDs, Reihenfolge der vier Punkte, kein Zuwachs bei gemischten Runden.
3. Auf dem Handy als Update über die vorhandene App, nie mit Deinstallieren: alte Sterne sind da, passende Teile frei.
   Auch auf einem schmalen Bildschirm ansehen.
