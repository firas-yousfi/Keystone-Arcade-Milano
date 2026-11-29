# Acconti e saldi (M4 - T4)

**Stato: fatta e provata il 22/11/2026.**
Schermata «Pagamenti» dell'app ARCADE Back-office (ambiente ARCADE-dev, soluzione ARCADE), al posto del segnaposto di
M4 - T1. Elenca i contratti firmati con lo stato di acconto e saldo, mostra scadenze e ritardi del contratto scelto e
permette di **registrare un pagamento** con una sola chiamata, `registraPagamento`. Un pagamento senza data non si
registra mai e non si inventa nessuna data.

<!-- solo team -->
In fondo, nella sezione «Da fare per prima», ci sono le tre cose che Firas ha scritto nella task prima della schermata
([decisione del 21/11](../../decisioni/2026-11-21-controllo-delle-task-aperte.md)): il controllo del flusso, V018 e i
contratti di prova.
<!-- fine solo team -->

## Cosa ho fatto

- **Costruito `PagamentiScreen`** (69 controlli, senza contenitori, nessuna variabile globale nuova).
- **Elenco** dei contratti con stato «firmato», «acconto pagato» o «saldato», dal più recente: contratto, stand,
  espositore e due badge, uno per l'acconto e uno per il saldo. **Menu «Edizione»** (2026, 2025, 2024) e **filtro**
  «Tutti», «Da registrare» (c'è un pagamento senza data) e «Crediti in ritardo» (senza data e in ritardo).
- **Dettaglio** del contratto scelto: stand, espositore e due schede, **Acconto** e **Saldo**, ognuna con scadenza,
  importo previsto, data di pagamento, stato e una nota («Scade tra 14 giorni», «Pagato con 45 giorni di ritardo»…).
  Se acconto e saldo scadono lo stesso giorno, la schermata lo scrive.
- **Modulo «Registra un pagamento»**: tipo (solo quelli ancora da registrare), data e pulsante. Esito in un riquadro
  verde, errori in un riquadro rosso (stesso schema di «Contratti»).
- **Nessuna nuova operazione dell'API**: `elencoContratti` dà per ogni pagamento scadenza, `pagato_il`, importo
  previsto, `in_ritardo` e `giorni_di_ritardo`; `registraPagamento` risponde con `{pagamento, contratto}`. Non ho
  toccato API, schema, connector né le altre schermate (i loro file risultano uguali a prima, confronto con una copia
  presa all'inizio).

## Come si registra un pagamento

1. Home → **Pagamenti**. Si apre sull'edizione 2026 e legge i contratti (`elencoContratti`).
2. Si sceglie un contratto dall'elenco. Le due schede mostrano a che punto sono acconto e saldo.
3. Nel modulo si sceglie **Acconto** o **Saldo** (il menu propone solo i pagamenti ancora senza data), si sceglie la
   **data di pagamento** (non oltre oggi) e si preme **Registra pagamento**.
4. L'app chiama `registraPagamento(id_contratto, tipo, pagato_il)`. Se va a buon fine: riquadro verde («Acconto
   registrato: pagato il 22/11/2026. Il contratto è ora «acconto pagato».»), la scheda diventa «Pagato» con la data, il
   contratto passa a «acconto pagato» dopo l'acconto e a «saldato» dopo il saldo, e la riga dell'elenco si aggiorna con
   la risposta dell'API **senza rileggere tutto** (la riga resta selezionata). Gli stati «acconto pagato» e «saldato»
   li calcola l'API dai pagamenti: nel database la colonna `stato` del contratto resta «firmato» (provato il 22/11, con
   tutti e due i pagamenti registrati).
5. Registrano solo `commerciale` e `amministratore`; chi ha un altro ruolo legge il motivo al posto del modulo.
6. **Non si registra** su un'edizione passata («Edizione 2025: sola lettura»), e il modulo sparisce quando acconto e
   saldo hanno già la data («Nessun pagamento da registrare per questo contratto.»).

## Cosa si considera «in ritardo»

Il ritardo **non lo calcola l'app**: lo dà l'API (`in_ritardo` e `giorni_di_ritardo`), così app, flussi di M5 e Power BI
dicono la stessa cosa. L'app lo traduce in cinque stati:

