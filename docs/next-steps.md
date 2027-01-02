# Nächste Schritte

Stand: 2027-01-02. Nur Plan und Stand; was im Spiel noch zu prüfen ist, steht in [open-checks.md](open-checks.md).
Auf „Was sind die nächsten Punkte?“ gilt diese Liste, je Thema von oben nach unten. Erledigtes entfernen.

Veröffentlicht: CyberEnte **6.2.0**, Core **7.2.0**, Space **3.3.0**, Resource Pack **7.2.0**, Java-Addon **2.6.0**, Bedrock-Addon **2.1.0** (Minecraft 26.3).

## Stufen

Entschieden vom User am 2027-01-02. **Mehrere Stufen zusammen bauen, am Schluss alles testen, dann ein Update** auf die Server und berichten. 1 bis 8 sind mit Space 3.3.0 fertig, 9 bis 15 kommen noch, von klein nach groß. Echte Fehler dürfen dazwischen, neue Wünsche kommen in die passende spätere Stufe. Details stehen in der [Tabelle](#beim-spielen-aufgefallen) und bei den [Themen](#themen).

| Stufe | Inhalt |
|---|---|
| **9. Mond und Mars neu** | beide Welten neu mit besseren Basen und mehr Erzen, Mars mit Zaun, Abwehr-Laser mit wählbaren Zielen, keine Luft, zweiter Ring um Schutzzonen |
| **10. Fahrzeuge** | alle als Item mit festem Besitzer, großer Bohrer |
| **11. Coins und Entdecken** | eine Tasche für alle Coins, `/warp` und `/bases` nach Welten, Bases durch Missionen finden, Entdecker-Fortschritt und eigene Erfolge (H) |
| **12. CyberEnten-Stadt** | die Stadt auf Verdania (L) mit Zügen (D1) und Rennstrecken (I) |
| **13. Haustiere** | G |
| **14. Bases von Spielern** | `/base` mit Freunden und Werbung (K) |
| **15. Webseite** | cookieplanet.de mit Verwaltung und Chat (F2), AGB beim ersten Join (J) |

**Nebenher, ohne feste Stufe:** Deploy-Server (F1, später als LXC, bis dahin nur planen), Minecraft 26.4, Umbau und Doku (A), Menüs auf Bedrock (E).

### Nach der Pause zuerst

Entschieden vom User am 2027-01-02:

- **Kopf nach dem Tod:** Für den Rechtsklick gilt dieselbe Regel wie fürs Abbauen: 30 Minuten lang nur der Besitzer und, wenn er es erlaubt, seine Party.
- **Runden mit Einsatz:** Alle fangen mit leeren Händen an, je nach Spielmodus.
- **Startpaket:** einmal für jeden, der das Tutorial gemacht hat. Wer alles überspringt, bekommt keins.
- **Deploy-Server:** später als LXC statt VM, bis dahin nur planen.

Fertig gebaut, aber noch in keinem Release (Branches auf GitHub):

- **Stufe 11** auf `feat/coins-and-discovery` in Core, CyberEnte und Space: eine Tasche für alle Coins, `/warp` und `/bases` nach Welten, Bases entdecken. Es fehlen der Entdecker-Fortschritt und die eigenen Erfolge.
  **Achtung:** Danach gibt es kein Zurück auf Core 7.2, sonst verdoppeln sich die Coins. Vorher die Datenbank sichern und beide Server zusammen aktualisieren.
- **Stufe 9** auf `feat/planets` in Space: mehr Erze, neue Stationen auf Mond und Mars, Abwehr-Laser, keine Luft, zweiter Ring. Nicht gelaufen: die Gruppe `town` auf Folia und alle Gruppen zusammen.
  Mond und Mars entstehen mit dem Release neu (Backup davor).

Beim Zusammenführen stoßen beide in `help.json`, `messages.json`, `shards.json` und `docs/features/stations.md` aneinander.

Noch zu beheben: Auf Folia kommt im Servertest beim Tippen auf Fridolin während der Führung manchmal kein Menü (`BedrockTownChecks`, „Diesen Halt überspringen“), Ursache offen.

**Entschieden zu Stufe 9 und 11** (User, 2027-01-02), in den Branches noch anzupassen:

- **Keine Luft:** Der Helm reicht. Wer nicht den ganzen Raumanzug trägt, ist draußen langsamer.
- **Mars-Festung:** Die Tore bleiben offen, die Wächter halten die Monster ab.
- **Keine Luft, zweiter Ring und Abwehr-Laser** sind mit dem Release gleich an.
- **Bases entdecken:** Alle fangen bei null an, auch wer schon auf dem Server war.
- **`/bases admin`** zeigt Admins alle Bases, auch die von Spielern (Stufe 14), und bringt sie per Klick hin. `/warp` und `/bases` zeigen jedem nur Entdecktes, auch Admins.

### Entscheiden nach dem Update

Gebaut ist jeweils die erste Variante, bis der User anders entscheidet.

- **„Letzter Überlebender“:** Wer wartet, bis die Zeit um ist, teilt den Topf, oder die Startinsel zerfällt nach und nach?
- **Neue Runden:** nur auf der Tafel und im Menü, oder auch im Chat?
- **Eigene Basis löschen:** Heute bleiben Gebäude, Figuren, Landeplätze und die Zuordnung der Lagerkisten. Sollen außer den Gebäuden alle mit weg?
- **Traktorstrahl:** Der Pilot schiebt den, der darin hängt, hoch und runter. Oder soll man sich selbst bewegen?
- **Briefkästen:** heute leere Bücherregale. Reicht das, oder bekommen sie ein eigenes Modell?
- **Laser-SMG:** eigener Ton statt der Töne von Minecraft?
- **`/god`:** auch oben in der Leiste anzeigen?

## Beim Spielen aufgefallen

Der User spielt und sagt, was nicht passt; hier steht es gesammelt für die spätere Planung. Wann was drankommt, sagen die [Stufen](#stufen).

| Wo | Was | Stand |
|---|---|---|
| Mars-Station | Der Mars ist gefährlicher, deshalb bekommt die Station einen Zaun als Schutzwall und einen Abwehr-Laser. Auf dem Mond hält er Raketen ab, auf dem Mars Gegner. Er schießt etwas weiter als der Bereich, in dem die Wachen kommen | offen |
| Abwehr-Laser | Man stellt ein, worauf er schießt. An den Stationen fest: nur Monster. Wer selbst einen aufstellt, entscheidet es für seinen | offen |
| Raumschiffe | Läuft gerade etwas, zum Beispiel das Hochziehen, leuchtet sein Item in der Leiste, bis es vorbei ist (Stufe 10) | offen |
| NPCs in den Basen | Jeder NPC bekommt einen eigenen Bereich, den man schon von Weitem am Aussehen erkennt, je nach seiner Gruppe (Stufe 9, vor dem Release der neuen Stationen) | offen |

## Themen

Die Einzelheiten zu den [Stufen](#stufen). Was sich nicht in die Quere kommt, läuft nebeneinander, höchstens 4 Agenten. Neues, wo es passt, als API oder mit Factory bauen, damit sich
später leicht etwas ergänzen lässt (User, 2027-01-01).

### A. Server und Technik

1. **[Minecraft 26.4](minecraft-26.4.md) vorbereiten:** Plugins gegen die Beta testen, Java-Mod und Packs anpassen. Die Server wechseln erst, wenn der User Bescheid sagt.
2. **Umbau** ([Funde](findings.md)): gemeinsamer Ablauf für das Bauen in Welten, Platz der Seitenleiste über Core, große Klassen teilen (`Car`, `Fleet` und `Ship` nach der Parkhilfe, jetzt möglich),
   Tauschgeschäfte zusammenlegen.
3. **Tokens sparen:** große Doku nach Themen teilen, kurze Testausgaben, Skill `cyberente`.

### D. Fahrzeuge und Verkehr

1. **Öffentliche Verkehrsmittel** (Idee, User, 2027-01-01, **ganz hinten**): zum Beispiel Bus, Zug, eventuell Flugzeug. Einige Strecken entstehen von selbst, weitere legen Admins in einem
   eigenen Menü an. Braucht vorher ein Konzept.

### E. Bedrock

1. **Menüs** über das Pack weiter gestalten, sobald `bedrockForms` auf echten Geräten geprüft ist.

### F. Deploy-Server und Webseite

1. **Interner Deploy-Server** im PrivateGSM-Netz mit **Dokploy** (User, 2027-01-01). Plan für Ort, Netz und Zugang zuerst dem User zeigen (Skill `privategsm-netzwerk`).
   Wunsch zum Ort (User, 2027-01-02): dort, wo das Panel läuft. Derselbe Host `pve01`, als eigener LXC nur für Deploy (User, 2027-01-02).
   **Was dort laufen soll** (User, 2027-01-02): beide Discord-Bots, die Webseiten discord.privategsm.de und cookieplanet.de und das Panel. Auf dem bisherigen Server (`cs1`) bleiben der frps-Tunnel und die
   Projekte „serviceio“ und „quick-deployments“. Jeder Umzug braucht eine eigene Freigabe, das Panel kommt als Letztes.
   Danach läuft der Verkehr zwischen Bots, Webseiten und Panel nur noch intern. Zugänge von `cs1` zum Panel, die dann niemand mehr braucht, schließen.
2. **[Webseite cookieplanet.de](concepts/website.md)** (User, 2027-01-01, **ganz hinten**): pausiert, ein Anfang liegt im Ordner `minecraft-cyberente-website`. Mit Verwaltung beider Server und Chat.

### Später: größere Wünsche vom 1. Januar 2027

1. **Eine Tasche für alle Coins auf dem Space-Server** (User, 2027-01-01): Lobby, Planeten und alle Spielmodi teilen sich die Coins, auch die Autorennen. Die Bank gleicht nur noch zwischen
   den Servern aus. Ein eigener Server für Rennen entfällt, er bräuchte eine eigene Lobby. Was heute in den Modi liegt, wird zusammengezählt.
2. **Keine Luft auf Mond und Mars** (User, 2027-01-01): Bisher ändert fehlende Luft nur die Schwerkraft. Künftig:
   - Wer ohne Raumanzug nach draußen geht, erstickt in der Schutzzone noch nicht, sieht aber groß auf dem Bildschirm eine Warnung.
   - Verlässt er die Schutzzone, geht die Luft nach und nach aus wie unter Wasser, danach nimmt er Schaden, bis er stirbt.
   - Mit Helm passiert nichts, ohne den ganzen Raumanzug ist man aber langsamer. Räume mit Luft bleiben sicher.
3. **Zweiter Ring um die Schutzzonen** (User, 2027-01-01): Auch dort kann niemand bauen, Schaden bekommt man aber schon. Passt zu Punkt 2.
4. **Alle Fahrzeuge wie das Aufzieh-Entchen** (User, 2027-01-01): Autos, Flugzeuge und Raumschiffe.
   - Das Item bleibt im Inventar, ein Rechtsklick stellt das Fahrzeug hin oder packt es ein. Ohne Item im Inventar gibt es kein Fahrzeug, so hat jedes immer einen Besitzer.
   - Loggt sich der Besitzer aus, verschwindet es, beim Einloggen steht es wieder dort. Die Regel „nach 30 Minuten frei für alle“ entfällt.
   - Nur der Besitzer fährt und fliegt. Die Party darf mitfahren und auf ihren Plätzen schießen. Besitzer ist, wer das Item hat: Zum Übergeben packt man das Fahrzeug ein und gibt oder wirft das Item weiter.
   - Admins stellen Fahrzeuge und andere Objekte ohne Besitzer auf und löschen sie wieder per Befehl.
   - Beim Tod bleibt das Item beim Besitzer.
   - Vorschläge, noch zu bestätigen: Mitfahrer werden beim Ausloggen sicher abgesetzt; Ladung bleibt gespeichert; ist der Platz beim Einloggen belegt, gilt der nächste freie.
5. **Obergruppen bei `/warp`** (User, 2027-01-01): zum Beispiel „Mond“, darunter wählt man im Menü die Bases auf dem Mond aus.
6. **`/bases` nach Welten** (User, 2027-01-01): Zuerst stehen nur die Bases der Welt da, in der man gerade ist. Ein Knopf „Andere Welten“ führt zu den übrigen.
7. **Neue Bases durch Missionen finden** (User, 2027-01-01), hängt mit 5, 6 und Thema C zusammen:
   - Spieler finden sie nur durch Missionen: etwas dorthin bringen, dabei erfährt man den Ort, oder eine Geschichte, in der man etwas bekämpft und dabei die Base entdeckt.
   - Städte wie Quakenburg und die CyberEnten-Stadt liegen weiter auseinander, damit es etwas zu erkunden gibt. Den Anfang machen Erkundungsmissionen: Sie führen zum Beispiel zur CyberEnten-Stadt.
   - Alle Bases sehen und überall hinkommen: nur Admins über `/bases admin` (User, 2027-01-02).
   - Eine gefundene Base steht danach auch im Survival bei `/warp`.
8. **Mehr Erze auf Mond und Mars** (User, 2027-01-01): Unter der Erde sollen es wesentlich mehr sein. Beide Welten werden dafür neu erstellt, mit besseren Basen (User, 2027-01-02).
   Backup davor, Bauten dort gehen verloren.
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

1. **Eigenes Schutz-System mit `/base`** (User, 2027-01-01, **ganz am Ende, nur gemerkt**), braucht vorher ein Konzept:
   - Jeder Spieler kann sich selbst eine Base erstellen und dort viel selbst bauen. Bauen dürfen nur er und seine Freunde.
   - Er stellt ein, ob andere darauf landen dürfen.
   - Ein Menü als Inventar für alles, mit Freunden: hinzufügen und festlegen, wer mitbauen darf.
   - Admins haben unter `/base` einen eigenen Teil mit Admin-Modus und können damit in fremden Basen bauen.
   - Auch Bases von Spielern muss man erst entdecken: Man fliegt selbst hin, sie stehen nicht einfach bei `/warp`.
   - Oder der Besitzer schaltet beim Auktionator **Werbung**: Dort findet man Shops anderer Spieler und teleportiert sich hin.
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
