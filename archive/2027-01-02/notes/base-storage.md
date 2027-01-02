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

- **`/build` wird der Admin-Modus** (kein eigener Befehl): Wer ihn einschaltet, darf wie bisher in geschützten Bereichen bauen und hat statt der eigenen Sachen ein Inventar mit
  Admin-Items. Beim Ausschalten ist alles Eigene wieder da.
- Darin fügt man Dinge hinzu oder ändert vorhandene, auch bei fertigen Stationen.
- Je nachdem, was besser passt, geht etwas als **Item** (aufstellen, Bereiche anklicken) oder als **Befehl** (Namen, Zahlen, Listen).
- Er gilt nicht nur für Basen: Andere Verwaltung kann später dazukommen. Den Anfang machen Basen mit Lagerkiste und Schutzbereich.

## Belohnung ohne Rückweg

- Eine Mission, die man draußen schafft, zahlt sofort aus. Man muss nicht zum Missionsleiter zurück.
- Die Items kommen ins **eigene Lager**: bei einer Abgabe in der Basis, in der man abgibt, sonst in der, in der man die Mission angenommen hat.
- Ist es voll, wartet der Rest dort und kommt nach, sobald Platz ist. Es geht nichts verloren.
- Ein Hinweis sagt, in welcher Basis die Belohnung liegt, und ob etwas wartet, weil das Lager voll ist.

Das Warten auf Platz gibt es schon (`space_storage_deliveries`, `Deliveries`), die Missionen nutzen es noch nicht.

## Entschieden am 2027-01-01

- **Party** (2027-01-02): Jeder findet seinen Anteil im eigenen Lager.
- **Eigene Basis:** Name, Menü, Schutzbereich und Lager immer, dazu Warp und Missionsleiter.
- **Items im Admin-Modus:** Lagerkiste, Stationskiste, Werkzeug für die zwei Ecken des Schutzbereichs (Lage und Größe), Lade-Pad, Landeplatz, Lufterzeuger, Missionsleiter, Händler.
- **Luft:** keine Sonderregel. Dichte Räume mit Lufterzeuger haben sie wie überall auf Mond und Mars.

## Vor dem Bauen klären

- Was ohne Lager gilt: Schalter `storage` aus, Datenbank weg, oder Mission ohne Basis angenommen.
