# Nächste Schritte

Stand: 2027-01-01. Nur Plan und Stand; was im Spiel noch zu prüfen ist, steht in [open-checks.md](open-checks.md).
Auf „Was sind die nächsten Punkte?“ gilt diese Liste, je Thema von oben nach unten. Erledigtes entfernen.

Veröffentlicht: CyberEnte **6.0.0**, Core **7.0.0**, Space **3.0.0**, Resource Pack **7.0.0**, Java-Addon **2.5.0**, Bedrock-Addon **2.1.0** (Minecraft 26.3).

## Beim Spielen aufgefallen

Der User spielt und sagt, was nicht passt; hier steht es gesammelt für die spätere Planung. Neue Wünsche unterbrechen die laufende Arbeit nicht. **Was hier offen ist, kommt erst nach den Themen A bis F dran**; nur echte Fehler dürfen dazwischen (User, 2027-01-01).

| Wo | Was | Stand |
|---|---|---|
| Teichrennen | Das geliehene Boot sinkt auf den Grund, niemand kann einsteigen | im Quellcode behoben, kommt nach den Tests mit dem nächsten Update |
| Teichrennen | Das Boot ist ein normales Eichenboot. Es soll ein eigenes 3D-Modell sein: ein Entenboot, das zur Stadt passt | offen |
| Teichrennen | Das Boot liegt falsch ausgerichtet am Steg: Es schaut nach Süden zum Steg, das erste Tor liegt im Osten | offen |
| Teichrennen | Man erkennt nicht, welches Tor als nächstes kommt. Bisher nur grüne Funken über den zwei Bojen und „Tor 2/4“ über der Hotbar. Gewünscht: vor dem Spieler ein Text oder Symbol (zum Beispiel ein Pfeil), das in die Richtung zeigt | offen |
| Teichrennen | Im Ziel groß auf dem Bildschirm: gewonnen und wie lange man gebraucht hat. Dazu „hin und wieder zurück“ (noch klären, ob Strecke oder Rückweg gemeint ist) | offen |
| Teichrennen | Gegeneinander fahren, mit Startsequenz. Bisher fährt jeder allein gegen die Uhr | offen |
| UFO | Der Strahl ist zu dick, er soll schmaler werden (`UfoBeam`, unten 3,5 Blöcke Radius) | offen |
| UFO | Sind die Plätze für Tiere voll, hält der Strahl heute mehrere Mobs unter dem UFO fest. Dann soll es nur noch einer sein | offen |
| Traktorstrahl | Wer darin hängt, soll sich ein Stück hoch und runter schieben lassen, Tiere und Spieler. Für Spieler per Config abschaltbar | offen |
| Aussteigen in der Luft | Kurz vor dem Boden fangen einen heute nur weiße Partikel ab. Dort soll sich kurz ein Fallschirm öffnen | offen |
| Seilbahn, oben | Man kommt schwer in die Gondel und wieder heraus, die Ente des Users passt dort nicht hin. Wunsch: ein kleiner Vorsprung, damit oben mehr Platz ist. Enten und später Haustiere bekommen in der Gondel einen eigenen Platz | offen |
| Wächter | Sie sollen mit Resource Pack ein eigenes 3D-Modell bekommen. Ohne Pack bleiben sie, wie sie sind | offen |
| Nach dem Tod | Man soll aus einer Maschine fallen, die einem neues Leben gegeben hat: erst halb blind, mit Partikeln, dann fällt man heraus und ist wieder da | offen |
| Kopf nach dem Tod | Wer ihn abbaut, bekommt sein Inventar genau so zurück, wie es war: jedes Item am alten Platz, Rüstung angezogen. Rechtsklick öffnet ihn weiter wie bisher. Heute lässt er sich nicht abbauen | offen |
| Creative | Im Creative-Modus kostet nichts Coins oder Items. Drei Schalter für den Server in der `config.json` und mit `/space features`: Coins, Items und Missionen. Braucht eine Mission Items, genügt damit im Creative-Modus der Rechtsklick | offen |
| Shop | Die Symbole vor den Gruppen sind echte Waren, zum Beispiel der Helm des Raumanzugs. Das sieht aus, als würde man genau das kaufen. Jede Gruppe soll ein eigenes Symbol bekommen, das nur für ihre Art steht | offen |
| Mars-Station | Der Mars ist gefährlicher, deshalb bekommt die Station einen Schutzwall und einen Abwehr-Laser. Auf dem Mond hält er Raketen ab, auf dem Mars Gegner. Er schießt etwas weiter als der Bereich, in dem die Wachen kommen | offen |
| Abwehr-Laser | Man stellt ein, worauf er schießt. An den Stationen fest: nur Monster. Wer selbst einen aufstellt, entscheidet es für seinen | offen |
| Schwebender Text | Neues Item: hinstellen, und dort schwebt ein Text. Der Besitzer kann ihn später ändern | offen |
| Modus anzeigen | Eine zusätzliche Leiste oben (Bossbar) zeigt, welcher Modus gerade an ist: `/vanish`, `/build`, später der Admin-Modus und ähnliche. In der Java-Mod dazu ein leuchtender Ring: gelb im Bau-Modus, rot im Admin-Modus | offen |
| Quakophon | Aufrüsten bei Professor Zahnrad, damit man schneller quaken kann: Pause 8, 5, 3, 1 Sekunden, mit jeder Stufe tiefer und lauter. Fremdes Quaken kann jeder in seinen Einstellungen leiser oder ausstellen | offen |
| Töne | In `/settings` ein eigenes Menü „Töne“, in dem jeder die Töne einzeln an- und ausschaltet, auch fremdes Quaken | offen |
| Kisten | Über besonderen Kisten schwebt ein Symbol, das zeigt, was sie sind, wie die Zeichen über den NPCs. Beim Öffnen steht dasselbe Symbol mit seiner Bedeutung im Fenster | offen |
| Stationskiste | **Fehler:** Beim Hineinlegen ruckelt es. Laut Code verschwindet das Item sofort aus dem Inventar, liegt aber erst nach der Antwort der Datenbank in der Kiste, und Klicks dazwischen gehen verloren (`ChestDesk.click`). Besser: sofort anzeigen und Klicks der Reihe nach abarbeiten, die Sicherung gegen Verlust und Verdoppeln bleibt. Dauer auf dem Server noch messen | offen |
| Stationskiste | Den Verlauf (wer hat was hineingelegt oder genommen) sieht nur noch, wer OP ist oder das Recht dafür hat. Heute sehen ihn alle | offen |
| Waffen | Die Spielfigur hält sie wie eine geladene Armbrust: beide Arme nach vorne, die Waffe zeigt dorthin, wo man hinschaut. Heute hängt der Arm nach unten und die Waffe steckt wie ein Item in der Hand. Das Aussehen der Waffen bleibt, es gefällt | offen |
| Waffen | Neue Waffe, die schnell schießt wie eine Maschinenpistole (SMG), im Stil der anderen Waffen | offen |
| Stationen | Mülleimer mit eigenem Modell aufstellen, ein Rechtsklick öffnet `/trash` | offen |
| Upgrade-Bank | Statt des Schilds schweben darüber ein Text und ein Symbol, wie bei NPCs und Kisten | offen |
| Nachtsicht | „auch beim Wärter“ versteht man nicht. Der Text soll sagen, dass Stufe 3 die Dunkelheit aufhebt, die der Wärter (Warden) in der Tiefe macht | offen |
| Raumanzug | Neues Modul, mit dem man im Wasser schneller schwimmt, zum Beispiel für spätere Wasserwelten | offen |
| Waffen in Schutzzonen | Raketen und Fahrzeug-Laser schießen dort heute nicht, es kommt ein rotes X. Man soll auch dort schießen können, ohne X: innen ohne Schaden, von innen nach außen mit Schaden. Noch klären: auch gegen Spieler draußen? Handwaffen treffen von drinnen heute nur Monster | offen |
| Quakenburg | Teichkekse soll man essen können | offen |
| Quakenburg | **Quak-Klicker** am Teich, ein sinnloses kleines Spiel wie Cookie Clicker: Man schlägt auf ein einziges Ding und bekommt mehr Teichkekse. Sie zählen nur als Zahl und kommen nicht ins Inventar | offen |
| Städte | Mission **Briefe austragen**: In Quakenburg und später in der CyberEnten-Stadt wirft man Briefe in die Briefkästen | offen |
| Quakenburg | **Fehler:** Die Briefkästen sind Bienenstöcke, deshalb zeigt InteractionVisualizer daran Honig und Bienen an. In der Stadt ausblenden oder einen anderen Block nehmen | offen |
| Hilfe | Die Bücher der Hilfe sollen viel besser gruppiert sein: mehrere Abschnitte je Buch, das Wichtigste zuerst und auf einen Blick, kein Fließtext | offen |
| Upgrade-Bank | „Du hast nichts dabei, was sich hier ausbauen lässt. Hilfe: `/cyberente help suit`“: Der Befehl steht nur da, man kann ihn nicht anklicken. Gilt für alle Texte, in denen ein Befehl steht | offen |
| Quakenburg | Rechtsklick auf ein Schild sagt „Hier ist alles geschützt. `/build` …“, obwohl man nur lesen will | im Quellcode behoben, kommt nach den Tests mit dem nächsten Update |

