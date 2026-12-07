# M8 - T6 · Prova «prima»

**Prova fatta il 30/11/2026 (sera), con tre persone.** Il documento dice cosa è stato fatto, come è stato provato, cosa è stato deciso e cosa resta aperto.

## Cosa ho fatto

Prima della prova, le correzioni che M8 - T6 chiedeva (note del 26/11 e del 28/11):

- **Connector 1.3.0.** `X-Utente-Email` passa in tutte le chiamate dell'app (formula `EmailUtente`, 24 punti, pubblicata il 27/11) e in tutti e quattro i flussi di M5.
- **Approvatore dal listino (29/11).** L'app non scrive più l'indirizzo del direttore commerciale: lo legge da «Legge il listino» (`destinatari.direttore_commerciale`) a ogni pressione di «Chiedi approvazione». Dettagli e prove in [chiedi-approvazione.md](../M4/chiedi-approvazione.md).
- **Variabili d'ambiente (29/11).** Tolte dalla soluzione le cinque che l'allerta non usa più (tre capienze, giorno, destinatario). Resta la soglia.
- **Allerta e simulatore (29/11).** Il flusso passava `origine` fissa a `reale`: ora c'è la variabile di prova `origineDiProva` (vuota = `reale`). Per provare con il simulatore (M8 - T7) si imposta `simulatore`. Dettagli in [allerta-soglia.md](../M5/allerta-soglia.md).
- **Flussi senza indirizzi scritti dentro.** I destinatari si leggono dal listino. Restano scritti solo due indirizzi di prova fittizi per `X-Utente-Email`.
- **Parti dell'app (29/11, pubblicata alle 16:12 circa).**
  - Stato `disdetto` nel filtro e nei badge di Contratti, e nell'elenco di Pagamenti ([contratto.md](../M4/contratto.md), [acconti-e-saldi.md](../M4/acconti-e-saldi.md)).
  - IVA con l'aliquota del contratto nel dettaglio di Contratti (`aliquota_iva`, `iva_eur`, `totale_con_iva_eur`).
  - Rinnovi: tolta la dicitura «data provvisoria, da confermare», perché il cliente ha confermato il 31/3/2027 ([prelazione-e-rinnovo.md](../M4/prelazione-e-rinnovo.md)).
  - Il messaggio del `409` della prelazione non ha richiesto modifiche: l'app mostra già il testo dell'API.
  - **`X-Utente-Email` per ruolo di prova:** commerciale usa `demo.commerciale`, amministratore `demo.approvatore`, staff `demo.staff` (formula `EmailUtente`, [contratto.md](../M4/contratto.md)). Provato in anteprima con i tre ruoli e con una firma.

Le correzioni dell'app chieste da M8 - T6 sono finite.

## Persone e utenti

| Ruolo nella prova | Chi | Utente |
|---|---|---|
| Chi vende | Andrea Asselle (decisione del 30/11) | utente demo `commerciale` |
| Chi approva (il direttore commerciale) | Alessio Bonina (decisione del 30/11) | utente dell'organizzazione scritto in Gestione come `direttore_commerciale` |
| Chi osserva | Albert Buche Spinu (decisione del 30/11) | nessun utente e nessun accesso all'app: segue la prova in una chat con i messaggi di chi vende e controlla il report Power BI prima e dopo |

## Scenario, passo per passo

Prova del 30/11/2026, dalle 21:00 circa a mezzanotte, a distanza con una chat di gruppo. Vende: Andrea Asselle (utente demo commerciale: firma da PC col mouse e dal tablet col dito). Approva: Alessio Bonina (direttore commerciale). Osserva: Albert Buche Spinu, dal report Power BI e dalla chat.

Tre preventivi, tutti per `ESP9001`, su tre stand diversi (uno stand non può avere due preventivi insieme):

