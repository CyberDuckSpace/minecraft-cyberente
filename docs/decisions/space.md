# Entscheidungen: Welten, Fahrzeuge und alles in Space

Format: Kontext → Entscheidung → Konsequenzen. Übersicht aller: [decisions.md](../decisions.md).

## ADR-005: Ein Chicken-Listener, Belohnung konfigurierbar

- **Kontext:** Zwei fast identische Listener liefen gleichzeitig (2 Hühner pro Klick).
- **Entscheidung:** Zusammenführen; gemeinsames Wachstum, Belohnung (Hase/Blitz/Partikel/Loot-Struktur) über Config ein-/ausschaltbar (Template Method / Strategy).
- **Konsequenzen:** Neuer Config-Schlüssel `chickenRewardEnabled` (Default `true`) in `storage.json`; Strategy `ChickenReward` (`NONE` / `RandomChickenReward`); Änderung erfordert Neustart. Umgesetzt in `c6c64c4`.

## ADR-013: Sitz-Schweine und Auto-Boote nicht persistent

- **Kontext:** Auf Folia ist die weltweite Entity-Iteration im `onDisable` nicht erlaubt.
- **Entscheidung:** Seats und Cars werden mit `setPersistent(false)` gespawnt; der Cleanup läuft nur noch auf Paper (`supportsWorldEntityIteration()`).
- **Konsequenzen:** Die Entities werden beim Chunk-Unload nicht gespeichert und verschwinden.
- **Status:** akzeptiert

## ADR-015: Canvas-Unterstützung für Welten-Management ohne Build-Dependency

- **Kontext:** Stock-Folia kann keine Welten zur Laufzeit erstellen/entladen. Der Folia-Fork Canvas kann es (Erstellen via Bukkit-API auf dem Global Tick Thread, Entladen via neuer `Server#unloadWorldAsync`). Primär läuft der Server auf **Paper**.
- **Entscheidung:** Strategy `WorldUnloader` (`BukkitWorldUnloader` / `CanvasWorldUnloader`). Canvas wird per Reflection an `unloadWorldAsync` erkannt; kein `canvas-api` im Build, damit Paper-Builds unverändert bleiben. `/worlds generate` läuft immer über `runGlobal`.
- **Konsequenzen:** Paper unverändert; Canvas bekommt `/worlds generate|remove|delete` und WorldLoader; Stock-Folia bleibt deaktiviert. Auf echtem Canvas noch ungetestet.
- **Status:** akzeptiert

## ADR-016: Auto aus Sitz-Schwein, Block-Displays und Server-Steuerung

- **Kontext:** Das alte Auto war ein Eichenboot. Boote werden vom Client des Fahrers gesteuert, an Land sind sie extrem langsam, und das `PlayerMoveEvent` (für die Beschleunigung) feuert beim Mitfahren nicht.
- **Entscheidung:** Ein unsichtbares Baby-Schwein ohne eigene Ziele (`Mob#setAware(false)`, **nicht** `setAI(false)` – Mobs ohne KI werden gar nicht bewegt, auch nicht per Velocity) ist der Sitz und übernimmt die Physik (Schwerkraft, Block-Kollision, `STEP_HEIGHT` 1.0 für Stufen). Das Modell besteht aus Block-Displays, die als Passagiere mitfahren und so vom Client exakt mit dem Fahrer bewegt werden. Ohne Sattel übernimmt der Client nie die Steuerung; der Server liest jede Tick die Tasten über `Player#getCurrentInput()` und setzt Geschwindigkeit und Richtung. Kein Resource Pack nötig.
- **Konsequenzen:** Die Kollision ist nur so groß wie das Baby-Schwein (≈ 0,45 Blöcke), das Modell (1,5 × 3 Blöcke) kann optisch in Wände ragen. Das Auto existiert nur mit Fahrer und verschwindet beim Aussteigen. Ein echtes 3D-Modell wäre per Resource Pack (Item-Model auf einem `ItemDisplay`) möglich, müsste aber gehostet und von allen Spielern geladen werden.
- **Bedrock (Geyser):** Bedrock kennt keine Display-Entities. Als Passagier des Sitzes fährt ein unsichtbarer Rüstungsständer mit, der das Item `cyberente:car_<farbe>` (Basis `minecraft:paper`) auf dem Kopf trägt; Geyser bildet es auf ein Bedrock-Item mit Attachable ab, das das 3D-Auto zeichnet (Resource Pack ab v3.0.0, erzeugt mit `scripts/generate_car.py` aus denselben Maßen wie `CarModel`). Der Ständer ist per `Player#hideEntity` für alle Java-Spieler versteckt (auch für später joinende), seine Ausrüstung ist gesperrt. Bedrock-Spieler werden erkannt, wenn eines der Signale zutrifft: Client-Marke `Geyser` (geht auch, wenn Geyser auf dem Proxy läuft), Floodgate- oder Geyser-API (per Reflection, keine Build-Abhängigkeit) oder Floodgate-UUID mit führenden Nullen. Jeder Join schreibt eine Log-Zeile mit Marke, UUID und Ergebnis.
- **Status:** akzeptiert

