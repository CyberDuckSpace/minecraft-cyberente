# Konzept: Akku und Abnutzung

Status: **entschieden, nicht begonnen** (2026-12-31). Gehört zu Space. Was unter „Entschieden“ steht, kommt vom User, der Rest ist Vorschlag.

## Entschieden (User, 2026-12-31)

| Thema | Entscheidung |
|---|---|
| Werte | zwei je Gerät: **Akku** (wird geladen) und **Abnutzung** (wird repariert) |
| Geräte | Laser Gun, Lasergewehr, Bohrer, Mining-Laser, Gravitationslaser, Energieklinge, Jetpack |
| Jetpack | Fliegen kostet Akku und nutzt die Rüstung ab |
| Ladepad | leuchtende Bodenplatte; wer darauf steht, dessen Geräte im Inventar laden nach und nach |
| Orte der Pads | in jeder Station eins, kostenlos; Spieler stellen eigene her oder kaufen sie und setzen sie in ihre Basis |
| Unterwegs | Energiezelle zum Herstellen oder Kaufen |
| Reparieren | in der Station an der Upgrade-Bank, für Coins oder Material |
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
