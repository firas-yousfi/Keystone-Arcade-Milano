# ARCADE Milano · Stato del progetto

Aggiornato al 7 dicembre 2026. Autore: Firas Yousfi, team Keystone.

Questo è l'elenco di tutte le task, ognuna con una breve descrizione di cosa fare. Ogni task ha il suo
file `docs/task/Mn/Mn-Tx-nome.md` con la descrizione completa: apri quello, non solo questa riga. Il
risultato di una task si mette in `docs/lavoro-svolto/Mn/`, che è lo storico di quello che è stato fatto.
La casella si spunta, con la data, nella pull request della task. I codici non si rinumerano.

**Prima di iniziare qualsiasi task leggi `AGENTS.md`.**

## Come si legge

- **Una task è un ramo e una pull request** (`m1-t3-entita-e-relazioni`). La successiva è la
  prima non spuntata che non ha già un ramo su `origin`. La pull request la apri e la unisci tu
  quando la task è finita, poi cancelli il ramo, su GitHub e in locale: è l'ultimo passo, e un ramo già unito che resta su `origin` fa sembrare la task ancora presa (regola 6 di `AGENTS.md`).
- **(BID)** o **(BAD)** dice quale squadra lavora alla task. Le ore sono al massimo circa 8 a task.
- **«Decide il team»**: chi prepara porta le opzioni, la scelta è del team e lì ci si ferma.
- **Proposta al cliente**: si costruisce solo se il cliente approva. Non conta nel carico.
- Il piano approvato il 29/10, con le ore e le scadenze originali, è in `docs/piano/`.

## Le persone

| Squadra | Persone |
|---|---|
| BID | Firas Yousfi (team lead), Vincenzo Angellotti, Alessio Bonina |
| BAD | Andrea Asselle (vice team lead), Albert Buche Spinu, Andrea Comin, Babacar Sy |

## Date

| Data | Cosa |
|---|---|
| Lun 2/11 | Il team parte da M1 |
| Ven 6/11 | SAL 1: analisi, processo, schema dati e contratto API (poi si congelano) |
| Ven 13/11 | Data prevista per il SAL 2 (ora è il 4/12): due edizioni caricate e un contratto 2026 venduto |
| Ven 20/11 e 27/11 | Stato scritto al cliente |
| Ven 27/11 | Congelamento delle funzioni: da qui solo correzioni |
| Ven 4/12 | SAL 2: presentazione con demo sulle tre fasi |
| Ven 11/12 | Consegna del progetto e presentazione finale (presentazione in HTML e demo) |
| Mar 15/12 | Gli ambienti Developer non gestiti vengono sospesi |

## M0 — Avvio

M0 la fa Firas, così il team parte da M1 lunedì 2/11: T1, T2 e T3 vanno chiuse entro domenica 1/11.

- [x] **M0 - T1** Repository, README e README-STATO · Firas (BID) · 3 h · entro 1/11 · fatto il 30/10
  - Cosa fare: Creare il repository privato su GitHub, fare il primo commit, invitare i colleghi e creare il project con una task per ogni riga di questa lista.
- [x] **M0 - T2** Dati originali intatti · Firas (BID) · 2 h · entro 1/11 · fatto il 30/10
  - Cosa fare: Mettere le impronte sha256 dei file del cliente e provare che nel repository sono identici agli originali ricevuti.
- [x] **M0 - T3** Regole di lavoro e pagina Git per il BAD · Firas (BID) · 3 h · entro 1/11 · fatto il 30/10
  - Cosa fare: Rileggere le regole di lavoro del team e scrivere una pagina di Git per chi del BAD non lo usa ogni giorno, provandola su un caso vero.
- [x] **M0 - T4** Script che unisce i `.md` in `.docx` · Firas (BID) · 3 h · entro 2/11 · fatto il 30/10
  - Cosa fare: Un comando che prende il lavoro svolto di una macrotask in `docs/lavoro-svolto/Mn/` e produce `docs/lavoro-svolto/Mn/README-Mn.docx`, il Word per il cliente, con copertina Keystone e indice.
- [x] **M0 - T5** Raccolta M0 · Firas (BID) · 1 h · entro 3/11 · fatto il 30/10
  - Cosa fare: Scrivere il riepilogo di M0 e produrre `docs/lavoro-svolto/M0/README-M0.docx`, il documento Word per il cliente.

## M1 — Analisi e processo (SAL 1 il 6/11)

- [x] **M1 - T1** Processo di vendita e regole del listino · Andrea Asselle (BAD) · 3 h · entro 3/11 · fatto il 1/11
  - Cosa fare: Descrivere in un documento come si vende uno stand (preventivo, contratto, acconto, saldo, rinnovo) con le regole di prezzo del listino 2026 scritte in modo che si possano programmare.
- [x] **M1 - T2** Schede dei sei KPI · Albert (BAD) · 6 h · entro 4/11 · fatto il 3/11
  - Cosa fare: Scrivere una scheda per ognuno dei sei indicatori della direzione: definizione, formula, grana, assunzioni ed esempio sui dati 2025.
- [x] **M1 - T3** Matrice ruolo × dato · Babacar (BAD) · 4 h · entro 4/11 · fatto il 3/11
  - Cosa fare: Scrivere chi vede e chi può fare cosa, per ruolo, su ogni tipo di dato.
- [x] **M1 - T4** Regole di qualità · Vincenzo (BID) · 4 h · entro 4/11 · fatto il 2/11
  - Cosa fare: Elencare in una tabella ogni anomalia osservata nei file del cliente, con la condizione per riconoscerla e cosa fa il sistema: correggere, applicare una regola o mandare la riga in quarantena.
- [x] **M1 - T5** Elenco delle operazioni API · Firas (BID) · 3 h · entro 4/11 · fatto il 2/11
  - Cosa fare: Scrivere l'elenco completo delle operazioni dell'API, con metodo, percorso, input, output, errori e ruolo che può chiamarle, e dire quali vanno nel custom connector.
