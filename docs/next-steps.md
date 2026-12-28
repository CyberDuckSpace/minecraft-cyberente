# Weitermachen – Stand und nächste Schritte

Stand: 2026-12-28. Diese Datei ist die Übergabe: Mit Verweis auf sie kann die Arbeit direkt
fortgesetzt werden. Pfade relativ zu `src/main/java/de/datenente/cyberente/`.

## Nächste Punkte

Auf die Frage „Was sind die nächsten Punkte?“ gilt diese Liste, in dieser Reihenfolge. Erledigte
Punkte entfernen und den Stand anpassen.

1. **Der Plan in Stufen** (User, 2026-12-28), in Arbeit: [concepts/missions-ships-party.md](concepts/missions-ships-party.md#reihenfolge),
   bis Verdania, Flugzeuge, [Rennstrecken](concepts/race-track.md) und Wachen. In Etappen testen, mergen, veröffentlichen und auf beide Server laden, vorher Backup im Panel. Nur für diesen
   Plan darf der Agent selbst mergen und Releases erstellen (User, 2026-12-28).
2. Weitere Planeten nach Verdania: [concepts/space.md](concepts/space.md).
3. **Flaggen Phase 3** – Wind-Richtung pro Welt, evtl. Rezept für das Flaggen-Item.
4. Zurückgestellt: InfoWorld, New Dimensions, Zufallsrezepte Phase 2 (Shift-Klick, in Space).

## Stand

Veröffentlicht: CyberEnte **4.0.0**, Core **4.0.0**, Space **1.0.1**, Resource Pack **4.1.0**, Java-Addon **2.0.0**, Bedrock-Addon **2.0.0** (Minecraft 26.3).
Offene Prüfungen zu Fahrzeugen, Mond, UFO, Missionen, Hühnern und Zufallsrezepten:
`docs/next-steps.md` in CyberEnte-Space. Was das Plugin kann, steht in [features.md](features.md), die Entscheidungen in
[decisions.md](decisions.md).

## Übergabe (2026-12-28)

Das große Release ist veröffentlicht und auf beiden Servern installiert, der Plan bis Nr. 22 und Nr. 29 ist damit fertig. Auf dem Space-Server ist `bases` an, Mond und
Mars sind neu erstellt. **Jetzt ist Pause:** Mit Nr. 23 geht es erst weiter, wenn der User es sagt.

**Angehalten (User, 2026-12-28): eigene Bilder in den Menüs.** Der Code ist fertig und mit Servertests auf 26.3, 26.2 und Folia getestet, das Pack 4.1.0 ist veröffentlicht.
Beim Weitermachen, in dieser Reihenfolge:

1. Core 4.1.0 mergen (PR 26 in Core, Branch `feat/menu-pictures`) und auf das Release warten.
2. Space 1.1.0 mergen (gleicher Branch); die Prüfung dort braucht das Release von Core.
3. Submodule hier nachziehen, die Versionen im Stand anpassen und diesen Branch mergen.
4. Neues Backup, falls die vom 2026-12-28 („vor Core 4.1.0“, „vor Space 1.1.0“) zu alt sind, dann auf beide Server.
5. `shop.json` auf dem Space-Server erst mit Space 1.1.0 anpassen, die alte Version kennt unsere Items nicht als Symbol. Vom User freigegeben: Symbole
   `ship_scout`, `laser_gun` und `suit_helmet`; dazu Gravitationslaser (150, Missionen), Laser Gun (200) und 8 Raketen (20, beide Kampf).

Getestet mit Servertests auf Paper 26.2, 26.3 und Folia, einem Update von den alten Versionen (auch mit neu erstelltem Mond und Mars) und einzeln mit simulierten Spielern,
nicht mit echten Clients. Die Spieltests liegen nur lokal unter `~/.cache/cyberente-agents/probe-*`.

Alle anderen neuen Funktionen sind auf den Servern noch **aus**, der User schaltet sie selbst ein (User, 2026-12-28): `/cyberente enable <funktion>` und
`/space enable <funktion>`. In vorhandenen `shop.json` fehlen Gravitationslaser, Raketen und Laser Gun, siehe Konfiguration von Space.

Offen aus dem Plan: Coin-Item als Bonus für die letzte Stufe einer Mission (`coins.give` mit Schlüssel). `CyberEnteSpace.java` aufteilen.

Auf dem Space-Server darf der Agent jederzeit aktualisieren, neu starten und Welten neu erstellen, auch wenn Spieler online sind; auf dem CyberEnte-Server nur,
wenn niemand online ist (User, 2026-12-28). `world` bleibt immer unberührt.

**`send-namespaced: false`** in `spigot.yml` hält Wörter mit Doppelpunkt von den Clients fern, richtige Befehle würden rot. Neue Befehle mit solchen Wörtern
brauchen `Nodes.acceptOwnIds` (Core).

## Zu prüfen: Lichter auf Bedrock

Nur in gerenderten Vorschauen und mit simulierten Spielern geprüft, nicht im Spiel. Auf dem Server (Geyser), am besten nachts:

- **Gehen Lichtkegel, Bremslichter und Auspuff überhaupt an?** Space schreibt den Zustand (fährt, dunkel, bremst) in das linke Bein des Rüstungsständers
  (`BedrockSignal`), Geyser macht daraus `q.skin_id`. Dass ein Modell am Kopf das lesen kann, ist nirgends beschrieben. Sonst sieht alles aus wie vorher.
- Kommt das Triebwerksfeuer im Flug (`q.ground_speed`), die kleine Flamme mit Pilot, und geht nach dem Aussteigen alles aus?
- Richtung und Helligkeit der Kegel, grüner Schein unter dem UFO, Felgen von außen (waren falsch herum), nichts verschwindet am Bildrand.

Im Addon: Helligkeit der Lichtkegel, Bremslichter, Auspuff, Lenkrad.

## Später auf dem Live-Server umstellen

- Space-Server: `recipes` in `vehicle.json` auf `true`, damit Spieler Fahrzeuge craften können (User, 2026-12-28: später). Vorher Freigabe holen.
- Space-Server: Welten neu erstellen, wenn sich an ihnen etwas geändert hat (User, 2026-12-28), zusammen mit dem Release, das die Änderung bringt. Gemeint sind
  Mond, Mars und Lobby, nie `world` (Annahme). Vorher Backup im Panel, danach ohne weitere Rückfrage (User, 2026-12-28) und dem User berichten: Bauten und Kisten darin gehen verloren.
  Nötig wird es wohl mit Lufterzeuger, größerer Hauptbasis und kleinen Basen.

## Zu prüfen: Flaggen in Space (ADR-069)

Gebaut (User, 2026-12-28): Code, Hilfe und Schalter der Flaggen gehören zu Space, das Schalter, Grenzen und eigene Entwürfe einmal von hier übernimmt. Neues
CyberEnte und neues Space am besten im selben Neustart installieren, sonst ruhen die Flaggen bis zum nächsten. Prüfstand:
[next-steps von Space](https://github.com/keksgauner/minecraft-cyberente-space/blob/master/docs/next-steps.md).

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
