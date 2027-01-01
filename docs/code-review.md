# Code-Prüfung: CyberEnte, Core, Space

Stand `origin/master` am 2027-01-01: CyberEnte 5.3.4 (`99e5e18`, 166 Klassen, 20.600 Zeilen), Core 6.1.0 (`68ffb74`, 444, 51.800), Space 2.10.0 (`4cd0882`, 1071, 137.300).
Nur gelesen und mit Skripten gemessen: nichts gebaut, nichts getestet, nichts geändert.
Pfade ab `src/main/java/de/datenente/cyberente/`. CE = CyberEnte.

**Gesamtbild:** Der Code hält die Regeln weitgehend ein. Nicht gefunden: veränderlicher `static`-Zustand (nur vier Caches für feste Werte), eigene Singletons,
leere `catch`-Blöcke. Die Funde sind vor allem doppelter Code, Reste alter Versionen und einige zu große Klassen.

- **Klein: erledigt** (K1 bis K11, dazu G9: Warnung bei Plugins, die nicht zusammenpassen). Offen ist nur, ob das Medkit auf Bedrock beim Tippen in die Luft
  reagieren soll.
- **Groß: 11** (Umbau, Umzug oder neue öffentliche API: entscheidet der User)

## Groß

### G1. Gründe für Buchungen anmelden statt abschreiben (Registry)
- **Ort:** Core `money/BookingTexts.java:47-66`; Gründe als Text in mindestens zehn Klassen von Space.
- **Problem:** Core enthält Wissen über Space. Sie lief schon einmal auseinander, sieben Gründe fehlten.
- **Änderung:** Core bietet `reasons.add("space sell", Text)`. Space meldet jeden Grund dort an, wo er entsteht, und bringt den Text selbst mit.
- **Zu beachten:** Auf einem Server ohne Space fehlen die Texte sonst. Deshalb die Liste in Core als Rückfall behalten oder den Text mitspeichern.
- **Aufwand:** mittel. **Risiko:** neue öffentliche API. Gespeicherte Gründe bleiben unverändert.

### G2. Bauarbeiten in Welten über eine gemeinsame Ablaufklasse
- **Ort:** Space, 14 Klassen mit eigenem `Set<UUID> working`: `MoonStation`, `LandingPads`, `Runways`, `StationTunnel`, `StationStorage`, `StationWings`, `StationPads`, `StationBench`, `LobbyExtension`, `SiteBuild`, `TownRefit`, `TownRoad`, `TownBench`, `TownPad`. Ähnlich mit `boolean`: `PlanetWorlds`, `BaseSites`, `BasePads`.
- **Problem:** Jede regelt selbst „läuft schon“, „fertig“, „Fehler melden“ und „beim nächsten Start weiter“. Mehrere geben die Welt an vier oder fünf Stellen frei.
- **Folge:** Ein vergessener Weg sperrt die Welt bis zum Neustart. Jeder neue Anbau kopiert das wieder.
- **Muster:** Ablauf um eine Aufgabe herum (Execute Around): `jobs.run(world, name, () -> CompletableFuture)` belegt, räumt immer auf und loggt.
- **Aufwand:** mittel. Schrittweise möglich, mit `StationTunnel` und `TownBench` beginnen.
- **Risiko:** mittel. Marker in den Welten dürfen sich nicht ändern, sonst wird doppelt gebaut.

### G3. Zwei fast gleiche Abläufe für Tauschgeschäfte
- **Ort:** Space `stationchest/ChestTrades.java` und `cargo/BoxTrades.java` (gleiche Felder, gleicher Ablauf). Verwandt: `shop/SaleTill.java`, `shop/ShopTill.java`, `auction/ConsignmentDesk.java`, alle mit `TRY_AGAIN_TICKS = 30 * 20`.
- **Problem:** Der heikle Teil (Auftrag am Spieler sichern, Datenbank fragen, nur die neueste Antwort gilt, erledigen, wieder sichern) ist mehrfach geschrieben.
- **Folge:** Ein Fehler dort kostet oder verdoppelt Items und muss in jeder Fassung gesucht werden.
- **Muster:** Strategy. Ein Ablauf `SavedTrades<Auftrag, Ergebnis>`, die Unterschiede als kleine Schnittstelle. **Nur die beiden ersten zusammenlegen**, die drei anderen weichen wegen des Geldes ab.
- **Aufwand:** mittel. **Risiko:** mittel bis hoch (Items). Schlüssel am Spieler (`station_chest_order`, `cargo_trade`) müssen gleich bleiben. `ChestTradesTest` und `BoxTradesTest` sichern ab.