- [x] **M1 - T6** Criteri di accettazione · Firas (BID) · 4 h · entro 5/11 · fatto il 2/11
  - Cosa fare: Scrivere cosa vuol dire «funziona» per prima, durante e dopo e per ogni operazione dell'API, in frasi che si possono provare.
- [x] **M1 - T7** Decisione: definizioni dei KPI da proporre · Albert (BAD) prepara, decide il team · 2 h · entro 5/11 · fatto il 4/11
  - Cosa fare: Preparare per il team la scelta fra le cinque letture di «visitatori» e fissare permanenza media e formule dei sei KPI.
- [x] **M1 - T8** Scheda del SAL 1 · Babacar (BAD) · 3 h · entro 5/11 · fatto il 3/11
  - Cosa fare: Preparare la scheda del SAL 1 di venerdì 6/11: la scaletta di 20 minuti, le domande al cliente e al docente stampabili con spazio per le risposte, gli scarti che dichiariamo e cosa si congela.
- [x] **M1 - T9** Mockup e stato aggiornati · Firas (BID) · 1 h · entro 5/11 · fatto il 6/11
  - Cosa fare: Aggiornare il mockup per il SAL 1 del 6/11: date, sezione sviluppo, numeri delle domande e valori decisi in M1 - T7.
- [x] **M1 - T10** Esito del SAL 1 · Babacar (BAD) · 2 h · entro 9/11 · fatto il 8/11
  - Cosa fare: Scrivere cosa hanno risposto cliente e docente al SAL 1, quali decisioni ne vengono e cosa cambia nel piano.
- [x] **M1 - T11** Raccolta M1 · Firas (BID) · 1 h · entro 9/11 · fatto il 8/11
  - Cosa fare: Scrivere il riepilogo di M1 e produrre `docs/lavoro-svolto/M1/README-M1.docx`, il documento Word per il cliente.

## M2 — Modello dati e caricamento

- [x] **M2 - T1** Diagramma ER e dizionario dati v0 · Alessio (BID) · 4 h · entro 4/11 · fatto il 2/11
  - Cosa fare: Disegnare il modello dati condiviso (edizioni 2024-26, stand, contratti, biglietti, ingressi, visite, utenti) con un diagramma ER e un dizionario dati: chiavi, tipi e cosa vuol dire ogni colonna.
- [x] **M2 - T2** Bozza tabelle commerciali · Andrea Asselle (BAD) · 3 h · entro 4/11 · fatto il 3/11
  - Cosa fare: Scrivere la bozza delle tabelle del processo di vendita: espositore, stand, voce di listino, contratto, righe di contratto, pagamenti e prelazione. Le sponsorizzazioni sono righe di contratto, senza tabella.
- [x] **M2 - T3** DDL dello schema v0 · Alessio (BID) · 5 h · entro 5/11 · fatto il 4/11
  - Cosa fare: Scrivere lo schema v0 in SQL, con migrazioni che si applicano da zero e danno sempre lo stesso risultato: dati grezzi, puliti, quarantena, commerciale, utenti e ruoli.
- [x] **M2 - T4** Congelamento schema v1 · Alessio (BID) · 1 h · entro 6/11 · fatto il 6/11
  - Cosa fare: Dopo il SAL 1 correggere lo schema con le osservazioni di cliente e docente e fissarne la versione v1.
- [x] **M2 - T5** Decisione: presenze, permanenza, capienze · Alessio (BID) prepara, decide il team · 2 h · entro 9/11 · fatto il 8/11
  - Cosa fare: Preparare per il team la scelta su come si calcolano le persone presenti nei padiglioni, con quale permanenza media e con quali capienze, secondo la risposta del cliente.
- [x] **M2 - T6** Adattatore biglietteria 2024-25 · Vincenzo (BID) · 7 h · entro 10/11 · fatto il 8/11
  - Cosa fare: Caricare la biglietteria 2024 e 2025 nel grezzo, applicare le regole di qualità e produrre pulito e quarantena, con script che si possono rilanciare e danno sempre lo stesso risultato.
- [x] **M2 - T7** Adattatore tornelli 2024-25 · Vincenzo (BID) · 7 h · entro 11/11 · fatto il 16/11
  - Cosa fare: Caricare i passaggi ai varchi del 2024 e del 2025 nel grezzo, unire i due formati, e produrre pulito e quarantena: rifiuti, doppie letture, rientri e codici assenti trattati con regole scritte.
- [x] **M2 - T8** Aggancio dei contratti 2024 · Albert (BAD) · 3 h · entro 9/11 · fatto il 9/11
  - Cosa fare: Collegare i 88 contratti 2024, che non hanno `id_espositore` né `partita_iva`, all'anagrafica degli espositori, con un metodo che si può rilanciare e un campione verificato.
- [x] **M2 - T9** Dati commerciali 2024-26 caricati · Andrea Comin (BAD) · 4 h · entro 10/11 · fatto il 18/11
  - Cosa fare: Caricare nel database i fogli commerciali dell'xlsx (anagrafica, planimetria, listino, contratti e righe) con le date convertite, l'aggancio dei contratti 2024 e le righe di pagamento anomale in quarantena.
- [x] **M2 - T10** Regole di qualità e quarantena · Alessio (BID) · 5 h · entro 12/11 · fatto il 16/11
  - Cosa fare: Completare e verificare le regole di qualità e la quarantena in modo che valgano per tutte le fonti: una tabella delle regole, una tabella della quarantena con riga e motivo, stati chiari per chi gestisce le anomalie.
- [x] **M2 - T11** Viste KPI, prima parte · Alessio (BID) · 8 h · entro 12/11 · fatto il 18/11
  - Cosa fare: Scrivere le viste SQL di quattro KPI (visitatori unici, presenze giornaliere, saturazione, ricavo per m²), una vista per KPI, con prove che confrontano i valori attesi.
- [x] **M2 - T12** Adattatore visite agli stand 2025 · Vincenzo (BID) · 3 h · entro 18/11 · fatto il 18/11
  - Cosa fare: Caricare le visite agli stand del 2025 nel grezzo e produrre pulito e quarantena: la riga con 912 scansioni alle 08:00 in quarantena, gli stand senza dati segnati «nessun dato» e mai zero.
