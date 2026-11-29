# Il pulsante «Chiedi approvazione» (M4 - T6, 26/11/2026)

Lavoro in più di M4 - T6, chiesto dalla decisione del 23/11 (`docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`,
riga 3) e da M5 - T1 (passo 3) e M8 - T6 (passo 3): l'app non chiamava il flusso «Approvazione sconti», e ora sì.

## Cosa fa

Nella schermata Contratti, su un contratto **«in approvazione»** (sconto dal 10% al 20%) compare il pulsante
**«Chiedi approvazione»**, al posto di «Firma». Lo vedono amministratore e commerciale, come «Firma».

- **Alla pressione** l'app legge dal listino l'indirizzo del direttore commerciale (`destinatari.direttore_commerciale`,
  scritto nella pagina Gestione) e avvia il flusso con l'id del contratto e quell'indirizzo:
  `Approvazionesconti.Run(id contratto, direttore)`. Il flusso manda la richiesta al direttore, che approva o
  rifiuta con un commento; poi il flusso scrive l'esito nell'API e il contratto passa a «da firmare» (approvato) o
  «annullato» (rifiutato). Se in Gestione l'indirizzo manca, il flusso non parte e compare il riquadro rosso «Manca
  l'indirizzo del direttore commerciale: va scritto nella pagina Gestione.»
- **Subito dopo** il pulsante diventa «Richiesta inviata» e si spegne per quel contratto, così non parte due volte. La
  nota sotto dice a chi è andata la richiesta. L'esito **non compare da solo**: l'approvazione può durare minuti e per
  vederlo si riapre Contratti, che rilegge l'elenco a ogni apertura.
- **Se l'avvio non riesce** compare il riquadro rosso che «Firma» usa già per gli errori, con titolo «Errore», e il
  pulsante resta acceso per riprovare.
- **«Firma»** si vede solo sui contratti «da firmare». Sugli «in approvazione» prima era visibile ma spenta; ora c'è solo
  il pulsante nuovo. Quando l'approvazione arriva, il contratto diventa «da firmare» e «Firma» ricompare da sola.

## Le formule, in parole

- **L'indirizzo dell'approvatore non è più scritto nell'app** (dal 29/11 non c'è più la formula `EmailApprovatore`): lo
  legge il pulsante dal listino a ogni pressione, quindi si cambia in Gestione senza toccare l'app.
- `ctxRichiesta` (variabile di contesto di Contratti): l'id del contratto per cui, in questa apertura della schermata, è
  stata inviata la richiesta. Si legge in tre punti che si ricalcolano di continuo (il testo e lo stato del pulsante, la
  nota), per questo una variabile di contesto e non una formula scritta tre volte. Si scrive alla pressione e si azzera
  in `OnVisible`.
