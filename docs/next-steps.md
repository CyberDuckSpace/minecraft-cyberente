# Nächste Schritte

Stand: 2026-12-31. Nur Plan und Stand; was im Spiel noch zu prüfen ist, steht in [open-checks.md](open-checks.md).
Auf „Was sind die nächsten Punkte?“ gilt diese Liste, Gruppe für Gruppe. Was in einer Gruppe steht, geht parallel. Erledigtes entfernen.

Veröffentlicht: CyberEnte **5.3.3**, Core **6.0.5**, Space **2.6.2**, Resource Pack **6.2.0**, Java-Addon **2.3.0**, Bedrock-Addon **2.1.0** (Minecraft 26.3).

## Reihenfolge

**A – beim User**
- **3D-Modelle** im Spiel ansehen (Laser Gun, Lasergewehr, Gravitationslaser, Bohrer, Mining-Laser, fliegende Bolzen; installiert).

**B – Grundlagen**
- Folia in der CI auch für CyberEnte und Space (Core läuft seit 2026-12-31, blockiert noch keinen Merge). Dafür `TestPlayer` auf Folia lauffähig machen.
- Danach **Updater-Signatur:** Jar und Pack in der Release-CI signieren und vor dem Ablegen prüfen; heute liegt die Prüfsumme im selben Release
  ([ADR-025](decisions/updater.md#adr-025-updater-über-github-releases)).

**C – große Funktionen auf Java**
- **Space 2.7.0** (in Arbeit), danach der [Reset](#reset-des-space-servers):
  - **Quakenburg** ([Konzept](concepts/duck-town.md)): Stadt, Bewohner, Fridolin, Entenmarkt und Missionen sind in `master`. Offen: Die Straße zur Stadt fehlt
    in manchen Welten.
  - **Akku und Abnutzung** ([Konzept](concepts/battery-and-wear.md)): mit Ladepads und einer Upgrade-Bank auf jeder Hauptbasis.
- **Doku schlanker,** direkt nach Space 2.7.0 und dem Reset (User, 2026-12-31): die Doku von Space und `configuration.md` hier nach Themen aufteilen und kürzen.
- **Quakenburg, zweite Version:** Erfindungen, fahrende Seilbahn, Bank-Ente, Werkstatt-Dienste, Bestzeiten.
- **Zufallsrezepte Phase 2:** Shift-Klick nachbauen, [Konzept](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/random-recipes.md).
- 3D-Modelle auf Java nachbessern, je nachdem, was der User in A findet.

**D – Bedrock**
- Erst die Bedrock-Zweige in Space und CyberEnte testen.
- Dann parallel: Panzerwagen (der Turm dreht sich im Modell nicht mit, nur der Schuss folgt) und 3D-Modelle mit Bolzen auf Bedrock.

**E – zum Schluss**
- Weitere Planeten nach Verdania (New Dimensions): [concepts/space.md](concepts/space.md).

## Reset des Space-Servers

- **Space-Server komplett zurücksetzen** (User, 2026-12-31), einmalig zusammen mit Quakenburg (Space 2.7.0), wenn niemand online ist:
  - Neu: alle Welten (auch `world`), alle Spielstände dieses Servers und alle Plugin-Einstellungen. Es bleiben Zugangsdaten, OPs, Whitelist und Bans.
  - Bank: alle Konten auf null, **auch auf dem CyberEnte-Server** (gemeinsame Konten). Sonst bleibt der CyberEnte-Server unberührt.
  - Vorher: Backup im Panel **und** die Datenbank getrennt sichern, denn das Panel-Backup enthält sie nicht. In der Datenbank nur Zeilen mit der Server-ID von
    Space löschen, dazu die Konten.
  - Tabellen: Fast alle haben `scope`. Einzeln behandeln: `space_auction`, `space_race_stakes` und `space_payouts` (liegen bei der Bank, gehören aber nur zu
    Space), `money_coins` und `space_station_chest_payments` (Spalte `server`). Gelten für beide
    Server, nicht anfassen: `players`, `vanish_state`, `network_*`, `whitelist_*`, `money_log`.
  - Zugang: Die Datenbank ist von der Dev-VM aus nicht erreichbar. Der Agent darf dafür **einmalig** den Admin-Zugang nutzen (User, 2026-12-31): nur
    `s6_cyberente`, erst wenn Space 2.7.0 fertig ist, beide Server leer sind und die Sicherung geprüft ist. Danach gilt die Erlaubnis nicht mehr.
  - Danach: `duck_town` nur dort einschalten.