## Reihenfolge

Nach Themen sortiert (User, 2027-01-01). **Innerhalb eines Themas von oben nach unten,** eins nach dem anderen. **Die Themen laufen nebeneinander,** solange sie sich nicht
in die Quere kommen, höchstens 4 Agenten. Neue Themen, wo es passt, als API oder mit Factory bauen,
damit sich später leicht etwas ergänzen lässt (User, 2027-01-01). Was fertig ist, kommt gesammelt ins nächste Update: erst alle Tests, dann Release, dann gleich auf die Server.

### A. Server und Technik

1. **Warnung bei unpassenden Versionen** und die kleinen Funde der Code-Prüfung: gebaut, kommen mit dem nächsten Update. Dazu lassen sich Lasergewehr, Bohrer und Bergbaulaser wieder an der
   Werkbank herstellen, und das Med-Kit heilt auf Bedrock auch beim Tippen in die Luft.
2. **[Minecraft 26.4](minecraft-26.4.md) vorbereiten:** Plugins gegen die Beta testen, Java-Mod und Packs anpassen. Die Server wechseln erst, wenn der User Bescheid sagt.
3. **Umbau** ([Funde](findings.md)): gemeinsamer Ablauf für das Bauen in Welten, Platz der Seitenleiste über Core, große Klassen teilen (`Car`, `Fleet` und `Ship` erst nach Thema D1),
   Tauschgeschäfte zusammenlegen.
