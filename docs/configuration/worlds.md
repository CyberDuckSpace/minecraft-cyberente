# Orte und Welten

## `places.json`

`plugins/CyberEnte/places.json`: Hauptspawn und Warps dieses Servers. Geändert wird sie mit `/setspawn`, `/setwarp` und `/delwarp`, Änderungen von Hand gelten
nach einem Neustart.

```json
{
  "spawn": { "world": "space_station", "x": 0.5, "y": 101.0, "z": 0.5, "yaw": 0.0, "pitch": 0.0 },
  "warps": {
    "farm": { "place": { "world": "world", "x": 12.5, "y": 70.0, "z": -3.5, "yaw": 90.0, "pitch": 0.0 }, "icon": "minecraft:wheat" }
  }
}
```

- Ohne `spawn`, oder wenn seine Welt nicht geladen ist, gilt der Spawn der Hauptwelt oder der Space Station.
- `icon` darf fehlen. Ein Warp ohne `place` wird übersprungen.

## `worlds.json`

`plugins/CyberEnte-Core/worlds.json`: eigene Welten und Welt-Gruppen. Am einfachsten geht es mit
[`/worlds` und `/recipes` von Space](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/commands.md), von Hand gilt es nach einem Neustart.

```json
{
  "configVersion": 1,
  "worlds": {
    "moon": { "generator": "MOON", "environment": "NORMAL" },
    "chaos": { "environment": "NORMAL", "recipeSeed": 1234 }
  },
  "randomRecipes": ["chaos"],
  "worldGroups": {
    "moon": ["moon"],
    "chaos": ["chaos"],
    "lucky_block": ["lucky_islands"]
  },
  "modes": {
    "lucky_block": ["lucky_block"]
  }
}
```

- **`worlds`:** CyberEnte lädt diese Welten beim Start, auch ohne Space, aber nicht auf Folia (dort über die
  [`bukkit.yml`](#eigene-welten-in-der-bukkityml)). Ohne `generator` entsteht normales Gelände. Ist er unbekannt, zum Beispiel weil sein Plugin fehlt, wird
  die Welt nicht geladen (Fehler im Log).
- **`randomRecipes`:** Welten mit Zufallsrezepten, wirkt nur mit Space. Sie brauchen eine Gruppe ohne normale Welten, sonst lassen sich Items mitnehmen
  (Warnung im Log). `recipeSeed` an der Welt legt die Vertauschung fest, sonst gilt der Seed der Welt.
- **`worldGroups`:** Welten einer Gruppe teilen sich ein [Inventar](database.md#inventare-der-welt-gruppen), Welten ohne Gruppe gehören zu `default`.
  Creative-Welten brauchen eine **eigene** Gruppe, sonst lassen sich ihre Items mitnehmen. Welten der Gruppe `space` gelten als Weltraum.
- **`modes`:** Welt-Gruppen mit eigenem Geld und eigener Endertruhe, siehe [Spielmodi](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/modes.md).

## Eigene Welten in der `bukkit.yml`

Auf Folia der einzige Weg, auf Paper geht er auch. Am Ende der `bukkit.yml`:

```yaml
worlds:
  <name>:
    generator: CyberEnte-Space:MOON
```

`<name>` ist der Name der Welt. Die Generatoren kommen von Space und stehen in
[seiner Konfiguration](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/configuration.md).

**Achtung:** Bei einem unbekannten Generator bekommen neue Chunks dauerhaft normales Gelände (Fehler im Log). Welten von Space deshalb nie ohne Space starten.
