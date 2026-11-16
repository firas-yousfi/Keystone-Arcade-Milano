# Regione dell'API vera e del database, e come si pubblica

Deciso il 16/11/2026 da Andrea Asselle. Firas Yousfi gli ha lasciato la scelta (comunicato da Andrea Asselle). Stato: `[DECISO]`. Persone, ore e date delle task non cambiano.

Completa `docs/decisioni/2026-11-02-hosting-dell-api-e-del-database.md` e `docs/decisioni/2026-11-05-abbonamento-azure-di-albert.md`, che non si riscrivono: dove i testi dicono cose diverse vale questo. Azure resta la scelta e l'abbonamento resta quello di Albert.

## 1. Cosa si decide

- **Regione dell'API vera e del database.** Si prova prima a creare le risorse in una regione dell'Unione Europea consentita dall'abbonamento: `francecentral`, `polandcentral`, `germanywestcentral`. Se in quelle la creazione non riesce (per esempio per la quota), si usa `norwayeast`. La regione scelta alla fine si scrive nel documento della task che crea le risorse.
- **Come si pubblica l'API vera.** Si pubblica dal portale Azure con Cloud Shell, come è stato fatto per l'API finta il 16/11/2026: si carica il pacchetto e si lanciano a mano gli stessi comandi `az webapp` che userebbe lo script. Se l'amministratore dell'istituto sblocca l'accesso da riga di comando, si può tornare a uno script, ma non si aspetta lo sblocco.

## 2. Perché

- **Perché prima l'UE.** La decisione del 2/11 chiede i dati in UE (nomi ed email sono inventati ma si trattano come dati personali, `AGENTS.md`). Le tre regioni UE sono consentite dall'abbonamento, quindi vanno provate per prime.
- **Perché Norway East come ripiego.** È l'unica regione in cui l'app dell'API finta si è potuta creare: nelle regioni UE provate la quota del livello gratuito F1 era 0. Per l'API vera il livello può essere diverso (la quota dei piani a pagamento è un'altra), quindi la prova va rifatta. La Norvegia non è nell'UE ma è nello Spazio economico europeo, dove vale il GDPR; il repository è privato e i dati sono inventati.
- **Perché Cloud Shell.** L'accesso con codice dall'Azure CLI in Docker è bloccato per l'account di Albert dalla policy dell'istituto («flusso di autenticazione limitato dall'amministratore»). Il portale funziona. Cloud Shell esegue gli stessi comandi e non serve installare niente sul computer.

## 3. Cosa è stato verificato (16/11/2026)

| Punto | Esito |
|---|---|
| Regioni consentite dall'abbonamento Azure for Students | `francecentral`, `polandcentral`, `germanywestcentral`, `norwayeast`, `switzerlandnorth` (elenco dato dal portale) |
| Creazione dell'app dell'API finta in `francecentral` | Errore di quota: «Current Limit (F1 VMs): 0» |
| Creazione nelle altre regioni UE | Provata da Andrea Asselle, stesso errore |
| Creazione in `norwayeast` | Riuscita |
| Pubblicazione dell'API finta da Cloud Shell | Riuscita, `RuntimeSuccessful`; `node prova.mjs <indirizzo>` dà 27 controlli su 27 |
| Accesso dell'Azure CLI da Docker con l'account di Albert | Bloccato dalla policy dell'istituto |

## 4. Cosa non è verificato

- **La quota dei piani a pagamento (Basic B1) nelle regioni UE.** Si vede solo provando a creare il piano.
- **La disponibilità del database PostgreSQL gestito in una regione UE consentita**, e se resta nell'offerta gratuita per 12 mesi (era «da verificare alla creazione» nella decisione del 2/11).
- **Se il database e l'API devono stare nella stessa regione.** Resta valida la decisione del 2/11 (stessa regione), da rispettare se possibile.
- **Come si pubblica un'API Java** con Cloud Shell: i comandi esatti per il pacchetto dell'API vera vanno scritti nel documento della task e provati.

## 5. Il livello del piano: B1 va bene se il credito basta

Il 2/11 il passaggio a B1 era una conferma di Firas. Il 16/11 Andrea Asselle (a cui Firas ha lasciato la scelta) decide: **B1 va bene, finché il credito di Albert basta** (oggi basta). Finché non serve, per sviluppare e provare si resta su F1.

- **Conti.** Il credito di Albert è di circa 79 € (comunicato da Andrea Asselle il 16/11). B1 costa circa 0,0162 €/h, cioè circa 11,83 € al mese e circa 15,6 € dal 10/11 al 20/12: resterebbero circa 63 €.
- **Condizione soddisfatta.** Il credito residuo è di circa 79 € (dato di Albert, 16/11) e B1 fino al 20/12 ne costa circa 15,6: il credito basta. Se in seguito il credito scendesse sotto quanto serve fino al 20/12 (per esempio per il database), Albert lo controlla in «Gestione costi» (Cost Management) del portale e si decide di nuovo (F1, o piano B).
- **Il database** resta da verificare (sezione 4): non è compreso in questi conti se non rientra nell'offerta gratuita di 12 mesi.
- **Regione e livello sono legati.** Con F1 l'app si crea solo dove c'è la quota (oggi Norway East); con B1 si può provare prima una regione UE, perché la quota è un'altra (da verificare).

## 6. Piano B

Resta quello della decisione del 2/11: Render per l'API e Neon per il database (le regioni sono quelle scritte in quella decisione). Si usa se l'abbonamento di Albert non si può usare o se il credito finisce.
