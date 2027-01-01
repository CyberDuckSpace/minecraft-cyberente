# Konzept: Entenstadt auf der Erde

Status: **Version 1 und 2 umgesetzt** (Space 2.7.0 und 2.8.0, 2026-12-31 und 2027-01-01), Version 3 geplant. Gehört zu Space (Welt `earth`). Was unter „Entschieden“ steht, kommt vom User, der Rest ist Vorschlag.

## Entschieden (User, 2026-12-30 und 2026-12-31)

| Thema | Entscheidung |
|---|---|
| Ort | Welt `earth` von Space |
| Bewohner | eigene Comic-Enten als 3D-Modelle im Resource Pack, laufen herum, mit 3D-Animationen; vom Agenten gebaut (2026-12-31) |
| Aufgaben | Handel und Shops, Missionen, Leben in der Stadt, Dienste |
| Bau | automatisch wie die Stationen, geschützt |
| Größe | Kleinstadt: mehrere Viertel, 15–20 Bewohner |
| Vorbild | eigenes Design, keine bekannte Entenstadt oder Figuren nachbauen. Comic-Stil (bunte Giebel- und Fachwerkhäuser, Teich) mit eigenen Namen, Figuren und eigenem Aussehen (2026-12-31) |
| Waren | eigene Waren der Stadt |
| Sprache | kurze Sätze |
| Missionen | Liefern, Suchen, Rennen auf dem Teich, Reparieren |
| Erfinder | eigener Erfinder mit Werkstatt (Zahnräder, Apparate als 3D-Modelle): Erfindungen bauen oder Zutaten dafür bringen |
| Leit-Ente | mit eigenem Namen, führt durch die Stadt, für jeden Spieler abschaltbar |
| Namen | Stadt **Quakenburg**, Erfinder **Professor Zahnrad**, Leit-Ente **Fridolin**, Bürgermeisterin **Mathilde** (2026-12-31); die übrigen benennt der Agent |
| Aussehen | Entwurf der vier Enten bestätigt (2026-12-31): Bewohner in wechselnden Farben, Händlerin mit Strohhut, Fridolin mit Brille und Rucksack, Professor Zahnrad mit Schutzbrille |
| Stadtbild | bestätigt (2026-12-31), dazu: schiefe Häuser, lustige Läden, verrückte Technik (Rohrpost, Seilbahn, Rauch), Stadtleben (Kiosk, Bühne, Wäscheleinen). Alles eigene Ideen |
| Erfindungen | Federleicht-Schirm (langsam fallen), Teichtreter-Stiefel (schneller im Wasser), Aufzieh-Entchen (läuft hinterher), Quakophon (quakt für alle) |
| Seilbahn | fährt auf Klick, kostenlos (2026-12-31) |
| Werkstatt | Upgrade-Bank mit eigenem Aussehen, Geräte reparieren, Fahrzeuge umlackieren gegen Coins, Erfindungen bauen: Man bringt Zutaten und bekommt dafür eine (2026-12-31) |
| Wo Erfindungen gehen | in allen Welten des Space-Servers, nur in Rennen nicht (2026-12-31) |
| Küken | Familien im Gänsemarsch: zwei bis drei Mütter mit je drei bis vier Küken in einer Reihe durch die Stadt und über den Teich, nachts sitzen sie bei ihr, ein Klick lässt sie piepsen, ab und zu piepsen sie auch von selbst (2027-01-01) |
| Versionen | erste: Stadt, Bewohner, Fridolin, Markt, Missionen, Werkstatt als Kulisse; zweite: Erfindungen, fahrende Seilbahn über den Teich (User, 2026-12-31), Bank-Ente, Werkstatt-Dienste, Bestzeiten; dritte: 3D-Enten auf Bedrock, Küken |

## Vorschlag

- **Lage:** einmal in der nächsten flachen Gegend neben der Erdstation, mit Weg dorthin. Schutz wie bei Stationen (Bereich plus Rand), dort gelten
  `safe_zones` und `guards`.
- **Viertel:** Teich mit Steg in der Mitte (Treffpunkt), Markt, Hafen am Wasser, Werkstatt am Stadtrand, Rathaus.
- **Bewohner:** Enten-Modell als Item-Display auf einem unsichtbaren Träger, wie bei den Fahrzeugen. Watscheln, schwimmen im Teich, quaken. Wer etwas anbietet,
  hat eine kleine Markierung über dem Kopf (Schild, Kiste, Schraubenschlüssel …), damit man ihn erkennt.
  - Markt: Händler-Enten kaufen und verkaufen (Shop von Space, eigene Seite „Entenmarkt“).
  - Rathaus: vergibt Missionen der Stadt und Tagesaufgaben (`missions.json`).
  - Werkstatt: Upgrade-Bank und Fahrzeug-Reparatur.
  - Bank-Ente: öffnet die Bank (NPC-Art `bank` aus Core).
  - Die übrigen leben einfach in der Stadt: Tagesablauf (tagsüber Markt und Teich, nachts in den Häusern), ein kurzer Satz beim Anklicken.
- **Küken:** wachsen nicht und vermehren sich nicht.
- **Bedrock:** zuerst einfacher (Vanilla-Huhn mit Namen), das Modell folgt wie bei den Fahrzeugen.
- **Schalter:** `duck_town` in der `config.json` von Space, Standard aus, braucht `earth`.

## Offen

- nichts. Vertrag zwischen Pack und Space: `docs/features/duck-town.md` in Space.
