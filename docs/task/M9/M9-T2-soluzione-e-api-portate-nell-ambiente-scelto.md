# M9 - T2 · Soluzione e API portate nell'ambiente scelto

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 6 |
| **Entro** | mercoledì 9/12 (sera). La rotazione di password e chiavi (passo 5) entro martedì 8/12, ore 12:00 |
| **Ramo** | `m9-t2-soluzione-e-api-portate-nell-ambiente-scelto` |
| **Dipende da** | M2 - T3, M3 - T9, M3 - T11, M9 - T1, M9 - T5, M9 - T8, M9 - T9, M9 - T12, M9 - T15, M9 - T25 e M9 - T26 (solo per l'ultima esportazione e il jar nuovo) |
| **Sblocca** | M9 - T6, M9 - T10, M9 - T13, M9 - T19, M9 - T20, M9 - T4 |

## Obiettivo

Preparare il pacchetto di consegna dell'11/12: ultima esportazione della soluzione, elenco di cosa c'è nel repository, istruzioni per rifare tutto da zero e controllo finale dei numeri sul sistema consegnato. Non si installa in un altro ambiente (decisione del 2/12): lo farà il cliente.

## Contesto

- **Nota dell'8/12 (`docs/decisioni/2026-12-07-ordine-di-m9-dall-8-al-10-12.md`): la task si fa in due tempi.** (1) **Martedì 8/12 entro le 12:00, il passo 5**: la rotazione di password e chiavi, perché M9 - T6, T19, T20 e T25 usano i valori nuovi; il cambio delle impostazioni su Azure solo col sì di Firas, e avvisi Andrea Asselle, Vincenzo, Babacar e chi aggiorna Power BI. (2) **Mercoledì 9/12 sera, il resto**: l'ultima esportazione si fa dopo che Andrea Asselle ha chiuso M9 - T26 (martedì sera) e dopo la pubblicazione di M9 - T25 (mercoledì entro le 11:00), così il pacchetto ha l'app finale e il jar nuovo; il preventivo di controllo di `P1-A07` si prova dopo la pulizia dei contratti di prova (`trasloco.md`, sezione 8), che si fa con Andrea Asselle e col sì di Firas: finché uno di loro occupa `P1-A07` il controllo da 30.704,40 € fallisce. La data di mercoledì sera la conferma Firas.
- **Nota del 3/12 (ordine di M9 e cose rimaste senza compito, `docs/decisioni/2026-12-03-presentazione-finale-e-ordine-di-m9.md`).** (1) La task viene dopo M9 - T5, T8, T9, T12 e T15 (la pagina d'ingresso dell'API, che va nel pacchetto) e prima di M9 - T6, T10, T13, T19 e T20. (2) Il cambio delle chiavi (passo 5) tocca anche i flussi «Scadenze e solleciti» e «Campagna di rinnovo»: avvisa **Babacar** insieme ad Andrea Asselle, Vincenzo e chi aggiorna Power BI. (3) Due note di M9 - T3 (scartata) servono ancora: l'utente del portale dell'espositore di `P1-A12` serve alle 1.005 visite e lo script dei dati demo non lo crea (come si è fatto il 27/11 è in `docs/lavoro-svolto/M8/dati-di-prova.md`): ha una sua password, da cambiare come quelle di `demo.*`; e la visita dalla pagina di scansione conta solo se quel biglietto ha un passaggio accettato di oggi (passo 5 di M8 - T7). Se il flusso dell'allerta non legge il simulatore, provalo con il giorno e la soglia di prova (`docs/lavoro-svolto/M5/allerta-soglia.md`). (4) Per le presenze alle 13:30 serve il simulatore acceso: Vincenzo lo accende dopo il messaggio di M9 - T12. (5) Chiedi ad Albert quanto credito di Azure for Students resta per il 18–20/12 e scrivilo in `trasloco.md`, con chi paga dopo la consegna. (6) Le regole del firewall di Azure aperte per il 3–4/12 (il tuo indirizzo, quelli dell'hotspot) si tolgono solo col sì di Firas: elencale in `trasloco.md`. (7) Se M9 - T10 cambia il codice dopo la tua consegna, ti scrive e rileggi `trasloco.md`. Le ore non cambiano: se non bastano, dillo a Firas.
- L'ambiente Developer non gestito è sospeso dal 15/12: il trasloco va fatto dopo la presentazione del 4/12 e prima della consegna dell'11/12, quindi prima del 15/12 (analisi §10.1).
- **Novità del 23/11 (decisione di Firas, `docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`).** La consegna del progetto è venerdì 11/12. Per questo la task passa dall'11/12 a martedì 8/12 (M9 - T3 a mercoledì 9/12, M9 - T4 a giovedì 10/12): il trasloco comincia dopo la demo, lunedì 7/12, e M9 - T3 e M9 - T4 stanno prima della consegna con un giorno di margine; la sospensione resta il 15/12.
- **Novità del 23/11 sera (Firas).** Dopo il 15/12 sarà Factory Studios a valutare come usare il sistema; noi lo consegniamo l'11/12 e basta. La task diventa il **pacchetto di consegna** e la sua installazione nell'ambiente pulito scelto in M9 - T1: (1) esporta la soluzione dal repository (`power-platform/ARCADE`, con `pac`); (2) l'API: pacchetto e sorgenti (`api/arcade/`), con l'elenco delle variabili da impostare (`ARCADE_CHIAVE_API`, `ARCADE_CHIAVE_VARCHI`, il database) senza i valori; (3) il database: migrazioni, adattatori e script dei dati demo; (4) le istruzioni, in italiano, per rifare tutto da zero, che il README finale (M8 - T9) richiama; (5) installa tutto nell'ambiente pulito **seguendo solo le istruzioni**: dove non bastano, le correggi. Titolo, file di risultato (`trasloco.md`), ore e data non cambiano. API e database stanno nell'abbonamento Azure for Students di Albert: chi li paga e li gestisce dopo la consegna lo decide Factory Studios, e le istruzioni lo dicono.
- Dopo l'import in un altro ambiente le connessioni vanno rifatte (decisioni §5). Il connector contiene l'indirizzo dell'API: va aggiornato se l'API cambia posto.
- La soluzione è già nel repository in formato scompattato (M3 - T11): si può ricomporre e importare.
- L'edizione 2026 è il 18–20/12 (confermata dal cliente il 5/11, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`): il sistema deve funzionare in quei giorni.
- **Novità del 6/11 per Andrea Comin, da M3 - T8 (Java 25).** L'API è in Java 25 (LTS) con Spring Boot 4.1.2 (`api/arcade/LEGGIMI.md`). Prima di portarla nell'ambiente scelto in M9 - T1, controlla che l'hosting offra Java 25; se no, si scende alla 21 cambiando `java.version` in `api/arcade/pom.xml` e l'immagine `eclipse-temurin:25-jdk` in `prova.sh` e `avvia.sh`, e si rifanno i test.
- **Novità del 26/11 per Andrea Comin (risposte del cliente, `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).** Nel pacchetto ci sono anche `V020` e `V021`, la pagina Gestione e il connector 1.3.0. L'ultima esportazione della soluzione deve contenere le modifiche dell'app e dei flussi di M8 - T6 e **tutti i flussi**: in Git c'è solo «Approvazione sconti», mancano solleciti, rinnovo e l'allerta di M5 - T4 (ancora in corso, può essere solo nell'ambiente). Le istruzioni dicono come si crea il **primo amministratore con la password** (`crea-utente.sh` lavora sul database di `db/`: scrivi il passo per il database dell'ambiente di consegna), che gli altri utenti si aggiungono dalla pagina Gestione e che **gli indirizzi veri dei destinatari li inserisce Factory Studios dopo la consegna**, dalla stessa pagina.
- **Scelta di M9 - T1 (26/11, `docs/decisioni/2026-11-23-dove-vive-la-soluzione-dopo-il-15-12.md`).** L'ambiente è una **sandbox ITS già esistente** (opzione B), a condizione che abbia capacità e licenze adeguate. Verificalo prima di lunedì 7/12 con chi la amministra (nei documenti non risulta chi è); se non c'è o non basta, dillo al team, che decide: non scegliere un altro ambiente da solo.
- **Novità del 28/11 per Andrea Comin (ricontrollo delle task, `docs/decisioni/2026-11-28-raccolta-m4.md`).** I quattro flussi di M5 ci sono tutti nell'ambiente (supera la frase del 26/11 che dava l'allerta «ancora in corso»): l'ultima esportazione li deve contenere, con la tabella Dataverse dello stato dell'allerta, e senza indirizzi email di persone (nota del 28/11 in M8 - T4). Si fa dopo che M8 - T6 è finita.
- **Novità del 28/11 notte per Andrea Comin (ricontrollo delle task, `docs/decisioni/2026-11-28-ricontrollo-delle-task.md`): cosa devono dire le istruzioni sui flussi.** (1) Al passo 6 «Allerta soglia padiglione» e «Scadenze e solleciti» **restano spenti**: si accendono solo per le prove e nei giorni della fiera. (2) Le chiamate dei flussi passano utenti di prova scritti dentro: nell'ambiente nuovo vanno creati (script dei dati demo) o cambiati. (3) «Scadenze e solleciti» e «Campagna di rinnovo» hanno l'interruttore `inProva`: acceso, i messaggi restano al team e la campagna invita solo i due espositori demo; le istruzioni dicono quando e chi lo spegne, dopo aver scritto gli indirizzi veri nella pagina Gestione.

- **Novità del 2/12 (Firas): ambito ridotto.** Consegniamo il progetto funzionante l'11/12; dopo, Factory Studios verifica come usarlo e se tenerlo. **Non si installa niente in un altro ambiente e non si cerca la sandbox ITS**: cadono i passi da 3 a 7 di prima e M9 - T3 (scartata). Restano: (1) l'ultima esportazione con la prova della modifica minima (procedura di M3 - T11) e data ed esito del connector 1.3.0 in `docs/lavoro-svolto/M3/connettore-prove.md`; (2) `trasloco.md`: cosa c'è nel repository (soluzione, API, database, adattatori), le variabili da impostare senza valori e i passi per rifare tutto da zero (le note del 26/11 e del 28/11 qui sopra dicono cosa devono contenere); (3) il controllo finale dei numeri sul sistema consegnato, con i valori di controllo di M9 - T3 e il preventivo di controllo; (4) il rimando del README a `trasloco.md`; (5) il cambio delle password e delle chiavi (nota del 2/12 sera qui sotto). L'esportazione (1) si fa dopo M9 - T5 (correzioni di Andrea Asselle all'app e al flusso). Titolo, file di risultato, ore e data non cambiano. **Dal 15/12 app e flussi dell'ambiente Developer non sono più raggiungibili:** `trasloco.md` lo dice.

- **Nota del 2/12 sera (Firas): cambio delle password e delle chiavi.** La password di `ruolo_analisi` è finita in una foto (M6 - T1, punto aperto 5) e quella di `arcade_admin` è di 8 caratteri (scelta del 18/11, `docs/decisioni/2026-11-18-database-azure-e-v007.md`). Prima di consegnare si cambiano, insieme alla chiave dell'API, alla chiave dei varchi e alle password degli utenti `demo.*`. **Dopo la demo del 4/12 e dopo M9 - T5**, perché il cambio tocca Power BI, il connector, i flussi e il simulatore. Avvisa Andrea Asselle (la chiave del connector è nell'app e nei flussi), Vincenzo (file delle variabili del simulatore) e chi aggiorna Power BI.

## Input

| Cosa | Dove |
|---|---|
| Decisione | `docs/decisioni/*dove-vive-la-soluzione-dopo-il-15-12.md` (M9 - T1) |
| Soluzione | `power-platform/ARCADE/` e `docs/lavoro-svolto/M3/procedura-soluzione-in-git.md` (M3 - T11) |
| API e database | `api/arcade/LEGGIMI.md`, `db/LEGGIMI.md` |
| Connector | `power-platform/connettore/` e `docs/lavoro-svolto/M3/connettore-prove.md` |

## Cosa produrre

- L'ultima esportazione della soluzione in `power-platform/ARCADE/`, con la prova della modifica minima.
- `docs/lavoro-svolto/M9/trasloco.md`: il pacchetto, le variabili senza valori, i passi per rifare tutto da zero, il controllo finale dei numeri e cosa succede dal 15/12.

## Passi

1. Crea il ramo `m9-t2-soluzione-e-api-portate-nell-ambiente-scelto` da `origin/main` e spingilo.
2. Dopo che Andrea Asselle ha finito M9 - T5, esporta la soluzione dall'ambiente attuale (salva e pubblica prima) e fai l'ultimo aggiornamento in `power-platform/ARCADE/`, con la prova della modifica minima di `docs/lavoro-svolto/M3/procedura-soluzione-in-git.md` (due esportazioni di fila: `git diff` vuoto; poi una riga cambiata: il diff mostra solo quella). Riscrivi la sezione 16 della procedura e scrivi data ed esito del connector 1.3.0 in `docs/lavoro-svolto/M3/connettore-prove.md`.
3. Elenca il pacchetto: cosa c'è nel repository (soluzione, API, database con le migrazioni, adattatori) e le variabili da impostare, senza i valori.
4. Scrivi i passi per rifare tutto da zero: primo amministratore con la password, indirizzi veri dei destinatari dalla pagina Gestione, flussi «Allerta» e «Scadenze» spenti, utenti `demo.*` usati dai flussi, connessioni da rifare, chi paga e gestisce Azure dopo la consegna.
5. Cambia le password e le chiavi: (a) `ruolo_analisi` e `arcade_admin` sul server del database; (b) `ARCADE_CHIAVE_API` e `ARCADE_CHIAVE_VARCHI` nelle impostazioni dell'API, poi nella connessione del connector e nel file delle variabili del simulatore (fuori dal repository); (c) la password degli utenti `demo.*` dalla pagina Gestione; (d) in Power BI «Modifica autorizzazioni» dell'origine dati, su ogni computer che si collega. I valori nuovi sono lunghi e casuali, si passano in privato e non stanno in nessun file. Poi controlla che app, flussi, simulatore e report funzionino ancora.
6. Controllo finale sul sistema consegnato: preventivo di controllo e valori di controllo di M9 - T3 (visitatori unici, presenze, `P1-A12`, costo per contatto, rinnovi, presenze alle 13:30) in Power BI, cruscotto e portale; scrivi atteso e ottenuto in `trasloco.md` e togli i contratti di prova.
7. Scrivi `docs/lavoro-svolto/M9/trasloco.md` e fai rimandare il README a quel file. Commit, push e pull request.

## Fatto quando

- L'ultima esportazione è in `power-platform/ARCADE/` e la prova della modifica minima è scritta (due esportazioni di fila senza differenze).
- `trasloco.md` elenca il pacchetto, le variabili da impostare (senza valori) e i passi per rifare tutto da zero.
- Nel sistema consegnato il preventivo di controllo dà imponibile 30.704,40 € e Power BI, cruscotto e portale mostrano i valori di controllo.
- Il documento dice che dal 15/12 app e flussi dell'ambiente Developer non sono raggiungibili e che dopo l'11/12 decide Factory Studios.
- Le password di `ruolo_analisi` e `arcade_admin` e le chiavi dell'API e dei varchi sono cambiate (nessun valore scritto) e app, flussi, simulatore e Power BI funzionano con i valori nuovi.
- L'utente del portale di `P1-A12` ha una password nuova e le 1.005 visite si rileggono.
- In `trasloco.md` ci sono le regole del firewall di Azure ancora aperte e il credito residuo di Azure for Students per il 18–20/12.
- Il file `docs/lavoro-svolto/M9/trasloco.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t2-soluzione-e-api-portate-nell-ambiente-scelto` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** apri l'app e crea il preventivo di controllo (`P1-A07`, arredo base, allaccio 6 kW, sconto 10%: imponibile 30.704,40 €); poi togli il contratto di prova.

## Cosa NON fare

- Non installare niente in un altro ambiente e non cercare la sandbox ITS: la verifica è del cliente dopo l'11/12.
- Non copiare tabelle a mano: i dati arrivano dagli adattatori.
- Non scrivere chiavi o password nei file o nel documento.
- Non aspettare l'ultimo giorno: la consegna è l'11/12 e la sospensione dal 15/12.

## Dati

Non porta dati: legge i numeri dalle viste e dai report. Nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t2-soluzione-e-api-portate-nell-ambiente-scelto`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il pacchetto di consegna dice come rifare tutto da zero e i numeri del sistema consegnato tornano`
- **Pull request:** titolo `M9 - T2 Soluzione e API portate nell'ambiente scelto`. Nel testo scrivi cosa c'è nel pacchetto e l'esito del controllo finale.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T2** …` e aggiungi in fondo alla riga `· fatto il 6/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