- [x] **M2 - T13** Viste KPI, seconda parte · Alessio (BID) · 8 h · entro 20/11 · fatto il 20/11
  - Cosa fare: Scrivere le viste del picco e delle presenze stimate (con la permanenza regolabile) e del costo per contatto, con prove sui valori attesi.
- [x] **M2 - T14** Accesso per espositore e minori · Alessio (BID) · 4 h · entro 20/11 · fatto il 20/11
  - Cosa fare: Far sì che ogni espositore veda solo il suo stand e che i dati dei minori non escano: regole nel database, provate con due espositori.
- [x] **M2 - T15** Decisione: contatti 2025, caricarli o no · Vincenzo (BID) prepara, decide il team · 1 h · entro 10/11 · fatto il 16/11
  - Cosa fare: Preparare per il team la scelta su cosa fare del file dei contatti 2025: lasciarlo come storico o caricarlo nel database, e in che forma.
- [x] **M2 - T16** Rapporto di qualità dei dati · Vincenzo (BID) · 6 h · entro 20/11 · fatto il 18/11
  - Cosa fare: Produrre il rapporto «anomalie trovate e gestite»: per ogni fonte e regola, quante righe sono state lette, corrette, mandate in quarantena o escluse, prima e dopo la pulizia. Scrive anche la vista dei rinnovi (tornati, persi, nuovi).
- [x] **M2 - T17** Raccolta M2 · Firas (BID) · 1 h · entro 20/11 · fatto il 21/11
  - Cosa fare: Scrivere il riepilogo di M2 e produrre `docs/lavoro-svolto/M2/README-M2.docx`, il documento Word per il cliente.

## M3 — Integrazione

- [x] **M3 - T1** Decisione: hosting dell'API in HTTPS · Firas (BID) · 2 h · entro 4/11 · fatto il 2/11
  - Cosa fare: Scegliere dove ospitare l'API in HTTPS e dove vive il database di sviluppo condiviso. Sceglie anche il linguaggio degli adattatori.
- [x] **M3 - T2** Decisione: chi scrive l'OpenAPI 2.0 · Andrea Comin (BAD) prepara, decide il team · 1 h · entro 4/11 · fatto il 3/11
  - Cosa fare: Preparare per il team la scelta su come ottenere la specifica OpenAPI 2.0 per il connector: scritta a mano per le dodici operazioni oppure convertita da quella che genera springdoc.
- [x] **M3 - T3** Ambiente Developer · Andrea Comin (BAD) · 2 h · entro 4/11 · fatto il 3/11
  - Cosa fare: Creare (o verificare) l'ambiente Developer comune della Power Platform, con due amministratori e gli altri cinque come maker, e scrivere come si entra.
- [x] **M3 - T4** Specifica OpenAPI 2.0 (12 operazioni) · Andrea Comin (BAD) · 5 h · entro 5/11 · fatto il 4/11
  - Cosa fare: Scrivere la specifica OpenAPI 2.0 delle dodici operazioni che la Power Platform usa, sotto 1 MB e validata.
- [x] **M3 - T5** Congelamento contratto API v1 · Firas (BID) · 1 h · entro 6/11 · fatto il 6/11
  - Cosa fare: Dopo il SAL 1 fissare la versione 1 del contratto API: la specifica OpenAPI 2.0 con le correzioni del SAL e il numero di versione.
- [x] **M3 - T6** API finta in HTTPS · Vincenzo (BID) · 3 h · entro 6/11 · fatto il 16/11 (da Firas)
  - Cosa fare: Mettere online un'API finta che risponde con dati d'esempio generati dalla specifica, nell'indirizzo HTTPS scelto in M3 - T1, così il connector si può provare senza aspettare l'API vera.
- [x] **M3 - T7** Custom connector (12 operazioni) · Andrea Comin (BAD) · 5 h · entro 9/11 · fatto il 17/11
  - Cosa fare: Creare il custom connector con le dodici operazioni, collegato all'API finta, provando ogni operazione.
- [x] **M3 - T8** API commerciale, parte 1 · Firas (BID) · 5 h · entro 10/11 · fatto il 6/11
  - Cosa fare: Creare il progetto Spring Boot dell'API, collegarlo al database e scrivere le prime quattro operazioni: chi sono io, leggere il listino, elenco degli stand con il loro stato e anagrafica degli espositori.
- [x] **M3 - T9** API commerciale, parte 2 · Firas (BID) · 8 h · entro 11/11 · fatto il 10/11
  - Cosa fare: Scrivere le operazioni di vendita: creare un preventivo con le righe in una sola transazione, firmare il contratto, registrare acconto e saldo, leggere i contratti con le scadenze e registrare l'esito dell'approvazione di uno sconto.
- [x] **M3 - T10** Connector sull'API vera · Andrea Comin (BAD) · 3 h · entro 12/11 · fatto il 18/11
  - Cosa fare: Spostare il connector dall'API finta all'API vera e provare che crea un preventivo da capo a fondo.
