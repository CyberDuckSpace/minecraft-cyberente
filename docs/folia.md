# Paper & Folia – Regeln

CyberEnte wird gegen `dev.folia:folia-api` kompiliert und deklariert `folia-supported: true` in `paper-plugin.yml`. Damit muss **jeder** Code auf beiden Plattformen korrekt sein.

## Grundprinzip

Folia hat keinen Main-Thread. Die Welt ist in **Regionen** aufgeteilt, jede tickt in einem eigenen Thread. Code darf eine Entity / einen Block nur im Thread der besitzenden Region anfassen.

Paper bietet dieselben Scheduler-APIs an – dort laufen sie einfach im Main-Thread. **Ein Codepfad reicht**, eine Unterscheidung `if (folia)` ist nur für nicht unterstützte Features nötig.

## Welcher Scheduler wofür?

| Scheduler | Zugriff | Verwenden für |
|---|---|---|
| `Bukkit.getGlobalRegionScheduler()` | globale Region | Weltzeit (`getTime`), globale Zustände, BossBar, Iteration über Spieler zum *Dispatchen* |
| `Bukkit.getRegionScheduler()` (+ `Location`) | Region an der Position | Blöcke setzen, Strukturen, Spawns, Truhen-Inventar |
| `entity.getScheduler()` | Region der Entity, folgt ihr | alles an einer Entity/einem Spieler (Teleport, Attribute, Scoreboard-Ersatz, Nachrichten mit Location) |
| `Bukkit.getAsyncScheduler()` | eigener Thread-Pool | DB, HTTP, Datei-IO – **keine** Welt-/Entity-API |

Im Plugin abstrahiert durch `scheduler/TaskScheduler` (siehe [architecture.md](architecture.md)).

## Harte Regeln

1. **`Bukkit.getScheduler()` / `BukkitRunnable` verboten** – wirft auf Folia `UnsupportedOperationException`.
2. **Delay ≥ 1 Tick** bei Global/Region/Entity-Scheduler (`runDelayed`, `runAtFixedRate`). `0` → `IllegalArgumentException`. Nur der `AsyncScheduler` akzeptiert 0.
3. **Keine eigenen Executors** (`Executors.newScheduledThreadPool`) für Bukkit-Arbeit – deren Threads besitzen keine Region.
4. **`teleportAsync` nie mit `.get()`** blockieren – auf Paper friert das den Main-Thread ein (Deadlock-Gefahr beim Chunk-Laden), auf Folia den Region-Thread. Stattdessen `.thenAccept(...)`. Arbeit im Callback, die die Welt anfasst, wieder über Region-/Entity-Scheduler einplanen.
   Wer in einem Fahrzeug sitzt, wird auf Folia nicht teleportiert (`false`): vorher `leaveVehicle()`, wie in `back/Teleports`.
5. **Entity-Scheduler hat einen `retired`-Callback** – wird aufgerufen, wenn die Entity entfernt wurde. Ersetzt `isValid()`-Prüfungen aus fremden Threads.
6. **Geteilter Zustand thread-sicher**: Maps, die aus Events geschrieben werden (`AFKDetector`, `DeathSkullListener`), als `ConcurrentHashMap`. Events kommen auf Folia aus verschiedenen Region-Threads.
7. **Welt-weite Entity-Iteration** (`world.getEntities()` + `remove()`) ist auf Folia nicht erlaubt – Entities selbst tracken und über ihren Scheduler entfernen.
8. **Blockierendes IO nie im Main-/Region-Thread** (DB, `ImageIO.read(URL)`, Hibernate-Reconnect).

## Nicht unterstützt auf Folia – vorhandene Guards

| API | Guard | Stelle | Verhalten auf Folia |
|---|---|---|---|
| `WorldCreator.createWorld` | `supportsWorldManagement()` | `special/WorldLoader.java:44` | Auf Folia: Welten aus `worlds.json` werden nicht geladen (Warnung im Log). Auf Canvas: werden geladen. |
| `createWorld` / `Bukkit.unloadWorld` / Löschen | `supportsWorldManagement()` | `worlds/WorldManagement` in Space (`denyWorldManagement`) | Auf Folia: `generate`, `remove`, `delete` melden „nicht verfügbar“; auf Canvas funktionieren sie (Unload via `unloadWorldAsync`); `tp` geht überall |
| Scoreboard-Teams | `supportsScoreboards()` | `special/AFKDetector.java:72, 167, 218` | kein AFK-Prefix, AFK-Status/Broadcast funktioniert |
| Zeichen fürs Team | `supportsScoreboards()` | `staff/marks/` | nichts über dem Kopf; die Namen stehen unter der Tabliste (braucht `tabList`) |
| Eigenes Scoreboard je Spieler | `supportsScoreboards()` | `scoreboard/Sidebars` in Space | keine Seitenleiste, kein `/sidebar`, eine Meldung im Log. Die Tabliste geht |
| `world.getEntities()` + `remove()` beim Disable | `supportsWorldEntityIteration()` | `StairSittingListener#clean` | Cleanup übersprungen; Sitz-Schweine sind `setPersistent(false)` und verschwinden beim Chunk-Unload/Neustart von selbst |