### G4. Eigene Scoreboards: zwei Plugins teilen sich einen Platz ohne Absprache
- **Ort:** CE `staff/marks/MarkBoards.java:70-77` und `onCommand` (erkennt den getippten Befehl `sidebar`), Space `scoreboard/Sidebars.java:193-226`.
- **Problem:** Ein Spieler hat nur ein Scoreboard. CyberEnte wartet 20 Ticks, damit Space zuerst kommt, und liest Befehle mit, um den Platz freizugeben.
- **Folge:** Ein neuer Alias, ein Klick im Menü statt des Befehls oder ein langsamer Beitritt kann Seitenleiste oder Marken verdrängen. Aus dem Code abgeleitet, nicht beobachtet.
- **Änderung:** Core vergibt das eigene Scoreboard je Spieler, CyberEnte und Space melden ihre Schicht an (Observer). Erster Schritt ist getan: Beide kopieren Teams und Punkte mit denselben Klassen aus Core.
- **Aufwand:** mittel. **Risiko:** neue API, alle drei Plugins im selben Neustart.

### G5. In Core liegt Code, den nur CyberEnte nutzt
- **Ort:** Core `configuration/FileConfig.java` mit `mappings/PlayerInventoryObject.java` (nur Todes-Köpfe), `utils/PlayerLookup.java`, `PlayerFormatting.java`, `LegacyCodes.java`, `Experience.java`.
- **Problem:** Todes-Köpfe sind eine Funktion von CyberEnte. Ihre Dateien liegen auch in dessen Ordner, der Code dafür aber als `static`-Methoden in Core.
- **Dazu:** CE `listeners/DeathSkullListener.java` (265 Zeilen) enthält Regeln, Dateizugriff und Ausgabe der Items direkt im Listener.
- **Änderung:** `DeathSkulls` als Service in CyberEnte mit Ordner im Konstruktor, der Listener ruft nur noch auf. Die vier Hilfsklassen mit ihren Tests umziehen.
- **Aufwand:** mittel. **Risiko:** Dateien `deathskulls/*.json` und ihr Format unverändert lassen. In Core erst löschen, wenn CyberEnte ohne sie veröffentlicht ist.

### G6. Homes liegen in Core, genutzt nur von CyberEnte
- **Ort:** Core `hibernate/database/HomeDatabase.java` (203), `mappings/SQLHome.java`, `Databases.java:87,113`. Nutzer: CE `HomeCommand`, `HomesMenu`, `InfoCommand`, `PlayerSessionListener`.
- **Problem:** Widerspricht „Daten einer einzelnen Funktion bleiben bei ihr“. Freunde und Vanish machen es schon richtig.
- **Folge:** Eine Änderung an Homes braucht zwei Releases. Im Betrieb stört es nicht.
- **Aufwand:** mittel. **Risiko:** hoch im Verhältnis zum Nutzen: Tabelle, `DataKind.HOMES` und Übernahme alter Zeilen müssen exakt bleiben.
- **Empfehlung:** lassen, bis an Homes ohnehin gebaut wird.

### G8. Große Klassen und Methoden
Gemessen über ganze Dateien mit Lizenzkopf. Über 400 Zeilen sind 23 Klassen, `docs/findings.md` nennt drei.

