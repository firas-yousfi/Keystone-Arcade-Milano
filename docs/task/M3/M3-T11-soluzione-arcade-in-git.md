# M3 - T11 · Soluzione ARCADE in Git

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 3 |
| **Entro** | mercoledì 18/11 |
| **Ramo** | `m3-t11-soluzione-arcade-in-git` |
| **Dipende da** | M3 - T3, M3 - T7 |
| **Sblocca** | M9 - T2 |

## Obiettivo

Portare la soluzione ARCADE dell'ambiente Developer nel repository, in formato scompattato, e scrivere la procedura da fare dopo ogni lavoro finito.

## Contesto

- L'ambiente Developer è la fonte vera; Git serve da storico e backup (decisioni §5). Lo zip della soluzione su GitHub non si può unire (è un blocco binario): si usa la cartella scompattata, che è testo e dà uno storico leggibile con `git log` e `git diff`.
- Sequenza prevista (decisioni §5, da verificare con `--help`): `git pull`; `pac solution export --name ARCADE --path ARCADE.zip --overwrite`; `pac solution unpack --zipfile ARCADE.zip --folder power-platform/ARCADE`; `git add power-platform`; `git commit`; `git push`. Lo zip resta sul computer e non si committa.
- Power Apps e flussi stanno in file diversi, quindi il merge di solito funziona; l'interno delle app canvas è difficile da unire a mano. Ogni export contiene tutta la soluzione com'è in quel momento. La regola «uno alla volta» vale solo per il momento del commit, due minuti.
- Prima di dire «ho finito» salva e pubblica quello che hai fatto nell'ambiente: l'export prende solo il salvato (da verificare con una prova sulle app canvas).
- `pac` richiede un'installazione sul computer (rischio R11 dell'analisi): serve il sì di Firas prima di installarlo. L'integrazione Git nativa di Power Platform non si usa (richiede Dataverse e ambienti gestiti).

