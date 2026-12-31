# Konventionen

Gilt für neuen und geänderten Code in diesem Repo und den Submodulen. Den Bestand beim Anfassen angleichen, nicht ungefragt großflächig umbauen.
Woher eine Regel kommt, steht in Git.

## Was wohin gehört

| Projekt | Inhalt |
|---|---|
| Core | Gemeinsames: Datenbank, Coins, Menüs, Updater, Texte für mehrere Plugins (`common.*`) |
| CyberEnte | nur Grundlegendes: `/tpa`, `/home`, `/spawn` … |
| Space | Extras: Welten, Missionen, Fahrzeuge, Flaggen, besondere Items |

Daten einer einzelnen Funktion bleiben bei ihr und nutzen die Verbindung von Core. Java geht zurzeit vor, auf Bedrock muss alles bedienbar bleiben, das
Aussehen darf einfacher sein. Die Mods sind optional.

## Für Spieler

- **Neue Funktionen sind aus,** bis ein Admin sie einschaltet.
- **Nachrichten kurz:** höchstens zwei bis drei kurze Zeilen, kein Fließtext, kein Thema davor („Willkommen …“, nicht „Lobby » Willkommen …“). Tasten als
  „**Taste** Wirkung · **Taste** Wirkung“, Einzelheiten in die Hilfe. Namen nur in Überschriften und bei sprechenden NPCs.
- **Menüs und Items nicht überladen:** nur zeigen, was gerade geht, wenige Knöpfe, Seltenes eine Ebene tiefer.
- **Wörter:** Die Lobby-Welt heißt „Hauptstation“, Autos, Boote und alles Weitere „Fahrzeug“, die Bank in den Stationen „Upgrade-Bank“.
- **Welches Menü kommt,** entscheidet nur die Einstellung des Spielers, nie der Spielmodus (User, 2026-12-29).
- **Befehle nur englisch,** auch Kurzformen. Befehle von Minecraft ergänzen (`BrigadierCommands.extend`), nicht überschreiben; Ausnahmen `/tp`, `/help`, `/whitelist`.
  Wichtiges bekommt einen eigenen Befehl, der Rest steht unter `/cyberente`. Missionen nur `/mission` und `/miss`, Fahrzeuge `/vehicle`.
- **Listen im Chat** über `messages/ChatList` von Core: Überschrift zwischen Linien, `›` vor Anklickbarem, ◀ ▶ zum Blättern, Aktionen als `[Knopf]` mit Hover.
  Bedrock kann im Chat nicht klicken: dort Formular oder ausgeschriebener Befehl.
- **Hilfe:** neue Themen in `storage/help.json` **und** `docs/help.md`, neue Befehle dort einer Gruppe zuordnen (`group`, `commands`).
- **Rezepte immer mit Bild** in `docs/recipes.md`, nicht in der README: `python3 scripts/recipe_images.py`.

## Code

- **Sprache:** Antworten, Doku und Spielertexte Deutsch; Code, Kommentare, Logs und kurzes Javadoc für alles Öffentliche Englisch.
- **Aufbau:** eine Aufgabe pro Klasse (Befehl → Service → Datenbank), Constructor Injection, reine Regeln als kleine testbare Klassen, Strategy, Enum oder
  Registry statt langer `switch`-Ketten, Records, `Optional`, frühe Returns, sprechende Namen. Felder `private`, package-private nur mit Grund.
- **Pakete** nach Fachbereich (`inventories/`, `menu/`), keine neuen Klassen in `commands/`, `listeners/`, `utils/`. Größere Klassen mit `// region Name` gliedern.
- **Texte** in `storage/messages.json` (MiniMessage), im Code `this.messages.send(spieler, "bereich.name", werte…)`. Spielereingaben nur als Platzhalter `{0}`.
- **Menüs** über `Menus` von Core ([Vertrag](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/menus.md)), auch wenn man sie im Chat liest.
- **Befehle** über Paper-Brigadier in `registerCommands()`, bei festen Werten `TreeCommand`. `args[x]` zuerst einer benannten Variable zuweisen.
- **Config-Schlüssel und Feature-Namen** im JSON in `camelCase`; alles im Spiel (Befehle, Hilfethemen) in `snake_case` wie
  Minecraft, z. B. `armoredCar` in der Datei, `armored_car` im Befehl (User, 2026-12-30). Eine Funktion ohne Werte ist ein
  Schalter `true`/`false`, eine mit Werten ein Abschnitt mit `enabled`.
