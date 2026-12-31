# Weitermachen – Stand und nächste Schritte

Stand: 2026-12-31. Diese Datei ist die Übergabe: Mit Verweis auf sie kann die Arbeit direkt
fortgesetzt werden. Pfade relativ zu `src/main/java/de/datenente/cyberente/`.

## Nächste Punkte

Auf die Frage „Was sind die nächsten Punkte?“ gilt diese Liste, Gruppe für Gruppe (User, 2026-12-31). Was in einer Gruppe
steht, geht parallel (höchstens 4 Agenten). Erledigte Punkte entfernen und den Stand anpassen.

**A – beim User**
- **3D-Modelle** im Spiel ansehen (Laser Gun, Lasergewehr, Gravitationslaser, Bohrer, Mining-Laser, fliegende Bolzen; installiert).

**B – Grundlagen**
- Folia in der CI auch für CyberEnte und Space (Core läuft seit 2026-12-31, blockiert noch keinen Merge). Dafür `TestPlayer` auf Folia lauffähig machen.
- Danach **Updater-Signatur** (User, 2026-12-29): Jar und Pack in der Release-CI signieren und vor dem Ablegen prüfen, siehe [TODO](../TODO.md).

**C – große Funktionen auf Java**
- **Entenstadt Quakenburg** (in Arbeit), [Konzept](concepts/duck-town.md). In `master` von Space, noch ohne Release: Stadt mit Comic-Look, Entenmarkt und
  Missionen. Es fehlen die Bewohner und Fridolin, dann Space 2.7.0. Zuerst nur auf dem Space-Server einschalten (User, 2026-12-31). Danach die zweite
  Version mit den Erfindungen und der fahrenden Seilbahn.
- **Akku und Abnutzung** mit Ladepads, alles entschieden: [Konzept](concepts/battery-and-wear.md) (User, 2026-12-31).
- Zufallsrezepte Phase 2 (Shift-Klick, in Space).
- 3D-Modelle auf Java nachbessern, je nachdem, was der User in A findet.

**D – Bedrock**
- Erst die Bedrock-Zweige in Space und CyberEnte testen.
- Dann parallel: Panzerwagen (der Turm dreht sich im Modell nicht mit, nur der Schuss folgt) und 3D-Modelle mit Bolzen auf Bedrock.

**E – zum Schluss**
- Weitere Planeten nach Verdania (New Dimensions): [concepts/space.md](concepts/space.md).

## Stand

Veröffentlicht: CyberEnte **5.3.3**, Core **6.0.5**, Space **2.6.2**, Resource Pack **6.1.0** (Enten von Quakenburg), Java-Addon **2.3.0**, Bedrock-Addon **2.1.0** (Minecraft 26.3).
Offene Prüfungen zu Fahrzeugen, Mond, UFO, Missionen, Hühnern und Zufallsrezepten:
`docs/next-steps.md` in CyberEnte-Space. Was das Plugin kann, steht in [features.md](features.md), die Entscheidungen in
[decisions.md](decisions.md).

## Übergabe (2026-12-31)

