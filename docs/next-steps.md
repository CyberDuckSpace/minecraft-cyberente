# Weitermachen – Stand und nächste Schritte

Stand: 2026-12-28. Diese Datei ist die Übergabe: Mit Verweis auf sie kann die Arbeit direkt
fortgesetzt werden. Pfade relativ zu `src/main/java/de/datenente/cyberente/`.

## Nächste Punkte

Auf die Frage „Was sind die nächsten Punkte?“ gilt diese Liste, in dieser Reihenfolge. Erledigte
Punkte entfernen und den Stand anpassen.

1. **Der Plan in Stufen** (User, 2026-12-28), in Arbeit: [concepts/missions-ships-party.md](concepts/missions-ships-party.md#reihenfolge),
   bis Verdania und Flugzeuge. In Etappen testen, mergen, veröffentlichen (nur Patch) und auf beide Server laden, vorher Backup im Panel. Nur für diesen
   Plan darf der Agent selbst mergen und Releases erstellen (User, 2026-12-28).
2. Weitere Planeten nach Verdania: [concepts/space.md](concepts/space.md).
3. **Rennstrecken**, die sich nach Auswahl selbst bauen (vorgemerkt): [concepts/race-track.md](concepts/race-track.md).
4. **Flaggen Phase 3** – Wind-Richtung pro Welt, evtl. Rezept für das Flaggen-Item.
5. Zurückgestellt: InfoWorld, New Dimensions, Zufallsrezepte Phase 2 (Shift-Klick, in Space).

## Stand

Veröffentlicht: CyberEnte **3.11.5**, Core **3.1.6**, Space **0.2.9**, Resource Pack **3.0.16**, Java-Addon **1.0.6**, Bedrock-Addon **0.1.6** (Minecraft 26.3).
Offene Prüfungen zu Fahrzeugen, Mond, UFO, Missionen, Hühnern und Zufallsrezepten:
`docs/next-steps.md` in CyberEnte-Space. Was das Plugin kann, steht in [features.md](features.md), die Entscheidungen in
[decisions.md](decisions.md).

## Übergabe (2026-12-28)

Alles ist fertig gebaut und getestet, es fehlt nur das Mergen, in dieser Reihenfolge (je Repo enthält jeder Branch die davor). Wünsche: [Plan](concepts/missions-ships-party.md).

| Repo | Branch | Inhalt |
|---|---|---|
| Core | `feat/one-pool` (#15) | Ein Verbindungspool (ADR-068) |
| Core | `feat/party` (#16) | Party, Namen, kurz blind beim Reisen |
| Core | `feat/npc` (#17) | `/npc` statt `/server npc` und `/bank npc` |
| Core | `feat/give` (#18) | `/give` für alle Items, richtige Befehle nicht mehr rot |
| Space | `feat/lobby-home` (#16) | Hauptstation, Krankenstation, feste Warps |
| Space | `feat/missions-3` (#17) | Level, Missionsleiter, mehrere Missionen |
| Space | `feat/ships` (#18) | Raumschiffe |
| Space | `feat/shop` (#19) | Shop mit Nova, Warps je Welt |
| Space | `feat/zone-border` (#20) | Geschützte Zonen 30 Blöcke weit und fest, sichtbare Grenze |
| CyberEnte | `docs/answered-questions` (#96) | `/back`, Antworten des Users |
| Pack | `work/ships` | Raumschiffe und Skins (`work/npcs` ist enthalten) |

Der Pack-Branch ändert auch das Modell des UFOs: erst zusammen mit dem Release von Space auf `master`. Nach dem Release der Party kommen die Namen in die
Texte von CyberEnte, dazu die Schalter `names`, `blindness` und `npc` für die Zeilen der Hilfe (`topics.feature`).

Getestet sind Build, Servertests auf Paper 26.2, 26.3 und Folia und Spieltests mit simulierten Spielern, nicht mit echten Clients. Die Spieltests
liegen nur lokal unter `~/.cache/cyberente-agents/probe-*`.

Nach dem Release von Core: `/npc` und das neue `/give` in `docs/commands.md`, `docs/folia.md` und `docs/configuration.md` eintragen, ADR-067 anpassen
(`/give` gibt auch besondere Items, `/item` bleibt), die Arten `warp` (CyberEnte) und `shop` (Space, statt `/shop npc`) anmelden, Flaggen nach Space.

**`send-namespaced: false`** in `spigot.yml` hält Wörter mit Doppelpunkt von den Clients fern: `/item cyberente:ufo` wird rot, geht aber. Behoben in
`feat/give` (`Nodes.acceptOwnIds`). Neue Befehle mit solchen Wörtern brauchen das auch. Bis dahin hilft `send-namespaced: true`. Offen für den User: was an
`/give` „ein bisschen anders“ aussehen soll.

## Später auf dem Live-Server umstellen

- Space-Server: `recipes` in `vehicle.json` auf `true`, damit Spieler Fahrzeuge craften können (User, 2026-12-28: später). Vorher Freigabe holen.
- Space-Server: Welten neu erstellen, wenn sich an ihnen etwas geändert hat (User, 2026-12-28), zusammen mit dem Release, das die Änderung bringt. Gemeint sind
  Mond, Mars und Lobby, nie `world` (Annahme). Vorher Backup im Panel, danach ohne weitere Rückfrage (User, 2026-12-28) und dem User berichten: Bauten und Kisten darin gehen verloren.
  Die offenen PRs brauchen es nicht: Gelände und Stationen sind gleich, die Lobby baut sich in bestehenden Welten selbst um (`LobbyFrames`, `LobbyBay`).
  Nötig wird es wohl mit Lufterzeuger, größerer Hauptbasis und kleinen Basen.

## Zu prüfen: `/back`, kurz blind beim Reisen, Warps je Welt

Gebaut (User, 2026-12-28) und mit einem simulierten Spieler auf Paper 26.3 geprüft. `/back` und `/return` bleiben getrennt. Die Blindheit (Core,
`docs/travel.md`) schaltet der Admin für alle und jeder Spieler für sich. Warps je Welt (Space, `world_warps`) gibt es für alle Welten außer der alten
Hauptwelt mit Nether und End. Offen: echte Clients (Java und Bedrock), wie lange es dunkel sein soll, `/back` auf Folia mit Spielern.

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
