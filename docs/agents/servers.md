# Live-Server

Zwei Server, eine Datenbank (`s6_cyberente`), Daten je Server getrennt, nur Bank und Whitelist geteilt
([ADR-074](../decisions/database.md#adr-074-eigene-daten-je-server-in-der-gemeinsamen-datenbank)).

## Was freigegeben ist

| Server | Der Agent darf ohne Rückfrage |
|---|---|
| **Space** | aktualisieren und neu starten, auch wenn Spieler online sind; alle Welten ersetzen, auch `world`, mit Backup davor und Bericht danach |
| **CyberEnte** | aktualisieren und neu starten, nur wenn niemand online ist |

Alles andere braucht eine Freigabe.

**Was von Space an ist** (User, 2027-01-01): auf dem **Space-Server alles**, auf dem **CyberEnte-Server nichts**. Das gilt auch für neue Funktionen:
nach einem Update auf dem Space-Server einschalten, auf dem CyberEnte-Server aus lassen.

## Ablauf

- **Backups** über die Backup-Funktion im Panel, nicht als Datei im Server-Ordner. Ist das Limit erreicht, das älteste nicht gesperrte löschen und ein neues
  anlegen. Das Panel-Backup enthält **nicht** die Datenbank.
- **Updates** holt der Updater alle 480 Minuten selbst und startet neu, wenn niemand online ist; `/update check` stößt es an. Core, CyberEnte und Space im
  selben Neustart aktualisieren.
- **Welten neu erstellen,** wenn ein Release sie ändert, zusammen mit diesem Release. Eine fertige Stadt oder Station baut Space nicht um, ein neuer Bauplan
  braucht also eine neue Welt.
- **Mond, Mars und Lucky Block** legt Space nicht selbst an: nach dem Löschen aller Welten in der Konsole `worlds generate moon NORMAL MOON`,
  `worlds generate mars NORMAL MARS`, `worlds generate lucky NORMAL LUCKY_ISLANDS` und `worlds generate chaos NORMAL NONE`, danach `game recipes admin reshuffle chaos`. Die Space Station ist die Hauptwelt und kommt wie die übrigen Welten von allein.
- **Während neue Welten entstehen,** `autoRestart.emptyServer` in `updater.json` auf `false` stellen und danach zurück: Sonst startet der Updater den leeren Server mittendrin neu.
- **Einstellungen von Space gelöscht?** Danach `space features enable flags`, sonst bleiben die [Flaggen aus](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/configuration/flags.md#flag-settingsjson).
- **Neu starten** mit `cyberente restart now` in der Konsole, nicht über den Knopf im Panel (User, 2027-01-01).
- **Nach einem Neustart** Log und Bedrock-Verbindung prüfen, der Updater aktualisiert auch Geyser.

## Karte, Statistik und Adressen

- **Adressen** (User, 2027-01-01): `cookieplanet.de` führt zu CyberEnte (Port 27010), `space.cookieplanet.de` zu Space (Java 27015, Bedrock 27018 von Hand eingeben).
  Die Einträge liegen bei Cloudflare, eine Kopie von vorher in `~/backups/dns/`.
- **BlueMap und Plan** beider Server laufen zusammen (User, 2027-01-01): Datenbanken `s36_bluemap` und `s36_plan`, eine Karte (`map.cookieplanet.de`) und eine Statistik
  (`plan.cookieplanet.de`). Zugangsdaten stehen im Panel beim Space-Server.
- **Neue Welt auf der Karte:** Datei unter `plugins/BlueMap/maps/` auf **beiden** Servern mit demselben Namen (`space_…`, `cyberente_…`) und `storage: "sql"`. Nur der Server mit der Welt
  bekommt `world` und `dimension`, beim anderen bleiben sie auskommentiert. Danach auf beiden `bluemap reload`. Alle Welten von Space liegen im Ordner `space_station`.

## CoreProtect

Läuft seit 2027-01-02 auf beiden Servern (User): zeichnet Blöcke, Kisten, Chat und Befehle auf, `/co inspect` zeigt den Verlauf. Eigene Datenbanken `s6_coreprotect` und `s36_coreprotect`, der Zugang steht
im Panel. Einträge bleiben 90 Tage: Der Zeitplan „CoreProtect aufräumen“ im Panel führt montags `co purge t:90d` aus.

## Zugang

- **Panel:** Client-API von `panel.privategsm.de`, der Schlüssel liegt auf der Dev-VM. Hoch- und Herunterladen geht über den WireGuard-Tunnel der VM
  (seit 2026-12-31); ist er weg, bleibt nur `files/pull`.
- **Dateien holen** mit `files/pull` und immer mit `filename`: Sonst heißt die Datei von GitHub nach einer UUID, und Paper lädt sie nicht.
- **Datenbank:** Zugangsdaten in `plugins/CyberEnte-Core/database.json` (bis Core 6.1.0 `mysql.json`) auf beiden Servern, derselbe Nutzer. Von der Dev-VM aus über
  WireGuard erreichbar (Freigabe User, 2027-01-01). Lesen und Sichern geht, **ändern und löschen nur mit Freigabe**. Dumps nach `~/backups/cyberente-db/`, nie ins Repo.
- **Geyser-Erweiterung** (`CyberEnte-Space-Geyser.jar`, für `bedrock_cars`) von Hand nach `plugins/Geyser-Spigot/extensions/`, der Updater kennt sie nicht.
  Auf dem Space-Server liegt die aus 3.3.0. Bei jedem Update von Space mit austauschen.
