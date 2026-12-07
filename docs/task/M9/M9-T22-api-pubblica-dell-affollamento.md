# M9 - T22 · API pubblica dell'affollamento

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | martedì 8/12 |
| **Ramo** | `m9-t22-api-pubblica-dell-affollamento` |
| **Dipende da** | M9 - T21 |
| **Sblocca** | M9 - T24, M9 - T25, M9 - T4 |

## Obiettivo

Una chiamata nuova, `GET /api/affollamento`, pubblica e in sola lettura, che dice per ogni padiglione il livello di affollamento (regolare, affollato, soglia superata) **senza nessun numero**. La usano la pagina pubblica e l'app; senza accesso mostra solo i dati reali di oggi.

## Contesto

- Issue #309. Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.
- Le task del sito pubblico e dell'app (M9 - T21…T26) sono state decise con Firas il 7/12. La definizione dei livelli è quella scelta dal team in M9 - T21 (`docs/decisioni/2026-12-07-livelli-di-affollamento.md`): **non cominciare prima che la scelta sia scritta lì**.
- **Regola già decisa (7/12):** senza accesso si vedono solo i dati reali di oggi. Il giorno è quello di oggi a Milano (`Europe/Rome`, come `ServizioPresenze`), l'origine è `reale`, e i parametri dell'indirizzo (`giorno`, `origine`) si ignorano: non danno errore, non cambiano niente.
- **Con la sessione di un utente staff o amministratore** la chiamata accetta `giorno` e `origine` come `GET /api/presenze` (stessi valori validi, stessi errori `422`): così la demo può far vedere il simulatore. Ogni altro caso (nessun accesso, oppure un altro ruolo) è trattato come senza accesso.
- **Gli stessi dati di `GET /api/presenze`.** La chiamata legge da `ServizioPresenze` le stesse presenze stimate (vista `kpi.presenze_stimate`): **nessun SQL nuovo**, nessuna vista nuova. Solo il livello si calcola qui, come deciso in M9 - T21. Se il giorno non ha dati risponde come `GET /api/presenze` (`404` «Nessun dato per il giorno richiesto.»).
- **Risposta senza numeri:**
  ```json
  {"giorno": "2026-12-18", "ora_dati": "…", "origine": "reale",
   "per_padiglione": [{"padiglione": "P1", "nome": "…", "livello": "regolare"}]}
  ```
  `ora_dati` è l'istante a cui si riferiscono i dati, lo stesso che usa `GET /api/presenze`; `nome` è quello che oggi dà `GET /api/presenze/andamento`. Niente `presenti`, `capienza`, `percentuale`, `soglia_pct`, picco o permanenza: chi non è entrato non deve poter ricostruire quante persone ci sono.
