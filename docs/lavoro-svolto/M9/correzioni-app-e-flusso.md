# M9 - T5 · Correzioni all'app e al flusso dopo il SAL

Autore: Andrea Asselle · Squadra: BAD · Data: 5/12/2026

Dopo il SAL del 4/12 ho corretto i punti rimasti aperti dalla prova «prima» (`docs/lavoro-svolto/M8/prova-prima.md`) e dall'allerta: in Contratti si vedono chi ha approvato e il commento (P5), «Chiedi approvazione» non manda due richieste (P8), l'avviso di soglia è scritto giusto, e P3 resta un limite noto. Il documento dice cosa ho fatto, come l'ho provato, cosa ho deciso e cosa resta aperto.

## Cosa ho fatto

- **P8, due richieste per lo stesso contratto.** La causa era in `ContrattiScreen`: il pulsante si spegneva ricordando un solo contratto (`ctxRichiesta`) e `OnVisible` azzerava quella variabile a ogni apertura della schermata, quindi uscendo e rientrando il pulsante era di nuovo acceso. Ora l'app tiene un elenco di testo dei contratti già richiesti (`ctxRichieste`, nella forma `|id|id|`), che `OnVisible` non azzera. Il contratto si segna **all'inizio** della pressione, così anche due clic veloci non fanno partire due richieste. Il pulsante dice «Richiesta inviata» ed è spento. Se manca l'indirizzo del direttore commerciale o il flusso non parte, il contratto si toglie dall'elenco e il pulsante torna acceso, con il messaggio d'errore.
- **P5, chi ha approvato.** La nota in fondo al dettaglio di un contratto (`lblContrNota`) legge `approvato_da` e `commento_approvazione` dall'elenco dei contratti e dice «Approvato da …» (stato «da firmare») o «Rifiutato da …» (stato «annullato»), seguito dal commento tra virgolette. Il commento è tagliato a 60 caratteri con «…» e il commento intero compare passando il mouse (suggerimento della nota). La nota è alta 64 invece di 56 e si nasconde quando sotto compare il riquadro dell'esito o dell'errore, per non sovrapporsi. Non ho spostato nessun altro controllo.
- **P3, errore del flusso.** Chiuso come **limite noto** (vedi «Cosa ho deciso»).
- **Allerta, frase della soglia.** Nel flusso «Allerta soglia padiglione» il messaggio ora dice «ha superato la soglia di affollamento (80%)» invece di «del 80%». La stessa frase è nel testo di esempio di `docs/lavoro-svolto/M5/allerta-soglia.md`, che ho aggiornato.
- **Pulizia.** Tolti i contratti di prova dal database di Azure, rimesse a vuoto le variabili di prova dell'allerta, spento il flusso dell'allerta, rimesse a «non avvisato» le tre righe di stato e rimesso Andrea Comin come direttore commerciale in Gestione.
- **`prova-prima.md`.** Le righe P3, P5 e P8 dicono com'è andata; le righe sull'invito di rinnovo a Demo Due e sul direttore commerciale per la demo sono allineate alla decisione del 3/12 (alla demo approva Andrea Comin).

## Come l'ho provato

Tutte le prove sono dall'app in anteprima, sulle schermate vere e sul flusso «Approvazione sconti» vero, con un preventivo al 15%. Per la prova di P5 e P8 il direttore commerciale in Gestione era Andrea Asselle, per poter rispondere io alla richiesta; poi è stato rimesso Andrea Comin.

| Contratto | Stand | Cosa ho fatto | Esito |
|---|---|---|---|
| `C2026-9004` | `P1-A09` | «Chiedi approvazione» una volta, uscita e rientro in Contratti senza chiudere l'anteprima, approvazione con un commento | **una sola esecuzione** del flusso; dopo il rientro il pulsante resta «Richiesta inviata» e grigio; il contratto passa a «da firmare»; la nota dice chi ha approvato e il commento |
| `C2026-9006` | `P1-A06` | due clic veloci su «Chiedi approvazione», poi rifiuto con un commento | **una sola esecuzione** del flusso (due clic, una richiesta); il contratto passa ad «annullato»; la nota dice «Rifiutato da …», con il commento, e «Non si può firmare» |
| `C2026-9007` | `P1-A10` | rifiuto con un commento più lungo di 60 caratteri | nella nota il commento è tagliato a 60 caratteri con «…»; passando il mouse in anteprima compare il commento intero |

