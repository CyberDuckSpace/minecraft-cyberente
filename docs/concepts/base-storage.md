# Lagerkisten, eigene Basen und Belohnungen ins Lager

Wunsch und Entscheidungen des Users vom 2027-01-01, noch nicht gebaut. Kommt nach dem Release der Spielmodi.

## Lagerkisten

- Nur Kisten mit einer **Zuordnung zu einer Basis** öffnen das Lager. Alle anderen Kisten auf dem Gelände sind normale Kisten.
- Was eine Station beim Bauen selbst aufstellt, bekommt die Zuordnung automatisch, auch in Nebenbasen. Schon gebaute Stationen ziehen einmal nach.
- Weitere stellen **nur Admins** auf, per Befehl für eine bestimmte Basis. Spieler können sie nicht abbauen.
- Es bleibt beim eigenen Lager je Spieler und Basis, samt Inhalt und Ausbau. Die Stationskiste für alle bleibt, wie sie ist.

## Basen anlegen

- Admins legen mit `/bases admin …` (auch `/base admin …`) eigene Basen an. Sie stehen dann in `/bases`, mit Menü und Lager.
- Der **Schutzbereich** einer Basis lässt sich dort verschieben.
- Verwaltet wird im **Admin-Modus**, siehe unten.

## Admin-Modus

- Für Verwaltung gibt es einen eigenen Modus: Man schaltet ihn ein und hat statt der eigenen Sachen ein Inventar mit Admin-Items. Beim Ausschalten ist alles Eigene wieder da.
- Je nachdem, was besser passt, geht etwas als **Item** (aufstellen, Bereiche anklicken) oder als **Befehl** (Namen, Zahlen, Listen).
- Er gilt nicht nur für Basen: Andere Verwaltung kann später dazukommen. Den Anfang machen Basen mit Lagerkiste und Schutzbereich.

## Belohnung ohne Rückweg

- Eine Mission, die man draußen schafft, zahlt sofort aus. Man muss nicht zum Missionsleiter zurück.
- Die Items kommen ins **eigene Lager**: bei einer Abgabe in der Basis, in der man abgibt, sonst in der, in der man die Mission angenommen hat.
- Ist es voll, wartet der Rest dort und kommt nach, sobald Platz ist. Es geht nichts verloren.
- Ein Hinweis sagt, in welcher Basis die Belohnung liegt, und ob etwas wartet, weil das Lager voll ist.

Das Warten auf Platz gibt es schon (`space_storage_deliveries`, `Deliveries`), die Missionen nutzen es noch nicht.

## Vor dem Bauen klären

- Wie der Admin-Modus eingeschaltet wird und wie er zu `/build` steht.
- Welche Items im Admin-Modus liegen. Vorschlag: Lagerkiste, Stationskiste, Lade-Pad, Landeplatz, Missionsleiter, Händler und ein Werkzeug für die Ecken des Schutzbereichs.
- Ob sich der Schutz auch bei gebauten Stationen und Nebenbasen verschieben lässt oder nur bei selbst angelegten, und ob man auch die Größe ändert.
- Was eine selbst angelegte Basis außer Name, Ort, Menü, Schutz und Lager hat: Warp, Luft, Missionsleiter, Einführungstext.
- Was ohne Lager gilt: Schalter `storage` aus, Datenbank weg, oder Mission ohne Basis angenommen.
- Geteilte Belohnungen einer Party.