- **Sicurezza.** In `ConfigurazioneSicurezza.java` si aggiunge `permitAll` **solo** su `GET /api/affollamento`, prima della regola di `/api/presenze`: tutto il resto resta com'è. Senza cookie di sessione la CSRF non si applica (come `POST /api/visite`); comunque è una `GET`.
- **Fuori dal connector e dalla specifica OpenAPI**, come `GET /api/presenze/andamento`: la specifica resta 1.3.0 e il connector non si tocca (opzione B di M9 - T21, se il team la sceglie; se sceglie un'altra opzione, questa task segue la decisione e lo dice nello storico).
- **Azure.** Questa task non pubblica niente: la pagina pubblica (M9 - T24) e questa chiamata vanno online insieme, una volta sola, in M9 - T25.

## Input

| Cosa | Dove |
|---|---|
| Definizione dei livelli | `docs/decisioni/2026-12-07-livelli-di-affollamento.md` (M9 - T21) |
| Regola di oggi nel cruscotto (costante `AFFOLLATO = 0.7`, funzione `statoDi`) | `api/arcade/src/main/resources/static/js/cruscotto.js` |
| Presenze: controller, servizio, risposta | `api/arcade/src/main/java/it/keystone/arcade/presenze/` (`ControllerPresenze`, `ServizioPresenze`, `Presenze`, `Andamento`) |
| Cosa lascia passare la sicurezza | `api/arcade/src/main/java/it/keystone/arcade/accesso/ConfigurazioneSicurezza.java` |
| Test delle presenze da cui partire | `api/arcade/src/test/java/it/keystone/arcade/PresenzeTest.java` e la base `ProvaFiera.java` |
| Come si provano i test dell'API | `api/arcade/LEGGIMI.md` (`bash prova.sh`, con Docker) |

## Cosa produrre

- In `api/arcade/src/main/java/it/keystone/arcade/presenze/`: il controller di `GET /api/affollamento` e la sua risposta (`Affollamento`), che usano `ServizioPresenze` senza cambiarne le query.
- In `ConfigurazioneSicurezza.java`: `permitAll` su `GET /api/affollamento`, con un commento che dice perché è pubblica e cosa non mostra.
- `api/arcade/src/test/java/it/keystone/arcade/AffollamentoTest.java` (su `ProvaFiera`), con almeno questi casi:
  - senza accesso: `200` con il livello di ogni padiglione;
  - senza accesso con `?origine=simulatore&giorno=…`: torna comunque `reale` di oggi;
  - con lo staff (sessione del login web): con `origine=simulatore` torna il simulato;
  - livelli ai confini (sotto il 70%, al 70% esatto, soglia superata) uguali alla regola del cruscotto, e il padiglione senza capienza come deciso in M9 - T21;
  - nessun campo `presenti`, `capienza`, `percentuale`, `soglia_pct` o del picco nella risposta;
  - `GET /api/presenze` senza accesso risponde ancora `401`: la regola nuova non apre nient'altro.
- In `api/arcade/LEGGIMI.md`: la riga della chiamata nuova (pubblica, fuori dal connector e dalla specifica) e la riga nella tabella «Chi può chiamare cosa».
- `docs/lavoro-svolto/M9/api-affollamento.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto (la pubblicazione su Azure è di M9 - T25).

## Passi

1. Controlla che la scelta di M9 - T21 sia scritta in `docs/decisioni/2026-12-07-livelli-di-affollamento.md`. Se manca, fermati e chiedi al team.
2. Crea il ramo `m9-t22-api-pubblica-dell-affollamento` da `origin/main` e spingilo.
3. Scrivi la risposta e il controller: senza accesso forza oggi e `reale`; con staff o amministratore passa `giorno` e `origine` a `ServizioPresenze` come fa `ControllerPresenze`.
4. Calcola il livello come dice la decisione, in un posto solo, con un commento che rimanda alla decisione e a `cruscotto.js`.
5. Aggiungi la regola in `ConfigurazioneSicurezza.java`.
6. Scrivi `AffollamentoTest` e lancia tutti i test dell'API (`bash prova.sh`).
7. Avvia l'API in locale come dice il `LEGGIMI.md` e prova a mano (sotto).
8. Aggiorna `LEGGIMI.md`, scrivi `docs/lavoro-svolto/M9/api-affollamento.md`. Commit, push e pull request.

## Fatto quando

- `GET /api/affollamento` senza accesso risponde `200` con giorno di oggi, `origine` `reale` e un livello per padiglione, e ignora `giorno` e `origine` dell'indirizzo.
- Con lo staff accetta `giorno` e `origine` come `GET /api/presenze`.
- I livelli coincidono con la definizione di M9 - T21 ai confini; la risposta non contiene numeri di persone, capienze o percentuali.
- `GET /api/presenze` e `/api/presenze/andamento` chiedono ancora l'accesso.
- La specifica OpenAPI e il connector non sono cambiati (`git diff origin/main -- api/specifica power-platform` è vuoto).
- I test dell'API passano, compreso `AffollamentoTest`.
- Il file `docs/lavoro-svolto/M9/api-affollamento.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t22-api-pubblica-dell-affollamento` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova:** da `api/arcade/`, `bash prova.sh -Dtest=AffollamentoTest` passa, e poi `bash prova.sh` passa tutto.

**Prova a mano:** con l'API in locale, da una finestra privata del browser apri `/api/affollamento` e `/api/affollamento?origine=simulatore&giorno=2025-12-20`: le due risposte dicono `reale` e il giorno di oggi, e non hanno numeri.

## Cosa NON fare

- Non cambiare `GET /api/presenze` (né la risposta né chi la può chiamare) e non toccare il connector.
- Non scrivere SQL nuovo né viste nuove: i dati sono quelli di `GET /api/presenze`.
- Non aprire senza accesso nient'altro: né `/api/presenze`, né `/api/presenze/andamento`.
- Non mettere la chiamata nella specifica OpenAPI e non cambiare lo schema dei dati.
- Non cambiare `cruscotto.js` in questa task: se la decisione di M9 - T21 lo chiede, lo fa la task scritta lì.
- Non pubblicare l'API su Azure: lo fa M9 - T25.

## Dati

Lavora sul **pulito**: legge le presenze stimate della vista `kpi.presenze_stimate`, attraverso `ServizioPresenze`, senza cambiarle. Nessuna anomalia nuova da gestire: le letture scartate restano dove sono già (quarantena dei tornelli). Nella risposta non ci sono dati personali.

## Consegna

- **Ramo:** `m9-t22-api-pubblica-dell-affollamento`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Chi non è entrato vede il livello di affollamento di ogni padiglione di oggi, senza numeri`
- **Pull request:** titolo `M9 - T22 API pubblica dell'affollamento`. Nel testo scrivi come hai provato la chiamata senza accesso e con lo staff, e cosa hai detto a Firas sulla ripubblicazione.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T22** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
