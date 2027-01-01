# Harte Regeln

## Fragen und Berichten

- **Fragen statt raten:** Unklares und eigene Annahmen vor der Umsetzung klären, gesammelt und direkt als Auswahl, nie im Text versteckt.
- **Eigene Vorschläge** erst nach Bestätigung als Regel oder ADR eintragen.
- **Ehrlich berichten:** sagen, was gebaut, getestet und nur im Quellcode geändert ist. Tests nie überspringen.

## Freigaben

- **Nichts Produktives ohne Freigabe:** keine Installation, kein Neustart, keine Änderung an Live-Configs, Welten oder Datenbank. Was schon freigegeben
  ist und wie es geht: [servers.md](servers.md).
- **Geheimnisse:** keine Zugangsdaten (`database.json`, früher `mysql.json`, Tokens), Spielerdaten oder DB-Dumps committen oder ausgeben.
- **Datenbank** nur additiv erweitern.

## Git

- Feature-Branch und PR nach `master`, nie auf `master` pushen (Ausnahme: das Resource Pack arbeitet direkt auf `master`). Kein Force-Push.
- Der Agent merged seine PRs selbst, sobald lokale Tests und CI grün sind. Ist ein PR offen, gehören weitere Änderungen in ihn.
- Vor Commits `git status` und `git log` prüfen. Submodule zuerst committen und pushen, dann die Referenz hier.
- Nach dem Merge den Branch lokal und auf GitHub löschen. Am Ende einer Aufgabe ist alles in `master`, sauber und aktuell.
- **Commits:** `<type>(<scope>): <subject>`, ein Thema pro Commit, ohne Signatur: `git commit --no-gpg-sign`, obwohl lokal `commit.gpgsign=true` gesetzt ist.

## Versionen

- Der Agent hebt die Version selbst an (`gradle.properties`, in Pack und Bedrock-Addon `package.json`): Patch, Minor oder Major, passend zur Änderung.
- Ein Merge mit neuer Version erstellt Tag und Release, also erst nach bestandenen Tests.
- Das Resource Pack braucht mindestens die Hauptversion von Core, sonst bietet Core es nicht an.

## Agenten

- Höchstens 4 gleichzeitig. Ihre Änderungen prüft der Auftraggeber vor dem Merge.
- **Frisch starten,** mit kurzem Auftrag und den passenden Dateien. Den ganzen Verlauf erben sie nur, wenn es ohne ihn nicht geht: Jeder Schritt liest ihn neu.
- **Ausgaben klein halten:** von Tests und Logs nur Fehler und Ergebnis lesen, Vorschaubilder verkleinern.