- **Novità del 21/11 per Andrea Comin.** (1) Firas ha approvato `pac` tramite `dotnet-tools.json` (21/11): solo dentro il progetto, nessuna installazione globale. (2) Restano da fare la prova della modifica minima (la sezione 11 del documento è una ricetta: non c'è scritto l'esito di una modifica, di una riesportazione e di un `git diff` che mostra solo quella modifica) e una nuova esportazione dopo M4 - T2 e dopo l'aggiornamento del connector alla 1.2.0 (M3 - T10): quella del 19/11 (app delle 10:14) non ha la schermata Preventivo. (3) L'app sta in Git come `.msapp`, un file binario: `git diff` non dice cosa è cambiato. Secondo la documentazione di Power Platform i sorgenti `.pa.yaml` stanno nella cartella `Src` dell'`.msapp` (è un archivio zip) e sono gli unici file fatti per il controllo di versione; `pac solution unpack` ha l'opzione `--processCanvasApps` (in anteprima) per aprire anche le app, e `pac canvas download -d <cartella>` le scarica dall'ambiente. Provala e, se funziona, scrivi nel documento i comandi e l'esito. (4) Aggiungi al documento «Cosa resta aperto».
- **Novità del 23/11 per Andrea Comin (revisione del 23/11, `docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`).** La soluzione è in Git dal 23/11 (PR 202 e 204, con il flusso `Workflows/Approvazionesconti-…json`), ma la task non è chiusa. Aspetti la risposta di Andrea Asselle per fare l'ultima esportazione: finché non c'è, la casella resta vuota. Quando arriva, controlla in `power-platform/ARCADE/`: (1) `CanvasApps-sorgenti/Src/AnomalieScreen.pa.yaml` riga 43 dice ancora «Anomalie - TEST M3-T11» (anche dentro l'`.msapp`): in Studio il titolo è «Anomalie», quindi va riesportata l'app salvata e pubblicata; (2) `RinnoviScreen.pa.yaml` ha 4 controlli, quelli di M4 - T5 sono 39 (`varRinnovo`, `ScadenzaPrelazione` e le modifiche a `PreventiviScreen` e `PlanimetriaScreen` non ci sono); (3) la prova della modifica minima: due esportazioni di fila senza toccare niente (il `git diff` deve essere vuoto), poi la modifica di una riga, e il `git diff` mostra solo quella: l'esportazione del 23/11 viene dopo quattro giorni di lavoro sull'app (M4 - T2, T3, T4), quindi le differenze di `App.pa.yaml` e delle schermate sono lavoro vero e non rumore, ma la prova non lo dimostra; (4) riscrivi la sezione 16 («Cosa resta aperto») della procedura, che dice ancora di creare il commit e aprire la pull request. Poi riesporta dopo M4 - T6 (25/11) e dopo il connector 1.2.0, prima di M9 - T2.
- **Novità del 26/11 per Andrea Comin (risposte del cliente, `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).** La specifica è alla **1.3.0** (sempre 12 operazioni: stato `disdetto`, IVA e disdetta nel contratto, `destinatari` nel listino): aggiorna il connector con `api/specifica/arcade-openapi-2.0.json` prima dell'ultima esportazione. Quando Alessio ha applicato `V020` e `V021` su Azure, ripubblica l'API (c'è la pagina `gestione.html`) e controlla che `ARCADE_CAPIENZE_PROVVISORIE` non sia impostata a `true`: le capienze sono ufficiali. L'ultima esportazione deve contenere anche le modifiche dell'app e dei flussi di M8 - T6.

## Input

| Cosa | Dove |
|---|---|
| Procedura prevista | `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md` §5 «Ambiente comune e versionamento»; `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md` §5.1, §12.2 (R9, R11) |
| Ambiente e connector | `docs/lavoro-svolto/M3/ambiente-developer.md` (M3 - T3) e `power-platform/connettore/` (M3 - T7) |
| Regole di Git | `docs/lavoro-svolto/M0/git-per-il-bad.md` (M0 - T3) |

## Cosa produrre

- `power-platform/ARCADE/`: la soluzione scompattata.
- `docs/lavoro-svolto/M3/procedura-soluzione-in-git.md`: comandi esatti, cosa fare prima e dopo, cosa non committare, cosa fare se c'è un conflitto.
- Aggiunta a `.gitignore` dello zip (`ARCADE.zip`).

## Passi

1. Chiedi al team il permesso di installare `pac` (Power Platform CLI) e dove; senza il sì non si va avanti con la riga di comando. In alternativa scrivi nella procedura l'export dall'interfaccia, ma senza `unpack` non c'è un formato testuale: dillo al team.
2. Crea il ramo `m3-t11-soluzione-arcade-in-git` da `origin/main` e spingilo.
3. Controlla con `pac solution export --help` e `pac solution unpack --help` le opzioni esatte e scrivile nella procedura.
4. Esporta la soluzione e scompattala in `power-platform/ARCADE/`. Aggiungi `ARCADE.zip` a `.gitignore`.
5. Prova la sequenza completa due volte, la seconda dopo una piccola modifica nell'ambiente (per esempio rinomina una schermata): `git diff` deve mostrare solo quella modifica.
6. Scrivi `docs/lavoro-svolto/M3/procedura-soluzione-in-git.md` con la regola «salva e pubblica prima dell'export» e cosa fare in caso di conflitto (non risolvere a mano le app canvas: chiama il team).
7. Commit, push e pull request.

## Fatto quando

- `power-platform/ARCADE/` contiene la soluzione scompattata, con il connector.
- Dopo una modifica minima nell'ambiente, `git diff` mostra solo quella modifica.
- `ARCADE.zip` non è nel repository.
- La procedura ha i comandi esatti e la regola di salvare prima di esportare.
- Il file `docs/lavoro-svolto/M3/procedura-soluzione-in-git.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m3-t11-soluzione-arcade-in-git` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
git ls-files | grep -c 'ARCADE.zip'   # deve dire 0
git ls-files power-platform/ARCADE | wc -l   # più di 0
git diff --stat   # dopo la modifica minima: poche righe
```

## Cosa NON fare

- Non installare `pac` senza il sì di Firas.
- Non committare lo zip della soluzione.
- Non esportare con lavoro non salvato nell'ambiente.
- Non risolvere a mano i conflitti dentro le app canvas.
- Non mettere chiavi o connessioni nei file esportati.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m3-t11-soluzione-arcade-in-git`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La soluzione della Power Platform è nel repository in formato leggibile, con la procedura per aggiornarla`
- **Pull request:** titolo `M3 - T11 Soluzione ARCADE in Git`. Nel testo scrivi come hai provato la sequenza, cosa è finito nel repository e cosa hai escluso.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M3 - T11** …` e aggiungi in fondo alla riga `· fatto il 18/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
