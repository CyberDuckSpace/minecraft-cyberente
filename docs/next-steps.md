# Weitermachen – Stand und nächste Schritte

Stand: 2026-12-28. Diese Datei ist die Übergabe: Mit Verweis auf sie kann die Arbeit direkt
fortgesetzt werden. Pfade relativ zu `src/main/java/de/datenente/cyberente/`.

## Nächste Punkte

Auf die Frage „Was sind die nächsten Punkte?“ gilt diese Liste, in dieser Reihenfolge. Erledigte
Punkte entfernen und den Stand anpassen.

1. **Missionen, Raumschiffe, Shop, Party und Einstellungen** (User, 2026-12-27), in Arbeit:
   [concepts/missions-ships-party.md](concepts/missions-ships-party.md).
2. **Verdania** mit eigenem Missionsleiter, danach die weiteren Planeten: [concepts/space.md](concepts/space.md).
3. **Flugzeuge** als Fahrzeuge.
4. **Rennstrecken**, die sich nach Auswahl selbst bauen (vorgemerkt): [concepts/race-track.md](concepts/race-track.md).
5. **Flaggen Phase 3** – Wind-Richtung pro Welt, evtl. Rezept für das Flaggen-Item.
6. Zurückgestellt: InfoWorld, New Dimensions, Zufallsrezepte Phase 2 (Shift-Klick, in Space).

## Stand

Veröffentlicht: CyberEnte **3.11.5**, Core **3.1.6**, Space **0.2.9**, Resource Pack **3.0.16**, Java-Addon **1.0.6**, Bedrock-Addon **0.1.6** (Minecraft 26.3).
Offene Prüfungen zu Fahrzeugen, Mond, UFO, Missionen, Hühnern und Zufallsrezepten:
`docs/next-steps.md` in CyberEnte-Space. Was das Plugin kann, steht in [features.md](features.md), die Entscheidungen in
[decisions.md](decisions.md).

## Übergabe (2026-12-28)

Alles ist committet und auf GitHub. Diese Branches sind noch nicht veröffentlicht. Reihenfolge und Wünsche: [Plan](concepts/missions-ships-party.md).

| Repo | Branch | Inhalt | Es fehlt |
|---|---|---|---|
| Space | `feat/lobby-home` | Hauptstation, Krankenstation, Landeplätze ohne Rahmen | `master` mergen (5 Konflikte in Texten und Doku), Spiel- und Servertest |
| Space | `feat/missions-3` | Level, Missionsleiter, mehrere Missionen | letzter Teil `a08ecec`: Build, Spieltest, Servertests; Folia |
| Space, Pack | `feat/ships`, `work/ships` | Raumschiffe | `c7fcaf9` mit Core 3.1.6 bauen; Fehler im Spieltest: Rettungskabinen lassen fünf statt vier heraus und nehmen Tiere nicht wieder auf; Servertests 26.2, Folia |
| Space, Pack | `feat/shop`, `work/npcs` | Shop, NPC-Skins | nach den Missionen mergen |
| Core | `feat/party` | Party, Namen | nach 3.1.6 mergen, `ChatList` nutzen, Servertests; danach Namen in den Texten von CyberEnte |

Die Spieltests mit simulierten Spielern liegen nur lokal unter `~/.cache/cyberente-agents/probe-*`.

Danach: `/npc` in Core (Befehle mit Spieler- oder Admin-Rechten), Flaggen nach Space, Schutzzone sichtbar machen.

Space 0.2.9 ist nur auf Paper 26.3 im Servertest geprüft, 26.2 und Folia fehlen noch.

## Später auf dem Live-Server umstellen

- Space-Server: `recipes` in `vehicle.json` auf `true`, damit Spieler Fahrzeuge craften können (User, 2026-12-28: später). Vorher Freigabe holen.

## Datenbank: ein Verbindungspool im Core (beschlossen, offen)

**Befund** (User-Frage, 2026-12-28, im Quellcode gelesen): Core öffnet je Server fünf eigene Pools: Core selbst, Geld, Netzwerk, Flaggen (CyberEnte) und
Missionen (Space). Jeder hält mindestens 1 und höchstens 4 Verbindungen, mit der Party wird es ein Pool mehr. Nötig ist nur die eigene
`SessionFactory` je Plugin, wegen des Classloaders (ADR-053).

**Entschieden** (User, 2026-12-28, ADR-068): ein Pool im Core, jede `SessionFactory` bekommt ihn als fertige `DataSource`. Dazu Threads und Watchdog nur
einmal. Vor dem Mergen der Party umsetzen.

Beachten: Größe des Pools, kein Schließen durch ein einzelnes Plugin, Ausfall und Wiederverbinden testen. Zu klären: `openShared` erlaubt für Geld und
Netzwerk eine andere Datenbank (`network.database`), dafür bräuchte es einen zweiten Pool. Auf unseren Servern ist das Feld leer.

## Kurz blind beim Reisen (offen)

