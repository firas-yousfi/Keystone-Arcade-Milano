# M5 - T1 · Approvazione sconti

Flusso Power Automate «Approvazione sconti», nella soluzione ARCADE dell'ambiente `ARCADE-dev`. Corretto e provato il 27/11/2026<!-- solo team --> (controllo del 24/11 in `controllo-m5-t1-t2.md`, decisione del 26/11 in `docs/decisioni/2026-11-26-controllo-delle-task.md`, sezione 4)<!-- fine solo team -->.

## Cosa fa

Quando un preventivo ha uno sconto oltre il 10% e fino al 20%, il direttore commerciale lo approva o lo rifiuta con un commento, e l'esito torna all'API. Fino al 10% il flusso non serve (il preventivo nasce già «da firmare»); oltre il 20% l'API rifiuta già la creazione (`422`). Regole decise dal cliente il 5/11 (C7).

### Come parte

Dall'app, con il pulsante **«Chiedi approvazione»** su un contratto «in approvazione» (`docs/lavoro-svolto/M4/chiedi-approvazione.md`):
`Approvazionesconti.Run(id del contratto, indirizzo dell'approvatore)`.

| Ingresso | Cosa è |
|---|---|
| `contrattoId` | L'identificativo del contratto (testo) |
| `approvatoreEmail` | Chi deve approvare. È un **parametro**: non è scritto nel flusso |

L'app non aspetta la risposta: la richiesta compare in **Approvazioni** di chi è indicato come approvatore, e l'esito si vede sul contratto.

### Schema

```mermaid
flowchart TD
    A[Pulsante «Chiedi approvazione»] --> B[Legge il contratto: elencoContratti]
    B --> C{Sconto oltre 10% e fino a 20%,<br/>stato «in approvazione»,<br/>preventivo non scaduto?}
    C -- No --> X[Si ferma: «Non riuscito» con il motivo scritto]
    C -- Sì --> D[Richiesta all'approvatore:<br/>espositore, stand, sconto %, imponibile]
    D --> E{La risposta ha un commento?}
    E -- No, meno di 3 volte --> D2[Rimanda la richiesta con<br/>«Serve un commento… tentativo N di 3»] --> E
    E -- No, dopo 3 volte --> Y[Si ferma: «Non riuscito»,<br/>nessun esito scritto]
    E -- Sì --> F[Scrive l'esito all'API: registraEsitoApprovazione]
    F -- Approva --> G[Contratto «da firmare»]
    F -- Rifiuta --> H[Contratto «annullato», stand libero]
    F -- Errore dell'API --> Z[Si ferma: «Non riuscito» con il messaggio dell'API]
```

### Messaggio all'approvatore

Titolo: «Approvazione sconto contratto» e l'id. Dettagli, su righe separate: espositore, stand, sconto richiesto in percentuale, totale (imponibile, IVA esclusa), e l'invito «Scrivi un commento: è obbligatorio, sia per approvare sia per rifiutare». Dal secondo tentativo, in cima: «Serve un commento per registrare la risposta».

### Esiti

| Situazione | Cosa succede |
|---|---|
| Approva con commento | `approvato`: il contratto passa a «da firmare»; l'API salva commento e chi ha approvato |
| Rifiuta con commento | `rifiutato`: il contratto passa ad «annullato» e lo stand si libera |
| Risposta senza commento | Nessun esito scritto: la richiesta si ripresenta (al massimo 3 volte). Dopo la terza l'esecuzione finisce «Non riuscita» e il contratto resta «in approvazione» |
| Contratto non idoneo (non «in approvazione», preventivo scaduto, sconto fuori fascia) | Nessuna richiesta. L'esecuzione finisce «Non riuscita» con il codice `APPROVAZIONE_NON_COMPLETATA` e il motivo scritto (stato, sconto, scadenza) |
| L'API risponde con un errore (`409`, `422`…) | L'esecuzione finisce «Non riuscita» con il messaggio dell'API; il contratto non cambia |

### Azioni usate e livello di licenza

| Azione | Livello |
|---|---|
| Avvio da Power Apps (V2), variabili, condizioni, cicli, «Termina» | Standard (incorporate) |
| «Avvia e attendi un'approvazione» (Standard approvals) | Standard |
| Connector «ARCADE Milano» (`elencoContratti`, `registraEsitoApprovazione`) | **Premium**: è un connector personalizzato (pagina Microsoft «Limits of automated, scheduled, and instant flows»: serve una licenza premium o di prova) |

## Come l'ho provato

Tutte le prove del 27/11, sui contratti di prova (stand liberi, sconto 15%). Le esecuzioni si leggono nella cronologia del flusso.

| Ora (italiana) | Prova | Esito |
|---|---|---|
| 12:47 | Richiesta; prima risposta **senza commento** | Nessun esito scritto; subito dopo la risposta arriva una **seconda richiesta** con «tentativo 2 di 3» |
| 12:56 | Stessa esecuzione: seconda richiesta, **Approva con commento** | `registraEsitoApprovazione` risponde `200`; contratto «da firmare», con approvatore e commento salvati. Esecuzione riuscita (9 min 33 s) |
| 13:07 | Altro contratto, **Rifiuta con commento** | `200`; contratto «annullato». Esecuzione riuscita |
| 17:09 | Esecuzione rilanciata sul contratto ormai «annullato» | Nessuna richiesta; «Non riuscita» con il motivo «…stato «annullato»… La richiesta parte solo per un contratto «in approvazione»…» |
| 17:37 | Dal pulsante dell'app, **Approva con commento**, con il connector 1.3.0 | `200`; contratto «da firmare». Esecuzione riuscita |
| 28/11, 20:44 | Dal pulsante, con un indirizzo dell'approvatore che **non è un utente dell'organizzazione** | La richiesta non viene creata (`InvalidApprovalCreateRequestAssignedToNoValidUsers`). Il flusso finiva «Riuscita» senza dire niente<!-- solo team --> (difetto trovato in questa prova)<!-- fine solo team -->; corretto, e rilanciata la stessa esecuzione alle 20:52: «Non riuscita» con il motivo |
| 29/11, 13:35 | Approvatore letto dal listino; **Approva con commento** su `C2026-9007` | `200`; contratto «da firmare», commento e approvatore salvati. Esecuzione riuscita |
| 29/11, 14:12 | Approvatore diverso, letto dal listino, su `C2026-9008`; **Rifiuta con commento** | L'indirizzo passato dall'app è quello scritto in Gestione; `200`; contratto «annullato», stand libero |