- **JSON** über `utils/configuration/JsonFiles`. Sonderzeichen in Literalen und JSON als Unicode-Escape, Umlaute dürfen bleiben.
- **Adventure** statt Legacy (`§`, `setDisplayName`, `setLore`), Items über `setItemModel(...)`.
- **Folia:** Welt und Entities nur im Thread ihrer Region, DB nur asynchron ([folia.md](../folia.md)).
- **Configs klein halten:** nur, was ein Betreiber wirklich ändert, mit sicherem Standard; der Rest als Konstante. Jedes Plugin hat seine Dateien im eigenen
  Ordner, Erweiterbares steht als Liste darin. Erklärung in `docs/configuration.md`, nicht in der JSON. Logs nennen Datei und Schlüssel, nie Werte.

| Anti-Pattern | Stattdessen |
|---|---|
| God Class | Klassen schneiden; Richtwert Klasse < ~400, Methode < ~40 Zeilen |
| Singleton, Service Locator, `static` veränderlicher Zustand | Konstruktor-Übergabe, lokal oder immutable |
| verschluckte Exceptions, pauschales `catch (Exception)` | gezielt fangen, loggen oder begründen |
| Magic Strings und Numbers, Flag-Parameter, nackte Strings für Typen | Konstanten, Enums, eigene Typen |
| IO im Konstruktor, Logik im Listener | Service |
| Fremd-Plugins über Reflection oder interne Klassen | ihre offizielle API, `compileOnly`, optional im Deskriptor |
| dasselbe je Fall anders gelöst (Fahrzeuge, Missionen, Menüs) | eine gemeinsame API, auch für die eingebauten Fälle. Alter Code daran vorbei wird umgebaut; fehlt eine sinnvolle API, entsteht sie |
| toter Code, Over-Engineering | löschen, KISS/YAGNI |

**Vor jedem Merge** die Änderungen gegen diese Tabelle prüfen, auch die von Subagenten. Fundstellen im Bestand kurz nennen (Muster, Ort, Vorschlag) und in
`docs/findings.md` notieren; nur Sicherheitsfehler nebenbei beheben.

## Tests

- `./gradlew build` führt `spotlessApply` und die JUnit-Tests aus, danach den Diff prüfen. Reine Logik bekommt Tests. Läuft Gradle lokal nicht, ist die CI der Maßstab.
- Mehrere fertige Änderungen zusammenführen und gemeinsam auf den Testservern prüfen, nicht jede kleine einzeln.
- `./gradlew runServer` (Paper) und `runFolia` nur auf Wunsch starten. Jedes Repo hat einen Befehl für einen Testserver und automatische Tests, auch in der CI.

## Doku und Aufräumen

- **Mitpflegen:** `commands.md`, `features.md`, `configuration.md`, `TODO.md`, `findings.md` (nur Offenes), Konzept-Status; bei Architektur-Änderungen
  [architecture.md](../architecture.md) und ein ADR in `decisions.md`.
- **Funktionen von Space:** in `features.md` nur eine Zeile, Einzelheiten in `docs/features/<thema>.md`.
- **Klein halten:** Die Doku beschreibt den aktuellen Zustand, Erledigtes entfernen. Jede Regel steht nur einmal, die Submodule verweisen hierher.
- **Unnötiges löschen:** ungenutzte Imports, Konstanten, Texte, Config-Felder, auskommentierter Code. Was vielleicht noch gebraucht wird, kommt ins
  [Archiv](../../archive/README.md). Vorher die Nutzung prüfen, auch in den Submodulen und im Pack.

## Repos

- **README** kurz und überall gleich aufgebaut: Bild, ein Satz, Installation, Links.
- **Beschreibung** auf GitHub, im Plugin und in der README: `CyberEnte <Name> – <Art> für Minecraft: <Inhalt>. Für den CyberEnte-Server.` Der Inhalt nennt den
  Zweck, keine einzelnen Funktionen, auch im Banner: Space = `Extra-Funktionen, die nicht in CyberEnte gehören`. In der Mod-Liste des Java-Addons stehen Version
  und Inhalt als kurze Liste.
- **Logo:** überall dieselbe Ente, je Projekt eigene Farbe und eigenes Zeichen (`images/logo.svg`, `images/banner.png`); ohne Zeichen im Resource-Pack
  (`images/cyberente.svg`).
- **Tag** `minecraft-cyberente`, dazu die passenden für die Art (`papermc`, `fabric`, `minecraft-bedrock` …). Schreibweise „Addon“, nicht „Add-on“.