**Wunsch** (User, 2026-12-28): Beim Wechsel mit dem UFO und beim Teleportieren wird man kurz blind, als Übergang. Gilt auch für die Raumschiffe. Vorschlag:
eine gemeinsame Stelle in Core für UFO, `/spawn`, `/warp`, `/home` und `/tpa`, etwa eine Sekunde, abschaltbar. Prüfen, dass der Effekt immer wieder endet.

## `/back` (offen)

**Wunsch** (User, 2026-12-28): `/back` bringt zurück an den Ort vor dem letzten Teleport oder an den Ort des Todes. Beides ist getrennt einstellbar. Gehört
nach CyberEnte. Vorschlag: zwei Schalter und zwei Rechte (Teleport, Tod), zuerst aus, Countdown und sicherer Platz wie bei `/tpa`. Zu klären:
Verhältnis zu `/return` in Space.

## Warps je Welt (offen)

**Wunsch** (User, 2026-12-28): Auf dem Space-Server entsteht für jede Welt von selbst ein Warp. Das Warp-System bleibt in CyberEnte, Space meldet seine Welten
dort nur an (`getWarps().add(new FixedWarp(…))`). `feat/lobby-home` macht das schon für Hauptstation und Stationen. Offen: neue Welten aus
`/worlds`, Warp weg, wenn die Welt gelöscht wird, englische Namen statt `mondstation`.

## Zu prüfen: Inventare in der Datenbank (ADR-050)

Geprüft auf Paper 26.2 mit MariaDB und einem simulierten Spieler: Import der alten Dateien aus 3.10.4, 200 Wechsel
hintereinander, Items mit Verzauberung, Shulker, Rüstung und Nebenhand, Datenbank-Ausfall mit Sperre und
Freigabe, harter Absturz. Offen: Item am Cursor, Tod und Respawn in einer anderen Gruppe, Creative-Welt bei
Ausfall, fehlende Welt beim Join, Folia und echte Clients.

## Zu prüfen: Schalter (ADR-057)

Geprüft auf Paper 26.2 mit MariaDB und simulierten Spielern: jede Funktion aus und an, Aufräumen bei `/vanish`, `/god`, Sitzen,
Flaggen, AFK, Tag/Nacht und `/tpa`, Neustart, Umstieg mit eigener Welt und geänderten Texten. Offen: echte Clients (Java und
Bedrock), Folia, Quick Actions nach dem Neustart, Schild-Farben beim Umschalten.

## Zu prüfen: `/invsee` (ADR-051)

Geprüft auf Paper 26.2 mit MariaDB und simulierten Spielern: Nehmen, Ablegen, Teilen, Shift-Klick, gleichzeitige
Änderung, Endertruhe, andere Weltgruppe, offline bearbeiten und beitreten, nur ansehen, Datenbank-Ausfall,
Absturz und Stopp mitten in einer Änderung. Offen: echte Clients (Java und Bedrock), Aussehen des Fensters, Folia.

## Arbeitsweise im Repo

Regeln und Konventionen stehen in [agents/rules.md](agents/rules.md) und
[agents/conventions.md](agents/conventions.md).

## Gelernte Stolperfallen

- **Mobs mit `setAI(false)` bewegen sich gar nicht** (keine Velocity, keine Schwerkraft). Für
  gesteuerte Entities `setAware(false)` nehmen (Auto in CyberEnte-Space, `vehicles/Car`).
- **Passagier-Positionen nicht direkt nach dem Aufsteigen messen:** Der Server meldet die
  Displays im ersten Tick noch an der Spawn-Position. Höhen berechnen statt messen.
- Bukkit-Inventare nicht mit `==` vergleichen, sondern mit `equals` (Wrapper-Objekte).
- `List.copyOf(...).indexOf(null)` wirft eine NPE.
- `SignChangeEvent` selbst auslösen, damit Schutz-Plugins greifen; danach einen **frischen**
  Block-State holen, sonst überschreibt `update()` den PDC.
- Kaputte JSON-Configs werden als `*.broken-<zeit>` gesichert, bevor Standardwerte gespeichert
  werden (`JsonDocument`).
- **Dialoge auf Bedrock (Geyser):** Ohne Eingabefelder werden die Knöpfe echte Knöpfe. Mit
  Eingaben **und** mehreren Knöpfen macht Geyser daraus ein Formular mit einem Auswahlfeld
  „Aktion“ – unhandlich. Eingaben daher mit nur einem Knopf (Typ *notice*, Schließen löst den
  Knopf ebenfalls aus) und Auswahl/Bestätigung ohne Eingaben bauen.
- **Bukkit feuert Rechtsklicks in die Luft als bereits abgebrochen** (`PlayerInteractEvent`):
  kein `ignoreCancelled`, sondern `useItemInHand()` prüfen.
- **Paper-Plugin + Hibernate aus Core:** Hibernate findet die Entities nur, wenn es den
  Classloader des Plugins bekommt (`HibernateConnection`, ADR-024). Gleiches gilt für jede
  Bibliothek aus Core, die Plugin-Klassen per Name lädt.
