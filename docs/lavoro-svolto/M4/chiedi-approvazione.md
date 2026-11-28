# Il pulsante «Chiedi approvazione» (M4 - T6, 26/11/2026)

Lavoro in più di M4 - T6, chiesto dalla decisione del 23/11 (`docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`,
riga 3) e da M5 - T1 (passo 3) e M8 - T6 (passo 3): l'app non chiamava il flusso «Approvazione sconti», e ora sì.

## Cosa fa

Nella schermata Contratti, su un contratto **«in approvazione»** (sconto dal 10% al 20%) compare il pulsante
**«Chiedi approvazione»**, al posto di «Firma». Lo vedono amministratore e commerciale, come «Firma».

- **Alla pressione** l'app avvia il flusso con l'id del contratto e l'indirizzo dell'approvatore:
  `Approvazionesconti.Run(id contratto, EmailApprovatore)`. Il flusso manda la richiesta all'approvatore, che approva o
  rifiuta con un commento; poi il flusso scrive l'esito nell'API e il contratto passa a «da firmare» (approvato) o
  «annullato» (rifiutato).
- **Subito dopo** il pulsante diventa «Richiesta inviata» e si spegne per quel contratto, così non parte due volte. La
  nota sotto dice a chi è andata la richiesta. L'esito **non compare da solo**: l'approvazione può durare minuti e per
  vederlo si riapre Contratti, che rilegge l'elenco a ogni apertura.
- **Se l'avvio non riesce** compare il riquadro rosso che «Firma» usa già per gli errori, con titolo «Errore», e il
  pulsante resta acceso per riprovare.
- **«Firma»** si vede solo sui contratti «da firmare». Sugli «in approvazione» prima era visibile ma spenta; ora c'è solo
  il pulsante nuovo. Quando l'approvazione arriva, il contratto diventa «da firmare» e «Firma» ricompare da sola.

## Le formule, in parole

