# Konzept: Rennstrecken

Status: vorgemerkt (User, 2026-12-28). Eine Aufgabe zum Selbstprogrammieren: Agenten bauen sie nur auf Wunsch.

**Wunsch:** Man wählt eine Rennstrecke aus, und sie baut sich selbst: Länge klein, mittel, groß oder sehr groß, dazu Themen, Variationen und
verschiedene Autos.

Alles ab hier ist ein Vorschlag.

## Teile

Jeder Teil läuft für sich und ist ein eigener Pull Request.

| Teil | Inhalt | Fertig, wenn | Schwierigkeit |
|---|---|---|---|
| 1 | Bauplan für ein gerades Stück Straße mit Rand | der Test alle Blöcke prüft | leicht |
| 2 | Fester Rundkurs (Oval) in vier Längen | der Test zeigt, dass die Runde geschlossen ist | leicht bis mittel |
| 3 | Themen mit eigenen Blöcken | jedes Thema alle Blöcke nennt | leicht |
| 4 | Befehl `/race build <länge> <thema>` | die Strecke im Testserver steht und kein Spielerbau überschrieben wird | mittel |
| 5 | Start, Ziel, Kontrollpunkte, Rundenzeit | Abkürzen nicht zählt | mittel |
| 6 | Zufällige Strecken mit Kurven | keine sich selbst kreuzt und alle fahrbar sind | schwer |
| 7 | Rennen gegeneinander: Startampel, Autoauswahl, Bestenliste | zwei Spieler ein Rennen beenden können | mittel bis schwer |

## Aufbau

Paket `race/` in Space, eine Aufgabe pro Klasse:

- `TrackLength` (Enum): Maße für klein, mittel, groß, sehr groß.
- `TrackTheme` (Enum): Blöcke für Straße, Rand und Deko, zum Beispiel Stadt, Wüste, Mond.
- `TrackBlueprint`: berechnet aus beidem eine `Map<BlockPos, String>`, ohne Welt und deshalb testbar.
- `RaceCommand`: prüft die Eingabe und ruft nur auf.
- `RaceModule`: verdrahtet alles, damit `CyberEnteSpace` nicht wächst.

**Vorbilder in Space:** `moon/station/TunnelBlueprint` mit `TunnelBlueprintTest` (Bauplan), `StationCanvas` (Blöcke sammeln), `StationChunks`
(Blöcke nach und nach setzen, auch auf Folia), `lobby/ReturnCommand` (Befehl), `vehicles/` (Autos).

**Vorarbeit für Teil 4:** `StationChunks` ist nur in `moon/station` sichtbar und muss in ein gemeinsames Paket.

## Vor Teil 4 klären

- Eigene Welt oder in vorhandenen? Wer darf bauen lassen, und wie verschwindet eine Strecke wieder?
- Auf Zeit, gegeneinander oder beides? Mit Belohnung?
- Eigenes oder geliehenes Auto?