- [x] **M3 - T11** Soluzione ARCADE in Git · Andrea Comin (BAD) · 3 h · entro 18/11 · fatto il 27/11 (esportata il 19/11 e il 23/11, PR 202 e 204; l'ultima esportazione, il titolo di «Anomalie», la schermata dei rinnovi e la prova della modifica minima si completano in M8 - T4)
  - Cosa fare: Portare la soluzione ARCADE dell'ambiente Developer nel repository, in formato scompattato, e scrivere la procedura da fare dopo ogni lavoro finito.
- [x] **M3 - T12** Raccolta M3 · Firas (BID) · 1 h · entro 18/11 · fatto il 21/11 (con M3 - T11 ancora aperta, motivata nel riepilogo)
  - Cosa fare: Scrivere il riepilogo di M3 e produrre `docs/lavoro-svolto/M3/README-M3.docx`, il documento Word per il cliente.

## M4 — Back-office Power Apps

- [x] **M4 - T1** App, ruoli, listino e planimetria · Andrea Asselle (BAD) · 4 h · entro 6/11 · fatto il 5/11
  - Cosa fare: Creare l'app canvas del back-office nell'ambiente Developer, con la struttura delle schermate, i pulsanti diversi per ruolo, la schermata del listino e quella della planimetria, con dati d'esempio pronti per essere sostituiti dal connector.
- [x] **M4 - T2** Preventivo · Andrea Asselle (BAD) · 6 h · entro 12/11 · fatto il 20/11
  - Cosa fare: Costruire nell'app la schermata del preventivo: stand dalla planimetria, maggiorazione, extra, sponsorizzazioni, sconto e totale in anteprima.
- [x] **M4 - T3** Contratto · Andrea Asselle (BAD) · 3 h · entro 12/11 · fatto il 21/11
  - Cosa fare: Costruire la schermata del contratto: firma con data e stato dello stand.
- [x] **M4 - T4** Acconti e saldi · Andrea Asselle (BAD) · 5 h · entro 20/11 · fatto il 22/11
  - Cosa fare: Costruire la schermata dei pagamenti: registra acconto e saldo, mostra le scadenze e i ritardi.
- [x] **M4 - T5** Prelazione e rinnovo · Andrea Asselle (BAD) · 5 h · entro 25/11 · fatto il 23/11
  - Cosa fare: Costruire la schermata del rinnovo: quali espositori possono rinnovare e lo stato della prelazione.
- [x] **M4 - T6** Coda anomalie · Andrea Asselle (BAD) · 5 h · entro 25/11 · fatto il 24/11
  - Cosa fare: Costruire la schermata con le righe in quarantena: l'ufficio le corregge o le esclude.
- [ ] **M4 - T7** Proposta P4: sconti per rinnovo e più stand · Andrea Asselle (BAD) · 4 h · entro 25/11 · **scartata il 27/11: non si fa** (il cliente non l'ha approvata il 5/11)
  - Cosa fare: Solo se il cliente approva (P4): aggiungere all'app lo sconto per rinnovo progressivo e per più stand, con un tetto del 20%.
- [x] **M4 - T8** Raccolta M4 · Firas (BID) · 1 h · entro 27/11 · fatto il 28/11
  - Cosa fare: Scrivere il riepilogo di M4 e produrre `docs/lavoro-svolto/M4/README-M4.docx`, il documento Word per il cliente.

## M5 — Flussi Power Automate

- [x] **M5 - T1** Approvazione sconti · Babacar (BAD) · 6 h · entro 13/11 · fatto il 27/11 · in Git c'è ancora il flusso del 23/11: quello corretto entra con l'esportazione della soluzione
  - Cosa fare: Costruire il flusso che fa approvare gli sconti: fino al 10% nessuna approvazione, dal 10% al 20% l'approvazione del direttore commerciale con commento, oltre il 20% non ammesso.
- [x] **M5 - T2** Scadenze e solleciti · Babacar (BAD) · 6 h · entro 20/11 · fatto il 28/11
  - Cosa fare: Costruire il flusso che manda un promemoria 7 giorni prima della scadenza di acconto e saldo, un sollecito il giorno dopo e, dopo altri 15 giorni, passa la pratica all'amministrazione, restando sotto le 750 esecuzioni al mese.
- [x] **M5 - T3** Campagna di rinnovo · Babacar (BAD) · 5 h · entro 27/11 · fatto il 28/11
  - Cosa fare: Costruire il flusso che invita gli espositori a rinnovare, per l'edizione e con la prelazione stabilite dalla risposta del cliente (C6).
- [x] **M5 - T4** Allerta soglia padiglione · Babacar (BAD) · 4 h · entro 27/11 · fatto il 28/11
  - Cosa fare: Costruire il flusso che legge le presenze nei padiglioni e avvisa quando superano la soglia, senza consumare il limite di esecuzioni.
- [x] **M5 - T5** Raccolta M5 · Firas (BID) · 1 h · entro 30/11 · fatto il 28/11
  - Cosa fare: Scrivere il riepilogo di M5 e produrre `docs/lavoro-svolto/M5/README-M5.docx`, il documento Word per il cliente.

## M6 — Power BI

- [x] **M6 - T1** Collegamento e primo modello · Albert (BAD) · 3 h · entro 12/11 · fatto il 18/11
  - Cosa fare: Collegare Power BI al database di sviluppo, leggendo solo le viste dello schema `kpi`, e costruire il primo modello con i valori dei KPI già giusti.
- [x] **M6 - T2** Report 2024-25 · Albert (BAD) · 8 h · entro 18/11 · fatto il 20/11
  - Cosa fare: Costruire il report per la direzione sulle edizioni 2024 e 2025: visitatori, presenze, saturazione, ricavo per m² e confronto fra le due edizioni.
- [x] **M6 - T3** Report picco e costo per contatto · Albert (BAD) · 6 h · entro 24/11 · fatto il 24/11
  - Cosa fare: Aggiungere al report il picco di presenza per padiglione e il costo per contatto e il costo per visita per stand, con «nessun dato» dove manca.
- [x] **M6 - T4** Report completo con il 2026 · Albert (BAD) · 6 h · entro 27/11 · fatto il 25/11
  - Cosa fare: Completare il report con il 2026: contratti 2026 venduti, le tre edizioni a confronto e i rinnovi.
- [x] **M6 - T5** Controllo con misura DAX · Albert (BAD) · 4 h · entro 2/12 · fatto il 27/11
  - Cosa fare: Facoltativo. Ricalcolare in Power BI con misure DAX visitatori, ricavo per m² e costo per contatto e controllare che coincidano con le viste SQL.
- [x] **M6 - T6** Raccolta M6 · Firas (BID) · 1 h · entro 3/12 · fatto il 27/11
  - Cosa fare: Scrivere il riepilogo di M6 e produrre `docs/lavoro-svolto/M6/README-M6.docx`, il documento Word per il cliente.

## M7 — Web

- [x] **M7 - T1** Decisione: autenticazione di staff ed espositori · Firas (BID) · 1 h · entro 6/11 · fatto il 3/11
  - Cosa fare: Scegliere come si autenticano lo staff e gli espositori sul web: login e ruoli in tabella, oppure una chiave condivisa più l'email.
- [x] **M7 - T2** Decisione: variante della pagina di scansione · Vincenzo (BID) prepara, decide il team · 1 h · entro 9/11 · fatto il 16/11
  - Cosa fare: Preparare per il team la scelta della variante della pagina di scansione: il visitatore scansiona il QR dello stand e si identifica con il codice del biglietto (passaporto), oppure il personale scansiona il biglietto.
- [x] **M7 - T3** API: login, ruoli, accessi · Firas (BID) · 4 h · entro 17/11 · fatto il 6/11
  - Cosa fare: Scrivere nell'API il login di staff ed espositori, i ruoli e il controllo degli accessi, compresa la chiave del connector.
- [x] **M7 - T4** API fiera: ingressi e presenze · Vincenzo (BID) · 6 h · entro 23/11 · fatto il 23/11
  - Cosa fare: Scrivere le operazioni della fiera: `POST /api/ingressi` (anche a blocchi) e `GET /api/presenze?giorno=` con la stima delle persone presenti.
- [x] **M7 - T5** Simulatore · Vincenzo (BID) · 9 h · entro 30/11 · fatto il 28/11
  - Cosa fare: Costruire un simulatore che rilegge gli ingressi 2025 e li invia all'API come se arrivassero in diretta, a velocità 1×, 2× e 5×, e rimanda anche le visite agli stand.
- [x] **M7 - T6** Cruscotto staff · Firas (BID) · 8 h · entro 26/11 · fatto il 25/11
  - Cosa fare: Costruire il cruscotto dello staff: presenze per padiglione, picco, soglie, su uno schermo unico che si legge da lontano.
- [x] **M7 - T7** API visite e dati del portale · Alessio (BID) · 5 h · entro 24/11 · fatto il 20/11
  - Cosa fare: Scrivere `POST /api/visite` (la visita a uno stand) e `GET /api/espositori/me/visite` (le visite del proprio stand per il portale).
- [x] **M7 - T8** API anomalie · Alessio (BID) · 4 h · entro 24/11 · fatto il 20/11
  - Cosa fare: Scrivere le due operazioni della coda delle anomalie: `GET /api/anomalie` e `PATCH /api/anomalie/{id}`.
- [x] **M7 - T9** Pagina di scansione · Vincenzo (BID) · 6 h · entro 25/11 · fatto il 26/11
  - Cosa fare: Costruire la pagina web da telefono che registra una visita allo stand, nella variante scelta in M7 - T2, con l'ora del server.
- [x] **M7 - T10** Portale espositori · Firas (BID) · 8 h · entro 25/11 · fatto il 25/11
  - Cosa fare: Costruire il portale degli espositori: login, visite per ora del proprio stand, riepilogo.
- [ ] **M7 - T11** Proposta passaporto: QR per stand e un timbro al giorno · Vincenzo (BID) · 4 h · entro 26/11 · **scartata il 27/11: non si fa** (il cliente non l'ha approvata il 5/11)
  - Cosa fare: Solo se il cliente approva il passaporto: ogni stand ha un QR con un codice che cambia ogni giorno, calcolato con l'ora del server, e il visitatore timbra lo stand con il codice del suo biglietto, un timbro per stand e per giorno.
- [ ] **M7 - T12** Proposta passaporto: sconto 2027 a scalini e classifica per classe · Alessio (BID) · 4 h · entro 26/11 · **scartata il 27/11: non si fa** (il cliente non l'ha approvata il 5/11)
  - Cosa fare: Solo se il cliente approva il passaporto: le soglie dello sconto sul biglietto 2027 e la classifica per classe di dimensione.
- [ ] **M7 - T13** Proposta passaporto: codici sconto 2027 · Alessio (BID) · 2 h · entro 26/11 · **scartata il 27/11: non si fa** (il cliente non l'ha approvata il 5/11)
  - Cosa fare: Solo se il cliente approva il passaporto: a fine giornata assegnare a ogni biglietto che ha raggiunto una soglia il suo codice sconto per il biglietto 2027, in un formato che la biglietteria del cliente accetta.
- [x] **M7 - T14** Raccolta M7 · Firas (BID) · 1 h · entro 30/11 · fatto il 29/11
  - Cosa fare: Scrivere il riepilogo di M7 e produrre `docs/lavoro-svolto/M7/README-M7.docx`, il documento Word per il cliente.

## M8 — Test e demo

- [x] **M8 - T1** Stato scritto del 20/11 · Babacar (BAD) · 1 h · entro 20/11 · fatto il 23/11
  - Cosa fare: Scrivere in quattro righe lo stato del progetto della settimana, da mandare al cliente venerdì 20/11.
- [x] **M8 - T2** Stato scritto del 27/11 · Firas (BID) · 1 h · entro 27/11 · fatto il 25/11
  - Cosa fare: Scrivere in quattro righe lo stato del progetto della settimana, da mandare al cliente venerdì 27/11.
- [x] **M8 - T3** Congelamento delle funzioni · Firas (BID) · 1 h · entro 27/11 · fatto il 26/11
  - Cosa fare: Congelare le funzioni venerdì 27/11: scrivere cosa c'è, cosa non c'è e cosa si può ancora fare.
- [x] **M8 - T4** Riconciliazione dei numeri · Andrea Comin (BAD) · 5 h · entro 30/11 · fatto il 2/12 (esportazione e relazione documentale del 29/11, riconciliazione SQL del 2/12 con le PR 269 e 270; la tabella del confronto con Power BI, cruscotto e portale passa a M9 - T12)
  - Cosa fare: Provare che gli stessi indicatori hanno lo stesso valore nella vista SQL, in Power BI, nel cruscotto e nel portale, e scrivere la tabella del confronto.
- [x] **M8 - T5** Prova di isolamento e minori · Babacar (BAD) · 4 h · entro 30/11 · fatto il 30/11
  - Cosa fare: Provare che gli espositori non vedono i dati dei concorrenti e che i dati dei minori non escono: tentativi di vedere quello che non si deve, che devono tutti fallire.
- [x] **M8 - T6** Prova «prima» · Andrea Asselle (BAD) · 4 h · entro 2/12 · fatto il 30/11
  - Cosa fare: Provare la fase «prima» da capo a fondo con più persone: preventivo, approvazione, contratto, acconto, sollecito e rinnovo.
- [x] **M8 - T7** Prova «durante» · Vincenzo (BID) · 4 h · entro 2/12 · fatto il 1/12
  - Cosa fare: Provare la fase «durante»: simulatore, cruscotto, allerta di soglia, visite agli stand e portale.
- [x] **M8 - T8** Prova «dopo» · Alessio (BID) · 3 h · entro 2/12 · fatto il 2/12
  - Cosa fare: Provare la fase «dopo»: riepilogo all'espositore, confronto fra edizioni e rinnovo.
- [x] **M8 - T9** README finale · Andrea Comin (BAD) · 4 h · entro 3/12 · fatto il 2/12 (README e `readme-finale.md` con la PR 269; il report aggiornato dopo la pulizia passa a M9 - T11, il paragrafo sulla sandbox e la lettura di una persona esterna a M9 - T13)
  - Cosa fare: Scrivere il README finale del repository: architettura, scelte, strada A, nota onesta sulle licenze e limiti noti.
- [x] **M8 - T10** Copione della demo · Babacar (BAD) · 4 h · entro 3/12 · fatto il 2/12
  - Cosa fare: Scrivere il copione della demo del 4/12: tre fasi in 15 minuti, chi parla, cosa si clicca, quali numeri compaiono, e un piano B senza rete.
- [x] **M8 - T11** Dati di prova per la demo · Alessio (BID) · 2 h · entro 30/11 · fatto il 20/11
  - Cosa fare: Preparare con uno script ripetibile gli utenti e i ruoli di prova (commerciale, approvatore, staff, due espositori; l'osservatore guarda il report Power BI e non ha un utente) e i dati d'esempio per le tre prove della demo.
- [x] **M8 - T12** Raccolta M8 · Firas (BID) · 1 h · entro 4/12 · fatto il 2/12 (con M8 - T4 e M8 - T9 chiuse e il loro resto in M9 - T11, T12 e T13, come scritto nel riepilogo)
  - Cosa fare: Scrivere il riepilogo di M8 e produrre `docs/lavoro-svolto/M8/README-M8.docx`, il documento Word per il cliente.
- [x] **M8 - T13** Presentazione e istruzioni per il SAL · Firas (BID) · 6 h · entro 3/12 · fatto il 3/12 (slide, speech e istruzioni nei tre file di `SAL 2/`)
  - Cosa fare: Preparare la presentazione del SAL del 4/12: al massimo 7 slide, lo speech e le istruzioni per avviare la demo, in 12–15 minuti in tutto.

## M9 — Dopo la consegna

- [x] **M9 - T1** Decisione: dove vive la soluzione dopo il 15/12 · Andrea Comin (BAD) prepara, decide il team · 2 h · entro 13/11 · fatto il 26/11
  - Cosa fare: Preparare per il team la scelta di cosa si consegna l'11/12 e in quale ambiente pulito si prova il pacchetto: dopo il 15/12 sarà Factory Studios a valutare come usare il sistema (nota del 23/11 nella task).
- [x] **M9 - T7** Prova «approva» e pulizia dei contratti di prova · Andrea Asselle (BAD) · 2 h · entro 3/12 · fatto il 3/12
  - Cosa fare: Dopo le prove del 3/12 provare l'approvazione con chi approverà alla demo e togliere i contratti di prova dal database: restano solo i dimostrativi e Power BI torna a 2 stand. A pulizia fatta scrive lei ad Andrea Comin (M9 - T11) e a Babacar (M9 - T9).
- [x] **M9 - T11** Report Power BI aggiornato dopo la pulizia · Andrea Comin (BAD) · 1 h · entro 3/12 · fatto il 3/12 (la sera)
  - Cosa fare: Dopo il messaggio di Andrea Asselle (database pulito), aggiornare il report Power BI e salvarlo sulla pagina del confronto 2024–2025, così la demo del 4/12 lo apre già aggiornato (resto di M8 - T9).
- [x] **M9 - T14** Esito del SAL 2 · Albert (BAD) · 1 h · entro 8/12 · ore 12:00 · fatto il 7/12 (scritta da Firas: il cliente non ha risposto)
  - Cosa fare: Scrivere cosa ha risposto il cliente il 4/12, in particolare alle due richieste della slide 7 (codici dei biglietti 2026, date e listino 2027), e scrivere a Vincenzo solo se la risposta cambia qualcosa. Scrivere anche cosa ha detto il cliente sulle uscite (il QR letto all'entrata e all'uscita) e avvisare Firas.
- [x] **M9 - T5** Correzioni all'app e al flusso dopo il SAL · Andrea Asselle (BAD) · 3 h · entro 5/12 · fatto il 5/12
  - Cosa fare: Dopo la demo, far mostrare all'app chi ha approvato, evitare la seconda richiesta di approvazione e scrivere giusto il messaggio dell'allerta; poi avvisare Andrea Comin per l'esportazione.
- [x] **M9 - T8** La selezione dello stand non si perde tornando dal rinnovo · Andrea Asselle (BAD) · 2 h · entro 5/12 · fatto il 5/12
  - Cosa fare: Riprodurre la selezione dello stand che torna vuota dopo la schermata di rinnovo e correggerla, oppure scriverla fra i limiti noti; poi avvisare Andrea Comin per l'esportazione.
- [x] **M9 - T9** Il secondo messaggio dei solleciti arriva in ritardo · Babacar (BAD) · 2 h · entro 5/12 · fatto il 7/12 (causa non trovata: limite noto)
  - Cosa fare: Dopo il SAL e il messaggio di Andrea Asselle, trovare perché in due prove su tre il secondo messaggio di «Scadenze e solleciti» è arrivato circa quindici minuti dopo il primo (P7 di `prova-prima.md`), oppure scrivere le misure e il limite noto.
- [x] **M9 - T12** Tabella del confronto dei numeri · Andrea Comin (BAD) · 3 h · entro 6/12 · fatto il 5/12
  - Cosa fare: Compilare la tabella del confronto fra vista SQL, Power BI, cruscotto e portale, con la causa di ogni differenza (resto di M8 - T4); il controllo finale di M9 - T2 riusa i suoi valori.
- [x] **M9 - T15** Pagina d'ingresso dell'API · Vincenzo (BID) · 1 h · entro 6/12 · fatto il 5/12
  - Cosa fare: Far mostrare all'indirizzo base dell'API una pagina con i link ad accedi, Gestione, portale e cruscotto al posto di «Risorsa non trovata»; ripubblicare l'API solo col sì di Firas.
- [x] **M9 - T16** Scaletta e contenuti della presentazione finale · Alessio (BID) · 3 h · entro 8/12 · ore 10:00, aggiornata alle decisioni del 7/12 · fatto il 7/12
  - Cosa fare: Scrivere cosa si racconta l'11/12 (chi siamo, cosa abbiamo fatto, tecnologie, decisioni, errori e come li abbiamo risolti, come funziona l'applicazione), con la fonte di ogni fatto e la durata da confermare.
- [x] **M9 - T2** Soluzione e API portate nell'ambiente scelto · Andrea Comin (BAD) · 6 h · entro 9/12 · sera: la rotazione di password e chiavi (passo 5) entro 8/12 ore 12:00; consegna documentale pubblicata il 6/12, verifiche residue in trasloco.md · fatto il 8/12, esportazione ripetuta il 14/12
  - Cosa fare: Preparare il pacchetto di consegna (soluzione esportata, API, database, istruzioni), cambiare le password e le chiavi e controllare i numeri sul sistema consegnato, senza installarlo in un altro ambiente (note del 2/12 nella task).
- [x] **M9 - T17** Mockup finale · Firas (BID) · 6 h · entro 8/12 · fatto il 7/12
  - Cosa fare: Fare il mockup interattivo della presentazione finale, come quelli dei SAL ma con la grafica della pagina pubblica (variante F), in una cartella «Presentazione finale/»: il team, cosa è stato fatto, tecnologie, decisioni ed errori, come funziona l'applicazione.
- [x] **M9 - T6** Controlli di isolamento e minori rimasti · Alessio (BID) · 2 h · entro 8/12 · fatto il 10/12
  - Cosa fare: Fare i quattro controlli che la prova «dopo» non ha fatto: sessione chiusa, contenuto delle risposte, portale da disconnesso e prelazione dall'app.
- [ ] **M9 - T10** Risposte del cliente sui codici 2026 e sull'edizione 2027 · Vincenzo (BID) · 2 h · entro 9/12 · **scartata il 7/12: non si fa** (il cliente non ha risposto: restano i codici `T` e cifre e le date provvisorie, `esito-sal2.md`)
  - Cosa fare: Adeguare la forma dei codici dei biglietti 2026 nella pagina di scansione e le date dell'edizione 2027 a quello che il cliente ha risposto al SAL del 4/12. Il listino 2027 e le uscite non sono di questa task.
- [x] **M9 - T13** README allineato alle scelte del 2/12 e letto da una persona esterna · Andrea Comin (BAD) · 2 h · entro 8/12 · fatto il 7/12 (README corretto per uscite, date e listino 2027; letto da Firas, che per sua decisione conta come lettura esterna)
  - Cosa fare: Il README non parla più della sandbox ITS e rimanda a `trasloco.md` (fatto con M9 - T2); restano: scrivere che date e listino 2027 sono provvisori e il limite delle uscite, e farlo leggere a una persona che non conosce il progetto (resto di M8 - T9).
- [x] **M9 - T21** Decisione: livelli di affollamento · Vincenzo (BID) prepara, decide il team · 1 h · entro 7/12 · fatto il 7/12
  - Cosa fare: Preparare per il team una sola definizione dei livelli regolare, affollato e soglia superata per pagina pubblica, app e cruscotto, con le opzioni (livello in `GET /api/presenze`, solo nella chiamata pubblica, 70% nel database) e la raccomandazione; poi decide il team.
- [x] **M9 - T18** Speech della presentazione finale · Vincenzo (BID) · 3 h · entro 8/12 · **decide Firas: i relatori (tre o quattro)** · fatto il 9/12
  - Cosa fare: Scrivere lo speech dell'11/12 per i relatori scelti da Firas, parte per parte, con i tempi misurati e le risposte alle domande probabili.
- [x] **M9 - T19** Istruzioni per avviare e far vedere la demo finale · Alessio (BID) · 3 h · entro 9/12 · fatto il 10/12 (le prove sul PC di Albert e la lettura delle istruzioni da parte sua sono previste l'11/12)
  - Cosa fare: Scrivere come si avvia la demo dell'11/12 e cosa si apre in ogni parte, con i dati controllati dopo il 4/12, le password nuove e il piano B.
- [x] **M9 - T20** Prova generale della presentazione finale · Firas (BID) · 3 h · entro 9/12 · fatto il 9/12 (il Word delle istruzioni si fa quando M9 - T19 è unita)
  - Cosa fare: Provare una volta la presentazione intera con i relatori e il cronometro, scrivere i tempi, provare il piano B e preparare i Word per i relatori.
- [x] **M9 - T22** API pubblica dell'affollamento · Vincenzo (BID) · 3 h · entro 8/12 · fatto il 7/12
  - Cosa fare: Aggiungere `GET /api/affollamento`, pubblica e senza numeri, con il livello di ogni padiglione: senza accesso solo i dati reali di oggi, con lo staff anche giorno e origine; fuori dal connector e dalla specifica.
- [x] **M9 - T23** Prove di grafica della pagina pubblica · Vincenzo (BID) · 3 h · entro 8/12 · fatto il 7/12
  - Cosa fare: Preparare in `mockup/sito/` le varianti statiche della pagina pubblica, disegnate prima per il telefono, con dati d'esempio nella forma di M9 - T22; il team ha scelto la variante F, confermata da Firas il 7/12 (`docs/decisioni/2026-12-07-grafica-della-pagina-pubblica.md`).
- [x] **M9 - T27** Rifinitura del frontend della pagina pubblica · Vincenzo (BID) · 3 h · entro 8/12 · fatto il 9/12
  - Cosa fare: Rifinire la home pubblica vera (`css/affollamento.css` e, se serve, `index.html` e `js/affollamento.js`) da 320 a 1440 px, senza testi tagliati né errori visivi e con le regole di accessibilità (WCAG 2.2 AA); solo l'aspetto. M9 - T24 era già unita (nota dell'8/12 nella task).
- [x] **M9 - T24** Pagina pubblica dell'affollamento · Vincenzo (BID) · 4 h · entro 9/12 · fatto il 7/12
  - Cosa fare: Far diventare `index.html` la home pubblica con la variante F rifinita in M9 - T27: la mappa dei tre padiglioni e il loro livello aggiornata ogni minuto, l'avviso dei dati simulati e l'area riservata con i quattro link; `arcade.css` non si tocca; piano B il 9/12: la grafica del SAL 1.
- [x] **M9 - T28** Tema F per le pagine interne · Vincenzo (BID) · 4 h · entro 8/12 · fatto il 7/12
  - Cosa fare: Dare alle cinque pagine interne (accesso, Gestione, portale, cruscotto, scansione) la grafica scura della variante F con un solo file, `css/tema-f.css`, caricato per ultimo e che ridefinisce le variabili di `arcade.css`; tutto funziona come prima, cambia solo l'aspetto; contrasto del testo almeno 4,5:1 misurato con uno script.
- [x] **M9 - T29** Rifinitura delle pagine interne · Alessio (BID) · 3 h · entro 8/12 · ore 20:00 (margine fino a mercoledì 9/12 ore 9:00) · fatto l'8/12
  - Cosa fare: Rifinire `css/tema-f.css` (e se serve i CSS delle pagine) perché le cinque pagine interne siano belle e leggibili da 320 a 1440 px, coerenti con la home pubblica; solo l'aspetto, nessuna funzione cambia; contrasto, focus e bersagli controllati.
- [x] **M9 - T30** Link all'app commerciale dalla Gestione · Vincenzo (BID) · 1 h · entro 9/12 · fatto il 9/12
  - Cosa fare: Nella testata della Gestione, accanto a «Esci», un pulsante a pillola che apre l'app commerciale con la planimetria 3D in una nuova scheda; poi ripubblicare l'API su Azure (eccezione al congelamento concessa da Firas il 9/12).
- [x] **M9 - T25** Pubblicazione e prova online della pagina pubblica · Vincenzo (BID) · 1 h · entro 9/12 · ore 11:00 · fatto il 9/12
  - Cosa fare: Costruire il pacchetto con tutti i test verdi, farlo pubblicare su Azure da chi ha l'accesso col sì di Firas, provare online (anche da un telefono vero) che senza accesso si vede solo il reale di oggi e avvisare Alessio e Andrea Comin.
- [x] **M9 - T26** Home e affollamento nell'app · Andrea Asselle (BAD) · 4 h · entro 8/12 · ore 20:00 · fatto l'8/12
  - Cosa fare: Nell'app, una Home con i pulsanti per ruolo e una schermata «Affollamento» con gli stessi livelli della pagina pubblica, aggiornata al massimo una volta al minuto; poi avvisare Andrea Comin per l'esportazione.
- [x] **M9 - T31** Rifinitura CSS del sito · Alessio (BID) · 3 h · entro 9/12 · in serata · **decide Firas: l'eccezione al congelamento di Azure per pubblicare** · fatto il 9/12.
  - Cosa fare: Rifinire solo con CSS la grafica e gli effetti della home pubblica e delle pagine interne (`css/comune.css`, `css/affollamento.css`, `css/tema-f.css`): scrollbar, ombre e bordi dei riquadri, effetti al passaggio del mouse, pulsanti, titoli, ingresso della home. Il movimento (animazioni e transizioni) solo nella home, in `affollamento.css`: nelle pagine interne i due test e le decisioni del 7/12 e dell'8/12 lo vietano. Nessuna funzione cambia, JavaScript e API non si toccano; contrasto, focus e `prefers-reduced-motion` restano rispettati; controllo da 320 a 1440 px. A task finita, il messaggio già pronto nella scheda va ad Andrea Asselle o ad Andrea Comin, che pubblicano su Azure solo col sì di Firas (M9 - T30 è già fatta).
- [x] **M9 - T32** Disegni di sfondo nel sito · Firas (BID) · 2 h · entro 10/12 · **decide Firas: l'eccezione al congelamento di Azure per pubblicare** (data il 10/12) · fatto il 10/12
  - Cosa fare: Mettere dietro le pagine del sito i disegni di personaggi, una coppia per schermata, senza cambiare nessuna funzione; poi pubblicare il pacchetto su Azure.
- [x] **M9 - T4** Raccolta M9 · Firas (BID) · 1 h · entro 10/12 · fatto il 10/12
  - Cosa fare: Scrivere il riepilogo di M9 e produrre `docs/lavoro-svolto/M9/README-M9.docx`, il documento Word per il cliente.
- [ ] **M9 - T3** Prova dopo il trasloco · Andrea Comin (BAD) · 3 h · entro 9/12 · **scartata il 2/12: non si fa** (nessun trasloco: il controllo dei numeri è in M9 - T2)
  - Cosa fare: Provare che app, flussi, connector, report e pagine web funzionano nell'installazione di M9 - T2, con gli stessi numeri di prima.
