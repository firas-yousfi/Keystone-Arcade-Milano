# Contratto nell'app (M4 - T3)

Schermata «Contratti» dell'app ARCADE Back-office (ambiente ARCADE-dev, soluzione ARCADE). Mostra i contratti 2026,
ne dà il dettaglio e permette di **firmare** un preventivo «da firmare»: il referente disegna la firma in un riquadro e
l'app fa **una sola chiamata** `firmaContratto`. Data di firma, scadenze di acconto e saldo e stato dello stand li
calcola l'API.

<!-- solo team -->
## Aggiornamento del 21/11 (sera)

Il 21/11 Firas ha scritto due decisioni a meno di un'ora di distanza, e la seconda corregge la prima. Il ramo di questa
task era partito dalla mattina e non aveva nessuna delle due.

| Ora | Decisione | Contratti di prova |
|---|---|---|
| 17:14 | [Contratto 1.2.0](../../decisioni/2026-11-21-contratto-1-2-0.md) | Si cancellano e `P1-A07` resta libero |
| 18:12 | [Controllo delle task aperte](../../decisioni/2026-11-21-controllo-delle-task-aperte.md), punto 4 | **Restano fino a quando M4 - T4, M5 - T1 e M5 - T2 sono provati**; poi li toglie Andrea Asselle **entro il 1/12**, così M8 - T6 crea il caso di controllo su `P1-A07`. Vale questa |

Cosa è successo e cosa resta da fare:

- **Sono stati cancellati prima della seconda decisione.** La sera del 21/11, seguendo la prima, Andrea Asselle ha tolto
  dal database condiviso i quattro contratti di prova (`C2026-0001`, firmato su P1-A07, `C2026-0002`, `C2026-0003` e
  `C2026-0004`, su P1-A08), da Cloud Shell con `psql`. Prima due `SELECT` di controllo: solo quei quattro contratti nel
  2026, 2 pagamenti e 13 righe. Poi, in una transazione, `DELETE 2` da `commerciale.pagamento`, `DELETE 13` da
  `commerciale.riga_contratto` e `DELETE 4` da `commerciale.contratto`, e `COMMIT`. Il conteggio dei contratti 2026 è 0 e
  l'app mostra 130 stand liberi. Le immagini di questo documento mostrano quindi dati che non esistono più.
- **Vanno ricreati quando servono.** Per M4 - T4 serve un contratto firmato su cui provare i pagamenti, e per il
  controllo di M5 - T1 un preventivo al 15%. Dall'app: Planimetria → P1-A07 → «Crea preventivo» (sconto fino al 10%; il
  caso di controllo è arredo base e allaccio 6 kW al 10%, imponibile 30.704,40 €) → «Salva», poi Contratti → «Firma».
  Poi un preventivo al 15% su P1-A09, che resta «in approvazione». Creandoli in quest'ordine la numerazione dovrebbe
  ripartire da `C2026-0001` e `C2026-0002`, perché l'API assegna il numero dopo il più alto (non provato).
- **Si tolgono di nuovo entro il 1/12**, con l'SQL del punto 2 di «Cosa resta aperto».
- **Contratto 1.2.0.** La specifica è fatta; il connector nel repository è ancora 1.1.0 e ha l'email fissa. Quando Andrea
  Comin lo aggiorna, ogni operazione ha il parametro `X-Utente-Email`, che deve essere l'email di un utente attivo di
  `accesso.utente` (altrimenti 403): per la demo `demo.commerciale@esempio.test` e `demo.approvatore@esempio.test`,
  scelti dal «Ruolo di prova» dell'app e non l'email personale di chi la apre. L'app poi mostra il commento
  dell'approvatore e riconosce un preventivo scaduto da `valido_fino_al`: vedi «Cosa resta aperto», punti 4 e 7.
<!-- fine solo team -->

## Cosa ho fatto

- **Costruito `ContrattiScreen`** (74 controlli, senza contenitori) al posto del segnaposto di M4 - T1.
- **Elenco** dei contratti 2026 (`elencoContratti`, letto ogni volta che si apre la schermata), dal più recente. Colonne:
  contratto, stand, espositore, imponibile, stato. **Filtro per stato**: «Tutti» e i sei stati dell'API.
- **Dettaglio** del contratto scelto: stand (con m² e posizione), sconto, espositore, imponibile a listino e imponibile,
  edizione, data di firma, chiusore, righe e, se firmato, le **scadenze** di acconto e saldo.
