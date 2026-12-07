# M9 - T21 · Decisione: livelli di affollamento

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti prepara, decide il team |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | lunedì 7/12 |
| **Ramo** | `m9-t21-decisione-livelli-di-affollamento` |
| **Dipende da** | nessuna |
| **Sblocca** | M9 - T22, M9 - T26, M9 - T4 |

## Obiettivo

Fissare una sola definizione dei tre livelli di affollamento di un padiglione (**regolare**, **affollato**, **soglia superata**), uguale per la pagina pubblica, per l'app e per il cruscotto dello staff. Vincenzo porta le opzioni con pro e contro, il team decide.

## Contesto

- Issue #308. Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.
- Le task del sito pubblico e dell'app (M9 - T21…T26) sono state decise con Firas il 7/12.
- **La soglia superata** la decide il server. La percentuale della soglia (90%) sta nel database e l'API la restituisce in `GET /api/presenze` (`leggiPresenze`) con `soglia_pct` e, per ogni padiglione, `soglia_superata` (`api/arcade/src/main/java/it/keystone/arcade/presenze/Presenze.java`).
- **Il livello «affollato» (70%)** oggi esiste solo nel browser: `api/arcade/src/main/resources/static/js/cruscotto.js` ha la costante `AFFOLLATO = 0.7`, con il commento «è quello del mockup, solo per il colore: l'avviso vero lo decide il server con la soglia del database». La regola del cruscotto è: `soglia_superata` vero → soglia superata; altrimenti `percentuale >= 0.7` → affollato; altrimenti regolare (funzione `statoDi`).
- **Il connector** (`leggiPresenze`, specifica OpenAPI 1.3.0 in `api/specifica/arcade-openapi-2.0.json`) restituisce `percentuale` e `soglia_superata`, ma non il livello: Power Apps oggi non saprebbe dire «affollato» senza scrivere il 70% per conto suo.
- **Un padiglione senza capienza** nel database non ha `capienza`, `percentuale` né `soglia_superata` (commento di `Presenze.java`): la definizione deve dire che livello ha (per esempio nessun livello, o «non disponibile»).
- **Regola già decisa (7/12):** senza accesso la pagina pubblica mostra solo dati reali di oggi (giorno di oggi a Milano, origine `reale`), mai il simulatore né un altro giorno.
- Il contratto dell'API è congelato dal 6/11 (`AGENTS.md`, «Quando fermarti e chiedere»): una decisione che lo cambia è del team, e così una che cambia lo schema dei dati.

## Input

| Cosa | Dove |
|---|---|
| Regola del cruscotto e costante del 70% | `api/arcade/src/main/resources/static/js/cruscotto.js` (righe 7–10 e `statoDi`) |
| Risposta di `GET /api/presenze` e campi che mancano senza capienza | `api/arcade/src/main/java/it/keystone/arcade/presenze/Presenze.java` |
| Chi può chiamare le presenze | `api/arcade/LEGGIMI.md` (tabella «Chi può chiamare cosa») e `ConfigurazioneSicurezza.java` |
| Specifica e connector | `api/specifica/arcade-openapi-2.0.json` (versione 1.3.0), `power-platform/connettore/ARCADE-Milano.swagger.json` |
| Formato di una decisione | un file già in `docs/decisioni/`, per esempio `2026-12-03-presentazione-finale-e-ordine-di-m9.md` |

## Cosa produrre

- `docs/decisioni/2026-12-07-livelli-di-affollamento.md` con:
  - la definizione proposta dei tre livelli, con i confini scritti in modo che non si possano leggere in due modi (sotto il 70%, al 70% esatto, soglia superata; e il padiglione senza capienza);
  - le tre opzioni con pro e contro (sotto), quanto lavoro chiede ognuna prima dell'11/12 e chi tocca (API, specifica, connector, app, schema);
  - la raccomandazione: **B per l'11/12, A come evoluzione** dopo la consegna;
  - una sezione «Scelta del team» vuota, che si compila dopo la decisione, con data e chi era presente.

**Le opzioni da preparare:**

| | Cosa | Pro | Contro |
|---|---|---|---|
| **A** | Campo `livello` anche in `GET /api/presenze` | Una sola regola, nel server; app, cruscotto e pagina pubblica leggono lo stesso campo | Cambia il contratto congelato: specifica 1.4.0, connector da aggiornare e reimportare nell'ambiente di M9 - T2, prove da rifare; troppo lavoro e rischio prima dell'11/12 |
| **B** | Livello solo in `GET /api/affollamento` (la nuova chiamata pubblica di M9 - T22); Power Apps usa `soglia_superata` più il 70% scritto nella decisione | Non tocca specifica né connector; la regola è scritta in un posto solo (la decisione) e il test di M9 - T22 la controlla ai confini | Il 70% resta scritto in tre posti (server della chiamata pubblica, `cruscotto.js`, app): se cambia, si cambia in tre posti |
| **C** | Il 70% come parametro in `pulito.edizione`, accanto alla soglia | Il cliente lo cambia come la soglia; un solo valore per tutti | Cambia lo schema dei dati congelato: migrazione, vista e risposta dell'API da toccare; serve comunque A o B per farlo arrivare all'app |

Poi ci si ferma: **decide il team**.

## Passi

1. Crea il ramo `m9-t21-decisione-livelli-di-affollamento` da `origin/main` e spingilo.
2. Rileggi `statoDi` in `cruscotto.js` e `Presenze.java`: scrivi la definizione dei livelli esattamente come la usa oggi il cruscotto, compreso il caso del padiglione senza capienza.
3. Scrivi le tre opzioni con pro, contro e lavoro, e la raccomandazione.
4. Commit, push e pull request; manda il link a Firas e al team. **Non unire finché il team non ha scelto.**
5. Dopo la scelta, compila «Scelta del team» nel file della decisione, scrivi `docs/lavoro-svolto/M9/livelli-di-affollamento.md`, spunta la casella e unisci.

## Fatto quando

- `docs/decisioni/2026-12-07-livelli-di-affollamento.md` c'è, ha le tre opzioni con pro e contro e i confini dei livelli scritti senza ambiguità.
- Il team ha scelto e la scelta è scritta nella sezione «Scelta del team», con la data.
- La definizione coincide con quella di `cruscotto.js`, oppure la decisione dice cosa cambia nel cruscotto e in quale task.
- Il file `docs/lavoro-svolto/M9/livelli-di-affollamento.md` c'è e dice cosa hai fatto, cosa è stato deciso e cosa resta aperto (per esempio A come evoluzione).
- Dopo il merge in `main` il ramo `m9-t21-decisione-livelli-di-affollamento` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova:** `git grep -n "AFFOLLATO" api/arcade/src/main/resources/static/js/cruscotto.js` dà ancora `0.7`, lo stesso valore scritto nella decisione (o la decisione dice quale task lo cambia).

## Cosa NON fare

- Non scegliere al posto del team: porti le opzioni, la scelta è del team.
- Non toccare in questa task l'API, la specifica, il connector, lo schema o `cruscotto.js`: lo fanno M9 - T22 e le task successive, dopo la scelta.
- Non cambiare la regola già decisa: senza accesso solo dati reali di oggi.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t21-decisione-livelli-di-affollamento`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `I livelli di affollamento hanno una sola definizione, con le opzioni per pagina pubblica, app e cruscotto`
- **Pull request:** titolo `M9 - T21 Decisione: livelli di affollamento`. Nel testo scrivi le opzioni, la raccomandazione e, dopo la scelta, cosa ha deciso il team.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T21** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri tu e la unisci solo dopo la scelta del team, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
