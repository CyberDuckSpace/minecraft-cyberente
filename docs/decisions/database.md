# Entscheidungen: Datenbank, Inventare und Netzwerk

Format: Kontext → Entscheidung → Konsequenzen. Übersicht aller: [decisions.md](../decisions.md).

## ADR-004: Datenbank nur asynchron

- **Kontext:** DB-Aufrufe und Hibernate-Reconnect blockierten den Main-Thread; Read-Modify-Merge führte zu Lost Updates.
- **Entscheidung:** Repositories liefern `CompletableFuture` und laufen auf einem DB-Executor (siehe ADR-008); Transaktionen mit Rollback über `HibernateConnection.fromTransaction`/`inTransaction`; kein Reconnect nach `close()`.
- **Konsequenzen:** Aufrufer arbeiten mit Callbacks und springen für Welt-/Spieler-Aktionen per `runOn(player)` zurück. Umgesetzt in `580539c`, `4ab4a77`.

## ADR-008: Eigener DB-Executor statt TaskScheduler

- **Kontext:** Der Scheduler wird beim Disable als Erstes gestoppt; über ihn laufende DB-Writes (lastLeave, Playtime) würden abgebrochen.
- **Entscheidung:** `Databases` besitzt einen festen Pool mit 2 Daemon-Threads (`CyberEnte-DB-n`). `close()` wartet bis zu 5 s auf offene Arbeit.
- **Konsequenzen:** Letzte Writes beim Shutdown gehen nicht verloren; parallele DB-Last ist begrenzt. Arbeit nach `close()` schlägt sofort mit `DatabaseUnavailableException` fehl.

## ADR-009: Atomare HQL-Updates

- **Kontext:** Read-Modify-`merge` in getrennten Sessions überschrieb parallele Änderungen (Lost Updates).
- **Entscheidung:** `update SQLPlayer set deaths = deaths + 1 …`, Playtime für alle Online-Spieler in einem `UPDATE … WHERE uuid IN (…)`; `updated` wird explizit gesetzt (HQL-Bulk-Updates umgehen `@PreUpdate`).
- **Konsequenzen:** Kein `savePlayer` mehr; Entities werden nur noch gelesen. Umgesetzt in `2f0540b`.

## ADR-042: HikariCP-Pool und Mindest-Version von Extended

- **Kontext:** Hibernate lief mit dem eingebauten Pool, der nicht für den Betrieb gedacht ist. Paper kennt keine
  Mindest-Version für die Abhängigkeit CyberEnte-Extended.
- **Entscheidung:** Extended 3.0.2 bringt `hibernate-hikaricp` mit. `HibernateConnection` nutzt HikariCP
  (4 Verbindungen, 1 im Leerlauf), wenn die Klasse da ist, sonst den eingebauten Pool. `platform/ExtendedVersion`
  prüft beim Start, ob Extended mindestens `MINIMUM` (3.0.2) ist, und warnt sonst im Log.
- **Konsequenzen:** Ein zu altes Extended schaltet das Plugin nicht ab: Der Updater kann das neue Extended dann
  noch installieren. Braucht das Plugin etwas Neues aus Extended, wird `MINIMUM` angehoben.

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

## ADR-056: Items ohne NBTAPI speichern

- **Entscheidung (User, 2026-12-27):** Inventare und Totenköpfe speichern Items mit der Item-Serialisierung von Paper.
- **Umsetzung:** Neuer Text beginnt mit `paper:`. Älterer Text wird weiter gelesen: `OldItems` zerlegt ihn in einzelne Items
  und gibt sie an Paper. Ein Servertest prüft das mit Daten, die NBTAPI geschrieben hat.
- **Konsequenzen:** NBTAPI ist nicht mehr nötig. Zurück auf eine Version vor 3.11.0 geht nur mit einem Backup der Datenbank,
  weil sie das neue Format nicht kennt.
- **Status:** umgesetzt, noch nicht veröffentlicht

## ADR-059: Server nur über die Datenbank verbinden

- **Entscheidung (User, 2026-12-27):** Server tauschen sich nur über eine gemeinsame Datenbank aus: Chat, Spielerliste,
  Wechsel mit `/server <name>`, Menü oder Figur. Kein Proxy.
- **Umsetzung:** Tabellen `network_servers` und `network_messages`, Abfrage alle 0,5 Sekunden. Der Wechsel nutzt die
  Transfer-Funktion von Minecraft, bei Bedrock die von Geyser.
- **Konsequenzen:** Standard aus. Jeder Server braucht einen eigenen Namen und `accepts-transfers=true`.
- **Status:** umgesetzt, mit zwei Paper-Servern und simulierten Spielern getestet, noch nicht veröffentlicht. Offen: echte
  Clients

## ADR-068: Ein Verbindungspool im Core

- **Kontext:** Core, Geld, Netzwerk, Flaggen und Missionen öffnen je einen eigenen Pool mit 1 bis 4 Verbindungen (ADR-053).
- **Entscheidung (User, 2026-12-28):** Es gibt nur einen Pool, und er gehört Core. Alle Plugins nutzen ihn mit, keins öffnet eigene Verbindungen.
- **Konsequenzen:** Jedes Plugin behält seine `SessionFactory` (eigener Classloader), bekommt aber die `DataSource` von Core. Nur Core schließt den Pool.
  Nutzt ein Server für Geld oder Netzwerk eine andere Datenbank (`network.database`), bekommt diese einen zweiten Pool.