Daten je Server ([ADR-074](decisions.md#adr-074-eigene-daten-je-server-in-der-gemeinsamen-datenbank)) ist auf beiden Servern installiert: Backup im Panel
(„vor Daten je Server“), beide gestoppt, Core 6.0.0, CyberEnte 5.3.0 und Space 2.6.0 abgelegt, in `updater.json` das Pack auf `CyberDuckSpace/…`, erst der
CyberEnte-Server, dann der Space-Server gestartet, `autoUpdate` wieder an. Die alten Tabellen heißen `old_*`, die Bankkonten sind übernommen (`/coins top` auf
dem Space-Server), die Server-IDs stammen aus `storage-server.txt`. Die Server waren dabei rund 8,5 Stunden aus, weil die Jars nach dem Pull einen
UUID-Namen hatten (siehe Stolperfallen).

Gruppe A (2026-12-31, mit Agenten): Core 6.0.3 (`/player` offline wartet auf die Datenbank), CyberEnte 5.3.1 (`/vanish` in `/seen` und `/info`),
Space 2.6.1 und 2.6.2 (Iris mit eigenem Skin; Belohnungen und eben hingestellte Fahrzeuge überstehen einen Absturz) auf beiden Servern installiert.
Offen dazu: `vehicles/Fleet` hat jetzt 613 Zeilen. Pack 5.2.0 bot Core nie an (Hauptversion unter Core 6), daher Pack 6.0.0, ebenfalls installiert.

Aufgefallen beim Start:

- Behoben in Core 6.0.2 (installiert 2026-12-31): Hinweis statt falscher Warnung bei leerem `network.database`, Muster der Flaggen in Menüs, Home-Namen nach
  einem Datenbank-Ausfall beim Join. `features.station_building` hat Space beim Umstellen der Config selbst entfernt.
- Der Updater hat Geyser 2.13.0 (Build 1360) installiert: Bedrock-Verbindung prüfen.

## Übergabe (2026-12-30)

Core 5.4.0, Space 2.5.0 und CyberEnte 5.2.0 hat der Updater am 2026-12-30 auf beiden Servern selbst installiert und neu gestartet (ohne eigenes
Backup davor, das nächtliche von 00:00 ist älter). Das Panel erreicht der Agent über die Client-API (`panel.privategsm.de`, Schlüssel liegt auf der Dev-VM). Was neu ist, steht im [Plan](concepts/gear-upgrades.md#umgesetzt).

- Space-Server: Mond und Mars neu, `earth`, `nether`, `end` und `verdania` an, neue `shop.json` (alte als Kopie daneben), Coins in `missions.json` und Preis der
  Lagerseite angehoben, `recipes` in `vehicle.json` an. Blindheit bei Reisen ist auf beiden Servern an.
- Die übrigen neuen Funktionen sind noch **aus**, der User schaltet sie selbst ein (User, 2026-12-28): `/space features`.
- Vorhandene `suit.json`, `upgrades.json`, `shop.json` und `missions.json` bekommen Neues ab Space 2.1.0 von selbst, eigene Werte bleiben.

Getestet: Unit-Tests und ein Servertest auf Paper 26.3. Auf 26.2 und Folia lief der endgültige Stand nicht (User, 2026-12-29: nur einmal testen).

Noch nicht im Spiel gesehen. Der User schaut es sich nebenbei an und meldet, was nicht passt:

- Fliegt die Hupe mit, und klingen die Motorgeräusche angenehm?
- Bleibt das Triebwerksfeuer hinter dem Schiff, auch bei schnellen Flugzeugen? Der Ausgleich ist gerechnet (`ShipEffects.SEEN_LATER_TICKS`).
- Upgrade-Bank, Rucksack, Laderaum, Frachtbox und Verladekiste im Stil der Java-Mod.
- Alles auf Bedrock.

Auf dem Space-Server darf der Agent jederzeit aktualisieren, neu starten und Welten neu erstellen, auch wenn Spieler online sind; auf dem CyberEnte-Server nur,
wenn niemand online ist (User, 2026-12-28). `world` bleibt immer unberührt.

**`send-namespaced: false`** in `spigot.yml` hält Wörter mit Doppelpunkt von den Clients fern, richtige Befehle würden rot. Neue Befehle mit solchen Wörtern
brauchen `Nodes.acceptOwnIds` (Core).

## Zu prüfen: Fahrzeuge auf Bedrock

- **Stehen Autos, Boote und Schiffe seit Pack 4.1.1 wieder richtig?** Vorher steckten sie im Boden, weil Bedrock nur den ersten Render-Controller auf den Kopf
  des Rüstungsständers setzt (User, 2026-12-28, Foto). Ursache aus dem Foto geschlossen, die Lösung ist noch nicht im Spiel gesehen.
- Die Lichter im Pack sind dafür aus. Zurück kommen sie nur mit einem Weg, der mit einem Controller auskommt, oder über das Addon.
- Im Addon: Helligkeit der Lichtkegel, Bremslichter, Auspuff, Lenkrad.

## Geyser

- Dunkle Formulare: Schalter `bedrockForms` in Core, Pack ab 4.3.0. Kampfauto mit eigenem Modell: `bedrock_cars` in Space, dazu `CyberEnte-Space-Geyser.jar` von Hand nach
  `plugins/Geyser-Spigot/extensions/`, der Updater kennt sie nicht. Beides ist auf keinem Gerät getestet, der User schaltet es auf dem Space-Server ein (2026-12-29).
- Geyser 2.13.0 ist für Minecraft 26.4: Auf 26.3 braucht es ein aktuelles ViaVersion, sonst kommen Bedrock-Spieler wohl nicht herein.
- Geyser 2.12.2 nutzt standardmäßig NetherNet statt RakNet. Auf beiden Servern aktualisiert der Updater Geyser automatisch: nach einem Neustart die Bedrock-Verbindung prüfen.

## Regeln für diesen Plan

Höchstens 4 Agenten gleichzeitig (User, 2026-12-29). Alle drei Plugins im selben Neustart aktualisieren.

### Antworten des Users

Alle Fragen zum installierten Plan sind durchgesprochen (User, 2026-12-29). Es bleibt, wie es gebaut ist, außer dem, was in
[gear-upgrades.md](concepts/gear-upgrades.md#entschieden) steht.

**Entschieden** (User, 2026-12-29): Raider selten auch auf dem Mond. In Schutzzonen ist jeder Schaden aus. Die Party darf mit einem Fahrzeug alles wie der Besitzer. Frei wird es 30 Minuten
nach dem Verlassen. Menüs einheitlich, je Bereich einstellbar. `/update`, `/coins history`, `/server list`, `/party list` und `/home list` werden auch Menüs. Drei getrennte Schalter beim
Verkaufen. Die alten Whitelists werden übernommen. Im Kreativmodus kann man weder kaufen noch verkaufen. Aus der Schutzzone darf man nach
draußen schießen. Wachen greifen auch Wither und Wärter an (den Enderdrachen nicht, Annahme). Wachen (`guards`) und Schutz vor Schaden (`safe_zones`) sind zwei Features. Sachen im
Verkaufsfenster fallen normal zu Boden oder kommen beim Tod in den Kopf. Missionen liegen teilweise weiter weg von der Basis, das Tempo der Schiffe bleibt.

### Testlücken

1. Folia läuft nur für Core in der CI, dort ohne echte Spieler (`TestPlayer` geht nur auf Paper).
2. Bedrock-Zweige in Space und CyberEnte sind gar nicht geprüft.

## Später auf dem Live-Server umstellen

- **Space-Server komplett zurücksetzen** (User, 2026-12-31), einmalig zusammen mit Quakenburg (Space 2.7.0), wenn niemand online ist:
  - Neu: alle Welten (auch `world`), alle Spielstände dieses Servers und alle Plugin-Einstellungen. Es bleiben Zugangsdaten, OPs, Whitelist und Bans.
  - Bank: alle Konten auf null, **auch auf dem CyberEnte-Server** (gemeinsame Konten). Sonst bleibt der CyberEnte-Server unberührt.
  - Vorher: Backup im Panel **und** die Datenbank getrennt sichern, denn das Panel-Backup enthält sie nicht. In der Datenbank nur Zeilen mit der Server-ID von
    Space löschen, dazu die Konten.
  - Tabellen: Fast alle haben `scope`. Einzeln behandeln: `space_auction`, `space_race_stakes` und `space_payouts` (liegen bei der Bank, gehören aber nur zu
    Space), `money_coins` und `space_station_chest_payments` (Spalte `server`). Gelten für beide
    Server, nicht anfassen: `players`, `vanish_state`, `network_*`, `whitelist_*`, `money_log`.
  - Zugang: Die Datenbank ist von der Dev-VM aus nicht erreichbar. Der Agent darf dafür **einmalig** den Admin-Zugang nutzen (User, 2026-12-31): nur
    `s6_cyberente`, erst wenn Space 2.7.0 fertig ist, beide Server leer sind und die Sicherung geprüft ist. Danach gilt die Erlaubnis nicht mehr.
  - Danach: `duck_town` nur dort einschalten.
- Space-Server: Welten neu erstellen, wenn sich an ihnen etwas geändert hat (User, 2026-12-28), zusammen mit dem Release, das die Änderung bringt. Gemeint sind
  **alle** Welten, auch `world` (User, 2026-12-31). Vorher Backup im Panel, danach ohne weitere Rückfrage und dem User berichten: Bauten und Kisten darin gehen
  verloren. Eine fertige Stadt oder Station baut Space nicht um, eine Änderung am Bauplan braucht also die neue Welt.

## Zu prüfen: Flaggen in Space (ADR-069)

Gebaut (User, 2026-12-28): Code, Hilfe und Schalter der Flaggen gehören zu Space, das Schalter, Grenzen und eigene Entwürfe einmal von hier übernimmt. Neues
CyberEnte und neues Space am besten im selben Neustart installieren, sonst ruhen die Flaggen bis zum nächsten. Prüfstand:
[next-steps von Space](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/next-steps.md).

## Zu prüfen: `/back`, kurz blind beim Reisen, Warps je Welt

Gebaut (User, 2026-12-28) und mit einem simulierten Spieler auf Paper 26.3 geprüft. `/back` und `/return` bleiben getrennt. Die Blindheit
([travel.md](travel.md)) schaltet der Admin für alle und jeder Spieler für sich. Warps je Welt (Space, `world_warps`) gibt es für alle Welten außer der alten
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

## Zu prüfen: `/player` (ADR-051)

Geprüft auf Paper 26.2 mit MariaDB und simulierten Spielern: Nehmen, Ablegen, Teilen, Shift-Klick, gleichzeitige
Änderung, Endertruhe, andere Weltgruppe, offline bearbeiten und beitreten, nur ansehen, Datenbank-Ausfall,
Absturz und Stopp mitten in einer Änderung. Offen: echte Clients (Java und Bedrock), Aussehen des Fensters, Folia.

## Zu prüfen: `/player … clear` (ADR-072)

Geprüft auf Paper und Folia mit MariaDB und simulierten Spielern: Rückfrage, alle, einzelne, tot, offline mit späterem Join, kein zweites Leeren. Offen: echte
Clients, andere Weltgruppen auf einem echten Server (nur Unit-Tests).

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
  (`~/.gradle/caches/run-task-jars/…`) – `/update server install` dort nicht ausführen.
- **Pull im Panel:** Ohne Dateinamen benennt `files/pull` eine Datei von GitHub-Releases nach der UUID im Weiterleitungsziel, Paper lädt
  sie dann nicht. Immer `filename` mitgeben oder danach umbenennen. Hochladen geht von der Dev-VM nicht, der Knoten ist von dort nicht erreichbar.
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
