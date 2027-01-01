# Konzept: Spielmodi auf einem Server

Status: **in Arbeit**. Die Trennung in Core und `/player` ist gebaut, aber noch nicht veröffentlicht
([ADR-075](../decisions/database.md#adr-075-spielmodi-mit-eigenen-inventaren-und-eigenem-geld-auf-einem-server), [Aufbau und Config](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/modes.md)).
Lucky Block folgt in Space, die Space Station ist noch offen.

## Entschieden (User, 2027-01-01)

| Thema | Entscheidung |
|---|---|
| Modi | **Space** (Space Station, Mond, Mars, Verdania, Erde …) und die Minigames **Lucky Block** und **Zufallsrezepte**, weitere später möglich |
| Getrennt | Inventare, Endertruhen und die Coins in der Tasche |
| Bank | für alle Modi dieselbe. Wer Coins in einem anderen Modus braucht, zahlt sie ein und hebt sie dort ab (ersetzt die eigene Bank je Modus). Startgeld und Belohnungen gibt es deshalb nur einmal, nicht je Modus |
| Befehl | `/game …` für alle Spielmodi, keine eigenen Befehle je Modus |
| Spielecke | eigener Bereich in der Space Station mit einem NPC je Modus: Felix (Lucky Block), Tilda (Zufallsrezepte) und einer für die Autorennen |
| Einsatz | nächstes Update: gemeinsame Runden mit Ziel auch in Lucky Block und Zufallsrezepte. Jeder zahlt ein, wer das Ziel zuerst erreicht, bekommt den Topf. Freies Spielen ohne Einsatz bleibt |
| Gemeinsam | alles andere, zum Beispiel Freunde, Party und Einstellungen |
| `/coins top` | zählt nur den Server und den Modus, in dem man gerade ist; verbundene Welten wie Mond und Mars gelten zusammen. Alle Spieler dürfen die Liste sehen |
| Reihenfolge | erst die Trennung in Core, dann erscheint Lucky Block |

Schlüssel ist eine feste ID je Modus, nicht die UUID der Welt: Die ändert sich, wenn eine Welt neu erstellt wird, und ein Modus hat mehrere Welten.

## Zufallsrezepte

Eigener Modus wie Lucky Block (User, 2027-01-01): eine normale Survival-Welt, in der jedes Rezept ein anderes Item ergibt
([Technik](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/random-recipes.md)).

- **Hinein** führt ein NPC in der Space Station, wie bei den Autorennen: **Tilda**, eine zerstreute Erfinderin mit Werkzeuggürtel und Farbklecksen, mit eigenem Skin im Pack.
- **Rezepte:** einmal pro Woche wird automatisch neu gemischt, alle entdecken von vorn. Inventar, Bauten und die Welt bleiben.
- **Getrennt:** Inventar, Endertruhe und Coins in der Tasche, die Bank ist gemeinsam. Shop, Auktionshaus und Lager von Space gehen dort nicht, sonst ließen sich billige Items in wertvolle verwandeln und mitnehmen.

## Space Station statt Lobby

- Die Lobby heißt überall **Space Station**, auch die Welt selbst: Ordner `space_station`, ohne Leerzeichen. Alte Befehle gehen weiter.
- Sie wird auf dem Space-Server die Hauptwelt. Normale Welt, normaler Nether und normales End gibt es dort dann nicht mehr.
- Dafür werden **alle Welten nur auf dem Space-Server** neu erstellt, mit Backup davor und erst mit dem passenden Release.
