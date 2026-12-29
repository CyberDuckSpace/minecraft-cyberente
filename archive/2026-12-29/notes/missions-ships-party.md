# Missionen, Raumschiffe, Shop, Party und Einstellungen

Status: **umgesetzt und installiert** (Stand 2026-12-29), vorher „in Arbeit“ (User, 2026-12-27). Offenes: [space.md](../../../docs/concepts/space.md#offen-aus-dem-plan-bis-500). Was entschieden ist, steht ohne Zusatz da. Zahlen und Namen mit „(Vorschlag)“ sind Annahmen.

## Überblick

| Teil | Wo | Kurz |
|---|---|---|
| Einstellungen | Core, CyberEnte | `/settings` wählt, wie alle Menüs aussehen: Formular, Inventar oder Chat |
| Missionen | Space | Typen mit Level, freischalten, eigener Leiter je Planet, Tagesauftrag |
| Raumschiffe | Space, Pack | Erkunder, Rettungsschiff, Frachter, Kampfschiff |
| Shop | Space, Pack | `/shop` und NPC: Schiffe und Sachen für Missionen |
| Spawn, Warps, Lobby | CyberEnte, Space | Ein Hauptspawn, `/warp` zu den wichtigen Orten, Lobby statt Hauptwelt auf dem Space-Server |
| Party | Core, danach Space | Gemeinsam den Server wechseln und dieselbe Mission machen |

Danach: Wachen an den Basen, Flugzeuge, Verdania mit eigenem Leiter und ganz am Ende Rennstrecken.

## Einstellungen und Menüs

- Core bekommt `/settings`. Der erste Punkt ist die Art der Menüs, gespeichert am Spieler
  (`MenuStyle`): **Formular** (Standard), **Inventar**, **Chat** (Liste zum Anklicken).
- `MenuDialogs` in Core bleibt der eine Baustein für alle Plugins: Ein Menü wird einmal beschrieben und je nach Einstellung gezeigt.
  Menüs mit Eingabefeldern bleiben Formulare.
- Andere Plugins melden eigene Punkte an (`core.getPlayerSettings().add(…)`), zum Beispiel die Seitenleiste von Space.
- `/menu style` bleibt und macht dasselbe.
- **Ein Aussehen für alles** (User, 2026-12-28): In Menüs hat jeder Knopf ein Bild (`MenuIcons`), Bedrock bekommt Symbole. Listen im Chat baut
  `ChatList`: Überschrift zwischen Linien, `›` vor Anklickbarem, ◀ ▶ zum Blättern, Aktionen als `[Knopf]` mit Erklärung im Hover.
- **Neue Funktionen sind aus,** bis ein Admin sie einschaltet (User, 2026-12-28). Ausnahme: `bases` auf dem Space-Server schaltet der Agent beim großen Update ein,
  bevor er Mond und Mars neu erstellt; Nebenbasen und Flügel entstehen nur so (User, 2026-12-28).
- **Fahrzeuge:** Unter `vehicle` sind `cars`, `boats` und `ufo` einzeln schaltbar. Admins geben sie mit
  `/give <spieler> cyberente:vehicle [modell] [farbe] [hupe] [km/h]`, `/vehicle` (kurz `/vh`) öffnet das Menü.
- **Wer hat was** (User, 2026-12-28): CyberEnte ist das Grundlegende wie `/tpa`, `/home` und `/spawn`. Alle Extras gehören nach Space: Welten,
  Missionen, Fahrzeuge, besondere Items. Deshalb gehören auch die **Flaggen** zu Space (ADR-069).
- Fahrzeuge aus dem Menü holen nur Admins. Spieler craften oder kaufen sie, die Rezepte
  bleiben auch neben dem Shop an (User, 2026-12-28).

## Missionen

**Typen:** Bergbau, Rettung, Bergung, Transport, Kampf. Jeder hat ein eigenes Level von 1 bis 10. Es zählt, wie viele Missionen des Typs
geschafft sind: Level 2 nach 3, danach nach 7, 12, 18, 25, 33, 42, 52, 63 (Vorschlag). Bisherige Missionen zählen mit.

**Freischalten:** Eine Mission kann ein Level ihres Typs oder eine andere Mission mehrmals verlangen, zum Beispiel dreimal Kühe retten.
Der Leiter zeigt auch Gesperrtes, mit dem, was fehlt.

**Weg zum Ziel** (User, 2026-12-28): Die Seitenleiste zeigt die eigenen Koordinaten und hinter denen des Ziels den Abstand in Klammern (plus/minus), keine
Abgabe, wenn man am Ziel fertig wird. Wer sie nicht nutzen möchte, holt sich bei `/mission` einen Kompass mit Metern, denselben wie bei `/bases`.

**Mehrere annehmen, eine verfolgen** (User, 2026-12-28): Nur die verfolgte Mission zählt und steht in der Seitenleiste, die anderen ruhen und
behalten ihren Fortschritt. `/mission` und jeder Leiter zeigen alle angenommenen (Formular, Inventar oder Chat) mit „Verfolgen“ und
„Abbrechen“. Beides ist kostenlos und ohne Pause. Höchstens 5 gleichzeitig (User, 2026-12-28).

**Pause:** 5 Minuten für genau diese Mission, nachdem sie geschafft ist.

**Tagesauftrag:** Jeder Leiter hat einen am Tag, aus den freigeschalteten Missionen, je Spieler gleich bis Mitternacht. Er gibt doppelte
Space Coins (Vorschlag) und hat keine Pause.

**Level sehen:** beim Leiter und mit `/mission level`.

| Leiter (Name: Vorschlag) | Steht | Missionen (neu fett, Vorschlag) |
|---|---|---|
| Luna | Mondstation | Mondkristalle (Bergbau), Mondkühe (Rettung), Sonde (Bergung), **Funkmasten reparieren** (Bergung 2), **Piratenlager räumen** (Kampf, nach 3 × Kühe) |
| Ares | Marsstation | Marserz (Bergbau), **Rover reparieren** (Bergung), **Gefangene befreien** (Rettung 2), **Wachen besiegen** (Kampf 2) |
| Orion, interstellar | Hauptstation (Lobby) | **Fracht liefern**: Paket bei einem Leiter holen, zum anderen Planeten bringen (Transport), **Proben von zwei Planeten** (Bergbau 3), **Signale auf Mond und Mars einschalten** (Transport 2) |

Jeder Leiter bietet nur seine Missionen an. Alles steht in `missions.json` (`leader`, `type`, `requires`), neue Missionen kommen in
vorhandene Dateien dazu wie bisher.

Neue Aufgabenarten: `repair` (Bauwerk am Ziel anklicken und Material abgeben), `defeat` (Gegner am Ziel besiegen), `rescue_people`
(Gefangene folgen dem Spieler zum Schiff oder zur Station), `transport` (Paket zu einem anderen Leiter), `signal`.

**Nach der Abgabe** verschwindet das Item, das die Mission ausgegeben hat, wieder aus dem Inventar (User, 2026-12-28), ebenso bei Abbruch.
Eigene Items bleiben, auch gleiche.

## Gravitationslaser und schwere Fracht

Wunsch vom 2026-12-28: Schwere Objekte bewegt man mit einem Laser, nicht mit dem Körper, und bringt sie von A nach B. Einzelheiten sind Vorschläge.

- **Laser:** Rechtsklick packt das Objekt, auf das man zielt, noch einmal lässt es los. Es schwebt vor dem Spieler und folgt dem Blick, das Mausrad
  beim Schleichen ändert den Abstand. Ein Strahl zeigt, wer es hält.
- **Schwere Objekte** (Container, Triebwerk, Satellit) lassen sich nicht aufheben, schieben oder ins Inventar nehmen. Sie gehen nicht durch Wände. Der
  Laser greift nur sie, keine Blöcke, Spieler oder fremde Fracht.
- **Aufgabe `haul`:** bei A abholen, bei B auf die markierte Fläche stellen, Belohnung beim Leiter. Weite Wege gehen im Frachter: Objekt an den
  Laderaum halten, am Ziel wieder herausziehen.
- **Eigene Missionen:** Objekt, Orte und Belohnung stehen in `missions.json`, Typ Transport.
- Den Laser kauft man im Shop ([Ausrüstung](#ausrüstung-für-missionen-selbst-besorgen)). In der Party tragen mehrere große Objekte gemeinsam.
- **Aufträge** (User, 2026-12-28) kommen von NPCs, Admins und Spielern. Gelieferte Fracht landet im [Stationslager](#stationslager-und-auktionshaus).

### Frachtboxen

**Wunsch** (User, 2026-12-29): Boxen mit eigenem Stauraum, in die man Sachen legt. Der Frachter lädt nur noch solche Boxen, keine einzelnen Items mehr. Die Boxen kann man kaufen.

Annahmen für den Rest:

- **Frachtbox:** sieht aus wie der Container, bei Nova zu kaufen. Hinstellen, Rechtsklick öffnet sie, bewegen geht mit der Gravity Gun. Der Inhalt bleibt immer in der Box.
- **Zugriff:** nur der Besitzer und seine Party. Leer lässt sie sich wieder als Item einpacken.
- **Frachter:** Einladen mit dem Strahl oder wie schwere Fracht: Box hinten anhalten. Der Laderaum im Bordmenü zeigt die Boxen, ein Klick öffnet eine oder lädt sie aus.
- **Wer was aufnimmt** (User, 2026-12-29). Alle drei saugen mit einem Strahl ein wie das UFO, ohne Gravity Gun. Zahlen für Tiere und Personen bestätigt, die Zahl der Boxen ist ein Vorschlag:

| Schiff | Tiere und Personen | Boxen |
|---|---|---|
| UFO | zusammen bis 4 | kleine, 1 |
| Rettungsschiff | bis 8 | kleine, 2 |
| Frachter (Transporter) | bis 12, am meisten | kleine und große, 4 |

- **Zwei Größen** (User, 2026-12-29): kleine und große Boxen. Annahme: 27 und 54 Plätze.
- **Strahl:** Über dem Ziel schweben, Rechtsklick halten zieht hinein, am Ziel setzt er wieder ab. Annahmen: Spieler kommen auf freie Sitze und können jederzeit aussteigen, sonst
  bleiben sie draußen. Beim Rettungsschiff ersetzt der Strahl das bisherige Einsammeln auf Klick. Fremde zahme Tiere bleiben stehen wie bisher.
- **Verwechslung vermeiden:** Beim Rettungsschiff heißen die Plätze für Tiere nicht mehr „Boxen“, das ist ab jetzt das Wort für Fracht.
- **Was heute lose im Laderaum liegt,** geht nicht verloren: Man kann es herausnehmen, aber nichts Neues dazulegen.
- **Verladekiste wird zur Frachtbox** (User, 2026-12-29): Sie verhält sich genauso, Rechtsklick öffnet gleich ihr Inventar. Einen Auftrag gibt man über einen Knopf darin auf.
  Kisten, die schon stehen, behalten Inhalt und Auftrag.
- **Verladen** (User, 2026-12-29): Boxen kommen durch die hintere Öffnung des Schiffs hinein. Danach wählt man die Basis, zu der sie sollen. Ohne Auftrag landet der Inhalt dort im
  eigenen Lager.
- **Auftrag eines Spielers** (User, 2026-12-29): Die Ware landet im Lager des Auftraggebers, dann bekommt der Fahrer den Lohn.
- **Nicht geliefert** (User, 2026-12-29): Behält der Fahrer die Box oder läuft die Frist ab, scheitert der Auftrag. Die Box verschwindet beim Fahrer, der Auftraggeber bekommt Ware und Lohn
  zurück. Annahmen: Eine Box mit Auftrag ist versiegelt, der Fahrer kommt nicht an den Inhalt. So ist immer alles da, was zurückgeht. Es gilt die Frist von heute (2 Stunden, einstellbar).
- Keine Box in einer Box, keine Shulkerkisten und Rucksäcke darin.

**Weiter weg** (User, 2026-12-29): Ein Teil der Aufgaben liegt nicht so nah an der Basis, damit sich die Schiffe lohnen; das Tempo der Schiffe bleibt. Annahme: Die Entfernung steht je Mission
in `missions.json`, die ersten Stufen bleiben nah und zu Fuß erreichbar, spätere liegen 300 bis 1000 Blöcke weit weg.

## API für Missionen

**Wunsch** (User, 2026-12-28): Missionen gehen auch über eine API, und was sich vereinheitlichen lässt, wird einheitlich.

- Andere Plugins melden eigene Aufgabenarten, Missionen und Leiter an, starten oder beenden Missionen für Spieler und erfahren von Annahme, Fortschritt,
  Erfolg und Scheitern.
- Die eingebauten Aufgabenarten benutzen dieselbe Schnittstelle. Befehle für Admins, Scheitern und Aufträge bauen darauf auf.

## Missionen können scheitern

**Wunsch** (User, 2026-12-28). Wann das passiert, ist ein Vorschlag und steht je Mission in `missions.json`:

- **Gründe:** Zeit abgelaufen, Gefangener oder Kuh gestorben, Fracht zerstört, beim Kampf gestorben. Eine Mission ohne Eintrag scheitert nie.
- **Folge** (User, 2026-12-28): Die Mission ist vorbei, ohne Belohnung und mit kurzer Pause, danach kann man sie neu annehmen. Level bleiben. Geliehene Items sind weg.
- **Anzeige:** Restzeit in der Seitenleiste, Titel und Ton beim Scheitern. In der Party gilt es für alle.

## Waffen für Missionen

**Wunsch** (User, 2026-12-28): eine Laser Gun und eine Gravity Gun. Einzelheiten sind Vorschläge:

- **Laser Gun:** Rechtsklick schießt einen Strahl in Blickrichtung, mit Schaden und Abkühlung. Man kauft sie
  im Shop. Sie trifft Monster, wilde Tiere und Spieler, aber nichts in geschützten Zonen und niemanden aus der eigenen Party, solange die das nicht anders einstellt (User, 2026-12-28).
  Blöcke bleiben ganz. Die Wachen an den Basen benutzen sie später auch.
- **Gravity Gun:** der [Gravitationslaser](#gravitationslaser-und-schwere-fracht), erweitert: Er packt auch Monster, und Linksklick schleudert weg, was er hält.
  Spieler packt er nicht.

## Luft und Basen auf Mond und Mars

Wünsche (User, 2026-12-28), gelten für Mond und Mars gleich:

- **Lufterzeuger:** ein größeres Gerät wie der Abwehr-Laser. Nur wo es steht oder wohin eine Leitung von ihm führt, hat ein dichter Raum mit
  Tür Luft. Ohne Gerät gibt es keine, auch nicht in Räumen, die Spieler schon gebaut haben.
- **Luftleitung:** ein Block, der Räume von A nach B verbindet, auch an einer Tür vorbei. Er ist selbst dicht.
- **Größere Hauptbasis** auf beiden Planeten, mit Lufterzeuger und Leitungen in alle Räume.
- **Kleine Basen** verstreut in der Welt (Strukturen): funktionierende mit eigenem Lufterzeuger und kaputte, siehe unten.

**Grenze der geschützten Zone** (User, 2026-12-28), gebaut mit dem Schalter `zone_border`: Man sieht, wo sie aufhört: Meldung beim Betreten und Verlassen, dazu eine blaue Linie am
Boden in der Nähe. Die Zone reicht 30 Blöcke um jedes Gebäude. Darin ist alles fest, auch in der Basis: nichts abbauen, setzen oder verändern, nur Admins
mit `/build`. Türen, Knöpfe, Druckplatten, Kisten, Geräte und Betten gehen, reife Felder darf man ernten. Den Schalter `station_building` gibt es nicht mehr.
Kisten in der Basis werden zum Stationslager (nur diese Station), Endertruhen öffnen die Lager aller Stationen.

**Ein Befehl für alle NPCs** (User, 2026-12-28): `/npc create <art> [ziel]` für Server, Bank, Shop und Weiteres, `/npc list` mit Klick zum
Hinteleportieren, `/npc remove` für den, den man ansieht, sonst für den nächsten, auf den man in 30 Sekunden rechts klickt. Ersetzt
`/server npc`, `/bank npc` und `/shop npc`.

**Was ein NPC kann** (User, 2026-12-28), gewählt beim Anlegen und später änderbar:

| Art | Befehl | Rechtsklick |
|---|---|---|
| Warp | `/npc create warp <name>` | bringt zum Warp, wie `/warp` |
| Server | `/npc create server <name>` | wechselt den Server |
| Befehl | `/npc create command <befehl>` | führt einen beliebigen Befehl aus |
| Bank, Shop | `/npc create bank`, `/npc create shop` | öffnet das Menü |

Die Standardnamen bleiben, wie sie sind, zum Beispiel beim Serverwechsel (User, 2026-12-28); ein eigener Name ist freiwillig.

Der Befehl läuft mit den Rechten dessen, der klickt, oder auf Wunsch des Admins mit Admin-Rechten (`/npc create command admin <befehl>`),
beides wählbar (User, 2026-12-28). `{player}` ist sein Name (Vorschlag). Dazu `/npc name <text>` und
`/npc skin <aussehen>`. Plugins melden eigene Arten bei Core an, so kommt „Warp“ aus CyberEnte und „Shop“ aus Space.

Bestätigt (User, 2026-12-28): Die Hauptbasis wächst durch neue Räume an der bestehenden, Blöcke von Spielern bleiben. Kleine Basen
entstehen nur, wo noch nichts gebaut ist, und haben etwas Beute und Betten. In Nebenbasen läuft der Lufterzeuger von Anfang an.

**Zwei Arten kleiner Basen** (User, 2026-12-28):

| Art | Schutz | Wozu |
|---|---|---|
| Nebenbasis | geschützt wie die Hauptbasis | funktioniert, hat Luft und Lager, kann Ziel von Missionen sein, mit `/warp` erreichbar |
| Kaputte Basis | keiner, lässt sich abbauen | zum Plündern, hat vielleicht noch einen Lufterzeuger oder andere Beute |

Lagerkisten und Ziele für Abholaufträge gibt es nur in geschützten Basen (Vorschlag), damit niemand sie abbaut.

## Erde, Nether und End

Wünsche (User, 2026-12-28): Erde, Nether und End des Weltraums sind **drei neue Welten**, getrennt von `world`, ihrem Nether und ihrem End.
Die alten bleiben bestehen, man erreicht sie nur mit `/worlds tp`. Jede neue Welt hat eine geschützte Basis:

| Welt | Basis | Ankunft |
|---|---|---|
| Erde | offen, denn Luft gibt es überall | Raumschiff, `/warp` |
| Nether | abgekapselt, wie ein Schloss | Portal auf der Erde |
| End | Glaskuppel | Raumschiff |

Alle drei Welten sind ganz geschützt, auch außerhalb der Basis (User, 2026-12-28). Die Erde bekommt eine normale Landschaft, einen eigenen Missionsleiter, Shop und ein paar Missionen
(User, 2026-12-29). Die alte Welt `world` hat damit nichts zu tun, dort baut
weiter jeder.

Die Welten heißen `earth`, `nether` und `end`. Die Basis im End steht auf der Hauptinsel beim Drachen (User, 2026-12-28), abseits des Portals in der Mitte.
Der Drache darf ihre Blöcke nicht zerstören. Bis es die Erde gibt, fehlt sie in der Reiseauswahl.

Beim Umsetzen prüfen: Ohne eigene Regel führt Minecraft aus Nether und End in die Hauptwelt. Die Portale der neuen Welten gehören
zusammen, die der alten auch.

## Raumschiffe

Gebaut wie das UFO (`Fleet`, `Vehicle`), gleiche Steuerung und gleiche Reiseauswahl. Sie bleiben in der Welt stehen und werden als Item
eingepackt. Fahrzeug heißt es für Spieler weiter.

| Schiff | id | Plätze | Tempo (UFO = 100 %) | Besonderes | Preis im Shop |
|---|---|---|---|---|---|
| UFO | `ufo` | 4 | 100 % | Blitz, Traktorstrahl | 300 |
| Erkunder | `ship_scout` | 1 | 180 % | klein und schnell | 400 |
| Rettungsschiff | `ship_rescue` | 6 | 90 % | vier Boxen: Rechtsklick lädt Tiere und Gerettete darunter ein und aus | 500 |
| Frachter | `ship_freighter` | 2 | 60 % | Laderaum mit 54 Plätzen, künftig nur für [Frachtboxen](#frachtboxen) | 600 |
| Kampfschiff | `ship_fighter` | 2 | 130 % | Laser: Linksklick trifft Gegner vor dem Schiff | 800 |

Werte und Preise sind Vorschläge und werden erst nach dem Spielen angepasst (User, 2026-12-28). Das gilt auch für Level und
Belohnungen der Missionen. Schiffe bekommt man im Shop oder an der Werkbank, nicht kostenlos über `/vehicle`; dort stehen sie mit dem
Hinweis darauf. Farbstoff färbt auch sie. Spieler, Dorfbewohner und gezähmte Tiere trifft der Laser nicht.

**UFO** (User, 2026-12-28): Linksklick blitzt. Rechtsklick halten zieht hoch, bis es ganz drin ist; loslassen hält auf der Höhe, kurz
drücken lässt los. Leertaste steigt immer. Ein blauer Strich innen im Cockpit (in der Textur) zeigt, wo vorne ist. Eingesaugte Spieler bekommen
einen freien Sitz, eingesaugte Tiere werden Items im Schiff, höchstens
6. Das Mausrad wählt, was Rechtsklick tut: Strahl, Tiere absetzen oder Hupe. Ein bestimmtes Tier sucht man im F-Menü aus. Mausrad oder Zahlentaste hupt, auch in den anderen Schiffen.

**Landeplatz belegt** (User, 2026-12-28): Das Schiff bleibt etwa 5 Blöcke darüber stehen, statt zu landen. Wird der Platz frei, landet es.

**Bekommen:** Admins über `/give`: `cyberente:vehicle …`, Raumschiffe `cyberente:ship_…` (User, 2026-12-28). Kein `/vehicle give`.

## Mod für Java

Bestätigt (User, 2026-12-28). Alles auch ohne Resource-Pack zu sehen, der Server braucht nichts Neues:

1. **UFO und Raumschiffe** mit eigenem Modell: Das UFO dreht sich und leuchtet, die anderen haben Triebwerksfeuer.
2. **Autos und Boote:** Scheinwerfer bei Nacht, Bremslichter, drehendes Lenkrad, Auspuffwolken.
3. **Weichere Bewegung** beim Fahren und Fliegen.
4. **Raumanzug und Items** mit eigenem Aussehen.

Dazu der Reiter „CyberEnte-Server“ im Kreativinventar mit allen Items des Servers. Die Autos der Mod stehen dort nur, wo der Server sie
kennt: Paper trennt sonst die Verbindung (gemeldet 2026-12-28, behoben in 1.0.6).

## Shop

- `/shop` und NPC **Nova** (Vorschlag). Admins stellen NPCs mit `/shop npc create|remove` auf, wie bei der Bank;
  in Hauptstation, Mond- und Marsstation steht von selbst einer.
- Bezahlt wird mit Space Coins (`MoneyService`). Angebot in `shop.json`: Item, Menge, Preis, Gruppe. Items heißen wie bei
  `/give <spieler> cyberente:…` oder wie in Minecraft. Was es gerade nicht gibt, steht nicht da.
- Gruppen: Raumschiffe, Missionen (Leine, Weizen, Spitzhacke, Abwehr-Laser …), Ausrüstung.
- Reicht das Geld nicht oder ist das Inventar voll, wird nichts abgebucht.

### Verkaufen im Shop

**Wunsch** (User, 2026-12-28): Man öffnet ein Inventar und legt hinein, was man verkaufen will. Beim Drüberfahren sieht man den Preis jedes Items. Bis zum Verkauf
kann man alles wieder herausnehmen.

- **Eigener NPC zum Verkaufen** (User, 2026-12-29): Bei **Nova** kauft man, bei einem zweiten NPC daneben verkauft man. Er heißt **Vega** und hat ein eigenes Aussehen
  im Pack. Beide stehen in jeder Station mit Shop, aufstellen geht mit `/npc create shop` und `/npc create sell`. Rechtsklick auf Vega öffnet gleich das Verkaufsfenster.
- **Ankaufsliste** in `shop.json` mit festem Preis je Item (User, 2026-12-28): Erze, Mondkristalle, Marserz, Ernte, Beute. Was nicht darin steht, nimmt Vega nicht an.
- **Tagesgrenze** je Spieler, einstellbar (User, 2026-12-28), zum Beispiel 200 Space Coins.
- Annahmen: Ein Knopf zeigt die Summe und verkauft; wer das Fenster schließt, bekommt alles zurück. Items mit Verzauberung, eigenem Namen oder Inhalt und Sachen aus
  Missionen nimmt Vega nicht an. Ein Ankaufspreis liegt immer unter dem, was Item oder Zutaten im Shop kosten, sonst entsteht Geld aus dem Nichts.
- **Preise** (User, 2026-12-29), alle in `shop.json` änderbar: Eisen 1, Gold 2, Smaragd 4, Diamant 8, Mondkristall 5, Marserz 6; je 1 für 4 Kohle, 4 Redstone oder
  8 Weizen. Grenze 200 am Tag.

**Preise und Tageslimit** (User, 2026-12-29): Mehr als 200 Coins am Tag sollen gehen. Der Agent stimmt Verkauf, Missionslohn und alle Preise so ab, dass Verdienen und Kaufen
zusammenpassen; seine Werte gelten, der User ändert später nur einzelne. Gebaut: `docs/economy.md` in Space, diese Preise gelten vor allen anderen in diesem Konzept.

### Jede Station hat ihren eigenen Shop

**Wunsch** (User, 2026-12-29): Kaufen und Verkaufen verteilt sich auf die Stationen, damit nicht alles an einer Basis zu haben ist. Dasselbe gilt für die Missionen: Verschiedene
Basen haben verschiedene, die auch dort spielen. So gibt es einen Grund, herumzureisen.

- `shop.json` bekommt je Gruppe die Stationen, an denen es sie gibt, für Angebot und Ankauf getrennt. Ohne Angabe gilt überall.
- **Aufteilung** (User, 2026-12-29), alle Schiffe gibt es auf dem Mond:

| Station | Verkauft | Kauft an |
|---|---|---|
| Hauptstation | Grundausstattung, Raumanzug, Frachtboxen | Ernte, Kohle, Redstone |
| Mond | Werkzeug, Gravity Gun, alle Schiffe | Mondkristalle, Eisen, Gold |
| Mars | Laser Gun, Kampf-Sachen, Raketen | Marserz, Diamant, Smaragd |

- **NPC mit Auswahl** (User, 2026-12-29): Beim Aufstellen wählt der Admin, welches Angebot Nova oder Vega führt: alles, eine Station (Hauptstation, Mond, Mars) oder eine bestimmte
  Basis wie Mondbasis 2. Annahmen: Ohne Angabe gilt die Station, in der sie stehen, woanders „alles“; später änderbar.
- Annahmen: `/shop` zeigt unterwegs, was es wo gibt, kaufen geht nur bei Nova und verkaufen nur bei Vega in der Station. Verdania und Nebenbasen bekommen später eigene Waren und Missionen.

### Ausrüstung für Missionen selbst besorgen

**Entschieden** (User, 2026-12-29): Der Leiter verschenkt und verleiht keine Ausrüstung mehr. Er sagt beim Annehmen, was man braucht und wo man es bekommt.

- Betrifft Gravity Gun, Laser Gun und Weizen. Was nur zur Mission gehört (Paket, Datenspeicher), gibt es weiter von ihr.
- Hinweis kurz, zum Beispiel: „Du brauchst: Gravity Gun · Shop in der Mondstation, 150 Coins“. Er kommt nur, wenn man sie nicht dabei hat, und steht auch in `/mission`.
- Annahme: Ist der Shop aus oder verkauft er das Teil nicht, leiht der Leiter es weiter aus, sonst wäre die Mission nicht zu schaffen.
- Kommt zusammen mit den Shops je Station.

## Party

- **Rollen:** Leiter, Co-Leiter, Mitglied. Höchstens 8 (Vorschlag). Eine Einladung gilt 60 Sekunden (Vorschlag).
- **Befehle** (`/party`, `/p`): `invite`, `accept`, `deny`, `leave`, `kick`, `promote`, `demote`, `transfer`, `list`, `chat` (`/pc`),
  `follow`, `settings`. Ohne Zusatz ein Menü.
- **Rechte:** Co-Leiter laden ein, werfen Mitglieder hinaus und ändern Einstellungen. Befördern, zurückstufen und die Leitung übergeben
  kann nur der Leiter.
- **Einstellungen** (Vorschlag): wer einladen darf, wer Missionen annehmen darf (Standard: alle), ob die Party beim Serverwechsel
  mitkommt, ob Mitglieder einander verletzen können (Standard: nein).
- **Serverwechsel:** Nur der Leiter nimmt die anderen mit. `follow` schaltet das für einen selbst aus.
- **Mission:** Alle haben dieselbe Mission mit demselben Ziel. Beim Beitritt endet die eigene laufende, davor kommt eine Warnung zum
  Bestätigen. Nimmt jemand eine neue an, endet die laufende für alle, auch erst nach einer Warnung. Beim Annehmen wählt man:
  gemeinsamer Stand mit geteilter Belohnung oder jeder für sich. Wer geht, verliert die Mission.
- **Speicher:** gemeinsame Datenbank (`openShared`), eigene Tabellen `party_…`. Geht der Leiter, wird der dienstälteste Co-Leiter Leiter,
  sonst das dienstälteste Mitglied (Vorschlag).
- **Für andere Plugins:** `core.getParties()`: Party eines Spielers, Rollen, Einstellungen, Meldungen bei Beitritt und Austritt, und ein
  Haken, mit dem ein Plugin vor dem Beitritt eine Warnung zeigt.

- **Name:** In `/settings` wählt jeder Farbe oder Verlauf für den eigenen Namen, auch als MiniMessage. Erlaubt sind nur Farben und
  Schriftstil, der Name selbst bleibt. Wer in einer Party ist, hat in Chat und Tabliste ein Zeichen am Namen (User, 2026-12-28).

## Freunde

**Wunsch** (User, 2026-12-28): Ein Freundesystem, auch mit Nachspringen.

- **Befehle** (`/friend`): `add`, `accept`, `deny`, `cancel`, `remove`, `list`, `requests`, `jump`, `toggle`. Ohne Zusatz ein Menü.
- **Nachspringen:** `/friend jump <name>` wechselt nur auf den Server des Freundes, wenn er es erlaubt; zum Spieler selbst geht es mit `/tpa` (User, 2026-12-28). Wer unsichtbar ist, gilt als offline.
- **Meldungen:** Freund online oder offline, neue Anfrage, Anfrage angenommen.
- **Jeder stellt für sich ein:** Nachspringen, Nachrichten, Anfragen, Online-Status und Meldungen. Das steht in `/settings`.
- **Speicher:** gemeinsame Datenbank wie bei der Party, gilt auf beiden Servern. Serverwechsel und Einladungen gibt es für die Party schon.

## Spawn, Warps und Lobby

- **`/spawn`** führt immer zum Hauptspawn des Servers, egal in welcher Welt man ist. Es gibt genau einen, ohne Weltnamen.
- **`/setspawn`** (OP) verschiebt ihn, auch in eine andere Welt. Ohne eigenen ist es der Spawn der Hauptwelt, mit eingeschalteter Lobby von
  Space der Spawn der Lobby.
- **Die Hauptwelt taucht auf dem Space-Server nicht mehr auf:** Erster Beitritt, Beitritt mit letzter Position in der Hauptwelt und Tod ohne
  Bett führen in die Lobby. „Erde“ fehlt in der Reiseauswahl der Raumschiffe. Admins kommen mit `/worlds tp` weiter hin. Wer auf Mond oder
  Mars den Server verlässt, ist beim nächsten Mal wieder dort. Schalter `lobby_home` (Vorschlag).
- **Warps:** `/warp` öffnet das Menü, `/warp <name>` geht direkt hin, mit Countdown wie `/spawn`. `/setwarp <name> [item]` legt einen an oder
  verschiebt ihn, `/delwarp <name>` löscht ihn (beide OP). Das Item ist das Symbol im Menü, sonst ein Standard-Symbol; im Formular nur, wenn
  es dort geht.
- **Feste Warps von Space:** Mondstation, Landeplatz auf dem Mond, Marsstation und Lobby gibt es von selbst, sobald sie stehen. Warps sind die
  Alternative zum Raumschiff.
- **Tod auf dem Space-Server** führt in die Krankenstation der Lobby.
- **Von der Lobby herunter:** Man wird zurückgeschleudert, beim dritten Mal geht es zum Spawn. Niemand verlässt die Welt der Lobby, auch
  nicht zur Seite (User, 2026-12-28).
- Warps gehören zu CyberEnte (Schalter `warps`), standardmäßig aus. Auf dem Space-Server werden sie eingeschaltet, auf dem CyberEnte-Server nicht.

**Landeplätze der Hauptstation** (User, 2026-12-28): ohne die viereckigen Rahmen, auch in vorhandenen Welten. Schiffe warten wie an den
anderen Plätzen etwa 5 Blöcke darüber. Für Spieler heißt die Lobby „Hauptstation“, Nachrichten stehen ohne „Lobby »“ davor.

## Raumanzug zum Aufrüsten

**Wunsch** (User, 2026-12-28): Raumanzüge aus verschiedenen Rüstungen mit eigener Stärke, dazu Aufrüstungen wie ein Rucksack.
So bestätigt:

- **Grundanzug** aus Leder, Eisen, Diamant oder Netherit. Er behält Schutz und Verzauberungen der Rüstung, das Material bestimmt die
  Zahl der Steckplätze je Teil (1, 1, 2, 3).
- **Module** in drei Stufen, eingebaut an einer **Anzugbank** in der Station. Bezahlt mit Mondkristallen, Marserz und Space Coins.

| Teil | Module |
|---|---|
| Helm | Nachtsicht, Scanner (Erze in der Nähe leuchten kurz), mehr Luft |
| Brust | Rucksack (9, 18, 27 Plätze), Jetpack, Schild |
| Hose | schneller laufen, schneller abbauen |
| Stiefel | Sprungdüsen, weiche Landung, Magnet für Items |

- Stufe und Inhalt stehen im Item. Module lassen sich wieder ausbauen. Der Rucksack ist am Rücken zu sehen.

### Kampfanzug

**Entschieden** (User, 2026-12-29):

- **Aussehen:** ein ganzer Kampfanzug, eher ein älterer, mit sichtbaren Platten: **Variante A** aus dem Entwurf (wuchtige Platten, schmales Visier).
  Die gewählte Farbe bekommen die Akzente und das Visierglas.
- **Zwei Wege zum Aufrüsten,** beide an der Anzugbank: **eigene Verbesserungen** in Stufen (Tempo, Schutz, Sprungkraft …, je Teil passende), bezahlt mit Coins, Mondkristallen
  und Marserz, und **Module** in den Steckplätzen. Normale Verzauberungen gehen wie bisher zusätzlich.
- **Bedienung der Anzugbank** (User, 2026-12-29): Trägt man den Anzug, zeigt die Bank gleich die angezogenen Teile, und man baut dort Module ein, aus und verbessert sie, ohne etwas
  auszuziehen. Trägt man keinen, legt man das Teil in einen Platz im Fenster. Auf Bedrock wählt man es stattdessen aus einer Liste. Annahmen: Der Platz ist auch da, wenn man einen
  Anzug trägt, für weitere Teile; schließt man das Fenster, kommt das Teil zurück ins Inventar. Wer Formular oder Chat gewählt hat, bekommt auch auf Java die Liste.
- **Sechs Materialien:** Leder, Kette, Kupfer, Eisen, Diamant, Netherit. Bis Kupfer und Eisen kommt man schnell, Diamant und Netherit dauern deutlich länger und sind dafür stark.
- **Material zählt doppelt:** Es bestimmt, wie stark Module und Verbesserungen wirken und wie viele hineinpassen. In Netherit passen alle Module des Teils, darunter weniger.
- **Annahmen** (aus 25/50/75/100 % für vier Materialien übertragen), in derselben Reihenfolge: Wirkung 15, 30, 45, 60, 80, 100 %; Steckplätze je Teil 1, 1, 1, 2, 2, 3; Shop, ganzer
  Anzug: 60, 100, 150, 300, 700, 1200 Coins. Vorhandene Anzüge verlieren keine eingebauten Module.

## Stationslager und Auktionshaus

Entschieden (User, 2026-12-28):

- **Stationslager:** Jede Station und Basis hat für jeden Spieler ein eigenes Lager mit Fächern zu je 54 Plätzen. Das erste ist frei, weitere
  kosten Space Coins. In der Datenbank, für Bedrock und Java gleich.
- **Zugriff:** In den Basen stehen Kisten für das Lager dort. Die Endertruhe in einer Basis öffnet die Lager aller Stationen. Das gilt in allen
  Welten mit Basen, nicht in `world`. Beides steht nur in geschützten Basen, in kaputten liegt nur Beute (User, 2026-12-28).
- **Abholauftrag:** Spieler stellen eine **Verladekiste** an ihren Abbauort. Ein anderer holt die Ware mit dem Frachter ab und bringt sie zur
  Station, dort landet sie im Lager des Auftraggebers. Der Lohn wird vorher hinterlegt.
- **Auktionshaus:** `/auction` und ein NPC, nur Festpreise, keine Gebote. Verkauftes und Abgelaufenes landet im Lager.

**Drei Kisten** (User, 2026-12-29). Die ersten beiden sind gebaut (Schalter `storage`), die Stationskiste und die Räume sind neu:

| Kiste | Block | Inhalt | Ort |
|---|---|---|---|
| Dein Lager | Truhe | nur deins, nur diese Station, Fächer erweiterbar | Lagerraum nah am Eingang |
| Stationskiste | Redstone-Truhe | gemeinsam für alle in dieser Station, zum Tauschen: Jeder legt hinein und nimmt heraus | Lagerraum |
| Alle Stationen | Endertruhe | deine Lager in allen Stationen auf allen Planeten (User, 2026-12-29), Menü zur Auswahl, neue Stationen erscheinen von selbst | am anderen Ende der Station |

- **Normale Kisten bleiben normal** (User, 2026-12-29): Die drei Kisten oben gibt es nur in Stationen und Basen, dort nur die eingebauten. Was Spieler selbst aufstellen, auch Redstone-Truhen,
  ist wie in Minecraft. Endertruhen außerhalb der Basen auch.
- **Erweitern in zwei Schritten** (User, 2026-12-29), beides mit Space Coins: im Lager weitere Plätze freischalten und dazu weitere große Lager kaufen. Vorerst **höchstens 2 Seiten**
  zu je 54 Plätzen. Preise und Grenze stehen in der `config.json` von Space, `storage.json` entfällt dafür (User, 2026-12-29); vorhandene Werte werden einmal übernommen. Annahmen: Ein Lager beginnt mit 27 Plätzen und wächst reihenweise um 9 bis 54, danach gibt es die zweite Seite; das gilt je
  Station und auch für die Stationskiste. Wer schon mehr hat, behält es.
- **Stationskiste:** beginnt mit 27 Plätzen. Alle zahlen Coins ein, bis die nächste Reihe oder Seite frei wird. Ein Verlauf zeigt, wer was hineingelegt und genommen hat. Mehrere Spieler
  haben sie gleichzeitig offen, auch auf zwei Servern darf nichts doppelt entstehen.
- Für die neuen Räume werden Mond und Mars neu erstellt, vorher Backup im Panel.

Das Stationslager ersetzt das früher geplante Space-Lager, das überall denselben Inhalt hatte (User, 2026-12-28).

## Space Coins als Item

Entschieden (User, 2026-12-28):

- **Ein Item mit Wert:** Man hebt einen beliebigen Betrag ab und bekommt ein Item, zum Beispiel „250 Space Coins“. Rechtsklick zahlt es ein.
- **Nur einmal einlösbar:** Jedes hat eine eigene Nummer in der Datenbank, Kopien sind wertlos. Deshalb nicht stapelbar.
- **Befehl `/coins`** (User, 2026-12-28): `/coins pay` für Spieler, `/coins admin add|set|remove` für Admins. Große Beträge stehen kurz da, 100.000 als
  `100k`.
- **Woher:** selbst abheben, als Beute in den kaputten Basen, als Belohnung für Missionen. Nicht von Monstern.
- **Missionen:** Der normale Lohn geht wie bisher aufs Konto, nur die letzte Stufe gibt zusätzlich ein Item (User, 2026-12-28).

### Verlauf

**Wunsch** (User, 2026-12-28): `/coins history` zeigt jedem seine Buchungen, die neuesten zuerst und mit Seiten: wann, wie viel dazu oder weg, wofür, mit
wem und wie viel danach da war. Admins sehen auch den Verlauf anderer (`/coins history <spieler>`). Gespeichert wird das alles schon (`money_log`), es fehlt
nur die Anzeige.

## Flugzeuge

Entschieden (User, 2026-12-28):

- **Überall fliegen** (User, 2026-12-29), auch auf Mond und Mars, aber nicht zwischen den Planeten.
- **Mehrere Modelle** wie bei den Raumschiffen: ein schnelles, eins mit mehreren Sitzen, eins für Fracht und Missionen, ein Kampfflugzeug.
- **Steuerung umstellbar:** In `/settings` wählt jeder Spieler zwischen Start und Landung mit Anlauf oder einfach wie beim UFO. Das gilt für die Fahrzeuge,
  die beides können. Das UFO fliegt immer wie bisher.
- **Waffen** treffen alle, nur keine Spieler in geschützten Zonen. Blöcke bleiben ganz (Annahme).

## Verdania

**Umfang** (User, 2026-12-29): Station mit eigenem Missionsleiter, Landeplatz und Shop; Missionen, in denen man seltene Tiere vor Wilderern rettet; eigene Tiere mit eigenem
Aussehen, auch auf Bedrock; leuchtende Pflanzen und ein eigener Rohstoff zum Verkaufen und für Anzug-Module.

**Tiere** (User, 2026-12-29): Leuchtpanda, Kristallhirsch, Glühpapagei und Nebelkatze.

## Wachen an den Basen

**Wunsch** (User, 2026-12-28 und 2026-12-29): Wachen mit Laserwaffen halten die geschützten Gebiete von Mond und Mars frei von Monstern. Spieler können dort nicht schießen, also übernehmen
sie das. Es darf unrealistisch sein: Die Wachen kommen plötzlich aus dem Boden und schießen die Monster ab.

**Genauer** (User, 2026-12-29): Die Wachen sind wie **Eisengolems** und kommen und gehen wie ein **Warden**, überall in der geschützten Zone. Schaden an Spielern und allem anderen, was sie
beschützen, ist dort aus. Annahme: Das gilt in der ganzen Zone für jeden Schaden an Spielern, Tieren und Dorfbewohnern, auch durch Stürze und Meteoroiden; nur Monster lassen sich verletzen,
und Befehle wie `/kill` und der Sturz ins Leere wirken weiter.

Annahmen:

- **Ablauf:** Betritt ein Monster die Zone, fährt in seiner Nähe eine Wache aus dem Boden, schießt mit sichtbarem Strahl und Ton und versinkt wieder, wenn alles ruhig ist. Höchstens 4 je
  Station und nur, wenn ein Spieler in der Nähe ist.
- **In der Zone entstehen keine Monster mehr**, die Wachen kümmern sich um alle, die von außen kommen.
- **Verschont** werden Spieler, Tiere, Dorfbewohner, Gegner und Gerettete aus Missionen und Monster mit Namensschild oder Leine.
- Erschossene Monster lassen nichts fallen, sonst wäre es eine Farm. Wachen sind unverwundbar, werden nie gespeichert und ändern keine Blöcke.
- Eigener Schalter, zuerst aus. Gilt auch für Landeplätze und geschützte Nebenbasen.

## Leben auf Mond und Mars

**Wunsch** (User, 2026-12-29):

- **Mars ist sehr gefährlich,** dort geht es um Kampf: gefährliche Monster, vor allem **Plünderer (Raider)**, und weitere, die angreifen. Dazu normale Tiere, die es nur auf dem Mars gibt.
- **Der Mond ist ungefährlicher,** was Monster angeht. Dafür sind die **Meteoroiden als Umgebung wesentlich gefährlicher** als heute.
- **Tod auf dem Mars** wie überall, ohne Sonderregel: Ist der Death-Skull an, bewahrt der Kopf Items und XP auf, sonst fallen sie normal zu Boden.
- **Mondkühe** sollen mehr nach Weltraum-Kühen aussehen, wenn das mit Texturen geht.

Annahmen:

- **Plünderer** kommen in Trupps von 3 bis 5 mit einem Anführer und Laserwaffen, nie in der Nähe geschützter Zonen. Weitere Monster: ein Staubläufer (schnell, im Rudel) und ein Felsbrocken
  (langsam, stark). Nachts und weiter weg von der Station ist es schlimmer. Beute lohnt sich, mit Obergrenze gegen Farmen.
- **Tiere auf dem Mars:** zwei friedliche Arten, züchtbar, mit eigener Beute.
- **Meteoroiden auf dem Mond:** öfter, größer und mit mehr Schaden, dazu ab und zu ein angekündigter Schauer. Ein Schatten oder Ton warnt vorher, unter einem dichten Dach und in geschützten
  Zonen ist man sicher. Gebautes von Spielern bleibt heil, außer die Einstellung von heute erlaubt es.
- Der Mond behält wenige, schwache Monster. Werte stehen in einer Datei, eigene Schalter, zuerst aus. Sieht ohne Pack und auf Bedrock auch gut aus.

## Gemeinsame Whitelist

Wunsch für ganz am Ende (User, 2026-12-28):

- **Auf beiden Servern gleich:** Wer auf einem Server hinzugefügt oder entfernt wird, ist es auch auf dem anderen. Man kann sie auch je Server trennen.
- **Die Datenbank führt,** die Whitelist von Minecraft wird daraus gefüllt (User, 2026-12-29; vorher war eine ganz eigene geplant).
- **Später über eine Webseite:** Die Daten und die Schnittstelle dafür gleich so anlegen, dass die Webseite sie benutzen kann.

**Entschieden** (User, 2026-12-28): Antwortet die Datenbank nicht, kommen nur Admins (OPs) hinein. Beim Einschalten werden die Whitelists von Minecraft beider
Server einmal übernommen.

**`/whitelist` statt `/cyberente whitelist`** (User, 2026-12-29): Unser Befehl ersetzt `/whitelist` von Minecraft, der Zusatz `/cyberente` entfällt. Benutzt wird die Whitelist des Servers
selbst: Beim Start füllt sie sich aus der Datenbank. Annahmen: Änderungen gehen in die Datenbank und kommen im Betrieb auch auf den anderen Servern an. Ohne Datenbank
kommen weiter nur Admins hinein, wie oben entschieden. Unterbefehle wie in Minecraft
(`add`, `remove`, `list`, `on`, `off`, `reload`), auch aus der Konsole.

## Missionen für Admins

Wunsch für ganz am Ende (User, 2026-12-28), über den Missionsbefehl und nur für Admins:

- **Selbst:** jede Mission annehmen und ablehnen, egal ob Level, Freischaltung oder Pause passen.
- **Bei anderen Spielern:** Mission geben, abbrechen oder abschließen, dazu Level, Freischaltungen und Pausen ändern (Umfang ist ein Vorschlag).
- Jede Änderung steht mit dem Namen des Admins im Log.

## Landeplätze, Startbahn und `/bases`

**Wunsch** (User, 2026-12-28), ganz am Ende der Liste:

- **Start- und Landeplätze** an den Basen, sichtbar markiert. Fahrzeuge darf man weiter überall hinstellen, ein Verbot gibt es nicht (User, 2026-12-28).
- **Nie ineinander:** Steht ein Schiff im Weg, weicht das ankommende aus. Beim Reisen mit Schiffen gibt es das schon; es soll für alle Fahrzeuge gelten,
  auch beim Hinstellen.
- **Startbahn** an den Basen, für die [Flugzeuge](#flugzeuge).
- **Abwehr-Laser auf dem Turm** der Mondstation statt am Boden, damit er nach Abwehr aussieht (User, 2026-12-28). Gilt für neu gebaute Stationen.
- **`/bases`** zeigt die Koordinaten der offiziellen Basen. **`/bases <base>`** gibt einen Kompass, der dorthin zeigt; ist man in der Nähe,
  verschwindet er.

Eine Startbahn an schon gebauten Basen braucht
wohl eine neue Welt.

## Gemeinsame API für Fahrzeuge

**Wunsch** (User, 2026-12-28): Alle Fahrzeuge funktionieren gleich, und wo sie verschieden sind, auf dieselbe Art verschieden.

- **Jedes Fahrzeug meldet, was es kann:** eine Liste von Aktionen (Hupe, Strahl, Laser, Raketen, Beißen, Laderaum, Licht …) mit Name, Symbol und Wirkung.
  Slotleiste, Menü, Formular, Bedrock und `/vehicle` entstehen daraus von selbst.
- **Grundlage ist da:** Raumschiffe haben das schon (`ShipAbility`, `ShipTool`), Autos und Boote haben ihre Tasten fest eingebaut. Die Schnittstelle wird für
  alle Fahrzeuge gleich, das Verhalten ändert sich dabei noch nicht.
- **Besitzer** (User, 2026-12-29): Ein Fahrzeug gehört dem, der es hinstellt. Nur er und seine Party fliegen und färben es, bauen es ab und öffnen den Laderaum. Übergeben heißt: abbauen, droppen, der andere hebt es auf und
  stellt es hin.
  - **Frei für alle** wird es, wenn der Besitzer seit 30 Minuten vom Server weg ist oder 30 Minuten nicht mehr darin saß. Beides ist in der `config.json` einstellbar.
  - Annahmen: Das gilt für alle Fahrzeuge. Mitfliegen darf jeder, den der Besitzer an Bord hat. Ein freies Fahrzeug gehört dem Nächsten, der es fliegt. Fremde sehen beim Klick, wem es gehört und wann es frei wird. Admins dürfen immer. Heute stehende Fahrzeuge ohne Besitzer
    sind frei. Laderaum und Boxen eines Schiffs mit Besitzer bleiben für Fremde zu.
- **Färben** (User, 2026-12-29): Gefärbt wird mit Farbstoff, `/vehicle color` entfällt ganz. Admins holen sich ein Fahrzeug in einer bestimmten Farbe mit `/give` oder aus dem Kreativ-Inventar
  der Mod. Alle 16 Farben von Minecraft gehen, Braun, Hellgrau, Hellgrün und Magenta kommen
  dazu, auch im Pack.
- **Eigene Hupen je Fahrzeugart** (User, 2026-12-29): Auto, Bus, Boot, Raumschiff und Flugzeug haben jeweils eigene Hupen zur Auswahl. Annahmen: mindestens drei je Art, gewählt wird je
  Art einzeln; wer schon eine Hupe hat, behält sie.
- **Hupe und Farbe bei jedem Fahrzeug** (User, 2026-12-28): einstellbar mit `/vehicle horn` und mit Farbstoff. Das gibt es schon, neue Fahrzeuge
  bekommen es über die API von selbst.
- **Danach** nutzen sie Raketen, Bordmenü und Flugzeuge.

## Bordmenü für Fahrzeuge

**Entschieden** (User, 2026-12-28), gilt für alle Fahrzeuge, auch Autos. Jeder wählt in `/settings`, wie er sein Fahrzeug bedient
([Anzeige je Bereich](#anzeige-je-bereich)):

1. **Slotleiste**, bevorzugt und der Standard: Der gewählte Platz sagt, was Rechts- und Linksklick tun, zum Beispiel 1 Strahl, 2 Tiere absetzen, 3 Hupe.
2. **Menü-Item:** Ein Item in der Leiste öffnet immer ein Inventar, in dem man die Aktion wählt.
3. **Formular:** dasselbe als Fenster mit Knöpfen.

- **Belegung selbst wählen:** Welche Aktion auf welchem Platz und welcher Taste liegt, stellt jeder für sich ein. Sie gilt auf allen Servern.
  Es gibt eine Belegung je Fahrzeugart (Auto, Boot, Raumschiff, später Flugzeug); was ein Modell nicht kann, wird übersprungen.
- **Alles ist belegbar:** Leertaste, F, Links- und Rechtsklick und die Plätze der Leiste. Zur Wahl stehen die Aktionen des Fahrzeugs, dazu „Funktionen
  durchschalten“ und „Menü öffnen“. Tasten, mit denen das Fahrzeug lenkt, sind dort nicht frei (im Raumschiff Springen und Sprinten).
- **F öffnet das Bordmenü** in jedem Fahrzeug, solange man es nicht anders belegt. Auf Bedrock ist es ein Platz in der Leiste.
- **Passt zur Art der Menüs in `/settings`:** Wer dort Inventare gewählt hat, bekommt nur Inventare, wer Formulare gewählt hat, nur Formulare.
- **Kampfauto:** Beißen hupt nicht mehr. Die Hupe ist eine eigene Aktion (bisher macht die Leertaste beides).
- **Ein Platz bleibt frei** (User, 2026-12-28): Auf Platz 9 liegt das eigene Item, zum Beispiel Essen, und funktioniert ganz normal.

Bestätigt (User, 2026-12-28):

- **Anfangsbelegung Auto und Boot:** Leertaste hupt, im Kampfauto beißt sie und die Hupe liegt auf einem Platz.
- **Schutz vor dem Aussperren:** Liegt das Menü auf keiner Taste, geht es weiter mit `/vehicle`. Dazu ein Knopf „Zurücksetzen“ je Fahrzeugart.

- **Im Menü:** Reiseziel, Tiere, Boxen und Laderaum, Licht, Hupe, Mitflieger, Einpacken. Es zeigt nur, was das Fahrzeug kann.
- **Ein Fahrzeug bleibt, was es ist** (User, 2026-12-29): „Modell wählen“, „Farbe wählen“ und „Fahrzeug holen“ gehören nicht ins Fahrzeugmenü und entfallen. Annahme: Das gilt auch für
  das Menü zu Fuß. Fahrzeuge gibt es an der Werkbank und im Shop, dort kommen die Autos und Boote dazu, umfärben geht mit Farbstoff, Admins nehmen `/give`.
- **Direkt auf den Tasten bleiben** Fliegen, Schießen und der Strahl: Bei offenem Menü kommen keine Bewegungstasten an, das Schiff würde stehen.
- **Von außen öffnen:** Schleichen und Rechtsklick. Rechtsklick allein steigt weiter ein. Einpacken und Laderaum, die heute dort liegen, stehen dann im Menü;
  zweimal schlagen packt weiter ein.
- Baut auf dem Menü auf, das Schiffe schon mit F öffnen (Reiseziele und Tiere).
- **Kompassnadel** (User, 2026-12-29): Der Kompass „Reiseziel“ in Leiste und Menü der Schiffe und Flugzeuge zeigt immer dorthin, wohin gerade geflogen wird. Annahme: Gibt es ein Ziel
  in derselben Welt (Mission, Basis), zeigt er dorthin, sonst in Flugrichtung. Im Mod-Fenster, in der Leiste und im Inventar dreht sich die Nadel, Formular und Chat nennen die Richtung.
- **Ein Ziel für alles** (User, 2026-12-29): Mit `/bases` wählt man auch im Fahrzeug eine Basis, die Nadel zeigt dann dorthin. Dieselbe Auswahl steht im Bordmenü unter „Reiseziel“.
  Basen, Missionen und später Weiteres benutzen denselben Baustein (`compass/Destination`). Annahmen: Es gibt immer nur ein Ziel, das zuletzt gewählte; im Fahrzeug zeigt es
  die Nadel an Bord, zu Fuß der Kompass im Inventar, und beim Ein- und Aussteigen geht es nahtlos weiter. Liegt die Basis auf einem anderen Planeten, bietet ein Raumschiff die
  Reise dorthin an und zeigt nach der Ankunft zur Basis.
- **Nicht überladen** (User, 2026-12-29): wenige Knöpfe, Seltenes eine Ebene tiefer. Die Actionbar zeigt Tempo, beim Fliegen auch die Höhe (User, 2026-12-29).

### Anzeige je Bereich

**Wunsch** (User, 2026-12-29): In `/settings` wählt man für jeden Bereich, wie er erscheint, zum Beispiel Fahrzeuge mit der Leiste, Reiseziele als Formular. Dazu ein Standard
für alles, was nicht eigens gesetzt ist.

- Core bekommt **Bereiche** für Menüs. Ein Plugin meldet einen Bereich an (Name, Symbol), der Spieler wählt „Standard“, Formular, Inventar oder Chat. Bereiche mit eigener
  Art, wie die Leiste der Fahrzeuge, bieten sie zusätzlich an.
- Vorschlag für die Bereiche: Fahrzeug-Bedienung, Reiseziele, Warps, Shop und Handel, Missionen, Party und Freunde, alles andere. Warps folgen wie alle dem Standard
  (User, 2026-12-29).
- Ein Menü wird nur einmal beschrieben (`menu/Menus` in Core), wie es aussieht, entscheidet allein Core. Nach dem Bordmenü stellen alle Projekte ihre alten Menüs darauf um
  (User, 2026-12-29); `MenuDialogs` fällt danach weg.

**Zuerst eine gemeinsame API** (User, 2026-12-28): Ein Fahrzeug sagt nur, was es kann (Aktion, Name, Icon, Zustand). Wie man sie auslöst, ist davon getrennt und für alle
Fahrzeuge gleich: Slotleiste, Menü-Item, Formular, Tasten. Erst danach werden Autos, Boote und Schiffe darauf umgebaut.

**Virtuelle Leiste** (User, 2026-12-28):

- Im Fahrzeug liegt über dem Inventar eine Leiste mit Icons, an denen man erkennt, was auf welchem Platz liegt. Java wählt mit dem Mausrad und klickt rechts, Bedrock tippt
  den Platz an.
- Nur die Anzeige ändert sich, das echte Inventar bleibt unberührt. Nach dem Aussteigen und auch nach einem Absturz ist es deshalb wie vorher.
- In der Actionbar steht nur noch das Tempo, nicht mehr die Werkzeuge.

## Raketen für den Jäger

**Entschieden** (User, 2026-12-28):

- Der Jäger schießt Raketen in die Richtung, in die der Pilot schaut, und sie machen Schaden.
- **Jeder ist angreifbar**, auch Spieler, außer in den geschützten Zonen wie am Spawn. Bisher trifft der Laser nur feindliche Mobs, er gilt dann genauso.
- **Munition** sind Items aus dem Inventar des Piloten.

Annahmen: Munition ist ein eigenes Item zum Craften und im Shop. Raketen sind ein zweites Werkzeug neben dem Laser, mit kurzer Nachladezeit. Blöcke bleiben ganz. In der Lobby trifft weiter nichts.

## Leuchtende Kühe

**Entschieden** (User, 2026-12-28): Das Leuchten der gesuchten Kühe in der Rettungsmission sieht nur, wer die Mission hat. Macht die Party sie zusammen, sehen
es alle Mitglieder.

## `/give`

Nach dem Geben kommt eine Meldung im CyberEnte-Stil mit Name, Anzahl und Empfänger (User, 2026-12-28).

## Fahrzeuge ohne Baumodus abbauen

**Wunsch** (User, 2026-12-28): Fahrzeuge lassen sich überall abbauen, auch wenn der Baumodus (`/build`) aus ist, also auch in der Hauptstation und in den
Schutzzonen. Im Code von Space 0.2.9 hängt das Abbauen nicht am Baumodus, in der Hauptstation im Spieltest mit Auto und Boot geprüft. Offen: UFO und
Raumschiffe, die Schutzzonen auf Mond und Mars und ein echter Client.

## Eigene Items mit der Mod

**Wunsch** (User, 2026-12-28): Auch mit der Java-Mod soll man auf dem Server an die eigenen Items kommen. Dafür gibt es seit Java-Addon 1.0.6
den Reiter „CyberEnte-Server“ im Kreativinventar. Offen: mit einem echten Client auf unseren Servern prüfen, danach nachbessern.

## Addon-Fahrzeuge über Geyser

**Wunsch** (User, 2026-12-28): Bedrock-Spieler sehen auf dem Server die Fahrzeuge des Addons, ohne etwas herunterzuladen. Verhaltenspakete verschickt Geyser
[nicht](https://geysermc.org/wiki/geyser/packs/), eigene Entities gehen aber über seine [API](https://geysermc.org/wiki/geyser/custom-entities) (ab 2.11.0, experimentell).

- Aussehen, Animationen und Töne kommen aus dem Addon ins Bedrock-Pack, das Verhalten bleibt beim Plugin, dazwischen eine kleine Geyser-Erweiterung.
- Zuerst ein Versuch mit einem Auto auf dem Space-Server, das jetzige Modell bleibt als Rückfall. Danach Autos, Boote und Schiffe.
- Was dafür nötig ist, steht in [cars.md von Space](https://github.com/keksgauner/minecraft-cyberente-space/blob/master/docs/concepts/cars.md#bedrock).
- Rückfall (User, 2026-12-28): Geht die eigene Entity nicht, kommt das Modell aus dem Resource Pack, ohne Pack das einfachste, das darf dann schlicht aussehen.
- Offen: Sitz, Lenkung und Räder auf einem echten Bedrock-Gerät.

## Gemeinsame Verträge für alle drei Plugins

**Wunsch** (User, 2026-12-29): Core, CyberEnte und Space sind gleich aufgebaut und fühlen sich im Spiel gleich an. Was einmal beschrieben ist, erscheint als Mod-Fenster,
Formular, Inventar und Chat, und steht von selbst als „nicht eingestellt“ in `/settings`.

**`/settings`** (User, 2026-12-29): erste Seite die globalen Einstellungen, dahinter ein Menü mit mehreren Seiten für gezielte: Bereich anklicken, dann wählen, was gelten soll,
auch die Tastenbelegung je Fahrzeugart. Dort wechselt man auch zwischen den Plugins.

Plan nach der Prüfung des Codes, in dieser Reihenfolge:

| Vertrag | Was | Größe |
|---|---|---|
| Menü | `Menus` in Core bekommt Seiten, die Marke „gewählt“ und Suche. Zurück und Schließen kommen immer von Core und stehen immer unten. Die Art `mod` kommt später dazu, ohne Umbau der Plugins | L |
| Bereich | einmal anmelden, erscheint in `/settings`; Zwischenstand liegt in `feat/menu-areas` | M |
| Einstellung | ein Weg zum Speichern, mit „nicht eingestellt“. Annahme: in der gemeinsamen Datenbank, gilt also auf beiden Servern; bisherige Werte werden übernommen | M |
| Schalter | `Switches` zieht von CyberEnte nach Core, alle drei nutzen dasselbe Menü | M |
| Datei | Einzelne Einstellungen gehören in die `config.json`, eigene Dateien nur für lange Listen (Shop, Missionen). Laden mit Vorlage und eine Regel für falsche Werte, statt fünfmal derselbe Block in Space | S |
| Modul | sicheres Beenden wie in Core: Ein Fehler überspringt nicht den Rest | S |

- **Hilfen in Inventaren** (User, 2026-12-29), überall gleich und über die API in Core: ein **i-Symbol** in der Ecke, das beim Drüberfahren (Bedrock: Antippen) kurz sagt, wofür das
  Inventar da ist, und **blasse, wechselnde Bilder in leeren Plätzen** wie am Schmiedetisch, die zeigen, was hineingehört. Sie sind nur Bilder: Niemand kann sie herausnehmen.
  Annahmen: Die blassen Bilder gibt es nur, wo ein Platz etwas Bestimmtes erwartet (Anzugbank, Verkaufen), nicht im Lager. Sind alle 54 Plätze für Items da (Lager,
  Stationskiste), steht das i im Menü davor.
- **Neue Funktionen** sind überall erst aus (User, 2026-12-29). Was heute an ist, bleibt an.
- **Umbauen lohnt sich** (User, 2026-12-29), wo Code die API nicht nutzt oder eine fehlt. Core gibt deshalb seinen eigenen Schalter-Code (`CoreFeature`, `SwitchSubcommand`) für
  `Switches` auf.
- **Core-Schalter** (Abwägung des Agenten, 2026-12-29): wirken weiter nach einem Neustart. Umschalten im Betrieb hieße, Datenbank und Befehle im Lauf ab- und anzumelden;
  das bringt selten etwas und viele Fehlerquellen. Der Schalter zeigt, ob er sofort oder nach dem Neustart wirkt, so kann ein Modul später einzeln nachziehen.
- **Bewusst nicht vereinheitlicht:** Fenster mit echten Items (Lager, Rucksack, Laderaum, `/invsee`), Datenbankklassen, Missions- und Shop-Dateien.

## Befehle neu ordnen

**Umgesetzt** (ADR-071), entschieden vom User am 2026-12-29. Jeder Befehl gehört zu dem Plugin, zu dem er inhaltlich passt:

| Plugin | Befehle |
|---|---|
| Core | `/server`, `/settings`, `/update` und neu `/core` |
| CyberEnte | alles andere, was heute in Core liegt: `/party`, `/pc`, `/friend`, `/coins`, `/pay`, `/bank`, `/npc`, `/invsee`, `/give`, `/summon` |
| Space | wie bisher |

- **Gleiche Hauptbefehle:** `/core`, `/cyberente` und `/space` haben alle `features`, `features enable|disable <funktion>` und `version`. Das kurze `enable|disable` direkt dahinter entfällt,
  auch bei `/space`. `/cyberente features` schaltet nur noch CyberEnte, `/core features` Core.
- **Ein Fenster für alle Schalter** (User, 2026-12-29): Über `features` kommt man an alles. Es hat Reiter für Core, CyberEnte und Space, jeder Befehl öffnet es beim eigenen Plugin. Die
  Schalter bleiben je Plugin getrennt. Vorschlag für den Aufbau: Gruppen statt einer langen Liste (Reisen, Wirtschaft, Fahrzeuge, Welten …), an und aus sofort erkennbar, beim
  Drüberfahren eine kurze Erklärung, Hinweise wie „wirkt nach Neustart“ und „braucht erst Lobby“, Suche.
- **`/cyberente restart [sekunden|now|cancel]`** gibt es nur dort. `now` startet sofort neu, auch wenn schon ein Countdown läuft.
- **`/item`** mit eigenen Items entfällt, `/give` kann dasselbe wie in Minecraft. Das `/item` von Minecraft bleibt. Texte, Hilfe und Knöpfe, die `/item` nennen, ziehen mit um.
- **`/cyberente update`** entfällt, es gibt nur `/update`.
- **Admin steht im Namen** (User, 2026-12-29): Was in einem Befehl für Spieler nur Admins dürfen, liegt unter `admin`, zum Beispiel `/vehicle admin …`. Reine Admin-Befehle wie `/npc`
  bleiben, wie sie sind.
- **Code am richtigen Ort** (User überlässt die Aufteilung dem Agenten): In Core bleibt, was Space oder mehrere Plugins brauchen: Geld, Party, NPCs, eigene Items, Namen, Inventare je
  Weltgruppe, Netzwerk, Datenbank, Updater. Zu CyberEnte zieht ganz um, was nur dort gebraucht wird: Freunde, `/invsee`, `/summon`, die Blindheit beim Reisen. Tabellen und
  Berechtigungen behalten ihre Namen, Spieler verlieren nichts.

## Kleine Korrekturen

Vom User am 2026-12-29:

- **Lufterzeuger:** kürzerer Text beim Rechtsklick, nur „Der Lufterzeuger läuft.“ Türen bleiben dicht, durch Kupfergitter (Luftleitung) geht die Luft, das passt so.
- **Kurz blind beim Reisen:** soll bei jedem Weltwechsel kommen. Heute ist es anfangs aus und lässt Portale aus. Annahme: Portale zählen künftig mit. Es beginnt etwas vor der Reise und endet wie bisher (User, 2026-12-29); in CyberEnte gebaut.
- **Geschützte Stationen:** Komposter und die übrigen Arbeitsblöcke wie Kessel sollen sich dort benutzen lassen.
- **Krankenstation in der Lobby:** kein rotes Kreuz mehr und eleganter eingebaut, ohne rotes Schild und rote Linie. Man wacht dort weiter nach dem Tod auf.
- **Geliehenes** wie die Gravity Gun verschwindet nicht mehr, wenn man aus Versehen Q drückt. Es bleibt im Inventar, solange die Mission läuft.
- **Schwere Fracht in Schutzzonen:** Container dürfen hinein (User, 2026-12-29), Monster bleiben draußen.
- **Rettungsschiff und Frachter** schießen mit Linksklick einen schwachen Laser (User, 2026-12-29), 1,5 statt 4 Herzen Schaden.
- **Flaggen in Schutzzonen** (User, 2026-12-29): aufhängen und abnehmen nur im Baumodus (`/build`).
- **`/give` mit falschem Item** (User, 2026-12-29): nur der kurze Fehler, keine Liste mit allem, was möglich ist.
- **Rakete startet nicht** (User, 2026-12-29), etwa in Schutzzonen: Klickgeräusch und kurz ein rotes X vor dem Piloten, ohne lange Wartezeit. Der Text kommt nur ab und zu dazu.
- **Mehr Reichweite** (User, 2026-12-29): Raketen 120 statt 60 Blöcke, Laser des Jägers 80 statt 40, von Rettungsschiff und Frachter 50 statt 30.
- **Voreingestellt an** (User, 2026-12-29): Party am Namen, Grenze geschützter Zonen, kurz blind beim Reisen. Wer es selbst ausgeschaltet hat, behält das.
- **Kurz blind beim Reisen** (User, 2026-12-29) beginnt schon etwas vor der Reise (Annahme: eine halbe Sekunde) und endet wie bisher. Gilt für Befehle, Schiffe und Lobby.
- **Gravity Gun ohne Ziel:** Rechtsklick schickt nur einen kurzen Strahl los, ohne Text.
- **Strahl der Gravity Gun:** geht von der Hand zur Kiste, nicht mehr schräg an der Hand vorbei.
- **Laser Gun:** macht auch bei wilden Tieren Schaden, zum Beispiel bei Mondkühen (User, 2026-12-29). Annahme: nicht bei gezähmten Tieren und Dorfbewohnern.
- **Rechtsklick im Fahrzeug:** Die Bilder der Slotleiste bleiben stehen, statt kurz das echte Item in der Hand zu zeigen.

## Eigene Menüs in Mod und Addon

Wunsch (User, 2026-12-28): Menüs im eigenen Aussehen. Wer die Mod oder das Addon hat, bekommt sie von selbst, alle anderen das Formular. Umstellen geht weiter
in `/settings`. Kommt erst nach der Pause.

**Grundlage:** Alle Menüs laufen schon über Core (`MenuDialogs`, `MenuStyle` mit `dialog`, `chest`, `chat`). Eine vierte Art `mod` gilt damit für alle Menüs von
CyberEnte, Core und Space, ohne sie einzeln umzubauen.

**Aussehen** (User, 2026-12-29): **dunkel mit Türkis**, ein Raumschiff-Bildschirm in den Farben des Logos (Entwurf A).

| Schritt | Was | Aufwand |
|---|---|---|
| 1 | **Core:** gemeinsame Menü-API und Art `mod`. Ohne eigene Wahl ist sie Standard, wenn die Mod sie kann, sonst das Formular. Eine eigene Wahl bleibt. Fehlt die Mod später, kommt das Formular | mittel |
| 2 | **Verbindung zur Mod:** Die Mod meldet beim Beitritt, dass sie Menüs kann. Der Server schickt Titel, Text, Knöpfe, Symbole und Eingabefelder, die Mod nur zurück, welcher Knopf geklickt wurde. Der Server prüft jeden Klick wie beim Chat (nur einmal, nur dieses Menü) | mittel |
| 3 | **Java-Mod:** Fenster im CyberEnte-Stil mit Symbolen, Seiten zum Blättern, Eingabefeldern, Zurück und Tastatur | mittel bis groß |
| 4 | **Bedrock:** Formulare über das Pack anders gestalten (JSON-UI, erkannt am Titel). Zuerst nur ein Versuch: ob das über Geyser auf allen Geräten hält, ist offen. Klappt es nicht, bleibt das Formular | mittel, unsicher |
| 5 | Tests: alte Mod mit neuem Server und umgekehrt, Umstellen, Mod entfernt, falsche Klicks | mittel |

**Eine gemeinsame API (User, 2026-12-28):** Ein Menü wird in Core einmal beschrieben (Titel, Text, Knöpfe mit Symbol, Eingabefelder, Zurück, Aktion) und je Spieler
als Mod-Fenster, Formular, Inventar oder Chat gezeigt. CyberEnte, Core, Space, das Bordmenü (Nr. 23) und andere Plugins benutzen nur diese API, keins baut eigene
Fenster. Sie entsteht aus `MenuDialogs` und `MenuEntry` und gehört zu Schritt 1.

**Reihenfolge** (User, 2026-12-28): Schritt 1, dann das Bordmenü (Nr. 23) darauf, danach 2 und 3 für Java, dann 5, Bedrock zuletzt.

**Bedrock** (User, 2026-12-29): Klappt der Versuch, bekommen alle mit dem Pack das neue Aussehen von selbst. Annahme: Das Inventar-Menü behält das Aussehen von Minecraft.

## Kampf-Sachen für den Weltraum

Wunsch des Users (2026-12-28): Nova verkauft bei „Kampf“ Sachen, die zu Missionen im Weltraum passen, statt Eisenschwert, Bogen und Steak.
Sie haben eigene Fähigkeiten. Wer sie nicht im Shop kauft, wertet an der Werkbank das normale Werkzeug auf.

| Neu | Aus | Vorschlag für die Fähigkeit |
|---|---|---|
| Energieklinge | Eisenschwert | stößt Gegner weg |
| Energieschild | Schild | hält auch Laser auf |
| Laser Gun | gibt es schon | ersetzt Bogen und Pfeile |
| Weltraum-Ration | Steak | sättigt länger |
| Med-Kit | goldener Apfel | heilt sofort, mit Wartezeit |

**Entschieden** (User, 2026-12-29): so bauen, ohne Kampfpanzer, den ersetzt der Kampfanzug. Schutz gegen Laser wird eine seiner Verbesserungen. Werte und Preise setzt der Agent
ausgewogen, änderbar in einer Datei. Auf Bedrock wirken die Fähigkeiten über das Plugin, die Bilder kommen aus dem Pack.

**Nichts aus Eisen bei „Kampf“** (User, 2026-12-29): Die Eisenrüstung ist aus der Vorlage der `shop.json` entfernt. Eisenschwert, Schild, Bogen, Pfeile, Steak und goldener Apfel
gehen, sobald ihr Ersatz da ist. Auf den Servern bleibt die vorhandene `shop.json`, dort sind die Einträge beim Installieren zu entfernen.

### Panzerwagen

**Wunsch** (User, 2026-12-29): ein gepanzerter Wagen, zum Beispiel für den Mond, der dieselben Raketen schießt wie der Jäger. Den Jäger gibt es für die Luft, den Panzerwagen für den Boden.

Annahmen: 2 Plätze, langsamer als andere Autos, hält mehr aus und schützt die Insassen vor einem Teil des Schadens. Rechtsklick schießt Raketen aus dem Inventar, Linksklick einen Laser,
schwächer als beim Jäger. Es gelten dieselben Trefferregeln und Schutzzonen und der Schalter `rockets`. Verkauft wird er in der Marsstation. Kommt mit den Kampf-Sachen.

### Waffen und Strahlen aufrüsten

**Wunsch** (User, 2026-12-29): Waffen und Traktorstrahl lassen sich verbessern. Annahmen: drei Stufen, an der Anzugbank wie beim Kampfanzug, bezahlt mit Coins, Mondkristallen und
Marserz. Die Stufe steht im Item oder im Schiff.

| Was | Wird besser |
|---|---|
| Laser Gun | Schaden, Reichweite, kürzere Pause |
| Gravity Gun | Reichweite, Tempo, schwerere Monster und Fracht |
| Traktorstrahl der Schiffe | Reichweite, Tempo, Anzahl |

## Reihenfolge

Vom Kleinen zum Großen (User, 2026-12-28), aber nie vor dem, was gebraucht wird. Alles umsetzen, am Ende testen, dann auf die Server laden. Was nicht
voneinander abhängt, geht mit mehreren Agenten gleichzeitig.

**Stand:** Nr. 1 bis 22 und 29 sind veröffentlicht und auf beiden Servern installiert (2026-12-28). Als Nächstes kommt die Menü-API (Nr. 30, Schritt 1), dann Nr. 23.

**Geplant**

| Nr. | Inhalt | Größe | Wo | Braucht |
|---|---|---|---|---|
| 1 | [Space Coins als Item](#space-coins-als-item): abheben, einzahlen, als Belohnung | klein | Core, Pack, dann Space | – |
| 2 | Wind für Flaggen: Richtung je Welt | klein | Space | Flaggen in Space |
| 3 | Lichtkegel, Bremslichter und Auspuff für Bedrock auf dem Server | klein | Space, Pack | – |
| 4 | Gravitationslaser und schwere Fracht | mittel | Space, Pack | Stationslager |
| 5 | Auktionshaus und Abholaufträge | mittel | Space | Stationslager |
| 6 | Raumanzug mit Modulen, Anzugbank in der Station; dazu Anzug und Items in der Mod | groß | Space, Pack, Java-Addon | Lufterzeuger |
| 7 | Größere Hauptbasen, Nebenbasen, kaputte Basen mit Beute; dann Mond und Mars einmal neu erstellen | groß | Space | Lufterzeuger, Stationslager, 1 |
| 8 | `/gm 1 @a`: Auswahl wie `@a` und `@p` bei `/gm` erlauben, bisher geht nur ein Spielername (User, 2026-12-28). Die Auswahl gibt es schon bei `/give` in Core | klein | CyberEnte, Core | – |
| 9 | Zeichen für `/god` und `/vanish` in der Tab-Liste und über dem Namen, nur für das Team, also wer `/god` oder `/vanish` benutzen darf. Unsichtbare sieht weiter nur, wer selbst unsichtbar ist, dann aber Figur, Tab-Liste und Namen mit Zeichen (User, 2026-12-28) | klein | CyberEnte, Core | – |
| 10 | [Verlauf der Space Coins](#verlauf): `/coins history` | klein | Core | 1 |
| 11 | [Leuchtende Kühe nur für den Spieler](#leuchtende-kühe) | klein | Space | – |
| 12 | Sichtlinien in `/settings`: Jeder schaltet die blaue Linie der geschützten Zone für sich an oder aus (User, 2026-12-28). Die Meldung beim Betreten bleibt (Annahme). Aus der Linie wird in der Nähe eine Wand aus Partikeln, wie bei der Grenze des Abwehr-Lasers, auch weiter oben in der Luft zu erkennen (User, 2026-12-28) | klein | Space | Schalter `zone_border` |
| 13 | [`/bases`](#landeplätze-startbahn-und-bases) mit Koordinaten und Kompass | klein | Space | 7 |
| 14 | [Missionen für Admins](#missionen-für-admins) | klein | Space | – |
| 15 | [Gravity Gun](#waffen-für-missionen): Gravitationslaser packt und schleudert Monster | klein | Space | 4 |
| 16 | [API für Missionen](#api-für-missionen) und [Scheitern](#missionen-können-scheitern) | mittel | Space | 4 |
| 17 | [Laser Gun](#waffen-für-missionen) für Kampfmissionen | mittel | Space, Pack | – |
| 18 | [Freunde](#freunde): Anfragen, Liste, Nachspringen auf den Server eines Freundes | mittel | Core | – |
| 19 | [Gemeinsame Whitelist](#gemeinsame-whitelist) in der Datenbank | mittel | Core | – |
| 20 | [Gemeinsame API für Fahrzeuge](#gemeinsame-api-für-fahrzeuge) | mittel | Space | 4 |
| 21 | [Raketen für den Jäger](#raketen-für-den-jäger) | mittel | Space, Pack | 4, 20 |
| 22 | [Landeplätze und Startbahn an den Basen](#landeplätze-startbahn-und-bases) | mittel | Space | 7; Startbahn für 24 |
| | **Großes Release:** Gesamttest, Update-Test, neue Hauptversionen, Backup, Installation | | alle | 1–22 |
| 23 | [Bordmenü für Fahrzeuge](#bordmenü-für-fahrzeuge): Bedienung und Belegung wählbar | groß | Space, Core | 20 und Schritt 1 von 30 |
| 32 | [Verkaufen im Shop](#verkaufen-im-shop) (User, 2026-12-28: direkt nach dem Bordmenü) | mittel | Space | 23 |
| 24 | [Flugzeuge](#flugzeuge) | groß | Space, Pack, Java-Addon | 20, 22 |
| 25 | `earth`, `nether`, `end` mit eigener Basis | sehr groß | Space | 7 |
| 26 | Verdania mit eigenem Leiter | sehr groß | Space, Pack | 7 |
| 27 | [Wachen an den Basen](#wachen-an-den-basen) | mittel | Space | 7, 17; nach den Kampf-Sachen |
| 28 | [Rennstrecken](../../../docs/concepts/race-track.md) | sehr groß | Space | Party |
| 29 | Keine Plünderer-Patrouillen und fahrenden Händler auf den eigenen Welten, per Gamerule; `world` bleibt, wie sie ist (User, 2026-12-28) | klein | Core | fertig |
| 30 | [Eigene Menüs in Mod und Addon](#eigene-menüs-in-mod-und-addon), Standard für alle, die sie haben | groß | Core, Java-Addon, Pack, Bedrock-Addon | Schritt 1 vor 23, der Rest danach |
| 33 | [Addon-Fahrzeuge über Geyser](#addon-fahrzeuge-über-geyser), Versuch mit einem Auto | mittel | Space, Pack, Bedrock-Addon | nach 32, zusammen mit 30 |
| 31 | [Kampf-Sachen für den Weltraum](#kampf-sachen-für-den-weltraum) | mittel | Space, Pack | erst nach der Pause; Werte vorher mit dem User |

Ab Nr. 8 neu vom Kleinen zum Großen sortiert (User, 2026-12-28). Ganz zum Schluss kommen die Rennstrecken, wie gewünscht; die Wachen sind vorgezogen (2026-12-29). Für alles, was noch
offen ist, gilt die Reihenfolge in [next-steps.md](../../../docs/next-steps.md).

**Umfang des großen Release** (User, 2026-12-28): alles bis Nr. 22, also auch alle kleinen und mittleren Punkte. Danach ist Pause, Nr. 23 bis 28 beginnen erst auf
Zuruf des Users. Dann ist jede Nummer ein eigenes Update: bauen, testen, veröffentlichen, Backup, installieren.

Der Kreativ-Reiter der Mod ist seit 1.0.6 da und noch am echten Server zu prüfen.

## Umsetzung mit mehreren Agenten

Jeder Agent hat einen eigenen Ordner (`git worktree`) und Branch. Ein Agent ändert nur seine Pakete; gemeinsame Dateien (`messages.json`,
`help.json`, Hauptklasse, `docs/`) nur dort, wo sein Teil hingehört.

| Runde | Agent | Branch | Eigene Pakete |
|---|---|---|---|
| 1 | Einstellungen | Core und CyberEnte `feat/settings` | Core `menu/`, `settings/`; CyberEnte `quickmenu/`, `MenuCommand` |
| 1 | Party | Core `feat/party` | Core `party/`, Anschluss in `network/` |
| 1 | Raumschiffe | Space `feat/ships`, Pack `work/ships` | Space `vehicles/`; Pack: Schiffe |
| 1 | Missionen | Space `feat/missions-3` | Space `missions/` |
| 1 | Shop und NPCs | Space `feat/shop`, Pack `work/npcs` | Space `shop/`, `npc/`; Pack: Skins |
| 1 | Spawn, Warps, Lobby | CyberEnte `feat/spawns`, Space `feat/lobby-home` | CyberEnte `commands/teleport/`, `warps/`; Space `lobby/` |
| 2 | Zusammenführen | – | NPC-Aussehen bei den Leitern, gemeinsame Mission in der Party, Boxen und Gefangene |

**Schnittstellen zwischen den Teilen**

- Skins im Pack: `cyberente:entity/npc/<id>` mit `luna`, `ares`, `orion`, `nova`, `prisoner` (64×64, breites Modell). Space `npc/StationNpc` zeigt sie;
  wer das Pack nicht hat, sieht eine Vanilla-Figur in farbiger Kleidung.
- Schiffe sind `ExtraItems` von Core unter der id aus der Tabelle. Der Shop kennt nur die id.
- Das Missionsziel hängt an `Assignment`, damit eine Party später dasselbe bekommt.

Vor jeder Veröffentlichung: alle Tests (Unit, Servertest auf 26.3, 26.2 und Folia, simulierte Spieler), PRs, Releases und die beiden Live-Server.