<!-- solo team -->
Prima delle correzioni il 22/11 una risposta senza commento faceva fallire il flusso con `422` «Il commento è obbligatorio»: è il caso che ora è gestito.
<!-- fine solo team -->

**Non provati**:
- uno sconto fino al 10% e uno oltre il 20% lanciati sul flusso: percorrono lo stesso ramo del contratto non idoneo (provato alle 17:09), ma non sono stati eseguiti uno per uno;
- la risposta senza commento **per tre volte di seguito** (si è provata solo la prima, seguita da una risposta con commento);
- un errore dell'API (`409`, `422`) alla registrazione dell'esito: la gestione è nel flusso, ma l'errore non è stato provocato.

### Esecuzioni al mese

Circa 12 preventivi all'anno superano il 10% (174 contratti su 198 sono fino al 10%): in esercizio **1–2 esecuzioni al mese**. Nel mese delle prove, tra tentativi e prove di errore, meno di 40. Ogni richiesta è **una sola esecuzione**, anche se l'approvatore risponde più volte (i tentativi stanno nello stesso ciclo). Il limite è di 750 esecuzioni di flusso al mese per tutti i flussi insieme (ambiente Developer). Nel mese della fiera la somma dei quattro flussi è circa 395 (360 dell'allerta, 31 dei solleciti, 2 di questo flusso e 2 della campagna), prove escluse.

## Cosa ho deciso

- **Il commento è sempre obbligatorio** (anche per approvare), come chiede il contratto API. Con una risposta senza commento il flusso **ridomanda**, al massimo 3 volte; poi si ferma e dice il motivo. Scelta di Andrea Asselle del 27/11 tra «ridomandare» e «fermarsi subito».
- **Il totale mostrato è l'imponibile (IVA esclusa)**: è il valore su cui si calcolano contratti e pagamenti.
- **Prima di chiedere l'approvazione il flusso controlla** sconto, stato «in approvazione» e validità del preventivo (`valido_fino_al`, ora italiana).
- **Gli errori dell'API non restano silenziosi**: l'esecuzione finisce «Non riuscita» con il messaggio.
- **Anche una richiesta che non può essere creata** (per esempio l'approvatore non è un utente dell'organizzazione) fa finire l'esecuzione «Non riuscita», con il motivo: prima il flusso risultava «Riuscito». L'app non lo sa: il flusso non risponde all'app, quindi il pulsante dice «Richiesta inviata» anche in quel caso.
- **Gli ingressi del flusso non cambiano**, per non rompere il pulsante dell'app.
- **`X-Utente-Email`** (connector 1.3.0, obbligatoria in ogni operazione): per la lettura il flusso passa un utente demo con ruolo commerciale, per la registrazione un utente demo con ruolo amministratore (`registraEsitoApprovazione` risponde `403` a un commerciale). Sono valori di prova (M8 - T11).

## Limite noto: l'attesa

Nessun documento definisce tempi di risposta, promemoria o sostituto dell'approvatore, e C7 non li chiede (decisione del 1/11). Se l'approvatore non risponde, la richiesta resta in attesa (al massimo 30 giorni, il limite di Power Automate), il preventivo resta «in approvazione» e il commerciale può ripiegare su uno sconto fino al 10%, che non richiede approvazione.

## Cosa resta aperto

1. **Sconto fino al 10% e oltre il 20%** non eseguiti uno per uno (vedi sopra).
<!-- solo team -->
2. **Il flusso corretto non è ancora in Git.** L'esportazione del 23/11 è precedente alle correzioni: va rifatta (Andrea Comin, M9 - T2).
<!-- fine solo team -->
3. **L'approvatore.** Dal 29/11 l'app non scrive più l'indirizzo: lo legge da `leggiListino` (`destinatari.direttore_commerciale`, pagina Gestione) a ogni pressione di «Chiedi approvazione» (vedi [chiedi-approvazione.md](../M4/chiedi-approvazione.md)). **Deve essere un utente dell'organizzazione**, altrimenti la richiesta non viene creata. Va scelto con il team chi risponde alle richieste durante la demo.
4. **L'utente di `X-Utente-Email`** nel flusso è un valore di prova fisso: con l'app che passa il ruolo (M8 - T6) va preso dall'utente reale che avvia il flusso.
5. **Connessioni personali.** Chiunque lanci il flusso da un altro account deve avere le proprie connessioni. La task chiede un account di servizio: lo decide il team.<!-- solo team --> «Standard approvals» è di Andrea Asselle e «ARCADE Milano» di Babacar Sy. Il vecchio riferimento «Standard approvals» di Babacar non è più usato dal flusso.<!-- fine solo team -->
<!-- solo team -->
6. **Contratti di prova** C2026-9004, C2026-9005, C2026-9006, C2026-9007 e C2026-9008 (e quelli di prove precedenti): da togliere entro l'1/12.
<!-- fine solo team -->
