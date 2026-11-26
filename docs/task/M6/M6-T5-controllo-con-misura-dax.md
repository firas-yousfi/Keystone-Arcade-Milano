# M6 - T5 · Controllo con misura DAX

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Albert Buche Spinu |
| **Squadra** | BAD |
| **Ore** | 4 |
| **Entro** | mercoledì 2/12 |
| **Ramo** | `m6-t5-controllo-con-misura-dax` |
| **Dipende da** | M2 - T11, M2 - T13, M6 - T2 |
| **Sblocca** | nessuna |

## Obiettivo

Facoltativo. Ricalcolare in Power BI con misure DAX visitatori, ricavo per m² e costo per contatto e controllare che coincidano con le viste SQL.

## Contesto

- Il ricalcolo con una misura DAX è un controllo facoltativo, solo per visitatori, ricavo per m² e costo per contatto (decisioni §2 n. 13): serve a mostrare che i numeri tornano fra viste e report (commessa p. 2).
- Se le viste espongono solo totali, il ricalcolo non è indipendente (si ricalcola un totale con sé stesso). Per un controllo vero servono righe di dettaglio: se non ci sono, scrivilo e chiedi ad Alessio una vista di dettaglio (migrazione nuova con il sì di Firas); altrimenti salta la task.
- La task è facoltativa: se il tempo non c'è, non si fa e si scrive nel riepilogo.
- Il file `.pbix` è un file binario che non si unisce: lo modifica solo Albert e lo consegna a ogni pull request, una alla volta.
- **Novità del 26/11 per Albert (risposte del cliente, `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).** Il costo per contatto della fiera conta **un indirizzo per espositore**, non una persona una volta sola: sul 2025 sono **1.684 contatti e 396,28 €** (erano 1.666 e 400,56 €; i valori per stand non cambiano). La misura DAX divide l'importo degli stand con dati per il numero dei contatti (le righe), non per le persone diverse. Anche se salti il controllo DAX, che resta facoltativo: dopo `V020` su Azure aggiorna i dati del report e controlla che mostri 396,28 € e che accanto alle presenze stimate ci sia scritto «stima» (domanda 12).
- **Correzione del 26/11 sera per Albert (controllo delle task, `docs/decisioni/2026-11-26-controllo-delle-task.md`).** Anche se salti il controllo DAX, entro il 2/12: (1) nella pagina «Costo per contatto», dopo «Aggiorna», la scheda «persone diverse» mostra 1.684, che sono **contatti** (uno per indirizzo e per espositore), e il testo dice ancora che il totale divide per le persone diverse (1.666): cambia etichetta e testo; (2) nascondi la pagina «Prova valori», che oggi è visibile; (3) in `docs/lavoro-svolto/M6/report-power-bi.md` la sezione «M6 - T4» ha perso la formattazione (titoli, tabelle, codice): rimettila, perché il Word di M6 - T6 nasce da lì.

## Input

| Cosa | Dove |
|---|---|
| Report | `power-bi/arcade-direzione.pbix` (M6 - T2, T3) |
| Viste | `docs/lavoro-svolto/M2/viste-kpi.md` (M2 - T11 e T13) |
| Valori | 41.434 e 49.441 visitatori unici; 159 € e 171 € di ricavo per m²; costo per contatto e costo per visita di M2 - T13 |

## Cosa produrre

- Le misure DAX di controllo nel file `.pbix`, in una pagina «Controllo».
- `docs/lavoro-svolto/M6/controllo-dax.md`: cosa hai ricalcolato, da quali dati, il confronto con le viste.

## Passi

1. Crea il ramo `m6-t5-controllo-con-misura-dax` da `origin/main` e spingilo.
2. Controlla che le viste abbiano righe di dettaglio sufficienti per un ricalcolo vero. Se no, scrivilo e chiedi la vista di dettaglio ad Alessio, oppure ferma la task.
3. Scrivi le misure DAX per i tre indicatori a partire dalle righe di dettaglio.
4. Metti nella pagina «Controllo» il valore della misura, il valore della vista e la differenza.
5. Rimetti il difetto: cambia un filtro nella misura e controlla che la differenza si veda.
6. Scrivi `docs/lavoro-svolto/M6/controllo-dax.md`. Commit, push e pull request.

## Fatto quando

- Per ognuno dei tre indicatori la differenza fra misura e vista è zero.
- Con un filtro cambiato nella misura, la differenza compare.
- Il documento dice da quali dati sono ricalcolati.
- Il file `docs/lavoro-svolto/M6/controllo-dax.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m6-t5-controllo-con-misura-dax` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** nella pagina «Controllo» le tre differenze sono zero; cambia un filtro e controlla che la differenza si veda.

## Cosa NON fare

- Non ricalcolare un totale con sé stesso e chiamarlo controllo.
- Non cambiare le viste da qui.
- Non fare la task se il tempo non c'è: è facoltativa.

## Dati

Pulito. Lavori sulle viste, che leggono il pulito

## Consegna

- **Ramo:** `m6-t5-controllo-con-misura-dax`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `I numeri di Power BI sono ricalcolati con una misura indipendente e coincidono con le viste SQL`
- **Pull request:** titolo `M6 - T5 Controllo con misura DAX`. Nel testo scrivi da quali righe hai ricalcolato e il confronto per indicatore.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M6 - T5** …` e aggiungi in fondo alla riga `· fatto il 2/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
