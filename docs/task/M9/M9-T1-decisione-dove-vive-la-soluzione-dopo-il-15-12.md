# M9 - T1 · Decisione: dove vive la soluzione dopo il 15/12

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin prepara; decide il team |
| **Squadra** | BAD |
| **Ore** | 2 |
| **Entro** | venerdì 13/11 |
| **Ramo** | `m9-t1-decisione-dove-vive-la-soluzione-dopo-il-15-12` |
| **Dipende da** | M1 - T10, M3 - T1, M3 - T3 |
| **Sblocca** | M8 - T9, M9 - T2, M9 - T4 |

## Da fare per prima (nota del 21/11)

**Per Andrea Comin.** Questa è la tua prima task aperta (scadenza 13/11). Oltre a questa, queste cose vengono prima del resto, perché le altre persone ci aspettano (decisioni di Firas del 21/11, `docs/decisioni/2026-11-21-controllo-delle-task-aperte.md` e `docs/decisioni/2026-11-21-contratto-1-2-0.md`):

**Correzione del 26/11 sera (controllo delle task, `docs/decisioni/2026-11-26-controllo-delle-task.md`).** **La scelta è fatta il 26/11 (opzione B, sandbox ITS) e la task è chiusa: da qui non resta niente da fare.** Ripubblicazione e connector (1.3.0, non più 1.2.0) sono in cima a M8 - T4; chiave dei varchi e pacchetto completo valgono per quella pubblicazione; M3 - T11 è chiusa e l'ultima esportazione è in M9 - T2.