4. **Tokens sparen:** große Doku nach Themen teilen, kurze Testausgaben, Skill `cyberente`.

### B. Space Station und Spiele

1. **Zeichen über jedem NPC** und **Münze hinter jedem Betrag:** gebaut, kommen mit dem nächsten Update (Core 7.1.0, Space 3.1.0, Pack 7.1.0), auch für Bank und Auktionator.
2. **[Größere Space Station](concepts/space-station.md):** gebaut, wird beim nächsten Update angebaut. Offen: Tafel mit neuen Angeboten in der Handelshalle.
3. **Fridolins Führung** (User, 2027-01-01): Rechtsklick überspringt einen Halt, Schlagen bricht ab, beides nach einer Nachfrage. Beim nächsten Mal geht es beim letzten Halt weiter
   oder bei einem, den man wählt. Gebaut, kommt mit dem nächsten Update.
4. **[Runden mit Einsatz](concepts/game-modes.md)** in Lucky Block und Zufallsrezepten.
5. **[Tutorial](concepts/tutorial.md):** Kamerafahrten und kleine Aufgaben, braucht die neue Station.

### C. Basen

1. **[Lagerkisten und Belohnungen ins Lager](concepts/base-storage.md):** zugeordnete Kisten, Missionen zahlen ohne Rückweg aus.
2. **`/build` als Admin-Modus** mit Items: Kisten, Schutzbereich, Landeplätze, Figuren.
3. **[Eigene Basen](concepts/base-storage.md)** mit `/bases admin`, Warp und Missionsleiter, baut auf 1 und 2 auf.

