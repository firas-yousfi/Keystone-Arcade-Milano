# M7 - T5 · Simulatore

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 9 |
| **Entro** | lunedì 30/11 |
| **Ramo** | `m7-t5-simulatore` |
| **Dipende da** | M2 - T7, M7 - T4, M7 - T7 |
| **Sblocca** | M8 - T7 |

## Obiettivo

Costruire un simulatore che rilegge gli ingressi 2025 e li invia all'API come se arrivassero in diretta, a velocità 1×, 2× e 5×. Rimanda anche le visite agli stand del 2025.

## Contesto

- La demo del 4/12 precede l'edizione (18–20/12): serve un simulatore (analisi §1). Rilegge i dati veri del 2025 e li manda a `POST /api/ingressi`, così cruscotto, portale e Power BI mostrano numeri veri.
- Gli eventi del simulatore hanno `origine = simulatore`: si distinguono dai veri e si possono cancellare. I dati veri del 2025 sono già nel database (M2 - T7, `origine = reale`): il simulatore li rimanda con `origine = simulatore` e API e cruscotto leggono l'origine scelta, senza raddoppiare niente (decisione del 2/11).
- **Aggiornamento del 31/10 (`docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`).** Il simulatore rimanda anche le visite agli stand 2025 (`visite_stand_2025.csv`, conteggi orari): ogni conteggio diventa altrettante scansioni distribuite dentro l'ora, a `POST /api/visite` con `origine = simulatore` e senza codice del biglietto (i conteggi 2025 sono anonimi: il vincolo unico su biglietto, stand e giorno vale solo quando il codice c'è). Le visite si rileggono dal pulito: la riga da 912 scansioni è in quarantena e non si rimanda. Così la prova del «durante» (M8 - T7) mostra anche le visite. +2 ore rispetto al piano del 29/10 (ora 9).
- Si lancia da riga di comando, nello stesso linguaggio degli adattatori (deciso in M3 - T1). Qualunque libreria si installa solo dentro il progetto.
- Una giornata dura dalle 09:00 alle 18:00: a 1× sono 9 ore, a 5× circa 108 minuti. Per le prove serve poter partire da un'ora e fermarsi a un'altra.
- **Novità del 23/11 per Vincenzo (revisione, `docs/decisioni/2026-11-23-correzioni-dopo-la-revisione.md`).** (1) **Non lanciare il simulatore sul database di Azure prima di V019.** `kpi.presenze_giornaliere` e `kpi.visitatori_unici` non guardano `origine` (`V011`): con le letture simulate del 20/12/2025 il 2025 passa da 54.619 a 75.932 presenze (la tua misura in `docs/lavoro-svolto/M7/api-ingressi-e-presenze.md`) e non tornano Power BI, M8 - T4 e il confronto fra le viste. V019 la scrive Alessio entro mer 25/11 (nota in M8 - T8); fino ad allora il simulatore gira su un database locale. (2) Dopo V019 ripeti la tua prova «prima e dopo»: presenze 2025 54.619 e picco 7.544 invariati. Controlla anche in quale edizione finiscono le visite simulate (`RepositoryVisite.edizioneDi`: quella che comprende il giorno della chiamata, fuori dalla fiera la più vicina) e che il portale di `P1-A12` non le sommi alle 1.005 vere (M8 - T8). (3) `id_evento` con un prefisso proprio (per esempio `S-`) e, per azzerare la simulazione, anche le righe di `grezzo.ingressi_api` (`api-ingressi-e-presenze.md`, «Cosa resta aperto» 4). (4) **Entro mar 1/12: le letture in quarantena `Q-TOR-06`.** Un biglietto 2026 venduto in giornata non è ancora nel database (la biglietteria arriva a fine giornata): la lettura va in quarantena e non conta nelle presenze in diretta (`api-ingressi-e-presenze.md`, «Cosa resta aperto» 2). Porta al team le opzioni, per esempio rileggerle quando arriva il file oppure lasciarle fuori e dirlo: decide il team e la scelta si scrive in `docs/decisioni/` prima del 18/12 (circa 1 h, ASSUNZIONE dell'assistente AI). (5) Questa task finisce il 30/11, dopo il congelamento del 27/11: M8 - T3 la dichiara fra le cose ancora da fare.
- **Novità del 26/11 per Vincenzo (risposte del cliente, `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`).** **Supera il punto (4) della nota del 23/11: le opzioni sulle vendite del giorno non servono più.** Il cliente ha deciso, ed è già fatto nell'API: un passaggio **accettato** con un codice che non è ancora in biglietteria entra in `pulito.ingresso` e conta subito; uno **respinto** con codice sconosciuto resta in quarantena `Q-TOR-06`. A fine giornata il caricatore della biglietteria completa i Family e segnala le letture senza biglietto (`Q-ING-01`, `caricamento/biglietteria/sql/05-completa.sql`). Sul 2025 il simulatore non cambia numeri: i codici sconosciuti dei file sono tutti respinti. Su Azure lancialo solo dopo `V019`, `V020` e la nuova pubblicazione dell'API (in cima a M8 - T4): quella online adesso ha ancora la regola vecchia.
- **Correzione del 26/11 sera per Vincenzo (controllo delle task, `docs/decisioni/2026-11-26-controllo-delle-task.md`).** `POST /api/visite` non accetta un'ora: ogni visita del simulatore prende l'ora del server, finisce nel giorno di oggi e nell'edizione più vicina, la 2026. Per questo il «Fatto quando» sulle visite confronta quante sono, non quando (il portale di un espositore senza contratto 2026 non le mostra). Il comando di cancellazione toglie le visite del simulatore (`pulito.visita` e `grezzo.visite_api`) e **non** i conteggi di `pulito.visita_oraria` dei dati demo di M8 - T11, che hanno anche loro `origine = simulatore`.
- **Correzione del 28/11 per Vincenzo (ricontrollo delle task, `docs/decisioni/2026-11-28-ricontrollo-delle-task.md`).** Il comando di prova qui sotto non diceva `origine`: senza, l'API legge solo le letture **vere** e dà il picco del 2025 anche se il simulatore non ha mandato niente. Si chiede con `&origine=simulatore` e si guardano `picco` (circa 19.200 alle 13:30 dopo il giorno intero) e `picco_persone_ora` (7.544).

## Input

| Cosa | Dove |
|---|---|
| Dati da rileggere | `pulito.ingresso` 2025 (M2 - T7) o i tornelli 2025 in `dati/originali/tornelli_2025.csv` |
| API | `POST /api/ingressi` (M7 - T4) |
| Ora e giorni | 19, 20 e 21 dicembre 2025, ora italiana |

## Cosa produrre

- `caricamento/simulatore/`: lo strumento da riga di comando e `LEGGIMI.md`.
- `docs/lavoro-svolto/M7/simulatore.md`: opzioni (giorno, velocità, da e a che ora, azzeramento), esempi, come si cancellano gli eventi simulati.

## Passi

1. Crea il ramo `m7-t5-simulatore` da `origin/main` e spingilo.
2. Opzioni: giorno (19, 20, 21/12/2025), velocità (1, 2, 5), ora di partenza e ora di arrivo, indirizzo e chiave dell'API (dall'ambiente).
3. Invia le letture in ordine di tempo, scalate sulla velocità, a blocchi (non una chiamata per lettura) con `origine = simulatore` e un identificatore stabile per evento, così un rilancio non conta due volte. Dopo gli ingressi manda le visite agli stand del 2025, distribuite dentro l'ora, a `POST /api/visite` con `origine = simulatore`, senza codice del biglietto e dal pulito (la riga da 912 non si rimanda).
4. Aggiungi il comando per cancellare gli eventi del simulatore.
5. Prova: simula 13:00–13:30 del 20/12/2025 a 5× e poi tutto il giorno; confronta le presenze con la vista.
6. Scrivi `docs/lavoro-svolto/M7/simulatore.md`. Commit, push e pull request.