## ADR-017: Flaggen aus Block-Display-Spalten, Daten in der DB

- **Kontext:** Länderflaggen sollen im Wind wehen, ohne Resource Pack und auf Paper, Folia und Canvas. Details: [concepts/flags.md](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/concepts/flags.md) in Space.
- **Entscheidung:** Pro Spalte und Farbe ein `BlockDisplay`, die Spalten werden als Kette alle `flagUpdatePeriod` Ticks neu ausgerichtet, der Client interpoliert. Animiert wird nur, wenn ein Spieler die Flagge trackt. Platziert wird mit einem Flaggen-Item (Banner mit PDC-Daten), abgebaut per Linksklick auf unsichtbare `Interaction`-Entities. Entities sind nicht persistent (wie ADR-013); die Flaggen liegen in der Tabelle `flags` und werden bei `ChunkLoadEvent` gespawnt (Folia: `runAt`, Animation per `runOnTimer` am Anker-Display). Bedrock-Spieler sehen einen unsichtbaren Marker-Rüstungsständer an der Mast-Spitze, der das Item `cyberente:flag_<id>` trägt; Geyser zeigt dafür ein wehendes Modell aus dem Resource Pack (ab v2.2.0). Nur für mitgelieferte Entwürfe. Ein Fake-Banner per `sendBlockChange` geht nicht (Geyser-Spigot zeigt es schwarz).
- **Konsequenzen:** 15–45 Displays pro Flagge (Limit `flagMaxDisplays`, `flagMaxPerChunk`). Ohne DB keine neuen Flaggen. Bedrock-Modell und Abbauen per Hand müssen noch mit Geyser getestet werden. Eigene Entwürfe aus `plugins/CyberEnte/flags.json` sind auf Bedrock nicht zu sehen.
- **Ergänzung:** Die Flaggen gehören seit ADR-069 zu Space.
- **Ergänzung:** Flaggen hängen auch oben auf Säulen und seitlich an Wänden (mind. 3 volle Blöcke, `FlagMount` `post`/`pillar`/`wall`), eine Flagge pro Block. Größe auch als Länge × Höhe (`scale`/`scaleY`). Neue DB-Spalten `scaleY` und `mount` sind nullable, damit `hbm2ddl` UPDATE sie an bestehende Tabellen anhängen kann; `null` = alter Stand. Bedrock skaliert gestreckte Flaggen nur gleichmäßig.
- **Status:** akzeptiert

## ADR-037: Hupe als Tonfolge mit zwei Arten (3.8.0)

- **Kontext:** Die Hupe war ein einzelner Didgeridoo-Ton. Wunsch: eine kleine Tonfolge, zwei Arten („Klassisch“
  Tüt-Tüt als Standard, „Melodie“), umschaltbar durch den Fahrer.
- **Entscheidung:**
  - Tonfolgen in `config.json` (`vehicle.horns.classic`/`.melody`: Sound, Lautstärke, Töne 0–24 wie am Notenblock mit
    Ticks bis zum nächsten Ton). `HornTune` (rein, getestet) rechnet aus, welcher Ton in welchem Tick kommt; `HornPlayer`
    spielt sie im Tick des Autos ab – also im Region-Thread des Autos (Folia), ohne eigene Tasks.
  - Solange die Folge läuft und 5 Ticks danach startet keine neue: Die Sperre ist Länge + 5 Ticks (statt fester 15).
  - **Umschalten:** `/vehicle horn [klassisch|melodie]` (ohne Art: wechseln) und ein Knopf „Hupe wechseln“ im
    Auto-Untermenü von `/menu` (für Bedrock). Gespeichert im PersistentDataContainer des **Spielers**: Das Auto
    verschwindet beim Aussteigen, die Wahl gilt so für jedes neue Auto und sofort für das, in dem er sitzt.
  - Ungültige Werte: Sound, der kein Schlüssel ist, oder keine Töne → Standard-Hupe; Zahlen werden begrenzt, Folgen
    über 5 s abgeschnitten (Warnung einmal im Log).
- **Nachtrag (3.8.x):** Drei weitere Arten – Martinshorn (`siren`, Ton 15/20 im Wechsel, als schnelle Wiederholungen
  des `bit`-Sounds, weil Notenblock-Töne kurz sind), Lkw (`truck`, tiefer Didgeridoo-Doppelton) und Fahrradklingel
  (`bell`), danach die Bootshupe (`boat`, tiefster Ton mit Quinte, 2 s lang, Lautstärke 3).
- **Nachtrag (3.9.1): Auswahl statt Weiterschalten.** `/vehicle hupe` und `/vehicle farbe` ohne Wert zeigen eine
  Auswahl: Java eine anklickbare Chat-Liste, Bedrock (Geyser) das Formular aus `QuickMenu`. Das Auto-Menü im `/menu`
  ist genauso aufgeteilt („Losfahren“, „Farbe wählen“, „Hupe wählen“). Beim Wählen spielt `VehicleListener#previewHorn`
  die Hupe nur dem Spieler vor (Noten per `runOnLater` am Spieler).
