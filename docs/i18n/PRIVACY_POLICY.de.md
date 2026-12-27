# Datenschutzrichtlinie — ClauseCraft

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adresse:** 89 Queens Head Road, Birmingham, UK  

## 1. Lokale Verarbeitung
ClauseCraft wurde entwickelt, um Verträge, NDAs und Leistungsbeschreibungen direkt auf Ihrem Gerät mithilfe einer Offline-Regelengine und lokalem Room/DataStore-Speicher zu analysieren. Kernscanning, die 8-Säulen-Risiko-Heatmap und der Honorarsimulator erfordern keine Kontoerstellung und keine Internetverbindung.

## 2. Optionale Cloud-Funktionen (Pro & Sync)
- **Multimodale KI-Redline-Analyse:** Nur wenn Sie die Pro Gemini 2.5 Flash KI-Analyse explizit auslösen, wird der ausgewählte Vertragsauszug, die PDF oder der Screenshot sicher per HTTPS an Google Firebase AI Logic zur Redline-Erstellung übertragen.
- **Optionaler Google-Login & Cloud-Sync:** Wenn Sie sich über den Google Credential Manager anmelden, authentifiziert sich ClauseCraft gegen einen dedizierten Identity Platform Tenant (`clausecraft-b1rp2`) und speichert Ihre synchronisierten Vertragsmetadaten strikt unter Ihrem privaten Pfad (`/users/{uid}/...`) in Cloud Firestore (`clausecraft`).
- **Google Play Billing:** Abonnements und lebenslange Freischaltungen werden von Google Play abgewickelt; Northfield Software LTD erhält oder speichert niemals Zahlungskartennummern.

## 3. Berechtigungen & Datenkontrolle
ClauseCraft fordert keine sensiblen Laufzeitberechtigungen an (keine Kamera, Kontakte oder breiten Speicherberechtigungen). Dokumenten- und Bildimporte nutzen das Android Storage Access Framework (SAF) und den berechtigungsfreien Photo Picker. Sie können gespeicherte Deals im Tresor löschen oder die Löschung von Kontodaten über das [Northfield Privacy Portal](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#clausecraft) anfordern.
