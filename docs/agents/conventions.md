# Code und Configs

Gilt für neuen und geänderten Code. Den Bestand beim Anfassen angleichen, nicht ungefragt großflächig umbauen.
Andere Themen: [Texte, Menüs, Befehle](players.md), [Stolperfallen](pitfalls.md), [Doku und Repos](docs.md), [Live-Server](servers.md).

## Was wohin gehört

| Projekt | Inhalt |
|---|---|
| Core | Gemeinsames: Datenbank, Coins, Menüs, Updater, Texte für mehrere Plugins (`common.*`) |
| CyberEnte | nur Grundlegendes: `/tpa`, `/home`, `/spawn` … |
| Space | Extras: Welten, Missionen, Fahrzeuge, Flaggen, besondere Items |

Daten einer einzelnen Funktion bleiben bei ihr und nutzen die Verbindung von Core.

## Aufbau

- **Sprache:** Doku und Spielertexte Deutsch; Code, Kommentare, Logs und kurzes Javadoc für alles Öffentliche Englisch.
- **Klassen:** eine Aufgabe pro Klasse (Befehl → Service → Datenbank), Constructor Injection, reine Regeln als kleine testbare Klassen, Strategy, Enum oder
  Registry statt langer `switch`-Ketten, Records, `Optional`, frühe Returns, sprechende Namen. Felder `private`, package-private nur mit Grund.
- **Pakete** nach Fachbereich (`inventories/`, `menu/`), keine neuen Klassen in `commands/`, `listeners/`, `utils/`. Größere Klassen mit `// region Name` gliedern.
- **Adventure** statt Legacy (`§`, `setDisplayName`, `setLore`), Items über `setItemModel(...)`.
- **Folia:** Welt und Entities nur im Thread ihrer Region, DB nur asynchron ([folia.md](../folia.md)).
- **JSON** über `utils/configuration/JsonFiles`. Sonderzeichen in Literalen und JSON als Unicode-Escape, Umlaute dürfen bleiben.

## Anti-Patterns

| Nicht | Stattdessen |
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

## Configs

- **Klein halten:** nur, was ein Betreiber wirklich ändert, mit sicherem Standard; der Rest als Konstante.
- **Namen:** Schlüssel und Features im JSON in `camelCase`, alles im Spiel (Befehle, Hilfethemen) in `snake_case`: `armoredCar` in der Datei, `armored_car` im Befehl.
- **Schalter:** ohne Werte `true`/`false`, mit Werten ein Abschnitt mit `enabled`.
- **Ort:** Jedes Plugin hat seine Dateien im eigenen Ordner, Erweiterbares steht als Liste darin. Erklärung in `docs/configuration/<thema>.md`, nicht in der JSON.
- **Logs** nennen Datei und Schlüssel, nie Werte.

## Tests

- `./gradlew build` führt `spotlessApply` und die JUnit-Tests aus, danach den Diff prüfen. Reine Logik bekommt Tests. Läuft Gradle lokal nicht, ist die CI der Maßstab.
- `./gradlew serverTest -PtestDatabase=<host:port>` prüft auf einem echten Server, auch in der CI. Jedes Repo hat so einen Befehl.
- **Erst lokal, dann GitHub** (User, 2027-01-01): beim Arbeiten nur die betroffenen Gruppen (`-PtestOnly=…`), vor einem Release alles auf der Dev-VM, Paper und Folia.
  Erst wenn das grün ist, pushen und mergen. GitHub testet auch alles, soll aber keinen Fehler mehr finden.
- Mehrere fertige Änderungen zusammenführen und gemeinsam prüfen, nicht jede kleine einzeln.
- `./gradlew runServer` (Paper) und `runFolia` nur auf Wunsch starten.
