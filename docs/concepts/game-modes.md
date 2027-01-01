# Konzept: Spielmodi auf einem Server

Status: **in Arbeit**. Die Trennung gehört in Core, die Modi bringt Space mit. Vorbild ist die Trennung je Server
([ADR-074](../decisions/database.md#adr-074-eigene-daten-je-server-in-der-gemeinsamen-datenbank)).

## Entschieden (User, 2027-01-01)

| Thema | Entscheidung |
|---|---|
| Modi | **Space** (Space Station, Mond, Mars, Verdania, Erde …) und das Minigame **Lucky Block**, weitere später möglich |
| Getrennt | Inventare, Endertruhen und Coins. Coins heißt Geld in der Tasche und Bank: Lucky Block hat eine eigene Bank und eigene Belohnungen |
| Gemeinsam | alles andere, zum Beispiel Freunde, Party und Einstellungen |
| `/coins top` | zählt nur den Server und den Modus, in dem man gerade ist; verbundene Welten wie Mond und Mars gelten zusammen. Alle Spieler dürfen die Liste sehen |
| Reihenfolge | erst die Trennung in Core, dann erscheint Lucky Block |

Schlüssel ist eine feste ID je Modus, nicht die UUID der Welt: Die ändert sich, wenn eine Welt neu erstellt wird, und ein Modus hat mehrere Welten.

## Space Station statt Lobby

- Die Lobby heißt überall **Space Station**, auch die Welt selbst: Ordner `space_station`, ohne Leerzeichen. Alte Befehle gehen weiter.
- Sie wird auf dem Space-Server die Hauptwelt. Normale Welt, normaler Nether und normales End gibt es dort dann nicht mehr.
- Dafür werden **alle Welten nur auf dem Space-Server** neu erstellt, mit Backup davor und erst mit dem passenden Release.
