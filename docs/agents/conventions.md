# Konventionen

Gilt für neuen und geänderten Code in diesem Repo und den Submodulen. Den Bestand beim Anfassen angleichen
(Pfadfinderregel), nicht ungefragt großflächig umbauen.

## Patterns statt Anti-Patterns

**Bevorzugt:** eine Aufgabe pro Klasse (Befehl → Service → Datenbank), Constructor Injection, reine Regeln als
kleine testbare Klassen, Strategy/Enum/Registry statt langer `switch`-Ketten, Records und `Optional`, frühe Returns,
Konstanten statt Magic Numbers, sprechende Namen. Pakete nach Fachbereich (`inventories/`, `quickmenu/`, `menu/`,
`sitting/`): keine neuen Klassen in `commands/`, `listeners/`, `utils/`, beim Anfassen umziehen.

| Anti-Pattern | Stattdessen |
|---|---|
| God Class | Klassen schneiden; Richtwert Klasse < ~400, Methode < ~40 Zeilen |
| Singleton, Service Locator, `static` veränderlicher Zustand | Konstruktor-Übergabe (ADR-003), lokal oder immutable |
| verschluckte Exceptions, pauschales `catch (Exception)` | gezielt fangen, loggen oder begründen |
| Magic Strings, Spielertexte im Code | Konstanten, Texte in `messages.json` |
| Flag-Parameter, nackte Strings für Typen | Enums, eigene Typen |
| Seiteneffekte an falscher Stelle (IO im Konstruktor, Logik im Listener) | Service |
| Fremd-Plugins über Reflection oder interne Klassen | ihre offizielle API, `compileOnly`, optional im Deskriptor |
| dasselbe je Fall anders gelöst (Fahrzeuge, Missionen, Menüs) | eine gemeinsame API, die auch die eingebauten Fälle benutzen; vorhandene zuerst nutzen (User, 2026-12-28). Alter Code daran vorbei wird umgebaut, fehlt eine sinnvolle API, entsteht sie (User, 2026-12-29) |
| toter Code, Over-Engineering | löschen, KISS/YAGNI |

**Vor jedem Merge** die Änderungen gegen diese Tabelle prüfen (User, 2026-12-28), auch die von Subagenten.

Gefundene Anti-Patterns kurz nennen (Muster, Fundstelle, Vorschlag); nur Sicherheitsfehler nebenbei beheben, den
Rest in `docs/findings.md` notieren.

## Java und Bedrock

Java geht zurzeit vor, Bedrock immer mitdenken: Alles muss dort bedienbar bleiben, das Aussehen darf einfacher sein (User, 2026-12-28).

## Aufräumen

- **Unnötiges entfernen:** Kleinkram (ungenutzte Imports, Konstanten, Message-Schlüssel, Config-Felder,
  auskommentierter Code) direkt löschen. Toter Code, Tools und Notizen, die vielleicht noch gebraucht werden, kommen
  ins [Archiv](../../archive/README.md). Vorher die Nutzung prüfen, auch in den Submodulen und im Pack.
- **Configs klein halten:** nur Werte, die ein Betreiber wirklich ändert; neue Schalter mit sicherem Standard.
  Alles andere als Konstante im Code. Jedes Plugin hat seine Dateien im eigenen Ordner, Erweiterbares steht als Liste darin. Keine Kommentare in den JSON-Vorlagen, die Erklärung steht in
  `docs/configuration.md`. Logs nennen Datei und Schlüssel, nie Werte.
- **Doku und Regeln klein halten:** Die Doku beschreibt den aktuellen Zustand, Geschichte steht in Git. Erledigtes
  entfernen. Jede Regel steht nur einmal: Die Submodule verweisen hierher statt zu kopieren.

## Code

- **Sprache:** Antworten, Doku und Spielertexte Deutsch; Code, Kommentare, Logs und Javadoc Englisch. Kurzes Javadoc
  in einfacher Sprache für alles Öffentliche.
- **Felder `private`;** package-private nur mit Grund.
- **Gliederung:** größere Klassen mit `// region Name` … `// endregion`, keine `// ----`-Trennkommentare.
- **Befehle** über Paper-Brigadier (ADR-021): neue Befehle in `registerCommands()`, bei festen Werten `TreeCommand`.
  `args[x]` zuerst einer benannten Variable zuweisen. Befehle **und** ihre Kurzformen nur englisch, keine deutschen Namen
  (User, 2026-12-28). Missionen nur `/mission` und `/miss`. Befehle von Minecraft und dem Server nicht überschreiben (Ausnahme
  `/tp`, `/help`, `/whitelist`), sondern ergänzen (`BrigadierCommands.extend`, z. B. `/give`, `/summon cyberente:moon_cow`) oder einen freien Namen nehmen; Wichtiges bekommt einen eigenen Befehl (`/update`), der Rest steht unter `/cyberente`.
  Neue Befehle in `help.json` einer Gruppe zuordnen (`group`, `commands`).
- **Texte** in `src/main/resources/storage/messages.json` (MiniMessage), im Code
  `this.messages.send(spieler, "bereich.name", werte…)` (ADR-022). Spielereingaben nur als Platzhalter `{0}`.
