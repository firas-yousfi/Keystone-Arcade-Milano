# M9 - T16 · Scaletta e contenuti della presentazione finale

Autore: Alessio Bonina (BID) · Data: 5/12/2026, aggiornata il 7/12/2026 con le decisioni del 7/12 (pagina pubblica, livelli, grafica, uscite)

Questa scaletta dice cosa si racconta nella presentazione finale dell'11/12 e, per ogni parte, i fatti veri con il file da cui vengono. Il mockup finale (M9 - T17) e lo speech (M9 - T18) prendono da qui i contenuti. È un file interno: non va nel Word per il cliente.

**Durata: 15 minuti** (il 7/12 si è passati dai 20 proposti il 5/12 a 15; il SAL 2 era di 13 minuti, massimo 15: `docs/lavoro-svolto/M8/presentazione-sal.md`). La conferma di Firas va scritta nella pull request.

| Parte | Tempo |
|---|---|
| 1. Chi siamo | 1 min |
| 2. Cosa abbiamo fatto | 2 min |
| 3. Le tecnologie usate | 1 min |
| 4. Le decisioni | 2 min |
| 5. Gli errori e come li abbiamo risolti | 2 min |
| 6. Come funziona l'applicazione (demo) | 5 min |
| 7. Cosa non c'è e le proposte per il 2027 | 2 min |
| **Totale** | **15 min** |

**Relatori:** da decidere (Firas). La scaletta è per parti, non per persona.

## 1. Chi siamo

Sette persone, due squadre: BAD (applicazioni e gestione, quattro persone) e BID (dati, database e API, tre persone). Il ruolo di ognuno è quello del piano del 29/10.

| Persona | Squadra e ruolo | Cosa ha fatto |
|---|---|---|
| Andrea Asselle | BAD 1 · Power Apps | L'app «ARCADE Back-office» per vendere gli stand: listino, planimetria, preventivi, contratti, pagamenti, rinnovi, anomalie |
| Andrea Comin | BAD 2 · Integrazione | Il collegamento fra app, flussi e API (connettore), il caricamento dei dati commerciali, la riconciliazione dei numeri |
| Albert | BAD 3 · Power BI | Il report per la direzione, con le viste degli indicatori e il controllo dei calcoli |
| Babacar | BAD 4 · Power Automate | I flussi: approvazione sconti, scadenze e solleciti, campagna di rinnovo, allerta padiglione |
| Vincenzo | BID 1 · Dati | I caricamenti, le regole di qualità e la quarantena, l'API degli ingressi e delle presenze, il simulatore e la pagina di scansione |
| Alessio | BID 2 · Database e KPI | Lo schema PostgreSQL, le viste degli indicatori, gli accessi e la tutela dei dati, le API delle visite e delle anomalie |
| Firas | BID 3 · API e web | L'API, l'accesso, il cruscotto dello staff, il portale degli espositori, il repository |

