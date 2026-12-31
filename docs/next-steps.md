# Nächste Schritte

Stand: 2026-12-31. Nur Plan und Stand; was im Spiel noch zu prüfen ist, steht in [open-checks.md](open-checks.md).
Auf „Was sind die nächsten Punkte?“ gilt diese Liste, Gruppe für Gruppe. Was in einer Gruppe steht, geht parallel. Erledigtes entfernen.

Veröffentlicht: CyberEnte **5.3.3**, Core **6.0.7**, Space **2.7.0**, Resource Pack **6.3.1**, Java-Addon **2.3.0**, Bedrock-Addon **2.1.0** (Minecraft 26.3).

## Reihenfolge

**A – beim User**
- **Quakenburg** im Spiel ansehen (`/warp quakenburg`).

**B – Grundlagen**
- Folia in der CI auch für CyberEnte und Space (Core läuft seit 2026-12-31, blockiert noch keinen Merge). Dafür `TestPlayer` auf Folia lauffähig machen.
- Danach **Updater-Signatur:** Jar und Pack in der Release-CI signieren und vor dem Ablegen prüfen; heute liegt die Prüfsumme im selben Release
  ([ADR-025](decisions/updater.md#adr-025-updater-über-github-releases)).

**C – große Funktionen auf Java**
- **Quakenburg, zweite Version** (in Arbeit, [Konzept](concepts/duck-town.md)): Erfindungen, fahrende Seilbahn, Bank-Ente, Werkstatt-Dienste, Bestzeiten.
- **Zufallsrezepte Phase 2:** Shift-Klick nachbauen, [Konzept](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/random-recipes.md).
- **Animationen für die 3D-Waffen auf Java** (User, 2026-12-31), sobald ein Agent frei ist: Rückstoß mit Blitz beim Schießen, Leuchtstreifen laden bis zum nächsten
  Schuss, Bohrkopf dreht sich und Mining-Laser glüht beim Arbeiten, leichtes Pulsieren in Ruhe (beim Gravitationslaser kreist der Ring).

**D – Bedrock**
- Erst die Bedrock-Zweige in Space und CyberEnte testen.
- Dann parallel: Panzerwagen (der Turm dreht sich im Modell nicht mit, nur der Schuss folgt) und 3D-Modelle der Waffen mit Animationen und Bolzen auf Bedrock.

**E – zum Schluss**
- Weitere Planeten nach Verdania (New Dimensions): [concepts/space.md](concepts/space.md).
- **Tutorial für den ganzen Server** (User, 2026-12-31): mit Kamerafahrten und der Geschichte. Man kommt als neuer Rekrut in der Hauptstation an, die Leiter der
  Stationen zeigen Mond, Mars und die anderen Welten, am Ende gibt es die erste Mission. Startet beim ersten Beitritt, jederzeit überspringbar, mit einem Befehl noch
  einmal. Den genauen Ablauf vor dem Bau mit dem User klären.