| Plugin | Klassen über 400 Zeilen |
|---|---|
| Space | `Car` 670, `Fleet` 620, `Ship` 551, `VehicleModule` 532, `PartyDatabase` 473, `BoxDatabase` 460, `CarBody` 456, `WayCompass` 448, `StationZone` 431, `VehicleTools` 427, `HeavyObject` 425, `MissionDatabase` 420, `CarModel` 418, `BoxMenu` 408, `MissionConfig` 405, `Race` 401, `MissionDesk` 401 |
| Core | `CyberEnteCore` 511, `ResourcePackTarget` 443, `InventoryAccess` 434, `PartyTables` 406 |
| CyberEnte | `CommandSetup` 422, `InvseeWindow` 419 |

Methoden ab 45 Zeilen: 43. Die längsten: `CyberEnteSpace#onEnable` 149, `CyberEnteCore#onEnable` 110, `PluginEntry#of` 103, `ShopModule` (Konstruktor) 85, CE `CommandSetup#register` 84.

Sinnvolle Schnitte, in dieser Reihenfolge:
1. **`Car`:** Fahren (Zeile 397-578) als `CarDrive` herauslösen, wie `Ship` es mit `ShipFlight` und `ShipAutopilot` schon hat. Dann ist auch der gleiche Anfang von `accept` an einer Stelle möglich (`Car.java:399`, `Ship.java:358`).
2. **`Fleet`:** Setzen und Einpacken (381-580) vom Verzeichnis der Fahrzeuge trennen.
3. **`WayCompass`:** Ereignisse ab Zeile 343 in einen eigenen Listener.
4. **`CyberEnteCore#onEnable`:** in Schritte teilen. Die Reihenfolge ist wichtig und steht nur in Kommentaren.

- **Aufwand:** je Klasse mittel. **Risiko:** mittel, bei Fahrzeugen nur mit vollem Servertest. Nicht alles auf einmal.

### G10. Geyser und Floodgate über Reflection, obwohl die API schon im Build ist
- **Ort:** Core `platform/BedrockPlayers.java:150-221`. `build.gradle:71,75` hat beide APIs als `compileOnly`, `FloodgateSearch` und `GeyserPacks` nutzen sie direkt.
- **Problem:** Der Kommentar „so the plugin needs no build dependency“ stimmt nicht mehr. Dieselbe API wird in Core auf zwei Arten benutzt.
- **Folge:** Ändert Geyser eine Methode, merkt es erst der Server, nicht der Build.
- **Änderung:** zwei kleine Klassen hinter einer Schnittstelle, geladen nur, wenn das Plugin da ist. Wiederholtes Suchen behalten.
- **Aufwand:** mittel. **Risiko:** mittel. Erkennung von Bedrock steuert Menüs und Packs. Mit Geyser auf dem Server und auf dem Proxy testen.

### G11. Party, Freunde, Rennen und Auktion haben denselben Befehls-Rahmen
- **Ort:** Core `party/PartyCommand.java:103-135,192`, CE `friends/FriendCommand.java:109-141,164`. In Teilen gleich: Space `race/RaceCommand.java:63-67`, `auction/AuctionCommand.java:63-67`.
- **Problem:** Spieler prüfen, ohne Wort das Menü öffnen, Unterbefehl aus einer `Map` suchen, Namen ergänzen: bei Party und Freunden wortgleich.
- **Änderung:** Basisklasse in Core (Template Method), die Unterbefehle bleiben als `Map`. Erst Party und Freunde.
- **Aufwand:** klein bis mittel. **Risiko:** gering, aber neue öffentliche Klasse in Core.

### G12. Einträge des Updaters: eine Methode mit 13 Parametern prüft fünf Quellen
- **Ort:** Core `updater/PluginEntry.java:162-264`, zweiter `switch` über dieselben Quellen in `UpdateSources.java:56`.
- **Problem:** Zehn Parameter sind Texte oder Listen, leicht zu vertauschen. Die Regeln einer Quelle stehen an zwei Orten.
- **Muster:** Factory Method je Quelle (`SourceType` prüft seine Felder), dazu ein Record für die Rohwerte statt 13 Parametern.
- **Aufwand:** mittel. **Risiko:** gering bis mittel. `updater.json` bleibt gleich, `PluginEntryTest` ist da. Der Updater ist der Weg, über den Fehler behoben werden, deshalb nicht nebenbei.

