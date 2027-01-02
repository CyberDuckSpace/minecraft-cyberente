# Architektur-Entscheidungen (ADR)

Nach Themen geordnet. Neue bekommen die nächste freie Nummer und kommen in die Datei ihres Themas. „–“: Im ADR steht kein Status.

## [Grundlagen: Aufbau, Plugins, Schalter](decisions/basics.md)

| Nr. | Titel | Status |
|---|---|---|
| [001](decisions/basics.md#adr-001-ein-scheduler-interface-für-paper-und-folia) | Ein Scheduler-Interface für Paper und Folia | – |
| [002](decisions/basics.md#adr-002-capability-checks-statt-folia-flag) | Capability-Checks statt Folia-Flag | – |
| [003](decisions/basics.md#adr-003-constructor-injection-statt-service-locator) | Constructor Injection statt Service-Locator | – |
| [007](decisions/basics.md#adr-007-shutdown-reihenfolge) | Shutdown-Reihenfolge | – |
| [012](decisions/basics.md#adr-012-permission-defaults) | Permission-Defaults | akzeptiert |
| [024](decisions/basics.md#adr-024-paper-plugin-paper-pluginyml) | Paper-Plugin (`paper-plugin.yml`) | akzeptiert |
| [035](decisions/basics.md#adr-035-einstellbare-werte-in-configjson-380) | Einstellbare Werte in `config.json` (3.8.0) | akzeptiert |
| [039](decisions/basics.md#adr-039-eigene-dateien-vehiclejson-und-worldsjson-391) | Eigene Dateien `vehicle.json` und `worlds.json` (3.9.1) | akzeptiert |
| [049](decisions/basics.md#adr-049-cyberente-space-als-eigenes-plugin-auf-eigenem-server) | CyberEnte-Space als eigenes Plugin auf eigenem Server | akzeptiert, Umzug offen |
| [052](decisions/basics.md#adr-052-auto-ufo-mond-und-mars-nur-noch-in-cyberente-space-jede-funktion-schaltbar) | Auto, UFO, Mond und Mars nur noch in CyberEnte-Space, jede Funktion schaltbar | akzeptiert |
| [055](decisions/basics.md#adr-055-cyberente-core-statt-extended-drei-plugins) | CyberEnte-Core statt Extended, drei Plugins | umgesetzt |
| [057](decisions/basics.md#adr-057-alle-funktionen-von-cyberente-schaltbar-worlds-in-space) | Alle Funktionen von CyberEnte schaltbar, `/worlds` in Space | umgesetzt |
| [062](decisions/basics.md#adr-062-nur-core-installieren-jedes-plugin-mit-eigenem-ordner) | Nur Core installieren, jedes Plugin mit eigenem Ordner | – |
| [071](decisions/basics.md#adr-071-befehle-beim-passenden-plugin-ein-fenster-für-alle-schalter) | Befehle beim passenden Plugin, ein Fenster für alle Schalter | umgesetzt |
| [076](decisions/basics.md#adr-076-warnung-wenn-core-cyberente-und-space-nicht-zusammenpassen) | Warnung, wenn Core, CyberEnte und Space nicht zusammenpassen | umgesetzt |

## [Datenbank, Inventare und Netzwerk](decisions/database.md)

| Nr. | Titel | Status |
|---|---|---|
| [004](decisions/database.md#adr-004-datenbank-nur-asynchron) | Datenbank nur asynchron | – |
| [008](decisions/database.md#adr-008-eigener-db-executor-statt-taskscheduler) | Eigener DB-Executor statt TaskScheduler | – |
| [009](decisions/database.md#adr-009-atomare-hql-updates) | Atomare HQL-Updates | – |
| [042](decisions/database.md#adr-042-hikaricp-pool-und-mindest-version-von-extended) | HikariCP-Pool und Mindest-Version von Extended | – |
| [050](decisions/database.md#adr-050-inventare-der-welt-gruppen-in-der-datenbank) | Inventare der Welt-Gruppen in der Datenbank | akzeptiert |
| [056](decisions/database.md#adr-056-items-ohne-nbtapi-speichern) | Items ohne NBTAPI speichern | umgesetzt |
| [059](decisions/database.md#adr-059-server-nur-über-die-datenbank-verbinden) | Server nur über die Datenbank verbinden | umgesetzt |
| [068](decisions/database.md#adr-068-ein-verbindungspool-im-core) | Ein Verbindungspool im Core | umgesetzt |
| [074](decisions/database.md#adr-074-eigene-daten-je-server-in-der-gemeinsamen-datenbank) | Eigene Daten je Server in der gemeinsamen Datenbank | entschieden |
| [075](decisions/database.md#adr-075-spielmodi-mit-eigenen-inventaren-und-eigenem-geld-auf-einem-server) | Spielmodi mit eigenen Inventaren und eigenem Geld auf einem Server | umgesetzt |

## [Space Coins und Bank](decisions/money.md)

| Nr. | Titel | Status |
|---|---|---|
| [058](decisions/money.md#adr-058-space-coins-in-core) | Space Coins in Core | umgesetzt |
| [061](decisions/money.md#adr-061-eigenes-geld-je-server-gemeinsame-bank) | Eigenes Geld je Server, gemeinsame Bank | umgesetzt |
| [070](decisions/money.md#adr-070-space-coins-als-item-und-coins) | Space Coins als Item und `/coins` | umgesetzt |
| [077](decisions/money.md#adr-077-eine-tasche-für-alle-spielmodi) | Eine Tasche für alle Spielmodi | umgesetzt |

## [Chat, Texte, Menüs und Befehle](decisions/players.md)

| Nr. | Titel | Status |
|---|---|---|
| [006](decisions/players.md#adr-006-ci-absichern-statt-entfernen) | `/ci` absichern statt entfernen | – |
| [010](decisions/players.md#adr-010-chat-renderer-statt-cancel--rebroadcast) | Chat-Renderer statt Cancel + Rebroadcast | – |
| [011](decisions/players.md#adr-011-minimessage-im-spieler-chat--style-tags-für-alle-voller-satz-für-ops) | MiniMessage im Spieler-Chat – Style-Tags für alle, voller Satz für OPs | akzeptiert |
| [014](decisions/players.md#adr-014-namensregeln-für-homes-und-welten) | Namensregeln für Homes und Welten | akzeptiert |
| [018](decisions/players.md#adr-018-farbige-schilder-mit--codes-und-style-tags) | Farbige Schilder mit `&`-Codes und Style-Tags | akzeptiert |
| [019](decisions/players.md#adr-019-spieler-statistiken--eigene-werte-für-alle-fremde-nur-für-ops) | Spieler-Statistiken – eigene Werte für alle, fremde nur für OPs | akzeptiert |
| [020](decisions/players.md#adr-020-todesnachrichten-über-den-schadenstyp) | Todesnachrichten über den Schadenstyp | akzeptiert |
| [021](decisions/players.md#adr-021-befehle-über-paper-brigadier-statt-commandmap) | Befehle über Paper-Brigadier statt CommandMap | akzeptiert |
| [022](decisions/players.md#adr-022-spielertexte-in-messagesjson-hilfe-themen-in-helpjson) | Spielertexte in `messages.json`, Hilfe-Themen in `help.json` | akzeptiert |
| [023](decisions/players.md#adr-023-schnellmenü-als-paper-dialog-quick-actions-über-ein-datapack) | Schnellmenü als Paper-Dialog, Quick Actions über ein Datapack | akzeptiert |
| [036](decisions/players.md#adr-036-teleport--und-op-befehle-spawn-tp-tpa-god-vanish--380) | Teleport- und OP-Befehle (`/spawn`, `/tp`, `/tpa`, `/god`, `/vanish` …, 3.8.0) | akzeptiert |
| [051](decisions/players.md#adr-051-invsee-auch-offline-kopien-in-der-datenbank) | `/invsee` auch offline, Kopien in der Datenbank | akzeptiert |
| [060](decisions/players.md#adr-060-tabliste-und-seitenleiste-mit-logo) | Tabliste und Seitenleiste mit Logo | umgesetzt |
| [065](decisions/players.md#adr-065-serverwechsel-führt-in-die-lobby) | Serverwechsel führt in die Lobby | umgesetzt |
| [067](decisions/players.md#adr-067-ein-aussehen-und-eine-ordnung-für-befehle-menüs-und-texte) | Ein Aussehen und eine Ordnung für Befehle, Menüs und Texte | umgesetzt |
| [072](decisions/players.md#adr-072-player-ersetzt-invsee-und-leert-inventare-endgültig) | `/player` ersetzt `/invsee` und leert Inventare endgültig | – |
| [073](decisions/players.md#adr-073-unterbefehle-statt-freier-namen-sofortiger-teleport-für-ops) | Unterbefehle statt freier Namen, sofortiger Teleport für OPs | – |

## [Updater und Resource Pack](decisions/updater.md)

| Nr. | Titel | Status |
|---|---|---|
| [025](decisions/updater.md#adr-025-updater-über-github-releases) | Updater über GitHub-Releases | akzeptiert |
| [026](decisions/updater.md#adr-026-updater-für-fremd-plugins-und-resource-pack-cyberente-restart-320) | Updater für Fremd-Plugins und Resource Pack, `/cyberente restart` (3.2.0) | akzeptiert |
| [027](decisions/updater.md#adr-027-automatische-updates-per-autoupdate-am-eintrag-prüfung-alle-480-minuten-320) | Automatische Updates per `autoUpdate` am Eintrag, Prüfung alle 480 Minuten (3.2.0) | akzeptiert |
| [028](decisions/updater.md#adr-028-geheimnisse-für-private-quellen-quellen-url-und-geysermc-320) | Geheimnisse für private Quellen, Quellen `url` und `geysermc` (3.2.0) | akzeptiert |
| [029](decisions/updater.md#adr-029-resource-pack--prompt-in-updaterjson-neu-auch-bei-geänderter-sha-1-320) | Resource Pack – Prompt in `updater.json`, neu auch bei geänderter SHA-1 (3.2.0) | akzeptiert |
| [030](decisions/updater.md#adr-030-automatische-updates-mit-pre-release-schalter-automatischer-neustart-schalter-per-befehl) | Automatische Updates mit Pre-Release-Schalter, automatischer Neustart, Schalter per Befehl | akzeptiert |
| [031](decisions/updater.md#adr-031-fehlende-plugins-installieren-installmissing-340) | Fehlende Plugins installieren (`installMissing`, 3.4.0) | akzeptiert |
| [032](decisions/updater.md#adr-032-installmissing-nur-für-den-kern-befehl-dafür-übersicht-der-update-befehle-350) | `installMissing` nur für den Kern, Befehl dafür, Übersicht der Update-Befehle (3.5.0) | akzeptiert |
| [033](decisions/updater.md#adr-033-backups-aufräumen-cyberente-update-info-check-installiert-automatisch-360) | Backups aufräumen, `/cyberente update info`, `check` installiert automatisch (3.6.0) | akzeptiert |
| [034](decisions/updater.md#adr-034-server-software-paperfolia-per-befehl-aktualisieren-370) | Server-Software (Paper/Folia) per Befehl aktualisieren (3.7.0) | akzeptiert |
| [038](decisions/updater.md#adr-038-kompakte-updater-ausgabe-im-chat) | Kompakte Updater-Ausgabe im Chat | akzeptiert |

## [Welten, Fahrzeuge und alles in Space](decisions/space.md)

| Nr. | Titel | Status |
|---|---|---|
| [005](decisions/space.md#adr-005-ein-chicken-listener-belohnung-konfigurierbar) | Ein Chicken-Listener, Belohnung konfigurierbar | – |
| [013](decisions/space.md#adr-013-sitz-schweine-und-auto-boote-nicht-persistent) | Sitz-Schweine und Auto-Boote nicht persistent | akzeptiert |
| [015](decisions/space.md#adr-015-canvas-unterstützung-für-welten-management-ohne-build-dependency) | Canvas-Unterstützung für Welten-Management ohne Build-Dependency | akzeptiert |
| [016](decisions/space.md#adr-016-auto-aus-sitz-schwein-block-displays-und-server-steuerung) | Auto aus Sitz-Schwein, Block-Displays und Server-Steuerung | akzeptiert |
| [017](decisions/space.md#adr-017-flaggen-aus-block-display-spalten-daten-in-der-db) | Flaggen aus Block-Display-Spalten, Daten in der DB | akzeptiert |
| [037](decisions/space.md#adr-037-hupe-als-tonfolge-mit-zwei-arten-380) | Hupe als Tonfolge mit zwei Arten (3.8.0) | akzeptiert |
| [040](decisions/space.md#adr-040-eigene-hupen-sounds-aus-dem-resource-pack-391) | Eigene Hupen-Sounds aus dem Resource Pack (3.9.1) | akzeptiert |
| [041](decisions/space.md#adr-041-automodelle-und-gespeicherte-auto-wahl-394) | Automodelle und gespeicherte Auto-Wahl (3.9.4) | akzeptiert |
| [043](decisions/space.md#adr-043-auto-auf-java-als-item-model-aus-dem-pack) | Auto auf Java als Item-Model aus dem Pack | – |
| [044](decisions/space.md#adr-044-mond-als-survival-welt-mit-raumstation-raumauto-und-mondkühen) | Mond als Survival-Welt mit Raumstation, Raumauto und Mondkühen | akzeptiert |
| [045](decisions/space.md#adr-045-zufallsrezepte-welt-mit-fester-vertauschung) | Zufallsrezepte-Welt mit fester Vertauschung | akzeptiert |
| [046](decisions/space.md#adr-046-mond-mit-kratern-eigenen-biomen-meteoroiden-und-abwehr-laser) | Mond mit Kratern, eigenen Biomen, Meteoroiden und Abwehr-Laser | akzeptiert |
| [047](decisions/space.md#adr-047-mond-strukturen-als-datapack-strukturen) | Mond-Strukturen als Datapack-Strukturen | akzeptiert |
| [048](decisions/space.md#adr-048-ufo-für-den-flug-zwischen-erde-und-mond) | UFO für den Flug zwischen Erde und Mond | akzeptiert, Bedienung und Reise ersetzt durch ADR-063 |
| [053](decisions/space.md#adr-053-hühner-und-zufallsrezepte-in-cyberente-space-datenbank-für-andere-plugins) | Hühner und Zufallsrezepte in CyberEnte-Space, Datenbank für andere Plugins | akzeptiert |
| [054](decisions/space.md#adr-054-erste-mission-mit-mondkristallen-eigener-erzblock) | Erste Mission mit Mondkristallen, eigener Erzblock | akzeptiert |
| [063](decisions/space.md#adr-063-ufo-wie-ein-auto-raumanzug-mars-als-survival-welt-menüs-als-kiste) | UFO wie ein Auto, Raumanzug, Mars als Survival-Welt, Menüs als Kiste | umgesetzt |
| [064](decisions/space.md#adr-064-fahrzeuge-statt-autos-boote) | Fahrzeuge statt Autos, Boote | umgesetzt |
| [066](decisions/space.md#adr-066-luft-in-räumen-geschützte-zonen-ufo-strahl-mit-modus) | Luft in Räumen, geschützte Zonen, UFO-Strahl mit Modus | umgesetzt |
| [069](decisions/space.md#adr-069-flaggen-in-cyberente-space) | Flaggen in CyberEnte-Space | umgesetzt |