- **Status:** umgesetzt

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

## ADR-075: Spielmodi mit eigenen Inventaren und eigenem Geld auf einem Server

- **Kontext:** Auf dem Space-Server laufen mehrere Spielmodi: Space (Space Station, Mond, Mars …) und das Minigame Lucky Block. Nach
  [ADR-074](#adr-074-eigene-daten-je-server-in-der-gemeinsamen-datenbank) hat ein Server je Datenart genau einen Schlüssel, Geld gilt also überall.
- **Entscheidung (User, 2027-01-01):** Inventare, Endertruhe und die Coins in der Tasche sind je Modus getrennt, alles andere bleibt gemeinsam. Die Bank ist für alle
  Modi dieselbe: Wer Coins in einem anderen Modus braucht, zahlt sie ein und hebt sie dort ab. Startgeld, tägliche Belohnung und Spielzeit gibt es deshalb nur einmal für
  alle Modi, in die Tasche des Modus, in dem man gerade ist. Aufbau und Config wie bei
  den Servern, Schlüssel ist eine feste ID je Modus. `/coins top` zählt Server und Modus, auf dem man ist, dazu die gemeinsame Bank, aber nicht das Geld auf anderen
  Servern, und steht allen offen.
- **Umsetzung:**
  - Ein Modus ist eine Menge von Welt-Gruppen (`modes` in `worlds.json`, aufgebaut wie `sync`). So können Inventar und Modus sich nicht widersprechen. Die
    Inventare brauchen keinen neuen Schlüssel. Welten ohne Gruppe gehören immer zum Hauptspiel.
  - Schlüssel der Tasche: der von `wallet` plus `/<modus>`, im Hauptspiel ohne Zusatz. Die Bank behält ihren Schlüssel von vor den Modi, mit einer Zeile je Spieler
    für alle Modi. Ohne Bank liegt nur das Geld des Hauptspiels in `money_accounts`, die Taschen der anderen Modi gehören dem Server. Alte Zeilen bleiben, wo sie
    sind, nichts wird kopiert.
    `money_log` und `money_coins` bekommen nur eine Spalte `playMode`, leer heißt Hauptspiel.
  - Startgeld und Belohnungen behalten ihre Schlüssel von vor den Modi. Ein Buchungsschlüssel gilt für alle Modi, in einem anderen gibt er `ALREADY_BOOKED`.
  - Der Modus eines Spielers ist der der Items, die er trägt. Er wechselt zusammen mit ihnen, auch auf Folia.
  - `core.getMoney()` bleibt die Tasche des Hauptspiels, damit ältere Plugins weiter richtig buchen. Einen anderen Modus nennt man ausdrücklich: `in` und `of` meinen dessen Tasche und die gemeinsame Bank.
  - Wer eine Buchung beginnt, beendet sie im selben Modus. Münz-Items gelten nur in ihrem Modus und behalten sonst ihren Wert.
  - Jeder Modus hat seine Endertruhe, alle seine Gruppen teilen sie. Die von vor den Modi bleibt die des Hauptspiels. Sie wird wie das Inventar einer Gruppe
    gespeichert (Zeile `?ender_chest/<modus>` in `group_inventories`, keine neue Tabelle) und in einem Schritt mit ihm getauscht: erst beide lesen, beide ins
    Journal, beide ersetzen, dann Marken und Items in einer Spielerdatei speichern. Scheitert etwas, bleibt beides.
  - `/player` in CyberEnte zeigt und ändert die Endertruhe jedes Modus, auch offline und auf anderen Servern. Der Knopf erscheint erst ab zwei Modi.
  - Befehle zum Reisen (`/tpa`, `/home`, `/back`, `/spawn`, `/warp`) führen auch in einen anderen Modus. Die Items wechseln dann wie bei jedem Weltwechsel.
  - Die Generatoren `LUCKY_BLOCK` und `TEST` in Core sind gelöscht, Lucky Block bekommt in Space einen neuen.
- **Verworfen:** UUID der Welt als Schlüssel (ändert sich beim Neuerstellen, ein Modus hat mehrere Welten); eigene Liste von Welten je Modus neben den
  Welt-Gruppen (könnte ihnen widersprechen); Endertruhe außerhalb des Hauptspiels sperren; `core.getMoney()` liefert automatisch den Modus des Spielers (Auszahlungen an Abwesende wären unklar);
  eigene Bank je Modus (Coins kämen nie in einen anderen Modus); Belohnungen nur ins Hauptspiel (man sähe sie im Minigame nicht).
- **Konsequenzen:** Alle Server mit derselben Datenbank brauchen diese Version von Core. Lager, Auktion, Shop und Portale von Space sind nicht getrennt, Space
  muss sie im Minigame sperren oder den Modus nennen.
- **Status:** umgesetzt. Die eigene Tasche je Modus ist ersetzt durch [ADR-077](money.md#adr-077-eine-tasche-für-alle-spielmodi)
