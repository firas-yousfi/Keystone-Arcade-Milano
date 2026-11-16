# Regione e livello dell'API vera, e come si pubblica

Deciso il 16/11/2026 da Andrea Asselle. Firas Yousfi gli ha lasciato carta bianca su regione, livello e pubblicazione dell'API vera (comunicato da Andrea Asselle). Stato: `[DECISO]`. Persone, ore e date delle task non cambiano.

Completa `docs/decisioni/2026-11-02-hosting-dell-api-e-del-database.md` e `docs/decisioni/2026-11-05-abbonamento-azure-di-albert.md`, che non si riscrivono: dove i testi dicono cose diverse vale questo. Azure resta la scelta e l'abbonamento resta quello di Albert. **Questa decisione si discosta dal testo del 2/11 su un punto: la regione dell'API vera non è detto che sia nell'Unione Europea** (vedi sezione 2).

## 1. Cosa si decide

- **Livello dell'API vera: si parte da F1 (gratuito) e si passa a B1 se serve.** Il livello di un piano App Service si può cambiare anche dopo la creazione («Scale up» nel portale) e si paga a ore, quindi il passaggio a B1 e il ritorno a F1 costano poco. B1 va bene se il credito di Albert basta (oggi basta, vedi sezione 5).
- **Regione dell'API vera: `norwayeast`.** È la regione in cui il piano F1 si può creare: nelle regioni dell'Unione Europea consentite dall'abbonamento la quota di F1 era 0. La regione di un piano non si cambia dopo la creazione: se si passa a B1, resta Norway East.
- **Come si pubblica l'API vera.** Dal portale Azure con Cloud Shell, come è stato fatto per l'API finta il 16/11/2026: si carica il pacchetto e si lanciano a mano gli stessi comandi `az webapp` che userebbe lo script. Se l'amministratore dell'istituto sblocca l'accesso da riga di comando, si può tornare a uno script, ma non si aspetta lo sblocco.
- **Il database non è deciso qui** (vedi sezione 4).

## 2. Perché

- **Perché si parte da F1.** Costa 0 € finché non serve di più, e il passaggio a B1 è reversibile e a ore. Il credito di Albert (79 €) non è il vincolo: lo è la quota, che esiste per F1 solo in Norway East.
- **Perché Norway East anche se non è nell'UE.** La decisione del 2/11 chiedeva i dati in UE. Il brief del cliente (`docs/cliente/`) chiede solo di trattare i nomi come dati personali, non una regione. La Norvegia è nello Spazio economico europeo, dove vale il GDPR; i nomi e le email sono inventati e il repository è privato. Il rischio è basso e la scelta è dichiarata qui; se qualcuno chiede dove stanno i dati, la risposta è «in Norvegia (SEE), perché è la regione in cui il piano gratuito si poteva creare».
- **Cosa si perde.** Una regione dell'UE per l'API vera non si può più scegliere senza ricreare il piano, e per un piano in UE serve partire direttamente da B1 (si paga da subito, circa 13 USD al mese). Se il team decide che l'UE è un obbligo, si ricrea il piano e si sposta l'app.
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
| Prezzi dalla schermata dei piani del portale | F1 gratis (1 GB, nessuno SLA); B1 0,018 USD/h, 12,921 USD al mese (1 vCPU, 1,75 GB, SLA 99,95%): è la cifra della decisione del 2/11 (0,0162 €/h, circa 11,83 € al mese) in un'altra valuta |

## 4. Cosa non è verificato

- **Il database PostgreSQL gestito.** Regione, quota e se resta nell'offerta gratuita per 12 mesi (era «da verificare alla creazione» nella decisione del 2/11). La decisione del 2/11 chiede la stessa regione dell'API: se il database non si può creare in Norway East, si decide di nuovo.
- **La quota dei piani Basic in Norway East**, per il passaggio a B1: si vede solo provando.
- **Se un'API Java (Spring Boot) regge i limiti di F1** (60 minuti di CPU al giorno, nessun «Always On», 1 GB di memoria): da provare con l'API vera.
- **Se App Service offre Java 25.** L'API è in Java 25 con Spring Boot 4.1.2 (`api/arcade/LEGGIMI.md`) e M9 - T2 chiede già di controllare che l'hosting offra Java 25: nello stack di App Service si vede alla creazione dell'app.
- **Come si pubblica un'API Java** con Cloud Shell: i comandi esatti per il pacchetto dell'API vera vanno scritti nel documento della task e provati.

## 5. Il credito e il passaggio a B1

Il 2/11 il passaggio a B1 era una conferma di Firas. Il 16/11 Andrea Asselle, a cui Firas ha lasciato carta bianca, decide: B1 va bene finché il credito di Albert basta.

- **Conti.** Il credito di Albert è di circa 79 € (dato di Albert, comunicato da Andrea Asselle il 16/11). B1 costa circa 0,0162 €/h, cioè circa 11,83 € al mese e circa 15,6 € dal 10/11 al 20/12: il credito basta.
- **Se il credito scende** (per esempio per il database), Albert lo controlla in «Gestione costi» (Cost Management) del portale e si decide di nuovo (F1, o piano B).

## 6. Piano B

Resta quello della decisione del 2/11: Render per l'API e Neon per il database (le regioni sono quelle scritte in quella decisione). Si usa se l'abbonamento di Albert non si può usare o se il credito finisce.
