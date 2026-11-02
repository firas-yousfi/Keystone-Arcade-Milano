# M3 - T1 · Decisione: hosting dell'API in HTTPS

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 2 |
| **Entro** | mercoledì 4/11 |
| **Ramo** | `m3-t1-decisione-hosting-dell-api-in-https` |
| **Dipende da** | M0 - T1, M1 - T5 |
| **Sblocca** | M2 - T6, M2 - T8, M2 - T9, M2 - T12, M3 - T6, M3 - T8, M6 - T1, M9 - T1 |

## Obiettivo

Scegliere dove ospitare l'API in HTTPS e dove vive il database di sviluppo condiviso. L'API deve essere raggiungibile da internet: il connector gira nel cloud Microsoft e i telefoni devono poterla usare. Firas decide e scrive la scelta. Nella stessa decisione sceglie il linguaggio degli adattatori (decisione del 2/11): serve prima del 10/11, quando comincia M2 - T6.

## Contesto

- Il custom connector gira nel cloud Microsoft: l'API deve avere un indirizzo HTTPS raggiungibile da internet (analisi §5.4). Il connector contiene l'indirizzo (host), quindi l'URL deve essere stabile.
- Anche la pagina di scansione e il portale usano l'API da telefoni e browser: serve un certificato valido.
- **Buco del piano da chiudere qui.** Nessuna task dice dove vive il database di sviluppo condiviso. Power BI (M6 - T1) e l'API vera (M3 - T8) lo devono raggiungere. Scrivi nella decisione anche questo, anche se la scelta può essere diversa.
- Il docente potrebbe avere indicazioni o strumenti (D5): la risposta arriva al SAL 1 (6/11), dopo questa scadenza. La scelta è provvisoria e si conferma dopo il SAL.
- Dove vive tutto dopo il 15/12 e per l'edizione del 18–20/12 lo decide M9 - T1.
- **Linguaggio degli adattatori** (decisione del 2/11): gli adattatori di biglietteria, tornelli, commerciale e visite (M2 - T6, T7, T8, T9, T12) e il simulatore (M7 - T5) sono scritti nello stesso linguaggio, scelto una volta sola. Opzioni: (A) Java, lo stack del BID, con una libreria per leggere l'xlsx; (B) SQL puro con `psql` sui CSV, con una conversione dell'xlsx in CSV; (C) Node.js, già usato nel repository (`scripts/raccolta/raccolta.mjs`). Pesa che gli adattatori del commerciale (M2 - T8 e T9) sono del BAD e che il database di sviluppo è nel posto scelto qui. Ogni libreria si installa solo dentro il progetto.
- I dati hanno nomi ed email (inventati, da trattare come dati personali): preferire un servizio in UE e non mettere dati veri in servizi senza controllo.

**Domande collegate** (testo intero, dall'analisi §11):

- **D5** (nell'elenco al docente del mockup: n. 5): «Hosting dell'API in HTTPS: ci sono indicazioni o strumenti messi a disposizione?»

## Input

| Cosa | Dove |
|---|---|
| Requisiti di raggiungibilità | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §5.4 «Hosting dell'API»; `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md` §5 e §9 (rischio 1) |
| Operazioni e chi le chiama | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Cosa serve a chi | Power Platform (connector, 12 operazioni), telefoni (pagina di scansione), browser (cruscotto e portale), Power BI (database) |

## Cosa produrre

- `docs/decisioni/<data>-hosting-dell-api-e-del-database.md`: opzioni con pro e contro, raccomandazione, riga «Scelta: …» per Firas, indirizzo scelto e cosa fare se cambia.
- `docs/decisioni/<data>-linguaggio-degli-adattatori.md`: le tre opzioni con pro, contro, ore e cosa serve, raccomandazione, riga «Scelta: …» per Firas, regola «un solo linguaggio per tutti gli adattatori e per il simulatore».
- `docs/lavoro-svolto/M3/decisione-hosting-dell-api-in-https.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m3-t1-decisione-hosting-dell-api-in-https` da `origin/main` e spingilo.
2. Elenca almeno tre opzioni realistiche: un servizio cloud che esegue la nostra applicazione, un server nostro con certificato, un tunnel HTTPS verso il computer di sviluppo. Per ognuna leggi la pagina ufficiale dei limiti e dei prezzi e scrivi la data della consultazione e il link.
3. Per ogni opzione rispondi: ha un URL HTTPS stabile? Regge fino al 20/12? Costa? Dove stanno i dati (UE)? Chi la gestisce? Serve installare qualcosa sul computer (in tal caso serve il sì di Firas)?
4. Fai lo stesso per il database di sviluppo condiviso: dove vive e come lo raggiungono Power BI e l'API.
5. Scrivi una raccomandazione netta.
6. Linguaggio degli adattatori: scrivi le tre opzioni (A, B, C) con pro, contro, ore e cosa serve (librerie, installazioni solo nel progetto) e la raccomandazione, in `docs/decisioni/<data>-linguaggio-degli-adattatori.md`.
7. Scrivi `docs/lavoro-svolto/M3/decisione-hosting-dell-api-in-https.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
8. Firas compila le righe «Scelta: ______» (hosting e linguaggio) con la data. Commit, push e pull request.

## Fatto quando

- Il documento ha almeno tre opzioni con fonti e date di consultazione, per l'API e per il database.
- C'è una raccomandazione e la riga «Scelta:» è compilata da Firas.
- È chiaro l'indirizzo HTTPS scelto per l'API finta (M3 - T6) e per quella vera.
- La decisione dice cosa si fa dopo la risposta del docente (D5).
- Il documento sul linguaggio degli adattatori ha tre opzioni, una raccomandazione e la riga «Scelta:» compilata da Firas prima del 10/11.
- Il file `docs/lavoro-svolto/M3/decisione-hosting-dell-api-in-https.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -n 'Scelta:' docs/decisioni/*hosting-dell-api-e-del-database.md   # la riga deve avere il testo
grep -n 'Scelta:' docs/decisioni/*linguaggio-degli-adattatori.md   # la riga deve avere il testo
```

## Cosa NON fare

- Non pubblicare niente prima della decisione.
- Non mettere dati personali in servizi non scelti.
- Non installare niente sul computer senza chiedere.
- Non scrivere prezzi a memoria: leggili dalla pagina ufficiale e scrivi la data.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m3-t1-decisione-hosting-dell-api-in-https`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `È scelto dove ospitare l'API in HTTPS e dove vive il database di sviluppo`
- **Pull request:** titolo `M3 - T1 Decisione: hosting dell'API in HTTPS`. Nel testo scrivi le opzioni, le fonti consultate (con data) e la scelta provvisoria in attesa del docente.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M3 - T1** …` e aggiungi in fondo alla riga `· fatto il 4/11` (la data vera).
