# M9 - T25 · Pubblicazione e prova online della pagina pubblica

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | mercoledì 9/12, ore 11:00 |
| **Ramo** | `m9-t25-pubblicazione-e-prova-online-della-pagina-pubblica` |
| **Dipende da** | M9 - T22, M9 - T24, M9 - T27, M9 - T28, M9 - T29 |
| **Sblocca** | M9 - T19, M9 - T20, M9 - T4 |

## Obiettivo

Portare online, su Azure, l'API con la chiamata pubblica dell'affollamento (M9 - T22) e la home pubblica (M9 - T24), e provare online che senza accesso si vedono solo i dati reali di oggi.

## Contesto

- Issue #312. Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.
- Le task del sito pubblico e dell'app (M9 - T21…T26) sono state decise con Firas il 7/12.
- **Chi pubblica.** Vincenzo non ha l'accesso ad Azure. Pubblica chi ce l'ha, Andrea Asselle, come per M9 - T15 (`docs/lavoro-svolto/M9/pagina-di-ingresso.md`, «Cosa ho deciso»); **lo conferma Firas**, insieme al momento: non durante una prova generale o una demo.
- **Il pacchetto** si costruisce da `main`, dopo l'unione di M9 - T22, M9 - T24, M9 - T27 e M9 - T29, con `bash prova.sh package` (da `api/arcade/`): tutti i test verdi e il jar in `target/arcade-0.0.1-SNAPSHOT.jar`, con `static/index.html`, `static/js/affollamento.js` e `regole-tornelli/03-regole.sql` dentro. Il jar pubblicato deve essere proprio quello: dimensione e SHA-256 del jar locale e di quello su Azure coincidono.
- **Il pacchetto di consegna di M9 - T2** (Andrea Comin) contiene il jar di prima: dopo questa pubblicazione va aggiornato con il jar nuovo.
- **Le istruzioni della demo finale** (M9 - T19, Alessio) devono sapere che `/` ora è la home pubblica con l'affollamento.
- **Quando.** Mercoledì 9/12 entro le 11:00, dopo l'unione di M9 - T27 e M9 - T29 (martedì 8/12 sera: se alle 9:00 di mercoledì non sono unite, scrivi a Firas), dopo la chiusura di M9 - T26 (Andrea Asselle, che pubblica, mercoledì mattina deve essere libera) e dopo la rotazione di password e chiavi (M9 - T2, passo 5): la password di `demo.staff` sarà quella nuova. Dopo le 12:00 di mercoledì Azure non si cambia più fino all'11/12: la prova generale (M9 - T20) e la presentazione si fanno sullo stato pubblicato qui. Se alle 11:00 non è online, lo dici a Firas: la prova generale passa a giovedì mattina.
- Le credenziali degli utenti demo (`demo.staff`) le ha il team: non si scrivono nel repository, nelle schermate o nello storico.

## Input

| Cosa | Dove |
|---|---|
| Come si costruisce il pacchetto e come si prova | `api/arcade/LEGGIMI.md` (`bash prova.sh`) |
| Come è andata l'ultima pubblicazione (modello dei controlli e dell'impronta) | `docs/lavoro-svolto/M9/pagina-di-ingresso.md` |
| Cosa deve fare la chiamata e la pagina | M9 - T22 (`docs/lavoro-svolto/M9/api-affollamento.md`), M9 - T24 (`docs/lavoro-svolto/M9/pagina-pubblica.md`) |
| Utenti demo | `docs/lavoro-svolto/M8/dati-di-prova.md` (solo il nome, le password no) |

## Cosa produrre

- Il jar costruito da `main` con `bash prova.sh package`, con il suo SHA-256.
- L'API pubblicata su Azure da Andrea Asselle, con il sì di Firas.
- `docs/lavoro-svolto/M9/pagina-pubblica-online.md` con: data e ora della pubblicazione, chi l'ha fatta, esito, numero dei test, dimensione e SHA-256 del jar locale e di quello pubblicato, e l'esito di ogni controllo online (sotto), senza credenziali né dati personali.
- I messaggi ad Alessio (M9 - T19) e ad Andrea Comin (M9 - T2): la pagina è online e il pacchetto di consegna va aggiornato con il jar nuovo (scrivi nello storico quando li hai mandati).

## Passi

