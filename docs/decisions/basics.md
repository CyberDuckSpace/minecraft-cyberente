# Entscheidungen: Grundlagen: Aufbau, Plugins, Schalter

Format: Kontext → Entscheidung → Konsequenzen. Übersicht aller: [decisions.md](../decisions.md).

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

## ADR-007: Shutdown-Reihenfolge

- **Kontext:** Die DB wurde vor dem Stopp der Tasks geschlossen; laufende Tasks lösten einen Reconnect aus (Leak).
- **Entscheidung:** `scheduler.shutdown()` zuerst, dann Entity-Cleanup, AFK/DayNight, `databases.close()` (leert den DB-Executor), Rezepte zurücksetzen. Jeder Schritt einzeln abgesichert. Umgesetzt in `2f1de46`.

## ADR-012: Permission-Defaults

- **Kontext:** Kein Permission-Plugin auf dem Server – `default: op` heißt daher „alle OPs“, `default: true` „alle Spieler“.

- **Entscheidung:** `cyberente.chatimage`, `cyberente.clearchat`, `cyberente.worlds` → `default: op`; `cyberente.ping`, `cyberente.trash`, `cyberente.home`, `cyberente.afk`, `cyberente.vehicle` → `default: true`. `/worlds` prüft die Permission statt `isOp()`. Umgesetzt in `72a6173`, `/vehicle` für alle in `a461615`.
- **Konsequenzen:** `/clearchat`, `/ci`, `/worlds` nur noch für OPs bzw. mit Permission.
- **Nachtrag (PR #10):** für alle (`true`): `cyberente.flag`, `cyberente.sign.color`, `cyberente.seen`, `cyberente.playtime`, `cyberente.death`, `cyberente.info`, `cyberente.deathmessages`. Nur OPs (`op`): `cyberente.flag.give`, `cyberente.stats.others`, `cyberente.info.location`, `cyberente.invsee`, `cyberente.invsee.modify`.
- **Status:** akzeptiert

## ADR-024: Paper-Plugin (`paper-plugin.yml`)

- **Kontext:** Das Plugin war ein Bukkit-Plugin (`plugin.yml` mit `depend`/`softdepend`).
- **Entscheidung (User):** Umstellung auf `paper-plugin.yml`. Abhängigkeiten stehen unter `dependencies.server`: CyberEnte-Extended Pflicht, NBTAPI, Floodgate und Geyser-Spigot optional – alle mit `load: BEFORE` und `join-classpath: true`, weil Paper-Plugins einen eigenen Classloader haben und sonst weder die Bibliotheken aus Extended noch die NBTAPI-Klassen noch (per Reflection in `platform/BedrockPlayers`) die Floodgate-/Geyser-API sehen. Permissions bleiben in der Datei; Befehle kommen weiter über Brigadier (ADR-021).
- **Konsequenzen:** `build.gradle` setzt die Version in `paper-plugin.yml` ein. `depend`/`softdepend` gibt es dort nicht mehr. Hibernate (aus Extended) sieht die Klassen des Plugins nicht von selbst: `HibernateConnection` übergibt den Plugin-Classloader per `BootstrapServiceRegistryBuilder#applyClassLoader`, sonst „Unable to load class SQLPlayer“. Live zu prüfen: NBTAPI, Bedrock-Erkennung.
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

## ADR-049: CyberEnte-Space als eigenes Plugin auf eigenem Server

- **Kontext (User, 2026-12-26):** Planeten, Raumschiffe und Missionen sollen ein eigenes Spiel werden. CyberEnte soll
  nur die Grundlagen behalten.
- **Entscheidung:**
  - Neues Plugin CyberEnte-Space (`other/minecraft-cyberente-space`) mit CyberEnte als Pflicht-Abhängigkeit. Es läuft
    auf einem eigenen Server.
  - Mond, Mars, UFO, Auto und `/worlds` ziehen mit gleichem Verhalten um. Inventare der Welt-Gruppen kommen in die
    Datenbank. Missionen laufen in der offenen Welt.
  - Was sonst noch umzieht, steht im [Konzept](../concepts/space.md).
  - Der Updater aktualisiert Space, wo es installiert ist, und installiert es nie von selbst.
- **Konsequenzen:** Öffentliche Klassen von CyberEnte sind jetzt Schnittstelle: Änderungen daran können Space brechen.
  Space baut gegen ein Release, neue Anschlüsse sind dort erst nach einem CyberEnte-Release nutzbar.
  Welten mit unbekanntem Generator werden nicht mehr geladen, statt Vanilla-Gelände zu bekommen.
- **Status:** akzeptiert, Umzug offen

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

## ADR-055: CyberEnte-Core statt Extended, drei Plugins

- **Kontext (User, 2026-12-27):** Core soll alles Gemeinsame enthalten, CyberEnte die Basis-Befehle, Space den Rest. CyberEnte
  installiert die beiden anderen selbst, neu installiert ist in Space alles aus.
- **Entscheidung:** Aus Extended wird CyberEnte-Core mit Datenbank, Inventaren, Menüs, Texten und Updater. Aufteilung und
  offene Schritte stehen im [Konzept](../../archive/2026-12-31/notes/core.md).
- **Umsetzung:**
  - Core ist im Deskriptor von CyberEnte optional. Fehlt es, lädt `PluginInstaller` es mit Prüfsumme, CyberEnte bleibt bis
    zum Neustart aus. `CyberEnte` darf deshalb kein Feld mit einem Typ aus Core haben, alles steht in `CyberEnteServices`.
  - Die Dateien bleiben in `plugins/CyberEnte/` (seit ADR-062 eigener Ordner) und die Schlüssel im Namespace `cyberente`, sonst gingen Inventare verloren.
  - Core meldet `/invsee` nicht selbst an: Befehle lassen sich nur in `onEnable` des eigenen Plugins registrieren.
- **Konsequenzen:** Der Umstieg braucht zwei Neustarts. Wer dazwischen spielt, landet aus einer eigenen Welt am Spawn, sein
  Inventar stimmt nach dem zweiten Start wieder. Space 0.2.0 schaltet sich mit älterem CyberEnte ab.
- **Status:** umgesetzt, auf Paper 26.2 mit MariaDB und einem simulierten Spieler getestet, noch nicht veröffentlicht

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

## ADR-062: Nur Core installieren, jedes Plugin mit eigenem Ordner

- **Entscheidung (User, 2026-12-27):** Man installiert nur Core. Core holt und aktualisiert CyberEnte und Space,
  `/cyberente update` und `/cyberente restart` gehen auch ohne sie. Jedes Plugin hat seine Configs im eigenen Ordner, alte Dateien
  ziehen von selbst um. Erweiterbares steht als Liste in der Config; Werte des Mondes bleiben Konstanten.
- **Umsetzung:** `installMissing` gilt auch für CyberEnte und Space, Standard an; ein altes `installSpace: false` bleibt aus.
  Core registriert `/cyberente` (`root`), CyberEnte ergänzt `help` und `features`. `CoreFolder` verschiebt alles oder nichts und
  überschreibt nie. Missionen stehen in der `missions.json` von Space, eine fehlerhafte wird übersprungen.
- **Konsequenzen:** Ist der Updater aus, installiert auch niemand mehr Space. Alle drei Plugins müssen zusammen aktualisiert
  werden. Zurück zu einer alten Version geht nur, wenn man die Dateien zurücklegt. CyberEnte lädt ein fehlendes Core weiter selbst.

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

## ADR-076: Warnung, wenn Core, CyberEnte und Space nicht zusammenpassen

- **Kontext:** Die drei werden zusammen aktualisiert (ADR-062, ADR-071). Schlug ein Download fehl, endete ein Gemisch in einem `NoSuchMethodError` statt in
  einem klaren Satz.
- **Entscheidung (User, 2027-01-01):** Das Log nennt das zu alte Plugin und die nötige Version. Gestartet wird immer, auch wenn etwas nicht passt.
- **Umsetzung:**
  - `cyberente-versions.properties` in jeder Jar, beim Bauen aus `build.gradle` gefüllt. CyberEnte und Space verlangen die Versionen, gegen die sie gebaut sind.
  - Umgekehrt nennt Core die älteste Version von CyberEnte und Space (`oldestPlugins`), CyberEnte die von Space (`oldestSpace`). Diese Zahlen von Hand anheben, wenn
    dort etwas wegfällt, das die anderen nutzen.
  - Core vergleicht als Erstes beim Start alle Dateien (`core/VersionCheck`), auch gegen Plugins ohne eine.
  - Core bis 7.0.0 kennt die Datei nicht. Dann warnen CyberEnte und Space selbst (`OldCoreWarning`). Die Klasse kann weg, wenn kein Server mehr so ein Core hat.
- **Status:** umgesetzt, noch nicht veröffentlicht
