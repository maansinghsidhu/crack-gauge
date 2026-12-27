# Informativa sulla Privacy — CrackGauge (`com.northfield.crackgauge`)

**Data di Entrata in Vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`Maani Singh`), 89 Queens Head Road, Birmingham, Regno Unito  
**Contatto:** `maanindersinghsidhu@gmail.com`

## 1. Architettura Offline-First
CrackGauge funziona al 100% offline per il confronto della larghezza delle crepe, la classificazione dei vettori di taglio, il triage strutturale, la registrazione dei difetti stanza per stanza e le esportazioni in CSV/testo. Non è richiesto alcun account o accesso per utilizzare gli strumenti di ispezione principali.

## 2. Fotocamera e Archiviazione Locale delle Foto
L'autorizzazione opzionale `CAMERA` alimenta la sovrapposizione del reticolo macro con torcia e consente di allegare targhette fotografiche dei difetti al registro di ispezione della stanza locale. Le foto sono memorizzate nello spazio di archiviazione privato dell'app (`files/photos/`) e non vengono mai caricate automaticamente.

## 3. Funzionalità Pro Opzionali (Triage IA, Fatturazione e Sincronizzazione Cloud)
- **Google Play Billing:** Abbonamenti e sblocchi a vita sono gestiti direttamente da Google Play Billing (`billing-ktx`). CrackGauge non raccoglie né memorizza i dettagli delle carte di pagamento.
- **Triage IA Gemini 2.5 Flash (Pro, Opt-In):** Quando tocchi esplicitamente **Triage Fotografico IA** mentre sei online, la foto della crepa selezionata e le misurazioni geometriche calibrate vengono inviate tramite Firebase AI Logic per generare indicazioni di triage strutturate.
- **Sincronizzazione Cloud Multidispositivo (Pro, Opt-In):** Se decidi di effettuare l'accesso con Google tramite Credential Manager, i record delle tue proprietà, i difetti, le preferenze e la cronologia del triage IA si sincronizzano con il tuo percorso Cloud Firestore privato protetto da tenant (`/users/{uid}/...` nel database `crack-gauge` sotto il progetto `fleet-02-maani`). Puoi disconnettersi in qualsiasi momento.

## 4. Conservazione ed Eliminazione dei Dati
Tutti i record di ispezione locale possono essere eliminati all'interno dell'app o disinstallando CrackGauge. Per richiedere l'eliminazione dei record di sincronizzazione opzionali di Cloud Firestore, inviare un'e-mail a `maanindersinghsidhu@gmail.com`.

## 5. Esclusione di Responsabilità Informativa
CrackGauge fornisce un triage visivo informativo in linea con le linee guida ASHI/ACI 224R e non sostituisce l'ispezione strutturale di un ingegnere professionista (PE) abilitato.
