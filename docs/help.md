# ❓ Hilfe für Spieler

Im Spiel zeigt **`/cyberente help`** (kurz `/ce`) nur das, worauf du Zugriff hast: alle Befehle, die du benutzen darfst – ein Klick
auf einen Befehl schreibt ihn in den Chat, der Hover zeigt die Benutzung. OPs sehen dort auch
`/update`, `/update server`, `/cyberente restart` und `/cyberente features`. Ist eine Funktion ausgeschaltet, fehlen
ihre Befehle, Themen und Zeilen. Darunter stehen die
Themen dieser Seite zum Anklicken – Themen wie Schilder nur mit der passenden
Berechtigung. Die Themen heißen englisch wie die Befehle, die deutschen
Namen (z. B. `schilder`) gehen auch. Bedrock-Spieler (Geyser) bekommen die Hilfe als Formular:
Knöpfe für die Befehlsliste und jedes Thema, ohne Klicks im Chat. Die Texte nennen deshalb
Aktionen statt Java-Tasten (Schleichen statt Shift, „Rechtsklick bzw. Benutzen“). Die Übersicht aller Befehle mit Berechtigungen steht in
[commands.md](commands.md). Geld, Server wechseln und Updates stehen in der
[Hilfe von Core](https://github.com/keksgauner/minecraft-cyberente-core/blob/master/docs/help.md), Flaggen, Fahrzeuge und alles
Weitere in der [Hilfe von Space](https://github.com/keksgauner/minecraft-cyberente-space/blob/master/docs/help.md).

## 🪧 Farbige Schilder – `/cyberente help signs` (oder `schilder`)

- Beim Beschriften gehen `&`-Codes (`&c`, `&l`, `&#ff8800`) und Style-Tags wie `<red>` oder
  `<gradient:red:blue>`.
- `/sign <1-4> <text>` setzt eine ganze Zeile des angeschauten Schilds, ohne Breitenlimit.
- `/sign gradient <farbe1> <farbe2>` legt einen Verlauf über alle Zeilen, `/sign clear` entfernt die
  Formatierung (der Text bleibt).
- `/sign copy` und `/sign paste` übertragen Text samt Formatierung auf ein anderes Schild.
- Das Schild darf höchstens 5 Blöcke entfernt und nicht gewachst sein.

## 🪑 Auf Treppen sitzen – `/cyberente help sit` (oder `sitzen`)

- Stell ein Schild direkt neben eine Treppe (an eine der vier Seiten). Umgedrehte Treppen gehen nicht.
- Rechtsklick bzw. Benutzen auf die Treppe setzt dich hin, mit **Schleichen** stehst du wieder auf.

## 📦 DropChest – `/cyberente help dropchest`

- Schau eine Truhe an (bis 10 Blöcke entfernt) und wirf ein Item weg – es landet direkt in der Truhe.
- Was nicht mehr hineinpasst, fällt auf den Boden.

## 💀 Tod – `/cyberente help death` (oder `tod`)

- Wenn du stirbst, erscheint ein Spielerkopf mit deinen Items und deiner XP.
- Rechtsklick bzw. Benutzen öffnet ihn; er ist vor Abbau und Explosionen geschützt.
- Unter der Todesmeldung steht ein frecher Spruch, `/deathmessages` schaltet ihn für deine Tode ab.
- `/death` zeigt, wie oft du gestorben bist.

## 💬 Chat – `/cyberente help chat`

- Farben und Styles im Chat: `<red>`, `<bold>`, `<gradient:red:blue>`, `<rainbow>` …
- `@Name` pingt einen Spieler mit Sound. Auf Java sind Links anklickbar.

## 🧭 Teleportieren – `/cyberente help teleport` (oder `teleportieren`, `tpa`)

- `/spawn` bringt dich aus jeder Welt nach kurzem Countdown zum Spawn des Servers (nicht bewegen).
- `/warp` zeigt alle Warps, `/warp <name>` bringt dich direkt hin, auch mit Countdown.
- `/back` bringt dich zurück an den Ort vor deinem letzten Teleport, auch mit Countdown.
- Nach einem Tod bringt dich `/back` an den Ort, an dem du gestorben bist, auch mit Countdown.
- `/tpa <spieler>` fragt, ob du dich zu ihm teleportieren darfst, `/tpahere <spieler>`, ob er zu dir kommt. Ohne
  Namen wählst du den Spieler aus einer Liste.
- Wer gefragt wird, klickt **[Annehmen]** oder **[Ablehnen]** (Bedrock: Formular) bzw. schreibt `/tpaccept` oder
  `/tpdeny`. Die Anfrage gilt eine Minute.
- Nach dem Annehmen läuft ein kurzer Countdown: stehen bleiben – wer geht oder Schaden nimmt, bricht den Teleport ab.
- Du landest immer sicher neben dem anderen, fliegt er, auf dem Boden unter ihm. Gibt es keinen sicheren Platz, bleibst du, wo du bist.
- Beim Teleportieren und beim Reisen mit einem Raumschiff wird es kurz dunkel, bei Befehlen schon kurz vorher. Das schaltest du in
  `/settings` mit „Kurz blind beim Reisen“ ab.

## 👋 Freunde – `/cyberente help friends` (oder `friend`, `freunde`)

- `/friend` öffnet das Menü: wer online ist und auf welchem Server, Anfragen und neue Freunde.
- `/friend add <spieler>` schickt eine Anfrage, auch wenn der Spieler offline oder auf einem anderen Server ist. Mit
  `/friend cancel` ziehst du sie zurück.
- Beantworten: anklicken oder `/friend accept` und `/friend deny`. Offene Anfragen zeigt `/friend requests`, deine Freunde
  `/friend list`.
- `/friend jump <spieler>` bringt dich auf den Server eines Freundes. Direkt zum Spieler geht es dann mit `/tpa`.
- In `/settings` oder mit `/friend toggle` stellst du ein: Anfragen bekommen, nachspringen erlauben, Online-Status zeigen,
  Meldungen im Chat. Das gilt auf allen Servern.
- `/friend remove <spieler>` beendet eine Freundschaft.

## 🛡️ OP-Werkzeuge (nur OPs) – `/cyberente help staff` (oder `op`)

- `/tp <spieler>`, `/tp <spieler> <ziel>`, `/tp [spieler] <x> <y> <z> [welt]` – auch in andere Welten; mit `@p`, `~`
  oder `^` gilt der Vanilla-Befehl.
- `/setspawn` verschiebt den Spawn des Servers an deine Position, auch in eine andere Welt.
- `/setwarp <name> [item]` legt hier einen Warp an oder verschiebt ihn, das Item ist sein Symbol in Kisten-Menüs.
- `/npc create warp <name>` stellt eine Figur auf, die beim Klick zu diesem Warp führt.
  `/delwarp <name>` löscht ihn.
- `/heal` und `/feed` gehen für dich oder einen Spieler.
- `/god` (kein Schaden, kein Hunger) geht für dich oder einen Spieler und bleibt nach Rejoin und Neustart an, bis du es
  ausschaltest.
- `/vanish` macht dich für alle unsichtbar, die nicht selbst unsichtbar sind, auch in der Tab-Liste und ohne
  Join-Meldung. Unsichtbare sehen sich leuchtend, Truhen öffnen leise, Druckplatten und Mobs reagieren nicht. Es bleibt
  nach Rejoin und Neustart an, bis du es ausschaltest.
- `[God]` hinter einem Namen heißt unverwundbar, `[Vanish]` unsichtbar. Das Erste sieht nur das Team, das Zweite nur, wer selbst
  unsichtbar ist. Dafür muss `staffMarks` an sein.