- **Nachtrag (3.9.3): Englisch, nichts doppelt** (User, 2026-12-19). Unterbefehle nur `color` und `horn`, Werte nur
  englisch (`red`, `light_blue` …, `classic`, `siren` …); angezeigt wird in Chat-Liste und Menü weiter deutsch
  (`messages.json`). Farben nur über `/vehicle color <color>`: direkt hinter `/vehicle` schlägt Brigadier nur `color`
  und `horn` vor. Gespeicherte Hupen (deutsch oder englisch) versteht `HornKind.parse` weiter.
- **Konsequenzen:** Andere Tonfolgen nur per Konfiguration; eine neue Art braucht einen Eintrag in `HornKind`, ein Feld
  in `VehicleObject.Horns`, einen Fall in `VehicleConfig.horn` und einen Text in `messages.json` (dazu einen Sound im
  Resource Pack, ADR-040). Ein Sound-Name, den der Client nicht kennt, bleibt stumm (der Server prüft nur die Form).
- **Status:** akzeptiert

## ADR-040: Eigene Hupen-Sounds aus dem Resource Pack (3.9.1)

- **Kontext:** Notenblock-Tonfolgen klingen nur ungefähr nach Martinshorn, Schiffshorn oder Fahrradklingel. Wunsch
  (User, 2026-12-19): echte Sounddateien über das Resource Pack. Wer das Pack nicht hat, hört einen eigenen Sound gar
  nicht.
- **Entscheidung (User, 2026-12-19, freigegeben):**
  - Das Pack bringt sechs synthetisch erzeugte Sounds `cyberente:vehicle/horn.<art>` mit (`scripts/generate_sounds.py`, Mono-Ogg,
    Java `sounds.json`, Bedrock `sound_definitions.json` unter demselben Namen, den Geyser unverändert durchreicht).
  - `vehicle.json` bekommt je Hupe `packSound` (Standard `cyberente:vehicle/horn.<art>`, `""` = nur Tonfolge). Ältere Dateien
    ohne den Schlüssel bekommen ihn beim Start ergänzt, ohne neue `configVersion`.
  - `platform/ResourcePackPlayers` merkt sich, wer das Pack hat: Bedrock-Spieler immer, Java-Spieler nach
    `PlayerResourcePackStatusEvent` `SUCCESSFULLY_LOADED` (Pack vom Updater oder aus `server.properties`). Von Hand
    installierte Packs sieht der Server nicht – diese Spieler hören die Tonfolge.
  - `vehicles/HornSpeaker` spielt je Zuhörer: mit Pack einmal den Pack-Sound im ersten Tick, sonst die Noten. Zuhörer
    sind die Spieler, die den Sitz des Autos sehen (`getTrackedBy`), und seine Fahrgäste, begrenzt auf 16 Blöcke je
    Lautstärke – keine Welt-Abfrage, damit Folia-sicher im Region-Thread des Autos.
- **Nachtrag (3.9.2):** Die Sounds heißen nach dem Hauptbefehl `/vehicle` jetzt `cyberente:vehicle/horn.<art>` (Pack
  3.0.4, Wunsch des Users), damit weitere Fahrzeug-Sounds dazu passen. `vehicle.json` `configVersion` 2 benennt die
  Standardwerte aus 3.9.1 um, eigene Werte bleiben. Java und Bedrock brauchen weiter je eine Datei (`sounds.json`,
  `sound_definitions.json`); beide erzeugt `generate_sounds.py` aus derselben Liste.
- **Nachtrag (3.9.3):** Die Melodie ist länger (La Cucaracha zweimal, 51 Ticks = 2,5 s), als Pack-Sound (Pack 3.0.5) und als
  Tonfolge, damit die Sperrzeit zum Sound passt. `configVersion` 3 ersetzt nur die alte Standard-Melodie.
- **Konsequenzen:** Sperrzeit und Vorschau richten sich weiter nach der Tonfolge; die Sounddatei sollte etwa so lang
  sein. Neue Pack-Sounds wirken erst mit einem Pack-Release. Fällt das Pack auf dem Client weg (`DISCARDED`, Fehler),
  wird wieder die Tonfolge gespielt.
- **Status:** akzeptiert

## ADR-041: Automodelle und gespeicherte Auto-Wahl (3.9.4)

- **Kontext:** Wunsch (User, 2026-12-19): mehr Automodelle, angelehnt an bekannte Autos (Ferrari, BMW, VW). Modell,
  Farbe und Hupe sollen per `/car` gewählt und gespeichert werden; `/car` allein fährt dann damit los. Das Menü soll
  dazu passen.
