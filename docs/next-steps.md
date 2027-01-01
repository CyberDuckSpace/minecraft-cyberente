# Nächste Schritte

Stand: 2027-01-01. Nur Plan und Stand; was im Spiel noch zu prüfen ist, steht in [open-checks.md](open-checks.md).
Auf „Was sind die nächsten Punkte?“ gilt diese Liste von oben nach unten. Erledigtes entfernen.

Veröffentlicht: CyberEnte **5.3.4**, Core **6.1.0**, Space **2.10.0**, Resource Pack **6.6.0**, Java-Addon **2.3.0**, Bedrock-Addon **2.1.0** (Minecraft 26.3).

## Reihenfolge

Vom User am 2027-01-01 neu geordnet: **von klein nach groß**. Oben anfangen.

**Angefangen: das Update** (Core 7.0.0, CyberEnte 6.0.0, Space 3.0.0, Resource Pack 7.0.0). Alles gebaut, es fehlen Gesamttest, Release, Installation und der Neuanfang des Space-Servers.
Drin sind [Spielmodi, Zufallsrezepte und Space Station als Hauptwelt](concepts/game-modes.md), [Lucky-Block-Inseln](concepts/lucky-islands.md), Befehle unter `/game`, `/mis`, `/coins` und `/bases <name>`,
ein Menü je Basis, [Enten und Küken auf Bedrock](concepts/duck-town.md), Servertests auf mehreren Servern, niedrigere Marktstände und das Fenster der Mod in `/settings`.

**Klein**
1. **Java-Mod 2.4.0:** eigenes Fenster, wenn die Fabric API fehlt. Gebaut, noch nicht veröffentlicht.
2. **Zeichen über jedem NPC:** wie bei den Enten in Quakenburg (`town/marker/…`), für alle Figuren in Space Station und Stationen, auf Java und Bedrock.
3. **Coin-Symbol:** hinter jedem Betrag steht die Münze des Items `space_coin` statt „Space Coins“, auf Java und Bedrock. Ohne Pack bleibt der Name.
4. **Karte und Statistik verbinden:** BlueMap und Plan beider Server in die zwei neuen Datenbanken ([Stand](agents/servers.md#karte-statistik-und-adressen)).
5. **Warnung bei unpassenden Versionen:** Passen Core, CyberEnte und Space nicht zusammen, steht es deutlich im Log, das Plugin startet trotzdem. Die passende Version lädt der Agent hoch.
6. **Kleine [Funde](findings.md)** der Code-Prüfung beheben.

**Mittel**

7. **Java-Mod für Minecraft 26.4:** Version 2.3.0 lädt nur mit 26.3, erschienen ist schon 26.4.1.
8. **Tokens sparen:** große Doku nach Themen teilen, kurze Testausgaben, Skill `cyberente`.
9. **[Runden mit Einsatz](concepts/game-modes.md)** in Lucky Block und Zufallsrezepten.
10. **[Größere Space Station](concepts/game-modes.md#space-station-statt-lobby):** nur die Station, doppelt so breit, überall geschützt.
11. **Bedrock-Menüs** über das Pack weiter gestalten, sobald `bedrockForms` auf echten Geräten geprüft ist.

**Groß**

12. **[Lagerkisten, eigene Basen und Belohnungen ins Lager](concepts/base-storage.md):** zugeordnete Kisten, `/bases admin`, Missionen zahlen ohne Rückweg aus. `/build` wird der Admin-Modus mit Items.
13. **[Webseite cookieplanet.de](concepts/website.md):** Karte, Statistik, Profile, Adminbereich mit Whitelist.
14. **[Tutorial](concepts/tutorial.md)** auf dem Space-Server: Kamerafahrten und kleine Aufgaben.
15. **Umbau** ([Funde](findings.md)): gemeinsamer Ablauf für das Bauen in Welten, Platz der Seitenleiste über Core, große Klassen teilen (zuerst `Car`, `Fleet`, `Ship`), Tauschgeschäfte zusammenlegen.

**Zurückgestellt,** wird gerade nicht geplant: weitere Planeten (Saturn, Vulkanplanet, Aquaria, [Konzept](concepts/space.md)).

**Beim User**
- Im Spiel ansehen: Quakenburg, zweite Version (`/warp quakenburg`), die Bewegung der 3D-Waffen auf Java und Bedrock, `/space features` und der NPC der Space Station auf Bedrock.
- Auf Bedrock ansehen: Turm des Panzerwagens, lange Hinweise in Menüs (Knopf „Erklärungen“).
- **Schlüssel für Updates sichern:** `release-signing.pem` und das Passwort getrennt aufbewahren, Passwort danach auf der VM löschen ([Anleitung](release-signing.md)).
  Signiert wird ab dem nächsten Release. `requireSignature` bleibt auf den Servern aus (User, 2027-01-01).
