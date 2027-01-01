# Nächste Schritte

Stand: 2027-01-01. Nur Plan und Stand; was im Spiel noch zu prüfen ist, steht in [open-checks.md](open-checks.md).
Auf „Was sind die nächsten Punkte?“ gilt diese Liste, Gruppe für Gruppe. Was in einer Gruppe steht, geht parallel. Erledigtes entfernen.

Veröffentlicht: CyberEnte **5.3.4**, Core **6.1.0**, Space **2.10.0**, Resource Pack **6.6.0**, Java-Addon **2.3.0**, Bedrock-Addon **2.1.0** (Minecraft 26.3).

## Reihenfolge

Vom User am 2027-01-01 in drei Gruppen geordnet. Eine Gruppe ist fertig, bevor die nächste beginnt.

**Gruppe 1 – jetzt**
- **Servertests schneller:** Gruppen auf mehrere Server verteilen, ohne einen Test zu streichen. Space zuerst (rund 14 Minuten), dann CyberEnte und Core.
- **Tokens sparen:** große Doku nach Themen teilen, kurze Testausgaben, Skill `cyberente`.
- **3D-Enten auf Bedrock,** danach **Küken** in Quakenburg ([Konzept](concepts/duck-town.md)).
- **[Spielmodi](concepts/game-modes.md)** sind in Core und CyberEnte gebaut: noch veröffentlichen, zusammen mit dem Umzug nach Space.
- **[Zufallsrezepte](concepts/game-modes.md#zufallsrezepte)** als eigener Modus mit NPC Tilda, erscheint zusammen mit den Spielmodi.
- **Befehle zusammenlegen** (User, 2027-01-01): Spielmodi unter `/game` (`lucky`, `recipes`, `race`, `leave`), Verwaltung unter `/game recipes admin`.
  `/town` wird `/bases quakenburg`, `/miss` wird `/mis`, statt `/money` heißt es überall `/coins`. Die alten Befehle gehen weiter, werden aber nicht mehr genannt.
- **Menü je Basis** (User, 2027-01-01): `/bases <name>` öffnet für jede Basis eine kurze Einführung, Kompass und Koordinaten, Warp und was es dort gibt (Shop, Lager,
  Betten, Landeplätze, Missionen). Führungen gibt es dort nicht, die gehören ins [Tutorial](concepts/tutorial.md); Fridolins Rundgang bleibt. Auch die Space Station zählt als eigene Basis. Die Einführungstexte hat der User gelesen.
- **Umzug nach Space:** die [Lucky-Block-Inseln](concepts/lucky-islands.md) als neue Welt. Brote und Cola sind aus CyberEnte entfernt und kommen dann von Space.
- **Space Station** als Hauptwelt ist gebaut: veröffentlichen, danach alle Welten des Space-Servers neu erstellen ([Konzept](concepts/game-modes.md#space-station-statt-lobby)).
- **Bedrock-Menüs** über das Pack weiter gestalten, sobald `bedrockForms` auf echten Geräten geprüft ist.

- **Runden mit Einsatz** in Lucky Block und Zufallsrezepten, direkt nach dem nächsten Release ([Konzept](concepts/game-modes.md)).
- **[Lagerkisten, eigene Basen und Belohnungen ins Lager](concepts/base-storage.md)** (User, 2027-01-01): zugeordnete Kisten, `/bases admin`, Missionen zahlen ohne Rückweg aus. `/build` wird der Admin-Modus mit Items.
- **Coin-Symbol** (User, 2027-01-01): hinter jedem Betrag steht die Münze des Items `space_coin` statt „Space Coins“, auf Java und Bedrock. Ohne Pack bleibt der Name.
- **Zeichen über jedem NPC** (User, 2027-01-01): wie bei den Enten in Quakenburg (`town/marker/…`), für alle Figuren in Space Station und Stationen, auf Java und Bedrock.
- **Größere Space Station** (User, 2027-01-01): nur die Station, überall geschützt ([Konzept](concepts/game-modes.md#space-station-statt-lobby)).

**Gruppe 2 – Umbau** ([Funde](findings.md))
- Die kleinen Funde der Code-Prüfung beheben.
- Gemeinsamer Ablauf für das Bauen in Welten, Platz der Seitenleiste über Core, große Klassen teilen (zuerst `Car`, `Fleet`, `Ship`), Tauschgeschäfte zusammenlegen.
- Passen Core, CyberEnte und Space nicht zusammen: deutliche Warnung im Log, das Plugin startet trotzdem. Die passende Version lädt der Agent hoch.

**Gruppe 3 – danach**
- **[Tutorial](concepts/tutorial.md)** auf dem Space-Server: Kamerafahrten und kleine Aufgaben.

**Zurückgestellt,** wird gerade nicht geplant
- Weitere Planeten: Saturn, Vulkanplanet, Aquaria ([Konzept](concepts/space.md)).
- **[Webseite cookieplanet.de](concepts/website.md)** (User, 2027-01-01), direkt nach dem nächsten Update: Karte, Statistik, Profile, Adminbereich mit Whitelist.

**Beim User**
- Im Spiel ansehen: Quakenburg, zweite Version (`/warp quakenburg`), die Bewegung der 3D-Waffen auf Java und Bedrock, `/space features` und der NPC der Space Station auf Bedrock.
- Auf Bedrock ansehen: Turm des Panzerwagens, lange Hinweise in Menüs (Knopf „Erklärungen“).
- **Schlüssel für Updates sichern:** `release-signing.pem` und das Passwort getrennt aufbewahren, Passwort danach auf der VM löschen ([Anleitung](release-signing.md)).
  Signiert wird ab dem nächsten Release. `requireSignature` bleibt auf den Servern aus (User, 2027-01-01).