- **Entscheidung:**
  - Fünf Modelle ohne Markennamen und Logos: `classic`, `sports` (offen, Heckflügel), `sedan` (lang, Zierleiste),
    `compact` (kurz, rund, Kotflügel), `van` (Bus mit Fensterband). Deutsche Namen in `messages.json`
    (`vehicle.model.name.<id>`).
  - Die Maße stehen in `src/main/resources/storage/car-models.json` (feste Plugin-Daten, nur in der Jar, wie
    `help.json`): Quader mit Rolle (`body` = gewählte Farbe, `glass`, `wheel`, `black`, `trim`, `headlight`,
    `taillight`), Mitte und Größe. `vehicles/CarModels` lädt sie, `CarModel` baut daraus die Block-Displays. Das
    Resource Pack hat eine Kopie (`scripts/car_models.json`) und erzeugt daraus die Bedrock-Modelle – Java und Bedrock
    können nicht mehr auseinanderlaufen. `CarModelsTest` prüft u. a., dass kein fester Quader im Kopf des Fahrers liegt
    und die Modelle in die Grenzen der Java-Item-Modelle passen.
  - Bedrock-Item: `cyberente:car_<farbe>` für das klassische Auto (Namen wie bisher, ältere Packs gehen weiter),
    `cyberente:car_<modell>_<farbe>` für die neuen (ab Pack 3.0.6).
  - Modell und Farbe liegen wie die Hupe im PersistentDataContainer des Spielers (`cyberente:car_model`,
    `cyberente:car_color`); unbekannte Werte fallen auf `classic` bzw. `red` zurück. `/vehicle color <color>` fährt
    nicht mehr los, sondern speichert und lackiert ein Auto, in dem man sitzt, sofort um. Ein neues Modell gilt ab dem
    nächsten Auto (die Quader sind zu verschieden, um sie während der Fahrt zu tauschen).
  - Auto-Menü: oben die aktuelle Wahl, Knöpfe Losfahren, Modell wählen, Farbe wählen, Hupe wählen; nach Modell- oder
    Farbwahl zurück ins Auto-Menü.
- **Nachtrag (3.9.5, Wunsch des Users):** Jedes Modell hat eine eigene Höchstgeschwindigkeit (`vehicle.json`
  `modelMaxSpeedKmh`, Standard Sportwagen 72, Limousine 54, Klassisch 43,2, Kleinwagen 36, Bus 32,4 km/h; `configVersion` 4
  übernimmt ein geändertes `maxSpeedKmh` für das klassische Auto); die Beschleunigung wächst mit, sodass jedes Modell
  in etwa 2 s oben ist. Mitfahrer: `car-models.json` hat je Modell `driver` (Fahrer links) und `passengers` (Plätze
  x, z). Der Fahrersitz trägt das Modell, die Quader sind um den Fahrerplatz verschoben (Bedrock-Geometrie ebenso,
  Pack 3.0.7). Jeder Mitfahrer-Platz ist ein eigenes unsichtbares Baby-Schwein, das jeden Tick per Velocity an seinen
  Platz neben dem Fahrersitz geschoben wird (kein Teleport je Tick, Folia erlaubt nur async; weit weg → `teleportAsync`).
  Rechtsklick auf einen Sitz, den Fahrer oder einen Mitfahrer setzt den Klickenden auf den ersten freien Platz;
  Aussteigen eines Mitfahrers lässt das Auto stehen. Gedreht wird um den Fahrersitz.
- **Nachtrag (3.9.6):** Beim Lenken flackerten die Block-Displays (neuer Entity-Yaw jeden Tick, Clients springen
  hart). Die Displays behalten jetzt ihren Yaw vom Spawnen und drehen über ihre Transformation (`CarModel#turn`,
  Drehung + gedrehte Verschiebung), die Clients über 2 Ticks interpolieren.
- **Konsequenzen:** Neue Modelle brauchen ein Pack-Release (Bedrock); ohne passendes Pack sehen Bedrock-Spieler das
  neue Modell nicht. Ändert sich `car-models.json`, muss die Kopie im Pack nachgezogen und `generate:car` ausgeführt
  werden. Die Sitz-Physik (Schwein, Hitbox) ist für alle Modelle gleich.
- **Status:** akzeptiert

## ADR-043: Auto auf Java als Item-Model aus dem Pack

- **Kontext:** Das Auto bestand für Java-Spieler aus bis zu 20 Block-Displays. Das Pack hat das ganze Auto schon als
  Item-Model (`cyberente:car_<modell>_<farbe>`), das Pack ist auf dem Server aber nicht Pflicht.
- **Entscheidung (User, 2026-12-20):** Beides je nach Pack. Jedes Auto bekommt ein `ItemDisplay` mit dem Item-Model
  (`FIXED`, `CarModel#packTransformation`), standardmäßig unsichtbar. Hat ein Java-Spieler das Pack geladen
  (`PlayerResourcePackStatusEvent`, auch für Autos, die schon fahren), zeigt `Car#showTo` ihm das Item-Display und
  blendet die Block-Displays aus; lehnt er ab oder scheitert das Laden, gilt wieder die Block-Ansicht.
