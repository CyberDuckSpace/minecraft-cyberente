# Konzept: Rennstrecken

Status: geplant, die Agenten bauen alles (User, 2026-12-28). Was unter „Entschieden“ steht, kommt vom User, der Rest ist ein Vorschlag.

## Entschieden

- **Strecke:** Sie baut sich selbst nach Auswahl: Länge klein, mittel, groß oder sehr groß, dazu Thema und Variationen. Spieler ändern nur diese
  Einstellungen, in der Strecke baut niemand etwas um.
- **Vorgefertigt und eigene:** Vorgefertigte Strecken sind immer gleich, ihre Bestzeiten lassen sich vergleichen. Eigene haben jedes Mal andere Kurven. Beide
  verschwinden, wenn alle weg sind.
- **Wo:** in einer eigenen Rennwelt.
- **Wer:** Jeder Spieler kann ein Rennen erstellen, der Leiter einer Party nimmt die anderen mit.
- **Warteraum:** Ein Menü (Inventar) zeigt offene Rennen, die auf Spieler warten. Wer das Rennen erstellt hat, lädt ein oder wirft Spieler hinaus.
- **Rennen:** allein auf Zeit oder gegeneinander, mit geliehenem Auto und Geld als Belohnung.
- **In der Lobby:** Dort steigt man zum Start in ein Auto ein, daneben hängen die Bestenlisten als Textanzeigen.

## Teile

Jeder Teil läuft für sich und ist ein eigener Pull Request.

| Teil | Inhalt | Fertig, wenn |
|---|---|---|
| 1 | Baupläne: Straße, vorgefertigte Kurse in vier Längen, Themen | der Test zeigt, dass jede Runde geschlossen ist |
| 2 | Eigene Strecken mit zufälligen Kurven | keine sich selbst kreuzt und alle fahrbar sind |
| 3 | Rennwelt, Aufbauen und Abbauen | mehrere Strecken gleichzeitig stehen und spurlos verschwinden |
| 4 | Warteraum: Menü, Einladen, Hinauswerfen, Party | Fremde und eine Party ein Rennen starten können |
| 5 | Start, Ziel, Kontrollpunkte, Rundenzeit, geliehenes Auto | Abkürzen nicht zählt |
| 6 | Bestenlisten in der Lobby und Geld | Bestzeiten einen Neustart überstehen |

## Aufbau

Paket `race/` in Space, eine Aufgabe pro Klasse:

- `TrackLength` (Enum): Maße für klein, mittel, groß, sehr groß.
- `TrackTheme` (Enum): Blöcke für Straße, Rand und Deko, zum Beispiel Stadt, Wüste, Mond.
- `TrackBlueprint`: berechnet aus beidem eine `Map<BlockPos, String>`, ohne Welt und deshalb testbar.
- `RaceCommand`: öffnet das Menü und ruft nur auf.
- `RaceModule`: verdrahtet alles, damit `CyberEnteSpace` nicht wächst.

**Vorbilder in Space:** `moon/station/TunnelBlueprint` mit `TunnelBlueprintTest` (Bauplan), `StationCanvas` (Blöcke sammeln), `StationChunks`
(Blöcke nach und nach setzen, auch auf Folia), `lobby/ReturnCommand` (Befehl), `vehicles/` (Autos).

**Vorarbeit für Teil 3:** `StationChunks` ist nur in `moon/station` sichtbar und muss in ein gemeinsames Paket.

## Teilnehmer und Geld

**Entschieden** (User, 2026-12-28):

- Höchstens 8 Spieler in einem Rennen.
- Jeder zahlt vor dem Start denselben Einsatz. Den Topf teilen sich nur die ersten drei nach Prozent.

Der Topf geht zu 60, 30 und 10 % an die ersten drei (User, 2026-12-29). Vorschlag für den Rest: bei zwei Fahrern 70 und 30 %. Den Einsatz legt der Ersteller fest, 0 ist erlaubt. Wird das Rennen vor dem Start abgesagt, bekommt
jeder seinen Einsatz zurück. Allein auf Zeit kostet nichts und gibt kein Geld, nur einen Platz in der Bestenliste.
