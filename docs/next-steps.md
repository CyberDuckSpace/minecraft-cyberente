# Nächste Schritte

Stand: 2026-12-31. Nur Plan und Stand; was im Spiel noch zu prüfen ist, steht in [open-checks.md](open-checks.md).
Auf „Was sind die nächsten Punkte?“ gilt diese Liste, Gruppe für Gruppe. Was in einer Gruppe steht, geht parallel. Erledigtes entfernen.

Veröffentlicht: CyberEnte **5.3.3**, Core **6.0.5**, Space **2.7.0**, Resource Pack **6.3.0**, Java-Addon **2.3.0**, Bedrock-Addon **2.1.0** (Minecraft 26.3).

## Reihenfolge

**A – beim User**
- **3D-Modelle** im Spiel ansehen (Laser Gun, Lasergewehr, Gravitationslaser, Bohrer, Mining-Laser, fliegende Bolzen; installiert).

**B – Grundlagen**
- Folia in der CI auch für CyberEnte und Space (Core läuft seit 2026-12-31, blockiert noch keinen Merge). Dafür `TestPlayer` auf Folia lauffähig machen.
- Danach **Updater-Signatur:** Jar und Pack in der Release-CI signieren und vor dem Ablegen prüfen; heute liegt die Prüfsumme im selben Release
  ([ADR-025](decisions/updater.md#adr-025-updater-über-github-releases)).

**C – große Funktionen auf Java**
- **Doku schlanker** (User, 2026-12-31), als Nächstes: die Doku von Space und `configuration.md` hier nach Themen aufteilen und kürzen.
- **Core:** Bilder der sieben Waren aus Quakenburg (`town/pillow` …) in `own-menu-icons.txt` eintragen.
- **Quakenburg, zweite Version** ([Konzept](concepts/duck-town.md)): Erfindungen, fahrende Seilbahn, Bank-Ente, Werkstatt-Dienste, Bestzeiten.
- **Zufallsrezepte Phase 2:** Shift-Klick nachbauen, [Konzept](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/random-recipes.md).
- 3D-Modelle auf Java nachbessern, je nachdem, was der User in A findet.

**D – Bedrock**
- Erst die Bedrock-Zweige in Space und CyberEnte testen.
- Dann parallel: Panzerwagen (der Turm dreht sich im Modell nicht mit, nur der Schuss folgt) und 3D-Modelle mit Bolzen auf Bedrock.

**E – zum Schluss**
- Weitere Planeten nach Verdania (New Dimensions): [concepts/space.md](concepts/space.md).