### D. Fahrzeuge und Verkehr

1. **Parkhilfe für Raumschiffe** (User, 2027-01-01): gebaut, kommt mit dem nächsten Update. Nicht für Flugzeuge.
2. **Öffentliche Verkehrsmittel** (Idee, User, 2027-01-01, **ganz hinten**): zum Beispiel Bus, Zug, eventuell Flugzeug. Einige Strecken entstehen von selbst, weitere legen Admins in einem
   eigenen Menü an. Braucht vorher ein Konzept.

### E. Bedrock

1. **Menüs** über das Pack weiter gestalten, sobald `bedrockForms` auf echten Geräten geprüft ist.

### F. Deploy-Server und Webseite

1. **Interner Deploy-Server** im PrivateGSM-Netz mit **Dokploy** (User, 2027-01-01). Plan für Ort, Netz und Zugang zuerst dem User zeigen (Skill `privategsm-netzwerk`).
   Wunsch zum Ort (User, 2027-01-02): dort, wo das Panel läuft. Vorschlag: derselbe Host `pve01`, aber eine eigene VM neben dem Panel.
   **Was dort laufen soll** (User, 2027-01-02): beide Discord-Bots, die Webseiten discord.privategsm.de und cookieplanet.de und das Panel. Auf dem bisherigen Server (`cs1`) bleiben der frps-Tunnel und die
   Projekte „serviceio“ und „quick-deployments“. Jeder Umzug braucht eine eigene Freigabe, das Panel kommt als Letztes.
2. **[Webseite cookieplanet.de](concepts/website.md)** (User, 2027-01-01, **ganz hinten**): pausiert, ein Anfang liegt im Ordner `minecraft-cyberente-website`.

### Später: größere Wünsche vom 1. Januar 2027

