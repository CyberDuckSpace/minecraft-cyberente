# CyberEnte – Hinweise für KI-Agenten

Gilt für alle KI-Agenten. Lesen:

- [docs/agents/rules.md](docs/agents/rules.md) – harte Regeln (Freigaben, Secrets, Git): **immer**
- [docs/agents/conventions.md](docs/agents/conventions.md) – Patterns statt Anti-Patterns, Aufräumen, Configs, Doku:
  vor Änderungen an Code, Configs oder Doku
- [docs/next-steps.md](docs/next-steps.md) – Stolperfallen vor Codeänderungen; Stand und Pläne bei Fragen
  zu nächsten Punkten oder beim Weiterarbeiten

Bei Bedarf: [docs/folia.md](docs/folia.md), [docs/architecture.md](docs/architecture.md),
[docs/decisions.md](docs/decisions.md). Das [Archiv](archive/README.md) nur bei Bedarf.

## Wie alles zusammenhängt

- **CyberEnte** (dieses Repo): Basis-Befehle. Lädt Core und Space nach.
- **Core** (`other/minecraft-cyberente-extended`): alles Gemeinsame, Datenbank bis Updater. Kennt die anderen nicht.
- **Space** (`other/minecraft-cyberente-space`): Planeten, Autos, Missionen, `/worlds`. Nutzt Core und CyberEnte.
- **Resource-Pack, Java-Add-on, Bedrock-Add-on** (`other/…`): Die Mods sind optional, Java und Bedrock spielen über das
  Plugin zusammen.

Bild und Einzelheiten: [docs/architecture.md](docs/architecture.md). Jedes Submodul hat eine kurze `AGENTS.md`, die hierher
verweist und nur seine Besonderheiten nennt.

Antworten an den User auf Deutsch; Code, Kommentare und Logs auf Englisch.