- **Konsequenzen:** Spieler ohne Pack sehen das Auto wie bisher. Mit Pack zeichnet der Client ein Modell statt vieler.
  Die Lichter leuchten im Item-Model nicht extra. Der Renderer dreht Item-Displays um 180°; darauf beruht die Lage
  des Modells.

## ADR-044: Mond als Survival-Welt mit Raumstation, Raumauto und Mondkühen

- **Kontext (User, 2026-12-22):** Der Mond soll Survival sein, mit Erzen, einer großen Raumstation, einem kleinen
  schnellen Raumauto und Kühen mit Helm. Die bestehende Mondwelt bleibt.
- **Entscheidung:**
  - Der Mond setzt Survival, der Mars bleibt Creative. Wer sich im Creative auf dem Mond ausgeloggt hat, wird beim
    nächsten Join einmal umgestellt (`moon/MoonRules`).
  - Gelände und Oberflächenhöhe: siehe ADR-046 (ersetzt die unveränderte Höhe und die bleibende Mondwelt). Neue
    Chunks bekommen Tiefenschiefer mit Erzen und Tunnel. Kein Sauerstoffsystem.
  - Raumstation (`moon/station`): einmal pro Mondwelt, auch in bestehenden. Steht am Spawn schon etwas, das nicht
    natürlich ist, wird ein freier Platz in der Nähe gesucht; es wird nie etwas überbaut. Merker im PDC der Welt.
  - Mondkühe (`moon/MoonCows`) erscheinen in der Nähe von Spielern statt beim Generieren, sonst gäbe es in alten Chunks
    keine. Clients zeichnen auf Kühen keine Ausrüstung: Der Helm ist ein mitreitendes Glas-Display (`CowHelmet`), für
    Bedrock ein Rüstungsständer mit `cyberente:cow_helmet` aus dem Pack (ab 3.0.8).
  - Das Raumauto (`rover`) fährt überall, in Weltraumwelten mit `modelSpaceSpeedKmh` (Standard 100 km/h).
- **Konsequenzen:** Mond und Mars gehören in getrennte Welt-Gruppen. Die Station ist nicht geschützt (seit ADR-066 doch).
- **Status:** akzeptiert

## ADR-045: Zufallsrezepte-Welt mit fester Vertauschung

- **Kontext:** In einer eigenen Welt soll jedes Rezept etwas anderes ergeben ([Konzept](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/random-recipes.md)).
- **Entscheidung:**
  - Die Ergebnisse aller Rezepte werden mit einem Seed gemischt und reihum abgebildet. So entsteht nichts, was vorher
    nicht herstellbar war, und die Zuordnung bleibt bis zum nächsten `/recipes reshuffle` gleich.
  - Getauscht werden Werkbank, 2×2-Feld und Crafter. Shift-Klick wird abgelehnt, der Server würde sonst das normale
    Ergebnis ausgeben.
  - Sonderrezepte (`ComplexRecipe`) bleiben normal, damit Inhalt und Daten der Zutaten nicht verloren gehen (User,
    2026-12-24: Färben und Reparieren normal lassen).
  - Endertruhen und Portale sind in Zufallswelten gesperrt (User, 2026-12-24), sonst ließen sich Items trotz eigener
    Welt-Gruppe mitnehmen.
- **Konsequenzen:** Neue Rezepte (Minecraft-Update, andere Plugins, Datapacks) ändern den Pool und damit die Zuordnung;
  Entdeckungen, die nicht mehr passen, werden nicht mehr angezeigt. Das Rezeptbuch zeigt weiter die normalen Ergebnisse.
- **Status:** akzeptiert

## ADR-046: Mond mit Kratern, eigenen Biomen, Meteoroiden und Abwehr-Laser

- **Kontext (User, 2026-12-25):** Der Mond soll mehr wie ein Mond aussehen (Hügel, Krater), eigene Biome mit
  Strukturen und schwarzem Himmel haben und ab und zu Meteoroiden abbekommen, die ein baubarer Laser abwehrt.
- **Entscheidung:**
  - Neues Gelände (`moon/terrain`): Hügel und Krater in drei Größen, nur aus dem Seed; um 0/0 ruhiges Hochland für die
    Station. Weil sich die Oberflächenhöhe ändert, wird eine bestehende Mondwelt neu angelegt (ersetzt diesen Punkt
    aus ADR-044).
  - Vier eigene Biome aus einem Datapack im Jar (`moon-datapack/`), geladen vom Paper-Bootstrapper
    (`CyberEnteBootstrap`): Eigene Biome lassen sich nur registrieren, bevor die Registries eingefroren werden. Fehlt
    das Datapack, nimmt der Mond ein Vanilla-Biom (`END_BARRENS`).
  - Strukturen (`moon/structures`) entstehen mit neuen Chunks, je Biom eine eigene Auswahl (seit ADR-047 aus dem
    Datapack).
  - Meteoroid (`moon/meteor`) als Block-Display, das am Einschlagort steht und sich nur per Transformation bewegt: keine
    Teleports, auf Folia läuft alles in der Region des Einschlags.
  - Einschläge nur auf natürlichem Boden ohne Gebautes in der Nähe. Ausnahme: Ein bereiter Laser deckt den Ort ab,
    dann kommt der Meteoroid und wird abgeschossen.
  - Abwehr-Laser (`moon/laser`): Schmelzofen als Block, per Block-Entity-PDC markiert. Die Köpfe sind nicht persistent
    und werden beim Chunk-Load neu gespawnt.