Il primo giro di salvataggio non aveva il taglio a 60 caratteri e il suggerimento: nel salvataggio dopo il cambio di giorno la modifica era sparita dal server (l'avevo fatta solo nella sessione). L'ho riapplicata, provata in anteprima, salvata e **riletta dal server dopo aver chiuso e riaperto Studio**: i file dell'app sono identici a quelli preparati.

Controlli sull'app dopo ogni modifica, uguali all'inizio della task: App Checker 6 avvisi (le sei raccolte lette e mai aggiornate, che c'erano già: cinque in `App.OnStart`, una in `RinnoviScreen.OnVisible`) e accessibilità 2 (la penna della firma, che c'era già). Nessun avviso nuovo. Ho compilato due volte. Ho modificato solo formule e proprietà di controlli già esistenti, senza aggiungere né spostare controlli.

**Allerta.** Ho messo la soglia di prova a 0,80 per il giorno 20/12/2025 e ho lanciato il flusso a mano: P1 e P2 erano già «avvisati» e sono stati saltati, P3 (84,5%) no. È partito **un solo messaggio**, per P3, **solo alla casella del team** (l'ufficio commerciale del listino). Il testo, letto nell'esecuzione e nella casella: «Il padiglione P3 ha superato la soglia di affollamento (80%). Presenze stimate: 1.944 su una capienza di 2.300 (84,5%). Giorno: 20/12/2025. …». Dopo la prova ho lasciato `giornoDiProva` e `origineDiProva` vuoti e `sogliaDiProva` a 0 (riletti dal flusso) e ho spento il flusso. Le tre righe di stato le ho rimesse a «No» a mano dal portale (tabella dello stato dell'allerta) e le ho viste tutte e tre su «No».

**Database.** Prima di cancellare ho contato le righe dei contratti da togliere: 0 pagamenti, 10 righe e 4 contratti (`C2026-9004`, `C2026-9006`, `C2026-9007` e `C2026-9008`; l'ultimo è un preventivo di prova su `P1-A10`, creato da me durante questa task dopo il rifiuto di `C2026-9007`). Le `DELETE` sono state fatte in una transazione, nell'ordine di `docs/lavoro-svolto/M4/contratto.md` (pagamenti, righe, contratti), dalla Cloud Shell. Dopo il `COMMIT`, una `SELECT` sui contratti del 2026 ha mostrato solo `C2026-9001`, `C2026-9002` e `C2026-9005`.

## Cosa ho deciso

- **P3 resta un limite noto.** Il flusso «Approvazione sconti» non risponde all'app e dentro ha un'attesa di approvazione con fino a tre tentativi per avere il commento. Per far vedere l'errore all'app bisognerebbe spezzare il flusso e ri-aggiungerlo all'app, e il 26/11 le connessioni delle approvazioni hanno già dato problemi: troppo rischio a pochi giorni dalla consegna dell'11/12 per una cosa che oggi funziona. L'errore si legge dalla cronologia delle esecuzioni di «Approvazione sconti». Per l'utente il contratto resta «in approvazione» finché il direttore risponde, e la nota lo dice.
- **Non ho cambiato la parola «Richiesta inviata».** Avevo pensato a «Richiesta avviata», perché l'app sa di aver lanciato il flusso e non che il messaggio sia arrivato, ma non è nella task e costava un altro giro di salvataggio e verifica.
- **Il pulsante resta spento per tutta la sessione dell'app**, non «finché lo stato cambia»: l'app non lo può sapere, perché il contratto resta «in approvazione» fino alla risposta. Riaprendo l'app il pulsante torna acceso.
- **La nota è lunga al massimo due righe.** L'etichetta ha altezza fissa e non si allarga: per questo il commento è tagliato a 60 caratteri.
- **Il giorno e la soglia di prova dell'allerta** si impostano con le variabili del flusso, come in `allerta-soglia.md`, senza toccare i parametri veri.

## Cosa resta aperto

1. **Pubblicazione e avviso ad Andrea Comin.** *(Aggiornato il 5/12 con M9 - T8.)* L'app è stata pubblicata il 5/12, **una volta sola**, dopo M9 - T8 (stessa persona, stessa app), come scrive la task di M9 - T8. Andrea Comin è stato avvisato il 5/12 che può esportare la soluzione (M9 - T2). La pull request di T5 era stata unita prima di T8, perché il ramo di T8 parte da `main` aggiornato. Il flusso dell'allerta e la sua tabella di stato non sono ancora in `power-platform/`: li esporta lui.
2. **`C2026-9005` (`P1-A07`, sconto 10%, «da firmare»)** è nel database e non l'ho creato io né l'ho toccato: è il caso di controllo della demo del SAL (`docs/lavoro-svolto/M8/copione-demo.md`). Se vada tolto o tenuto lo decide Firas, come già scrive `docs/lavoro-svolto/M8/dati-di-prova.md`. *(Aggiornato il 7/12: Firas ha dato il sì e il contratto è stato tolto, vedi `pulizia-e-prova-di-controllo-7-12.md`.)*
3. **Il commento intero non si vede sul tablet.** Il suggerimento compare passando il mouse, e sul tablet il mouse non c'è: il commento intero si legge solo dall'anteprima su PC. Sul tablet restano i primi 60 caratteri.
4. **Il direttore commerciale in Gestione** l'ho rimesso su Andrea Comin ma non l'ho potuto rileggere dall'API (serve la chiave, che non ho). Si ricontrolla prima della presentazione finale dell'11/12, come già si fa il giorno della demo.
5. **Account di invio dei messaggi, quando accendere l'allerta e prova in tempo reale con il simulatore** sono come in `docs/lavoro-svolto/M5/allerta-soglia.md` («Cosa resta aperto»): non sono cambiati.
6. **I problemi P6, P7 e P9** di `prova-prima.md` restano aperti con i loro responsabili.
