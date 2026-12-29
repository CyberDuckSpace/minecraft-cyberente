# Konzept: CyberEnte-Space

Status: **in Arbeit**. Auto, UFO, Mond, Mars (ADR-052), Hühner, Zufallsrezepte (ADR-053) und die erste Mission (ADR-054) sind im Submodul
`other/minecraft-cyberente-space` und nicht mehr in CyberEnte (ab 3.10.9).
Pfade relativ zu `src/main/java/de/datenente/cyberente/`.

## Entschieden (User, 2026-12-26, ADR-049)

- Eigenes Plugin CyberEnte-Space, das CyberEnte als Abhängigkeit und Bibliothek nutzt. Es läuft auf einem eigenen
  Server; dort laufen CyberEnte, Core und Space zusammen.
- CyberEnte behält die Grundlagen. Mond, Mars, UFO, Auto (umgezogen) und `/worlds` ziehen um und verhalten sich dort wie bisher.
- Welt-Gruppen mit getrennten Inventaren bleiben, die Items kommen in die Datenbank.
- Missionen laufen in der offenen Welt.

## Aufteilung (User, 2026-12-26)

„Zieht um“ heißt: auf dem Survival-Server gibt es die Funktion danach nicht mehr.

- **Umgezogen:** Hühnchen anbauen samt Belohnung, Zufallsrezepte, Flaggen (ADR-069).
- **Zieht um, noch offen:** Lucky-Block- und Test-Generator, Brot- und Cola-Rezepte.
- **Bleibt:** `/gm`, `/heal`, `/feed`, `/god` (User: egal, ADR-053), `/tp`, `/vanish`, `/invsee` samt Bearbeiten (ADR-051), Totenkopf, Drop-Kiste, Treppensitzen.
- **Items zwischen den Servern:** nein.

Annahmen, vom User nicht beantwortet:

- CyberEnte behält Weltlader und Inventar-Wechsel, falls auf Survival eigene Welten bleiben.
- Die Endertruhe bleibt für alle Welt-Gruppen gemeinsam wie heute.
- Der Weg für den Serverwechsel (Proxy oder `Player#transfer`) ist offen, nötig erst im letzten Schritt.

## Technik

- **Brücke (User, 2026-12-26):** Space erreicht Internes (Datenbank, Server-Interna, Bedrock) nur über CyberEnte.
- **Bibliothek:** die öffentlichen Klassen der CyberEnte-Jar, kein weiteres Modul. Space kompiliert gegen das
  GitHub-Release von CyberEnte.
- **Datenbank:** Vorschlag: eine eigene je Server (`database` in `mysql.json`). Mit einer gemeinsamen würde ein Server
  die Flaggen des anderen löschen, wenn die Welt gleich heißt, und Homes gleichen Namens überschreiben.
- **Schlüssel:** Items, Stationsmarke und Spielerwahl hängen am Namensraum `cyberente`. Umgezogener Code muss ihn fest
  behalten, sonst werden bestehende Items nicht erkannt und die Station entsteht ein zweites Mal.

Anschlüsse in CyberEnte, zu nutzen im `onEnable` von Space über `JavaPlugin.getPlugin(CyberEnte.class)`:

| Anschluss | So |
|---|---|
| Eigene Texte | `new Messages(<Klasse aus Space>, …)`, liest `storage/messages.json` aus der Space-Jar |
| Spieler mit Resource Pack | `getResourcePackPlayers()` |
| Welttypen | `getWorldTypes().register(…)`; für Welten aus der `bukkit.yml` braucht Space `load: STARTUP` |
| Hilfe-Themen, Befehlsliste | `getHelpTopics().add(…)`, `getHelp().addCommands(…)` |
| Abschaltbares | `WorldTypes#offerWhile`, `HelpTopics#showWhile`, `MenuButton#shown` |
| Eigene Tabellen | `getDatabases().openFor(plugin, Entity.class, …)`, Tabellennamen mit `space_` beginnen, im `onDisable` schließen (ADR-053) |
| Knöpfe im Schnellmenü | `getQuickMenu().addButton(…)`, eigene Menüs über `Menus` |

## Reihenfolge