## Canvas (Folia-Fork)

[Canvas](https://docs.canvasmc.io/canvas/developers/api/world-loading/) stellt Welten-Erstellen und -Entladen wieder her:

- **Erstellen:** normales `WorldCreator#createWorld`, aber auf dem **Global Tick Thread** (`scheduler.runGlobal`, außer beim Startup). `/worlds generate` läuft deshalb jetzt immer über `runGlobal`.
- **Entladen:** eigene API `Server#unloadWorldAsync(World, boolean save, callback)`, Rückgabe `void`, Callback bekommt `WorldUnloadResult` (`SUCCESS` = ok). Ebenfalls auf dem Global Tick Thread. Die Welt darf keine Spieler mehr enthalten (wir teleportieren vorher alle in die Overworld) und nicht die Overworld sein.
- **Erkennung:** keine dokumentierte Klasse – das Plugin prüft per Reflection, ob `unloadWorldAsync` existiert (`CanvasWorldUnloader.detect`). So braucht der Build keine Canvas-Dependency (primär läuft Paper).
- **Ungetestet:** Callback-Typ und Enum-Werte stammen aus der Doku, nicht aus einem echten Canvas-Server.

## AsyncChatEvent

`AsyncChatEvent` läuft in einem Async-Thread. Dort **keine** Entity-Daten lesen (`player.getLocation()`) und nichts an der Welt ändern. `ChatListener` spielt den Ping-Sound deshalb per `scheduler.runOn(player, …)` ab und formatiert über `chatEvent.renderer(…)` statt das Event abzubrechen und neu zu broadcasten.

## Plugin-Tasks und Features → Scheduler

| Task / Feature | Scheduler | Stelle |
|---|---|---|
| WorldLoader | `runGlobalLater(…, 2)`; Folia: übersprungen | `CyberEnte` |
| DB-Watchdog | `runAsyncTimer(10 s, 30 s)`, bricht sich nach `close()` selbst ab | `hibernate/Databases` |
| Datenbank anderer Plugins | je Plugin ein eigener Executor (2 Threads), Watchdog gemeinsam; Antwort per `runOn(player)` des Plugins | `hibernate/PluginDatabase` |
| DB-Arbeit (Join/Quit/Death/Home/PlayTime) | eigener DB-Executor (2 Threads) über `CompletableFuture`; Antwort per `runOn(player)` | `hibernate/Databases`, `commands/HomeCommand` |
| Inventare der Welt-Gruppen | Wechsel im Thread des Spielers (Events und `runGlobalTimer(…, 20, 20)` → `runOn(player)`), dort auch Journal und Spielerdatei schreiben, weil sie vor dem nächsten Schritt sicher sein müssen; Laden und Schreiben der Datenbank auf dem DB-Executor, je Spieler nacheinander, Ergebnis per `runOn(player)`. Folia meldet keinen Weltwechsel, dort greift der Timer (bis zu 1 s später) | `inventories/` |
| Spielmodi | Modus je Spieler in einer `ConcurrentHashMap`, aus jedem Thread lesbar; er wechselt im Thread des Spielers zusammen mit den Items, auf Folia bis zu 1 s nach der Welt | `modes/` (Core) |
| Wer hat das Resource Pack | `PlayerResourcePackStatusEvent`/`PlayerQuitEvent` in ein `ConcurrentHashMap`-Set | `platform/ResourcePackPlayers` |
| PlayTime | `runGlobalTimer(1, 1200)` für den UUID-Snapshot, atomares `addPlaytime` auf dem DB-Executor, Unsichtbare in `vanish_playtime` | `special/PlayTime` |
| Schalter (`/cyberente features`) | Schalten und Aufräumen per `runGlobal`; Spieler per `runOn(player)`. Der Zustand ist aus jedem Thread lesbar und wird bei jedem Ereignis gefragt | `features/Switches` (Core), `CyberEnteServices` |
| AFK-Check | `runGlobalTimer(1, 20)`, pro Spieler `runOn(player, checkStatus)` | `special/AFKDetector` |
| Tag/Nacht-BossBar | `runGlobalTimer(…, 20)`, Handle wird in `removeAll()` abgebrochen | `special/DayNight` |
| ChatImage-Download | `runAsync` → `runGlobal` → pro Spieler `runOn` | `commands/ChatImageCommand` |
| `/worlds tp`, World-Unload | `whenComplete` → `runGlobal`/`runOn`; Unload erst nach `allOf(teleports)` | `worlds/WorldManagement` in Space, `utils/worlds/CustomWorldCreator` |
| Ping-Sound im Chat | `runOn(player, …)` | `listeners/ChatListener` |
| `/sign` | im Thread des Spielers; das Schild ist in Reichweite und damit in derselben Region | `commands/SignCommand` |
| `/info <spieler>` | Daten des Ziels per `runOn(target)`, Antwort per `runOn(sender)`; TPS = Region des Fragenden | `commands/stats/InfoCommand` |
| `/player` | Fenster zeigt nur Kopien; jeder Klick wird im Thread des Ziels geprüft und gebucht, danach bekommt der Betrachter das Item in seinem Thread | `invsee/InvseeWindow`, `inventories/InventoryAccess` |
| Kurz blind beim Reisen | Dunkel machen, warten und losreisen per `runOn(player)`; Folia hat kein Ereignis für Teleports, deshalb gehen alle Befehle durch `Teleports` | `travel/TravelFade`, `back/Teleports` |
| `/gm` | Spielmodus per `runOn(target)`, Antwort an einen Spieler per `runOn(sender)` | `commands/GameModeCommand` |
| Schnellmenü `/menu` | Dialog im Thread des Spielers gebaut; Knopf-Callbacks (Thread nicht dokumentiert) per `runOn(player)`, dort `performCommand` | `menu/Menus` |
| Quick Actions (Klick im Datapack-Dialog) | `PlayerCustomClickEvent` → `runOn(player)` | `listeners/QuickMenuListener` |
| Menü-Item (Rechtsklick) | `PlayerInteractEvent` im Thread des Spielers, öffnet den Dialog direkt | `listeners/QuickMenuListener`, `menu/MenuItem` |
| Datapack `cyberente-menu` schreiben | `runGlobalLater(…, 2)` liest den Weltnamen, Datei-IO per `runAsync` | `CyberEnte`, `menu/QuickActionsDatapack` |
| Updater (GitHub-/Modrinth-/URL-Abfrage inkl. HEAD, Download, Prüfsumme, Dateien, Lesen von `manifest.json`, Schreiben von `updater-lock.json`) | mit `checkOnStart`: `runAsync` beim Start (entfällt, wenn `lastCheck` jünger als das Intervall ist; Timer startet dann nach dem Rest) und `runAsyncTimer` alle `checkIntervalMinutes`; `updater-lock.json` wird async geschrieben (prüfen, danach Einträge mit `autoUpdate` installieren; Timer bricht nach `stop()` selbst ab) sowie bei `/update` (`install` installiert, `list` async wegen der Pack-Zeile); der kurze Stand ohne Argument liest nur die Stände im Speicher und antwortet direkt im Thread des Befehls; ein Lauf zur Zeit; Antwort per `runOn(sender)` bzw. `runGlobal` (Konsole); Hinweise an OPs: `runGlobal` → pro Spieler `runOn`, beim Join `runOnLater(player, …, 60)` (Update- und Neustart-Hinweis, ohne Datei-IO); `stop()` beim Disable | `updater/Updater`, `updater/pack/ResourcePackTarget` |
| Resource Pack an Java-Spieler | `PlayerJoinEvent` im Thread des Spielers, `sendResourcePacks` mit dem im Speicher gehaltenen Stand (kein IO) | `listeners/ResourcePackListener`, `updater/pack/ResourcePackSender` |
| Neustart-Countdown | `runGlobalTimer(…, 20, 20)` (Ansagen per `broadcast`, am Ende `Bukkit.restart()`/`Bukkit.shutdown()` im Global-Thread; läuft `CriticalWork`, tickt er weiter, bis sie fertig ist); `spigot.yml` lesen per `runAsync` beim Start des Countdowns; `cancel` bricht den Timer ab, `shutdown()` beim Disable ebenso | `restart/ServerRestart` |
| Automatischer Neustart | `restartNeeded()` aus dem Async-Thread des Updaters → `runGlobal(evaluate)`; Spielerzahl nur im Global-Thread lesen; Warten auf leeren Server per `runGlobalTimer(…, 600, 600)`, beendet bei `stop()`/`cancel` | `restart/AutoRestart` |
| Kritische Vorgänge | `CriticalWork` (`ConcurrentHashMap`, aus jedem Thread); Tickets um Installationen (`Updater#install`, Async) und Welt-Aktionen (Erstellen im Global-Thread, Entladen/Löschen bis zum `whenComplete`) | `restart/CriticalWork`, `worlds/WorldManagement` in Space |
| Server-Software (`/update server`, `info server`) | nur per Befehl, nie per Timer: Fill-API-Abfragen, Download, Hash, Backup und Umbenennen der Server-Jar per `runAsync` (eine Sperre, `CriticalWork`-Ticket); Antwort per `runOn(sender)` bzw. `runGlobal` (Konsole); Join-Hinweis `runOnLater(player, …, 60)` ohne IO; `ServerBuildInfo` beim Plugin-Start | `updater/server/ServerCommands`, `ServerUpdates` |
| Updater-Schalter per Befehl | `runAsync`: Datei neu lesen, ändern, speichern, alten `Updater` unter seiner Sperre stoppen (`retire`), neuen bauen und starten (Ziele, `updater.secrets`); Antwort per `runOn(sender)`; ein Wechsel zur Zeit | `updater/UpdaterModule` |
| `/spawn`, `/setspawn` | Countdown wie bei `/tpa` (`TeleportWarmup`), danach Spawn lesen bzw. setzen per `runGlobal`, Teleport per `runOn(player)` + `teleportAsync`. `places.json` ist aus jedem Thread lesbar und wird per `runAsync` geschrieben | `commands/teleport/SpawnCommand`, `SetSpawnCommand`, `places/` |
| `/warp` | Countdown wie bei `/spawn`; Chunks per `getChunksAtAsync`, freien Platz suchen per `runAt(ziel)`, Teleport per `runOn(player)` + `teleportAsync`. Orte anderer Plugins werden aus jedem Thread gefragt | `places/Arrival`, `warps/WarpTravel`, `warps/Warps` |
| `/back` | Orte in einer `ConcurrentHashMap`; sie werden beim eigenen Teleport gemerkt (`Teleports`), weil Folia kein `PlayerTeleportEvent` kennt. Suche und Teleport wie bei `/warp` | `back/`, `places/Arrival` |
| `/tp`, `/tpa` | Position des Ziels per `runOn(ziel)`, Teleport per `runOn(spieler)` + `teleportAsync` (`thenAccept`); Anfragen und Countdowns in `ConcurrentHashMap`s, Countdown `runOnTimer(spieler, …, 1, 20)` in `TeleportWarmup`, Ablauf `runGlobalLater`; Bedrock-Formular-Knöpfe per `runOn(spieler)` | `commands/teleport/` |
| `/heal`, `/feed`, `/god`, `/vanish` | Aktion per `runOn(ziel)`, Antwort per `runOn(absender)`; Zustand im PDC des Spielers | `commands/staff/`, `staff/` |
| Vanish: verstecken/zeigen | `hidePlayer`/`showPlayer` im Thread des **versteckten** Spielers (berührt seinen Tracker), Set der Unsichtbaren als `ConcurrentHashMap` | `staff/Vanish` |
| Leise Kisten | Kopie im Thread des Spielers, Abgleich jeden Tick per `runOnTimer(spieler)`, Kiste nur, solange `Bukkit.isOwnedByCurrentRegion(kiste)` gilt (sonst schließt die Kopie und die Änderungen des Spielers seit dem letzten Abgleich werden an ihm rückgängig gemacht) | `staff/SilentContainers` |
| Todesnachrichten, `/cyberente help`, Befehle allgemein | im Thread des Spielers (Event bzw. Befehl), kein Scheduler nötig | – |

## Auf Folia testen

`./gradlew serverTest -PtestFolia -PtestServer=26.3 -PtestDatabase=<host:port>` prüft Core und CyberEnte auf Folia, auch in der CI (Job `folia`). Simulierte
Spieler (`TestPlayer`) laufen dort in ihrer Region: Zugriffe auf sie über `act()`, auf Blöcke ohne Spieler über `onRegion()`. Jede Region hat einen eigenen
Thread, falsche Zugriffe lassen den Test scheitern. Was Folia nicht kann, steht als `SKIP` mit Grund im Ergebnis.

`build.gradle` nutzt `xyz.jpenilla.run-paper`: `./gradlew runServer` startet Paper (Ordner `run/`),
`./gradlew runFolia` Folia (Ordner `run-folia/`), beide mit Minecraft 26.2 und
CyberEnte-Core (GitHub-Release `coreVersion`); die EULA wird per
`-Dcom.mojang.eula.agree=true` akzeptiert. Beide starten (14.12.2026 geprüft: CyberEnte meldet `Server-Type: Folia`,
keine Fehler, sauberes Stoppen); ohne MariaDB bleiben die Datenbank-Funktionen aus.
