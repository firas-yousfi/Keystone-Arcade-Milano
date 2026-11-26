# Le risposte del cliente del 26/11: le correzioni e la pagina «Gestione»

Preparata il 26/11/2026 per Firas Yousfi. Stato: `[DECISO]` il 26/11/2026 da Firas Yousfi.

Factory Studios ha risposto il 26/11 alle dodici domande partite il 25/11
(`docs/lavoro-svolto/M8/domande-al-cliente.md`). Questa nota dice cosa cambia nel sistema e come si costruisce.

## 1. Le risposte

I numeri sono quelli del documento del cliente; fra parentesi quello della raccolta, dove è diverso.

| # | Domanda | Risposta | Cosa si fa |
|---|---|---|---|
| 1 | Capienze dei padiglioni | Ufficiali: 14.000, 4.200, 2.300. Avviso al 90% sullo schermo dello staff | Si toglie la dicitura «provvisoria» |
| 2 | IVA | 22% a parte: va bene. Per le aziende estere l'amministrazione la decide caso per caso: «se riuscite», si cambi sul singolo preventivo | Aliquota modificabile sul preventivo |
| 3 | Contatto utilizzabile | Giusta. Ogni indirizzo si conta una volta **per espositore**: i 19 indirizzi presso due espositori valgono per entrambi | Cambia il totale della fiera |
| 4 | Date 2027 | 17–19/12/2027 per ora; le ufficiali più avanti, come parametro che ricalcola le scadenze | Date modificabili, scadenze ricalcolate |
| 5 | Prelazione 2027 | 31/3/2027. Fino ad allora lo stand lo riconferma solo chi lo aveva | L'API deve impedirlo (oggi non lo fa) |
| 6 | Listino 2027 | Non è pronto; per le prove i prezzi 2026. L'ufficio commerciale deve poterlo caricare da solo | Caricamento del listino |
| 7 | Vendite del giorno | Il file resta a fine giornata. Un passaggio valido conta subito come ingresso; a fine giornata si completa il biglietto; se manca nel file è un'anomalia; i respinti restano non validi | Cambiano schema, API e caricatore |
| 8 | Indirizzi dei messaggi | Del team fino alla consegna: amministrazione, ufficio commerciale, direttore commerciale, in un punto solo. L'avviso al 90% non ha indirizzo | Un posto unico, modificabile |
| 9 (10) | Chi userà il sistema | Utenti di prova, uno per ruolo; le persone vere le aggiungono loro, senza toccare il sistema. Power BI: licenze loro | Gestione degli utenti |
| 10 (11) | Crediti delle edizioni passate | Niente solleciti: basta mostrarli all'amministrazione | Nessun cambiamento |
| 11 (12) | Disdetta | Serve: fino a 90 giorni dall'apertura si trattiene l'acconto, dopo è dovuto tutto. Se non entro il 4/12, è un prossimo passo | Disdetta |
| 12 (13) | Permanenza media | Nessun dato misurato; 4 ore, regolabile, e accanto al numero si dice che è una stima | Controllo delle diciture |

## 2. Cosa ha deciso Firas il 26/11

- Sì al cambio dello schema (risposta 7) e della definizione del costo per contatto (risposta 3), anche se
  schema, contratto e KPI sono congelati.
- Le correzioni al codice le fa tutte lui, in una pull request sola.
- Le quattro funzioni che mancano (listino, utenti, IVA sul preventivo, disdetta) si fanno subito, prima del
  congelamento del 27/11.
- Si costruiscono in una pagina web «Gestione».
- Poi si correggono le task dei colleghi per coprire i buchi, senza dare lavoro nuovo a Babacar.

## 3. Le strade considerate

| Strada | Vantaggio | Prezzo |
|---|---|---|
| **A. Pagina web «Gestione»** (scelta) | Si costruisce e si prova nel repository; il connector resta a 12 operazioni; l'app non si tocca | Amministratore e commerciale hanno una password: cambia la decisione del 3/11, e c'è una pagina di amministrazione su Internet |
| B. Dentro l'app di vendita | Chi vende resta in un posto solo | Circa sei operazioni nuove nel connector e schermate da fare in Power Apps Studio: non entro il 27/11 |
| C. Misto: listino e utenti sul web, disdetta e IVA nell'app | Disdetta e IVA stanno accanto al contratto | Due richieste restano a metà finché l'app non cambia |

## 4. Le correzioni

**Costo per contatto (risposta 3).** In `kpi.costo_per_contatto` la riga `TUTTI` conta i contatti, uno per
indirizzo e per espositore, e non più le persone diverse. Sul 2025: da 1.666 a **1.684** contatti e da 400,56 € a
**396,28 €**. Il caricatore dei contatti mette in quarantena (regola nuova `Q-CON-05`) la seconda riga dello
stesso indirizzo presso lo stesso espositore: oggi non ce n'è nessuna. `primo_contatto_in_fiera` resta, come
informazione. I valori per stand non cambiano.