| Badge | Quando | Nota nella scheda |
|---|---|---|
| **Da pagare** (azzurro) | senza data, scadenza non ancora passata | «Scade tra N giorni» o «Scade oggi» |
| **In ritardo** (rosso) | senza data, scadenza passata: credito aperto | «In ritardo di N giorni · data non registrata» |
| **Pagato in ritardo** (ambra) | data di pagamento dopo la scadenza | «Pagato con N giorni di ritardo» |
| **Pagato** (verde) | data di pagamento entro la scadenza | «Pagato entro la scadenza» |
| **Non presente** (grigio) | il contratto non ha la riga di quel pagamento | «Non presente: riga in quarantena (vedi Anomalie).» |

Le scadenze le decide l'API: acconto **15 giorni dopo la firma**, saldo **30 giorni prima del primo giorno** di
edizione. Se l'acconto cadrebbe dopo il saldo, scadono tutti e due 15 giorni dopo la firma: per `C2026-0001` è il
06/12/2026 per entrambi, e la schermata lo segnala. «Pagato in ritardo» conta anche gli acconti pagati dopo la scadenza,
come nei dati (circa il 61%, in media 18 giorni): la stessa etichetta `in_ritardo` serve alla lettura e al sollecito.

## Date mancanti

- **Dall'app non si registra mai un pagamento senza data.** Se si preme il pulsante senza data, l'app **non chiama
  l'API** e mostra «Dati non validi: Manca la data di pagamento: senza data il pagamento non si registra.». Chi usasse
  l'API senza l'app avrebbe lo stesso rifiuto (`422`). La data massima scelta è oggi, e l'app non propone mai una data.
- **Nei dati già caricati** i saldi senza data sono 8 (3 nel 2024, 5 nel 2025). Per il cliente sono **crediti aperti**
  (C8, punto c) e non dati mancanti: compaiono come «In ritardo» con la nota «data non registrata», e il filtro
  «Crediti in ritardo» li elenca. Le righe non si perdono e non si correggono.
- **Gli 8 acconti senza data con saldo pagato e i 2 con acconto dopo il saldo** restano in quarantena (M2 - T9): non
  hanno la riga del pagamento, quindi la scheda dice «Non presente» e rimanda alle Anomalie. **Provato il 22/11** su
  `C2025-0093` (acconto senza data e saldo pagato: acconto «Non presente», saldo «Pagato in ritardo» con 25 giorni) e su
  `C2025-0116` (acconto dopo il saldo: acconto «Non presente», saldo «Pagato»).
- **I 25 saldi pagati dopo l'apertura** non sono date mancanti: la data c'è, quindi la scheda li mostra «Pagato in
  ritardo» con i giorni di ritardo (più di 30). Nessun trattamento speciale.
- **Controllo sul file del cliente** (`ARCADE_Commerciale.xlsx`, foglio `Contratti`, solo conteggi): 8 saldi senza data
  (3 nel 2024, 5 nel 2025), 8 acconti senza data con il saldo pagato, 2 acconti pagati dopo il saldo e 25 saldi pagati
  dopo l'apertura. I numeri sono quelli della task, e l'app mostra gli stessi 3 e 5 crediti aperti.

## Cosa dipende da C8

Risposta del cliente del 5/11 (domanda 11), scritta come confermata e non più «in attesa»:

- **a) Scadenza dell'acconto a 15 giorni dalla firma**, come nei contratti: è la scadenza che le schede mostrano.
- **b) Bastano le date:** il modulo non ha il campo importo e `registraPagamento` non riceve `importo_eur`. Le schede
  mostrano l'**importo previsto**: acconto 30% dell'imponibile dopo lo sconto, saldo per differenza
  ([decisione del 5/11](../../decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md)).
- **c) I saldi senza data sono crediti aperti** e devono comparire come tali: vedi «Date mancanti».

## Come l'ho provato (22/11/2026)

Contratto `C2026-0001` (stand P1-A07, 10% di sconto, imponibile 30.704,40 €, acconto 9.211,32 € e saldo 21.493,08 €,
firmato, scadenze 06/12/2026), da Studio in anteprima.

