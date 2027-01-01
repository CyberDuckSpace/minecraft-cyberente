# Plan: größere Space Station

![Plan](space-station.png)

**Entschieden** (User, 2027-01-01): zweiter Ring, alle vier Räume gleich, angebaut ohne neue Welt. Nova, Vega und Iris bleiben in der Kuppel.

 Grau steht heute und kommt aus den echten Bauplänen. Das Neue ist ein Entwurf aus denselben Formen, gerechnet, aber noch nicht im Spiel gebaut.

## Heute

- **89 Blöcke breit** (44 in jede Richtung), 2.555 Bodenblöcke. Auf 151 ist das gut anderthalbmal so breit, mit rund 2,5-mal so viel Boden.
- **Kuppel:** Radius 14, Spawn in der Mitte. Nova und Vega (Handel), Iris (Flaggen) und Lyra (Missionen) stehen 7 bis 9 Blöcke daneben.
- **Ring** in 32 Blöcken Abstand, 5 breit, dazu vier Landeplätze (Mitte bei 38, Radius 6).
- **Krankenstation** 11 x 11 im Norden. **Spielecke** 13 breit mit Felix, Tilda und Turbo und **Rennecke** (Radius 6) im Südosten.
- **Grenze zum Weltraum** bei 64 Blöcken. Der Schutz gilt für die ganze Welt und deckt neue Teile sofort ab.

## Zweiter Ring mit vier Vierteln

Die heutige Station bleibt stehen, das Neue kommt außen herum. Was man oft braucht, liegt am inneren Ring, 34 Blöcke vom Spawn. Die langen Wege führen nur zu den neuen Landeplätzen.

| Viertel | Neu | Wofür |
|---|---|---|
| Südwest: **Handel** | Halle, Radius 11 | Bank und Auktionator bekommen einen festen Platz, dazu eine Tafel mit neuen Angeboten |
| Nordwest: **Basen** | Halle, Radius 11 | Schalter für eigene Basen: Liste, Lager und wartende Belohnungen (Update 3). Bis dahin öffnet er `/bases` |
| Südost: **Spiele** | Terrasse, 13 breit | Runden mit Einsatz: Tafel mit offenen Runden, Ziel und Topf, Mitmachen per Klick. Eine Wand bleibt für das nächste Spiel frei |
| Nordost: **Ausbildung** | Halle, Radius 11 | Start des Tutorials (Update 4): Leiter von Mond, Mars und den anderen Welten, Anzug anziehen. Das Fahrzeug zum Üben kann auf R1 stehen |
| Außen | Ring bei 63, vier Landeplätze bei 69 | doppelt so viele Landeplätze; Schiffe nehmen zuerst die inneren |
| **Reserve** R1 bis R6 | noch nichts | sechs Plätze, je etwa 11 x 13, direkt am inneren Ring |

Im Entwurf geprüft: nichts überschneidet sich, jeder neue Teil ist zu Fuß erreichbar, und nirgends fehlt ein Geländer.

## Alternativen

- **Eine große Kuppel** (Radius etwa 40): alles unter einem Dach, sieht mächtig aus. Dafür ziehen alle Figuren, Ecken und Landeplätze um, und es geht nur mit neuer Welt. Mit Abstand am meisten Glas.
- **Vier Inseln** an langen Brücken statt des zweiten Rings: weniger Blöcke, viel Weltraum dazwischen. Dafür rund 60 Blöcke Weg zu jedem Raum, und von Insel zu Insel geht es nur über die Mitte.

## Was sich im Code ändert (alles in Space, `lobby/`)

- **Neu:** je ein Bauplan für den äußeren Ring, die Hallen und die Runden-Terrasse, gebaut über `LobbyExtension` wie Krankenstation und Spielecke, jeder Teil einzeln.
- **Anpassen:** `LobbyBounds` (Grenze 64 auf 95), `LobbyGenerator.docks` (acht statt vier, äußere erst, wenn sie stehen), `GamesCorner` (Terrasse nach der Spielecke),
  `LobbySetup`, `LobbySigns`, Schalter und Texte. Dazu Plätze für Bank, Auktionator und Basen-Schalter; die ersten beiden stellt heute ein Admin von Hand auf.
- **Unverändert:** `LobbyBlueprint`, `BayBlueprint`, `RaceCornerBlueprint`, `LobbyRules`.
- **Tests:** neue für jeden Bauplan (Wege, Geländer, freier Himmel über Landeplätzen, keine Überschneidung). Anpassen: `LobbyBoundsTest`, `LandingQueueTest`. Servertests auf Paper und Folia, mit alter und neuer Station.
- **Doku:** `features/worlds.md` nennt Maße und Grenze.

## Laufender Server

- **Anbauen** geht bei dieser Empfehlung ohne neue Welt: Backup, Update, Neustart. Figuren und mit `/build` Gebautes bleiben. Hat jemand genau dort gebaut, fehlt dieser Teil, und es steht im Log.
- **Neue Welt** (nicht mehr nötig): Server aus, Backup, nur `space_station/dimensions/minecraft/overworld` löschen. **Nie den ganzen Ordner `space_station`:** Darin liegen auch
  Spielerdaten und alle anderen Welten (so auf dem Testserver gesehen). Von Hand gestellte Figuren und `/build`-Bauten sind danach weg.

## Risiken (grob)

- **Server:** rund 12.900 statt 5.330 Blöcke, 68 statt 27 Chunks mit Inhalt, sonst Leere. Das ist wenig. Mehr kosten Figuren und Tafeln: etwa 7 heute, 8 dazu. Auf Folia liegt wohl alles in einer Region.
- **Bedrock:** vier Glaskuppeln statt einer und mehr Figuren im Blick, das kann schwache Handys bremsen. Vor dem Release auf einem echten Gerät ansehen, auch die neuen Tafeln.