## Fatto quando

- Un'ora di giornata a 5× dura circa 12 minuti.
- Dopo il giorno intero del 20/12/2025 le presenze stimate a 13:30 (4 ore) coincidono con la vista (circa 19.200) e il picco di persone entrate in un'ora è 7.544.
- Rilanciando lo stesso intervallo i numeri non cambiano.
- I dati veri non cambiano: con `origine = reale` presenze e picco restano quelli di prima.
- Le visite simulate dello stand `P1-A12` sono tante quante quelle del 2025 nell'intervallo (per esempio 90 per le 12:00 del 20/12), registrate con l'ora del server.
- Il comando di cancellazione toglie solo gli eventi del simulatore.
- Il file `docs/lavoro-svolto/M7/simulatore.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m7-t5-simulatore` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova** (Git Bash, dalla cartella del repository):

```
# comandi esatti nel LEGGIMI.md di caricamento/simulatore/
# simula 13:00-13:30 del 20/12/2025 a 5x, poi controlla le presenze:
curl -s -H 'X-Api-Key: <chiave>' -H 'X-Utente-Email: <utente>' 'http://localhost:8080/api/presenze?giorno=2025-12-20&origine=simulatore'
```

## Cosa NON fare

- Non inviare gli eventi come se fossero veri: `origine = simulatore` sempre.
- Non installare strumenti fuori dal progetto.
- Non mandare una chiamata per lettura.
- Non puntare all'API di produzione per le prove senza dirlo.

## Dati

Pulito. Rilegge gli ingressi già puliti (o il grezzo con le stesse regole). Anomalie rispettate: rifiuti, doppie letture, UTC già trattati in M2 - T7

## Consegna

- **Ramo:** `m7-t5-simulatore`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il simulatore rilegge le giornate del 2025 e le manda all'API come in diretta, a 1×, 2× e 5×`
- **Pull request:** titolo `M7 - T5 Simulatore`. Nel testo scrivi come hai provato il rilancio e il confronto con la vista.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T5** …` e aggiungi in fondo alla riga `· fatto il 30/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
