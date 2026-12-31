# Konzept: Geräte, Stufen und Nachbesserungen

Status: **umgesetzt** (2026-12-29) mit Core 5.1.0, Space 2.1.0, Pack 4.3.0, Java-Addon 2.2.0 und Bedrock-Addon 2.1.0. Was unter „Entschieden“ steht, kommt vom User.
Zahlen und alles unter „Vorschlag“ waren Annahmen; es gelten die Werte in der Doku von Space.

## Umgesetzt

Anders als im Vorschlag:

- **Mining-Geräte:** Fläche (600, 1800) und Glück (350, 900, 1800) kosten mehr, weil sie viel mehr bringen.
- **Panzerung am Anzug:** Minecraft zählt nur 30 Rüstungspunkte. Was darüber geht, wird zu Härte.

Während des Baus vom User dazugewünscht (2026-12-29):

- Raumanzüge im Shop nach Material, mit Modulplätzen, Wirkung und Gesamtpreis.
- Stationskiste mit 324 Plätzen, kostenlos und fest, mit Schrift darüber und Menü. Einzahlen gibt es dort nicht mehr.
- Laser aller Fahrzeuge in geschützten Gebieten aus, mit rotem X wie die Raketen.
- Leise Motorgeräusche, jeder kann sie für sich ausschalten. Hupe und Motor bewegen sich mit.
- Triebwerksfeuer hinter dem Schiff statt im Sichtfeld.
- Inventare mit Items im Stil der Java-Mod.

## Entschieden

| Thema | Entscheidung |
|---|---|
| Geräte | Drei Linien: **Kampf, Mining, Transport**. Jeder Wert wird einzeln verbessert, bis Stufe **7**, mit mehr Arten von Upgrades und mehr Reichweite |
| Neue Waffe | Schweres Lasergewehr: mehr Schaden und Reichweite als die Laser Gun, längere Pause |
| Mining | Bohrer als günstiger Einstieg, Mining-Laser als teures Gerät |
| Anzug | Verbesserungen: Leder bis Stufe 3, Diamant bis 5, Netherit bis 7 |
| Module | Ein eingebautes Modul wird an der Upgrade-Bank mit Coins besser und bleibt im Anzug. Ins Inventar kommt nur ein zusätzlich gekauftes |
| Panzerwagen | zielt rundum, der Turm dreht sich sichtbar mit |
| Frachtauftrag | Wer zahlt, wählt das Zeitlimit. Zu jeder Zeit gehört ein Mindestlohn: mehr Zeit, weniger Kosten. Mehr bieten geht immer |
| Tageslimit | 30 % vom teuersten Item im Shop, jetzt 3000 Coins |
| Mond | Normale Monster nur auf der Nachtseite. Raider bleiben, wie sie sind |
| Angebot | Das End verkauft zusätzlich Flugzeuge, die Erde Bohrer und Mining-Laser |
| Bedrock | Dunkle Formulare und Kampfauto gleich auf dem Space-Server einschalten, ohne vorherigen Gerätetest |
| Nachtragen | Coin-Item bei den alten Missionen, Leuchtharz bei den Modulen in vorhandenen Dateien |

## Vorschlag im Einzelnen

### 1. Upgrades je Wert

Heute hat ein Gerät eine Stufe für alles (`LevelUpgrade`, `LeveledItem`), höchstens 5. Künftig hat jeder Wert seine eigene Stufe im Item oder Schiff.

| Linie | Gerät | Werte (Stufe 0 → 7) |
|---|---|---|
| Kampf | Laser Gun | Schaden 6 → 13 · Reichweite 32 → 80 · Pause 15 → 10 Ticks |
| Kampf | Lasergewehr (neu) | Schaden 14 → 24 · Reichweite 64 → 128 · Pause 50 → 30 Ticks · Durchschuss 0 → 2 Ziele |
| Mining | Bohrer (neu) | Tempo · Fläche 1 → 3×3 · Glück 0 → 3 |
| Mining | Mining-Laser (neu) | Tempo · Reichweite 8 → 24 · Fläche 1 → 3×3 · Glück 0 → 3 |
| Transport | Gravity Gun | Reichweite 12 → 32 · Tempo 100 → 200 % · Kraft (Breite der Monster, zählt bei Fracht) |
| Transport | Traktorstrahl | Reichweite 32 → 80 · Tempo 5 → 14 Blöcke/s · Anzahl. Plätze im Schiff bleiben |

