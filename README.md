![CyberEnte](images/banner.png)

> CyberEnte – Paper-Plugin für Minecraft: Grundlage für den Server. Für den CyberEnte-Server.

[![Release](https://img.shields.io/github/v/release/CyberDuckSpace/minecraft-cyberente?label=Release&style=for-the-badge)](https://github.com/CyberDuckSpace/minecraft-cyberente/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/CyberDuckSpace/minecraft-cyberente/ci.yaml?branch=master&label=Build&style=for-the-badge)](https://github.com/CyberDuckSpace/minecraft-cyberente/actions)
[![Lizenz](https://img.shields.io/github/license/CyberDuckSpace/minecraft-cyberente?label=Lizenz&style=for-the-badge)](LICENSE)

![So hängt alles zusammen](docs/images/architecture.svg)

Java- und Bedrock-Spieler spielen zusammen auf einem Server. Die Mods sind optional.

## 📥 Installation

1. Lege nur [`CyberEnte-Core-paper.jar`](https://github.com/CyberDuckSpace/minecraft-cyberente-core/releases/latest) in den
   `plugins`-Ordner deines Paper-Servers (Minecraft 26.2, Java 25).
2. Starte den Server. Core lädt CyberEnte und [Space](https://github.com/CyberDuckSpace/minecraft-cyberente-space) herunter und hält
   alle aktuell.
3. Trage deine MariaDB-Datenbank in `plugins/CyberEnte-Core/mysql.json` ein und starte neu.

## 📚 Mehr

[Rezepte](docs/recipes.md) · [Funktionen](docs/features.md) · [Befehle](docs/commands.md) · [Konfiguration](docs/configuration.md) ·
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