- **Konsequenzen:** Nach dem Update ist ein kompletter Neustart nötig, die Mondwelt wird vom Betreiber neu angelegt und
  darf danach nicht ohne das Plugin geöffnet werden. Das Laser-Modell kommt mit dem Resource Pack 3.0.9, ohne
  Pack zeigen Block-Displays den Kopf.
- **Status:** akzeptiert

## ADR-047: Mond-Strukturen als Datapack-Strukturen

- **Kontext (User, 2026-12-25):** Die Strukturen des Mondes sollen sich mit `/locate` finden lassen. Das geht nur mit
  Strukturen, die das Spiel selbst kennt; bisher setzte sie ein Populator des Plugins.
- **Entscheidung:**
  - Die fünf Strukturen stehen im Datapack der Jar (`moon-datapack/`): Struktur, Pool, Biom-Tag und Beutetabelle als
    JSON, ein gemeinsames Structure-Set (alle 14 Chunks, Häufigkeit 0,8). Der Populator entfällt.
  - Die Vorlagen (`.nbt`) schreibt der Build aus den Bauplänen in Java (`src/generator`, Task
    `generateMoonTemplates`); sie liegen nicht im Git, und die Baupläne sind nicht mehr Teil der Plugin-Jar.
  - `MoonGenerator` erlaubt dem Spiel Strukturen samt Dekorationsschritt (dort baut das Spiel sie; ohne ihn findet
    `/locate` sie, aber es steht nichts) und nennt ihm die Geländehöhe. `StructureSites` hält die Station
    (10 Chunks um 0/0) und steilen Boden frei, weil das Datapack beides nicht kann.
- **Konsequenzen:** Die Strukturen werden zufällig gedreht und nicht mehr mit Säulen unterfüttert. Ein Fehler im
  Datapack verhindert den Serverstart, deshalb vor einem Release auf dem Testserver starten. In bestehenden Chunks
  ändert sich nichts; Standorte und Beute sind in neuen Chunks anders als mit 3.10.0.
- **Status:** akzeptiert

## ADR-048: UFO für den Flug zwischen Erde und Mond

- **Kontext (User, 2026-12-25):** Ein UFO soll zwischen Erde und Mond fliegen, mit Animation, wie ein Raumschiff; die
  Unterseite soll sich drehen. Per Rückfrage: craftbar, selbst steuerbar und mit automatischem Flug, Landung an der
  Station bzw. am Startplatz, Mehrsitzer mit Modell im Resource Pack.
- **Entscheidung:**
  - Das UFO (`vehicles/Ufo*`) ist wie ein Auto gebaut: ein unsichtbarer Sitz ohne Schwerkraft trägt Pilot und Displays,
    Mitflieger-Sitze folgen per Velocity. Rumpf und Unterseite sind getrennte Displays, die Unterseite dreht sich über
    interpolierte Transformationen (Pack: `cyberente:ufo`, `cyberente:ufo_ring`; Bedrock: ein Item mit Animation).
  - Es existiert nur mit Pilot. Das Item (Netherstern mit PDC) wird beim Einsteigen verbraucht und beim Aussteigen
    zurückgegeben; eine Marke am Spieler sorgt dafür, dass er es nach Quit, Absturz oder Neustart beim Join bekommt.
  - Reise (`UfoTrip`, `UfoFleet`): Hochdrehen, Aufstieg über die Welt hinaus, dann verschwindet das UFO, die Spieler
    wechseln per `teleportAsync` die Welt (Entities mit Mitfahrern können das nicht), und ein neues UFO bringt sie
    hinunter. Start mit der Taste für Hände tauschen oder durch Fliegen über den Himmel.
  - Erde ist die Hauptwelt des Servers, Mond die erste Welt mit Mond-Generator (Annahme, vom User nicht bestätigt).
    Von anderen Welten aus gibt es keine Reise.
- **Konsequenzen:** Wer in der Luft aussteigt oder die Welt wechselt, sinkt 60 Sekunden langsam. Auf Folia meldet der
  Server den Weltwechsel nicht (`PlayerChangedWorldEvent`): Die Mond-Schwerkraft greift dort nach einer
  Reise nicht, wie bei jedem anderen Weltwechsel auch (Welt-Inventare: ADR-050). Das Modell kommt mit
  dem Resource Pack 3.0.10.
- **Status:** akzeptiert, Bedienung und Reise ersetzt durch ADR-063

## ADR-053: Hühner und Zufallsrezepte in CyberEnte-Space, Datenbank für andere Plugins

- **Kontext (User, 2026-12-26):** Hühner und Zufallsrezepte sollen nach Space, `/gm`, `/heal`, `/feed` und `/god` müssen
  nicht umziehen. Space soll über CyberEnte auf die Datenbank zugreifen können.
