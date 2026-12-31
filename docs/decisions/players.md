# Entscheidungen: Chat, Texte, Menüs und Befehle

Format: Kontext → Entscheidung → Konsequenzen. Übersicht aller: [decisions.md](../decisions.md).

## ADR-006: `/ci` absichern statt entfernen

- **Kontext:** `/ci` lädt beliebige URLs blockierend im Main-Thread, ohne Größenlimit, für jeden Spieler (DoS/SSRF).
- **Entscheidung:** Async laden mit Timeout, nur http(s), maximale Bildgröße, Permission `cyberente.chatimage`; Rendering-Bugs (verlorene Zeilen, x/y vertauscht) beheben.
- **Konsequenzen:** Spieler ohne Permission (`default: op`) können `/ci` nicht mehr nutzen. Limits: 5 MB Download, max. 4096×4096 Quelle, Ausgabe 1–60 × 1–40; Timeouts 5 s Connect / 10 s Request; private/Loopback/Link-Local/CGNAT-Adressen und Redirects dorthin werden abgelehnt. Umgesetzt in `b89d83b`.

## ADR-010: Chat-Renderer statt Cancel + Rebroadcast

- **Kontext:** Das Abbrechen und Neu-Senden brach Chat-Signing, Logging und andere Plugins.
- **Entscheidung:** `AsyncChatEvent.renderer(…)`; nur Nachrichten mit „.“-Präfix werden weiter abgebrochen. Umgesetzt in `4c3f4ce`.

## ADR-011: MiniMessage im Spieler-Chat – Style-Tags für alle, voller Satz für OPs

- **Kontext:** Volle MiniMessage im Chat erlaubt `<click:run_command>`, `<hover>`, Selector/NBT-Tags. Auf dem Server gibt es kein Permission-Plugin (z. B. LuckPerms), nur Vanilla-OP.
- **Entscheidung (User):** Normale Spieler: nur Style-Tags (`STYLE_MINI_MESSAGE`: color, decorations, gradient, rainbow, transition, pride, shadow, reset). Mit Permission `cyberente.chat.advanced` (`default: op`, also ohne Permission-Plugin = alle OPs): voller Standard-Tag-Satz (`ADVANCED_MINI_MESSAGE`). Server-Templates setzen Spielerwerte weiterhin per Placeholder ein (`Message.text`).
- **Konsequenzen:** Farbiger Chat für alle; Click/Hover nur für OPs. Ein späteres Permission-Plugin kann die Permission gezielt vergeben.
- **Status:** akzeptiert

## ADR-014: Namensregeln für Homes und Welten

- **Entscheidung:** Homes `[\p{L}\p{N}_-]{1,32}`, reservierte Namen `set`/`delete`/`list` abgelehnt (`91388e0`); Welten `[a-z0-9_-]{1,64}`. Gelöscht wird nur ein echter Weltordner: seit 26.1 `<hauptwelt>/dimensions/<namespace>/<schlüssel>/` (Welten per Name liegen unter `minecraft/<name>`, die Vanilla-Dimensionen `overworld`, `the_nether`, `the_end` sind geschützt), sonst ein alter Ordner mit `level.dat` direkt im World-Container. Pfade werden vorher aufgelöst (keine Symlinks nach draußen); geprüft in `CustomWorldCreator#isDeletableWorldFolder`.
- **Konsequenzen:** Bestehende Homes mit anderen Zeichen sind per `/home` nicht mehr erreichbar und müssen bei Bedarf direkt in der DB umbenannt/gelöscht werden.
- **Status:** akzeptiert (Regel gilt überall)

## ADR-018: Farbige Schilder mit `&`-Codes und Style-Tags

- **Kontext:** Auf einer Schildzeile ist kaum Platz; MiniMessage-Tags zählen beim Tippen mit. Details: [concepts/colored-signs.md](../../archive/2026-12-31/notes/colored-signs.md).
- **Entscheidung:** `&`-Codes werden textuell in MiniMessage übersetzt (`LegacyCodes`), danach parst derselbe Style-Parser wie im Chat (`PlayerFormatting.STYLE_MINI_MESSAGE`, ADR-011) – keine Click/Hover-Tags, auch nicht für OPs. Der Rohtext liegt im PDC des Schilds; beim erneuten Öffnen bekommt nur der bearbeitende Spieler eine Kopie mit Rohtext (`sendBlockUpdate`) und dann `openSign`. Permission `cyberente.sign.color` (`default: true`).
- **Konsequenzen:** Farben bleiben beim Bearbeiten erhalten, ohne das echte Schild zu verändern. `/sign` (Verläufe über alle Zeilen) folgt als Phase 2.
- **Status:** akzeptiert

