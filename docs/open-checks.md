# Offene Prüfungen

Gebaut und mit Tests oder simulierten Spielern geprüft, aber noch nicht im echten Spiel gesehen. Der User schaut es sich nebenbei an und meldet, was nicht
passt. Erledigtes entfernen. Alles zu Welten, Fahrzeugen und Missionen steht in den
[Prüfungen von Space](https://github.com/CyberDuckSpace/minecraft-cyberente-space/blob/master/docs/next-steps.md).

**Gilt für alles:** echte Clients (Java und Bedrock) und Folia mit Spielern.

| Thema | Offen |
|---|---|
| `/player` (ADR-051) | Aussehen des Fensters |
| `/player … clear` (ADR-072) | andere Weltgruppen auf einem echten Server |
| Inventare in der Datenbank (ADR-050) | Item am Cursor, Tod und Respawn in einer anderen Gruppe, Creative-Welt bei Ausfall, fehlende Welt beim Join |
| Schalter (ADR-057) | Quick Actions nach dem Neustart, Schild-Farben beim Umschalten |
| `/back` und Reisen | wie lange es dunkel sein soll ([travel.md](travel.md)) |

## Space 3.3.0

- **Teichrennen:** Entenboot, Pfeil zum nächsten Tor, Schrift im Ziel, zu zweit gegeneinander. Sitzt man auf Bedrock richtig?
- **Waffen:** beide Arme nach vorne, auch von außen und auf Bedrock. Laser-SMG: Tempo, Schaden, Ton.
- **Wachen und Wächter in 3D:** laufen, schießen, sterben. Auf Bedrock: Höhe, und gehen sie mit?
- **Nach dem Tod** aus der Maschine in der Krankenstation fallen.
- **Seilbahn:** Kommt man oben gut hinein und hinaus? Fährt das Entchen mit?
- **Fallschirm** beim Aussteigen hoch in der Luft, **UFO-Strahl** schmaler.
- **Zeichen und Texte** über Lager, Stationskiste, Verladekiste und Upgrade-Bank: Größe und Höhe. Mülleimer und schwebender Text.
- **Hilfe:** Findet man schnell, was man sucht? Klick auf einen Befehl in einem Menü, mit und ohne Mod.
- **Modus anzeigen:** Leiste oben und Rand in der Mod bei `/build` und `/vanish`.
- **Briefkästen:** zeigt InteractionVisualizer dort nichts mehr an?
- **Kopf nach dem Tod** abbauen: alles am alten Platz?

## Space 3.2.0

- **Tutorial:** Fliegt die Kamera ruhig, sind die Texte lange genug zu lesen? Auf Bedrock: Ausblenden statt Flug, Tippen auf die Figur.
- **Tafeln** in der Handelshalle und auf der Terrasse: Größe und Lesbarkeit, Antippen auf Bedrock.
- **Runden mit Einsatz** zu zweit, in Lucky Block und Zufallsrezepten.
- **`/build`:** Sachen weg und wieder da, auch nach Abmelden mitten im Modus. Jedes der acht Admin-Items einmal setzen.
- **Eigene Basis** anlegen, danach Neustart: Steht alles noch, auch die Figuren?
- **Stationskiste:** Ruckelt nicht mehr.
- **Alte Endertruhen von Admins** in Basen öffnen kein Lager mehr, bis man sie mit `/bases admin chest assign <base>` zuordnet.

## Space 3.1.0

- **Größere Space Station:** zweiter Ring, Handelshalle, Halle der Basen, Trainingshalle, Terrasse für Runden und äußere Landeplätze. Findet man sich zurecht?
- **Parkhilfe:** Kommt der Hinweis rechtzeitig, und landet das Schiff ruhig? Auch auf Bedrock.
- **Zeichen über den NPCs** und **Münze** hinter Beträgen: gut zu lesen, Java und Bedrock?
- **Fridolins Führung:** überspringen, abbrechen, am letzten Halt weitermachen.
- **Teichrennen:** Das Boot schwimmt, man kann einsteigen und fahren.

## Fahrzeuge

- Fliegt die Hupe mit, und klingen die Motorgeräusche angenehm?
- Bleibt das Triebwerksfeuer hinter dem Schiff, auch bei schnellen Flugzeugen? Der Ausgleich ist gerechnet (`ShipEffects.SEEN_LATER_TICKS`).
- Upgrade-Bank, Rucksack, Laderaum, Frachtbox und Verladekiste im Stil der Java-Mod.

## Bedrock

- Aussehen und Bedienung unserer Menüs. Die Verbindung klappt mit Geyser 2.13.0 (NetherNet).
- Stehen Autos, Boote und Schiffe seit Pack 4.1.1 wieder richtig? Vorher steckten sie im Boden.
- Dunkle Formulare (`bedrockForms`) und Kampfauto mit eigenem Modell (`bedrock_cars`): auf keinem Gerät getestet.
- Kommt die TPA-Frage auch, wenn gerade ein Inventar oder der Chat offen ist? Geyser könnte sie dann von selbst ablehnen.
- **Waffen und Geräte in 3D** (ab Pack 6.5.0 und Space 2.9.0). Die Haltung ist gerechnet, auf keinem Gerät gesehen:
  - Liegen alle fünf rechts unten im Bild wie auf Java, auch in der linken Hand und von außen? Bleibt das Ziel frei?
  - Halten sie beim Tippen still, oder zittern sie?
  - Laser Gun und Lasergewehr: Rückstoß, Blitz, danach füllt sich der Streifen bis zum nächsten Schuss. Auch mit Stufen für schnelleres Schießen?
  - Bohrkopf dreht sich beim Graben, Mining-Laser glüht, solange er an ist, und hört wieder auf.
  - Leuchten die Lichter im Dunkeln, ohne zu flackern?
  - Geschosse: sichtbar, vom Lauf bis zum Ziel, auch steil nach oben und unten, von Fahrzeugen, Wachen und Monstern? Bleibt nichts in der Luft stehen?
- Im Addon: Helligkeit der Lichtkegel, Bremslichter, Auspuff, Lenkrad.

## Testlücken

- Folia läuft in der CI für Core, CyberEnte und Space. Ein roter Folia-Job blockiert noch keinen Merge.
- Bedrock: Der Servertest beantwortet Formulare und tippt wie Geyser (`BedrockPlayer`). Aussehen, Lenken der Fahrzeuge und 3D-Ersatz sieht nur ein echtes Gerät.