| # | Prova | Esito |
|---|---|---|
| 1 | Apertura sul 2026 | una riga, due badge «Da pagare», scadenze e importi corretti, nota «scadono lo stesso giorno» |
| 2 | «Registra pagamento» senza data | riquadro rosso «Dati non validi» con il motivo; **nessuna chiamata all'API** |
| 3 | Edizione 2025, filtro «Crediti in ritardo» | 5 contratti con il saldo «In ritardo»; «Pagato in ritardo» sull'acconto, «sola lettura» nel modulo |
| 3b | Edizione 2024, stesso filtro | 3 contratti, tutti con il saldo «In ritardo» (i 5 + 3 saldi senza data della task) |
| 4 | Acconto con data 22/11/2026 | riquadro verde, scheda «Pagato» con la data, contratto «acconto pagato», menu che passa a «Saldo» |
| 5 | Saldo con data 22/11/2026 | contratto «saldato», modulo sostituito da «Nessun pagamento da registrare» |
| 6 | Edizione 2026 dopo la cancellazione di `C2026-0001` | elenco vuoto, «0 contratti firmati» e «Scegli un contratto dall'elenco per vedere i pagamenti.» |
| 7 | Edizione 2025, `C2025-0093` e `C2025-0116` | acconto «Non presente» con la nota sulla quarantena, saldo pagato |

**Tre difetti grafici trovati con le prove, corretti e riprovati con un secondo screenshot:** le etichette «Edizione» e
«Mostra» andavano a capo; il conteggio «N contratti firmati» finiva sotto il menu dell'edizione (nella versione salvata
in Studio mancava la sua posizione: non so perché, nel file che avevo generato c'era); la nota del saldo in ritardo
usciva dalla scheda (ora «In ritardo di 368 giorni · data non registrata»). Dopo la correzione ho riletto la schermata da
Studio e la posizione del conteggio c'è.

Controlli tecnici: compilazione pulita due volte, ordine dei controlli riletto da Studio (69 su 69), nessun nome doppio
nell'app, accessibilità senza segnalazioni nuove, App Checker con le 5 avvertenze `CollectingReadOnlyTable` di
`App.OnStart` che c'erano già (le 2 segnalazioni su `penContrFirma` sono della firma di M4 - T3).

**Non provato:** un pagamento «pagato in ritardo» sul 2026 (le scadenze di `C2026-0001` sono il 06/12 e il modulo non
accetta date future: si vede solo sui dati del 2025), gli errori `403`/`409` dell'API e il ruolo `staff`.
Gli screenshot delle prove non sono nel repository: mostrano ragioni sociali degli espositori.

<!-- solo team -->
## Da fare per prima (nota del 21/11)

### 1. Il flusso «Approvazione sconti» di M5 - T1 nell'ambiente ARCADE-dev

Controllo in **sola lettura** fatto la sera del 21/11. **Il risultato completo, con ogni azione del flusso e i problemi
trovati, è nel documento a parte
[controllo-flusso-approvazione-sconti.md](controllo-flusso-approvazione-sconti.md)** (Firas ha chiesto di averlo
separato). Qui il riepilogo:

- **Il flusso esiste** in `ARCADE-dev`: è di Babacar (creato il 19/11, ultima modifica il 20/11 alle 17:18), acceso, con
  avvio «Power Apps (V2)» e l'approvatore come parametro.
- **Una sola esecuzione** in 28 giorni, fallita con `404` per un id inventato (`CTR-001`): non è mai stato provato su un
  contratto vero. Non l'ho lanciato né modificato.
- **6 problemi**, letti dal disegno: soglie 10 e 20 contro una frazione (sempre il primo ramo), `approvato_da` che non è
  un'email, ramo «fino al 10%» sbagliato, «approvato» fuori dalla condizione, testo con «0,15 %», e manca
  `X-Utente-Email` del contratto 1.2.0.
