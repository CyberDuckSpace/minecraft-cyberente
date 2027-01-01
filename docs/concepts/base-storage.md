# Lagerkisten, eigene Basen und Belohnungen ins Lager

Wunsch und Entscheidungen des Users vom 2027-01-01, noch nicht gebaut. Kommt nach dem Release der Spielmodi.

## Lagerkisten

- Nur Kisten mit einer **Zuordnung zu einer Basis** öffnen das Lager. Alle anderen Kisten auf dem Gelände sind normale Kisten.
- Was eine Station beim Bauen selbst aufstellt, bekommt die Zuordnung automatisch, auch in Nebenbasen. Schon gebaute Stationen ziehen einmal nach.
- Weitere stellen **nur Admins** auf, per Befehl für eine bestimmte Basis. Spieler können sie nicht abbauen.
- Es bleibt beim eigenen Lager je Spieler und Basis, samt Inhalt und Ausbau. Die Stationskiste für alle bleibt, wie sie ist.

## Basen anlegen

- Admins legen mit `/bases admin …` (auch `/base admin …`) eigene Basen an. Sie stehen dann in `/bases`, mit Menü und Lager.

## Belohnung ohne Rückweg

- Eine Mission, die man draußen schafft, zahlt sofort aus. Man muss nicht zum Missionsleiter zurück.
- Die Items kommen ins **eigene Lager**: bei einer Abgabe in der Basis, in der man abgibt, sonst in der, in der man die Mission angenommen hat.
- Ist es voll, wartet der Rest dort und kommt nach, sobald Platz ist. Es geht nichts verloren.
- Ein Hinweis sagt, in welcher Basis die Belohnung liegt, und ob etwas wartet, weil das Lager voll ist.

Das Warten auf Platz gibt es schon (`space_storage_deliveries`, `Deliveries`), die Missionen nutzen es noch nicht.

## Vor dem Bauen klären

- Was eine selbst angelegte Basis außer Name, Ort, Menü und Lager hat: Schutz und Größe, Warp, Luft, Missionsleiter, Einführungstext.
- Was ohne Lager gilt: Schalter `storage` aus, Datenbank weg, oder Mission ohne Basis angenommen.
- Geteilte Belohnungen einer Party.
