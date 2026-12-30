# Freunde

Freunde gelten je Server: Jeder Server hat seine eigenen, außer er teilt die Datenart `friends` mit anderen in einer Gruppe von `sync`
(`config.json` von Core, ADR-074). Gespeichert wird in der gemeinsamen Datenbank (`network.database`, leer = die eigene), in den Tabellen
`friend_…` mit der Spalte `scope` (ID des Servers oder `group:<name>`). Ohne Verbindung zu anderen Servern geht alles auf dem einen Server.

Kommt der Server mit `friends` in eine andere Gruppe, kopiert Core Spieler und Freundschaften, die der Gruppe fehlen; was sie schon hat,
bleibt. Die Tabellen von vorher heißen nach dem Umstieg `old_friend_…` und werden nicht übernommen, alle starten ohne Freunde.

Anfangs aus. Einschalten mit `/cyberente features enable friends` (Permission `cyberente.features`) oder `"friends": true` unter `features` in
`plugins/CyberEnte/config.json`, auf jedem Server, dann neu starten. Solange es aus ist, gibt es keine Befehle und keine Tabellen.

## Befehle

Permission für alles: `cyberente.friends` (Standard: jeder).

| Befehl | Wirkung |
|---|---|
| `/friend` (`/friends`) | Menü |
| `/friend add <spieler>` | schickt eine Anfrage, auch an Spieler, die offline oder auf einem anderen Server sind. Hat der andere schon gefragt, seid ihr gleich Freunde |
| `/friend accept [spieler]`, `deny [spieler]` | nimmt an oder lehnt ab, ohne Namen die neueste Anfrage |
| `/friend cancel <spieler>` | zieht die eigene Anfrage zurück |
| `/friend remove <spieler>` | beendet die Freundschaft, der andere bekommt keine Meldung |
| `/friend list` | dasselbe wie `/friend`: Freunde mit Server, wer online ist zuerst |
| `/friend requests` | Menü: offene Anfragen in beide Richtungen |
| `/friend jump <spieler>` | wechselt auf den Server des Freundes, auch ohne `cyberente.server`. Zum Spieler selbst geht es mit `/tpa` |
| `/friend toggle [<einstellung>]` | schaltet eine Einstellung um, ohne Namen kommt `/settings` |

Jeder stellt für sich ein, in `/settings` oder mit `toggle`. Es gilt auf allen Servern mit denselben Freunden, anfangs ist alles an.

| Einstellung | Bedeutung, wenn sie an ist |
|---|---|
| `requests` | andere können Anfragen schicken |
| `jump` | Freunde können auf den Server nachspringen |
| `online` | Freunde sehen, ob und wo man online ist |
| `notify` | Meldungen im Chat: Freund online oder offline, neue Anfrage, Anfrage angenommen |

## Regeln

- Höchstens 100 Freunde und 30 eigene offene Anfragen. Eine Anfrage verfällt nach 30 Tagen. Nach einem Nein kann man erst nach einem
  Tag wieder fragen, nach dem Zurückziehen nach einer Minute.
- Anfragen, die kamen, während man weg war, stehen beim nächsten Betreten im Chat.
- **Online und offline:** Wer den Server wechselt oder nach höchstens 20 Sekunden wiederkommt, löst keine Meldung aus. „Offline“ kommt
  deshalb 20 Sekunden später. Stoppt der ganze Server, gibt es keine Meldung.
- **Unsichtbar (`/vanish`):** zählt überall als offline und sieht genauso aus wie wirklich offline oder ein verborgener Online-Status. Ein- und
  Ausschalten bleibt still. Wer unsichtbar selbst eine Anfrage schickt oder annimmt, verrät sich damit: Der andere bekommt sie sofort.
- Spieler anderer Server sieht man nur, wenn diese ihre Spieler melden (`playerList`). Online heißt online auf einem Server mit
  denselben Freunden.
- **Datenbank weg:** Nichts geht verloren, aber bis sie wieder da ist, antwortet `/friend` nur mit einem Hinweis.

## Für andere Plugins

`CyberEnteServices#getFriends` ist leer, solange die Funktion aus ist. Aus jedem Thread:

```java
friends.areFriends(one.getUniqueId(), other.getUniqueId()); // aus dem Speicher
List<Person> all = friends.of(player.getUniqueId());        // nach Namen, auch wer offline ist
friends.addListener(new FriendListener() { … });            // added, removed: auf jedem Server
```

Die Meldungen kommen auf dem globalen Thread, nur für Freunde dieses Servers oder seiner Gruppe. Was passiert, während ein Server aus ist, meldet er nicht nach. Wer anzeigt, ob ein Freund
online ist, muss selbst auf unsichtbare Spieler achten (`core.getNetwork().isHidden(player)`).