- **A** = `P1-A07` (144 m², angolo), arredo base, allaccio 6 kW, sconto 10%: il caso di controllo. Totale a listino 34.116,00 €, imponibile 30.704,40 €; si firma senza approvazione. Diventa `C2026-9004`.
- **B** = `P1-A09` (144 m², angolo), sconto 15%: va in approvazione e viene approvato. Imponibile 28.998,60 €, quello del «secondo preventivo» della task. Diventa `C2026-9005`.
- **C** = `P1-A04` (144 m², «linea», senza maggiorazione d'angolo), sconto 15%: va in approvazione e viene rifiutato. Totale a listino 31.380,00 €, imponibile 26.673,00 €. Diventa `C2026-9006`.

| # | Passo | Chi | Atteso | Ottenuto | Esito |
|---|---|---|---|---|---|
| 0 | Numeri di partenza del report Power BI «Contratti 2026» | osserva | numeri scritti in chat | dopo «Aggiorna»: 2 stand, 28 m² venduti, contratti ed € «nessun dato». La prima lettura, prima di «Aggiorna», mostrava ancora i numeri del 27/11 (3 stand, 76 m², 3 contratti, 11.690 €) | OK, con la nota P9 |
| 1 | Preventivo A su `P1-A07`, sconto 10% | vende | imponibile 30.704,40 €; senza approvazione, «da firmare» | `C2026-9004`: listino 34.116,00 €, imponibile 30.704,40 €, «da firmare», senza richiesta di approvazione | OK |
| 2 | Preventivi B (`P1-A09`) e C (`P1-A04`), sconto 15% | vende | «in approvazione», imponibile = totale a listino × 0,85 | `C2026-9005`: 34.116,00 € → 28.998,60 €. `C2026-9006`: 31.380,00 € → 26.673,00 €. Tutti e due «in approvazione» | OK |
| 3 | «Chiedi approvazione» su B e su C | vende | le richieste partono e arrivano al direttore scritto in Gestione | partite e arrivate ad Alessio, tutte e due (prima su `C2026-9005`, poi su `C2026-9006`). Provato il 29/11 anche su altri stand | OK, con la nota P8 |
| 4 | Il direttore **approva** B con un commento | approva | B «da firmare», approvatore e commento salvati | `C2026-9005`: «da firmare»; dalla scheda Test, `elencoContratti`: `approvato_da` = l'account di Alessio, `commento_approvazione` = «approvo» | OK sull'API; l'app non lo mostra (P5) |
| 5 | Il direttore **rifiuta** C con un commento | approva | C «annullato», `P1-A04` libero | `C2026-9006`: «annullato», `approvato_da` = l'account di Alessio, commento «rifiuto»; `P1-A04` libero in Planimetria | OK |
| 6 | Firma di A, disegnata col mouse da PC | vende | «firmato», `P1-A07` «venduto», chiusore registrato | `C2026-9004` «firmato» il 30/11/2026; «Chiuso da» = l'utente demo commerciale; `P1-A07` «venduto»; scadenze: acconto 9.211,32 € e saldo 21.493,08 €, tutte e due il 15/12/2026 | OK |
| 7 | Firma di B, disegnata col dito dal tablet | vende | «firmato»; si scrivono dispositivo ed esito | Samsung S7 FE, col dito, riuscita al primo tentativo: `C2026-9005` «firmato» | OK |
| 8 | Acconto su A | vende | A «acconto pagato»; B senza pagamenti | `C2026-9004` «acconto pagato», acconto pagato il 30/11/2026 (9.211,32 €), saldo «da pagare» 21.493,08 €. `C2026-9005`: acconto e saldo «da pagare». In Pagamenti: 4 contratti firmati | OK |
| 9 | Scadenza e sollecito: `giornoDiProva` di «Scadenze e solleciti» = scadenza meno 7 giorni, poi più 1, poi più 16 | vende lancia il flusso; approva legge la casella | un promemoria per B (acconto e saldo) e uno per A (solo il saldo), poi il sollecito, poi il passaggio all'amministrazione; tutti con «[PROVA]» e solo a indirizzi del team | scadenza 15/12/2026. Con `2026-12-08`: promemoria per `C2026-9005` (acconto 8.699,58 € e saldo 20.299,02 €) e per `C2026-9004` (solo saldo 21.493,08 €). Con `2026-12-16`: due solleciti («ieri è scaduto»). Con `2026-12-31`: due messaggi «Pratica da seguire: pagamento scaduto da 16 giorni». Esecuzioni di 4 secondi, tutte «Riuscito». Variabile rimessa vuota e flusso spento alla fine | OK, con le note P6 e P7 |
| 10 | Campagna di rinnovo, **prima** di «Rinnova» | vende lancia; approva legge | un invito a `ESP9001`; `ESP9002` escluso perché ha già `C2027-0001` | un solo invito a Demo Uno, con tutti e tre gli stand 2026 (`P1-Z91`, `P1-A07`, `P1-A09`; `P1-A04`, annullato, non c'è) e la prelazione «valida fino al 31/03/2027». Destinatario e copia sono la stessa casella del team. Il testo dice «sul vostro stand» al singolare (lasciato così). Un invito per `ESP9002` non risulta, ma Alessio non l'ha confermato | OK, conferma su `ESP9002` da avere |
| 11 | «Rinnova» su A | vende | si apre un preventivo 2027 sullo stesso stand | `C2027-0002`, `P1-A07`, `ESP9001`, imponibile 30.096,00 € (area 27.360 € più maggiorazione d'angolo 2.736 €, sconto 0%, nessun extra), «da firmare» | OK |
| 12 | Report Power BI dopo «Aggiorna» (senza salvare) | osserva | numeri scritti in chat e confrontati con quelli di partenza | 3 stand, 172 m² (28 + 144), 3 contratti, 32.704,40 € (30.704,40 + 2 × 1.000). `C2026-9005`, disdetto, e `C2026-9006`, annullato, non contano | OK, con la nota P9 |
| 13 | Nei flussi non ci sono indirizzi scritti dentro | vende (guarda i flussi) | nessun destinatario scritto | controllato nella copia esportata in `power-platform/ARCADE/Workflows/` (ultima esportazione di Andrea Comin, 29/11 alle 16:36), non nei flussi su Power Automate: gli unici indirizzi scritti sono `demo.commerciale`<!-- solo team -->`@esempio.test`<!-- fine solo team --> e `demo.approvatore`<!-- solo team -->`@esempio.test`<!-- fine solo team -->, valori del parametro `X-Utente-Email`, richiesti dalla nota del 26/11. Nessun destinatario scritto | OK; i due indirizzi finti sono un'eccezione voluta, confermata da Firas (vedi «Cosa ho deciso») |

### Errori (dalla scheda Test del connector: l'app non lascia sceglierli)

| # | Prova | Atteso | Ottenuto | Esito |
|---|---|---|---|---|
| E1 | `creaPreventivo` su uno stand già venduto (dopo la firma di A: `P1-A07`, per `ESP9002`) | `409` «Stand già venduto…» | `409` «Stand già venduto nell'edizione 2026.» (30/11, sera) | OK |
| E2 | `creaPreventivo` con sconto 25% (`P1-A04`, `ESP9001`) | `422` | `422` «Sconto oltre il 20%: non ammesso.» | OK |
| E3 | `firmaContratto` su B, mentre è «in approvazione» (prima di «Chiedi approvazione») | rifiutata | `409` «Il preventivo è in approvazione: non si può firmare.» | OK |
| E4 | `creaPreventivo` 2027 di un altro espositore sullo stesso stand, entro la prelazione (`P1-A07`, per `ESP9002`) | `409` | `409` «Stand in prelazione fino al 31/03/2027: può riconfermarlo solo l'espositore dell'edizione precedente.» | OK |
| E5 | Richiesta di approvazione con un indirizzo che non è un utente dell'organizzazione | richiesta non creata; il flusso finisce «non riuscito» con il motivo | provato il 28/11: `InvalidApprovalCreateRequestAssignedToNoValidUsers`, poi corretto il flusso | OK |

Nessuna di queste prove ha creato un preventivo: in Contratti il numero è rimasto 6 dopo E1, E2, E3 ed E4. Un primo tentativo di E1 ha dato `422` «Codice voce non valido: SPAZIO-P1.» perché nella riga era stato scritto un codice che l'API calcola da sola: era un errore nell'input della prova, non dell'API.

### Disdetta

| # | Prova | Atteso | Ottenuto | Esito |
|---|---|---|---|---|
| D1 | Disdetta, da Gestione, di B (firmato, senza pagamenti): mai su `C2026-9001` o `C2026-9002` | B «disdetto» nell'app, «dovuto» = tutto l'imponibile di B (la prova è dopo il 19/9), `P1-A09` libero | `C2026-9005`: «disdetto», «il 30/11/2026», «dovuto 28.998,60 €». In Contratti e in Pagamenti ha il badge «disdetto» (rosso scuro); `P1-A09` libero in Planimetria. In Pagamenti acconto e saldo restano «da pagare» (la somma, 28.998,60 €, è il dovuto) | OK |

Durante la prova un clic su «Disdici» è andato per sbaglio sulla riga di `C2026-9002`: la finestra di conferma mostrava il contratto sbagliato e la disdetta è stata annullata prima di confermare. `C2026-9002` è rimasto «firmato».

## Problemi trovati

| # | Problema | Chi lo risolve | Stato |
|---|---|---|---|
| P1 | Con il direttore in Gestione su un indirizzo esterno (Gmail) la richiesta di approvazione non viene creata: Approvals accetta solo utenti dell'organizzazione | chi scrive gli indirizzi in Gestione | risolto il 29/11: il direttore è un utente dell'organizzazione<!-- solo team --> (`edu-its`)<!-- fine solo team -->; alla demo risponde Andrea Comin (deciso il 3/12) |
| P2 | Se la richiesta non viene creata il flusso «Approvazione sconti» finiva «Riuscito» | Andrea Asselle | corretto il 28/11 |
| P3 | L'app dice «Richiesta inviata» anche se il flusso poi fallisce: il flusso non risponde all'app | Andrea Asselle | **limite noto dal 5/12** (M9 - T5): l'app non può vedere l'esito del flusso, che si legge solo dalla cronologia delle esecuzioni di «Approvazione sconti»; il contratto resta «in approvazione» finché il direttore risponde, e la nota nel dettaglio lo dice. Vedi `docs/lavoro-svolto/M9/correzioni-app-e-flusso.md` |
<!-- solo team -->
| P4 | Le modifiche all'app fatte dall'esterno non accendono «Salva» in Studio e Ctrl+S non scrive: la modifica del 28/11 sera si era persa | Andrea Asselle | trovato e risolto il 29/11 (vedi chiedi-approvazione.md) |
<!-- fine solo team -->
| P5 | L'app non mostra chi ha approvato né il suo commento (l'API li ha: `approvato_da`, `commento_approvazione`). È l'ultimo punto del punto 4 di «Cosa resta aperto» di `contratto.md` | Andrea Asselle | **corretto il 5/12** (M9 - T5): la nota nel dettaglio di Contratti dice «Approvato da …» o «Rifiutato da …» con il commento, tagliato a 60 caratteri; il commento intero compare passando il mouse. Provato su un contratto approvato e su uno rifiutato |
| P6 | I messaggi dei flussi partono dall'account Outlook di chi ha creato il flusso (Babacar per «Scadenze e solleciti», Andrea Asselle per «Campagna di rinnovo»). Il primo promemoria è finito in Spam su Gmail («Viola le linee guida sul mittente raccomandate da Google») e Alessio non lo vedeva | il team (account di servizio, già tra le cose aperte di M5) | aperto |
| P7 | In due esecuzioni su tre di «Scadenze e solleciti» il secondo messaggio è arrivato circa 15 minuti dopo il primo, mentre il flusso finiva in 4 secondi; nella terza sono arrivati insieme. Causa non trovata (M9 - T9, 7/12): il ritardo non è nel flusso; resta l'ipotesi di un rinvio temporaneo del server ricevente su messaggi non autenticati (P6), non provata. Misure in `docs/lavoro-svolto/M9/solleciti-in-ritardo.md` | Babacar | **limite noto** (7/12) |
| P8 | In Contratti il pulsante «Chiedi approvazione» resta acceso dopo l'invio: premendolo di nuovo parte una seconda richiesta per lo stesso contratto | Andrea Asselle | **confermato e corretto il 5/12** (M9 - T5): dopo l'invio il pulsante dice «Richiesta inviata» ed è spento, anche uscendo e rientrando nella schermata, finché non si riapre l'app; con due clic veloci parte una sola richiesta (una sola esecuzione del flusso) |
| P9 | Report Power BI: con i due contratti dimostrativi firmati, dopo «Aggiorna» contratti ed € erano «senza dati» (2 stand e 28 m² sì). Con un terzo contratto firmato compaiono (3 contratti, 32.704,40 €). La prima lettura, prima di «Aggiorna», mostrava ancora i dati di prima della pulizia del 30/11 | Andrea Comin (M8 - T9) | aperto |

## Come l'ho provato

Il 30/11/2026, dalle 21:00 circa a mezzanotte, con tre persone a distanza in una chat di gruppo, sull'app, sull'API vera di Azure e sui flussi di `ARCADE-dev`. Le prove degli errori dalla scheda Test del connector. Il passo 13 è un controllo sulla copia esportata in Git il 29/11, non sui flussi su Power Automate; le prove di questa sera, che hanno fatto partire i flussi veri, hanno mandato i messaggi solo alla casella del team. Le prove del 28 e 29/11 sono citate dove servono.

Alla fine è stato tolto tutto quello che la prova aveva creato: nel 2026 restano i due contratti dimostrativi.

<!-- solo team -->
Alla fine ho tolto tutto quello che era stato creato, e anche `C2026-9003` (`P1-C09`, `ESP002`, «da firmare», non creato da me: è nato nel database condiviso durante la prova, e il team ha dato il via libera a toglierlo): in una transazione da Cloud Shell, con le tre `DELETE` che hanno dato 4, 14 e 5 righe come i conteggi. Dopo la cancellazione, nel 2026 restano `C2026-9001` e `C2026-9002`, nel 2027 `C2027-0001` (di Andrea Comin, prova «dopo»). Nessuna riga di `prelazione` o di `aggancio_contratto_2024` puntava ai contratti tolti.
<!-- fine solo team -->

## Cosa ho deciso

- Il caso di controllo (A) si firma **senza approvazione** (sconto 10%, nota del 5/11); l'approvazione si prova su B, al 15%, e il rifiuto su C, al 15%. Sono tre stand diversi perché uno stand non può avere due preventivi insieme. `P1-A09`, come `P1-A07`, è da 144 m² d'angolo: B dà proprio i 28.998,60 € del «secondo preventivo» della task.
- La campagna di rinnovo si fa **prima** di «Rinnova»: dopo, l'espositore ha già un contratto 2027 e non è più invitato.
- Chi osserva è Albert Buche Spinu e non usa l'app: per aprirla gli servirebbero la chiave dell'API, che si passa in privato, una connessione propria al connector (che è di Andrea Comin) e forse una licenza. Segue la prova in chat e controlla il report Power BI prima e dopo; i flussi li controlla chi vende.
- La disdetta si prova su un contratto nuovo (B), mai sui due dimostrativi.
- **I due indirizzi finti restano nei flussi: è un'eccezione voluta** (risposta di Firas, 30/11). «Nei flussi non ci sono indirizzi scritti dentro» riguarda i destinatari dei messaggi, che ora arrivano dal listino. `demo.commerciale`<!-- solo team -->`@esempio.test`<!-- fine solo team --> e `demo.approvatore`<!-- solo team -->`@esempio.test`<!-- fine solo team --> sono finti, stanno solo nella riga `X-Utente-Email` e li chiede la stessa task (nota del 26/11). Non si spostano in una variabile d'ambiente: cambierebbe quattro flussi a pochi giorni dalla demo senza un motivo. Gli utenti demo corrispondenti devono restare attivi nel database, quindi niente `npm run demo -- --togli`. Nell'ambiente nuovo vanno creati o cambiati: è già in M9 - T2.
<!-- solo team -->
- I contratti e i preventivi di prova si tolgono **uno per uno** con la sequenza di [contratto.md](../M4/contratto.md), mai con `npm run demo -- --togli` e mai ripristinando il database: toglierebbero utenti ed espositori di prova che servono alle altre prove e alla demo.
<!-- fine solo team -->
- Il testo «sul vostro stand» dell'invito, al singolare con più stand, e la mancanza dello sconto e degli extra nel preventivo di rinnovo restano com'erano: non sono errori.

## Cosa resta aperto

1. **I problemi P6 e P9** sono aperti e hanno ognuno chi li risolve. P5 e P8 sono corretti; P3 è un limite noto (5/12, M9 - T5) e lo è anche P7 (7/12, M9 - T9).
2. **Invito di rinnovo a Demo Due:** superato il 2/12: la campagna è stata rilanciata dopo la pulizia e ha mandato un invito a ciascuno dei due espositori dimostrativi (`prova-dopo.md`).

<!-- solo team -->
1. **Il direttore commerciale per la demo:** superato il 3/12: alla demo approva Andrea Comin, scritto in Gestione (deve restare un utente dell'organizzazione). La scelta per la prova del 30/11 era Alessio Bonina.
2. **Gli indirizzi finti nei flussi** (`demo.commerciale`<!-- solo team -->`@esempio.test`<!-- fine solo team --> e `demo.approvatore`<!-- solo team -->`@esempio.test`<!-- fine solo team -->) vanno creati o cambiati nell'ambiente nuovo (M9 - T2): vedi «Cosa ho deciso».
3. **I problemi P6 e P9** hanno ognuno chi li risolve. P5 e P8 sono corretti; P3 è un limite noto (5/12, M9 - T5) e lo è anche P7 (7/12, M9 - T9).
4. **Invito di rinnovo a Demo Due:** superato il 2/12 (vedi il punto 2 sopra). Nella prova del 30/11 la campagna doveva mandare un solo invito, a Demo Uno (`ESP9001`), perché Demo Due (`ESP9002`) ha già un contratto 2027 (`C2027-0001`); dopo la pulizia e il rilancio del 2/12 ne è partito uno per ciascuno dei due espositori dimostrativi.
5. **Dopo ogni prova della demo** (2/12 pomeriggio e 3/12 mattina): togliere i dati creati, riaprire le anomalie gestite per prova, spegnere allerta e solleciti e rimettere le tre righe di stato dell'allerta a «non avvisato».
<!-- fine solo team -->