- **Non è collegato all'app** e io non posso collegarlo (non ho i permessi sulle connessioni di Babacar): nessuna task di M4
  assegna il pulsante «Chiedi approvazione», che pure è previsto dal passo 3 di M5 - T1 (avvio dall'app) e dallo scenario di
  M8 - T6.
- **Esito del 21/11:** la sera ho scritto a Firas.
- **Aggiornamento del 22/11:** ho avvisato Babacar di correggere il flusso e di leggere il documento, e il 22/11 mi ha
  risposto di averlo sistemato. **L'ho verificato** dalla cronologia delle esecuzioni: quella delle 14:24 è riuscita e
  ha approvato `C2026-0003` (sconto 15%) fino alla registrazione dell'esito, con `approvato_da` ora valido (nello
  screenshot il ramo finale era tagliato: i passi dopo la registrazione non li ho visti). Il rifiuto,
  lo sconto fino al 10% e quello oltre il 20% non sono provati (vedi il documento a parte, «Seconda verifica»).

### 2. V018 sul database di Azure

Da Cloud Shell con `psql`, come `arcade_admin`, la sera del 21/11. [V018](../../../db/migrazioni/V018__kpi_solo_contratti_firmati.sql)
ridefinisce `kpi.saturazione` e `kpi.ricavo_per_mq` con `CREATE OR REPLACE VIEW`: «venduto» vuol dire contratto
**firmato**, non più «non annullato». Non tocca i dati e non cambia colonne, nomi o ordine.

| Controllo | Prima | Dopo |
|---|---|---|
| Saturazione 2024 | 0,6611 (88 stand su 115) | uguale |
| Saturazione 2025 | 0,7084 (110 su 130) | uguale |
| Saturazione 2026 | 0 su 130 | uguale |
| Ricavo per m² 2024 | 159,15 € (88 contratti, 706.310,35 €) | uguale |
| Ricavo per m² 2025 | 170,79 € (110 contratti, 821.730,60 €) | uguale |

**Il primo tentativo è andato a metà.** Ho scritto `BEGIN` senza il punto e virgola: `psql` l'ha attaccato al primo
`CREATE`, il comando unito ha dato `syntax error at or near "CREATE"` e **nessuna transazione è partita**. Le altre
tre istruzioni sono andate in automatico: `COMMENT` su `kpi.saturazione`, la nuova `kpi.ricavo_per_mq` e il suo
`COMMENT`. Risultato: `kpi.saturazione` ancora con la definizione vecchia, e una `ROLLBACK;` non ha cambiato niente
(«there is no transaction in progress»). Ho rilanciato l'intero file in una transazione, perché `CREATE OR REPLACE` e
`COMMENT` si possono ripetere.

**Come l'ho verificata:**

- `pg_get_viewdef` contiene `firmato` in tutte e due le viste (prima del rilancio: `saturazione` no, `ricavo_per_mq`
  sì, come previsto);
- gli **md5 dei commenti** coincidono con quelli calcolati dal file nel repository (`40564d4734b68c1197efb50e9249b6f2`
  per `kpi.saturazione` e `a3df38f149f93cd07611d7fcfb2009da` per `kpi.ricavo_per_mq`), quindi i commenti sono arrivati
  interi anche se il terminale ha mostrato un incolla confuso;
- le due `SELECT` dei KPI danno gli stessi valori di prima;
- con **`ruolo_analisi`** (quello di Power BI) le stesse `SELECT` funzionano con gli stessi valori, e
  `SELECT count(*) FROM commerciale.contratto` risponde `permission denied for schema commerciale`: legge solo le viste
  dello schema `kpi`.

**Regola per la prossima migrazione da Cloud Shell:** `BEGIN;` con il punto e virgola, aspettare il prompt `arcade=*>`
prima di incollare, e controllare l'esito con una query.

### 3. I contratti di prova 2026

- **La sera del 21/11 ho cancellato i quattro contratti di prova** (`C2026-0001` firmato su P1-A07, `C2026-0002`,
  `C2026-0003` e `C2026-0004` su P1-A08), seguendo la decisione delle 17:14, prima che Firas la correggesse con quella
  delle 18:12. Il procedimento è in [contratto.md](contratto.md): due `SELECT` di controllo (solo quei quattro
  contratti, 2 pagamenti e 13 righe), poi in una transazione `DELETE 2`, `DELETE 13` e `DELETE 4`, e `COMMIT`. I
  contratti 2026 erano zero e l'app mostrava 130 stand liberi. Alle 18:43 Firas ha preso atto della cancellazione e ha
  aggiornato le task.
