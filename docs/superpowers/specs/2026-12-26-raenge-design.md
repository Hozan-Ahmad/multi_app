# Ränge (Mittelschule) – Entwurf

Stand: 26.12.2026. Vom Nutzer gewünscht („weiter mit den Rängen von Bronze bis Diamant“).

## Worum es geht
Jugendliche wollen sehen, wie gut sie wirklich sind und was als Nächstes fehlt. Jedes Thema hat einen Rang.

## Regeln
| Rang | Bedingung | bei 18 Sternen |
|---|---|---|
| Bronze | ein Sechstel der Sterne | 3 |
| Silber | 40 % der Sterne | 8 |
| Gold | 70 % der Sterne | 13 |
| Platin | alle Sterne | 18 |
| Diamant | alle Sterne und einmal „Alles gemischt“ mit mindestens 14 von 15 beim ersten Versuch richtig | |

- Ein Rang geht nie verloren. Bisherige Sterne zählen sofort.
- Kein Vergleich mit anderen: Es steht immer nur da, was zum nächsten Rang fehlt.
- Volksschule: keine Ränge.

## Wo
Startseite (Abzeichen am Thema), Thema (alle fünf Abzeichen und der nächste Schritt), Ende einer Runde (nur bei neuem Rang).

## Technik
`Rank.kt` (Regeln), neuer Eintrag `mix_best_<Thema>`: meiste richtige beim ersten Versuch in einer gemischten Runde.
