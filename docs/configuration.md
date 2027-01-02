# ⚙️ Konfiguration

Jedes Plugin hat seinen eigenen Ordner. Die Dateien entstehen beim ersten Start mit Standardwerten.

## `plugins/CyberEnte-Core/`

| Datei | Zweck |
|---|---|
| [`database.json`](configuration/database.md#databasejson) | Zugang zur Datenbank |
| [`config.json`](configuration/core.md) | Neustart, Geld, Netzwerk, Whitelist und weitere Schalter |
| [`worlds.json`](configuration/worlds.md#worldsjson) | eigene Welten und Welt-Gruppen |
| [`updater.json`](configuration/updater.md#updaterjson) | Updates für Plugins und Resource Pack |
| [`updater.secrets`](configuration/updater.md#updatersecrets) | Tokens für private Quellen |
| [`updater-lock.json`](configuration/updater.md#updater-lockjson) | Stand des Updaters, nicht ändern |
| [`messages.json`](configuration/texts.md#messagesjson) | Texte von Core |
| `npcs.json` | alle [NPCs](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/npc.md), gehört ins Backup |
| [`inventory/`](configuration/database.md#inventare-der-welt-gruppen), [`data-keys.json`](configuration/database.md#daten-je-server) | Teil der gespeicherten Daten, nicht ändern |
| [`backup/`](configuration/updater.md#backups) | ersetzte Jars und Pack-Dateien |
| `bedrock-packs/` | Pack für die [Formulare auf Bedrock](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/bedrock.md), kommt vom Updater |

## `plugins/CyberEnte/`

| Datei | Zweck |
|---|---|
| [`config.json`](configuration/cyberente.md) | jede Funktion an oder aus, Grenzen und Zeiten |
| [`places.json`](configuration/worlds.md#placesjson) | Hauptspawn und Warps |
| [`messages.json`](configuration/texts.md#messagesjson) | Texte von CyberEnte |
| [`death-messages.json`](configuration/texts.md#death-messagesjson) | eigene Todesnachrichten |
| `deathskulls/` | Items und XP in den Köpfen von Gestorbenen, dazu Besitzer, Zeit und alte Plätze; gehört ins Backup |

## Woanders

| Datei | Zweck |
|---|---|
| `plugins/CyberEnte-Space/` | [Konfiguration von Space](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/configuration.md), auch die Flaggen |
| [`bukkit.yml`](configuration/worlds.md#eigene-welten-in-der-bukkityml) | Generatoren für eigene Welten |
| [Server-Jar](configuration/server-software.md) | Paper oder Folia per Befehl aktualisieren |
| [`<hauptwelt>/datapacks/cyberente-menu/`](configuration/texts.md#datapack-cyberente-menu) | Schnellmenü in den Quick Actions, schreibt CyberEnte |

## Gilt überall

- **Neustart:** Dateien werden beim Start gelesen. Was man per Befehl umschaltet, gilt meist sofort, siehe beim Thema.
- **Fehlende Schlüssel** ergänzt das Plugin in `config.json` und `updater.json` beim Start mit ihrem Standard, unbekannte entfernt es.
- **Falsche Werte:** Zahlen außerhalb des Bereichs gelten in `config.json` als die nächste Grenze (Warnung im Log), in der Datei bleibt der Wert stehen.
- **`configVersion`** nicht ändern. Ältere Dateien stellt das Plugin beim Start selbst um, gesetzte Werte bleiben.
- **Kaputtes JSON:** Es gelten die Standardwerte. Eine Kopie liegt als `<datei>.broken-<zeit>` daneben, die Datei selbst kann überschrieben werden.
  Nur `messages.json` und `death-messages.json` bleiben unverändert liegen, bis man sie repariert.
- **Geheim:** `database.json` und `updater.secrets` enthalten Zugangsdaten, ihre Kopien `.broken-…` auch. Nie weitergeben oder hochladen.
