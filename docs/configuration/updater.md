# Updater

Der Updater hält CyberEnte, Core, Space, weitere Plugins und das Resource Pack aktuell. Dateien in `plugins/CyberEnte-Core/`, Befehle:
[`/update`](../commands.md). Paper und Folia selbst: [Server-Software](server-software.md).

- **Prüfen:** beim Start und danach alle acht Stunden. `/update check` prüft sofort.
- **Installieren:** nach jeder Prüfung, auch nach `/update check`, alles mit `autoUpdate`, sonst per `/update install <ziel|all>`. Nur mit passender Prüfsumme (Ausnahme: `requireChecksum: false`).
- **Aktiv** werden Plugins und Bedrock-Pack nach dem nächsten Neustart, das Java-Pack beim nächsten Join. Von selbst startet der Server nur mit
  [`autoRestart`](#automatischer-neustart) neu; bis dahin erinnert ein Hinweis die OPs beim Join.
- **Grenze der Prüfsumme:** Sie liegt meist neben der Datei. Sie schützt vor kaputten Downloads, nicht vor einer gekaperten Quelle. Für CyberEnte, Core, Space und das
  Resource Pack gibt es deshalb die [Signatur](#signatur).
- **Firewall:** Gefragt werden `api.github.com`, `api.modrinth.com`, `download.geysermc.org` und für `/update server` `fill.papermc.io`. Downloads können von anderen
  Hosts kommen.

## `updater.json`

Die meisten Schalter gehen auch im Spiel (`cyberente.update.manage`) und gelten dann sofort. Der Befehl liest die Datei dabei neu, Änderungen von Hand bleiben also
erhalten. Wer nur von Hand ändert, braucht einen Neustart.

### Allgemein

| Schlüssel | Standard | Bedeutung |
|---|---|---|
| `enabled` | `true` | Der ganze Updater. Aus: keine Prüfung, keine Installation, und auch das Java-Pack wird nicht geschickt. Eine kaputte Datei schaltet ihn aus |
| `notify` | `true` | OPs (`cyberente.update`) bekommen Hinweise beim Join und nach automatischen Installationen. `false`: nur die Konsole |
| `checkOnStart` | `true` | beim Start prüfen, wenn die letzte Prüfung mindestens ein Intervall her ist, sonst, wenn das Intervall um ist. Bis dahin gibt es keine Hinweise beim Join. `false`: erste Prüfung nach einem vollen Intervall |
| `checkIntervalMinutes` | `480` | Minuten zwischen zwei Prüfungen, `0` = keine regelmäßigen. Mit `checkOnStart: false` und `0` wird nur per Befehl geprüft und installiert |
| `backupRetentionDays` | `7` | Tage, die [Backups](#backups) bleiben, `0` = nie löschen |
| `cyberente`, `plugins` | siehe unten | die [Einträge](#einträge) |
| `resourcePack` | siehe unten | das [Resource Pack](#resource-pack) |
| `server.preReleases` | `[]` | Vorabversionen der [Server-Software](server-software.md) |
| `autoRestart` | aus | [automatischer Neustart](#automatischer-neustart) |

### Einträge

`cyberente` enthält CyberEnte, Core und Space, `plugins` alle anderen. Beide haben dieselben Felder. Ein gelöschter Eintrag wird weder aktualisiert noch
installiert, ein fehlerhafter mit Warnung im Log übersprungen.

| Schalter | Standard | Bedeutung |
|---|---|---|
| `notify` | `true` | `false`: den Eintrag gar nicht beachten. Nicht verwechseln mit dem `notify` ganz oben |
| `autoUpdate` | `true` | nach einer Prüfung von selbst installieren. `false`: nur per `/update install` |
| `installMissing` | siehe Liste | fehlt das Plugin auf dem Server, installieren. Es gelten dieselben Regeln wie bei einem Update. Bei eigenen Einträgen `false`, bei Core gibt es ihn nicht |
| `preReleases` | `[]` | welche Vorabversionen zusätzlich zählen: `alpha`, `beta`, `rc`, `snapshot` oder `any` (jede). Eine unbekannte Art überspringt den Eintrag |
| `majorUpdates` | `true` | auch neue Hauptversionen installieren. `false`: nur melden |
| `requireChecksum` | `true` | nur mit veröffentlichter Prüfsumme installieren. `false`: fehlt sie, wird trotzdem installiert (SHA-256 im Log), dann schützt nur HTTPS. Nur in der Datei |
| `requireSignature` | `false` | nur mit unserer [Signatur](#signatur) installieren. Nur bei `cyberente` und `resourcePack`, nur in der Datei |

Mitgeliefert sind:

| Eintrag | Quelle | `installMissing` |
|---|---|---|
| CyberEnte, CyberEnte-Space | `github` | `true` |
| CyberEnte-Core | `github` | – |
| Geyser-Spigot, floodgate | `geysermc` | `true` |
| ViaVersion, ViaBackwards | `modrinth` | `true` |
| ViaRewind, InteractionVisualizer, NBTAPI, Plan, BlueMap | `modrinth` | `false` |

### Quellen

Ein eigener Eintrag für `plugins`:

```json
{ "plugin": "MeinPlugin", "source": "github", "repo": "owner/mein-plugin", "asset": "MeinPlugin-*.jar" }
```

`plugin` ist der genaue Name wie in `/plugins`. Je nach `source` kommen dazu:

| `source` | Felder | Gut zu wissen |
|---|---|---|
| `github` | `repo` (`owner/name`), `asset` (Muster für die Jar) | Prüfsumme aus `SHA256SUMS.txt` im Release. Vorabversionen nach dem Ende des Tags (`-beta.1`, `-SNAPSHOT`), andere Endungen und nur markierte nur mit `any`. Entwürfe nie |
| `modrinth` | `project` (Slug), `loaders` (Standard `["paper"]`), `versionTypes` (Standard `["release"]`) | nur Versionen für die laufende Minecraft-Version. `alpha` und `beta` in `preReleases` ergänzen `versionTypes`, `rc` und `snapshot` gibt es nicht |
| `geysermc` | `project` (`geyser` oder `floodgate`) | immer der neueste Build. Neu ist er, wenn die SHA-256 von der laufenden Jar abweicht. `preReleases` wirkt nicht |
| `url` | `url` (https), `checksum` (SHA-256 oder SHA-512) oder `checksumUrl` (https, nur der Hash oder `sha256sum`-Zeilen) | lädt die Jar bei jeder Prüfung, mit `ETag` oder `Last-Modified` nur nach einer Änderung. `preReleases` wirkt nicht |
| `none` | `page` (https) | nur ein Link, nichts wird installiert |

Für alle außer `none` und `geysermc` gibt es die Anmeldung mit `useSecret` und `secretKey`, siehe [`updater.secrets`](#updatersecrets). **Nie Zugangsdaten in einen
Link schreiben**, auch nicht hinter das `?`: Er kann im Log stehen, `user:pass@` wird abgelehnt.

- **Versionen:** Die Gruppe `cyberente` wird streng verglichen (SemVer), bei `plugins` zählen die führenden Zahlen und die Build-Nummer. Eine Vorabversion ist älter als
  das fertige Release. Ist die installierte Version nicht lesbar, gibt es nur einen Hinweis. Ältere Hauptversionen werden nie installiert.
- **Updates** legt der Updater als Jar in `plugins/update/` (`settings.update-folder` in der `bukkit.yml`), Paper tauscht sie beim nächsten Start.
- **Fehlende Plugins** kommen direkt nach `plugins/`. Liegt dort schon eine andere Jar mit diesem Plugin-Namen, passiert nichts.
- **`fileName`** (zum Beispiel `ViaVersion.jar`) gibt der Jar einen festen Namen. Ohne ihn bleibt der bisherige, bei neuen Plugins gilt der aus dem Release.

### Resource Pack

Abschnitt `resourcePack`. `notify`, `preReleases`, `majorUpdates` und `requireSignature` wirken wie bei den Einträgen, für Java und Bedrock zusammen; `notify: false` schaltet auch das
Senden ab. Installiert wird nur ein Pack ab der Hauptversion von Core. Prüfsummen sind hier immer Pflicht, Anmeldungen gibt es nicht.

| Schlüssel | Standard | Bedeutung |
|---|---|---|
| `repo` | `CyberDuckSpace/minecraft-cyberente-resource-pack` | Repo mit den Releases |
| `java.enabled` | `true` | installieren und beim Join schicken |
| `java.autoUpdate`, `bedrock.autoUpdate` | `true` | ohne Befehl installieren. `/update autoupdate resourcepack` schaltet beide |
| `java.required` | `false` | Wer das Pack ablehnt, fliegt vom Server |
| `java.prompt` | drei Zeilen | Frage vor dem Download, MiniMessage, ein Eintrag je Zeile. Leer = Standard |
| `bedrock.enabled` | `true` | Dateien für Geyser installieren |
| `bedrock.geyserFolder` | `plugins/Geyser-Spigot` | Ordner von Geyser. Fehlt er, wird Bedrock übersprungen |

- **Java:** Der Updater prüft das Zip gegen die SHA-1 aus dem Release. Passt sie nicht, bleibt das alte Pack aktiv. Neu ist auch ein Release mit gleicher Version und
  anderer SHA-1.
- **Bedrock:** Das Pack kommt nach `<geyserFolder>/packs/`, die Mappings nach `<geyserFolder>/custom_mappings/`, das Pack für Formulare nach
  `plugins/CyberEnte-Core/bedrock-packs/`. Fehlt eine Datei, wird sie nachgeholt.
- **`resource-pack` in der `server.properties`** leeren oder `java.enabled` ausschalten, sonst bekommen Spieler zwei Packs (Warnung im Log).

### Signatur

Releases von CyberEnte, Core, Space und Resource Pack werden signiert, sobald der [Schlüssel](../release-signing.md) hinterlegt ist. Core prüft sie gegen seinen eingebauten öffentlichen Schlüssel. Die Signatur gilt nur für genau
dieses Repo, diese Version und diese Dateien.

| `requireSignature` | Signatur fehlt, ist falsch oder von einem fremden Schlüssel |
|---|---|
| `false` | wird installiert, mit Warnung im Log und in `/update` |
| `true` | wird nicht installiert, auch nicht per Befehl. Die laufende Version bleibt, Log und OPs bekommen den Grund |

- **Umstellen auf `true`** erst, wenn alle vier signierte Releases haben, siehe [Releases signieren](../release-signing.md#einschalten).
- **Andere Plugins** (Geyser, Modrinth …) signieren wir nicht. Mit `true` würden sie nie aktualisiert, der Schalter gehört dort nicht hin.
- **Ohne Schlüssel in Core** wird nichts geprüft, auch nicht mit `true` (Warnung im Log).
- **Nicht geprüft** wird Core, wenn CyberEnte ihn bei einer neuen Installation selbst nachlädt: Dort zählt nur die Prüfsumme.

### Automatischer Neustart

Abschnitt `autoRestart`, wenn nach einer Prüfung eine Installation auf den Neustart wartet. Auch eine per Befehl installierte zählt, nicht aber die Server-Jar.

| Schlüssel | Standard | Bedeutung |
|---|---|---|
| `emptyServer` | `false` | Neustart, sobald `emptyDelaySeconds` lang niemand online war |
| `emptyDelaySeconds` | `60` | 0–3600, nur in der Datei. Kommt jemand, beginnt die Zeit neu |
| `countdown` | `false` | Neustart nach einem Countdown mit Ansagen im Chat. Ist nur dieser Schalter an, auch bei leerem Server |
| `countdownSeconds` | `180` | 1–3600, nur in der Datei |

- **Beide an:** leerer Server nach der Wartezeit, sonst Countdown. **Beide aus:** nur der Hinweis für OPs.
- Am Ende wartet der Neustart, solange eine Installation oder eine Welt-Aktion (`/worlds generate`, `remove`, `delete`) läuft.
- `/cyberente restart cancel` bricht Countdown und Warten ab, bis zur nächsten Prüfung.
- Ob der Server neu startet oder nur stoppt, bestimmt [`restart.mode`](core.md).

### Backups

Bevor der Updater eine Datei ersetzt, kopiert er sie nach `plugins/CyberEnte-Core/backup/`, zum Beispiel als `CyberEnte-paper-5.3.2.jar`. **Zurück** geht es, indem man
die Kopie wieder in `plugins/` legt (ohne die neuere Jar).

Beim Start (auch bei ausgeschaltetem Updater) und nach jeder Prüfung löscht er Kopien, die älter als `backupRetentionDays` sind. Die jüngste Kopie jeder Datei bleibt immer. Wie viele es gibt, zeigt
`/update info <eintrag>`.

## `updater.secrets`

Tokens für private Quellen, getrennt von der `updater.json`, damit man diese ohne Geheimnisse weitergeben kann. Die Datei entsteht mit leeren Vorlagen, sobald der
Updater an ist. Ein Geheimnis ohne `token` wird ignoriert. Änderungen brauchen einen Neustart.

```json
{
  "secrets": {
    "github-privat": { "service": "github", "token": "github_pat_…" },
    "meineseite": { "service": "url", "token": "…", "host": "downloads.example.org", "header": "Authorization", "scheme": "Bearer" }
  }
}
```

Benutzt wird es im Eintrag der `updater.json`: `"useSecret": true, "secretKey": "github-privat"`. Fehlt das Geheimnis oder gehört es zu einem anderen Dienst oder Host,
wird der Eintrag übersprungen (Warnung im Log).

| Feld | Bedeutung |
|---|---|
| Schlüssel | Buchstaben, Ziffern, `_`, `-`, höchstens 32 Zeichen |
| `service` | `github` (nur an `api.github.com`, auch private Repos), `modrinth` (nur an `api.modrinth.com`) oder `url` |
| `token` | das Geheimnis, ohne Leerzeichen |
| `host` | nur bei `url`, Pflicht, ohne `https://`: Nur dorthin geht der Token |
| `header`, `scheme` | nur bei `url`, Standard `Authorization` und `Bearer`. `"scheme": ""` schickt nur den Token, zum Beispiel mit `"header": "X-Api-Key"` |

- **Klartext:** Wer den Server-Ordner lesen kann, hat die Tokens. Core setzt die Datei auf „nur Besitzer“ (`rw-------`), im Log stehen nur die Schlüssel.
- **GitHub:** am besten ein Fine-grained Token nur für die nötigen Repos mit „Contents: read-only“.
- Ein Token geht nie an einen anderen Host, auch nicht bei einer Weiterleitung.

## `updater-lock.json`

Schreibt der Updater, nicht ändern: das aktive Java-Pack (Link, SHA-1, Version) und `lastCheck`, die Zeit der letzten Prüfung. Ohne die Datei bekommen Spieler kein Pack,
bis es wieder installiert ist, und die nächste Prüfung läuft gleich beim Start.