- **Entscheidung:**
  - CyberEnte 3.10.9 enthält beides nicht mehr, Space 0.1.2 bringt es mit eigenen Schaltern (`chicken`, `chicken_reward`,
    `recipes`).
  - CyberEnte ist für Space die Brücke zu allem Internen. Fehlt ein Zugang, kommt er in CyberEnte dazu.
  - `Databases#openFor` öffnet für ein Plugin die Datenbank aus `mysql.json` mit dessen eigenen Entities.
- **Umsetzung:**
  - `randomRecipes` und `recipeSeed` bleiben in der `worlds.json` von CyberEnte, die Entdeckungen am selben Schlüssel im
    Spieler. So bleibt jede Vertauschung gleich.
  - Jedes Plugin bekommt eine eigene Verbindung statt Platz in der von CyberEnte: Eine fehlerhafte Tabelle oder eine
    langsame Abfrage dort trifft dann weder Homes noch Inventare, und es kann sich nach dem Start anmelden.
- **Konsequenzen:** Ohne Space gelten in einer Zufallsrezepte-Welt normale Rezepte, Endertruhen und Portale sind offen.
  Space 0.1.2 schaltet sich mit älterem CyberEnte ab. Jedes Plugin mit Datenbank braucht bis zu 4 Verbindungen mehr.
- **Status:** akzeptiert, auf Paper 26.2 mit MariaDB und einem simulierten Spieler getestet

## ADR-054: Erste Mission mit Mondkristallen, eigener Erzblock

- **Kontext (User, 2026-12-27):** Die erste Mission ist Erz sammeln auf dem Mond: ein neuer Erzblock, Annahme und Abgabe bei
  einer Figur in der Station, Items, Erfahrung und eine eigene Währung als Belohnung, jeder für sich in Stufen.
- **Entscheidung:**
  - Space 0.1.3 bringt Mondkristall-Erz, den Missionsleiter und `/missions`, abschaltbar mit `missions`.
  - Fortschritt und Sternpunkte stehen in `space_missions` und `space_points`, den ersten eigenen Tabellen von Space.
  - Die Zahlen (8, 16, 32 Kristalle, Belohnungen, Häufigkeit) und der Name „Sternpunkte“ sind Vorschläge und stehen im Code.
- **Umsetzung:**
  - Der Erzblock ist ein Pilzstiel ohne Rinde auf allen Seiten, nur diesen Zustand zeigt das Pack (ab 3.0.11) als Erz. Er ändert
    sich durch Nachbarblöcke nicht. Ein Attribut am Spieler bremst den Abbau auf das Tempo von Eisenerz.
  - Geyser liest Blöcke nur im Format 1, Items stehen im Format 2. Deshalb gibt es im Pack eine zweite Datei,
    `geyser_block_mappings.json`. Der Updater installiert sie ab CyberEnte 3.10.10 mit und holt sie nach, wenn sie fehlt.
  - Der Missionsleiter wird nicht in der Welt gespeichert, sondern erscheint mit seinem Chunk. So steht nie ein zweiter da.
  - Eine fertige Mission wird mit offener Belohnung gespeichert. Wer vorher geht, bekommt sie beim nächsten Besuch.
- **Konsequenzen:** Kristalle gibt es nur in Mond-Chunks, die nach dem Update entstehen. Ein Pilzstiel, der rundum von
  Pilzstielen umgeben war, sieht mit dem Pack überall wie das Erz aus, gibt aber nur auf dem Mond Kristalle.
- **Status:** akzeptiert, auf Paper 26.2 mit MariaDB und einem simulierten Spieler getestet

## ADR-063: UFO wie ein Auto, Raumanzug, Mars als Survival-Welt, Menüs als Kiste

- **Entscheidung (User, 2026-12-27):** Das UFO steht wie ein Auto in der Welt und fliegt per Auswahl zu Erde, Hauptstation (Lobby),
  Mond und Mars; es landet auf einer gebauten Landestation. Schlagen löst einen Blitz aus, dauerhaftes Schlagen zieht Spieler hoch.
  Der Raumanzug beruht auf Netherit und baut schneller ab. Der Mars wird Survival. In den Stationen ist normale Schwerkraft, der Mond
  zeigt Tag- oder Nachtseite. Menüs gibt es als Fenster oder Kiste.
- **Umsetzung:** UFO und Auto teilen sich `Fleet` und `Vehicle`. `StationAir` kennt die Räume der fertigen Stationen. `DayNight#addSky`
  lässt andere Plugins die Leiste an einem Ort ersetzen. `MenuDialogs` zeigt ein Menü als Kiste (`MenuStyle`, am Spieler gespeichert),
  wenn es keine Eingabefelder hat.
- **Konsequenzen:** Der Raumanzug braucht das Pack 3.0.14, sonst ist er am Körper unsichtbar. Wer auf dem Mars noch Creative hatte,
  wechselt beim nächsten Betreten zu Survival.
