# ❓ Hilfe für Spieler

Im Spiel öffnet **`/cyberente help`** (kurz `/ce`) ein Menü mit allem, worauf du Zugriff hast, mit Suche: Gruppen, darin die
Anleitungen dieser Seite und hinter „Alle Befehle“ die Befehle. Ein Klick auf einen Befehl zeigt im Chat, wie man ihn tippt. Wer lieber im Chat liest,
stellt das in `/settings` ein (Bereich „Hilfe“). Ist eine Funktion ausgeschaltet, fehlen ihre Befehle, Themen und Zeilen.
Die Themen heißen englisch wie die Befehle, die deutschen Namen (z. B. `schilder`) gehen auch. Die Texte gelten für Java und Bedrock und nennen
Aktionen statt Java-Tasten (Schleichen statt Shift). Die Übersicht aller Befehle mit Berechtigungen steht in
[commands.md](commands.md). Geld, Server wechseln und Updates stehen in der
[Hilfe von Core](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/help.md), Flaggen, Fahrzeuge und alles
Weitere in der [Hilfe von Space](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/help.md).


## 🪧 Farbige Schilder – `/cyberente help signs` (oder `schilder`)

**Die wichtigsten Befehle**

- Sieh das Schild dabei an, bis 5 Blöcke weit.
- `/sign <1-4> <text>`: eine Zeile schreiben, so lang du willst
- `/sign gradient <farbe1> <farbe2>`: Verlauf über alle Zeilen
- `/sign copy` und `/sign paste`: Schild übertragen
- `/sign clear`: Farben weg, der Text bleibt

**Beim Beschriften**

- Codes wie `&c`, `&l` und `&#ff8800` gehen direkt im Schild.
- Tags wie `<red>` auch.
- Gewachste Schilder kannst du nicht ändern.

## 🪑 Auf Treppen sitzen – `/cyberente help sit` (oder `sitzen`)

**So geht es**

- Stell ein Schild direkt neben eine Treppe.
- Rechtsklick (Benutzen) auf die Treppe: hinsetzen
- **Schleichen**: aufstehen
- Umgedrehte Treppen gehen nicht.

## 📦 In Truhen werfen – `/cyberente help dropchest`

**So geht es**

- Sieh eine Truhe an, bis 10 Blöcke weit, und wirf ein Item weg.
- Es landet in der Truhe. Was nicht hineinpasst, fällt auf den Boden.

## 💀 Tod – `/cyberente help death` (oder `tod`)

**Deine Sachen**

- Wo du stirbst, steht ein Spielerkopf mit deinen Items und deiner XP.
- Abbauen gibt dir alles so zurück, wie du es hattest: jedes Item am alten Platz, Rüstung angezogen.
- Was du schon wieder trägst, bleibt. Was dann keinen Platz hat, liegt neben dir.
- Rechtsklick (Benutzen) öffnet ihn nur.
- 30 Minuten lang darfst nur du ihn abbauen, danach jeder. Deine Party darf es auch, wenn du das in `/settings` einschaltest.

**Befehle**

- `/death`: wie oft du gestorben bist
- `/deathmessages`: den frechen Spruch unter deiner Todesmeldung an- oder ausschalten

## 💬 Chat – `/cyberente help chat`

**Farben**

- `<red>`, `<bold>`, `<gradient:red:blue>` oder `<rainbow>` vor den Text schreiben.

**Jemanden rufen**

- `@Name` gibt dem Spieler einen Ton.
- Links kannst du auf Java anklicken.

## 🧭 Teleportieren – `/cyberente help teleport` (oder `teleportieren`, `tpa`)

**Die wichtigsten Befehle**

- `/spawn`: zum Spawn des Servers
- `/home list`: deine Homes, anlegen und löschen. Direkt hin: `/home <name>`
- `/warp`: alle Warps. Direkt hin: `/warp <name>`
- `/back`: dahin, wo du vor dem letzten Teleport warst
- `/back` nach einem Tod: dahin, wo du gestorben bist

**Zu anderen Spielern**

- `/tpa <spieler>`: fragt, ob du zu ihm darfst
- `/tpahere <spieler>`: fragt, ob er zu dir kommt
- `/tpaccept` oder `/tpdeny`: antworten, eine Minute lang. Oder den Knopf anklicken.
- Ohne Namen wählst du aus einer Liste.

**Gut zu wissen**

- Vor dem Teleport läuft ein kurzer Countdown: stehen bleiben und keinen Schaden nehmen.
- Du landest immer sicher auf dem Boden neben dem anderen.
- Dabei wird es kurz dunkel. Abschalten: `/settings`, **Kurz blind beim Reisen**

## 👋 Freunde – `/cyberente help friends` (oder `friend`, `freunde`)

**Die wichtigsten Befehle**

- `/friend` öffnet das Menü: wer ist online und wo
- `/friend add <spieler>`: Anfrage schicken, auch wenn er offline ist
- `/friend accept` oder `/friend deny`: antworten
- `/friend jump <spieler>`: auf seinen Server wechseln

**Verwalten**

- `/friend requests`: offene Anfragen
- `/friend cancel`: deine Anfrage zurückziehen
- `/friend remove <spieler>`: Freundschaft beenden

**Einstellen**

- `/friend toggle` oder `/settings`
- Anfragen, Nachspringen, Online-Status und Meldungen im Chat.
- Gilt auf allen Servern.

## 🛡️ OP-Werkzeuge (nur OPs) – `/cyberente help staff` (oder `op`)

**Teleportieren**

- `/tp <spieler>` oder `/tp <spieler> <ziel>`
- `/tp [spieler] <x> <y> <z> [welt]`: auch in andere Welten. Mit `@p`, `~` oder `^` gilt der Befehl von Minecraft.
- `/tpo <spieler>`: sofort hin, ohne Anfrage
- `/tphere <spieler|all>`: sofort zu dir. Mit Anfrage: `/tpahere all`

**Modi**

- `/vanish`: unsichtbar, auch in der Spielerliste und beim Beitritt. Truhen öffnen leise, Mobs und Druckplatten merken nichts.
- Nur wer selbst unsichtbar ist, sieht dich (leuchtend).
- `/god [spieler]`: kein Schaden, kein Hunger
- Was an ist, bleibt nach Neustart und Beitritt an.
- Solange du unsichtbar bist, steht oben eine rote Leiste.
- **[God]** hinter einem Namen sieht nur das Team, **[Vanish]** nur, wer selbst unsichtbar ist.

**Spieler**

- `/heal [spieler]` und `/feed [spieler]`
- `/player <spieler>`: Inventar ansehen und ändern, auch offline
- `/player <spieler> ender`: Endertruhe
- `/player <spieler> log`: alle Änderungen
- `/player <spieler> clear`: Inventar, Endertruhe und XP leeren. Mit `/player all clear` bei allen. Erst nach `confirm`, dann für immer.

**Spawn und Warps**

- `/setspawn`: Spawn des Servers hierher
- `/setwarp <name> [item]`: Warp anlegen oder verschieben. Das Item ist sein Bild im Menü.
- `/delwarp <name>`: löschen
- `/npc create warp <name>`: eine Figur, die dorthin führt

Die Zeichen `[God]` und `[Vanish]` gibt es nur mit `staffMarks`.