- **Regole in vigore:** nessun contratto di prova da tenere; `P1-A07` deve restare libero per il caso di controllo di
  M8 - T6; chi prova crea un preventivo su **uno stand che non sia P1-A07**, lo firma se serve e lo cancella a fine
  prova; entro il **1/12** si controlla che i contratti 2026 siano zero.
- **Cosa ho ricreato dopo:** per provare il flusso e preparare i pagamenti ho creato dall'app un preventivo al 10% su
  P1-A07, che ha preso `C2026-0001`, e uno al 15% su P1-A09, `C2026-0002`, «in approvazione». Li ho creati **prima di
  leggere** la regola delle 18:43.
- **Per le prove di questa task ho usato `C2026-0001`**, già firmato, invece di crearne uno nuovo su un altro stand:
  era su P1-A07, ma andava comunque tolto. Va detto a Firas (vedi «Cosa resta aperto»).
- **Non con `demo.commerciale`, come chiede la task.** Il connector nel repository è ancora 1.1.0 e manda **un'email
  fissa**, quella dell'utente amministratore di prova del database (lo stesso che risulta come chiusore in
  [contratto.md](contratto.md)). Preventivo, firma e registrazione dei pagamenti sono quindi fatti con quell'utente.
  Con la 1.2.0 (Andrea Comin) l'email dovrà essere quella dell'utente demo scelto dall'app: vedi «Cosa resta aperto»,
  punto 4.
- **L'ho tolto la sera del 22/11, a fine prova**, da Cloud Shell con la stessa sequenza di
  [contratto.md](contratto.md). Prima il controllo: nel 2026 c'erano tre contratti (`C2026-0001` firmato il 21/11 su
  P1-A07, `C2026-0002` «in approvazione» su P1-A09 e `C2026-0003` «da firmare» su P1-A02) e per `C2026-0001` 2
  pagamenti e 4 righe. Poi, in una transazione, `DELETE 2` da `commerciale.pagamento`, `DELETE 4` da
  `commerciale.riga_contratto` e `DELETE 1` da `commerciale.contratto`, e `COMMIT`. P1-A07 è di nuovo libero, come vuole
  il caso di controllo di M8 - T6. Restano `C2026-0002` e `C2026-0003`, da togliere entro il 1/12 (vedi «Cosa resta
  aperto»).
- **La cancellazione è riuscita al terzo tentativo**, e dei primi due non è rimasta traccia nei dati. Nel primo ho
  premuto Ctrl+Z, che sospende `psql` e non annulla niente (l'ho chiuso con `kill -9 %1` e ho controllato che
  contratto, pagamenti e righe fossero ancora 1, 2 e 4). Nel secondo un `COMMIT` senza punto e virgola si è unito al
  successivo e l'errore di sintassi ha annullato la transazione (prompt `arcade=!>`): `ROLLBACK;` e di nuovo 1, 2 e 4.
  **Regola per Cloud Shell:** ogni comando finisce con `;` (anche `BEGIN;` e `COMMIT;`), una `DELETE` per volta con il
  numero letto prima della successiva, mai Ctrl+Z (per cancellare una riga scritta male: Ctrl+C).
<!-- fine solo team -->

## Cosa ho deciso

- **Menu «Edizione» e sola lettura sul passato.** Senza, non si vedrebbero gli 8 saldi senza data che la task chiede di
  mostrare come in ritardo, e non si proverebbe il ritardo prima del 6/12. Registrare si può solo sul 2026, per non
  toccare per sbaglio lo storico caricato.
- **Nessun campo importo**, per la risposta C8 (b): bastano le date.
- **Data obbligatoria nell'app e non oltre oggi.** Il controllo è nell'app prima della chiamata, perché la task chiede
  un messaggio chiaro e un pagamento senza data non deve nemmeno partire. Resta anche il `422` dell'API.
- **Filtri «Tutti», «Da registrare», «Crediti in ritardo»** e non «con pagamenti in ritardo»: con quest'ultima formula
  molti contratti compaiono per un acconto già pagato in ritardo, e il filtro non servirebbe a chi deve incassare.