**Ingressi senza biglietto in elenco (risposta 7).** Solo per le letture che arrivano dall'API.

- Una lettura **accettata** con un codice sconosciuto entra in `pulito.ingresso` e conta subito; le doppie
  letture e i rientri si riconoscono come per gli altri. Finché il tipo non si sa, non è un Family: la prima
  lettura del giorno conta, le successive sono rientri.
- Una lettura **respinta** con un codice sconosciuto resta in quarantena, come oggi.
- Schema: si toglie la chiave esterna da `pulito.ingresso` ai biglietti. Le viste delle presenze, delle presenze
  stimate e del picco contano anche queste letture, nell'edizione dell'anno della lettura. I visitatori unici
  le contano quando il biglietto arriva.
- A fine giornata, dopo il file della biglietteria, un passo nuovo del caricatore sistema i Family (le letture
  successive diventano componenti del gruppo) e segnala nella coda delle anomalie (`Q-ING-01`) le letture
  accettate e reali il cui codice nel file non c'è. Continuano a contare. Se il codice arriva con un file dopo,
  l'anomalia ancora da gestire si toglie.
- Limite: un biglietto che si scopre del giorno sbagliato solo a fine giornata non viene scartato.

**Prelazione (risposta 5).** Creare un preventivo per l'edizione E su uno stand che nell'edizione E−1 ha un
contratto firmato di un altro espositore dà `409` finché oggi non supera `scadenza_prelazione` di E. Il testo
dice la data.

**Capienze, IVA, prelazione confermate.** `ARCADE_CAPIENZE_PROVVISORIE` parte da falso; si aggiornano le
descrizioni che dicono «provvisorio» o «da confermare» (capienze, IVA, prelazione). Date e listino 2027 restano
provvisori.

**Utenti di prova (risposta 9).** Si aggiunge `demo.amministrazione` (ruolo `amministratore`). Amministratore e
commerciale di prova hanno anche la password, per entrare in Gestione. La «direzione» è chi guarda Power BI: non
è un utente dell'applicazione (decisione del 4/11).

## 5. La pagina «Gestione»

Una pagina `gestione.html`, come cruscotto e portale, con le chiamate sotto `/web/gestione/`.

### Accesso

- Amministratore e commerciale **possono** avere una password (si toglie `ck_utente_password_assente`). Senza,
  usano solo l'app come oggi: il connector non cambia.
- Le chiamate di Gestione vogliono la sessione del login web con il token CSRF. **La chiave del connector non le
  apre**: chi la conosce non diventa amministratore della pagina.