- [x] **Lunedì 23/11: le due strade per la decisione di questa task** (nota «Novità del 21/11» sotto), con costi e licenze verificati sulla documentazione. Firas riunisce il team lunedì.
- **Superata** (la pubblicazione è in cima a M8 - T4): **Lunedì 23/11: ripubblica l'API vera con la 1.2.0, le anomalie e le visite** (procedura di Cloud Shell di `docs/lavoro-svolto/M3/connettore-prove.md`). L'API legge `X-Utente-Email` come prima, quindi ripubblicarla non rompe l'app e i flussi, che continuano a passare dal connector com'è. Riprova dal connector `elencoAnomalie` e `aggiornaAnomalia`.
- **Superata** (ora è la 1.3.0, in cima a M8 - T4): **Il connector 1.2.0 non lo aggiorni da solo.** Tolto il criterio «Set HTTP header», l'email diventa obbligatoria in ogni chiamata e senza di lei l'API risponde `401`: l'app di Andrea Asselle (tutte le schermate insieme) e il flusso di Babacar la passano subito dopo, ma il connector va aggiornato prima. Concorda con loro il giorno e l'ora, quando nessuno sta provando e non c'è una prova generale, e comunque prima del congelamento del 27/11 (M8 - T3). Poi: importa `api/specifica/arcade-openapi-2.0.json` con l'host dell'API vera e la chiave API, **togli il criterio** per `X-Utente-Email`, riesporta `power-platform/connettore/ARCADE-Milano.swagger.json` e riprova dal connector `chiSonoIo`, `elencoAnomalie` e `aggiornaAnomalia` con due email diverse (`commerciale@esempio.test` e `amministratore@esempio.test`, che ci sono già sul database di Azure): ruolo e `chiusore` ora cambiano con l'email. Per la demo le email sono quelle di M8 - T11 (`demo.commerciale@esempio.test` e `demo.approvatore@esempio.test`), che crea Alessio sul database di Azure (M8 - T8, entro il 23/11): finché non ci sono, con quelle l'API risponde `403` «Utente non riconosciuto».
- **Superata** (in cima a M8 - T4): **Mercoledì 25/11: ripubblica con le presenze e gli ingressi**, quando M7 - T4 di Vincenzo è unita, e riprova `leggiPresenze`.
- **Superata** (le pagine sono online; il resto è in cima a M8 - T4): **Venerdì 27/11: ripubblica con le pagine** (cruscotto, portale, pagina di scansione: la fotocamera del telefono vuole HTTPS).
- **Superata** (chiusa; l'ultima esportazione è in M9 - T2): **M3 - T11:** la prova della modifica minima e una nuova esportazione della soluzione dopo M4 - T2 e dopo il connector 1.2.0 (nota «Novità del 21/11» in quella task; `pac` è approvato da Firas). **Aggiornamento del 23/11:** la soluzione è in Git (PR 202 e 204) ma la task non è chiusa; aspetti la risposta di Andrea Asselle (nota del 23/11 in M3 - T11).
- **Spostato in M8 - T4 il 26/11 (non si fa da qui). Prima di ogni ripubblicazione (oggi e 25/11): la chiave dei varchi e il pacchetto completo** (revisione del 23/11, `docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`). `main` contiene M7 - T4 dal 23/11 alle 12:15 e richiede `ARCADE_CHIAVE_VARCHI` (`api/arcade/src/main/java/it/keystone/arcade/ProprietaArcade.java` riga 40, `api/arcade/LEGGIMI.md` riga 37): senza, l'API non parte, e non parte nemmeno se è uguale a `ARCADE_CHIAVE_API`. Impostala fra le impostazioni dell'App Service, diversa dalla chiave del connector e mai nel repository. Il pacchetto si costruisce dal repository intero: le regole dei tornelli (`caricamento/tornelli/sql/03-regole.sql`, `pom.xml` riga 87) devono stare dentro il jar; costruiscilo con gli stessi montaggi di `api/arcade/prova.sh` e, prima di caricarlo, controlla che `regole-tornelli/03-regole.sql` ci sia (`unzip -l target/arcade-0.0.1-SNAPSHOT.jar`): senza, Maven non dà errore e l'API non parte («Manca regole-tornelli/03-regole.sql»). Aggiorna la procedura in `docs/lavoro-svolto/M3/connettore-prove.md`.
- **Superata** (si fa provando il connector in M8 - T4): **Mer 25/11: la prova dei due utenti demo senza password** (circa 0,5 h, dopo la ripubblicazione). `demo.commerciale@esempio.test` e `demo.approvatore@esempio.test` sono sul database di Azure dal 23/11 ma non sono mai stati provati lì (`docs/lavoro-svolto/M8/dati-di-prova.md`, voce 5): non hanno password, entrano dal connector. Con la chiave e l'intestazione `X-Utente-Email`, `GET /api/io` deve dare il ruolo `commerciale` e `amministratore`, e `403` «Utente non riconosciuto» per un'email che non c'è. Scrivi l'esito in `connettore-prove.md`.
- [x] **Per il tuo documento di decisione, prima che il team scelga** (corretto il 26/11; il punto 3 con la cifra giusta del credito, circa 79 € il 16/11 e non 100 $; il punto 4 era sbagliato sui 13,00 €, che sulla pagina ci sono) (ramo `m9-t1-decisione-dove-vive-la-soluzione-dopo-il-15-12`): (1) l'opzione B ha le stesse licenze di A, quindi «nessun nuovo costo» vale solo per l'ambiente (sette utenti a 17,30 € = 121,10 € al mese); (2) scrivi chi è l'amministratore che conferma la sandbox; (3) Azure è l'abbonamento Student di Albert, 100 $ di credito: a circa 11,83 € al mese di B1 durano 8,5 mesi circa (`docs/decisioni/2026-11-05-abbonamento-azure-di-albert.md`, §4); (4) il prezzo di 17,30 € risulta sulla pagina Microsoft Irlanda; i 13,00 € di Power Automate Premium non risultano (solo 15 $) e Microsoft ha annunciato +2 $ al mese dal 1/1/2027: cita la pagina che hai letto.
- **Novità del 23/11 sera (Firas).** Dopo il 15/12 sarà Factory Studios a valutare come usare il sistema; il team lo consegna l'11/12 (la consegna del progetto) e basta. Per questo la decisione che prepari cambia: non si sceglie dove tenere il sistema dopo il 15/12, perché non lo teniamo noi, ma **cosa si consegna** e **in quale ambiente pulito si prova il pacchetto** (M9 - T2 e T3), per esempio la sandbox dell'istituto. Le opzioni e i costi del tuo documento restano utili per scegliere quell'ambiente; togli ciò che parla di tenere il sistema dopo la consegna. Titolo, ramo, ore e data della task non cambiano. La scelta è del team e serve prima del 7/12, quando comincia M9 - T2 (`docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`, sezione 3).

Dopo ogni ripubblicazione scrivi data ed esito in `docs/lavoro-svolto/M3/connettore-prove.md`.

## Obiettivo

Preparare per il team la scelta di dove vive la soluzione dopo il 15/12 e dove girano API e database per l'edizione del 18–20/12. Andrea Comin porta le opzioni, il team decide.

## Contesto

- Ambiente Developer (documentazione Microsoft, analisi §5.4): dal 15/11/2026 non si creano più ambienti non gestiti; dal 15/12/2026 quelli esistenti sono sospesi; dal 15/01/2027 eliminati. È per sviluppo e test, non per la produzione. La consegna del 4/12 viene prima della sospensione, l'edizione (18–20/12) dopo.
- Per questo la scelta va fatta **prima del 15/11**, mentre si può ancora creare un ambiente. Il 15/11 è una domenica: l'ultimo giorno utile è venerdì 13/11, che è la scadenza di questa task (il 31/10 era stata spostata al 20/11 per errore; correzione del 1/11 in `docs/decisioni/2026-11-01-correzioni-dopo-il-controllo-delle-task.md`).
- Il connettore PostgreSQL e il custom connector sono premium: in produzione servono licenze Power Apps o Power Automate; le cifre dei piani non sono verificate.
- Dopo il 15/12 serve un posto per: la soluzione (app, flussi, connector), l'API in HTTPS e il database, almeno fino al 20/12 e fino a quando il cliente vorrà usare il sistema.
- Il docente può dare indicazioni (D4): la risposta arriva al SAL 1 (6/11).
- **Novità del 21/11.** La finestra si è chiusa: dal 15/11/2026 non si creano più ambienti Developer non gestiti, quelli esistenti si sospendono il 15/12 (app, flussi e dati non sono più raggiungibili) e si cancellano dal 15/1/2027 (Microsoft Learn, «Important changes (deprecations) coming in Power Platform», https://learn.microsoft.com/en-us/power-platform/important-changes-coming, consultata il 21/11). Restano due strade: **A)** convertire `ARCADE-dev` in ambiente gestito, che tiene tutto com'è ma richiede licenze premium per chi lo usa; **B)** esportare la soluzione (`pac`, M3 - T11) e importarla in un altro ambiente (sandbox o altro), rifacendo le connessioni (M9 - T2). Il database e l'API su Azure non sono toccati. La task è scaduta il 13/11 e l'edizione (18–20/12) cade dopo la sospensione: porta al team le due strade con costi e licenze, verificati sulla documentazione e non a memoria, entro lunedì 23/11. La scelta è del team e si scrive in `docs/decisioni/`.

**Domande collegate** (testo intero, dall'analisi §11):

- **D4** (nell'elenco al docente del mockup: n. 4): «Dove deve vivere la soluzione dopo il 15/12 (tenant, ambiente gestito, licenze premium)?»

## Input

| Cosa | Dove |
|---|---|
| Scadenze e licenze | `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §5.4, §10.1, §12.2; `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md` §5 |
| Ambiente attuale | `docs/lavoro-svolto/M3/ambiente-developer.md` (M3 - T3) |
| Risposta del docente | `docs/decisioni/*esito-sal1.md` (M1 - T10): D4 |
| Hosting scelto per ora | `docs/decisioni/*hosting-dell-api-e-del-database.md` (M3 - T1) |

## Cosa produrre

- `docs/decisioni/<data>-dove-vive-la-soluzione-dopo-il-15-12.md`: opzioni con pro e contro (ambiente gestito con licenze, tenant del cliente, ambiente di un altro tipo, solo documentazione e export), costi e licenze da dichiarare, dove girano API e database fino al 20/12 e dopo, riga «Scelta: …» per il team.
- `docs/lavoro-svolto/M9/decisione-dove-vive-la-soluzione-dopo-il-15-12.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m9-t1-decisione-dove-vive-la-soluzione-dopo-il-15-12` da `origin/main` e spingilo.
2. Leggi la risposta del docente (D4) in `docs/decisioni/*esito-sal1.md`. Se manca, scrivi cosa serve e prepara le opzioni lo stesso.
3. Leggi la documentazione ufficiale di Microsoft sugli ambienti Developer e su quelli gestiti: cosa cambia, cosa serve (licenze, tenant), cosa succede alla soluzione dopo la sospensione. Scrivi link e data.
4. Scrivi le opzioni con pro, contro, costi (da pagine ufficiali, con data) e cosa serve fare prima del 15/12.
5. Scrivi dove girano API e database fino al 20/12 e dopo.
6. Scrivi `docs/lavoro-svolto/M9/decisione-dove-vive-la-soluzione-dopo-il-15-12.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Scrivi una raccomandazione netta. Il team compila «Scelta: ______» con la data. Commit, push e pull request.

## Fatto quando

- Il documento ha almeno tre opzioni con fonti e date di consultazione.
- Dice cosa si consegna l'11/12, in quale ambiente pulito si prova il pacchetto e dove girano API e database dopo il 15/12.
- La riga «Scelta:» è compilata dal team con la data, entro il 3/12.
- Il file `docs/lavoro-svolto/M9/decisione-dove-vive-la-soluzione-dopo-il-15-12.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t1-decisione-dove-vive-la-soluzione-dopo-il-15-12` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -n 'Scelta:' docs/decisioni/*dove-vive-la-soluzione-dopo-il-15-12.md   # la riga deve avere il testo
```

## Cosa NON fare

- Non scrivere cifre di licenza a memoria: leggile dalle pagine ufficiali con la data.
- Non creare nuovi ambienti prima della decisione.
- Non scegliere al posto del team.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t1-decisione-dove-vive-la-soluzione-dopo-il-15-12`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `È scelto dove vive la soluzione dopo il 15 dicembre e dove girano API e database`
- **Pull request:** titolo `M9 - T1 Decisione: dove vive la soluzione dopo il 15/12`. Nel testo scrivi le opzioni, le fonti consultate (con data) e cosa va fatto prima del 15/11.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T1** …` e aggiungi in fondo alla riga `· fatto il 13/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
