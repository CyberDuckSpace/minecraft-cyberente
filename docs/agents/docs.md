# Doku, Aufräumen und Repos

## Doku

- **Klein halten:** Die Doku beschreibt den aktuellen Zustand, Erledigtes entfernen. Jede Regel steht nur einmal, die Submodule verweisen hierher.
  Woher etwas kommt, steht in Git.
- **Ein Thema pro Datei.** Was nicht passt, bekommt eine eigene Datei und eine Zeile in [docs/README.md](../README.md).
- **Mitpflegen:** `commands.md`, `features.md`, `configuration/<thema>.md`, `next-steps.md`, `findings.md` (nur Offenes), `open-checks.md`, Konzept-Status. Bei
  Architektur-Änderungen [architecture.md](../architecture.md) und ein ADR im passenden Thema unter [decisions](../decisions.md).
- **Einstellungen:** Jede steht mit Standard und Grenzen nur einmal, in `configuration/<thema>.md`; andere Seiten verlinken dorthin. Neue Dateien und Themen kommen
  zusätzlich in die Übersicht [configuration.md](../configuration.md).
- **Funktionen von Space:** in `features.md` nur eine Zeile, Einzelheiten dort in `docs/features/<thema>.md`.
- **Konzepte,** die umgesetzt sind, kommen ins Archiv; was gilt, steht dann in der Doku der Funktion.

## Aufräumen

- **Löschen:** ungenutzte Imports, Konstanten, Texte, Config-Felder, auskommentierter Code. Vorher die Nutzung prüfen, auch in den Submodulen und im Pack.
- **Ins [Archiv](../../archive/README.md):** was vielleicht noch gebraucht wird.

## Repos

- **README** kurz und überall gleich aufgebaut: Bild, ein Satz, Installation, Links.
- **Beschreibung** auf GitHub, im Plugin und in der README: `CyberEnte <Name> – <Art> für Minecraft: <Inhalt>. Für den CyberEnte-Server.` Der Inhalt nennt den
  Zweck, keine einzelnen Funktionen, auch im Banner: Space = `Extra-Funktionen, die nicht in CyberEnte gehören`. In der Mod-Liste des Java-Addons stehen Version
  und Inhalt als kurze Liste.
- **Logo:** überall dieselbe Ente, je Projekt eigene Farbe und eigenes Zeichen (`images/logo.svg`, `images/banner.png`); ohne Zeichen im Resource-Pack
  (`images/cyberente.svg`).
- **Tag** `minecraft-cyberente`, dazu die passenden für die Art (`papermc`, `fabric`, `minecraft-bedrock` …). Schreibweise „Addon“, nicht „Add-on“.