1. Controlla che M9 - T22, M9 - T24, M9 - T27, M9 - T28 e M9 - T29 siano unite in `main`. Chiedi a Firas il sì e il momento della pubblicazione.
2. Crea il ramo `m9-t25-pubblicazione-e-prova-online-della-pagina-pubblica` da `origin/main` e spingilo.
3. Da `api/arcade/`: `bash prova.sh package`. Tutti i test devono essere verdi. Calcola lo SHA-256 del jar (`sha256sum target/arcade-0.0.1-SNAPSHOT.jar`) e controlla che dentro ci siano `static/index.html`, `static/js/affollamento.js` e `regole-tornelli/03-regole.sql` (`unzip -l`).
4. Passa il jar ad Andrea Asselle, che lo pubblica su Azure. Dopo la pubblicazione confrontate dimensione e SHA-256 del jar su Azure con quelli locali.
5. Fai i controlli online:
   - da una finestra privata, `/`: **solo reale di oggi**. Fino al 18/12 non ci sono letture vere (la fiera è il 18–20/12): la pagina dice «Oggi non ci sono ancora dati sull'affollamento» e `/api/affollamento` risponde `404`. È l'esito giusto; se invece compaiono dei livelli, controlla da dove vengono;
   - da una finestra privata, `/?origine=simulatore&giorno=2025-12-20` e `/api/affollamento?origine=simulatore&giorno=2025-12-20`: gli stessi risultati di sopra (i parametri si ignorano), senza avviso e senza numeri;
   - da una finestra privata, `/api/presenze`: ancora `401`;
   - entrato come `demo.staff`, `/?origine=simulatore&giorno=2025-12-20`: l'anteprima con il simulatore e l'avviso «Anteprima con dati simulati, non è la situazione reale»; il simulatore deve aver già girato sul database online (come per la demo: `docs/lavoro-svolto/M8/istruzioni-pc-demo.md`), altrimenti risponde `404`: se serve accenderlo, chiedi il sì a Firas; la risposta di `/api/affollamento` non ha nessun campo numerico (`presenti`, `capienza`, `percentuale`);
   - i quattro link dell'«Area riservata» portano ad accesso, Gestione, portale e cruscotto;
   - da un **telefono vero** (Android o iPhone), senza accesso, apri `/`: si legge senza zoom, non scorre di lato, il livello e l'ora dei dati si vedono, i link si toccano bene. Scrivi nello storico il telefono, il browser e l'esito.
6. Scrivi `docs/lavoro-svolto/M9/pagina-pubblica-online.md`. Avvisa Alessio e Andrea Comin. Commit, push e pull request.

## Fatto quando

- `bash prova.sh package` ha dato tutti i test verdi, e il numero è scritto nello storico.
- Il jar su Azure ha la stessa dimensione e lo stesso SHA-256 del jar locale, scritti nello storico.
- Online, senza accesso, la home e `/api/affollamento` ignorano i parametri dell'indirizzo e mostrano solo i dati reali di oggi (fino al 18/12: «nessun dato» e `404`), e `/api/presenze` risponde `401`.
- Online, con `demo.staff`, l'anteprima con il simulatore mostra i livelli e l'avviso, e la risposta non ha campi numerici.
- I quattro link portano alle pagine giuste.
- La pagina è stata aperta da un telefono vero senza accesso, e l'esito (telefono, browser, cosa si vede) è scritto nello storico.
- Alessio e Andrea Comin sono avvisati (scritto nello storico con la data).
- Il file `docs/lavoro-svolto/M9/pagina-pubblica-online.md` c'è e dice data, ora, impronta, esito dei controlli e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t25-pubblicazione-e-prova-online-della-pagina-pubblica` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova:** da `api/arcade/`, `bash prova.sh package` dà BUILD SUCCESS con 0 test falliti.

## Cosa NON fare

- Non pubblicare senza il sì di Firas, e non durante una prova generale o una demo.
- Non pubblicare un jar costruito da un ramo diverso da `main` o con test rossi.
- Non toccare il database di Azure, le impostazioni dell'App Service o le chiavi.
- Non scrivere nello storico password, chiavi, l'indirizzo di Azure o dati personali; nelle schermate niente email.

## Dati

Non lavora sui dati del cliente: legge, online, quello che mostrano la pagina e la chiamata. Nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t25-pubblicazione-e-prova-online-della-pagina-pubblica`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La pagina pubblica dell'affollamento è online, con i controlli fatti su Azure e l'impronta del pacchetto`
- **Pull request:** titolo `M9 - T25 Pubblicazione e prova online della pagina pubblica`. Nel testo scrivi chi ha pubblicato e quando, l'impronta e l'esito dei controlli online.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T25** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
