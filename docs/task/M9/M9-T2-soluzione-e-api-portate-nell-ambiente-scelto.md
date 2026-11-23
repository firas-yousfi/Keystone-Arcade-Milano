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
- Dopo l'import in un altro ambiente le connessioni vanno rifatte (decisioni §5). Il connector contiene l'indirizzo dell'API: va aggiornato se l'API cambia posto.
- La soluzione è già nel repository in formato scompattato (M3 - T11): si può ricomporre e importare.
- L'edizione 2026 è il 18–20/12 (da confermare, C3): il sistema deve funzionare in quei giorni.
- **Novità del 6/11 per Andrea Comin, da M3 - T8 (Java 25).** L'API è in Java 25 (LTS) con Spring Boot 4.1.2 (`api/arcade/LEGGIMI.md`). Prima di portarla nell'ambiente scelto in M9 - T1, controlla che l'hosting offra Java 25; se no, si scende alla 21 cambiando `java.version` in `api/arcade/pom.xml` e l'immagine `eclipse-temurin:25-jdk` in `prova.sh` e `avvia.sh`, e si rifanno i test.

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
