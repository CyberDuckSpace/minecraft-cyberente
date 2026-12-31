# CyberEnte – Hinweise für KI-Agenten

Gilt für dieses Repo und alle Submodule (`other/*`). Antworten an den User auf Deutsch; Code, Kommentare und Logs auf Englisch.

| Wann | Lesen |
|---|---|
| **immer** | [rules.md](docs/agents/rules.md) – Fragen, Freigaben, Geheimnisse, Git, Versionen |
| Code oder Configs ändern | [conventions.md](docs/agents/conventions.md), [pitfalls.md](docs/agents/pitfalls.md) |
| Texte, Menüs, Befehle, Items | [players.md](docs/agents/players.md) |
| Doku, READMEs, Aufräumen | [docs.md](docs/agents/docs.md) |
| Live-Server, Backups, Updates | [servers.md](docs/agents/servers.md) |
| „Was kommt als Nächstes?“ | [next-steps.md](docs/next-steps.md) |

Bei Bedarf: [Architektur](docs/architecture.md), [Folia](docs/folia.md), [Entscheidungen](docs/decisions.md), [Archiv](archive/README.md).

## Wie alles zusammenhängt

- **CyberEnte** (dieses Repo): Basis-Befehle.
- **Core** (`other/minecraft-cyberente-core`): alles Gemeinsame, Datenbank bis Updater. Nur Core installiert man selbst, es lädt die anderen.
- **Space** (`other/minecraft-cyberente-space`): Planeten, Fahrzeuge, Missionen, `/worlds`. Nutzt Core und CyberEnte.
- **Resource-Pack, Java-Addon, Bedrock-Addon** (`other/…`): Die Mods sind optional, Java und Bedrock spielen über das Plugin zusammen.

Jedes Submodul hat eine kurze `AGENTS.md`, die nur seine Besonderheiten nennt.