1. ~~Entscheidungen klären, Anschlüsse öffnen.~~
2. ~~CyberEnte veröffentlichen, erst danach baut Space gegen die Anschlüsse.~~ (3.10.4)
3. ~~Inventare in die Datenbank (ADR-050).~~ (3.10.5)
4. Umzug: ~~Auto, Mond, Mars, UFO~~ (Space 0.1.1, CyberEnte 3.10.8), ~~Hühner, Zufallsrezepte~~ (Space 0.1.2, CyberEnte
   3.10.9), dann der Rest aus der Aufteilung, zuletzt `/worlds`.
   In CyberEnte erst entfernen, wenn Space es kann.
5. Missionen: ~~zuerst Erz sammeln auf dem Mond~~ (Space 0.1.3), dann Tiere retten und Gefangene befreien.
6. Weitere Schiffe und Planeten, je einer pro Schritt.
7. Serverwechsel per UFO.

## Missionen und Welten

Vom User gewählt (2026-12-27): alle Planeten, Schiffe und Missionen unten. Die Lobby ist die
Hauptstation, jeder Planet hat eine gebaute Landestation und ein eigenes Erz. Mit „(Vorschlag)“ Markiertes ist nicht bestätigt.

**Ablauf (Vorschlag):** Mission beim Missionsleiter annehmen, Ziel im Schiff wählen, landen, Auftrag erfüllen, abgeben, Belohnung.

| Welt | Besonderheit | Missionen |
|---|---|---|
| Mond (da) | wenig Schwerkraft | Mondkristalle, Mondkühe vor Meteoroiden zur Station führen, Datenspeicher aus der Sonde bergen (alle da) |
| Mars (da) | Schluchten | Marserz (da); Gefangene aus einem bewachten Lager befreien und wegbringen |
| Verdania | leuchtender Dschungel | Letzte Tiere einer Art vor Wilderern retten |
| Saturn | schwebende Eisringe | Verschüttete Forscher finden, bevor die Luft ausgeht |
| Aquaria | fast nur Wasser | Taucher retten, Riff aufbauen |
| Vulkanplanet | Lava und Asche | Seltenes Erz holen, Arbeiter aus der Mine retten |

Zuerst: Mondkühe, Gefangene, Erze, Sonde und zwei weitere (Vorschlag: Tiere auf Verdania, Forscher auf Saturn).

| Schiff | Plätze | Aufgabe |
|---|---|---|
| UFO (da) | 4 | Allrounder |
| Erkunder | 1 | sehr schnell |
| Rettungsschiff | 6 | Boxen für Tiere und Gefangene |
| Frachter | 2 | langsam, großer Laderaum für Erze |
| Kampfschiff | 2 | Laser gegen Gegner |

**Schritte (Vorschlag, je eine Version):**

1. ~~UFO, Raumanzug, Landestationen, Menüs, Mars auf Survival~~ (Space 0.2.4)
2. ~~Marserz, Mondkühe und Sonde~~ (Space 0.2.5)
3. Rettungsschiff und Gefangene auf dem Mars; Gerettete erscheinen in der Lobby (Vorschlag)
4. Verdania und Erkunder
5. Saturn und Frachter
6. Vulkanplanet und Kampfschiff
7. Aquaria

## Offen aus dem Plan bis 5.0.0

Der [Plan](../../archive/2026-12-29/notes/missions-ships-party.md) für Missionen, Raumschiffe, Shop, Party und Einstellungen ist gebaut und installiert. Was gilt, steht in der Doku der Plugins. Übrig sind:

- **Bedrock-Menüs** über das Pack gestalten (JSON-UI, erkannt am Titel): nur ein Versuch. Hält es über Geyser nicht auf allen Geräten, bleibt das Formular. Klappt es, bekommen alle mit dem Pack
  das neue Aussehen von selbst (User, 2026-12-29).
- **Whitelist über eine Webseite** verwalten (User, 2026-12-28): später, Daten und Schnittstelle sind darauf ausgelegt.
- **Mit echtem Client prüfen:** Reiter „CyberEnte-Server“ im Kreativinventar der Java-Mod; Fahrzeuge ohne `/build` abbauen, auch UFO und Raumschiffe und in den Schutzzonen auf Mond und Mars.
- **Bewusst nicht vereinheitlicht:** Fenster mit echten Items (Lager, Rucksack, Laderaum, `/invsee`), Datenbankklassen, Missions- und Shop-Dateien. Die Schalter von Core wirken erst nach einem
  Neustart, weil sonst Datenbank und Befehle im Lauf ab- und angemeldet werden müssten.
