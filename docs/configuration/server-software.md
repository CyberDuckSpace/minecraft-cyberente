# Server-Software (Paper/Folia)

`/update server` aktualisiert die Server-Jar, **nur per Befehl**, nie von selbst und ohne automatischen Neustart. Der [Updater](updater.md) muss an sein, dazu
braucht man `cyberente.update` und `cyberente.update.server`. Andere Software (Purpur, Canvas …) wird nicht unterstützt.
Hintergründe: [ADR-034](../decisions/updater.md#adr-034-server-software-paperfolia-per-befehl-aktualisieren-370).

| Befehl | Wirkung |
|---|---|
| `/update server` | zeigt den neuesten Build der laufenden Minecraft-Version und bis zu fünf neuere Versionen, installiert nichts |
| `/update server install` | installiert den neuesten Build der laufenden Version |
| `/update server install <version>` | neuere Minecraft-Version: erst ein Hinweis, installiert wird mit `confirm` dahinter. Ältere Versionen gehen nicht |

**Welche Builds:** `server.preReleases` in der `updater.json`, Standard `[]` = nur stabile. `beta`, `alpha` oder `any` (beide) kommen dazu, `rc` und `snapshot` gibt
es dort nicht. Vorabversionen von Minecraft (`26.4-rc-1`) erscheinen nur mit `alpha`. Im Spiel: `/update prereleases server beta,alpha|none`; `prereleases all`
ändert `server` nicht.

**Installation:** Der Build kommt von PaperMC, wird mit SHA-256 geprüft und ersetzt die laufende Jar **unter ihrem Namen**, das Startskript bleibt also gleich.
Er wirkt nach dem nächsten Neustart, bis dahin bekommen OPs beim Join einen Hinweis.

- **Vor einer neuen Minecraft-Version:** Backup der Welten machen und die Plugins prüfen. Die Welten werden umgewandelt.
- **Zurück:** Server stoppen und die alte Jar aus [`backup/`](updater.md#backups) (`<paper|folia>-<version>-<build>.jar`) unter dem Namen der Server-Jar zurücklegen.
  Nach einem Wechsel der Minecraft-Version geht das nur mit dem Backup der Welten.
- **Jar nicht gefunden:** Startet der Server nicht mit der normalen Paper-Jar (eigener Launcher, Start aus `versions/`), gibt es nur einen Link zum Download.
- **Jar gesperrt** (Windows): Die geprüfte Datei bleibt als `<name>.new` liegen. Server stoppen, alte Jar durch sie ersetzen, starten.
- **Panels** können die Jar beim Start selbst austauschen, dann gewinnt das Panel.
