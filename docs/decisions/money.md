# Entscheidungen: Space Coins und Bank

Format: Kontext → Entscheidung → Konsequenzen. Übersicht aller: [decisions.md](../decisions.md).

## ADR-058: Space Coins in Core

- **Entscheidung (User, 2026-12-27):** Eine Währung für alle Server, verdient durch Missionen, Startgeld, Spielzeit und
  tägliche Belohnung. Andere Plugins nutzen sie über Vault.
- **Umsetzung:** Tabellen `money_accounts` und `money_log` in der gemeinsamen Datenbank. Jede Buchung ist eine Transaktion mit
  eindeutigem Schlüssel, die Datenbank prüft den Kontostand. Space merkt sich je Spieler, welche Punkte ausgezahlt sind, und
  wiederholt eine offene Auszahlung mit demselben Schlüssel.
- **Konsequenzen:** Vault bucht blockierend, höchstens etwa 2 Sekunden. Einzelheiten: `docs/money.md` in Core.
- **Status:** umgesetzt, auf Paper und Folia mit MariaDB getestet, noch nicht veröffentlicht

## ADR-061: Eigenes Geld je Server, gemeinsame Bank

- **Entscheidung (User, 2026-12-27):** Die Space Coins sind je Server getrennt, die Bank verbindet sie: einzahlen und
  abheben mit `/bank` oder bei einem NPC. Das bisherige Geld kommt auf die Bank. Startgeld und tägliche Belohnung zahlt jeder
  Server selbst.
- **Umsetzung:** Schalter `money.bank` in der `config.json` von Core, Standard aus. Das gemeinsame Konto (`money_accounts`) wird die Bank,
  neu ist nur die Tabelle `money_wallets` je Server und Spieler. Es wird nichts umgebucht. Vault, `/pay`, Missionen und Belohnungen
  nutzen das Geld des Servers. Bank- und Server-NPCs teilen sich den Code (`npc`).
- **Konsequenzen:** Der Schalter muss auf allen Servern gleich stehen, der Name eines Servers darf sich nicht mehr ändern.
- **Status:** umgesetzt, mit MariaDB, zwei verbundenen Paper-Servern und simulierten Spielern getestet. Offen: echte Clients

## ADR-070: Space Coins als Item und `/coins`

- **Entscheidung (User, 2026-12-28):** Geld lässt sich als Item mit Wert abheben, weitergeben und einmal einzahlen. Der Befehl heißt `/coins`, mit `pay` für
  Spieler und `admin add|set|remove` für Admins. Große Beträge stehen kurz da (`100k`).
- **Umsetzung:** Es zählt nur die Datenbank (`money_coins`), das Item trägt nur seine Nummer; Kopien sind wertlos. `/money` bleibt als zweiter Name,
  `/money give|take|set` entfällt. Preise und Buchungen stehen nur gekürzt da, wenn nichts wegfällt.
- **Annahmen, nicht bestätigt:** höchstens 1.000.000 je Item; ein verlorenes Item ist verlorenes Geld; ohne Platz im Inventar bleibt das Geld auf dem Konto.
- **Status:** umgesetzt, noch nicht installiert

## ADR-077: Eine Tasche für alle Spielmodi

- **Entscheidung (User, 2027-01-01):** Alle Spielmodi eines Servers teilen sich die Coins. Die Bank verbindet nur noch die Server. Was in den Modi liegt, wird
  zusammengezählt. Ersetzt die Taschen je Modus aus [ADR-075](database.md#adr-075-spielmodi-mit-eigenen-inventaren-und-eigenem-geld-auf-einem-server).
- **Umsetzung:** Alle Modi buchen auf den Schlüssel ohne Zusatz in `money_wallets`. Die alten Zeilen (`<schlüssel>/<modus>`) bleiben mit ihrem Betrag stehen und bekommen eine
  Zeit in der neuen Spalte `counted`. Markierung, Buchung `pocket merge` und Geld sind eine Transaktion je Zeile, die Markierung entscheidet. Der Start zählt alle
  Spieler, der Beitritt zuerst den eigenen. Der Modus einer Buchung steht weiter im Protokoll, für den Verlauf.
- **Ohne Schalter:** Aus- und wieder einschalten hieße, dass dasselbe Geld zweimal da ist.
- **Konsequenzen:** Nach dem ersten Start nicht auf eine ältere Version von Core zurück, ohne die Datenbank zurückzuspielen. Server mit gemeinsamem `wallet` zusammen aktualisieren.
- **Status:** umgesetzt
