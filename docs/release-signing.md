# Releases signieren

Die Releases von CyberEnte, Core, Space, Resource Pack und Java-Mod werden in der CI signiert. Core prüft das vor dem Installieren, die Java-Mod bei sich selbst. Was Core bei fehlender oder falscher
Signatur tut, steht beim [Updater](configuration/updater.md#signatur).

- **Signiert** werden Repo, Tag und die ganze `SHA256SUMS.txt` (Ed25519), das Ergebnis liegt als `SHA256SUMS.txt.sig` im Release. Dateien eines alten Releases oder
  eines anderen Repos passen damit nicht.
- **Geheimer Schlüssel:** nur das Secret `UPDATE_SIGNING_KEY` der fünf Repos. Fehlt es, entsteht das Release unsigniert, mit Warnung im Workflow; bei der Java-Mod entsteht keins.
- **Öffentliche Schlüssel:** die Liste in `updater/signature/ReleaseKeys` im Core, dieselbe in `client/updates/ReleaseKeys` der Java-Mod. Ist die im Core leer, prüft Core nichts.
- **Grenze:** Die Signatur schützt vor ausgetauschten Release-Dateien. Wer nach `master` pushen oder den Workflow ändern kann, bekommt auch eine gültige Signatur.

## Schlüssel anlegen

Den ersten Schlüssel hat der Agent am 2027-01-01 auf Wunsch des Users auf der Dev-VM angelegt: `~/token/projects/cyberente/release-signing.pem`, das Passwort daneben in
`release-signing.pass`. Das Secret ist in allen fünf Repos hinterlegt. **Noch offen (User):** Datei und Passwort getrennt sichern, dann das Passwort auf der VM löschen.

So entsteht ein weiterer. Der Schlüssel liegt nur mit Passwort verschlüsselt auf der Platte und erscheint nie auf dem Bildschirm. Nötig sind `openssl` ab Version 3 und `gh` mit Schreibrecht auf die Repos.

```bash
# 1. Schlüssel erzeugen, fragt nach einem neuen Passwort
openssl genpkey -algorithm ed25519 -aes256 -out cyberente-release.pem

# 2. Als Secret hinterlegen, fragt je Repo nach dem Passwort
for repo in minecraft-cyberente minecraft-cyberente-core minecraft-cyberente-space minecraft-cyberente-resource-pack minecraft-cyberente-java-addon; do
  openssl pkey -in cyberente-release.pem | gh secret set UPDATE_SIGNING_KEY -R "CyberDuckSpace/$repo"
done

# 3. Öffentlichen Schlüssel ausgeben, der darf jeder sehen (60 Zeichen, beginnt mit MCowBQYDK2VwAyEA)
openssl pkey -in cyberente-release.pem -pubout -outform DER | base64
```

Die Datei `cyberente-release.pem` und das Passwort getrennt voneinander sichern, zum Beispiel Datei auf einen USB-Stick, Passwort in den Passwort-Manager. **Nie** ohne
`| gh secret set` ausgeben, in einen Chat kopieren oder committen.

Am besten gleich einen zweiten Schlüssel als **Reserve** anlegen (Schritt 1 und 3 mit anderem Dateinamen) und beide öffentlichen Schlüssel in Core eintragen. Geht der erste
verloren, reicht dann ein neues Secret.

## Einschalten

1. Workflows in allen fünf Repos mergen, Secret hinterlegen.
2. Öffentlichen Schlüssel in `ReleaseKeys` eintragen, Core veröffentlichen. Ältere Cores installieren ihn wie bisher.
3. Von jedem Repo muss ein signiertes Release da sein. Im Log des Workflows steht `Signed v… with key …`, im Server-Log
   darf beim Installieren dieser Versionen keine Warnung zur Signatur stehen.
4. Nur wer unsignierte Updates ablehnen will (auf unseren Servern bleibt das aus, User, 2027-01-01): auf dem Server in `updater.json` an CyberEnte, Core, Space und `resourcePack` `"requireSignature": true` setzen, neu starten.

## Schlüssel wechseln

1. Neuen Schlüssel anlegen, in `ReleaseKeys` **zusätzlich** eintragen, Core und Java-Mod noch mit dem alten signiert veröffentlichen.
2. Haben alle Server diesen Core, das Secret in allen fünf Repos ersetzen. Wer die Mod lange nicht aktualisiert hat, lädt sie dann einmal von Hand.
3. Im nächsten Core und in der nächsten Mod den alten Schlüssel streichen. Ist er gestohlen, sofort.

Ein strenger Server, der Schritt 1 verpasst hat, kennt den neuen Schlüssel nicht und bleibt auf seiner Version. Dort Core einmal von Hand tauschen.
