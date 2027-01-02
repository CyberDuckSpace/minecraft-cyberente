# Warps für andere Plugins

Feste Warps stehen in `/warp`, im `/menu` und bei `/npc create warp`, kein Befehl ändert oder löscht sie. Aus jedem Thread:

```java
Warps warps = JavaPlugin.getPlugin(CyberEnte.class).getServices().getWarps();
WarpGroup moon = new WarpGroup("moon", Component.text("Mond"), Material.END_STONE);

warps.add(new FixedWarp("moon_station", Component.text("Mondstation"), Material.END_STONE, () -> place()).in(moon));
```

- **Ort:** wird oft gefragt und muss sofort antworten. Leer heißt, den Warp gibt es gerade nicht.
- **Gruppe:** ein Knopf im Menü, dahinter ihre Warps. Dieselbe `id` ist dieselbe Gruppe, auch aus verschiedenen Plugins. Mit nur einem Warp steht er direkt im Menü.
- **Nur für manche:** `.onlyFor(player -> …)`. Für alle anderen gibt es den Warp nicht, weder im Menü noch mit Namen. Figuren aus `/npc create warp` führen trotzdem hin.
- **Namen** wie bei `/setwarp`. `/warp <name>` und die Vorschläge kennen alle, egal in welcher Gruppe.