Fonti: `docs/piano/2026-10-29-piano-task-ore-e-scadenze.md` (chi ha il ruolo) e `docs/task/README-STATO.md` (chi ha fatto cosa), `README.md` (sezione «Ruoli e responsabilità»: i ruoli indicano le responsabilità e non sono un'assegnazione nominale), riepiloghi `docs/lavoro-svolto/M2/riepilogo-M2.md` … `M8/riepilogo-M8.md` (cosa è stato fatto). Regole di lavoro: ogni task ha il suo ramo e la sua pull request (`AGENTS.md`).

## 2. Cosa abbiamo fatto

Le tre fasi della fiera, come in `README.md`:

- **Prima**: la vendita di uno stand dal preventivo al contratto, con approvazione degli sconti, firma, acconto e saldo, solleciti e rinnovo (`docs/lavoro-svolto/M4/riepilogo-M4.md`, `M5/riepilogo-M5.md`).
- **Durante**: ingressi ai varchi, presenze per padiglione con avviso al 90%, visite agli stand dal telefono (`docs/lavoro-svolto/M7/riepilogo-M7.md`).
- **Dopo**: portale dell'espositore, confronto fra le edizioni 2024 e 2025 e rinnovi in Power BI (`docs/lavoro-svolto/M6/riepilogo-M6.md`).

Le tre prove sul sistema pubblicato e i loro numeri (`docs/lavoro-svolto/M8/riepilogo-M8.md`):

| Prova | Quando | Valori | Fonte |
|---|---|---|---|
| Prima: preventivo, approvazione, firma, acconto, rinnovo, disdetta, con tre persone | 30/11 | Preventivo di controllo (stand `P1-A07`, sconto 10%): 34.116,00 € a listino, **30.704,40 €** di imponibile, senza approvazione; al 15% serve l'approvazione; errori `409` e `422` rifiutati | `docs/lavoro-svolto/M8/prova-prima.md` |
| Durante: simulatore sul 20/12/2025 a 5×, allerta, due telefoni | 1/12 | **19.243** presenze stimate alle 13:30 (P1 13.406, P2 3.893, P3 1.944), uguali ai dati veri; **7.544** entrate in un'ora; 3 avvisi, uno per padiglione | `docs/lavoro-svolto/M8/prova-durante.md` (valori per padiglione: `docs/task/M2/M2-T13-viste-kpi-seconda-parte.md`) |
| Dopo: portale, rinnovi, listino 2027, prelazione, inviti | 28/11–2/12 | Stand `P1-A12`: **1.005** visite (268, 412, 325). Rinnovi 2025: **70 su 88** (79,5%), 18 persi per **131.210 €**, 40 nuovi per **195.684 €**. Listino 2027 ricaricato e verificato (area P1 a 191,00 €/m²: imponibile 3.361,60 €, totale 4.101,15 €), poi ripristinato. Prelazione: `409` sullo stesso stand | `docs/lavoro-svolto/M8/prova-dopo.md` |
| Isolamento e minori | 29/11 e 2/12 | Ogni espositore vede solo il suo stand; il ruolo di analisi non legge i dati grezzi; lo staff riceve solo conteggi, senza nomi, e-mail o fasce d'età | `docs/lavoro-svolto/M8/prova-dopo.md` (§3) |

I numeri dalle viste (rilette il 2/12, `docs/lavoro-svolto/M8/riepilogo-M8.md`; confronto fra vista, report, cruscotto e portale in `docs/lavoro-svolto/M8/riconciliazione-numeri.md`):

| | 2024 | 2025 |
|---|---:|---:|
| Visitatori unici | 41.434 | 49.441 |
| Presenze (stima) | 45.670 | 54.619 |
| Saturazione | 66,1% | 70,8% |
| Ricavo per m² | 159 € | 171 € |

Costo per contatto 2025: **396,28 €** (1.684 contatti); per visita 18,90 € (`docs/lavoro-svolto/M8/riepilogo-M8.md`).

## 3. Le tecnologie usate

Dalla tabella «Tecnologie utilizzate» di `README.md`:

| Tecnologia | A cosa serve |
|---|---|
| PostgreSQL 18 | Conserva i dati e le viste SQL degli indicatori |
| Java 25 e Spring Boot 4.1.2, con JdbcClient e Maven Wrapper | L'API: centralizza le operazioni, i controlli e l'accesso ai dati |
| Microsoft Power Apps | L'app «ARCADE Back-office» per vendere gli stand |
| Connettore personalizzato e Power Automate | Collegano app e flussi all'API; i flussi mandano approvazioni, solleciti, inviti e allerte |
| Power BI | Il report per la direzione, che legge le viste e non ridefinisce nessun indicatore |
| Node.js | Gli adattatori che caricano i dati e il simulatore che rimanda una giornata del 2025 |
| Pagine web | Accesso, cruscotto dello staff, portale degli espositori, scansione dei biglietti, pagina Gestione (`docs/lavoro-svolto/M7/riepilogo-M7.md`) |
| Azure (regione Norway East) | Ospita API e database (`README.md`, «Pubblicazione e continuità dell'ambiente») |

Il contratto dell'API è scritto in OpenAPI 2.0 con 12 operazioni (`docs/lavoro-svolto/M3/riepilogo-M3.md`).

## 4. Le decisioni

| Decisione | Perché | Fonte |
|---|---|---|
| Un'API centralizzata e un solo database; Power Apps e flussi passano dal connettore («strada A») | Le regole e i controlli stanno in un posto solo e tutte le interfacce le condividono | `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md`, `README.md` |
| Congelare lo schema e il contratto dell'API alla versione 1 (6/11) | Le squadre lavorano in parallelo: chi vuole cambiare porta il motivo e una migrazione numerata | `docs/decisioni/2026-11-06-congelamento-schema-v1.md`, `2026-11-06-congelamento-contratto-api-v1.md` |
| Le presenze sono una stima con permanenza di 4 ore | Nei file dei varchi 2024 e 2025 non c'è nessun campo che distingua un'entrata da un'uscita. Il numero per padiglione si presenta come stima | `docs/decisioni/2026-11-08-presenze-permanenza-capienze.md` |
| Un preventivo rifiutato dal direttore si annulla, e se ne crea uno nuovo | Non serve un nuovo stato nel contratto dell'API e lo stand si libera nello stesso modo ovunque | `docs/decisioni/2026-11-10-preventivo-rifiutato-si-annulla.md` |
| Tre livelli di affollamento con una sola definizione (regolare, affollato dal 70%, soglia superata): la regola sta nella nuova API pubblica e nell'app, il cruscotto resta com'è (opzione B, 7/12) | Non tocca contratto, connettore, specifica e schema congelati il 6/11; il campo `livello` in `GET /api/presenze` è un'evoluzione dopo la consegna | `docs/decisioni/2026-12-07-livelli-di-affollamento.md` |
| La pagina pubblica usa la grafica «variante F», solo tema scuro; se il 9/12 non è pronta, la grafica del SAL 1 (7/12) | Il pubblico apre la pagina dal telefono alla fiera; la grafica c'era già ed è provata a 320, 360, 768 e 1280 px, con le regole di accessibilità WCAG 2.2 AA | `docs/decisioni/2026-12-07-grafica-della-pagina-pubblica.md`, `docs/lavoro-svolto/M9/prove-di-grafica.md` |
| Il tema F anche per le pagine interne, con un solo file nuovo `tema-f.css` e senza modificare `arcade.css` (7/12) | Una grafica sola da pagina pubblica ad area riservata; rischio basso; il cruscotto in tema chiaro aveva due stati sotto il contrasto 4,5:1 («regolare» 4,27, «affollato» 3,52) | `docs/decisioni/2026-12-07-tema-f-per-le-pagine-interne.md` |
| Il mockup finale della presentazione usa la grafica del sito (7/12) | Non si disegna due volte la stessa grafica e chi guarda vede quella del prodotto che gli si mostra | `docs/decisioni/2026-12-07-mockup-finale-con-la-grafica-del-sito.md` |
| «Venduto» vuol dire contratto firmato | Un preventivo non firmato non occupa lo stand e non deve far salire saturazione e ricavo | `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md` (scelta 1) |
| Il passaporto del visitatore non si realizza | Il cliente non l'ha approvato; resta il personale dello stand che scansiona il biglietto | `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md` |
| Funzioni congelate dal 27/11: si correggono errori e si finisce il già previsto | Il tempo restante serve a provare e a consegnare | `docs/decisioni/2026-11-26-congelamento-delle-funzioni.md` |
| Consegna il pacchetto l'11/12: dopo valuta Factory Studios | Il sistema non lo teniamo noi: dal 15/12 l'ambiente di sviluppo si sospende | `docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md` (§3), `README.md` |

## 5. Gli errori e come li abbiamo risolti

Tutti scritti nei documenti; nessuno è ricordato a memoria.

| # | Cosa è andato storto | Come ce ne siamo accorti | Come l'abbiamo risolto | Dove sta scritto |
|---|---|---|---|---|
| 1 | Le viste delle presenze e dei visitatori contavano anche le letture del simulatore: il 2025 passava da 54.619 a 75.932 presenze (+21.313) | Misura di Vincenzo, poi la revisione del 23/11 | Migrazione V019: le viste contano solo le letture reali | `docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md` (§1, riga 2); `db/migrazioni/V019__kpi_solo_letture_reali.sql` |
| 2 | Saturazione e ricavo per m² contavano ogni contratto non annullato, anche un preventivo non firmato | Controllo delle task aperte del 21/11, leggendo le viste contro l'API e l'app | Migrazione V018: «venduto» = contratto firmato | `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md` (scelta 1); `db/migrazioni/V018__kpi_solo_contratti_firmati.sql` |
| 3 | La richiesta di approvazione non partiva se il direttore aveva un indirizzo esterno; e il flusso finiva «Riuscito» anche senza richiesta | Prova «prima» del 30/11 (problemi P1 e P2) | Il direttore è un utente dell'organizzazione scritto nella pagina Gestione; il flusso ora finisce «non riuscito» con il motivo | `docs/lavoro-svolto/M8/prova-prima.md` (P1, P2, E5) |
| 4 | Il costo per visita era 18,43 € perché il file includeva una riga da 912 scansioni alle 08:00 del 19/12/2025: il test di un dispositivo | Analisi dei dati; poi il cliente ha chiesto di escluderla | La riga va in quarantena: il costo per visita è 18,90 € | `docs/decisioni/2026-11-04-definizioni-dei-kpi.md` (riga da 912 scansioni); `docs/task/M1/M1-T7-decisione-definizioni-dei-kpi.md` |
| 5 | Il costo per contatto contava le persone (1.666, 400,56 €) invece dei contatti, uno per indirizzo e per espositore | Risposta del cliente del 26/11 | La vista conta 1.684 contatti: 396,28 €; il caricatore mette in quarantena il secondo contatto dello stesso indirizzo | `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md` (§4) |
| 6 | In Power BI «Tre edizioni» mostrava 3 stand, 76 m² e 1,6% invece di 2, 28 e 0,6%: i contratti di prova facevano divergere i numeri | Prova «prima» e riconciliazione dei numeri (P9) | Andrea Asselle ha tolto i contratti di prova dal database e il report è stato aggiornato | `docs/lavoro-svolto/M8/prova-prima.md` (P9); `docs/lavoro-svolto/M9/pulizia-dopo-le-prove.md`; `docs/lavoro-svolto/M9/report-aggiornato.md` |
| 7 | Nell'app non c'era il pulsante «Chiedi approvazione», e in `main` il titolo di una schermata era ancora «TEST M3-T11» | Revisione del 23/11, leggendo il codice | Il pulsante è stato costruito da Andrea Asselle il 26/11 (M4 - T6); il titolo di prova è stato tolto con l'ultima esportazione della soluzione (M3 - T11) | `docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md` (§1, righe 3 e 4); `docs/lavoro-svolto/M4/chiedi-approvazione.md` |
| 8 | Una modifica all'app fatta dall'esterno non si salvava: «Salva» non si accendeva e la modifica del 28/11 sera si era persa | Prova «prima» del 29/11 (P4) | Trovato il motivo e rifatta la modifica | `docs/lavoro-svolto/M8/prova-prima.md` (P4) |

Un errore ancora aperto, da dire con onestà: i messaggi dei flussi partono dall'account Outlook di una persona del team e possono finire in Spam su Gmail. È capitato nella prova «prima» (P6) e di nuovo il 2/12 con un invito di rinnovo. Serve un account di servizio (`docs/lavoro-svolto/M8/prova-prima.md`, P6; `prova-dopo.md`, riga «Campagna rinnovo»).

Differenze da conoscere nei numeri: il costo per contatto era 400,56 € prima del 26/11 e oggi è 396,28 € (errore 5); le presenze 2025 rispetto al 2024 sono +19,6% (54.619 su 45.670), non +19,5% come scriveva l'analisi del 28/10 (`docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`, riga 7).

## 6. Come funziona l'applicazione (il filo della demo)

Il filo è «prima, durante, dopo». Il dettaglio di come avviarla e cosa aprire in ogni parte è in M9 - T19 (`docs/lavoro-svolto/M9/istruzioni-demo-finale.md`, da scrivere). Il percorso del SAL 2 è in `docs/lavoro-svolto/M8/copione-demo.md` e `presentazione-sal.md`.

- **Prima:** nell'app Back-office si prepara un preventivo su uno stand libero, si vede l'imponibile calcolato dall'API, uno sconto oltre il 10% chiede l'approvazione, si firma.
- **Durante:** il cruscotto dello staff sulla giornata simulata del 20/12/2025: presenze per padiglione, picco alle 13:30 e avviso sopra il 90%; una visita registrata dal telefono dello stand.
- **Dopo:** il portale dell'espositore con le visite del suo stand; in Power BI il confronto fra edizioni e i rinnovi; la campagna di rinnovo.

- **La pagina pubblica dell'affollamento e la schermata «Affollamento» dell'app** (M9 - T21…T28, decise il 7/12). Stato di `docs/task/README-STATO.md` al 7/12: fatte la definizione dei livelli (T21), l'API pubblica (T22), le prove di grafica (T23), la pagina (T24) e il tema F per le pagine interne (T28); aperte la pubblicazione online (T25), la schermata dell'app (T26) e le rifiniture (T27, T29). **Da riscrivere dopo M9 - T25, il 9/12, in uno dei due modi:** (a) se M9 - T25 è online, sono funzioni e si fanno vedere; (b) se non lo è, si dice «pronta, non ancora online» e non si mostra come funzione. In tutti e due i casi: fino al 18/12, senza accesso, la pagina dice «nessun dato» (la fiera è il 18–20/12 e non ci sono letture vere), e i livelli si vedono con lo staff e il simulatore (`docs/decisioni/2026-12-07-mockup-finale-con-la-grafica-del-sito.md`; `docs/task/M9/M9-T16-scaletta-e-contenuti-della-presentazione-finale.md`).

Nel cruscotto la giornata simulata va scelta a mano (`docs/lavoro-svolto/M8/prova-durante.md`, problema 3).

## 7. Cosa non c'è e le proposte per il 2027

**Non c'è:**

- Il passaporto del visitatore con QR per stand, gli sconti progressivi e la classifica: proposte non approvate dal cliente, non realizzate (`docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`; M4 - T7, M7 - T11, T12 e T13 in `docs/task/README-STATO.md`).
- La pagina pubblica con l'affollamento dei padiglioni: **non è più una proposta**. Dal 7/12 è una funzione (M9 - T21…T28) se M9 - T25 è online il 9/12; altrimenti «pronta, non ancora online». Senza accesso mostra solo i dati reali di oggi, quindi fino al 18/12 dice «nessun dato» (`docs/decisioni/2026-12-07-mockup-finale-con-la-grafica-del-sito.md`, che supera il §1 di `docs/decisioni/2026-12-03-presentazione-finale-e-ordine-di-m9.md`).
- Le uscite. Il 4/12 il cliente ha detto che il QR del biglietto è letto all'entrata e all'uscita: detto a voce, il cliente non ha risposto per iscritto su quali varchi, quali edizioni e in che forma arrivano i dati (`docs/lavoro-svolto/M9/esito-sal2.md`, domanda 4). Decisione di Firas del 7/12: il sistema non cambia finché non arrivano dati veri. Oggi ogni lettura valida conta come ingresso e la presenza è una stima con permanenza di 4 ore, non una misura. Con le uscite sarebbe una misura (opzione B di `docs/decisioni/2026-11-08-presenze-permanenza-capienze.md`): proposta per il 2027, non una funzione.

**Limiti noti** (`README.md`, «Limiti noti e aspetti da completare»; `docs/lavoro-svolto/M8/riepilogo-M8.md`):

- La permanenza di 4 ore non è misurata, e il padiglione è quello d'ingresso.
- I messaggi dei flussi partono dall'account di una persona: manca un account di servizio.
- La chiave condivisa del connettore è meno sicura di credenziali personali.
- Il blocco dopo 5 password sbagliate sta in memoria.
- La soglia del 90% vive in due posti: nel database (cruscotto, API, pagina pubblica e app) e nella variabile d'ambiente del flusso «Allerta soglia padiglione». Oggi sono uguali; se il cliente cambia la soglia dalla pagina Gestione, il flusso non la segue finché non si cambia anche la variabile (`docs/decisioni/2026-12-07-livelli-di-affollamento.md`, sezione 2).
- Il cliente non ha risposto per iscritto a codici dei biglietti 2026, date 2027 e listino 2027: restano i valori provvisori (una `T` e cifre; 17–19/12/2027 non confermate; 20 voci con i prezzi del 2026), che il cliente cambia dalla pagina Gestione (`docs/lavoro-svolto/M9/esito-sal2.md`).
- L'ambiente di sviluppo è sospeso dal 15/12; chi ospita API e database dopo l'11/12 lo decide Factory Studios.

**Proposte per il 2027:** passaporto e sconti, il campo `livello` nell'API delle presenze, uscite dei biglietti per misurare la presenza, account di servizio per i messaggi, credenziali personali al posto della chiave condivisa.

## Cosa ho fatto, come l'ho provato, cosa ho deciso, cosa resta aperto

- **Fatto.** Le sette parti, con la fonte di ogni fatto, otto errori con il punto dove sono scritti, e una durata proposta.
- **Provato.** Ho letto README, riepiloghi M2–M8, le decisioni citate, `prova-prima.md`, `prova-durante.md`, `prova-dopo.md`, `riconciliazione-numeri.md` e ho riportato ogni numero come è scritto nella prova da cui viene. Dove due documenti erano in disaccordo (costo per contatto 400,56 € e 396,28 €; presenze +19,5% e +19,6%) ho scritto il valore più recente e la differenza.
- **Deciso.** Ho proposto 20 minuti; il 7/12 la durata è diventata 15, con la demo sempre in 5 e il resto ridotto (1, 2, 1, 2, 2, 5, 2). Non ho scelto i relatori.
- **Aperto.** Firas conferma la durata e sceglie i relatori. Dopo M9 - T25 (9/12) vanno riscritte le parti 6 e 7 sulla pagina pubblica: «online» o «pronta, non ancora online». Se Firas decide di costruire le uscite, la parte 7 cambia. La parte sulle uscite segue `esito-sal2.md` (M9 - T14, scritta da Firas il 7/12, perché Albert non era stato interpellato): se Albert ha note diverse, si corregge. In questa scaletta non cito il numero dei test: se serve, la nota di M9 - T16 dice 401 il 7/12 e va riletto prima dell'11/12.
