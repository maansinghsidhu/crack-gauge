# Datenschutzrichtlinie — CrackGauge (`com.northfield.crackgauge`)

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (`Maani Singh`), 89 Queens Head Road, Birmingham, Großbritannien  
**Kontakt:** `maanindersinghsidhu@gmail.com`

## 1. Offline-First-Architektur
CrackGauge funktioniert zu 100 % offline für Rissbreitenvergleich, Schubvektorklassifizierung, statische Triage, raumbezogene Mängelprotokollierung und CSV/Text-Exporte. Für die Nutzung der Hauptinspektionswerkzeuge ist kein Konto oder Login erforderlich.

## 2. Kamera & Lokaler Fotospeicher
Die optionale Berechtigung `CAMERA` betreibt das taschenlampenverriegelte Makro-Fadenkreuz und ermöglicht das Anhängen von Mängel-Fototafeln an Ihr lokales Rauminspektionsprotokoll. Fotos werden im app-privaten Speicher (`files/photos/`) gespeichert und niemals automatisch hochgeladen.

## 3. Optionale Pro-Funktionen (KI-Triage, Abrechnung & Cloud-Synchronisierung)
- **Google Play Billing:** Abonnements und lebenslange Freischaltungen werden direkt über Google Play Billing (`billing-ktx`) abgewickelt. CrackGauge erfasst oder speichert keine Zahlungskartendaten.
- **Gemini 2.5 Flash KI-Triage (Pro, Opt-In):** Wenn Sie online explizit auf **KI-Foto-Triage** tippen, werden die ausgewählte Rissfototafel und kalibrierte Geometriemessungen über Firebase AI Logic gesendet, um strukturierte Triage-Empfehlungen zu generieren.
- **Geräteübergreifende Cloud-Synchronisierung (Pro, Opt-In):** Wenn Sie sich optional über den Credential Manager mit Google anmelden, werden Ihre Immobiliendatensätze, Mängel, Einstellungen und der KI-Triage-Verlauf mit Ihrem privaten, mandantengesicherten Cloud Firestore-Pfad synchronisiert (`/users/{uid}/...` in der Datenbank `crack-gauge` unter dem Projekt `fleet-02-maani`). Sie können sich jederzeit abmelden.

## 4. Datenaufbewahrung & Löschung
Alle lokalen Inspektionsdatensätze können innerhalb der App oder durch Deinstallieren von CrackGauge gelöscht werden. Um die Löschung optionaler Cloud Firestore-Synchronisierungsdatensätze zu beantragen, senden Sie eine E-Mail an `maanindersinghsidhu@gmail.com`.

## 5. Informativer Haftungsausschluss
CrackGauge bietet eine informative visuelle Triage gemäß den ASHI/ACI 224R-Richtlinien und ersetzt keine statische Inspektion durch einen lizenzierten professionellen Ingenieur (PE).