- La password temporanea si cambia al primo accesso, come per staff ed espositori.
- Dopo 5 password sbagliate in 15 minuti sulla stessa email, quell'email aspetta 15 minuti. Il conto sta in
  memoria (l'API è una sola istanza).
- La prima password di un amministratore si crea con `crea-utente.sh`, che accetta anche questi due ruoli.

### Sezioni

| Sezione | Amministratore | Commerciale | Cosa fa |
|---|---|---|---|
| Listino | sì | sì | Scarica il listino di un'edizione in CSV, lo ricarica corretto |
| Utenti | sì | no | Elenco, aggiunta, ruolo, disattivazione, nuova password |
| Preventivi e contratti | sì | no | Aliquota IVA del singolo contratto; disdetta |
| Indirizzi dei messaggi | sì | no | I tre destinatari |
| Date dell'edizione | sì | no | Primo e ultimo giorno, «date confermate» |

**Listino.** Le colonne sono quelle del foglio `Listino_2026` del cliente: `codice`, `voce`, `unita`,
`prezzo_unitario_eur`, `disponibilita`, `note` (per le percentuali il valore è la frazione, come nel foglio).
Il file si scarica con `;` e virgola decimale, che Excel in italiano apre bene; in caricamento si accettano
anche il punto decimale e le codifiche UTF-8 e Windows-1252. Il caricamento sostituisce tutto il listino
dell'edizione in una transazione: se una riga è sbagliata non cambia niente e il messaggio dice quale. Servono le
tre aree, le tre maggiorazioni e `COND-ACCONTO`; non si può togliere una voce usata da un contratto non annullato
di quell'edizione. I contratti già fatti tengono i loro prezzi. Si caricano le edizioni dal 2026 in poi.

**Utenti.** La password temporanea si vede una volta sola, appena creata; nel database va solo l'impronta. Un
espositore va collegato al suo espositore. Non si può disattivare né declassare il proprio utente.

**IVA.** Colonna nuova `commerciale.contratto.aliquota_iva`; vuota vuol dire quella dell'edizione. Si cambia su
un preventivo o un contratto non annullato. Contratti e pagamenti restano sull'imponibile.

**Disdetta.** Solo su un contratto firmato, con la data (oggi se non si scrive). Fino a 90 giorni prima
dell'apertura compresi (per il 2026 il 19 settembre) si trattiene l'acconto; dopo è dovuto l'intero imponibile.
La pagina mostra dovuto, già pagato, da incassare e da rimborsare. Dopo la disdetta si registra ancora
l'acconto, e il saldo solo se è dovuto tutto. Un'edizione già cominciata non si disdice. Il contratto passa allo stato nuovo `disdetto`: lo stand
torna libero, e il contratto esce da KPI e solleciti, che contano solo i firmati. La disdetta non si annulla
dalla pagina.

**Indirizzi.** Una tabella con `amministrazione`, `ufficio_commerciale`, `direttore_commerciale`. Nasce vuota:
nel repository non si scrivono indirizzi. I flussi li leggeranno da `GET /api/listino`.

**Date.** Cambiando il primo giorno si ricalcolano la data limite delle vendite (15 giorni prima) e le scadenze
dei saldi non ancora pagati di quell'edizione, con le regole di oggi. La scadenza della prelazione è una data a
sé e non si muove.

### Contratto API

La specifica passa alla **1.3.0**, sempre con 12 operazioni: lo stato `disdetto`; nei contratti `aliquota_iva`,
`iva_eur`, `totale_con_iva_eur`, `disdetto_il` e `dovuto_disdetta_eur`; in `GET /api/listino` i `destinatari`. Le chiamate di Gestione non entrano nel
connector.

## 6. Database

Due migrazioni nuove: `V020` (contatti e ingressi) e `V021` (Gestione). Vanno applicate anche su Azure.

## 7. Come si prova

- `bash api/arcade/prova.sh` con i test nuovi di ogni regola, compresi i rifiuti (chiave del connector su
  Gestione, commerciale sugli utenti, listino con una riga sbagliata).
- Le prove SQL di `db/prove/` e le prove dei caricatori toccati.
- Per ogni correzione si rimette il difetto e si guarda che il test se ne accorga.
- La pagina si prova a mano nel browser, in locale, con dati di prova.

## 8. Fuori da questa pull request

Vanno nelle task dei colleghi: le schermate dell'app (stato `disdetto`, IVA del contratto), i flussi che leggono
i destinatari, il connector 1.3.0, le migrazioni e la ripubblicazione su Azure, il controllo del report Power BI
(costo per contatto e dicitura «stima»).

## 9. Se il tempo non basta

L'ordine di lavoro è: correzioni; listino e utenti (il cliente dice «deve»); IVA, indirizzi e date; disdetta
(il cliente accetta di vederla come prossimo passo). Quello che il 27/11 non è finito e provato si dichiara
mancante nel congelamento (M8 - T3).

## 10. Chi fa cosa dopo questa pull request

Firas il 26/11: le correzioni al codice sono sue e sono in questa pull request; i buchi che restano si coprono con
le task aperte dei colleghi, senza lavoro nuovo a Babacar. Le ore sono una **ASSUNZIONE** dell'assistente AI e non
cambiano le ore e le date di `README-STATO.md`.

| Cosa | Chi | Dove è scritto | Stima |
|---|---|---|---|
| `V020` e `V021` sul database di Azure, subito e prima della ripubblicazione (Firas: nella prima task aperta) | Andrea Comin; se non entra, Alessio | M8 - T4, in cima | 0,5 h |
| Utente `demo.amministrazione` su Azure (`npm run demo`) | Alessio | M8 - T8 | 0,5 h |
| Nuova pubblicazione dell'API dopo le migrazioni; connector 1.3.0 | Andrea Comin | M8 - T4, in cima | 1,5 h |
| Ultima esportazione della soluzione, con tutti i flussi | Andrea Comin | M9 - T2 | — |
| App: stato `disdetto`, IVA del contratto, messaggio della prelazione; flussi che leggono i destinatari | Andrea Asselle | M8 - T6 | 3 h |
| Report: 396,28 € e dicitura «stima» | Albert | M6 - T5 | 0,5 h |
| Prove «durante» (passaggio senza biglietto, anomalie, capienze ufficiali) e simulatore | Vincenzo | M8 - T7, M7 - T5 | — |
| Prove «dopo» (listino dalla Gestione, prelazione) | Alessio | M8 - T8 | — |
| Riconciliazione con 396,28 € | Andrea Comin | M8 - T4 | — |
| README, pacchetto di consegna (primo amministratore, indirizzi veri), prova dopo il trasloco | Andrea Comin | M8 - T9, M9 - T2, M9 - T3 | — |
| Solo numeri aggiornati, nessun lavoro in più | Babacar | M8 - T5, M8 - T10 | — |

La nota del 23/11 che dava a Vincenzo le opzioni sulle vendite del giorno entro l'1/12 è superata: ha risposto il
cliente.
