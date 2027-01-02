# Webseite cookieplanet.de

Idee und Entscheidungen des Users vom 2027-01-01. Wann sie drankommt, steht in den [nächsten Schritten](../next-steps.md).

## Ziel

Karte (BlueMap) und Statistik (Plan) auf einer eigenen Seite, aufgeräumter als die Seiten der Plugins. Sie holt beides intern ab, danach schließen die Webports
27011, 27012, 27016 und 27017 nach außen. Die Ports zum Spielen bleiben offen.

## Entschieden

- **Ort:** war Dokploy auf cs1 in Nürnberg. Seit 2027-01-01 ist ein interner Deploy-Server mit Dokploy im PrivateGSM-Netz geplant, dort braucht es keine VPN-Verbindung. Vor dem Ausrollen klären.
  Zu cs1: cs1 ist bisher in keinem VPN, braucht also zuerst eine eng begrenzte WireGuard-Verbindung zu Wings und Datenbank. Änderungen an Firewall und
  VPN nur nach Freigabe (Skill `privategsm-netzwerk`). Der Build einer Webseite hat cs1 schon einmal überlastet, vorher den freien Speicher prüfen.
- **Öffentlich:** Status und Adressen, Karte mit den Spielern live, Bestenlisten, Spielerprofile.
- **Code:** eigenes privates Repo `minecraft-cyberente-website`. Die übrigen Repos bleiben öffentlich.
- **Adminbereich:** Anmeldung über authentik. Er kann mindestens die [Whitelist](https://github.com/CyberDuckSpace/minecraft-cyberente-core/blob/master/docs/whitelist.md) bearbeiten, Core ist dafür vorbereitet (`source` = `WEBSITE`).
- **Server verwalten** (User, 2027-01-02), nur für Admins: starten, stoppen, neu starten; Spieler kicken, bannen, stummschalten, Whitelist; Konsole mit Log. Die Konsole steht mit Protokoll nur dem User offen.
- **Funktionen als Übersicht:** Was es gibt und was an ist, steht gut lesbar da und verweist auf die Doku auf GitHub. Umschalten geht dort nicht.
- **Chat** (User, 2027-01-02): sieht aus wie WhatsApp, mit Sprechblasen, die man anklicken kann. Man liest mit und schreibt selbst. Zuerst nur Admins, angemeldete Spieler mit verknüpftem
  Minecraft-Konto später. Mit Datenschutz und starker Verschlüsselung.
- **Einrichtung** über einen Assistenten beim ersten Start, der User richtet damit selbst ein.

## Vorschläge, noch nicht bestätigt

- **Technik:** Next.js mit TypeScript, `mysql2` ohne ORM, `openid-client` für authentik, `zod`, Live-Daten über Server-Sent Events. GitHub Actions baut das Docker-Image, nicht cs1.
- Assistent mit Einmal-Code aus dem Log, danach gesperrt.
- Eigener Datenbank-Nutzer: lesen, schreiben nur an der Whitelist.
- Im Adminbereich auch Spielersuche, volle Plan-Ansicht und ein Protokoll der Änderungen.
- Nie öffentlich: IP-Adressen, Herkunft, Chat.

## Vor dem Bauen klären

- Chat: wie lange er gespeichert bleibt, wer private Nachrichten sieht und was verschlüsselt wird (Übertragung, Speicher).
- Ob Spieler ihr Profil selbst verbergen können. Bis dahin blenden Admins einzelne Spieler aus.
