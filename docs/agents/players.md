# Was Spieler sehen

## Texte

- **Kurz:** höchstens zwei bis drei kurze Zeilen, kein Fließtext, kein Thema davor („Willkommen …“, nicht „Lobby » Willkommen …“). Einzelheiten in die Hilfe.
- **Tasten** als „**Taste** Wirkung · **Taste** Wirkung“. Namen nur in Überschriften und bei sprechenden NPCs.
- **Wörter:** Die Lobby-Welt heißt „Space Station“, Autos, Boote und alles Weitere „Fahrzeug“, die Bank in den Stationen „Upgrade-Bank“.
- **Im Code:** `storage/messages.json` (MiniMessage), `this.messages.send(spieler, "bereich.name", werte…)`. Spielereingaben nur als Platzhalter `{0}`.
- **Text inhaltlich ändern = neuer Schlüssel,** den alten löschen: Auf dem Server überschreibt die vorhandene `messages.json` die mitgelieferten Texte.
- **Hilfe:** neue Themen in `storage/help.json` **und** `docs/help.md` (bei Space dort nur eine Zeile), neue Befehle dort einer Gruppe zuordnen (`group`, `commands`).

## Menüs und Items

- Nur zeigen, was gerade geht: wenige Knöpfe, Seltenes eine Ebene tiefer.
- Welches Menü kommt, entscheidet nur die Einstellung des Spielers, nie der Spielmodus.
- Immer über `Menus` von Core ([Vertrag](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/menus.md)), auch wenn man sie im Chat liest.
- **Listen im Chat** über `messages/ChatList` von Core: Überschrift zwischen Linien, `›` vor Anklickbarem, ◀ ▶ zum Blättern, Aktionen als `[Knopf]` mit Hover.
- **Rezepte immer mit Bild** in `docs/recipes.md` von Space, nicht in der README: `python3 scripts/recipe_images.py`.

## Befehle

- Nur englisch, auch Kurzformen. Wichtiges bekommt einen eigenen Befehl, der Rest steht unter `/cyberente`. Missionen nur `/mission` und `/mis`, Spielmodi nur `/game …` (Verwaltung: `/game <modus> admin`), Geld nur `/coins`,
  Fahrzeuge `/vehicle`.
- Befehle von Minecraft ergänzen (`BrigadierCommands.extend`), nicht überschreiben; Ausnahmen `/tp`, `/help`, `/whitelist`.
- Über Paper-Brigadier in `registerCommands()`, bei festen Werten `TreeCommand`. `args[x]` zuerst einer benannten Variable zuweisen.
- Neue Befehle mit Doppelpunkt im Wort brauchen `Nodes.acceptOwnIds` (Core), sonst werden sie rot (`send-namespaced: false`).

## Funktionen

- **Neue Funktionen sind aus,** bis ein Admin sie einschaltet.
- **Java geht vor.** Auf Bedrock muss alles bedienbar bleiben, das Aussehen darf einfacher sein. Die Mods sind optional.
- **Bedrock** kann im Chat nicht klicken: dort Formular oder ausgeschriebener Befehl. Mehr in [pitfalls.md](pitfalls.md#bedrock-und-geyser).