- `OnSelect` del pulsante: azzera errore e richiesta; legge il direttore dal listino (`With` e `IfError`); se è vuoto
  scrive in `ctxErrore` il messaggio «Manca l'indirizzo…»; altrimenti `IfError(Run(...), riquadro d'errore, richiesta
  inviata)`. Se l'avvio dà errore scrive in `ctxErrore` un record con `stato: 0` e il messaggio (il titolo diventa
  «Errore»); se non dà errore scrive `ctxRichiesta`.
- La **nota** sotto il pulsante cambia solo per i contratti «in approvazione»: «Richiesta inviata al direttore
  commerciale…» se `ctxRichiesta` è quel contratto, altrimenti la frase di prima.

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

## Aggiornamento del 29/11 (M8 - T6): l'approvatore dal listino

`EmailApprovatore` è tolta dall'app e il pulsante legge `destinatari.direttore_commerciale` di `leggiListino`, come chiede
la correzione del 26/11 di M8 - T6 (voce «Approvatore»). Cambiano solo il pulsante, la nota sotto di esso e `App.Formulas`.

Prove del 28 e 29/11, dall'anteprima di Studio, sull'API vera di Azure:

| Quando | Prova | Esito |
|---|---|---|
| 28/11, 20:44 | Direttore in Gestione = una casella Gmail | La richiesta **non viene creata**: `InvalidApprovalCreateRequestAssignedToNoValidUsers`. L'app dice «Richiesta inviata» perché sa solo che il flusso è partito |
| 29/11, 13:35 | Direttore = un utente dell'organizzazione; `C2026-9007` | Richiesta creata e assegnata; la approvo con un commento: `C2026-9007` passa a «da firmare», con commento e approvatore salvati |
| 29/11, 14:12 | Direttore = un altro utente dell'organizzazione; `C2026-9008` | L'indirizzo passato dall'app è **quello scritto in Gestione**; la richiesta arriva a quella persona |
| 29/11, 14:15 | Il direttore **rifiuta** con un commento | `C2026-9008` diventa «annullato» e lo stand `P1-A10` è libero |

Il flusso, dopo la prima prova, ora finisce «non riuscito» con il motivo quando la richiesta non può essere creata
(vedi [approvazione-sconti.md](../M5/approvazione-sconti.md)). L'app invece non lo sa: il pulsante dice «Richiesta
inviata» anche in quel caso, perché il flusso non risponde all'app. Chi vende lo scopre solo perché l'esito non arriva;
chi controlla, dalla cronologia del flusso.

**Compilazione e controlli:** compilato due volte senza errori; riletto da Studio dopo la chiusura e la riapertura,
identico a quello scritto; i 60 controlli di Contratti nello stesso ordine; App Checker con le 6 avvertenze di prima e
accessibilità con le 2 di prima (entrambe su `penContrFirma`): la modifica non ne aggiunge.
<!-- solo team -->

**Salvataggio.** La modifica del 28/11 sera non era stata salvata sul server: dopo il cambio di giorno Studio ha riaperto
l'ultima versione salvata, con `EmailApprovatore`, e la prova delle 13:35 è partita con la versione vecchia (la richiesta
è andata all'indirizzo di Andrea Asselle e non a quello scritto in Gestione). Il pulsante «Salva» era grigio: Studio non
considera sue le modifiche fatte dall'esterno, quindi Ctrl+S non scrive niente. Si risolve con una modifica fatta in
Studio (la dimensione del pulsante, da 14 a 15 e di nuovo 14), che accende «Salva»; poi si chiude e si riapre la scheda
e si rilegge l'app per controllare. È la stessa causa della perdita del 24/11 descritta sopra.
<!-- fine solo team -->

## Cosa ho deciso

- **Un solo approvatore, letto dal listino.** Il cliente ha risposto (C7) che dal 10% al 20% approva il direttore
  commerciale, uno solo, e il progetto non ha un sostituto (decisione del 1/11). Avevo proposto un campo email nel
  pannello e l'ho scartato: **chi vende sceglierebbe chi approva**, e il controllo del direttore non servirebbe più.
  Il 26/11 il cliente ha chiesto di tenere gli indirizzi dei messaggi in un punto solo, modificabile senza toccare il
  sistema: per questo dal 29/11 l'indirizzo non è più una formula dell'app ma il campo `direttore_commerciale`
  della pagina Gestione.
- **«Firma» sparisce sugli «in approvazione»** invece di restare spenta: il pulsante nuovo prende il suo posto, senza
  dividere la riga in due.
- **Il pulsante dice solo che la richiesta è partita.** L'approvazione può durare minuti, quindi l'app non mostra
  l'esito: si vede riaprendo Contratti.

## Cosa resta aperto

1. **Chi è il direttore commerciale per la demo.** L'indirizzo si scrive in Gestione («Indirizzi dei messaggi») e **deve
   essere un utente dell'organizzazione** (`edu-its`): le richieste di approvazione di Power Automate si assegnano solo a
   utenti dell'organizzazione e con un indirizzo esterno (per esempio Gmail) il flusso dà
   `InvalidApprovalCreateRequestAssignedToNoValidUsers` e la richiesta non viene creata. Va scelto con il team chi
   risponde alle richieste durante la demo.
<!-- solo team -->
   Nelle prove del 28 e 29/11 il direttore in Gestione è stato prima una casella Gmail del team (richiesta non creata),
   poi l'indirizzo di Andrea Asselle e infine quello di Alessio Bonina. Alla demo vale quello che il team sceglie.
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
   fallisce** (il riquadro rosso: l'indirizzo mancante in Gestione, che il pulsante controlla, non l'ho svuotato) e i due
   ruoli separatamente: ho provato con quello che l'app usa di base.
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
