# `config.json` von Core

`plugins/CyberEnte-Core/config.json`. Änderungen gelten nach einem Neustart.

| Schlüssel | Standard | Wirkung |
|---|---|---|
| `restart.mode` | `stop` | Wie `/cyberente restart` und der automatische Neustart den Server beenden, siehe unten |
| `restart.countdownSeconds` | `30` | Countdown von `/cyberente restart` ohne Zahl, 1–3600 |
| `money` | an | [Geld](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/money.md#einstellungen), Abschnitt mit `enabled` |
| `network` | aus | [Server verbinden](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/network.md#einstellungen), Abschnitt mit `enabled`. In `network.server` steht alles zu diesem Server |
| `whitelist` | aus | [Whitelist für alle Server](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/whitelist.md), Abschnitt mit `enabled` |
| `party` | `false` | [Party](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/party.md) |
| `names` | `false` | [Namen](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/names.md) |
| `npc` | `false` | [NPCs](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/npc.md) |
| `coins` | `false` | [Geld als Item](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/money.md#geld-als-item) |
| `bedrockForms` | `false` | [Dunkle Formulare auf Bedrock](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/bedrock.md) |

`whitelist`, `party`, `names`, `npc`, `coins` und `bedrock_forms` gehen auch mit `/core features enable|disable <funktion>`. Nur `bedrock_forms` wirkt sofort.

**`restart.mode`:**

- `stop`: immer stoppen, das Panel startet den Server neu. Gilt auch bei unbekannten Werten.
- `auto`: Neustart über das Skript aus `settings.restart-script` in der `spigot.yml`, wenn es die Datei gibt, sonst stoppen.
- `restart`: immer `Bukkit.restart()`; ohne Skript stoppt der Server.

**`network.server.id` nie ändern:** Unter dieser ID liegen die Daten des Servers. War die Datei kaputt, erzeugt Core eine neue; die alte dann aus der Kopie
`config.json.broken-<zeit>` zurückholen.
