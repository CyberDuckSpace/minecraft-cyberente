# Datenbank und Inventare

Dateien in `plugins/CyberEnte-Core/`.

## `database.json`

Hieß bis Core 6.1.0 `mysql.json`. Core benennt sie beim Start selbst um. Zurück auf ein älteres Core: vorher wieder `mysql.json` nennen.

Zugang zur MariaDB. Die Datenbank muss es schon geben, die Tabellen legen die Plugins selbst an. Änderungen brauchen einen Neustart.

| Schlüssel | Standard | Bedeutung |
|---|---|---|
| `host`, `port` | `localhost`, `3306` | Adresse |
| `username`, `password` | `root`, `secret` | Anmeldung |
| `database` | `cyberente` | Name der Datenbank |
| `showSql` | `false` | alle SQL-Abfragen ausgeben, nur zur Fehlersuche |

Ist die Datenbank weg, läuft der Server weiter; Core versucht es alle 30 Sekunden neu.

## Daten je Server

Mehrere Server können sich eine Datenbank teilen. Jeder speichert unter seiner ID aus `network.server.id`; was er mit anderen teilt, steht in
`network.server.sync` ([Daten teilen](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/network.md#daten-teilen)).

- **`data-keys.json`** merkt sich je Tabelle den letzten Schlüssel, damit Core nach einer Änderung an `sync` die Daten kopieren kann. Nicht ändern.
- **Tabellen `old_…`** sind Sicherungen aus der Zeit vor der Trennung
  ([ADR-074](../decisions/database.md#adr-074-eigene-daten-je-server-in-der-gemeinsamen-datenbank)).

## Inventare der Welt-Gruppen

Welche Welten sich ein Inventar teilen, steht in der [`worlds.json`](worlds.md#worldsjson). Das Inventar der aktuellen Gruppe liegt in der Spielerdatei,
die anderen in der Tabelle `group_inventories`: eine Zeile je Server (oder Gruppe aus `sync`), Spieler und Welt-Gruppe. Dazu gehört der Ordner `inventory/`:

| Datei | Bedeutung |
|---|---|
| `journal/` | noch nicht in der Datenbank, wird beim nächsten Join nachgeholt. **Nie löschen** |
| `owed/` | Item aus einer unterbrochenen Änderung mit `/player`, der Bearbeiter bekommt es beim nächsten Join. **Nie löschen** |
| `edits/` | Änderung mit `/player` an einem Offline-Spieler, deren Ausgang noch offen ist. Klärt sich beim nächsten Start. **Nie löschen** |
| `wipes.json` | wann `/player … clear` zuletzt geleert hat; Älteres zählt nicht mehr. **Nie löschen**, sonst kommen alte Items zurück |
| `database-used` | die Datenbank wurde schon benutzt: Antwortet sie nicht, wartet der Wechsel. Ohne diese Datei gelten nur die lokalen Dateien |
| `conflicts/` | Kopien, die durch neuere Items ersetzt wurden, und unlesbare Änderungen; nur zum Nachsehen |
| `<gruppe>_<uuid>.json.imported` | alte Datei, schon übernommen |

Für `/player` gibt es zwei weitere Tabellen: `inventory_copies` (Kopie der getragenen Items und der Endertruhe, von Hand ändern bewirkt nichts) und
`inventory_edits` (Protokoll; Zeilen mit `PENDING` folgen beim nächsten Join).

- **Datenbank weg:** Schon geladene Spieler wechseln normal. Sonst behält der Spieler seine Items, sie sind gesperrt, und der Wechsel folgt, sobald die
  Daten da sind (neuer Versuch alle 30 Sekunden).
- **Beschädigte Daten** werden nie überschrieben: Datei oder Zeile reparieren, dann muss der Spieler neu beitreten.
- **Gruppe `?unknown`:** Items eines Spielers, dessen letzte Welt fehlte (Warnung im Log). Solange er offline ist, kann man `groupName` auf die richtige
  Gruppe ändern, wenn es dort noch keine Zeile gibt.
- **Zeilen `?ender_chest/<modus>`:** Endertruhe eines [Spielmodus](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/modes.md), die der
  Spieler gerade nicht hat.
- **Backup:** Datenbank, Spielerdateien der Hauptwelt und `inventory/` immer zusammen sichern und zurückspielen.