### G13. Laden und Speichern im Konstruktor
- **Ort:** Core `core/CoreConfig.java:93-110` liest, erzeugt die Server-Id und **speichert** im Konstruktor. Space `shop/ShopStock.java:53-64` liest die Datei dort.
- **Folge:** Schon das Erzeugen im Test schreibt Dateien, und Fehler beim Speichern kommen an unerwarteter Stelle.
- **Änderung:** statische Methode `load(...)` wie bei `SuitConfig`, `BatteryConfig` und `CombatConfig`. Neue Klassen gleich so, `CoreConfig` nur bei Gelegenheit.
- **Aufwand:** klein je Klasse. **Risiko:** bei `CoreConfig` mittel: an der Id hängen Lager und Datenbereiche.

## Entwurfsmuster: wo sie helfen und wo nicht

| Muster | Hilft bei |
|---|---|
| Registry | G1 Buchungsgründe |
| Execute Around | G2 Bauarbeiten in Welten |
| Strategy | G3 Tauschgeschäfte |
| Factory Method | G12 Quellen des Updaters |
| Template Method | G11 Befehle |
| Observer | G4 Scoreboards |

**Gut ohne weiteres Muster:**
- **`switch` über Enums** (`Feature#groupKey` mit 62 Werten, `MissionMenu:107,124,140`, `InvseeWindow:205,289`, Phasen in `ShipAutopilot`): Der Compiler meldet jeden fehlenden Fall. Eigene Klassen je Zustand wären mehr Code.
- **Fahrzeuge:** `Fleet<V>`, `ShipAbility` und `VehicleTool` sind schon Strategien.
- **Missionen:** neue Arten und Leiter laufen schon über `Missions` als Registry.
- **Menüs:** `Menu.list(...)` ist schon ein Builder, `WorldTypes` und `ExtraItems` sind schon Registries.
- **`Services`-Records mit 11 bis 14 Feldern** (`BoxMenu`, `SuitSetup`, `BenchModule`, `VehicleModule`): Benannte Felder sind hier besser als ein Builder, der fehlende Werte erst beim Start meldet.

## Geprüft und bewusst nicht als Fehler gezählt

- **Schon entschieden:** Lucky Block, Brot und Cola nach Space; Party, Geld, NPCs und `/give` in Core (ADR-071); Welten laden in CyberEnte (ADR-057); Canvas über Reflection (ADR-015).
- **Fenster mit echten Items:** `BenchDesk` und `SaleDesk` behandeln Tod und Schließen fast gleich. Laut `docs/concepts/space.md` bewusst nicht vereinheitlicht.
- **`randomRecipes` in der `worlds.json` von Core:** nutzt nur Space. Ein Umzug der gespeicherten Liste lohnt nicht.
- **`HotbarPackets` und `PacketBar`:** Zugriff auf Serverklassen und `catch (Throwable)`. Paper hat dafür keine Methode, und bei Fehlern gibt es Text statt Bilder.
- **Breite `catch (RuntimeException)`:** alle Fundstellen gelistet, einen Teil im Zusammenhang gelesen. Die gelesenen loggen, geben weiter oder begründen es.
- **`ModWindows.find()` und `BedrockForms.find()`:** ein Service Locator, aber nur innerhalb von `menu` und über den Weg von Bukkit. Umbau ohne spürbaren Gewinn.
- **`boolean`-Parameter:** 324 Treffer. Nur per Liste gesichtet, die meisten sind Werte und keine Umschalter. Der eine gemeldete (`isMars` bei der Landebahn) ist weg.

## Nicht angesehen

- Resource-Pack, Java-Addon, Bedrock-Addon und die Geyser-Erweiterung in Space.
- Testcode (nur gesucht, ob Tests zu einem Fund da sind), Build-Skripte, CI.
- Inhalt der JSON-Dateien und Texte.
- Fachlich nicht gelesen, nur mit Skripten durchsucht: Fahrphysik, Rennstrecken, Geländeerzeugung, Kampf und Waffen, Anzug-Module, Bewohner von Quakenburg, `inventories` und `network` in Core.
- Sicherheit, Leistung und Folia-Threads waren nicht Teil der Prüfung.
