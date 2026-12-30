# Konzept: Entenstadt auf der Erde

Status: **Idee, nicht begonnen** (2026-12-30). Gehört zu Space (Welt `earth`). Was unter „Entschieden“ steht, kommt vom User, der Rest ist Vorschlag.

## Entschieden (User, 2026-12-30)

| Thema | Entscheidung |
|---|---|
| Ort | Welt `earth` von Space |
| Bewohner | echte Enten (Tiere, keine Comicfiguren), eigenes 3D-Modell im Resource Pack, vom Agenten gebaut |
| Aufgaben | Handel und Shops, Missionen, Leben in der Stadt, Dienste |
| Bau | automatisch wie die Stationen, geschützt |
| Größe | Kleinstadt: mehrere Viertel, 15–20 Bewohner |
| Vorbild | eigenes Design, keine bekannte Entenstadt oder Figuren nachbauen |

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
- **Küken:** wachsen nicht und vermehren sich nicht, nur Schmuck am Teich.
- **Bedrock:** zuerst einfacher (Vanilla-Huhn mit Namen), das Modell folgt wie bei den Fahrzeugen.
- **Schalter:** `duck_town` in der `config.json` von Space, Standard aus, braucht `earth`.

## Offen

1. Was verkaufen die Händler: eigene Waren der Stadt (z. B. Brot, Federn, Teichpflanzen) oder dasselbe wie Vega?
2. Sprechen die Enten (kurze Sätze) oder nur quaken mit Untertitel?
3. Eigene Missionen der Stadt: welche Art (Liefern, Suchen, Rennen auf dem Teich)?
4. Soll es eine Stadt-Ente mit Namen geben, die durch die Stadt führt?
