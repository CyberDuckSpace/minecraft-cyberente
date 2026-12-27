![CyberEnte](images/banner.png)

> CyberEnte – Paper-Plugin für Minecraft: Homes, Teleport, Flaggen und weitere Grundfunktionen. Für den CyberEnte-Server.

[![Release](https://img.shields.io/github/v/release/keksgauner/minecraft-cyberente?label=Release&style=for-the-badge)](https://github.com/keksgauner/minecraft-cyberente/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/keksgauner/minecraft-cyberente/ci.yaml?branch=master&label=Build&style=for-the-badge)](https://github.com/keksgauner/minecraft-cyberente/actions)
[![Lizenz](https://img.shields.io/github/license/keksgauner/minecraft-cyberente?label=Lizenz&style=for-the-badge)](LICENSE)

![So hängt alles zusammen](docs/images/architecture.svg)

Java- und Bedrock-Spieler spielen zusammen auf einem Server. Die Mods sind optional.

## 📥 Installation

1. Lege [`CyberEnte-paper.jar`](https://github.com/keksgauner/minecraft-cyberente/releases/latest) in den `plugins`-Ordner
   deines Paper-Servers (Minecraft 26.2, Java 25).
2. Starte den Server zweimal. Beim ersten Start lädt CyberEnte die Plugins
   [Core](https://github.com/keksgauner/minecraft-cyberente-core) und
   [Space](https://github.com/keksgauner/minecraft-cyberente-space) nach.
3. Trage deine MariaDB-Datenbank in `plugins/CyberEnte/mysql.json` ein und starte neu.

## 📚 Mehr

[Funktionen](docs/features.md) · [Befehle](docs/commands.md) · [Konfiguration](docs/configuration.md) ·
[Hilfe für Spieler](docs/help.md) · [Architektur](docs/architecture.md) · [Alle Dokumente](docs/README.md)

## 🧪 Selbst bauen

Mit JDK 25:

```bash
./gradlew build        # build/libs/CyberEnte-paper.jar
./gradlew runServer    # Testserver zum Ausprobieren
./gradlew serverTest   # automatische Tests auf einem echten Server
```

Die anderen Plugins, das Resource-Pack und die Addons liegen als Submodule in `other/`
(`git clone --recurse-submodules …`). Zum Bauen braucht man sie nicht.

## 👥 Autoren

🐤 [@CyberEnte](https://www.github.com/cyberente) · 🍪 [@KeksGauner](https://www.github.com/keksgauner)