## ADR-019: Spieler-Statistiken – eigene Werte für alle, fremde nur für OPs

- **Kontext:** Spielzeit, Tode und Online-Zeiten werden seit PR #7 erfasst, aber nicht angezeigt. Details: [concepts/player-commands.md](../../archive/2026-12-31/notes/player-commands.md).
- **Entscheidung (User):** `/seen`, `/playtime`, `/death`, `/info` zeigen jedem die eigenen Werte; andere Spieler und Bestenlisten nur mit `cyberente.stats.others`. Koordinaten anderer nur mit `cyberente.info.location`. `/invsee` für OPs, auf Paper live (Bearbeiten mit `cyberente.invsee.modify`), auf Folia nur als Schnappschuss, weil ein Live-Zugriff über Regionen hinweg nicht thread-sicher ist.
- **Konsequenzen:** Keine DB-Abfrage im Tab-Complete (nur Online-Spieler). `/invsee` bleibt nur für Online-Spieler (entschieden).
- **Status:** akzeptiert

## ADR-020: Todesnachrichten über den Schadenstyp

- **Kontext:** Ein Spruch passend zur Todesursache, zusätzlich zur Vanilla-Meldung. Details: [concepts/death-messages.md](../../archive/2026-12-31/notes/death-messages.md).
- **Entscheidung:** Die Kategorie kommt aus `DamageSource#getDamageType` (Registry-Schlüssel), nicht aus der veralteten `DamageCause`; Reihenfolge Spieler → Weltraum → Umgebung → Mob → `generic`. Namen werden als Platzhalter eingesetzt, nie als MiniMessage geparst. Opt-out pro Spieler im PDC, ohne DB-Feld.
- **Konsequenzen:** Neue Schadenstypen späterer Versionen landen in `generic`, bis sie in `DeathCategory` eingetragen sind.
- **Status:** akzeptiert

## ADR-021: Befehle über Paper-Brigadier statt CommandMap