- **Schaden hat 10 Stufen** (User, 2026-12-30): Laser Gun bis 9,5 Herzen, Lasergewehr bis 15, Energieklinge 3,5 bis 8,5. Tabellen in Space, `docs/features/combat.md`.
- **Weniger als 7 Stufen,** wo mehr nichts bringt: Pause der Laser Gun 5 (unter 10 Ticks nimmt ein Ziel keinen Schaden), Fläche 2, Glück 3, Durchschuss 2.
- **Preis je Wert:** 60, 150, 350, 600, 900, 1300, 1800 Coins, zusammen 5160, ab Stufe 3 auch Mondkristall und Marserz, ab 6 Leuchtharz. Die ersten drei Stufen von drei Werten
  kosten 1680, heute sind es 1550.
- **Vorhandenes bleibt:** Ein Gerät mit alter Stufe N bekommt N bei jedem Wert, begrenzt auf dessen Höchstzahl. Vor dem Umbau prüfen, dass dabei kein Wert schlechter wird.
- **Reichweite der Gravity Gun:** Die Grenze 15,5 gibt es nur wegen Folia. Darüber muss jeder Schritt die Region prüfen (`RegionRay` kann das), auf Folia endet der Strahl dort.
- `upgrades.json` bekommt eine neue Form. Eine vorhandene Datei wird umgeschrieben, eigene Werte bleiben, die alte Datei liegt als Kopie daneben.

### 2. Bohrer und Mining-Laser

- Bauen nur ab, was der Spieler auch von Hand abbauen dürfte: Für jeden Block läuft ein `BlockBreakEvent`. So gelten Schutzzonen, Lobby, Rennwelt und kaputte Erze von selbst.
- Nie abbaubar: Bedrock, Kisten und alles mit Inhalt, Geräte des Plugins, Frachtboxen, Fahrzeuge.
- Fläche nur bei gleicher oder weicherer Härte. Schleichen schaltet auf einen Block.
- Mining-Laser: Rechtsklick halten, der Block bekommt Risse wie beim Abbauen, die Beute fällt beim Block. Höchstens ein Schritt je Tick und Spieler.
- Preise: Bohrer 300, Mining-Laser 2500, dazu Rezepte. Gruppe „Mining“ auf der Erde. Kein Verschleiß.

### 3. Lasergewehr

- 1200 Coins, in der Gruppe „Kampf“ (Mars, Nether, Verdania), dazu ein Rezept mit Mondkristall. Trefferregeln und Schutzzonen wie bei der Laser Gun (`LaserShot`).
- Schalter: `guns` für das Gewehr, neu `mining_tools` für Bohrer und Mining-Laser, `upgrades` für alle Stufen. Neues ist aus, bis ein Admin es einschaltet.

### 4. Anzug und Module

- **Höchste Stufe je Material:** Leder, Kette und Kupfer 3, Eisen 4, Diamant 5, Netherit 7. Wer schon mehr hat, behält es.
- **Werte je Stufe einzeln** statt `perLevel`: Mit 4 % Laserschutz je Stufe wären vier Teile auf Stufe 7 bei 112 %, also unverwundbar. Vorschlag für Netherit, die ersten drei wie heute:

| Verbesserung | Stufe 1 bis 7 | Ganzer Anzug |
|---|---|---|
| Laserschutz | 4, 8, 12, 13,5, 15, 16, 17 % | 68 % |
| Panzerung | 0,7, 1,4, 2,1, 2,5, 2,9, 3,2, 3,5 | +14 |
| Standfestigkeit | 8, 16, 24, 30, 36, 42, 48 % | nur Oberteil |
| Tempo, Sprung | 4, 8, 12, 15, 18, 21, 24 % | je ein Teil |

