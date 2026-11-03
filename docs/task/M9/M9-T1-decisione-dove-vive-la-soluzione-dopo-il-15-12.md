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
| **Sblocca** | M8 - T9, M9 - T2 |

## Obiettivo

Preparare per il team la scelta di dove vive la soluzione dopo il 15/12 e dove girano API e database per l'edizione del 18–20/12. Andrea Comin porta le opzioni, il team decide.

## Contesto

- Ambiente Developer (documentazione Microsoft, analisi §5.4): dal 15/11/2026 non si creano più ambienti non gestiti; dal 15/12/2026 quelli esistenti sono sospesi; dal 15/01/2027 eliminati. È per sviluppo e test, non per la produzione. La consegna del 4/12 viene prima della sospensione, l'edizione (18–20/12) dopo.
- Per questo la scelta va fatta **prima del 15/11**, mentre si può ancora creare un ambiente. Il 15/11 è una domenica: l'ultimo giorno utile è venerdì 13/11, che è la scadenza di questa task (il 31/10 era stata spostata al 20/11 per errore; correzione del 1/11 in `docs/decisioni/2026-11-01-correzioni-dopo-il-controllo-delle-task.md`).
- Il connettore PostgreSQL e il custom connector sono premium: in produzione servono licenze Power Apps o Power Automate; le cifre dei piani non sono verificate.
- Dopo il 15/12 serve un posto per: la soluzione (app, flussi, connector), l'API in HTTPS e il database, almeno fino al 20/12 e fino a quando il cliente vorrà usare il sistema.
- Il docente può dare indicazioni (D4): la risposta arriva al SAL 1 (6/11).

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
4. Scrivi le opzioni con pro, contro, costi (da pagine ufficiali, con data) e cosa serve fare prima del 15/11.
5. Scrivi dove girano API e database fino al 20/12 e dopo.
6. Scrivi `docs/lavoro-svolto/M9/decisione-dove-vive-la-soluzione-dopo-il-15-12.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Scrivi una raccomandazione netta. Il team compila «Scelta: ______» con la data. Commit, push e pull request.

## Fatto quando

- Il documento ha almeno tre opzioni con fonti e date di consultazione.
- Dice cosa fare prima del 15/11 e dove girano API e database dopo il 15/12.
- La riga «Scelta:» è compilata dal team con la data, prima del 15/11.
- Il file `docs/lavoro-svolto/M9/decisione-dove-vive-la-soluzione-dopo-il-15-12.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -n 'Scelta:' docs/decisioni/*dove-vive-la-soluzione-dopo-il-15-12.md   # la riga deve avere il testo
```

## Cosa NON fare

- Non scrivere cifre di licenza a memoria: leggile dalle pagine ufficiali con la data.
- Non creare nuovi ambienti prima della decisione.
- Non aspettare il 15/11: dopo non se ne creano più.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t1-decisione-dove-vive-la-soluzione-dopo-il-15-12`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `È scelto dove vive la soluzione dopo il 15 dicembre e dove girano API e database`
- **Pull request:** titolo `M9 - T1 Decisione: dove vive la soluzione dopo il 15/12`. Nel testo scrivi le opzioni, le fonti consultate (con data) e cosa va fatto prima del 15/11.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T1** …` e aggiungi in fondo alla riga `· fatto il 13/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
