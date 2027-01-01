# Konzept: Weitere Planeten, Schiffe und Missionen

Status: **in Arbeit**. Gebaut sind Mond, Mars und Verdania mit ihren Missionen, dazu Erde, Nether und End als Stationen. Was es gibt, steht in der
[Doku von Space](https://github.com/CyberDuckSpace/minecraft-cyberente-space/tree/master/docs/features), hier nur, was noch kommt.

## Noch offene Planeten

Vom User gewählt (2026-12-27). Jeder Planet hat eine gebaute Landestation und ein eigenes Erz, einer pro Schritt.

| Welt | Besonderheit | Missionen |
|---|---|---|
| Saturn | schwebende Eisringe | Verschüttete Forscher finden, bevor die Luft ausgeht |
| Aquaria | fast nur Wasser | Taucher retten, Riff aufbauen |
| Vulkanplanet | Lava und Asche | Seltenes Erz holen, Arbeiter aus der Mine retten |

Reihenfolge (Vorschlag): Saturn, Vulkanplanet, Aquaria.

## Umzug nach Space

Noch offen: Lucky-Block-Generator (heute in Core, wird zu den [Lucky-Block-Inseln](lucky-islands.md)), Brot- und Cola-Rezepte. Am alten Ort erst entfernen, wenn Space es kann.

## Weitere offene Punkte

- **Bedrock-Menüs** über das Pack gestalten (JSON-UI, erkannt am Titel): nur ein Versuch. Hält es über Geyser nicht auf allen Geräten, bleibt das Formular. Klappt es, bekommen alle mit dem Pack
  das neue Aussehen von selbst (User, 2026-12-29).
- **Whitelist über eine Webseite** verwalten (User, 2026-12-28): später, Daten und Schnittstelle sind darauf ausgelegt.
- **Mit echtem Client prüfen:** Reiter „CyberEnte-Server“ im Kreativinventar der Java-Mod; Fahrzeuge ohne `/build` abbauen, auch UFO und Raumschiffe und in den Schutzzonen auf Mond und Mars.
- **Bewusst nicht vereinheitlicht:** Fenster mit echten Items (Lager, Rucksack, Laderaum, `/invsee`), Datenbankklassen, Missions- und Shop-Dateien. Die Schalter von Core wirken erst nach einem
  Neustart, weil sonst Datenbank und Befehle im Lauf ab- und angemeldet werden müssten.