- **Preis:** Stufe 1 bis 3 wie heute, danach 1600, 2300, 3200, 4500 Coins.
- **Module aufrüsten:** An der Bank steht beim eingebauten Modul „Verbessern“ mit Preis und nächster Wirkung. Bezahlt und erhöht wird in einem Schritt (`SuitWorkshop`), nichts landet im
  Inventar. Bezahlt wird nur der Preis der nächsten Stufe. Ausbauen und einzeln kaufen bleiben. Der Inhalt des Rucksacks bleibt beim Aufrüsten drin.

### 5. Panzerwagen

- Der Turm wird ein eigenes Modell im Pack und ein eigenes Display, das dem Blick des Fahrers folgt, höchstens 180° je Sekunde. Der Schuss geht dorthin, wohin der Turm zeigt.
- `GunSight` bekommt den Winkel vom Fahrzeug: Jäger und Kampfflugzeug bleiben bei 60°, der Panzerwagen darf 360°, nach oben und unten je 45°.
- Mit Mod und ohne Pack dreht sich der Turm ebenso. Auf Bedrock nur, wenn es mit einem Render-Controller geht, sonst bleibt er dort starr und nur der Schuss folgt.

### 6. Zeitlimit bei Frachtaufträgen

- Auswahl beim Aufgeben: 1, 2, 6, 12 oder 24 Stunden. Der Mindestlohn ist `minWage` plus 1 Coin je 100 Blöcke, mal 3, 2, 1,5, 1,2 oder 1.
- Die Zeiten und Faktoren stehen in `auction.json`. Die Frist beginnt wie heute mit dem Annehmen und steht im Angebot. Laufende Aufträge behalten ihre.
- Neue Spalte in der Datenbank, nur ergänzt. Leer heißt: Frist aus der Config wie bisher.

### 7. Tageslimit

- `shop.json`: `dailyLimitPercent: 30` statt `dailyLimit`. Gerechnet wird mit dem teuersten Angebot, das gerade zu kaufen ist. Steht noch genau 500 da, stellt das Plugin um, ein anderer Wert
  bleibt.
- **Folge:** Wer nur verkauft, hat den Jäger nach vier Tagen, bisher nach 20. `docs/economy.md` und `EconomyTest` anpassen, dabei endlose Quellen (Dorfbewohner, Farmen) neu prüfen.

### 8. Mond

- `MoonMonsters` fragt `MoonSides`: Auf der Tagseite entsteht nichts von selbst, auf der Nachtseite die normalen Monster in normaler Stärke. Die Obergrenze in der Nähe bleibt.
- Missionen, Spawner, Befehle und Raider sind nicht betroffen. Die Station liegt auf der Tagseite, eine Seite ist 1000 Blöcke breit.
- `moon_monsters` aus heißt weiter: Monster wie in Minecraft, auf beiden Seiten.

### 9. Angebot und vorhandene Dateien

- Flugzeuge: Mond und End. Gruppe „Mining“: Erde. Die übrigen Gruppen bleiben.
- Eine vorhandene `shop.json` bekommt Neues nicht von selbst. Neue Gruppen und Stationen trägt das Plugin einmal nach, wenn der Eintrag unverändert ist, wie bei den Entfernungen in
  `missions.json`. Genauso `coinItem` in `missions.json` und `resin` in `suit.json`. So muss niemand die Dateien auf dem Server von Hand ändern.

### 10. Bedrock

- Core hängt das Zeichen `§o§l§k§l§o` hinter einem Schalter an den Titel, `bedrock-forms/` kommt in das Release des Packs, `feat/geyser-trial` im Bedrock-Addon wird fertig gemacht.
- Beim Installieren kommen `CyberEnte-Space-Geyser.jar` und `bedrock_cars` auf den Space-Server. Rückweg: Schalter aus, dann gilt wieder das alte Modell.