- **Menüs und Listen zum Anklicken** beschreibt man mit `Menus` von Core, auch wenn man sie im Chat liest (Vertrag:
  [Menüs](https://github.com/keksgauner/minecraft-cyberente-core/blob/master/docs/menus.md)).
- **Listen im Chat**, also Berichte und Ausgaben, sehen überall gleich aus (User, 2026-12-28): `messages/ChatList` von Core – Überschrift zwischen Linien, `›` vor allem
  Anklickbaren, ◀ ▶ zum Blättern. Aktionen als `[Knopf]`, was der Klick tut, steht im Hover. Bedrock kann im Chat nicht klicken: dort Formular
  oder ausgeschriebener Befehl.
- **Kein Thema vor der Nachricht** (User, 2026-12-28): nicht „Lobby » Willkommen …“, nur „Willkommen in der Hauptstation!“. Namen nur in
  Überschriften und bei NPCs, die sprechen. Die Lobby-Welt heißt für Spieler „Hauptstation“.
- **Chat-Nachrichten kurz** (User, 2026-12-29): kein Fließtext, höchstens zwei bis drei kurze Zeilen. Tasten als „**Taste** Wirkung · **Taste** Wirkung“,
  Einzelheiten in die Hilfe.
- **Menüs und Items nicht überladen** (User, 2026-12-29): nur zeigen, was gerade geht, wenige Knöpfe, kurze Beschreibungen; Seltenes eine Ebene tiefer.
- **Neue Funktionen sind aus,** bis ein Admin sie einschaltet (User, 2026-12-28).
- **Rezepte immer mit Bild,** in `docs/recipes.md` des Projekts, nicht in der README (User, 2026-12-28). Nach einem neuen oder geänderten Rezept
  `python3 scripts/recipe_images.py` ausführen, neue Bilder dort einbinden.
- **Fahrzeuge:** Autos, Boote und alles Weitere heißen für Spieler „Fahrzeug“, Befehl `/vehicle`.
- **Hilfe:** neue Themen in `storage/help.json` **und** `docs/help.md`, im Projekt, zu dem die Funktion gehört.
- **CyberEnte oder Space** (User, 2026-12-28): CyberEnte nur für Grundlegendes (`/tpa`, `/home`, `/spawn` …). Extras wie Welten, Missionen, Fahrzeuge,
  Flaggen und besondere Items gehören nach Space.
- **Gemeinsames gehört nach Core:** Datenbank, Coins, ihre Hilfe und Texte, die mehrere
  Plugins benutzen (`common.*`). Nur Daten einer einzelnen Funktion (Flaggen, Missionen)
  bleiben bei ihr und nutzen die Verbindung von Core.
- **JSON** über `utils/configuration/JsonFiles`, keine eigenen Lader.
- **Sonderzeichen** in Literalen und JSON-Ressourcen als Unicode-Escape (`█`), Umlaute dürfen bleiben.
- **Adventure** statt Legacy (`§`, `setDisplayName`, `setLore`); Items über `setItemModel(...)`.
- **Folia:** Regeln in [folia.md](../folia.md): Welt und Entities nur im Thread ihrer Region, DB nur asynchron.

## Build und Tests

- `./gradlew build` führt `spotlessApply` und die JUnit-Tests aus, danach den Diff prüfen. Reine Logik bekommt Tests
  unter `src/test/java`.
- Mehrere fertige Änderungen zusammenführen und gemeinsam auf den Testservern prüfen, statt jede kleine einzeln (User, 2026-12-28).
- Testserver: `./gradlew runServer` (Paper) bzw. `runFolia`, nur auf Wunsch starten.
- Läuft Gradle lokal nicht, ist die CI der Maßstab; PRs über die `gh`-CLI.

## Repos

- **Beschreibung** auf GitHub, im Plugin und in der README: `CyberEnte <Name> – <Art> für Minecraft: <Inhalt>. Für den
  CyberEnte-Server.`
  Der Inhalt nennt den Zweck, keine einzelnen Funktionen, auch im Banner: Space = `Extra-Funktionen, die nicht in CyberEnte
  gehören`. Was ein Projekt kann, steht in `docs/`. In der Mod-Liste des Java-Addons stehen Version und Inhalt als kurze Liste.
- **Logo:** Überall dieselbe Ente, je Projekt eigene Farbe und eigenes Zeichen (`images/logo.svg`, `images/banner.png`).
  Das Logo ohne Zeichen liegt im Resource-Pack (`images/cyberente.svg`).
- **Tag** `minecraft-cyberente` in jedem Repo, dazu die passenden für die Art (`papermc`, `fabric`, `minecraft-bedrock` …).
- **Schreibweise:** „Addon“, nicht „Add-on“ (Java-Addon, Bedrock-Addon).
- **README** kurz: Bild, ein Satz, Installation, Links. In allen Repos gleich aufgebaut, Einzelheiten stehen in `docs/`.
- **Architektur:** Wie die Plugins, Mods und das Pack zusammenhängen, steht mit Bildern in
  [architecture.md](../architecture.md). Die Mods sind optional: Java und Bedrock spielen über das Plugin zusammen.
- **Testserver und Tests:** Jedes Repo hat einen Befehl für einen Testserver und automatische Tests, auch in der CI.

## Doku mitpflegen

`commands.md`, `features.md`, `configuration.md`, Konzept-Status, `TODO.md`, `findings.md` (nur Offenes); bei
Architektur-Änderungen `architecture.md` und ein ADR in `decisions.md`.
