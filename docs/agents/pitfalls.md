# Stolperfallen

Pfade relativ zu `src/main/java/de/datenente/cyberente/`, wenn nicht anders angegeben.

## Bukkit und Paper

- **`setAI(false)`** nimmt Mobs jede Bewegung, auch Velocity und Schwerkraft. Für gesteuerte Entities `setAware(false)`.
- **Passagiere** stehen im ersten Tick nach dem Aufsteigen noch an der Spawn-Position: Höhen berechnen, nicht messen.
- **Inventare** mit `equals` vergleichen, nicht mit `==` (Wrapper-Objekte).
- **Schilder:** `SignChangeEvent` selbst auslösen, damit Schutz-Plugins greifen, danach einen **frischen** Block-State holen, sonst überschreibt `update()` den PDC.
- **Rechtsklick in die Luft** kommt schon abgebrochen an (`PlayerInteractEvent`): kein `ignoreCancelled`, sondern `useItemInHand()` prüfen.
- **Weltordner** liegen unter `<hauptwelt>/dimensions/<namespace>/<schlüssel>/`, ohne eigene `level.dat`. Pfade immer über die API holen
  (`World#getWorldPath`, `Server#getLevelDirectory`).
- **`settings.restart-script`:** dafür gibt es keine API, `RestartMode.restartScript` liest `spigot.yml` selbst. `Bukkit.restart()` stoppt ohne Skript.

## Java, Bibliotheken und Tests

- **`List.copyOf(…).indexOf(null)`** und **`List.of(…).contains(null)`** werfen eine NPE: `stream().anyMatch(Objects::isNull)` nehmen.
- **Hibernate aus Core** findet Entities nur mit dem Classloader des Plugins (`HibernateConnection`, ADR-024). Das gilt für jede Bibliothek aus Core, die
  Klassen per Name lädt.
- **Record-Komponenten** dürfen nicht `notify` oder `wait` heißen, das kollidiert mit `Object`.
- **Servertests und Speicher:** Jeder Testserver braucht 3 bis 5 GB, die Dev-VM hat 32 GB. Laufen mehrere Agenten, startet jeder höchstens einen Server, und
  `serverTestShards` läuft nur allein. Sonst beendet Linux wahllos Prozesse, auch die Sitzung (2027-01-01).
- **Testdatenbanken** mit `docker rm -fv` entfernen. Ohne `v` bleibt je Lauf ein Volume mit rund 170 MB liegen, und die Platte der Dev-VM läuft voll.
- **Kaputte JSON-Configs** sichert `JsonDocument` als `*.broken-<zeit>`, bevor es Standardwerte speichert.
- **`MessagesTest`** hält Literale wie `"a.b"` für Nachrichtenschlüssel, außer Dateinamen auf `.json`, `.yml` u. ä. URLs mit `https://` beginnen, Config-Pfade
  zusammensetzen (`JAVA + "enabled"`).

## Bedrock und Geyser

- **Kein Klick in die Luft:** Rechtsklick kommt nur bei Items mit eigener Benutzung (Essen, Werfen), der Linksklick als `LEFT_CLICK_AIR`.
- **Kein Klick und kein Hover im Chat:** Anleitungen als Dialog (`menu/HelpMenu`), Texte ohne Java-Tasten (Schleichen statt Shift).
- **Dialoge:** Ohne Eingaben werden Knöpfe echte Knöpfe. Eingaben nur mit einem Knopf (Typ *notice*, Schließen löst ihn auch aus), sonst wird ein
  Auswahlfeld „Aktion“ daraus.
- **Touch und Controller** haben keine Totzone, `Player#getCurrentInput()` taugt nicht zum Lenken: Bedrock-Fahrer lenken über die Blickrichtung.
- **Ping:** `Player#getPing()` misst nur Geyser → Server, den echten liefert `BedrockPlayers#ping` (0 = unbekannt).
- **Rüstungsständer:** Bedrock setzt nur den ersten Render-Controller auf den Kopf. Modelle mit mehreren stecken im Boden, darum sind die Lichter im Pack aus.
- **Geyser 2.13.0** ist für Minecraft 26.4: Auf 26.3 braucht es ein aktuelles ViaVersion. Seit 2.12.2 ist NetherNet statt RakNet der Standard.

## Updater und Downloads

- **Update-Ordner:** Paper tauscht nur eine Jar, die in `plugins/update/` **genauso heißt** wie in `plugins/`. Der Updater nimmt den Namen der laufenden Jar.
- **Modrinth:** Geyser gibt es dort nur als `beta`, Floodgate für Paper gar nicht, GeyserMC hat keine GitHub-Releases: Beide stehen in `updater.json` nur als
  Hinweis. BlueMap hat je Loader eine Datei, Standard ist nur `paper`.
- **Versionen fremder Plugins** sind kein SemVer (`5.31-paper`, `5.9+build.3904`): `Version.parseLoose` vergleicht nur Zahlen und Build-Nummer.
- **Fill v3** (PaperMC): `builds/latest` ignoriert `?channel=` und liefert auch ALPHA, den Kanal selbst filtern. Folia hat nicht für jede Version stabile
  Builds. Der User-Agent braucht einen Kontakt-Link.
- **`runServer` und `runFolia`** starten die Jar aus dem Gradle-Cache: `/update server install` dort nicht ausführen.