- `EmailApprovatore` (in `App.Formulas`): l'indirizzo dell'approvatore, in un solo posto. Oggi è un indirizzo del team,
  **solo per le prove**<!-- solo team --> (l'account di Andrea Asselle)<!-- fine solo team --> (vedi «Cosa resta aperto», punto 1).
- `ctxRichiesta` (variabile di contesto di Contratti): l'id del contratto per cui, in questa apertura della schermata, è
  stata inviata la richiesta. Si legge in tre punti che si ricalcolano di continuo (il testo e lo stato del pulsante, la
  nota), per questo una variabile di contesto e non una formula scritta tre volte. Si scrive alla pressione e si azzera
  in `OnVisible`.
- `OnSelect` del pulsante: azzera errore e richiesta; poi `IfError(Run(...), riquadro d'errore, richiesta inviata)`. Se
  l'avvio dà errore scrive in `ctxErrore` un record con `stato: 0` e il messaggio (il titolo diventa «Errore»); se non
  dà errore scrive `ctxRichiesta`.
- La **nota** sotto il pulsante cambia solo per i contratti «in approvazione»: «Richiesta inviata a …» se
  `ctxRichiesta` è quel contratto, altrimenti la frase di prima.

<!-- solo team -->
## Come l'ho collegato al flusso

Il flusso sta nella soluzione ARCADE ed è di Babacar, con le sue due connessioni. Aggiungerlo all'app ha richiesto più
della prova:

| Cosa | Esito |
|---|---|
| **Coproprietà del flusso** | Babacar ha aggiunto Andrea Asselle come coproprietario. Non basta: Power Apps vuole che chi aggiunge il flusso sia autorizzato su **ogni** connessione (`ConnectionAuthorizationFailed`; pagina Microsoft «Error codes on Flow run») |
| **Connessione «ARCADE Milano»** | Babacar l'ha condivisa con Andrea Asselle come «Può modificare» (26/11, mattina). Da quel momento l'errore non la nomina più |
| **Connessione «Standard approvals»** | Power Automate dice che **si può condividere solo con le entità servizio**, quindi non con una persona. Spegnere e riaccendere il flusso (Babacar) non è bastato |
| **Soluzione adottata** | Dall'editor del flusso, da Andrea Asselle come coproprietario: nuovo riferimento di connessione alle approvazioni, con la sua connessione, sull'azione «Avvia e attendi un'approvazione», poi salvato. Dopo, «Add a flow» ha funzionato |
| **Cosa cambia** | Le richieste di approvazione partono **a nome di Andrea Asselle** (lo dice la colonna «Richiesto da»). La logica del flusso e le chiamate all'API non sono cambiate |

I riferimenti creati nei tentativi sono tre, tutti chiamati «Standard approvals»: con la prima e la terza i valori
dinamici dell'azione diventavano illeggibili, con la seconda no. Ho usato la seconda. Gli altri due li ho eliminati il
26/11 da Soluzioni → ARCADE, dopo aver controllato nell'azione quale riferimento usa il flusso (`ARCADE-296d6`); il
flusso non segnala errori e resta acceso.
<!-- fine solo team -->

## Come l'ho provato (26/11)

Dall'app, in anteprima (F5), sull'API vera di Azure, con il contratto `C2026-0002`, «in approvazione» dal 22/11:

| # | Prova | Esito |
|---|---|---|
| 1 | Contratti, filtro «in approvazione», scelgo `C2026-0002` | c'è «Chiedi approvazione» e non c'è «Firma» |
| 2 | Premo «Chiedi approvazione» | il flusso risulta **in esecuzione** nella cronologia di Power Automate |
| 3 | Approvazioni di Power Automate | la richiesta «Approvazione sconto contratto C2026-0002» compare, ricevuta alle 12:41, «Richiesto da» Andrea Asselle |
| 4 | Approvo con un commento | l'esecuzione finisce |
| 5 | Riapro Contratti | `C2026-0002` risulta «da firmare» e «Firma» è di nuovo visibile |
| 6 | **Rifiuto.** Da Planimetria creo un preventivo con sconto del 15% sullo stand `P1-C07` (36 m², angolo) | nasce `C2026-9003`, «in approvazione» |
| 7 | «Chiedi approvazione» sul nuovo contratto; in Approvazioni lo rifiuto con un commento | la richiesta parte e si rifiuta come la prima |
| 8 | Riapro Contratti, filtro «annullato» | `C2026-9003` è **«annullato»**, imponibile 6.395,40 € (7.524,00 € a listino meno il 15%), «Non firmato», e la nota dice «Preventivo rifiutato dal direttore commerciale: non si può firmare». Lo stand risulta di nuovo libero (confermato da Andrea) |

Andrea Asselle ha confermato che tutti i passaggi sono andati come previsto. Non ho screenshot dell'app: nella nota
compare l'email di prova.

**Controlli tecnici:** compilazione pulita due volte; riletto da Studio, identico a quello scritto; i 60 controlli di
Contratti nello stesso ordine (il pulsante sta tra «Firma» e il velo della finestra di firma, che deve restare sopra);
le altre otto schermate identiche a prima; App Checker con le 6 avvertenze di prima e accessibilità con le 2 di prima
(entrambe su `penContrFirma`): il pulsante nuovo non ne aggiunge.

**Salvataggio e pubblicazione:** l'app, con il pulsante e con la scadenza di Rinnovi letta dal database (vedi
[prelazione-e-rinnovo.md](prelazione-e-rinnovo.md)), è stata salvata e pubblicata il 26/11 da Andrea Asselle.<!-- solo team --> Lo scrivo
perché la modifica di Rinnovi del 24/11 era andata persa prima di arrivare al salvataggio, e l'ho trovata assente solo il
26/11: salvare in Studio subito dopo ogni modifica fa parte del lavoro.<!-- fine solo team -->

## Cosa ho deciso

