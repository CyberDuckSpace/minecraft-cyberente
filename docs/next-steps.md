# Weitermachen – Stand und nächste Schritte

Stand: 2026-12-29. Diese Datei ist die Übergabe: Mit Verweis auf sie kann die Arbeit direkt
fortgesetzt werden. Pfade relativ zu `src/main/java/de/datenente/cyberente/`.

## Nächste Punkte

Auf die Frage „Was sind die nächsten Punkte?“ gilt diese Liste, in dieser Reihenfolge. Erledigte
Punkte entfernen und den Stand anpassen.

1. **Fragen für den Schluss** mit dem User durchgehen (unten), sobald er sich alles angesehen hat. Der [Plan](concepts/missions-ships-party.md#reihenfolge) ist
   gebaut, veröffentlicht und auf beiden Servern installiert (2026-12-29).
2. Weitere Planeten nach Verdania: [concepts/space.md](concepts/space.md).
3. **Flaggen Phase 3** – Wind-Richtung pro Welt, evtl. Rezept für das Flaggen-Item.
4. Zurückgestellt: InfoWorld, New Dimensions, Zufallsrezepte Phase 2 (Shift-Klick, in Space).

## Stand

Veröffentlicht: CyberEnte **5.0.0**, Core **5.0.0**, Space **2.0.0**, Resource Pack **4.2.0**, Java-Addon **2.1.0**, Bedrock-Addon **2.0.0** (Minecraft 26.3).
Offene Prüfungen zu Fahrzeugen, Mond, UFO, Missionen, Hühnern und Zufallsrezepten:
`docs/next-steps.md` in CyberEnte-Space. Was das Plugin kann, steht in [features.md](features.md), die Entscheidungen in
[decisions.md](decisions.md).

## Übergabe (2026-12-29)

Alle Veröffentlichungen von oben laufen auf beiden Servern, je mit Backup im Panel davor („vor Space 2.0.0“, „vor CyberEnte 5.0.0“).

- Space-Server: Mond und Mars neu, `earth`, `nether`, `end` und `verdania` an, neue `shop.json` (alte als Kopie daneben), Coins in `missions.json` und Preis der
  Lagerseite angehoben, `recipes` in `vehicle.json` an. Blindheit bei Reisen ist auf beiden Servern an.
- Die übrigen neuen Funktionen sind noch **aus**, der User schaltet sie selbst ein (User, 2026-12-28): `/space features`.
- Eine vorhandene `suit.json` und die alten Einträge in `missions.json` bekommen Neues nicht von selbst: Leuchtharz bei den Modulen und `coinItem`.

Getestet: Unit-Tests, Servertests auf Paper 26.3, 26.2 und Folia, simulierte Spieler mit harten Abstürzen und zwei Servern, Update von Space 1.1.0 und 1.3.0, Java-Addon mit
echtem Client. Offen sind Aussehen, Klang, Fahrgefühl und Bedrock auf einem echten Gerät. Die Spieltests liegen nur lokal unter `~/.cache/cyberente-agents/probe-items`.

Bekannt, nur bei hartem Absturz: Fällt er genau auf eine Missionsabgabe, kann die Belohnung fehlen. Ein eben hingestelltes Schiff kann weg sein, seine Boxen holt man nach 24 Stunden zurück.

Offen aus dem Plan: `CyberEnteSpace.java` aufteilen.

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

- Der Versuch ist aus: Formular-Pack `bedrock-forms/` (in keinem Release) und Schalter `bedrock_cars` mit `CyberEnte-Space-Geyser.jar`, im Bedrock-Addon der Zweig
  `feat/geyser-trial`. Core hängt das Zeichen `§o§l§k§l§o` noch nicht an den Titel (`DialogMenu.title`, nur Bedrock, hinter einem Schalter). Einschalten erst nach dem Test
  auf einem echten Bedrock-Gerät.
- Geyser 2.12.2 nutzt standardmäßig NetherNet statt RakNet. Auf beiden Servern aktualisiert der Updater Geyser automatisch: nach einem Neustart die Bedrock-Verbindung prüfen.

## Regeln für diesen Plan

Höchstens 4 Agenten gleichzeitig (User, 2026-12-29). Alle drei Plugins im selben Neustart aktualisieren.

### Fragen für den Schluss

Nach der Installation mit dem User durchgehen. Umgesetzt ist jeweils die Empfehlung.

| Frage | So umgesetzt |
|---|---|
| Ankaufspreis höher als der Kaufpreis: nicht ankaufen oder nur warnen? | nicht ankaufen und warnen |
| Ohne je `/whitelist on` oder `off` bleibt die Whitelist an oder aus wie bisher? | ja |
| Mondkühe: eigene Textur geht nicht sauber (ohne Pack fehlte sie), stattdessen Raumanzug mit Antenne. Reicht das? | ja |
| Raider: Chance je Minute 25 % auf dem Mars, 3 % auf dem Mond, Beute für 25 Monster je Stunde (`life.json`)? | ja |
| Ist `moon_monsters` aus, bleiben die normalen Monster auf dem Mond? | ja |
| Eigener Bereich „Updates“ in `/settings`, nur für Admins sichtbar? | ja |
| `/update check` antwortet im Chat, statt danach das Menü zu öffnen? | ja |
| Stationskiste: Klick verschiebt den Stapel, Rechtsklick die Hälfte, kein Ziehen mit der Maus? | ja |
| Alter Verlauf der Stationskiste wird nie gelöscht, gezeigt werden 200 Einträge? | ja |
| Jedes Rezept der Kampf-Sachen braucht einen Mondkristall? | ja |
| `rockets` hängt an `vehicle` statt an `ships`, weil auch der Panzerwagen Raketen hat? | ja |
| Der Panzerwagen zielt höchstens 60° zur Seite, der Turm dreht sich nicht mit? | ja |
| Coin-Item bei jeder Wiederholung der letzten Stufe, halbe Coins der Stufe (30 bis 80)? | ja, jedes Mal |
| Vorhandene `missions.json` bekommen die Entfernungen einmal automatisch? | ja, nur unveränderte Missionen |
| Missionsziel weicht aus, wenn dort mehr als 32 gebaute Säulen im Chunk stehen; kleinere Bauten zählen nicht? | ja |
| Preise: `docs/economy.md` in Space (Auto ab 350, Jäger 10000, Netherit-Anzug 4000, Tageslimit 500, Smaragd 2)? | ja, einzelne ändert der User |
| Das gewählte Angebot eines NPCs wirkt nur mit `station_shops`? | ja |
| Mod-Fenster: Esc geht ein Menü zurück, E schließt alles? | ja |
| Wer Inventar oder Chat gewählt hat, bekommt für Eingaben das Formular statt des Mod-Fensters? | ja |
| Kampfanzug: Verbesserungen bleiben am Teil, nur Diamant zu Netherit nimmt sie mit; Farbe kostenlos? | ja |
| Kampfanzug: alle elf Verbesserungen zusammen 17050 Coins, mehr als der Jäger? | ja, Langzeitziel |
| Anzüge aus Leder und Diamant gibt es im Shop schon mit `suit_modules`, auch ohne `combat_suit`? | ja |
| In eine Frachtbox schaut immer nur einer, höchstens 12 Boxen je Spieler, nicht in der Lobby? | ja |
| Auftrag mit Frachtbox scheitert nach Zeitablauf auch ungeladen; gibt der Fahrer vorher auf, ist er wieder offen? | ja |
| Boxen aus einem verlorenen Schiff holt man nach 24 Stunden zurück, die Liste steht nur unter `/auction orders`? | ja |
| Für Frachtboxen gibt es kein Rezept, und Verladekisten sind nicht mehr craftbar, solange sie an sind? | ja |
| Mit `tractor_beam` teilen sich Tiere und Mitfahrer die Plätze (Rettungsschiff 8, Frachter 12)? | ja |
| Aufrüsten: Werte in `upgrades.json` (Stufe 3: Laser Gun 4,5 Herzen und 50 Blöcke, Gravity Gun 15 Blöcke, Strahl 56 Blöcke)? Eine Stufe verbessert alles zusammen? | ja |
| Aufrüsten: Plätze im Schiff und Schleuderkraft der Gravity Gun bleiben gleich, geliehene Missionswaffen bekommen keine Stufe? | ja |
| Die Missionsleitung der Erde heißt Gaia und trägt Gelb? | ja |
| Nether und End ohne Missionsleitung und Missionen, das Schloss im Nether ohne Ausgang? | ja |
| Angebot: Erde Grundausstattung und Fahrzeuge, Nether Grundausstattung und Kampf, End Grundausstattung? | ja |
| Rahmen in den neuen Endstädten sind geschützt, dort gibt es also keine Elytren? | ja |
| Nach dem Ausschalten bleiben `earth`, `nether` und `end` geschützt bestehen, mit `world_warps` weiter per `/warp` erreichbar? | ja |
| Rennen: Wer nach dem Start aussteigt, verliert den Einsatz; stürzt der Server ab, gibt es alle Einsätze zurück? | ja |
| Rennen: Party-Mitglieder sind nur ohne Einsatz automatisch dabei, sonst werden sie eingeladen? | ja |
| Rennen: Preisgeld 1 Coin je 50 Blöcke, höchstens 100 für alle zusammen, erst ab zwei Fahrern im Ziel? | ja |
| Rennen: Die Bestenliste zählt die beste Runde, gemeinsam für beide Server? | ja |
| Rennen: Alle fahren denselben Sportwagen mit 80 km/h? | ja |
| Rennen: Raus nach 60 s ohne Tor, 60 s Restzeit nach dem Ersten, Warteraum schließt nach 10 min? | ja |
| Bedrock: dunkle Formulare und Kampfauto aus dem Addon erst nach einem Test auf einem echten Gerät einschalten, danach die anderen Fahrzeuge? | ja |
| Flugzeuge: Voreinstellung „wie das UFO“, die Wahl gilt nur für Flugzeuge, nicht für Raumschiffe? | ja |
| Flugzeuge: Verkauf nur bei Nova auf dem Mond, Frachtflugzeug ohne Laser, Motorgeräusch aus Minecraft? | ja |
| Verdania: überall Luft und normale Schwerkraft, nur die Station ist geschützt, draußen darf jeder bauen? | ja |
| Verdania: keine Monster von selbst, Portale führen dort nirgendwohin? | ja |
| Verdania: Die Leitung heißt Silva, der Rohstoff Leuchtharz und bringt 6 Coins? | ja |
| Verdania: Der Kristallhirsch lässt sich nicht reiten oder zähmen, die Tiere geben keine eigene Beute? | ja |
| Mod-Fenster: Nach dem Einzahlen in der Bank bleibt der Betrag stehen? | ja |
| Mod-Fenster: Die Anzugbank bleibt ohne eigene Wahl ein Inventar? | ja |
| Alte Missionen auf dem Space-Server auch mit Coin-Item (`coinItem`), Module mit Leuchtharz in `suit.json`? | noch nicht |
| Ein hellgraues UFO sieht ohne Pack aus wie das ungefärbte | so gelassen |

**Entschieden** (User, 2026-12-29): Raider selten auch auf dem Mond. In Schutzzonen ist jeder Schaden aus. Die Party darf mit einem Fahrzeug alles wie der Besitzer. Frei wird es 30 Minuten
nach dem Verlassen. Menüs einheitlich, je Bereich einstellbar. `/update`, `/coins history`, `/server list`, `/party list` und `/home list` werden auch Menüs. Drei getrennte Schalter beim
Verkaufen. Die alten Whitelists werden übernommen. Im Kreativmodus kann man weder kaufen noch verkaufen. Aus der Schutzzone darf man nach
draußen schießen. Wachen greifen auch Wither und Wärter an (den Enderdrachen nicht, Annahme). Wachen (`guards`) und Schutz vor Schaden (`safe_zones`) sind zwei Features. Sachen im
Verkaufsfenster fallen normal zu Boden oder kommen beim Tod in den Kopf. Missionen liegen teilweise weiter weg von der Basis, das Tempo der Schiffe bleibt.

### Testlücken

1. Folia läuft in keiner CI.
2. Bedrock-Zweige in Space und CyberEnte sind gar nicht geprüft.
3. Inventare je Weltgruppe, `/invsee`-Fenster, Truhen im Vanish und Kopf nach dem Tod laufen nicht mit simulierten Spielern.

## Später auf dem Live-Server umstellen

- Space-Server: Welten neu erstellen, wenn sich an ihnen etwas geändert hat (User, 2026-12-28), zusammen mit dem Release, das die Änderung bringt. Gemeint sind
  Mond, Mars und Lobby, nie `world` (Annahme). Vorher Backup im Panel, danach ohne weitere Rückfrage (User, 2026-12-28) und dem User berichten: Bauten und Kisten darin gehen verloren.

## Zu prüfen: Flaggen in Space (ADR-069)

Gebaut (User, 2026-12-28): Code, Hilfe und Schalter der Flaggen gehören zu Space, das Schalter, Grenzen und eigene Entwürfe einmal von hier übernimmt. Neues
CyberEnte und neues Space am besten im selben Neustart installieren, sonst ruhen die Flaggen bis zum nächsten. Prüfstand:
[next-steps von Space](https://github.com/keksgauner/minecraft-cyberente-space/blob/master/docs/next-steps.md).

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
  (`~/.gradle/caches/run-task-jars/…`) – `/update server install` dort nicht ausführen.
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