- **Firma**: pulsante «Firma», finestra con il riquadro «Pen input», conferma ed errori.
- **Dopo la firma** il contratto si aggiorna con la risposta dell'API e l'app rilegge gli stand, così Home e Planimetria
  mostrano lo stand venduto.
- Non ho toccato API, schema, connector, né le altre schermate: i loro file risultano uguali a prima (confronto con una
  copia presa all'inizio).

![Elenco e dettaglio](immagini/contratto-elenco.png)

## Come si firma

1. Da Home → **Contratti** (ruolo `commerciale` o `amministratore`) si sceglie un contratto «da firmare».
2. **Firma** apre una finestra: il referente disegna nel riquadro con penna, dito o mouse.
3. **Cancella** svuota il riquadro; **Conferma firma** si accende dopo il primo tratto; **Annulla** chiude senza firmare.
4. **Conferma firma** chiama `firmaContratto`. Se va a buon fine: stato «firmato», data di firma (oggi, dal server),
   chiusore (l'email che il connector manda), scadenze, riquadro verde e stand venduto.
5. **Il disegno non viene salvato**: serve solo a confermare la firma (vedi «Cosa ho deciso», punto 2).

Quando il pulsante non c'è o è spento:

| Stato del contratto | Cosa si vede |
|---|---|
| da firmare | «Firma» attivo (solo `commerciale` e `amministratore`; per gli altri ruoli una nota) |
| in approvazione | «Firma» **grigio** e la nota sull'approvazione del direttore commerciale (dal 26/11 al suo posto c'è «Chiedi approvazione») |
| annullato | nessun pulsante, nota «Preventivo rifiutato dal direttore commerciale» |
| disdetto | nessun pulsante; badge rosso scuro, distinto dall'«annullato» grigio (dal 29/11) |
| firmato e oltre | nessun pulsante; si vedono data, chiusore e scadenze |

![Finestra della firma](immagini/contratto-finestra-firma.png)
![In approvazione](immagini/contratto-in-approvazione.png)
![Contratto firmato](immagini/contratto-firmato.png)

## Come vengono gestiti gli errori

Come in M4 - T2: l'errore arriva all'app come `FirstError`, con il codice HTTP e il testo dell'API (già in italiano). Il
riquadro rosso compare **sotto il pulsante**, solo per il contratto in cui è nato, e il titolo dipende dal codice.

| Codice | Titolo del riquadro | Esempi di testo (dall'API) |
|---|---|---|
| 409 | Conflitto con lo stato attuale | «Preventivo scaduto», «Contratto già firmato.», «Il preventivo è in approvazione: non si può firmare.» |
| 422 | Dati non validi | «Data di firma non valida.» (l'app non manda la data: non può succedere dall'app) |
| 403 | Operazione non consentita | «Utente non riconosciuto: non ha un ruolo.» |
| 401 | Accesso non riuscito | «Non autenticato: manca la chiave o l'utente.» |
| altro | Errore | il testo dell'API; se non si legge, «Non è stato possibile firmare il contratto. Riprova tra poco.» |

## Come l'ho provato

Dal vivo, in Studio, sull'API vera (connessione «ARCADE Milano»), con il mouse nel browser.

| Prova | Come | Esito |
|---|---|---|
| Elenco e filtro | Home → Contratti, poi il filtro «Stato» | 4 contratti 2026 (`C2026-0001` … `C2026-0004`); il filtro e il conteggio cambiano; è azzurra solo la riga scelta |
| Dettaglio | `C2026-0001` e `C2026-0002` | `C2026-0001`: P1-A07, 144 m², angolo, sconto 10%, listino 34.116,00 €, imponibile 30.704,40 €, quattro righe. `C2026-0002`: sconto 15%, imponibile 28.998,60 € |
| Riquadro della firma | Firma → disegno → Cancella → disegno → Annulla → riapro la finestra | «Conferma firma» spenta a riquadro vuoto, accesa dopo il primo tratto; dopo Cancella e dopo Annulla il riquadro è vuoto |
| In approvazione | `C2026-0002` | «Firma» grigio e nota sull'approvazione |
| Ruolo staff | selettore della Home | La Home non mostra «Contratti» né «Approvazione sconti», che sono le **uniche due strade** verso la schermata (verificato cercando `Navigate(ContrattiScreen` in tutta l'app). Lo staff non arriva alla schermata e quindi non vede «Firma» |
| Errore 403 | email del criterio del connector cambiata in `nessuno@esempio.test` e poi rimessa; `C2026-0003` → Firma → Conferma firma | Riquadro rosso «Operazione non consentita»; il contratto resta «da firmare». Esito confermato da Andrea; **senza immagine** |
| **Firma** | `C2026-0001` → Firma → Conferma firma | «firmato», data di firma 21/11/2026, chiusore `amministratore@esempio.test`; **scadenze: acconto 06/12/2026, 9.211,32 € e saldo 06/12/2026, 21.493,08 €**; riquadro verde «Lo stand P1-A07 risulta venduto.» |
| Stand dopo la firma | Planimetria (2D e 3D) e Home | P1-A07 «venduto» con il contratto `C2026-0001`: 126 liberi, 3 in preventivo, 1 venduto. Visto anche nella vista 3D. Il contatore «venduti» della Home sale di 1 |
| Rifiuti dell'API | Test del connector | `firmaContratto` su `C2026-0002` (in approvazione): 409. `firmaContratto` su `C2026-0001` (già firmato): 409. `creaPreventivo` su P1-A07 (venduto): 409 |

![Planimetria con P1-A07 venduto](immagini/contratto-planimetria-venduto.png)

Controlli sull'app:

- **Compilazione** pulita su tutti i file, applicata due volte.
- **Ordine dei controlli** (che fa da sovrapposizione): riletto dalla sessione in una cartella nuova e uguale a quello
  scritto, 74 controlli, 0 differenze.
- **Accessibilità:** nessun errore e **2 segnalazioni** (un suggerimento e un avviso), entrambe sul riquadro della firma
  (vedi «Cosa ho deciso», punto 8).
- **App Checker:** 5 avvisi `CollectingReadOnlyTable`, tutti in `App.OnStart` e già presenti in M4 - T2. Nessun avviso
  nuovo.
- **Variabili:** nessuna globale nuova. Di contesto: `ctxConferma`, `ctxFirmaDisegnata`, `ctxEsito`, `ctxErrore`.
  La raccolta `colContratti` è nuova.

## Cosa ho deciso

Scelte di Andrea Asselle (21/11)<!-- solo team -->, da confermare dove segnato<!-- fine solo team -->:

1. **Contratto firmato: `C2026-0001`, sconto 10%, non il 5% della task.** La task chiedeva un preventivo al 5% su
   P1-A07, ma lo stand era già occupato da `C2026-0001` (sconto 10%, creato in M4 - T2 per il caso di controllo): un
   secondo preventivo avrebbe dato 409. Il «Fatto quando» ammette fino al 10% e il caso coincide con quello di
   [dati-di-prova.md](../M8/dati-di-prova.md) (imponibile 30.704,40 €).<!-- solo team --> **Poi cancellato** il 21/11 sera, seguendo la
   prima delle due decisioni di Firas, e da ricreare per M4 - T4 (vedi «Aggiornamento»).<!-- fine solo team -->
2. **La firma disegnata non viene salvata, e va bene così (scelta di Andrea).** Il contratto registra già la data di
   firma (`data_firma`, scritta dal server), il chiusore e l'espositore (`id_espositore`), e nei documenti del progetto
   «firma» vuol dire proprio questo. `firmaContratto` accetta solo `data_firma` e nel database non c'è un campo per
   un'immagine: aggiungerlo cambierebbe schema e contratto dopo il congelamento del 6/11. Il riquadro è un gesto di
   conferma al posto di una finestra di sola conferma, e lo dice la schermata stessa.
3. **Come si capisce che il riquadro è stato usato.** `IsBlank(Image)` dà sempre `false` e `Strokes` sempre vuoto
   (provato in Studio); l'indirizzo di `Image` cambia a ogni azione, quindi non dice se il riquadro è vuoto. Invece `OnSelect` del riquadro
   scatta a ogni tratto (contatore provato: 1, 2, 3…). Quindi `OnSelect` imposta `ctxFirmaDisegnata`, e «Cancella»,
   «Annulla» e «Conferma firma» la rimettono a `false` e fanno `Reset` del riquadro.
4. **Barra del controllo nascosta** (`ShowControls: =false`) e pulsante «Cancella» mio: la barra del controllo ha una
   gomma e una X che possono svuotare il riquadro, e non ho provato se l'app se ne accorgerebbe. Con il mio «Cancella» il
   comportamento è noto.
5. **Finestra centrata** per la firma e non dentro il dettaglio: lo schermo è fisso a 1366 × 768 e, per i miei conti, col
   riquadro il dettaglio non ci sta.
6. **«Valido fino al» non c'è:** `elencoContratti` lo restituisce vuoto per i contratti già creati (specifica 1.1.0).<!-- solo team -->
   Con il contratto 1.2.0 lo restituisce per ogni preventivo non firmato (vedi «Cosa resta aperto», punto 4).<!-- fine solo team -->
7. **Evidenziazione della riga** con il confronto del numero di contratto con la riga scelta: `ThisItem.IsSelected`
   evidenziava tutte le righe. **Dopo la firma** la riga si aggiorna con `Patch` sulla raccolta e non con una nuova
   lettura, perché una nuova lettura rischia di riportare la selezione alla prima riga (non l'ho provata). Con `Patch` la
   selezione è rimasta su `C2026-0001` (provato).
8. **Accessibilità: le 2 note sul riquadro si lasciano.** Il controllo segnala «aggiungi un altro metodo di input» e
   «mostra la barra dei controlli». Microsoft scrive che il «Pen input» non è accessibile da tastiera e da lettore di
   schermo ([documentazione](https://learn.microsoft.com/en-us/power-apps/maker/canvas-apps/controls/control-pen-input)).
   L'app si usa da tablet, quindi la firma a mano è l'unico metodo previsto. Per toglierle servirebbero la barra visibile
   (che rende inaffidabile il «disegnato») e un campo di testo che, come il disegno, non verrebbe salvato.
9. **Solo edizione 2026** (formula `Edizione`) e **nessuna data di firma mandata**: la mette il server (oggi).
10. **Funzioni e controlli fuori dal corso:** il controllo «Pen input»; `IfError`, `With` e `ParseJSON`, già
    dichiarate in M4 - T2, e `Blank`, già nel vocabolario di Andrea. Le altre funzioni sono nel corso.
11. **Ruolo staff: la prova è che la schermata non si raggiunge.** Il pulsante «Firma» ha anche la condizione sul ruolo
    (`commerciale` o `amministratore`), ma non l'ho provata da sola: per farlo avevo aggiunto due pulsanti provvisori in
    testata (poi tolti) e Andrea ha osservato che lo staff non può comunque arrivare alla schermata.

## Aggiornamento del 29/11 (M8 - T6): `disdetto` e IVA

Due cambiamenti nell'elenco e nel dettaglio dei contratti, chiesti dalle risposte del cliente del 26/11:

- **Stato `disdetto`.** Un contratto firmato e poi disdetto dalla pagina Gestione compare con un badge rosso scuro, nell'elenco e nel dettaglio, ed è nel filtro per stato. Non ha pulsanti: lo stand è tornato libero. Il testo del badge è lo stato scritto dall'API.
- **IVA.** Nel dettaglio, a destra di «Chiuso da», compaiono due righe: «IVA 22%: *importo* €», con l'aliquota **del contratto** (quella dell'edizione, oppure quella decisa dall'amministrazione per quel contratto), e «Totale *importo* €», cioè l'imponibile più l'IVA. Se l'API non restituisce i campi (`aliquota_iva`, `iva_eur`, `totale_con_iva_eur`) compaiono «IVA» e «—». L'imponibile resta quello su cui si calcolano contratti e pagamenti.

La colonna «Chiuso da» è larga 262 perché l'email del chiusore si legga intera; con 220 era tagliata.

Provato in anteprima da Andrea Asselle il 29/11: il filtro con «disdetto» e le righe dell'IVA nel dettaglio compaiono; la prima versione tagliava l'email del chiusore e la colonna è stata allargata. **La versione allargata, pubblicata lo stesso giorno, non è stata riguardata a schermo.** Non provato con un contratto disdetto vero: la disdetta si prova in M8 - T6 da Gestione, su un contratto nuovo.

## Aggiornamento del 29/11 (M8 - T6): l'utente delle chiamate dipende dal ruolo di prova

Prima l'app diceva all'API, in ogni chiamata, di essere sempre lo stesso utente amministratore di prova, qualunque ruolo si scegliesse nel menu «Ruolo di prova». Ora la formula `EmailUtente` (in `App.Formulas`) dipende dal ruolo scelto:

| Ruolo di prova | Utente demo che l'app dichiara all'API |
|---|---|
| commerciale (quello di partenza e il valore se il ruolo è vuoto) | `demo.commerciale` |
| amministratore | `demo.approvatore` (ruolo `amministratore`) |
| staff | `demo.staff` |

Le operazioni che l'app chiama sono permesse sia al commerciale sia all'amministratore, quindi non ci sono `403`. Lo staff non può leggere niente dall'API, ed è quello che si vuole: con lo staff l'app non apre nessuna schermata. Il «Chiuso da» di un contratto firmato dall'app mostra ora l'utente demo del ruolo e non più un amministratore generico.

Provato in anteprima da Andrea Asselle il 29/11: i tre ruoli (Planimetria, Contratti e Pagamenti per commerciale e amministratore; per lo staff la Home senza voci e con il messaggio) e la firma di un contratto di prova con il commerciale. Funziona: Andrea Asselle lo ha confermato, non ho screenshot. Salvato e pubblicato il 29/11.

## Cosa resta aperto

1. **Salvare la firma disegnata: non serve per ora.** Sarebbe una funzione nuova: servirebbero un campo nel contratto e
   la versione 1.2.0 dell'API (la stessa che serve per l'email, punto 4), e il cliente dovrebbe approvarla. Una firma a
   mano è anche un dato personale: andrebbe deciso come trattarla. Si fa solo se il cliente la chiede<!-- solo team -->, e decide Firas<!-- fine solo team -->.
<!-- solo team -->
2. **I contratti di prova si tolgono entro il 1/12**, dopo che M4 - T4, M5 - T1 e M5 - T2 sono provati, e li toglie Andrea
   Asselle (decisione delle 18:12). Il 21/11 sera erano già stati cancellati e vanno ricreati (vedi «Aggiornamento»).
   Una firma non si annulla dall'app né dall'API (la disdetta è fuori dalla prima versione), ma si toglie dal database:
   prima le righe da `commerciale.pagamento` e `commerciale.riga_contratto` (le chiavi esterne non hanno
   `ON DELETE CASCADE`), poi il contratto da `commerciale.contratto`. Lo stand torna libero, perché il suo stato viene
   dai contratti, e `P1-A07` deve essere libero per M8 - T6.

   Da Cloud Shell, scegliendo Bash (come il 21/11), con `psql`. La password di `arcade_admin` sta in `db/.env`
   (`DB_PASSWORD_AMMINISTRATORE`): `psql` la chiede, non va scritta nel comando né in chat.

   ```bash
   export PGSSLMODE=require
   psql --host=arcade-keystone-pg.postgres.database.azure.com --port=5432 --username=arcade_admin --dbname=arcade
   ```

   Prima si guarda cosa c'è e **solo allora** si scrivono gli id di prova al posto di quelli d'esempio. Gli altri
   contratti del 2026 (per esempio quelli dello script demo di M8 - T11, con numeri alti) non si toccano.

   ```sql
   -- 1. Cosa c'è nel 2026
   SELECT id_contratto, codice_stand, stato, data_firma
     FROM commerciale.contratto WHERE edizione = 2026 ORDER BY id_contratto;

   -- 2. Cosa verrà tolto (gli id sono d'esempio: sostituirli con quelli di prova trovati sopra)
   SELECT 'pagamento' AS tabella, count(*) FROM commerciale.pagamento
    WHERE id_contratto IN ('C2026-0001','C2026-0002','C2026-0003','C2026-0004')
   UNION ALL
   SELECT 'riga_contratto', count(*) FROM commerciale.riga_contratto
    WHERE id_contratto IN ('C2026-0001','C2026-0002','C2026-0003','C2026-0004');

   -- 3. Si toglie in una transazione: pagamenti, righe, contratti
   BEGIN;
   DELETE FROM commerciale.pagamento      WHERE id_contratto IN ('C2026-0001','C2026-0002','C2026-0003','C2026-0004');
   DELETE FROM commerciale.riga_contratto WHERE id_contratto IN ('C2026-0001','C2026-0002','C2026-0003','C2026-0004');
   DELETE FROM commerciale.contratto      WHERE id_contratto IN ('C2026-0001','C2026-0002','C2026-0003','C2026-0004');
   -- I «DELETE n» devono dare i numeri contati al punto 2 (e uno per ogni contratto).
   -- Se tornano: COMMIT;   altrimenti: ROLLBACK;
   ```

   Dopo il `COMMIT`: `SELECT count(*) FROM commerciale.contratto WHERE edizione = 2026;` e, nell'app, la Planimetria con
   gli stand liberi. Il 21/11 è andata così, con 2, 13 e 4 righe tolte. Se una `DELETE` dà un errore di chiave
   esterna: `ROLLBACK;` e chiedere.
3. **Documento e comportamento delle scadenze non coincidono.** In
   [operazioni-api.md](../M1/operazioni-api.md) l'acconto si «taglia al giorno del saldo» (18/11); il codice
   (`RegolePagamenti`) mette **entrambe le scadenze a firma + 15 giorni** quando l'acconto cadrebbe dopo il saldo, e così
   è uscito dal vivo (06/12/2026). Nello stesso documento il preventivo nasce «in approvazione» oltre il 5%; l'API e la
   specifica usano il 10%. **L'API ha ragione e il documento è vecchio:** la soglia del 10% è la risposta del cliente del
   5/11 ([decisione](../../decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md)) e le scadenze seguono la risposta C8
   citata nel codice. Il documento M1 va aggiornato: lo fa Firas.
4. **Email fissa nel connector e ruolo di prova nell'app** (già aperto in M4 - T2). Firas ha deciso il contratto 1.2.0
   il 21/11 ([decisione](../../decisioni/2026-11-21-contratto-1-2-0.md)): `X-Utente-Email` diventa un parametro
   obbligatorio di tutte le operazioni e il contratto espone `approvato_da`, `commento_approvazione` e `valido_fino_al`.
   La specifica è 1.2.0, ma **il connector nel repository è ancora 1.1.0** e ha l'email fissa: lo aggiorna Andrea Comin.
   Finché non è fatto, l'API vede sempre `amministratore@esempio.test`, qualunque sia il ruolo scelto nell'app (`varRuolo`
   resta una variabile d'esempio). **Da fare nell'app dopo l'aggiornamento del connector, per tutte le schermate
   insieme** (il parametro diventa obbligatorio in ogni chiamata): passare l'email dell'**utente demo** che corrisponde
   al «Ruolo di prova» scelto (`demo.commerciale@esempio.test`, `demo.approvatore@esempio.test`; devono essere utenti
   attivi di `accesso.utente` e li crea Alessio), **non** `User().Email`; mostrare il commento dell'approvatore e
   riconoscere un preventivo scaduto da `valido_fino_al`. **Fatto il 29/11** per l'email (vedi «Aggiornamento del
   29/11 … l'utente delle chiamate»).
<!-- fine solo team -->
5. **Non provato su un tablet vero.** Tutte le prove sono con il mouse nel browser. Microsoft scrive che nell'app per
   Windows mouse e touch tracciano a tratti. «Conferma firma» si accende con il tocco del riquadro: va provato con dito e
   penna prima della demo.
6. **Seconda barriera del pulsante «Firma»** (la condizione sul ruolo): non provata da sola, perché lo staff non
   raggiunge la schermata (punto 11). Diventerebbe l'unica barriera se si aggiungesse un'altra strada verso «Contratti».
7. **Dopo un 409 «Contratto già firmato»** l'elenco non si rilegge: mostra lo stato vecchio finché non si riapre la
   schermata. Un preventivo scaduto resta «da firmare» nell'elenco e dà 409 «Preventivo scaduto» alla firma: non provato
   dal vivo, perché non ce ne sono.<!-- solo team --> Con la 1.2.0 l'elenco dà `valido_fino_al` e l'app potrà riconoscerlo (punto 4).<!-- fine solo team -->
<!-- solo team -->
8. **Contratti di prova: da ricreare** (vedi «Aggiornamento» e punto 2). Un contratto firmato su P1-A07 per i pagamenti
   di M4 - T4 e un preventivo al 15% per il controllo di M5 - T1.
9. **«Approvazione sconti»** (solo amministratore) nella Home apre ancora questa schermata: la sua schermata è di M5 - T1.
10. **I sorgenti `.pa.yaml` dell'app** non sono nel repository e la soluzione in `power-platform/ARCADE/` non è stata
    esportata di nuovo: la task non lo chiede, decide Firas quando farlo per tutta M4.
<!-- fine solo team -->
