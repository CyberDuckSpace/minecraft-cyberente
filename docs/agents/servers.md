# Live-Server

Zwei Server, eine Datenbank (`s6_cyberente`), Daten je Server getrennt, nur Bank und Whitelist geteilt
([ADR-074](../decisions/database.md#adr-074-eigene-daten-je-server-in-der-gemeinsamen-datenbank)).

## Was freigegeben ist

| Server | Der Agent darf ohne Rückfrage |
|---|---|
| **Space** | aktualisieren und neu starten, auch wenn Spieler online sind; alle Welten ersetzen, auch `world`, mit Backup davor und Bericht danach |
| **CyberEnte** | aktualisieren und neu starten, nur wenn niemand online ist |

Alles andere braucht eine Freigabe. Neue Funktionen schaltet der User selbst ein (`/space features`).

## Ablauf

- **Backups** über die Backup-Funktion im Panel, nicht als Datei im Server-Ordner. Ist das Limit erreicht, das älteste nicht gesperrte löschen und ein neues
  anlegen. Das Panel-Backup enthält **nicht** die Datenbank.
- **Updates** holt der Updater alle 480 Minuten selbst und startet neu, wenn niemand online ist; `/update check` stößt es an. Core, CyberEnte und Space im
  selben Neustart aktualisieren.
- **Welten neu erstellen,** wenn ein Release sie ändert, zusammen mit diesem Release. Eine fertige Stadt oder Station baut Space nicht um, ein neuer Bauplan
  braucht also eine neue Welt.
- **Nach einem Neustart** Log und Bedrock-Verbindung prüfen, der Updater aktualisiert auch Geyser.

## Zugang

- **Panel:** Client-API von `panel.privategsm.de`, der Schlüssel liegt auf der Dev-VM. Hochladen geht nicht, der Knoten ist von dort nicht erreichbar.
- **Dateien holen** mit `files/pull` und immer mit `filename`: Sonst heißt die Datei von GitHub nach einer UUID, und Paper lädt sie nicht.
- **Datenbank:** von der Dev-VM aus nicht erreichbar.
- **Geyser-Erweiterung** (`CyberEnte-Space-Geyser.jar`, für `bedrock_cars`) von Hand nach `plugins/Geyser-Spigot/extensions/`, der Updater kennt sie nicht.
