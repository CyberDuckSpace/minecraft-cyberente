# Kurz blind beim Reisen

Bei jedem Weltwechsel wird es dunkel, als Übergang: mit einem Befehl, mit UFO und Raumschiff, durch ein Portal und nach dem Tod. Innerhalb einer
Welt gilt es für Teleports aller Plugins und für `/tp` ab 32 Blöcken. Enderperlen und das Aussteigen aus einem Fahrzeug zählen nicht.

- **Davor:** Bei allen Befehlen von CyberEnte wird es etwa eine halbe Sekunde vor dem Teleport dunkel. Kommt gleich der nächste Befehl, zählt nur
  der letzte. Wer dabei stirbt, geht oder in ein Fahrzeug steigt, bleibt da.
- **Danach:** etwa eineinhalb Sekunden ab der Ankunft. Der Effekt endet von selbst, auch wenn jemand dabei den Server verlässt.
- **Folia** meldet Weltwechsel nicht, dort gilt es nur für die Befehle von CyberEnte.

Anfangs an. Abschalten für alle mit `/cyberente features disable blindness` (Permission `cyberente.features`) oder `"blindness": false`
in `plugins/CyberEnte/config.json`. Jeder Spieler kann es für sich in `/settings` abschalten, das gilt auf diesem Server,
mit `settings` in einer Gruppe von `network.server.sync` auf allen Servern der Gruppe.
Stand in der `config.json` von Core noch `false`, bleibt es aus, bis man es einmal einschaltet.

## Für andere Plugins

`TravelFade` macht dunkel und führt danach die Reise auf dem Thread des Spielers aus. Will er das nicht oder ist der Weg kurz, geht es sofort los:

```java
services.getTravelFade().depart(player, target, () -> player.teleportAsync(target)); // true, wenn er angekommen ist
```
