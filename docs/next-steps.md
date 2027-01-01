# Nächste Schritte

Stand: 2027-01-01. Nur Plan und Stand; was im Spiel noch zu prüfen ist, steht in [open-checks.md](open-checks.md).
Auf „Was sind die nächsten Punkte?“ gilt diese Liste, Gruppe für Gruppe. Was in einer Gruppe steht, geht parallel. Erledigtes entfernen.

Veröffentlicht: CyberEnte **5.3.4**, Core **6.1.0**, Space **2.10.0**, Resource Pack **6.6.0**, Java-Addon **2.3.0**, Bedrock-Addon **2.1.0** (Minecraft 26.3).

## Reihenfolge

Neu geordnet vom User am 2027-01-01: erst alles Kleine, soweit es geht gleichzeitig, am Ende das Tutorial.

**A – jetzt, gleichzeitig**
- **Servertests schneller:** Gruppen auf mehrere Server verteilen, ohne einen Test zu streichen. Space zuerst (rund 14 Minuten), dann CyberEnte und Core.
- **Tokens sparen:** große Doku nach Themen teilen, kurze Testausgaben, Skill `cyberente`.
- **3D-Enten auf Bedrock** ([Konzept](concepts/duck-town.md)).
- **Umzug nach Space:** [Lucky-Block-Inseln](concepts/lucky-islands.md) als neue Welt, Brot- und Cola-Rezepte ([Konzept](concepts/space.md#umzug-nach-space)).
- **[Spielmodi](concepts/game-modes.md)** in Core: Inventar und Coins je Modus getrennt. Danach erscheint Lucky Block.
- **Space Station:** Lobby umbenennen und zur Hauptwelt machen, danach alle Welten des Space-Servers neu erstellen ([Konzept](concepts/game-modes.md#space-station-statt-lobby)).
- **Code prüfen:** CyberEnte, Core und Space auf falsch liegende Teile, Anti-Patterns und sinnvolle Entwurfsmuster. Klares gleich beheben, große Umbauten erst als Liste an
  den User.

**B – danach, auch klein**
- **Küken** in Quakenburg, nach den 3D-Enten ([Konzept](concepts/duck-town.md)).
- **Bedrock-Menüs** über das Pack weiter gestalten, sobald `bedrockForms` auf echten Geräten geprüft ist.

**C – zum Schluss**
- **[Tutorial](concepts/tutorial.md)** auf dem Space-Server: Kamerafahrten und kleine Aufgaben.

**Zurückgestellt** (User, 2027-01-01), wird gerade nicht geplant
- Weitere Planeten: Saturn, Vulkanplanet, Aquaria ([Konzept](concepts/space.md)).
- **Whitelist über eine Webseite** ([Konzept](concepts/space.md#weitere-offene-punkte)).
- Die Skills für EnderNation und PrivateGSM kürzen, vor allem `privategsm-netzwerk` (rund 80 KB).

**Beim User**
- Im Spiel ansehen: Quakenburg, zweite Version (`/warp quakenburg`), die Bewegung der 3D-Waffen auf Java und Bedrock, `/space features` und der Lobby-NPC auf Bedrock.
- Auf Bedrock ansehen: Turm des Panzerwagens, lange Hinweise in Menüs (Knopf „Erklärungen“).
- **Updates signieren:** geheimen Schlüssel anlegen und hinterlegen ([Anleitung](release-signing.md)). Bis dahin erscheinen Releases unsigniert und Core prüft nichts.