Erst nach A bis F, zusammen mit dem, was [beim Spielen aufgefallen](#beim-spielen-aufgefallen) ist.

1. **Eine Tasche für alle Coins auf dem Space-Server** (User, 2027-01-01): Lobby, Planeten und alle Spielmodi teilen sich die Coins, auch die Autorennen. Die Bank gleicht nur noch zwischen
   den Servern aus. Ein eigener Server für Rennen entfällt, er bräuchte eine eigene Lobby. Vor dem Umbau klären, was mit den Coins passiert, die heute in den Modi liegen.
2. **Keine Luft auf Mond und Mars** (User, 2027-01-01): Bisher ändert fehlende Luft nur die Schwerkraft. Künftig:
   - Wer ohne Raumanzug nach draußen geht, erstickt in der Schutzzone noch nicht, sieht aber groß auf dem Bildschirm eine Warnung.
   - Verlässt er die Schutzzone, geht die Luft nach und nach aus wie unter Wasser, danach nimmt er Schaden, bis er stirbt.
   - Mit Raumanzug passiert nichts. Räume mit Luft bleiben sicher.
3. **Zweiter Ring um die Schutzzonen** (User, 2027-01-01): Auch dort kann niemand bauen, Schaden bekommt man aber schon. Passt zu Punkt 2.
4. **Alle Fahrzeuge wie das Aufzieh-Entchen** (User, 2027-01-01): Autos, Flugzeuge und Raumschiffe.
   - Das Item bleibt im Inventar, ein Rechtsklick stellt das Fahrzeug hin oder packt es ein. Ohne Item im Inventar gibt es kein Fahrzeug, so hat jedes immer einen Besitzer.
   - Loggt sich der Besitzer aus, verschwindet es, beim Einloggen steht es wieder dort. Die Regel „nach 30 Minuten frei für alle“ entfällt.
   - Nur der Besitzer fährt und fliegt, auch die Party nicht mehr. Besitzer ist, wer das Item hat: Zum Übergeben packt man das Fahrzeug ein und gibt oder wirft das Item weiter.
   - Admins stellen Fahrzeuge und andere Objekte ohne Besitzer auf und löschen sie wieder per Befehl.
   - Vorschläge, noch zu bestätigen: Mitfahrer werden beim Ausloggen sicher abgesetzt; Ladung bleibt gespeichert; ist der Platz beim Einloggen belegt, gilt der nächste freie; beim Tod bleibt
     das Item beim Besitzer.
5. **Obergruppen bei `/warp`** (User, 2027-01-01): zum Beispiel „Mond“, darunter wählt man im Menü die Bases auf dem Mond aus.
6. **`/bases` nach Welten** (User, 2027-01-01): Zuerst stehen nur die Bases der Welt da, in der man gerade ist. Ein Knopf „Andere Welten“ führt zu den übrigen.
7. **Neue Bases durch Missionen finden** (User, 2027-01-01), hängt mit 5, 6 und Thema C zusammen:
   - Spieler finden sie nur durch Missionen: etwas dorthin bringen, dabei erfährt man den Ort, oder eine Geschichte, in der man etwas bekämpft und dabei die Base entdeckt.
   - Städte wie Quakenburg und die CyberEnten-Stadt liegen weiter auseinander, damit es etwas zu erkunden gibt. Den Anfang machen Erkundungsmissionen: Sie führen zum Beispiel zur CyberEnten-Stadt.
   - Im Creative-Modus und für Admins zeigen `/warp` und `/bases` alle Bases, und man kommt überall hin.
   - Noch klären: ob eine gefundene Base danach auch im Survival bei `/warp` steht.
8. **Mehr Erze auf Mond und Mars** (User, 2027-01-01): Unter der Erde sollen es wesentlich mehr sein.
9. **Großer Bohrer als Fahrzeug** (User, 2027-01-01): Man stellt ihn hin, steigt ein und baut damit richtig ab, wie ein Schiff zum Graben. Er hat Laderaum und lässt sich aufrüsten. Folgt den Regeln aus Punkt 4.

### G. Haustiere

1. **Haustiere** (Idee, User, 2027-01-01, **am Ende der Liste**), braucht vorher ein Konzept:
   - Man zähmt zum Beispiel einen Hasen, der einen dann begleitet. Je nachdem, wie man ihn ausbildet oder aufwertet, kämpft er selbst (schießt zum Beispiel Pfeile) oder
     transportiert Sachen.
   - Eigenes Menü: wegschicken, zu sich rufen, zwischen mehreren Haustieren wechseln, aufwerten.
   - Eigene API: Arten, Fähigkeiten und Aufwertungen lassen sich einzeln ergänzen (Factory), auch von anderen Plugins.
   - Eine eigene Base nur für Tiere: dort zähmt, rüstet und verbessert man sie.
   - In der Gondel der Seilbahn haben Haustiere und Enten einen Platz.
   - Ein Haustier lässt sich mit allem, was es kann, in ein Ei legen und anderen geben.

### H. Server entdecken

1. **Entdecker-Fortschritt** (Idee, User, 2027-01-01, **ganz am Ende der Liste**), braucht vorher ein Konzept:
   - Eine Prozentzahl zeigt, wie viel man vom Server schon kennt, dazu eine Übersicht. Manches bleibt darin versteckt, bis man es findet.
   - Punkte gibt es für Neues: Orte besuchen, lange durch unbekanntes Gebiet laufen, Advancements, zum ersten Mal etwas kaufen. Bekanntes zählt nicht noch einmal.
   - Spieler sehen, ob etwas für sie neu ist.
   - **Eigene Erfolge auf dem Space-Server** (User, 2027-01-01): eine eigene Karte mit allen Erfolgen, wie die Fortschritte in Minecraft. Jeder Erfolg gibt Erfahrung. Getrennt von den
     Fortschritten von Minecraft.
   - Easter Eggs passen dazu, sind aber noch nicht geplant.

### I. Rennstrecken

1. **Schönere Strecken für die Autorennen** (User, 2027-01-01, **ganz unten auf der Liste**), jede mit eigenem Thema. Grundideen, ähnliche können folgen:
   - **Sci-Fi-Stadt:** Man fährt zwischen Hochhäusern hindurch, rechts und links stehen Gebäude.
   - **Mars:** Die Strecke führt durch einen Tunnel.

### J. AGB beim ersten Join

1. **AGB bestätigen** (User, 2027-01-01, **ganz hinten**): Wer zum ersten Mal auf den Server kommt, bestätigt die AGB der Webseite. Braucht die Webseite (F2) und deren Text.

### K. Eigene Stationen für Spieler

1. **Eigenes Schutz-System mit `/station`** (User, 2027-01-01, **ganz am Ende, nur gemerkt**), braucht vorher ein Konzept:
   - Jeder Spieler kann sich selbst eine Base erstellen und dort viel selbst bauen. Bauen dürfen nur er und seine Freunde.
   - Er stellt ein, ob andere darauf landen dürfen.
   - Ein Menü als Inventar für alles, mit Freunden: hinzufügen und festlegen, wer mitbauen darf.
   - Admins haben unter `/station` einen eigenen Teil mit Admin-Modus und können damit in fremden Basen bauen.
   - Auch Bases von Spielern muss man erst entdecken: Man fliegt selbst hin, sie stehen nicht einfach bei `/warp`.
   - Oder der Besitzer schaltet beim Auktionator **Werbung**: Dort findet man Shops anderer Spieler und teleportiert sich hin.
   - Noch klären: Verwaltet man sie mit `/base` (zuletzt genannt) oder `/station`?
   - Abgrenzen zu Thema C: Dort geht es um Basen, die Admins anlegen.

### L. CyberEnten-Stadt

1. **[CyberEnten-Stadt](concepts/cyberente-city.md)** (User, 2027-01-01): zweite Entenstadt auf Verdania im Sci-Fi-Stil, mit Wolkenkratzern, Zügen, fliegenden Autos, Ausstellung, Museum und Parks.
   Im Konzept stehen bisher nur die Wünsche.

**Zurückgestellt,** wird gerade nicht geplant: weitere Planeten (Saturn, Vulkanplanet, Aquaria, [Konzept](concepts/space.md)).

**Beim User**
- Seit 2027-01-01 live, im Spiel ansehen: Enten und Küken auf Bedrock, Space Station mit Spielecke, Quakenburg (`/warp quakenburg`), die Bewegung der 3D-Waffen auf Java und Bedrock, `/space features` und der NPC der Space Station auf Bedrock.
- Auf Bedrock ansehen: Turm des Panzerwagens, lange Hinweise in Menüs (Knopf „Erklärungen“).
- **Schlüssel für Updates sichern:** `release-signing.pem` und das Passwort getrennt aufbewahren, Passwort danach auf der VM löschen ([Anleitung](release-signing.md)).
  Seit 2027-01-01 ist jedes Release signiert. `requireSignature` bleibt auf den Servern aus (User, 2027-01-01).
