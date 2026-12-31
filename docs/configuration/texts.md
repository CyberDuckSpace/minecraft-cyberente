# Texte und Menü

## `messages.json`

Alle Texte, die Spieler sehen, je Plugin in seinem Ordner. In der von Core stehen Geld, Bank, Netzwerk, Updater, Inventare und was mehrere Plugins benutzen
(`common.*`).

```json
{
  "home.saved": "<green>Home <yellow>{0}</yellow> gespeichert.</green>",
  "home.usage": ["<red>Nutzung:</red> <green>/home \\<name></green>", "…"]
}
```

- Die Datei geht vor den mitgelieferten Texten. Fehlende Schlüssel schreibt das Plugin beim Start hinein, unbenutzte ignoriert es (Hinweis im Log).
- Werte sind MiniMessage, eine Liste ergibt mehrere Zeilen. Spitze Klammern als Text mit `\\<` schreiben.
- `{0}`, `{1}` … sind Platzhalter und werden nie als MiniMessage gelesen.
- `command.<name>.usage` ist reiner Text.
- Änderungen brauchen einen Neustart.

Die Hilfe-Themen (`/cyberente help <thema>`) sind nicht einstellbar, sie stehen in `help.json` in der Jar.

## `death-messages.json`

`plugins/CyberEnte/death-messages.json`: eigene Todesnachrichten. Eine Kategorie hier ersetzt die mitgelieferte. Änderungen brauchen einen Neustart.

```json
{
  "mode": "append",
  "messages": {
    "fall": ["{player} hat die Schwerkraft unterschätzt."],
    "mob": ["{player} hat gegen {killer} den Kürzeren gezogen."]
  }
}
```

- **`mode`** gilt für alle: `append` (Standard) zeigt den Spruch in Grau unter der Meldung von Minecraft, `replace` nur den Spruch.
- **Kategorien:** `fall`, `lava`, `fire`, `drown`, `explosion`, `mob`, `player`, `void`, `starve`, `suffocate`, `freeze`, `space` (Weltraum), `generic` (alles andere).
- **Platzhalter:** `{player}`, `{killer}` (Mob oder Spieler), `{world}`. MiniMessage-Farben sind erlaubt.

## Datapack `cyberente-menu`

CyberEnte schreibt beim Start ein kleines Datapack nach `<hauptwelt>/datapacks/cyberente-menu/`. Es bringt den Knopf „Menü öffnen“ für `/menu` in die Quick Actions:
auf Java mit der Quick-Actions-Taste (Optionen → Steuerung → Tastenbelegung), auf Bedrock mit `/geyser quickactions`.

- **Texte** kommen aus der `messages.json` (`menu.quick.*`). Ein neues oder geändertes Pack wirkt erst nach dem **nächsten Neustart** (Meldung im Log).
- **Abschalten:** `/datapack disable "file/cyberente-menu"`. Ist die Funktion [`menu`](cyberente.md#funktionen-schalten) aus, löscht CyberEnte das Pack.