- **Weltordner seit Paper 26.1:** Welten liegen nicht mehr als eigene Ordner im Server-Ordner,
  sondern unter `<hauptwelt>/dimensions/<namespace>/<schlüssel>/` – ohne eigene `level.dat`.
  Pfade immer über die API holen (`World#getWorldPath`, `Server#getLevelDirectory`), nicht aus
  World-Container + Name zusammensetzen.
- **Ping von Bedrock-Spielern:** `Player#getPing()` misst nur Geyser → Server (≈ 0, wenn Geyser
  auf dem Server läuft). Den echten Wert liefert `GeyserConnection#ping()`
  (`BedrockPlayers#ping`); Geyser meldet 0, wenn es ihn nicht kennt.
- **Bedrock klickt nicht in die Luft:** Der Bedrock-Client schickt einen Rechtsklick in die Luft
  nur bei Items mit eigener Benutzung (Essen, Werfen …), bei einer Uhr gar nichts. Der Linksklick
  (Armschwung) kommt an und erscheint als `LEFT_CLICK_AIR` – das Menü-Item reagiert darauf.
- **Bedrock-Bewegungstasten bei Touch/Controller:** Geyser setzt vorwärts/rückwärts/links/rechts,
  sobald der Stick um irgendeinen Wert ausgelenkt ist (keine Totzone). Für Lenkung per
  `Player#getCurrentInput()` unbrauchbar (das Auto lenkte ständig) – Bedrock-Fahrer lenken über
  die Blickrichtung (`Car#steerTowards`).
- **Hilfe auf Bedrock:** Klick- und Hover-Events im Chat gibt es auf Bedrock nicht. Anleitungen
  für Bedrock-Spieler als Dialog (`menu/HelpMenu`), Texte in `help.json` ohne Java-Tasten
  (Schleichen statt Shift, „Rechtsklick bzw. Benutzen“).
- **Update-Ordner von Paper:** Paper tauscht beim Start nur eine Jar, die in `plugins/update/` **genauso
  heißt** wie die Jar in `plugins/` – der Updater nimmt daher den Namen der laufenden Jar, nicht den des
  Release-Assets. Record-Komponenten dürfen nicht `notify`/`wait` heißen (kollidiert mit `Object`); der
  Config-Schlüssel `notify` liegt daher in einer Lombok-Klasse (`UpdaterObject#isNotify`).
- **Modrinth:** Geyser veröffentlicht dort nur `beta`-Builds, Floodgate für Paper gar nicht (nur
  Fabric/NeoForge) und GeyserMC hat keine GitHub-Releases – beide stehen in `updater.json` nur als Hinweis.
  BlueMap hat je Loader eine eigene Datei (`-paper`/`-spigot`), daher Standard-Loader nur `paper`.
  Versionsnummern fremder Plugins sind kein SemVer (`5.31-paper`, `5.9+build.3904`, `2026.1.5.0`) –
  `Version.parseLoose` vergleicht nur Zahlen (+ Build-Nummer), ein Suffix ist dort kein Pre-Release.
- **PaperMC-Download-API (Fill v3):** `builds/latest` ignoriert `?channel=` (liefert auch ALPHA) – Kanal immer selbst
  filtern. Folia hat nicht für jede Version stabile Builds (26.2 nur `BETA`). Fill verlangt einen User-Agent mit
  Kontakt-Link. `./gradlew runServer`/`runFolia` starten die Server-Jar aus dem Gradle-Cache
  (`~/.gradle/caches/run-task-jars/…`) – `/cyberente update server install` dort nicht ausführen.
- **`List.of(...).contains(null)`** wirft NPE (auch in `ResourcePackTarget#oldest` getroffen) –
  `stream().anyMatch(Objects::isNull)` nehmen.
- **`settings.restart-script`:** Paper hat dafür keine API (`Bukkit.spigot().getConfig()` ist zum Entfernen
  markiert); `RestartMode.restartScript` liest `spigot.yml` selbst. `Bukkit.restart()` stoppt ohne Skript.
- **Geänderte Texte brauchen neue Schlüssel:** `plugins/CyberEnte/messages.json` auf dem Server enthält alle
  Schlüssel und überschreibt die mitgelieferten Texte – ein geänderter Text unter altem Schlüssel kommt dort nie
  an. Text inhaltlich ändern = neuen Schlüssel nehmen, den alten löschen (verschwindet beim nächsten Start aus der
  Datei, einmal eine Log-Warnung). `help.json` liegt nur in der Jar, dort reicht die Änderung.
- **MessagesTest:** String-Literale wie `"a.b"` gelten als Nachrichtenschlüssel – Dateinamen auf `.json`,
  `.yml` u. ä. sind ausgenommen, URLs immer mit `https://` am Anfang schreiben. Auch Config-Pfade wie
  `"java.enabled"` gelten als Schlüssel – zusammensetzen (`JAVA + "enabled"`, `EntrySettingsReader`).
