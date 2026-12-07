# M9 - T6 · Controlli di isolamento e minori rimasti

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 2 |
| **Entro** | martedì 8/12 |
| **Ramo** | `m9-t6-controlli-di-isolamento-e-minori-rimasti` |
| **Dipende da** | M8 - T5, M8 - T8, M9 - T2 (solo il passo 5, la rotazione di password e chiavi), M9 - T5, M9 - T8 |
| **Sblocca** | M9 - T4 |

## Obiettivo

Fare i controlli di isolamento degli espositori e di tutela dei minori che la prova «dopo» non ha fatto, e scrivere l'esito. Il cliente valuta questi due punti (commessa p. 4).

## Contesto

- **Nota del 3/12 (ordine di M9).** Si fa dopo M9 - T2, T5 e T8: i passi 2 e 3 usano `demo.espositore1` e `ruolo_analisi`, di cui M9 - T2 cambia le password, e il passo 5 usa l'app corretta da T5 e T8. Chiedi le password nuove a Firas, in privato.
- **Nota del 7/12.** Se la rotazione di password e chiavi (M9 - T2, passo 5) non è fatta entro le 12:00 di martedì 8/12, fai questa task giovedì 10/12 mattina: blocca solo M9 - T4. I controlli sulla parte pubblica (`GET /api/affollamento` senza numeri, `GET /api/presenze` ancora `401`) li fanno il test di M9 - T22 e M9 - T25 online: qui non si ripetono.
- La task nasce dalla rilettura di M8 del 2/12 (`docs/decisioni/2026-12-02-raccolta-m8.md`). In `docs/lavoro-svolto/M8/prova-dopo.md` («Stato» e riga «Minori») i punti qui sotto risultano **non verificati** e non sono considerati superati.
- **Cosa vede lo staff** (`/api/presenze`, cruscotto) l'ha già controllato Alessio il 2/12 (riga «Minori» di `prova-dopo.md`): qui restano quattro controlli.
- **1. Sessione chiusa.** Dopo il login e l'uscita (`POST /web/logout`), una chiamata che richiede il login risponde `401`.
- **2. Contenuto delle risposte.** Le risposte che vede un espositore (`GET /api/espositori/me/visite`) e i dati che legge `ruolo_analisi` non contengono nome, email o fascia d'età di singole persone. Si guardano i **valori**, non solo i nomi delle colonne (come in M8 - T8).
- **3. `portale.html` da disconnesso.** Aperta senza login non mostra dati, solo l'accesso.
- **4. Prelazione dall'app.** Dalla planimetria, il 2027 su uno stand firmato nel 2026 da un altro espositore non si può scegliere, oppure si ottiene il rifiuto `409` dell'API («Stand in prelazione fino al 31/03/2027…»). L'API è già provata (M8 - T8, M8 - T6).
- **Il blocco dei tentativi:** dopo 5 password sbagliate in 15 minuti un'email resta bloccata 15 minuti. Per le prove con la password sbagliata usa un'email inventata, altrimenti blocchi l'accesso a chi sta facendo le altre prove.
- Si lavora con utenti di prova (`demo.espositore1`, `demo.espositore2`, `demo.staff`), non con dati personali veri. Se un tentativo **riesce**, c'è una perdita di dati: avvisa il team subito, non aspettare la fine della task.
- Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.

## Input

| Cosa | Dove |
|---|---|
| Cosa non è verificato | `docs/lavoro-svolto/M8/prova-dopo.md` (§3, riga «Minori», e «Stato») |
| Regole | `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` e `docs/lavoro-svolto/M2/accesso-espositore-e-minori.md` |
| Prove già fatte | `docs/lavoro-svolto/M8/prova-isolamento-e-minori.md` |

## Cosa produrre

- `docs/lavoro-svolto/M9/controlli-isolamento-e-minori.md`: tabella `Controllo | Come | Atteso | Ottenuto | Esito` per i quattro controlli, e cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto.
- Le righe di `docs/lavoro-svolto/M8/prova-dopo.md` che dicevano «non verificato» aggiornate con l'esito.

## Passi

1. Crea il ramo `m9-t6-controlli-di-isolamento-e-minori-rimasti` da `origin/main` e spingilo.
2. Sessione chiusa: accedi come `demo.espositore1`, esci, richiama `GET /api/espositori/me/visite`: atteso `401`.
3. Contenuto: leggi per intero la risposta di `GET /api/espositori/me/visite` di `demo.espositore1` e i valori delle viste `kpi` come `ruolo_analisi`; cerca nomi, email e fasce d'età di singole persone. Non devono esserci.
4. `portale.html`: aprila da disconnesso, in una finestra senza sessione: atteso solo la schermata di accesso.
5. Prelazione dall'app: con il ruolo Commerciale, dalla planimetria del 2027 prova a vendere a `ESP9002` lo stand `P1-Z91` (firmato nel 2026 da `ESP9001`). Se si crea un preventivo, toglilo e segnalalo subito.
6. Scrivi `docs/lavoro-svolto/M9/controlli-isolamento-e-minori.md` e aggiorna le righe di `prova-dopo.md`. Commit, push e pull request.

## Fatto quando

- I quattro controlli sono scritti con atteso e ottenuto.
- Tutti i tentativi di vedere quello che non si deve falliscono (`401`, `403`, `409` o nessun dato).
- Nessuna risposta data a un espositore o a `ruolo_analisi` contiene nome, email o fascia d'età di singole persone.
- Se un tentativo è riuscito, c'è la segnalazione al team e la correzione.
- Le righe «non verificato» di `prova-dopo.md` hanno l'esito.
- Il file `docs/lavoro-svolto/M9/controlli-isolamento-e-minori.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t6-controlli-di-isolamento-e-minori-rimasti` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** esegui i quattro controlli con gli utenti di prova e riempi la tabella.

## Cosa NON fare

- Non usare dati personali veri né l'email di un utente vero per le password sbagliate.
- Non correggere la prova per farla passare: se riesce, è una perdita di dati.
- Non scrivere password nei documenti.
- Non lanciare `npm run demo -- --togli`.

## Dati

Non lavora sui dati del cliente: utenti e dati di prova.

## Consegna

- **Ramo:** `m9-t6-controlli-di-isolamento-e-minori-rimasti`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Anche con la sessione chiusa e dalla pagina disconnessa gli espositori non vedono i dati di nessuno`
- **Pull request:** titolo `M9 - T6 Controlli di isolamento e minori rimasti`. Nel testo scrivi la tabella dei controlli e ogni segnalazione fatta al team.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T6** …` e aggiungi in fondo alla riga `· fatto il 7/12` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
