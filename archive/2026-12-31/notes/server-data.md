# Konzept: Daten je Server

Status: **installiert** (2026-12-31) mit Core 6.0.0, CyberEnte 5.3.0 und Space 2.6.0 auf beiden Servern. Entscheidungen in [ADR-074](../../../docs/decisions/database.md#adr-074-eigene-daten-je-server-in-der-gemeinsamen-datenbank).
Alles unter „Vorschlag“ und „Offen“ muss der User noch bestätigen.

## Ziel

Beide Live-Server nutzen `s6_cyberente`, ohne sich Daten zu überschreiben. Jeder Server hat eine feste ID, alle Spielerdaten werden unter einem
**Schlüssel** gespeichert: der eigenen ID oder einer Gruppe aus `sync`. Gleiche Gruppe für dieselbe Datenart heißt geteilt.

## Config (entschieden)

```json
"network": {
  "enabled": true,
  "database": "",
  "server": {
    "name": "cyberente",
    "id": "3f2a9c1e-…",
    "java":    { "host": "mc.cookieplanet.de", "port": 27010 },
    "bedrock": { "host": "", "port": 27013 },
    "features": { "sharedChat": true, "sharedPlayers": true, "sharedJoins": true, "switching": true, "switchEffect": true },
    "sync": { "bank": ["bank"] }
  },
  "servers": [ { "name": "space", "id": "b71d04aa-…", "sync": { "bank": ["bank"] } } ]
}
```

Aufbau (User, 2026-12-30): Alles zum eigenen Server steht in `server`; `features` ersetzt `chat`, `playerList`, `joinMessages`, `switching` und
`switchEffect` (bleiben Schalter, nicht in `sync`). In `servers` stehen nur Name, ID und `sync`, Adressen und Features der anderen holt Core aus der
Datenbank. Alte Configs stellt Core über eine neue `configVersion` selbst um.

`sync`: Gruppe → Liste der Datenarten; was in keiner Gruppe steht, ist getrennt. Datenarten: `inventories`, `homes`, `friends`, `party`, `settings`,
`stats`, `wallet`, `bank`, `missions`, `space`, `whitelist`. Standard ist `"bank": ["bank"], "whitelist": ["whitelist"]`.

## Vorschlag: Umsetzung

### 1. Core: ID, Config, Schlüssel

- **Config-Umzug:** `network` bekommt den Aufbau oben (Name, ID, Adressen, `features`, `sync` in `server`), neue `configVersion`. Fehlt `id`, übernimmt Core die ID aus `CyberEnte-Space/storage-server.txt` (dort hängen die Sperren im Lager; Entscheidung des Agenten, User hatte keine Präferenz), sonst erzeugt er eine UUID und schreibt sie
  hinein. Der Name bleibt, weil Geld, Log und Space ihn schon speichern (ADR-061).
- **`DataKind`** (Enum der Datenarten) und **`DataScopes`**: `scopes.key(DataKind.HOMES)` liefert den Schlüssel, also `group:<name>` oder die eigene ID.
  Jedes Plugin holt seinen Schlüssel nur hier, keiner baut ihn selbst.
- **Netzwerk:** `network_servers` bekommt die Spalten `serverId` und `sync` (JSON). `servers` in der Config füllt Core aus dieser Tabelle; neue Server
  kommen mit `"sync": { "bank": ["bank"] }` dazu. Passt die Kopie nicht zu dem, was der Server selbst meldet, warnt Core beim Start mit Namen und Datenart.
- **`ServerNames`** zeigt zu jeder ID den Namen, für `/player` und die Logs.

### 2. Neue Tabellen

Jede neue Tabelle hat die Spalte `scope varchar(64)` im eindeutigen Schlüssel. Eine Tabelle von vorher ohne `scope` benennt
Core beim Start in `old_<name>` um; sie bleibt unverändert stehen und wird nicht mehr beschrieben.

| Datenart | Alte Tabelle | Neu | Plugin | Umstieg |
|---|---|---|---|---|
| `inventories` | `group_inventories`, `inventory_edits`, `inventory_copies` | gleiche Namen | Core | leer, beim ersten Join speichern |
| `settings` | `player_settings` | gleicher Name | Core | neu |
| `party` | `party_parties`, `party_members`, `party_invites`, `party_events` | gleiche Namen | Core | neu |
| `wallet` | `money_wallets` (Schlüssel Name) | gleicher Name, Schlüssel `scope` | Core | neu (User, 2026-12-30) |
| `bank` | `money_accounts`; dazu `space_auction`, `space_race_stakes`, `space_payouts` (User, 2026-12-30) | gleiche Namen | Core, Space | Konten übernimmt der erste Server unter seinen Schlüssel für `bank`, Rest neu |
| `stats` | `players` (Spielzeit, Tode) | `player_stats` (neu) | Core | neu; `players` bleibt das gemeinsame Namensregister, seine Spalten `playtime` und `deaths` bleiben stehen |
| `homes` | `homes` | gleicher Name | Core, CyberEnte | neu |
| `friends` | `friend_players`, `friend_relations`, `friend_events` | gleiche Namen | CyberEnte | neu |
| `missions` | `space_missions`, `space_daily_missions`, `space_points`, `space_sales`, `space_sale_days`, `space_party_*`, `space_coin_rewards` | gleiche Namen | Space | neu |
| `space` | `flags`, `space_storage`, `space_storage_deliveries`, `space_station_chest`, `space_crates`, `space_cargo_boxes`, `space_orders`, `space_vehicle_controls` | gleiche Namen | Space | neu |

Unverändert und gemeinsam (Technik oder Protokoll): `network_*`, `money_log`, `money_coins` (behalten den Namen in `server`).

`whitelist` wird Datenart in `sync` und ersetzt `whitelist.shared` (User, 2026-12-30). Standard wie heute geteilt: `"whitelist": ["whitelist"]` neben
`"bank": ["bank"]`.

### 3. Befehle

- `/player <name> [server]` wählt den Server aus `servers`, Standard ist der eigene. Bearbeitet wird der Schlüssel des gewählten Servers für `inventories`.
- `/playtime`, `/seen`, `/deaths`, `/stats`, `/info`: eigener Schlüssel und Summe über alle.

### 4. Reihenfolge

1. Core: Config-Umzug, ID, `DataKind`/`DataScopes`, Netzwerk-Spalten, Warnungen. Tests für Schlüssel und Prüfung.
2. Core: Inventare, Einstellungen, Party, Geld und Bank, Statistik auf die neuen Tabellen.
3. CyberEnte: Homes, Freunde, Statistik-Befehle, `/player` mit Server.
4. Space: Missionen und Space-Daten.
5. Lokal mit MariaDB und zwei Servern testen (`serverTest`): getrennt, geteilt per Gruppe, Umstieg mit gefüllten alten Tabellen.
6. Versionen: Core Major (Config-Format), CyberEnte und Space Minor. Alle drei im selben Neustart, vorher Backup im Panel, nur nach Freigabe.

## Entschieden nach dem Plan (User, 2026-12-30)

- Freunde und Party sind getrennt wie alles andere.
- Geld auf dem Server (`wallet`) startet neu.
- Auktion, Rennen und Auszahlungen gehören zur Datenart `bank`.
- Alte Tabellen werden umbenannt (`homes` → `old_homes`), die neuen bekommen die sauberen Namen. Ausnahme von „nur additiv“, vorher Backup im Panel;
  zurück auf eine alte Plugin-Version geht danach nicht ohne Weiteres.
- Gruppe wechseln: Core merkt sich je Datenart den zuletzt genutzten Schlüssel. Ist der neue leer, kopiert er beim Join die aktuellste Version dorthin,
  die alte bleibt als Sicherung (alle Datenarten, `/player` kann die alte zeigen).

Alle Fragen sind geklärt. Vor dem Bauen gibt der User den Start frei.

## Configs aufräumen (User, 2026-12-30)

Im selben Umbau, Mocks auf der Config-Seite (Artifact „CyberEnte Configs“):

- Regel: Funktion ohne Werte = Schalter `true`/`false`, mit Werten = Abschnitt mit `enabled`; Schlüssel in `camelCase`.
- Core `config.json`: `party`, `names`, `npc`, `coins`, `bedrockForms` als Schalter oben; `money` und `whitelist` als Abschnitte.
- Core `worlds.json`: `randomRecipes` als Liste der Welten statt bei jeder Welt.
- CyberEnte `config.json`: `features` fällt weg, Schalter alphabetisch oben, Abschnitte `homes` (`max`), `afk`, `chatImage`, `signs`, `dropChest`, `stats`,
  `tpa`, `spawn`, `vanish`, `back` (`afterTeleport`, `afterDeath`), `death` (`skull`, `location`, `messages`). `invsee` → `player`, `flags` entfällt (umgesetzt, `configVersion` 2; `features.flags` und `flags` bleiben als Altwerte stehen, bis Space sie übernommen hat).
- Space `config.json`: Schalter nach Themen `worlds`, `stations`, `life`, `vehicles` (mit `owner` aus `vehicleOwner`), `gear`, `trade`, `flags`, `storage`;
  oben `missions`, `recipes`, `scoreboard`. `enabled` nur bei echten Hauptschaltern (`vehicles`, `flags`, `storage`), `station` heißt `stations.moon`.
  IDs von Items, Missionen und Monstern bleiben in snake_case.
- Alte Configs stellt jedes Plugin über `configVersion` selbst um, Werte bleiben erhalten.
