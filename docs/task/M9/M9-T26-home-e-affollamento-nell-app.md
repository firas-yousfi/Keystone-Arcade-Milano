# M9 - T26 · Home e affollamento nell'app

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Asselle |
| **Squadra** | BAD |
| **Ore** | 4 |
| **Entro** | martedì 8/12, ore 20:00 |
| **Ramo** | `m9-t26-home-e-affollamento-nell-app` |
| **Dipende da** | M9 - T21 |
| **Sblocca** | M9 - T19, M9 - T20, M9 - T2 (l'ultima esportazione), M9 - T4 |

## Obiettivo

Nell'app ARCADE back-office: una schermata Home con i pulsanti giusti per ogni ruolo, e una schermata «Affollamento» che mostra il livello di ogni padiglione con la stessa definizione della pagina pubblica e del cruscotto.

## Contesto

- Issue #313. Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.
- Le task del sito pubblico e dell'app (M9 - T21…T26) sono state decise con Firas il 7/12.
- **La Home c'è già** (`HomeScreen`, M4 - T1, `docs/lavoro-svolto/M4/app-backoffice.md`): testata con utente e ruolo, barra laterale con le voci per ruolo e il riepilogo degli stand. Questa task la riordina con i pulsanti per ruolo:
  - **vendite** (`commerciale` e `amministratore`): Preventivi, Contratti, Pagamenti, Rinnovi, Planimetria;
  - **amministrazione** (`amministratore`): Gestione e cruscotto dello staff con `Launch()` (le pagine web dell'API, che chiedono il loro accesso); Power BI con il riquadro di Power BI nella schermata oppure con `Launch()` (scrivi nello storico quale e perché).
- **L'affollamento** si legge con `leggiPresenze` del connector (`GET /api/presenze`), che oggi non restituisce il livello. Il livello si calcola come deciso in M9 - T21 (`docs/decisioni/2026-12-07-livelli-di-affollamento.md`): con l'opzione B, `soglia_superata` vero → soglia superata; altrimenti `percentuale` al 70% o più → affollato; altrimenti regolare; il padiglione senza capienza come scritto nella decisione. Il 70% è quello scritto nella decisione: mettilo in un posto solo nell'app (una variabile o una costante con un commento che rimanda alla decisione).
- **Chi può leggere le presenze.** `leggiPresenze` è permessa solo ad `amministratore` e `staff` (`api/arcade/LEGGIMI.md`, «Chi può chiamare cosa»): con il `commerciale` l'API risponde `403`. Il pulsante «Affollamento» si vede solo per i ruoli che la possono chiamare.
- **Livello mai solo con il colore:** colore più testo più forma (`● regolare`, `▲ affollato`, `! soglia superata`, come il cruscotto).
- **Sul telefono.** La schermata «Affollamento» deve leggersi anche dall'app Power Apps sul telefono. L'app è disegnata per 1366 × 768 (M4 - T1): se il suo layout non lo permette, scrivilo come **limite noto** nello storico, **senza rifare l'app**.
- **Aggiornamento:** con un controllo Timer, **al massimo una volta al minuto** (60 secondi o più), e solo mentre la schermata è aperta: ogni chiamata passa dal connector.
- **Esportazione.** La soluzione non la esporti tu: come in M9 - T5 e M9 - T8, salvi e pubblichi l'app nell'ambiente e avvisi Andrea Comin, che fa l'unica esportazione in Git (M9 - T2, come in M3 - T11: `docs/lavoro-svolto/M3/procedura-soluzione-in-git.md`) e aggiorna il pacchetto di consegna.
- **Quando (nota dell'8/12).** Ti basta M9 - T21 (già unita): comincia subito e chiudila entro martedì 8/12 sera. Mercoledì mattina pubblichi l'API (M9 - T25), Andrea Comin fa l'ultima esportazione (M9 - T2) e Alessio scrive le istruzioni della demo (M9 - T19): tutti e tre hanno bisogno dell'app finita. Gli indirizzi email non si scrivono nello storico, nemmeno finti.

## Input

| Cosa | Dove |
|---|---|
| Schermate e pulsanti per ruolo di oggi | `docs/lavoro-svolto/M4/app-backoffice.md` |
| Definizione dei livelli | `docs/decisioni/2026-12-07-livelli-di-affollamento.md` (M9 - T21) |
| Regola del cruscotto (costante `AFFOLLATO = 0.7`, `statoDi`) | `api/arcade/src/main/resources/static/js/cruscotto.js` |
| Operazione del connector e chi la può chiamare | `power-platform/connettore/ARCADE-Milano.swagger.json` (`leggiPresenze`), `api/arcade/LEGGIMI.md` |
| Procedura di esportazione in Git (la usa Andrea Comin, non tu) | `docs/lavoro-svolto/M3/procedura-soluzione-in-git.md` |
| Indirizzi delle pagine web | `api/arcade/LEGGIMI.md` (sezione sulle pagine): `gestione.html`, `cruscotto.html` |
| Git per il BAD | `docs/lavoro-svolto/M0/git-per-il-bad.md` |

## Cosa produrre

- Nell'app ARCADE back-office:
  - la `HomeScreen` con i pulsanti per ruolo descritti in «Contesto»;
  - una schermata «Affollamento» (`AffollamentoScreen`): per ogni padiglione nome e livello (colore, testo e forma), l'ora dei dati e, se l'origine è il simulatore, un avviso «Anteprima con dati simulati, non è la situazione reale»; un controllo Timer che aggiorna al massimo una volta al minuto; un messaggio chiaro se non ci sono dati per il giorno (`404`), mai zero.
- L'app salvata e pubblicata nell'ambiente, con la Home e `AffollamentoScreen`: l'esportazione in `power-platform/ARCADE/` la fa Andrea Comin, dopo il tuo avviso.
- `docs/lavoro-svolto/M9/home-e-affollamento-nell-app.md`: cosa hai fatto (pulsanti per ruolo, formula del livello, durata del timer, Power BI con riquadro o `Launch()`), come l'hai provato (con le schermate, senza email né dati personali), cosa hai deciso e cosa resta aperto; e quando hai avvisato Andrea Comin.

## Passi

1. Controlla che la scelta di M9 - T21 sia scritta in `docs/decisioni/2026-12-07-livelli-di-affollamento.md`. Se manca, fermati e chiedi al team.
2. Crea il ramo `m9-t26-home-e-affollamento-nell-app` da `origin/main` e spingilo.
3. Riordina la `HomeScreen` con i pulsanti per ruolo. Prova con il selettore «Ruolo di prova»: il commerciale non vede amministrazione né «Affollamento».
4. Costruisci `AffollamentoScreen` con `leggiPresenze`, la formula del livello e il Timer.
5. Prova (sotto), anche aprendo la schermata «Affollamento» dall'app Power Apps su un telefono; poi salva e pubblica l'app.
6. Scrivi `docs/lavoro-svolto/M9/home-e-affollamento-nell-app.md`, avvisa Andrea Comin. Commit, push e pull request.

## Fatto quando

- La Home mostra a ogni ruolo solo i suoi pulsanti; Gestione e cruscotto si aprono con `Launch()`; Power BI si apre (riquadro o `Launch()`).
- La schermata «Affollamento» mostra nome e livello di ogni padiglione, con testo e forma oltre al colore, e l'ora dei dati.
- Il Timer aggiorna al massimo una volta al minuto.
- La schermata «Affollamento» è stata aperta dall'app Power Apps su un telefono: si legge, oppure lo storico lo scrive come limite noto (con il perché), senza che l'app sia stata rifatta.
- **Alla stessa ora gli stessi livelli della pagina pubblica:** con il simulatore (`origine` `simulatore`, giorno `2025-12-20`) i livelli dell'app e quelli dell'anteprima della pagina pubblica (M9 - T24, entrato come staff) coincidono padiglione per padiglione. Se M9 - T24 non è ancora online, confronta con il cruscotto dello staff alla stessa ora, e scrivi nello storico con cosa hai confrontato. Se i livelli non coincidono, **fermati e dillo al team** (`AGENTS.md`: due calcoli che danno risultati diversi).
- L'app è salvata e pubblicata e Andrea Comin è avvisato (data nello storico): l'esportazione la fa lui.
- Il file `docs/lavoro-svolto/M9/home-e-affollamento-nell-app.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t26-home-e-affollamento-nell-app` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova:** nell'app pubblicata la schermata `AffollamentoScreen` si apre dal pulsante «Affollamento» con il ruolo `staff` o `amministratore`. Dopo l'esportazione di Andrea Comin, `git grep -n -i "AffollamentoScreen" -- power-platform/ARCADE` trova la schermata nuova (lo controlla lui).

## Cosa NON fare

- Non cambiare il connector, la specifica o l'API: il livello si calcola nell'app come dice M9 - T21.
- Non mettere il 70% in più posti nell'app.
- Non rifare il layout dell'app per il telefono: se la schermata non si legge, è un limite noto.
- Non far partire il Timer più di una volta al minuto, né quando la schermata è chiusa.
- Non togliere schermate o pulsanti che la demo usa (`docs/lavoro-svolto/M8/copione-demo.md`) senza dirlo al team.
- Non esportare la soluzione: la esporta Andrea Comin dopo il tuo avviso. Dopo l'avviso non toccare l'app senza dirglielo.

## Dati

Lavora sul **pulito** attraverso `leggiPresenze`, in sola lettura: nessuna anomalia nuova da gestire. Nelle schermate dello storico niente email né dati personali.

## Consegna

- **Ramo:** `m9-t26-home-e-affollamento-nell-app`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `L'app apre su una Home con i pulsanti del proprio ruolo e mostra l'affollamento dei padiglioni con gli stessi livelli della pagina pubblica`
- **Pull request:** titolo `M9 - T26 Home e affollamento nell'app`. Nel testo scrivi i pulsanti per ruolo, la formula del livello, il confronto con la pagina pubblica e quando hai avvisato Andrea Comin.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T26** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
