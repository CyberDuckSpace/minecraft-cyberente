# Wechsel auf Minecraft 26.4

Stand: 2027-01-01. Jetzt läuft 26.3, später **nur noch** 26.4, kein Parallelbetrieb. Wann gewechselt wird, sagt der User. Der Wechsel wandelt die Welten um und lässt sich nur mit
einem Backup zurücknehmen.

## Was es schon gibt

| Teil | für 26.4.1 |
|---|---|
| Paper | Beta (Build 103) |
| Folia | Alpha (Build 1) |
| Geyser, ViaVersion, ViaBackwards, ViaRewind | Beta |
| NBTAPI, InteractionVisualizer, Fabric API, Mod Menu | fertig |
| BlueMap, Plan, Floodgate | auf Modrinth als Versionen für andere Plattformen gefunden, die für Paper noch prüfen |

## Vorbereiten

1. Core, CyberEnte und Space gegen Paper 26.4.1 testen: `./gradlew serverTest -PtestServer=26.4.1`, danach Folia. Gebaut wird weiter gegen 26.2, damit beides geht.
2. Funde beheben, solange es auf 26.3 weiter läuft.
3. Java-Mod: `minecraft_version` und `fabric_api_version`, eigener Branch, Release erst zum Wechsel. Die Mod nimmt nur ihre eine Minecraft-Version an.
4. Resource Pack und Bedrock-Addon: Pack-Format und Geyser-Zuordnung prüfen.

## Wechseln

Backup im Panel und Dump der Datenbank, dann `/update server install 26.4.1 confirm` zuerst auf Space, prüfen, danach CyberEnte ([Server-Software](configuration/server-software.md)).
