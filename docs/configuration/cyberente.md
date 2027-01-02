# `config.json` von CyberEnte

`plugins/CyberEnte/config.json`: jede Funktion an oder aus, dazu Grenzen und Zeiten.

## Funktionen schalten

- **Im Spiel:** `/cyberente features` (Fenster) oder `/cyberente features enable|disable <funktion>`. Gilt sofort und wird gespeichert, nur `friends`
  braucht einen Neustart. Im Befehl heißen die Namen wie bei Minecraft (`day_night` für `dayNight`), der Name aus der Datei geht auch.
- **In der Datei:** Eine Funktion ohne Werte ist ein Schalter oben (`"chat": true`), eine mit Werten ein Abschnitt mit `enabled`. Gilt nach einem Neustart.
- Befehle, Hilfe-Themen und Menüknöpfe verschwinden mit ihrer Funktion. Nicht schaltbar sind Hilfe, Updater, Neustart und die Inventare der Welt-Gruppen.

**Anfangs aus** sind `warps`, `backTeleport`, `backDeath`, `friends`, `staffMarks` und `cheatBlock`, alles andere ist an.

| Funktion | Ausgeschaltet heißt |
|---|---|
| **Chat** | |
| `chat` | Chat wie in Minecraft: keine Farben, Pings und Links |
| `clearChat` | `/clearchat` fehlt |
| `chatImage` (`chatImage.enabled`) | `/chatimage` fehlt |
| `joinLeave` | Beitritt und Verlassen melden sich wie in Minecraft |
| `welcome` | Die Zeile „CyberEnte“ und der Hinweis auf Mod oder Bedrock-Addon beim Beitritt fehlen |
| `tabList` | Die Spielerliste ist wie in Minecraft. Ausschalten, wenn ein anderes Plugin sie gestaltet |
| **Reisen** | |
| `homes` (`homes.enabled`) | `/home` fehlt, gespeicherte Homes bleiben |
| `spawn` (`spawn.enabled`) | `/spawn` und `/setspawn` fehlen, laufende Countdowns enden |
| `warps` | `/warp`, `/setwarp` und `/delwarp` fehlen, laufende Countdowns enden. Gesetzte Warps bleiben gespeichert |
| `backTeleport` (`back.afterTeleport`) | `/back` führt nicht an den Ort vor dem letzten Teleport, laufende Countdowns enden |
| `backDeath` (`back.afterDeath`) | `/back` führt nicht an den Ort des Todes, laufende Countdowns enden. Sind beide aus, fehlt der Befehl |
| `tpa` (`tpa.enabled`) | `/tpa`, `/tpahere`, `/tpaccept` und `/tpdeny` fehlen, offene Anfragen verfallen |
| `blindness` | Beim Reisen wird es nicht [kurz dunkel](../travel.md) |
| **Spieler** | |
| `friends` | `/friend` und die [Freunde](../friends.md) fehlen, gespeicherte bleiben |
| `menu` | `/menu` und Menü-Item gehen nicht, die [Quick Actions](texts.md#datapack-cyberente-menu) verschwinden nach dem nächsten Neustart |
| `afk` (`afk.enabled`) | `/afk` fehlt, niemand ist mehr AFK |
| `stats` (`stats.enabled`) | `/playtime`, `/death`, `/seen` und `/info` fehlen, gezählt wird weiter |
| `ping`, `trash` | `/ping` oder `/trash` fehlt |
| **Welt** | |
| `signs` (`signs.enabled`) | `/sign` fehlt, neue Schilder bleiben ohne Farben. Farbige bleiben farbig |
| `sit` | Sitzende stehen auf, Treppen sind nur Treppen |
| `dropChest` (`dropChest.enabled`) | Auf Kisten geworfene Items fallen auf den Boden |
| `replant` | Rechtsklick auf reife Pflanzen tut nichts |
| `dayNight` | Die Leiste mit der Tageszeit fehlt |
| **Tod** | |
| `deathSkull` (`death.skull`) | Items und XP fallen wie in Minecraft. Vorhandene Köpfe lassen sich weiter öffnen und abbauen |
| `deathLocation` (`death.location`) | Der Ort des Todes wird nicht angezeigt |
| `deathMessages` (`death.messages`) | Kein [Spruch](texts.md#death-messagesjson) unter der Todesmeldung, `/deathmessages` fehlt |
| **Team** | |
| `gameMode` | `/gm` fehlt |
| `teleport` | `/tp` ist der Befehl von Minecraft, `/tpo` und `/tphere` fehlen |
| `heal` | `/heal` und `/feed` fehlen |
| `god` | `/god` fehlt, niemand ist mehr unverwundbar. Beim Einschalten sind es dieselben Spieler wieder |
| `vanish` (`vanish.enabled`) | `/vanish` fehlt, alle sind sichtbar. Beim Einschalten sind dieselben Spieler wieder unsichtbar (mit Hinweis) |
| `staffMarks` | Keine Zeichen am Namen. **An:** Wer `/god` oder `/vanish` benutzen darf, sieht `[God]` hinter Unverwundbaren; wer selbst unsichtbar ist, sieht `[Vanish]` hinter Unsichtbaren |
| `player` | `/player` fehlt, offene Fenster bleiben bis zum Schließen |
| `cheatBlock` | Nichts wird gesperrt. **An:** verhindert für alle, auch OPs, jeden Spielmodus außer Survival, Änderungen an Gamerules und Teleports per Befehl. Verträgt sich nicht mit Creative-Welten und `/gm` |

## Kopf nach dem Tod

| Frage | Regel |
|---|---|
| Wer darf ihn abbauen? | 30 Minuten nur der Besitzer, danach jeder. Seine Party nur, wenn er das in `/settings` einschaltet (Standard aus). Andere lesen, wie lange es noch dauert |
| Was bekommt der Besitzer? | Jedes Item am alten Platz, Rüstung angezogen, dazu die XP |
| Und alle anderen? | Dieselben Items auf freien Plätzen, nichts wird angezogen |
| Der Platz ist schon belegt? | Was man gerade trägt, bleibt. Das alte Item kommt auf einen freien Platz, sonst auf den Boden daneben |
| Was kommt nicht zurück? | Alles, was beim Tod nicht gefallen ist: Fluch des Verschwindens, Items, die ein Plugin behält |
| Rechtsklick? | Öffnet ihn sofort für jeden. Solange jemand hineinsieht, kann ihn niemand abbauen |
| Geschützte Gebiete? | Abbauen geht auch dort. Im Abenteuermodus und im `spawn-protection` reicht ein Schlag |
| Alte Köpfe (ohne Besitzer in der Datei)? | Jeder darf sie abbauen, die Items kommen auf freie Plätze |

Explosionen, Kolben, Wasser und Lava zerstören ihn nicht.

## Werte

Änderungen brauchen einen Neustart.

| Schlüssel | Standard | Bereich | Bedeutung |
|---|---|---|---|
| `homes.max` | `3` | 1–100 | Homes pro Spieler |
| `afk.timeoutSeconds` | `300` | 30–86400 | Sekunden ohne Bewegung, bis ein Spieler AFK ist |
| `chatImage.cooldownSeconds` | `30` | 0–3600 | Wartezeit zwischen zwei Bildern eines Spielers; `cyberente.chatimage.bypasscooldown` umgeht sie |
| `chatImage.maxWidth`, `chatImage.maxHeight` | `60`, `40` | 1–120, 1–80 | größtes Bild im Chat (Zeichen × Zeilen) |
| `signs.range` | `5` | 1–16 | Reichweite von `/sign` in Blöcken |
| `dropChest.range` | `10` | 1–32 | So weit darf die Kiste beim Hineinwerfen entfernt sein (Blöcke) |
| `stats.topLimit` | `10` | 1–50 | Einträge der Bestenlisten (`/playtime top`, `/death top`) |
| `tpa.timeoutSeconds` | `60` | 10–600 | So lange gilt eine Anfrage mit `/tpa` oder `/tpahere` |
| `tpa.cooldownSeconds` | `10` | 0–600 | Wartezeit zwischen zwei Anfragen eines Spielers |
| `tpa.warmupSeconds` | `3` | 0–30 | Countdown nach dem Annehmen, `0` = sofort. Ein Schritt auf einen anderen Block oder Schaden bricht ab |
| `spawn.warmupSeconds` | `3` | 0–30 | Dasselbe für `/spawn`, `/warp` und `/back`; mit `cyberente.spawn.nowarmup` immer sofort |
| `vanish.itemPickup` | `false` | – | Unsichtbare heben Items auf |
| `vanish.silentContainers` | `true` | – | Unsichtbare öffnen Truhen, Fässer, Shulker- und Endertruhen ohne Deckel und Geräusch |
| `vanish.glow` | `true` | – | Unsichtbare sehen andere Unsichtbare leuchtend |

**Leise Kisten:** Unsichtbare arbeiten in einer Kopie, die jeden Tick mit der Kiste abgeglichen wird. Ändern beide denselben Platz, wird die Änderung des
Unsichtbaren notfalls zurückgenommen. Abgeschlossene Kisten und solche mit noch nicht erzeugtem Loot öffnen normal, und in die Kopie einer Shulkerkiste
passen keine Shulkerkisten.
