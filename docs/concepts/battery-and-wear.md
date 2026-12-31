# Konzept: Akku und Abnutzung

Status: **in Arbeit** (2026-12-31), kommt mit Space 2.7.0. Modelle für Pad und Zelle: Pack 6.2.0. Gehört zu Space. Was unter „Entschieden“ steht, kommt vom User, der Rest ist Vorschlag.

## Entschieden (User, 2026-12-31)

| Thema | Entscheidung |
|---|---|
| Werte | zwei je Gerät: **Akku** (wird geladen) und **Abnutzung** (wird repariert) |
| Geräte | Laser Gun, Lasergewehr, Bohrer, Mining-Laser, Gravitationslaser, Energieklinge, Jetpack |
| Jetpack | Fliegen kostet Akku und nutzt die Rüstung ab |
| Ladepad | leuchtende Bodenplatte; wer darauf steht, dessen Geräte im Inventar laden nach und nach |
| Orte der Pads | in jeder Station, in der Lobby, in jeder Nebenbasis (auch in schon gebauten) und in Quakenburg, kostenlos; Spieler stellen eigene her oder kaufen sie und setzen sie in ihre Basis |
| Unterwegs | Energiezelle zum Herstellen oder Kaufen |
| Reparieren | in der Station an der Upgrade-Bank, für Coins oder Material |
| Upgrade-Bank | auf jeder Hauptbasis (Mond, Mars, Erde, Nether, End, Verdania), die Textur passt zur jeweiligen Station |
| Akku | hält doppelt so lang wie im ersten Entwurf: Laser Gun 300 Schüsse, Lasergewehr 120, Bohrer 1600 Hiebe, Jetpack 4 Minuten; laden auf dem Pad 60 Sekunden |
| Bei null | das Gerät geht nicht, bleibt aber mit allen Stufen erhalten |
| Lasergewehr | Feuerrate als neuer Wert an der Upgrade-Bank: von heute 2,5 Sekunden je Schuss bis auf 1 Sekunde |

## Vorschlag

- **Speicherung:** beide Werte am Item, wie die Stufen (`upgrades/gear`). Geräte ohne Werte (von vor dem Update) gelten als voll und neu.
- **Anzeige:** Akku als Balken am Item, beide Werte in der Beschreibung, beim Benutzen in der Action-Bar. Warnung unter 20 %.
- **Schalter:** eigener Eintrag in der `config.json` von Space, Standard aus. Verbrauch, Ladezeit und Preise sind einstellbar.
- **Leihgeräte** der Missionen verbrauchen nichts.
- **Pads von Spielern:** eigener Block, gespeichert je Server, an der Basis geschützt wie andere Blöcke dort.

## Offen

- nichts.
