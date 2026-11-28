# M9 - T2 · Soluzione e API portate nell'ambiente scelto

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 6 |
| **Entro** | martedì 8/12 |
| **Ramo** | `m9-t2-soluzione-e-api-portate-nell-ambiente-scelto` |
| **Dipende da** | M2 - T3, M3 - T9, M3 - T11, M9 - T1 |
| **Sblocca** | M9 - T3 |

## Obiettivo

Portare soluzione e API nell'ambiente scelto in M9 - T1: export e import della soluzione, connessioni rifatte, indirizzo del connector aggiornato, database e API online.

## Contesto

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

## Input

| Cosa | Dove |
|---|---|
| Decisione | `docs/decisioni/*dove-vive-la-soluzione-dopo-il-15-12.md` (M9 - T1) |
| Soluzione | `power-platform/ARCADE/` e `docs/lavoro-svolto/M3/procedura-soluzione-in-git.md` (M3 - T11) |
| API e database | `api/arcade/LEGGIMI.md`, `db/LEGGIMI.md` |
| Connector | `power-platform/connettore/` e `docs/lavoro-svolto/M3/connettore-prove.md` |

## Cosa produrre

- La soluzione importata nell'ambiente scelto, con connessioni rifatte e connector aggiornato.
- API e database online nel posto scelto.
- `docs/lavoro-svolto/M9/trasloco.md`: passi fatti, comandi, cosa è cambiato (indirizzi), cosa è stato rifatto a mano.

## Passi

1. Crea il ramo `m9-t2-soluzione-e-api-portate-nell-ambiente-scelto` da `origin/main` e spingilo.
2. Esporta la soluzione dall'ambiente attuale (salva e pubblica prima) e fai l'ultimo aggiornamento in `power-platform/ARCADE/`.
3. Prepara l'ambiente scelto e importa la soluzione.
4. Rifai le connessioni (connector, posta, approvazioni) con i nuovi utenti e chiavi.
5. Metti API e database nel posto scelto, applicando le migrazioni; porta i dati con gli adattatori (non copiando tabelle a mano) e aggiorna l'indirizzo nel connector.
6. Riattiva i flussi e controlla i proprietari (account di servizio).
7. Aggiorna il collegamento di Power BI e il file `.pbix`.
8. Scrivi `docs/lavoro-svolto/M9/trasloco.md`. Commit, push e pull request.

## Fatto quando

- La soluzione è nell'ambiente scelto e le connessioni funzionano.
- API e database rispondono dal nuovo indirizzo in HTTPS.
- Il connector punta al nuovo indirizzo e Power BI legge dal nuovo database.
- Il documento elenca ogni indirizzo cambiato e ogni cosa rifatta a mano.
- Il file `docs/lavoro-svolto/M9/trasloco.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t2-soluzione-e-api-portate-nell-ambiente-scelto` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** apri l'app nel nuovo ambiente e crea il preventivo di controllo (`P1-A07`, arredo base, allaccio 6 kW, sconto 10%: imponibile 30.704,40 €); la prova completa è in M9 - T3.

## Cosa NON fare

- Non spegnere l'ambiente vecchio prima che il nuovo funzioni.
- Non copiare tabelle a mano: i dati arrivano dagli adattatori.
- Non scrivere chiavi o password nei file o nel documento.
- Non aspettare l'ultimo giorno: la consegna è l'11/12 e la sospensione dal 15/12.

## Dati

Pulito. Porti nel nuovo database i dati del cliente passando dagli adattatori, non da copie. Anomalie: le stesse già trattate in M2

## Consegna

- **Ramo:** `m9-t2-soluzione-e-api-portate-nell-ambiente-scelto`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La soluzione, l'API e il database sono nel nuovo ambiente, pronti per l'edizione`
- **Pull request:** titolo `M9 - T2 Soluzione e API portate nell'ambiente scelto`. Nel testo scrivi i passi fatti, gli indirizzi cambiati e cosa hai rifatto a mano.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T2** …` e aggiungi in fondo alla riga `· fatto il 8/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
