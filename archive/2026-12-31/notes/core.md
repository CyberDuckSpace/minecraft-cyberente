# Konzept: Core, CyberEnte und Space

Status: **geplant**, Umsetzung läuft in den Schritten unten.

## Entschieden (User, 2026-12-27)

| Plugin | Inhalt |
|---|---|
| **CyberEnte-Core** (bisher Extended) | Bibliotheken, Datenbank, Kommunikation zwischen den Servern, Geld, Chat, Menüs, Inventare, Updater |
| **CyberEnte** | Basis-Befehle (`/gm`, `/home`, `/tp` …), jede Funktion schaltbar |
| **CyberEnte-Space** | Planeten, Fahrzeuge, Missionen, `/worlds`, jede Funktion schaltbar |

- **Installation:** CyberEnte lädt Core und Space, wenn sie fehlen. Der Updater ist dann an, der automatische Neustart
  aus.
- **Space neu installiert:** alle Funktionen aus, auch `/worlds`.
- **Geld:** eine Währung, die **Space Coins**, mit `/money` und `/pay`, über Vault auch für andere Plugins. Die
  Sternpunkte gehen darin auf. Verdienen: Missionen, Startgeld, Spielzeit (ohne AFK) und tägliche Belohnung, einzeln
  einstellbar. Auf Wunsch hat jeder Server eigenes Geld, die Bank verbindet sie
  ([ADR-061](../../../docs/decisions.md)).
- **Veröffentlichung:** alle Schritte zusammen am Ende, vorher kein Merge mit neuer Version.
- **Server verbinden:** nur über die Datenbank, ohne Proxy. Gemeinsam sind Geld, Chat, Spielerliste und Serverwechsel
  (`/server <name>`, Menü, NPC; die Server stehen in der Datenbank).
- **Autos:** als Item holen, hinstellen, wieder abbauen. Ein hingestelltes Auto ist markiert und bleibt stehen, auch nach
  einem Neustart. Alle sehen dasselbe Auto, je nach Ausstattung: ohne Pack aus Blöcken, mit Pack das Modell der Addons
  (das Pack darf dafür größer werden), mit Mod oder Addon noch schöner.
- **Repos:** Beschreibung und Tag einheitlich ([Konventionen](../../../docs/agents/docs.md#repos)), überall Doku und Bild,
  Releases gleich aufgebaut.

## Technik (Vorschlag)

- **Pakete bleiben gleich:** Klassen ziehen mit ihrem Paketnamen nach Core. So muss Space seine Importe nicht ändern.
  Ein Paket zieht ganz um: Klassen aus zwei Jars sehen sich paketintern nicht.
- **Fehlt Core,** lädt Paper CyberEnte nur, wenn die Abhängigkeit optional ist. Die Hauptklasse von CyberEnte prüft
  deshalb selbst, lädt Core mit Prüfsumme von GitHub und bleibt bis zum Neustart ohne Funktion.
- **Umstieg von Extended:** Ein vorhandenes Extended stört nicht und wird nicht gelöscht, nur gemeldet.
- **Zwei Datenbanken auf einer MariaDB:** Jeder Server behält seine eigene (`database` in `mysql.json`), denn Homes, Flaggen
  und Inventare zweier Server dürfen sich keine Tabelle teilen (ADR-050). Gemeinsames liegt in einer weiteren, dem Netzwerk.
- **Serverwechsel:** `Player#transfer`. Der Zielserver braucht `accepts-transfers=true` in der `server.properties`. Geyser
  reicht den Wechsel an Bedrock weiter, Adresse und Port für Bedrock setzt `ServerTransferEvent`.
- **Geld:** Beträge als ganze Zahl, jede Buchung in einer Transaktion mit Eintrag im Protokoll, nie unter 0.
- **NBTAPI entfällt:** Items speichert Paper selbst. Das alte Format bleibt lesbar.
- **Vorhandene Welten** lädt CyberEnte weiter, auch wenn `/worlds` in Space aus ist.

## Schritte

1. Core: Extended umbenennen, Grundlagen umziehen, CyberEnte und Space darauf umstellen, Core und Space nachladen, umgesetzt.
2. Alle Funktionen von CyberEnte schaltbar, `/worlds` nach Space ([ADR-057](../../../docs/decisions.md)), umgesetzt.
3. NBTAPI ersetzen ([ADR-056](../../../docs/decisions.md)), umgesetzt.
4. Geld und Vault, Sternpunkte umrechnen ([ADR-058](../../../docs/decisions.md)), umgesetzt.
5. Netzwerk: Serverliste, Chat, Spielerliste, `/server`, Menü, NPC ([ADR-059](../../../docs/decisions.md)), umgesetzt.
6. Autos als Item und neue Modelle im Pack, umgesetzt. Mit der Java-Mod drehen und lenken die Räder.
7. Testserver und automatische Tests in allen Repos, umgesetzt. Bedrock testet die Spiellogik in einer Simulation, das Pack prüft seine Dateien.
8. Kurze READMEs und Architektur mit Bild, umgesetzt. Alles ist veröffentlicht (2026-12-27).

## Annahmen

- Sternpunkte werden 1 zu 1 zu Space Coins, der Name ist einstellbar.
- Beträge: 100 zum Start (auch für vorhandene Spieler, einmal), 10 am Tag, 5 je 30 Minuten Spielzeit. Das Geld ist an.
- Volle Server nehmen niemanden auf, auch keine OPs. Server, die 30 Tage aus waren, verschwinden aus der Liste.
