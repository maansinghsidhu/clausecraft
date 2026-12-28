# Informativa sulla privacy — ClauseCraft

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Indirizzo:** 89 Queens Head Road, Birmingham, UK  

## 1. Elaborazione local-first
ClauseCraft è progettato per analizzare contratti, NDA e dichiarazioni di lavoro (SOW) direttamente sul tuo dispositivo utilizzando un motore di regole offline e l'archiviazione locale Room/DataStore. La scansione di base, la mappa rischi a 8 pilastri e il simulatore di tariffa scope-creep non richiedono alcuna creazione di account né connettività Internet.

## 2. Funzionalità cloud facoltative (Pro e sincronizzazione)
- **Analisi redline IA multimodale:** solo quando avvii esplicitamente l'analisi IA Pro con Gemini 2.5 Flash, l'estratto di contratto, il PDF o lo screenshot selezionato viene trasmesso in modo sicuro tramite HTTPS a Google Firebase AI Logic per la generazione dei redline.
- **Accesso Google e sincronizzazione cloud facoltativi:** se scegli di accedere tramite Google Credential Manager, ClauseCraft esegue l'autenticazione su un tenant dedicato di Identity Platform (`clausecraft-b1rp2`) e archivia i metadati dei contratti sincronizzati esclusivamente nel tuo percorso utente privato (`/users/{uid}/...`) su Cloud Firestore (`clausecraft`).
- **Google Play Billing:** gli abbonamenti e gli sblocchi a vita sono elaborati da Google Play; Northfield Software LTD non riceve né memorizza mai i numeri delle carte di pagamento.

## 3. Autorizzazioni e controllo dei dati
ClauseCraft non richiede alcuna autorizzazione runtime sensibile (nessun accesso a fotocamera, contatti o archiviazione estesa). Le importazioni di documenti e immagini utilizzano Android Storage Access Framework (SAF) e il selettore foto senza autorizzazioni (Photo Picker). Puoi eliminare gli accordi salvati all'interno dell'Archivio oppure richiedere l'eliminazione dei dati dell'account tramite il [Portale Privacy di Northfield](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#clausecraft).