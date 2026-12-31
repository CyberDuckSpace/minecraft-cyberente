# Architektur-Entscheidungen (ADR)

Format: Kontext → Entscheidung → Konsequenzen. Datum: 2026-11-29.

## Übersicht

„–“: Im ADR steht kein Status.

| Nr. | Titel | Status |
|---|---|---|
| [001](#adr-001-ein-scheduler-interface-für-paper-und-folia) | Ein Scheduler-Interface für Paper und Folia | – |
| [002](#adr-002-capability-checks-statt-folia-flag) | Capability-Checks statt Folia-Flag | – |
| [003](#adr-003-constructor-injection-statt-service-locator) | Constructor Injection statt Service-Locator | – |
| [004](#adr-004-datenbank-nur-asynchron) | Datenbank nur asynchron | – |
| [005](#adr-005-ein-chicken-listener-belohnung-konfigurierbar) | Ein Chicken-Listener, Belohnung konfigurierbar | – |
| [006](#adr-006-ci-absichern-statt-entfernen) | `/ci` absichern statt entfernen | – |
| [007](#adr-007-shutdown-reihenfolge) | Shutdown-Reihenfolge | – |
| [008](#adr-008-eigener-db-executor-statt-taskscheduler) | Eigener DB-Executor statt TaskScheduler | – |
| [009](#adr-009-atomare-hql-updates) | Atomare HQL-Updates | – |
| [010](#adr-010-chat-renderer-statt-cancel--rebroadcast) | Chat-Renderer statt Cancel + Rebroadcast | – |
| [011](#adr-011-minimessage-im-spieler-chat--style-tags-für-alle-voller-satz-für-ops) | MiniMessage im Spieler-Chat – Style-Tags für alle, voller Satz für OPs | akzeptiert |
| [012](#adr-012-permission-defaults) | Permission-Defaults | akzeptiert |
| [013](#adr-013-sitz-schweine-und-auto-boote-nicht-persistent) | Sitz-Schweine und Auto-Boote nicht persistent | akzeptiert |
| [014](#adr-014-namensregeln-für-homes-und-welten) | Namensregeln für Homes und Welten | akzeptiert |
| [015](#adr-015-canvas-unterstützung-für-welten-management-ohne-build-dependency) | Canvas-Unterstützung für Welten-Management ohne Build-Dependency | akzeptiert |
| [016](#adr-016-auto-aus-sitz-schwein-block-displays-und-server-steuerung) | Auto aus Sitz-Schwein, Block-Displays und Server-Steuerung | akzeptiert |
| [017](#adr-017-flaggen-aus-block-display-spalten-daten-in-der-db) | Flaggen aus Block-Display-Spalten, Daten in der DB | akzeptiert |
| [018](#adr-018-farbige-schilder-mit--codes-und-style-tags) | Farbige Schilder mit `&`-Codes und Style-Tags | akzeptiert |
| [019](#adr-019-spieler-statistiken--eigene-werte-für-alle-fremde-nur-für-ops) | Spieler-Statistiken – eigene Werte für alle, fremde nur für OPs | akzeptiert |
| [020](#adr-020-todesnachrichten-über-den-schadenstyp) | Todesnachrichten über den Schadenstyp | akzeptiert |
| [021](#adr-021-befehle-über-paper-brigadier-statt-commandmap) | Befehle über Paper-Brigadier statt CommandMap | akzeptiert |
| [022](#adr-022-spielertexte-in-messagesjson-hilfe-themen-in-helpjson) | Spielertexte in `messages.json`, Hilfe-Themen in `help.json` | akzeptiert |
| [023](#adr-023-schnellmenü-als-paper-dialog-quick-actions-über-ein-datapack) | Schnellmenü als Paper-Dialog, Quick Actions über ein Datapack | akzeptiert |
| [024](#adr-024-paper-plugin-paper-pluginyml) | Paper-Plugin (`paper-plugin.yml`) | akzeptiert |
| [025](#adr-025-updater-über-github-releases) | Updater über GitHub-Releases | akzeptiert |
| [026](#adr-026-updater-für-fremd-plugins-und-resource-pack-cyberente-restart-320) | Updater für Fremd-Plugins und Resource Pack, `/cyberente restart` (3.2.0) | akzeptiert |
| [027](#adr-027-automatische-updates-per-autoupdate-am-eintrag-prüfung-alle-480-minuten-320) | Automatische Updates per `autoUpdate` am Eintrag, Prüfung alle 480 Minuten (3.2.0) | akzeptiert |
| [028](#adr-028-geheimnisse-für-private-quellen-quellen-url-und-geysermc-320) | Geheimnisse für private Quellen, Quellen `url` und `geysermc` (3.2.0) | akzeptiert |
| [029](#adr-029-resource-pack--prompt-in-updaterjson-neu-auch-bei-geänderter-sha-1-320) | Resource Pack – Prompt in `updater.json`, neu auch bei geänderter SHA-1 (3.2.0) | akzeptiert |
| [030](#adr-030-automatische-updates-mit-pre-release-schalter-automatischer-neustart-schalter-per-befehl) | Automatische Updates mit Pre-Release-Schalter, automatischer Neustart, Schalter per Befehl | akzeptiert |
| [031](#adr-031-fehlende-plugins-installieren-installmissing-340) | Fehlende Plugins installieren (`installMissing`, 3.4.0) | akzeptiert |
| [032](#adr-032-installmissing-nur-für-den-kern-befehl-dafür-übersicht-der-update-befehle-350) | `installMissing` nur für den Kern, Befehl dafür, Übersicht der Update-Befehle (3.5.0) | akzeptiert |
| [033](#adr-033-backups-aufräumen-cyberente-update-info-check-installiert-automatisch-360) | Backups aufräumen, `/cyberente update info`, `check` installiert automatisch (3.6.0) | akzeptiert |
| [034](#adr-034-server-software-paperfolia-per-befehl-aktualisieren-370) | Server-Software (Paper/Folia) per Befehl aktualisieren (3.7.0) | akzeptiert |
| [035](#adr-035-einstellbare-werte-in-configjson-380) | Einstellbare Werte in `config.json` (3.8.0) | akzeptiert |
| [036](#adr-036-teleport--und-op-befehle-spawn-tp-tpa-god-vanish--380) | Teleport- und OP-Befehle (`/spawn`, `/tp`, `/tpa`, `/god`, `/vanish` …, 3.8.0) | akzeptiert |
| [037](#adr-037-hupe-als-tonfolge-mit-zwei-arten-380) | Hupe als Tonfolge mit zwei Arten (3.8.0) | akzeptiert |
| [038](#adr-038-kompakte-updater-ausgabe-im-chat) | Kompakte Updater-Ausgabe im Chat | akzeptiert |
| [039](#adr-039-eigene-dateien-vehiclejson-und-worldsjson-391) | Eigene Dateien `vehicle.json` und `worlds.json` (3.9.1) | akzeptiert |
| [040](#adr-040-eigene-hupen-sounds-aus-dem-resource-pack-391) | Eigene Hupen-Sounds aus dem Resource Pack (3.9.1) | akzeptiert |
| [041](#adr-041-automodelle-und-gespeicherte-auto-wahl-394) | Automodelle und gespeicherte Auto-Wahl (3.9.4) | akzeptiert |
| [042](#adr-042-hikaricp-pool-und-mindest-version-von-extended) | HikariCP-Pool und Mindest-Version von Extended | – |
| [043](#adr-043-auto-auf-java-als-item-model-aus-dem-pack) | Auto auf Java als Item-Model aus dem Pack | – |
| [044](#adr-044-mond-als-survival-welt-mit-raumstation-raumauto-und-mondkühen) | Mond als Survival-Welt mit Raumstation, Raumauto und Mondkühen | akzeptiert |
| [045](#adr-045-zufallsrezepte-welt-mit-fester-vertauschung) | Zufallsrezepte-Welt mit fester Vertauschung | akzeptiert |
| [046](#adr-046-mond-mit-kratern-eigenen-biomen-meteoroiden-und-abwehr-laser) | Mond mit Kratern, eigenen Biomen, Meteoroiden und Abwehr-Laser | akzeptiert |
| [047](#adr-047-mond-strukturen-als-datapack-strukturen) | Mond-Strukturen als Datapack-Strukturen | akzeptiert |
| [048](#adr-048-ufo-für-den-flug-zwischen-erde-und-mond) | UFO für den Flug zwischen Erde und Mond | akzeptiert, Bedienung und Reise ersetzt durch ADR-063 |
| [049](#adr-049-cyberente-space-als-eigenes-plugin-auf-eigenem-server) | CyberEnte-Space als eigenes Plugin auf eigenem Server | akzeptiert, Umzug offen |
| [050](#adr-050-inventare-der-welt-gruppen-in-der-datenbank) | Inventare der Welt-Gruppen in der Datenbank | akzeptiert |
| [051](#adr-051-invsee-auch-offline-kopien-in-der-datenbank) | `/invsee` auch offline, Kopien in der Datenbank | akzeptiert |
| [052](#adr-052-auto-ufo-mond-und-mars-nur-noch-in-cyberente-space-jede-funktion-schaltbar) | Auto, UFO, Mond und Mars nur noch in CyberEnte-Space, jede Funktion schaltbar | akzeptiert |
| [053](#adr-053-hühner-und-zufallsrezepte-in-cyberente-space-datenbank-für-andere-plugins) | Hühner und Zufallsrezepte in CyberEnte-Space, Datenbank für andere Plugins | akzeptiert |
| [054](#adr-054-erste-mission-mit-mondkristallen-eigener-erzblock) | Erste Mission mit Mondkristallen, eigener Erzblock | akzeptiert |
| [055](#adr-055-cyberente-core-statt-extended-drei-plugins) | CyberEnte-Core statt Extended, drei Plugins | umgesetzt |
| [056](#adr-056-items-ohne-nbtapi-speichern) | Items ohne NBTAPI speichern | umgesetzt |
| [057](#adr-057-alle-funktionen-von-cyberente-schaltbar-worlds-in-space) | Alle Funktionen von CyberEnte schaltbar, `/worlds` in Space | umgesetzt |
| [058](#adr-058-space-coins-in-core) | Space Coins in Core | umgesetzt |
| [059](#adr-059-server-nur-über-die-datenbank-verbinden) | Server nur über die Datenbank verbinden | umgesetzt |
| [060](#adr-060-tabliste-und-seitenleiste-mit-logo) | Tabliste und Seitenleiste mit Logo | umgesetzt |
| [061](#adr-061-eigenes-geld-je-server-gemeinsame-bank) | Eigenes Geld je Server, gemeinsame Bank | umgesetzt |
| [062](#adr-062-nur-core-installieren-jedes-plugin-mit-eigenem-ordner) | Nur Core installieren, jedes Plugin mit eigenem Ordner | – |
| [063](#adr-063-ufo-wie-ein-auto-raumanzug-mars-als-survival-welt-menüs-als-kiste) | UFO wie ein Auto, Raumanzug, Mars als Survival-Welt, Menüs als Kiste | umgesetzt |
| [064](#adr-064-fahrzeuge-statt-autos-boote) | Fahrzeuge statt Autos, Boote | umgesetzt |
| [065](#adr-065-serverwechsel-führt-in-die-lobby) | Serverwechsel führt in die Lobby | umgesetzt |
| [066](#adr-066-luft-in-räumen-geschützte-zonen-ufo-strahl-mit-modus) | Luft in Räumen, geschützte Zonen, UFO-Strahl mit Modus | umgesetzt |
| [067](#adr-067-ein-aussehen-und-eine-ordnung-für-befehle-menüs-und-texte) | Ein Aussehen und eine Ordnung für Befehle, Menüs und Texte | umgesetzt |
| [068](#adr-068-ein-verbindungspool-im-core) | Ein Verbindungspool im Core | umgesetzt |
| [069](#adr-069-flaggen-in-cyberente-space) | Flaggen in CyberEnte-Space | umgesetzt |
| [070](#adr-070-space-coins-als-item-und-coins) | Space Coins als Item und `/coins` | umgesetzt |
| [071](#adr-071-befehle-beim-passenden-plugin-ein-fenster-für-alle-schalter) | Befehle beim passenden Plugin, ein Fenster für alle Schalter | umgesetzt |
| [074](#adr-074-eigene-daten-je-server-in-der-gemeinsamen-datenbank) | Eigene Daten je Server in der gemeinsamen Datenbank | entschieden |

## ADR-001: Ein Scheduler-Interface für Paper und Folia

- **Kontext:** `ScheduledExecutorService` wurde entfernt; die Executor-Threads besitzen keine Region und fassten trotzdem Entities/Welten an. `Bukkit.getScheduler()` wirft auf Folia.
- **Entscheidung:** `TaskScheduler`-Interface (Strategy) mit einer Implementierung `PaperFoliaTaskScheduler`, die die Region-Scheduler-API nutzt – vorhanden auf Paper und Folia.
- **Konsequenzen:** Ein Codepfad, keine `if (folia)`-Verzweigungen bei Tasks. Jeder Task muss bewusst einem Kontext zugeordnet werden (global/region/entity/async). Delays werden auf ≥ 1 Tick geklemmt.

## ADR-002: Capability-Checks statt Folia-Flag

- **Kontext:** Folia unterstützt World-Erstellung/-Unload und Scoreboard-Teams nicht.
- **Entscheidung:** `ServerPlatform` mit `supportsWorldManagement()` / `supportsScoreboards()`. Betroffene Features werden auf Folia **deaktiviert** (Log bzw. Spielermeldung), auf Paper bleiben sie voll erhalten.
- **Konsequenzen:** `/worlds` (create/unload/generate), `WorldLoader` und das AFK-Prefix sind auf Folia nicht verfügbar.

## ADR-003: Constructor Injection statt Service-Locator

- **Kontext:** `CyberEnte.getInstance()` in ~20 Dateien, mehrere unsynchronisierte Lazy-Singletons.
- **Entscheidung:** `CyberEnte` als Composition Root; Abhängigkeiten werden per Konstruktor übergeben.
- **Konsequenzen:** Explizite Abhängigkeiten, testbarer, keine versteckte Initialisierungsreihenfolge. Konstruktor-Signaturen ändern sich.

## ADR-004: Datenbank nur asynchron

- **Kontext:** DB-Aufrufe und Hibernate-Reconnect blockierten den Main-Thread; Read-Modify-Merge führte zu Lost Updates.
- **Entscheidung:** Repositories liefern `CompletableFuture` und laufen auf einem DB-Executor (siehe ADR-008); Transaktionen mit Rollback über `HibernateConnection.fromTransaction`/`inTransaction`; kein Reconnect nach `close()`.
- **Konsequenzen:** Aufrufer arbeiten mit Callbacks und springen für Welt-/Spieler-Aktionen per `runOn(player)` zurück. Umgesetzt in `580539c`, `4ab4a77`.

## ADR-005: Ein Chicken-Listener, Belohnung konfigurierbar

- **Kontext:** Zwei fast identische Listener liefen gleichzeitig (2 Hühner pro Klick).
- **Entscheidung:** Zusammenführen; gemeinsames Wachstum, Belohnung (Hase/Blitz/Partikel/Loot-Struktur) über Config ein-/ausschaltbar (Template Method / Strategy).
- **Konsequenzen:** Neuer Config-Schlüssel `chickenRewardEnabled` (Default `true`) in `storage.json`; Strategy `ChickenReward` (`NONE` / `RandomChickenReward`); Änderung erfordert Neustart. Umgesetzt in `c6c64c4`.

## ADR-006: `/ci` absichern statt entfernen

- **Kontext:** `/ci` lädt beliebige URLs blockierend im Main-Thread, ohne Größenlimit, für jeden Spieler (DoS/SSRF).
- **Entscheidung:** Async laden mit Timeout, nur http(s), maximale Bildgröße, Permission `cyberente.chatimage`; Rendering-Bugs (verlorene Zeilen, x/y vertauscht) beheben.
- **Konsequenzen:** Spieler ohne Permission (`default: op`) können `/ci` nicht mehr nutzen. Limits: 5 MB Download, max. 4096×4096 Quelle, Ausgabe 1–60 × 1–40; Timeouts 5 s Connect / 10 s Request; private/Loopback/Link-Local/CGNAT-Adressen und Redirects dorthin werden abgelehnt. Umgesetzt in `b89d83b`.

## ADR-007: Shutdown-Reihenfolge

- **Kontext:** Die DB wurde vor dem Stopp der Tasks geschlossen; laufende Tasks lösten einen Reconnect aus (Leak).
- **Entscheidung:** `scheduler.shutdown()` zuerst, dann Entity-Cleanup, AFK/DayNight, `databases.close()` (leert den DB-Executor), Rezepte zurücksetzen. Jeder Schritt einzeln abgesichert. Umgesetzt in `2f1de46`.

## ADR-008: Eigener DB-Executor statt TaskScheduler

- **Kontext:** Der Scheduler wird beim Disable als Erstes gestoppt; über ihn laufende DB-Writes (lastLeave, Playtime) würden abgebrochen.
- **Entscheidung:** `Databases` besitzt einen festen Pool mit 2 Daemon-Threads (`CyberEnte-DB-n`). `close()` wartet bis zu 5 s auf offene Arbeit.
- **Konsequenzen:** Letzte Writes beim Shutdown gehen nicht verloren; parallele DB-Last ist begrenzt. Arbeit nach `close()` schlägt sofort mit `DatabaseUnavailableException` fehl.

## ADR-009: Atomare HQL-Updates

- **Kontext:** Read-Modify-`merge` in getrennten Sessions überschrieb parallele Änderungen (Lost Updates).
- **Entscheidung:** `update SQLPlayer set deaths = deaths + 1 …`, Playtime für alle Online-Spieler in einem `UPDATE … WHERE uuid IN (…)`; `updated` wird explizit gesetzt (HQL-Bulk-Updates umgehen `@PreUpdate`).
- **Konsequenzen:** Kein `savePlayer` mehr; Entities werden nur noch gelesen. Umgesetzt in `2f0540b`.

## ADR-010: Chat-Renderer statt Cancel + Rebroadcast

- **Kontext:** Das Abbrechen und Neu-Senden brach Chat-Signing, Logging und andere Plugins.
- **Entscheidung:** `AsyncChatEvent.renderer(…)`; nur Nachrichten mit „.“-Präfix werden weiter abgebrochen. Umgesetzt in `4c3f4ce`.

## ADR-011: MiniMessage im Spieler-Chat – Style-Tags für alle, voller Satz für OPs

- **Kontext:** Volle MiniMessage im Chat erlaubt `<click:run_command>`, `<hover>`, Selector/NBT-Tags. Auf dem Server gibt es kein Permission-Plugin (z. B. LuckPerms), nur Vanilla-OP.
- **Entscheidung (User):** Normale Spieler: nur Style-Tags (`STYLE_MINI_MESSAGE`: color, decorations, gradient, rainbow, transition, pride, shadow, reset). Mit Permission `cyberente.chat.advanced` (`default: op`, also ohne Permission-Plugin = alle OPs): voller Standard-Tag-Satz (`ADVANCED_MINI_MESSAGE`). Server-Templates setzen Spielerwerte weiterhin per Placeholder ein (`Message.text`).
- **Konsequenzen:** Farbiger Chat für alle; Click/Hover nur für OPs. Ein späteres Permission-Plugin kann die Permission gezielt vergeben.
- **Status:** akzeptiert

## ADR-012: Permission-Defaults

- **Kontext:** Kein Permission-Plugin auf dem Server – `default: op` heißt daher „alle OPs“, `default: true` „alle Spieler“.

- **Entscheidung:** `cyberente.chatimage`, `cyberente.clearchat`, `cyberente.worlds` → `default: op`; `cyberente.ping`, `cyberente.trash`, `cyberente.home`, `cyberente.afk`, `cyberente.vehicle` → `default: true`. `/worlds` prüft die Permission statt `isOp()`. Umgesetzt in `72a6173`, `/vehicle` für alle in `a461615`.
- **Konsequenzen:** `/clearchat`, `/ci`, `/worlds` nur noch für OPs bzw. mit Permission.
- **Nachtrag (PR #10):** für alle (`true`): `cyberente.flag`, `cyberente.sign.color`, `cyberente.seen`, `cyberente.playtime`, `cyberente.death`, `cyberente.info`, `cyberente.deathmessages`. Nur OPs (`op`): `cyberente.flag.give`, `cyberente.stats.others`, `cyberente.info.location`, `cyberente.invsee`, `cyberente.invsee.modify`.
- **Status:** akzeptiert

## ADR-013: Sitz-Schweine und Auto-Boote nicht persistent

- **Kontext:** Auf Folia ist die weltweite Entity-Iteration im `onDisable` nicht erlaubt.
- **Entscheidung:** Seats und Cars werden mit `setPersistent(false)` gespawnt; der Cleanup läuft nur noch auf Paper (`supportsWorldEntityIteration()`).
- **Konsequenzen:** Die Entities werden beim Chunk-Unload nicht gespeichert und verschwinden.
- **Status:** akzeptiert

## ADR-014: Namensregeln für Homes und Welten

- **Entscheidung:** Homes `[\p{L}\p{N}_-]{1,32}`, reservierte Namen `set`/`delete`/`list` abgelehnt (`91388e0`); Welten `[a-z0-9_-]{1,64}`. Gelöscht wird nur ein echter Weltordner: seit 26.1 `<hauptwelt>/dimensions/<namespace>/<schlüssel>/` (Welten per Name liegen unter `minecraft/<name>`, die Vanilla-Dimensionen `overworld`, `the_nether`, `the_end` sind geschützt), sonst ein alter Ordner mit `level.dat` direkt im World-Container. Pfade werden vorher aufgelöst (keine Symlinks nach draußen); geprüft in `CustomWorldCreator#isDeletableWorldFolder`.
- **Konsequenzen:** Bestehende Homes mit anderen Zeichen sind per `/home` nicht mehr erreichbar und müssen bei Bedarf direkt in der DB umbenannt/gelöscht werden.
- **Status:** akzeptiert (Regel gilt überall)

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

## ADR-018: Farbige Schilder mit `&`-Codes und Style-Tags

- **Kontext:** Auf einer Schildzeile ist kaum Platz; MiniMessage-Tags zählen beim Tippen mit. Details: [concepts/colored-signs.md](concepts/colored-signs.md).
- **Entscheidung:** `&`-Codes werden textuell in MiniMessage übersetzt (`LegacyCodes`), danach parst derselbe Style-Parser wie im Chat (`PlayerFormatting.STYLE_MINI_MESSAGE`, ADR-011) – keine Click/Hover-Tags, auch nicht für OPs. Der Rohtext liegt im PDC des Schilds; beim erneuten Öffnen bekommt nur der bearbeitende Spieler eine Kopie mit Rohtext (`sendBlockUpdate`) und dann `openSign`. Permission `cyberente.sign.color` (`default: true`).
- **Konsequenzen:** Farben bleiben beim Bearbeiten erhalten, ohne das echte Schild zu verändern. `/sign` (Verläufe über alle Zeilen) folgt als Phase 2.
- **Status:** akzeptiert

## ADR-019: Spieler-Statistiken – eigene Werte für alle, fremde nur für OPs

- **Kontext:** Spielzeit, Tode und Online-Zeiten werden seit PR #7 erfasst, aber nicht angezeigt. Details: [concepts/player-commands.md](concepts/player-commands.md).
- **Entscheidung (User):** `/seen`, `/playtime`, `/death`, `/info` zeigen jedem die eigenen Werte; andere Spieler und Bestenlisten nur mit `cyberente.stats.others`. Koordinaten anderer nur mit `cyberente.info.location`. `/invsee` für OPs, auf Paper live (Bearbeiten mit `cyberente.invsee.modify`), auf Folia nur als Schnappschuss, weil ein Live-Zugriff über Regionen hinweg nicht thread-sicher ist.
- **Konsequenzen:** Keine DB-Abfrage im Tab-Complete (nur Online-Spieler). `/invsee` bleibt nur für Online-Spieler (entschieden).
- **Status:** akzeptiert

## ADR-020: Todesnachrichten über den Schadenstyp

- **Kontext:** Ein Spruch passend zur Todesursache, zusätzlich zur Vanilla-Meldung. Details: [concepts/death-messages.md](concepts/death-messages.md).
- **Entscheidung:** Die Kategorie kommt aus `DamageSource#getDamageType` (Registry-Schlüssel), nicht aus der veralteten `DamageCause`; Reihenfolge Spieler → Weltraum → Umgebung → Mob → `generic`. Namen werden als Platzhalter eingesetzt, nie als MiniMessage geparst. Opt-out pro Spieler im PDC, ohne DB-Feld.
- **Konsequenzen:** Neue Schadenstypen späterer Versionen landen in `generic`, bis sie in `DeathCategory` eingetragen sind.
- **Status:** akzeptiert

## ADR-021: Befehle über Paper-Brigadier statt CommandMap

- **Kontext:** Bedrock-Clients können den Server nicht nach Tab-Vorschlägen fragen; Geyser übersetzt nur den Befehlsbaum, den der Server beim Join schickt. Bukkit-Befehle stehen darin nur als `/befehl <args: text>`, Farben, Designs oder Spielmodi fehlten auf Bedrock.
- **Entscheidung (User: Umbau in PR #10):** Alle Befehle werden in `CyberEnte.registerCommands()` über `LifecycleEvents.COMMANDS` mit Paper's Brigadier-API registriert (`commands/brigadier/BrigadierCommands`). Die Befehlsklassen bleiben `org.bukkit.command.Command` mit ihrer Logik; `Nodes` baut die Knoten, und jeder Knoten ruft `execute` mit den getippten Wörtern auf. Befehle mit festen Werten implementieren `TreeCommand` und beschreiben ihren Baum (Literale = Auswahllisten auf Bedrock, `player` = Spielerauswahl). Ohne `TreeCommand` gibt es ein Freitext-Argument, dessen Vorschläge aus `tabComplete` kommen. Berechtigungen stehen im Baum (`requires`), Spieler sehen nur, was sie benutzen dürfen.
- **Konsequenzen:** Unbekannte Literale lehnt Brigadier mit der Vanilla-Meldung ab, bevor die eigene Nutzungs-Meldung kommt. Werte, die nur beim Start feststehen (Flaggen-Designs), stehen im Baum; der Baum wird bei Neustart bzw. `/reload` neu gebaut. Neue Befehle: Klasse wie bisher, in `registerCommands()` in die Liste, bei festen Werten `TreeCommand` implementieren. `NodesTest` prüft die Übersetzung (auch Aliase und `/execute run`).
- **Status:** akzeptiert

## ADR-022: Spielertexte in `messages.json`, Hilfe-Themen in `help.json`

- **Kontext:** Texte waren über den Code verteilt; anpassen hieß neu bauen.
- **Entscheidung (User):** Jeder Text, den Spieler sehen, steht in `messages.json` (auch rote Hinweise, Actionbar, BossBar, Join/Leave, Item-Namen und Lore, Befehlsbeschreibungen); nur Log-Ausgaben bleiben im Code. Die Datei liegt in der Jar und wird von `plugins/CyberEnte/messages.json` überschrieben, fehlende Schlüssel werden dort ergänzt. Hilfe-Themen sind Teil des Plugins und kommen als `help.json` nur aus der Jar (Review-Kommentar: „JSON in der Jar, wie die Flaggen“, keine Config).
- **Konsequenzen:** `Messages` wird wie andere Abhängigkeiten per Konstruktor weitergereicht (ADR-003). Neue Texte: Schlüssel im Code, Eintrag in `messages.json` – `MessagesTest` schlägt sonst fehl, ebenso bei nicht mehr benutzten Schlüsseln. Ablehnungsgründe von `/ci` tragen Schlüssel statt Text (`ImageRejectedException`).
- **Status:** akzeptiert

## ADR-023: Schnellmenü als Paper-Dialog, Quick Actions über ein Datapack

- **Kontext:** Bedrock-Spieler erreichen Plugin-Befehle nur über den Chat; das Befehlsmenü unter dem Zahnrad im Bedrock-Chat baut der Client selbst und ist nicht änderbar. Seit 1.21.6 gibt es Dialoge, Geyser übersetzt sie in Bedrock-Formulare.
- **Entscheidung (User):** `/menu` (Alias `/m`) zeigt einen Paper-Dialog, der bei jedem Öffnen gebaut wird (nur Knöpfe mit Permission). Knöpfe sind Server-Callbacks und führen die Befehle per `performCommand` aus. Für die Quick Actions schreibt das Plugin ein Datapack mit einem Dialog im Tag `minecraft:quick_actions`, dessen Knopf die Custom-Click-ID `cyberente:menu` sendet. Ein Bootstrapper, der den Dialog direkt in die Registry schreibt, wurde verworfen – viel Umbau für einen Knopf; das Datapack funktioniert. Zusätzlich öffnet ein Menü-Item (`/menu item`, eine leuchtende Uhr) das Menü per Rechtsklick oder Linksklick in die Luft (Bedrock meldet bei der Uhr nur den Linksklick in die Luft).
- **Konsequenzen:** Das Datapack wirkt erst nach einem Neustart (Datapacks werden vor den Plugins geladen); geänderte Texte schreibt das Plugin beim Start neu. Keine Floodgate-Forms nötig. Ob Geyser Callbacks und Eingaben vollständig übersetzt, muss live geprüft werden.
- **Status:** akzeptiert

## ADR-024: Paper-Plugin (`paper-plugin.yml`)

- **Kontext:** Das Plugin war ein Bukkit-Plugin (`plugin.yml` mit `depend`/`softdepend`).
- **Entscheidung (User):** Umstellung auf `paper-plugin.yml`. Abhängigkeiten stehen unter `dependencies.server`: CyberEnte-Extended Pflicht, NBTAPI, Floodgate und Geyser-Spigot optional – alle mit `load: BEFORE` und `join-classpath: true`, weil Paper-Plugins einen eigenen Classloader haben und sonst weder die Bibliotheken aus Extended noch die NBTAPI-Klassen noch (per Reflection in `platform/BedrockPlayers`) die Floodgate-/Geyser-API sehen. Permissions bleiben in der Datei; Befehle kommen weiter über Brigadier (ADR-021).
- **Konsequenzen:** `build.gradle` setzt die Version in `paper-plugin.yml` ein. `depend`/`softdepend` gibt es dort nicht mehr. Hibernate (aus Extended) sieht die Klassen des Plugins nicht von selbst: `HibernateConnection` übergibt den Plugin-Classloader per `BootstrapServiceRegistryBuilder#applyClassLoader`, sonst „Unable to load class SQLPlayer“. Live zu prüfen: NBTAPI, Bedrock-Erkennung.
- **Status:** akzeptiert

## ADR-025: Updater über GitHub-Releases

- **Kontext:** Neue Versionen von CyberEnte und CyberEnte-Extended mussten von Hand heruntergeladen und getauscht werden. Die Release-Action baut bei Tags `v*` die Jar und hängt `SHA256SUMS.txt` an; Tags mit Suffix sind Pre-Releases.
- **Entscheidung (User, 2026-12-13):** `updater/Updater` prüft **einmal beim Plugin-Start** im Async-Scheduler über die GitHub-API (HTTPS, ohne Token, generischer User-Agent, Timeouts, Größenlimit) die Releases beider Plugins und meldet Updates in der Konsole und (`notify` in `updater.json`, ADR-026) OPs beim Join; es gibt keine periodische Prüfung. **Heruntergeladen wird nur per `/cyberente update install`**, nie automatisch. Nur **dieselbe Hauptversion** wird installiert (3.x → 3.y.z), eine höhere nur gemeldet. Entwürfe, Pre-Releases und Suffix-Tags zählen nicht. Die Jar landet erst als temporäre Datei im Update-Ordner von Paper (`Bukkit.getUpdateFolderFile()`), wird gegen die SHA-256 aus `SHA256SUMS.txt` geprüft und dann atomar unter dem **Dateinamen der laufenden Jar** abgelegt – Paper tauscht sie beim nächsten Start. Vorher kommt die alte Jar nach `plugins/CyberEnte/backup/`. **Kein automatischer Neustart**; nach einer Installation bekommen OPs bis zum Neustart bei jedem Join einen Hinweis mit Klick, der `/cyberente restart` vorschlägt (ADR-026). `/cyberente update [check|install <ziel|all>]` (Permission `cyberente.update`) prüft erneut bzw. installiert. HTTP steckt hinter `UpdateHttp`, die Logik (Versionen, Auswahl, Prüfsummen, Dateinamen, Installation) ist ohne Server getestet.
- **Geändert durch ADR-027:** regelmäßige Prüfung und automatische Installation für ausgewählte Ziele.
- **Konsequenzen:** Releases ohne `SHA256SUMS.txt` (z. B. Plugin `v3.0.0`) werden nicht installiert, nur gemeldet. Ein Update kommt erst auf den Server, wenn ein OP es per Befehl holt (seit ADR-027: oder der Eintrag `autoUpdate: true` hat). Der Updater läuft komplett im Async-Scheduler; `onDisable` ruft `updater.stop()` direkt nach dem Scheduler-Stopp (ADR-007), danach wird nichts mehr verschoben oder gesendet. Die Jar von Extended findet der Updater über die Code-Source der Hauptklasse. **Sicherheitsgrenze:** Die Prüfsumme liegt im selben Release wie die Jar – sie schützt vor kaputten oder abgebrochenen Downloads, nicht vor einem kompromittierten GitHub-Konto oder Release. Optionaler nächster Schritt: Jar in der CI signieren (z. B. Sigstore/cosign oder ein eigener Schlüssel, öffentlicher Schlüssel im Plugin) und die Signatur vor dem Ablegen prüfen.
- **Status:** akzeptiert

## ADR-026: Updater für Fremd-Plugins und Resource Pack, `/cyberente restart` (3.2.0)

- **Kontext:** Neben CyberEnte und Extended laufen weitere Plugins (Geyser, Floodgate, Via*, InteractionVisualizer, NBTAPI, Plan, BlueMap) und das Resource Pack, die von Hand aktualisiert werden mussten; Java-Spieler mussten das Pack selbst laden. Nach einem Update war der Neustart Handarbeit.
- **Entscheidung (User, 2026-12-13):**
  - Eigene Datei `plugins/CyberEnte/updater.json` (`notify`, Liste `plugins`, Block `resourcePack`); `notify` wandert aus `storage.json` dorthin (der alte Schlüssel `updater` in `storage.json` wird ignoriert und beim Speichern entfernt). Fehlende Felder werden ergänzt.
  - Quellen als **Strategy** `UpdateSource`: `GitHubSource` (SHA-256 aus `SHA256SUMS.txt`, sonst nur Hinweis „ohne Prüfsumme nicht installierbar“), `ModrinthSource` (`/v2/project/<slug>/version`, Filter Loader + laufende MC-Version, nur `version_type` `release`, SHA-512 aus `files[].hashes`), `ManualSource` (keine verlässliche Quelle, nur Link). Gleiche Regeln wie ADR-025: HTTPS, User-Agent `CyberEnte-Updater`, Größenlimits, gleiche Hauptversion installierbar, höhere nur Hinweis, Temp-Datei, Prüfsumme, Backup, atomarer Move unter dem Jar-Namen des laufenden Plugins, kein Auto-Neustart. Installierte Version über `getPluginMeta().getVersion()`, locker gelesen (führende Zahlen + Build-Nummer); unvergleichbar → nur Hinweis. Nicht installierte Plugins werden übersprungen.
  - Standardliste: Geyser-Spigot (Modrinth `geyser`, dort nur `beta`-Builds → `versionTypes` mit `beta`), floodgate (für Paper weder auf Modrinth noch als GitHub-Release → `source: none`, nur Link), ViaVersion, ViaBackwards, ViaRewind, InteractionVisualizer, NBTAPI, Plan, BlueMap (Modrinth, installierbar). Calculator ist ein eigenes Plugin ohne Quelle und steht nicht in der Liste.
  - **Resource Pack** (`CyberDuckSpace/minecraft-cyberente-resource-pack`, gleiche Hauptversion wie CyberEnte): Java – das Plugin sendet das Pack beim Join selbst (`Player#sendResourcePacks`, feste Pack-UUID, Release-Link, SHA-1, Prompt aus `messages.json`, `required` aus der Config); die SHA-1 kommt aus der Release-Beschreibung und wird gegen das einmal geladene Zip geprüft (bei Abweichung kein Wechsel, Warnung). Der aktive Stand (Link, SHA-1, Version) steht in `updater-state.json` und wird nach dem Neustart ohne API-Aufruf gesendet; ein neuer Hash lässt den Client neu laden. Bedrock – `.mcpack` nach `<geyserFolder>/packs/`, `geyser_mappings.json` nach `<geyserFolder>/custom_mappings/` (Backup, atomar), **nur mit `SHA256SUMS.txt`**, sonst nur Hinweis; installierte Version aus `manifest.json` im `.mcpack`. `server.properties` bleibt unverändert, ein gesetztes `resource-pack` gibt eine Warnung im Log.
  - **Neustart-Hinweis:** Nach jeder Installation, die einen Neustart braucht (Plugin, Fremd-Plugin, Bedrock-Pack), bekommen OPs (`cyberente.update`) bei jedem Join einen Hinweis mit Klick (`suggest_command`), bis der Server neu startet.
  - **`/cyberente restart [sekunden|cancel]`** (Permission `cyberente.restart`, OP): Countdown (Standard 30 s, 1–3600) mit Broadcasts auf dem Global-Scheduler, `cancel` bricht ab. `restart.mode` in `storage.json`: Standard `stop` (Panel startet den Server nach dem Stopp selbst neu; Entscheidung des Users), alternativ `auto` (Neustart über `Bukkit.restart()`, wenn `settings.restart-script` aus `spigot.yml` gesetzt ist und die Datei existiert, sonst `Bukkit.shutdown()`), `restart`, `stop`.
- **Konsequenzen:** Ein Ziel = `UpdateTarget` (`PluginTarget`, `ResourcePackTarget`), der `Updater` kennt nur das Interface. Reine Logik (Versionsvergleich, Modrinth-/Release-Parsing, SHA-1 aus der Beschreibung, `manifest.json`, Auswahl, Zustände, Restart-Modus, Countdown, Config) ist ohne Server getestet. `spigot.yml` wird selbst gelesen, weil Paper `settings.restart-script` nicht als API anbietet (`Bukkit.spigot().getConfig()` ist zum Entfernen markiert). Sicherheitsgrenze wie ADR-025: Prüfsummen schützen vor kaputten Downloads, nicht vor einem kompromittierten Konto oder Release; Signierung bleibt offen.
- **Status:** akzeptiert

## ADR-027: Automatische Updates per `autoUpdate` am Eintrag, Prüfung alle 480 Minuten (3.2.0)

- **Kontext:** Nach ADR-025/026 prüfte der Updater nur beim Start und installierte nur per Befehl. Das Resource Pack soll aber ohne Handarbeit aktuell bleiben, und ein Server läuft oft tagelang ohne Neustart.
- **Entscheidung (User, 2026-12-14):** Der Befehl bleibt der Standard; automatisch installiert wird nur, was **direkt am Eintrag** `autoUpdate: true` hat – jeder Eintrag der Gruppen `cyberente` (CyberEnte, CyberEnte-Extended; gleiches Format wie `plugins`, strenger Versionsvergleich) und `plugins` und im Resource Pack getrennt `java` und `bedrock`. **Standard (geändert vom User, 2026-12-14): `autoUpdate` ist an jedem Eintrag `true`** (fehlt das Feld, gilt `true`); weil der ganze Updater standardmäßig aus ist (`enabled: false`), passiert ohne Einschalten trotzdem nichts. Das Resource Pack hat je einen Block `java` (`enabled`, `autoUpdate`, `required`) und `bedrock` (`enabled`, `autoUpdate`, `geyserFolder`). Zwei unabhängige Schalter: **`checkOnStart`** (Standard `true`) prüft beim Start, **`checkIntervalMinutes`** (Standard `480` = 8 Stunden) regelmäßig, `0` schaltet die regelmäßige Prüfung ab. Beide aus = nur per Befehl, dann wirkt auch `autoUpdate` nicht. **`notify`** (User, 2026-12-14): `true` = OPs beim Join und online plus Konsole, `false` = nur Konsole (auch der Neustart-Hinweis).
- **Umsetzung:** `UpdateTarget#autoUpdate()` und `#installAutomatically` (Standard: alles installieren); `ResourcePackTarget` installiert automatisch nur die Teile mit `autoUpdate`, per Befehl beide aktiven Teile. `Updater#run` prüft alle Ziele, installiert die mit `autoUpdate` und Zustand `INSTALLABLE` unter derselben Sperre wie der Befehl und meldet danach – beim Start alles, später nur geänderte Versionen. Der Timer ist `runAsyncTimer` und bricht nach `stop()` selbst ab (ADR-007). Kein automatischer Neustart; nach Plugin-Installationen gilt der Neustart-Hinweis aus ADR-026.
- **Geändert durch ADR-030:** `autoUpdate` steht ausdrücklich an jedem Eintrag (Standard an, Schutz über den Hauptschalter `enabled`); `enabled` am Eintrag heißt
  jetzt `notify`, dazu `preReleases` und `majorUpdates`.
- **Kein Versions-Cache (User, 2026-12-14):** Die installierte Version liefert Paper (`getPluginMeta().getVersion()`, Pack: `updater-lock.json`/`manifest.json`), die neueste geht nur per Anfrage. Gespeichert wird nur `lastCheck` in `updater-state.json` (`LastCheckStore`); beim Start wird nur geprüft, wenn die letzte Prüfung mindestens `checkIntervalMinutes` her ist, sonst erst nach dem Rest des Intervalls (`Updater#firstCheckDelay`, getestet). Bei `0` prüft jeder Start.
- **Updater standardmäßig aus (User, 2026-12-14):** `enabled` (erster Schlüssel, über `notify`, Standard `false`) schaltet den ganzen Updater: ohne ihn keine Ziele, keine Prüfung, keine Installation und kein Resource Pack (auch kein Senden beim Join). Die Schalter oben stehen im Record `UpdaterSettings`.
- **`fileName` (User, 2026-12-14, optional pro Eintrag):** gewünschter Jar-Name in `plugins/`. Weicht er vom laufenden ab, legt `PluginTarget` die geprüfte Jar direkt unter diesem Namen ab und löscht die laufende (Backup vorher), weil Paper über `plugins/update/` nur gleichnamige Jars tauscht; ist der Name belegt oder das Löschen nicht möglich, wird wie bisher in den Update-Ordner installiert (Hinweis). Das Löschen einer geladenen Jar geht unter Linux (offener Dateigriff bleibt gültig).
- **Konsequenzen:** Alle Sicherheitsregeln aus ADR-025/026 gelten unverändert (Prüfsumme, gleiche Hauptversion). Das frühere Feld `install` (nur Hinweis) entfällt (User, 2026-12-14): Ein Eintrag hat nur noch `enabled` (Standard `true`; `false` = nicht beachtet) und `autoUpdate` (zuerst Standard `false`, seit 2026-12-14 `true`). Geyser ist per Befehl und automatisch installierbar (seit ADR-028 über die GeyserMC-API). Die alte Form `"java": "join"` aus dem unveröffentlichten Stand von 3.2.0 ist nicht mehr lesbar – `JsonDocument` sichert eine solche Datei als `*.broken-<zeit>` und schreibt die Standardwerte. Ein Server mit 3.1.0 lädt Updates noch selbst herunter (dort gab es den automatischen Download noch).
- **Status:** akzeptiert

## ADR-028: Geheimnisse für private Quellen, Quellen `url` und `geysermc` (3.2.0)

- **Kontext:** Private GitHub-Repos und Download-Seiten mit Konto sollen auch aktualisierbar sein; außerdem Plugins, die nur einen direkten Jar-Link anbieten, und Geyser/Floodgate über die GeyserMC-Download-API.
- **Entscheidung (User, 2026-12-14):** Geheimnisse stehen in einer **eigenen Datei** `secrets.json` (nicht in `updater.json`), mit Schlüssel und Dienst (`github`, `modrinth`, `url`) und je einer leeren **Vorlage** pro Dienst. Ein Eintrag nutzt ein Geheimnis ausdrücklich mit **`useSecret: true` + `secretKey`** (kein automatischer Standard; `secretKey` bleibt stehen, wenn `useSecret` aus ist). Neue Quelle **`url`**: Version aus `paper-plugin.yml`/`plugin.yml` der geladenen Jar, Prüfsumme über `checksum`/`checksumUrl`; ohne Prüfsumme nur Hinweis, außer **Opt-in** `requireChecksum: false`. Neue Quelle **`geysermc`** für Geyser und Floodgate (vorher Modrinth-Beta bzw. nur Link).
- **Umsetzung:** `Credentials` (Schlüssel → `Credential`), `Credential` (ein Header für genau einen Host, nur HTTPS, `toString` ohne Wert), `UpdateRequest` (URI, Credential, Accept). `JavaUpdateHttp` folgt Weiterleitungen selbst (`Redirect.NEVER`, max. 5, jede Stufe HTTPS) und hängt den Header nur an, wenn die Stufe der Host des Geheimnisses ist. `GitHubSource` lädt mit Geheimnis die Release-Dateien über die Asset-API (`Accept: application/octet-stream`), der öffentliche Link bleibt für Anzeige und Java-Pack. `UrlSource` merkt sich `ETag`/`Last-Modified` nur im Speicher (kein Versions-Cache, ADR-027); antwortet der Server nicht auf HEAD, wird jedes Mal geladen. Mit `requireChecksum: false` bekommt der Kandidat den SHA-256 der geprüften Datei, damit die Installation genau diese Datei ist. `GeyserMcSource` liest `…/versions/latest/builds/latest` (Version, Build, SHA-256 je Plattform, Datei `spigot`); weil Geysers `plugin.yml` keine Build-Nummer hat, ist ein Build neu, wenn seine SHA-256 von der laufenden Jar abweicht.
- **Konsequenzen:** Tokens liegen im Klartext im Plugin-Ordner (Datei auf `rw-------`, nie im Log) – wer den Server-Ordner lesen kann, hat sie; daher Fine-grained Tokens mit nur Lese-Rechten. Links mit Zugangsdaten (`user:pass@`) werden abgelehnt. Das Resource Pack nutzt keine Geheimnisse (Java-Clients laden es öffentlich). Ohne Prüfsumme schützt nur HTTPS; Signaturen bleiben offen.
- **Status:** akzeptiert

## ADR-029: Resource Pack – Prompt in `updater.json`, neu auch bei geänderter SHA-1 (3.2.0)

- **Entscheidung (User, 2026-12-14):** Die Abfrage im Java-Client steht als `resourcePack.java.prompt` (MiniMessage-Zeilen) in `updater.json` statt als `resourcepack.prompt` in `messages.json` – Ausnahme von ADR-022, weil sie zur Pack-Einstellung gehört. Ein Release gilt als neu bei höherer Version **oder** gleicher Version mit anderer SHA-1 des Java-Zips.
- **Umsetzung:** `ResourcePackSettings.Java#prompt` (Standard `DEFAULT_PROMPT`), `ResourcePackSender` parst ihn einmal. `ResourcePackTarget` legt um die `GitHubSource` eine Quelle, die bei gleicher Version und abweichender SHA-1 (`javaSha1Changed`) das neueste Release der passenden Hauptversion als installierbar meldet; `javaNeeded` berücksichtigt die SHA-1 ebenso. Bedrock bleibt beim Versionsvergleich (Manifest).
- **Konsequenzen:** Der Schlüssel `resourcepack.prompt` in einer angepassten `messages.json` wird nicht mehr benutzt.
- **Status:** akzeptiert

## ADR-030: Automatische Updates mit Pre-Release-Schalter, automatischer Neustart, Schalter per Befehl

- **Kontext:** Der Updater soll ohne Handarbeit aktualisieren können, inklusive Neustart; das darf aber nur
  passieren, wenn es ausdrücklich eingeschaltet ist. Vorabversionen (`-SNAPSHOT`, `-beta`) filterte
  `Release.isStable()` immer aus. Die Schalter sollen sich auch im Spiel ändern lassen.
- **Entscheidung (User, 2026-12-15):**
  - **Standardwerte** (Nachtrag des Users, 2026-12-15, ersetzt die erste Fassung „`autoUpdate`/`preReleases` aus“):
    Hauptschalter `enabled` **aus**; an jedem Eintrag (eigene, Extended, Fremd-Plugins, Resource Pack) `notify`,
    `autoUpdate`, `majorUpdates` und `requireChecksum` **an** (ungekoppelt), `preReleases` `[]` (nur stabil); `autoRestart.emptyServer`
    und `countdown` aus, `emptyDelaySeconds` 60, `countdownSeconds` 180; `checkOnStart` an, `checkIntervalMinutes` 480. Der Schutz liegt
    damit am Hauptschalter: Wer den Updater einschaltet, bekommt automatische Updates stabiler Releases inklusive
    neuer Hauptversionen und schaltet einzeln ab; Vorabversionen nur nach Wahl der Arten.
  - **Alle Schalter stehen ausdrücklich an jedem Eintrag** (`UpdaterObject.PluginOptions#fillDefaults`, beim Start
    und vor jeder Befehls-Änderung über `UpdaterMigration#fillDefaults`): fehlende Schlüssel werden mit dem Standard in
    die Datei geschrieben, die Vorlage enthält sie schon.
  - **`preReleases` ist eine Liste der erlaubten Arten** (Nachtrag des Users, 2026-12-15, statt eines Schalters)
    je Eintrag und am Resource Pack: `alpha`, `beta`, `rc`, `snapshot`, dazu `any` für unbekannte Suffixe und nur
    markierte GitHub-Pre-Releases; `[]` = nur stabil (Standard). `updater/PreReleases` bestimmt die Art aus dem
    Tag-Suffix (`Release#isOffered`), bei Modrinth ergänzen `alpha`/`beta` die Versionstypen (`rc`/`snapshot` gibt
    es dort nicht). Altes `true` → `["alpha","beta","rc","snapshot"]`, `false` → `[]` (`PreReleasesAdapter` liest
    beide Formen, `configVersion` 6). Befehl `prereleases <eintrag|all> <art,…|none>`.
  - **`requireChecksum: false` gilt für alle Quellen** (Nachtrag des Users, 2026-12-15; vorher nur `url`): ohne
    veröffentlichte Prüfsumme lädt `FileInstaller` die Datei, loggt ihren SHA-256 und installiert sie
    (`PluginTarget#verifiable`). Eine vorhandene Prüfsumme wird weiter geprüft. Standard bleibt `true`. Das
    Resource Pack hat den Schalter nicht (der Java-Client braucht die SHA-1, Bedrock bleibt bei `SHA256SUMS.txt`).
  - Neuer Block **`autoRestart`** mit zwei getrennten Schaltern, beide Standard aus (Nachtrag des Users,
    2026-12-15, statt eines Modus `when`): **`emptyServer`** = Neustart, wenn der Server `emptyDelaySeconds` lang leer war
    (Standard 60, Prüfung jede Sekunde; wer in der Zeit kommt, setzt sie zurück → Countdown-Weg bzw. Warten; Nachtrag
    des Users, 2026-12-15, statt 10 s); **`countdown`** = Neustart nach angekündigtem Countdown (`countdownSeconds`,
    Standard 180; Migration auf `configVersion` 7: der alte Vorlagen-Wert 300 → 180, andere Werte bleiben), wenn
    Spieler online sind. Beide an: leer → sofort, sonst Countdown. Ausgelöst nur nach automatischen Prüfungen mit
    ausstehendem Neustart (`PendingRestart`); `restart/AutoRestart` startet den vorhandenen `ServerRestart`-Countdown. **Nie während kritischer Vorgänge:** `restart/CriticalWork` zählt
    laufende Installationen und Welt-Aktionen; der Countdown wartet an seinem Ende (gilt auch für
    `/cyberente restart`). `/cyberente restart cancel` bricht auch das Warten ab.
  - **`configVersion`** in `updater.json` (jetzt `7`) mit Migration in `UpdaterConfig#migrate`. **Regel (User,
    2026-12-15): nur fehlende Schlüssel ergänzen, gesetzte Werte nicht ändern** – die frühere Umstellung des
    Pack-`autoUpdate` auf `false` entfällt deshalb. Umbenannte Schlüssel werden übertragen: aus 2 `when: empty` →
    nur `emptyServer`, `when: countdown` → `emptyServer` + `countdown`; aus 3 `enabled` der Einträge und des Packs →
    `notify`. Fehlendes `autoUpdate` wird als `true` geschrieben (auch in Dateien der Versionen 2–4, wo
    „fehlt“ noch „aus“ hieß; wirkt erst mit eingeschaltetem Updater).
  - **Sprechende Schalter je Eintrag** (Nachtrag des Users, 2026-12-15; eigene Plugins, Extended, Fremd-Plugins,
    Resource Pack): `notify` statt `enabled` (prüfen und melden, Standard an), `autoUpdate`, `preReleases`, neu
    **`majorUpdates`** (Standard **an**: eine neue Hauptversion wird installiert, per Befehl und mit `autoUpdate`
    automatisch; `false` = nur melden). Umgesetzt über `Installed#majorUpdates` → `UpdateCandidates#select`
    (installierbar ist dann die neueste neuere Version ab der aktuellen Hauptversion). Der Hauptschalter `enabled`
    oben bleibt. Die Minecraft-Version für Modrinth kommt weiter automatisch vom Server (`getMinecraftVersion`).
  - **`updater.secrets`** statt `secrets.json` (Nachtrag des Users, 2026-12-15; gleicher JSON-Inhalt):
    `SecretsConfig#renameOldFile` benennt eine vorhandene `secrets.json` beim Start um (auch bei ausgeschaltetem
    Updater), Rechte `rw-------` wie bisher, Log-Zeile; gibt es beide, gilt `updater.secrets` (Warnung).
  - **`updater-lock.json`** statt `updater-state.json` (Nachtrag des Users, 2026-12-15; gleicher Inhalt: aktives
    Java-Pack, `lastCheck`): gleiche Umbenennung beim Start (`utils/configuration/RenamedFile`, auch für
    `updater.secrets`), beide vorhanden: die neue gilt, Warnung.
  - **Schalter per Befehl** (Nachtrag des Users, 2026-12-15): `/cyberente update enable|disable` (Hauptschalter),
    `notify|autoupdate|majorupdates <eintrag|all> on|off`, `prereleases <eintrag|all> <art,…|none>`,
    `autorestart empty|countdown on|off`, Permission
    `cyberente.update.manage` (OP). Die Änderung wird gespeichert und gilt sofort: `UpdaterModule` liest die Datei
    neu, ändert sie, speichert und baut `Updater` und `ResourcePackSender` neu (async; der alte Updater beendet
    seinen Lauf unter seiner Sperre, `Updater#retire`). Listener und Befehle sprechen deshalb mit `UpdaterModule`.
- **Konsequenzen:** Mit `majorUpdates` (Standard an) kann ein Pack mit höherer Hauptversion als CyberEnte oder
  Extended in einer anderen Hauptversion als CyberEnte landen, wenn nur ein Teil aktualisiert wird – wer das nicht
  will, setzt `majorUpdates: false` an diesen Einträgen. Weitere Einstellungen (`countdownSeconds`, `emptyDelaySeconds`, Intervall) nur in der Datei (User: keine Befehle dafür). Spielertexte
  bleiben nur Deutsch (Repo-Regel). Ein Pre-Release mit gleichem Tag, aber neuer Datei wird nicht erneut erkannt
  (gleiche Version); `geysermc`/`url` kennen keinen Pre-Release-Kanal. Die Liste der Einträge im Brigadier-Baum
  stammt aus dem Start; neue Einträge in der Datei erscheinen dort erst nach einem Neustart (der Befehl nimmt sie
  trotzdem an).
- **Status:** akzeptiert

## ADR-031: Fehlende Plugins installieren (`installMissing`, 3.4.0)

- **Kontext:** Der Updater übersprang Einträge aus `plugins`, deren Plugin nicht auf dem Server ist. Ein neuer
  Server sollte die Standard-Plugins aber ohne Handarbeit bekommen.
- **Entscheidung (User, 2026-12-16):**
  - Neues Feld **`installMissing`** an jedem Eintrag von `plugins` (Name vom User, „install“ ist zu allgemein).
    `true`: Fehlt das Plugin, wird es aus seiner Quelle installiert – mit denselben Regeln wie ein Update
    (Prüfsumme/`requireChecksum`, `preReleases`, `autoUpdate` bzw. `/cyberente update install`, Neustart-Hinweis
    und `autoRestart`). `source: none` kann nichts installieren, nur Hinweis. Fehlt das Feld, gilt `false`.
  - **Standard:** die mitgelieferten Einträge (`UpdaterObject.PluginOptions#defaults`) haben `true`. Migration auf
    `configVersion` 8: Einträge mit dem Namen eines mitgelieferten Eintrags bekommen `true`, alle anderen `false`;
    gesetzte Werte bleiben.
  - Umsetzung: `UpdateTargets#others` baut für fehlende Plugins ein `MissingPluginTarget`. `Installed#missing`
    (keine Version, Hauptversion 0, `majorUpdates`) macht die neueste angebotene Version installierbar; es gibt
    keine Hauptversion zu schützen. Die Jar kommt direkt nach `plugins/` (`fileName`, sonst Name der
    Release-Datei); Paper lädt sie beim nächsten Start. Status und Meldungen nennen den Fall eigens
    (`updater.state.missing*`, `updater.install.missing-*`).
  - **Nie zwei Jars eines Plugins:** Trägt eine andere Jar in `plugins/` den Plugin-Namen in
    `paper-plugin.yml`/`plugin.yml` (etwa eine, die nicht geladen wurde), wird nichts installiert
    (`FileInstaller.Result.SKIPPED` mit Hinweis). Eine eigene frühere, noch nicht geladene Download-Jar gleichen
    Namens wird ersetzt (Backup).
- **Konsequenzen:** Wer den Updater einschaltet, bekommt mit `autoUpdate` (Standard an) alle mitgelieferten
  Plugins installiert, auch Plan und BlueMap – wer das nicht will, setzt `installMissing: false` an diesen
  Einträgen. Die Gruppe `cyberente` kennt das Feld nicht. Ein `skipVersions` gibt es im Updater nicht.
- **Geändert durch ADR-032:** Standard `true` nur noch am Kern (Geyser, Floodgate, ViaVersion, ViaBackwards),
  Befehl `/cyberente update installmissing`.
- **Status:** akzeptiert

## ADR-032: `installMissing` nur für den Kern, Befehl dafür, Übersicht der Update-Befehle (3.5.0)

- **Kontext:** 3.4.0 installierte mit eingeschaltetem Updater alle mitgelieferten Plugins, auch optionale wie Plan
  und BlueMap; umschalten ging nur in der Datei. Die Hilfe zu `/cyberente update` war unvollständig: ohne Argument
  prüfte der Befehl sofort, die Nutzungszeilen nannten weder `check` noch `/cyberente restart`, die Liste der
  Ziele war bei ausgeschaltetem Updater leer, der Hinweis „Updater aus“ verlangte noch einen Neustart, und
  `/cyberente help` führte `/cyberente update`/`restart` gar nicht in der Befehlsliste.
- **Entscheidung (User, 2026-12-16):**
  - **Standard:** `installMissing: true` nur bei Geyser-Spigot, floodgate, ViaVersion, ViaBackwards; ViaRewind,
    InteractionVisualizer, NBTAPI, Plan, BlueMap `false`. **Migration `configVersion` 9:** diese fünf Einträge
    (Name in beliebiger Schreibweise) bekommen `false`, auch wenn `true` gesetzt ist – 3.4.0 war erst einen Tag
    alt, niemand hat den Wert bewusst gewählt. Die Migration auf 8 vergibt `true` nur noch an Kern-Namen.
  - **Befehl** `/cyberente update installmissing <plugin|all> on|off` im Stil der anderen Eintrags-Schalter
    (Name = Schlüssel in Kleinbuchstaben wie `autoupdate`, `majorupdates`), Permission `cyberente.update.manage`,
    gespeichert und sofort angewendet (`UpdaterModule#change`). Nur Einträge von `plugins` (`all` = alle davon);
    CyberEnte, Extended und das Resource Pack kennen das Feld nicht und gelten als unbekannter Eintrag. Die
    Tab-Vervollständigung bietet nur diese Einträge an (`UpdaterConfig#installMissingKeys`).
  - **Übersicht:** `/cyberente update` ohne Argument und `/cyberente update help` zeigen alle Update-Unterbefehle,
    die der Absender benutzen darf (Schalter nur mit `cyberente.update.manage`, `/cyberente restart` nur mit
    `cyberente.restart`), die Ziele bzw. den Hinweis, dass der Updater aus ist, und die Einträge. Geprüft wird
    nur noch mit `/cyberente update check`. Ein falscher Unterbefehl zeigt dieselbe Übersicht unter „So geht's:“.
    `/cyberente help` (Chat und Bedrock-Formular) listet `/cyberente update` und `/cyberente restart` als Befehle
    (`CyberEnteCommand#SUBCOMMANDS`). **Geändert durch ADR-038:** ohne Argument kommt der kurze Stand, die
    Übersicht nur noch mit `help`.
  - **Texte mit neuen Schlüsseln:** `plugins/CyberEnte/messages.json` enthält auf dem Server alle Schlüssel und
    überschreibt die mitgelieferten Texte; ein geänderter Text käme dort nie an. Die geänderten Texte haben daher
    neue Schlüssel (`updater.help.*` statt `updater.usage`/`updater.manage.usage`, `updater.off` statt
    `updater.disabled`); die alten verschwinden beim nächsten Start aus der Datei (einmal eine Log-Warnung).
- **Konsequenzen:** Wer optionale Plugins fehlend installieren lassen will, schaltet sie per Befehl an. Wer
  `/cyberente update` zum Prüfen gewohnt war, braucht jetzt `check`.
- **Status:** akzeptiert

## ADR-033: Backups aufräumen, `/cyberente update info`, `check` installiert automatisch (3.6.0)

- **Kontext:** Der Updater legt bei jeder Installation die ersetzte Datei nach `plugins/CyberEnte/backup/`
  (Plugin-Jars, Bedrock-Pack, Geyser-Mappings), gelöscht wurde dort nie. Was an einem Eintrag eingestellt ist, sah
  man nur in `updater.json`, Versionen nur in der ganzen Übersicht von `check`. `/cyberente update check` prüfte nur
  und installierte nichts – automatisch installiert wurde nur nach der Prüfung beim Start bzw. im Intervall.
- **Entscheidung (User, 2026-12-16):**
  - **`backupRetentionDays`** in `updater.json` (Standard 7, `0` = nie löschen, negativ = Standard mit Warnung;
    `configVersion` 10, die Migration ergänzt nur den fehlenden Schlüssel). Beim Plugin-Start (auch mit
    ausgeschaltetem Updater) und nach jeder Prüfung (`UpdateRuns#checkAll`) löscht `updater/Backups` asynchron
    Kopien, die älter sind (Zeit der letzten Änderung der Datei), unter der Sperre des Updaters, also nie während
    einer Installation. **Die jüngste Kopie jeder Datei bleibt immer** (Weg zurück). „Datei“ = Name bis zur
    Version (bis zum ersten `-` mit folgender Ziffer bzw. `-not-loaded`/`-unknown`) plus Endung; eine Version, die
    nicht mit einer Ziffer beginnt, ergibt eine eigene Gruppe – im Zweifel bleibt eine Kopie also stehen. Jede
    gelöschte Datei steht im Log.
  - **`/cyberente update info <eintrag>`** (Permission `cyberente.update`): alle Schalter des Eintrags aus der Datei
    (`EntrySettings`, auch bei `notify: false` oder ausgeschaltetem Updater), Quelle (Art + Projekt/Repo/Link),
    installierte und verfügbare Version und Zustand aus dem letzten Prüfstand (`Updater#status`, keine neue
    Anfrage; ohne Prüfstand die Version des geladenen Plugins bzw. des aktiven Java-Packs und der Grund), Zeit der
    letzten Prüfung und die Backups (Anzahl, jüngste Kopie, Frist). Mit `cyberente.update.manage` sind die
    An/Aus-Schalter im Chat anklickbar und führen den vorhandenen Schalter-Befehl aus (`notify`, `autoupdate`,
    `installmissing`, `majorupdates` mit dem umgekehrten Wert; beim Resource Pack setzt `autoupdate` Java und
    Bedrock zusammen); `preReleases` schlägt den Befehl vor; Schalter ohne Befehl (`requireChecksum`,
    `useSecret`, `java.enabled` …) zeigen „nur in updater.json änderbar“. Bedrock: Formular mit den Zeilen und je
    einem Knopf pro umschaltbarem Schalter (`HelpMenu#commandPage`, der Knopf führt den Befehl als Spieler aus).
    Damit die Versionen nach einem Klick nicht verschwinden, übernimmt der neu gebaute `Updater` die Stände des
    alten (`Updater#keepStatuses`).
  - **`check` installiert wie die automatische Prüfung:** nach der Prüfung per Befehl werden die Ziele mit
    `autoUpdate` installiert (fehlende Plugins mit `installMissing` eingeschlossen), danach Neustart-Hinweis bzw.
    `autoRestart`; die Antwort zeigt die Übersicht und darunter „Danach automatisch installiert“. Ziele ohne
    `autoUpdate` werden weiter nur gemeldet (`install`).
  - **Texte mit neuen Schlüsseln** (Server-`messages.json` überschreibt): `updater.help.command-lines` statt
    `updater.help.commands`, `updater.checking-auto` statt `updater.checking`,
    `command.cyberente.update.summary`/`syntax` statt `description`/`usage`.
- **Konsequenzen:** Der Backup-Ordner wächst nicht mehr unbegrenzt. Wer `check` nur zum Nachsehen nutzte,
  installiert jetzt Einträge mit `autoUpdate` sofort – vorher kamen sie erst mit der nächsten automatischen
  Prüfung; ohne `autoUpdate` bleibt alles beim Alten.
- **Status:** akzeptiert

## ADR-034: Server-Software (Paper/Folia) per Befehl aktualisieren (3.7.0)

- **Kontext:** Der Updater kümmerte sich nur um Plugins und das Resource Pack; Paper bzw. Folia wurde von Hand
  getauscht. Paper hat einen Update-Ordner nur für Plugins (`plugins/update/`); die Server-Jar liegt außerhalb von
  `plugins/`, ihr Name steht im Startskript bzw. im Panel und ist dem Plugin unbekannt. Ein Wechsel der
  Minecraft-Version wandelt die Welten um und ist nicht umkehrbar.
- **Entscheidung (User, 2026-12-16):**
  - **Nur per Befehl**, nie automatisch: kein Prüfen beim Start oder im Intervall, nichts nach `check`, kein
    automatischer Neustart. Befehle `/cyberente update server [check]`, `/cyberente update server install
    [<version> [confirm]]`, `/cyberente update info server`; Permission `cyberente.update.server` (OP, dazu
    `cyberente.update`); Updater muss an sein (`enabled`).
  - **Erkennung** über `ServerBuildInfo` (Brand `papermc:paper`/`papermc:folia`, Minecraft-Version, Build-Nummer);
    andere Brands (Purpur, Canvas …) werden nicht unterstützt (Hinweis).
  - **Quelle:** PaperMC-Download-API **Fill v3** (`https://fill.papermc.io/v3/projects/<paper|folia>`, Builds unter
    `…/versions/<version>/builds`, Datei `downloads."server:default"` mit SHA-256). Die ältere v2-API
    (`api.papermc.io`) wird nicht mehr gepflegt. Builds ohne gültige SHA-256 werden nicht angeboten; ein Opt-out wie
    `requireChecksum: false` gibt es für die Server-Jar nicht. Der Parameter `?channel=` wird nicht genutzt
    (`builds/latest` ignoriert ihn), gefiltert wird im Plugin. Fill verlangt einen User-Agent mit Kontakt: der
    Updater schickt jetzt überall `CyberEnte-Updater (+https://github.com/CyberDuckSpace/minecraft-cyberente)`.
  - **Kanal** wie `preReleases`: `server.preReleases` in `updater.json` (Standard `[]` = `STABLE`/`RECOMMENDED`),
    `beta` → `BETA`, `alpha` → `ALPHA`, `any` beide; `rc`/`snapshot` ohne Wirkung. Pre-Release-Versionen von
    Minecraft (mit `-`, z. B. `26.4-rc-1`) werden nur mit `alpha` gelistet. Im Spiel
    `/cyberente update prereleases server …` (`all` lässt `server` aus). `configVersion` 11, die Migration ergänzt nur
    den Abschnitt.
  - **Zwei Wege:** Patch = neuester Build der laufenden Version; neue Version = auswählbar aus der Liste der API
    (neuer als die laufende, bis zu fünf, anklickbar, Tab-Vervollständigung aus der letzten Prüfung), erst Hinweis
    (Welten, Backup, Plugins), installiert erst mit `confirm`. Ältere Versionen und unbekannte werden abgelehnt.
  - **Installation – die Jar wird unter ihrem Namen ersetzt:** Die laufende Jar ist der Paperclip-Launcher, mit dem
    die JVM gestartet wurde: die Herkunft der Klasse `io.papermc.paperclip.Main` im System-Classloader, sonst der
    Klassenpfad, wenn er genau eine Jar ist; nur eine Jar mit `Main-Class: io.papermc.paperclip.Main` zählt. Der
    Build wird daneben als `<name>.new` geladen (erst `.download`, SHA-256 geprüft, dann atomar umbenannt), die alte
    Jar nach `plugins/CyberEnte/backup/<projekt>-<version>-<build>.jar` kopiert (gilt `backupRetentionDays`, die
    jüngste bleibt), dann `<name>.new` per atomarem `rename` über `<name>` gelegt. So bleiben Startskript und Panel
    unverändert. Danach Join-Hinweis für OPs bis zum Neustart; der Neustart kommt nur über `/cyberente restart`. Der
    Hinweis steht nicht in `PendingRestart`, sonst würde `autoRestart` nach der nächsten automatischen Prüfung
    neu starten.
  - **Threads:** alles (HTTP, Hash, Dateien) über `runAsync`, eine Sperre, ein `CriticalWork`-Ticket während der
    Installation (kein Neustart mittendrin); Antwort über `UpdateOutput` im Thread des Absenders.
- **Begründung der Jar-Ersetzung / Risiken:**
  - **Linux/macOS:** `rename` über eine geöffnete Datei ist erlaubt und atomar; die laufende JVM liest weiter aus der
    alten Inode (Paperclip hat die Server-Klassen ohnehin nach `versions/` entpackt). Kein halber Zustand: entweder
    alte oder neue Datei unter dem Namen.
  - **Windows:** Die laufende Jar ist gesperrt, `rename` scheitert. Dann bleibt die geprüfte Datei als `<name>.new`
    liegen und die Antwort erklärt den Tausch von Hand nach dem Stopp. Kein Neustart-Skript, das die Datei tauscht
    (Startskript ist unbekannt).
  - **Kein Paperclip** (eigener Launcher, Start direkt aus `versions/…`, `-cp` mit mehreren Einträgen): nur Hinweis mit
    Download-Link, nichts wird ersetzt.
  - **Panels** (Pterodactyl o. ä.) können die Jar beim Start selbst herunterladen oder überschreiben – dann gewinnt das
    Panel. Live zu prüfen.
  - Der Dateiname kann danach „lügen“ (`paper-26.3-270.jar` enthält Build 277); bewusst, damit das Startskript passt.
  - Ein automatischer Neustart wegen eines Plugin-Updates (`autoRestart`) aktiviert eine schon installierte
    Server-Jar mit – sie wurde aber nur per Befehl installiert.
  - `run-paper` (`./gradlew runServer`/`runFolia`) startet die Jar im Gradle-Cache; dort ersetzt eine Installation
    den Cache-Eintrag – lokal nur prüfen, nicht installieren.
- **Status:** akzeptiert

## ADR-035: Einstellbare Werte in `config.json` (3.8.0)

- **Kontext:** Grenzen, Zeiten und Reichweiten standen als Konstanten im Code (z. B. `FlagDesigns.MAX_SIZE`,
  `HomeCommand.MAX_HOMES`, `AFKDetector.AFK_TIME_SECONDS`, `Car.MAX_SPEED`); einige Schalter und Flaggen-Grenzen standen
  in `storage.json` zwischen den Welt-Daten, die das Plugin selbst schreibt.
- **Entscheidung (User, 2026-12-17: „Config-Sachen kommen in config.json“):**
  - Neue Datei `plugins/CyberEnte/config.json` (`PluginConfig`/`PluginObject`) mit `configVersion` 1 und Abschnitten
    je Bereich (`features`, `restart`, `flags`, `vehicle`, `homes`, `afk`, `chatImage`, `sign`, `dropChest`, `stats`).
    Standard = bisheriger Wert im Code, das Verhalten bleibt ohne Änderung gleich.
  - Fehlende Schlüssel und Abschnitte bekommen beim Start ihren Standard und werden in die Datei geschrieben
    (wie `updater.json`); gesetzte Werte bleiben.
  - **Grenzen** stehen in `PluginConfig`: Werte außerhalb werden beim Lesen auf die Grenze gesetzt, einmal pro Schlüssel
    geloggt; die Datei behält den eingetragenen Wert.
  - **Umzug:** Die Schalter (`chickenRewardEnabled`, `cheatBlockEnabled`, `deathMessagesEnabled`), die Flaggen-Grenzen
    (`flagMaxPerChunk`, `flagMaxDisplays`, `flagUpdatePeriod`) und `restart.mode` ziehen aus `storage.json` nach
    `config.json`. Eine `config.json` ohne `configVersion` übernimmt die Werte einmal aus `storage.json`;
    `PluginConfig` wird deshalb vor `StorageConfig` geladen, das die alten Schlüssel beim Speichern verliert.
    `storage.json` enthält danach nur noch Daten (Welten, Welt-Gruppen).
  - Gelesen wird nur beim Start; die Werte gehen per Konstruktor an die Dienste (ADR-003) und ändern sich zur Laufzeit
    nicht – damit sind sie auf Folia ohne Synchronisierung aus allen Region-Threads lesbar.
  - **Nicht übernommen** (Technik, kein sinnvoller Betreiber-Wert): Protokoll-/Format-Konstanten, Download-Grenzen und
    Timeouts des Updaters und von `/ci`, Physik des Autos außer den Höchstgeschwindigkeiten, Animations-Schritte
    (Huhn, Flaggen-Modell), Menü-Layout, DB-Executor/Watchdog, Mindesthöhe des Fahnenmasts (Spielregel, in den Texten
    fest).
- **Konsequenzen:** Neue einstellbare Werte kommen in `config.json` (neuer Abschnitt oder Schlüssel, `configVersion`
  nur bei Umbenennungen/Umzügen erhöhen). Änderungen brauchen einen Neustart.
- **Status:** akzeptiert

## ADR-036: Teleport- und OP-Befehle (`/spawn`, `/tp`, `/tpa`, `/god`, `/vanish` …, 3.8.0)

- **Kontext:** Wunsch des Users (2026-12-13/17): `/spawn` für alle, `/setspawn`, `/heal`, `/feed`, `/god`, `/vanish`, `/tp`
  nur für OPs, `/tpa` für alle mit Bedrock-Unterstützung, 3 s Wartezeit und Abbruch bei Bewegung. Der Server hat kein
  Permission-Plugin (OP = `default: op`), kein ProtocolLib/packetevents.
- **Entscheidung:**
  - **Spawn:** Genau einer je Server, ohne Weltnamen (User, 2026-12-27). `/setspawn` verschiebt ihn, auch in eine andere Welt
    (`places.json` je Server, die Datenbank ist gemeinsam); sonst ist es der Spawn der Heimatwelt, die ein anderes Plugin nennen kann
    (`MainSpawn#homeIn`). Für andere Orte gibt es Warps (`warps/`). Countdown wie bei `/tpa`
    (`TeleportWarmup`, `teleport.spawnWarmupSeconds`, Standard 3 s), mit `cyberente.spawn.nowarmup` sofort (3.8.1).
  - **`/tp`** ersetzt den Vanilla-`/tp` (nur die Plugin-Formen Name/Koordinaten/Welt, freier Text mit eigener
    Tab-Vervollständigung). Selektoren (`@p`) und `~`/`^` werden an `minecraft:tp` weitergereicht, `/teleport` bleibt
    Vanilla – so geht für OPs nichts verloren, ohne Selektoren selbst auszuwerten (das ginge auf Folia nicht über
    alle Regionen). Ursache `COMMAND`, die Cheat-Sperre greift wie vorher; `/spawn` und `/tpa` nutzen `PLUGIN`.
  - **`/tpa`:** Anfragen in `TpaBook` (ohne Bukkit getestet), eine Anfrage je Paar, die neueste zählt bei
    `/tpaccept` ohne Namen. Java: Knöpfe im Chat (`run_command`), Bedrock: Paper-Dialog mit zwei Knöpfen (Geyser:
    Formular), ohne Namen eine Spielerauswahl als Dialog (Java und Bedrock). Knöpfe tragen die Nummer der Anfrage und
    nehmen nur genau diese an; eine inzwischen ersetzte Anfrage (`/tpa` → `/tpahere`) meldet „geändert“ (3.8.1). `/tpahere` kam ohne Mehraufwand dazu.
    Ablauf, Wartezeit und Countdown in `config.json` (`teleport`, Standard 60/10/3 s). Countdown in der Actionbar;
    Abbruch bei Blockwechsel (nicht beim Umsehen) und Schaden. Unsichtbare gelten als offline.
  - **`/god` und `/vanish`** speichern den Zustand im PersistentDataContainer des Spielers (wie der Schalter der
    Todesnachrichten): er bleibt über Rejoin und Neustart, ohne DB. `/god` lässt Leere und `/kill` durch.
  - **Vanish-Leuchten ohne Pakete:** Der unsichtbare Spieler bekommt das Glow-Flag; sehen können ihn ohnehin nur andere
    Unsichtbare, also leuchtet er nur für sie (Schalter `vanish.glow`). Verstecken per `hidePlayer` im Thread des
    versteckten Spielers (Folia, Tracker).
  - **Leise Kisten ohne Pakete:** Der Server spielt Deckel und Geräusch, sobald die echte Kiste geöffnet wird. Unsichtbare
    bekommen daher eine Kopie, die jeden Tick mit der Kiste abgeglichen wird (`ContainerMerge`: Änderung des Spielers →
    Kiste, Änderung der Welt → Kopie). Beide im selben Slot: gleiche Items werden verrechnet (`Kiste + (Kopie − Stand)`,
    Überlauf zurück an den Spieler), sonst gewinnt die Welt und die Änderung des Spielers wird an ihm rückgängig gemacht
    (Genommenes von Cursor/Inventar abziehen, Hineingelegtes zurückgeben, sonst droppen); ebenso, wenn die Kiste
    verschwindet oder nicht mehr erreichbar ist (3.8.1). Shulkerkisten-Kopie ohne Shulkerkisten. Endertruhe = eigenes
    Inventar (lautlos).
    Kisten mit noch nicht erzeugtem Loot öffnen normal.
- **Konsequenzen:** Kein neues Plugin nötig. Restrisiko der Kopie und Verraten über `/seen`, `/info` stehen in
  [findings.md](findings.md); AFK-Meldungen gehen nur an Spieler, die den Unsichtbaren sehen.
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

## ADR-038: Kompakte Updater-Ausgabe im Chat

- **Kontext:** Die Ausgaben des Updaters waren zu voll (User, 2026-12-16/18): `check` und die Hinweise zeigten jeden
  Eintrag mit Quelle und Zustand und dazu Zeitplan, Neustart-Einstellung und Installations-Hinweis; nach automatischen
  Installationen kam ein Block je Eintrag. Mit vielen Plugins in `updater.json` sprengt das den Chat.
- **Entscheidung (User, 2026-12-18, freigegeben):**
  - **`/cyberente update`** (ohne Argument, vorher die Befehlsübersicht) zeigt den Stand der letzten Prüfung: nur
    Einträge mit etwas zu tun, je eine Zeile `• Name alt → neu [installieren]` (Klick führt `install <eintrag>` aus,
    Hover: Quelle, Zustand, `info`-Befehl; nicht installierbar = „nur von Hand“), mit Kopfzeile (Anzahl,
    **[alle installieren]**, **[Liste]**). Alles aktuell = eine Zeile mit der Anzahl, Zeitplan im Hover. Installierte
    Einträge, die auf den Neustart warten, nennt nur der Neustart-Hinweis. Die Befehlsübersicht gibt es mit `help`
    und bei falschen Unterbefehlen.
  - **`check`**, **Join-Hinweis** und **Hinweis nach automatischer Prüfung** nutzen dieselben Zeilen. Automatische
    Installationen ergeben eine Sammelzeile „automatisch installiert: A 1.2, B 3.4“ (Einzelheiten im Hover), Fehler
    weiter je Eintrag.
  - **`/cyberente update list [seite]`** zeigt die volle Liste (Zeilen wie vorher, mit SHA-1-Zeile des Packs), 8 je
    Seite, mit Klick-Blättern.
  - **Bedrock:** keine Klicks und kein Hover im Chat – `UpdateOutput` setzt für Bedrock-Spieler statt der Knöpfe den
    Befehl als Text ein (`CommandLink`).
  - `info <eintrag>` und `update server` nur offensichtlich gekürzt: Zeit der letzten Prüfung (Java-Chat), Server-Jar,
    Kanal (bei `server check`) und der Hinweis „nur per Befehl“ in den Hover; Bedrock-Formular unverändert vollständig.
    Keine Befehle umbenannt.
- **Konsequenzen:** Wer `/cyberente update` für die Befehlsübersicht gewohnt war, braucht jetzt `help`. Spielertexte
  nur Deutsch (`messages.json`), geänderte Texte unter neuen Schlüsseln.
- **Status:** akzeptiert

## ADR-039: Eigene Dateien `vehicle.json` und `worlds.json` (3.9.1)

- **Kontext:** `storage.json` enthält seit 3.8.0 nur noch Welten und Welt-Gruppen, der Name sagt das nicht. Der Abschnitt
  `vehicle` (Geschwindigkeiten, sechs Hupen mit Tonfolgen) macht `config.json` lang und unübersichtlich.
- **Entscheidung (Wunsch des Users):**
  - `storage.json` heißt `worlds.json` (`WorldsConfig`, `WorldsObject`). Gibt es nur die alte Datei, benennt
    `WorldsConfig` sie vor dem Lesen um.
  - Das Auto bekommt `vehicle.json` (`VehicleConfig`, `VehicleObject`, eigene `configVersion`). Ohne `configVersion`
    übernimmt `VehicleConfig` einmal den Abschnitt `vehicle` aus `config.json`; deshalb wird sie **vor** `PluginConfig`
    geladen, die den Abschnitt beim Speichern verliert.
  - Begrenzen und einmaliges Warnen teilen sich beide Konfigurationen über `BoundedConfig`.
  - Die Autofarben bleiben fest im Plugin: Sie müssen zu den Modellen im Resource Pack passen.
- **Konsequenzen:** Beim ersten Start mit 3.9.1 je eine Meldung im Log. Ein Zurück auf 3.9.0 findet `storage.json` und
  den Abschnitt `vehicle` nicht mehr (Welten müssten von Hand zurückbenannt werden).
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

## ADR-042: HikariCP-Pool und Mindest-Version von Extended

- **Kontext:** Hibernate lief mit dem eingebauten Pool, der nicht für den Betrieb gedacht ist. Paper kennt keine
  Mindest-Version für die Abhängigkeit CyberEnte-Extended.
- **Entscheidung:** Extended 3.0.2 bringt `hibernate-hikaricp` mit. `HibernateConnection` nutzt HikariCP
  (4 Verbindungen, 1 im Leerlauf), wenn die Klasse da ist, sonst den eingebauten Pool. `platform/ExtendedVersion`
  prüft beim Start, ob Extended mindestens `MINIMUM` (3.0.2) ist, und warnt sonst im Log.
- **Konsequenzen:** Ein zu altes Extended schaltet das Plugin nicht ab: Der Updater kann das neue Extended dann
  noch installieren. Braucht das Plugin etwas Neues aus Extended, wird `MINIMUM` angehoben.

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

## ADR-049: CyberEnte-Space als eigenes Plugin auf eigenem Server

- **Kontext (User, 2026-12-26):** Planeten, Raumschiffe und Missionen sollen ein eigenes Spiel werden. CyberEnte soll
  nur die Grundlagen behalten.
- **Entscheidung:**
  - Neues Plugin CyberEnte-Space (`other/minecraft-cyberente-space`) mit CyberEnte als Pflicht-Abhängigkeit. Es läuft
    auf einem eigenen Server.
  - Mond, Mars, UFO, Auto und `/worlds` ziehen mit gleichem Verhalten um. Inventare der Welt-Gruppen kommen in die
    Datenbank. Missionen laufen in der offenen Welt.
  - Was sonst noch umzieht, steht im [Konzept](concepts/space.md).
  - Der Updater aktualisiert Space, wo es installiert ist, und installiert es nie von selbst.
- **Konsequenzen:** Öffentliche Klassen von CyberEnte sind jetzt Schnittstelle: Änderungen daran können Space brechen.
  Space baut gegen ein Release, neue Anschlüsse sind dort erst nach einem CyberEnte-Release nutzbar.
  Welten mit unbekanntem Generator werden nicht mehr geladen, statt Vanilla-Gelände zu bekommen.
- **Status:** akzeptiert, Umzug offen

## ADR-050: Inventare der Welt-Gruppen in der Datenbank

- **Kontext (User, 2026-12-26):** Die Items sollen in die Datenbank (ADR-049) und dürfen nie verloren gehen; lieber
  doppelt als weg. Bisher lagen sie als JSON je Gruppe im Plugin-Ordner, unlesbare Dateien galten als leer, und fehlende
  oder umgruppierte Welten mischten Inventare.
- **Entscheidung:**
  - Die Spielerdatei besitzt die aktuelle Gruppe (Marke im PDC), die Tabelle `group_inventories` die anderen. Verglichen
    werden Marke und Welt, nicht mehr „von“ und „nach“ des Events, bei Join, Respawn, Weltwechsel und jede Sekunde.
  - Bevor Items verschwinden, stehen sie in einer Journal-Datei. Sie wird erst nach dem Commit gelöscht und vor dem
    nächsten Laden nachgeholt. Nach dem Wechsel wird die Spielerdatei gespeichert.
  - `version` ist die Nummer des Schreibvorgangs (Zeit in ms, immer steigend). Ältere überschreiben neuere nie; hat
    jemand anders dazwischen geschrieben, kommt dessen Zeile vorher als Kopie nach `conflicts/`.
  - Unbekannt ist nicht leer: Schweigt die Datenbank, wartet der Wechsel. So lange geht kein Item hinein oder heraus
    (auch nicht per Creative oder Tod), Laufen und Teleport bleiben erlaubt.
  - Server ohne Datenbank wechseln weiter über die lokalen Dateien. Erst wenn die Datenbank einmal benutzt wurde
    (`database-used`), heißt Schweigen „unbekannt“.
  - Alte Dateien werden beim ersten Laden importiert und umbenannt, nie gelöscht. Ohne Marke gilt die Gruppe der aktuellen
    Welt. Ausnahme: Die letzte Welt fehlt, und die zuletzt geschriebene Datei gehört zur aktuellen Gruppe. Dann stammen
    die Items von woanders und kommen unter `?unknown`.
- **Konsequenzen:** Je Wechsel zwei kurze Schreibvorgänge im Thread des Spielers. Umgruppieren wirkt sofort auf Spieler,
  die online sind. Welt-Inventare greifen jetzt auch auf Folia. Zwei Server dürfen sich die Tabelle nicht teilen. Nach
  einem Downgrade kennt die alte Version die Items in der Datenbank nicht. Die Endertruhe bleibt gemeinsam.
- **Status:** akzeptiert, auf Paper 26.2 mit MariaDB und einem simulierten Spieler getestet

## ADR-051: `/invsee` auch offline, Kopien in der Datenbank

- **Kontext (User, 2026-12-26):** Inventar und Endertruhe sollen in die Datenbank, damit man sie mit `/invsee` bearbeiten
  kann, auch offline. Dazu ein übersichtliches Fenster, andere Weltgruppen, Bearbeiten auf Folia und ein Protokoll. Löst
  „nur für Online-Spieler“ und „Folia nur ansehen“ ab.
- **Entscheidung (User):** Die Spielerdatei bleibt maßgeblich, in der Datenbank liegt eine Kopie. Offline-Änderungen
  kommen beim nächsten Join an. Fällt die Datenbank aus, behalten Spieler ihre Items. Ansehen und Bearbeiten bleiben
  zusammen in CyberEnte (nicht in CyberEnte-Space).
- **Umsetzung:**
  - Offline wird nie die Kopie oder die Gruppenzeile geändert, sondern je Slot eine offene Änderung mit „vorher“ und
    „nachher“ gespeichert. Das Fenster rechnet sie ein.
  - Angenommen wird eine Änderung nur, wenn Slot bzw. Kopie noch so sind, wie der Bearbeiter sie sah.
  - Beim Join gilt „lieber doppelt als weg“ (ADR-050). Erledigte Nummern stehen im PDC, also in derselben Datei wie die
    Items: Nach einem Absturz wird nichts zweimal gemacht.
  - Vor jeder Änderung stehen die Items des Bearbeiters in einer Datei (`inventory/owed/`), bis er sie sicher hat. So
    gehen sie auch bei Absturz, Serverstopp oder Quit nicht verloren. Mitten in einer Änderung an einem Online-Spieler
    kann ein Item dadurch doppelt entstehen.
  - Offline-Änderungen stehen vor dem Senden in `inventory/edits/` (Core 6.0.5). Bleibt der Ausgang durch Stopp oder
    Absturz offen, fragt Core beim nächsten Start mit demselben Schlüssel nach; bis dahin bekommt der Bearbeiter nichts.
- **Konsequenzen:** Spieler, die seit dem Update nicht da waren, haben noch keine Kopie und sind offline nicht sichtbar.
  Nach einem Absturz ist die Kopie bis zu 5 Minuten alt. Das Protokoll wird nicht gelöscht. Level und XP zeigt
  `/invsee` nicht.
- **Status:** akzeptiert, auf Paper 26.2 mit MariaDB und simulierten Spielern getestet

## ADR-052: Auto, UFO, Mond und Mars nur noch in CyberEnte-Space, jede Funktion schaltbar

- **Kontext (User, 2026-12-26):** Der echte Server hat keine Mond- oder Marswelten. Auto und UFO sollen auf Survival auch
  weg. In CyberEnte-Space soll man in der Config und im laufenden Betrieb per Befehl wählen, was man haben möchte.
- **Entscheidung:** CyberEnte 3.10.8 enthält davon nichts mehr. Space 0.1.1 bringt alles, dazu `config.json` und `/space
  enable|disable <funktion>`. Löst „CyberEnte lässt sein Auto weg, wenn Space installiert ist“ (3.10.6) ab.
- **Umsetzung:**
  - Listener und Aufgaben bleiben immer registriert und fragen den Schalter bei jedem Ereignis. Nur was auf- oder abgebaut
    werden muss (fahrende Autos, fliegende UFOs, Effekte), hängt an der Änderung. So bleiben zum Beispiel
    aufgestellte Laser geschützt, auch wenn Laser aus sind.
  - Rezepte bleiben registriert, nur das Ergebnis fehlt (`SwitchedRecipe`): Rezepte im Betrieb zu ändern lädt die
    Fortschritte aller Spieler neu.
  - Ob ein Spieler Mond- oder Mars-Regeln hat, steht am Spieler (PDC). So enden sie sicher, auch auf Folia.
  - Der Generator einer abgeschalteten Welt bleibt registriert, sonst bekäme eine vorhandene Welt Vanilla-Gelände.
  - Schlüssel von Items, Welten und Spielern bleiben im Namensraum `cyberente` (`SpaceKeys`).
- **Konsequenzen:** Beide Plugins zusammen aktualisieren: Space 0.1.0 kann mit CyberEnte 3.10.8 keine Autos mehr spawnen, Space
  0.1.1 schaltet sich mit älterem CyberEnte ab. Schon gecraftete UFOs und Laser sind ohne Space Items ohne Funktion.
- **Status:** akzeptiert, auf Paper 26.2 mit einem simulierten Spieler getestet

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

## ADR-055: CyberEnte-Core statt Extended, drei Plugins

- **Kontext (User, 2026-12-27):** Core soll alles Gemeinsame enthalten, CyberEnte die Basis-Befehle, Space den Rest. CyberEnte
  installiert die beiden anderen selbst, neu installiert ist in Space alles aus.
- **Entscheidung:** Aus Extended wird CyberEnte-Core mit Datenbank, Inventaren, Menüs, Texten und Updater. Aufteilung und
  offene Schritte stehen im [Konzept](concepts/core.md).
- **Umsetzung:**
  - Core ist im Deskriptor von CyberEnte optional. Fehlt es, lädt `PluginInstaller` es mit Prüfsumme, CyberEnte bleibt bis
    zum Neustart aus. `CyberEnte` darf deshalb kein Feld mit einem Typ aus Core haben, alles steht in `CyberEnteServices`.
  - Die Dateien bleiben in `plugins/CyberEnte/` (seit ADR-062 eigener Ordner) und die Schlüssel im Namespace `cyberente`, sonst gingen Inventare verloren.
  - Core meldet `/invsee` nicht selbst an: Befehle lassen sich nur in `onEnable` des eigenen Plugins registrieren.
- **Konsequenzen:** Der Umstieg braucht zwei Neustarts. Wer dazwischen spielt, landet aus einer eigenen Welt am Spawn, sein
  Inventar stimmt nach dem zweiten Start wieder. Space 0.2.0 schaltet sich mit älterem CyberEnte ab.
- **Status:** umgesetzt, auf Paper 26.2 mit MariaDB und einem simulierten Spieler getestet, noch nicht veröffentlicht

## ADR-056: Items ohne NBTAPI speichern

- **Entscheidung (User, 2026-12-27):** Inventare und Totenköpfe speichern Items mit der Item-Serialisierung von Paper.
- **Umsetzung:** Neuer Text beginnt mit `paper:`. Älterer Text wird weiter gelesen: `OldItems` zerlegt ihn in einzelne Items
  und gibt sie an Paper. Ein Servertest prüft das mit Daten, die NBTAPI geschrieben hat.
- **Konsequenzen:** NBTAPI ist nicht mehr nötig. Zurück auf eine Version vor 3.11.0 geht nur mit einem Backup der Datenbank,
  weil sie das neue Format nicht kennt.
- **Status:** umgesetzt, noch nicht veröffentlicht

## ADR-057: Alle Funktionen von CyberEnte schaltbar, `/worlds` in Space

- **Kontext (User, 2026-12-27):** Jede Funktion von CyberEnte soll sich per Datei und per Befehl schalten lassen. `/worlds`
  gehört zu Space, bestehende Server behalten es, neu installiert ist es aus.
- **Entscheidung:** Schalter unter `features` in `config.json` und `/cyberente features`. Alles ist an, die Cheat-Sperre
  bleibt aus. Space hat dazu den Schalter `worlds`.
- **Umsetzung:**
  - Das Paket `switches` ist aus Space verallgemeinert und liegt in CyberEnte, Space nutzt es mit.
  - Welten lädt weiter CyberEnte beim Start. Ohne Space oder mit ausgeschaltetem `/worlds` bleibt jede Welt erreichbar.
  - Geänderte Texte von `/worlds` kopiert `MovedTexts` einmal in die `messages.json` von Space, bevor CyberEnte sie aus
    seiner eigenen entfernt.
  - `/tp` ersetzt den Befehl von Minecraft. Ausgeschaltet reicht es alles an `minecraft:tp` weiter, damit Befehlsblöcke gehen.
  - Statistik und die Wahl von `/god` und `/vanish` bleiben gespeichert, solange ihre Funktion aus ist.
- **Konsequenzen:** Space braucht dieses CyberEnte. Ein Server, der Space erst jetzt bekommt, muss `/worlds` einmal mit
  `/space enable worlds` einschalten. `/w` gehört wie bisher zu `/worlds`, zum Flüstern gehen `/msg` und `/tell`.
- **Status:** umgesetzt, auf Paper 26.2 mit MariaDB und simulierten Spielern getestet, noch nicht veröffentlicht

## ADR-058: Space Coins in Core

- **Entscheidung (User, 2026-12-27):** Eine Währung für alle Server, verdient durch Missionen, Startgeld, Spielzeit und
  tägliche Belohnung. Andere Plugins nutzen sie über Vault.
- **Umsetzung:** Tabellen `money_accounts` und `money_log` in der gemeinsamen Datenbank. Jede Buchung ist eine Transaktion mit
  eindeutigem Schlüssel, die Datenbank prüft den Kontostand. Space merkt sich je Spieler, welche Punkte ausgezahlt sind, und
  wiederholt eine offene Auszahlung mit demselben Schlüssel.
- **Konsequenzen:** Vault bucht blockierend, höchstens etwa 2 Sekunden. Einzelheiten: `docs/money.md` in Core.
- **Status:** umgesetzt, auf Paper und Folia mit MariaDB getestet, noch nicht veröffentlicht

## ADR-059: Server nur über die Datenbank verbinden

- **Entscheidung (User, 2026-12-27):** Server tauschen sich nur über eine gemeinsame Datenbank aus: Chat, Spielerliste,
  Wechsel mit `/server <name>`, Menü oder Figur. Kein Proxy.
- **Umsetzung:** Tabellen `network_servers` und `network_messages`, Abfrage alle 0,5 Sekunden. Der Wechsel nutzt die
  Transfer-Funktion von Minecraft, bei Bedrock die von Geyser.
- **Konsequenzen:** Standard aus. Jeder Server braucht einen eigenen Namen und `accepts-transfers=true`.
- **Status:** umgesetzt, mit zwei Paper-Servern und simulierten Spielern getestet, noch nicht veröffentlicht. Offen: echte
  Clients

## ADR-060: Tabliste und Seitenleiste mit Logo

- **Kontext (User, 2026-12-27):** Die Tabliste zeigt auf jedem Server, wo man ist. Eine Seitenleiste mit Server, Welt,
  Koordinaten und Geld gibt es nur auf dem Space-Server. Das Logo kommt aus dem Resource Pack, Bedrock-Spieler sehen Text.
- **Entscheidung:** Tabliste in CyberEnte (Schalter `tabList`), Seitenleiste in Space (Schalter `scoreboard`, `/sidebar`).
- **Umsetzung:**
  - Das Logo ist ein Zeichen der Schrift `cyberente:logo`. Ob es erscheint, entscheidet der Client: Der Text ist
    `cyberente.logo` mit Ersatztext, nur das Pack übersetzt ihn. Ohne Pack oder mit einem alten steht dort Text, nie ein
    Kästchen. Bedrock-Spieler bekommen gleich Text.
  - Der Servername ist `network.server` aus `core.json`. Steht dort noch der Standard `server`, erscheint „CyberEnte“.
  - Gesendet wird nur, was sich geändert hat: Position höchstens zweimal pro Sekunde, Geld alle 5 Sekunden, weil Core
    Änderungen nicht meldet.
  - Jeder Spieler hat ein eigenes Scoreboard. Teams des Haupt-Scoreboards werden dorthin kopiert, damit AFK-Zeichen und
    `/team` weiter gehen. Hat ein anderes Plugin dem Spieler schon eins gegeben oder zeigt das Haupt-Scoreboard etwas an,
    bleibt die Seitenleiste weg.
- **Konsequenzen:** In vorhandenen Installationen sind beide an. Hat der Hauptserver Space installiert, muss man dort
  `/space disable scoreboard` eingeben. Auf Folia gibt es nur die Tabliste.
- **Status:** umgesetzt, auf Paper 26.2 und 26.3, Folia und mit einem Java-Client geprüft, noch nicht veröffentlicht.
  Offen: Bedrock-Clients

## ADR-061: Eigenes Geld je Server, gemeinsame Bank

- **Entscheidung (User, 2026-12-27):** Die Space Coins sind je Server getrennt, die Bank verbindet sie: einzahlen und
  abheben mit `/bank` oder bei einem NPC. Das bisherige Geld kommt auf die Bank. Startgeld und tägliche Belohnung zahlt jeder
  Server selbst.
- **Umsetzung:** Schalter `money.bank` in der `config.json` von Core, Standard aus. Das gemeinsame Konto (`money_accounts`) wird die Bank,
  neu ist nur die Tabelle `money_wallets` je Server und Spieler. Es wird nichts umgebucht. Vault, `/pay`, Missionen und Belohnungen
  nutzen das Geld des Servers. Bank- und Server-NPCs teilen sich den Code (`npc`).
- **Konsequenzen:** Der Schalter muss auf allen Servern gleich stehen, der Name eines Servers darf sich nicht mehr ändern.
- **Status:** umgesetzt, mit MariaDB, zwei verbundenen Paper-Servern und simulierten Spielern getestet. Offen: echte Clients

## ADR-062: Nur Core installieren, jedes Plugin mit eigenem Ordner

- **Entscheidung (User, 2026-12-27):** Man installiert nur Core. Core holt und aktualisiert CyberEnte und Space,
  `/cyberente update` und `/cyberente restart` gehen auch ohne sie. Jedes Plugin hat seine Configs im eigenen Ordner, alte Dateien
  ziehen von selbst um. Erweiterbares steht als Liste in der Config; Werte des Mondes bleiben Konstanten.
- **Umsetzung:** `installMissing` gilt auch für CyberEnte und Space, Standard an; ein altes `installSpace: false` bleibt aus.
  Core registriert `/cyberente` (`root`), CyberEnte ergänzt `help` und `features`. `CoreFolder` verschiebt alles oder nichts und
  überschreibt nie. Missionen stehen in der `missions.json` von Space, eine fehlerhafte wird übersprungen.
- **Konsequenzen:** Ist der Updater aus, installiert auch niemand mehr Space. Alle drei Plugins müssen zusammen aktualisiert
  werden. Zurück zu einer alten Version geht nur, wenn man die Dateien zurücklegt. CyberEnte lädt ein fehlendes Core weiter selbst.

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

## ADR-065: Serverwechsel führt in die Lobby

- **Entscheidung (User, 2026-12-27):** Der Befehl heißt `/server tp <name>`. Wer den Server wechselt, landet in der Lobby und nicht irgendwo in der
  Luft. Zurück geht es an die letzte Position. Der NPC hat ein eigenes Aussehen, einen Namen und grüßt.
- **Umsetzung:** Core erkennt die Ankunft an der Transfer-Funktion, bei Bedrock an den Spielerlisten der anderen Server. Space bringt den Spieler in
  die `LOBBY`-Welt; `/return` geht an die gespeicherte Position, notfalls auf den Boden darunter. Server ohne Lobby lassen ihn, wo er war.
- **Annahmen, nicht bestätigt:** Aussehen der NPCs (Vanilla-Skin, Lederrüstung in der Farbe des Servers), Gruß höchstens alle fünf
  Minuten, der Name `/return`.
- **Status:** umgesetzt, mit simulierten Spielern geprüft. Offen: echte Clients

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

## ADR-067: Ein Aussehen und eine Ordnung für Befehle, Menüs und Texte

- **Entscheidung (User, 2026-12-28):** `/help` ordnet nach Plugins, `/update` ist ein eigener Befehl, alle eigenen Items kommen über `/give` und
  `/item`, `/summon` kennt auch unsere Mobs. Befehle und Kurzformen sind nur englisch. Knöpfe in Menüs haben Bilder, Listen im Chat sehen
  überall gleich aus, Nachrichten beginnen nicht mit ihrem Thema. Neue Funktionen sind aus, bis ein Admin sie einschaltet. Fahrzeuge sind
  nach Art schaltbar und über `/item` mit eigener Geschwindigkeit zu haben.
- **Umsetzung:** `ChatList`, `MenuIcons` und `ExtraItems.Choice` in Core. Die Bilder sind Sprites von Minecraft (`menu-icons.txt`, erzeugt mit
  `scripts/menu_icons.py`), Bedrock bekommt Symbole. Alte Standardtexte mit Thema ersetzt Core in den Dateien der Server, eigene bleiben.
- **Konsequenzen:** Die deutschen Kurzformen (`/geld`, `/hilfe`, `/zurueck` …) gibt es nicht mehr. Das Raumauto fährt langsamer (50 statt
  100 km/h auf Mond und Mars); selbst eingestellte Werte bleiben.
- **Annahmen, nicht bestätigt:** eigene Geschwindigkeit von 5 bis 100 km/h; Bedrock-Symbole statt Bildern.
- **Status:** umgesetzt. Offen: echte Clients

## ADR-068: Ein Verbindungspool im Core

- **Kontext:** Core, Geld, Netzwerk, Flaggen und Missionen öffnen je einen eigenen Pool mit 1 bis 4 Verbindungen (ADR-053).
- **Entscheidung (User, 2026-12-28):** Es gibt nur einen Pool, und er gehört Core. Alle Plugins nutzen ihn mit, keins öffnet eigene Verbindungen.
- **Konsequenzen:** Jedes Plugin behält seine `SessionFactory` (eigener Classloader), bekommt aber die `DataSource` von Core. Nur Core schließt den Pool.
  Nutzt ein Server für Geld oder Netzwerk eine andere Datenbank (`network.database`), bekommt diese einen zweiten Pool.
- **Status:** umgesetzt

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

## ADR-070: Space Coins als Item und `/coins`

- **Entscheidung (User, 2026-12-28):** Geld lässt sich als Item mit Wert abheben, weitergeben und einmal einzahlen. Der Befehl heißt `/coins`, mit `pay` für
  Spieler und `admin add|set|remove` für Admins. Große Beträge stehen kurz da (`100k`).
- **Umsetzung:** Es zählt nur die Datenbank (`money_coins`), das Item trägt nur seine Nummer; Kopien sind wertlos. `/money` bleibt als zweiter Name,
  `/money give|take|set` entfällt. Preise und Buchungen stehen nur gekürzt da, wenn nichts wegfällt.
- **Annahmen, nicht bestätigt:** höchstens 1.000.000 je Item; ein verlorenes Item ist verlorenes Geld; ohne Platz im Inventar bleibt das Geld auf dem Konto.
- **Status:** umgesetzt, noch nicht installiert

## ADR-071: Befehle beim passenden Plugin, ein Fenster für alle Schalter

- **Entscheidung (User, 2026-12-29):** Core hat nur `/core`, `/server`, `/settings` und `/update`, alles Übrige aus Core gehört zu CyberEnte. `/core`, `/cyberente`
  und `/space` haben alle `features` und `version`, das kurze `enable|disable` entfällt. `/item` mit eigenen Items und `/cyberente update` entfallen,
  `/cyberente restart now` kommt dazu.
- **Umsetzung:**
  - Freunde, `/invsee`, `/summon` und die Blindheit beim Reisen liegen ganz in CyberEnte. Tabellen, Permissions und Werte der Spieler heißen wie vorher.
  - Party, Geld, NPCs und `/give` haben ihren Code weiter in Core, weil Space ihn mitbenutzt. CyberEnte meldet die Befehle an.
  - Core hebt `friends` und `blindness` in seiner `config.json` auf, bis CyberEnte sie übernommen hat, und gibt ihm geänderte Texte (`MovedTexts`).
- **Konsequenzen:** Core, CyberEnte und Space müssen im selben Neustart aktualisiert werden. Core allein hat kein `/party` und kein `/coins`.
- **Nachtrag (User, 2026-12-29):** `/cyberente give` entfällt, `/give` kann dasselbe. `/cyberente whitelist` ist jetzt `/whitelist` und ersetzt den
  Befehl von Minecraft: Die Datenbank füllt die Whitelist des Servers beim Start und im Betrieb. Ohne Datenbank kommen nur OPs hinein.
- **Status:** umgesetzt, noch nicht installiert

## ADR-072: `/player` ersetzt `/invsee` und leert Inventare endgültig

- **Entscheidung (User, 2026-12-29):** Ein Befehl leert Inventar, Rüstung, Endertruhe und XP in allen Weltgruppen, für alle oder einen Spieler. Konto, Lager
  und Auktionshaus bleiben.
- **Umsetzung:** Core löscht nichts, sondern merkt sich den Zeitpunkt (`inventory/wipes.json`). Items, Gruppen, Kopien und offene Änderungen von vorher zählen
  ab dann als leer, auch aus dem Journal und ohne Datenbank. Wer online ist, wird sofort geleert, alle anderen beim nächsten Join. Erledigt steht im PDC, also in
  derselben Datei wie die Items.
- **Konsequenzen:** Gilt je Server. Alte Zeilen bleiben in der Datenbank, bis die Gruppe neu gespeichert wird. Beschädigte Einträge bleiben beschädigt. Ist
  `wipes.json` kaputt, wird niemand geleert.
- **Befehle (User, 2026-12-29):** `/player <spieler> inventory|ender|log|clear`, `/player all clear`, auch offline und mit Vorschlägen für Offline-Spieler.
  `/invsee` entfällt. Schalter und Permissions heißen weiter `invsee`. Vorschläge wie `@a` stehen nur noch bei Befehlen, die sie verstehen (`/gm`, `/give`).
- **Status:** umgesetzt, noch nicht installiert

## ADR-073: Unterbefehle statt freier Namen, sofortiger Teleport für OPs

- **Entscheidung (User, 2026-12-29):**
  - `/coins see <spieler>` statt `/coins <spieler>`; `/coins pay` und `/pay` bleiben.
  - Shop: Admin-Befehle unter `/shop admin`, `/shop base <basis>` zeigt das Angebot einer Basis von überall, nur zum Ansehen.
  - `/tpo` und `/tphere <spieler|all>` teleportieren sofort, `/tpahere all` fragt alle. Nur OPs, je mit eigener Permission.
  - Upgrade-Bank im Kreativmodus: nichts wird verlangt, der Preis steht trotzdem da.
- **Status:** umgesetzt, noch nicht installiert

## ADR-074: Eigene Daten je Server in der gemeinsamen Datenbank

- **Kontext:** Der CyberEnte- und der Space-Server nutzen beide `s6_cyberente` als eigene Datenbank, `network.database` ist leer. Inventare, Homes, Flaggen und
  Truhen kennen keinen Server; weil `worldGroups` auf beiden leer ist, teilen sich beide Server je Spieler die Zeile `default` und überschreiben sich.
- **Entscheidung (User, 2026-12-30):**
  - Jeder Server bekommt eine feste UUID, mit der er seine Daten verknüpft. Alles bleibt in einer Datenbank.
  - Inventare bleiben in der Datenbank (für `/player`), aber getrennt je Server. `/player` kann den Server wählen, Standard ist der eigene.
  - Neue Tabellen mit Server-UUID statt neuer Spalten, die alten bleiben unverändert als Sicherung (Datenbank nur additiv).
  - Umstieg: Die neuen Tabellen starten leer, die alten Zeilen werden nicht übernommen. Jeder Server speichert beim ersten Join, was der Spieler dort gerade
    hat. So kommen keine Stände vom Space-Server auf den CyberEnte-Server, und kein aktuelles Inventar wird überschrieben.
- **Struktur (User, 2026-12-30):** Die beiden Server sind getrennte Konzepte (CyberEnte Vanilla und aktiv gespielt, Space bisher nur getestet).
  - Die Server-UUID ist in allen Spielerdaten ein zusätzlicher Schlüssel: Inventare, Homes, Freunde, Party, Einstellungen, Spielzeit und Tode,
    Geld, Missionen und alle Space-Daten (Flaggen, Lager, Truhen, Fracht, Fahrzeuge). Gemeinsam bleiben nur Technik-Tabellen (Whitelist, Netzwerk).
  - Config je Server (User, 2026-12-30), Entwurf in `CyberEnte-Core/config.json`:
    ```json
    "network": {
      "enabled": true,
      "database": "",
      "server": {
        "name": "cyberente",
        "id": "3f2a9c1e-…",
        "java":    { "host": "mc.cookieplanet.de", "port": 27010 },
        "bedrock": { "host": "", "port": 27013 },
        "features": { "sharedChat": true, "sharedPlayers": true, "sharedJoins": true, "switching": true, "switchEffect": true },
        "sync": { "bank": ["bank"] }
      },
      "servers": [ { "name": "space", "id": "b71d04aa-…", "sync": { "bank": ["bank"] } } ]
    }
    ```
    Aufbau (User, 2026-12-30): Alles zum eigenen Server steht in `server`; `features` ersetzt `chat`, `playerList`, `joinMessages`, `switching` und
    `switchEffect` (bleiben Schalter, nicht in `sync`). In `servers` stehen nur Name, ID und `sync`, Adressen und Features der anderen holt Core aus der
    Datenbank. Alte Configs stellt Core über eine neue `configVersion` selbst um.
    `sync` ordnet Gruppen ihre Datenarten zu; was in keiner Gruppe steht, liegt unter der eigenen ID, also getrennt. Gleiche Gruppe für dieselbe
    Datenart heißt geteilt, eine Datenart doppelt meldet Core. Standard ist `"bank": ["bank"], "whitelist": ["whitelist"]`, neue Server kommen so in die Liste. Datenarten:
    `inventories`, `homes`, `friends`, `party`, `settings`, `stats`, `wallet`, `bank`, `missions`, `space`, `whitelist`. Dazu Config-Umbau aller Plugins, siehe Plan.
  - Spielzeit und Tode je Server, die Befehle zeigen zusätzlich die Summe. Missionsfortschritt je Server.
  - Freunde und Party getrennt, Geld auf dem Server startet neu, Auktion, Rennen und Auszahlungen gehören zur Datenart `bank`.
  - Alte Tabellen umbenennen (`old_…`), neue mit sauberen Namen; Ausnahme von „nur additiv“, vorher Backup. Beim Wechsel der Gruppe kopiert Core vom
    alten Schlüssel nur, was der neue noch nicht hat; die Gruppe behält ihre Daten, die alten bleiben als Sicherung (User,
    2026-12-30, statt „aktuellste Version“). Umsetzung: `@DataOf` an den Entities, `ScopeMoves`, letzter Schlüssel je Tabelle in
    `data-keys.json` von Core; Party, offene Inventar-Änderungen und Ereignisse werden nicht kopiert.
  - Umstieg: Nur Inventare zählen (beim ersten Join speichern, siehe oben). Alles andere startet neu, die alten Tabellen bleiben als Sicherung.
    Die Bank bleibt erhalten.
- **Status:** entschieden, nicht begonnen
