# Entscheidungen: Updater und Resource Pack

Format: Kontext → Entscheidung → Konsequenzen. Übersicht aller: [decisions.md](../decisions.md).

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