- **La data parte come testo `aaaa-mm-gg`** con `Text(data, "yyyy-mm-dd", "en-US")`: il terzo parametro (la lingua) non
  è tra le funzioni del corso; serve perché i simboli del formato cambiano con la lingua dell'ambiente. Provato: il
  database ha registrato la data scelta.
- **L'app non calcola il ritardo**: lo prende dall'API, per avere un solo calcolo per app, flussi e Power BI.
<!-- solo team -->
- **Non correggo il flusso e non lo collego all'app.** È di Babacar (M5 - T1) e nessuna task di M4 assegna il pulsante
  «Chiedi approvazione» (lo prevedono il passo 3 di M5 - T1 e M8 - T6); io segnalo, e la decisione su chi lo costruisce è
  di Firas.
- **Non l'ho lanciato** per non registrare esiti su un contratto, finché non è chiaro cosa fa il primo ramo.
- **V018 rilanciata per intero** dopo l'incidente, invece di completare a mano la sola vista mancante: è più semplice
  da controllare, e gli md5 provano che il risultato è quello del file.
- **Il flusso è descritto a parole e non con screenshot**, nel documento a parte, perché le schermate mostrano il nome
  di una persona e il lavoro è di Babacar.
<!-- fine solo team -->

## Aggiornamento del 29/11 (M8 - T6): i contratti disdetti

L'elenco dei pagamenti mostra anche i contratti **disdetti**, con il badge rosso scuro: dopo la disdetta si registra ancora
l'acconto (e il saldo solo se è dovuto l'intero importo), quindi non devono sparire. Prima l'elenco teneva solo
«firmato», «acconto pagato» e «saldato».

**Non provato a schermo.** La modifica aggiunge «disdetto» al filtro dell'elenco e al colore del badge; compila, e l'app
è stata salvata e pubblicata il 29/11. Si prova con la disdetta di M8 - T6, da Gestione, su un contratto nuovo: il
contratto disdetto deve restare nell'elenco dei pagamenti.

## Cosa resta aperto

<!-- solo team -->
1. **Il flusso di M5 - T1:** la prova su un preventivo nuovo al 15% (su uno stand che non sia P1-A07), chi lo collega
   all'app, l'approvatore reale per la demo e le correzioni di Babacar sono nel
   [documento a parte](controllo-flusso-approvazione-sconti.md), «Cosa resta aperto». Babacar l'ha corretto e il 22/11
   l'ho verificato: approva un preventivo al 15% fino alla registrazione dell'esito. Restano da provare il rifiuto (si può usare
   `C2026-0002`, ancora «in approvazione») e gli sconti fino al 10% e oltre il 20%. Andrea Comin è stato avvisato il
   22/11 per l'esportazione in Git (M3 - T11).
2. **Contratti di prova ancora nel database:** `C2026-0002` (P1-A09, «in approvazione») e `C2026-0003` (P1-A02, «da
   firmare»; l'ha creato un'altra persona del team per provare il flusso, che l'ha approvato il 22/11: è un dato
   fittizio). Vanno tolti **entro il 1/12**
   con lo stesso SQL di [contratto.md](contratto.md), salvo che serva ancora a chi li ha creati; poi controllo che i
   contratti 2026 siano zero. **Da dire a Firas** che le prove dei pagamenti sono state fatte su `C2026-0001` (stand
   P1-A07, già tolto) e non su un nuovo contratto su un altro stand.
3. **`C2026-0001` non c'è più:** per provare il sollecito di M5 - T2, che parte da un pagamento in ritardo, serve un
   altro contratto o i dati del 2025. Con le scadenze a 15 giorni dalla firma un ritardo vero sul 2026 si vede solo
   dopo quella scadenza.
4. **Contratto 1.2.0:** quando Andrea Comin aggiorna il connector, anche `registraPagamento` deve passare
   `X-Utente-Email`, insieme a tutte le altre chiamate dell'app, con l'email dell'utente demo scelto dal «Ruolo di
   prova». Va fatto in un colpo solo e non è in nessuna task.
<!-- fine solo team -->
5. **Non provato** il ruolo `staff` e gli errori `403`/`409` dell'API.