- **Un solo approvatore, con l'indirizzo fisso in una formula.** Il cliente ha risposto (C7) che dal 10% al 20% approva il
  direttore commerciale, uno solo, e il progetto non ha un sostituto (decisione del 1/11). Avevo proposto un campo email
  nel pannello e l'ho scartato: **chi vende sceglierebbe chi approva**, e il controllo del direttore non servirebbe più.
- **«Firma» sparisce sugli «in approvazione»** invece di restare spenta: il pulsante nuovo prende il suo posto, senza
  dividere la riga in due.
- **Il pulsante dice solo che la richiesta è partita.** L'approvazione può durare minuti, quindi l'app non mostra
  l'esito: si vede riaprendo Contratti.

## Cosa resta aperto

1. **L'indirizzo dell'approvatore.** Oggi è un indirizzo del team, per le prove: per la demo va letto dagli indirizzi della pagina Gestione.
<!-- solo team -->
   Oggi `EmailApprovatore` è l'account di Andrea Asselle, per provare. Per la demo serve
   una **casella vera** scelta dal team: `demo.approvatore@esempio.test` è un utente del database e non è detto che
   abbia una casella. Va cambiato in `App.Formulas` **prima dell'esportazione di Andrea Comin**, così l'email di una
   persona non finisce nel repository.
<!-- fine solo team -->
2. **Le connessioni del flusso sono personali:** se un account scade o perde la licenza, le richieste non partono; dopo il 15/12 vanno rifatte nell'ambiente di chi riceve il sistema.
<!-- solo team -->
   Dipendono da due persone: «ARCADE Milano» da Babacar, le approvazioni da Andrea Asselle.
   Se un account scade o perde la licenza, le richieste non partono. Dopo il 15/12 vanno rifatte nell'ambiente di chi
   riceve il sistema. Se Babacar cambia le connessioni del flusso, il flusso va **tolto e riaggiunto all'app** (pagina
   Microsoft citata sopra). Babacar è stato avvisato del cambio il 26/11.
<!-- fine solo team -->
<!-- solo team -->
3. **Il riferimento «Standard approvals ARCADE-87680»** è di Babacar e il flusso «Approvazione sconti» non lo usa più
   (usa `ARCADE-296d6`, di Andrea Asselle). Non so se lo usa un altro flusso: decide Babacar se toglierlo. Gli altri due
   riferimenti creati nei tentativi sono già stati tolti il 26/11.
4. **Due difetti del flusso, di Babacar:** il titolo della richiesta è «Approvazione sconto contrattoC2026-0002» (manca lo
   spazio), e nei dettagli il valore dello sconto sta dopo la frase «Sconto richiesto: % (inserire commento
   obbligatorio)» invece che dentro. Il secondo era il punto 5 del controllo del 21/11. Gliel'ho scritto il 26/11.
<!-- fine solo team -->
5. **Non provato:** lo **sconto fino al 10%** e **oltre il 20%** (il flusso non dovrebbe partire), l'**avvio che
   fallisce** (il riquadro rosso) e i due ruoli separatamente: ho provato con quello che l'app usa di base.
6. **Più approvatori.** Non servono (C7). Se un giorno servissero, il flusso scrive nell'API l'indirizzo che riceve e
   non quello di chi risponde, e l'API accetta una sola email: andrebbe cambiato il flusso.
<!-- solo team -->
7. **Sorgenti in Git:** l'app nel repository è ancora quella esportata il 23/11; va riesportata con M3 - T11 (Andrea
   Comin) dopo la pubblicazione.
8. **Dati di prova rimasti nel database di Azure:** `C2026-9003` («annullato», stand `P1-C07`, numero dato dall'API come
   massimo più uno), con `C2026-0002` (approvato il 26/11) e `C2026-0003`. Il 1/12 i contratti 2026 devono essere solo
   `C2026-9001` e `C2026-9002`: si tolgono dopo le prove di Babacar per M5, con la sequenza di
   [contratto.md](contratto.md), dopo una `SELECT` che dice cosa c'è.
<!-- fine solo team -->
