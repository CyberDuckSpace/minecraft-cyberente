# Harte Regeln

Gilt für dieses Repo und alle Submodule (`other/*`).

- **Fragen statt raten:** Unklares und eigene Annahmen vor der Umsetzung mit dem User klären, gesammelt fragen. Fragen direkt als Auswahl stellen, nicht im
  Text verstecken (User, 2026-12-29).
  Eigene Vorschläge erst nach Bestätigung als Regel oder ADR eintragen.
- **Nichts Produktives ohne Freigabe:** keine Installation, kein Neustart, keine Änderung an Live-Configs, Welten
  oder Datenbank. Ausnahme: Auf dem Space-Server darf der Agent alle Welten jederzeit ersetzen, auch `world`, mit Backup davor (User, 2026-12-31).
- **Version** (`gradle.properties`, in Pack und Bedrock-Addon `package.json`): Der Agent hebt sie selbst an, passend zur Änderung Patch, Minor oder
  Major (User, 2026-12-28). Ein Merge mit neuer Version erstellt automatisch Tag und Release, also erst nach bestandenen Tests.
  Das Resource Pack braucht mindestens die Hauptversion von Core, sonst bietet Core es nicht an.
- **Backups der Live-Server:** über die Backup-Funktion im Panel, nicht als Datei im Server-Ordner. Ist das Limit erreicht,
  das älteste nicht gesperrte Backup löschen und ein neues anlegen.
- **Ehrlich berichten:** sagen, was gebaut, getestet und nur im Quellcode geändert ist; Tests nie überspringen.
- **Geheimnisse:** keine Zugangsdaten (`mysql.json`, Tokens), Spielerdaten oder DB-Dumps committen oder ausgeben.
  Die Datenbank nur additiv erweitern.
- **Git:** Arbeit auf einem Feature-Branch, PR nach `master`; nie auf `master` pushen (Ausnahme: das Resource Pack
  arbeitet direkt auf `master`). Der Agent merged seine PRs selbst, sobald CI und lokale Tests grün sind
  (User, 2026-12-31). Ist ein PR offen, gehören weitere Änderungen in ihn. Kein Force-Push. Vor Commits `git status` und `git log` prüfen. Submodule zuerst committen und pushen, dann die Referenz
  hier. Nach dem Merge den Branch lokal und auf GitHub löschen; am Ende einer Aufgabe ist alles in `master`, sauber und
  aktuell.
- **Commits:** `<type>(<scope>): <subject>`, ein Thema pro Commit, **ohne** GPG-Signatur
  (`git commit --no-gpg-sign`, obwohl lokal `commit.gpgsign=true` gesetzt ist).