- **Annahmen, nicht bestätigt:** Rezept des Anzugs, +50 % Tempo, Seitenwechsel alle 1000 Blöcke, Menü-Wahl je Spieler.
- **Status:** umgesetzt, mit simulierten Spielern auf Paper getestet. Offen: echte Clients

## ADR-064: Fahrzeuge statt Autos, Boote

- **Entscheidung (User, 2026-12-27):** Es gibt verschiedene Fahrzeuge, auch Boote. Der Befehl heißt `/vehicle`, ohne deutschen Namen (User, 2026-12-28);
  `/auto` und `/car` gibt es nicht mehr. `/server` benutzen nur OPs.
- **Umsetzung:** Boote sind Modelle mit `"kind": "boat"` in `vehicle-models.json`, damit gelten Farben, Hupen, Sitze und Pack-Modelle ohne
  eigenen Code. `BoatFloat` hält sie an der Oberfläche. Der Schalter `car` in der `config.json` von Space wird zu `vehicle`.
- **Konsequenzen:** Technische Namen bleiben (`cyberente:car_…`, `car_model` am Marker, Klassen `Car*`), sonst wären stehende Autos und
  Items weg und die Java-Mod würde sie nicht erkennen.
- **Annahmen, nicht bestätigt:** drei Boote (Rennboot, Motorboot, Fischerboot), ihr Tempo und Rezept; NPCs für den Serverwechsel
  funktionieren weiter für alle.
- **Status:** umgesetzt, auf einem Testserver geprüft. Offen: Fahren mit echten Clients

## ADR-066: Luft in Räumen, geschützte Zonen, UFO-Strahl mit Modus

- **Entscheidung (User, 2026-12-27):** Räume auf Mond und Mars haben Luft, durch ein Loch entweicht sie mit Partikeln, geschlossen kommt sie
  zurück; das gilt auch für selbst gebaute Räume. Stationen sind geschützt, Admins schalten das Bauen mit `/build` ein. Von der
  Landebahn führt ein Gang in die Mondbasis. Beim UFO macht Linksklick einen Blitz mit Schaden, Rechtsklick zieht Spieler hinein oder
  hält Tiere in der Schwebe. Missionen zeigen Ziel und Abgabe.
- **Umsetzung:** `AirScan` sucht den Raum um den Spieler ab, statt Räume zu speichern. Geschützt sind die Gebäude mit 30 Blöcken
  darum, darin ist alles fest (User, 2026-12-28). `BuildMode` gilt für Stationen und Lobby. Der Pilot hat im UFO ein unsichtbares `Interaction`-Entity vor sich, sonst schickt
  Java bei einem Rechtsklick mit leerer Hand nichts.
- **Konsequenzen:** Die Permission `cyberente.lobby.build` heißt jetzt `cyberente.build`. Der Gang entsteht auch in vorhandenen Welten, wenn
  auf dem Weg nichts von Spielern steht.
- **Annahmen, nicht bestätigt:** Ein Raum braucht eine Tür, sonst hätte jede Höhle Luft; die Luft reicht nach einem Loch 10 Sekunden; die offene
  Garage hat keine; der Blitz nimmt drei Herzen; Meteoroiden machen keine Löcher in die Station.
- **Status:** umgesetzt, mit simulierten Spielern geprüft. Offen: echte Clients

## ADR-069: Flaggen in CyberEnte-Space

- **Entscheidung (User, 2026-12-28):** CyberEnte ist nur für Grundlegendes, alle Extras gehören nach Space. Die Flaggen ziehen mit Code, Hilfe und Schalter um.
  Gesetzte Flaggen bleiben, und wo sie an waren, bleiben sie an.
- **Umsetzung:**
  - Tabelle `flags`, Schlüssel der Items, `cyberente:flag`, Rechte und Befehle heißen wie vorher.
  - Space übernimmt Schalter, Grenzen und `flags.json` einmal aus dem Ordner von CyberEnte. Das Zeichen dafür ist seine `flag-settings.json`: eine eigene
    Datei, weil ein älteres Space fremde Abschnitte aus seiner `config.json` entfernt. CyberEnte behält die alten Werte, und `MovedTexts` gibt geänderte Texte weiter.
  - Kennt der Schalter-Enum von CyberEnte `flags` noch (bis 3.11.6), lässt Space ihm die Flaggen und übernimmt erst nach dessen Update.
  - Space bis 0.2.10 fragt beim Start nach `getFlagRegistry()` und startet sonst nicht. Dafür bleibt in CyberEnte eine leere `FlagRegistry`.
- **Konsequenzen:** Mit neuem CyberEnte und altem oder ohne Space ruhen die Flaggen, gelöscht wird nichts. Wird in dieser Zeit eine Welt gelöscht, bleiben ihre
  Einträge in der Tabelle. Die leere `FlagRegistry` kann weg, wenn kein Server mehr Space 0.2.10 hat und Space ein CyberEnte ohne Flaggen verlangt.
- **Status:** umgesetzt, noch nicht veröffentlicht