## Reihenfolge

Höchstens 4 Agenten gleichzeitig, jeder mit eigenem Worktree. Schritt 1 zuerst, weil fast alles darauf aufbaut.

| Schritt | Teile | Wo | Größe |
|---|---|---|---|
| 1 | Upgrades je Wert, Umstellung alter Items und Dateien | Space | groß |
| 2a | Bohrer, Mining-Laser | Space, Pack, Java-Mod | groß |
| 2b | Lasergewehr, größere Reichweiten | Space, Pack, Java-Mod | mittel |
| 2c | Anzugstufen, Module aufrüsten | Space | mittel |
| 2d | Panzerturm | Space, Pack, Java-Mod | mittel |
| 3a | Zeitlimit, Tageslimit, Angebot, Nachtragen in Dateien | Space | mittel |
| 3b | Monster auf der Nachtseite | Space | klein |
| 3c | Bedrock | Core, Pack, Bedrock-Addon, Space | mittel |
| 4 | Preise abstimmen, Doku, Hilfe, Gesamttest, Tags | alle | mittel |

**Versionen:** Core 5.1.0, Space 2.1.0, Pack 4.3.0, Java-Mod 2.2.0, Bedrock-Addon 2.1.0. CyberEnte nur, wenn sich dort etwas ändert.

## Tests

- **Unit:** jede Stufe ist besser als die davor, kein Schutz über 100 %, Preise steigen, alte Items und Dateien werden richtig umgestellt.
- **Servertests** auf Paper 26.3, 26.2 und Folia, wie bisher.
- **Simulierte Spieler:** Aufrüsten mit vollem Inventar, ohne Geld, doppelt geklickt und mit hartem Absturz; Mining an der Grenze der Schutzzone; Auftrag mit jeder Frist auf zwei Servern;
  Tagesgrenze; Monster auf beiden Seiten des Monds.
- **Update** vom Stand Space 2.0.0 mit den Dateien, die auf den Servern liegen.
- **Nur der User kann prüfen:** Aussehen, Klang, Gefühl und Bedrock auf einem echten Gerät.

## Noch offen

Ohne andere Antwort gilt der Vorschlag.

| Frage | Vorschlag |
|---|---|
| Bekommen auch die Module mehr als drei Stufen? | nein, nur die Verbesserungen |
| Kette und Kupfer bis Stufe 3, Eisen bis 4? | ja |
| Schüsse mit dem Panzerturm auch nach hinten, ohne Einschränkung? | ja, rundum |
| Passen Preise und Werte der neuen Geräte? | ja, nach dem Spielen anpassen |

## Antworten des Users zum installierten Plan

Alle Fragen zum installierten Plan sind durchgesprochen (User, 2026-12-29). Es bleibt, wie es gebaut ist, außer dem, was in
[Entschieden](#entschieden) steht.

**Entschieden** (User, 2026-12-29): Raider selten auch auf dem Mond. In Schutzzonen ist jeder Schaden aus. Die Party darf mit einem Fahrzeug alles wie der Besitzer. Frei wird es 30 Minuten
nach dem Verlassen. Menüs einheitlich, je Bereich einstellbar. `/update`, `/coins history`, `/server list`, `/party list` und `/home list` werden auch Menüs. Drei getrennte Schalter beim
Verkaufen. Die alten Whitelists werden übernommen. Im Kreativmodus kann man weder kaufen noch verkaufen. Aus der Schutzzone darf man nach
draußen schießen. Wachen greifen auch Wither und Wärter an (den Enderdrachen nicht, Annahme). Wachen (`guards`) und Schutz vor Schaden (`safe_zones`) sind zwei Features. Sachen im
Verkaufsfenster fallen normal zu Boden oder kommen beim Tod in den Kopf. Missionen liegen teilweise weiter weg von der Basis, das Tempo der Schiffe bleibt.
