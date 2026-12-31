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

## Fahrzeuge

- Fliegt die Hupe mit, und klingen die Motorgeräusche angenehm?
- Bleibt das Triebwerksfeuer hinter dem Schiff, auch bei schnellen Flugzeugen? Der Ausgleich ist gerechnet (`ShipEffects.SEEN_LATER_TICKS`).
- Upgrade-Bank, Rucksack, Laderaum, Frachtbox und Verladekiste im Stil der Java-Mod.

## Bedrock

- Aussehen und Bedienung unserer Menüs. Die Verbindung klappt mit Geyser 2.13.0 (NetherNet).
- Stehen Autos, Boote und Schiffe seit Pack 4.1.1 wieder richtig? Vorher steckten sie im Boden.
- Dunkle Formulare (`bedrockForms`) und Kampfauto mit eigenem Modell (`bedrock_cars`): auf keinem Gerät getestet.
- Kommt die TPA-Frage auch, wenn gerade ein Inventar oder der Chat offen ist? Geyser könnte sie dann von selbst ablehnen.
- Im Addon: Helligkeit der Lichtkegel, Bremslichter, Auspuff, Lenkrad.

## Testlücken

- Folia läuft in der CI für Core und CyberEnte, für Space noch nicht. Ein roter Folia-Job blockiert noch keinen Merge.
- Bedrock: Der Servertest beantwortet Formulare und tippt wie Geyser (`BedrockPlayer`). Aussehen, Lenken der Fahrzeuge und 3D-Ersatz sieht nur ein echtes Gerät.