- **Kontext:** Bedrock-Clients können den Server nicht nach Tab-Vorschlägen fragen; Geyser übersetzt nur den Befehlsbaum, den der Server beim Join schickt. Bukkit-Befehle stehen darin nur als `/befehl <args: text>`, Farben, Designs oder Spielmodi fehlten auf Bedrock.
- **Entscheidung (User: Umbau in PR #10):** Alle Befehle werden in `CyberEnte.registerCommands()` über `LifecycleEvents.COMMANDS` mit Paper's Brigadier-API registriert (`commands/brigadier/BrigadierCommands`). Die Befehlsklassen bleiben `org.bukkit.command.Command` mit ihrer Logik; `Nodes` baut die Knoten, und jeder Knoten ruft `execute` mit den getippten Wörtern auf. Befehle mit festen Werten implementieren `TreeCommand` und beschreiben ihren Baum (Literale = Auswahllisten auf Bedrock, `player` = Spielerauswahl). Ohne `TreeCommand` gibt es ein Freitext-Argument, dessen Vorschläge aus `tabComplete` kommen. Berechtigungen stehen im Baum (`requires`), Spieler sehen nur, was sie benutzen dürfen.
- **Konsequenzen:** Unbekannte Literale lehnt Brigadier mit der Vanilla-Meldung ab, bevor die eigene Nutzungs-Meldung kommt. Werte, die nur beim Start feststehen (Flaggen-Designs), stehen im Baum; der Baum wird bei Neustart bzw. `/reload` neu gebaut. Neue Befehle: Klasse wie bisher, in `registerCommands()` in die Liste, bei festen Werten `TreeCommand` implementieren. `NodesTest` prüft die Übersetzung (auch Aliase und `/execute run`).
- **Status:** akzeptiert

## ADR-022: Spielertexte in `messages.json`, Hilfe-Themen in `help.json`

- **Kontext:** Texte waren über den Code verteilt; anpassen hieß neu bauen.
- **Entscheidung (User):** Jeder Text, den Spieler sehen, steht in `messages.json` (auch rote Hinweise, Actionbar, BossBar, Join/Leave, Item-Namen und Lore, Befehlsbeschreibungen); nur Log-Ausgaben bleiben im Code. Die Datei liegt in der Jar und wird von `plugins/CyberEnte/messages.json` überschrieben, fehlende Schlüssel werden dort ergänzt. Hilfe-Themen sind Teil des Plugins und kommen als `help.json` nur aus der Jar (Review-Kommentar: „JSON in der Jar, wie die Flaggen“, keine Config).
- **Konsequenzen:** `Messages` wird wie andere Abhängigkeiten per Konstruktor weitergereicht (ADR-003). Neue Texte: Schlüssel im Code, Eintrag in `messages.json` – `MessagesTest` schlägt sonst fehl, ebenso bei nicht mehr benutzten Schlüsseln. Ablehnungsgründe von `/ci` tragen Schlüssel statt Text (`ImageRejectedException`).
- **Status:** akzeptiert

## ADR-023: Schnellmenü als Paper-Dialog, Quick Actions über ein Datapack

- **Kontext:** Bedrock-Spieler erreichen Plugin-Befehle nur über den Chat; das Befehlsmenü unter dem Zahnrad im Bedrock-Chat baut der Client selbst und ist nicht änderbar. Seit 1.21.6 gibt es Dialoge, Geyser übersetzt sie in Bedrock-Formulare.
- **Entscheidung (User):** `/menu` (Alias `/m`) zeigt einen Paper-Dialog, der bei jedem Öffnen gebaut wird (nur Knöpfe mit Permission). Knöpfe sind Server-Callbacks und führen die Befehle per `performCommand` aus. Für die Quick Actions schreibt das Plugin ein Datapack mit einem Dialog im Tag `minecraft:quick_actions`, dessen Knopf die Custom-Click-ID `cyberente:menu` sendet. Ein Bootstrapper, der den Dialog direkt in die Registry schreibt, wurde verworfen – viel Umbau für einen Knopf; das Datapack funktioniert. Zusätzlich öffnet ein Menü-Item (`/menu item`, eine leuchtende Uhr) das Menü per Rechtsklick oder Linksklick in die Luft (Bedrock meldet bei der Uhr nur den Linksklick in die Luft).
- **Konsequenzen:** Das Datapack wirkt erst nach einem Neustart (Datapacks werden vor den Plugins geladen); geänderte Texte schreibt das Plugin beim Start neu. Keine Floodgate-Forms nötig. Ob Geyser Callbacks und Eingaben vollständig übersetzt, muss live geprüft werden.
- **Status:** akzeptiert

## ADR-036: Teleport- und OP-Befehle (`/spawn`, `/tp`, `/tpa`, `/god`, `/vanish` …, 3.8.0)

- **Kontext:** Wunsch des Users (2026-12-13/17): `/spawn` für alle, `/setspawn`, `/heal`, `/feed`, `/god`, `/vanish`, `/tp`
  nur für OPs, `/tpa` für alle mit Bedrock-Unterstützung, 3 s Wartezeit und Abbruch bei Bewegung. Der Server hat kein
  Permission-Plugin (OP = `default: op`), kein ProtocolLib/packetevents.
- **Entscheidung:**
  - **Spawn:** Genau einer je Server, ohne Weltnamen (User, 2026-12-27). `/setspawn` verschiebt ihn, auch in eine andere Welt
    (`places.json` je Server, die Datenbank ist gemeinsam); sonst ist es der Spawn der Heimatwelt, die ein anderes Plugin nennen kann
    (`MainSpawn#homeIn`). Für andere Orte gibt es Warps (`warps/`). Countdown wie bei `/tpa`
    (`TeleportWarmup`, `teleport.spawnWarmupSeconds`, Standard 3 s), mit `cyberente.spawn.nowarmup` sofort (3.8.1).
  - **`/tp`** ersetzt den Vanilla-`/tp` (nur die Plugin-Formen Name/Koordinaten/Welt, freier Text mit eigener
    Tab-Vervollständigung). Selektoren (`@p`) und `~`/`^` werden an `minecraft:tp` weitergereicht, `/teleport` bleibt
    Vanilla – so geht für OPs nichts verloren, ohne Selektoren selbst auszuwerten (das ginge auf Folia nicht über
    alle Regionen). Ursache `COMMAND`, die Cheat-Sperre greift wie vorher; `/spawn` und `/tpa` nutzen `PLUGIN`.
  - **`/tpa`:** Anfragen in `TpaBook` (ohne Bukkit getestet), eine Anfrage je Paar, die neueste zählt bei
    `/tpaccept` ohne Namen. Java: Knöpfe im Chat (`run_command`), Bedrock: Paper-Dialog mit zwei Knöpfen (Geyser:
    Formular), ohne Namen eine Spielerauswahl als Dialog (Java und Bedrock). Knöpfe tragen die Nummer der Anfrage und
    nehmen nur genau diese an; eine inzwischen ersetzte Anfrage (`/tpa` → `/tpahere`) meldet „geändert“ (3.8.1). `/tpahere` kam ohne Mehraufwand dazu.
    Ablauf, Wartezeit und Countdown in `config.json` (`teleport`, Standard 60/10/3 s). Countdown in der Actionbar;
    Abbruch bei Blockwechsel (nicht beim Umsehen) und Schaden. Unsichtbare gelten als offline.
  - **`/god` und `/vanish`** speichern den Zustand im PersistentDataContainer des Spielers (wie der Schalter der
    Todesnachrichten): er bleibt über Rejoin und Neustart, ohne DB. `/god` lässt Leere und `/kill` durch.
  - **Vanish-Leuchten ohne Pakete:** Der unsichtbare Spieler bekommt das Glow-Flag; sehen können ihn ohnehin nur andere
    Unsichtbare, also leuchtet er nur für sie (Schalter `vanish.glow`). Verstecken per `hidePlayer` im Thread des
    versteckten Spielers (Folia, Tracker).
  - **Leise Kisten ohne Pakete:** Der Server spielt Deckel und Geräusch, sobald die echte Kiste geöffnet wird. Unsichtbare
    bekommen daher eine Kopie, die jeden Tick mit der Kiste abgeglichen wird (`ContainerMerge`: Änderung des Spielers →
    Kiste, Änderung der Welt → Kopie). Beide im selben Slot: gleiche Items werden verrechnet (`Kiste + (Kopie − Stand)`,
    Überlauf zurück an den Spieler), sonst gewinnt die Welt und die Änderung des Spielers wird an ihm rückgängig gemacht
    (Genommenes von Cursor/Inventar abziehen, Hineingelegtes zurückgeben, sonst droppen); ebenso, wenn die Kiste
    verschwindet oder nicht mehr erreichbar ist (3.8.1). Shulkerkisten-Kopie ohne Shulkerkisten. Endertruhe = eigenes
    Inventar (lautlos).
    Kisten mit noch nicht erzeugtem Loot öffnen normal.
- **Konsequenzen:** Kein neues Plugin nötig. Restrisiko der Kopie und Verraten über `/seen`, `/info` stehen in
  [findings.md](../findings.md); AFK-Meldungen gehen nur an Spieler, die den Unsichtbaren sehen.
- **Status:** akzeptiert

## ADR-051: `/invsee` auch offline, Kopien in der Datenbank

- **Kontext (User, 2026-12-26):** Inventar und Endertruhe sollen in die Datenbank, damit man sie mit `/invsee` bearbeiten
  kann, auch offline. Dazu ein übersichtliches Fenster, andere Weltgruppen, Bearbeiten auf Folia und ein Protokoll. Löst
  „nur für Online-Spieler“ und „Folia nur ansehen“ ab.
- **Entscheidung (User):** Die Spielerdatei bleibt maßgeblich, in der Datenbank liegt eine Kopie. Offline-Änderungen
  kommen beim nächsten Join an. Fällt die Datenbank aus, behalten Spieler ihre Items. Ansehen und Bearbeiten bleiben
  zusammen in CyberEnte (nicht in CyberEnte-Space).
- **Umsetzung:**
  - Offline wird nie die Kopie oder die Gruppenzeile geändert, sondern je Slot eine offene Änderung mit „vorher“ und
    „nachher“ gespeichert. Das Fenster rechnet sie ein.
  - Angenommen wird eine Änderung nur, wenn Slot bzw. Kopie noch so sind, wie der Bearbeiter sie sah.
  - Beim Join gilt „lieber doppelt als weg“ (ADR-050). Erledigte Nummern stehen im PDC, also in derselben Datei wie die
    Items: Nach einem Absturz wird nichts zweimal gemacht.
  - Vor jeder Änderung stehen die Items des Bearbeiters in einer Datei (`inventory/owed/`), bis er sie sicher hat. So
    gehen sie auch bei Absturz, Serverstopp oder Quit nicht verloren. Mitten in einer Änderung an einem Online-Spieler
    kann ein Item dadurch doppelt entstehen.
  - Offline-Änderungen stehen vor dem Senden in `inventory/edits/` (Core 6.0.5). Bleibt der Ausgang durch Stopp oder
    Absturz offen, fragt Core beim nächsten Start mit demselben Schlüssel nach; bis dahin bekommt der Bearbeiter nichts.
- **Konsequenzen:** Spieler, die seit dem Update nicht da waren, haben noch keine Kopie und sind offline nicht sichtbar.
  Nach einem Absturz ist die Kopie bis zu 5 Minuten alt. Das Protokoll wird nicht gelöscht. Level und XP zeigt
  `/invsee` nicht.
- **Status:** akzeptiert, auf Paper 26.2 mit MariaDB und simulierten Spielern getestet

## ADR-060: Tabliste und Seitenleiste mit Logo

- **Kontext (User, 2026-12-27):** Die Tabliste zeigt auf jedem Server, wo man ist. Eine Seitenleiste mit Server, Welt,
  Koordinaten und Geld gibt es nur auf dem Space-Server. Das Logo kommt aus dem Resource Pack, Bedrock-Spieler sehen Text.
- **Entscheidung:** Tabliste in CyberEnte (Schalter `tabList`), Seitenleiste in Space (Schalter `scoreboard`, `/sidebar`).
- **Umsetzung:**
  - Das Logo ist ein Zeichen der Schrift `cyberente:logo`. Ob es erscheint, entscheidet der Client: Der Text ist
    `cyberente.logo` mit Ersatztext, nur das Pack übersetzt ihn. Ohne Pack oder mit einem alten steht dort Text, nie ein
    Kästchen. Bedrock-Spieler bekommen gleich Text.
  - Der Servername ist `network.server` aus `core.json`. Steht dort noch der Standard `server`, erscheint „CyberEnte“.
  - Gesendet wird nur, was sich geändert hat: Position höchstens zweimal pro Sekunde, Geld alle 5 Sekunden, weil Core
    Änderungen nicht meldet.
  - Jeder Spieler hat ein eigenes Scoreboard. Teams des Haupt-Scoreboards werden dorthin kopiert, damit AFK-Zeichen und
    `/team` weiter gehen. Hat ein anderes Plugin dem Spieler schon eins gegeben oder zeigt das Haupt-Scoreboard etwas an,
    bleibt die Seitenleiste weg.
- **Konsequenzen:** In vorhandenen Installationen sind beide an. Hat der Hauptserver Space installiert, muss man dort
  `/space disable scoreboard` eingeben. Auf Folia gibt es nur die Tabliste.
- **Status:** umgesetzt, auf Paper 26.2 und 26.3, Folia und mit einem Java-Client geprüft, noch nicht veröffentlicht.
  Offen: Bedrock-Clients

## ADR-065: Serverwechsel führt in die Lobby

- **Entscheidung (User, 2026-12-27):** Der Befehl heißt `/server tp <name>`. Wer den Server wechselt, landet in der Lobby und nicht irgendwo in der
  Luft. Zurück geht es an die letzte Position. Der NPC hat ein eigenes Aussehen, einen Namen und grüßt.
- **Umsetzung:** Core erkennt die Ankunft an der Transfer-Funktion, bei Bedrock an den Spielerlisten der anderen Server. Space bringt den Spieler in
  die `LOBBY`-Welt; `/return` geht an die gespeicherte Position, notfalls auf den Boden darunter. Server ohne Lobby lassen ihn, wo er war.
- **Annahmen, nicht bestätigt:** Aussehen der NPCs (Vanilla-Skin, Lederrüstung in der Farbe des Servers), Gruß höchstens alle fünf
  Minuten, der Name `/return`.
- **Status:** umgesetzt, mit simulierten Spielern geprüft. Offen: echte Clients

## ADR-067: Ein Aussehen und eine Ordnung für Befehle, Menüs und Texte

- **Entscheidung (User, 2026-12-28):** `/help` ordnet nach Plugins, `/update` ist ein eigener Befehl, alle eigenen Items kommen über `/give` und
  `/item`, `/summon` kennt auch unsere Mobs. Befehle und Kurzformen sind nur englisch. Knöpfe in Menüs haben Bilder, Listen im Chat sehen
  überall gleich aus, Nachrichten beginnen nicht mit ihrem Thema. Neue Funktionen sind aus, bis ein Admin sie einschaltet. Fahrzeuge sind
  nach Art schaltbar und über `/item` mit eigener Geschwindigkeit zu haben.
- **Umsetzung:** `ChatList`, `MenuIcons` und `ExtraItems.Choice` in Core. Die Bilder sind Sprites von Minecraft (`menu-icons.txt`, erzeugt mit
  `scripts/menu_icons.py`), Bedrock bekommt Symbole. Alte Standardtexte mit Thema ersetzt Core in den Dateien der Server, eigene bleiben.
- **Konsequenzen:** Die deutschen Kurzformen (`/geld`, `/hilfe`, `/zurueck` …) gibt es nicht mehr. Das Raumauto fährt langsamer (50 statt
  100 km/h auf Mond und Mars); selbst eingestellte Werte bleiben.
- **Annahmen, nicht bestätigt:** eigene Geschwindigkeit von 5 bis 100 km/h; Bedrock-Symbole statt Bildern.
- **Status:** umgesetzt. Offen: echte Clients

## ADR-072: `/player` ersetzt `/invsee` und leert Inventare endgültig

- **Entscheidung (User, 2026-12-29):** Ein Befehl leert Inventar, Rüstung, Endertruhe und XP in allen Weltgruppen, für alle oder einen Spieler. Konto, Lager
  und Auktionshaus bleiben.
- **Umsetzung:** Core löscht nichts, sondern merkt sich den Zeitpunkt (`inventory/wipes.json`). Items, Gruppen, Kopien und offene Änderungen von vorher zählen
  ab dann als leer, auch aus dem Journal und ohne Datenbank. Wer online ist, wird sofort geleert, alle anderen beim nächsten Join. Erledigt steht im PDC, also in
  derselben Datei wie die Items.
- **Konsequenzen:** Gilt je Server. Alte Zeilen bleiben in der Datenbank, bis die Gruppe neu gespeichert wird. Beschädigte Einträge bleiben beschädigt. Ist
  `wipes.json` kaputt, wird niemand geleert.
- **Befehle (User, 2026-12-29):** `/player <spieler> inventory|ender|log|clear`, `/player all clear`, auch offline und mit Vorschlägen für Offline-Spieler.
  `/invsee` entfällt. Schalter und Permissions heißen weiter `invsee`. Vorschläge wie `@a` stehen nur noch bei Befehlen, die sie verstehen (`/gm`, `/give`).
- **Status:** umgesetzt, noch nicht installiert

## ADR-073: Unterbefehle statt freier Namen, sofortiger Teleport für OPs

- **Entscheidung (User, 2026-12-29):**
  - `/coins see <spieler>` statt `/coins <spieler>`; `/coins pay` und `/pay` bleiben.
  - Shop: Admin-Befehle unter `/shop admin`, `/shop base <basis>` zeigt das Angebot einer Basis von überall, nur zum Ansehen.
  - `/tpo` und `/tphere <spieler|all>` teleportieren sofort, `/tpahere all` fragt alle. Nur OPs, je mit eigener Permission.
  - Upgrade-Bank im Kreativmodus: nichts wird verlangt, der Preis steht trotzdem da.
- **Status:** umgesetzt, noch nicht installiert
