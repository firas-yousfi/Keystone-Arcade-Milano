# M9 - T28 · Tema F per le pagine interne

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | martedì 8/12 |
| **Ramo** | `m9-t28-tema-f-per-le-pagine-interne` |
| **Dipende da** | M9 - T24 |
| **Sblocca** | M9 - T25, M9 - T29 |

## Obiettivo

Le cinque pagine interne (accesso, Gestione, portale, cruscotto, scansione) prendono la grafica della home pubblica, la variante F: fondo scuro, superfici «vetro» scure, accento magenta, testo chiaro. **Tutto funziona esattamente come prima: cambia solo l'aspetto.**

## Contesto

- Issue #325. Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.
- Firas ha deciso il 7/12 che anche le pagine interne usano la palette F. La decisione `docs/decisioni/2026-12-07-grafica-della-pagina-pubblica.md` diceva che restavano con `css/arcade.css`: questa task la aggiorna con una decisione nuova, `docs/decisioni/2026-12-07-tema-f-per-le-pagine-interne.md`, senza riscrivere la prima.
- **Il modo.** Un solo file nuovo, `static/css/tema-f.css`, caricato da ogni pagina interna **per ultimo** (dopo `arcade.css` e dopo `cruscotto.css`, `gestione.css`, `scansione.css`). Ridefinisce le variabili di quei file con i colori di F. `arcade.css` non si modifica; l'HTML cambia solo per la riga `<link>`.
- **Solo tema scuro**, come la home: `color-scheme: dark`, anche con il sistema in tema chiaro.
- **Niente animazioni**, niente macchie, niente `backdrop-filter`: il «vetro» è una superficie piena.
- `index.html`, `css/affollamento.css` e `js/affollamento.js` non si toccano: la home ha già la sua grafica F (M9 - T24).
- La rifinitura fine (spazi, dettagli da telefono) la fa M9 - T29, che parte da qui: per questo `tema-f.css` ha sezioni commentate.

## Input

| Cosa | Dove |
|---|---|
| Le variabili di oggi | `api/arcade/src/main/resources/static/css/arcade.css`, `cruscotto.css`, `gestione.css`, `scansione.css` |
| Le pagine | `accedi.html`, `gestione.html`, `portale.html`, `cruscotto.html`, `scansione.html` |
| Gli script (per i colori scritti a mano) | `js/cruscotto.js`, `js/curve.js`, `js/portale.js`, `js/gestione.js`, `js/scansione.js`, `js/accedi.js` |
| La palette F | `css/affollamento.css` e `mockup/sito/variante-f.css` |
| Come si provano le pagine | `api/arcade/LEGGIMI.md` (`bash avvia.sh`, `bash crea-utente.sh`, `bash prova.sh`) |

## Cosa produrre

- `api/arcade/src/main/resources/static/css/tema-f.css`, con le sezioni: variabili, fondo e superfici, testo, moduli e pulsanti, tabelle, cruscotto, scansione, focus.
- La riga `<link rel="stylesheet" href="css/tema-f.css">` come ultimo foglio di stile delle cinque pagine.
- `api/arcade/contrasto-tema-f.mjs`: il calcolo del contrasto (WCAG) delle coppie testo/fondo del tema, solo Node, senza librerie.
- I test in `PagineStaticheTest.java`: ogni pagina interna carica `arcade.css` per primo e `tema-f.css` per ultimo; `tema-f.css` è solo scuro e senza animazioni; la home non lo carica.
- `docs/decisioni/2026-12-07-tema-f-per-le-pagine-interne.md`.
- `docs/lavoro-svolto/M9/tema-f-pagine-interne.md` con le schermate prima/dopo di ogni pagina a 360 e 1280 px in `docs/lavoro-svolto/M9/immagini/`.

## Passi

1. Crea il ramo `m9-t28-tema-f-per-le-pagine-interne` da `origin/main` e spingilo.
2. Fai il piano (variabili e valori F, colori scritti a mano, colori del cruscotto, contrasto, prove, test) e aspetta il sì.
3. Fai le schermate «prima» con l'API locale e utenti di prova creati con `crea-utente.sh` nel database **locale**.
4. Scrivi `tema-f.css` e aggiungi la riga `<link>`; scrivi i test e lo script del contrasto.
5. Riavvia l'API locale, rifai le schermate e il controllo del contrasto sulle pagine vere.
6. Cancella gli utenti di prova e le letture di prova; controlla che il database locale sia come prima.
7. `bash prova.sh`, storico, casella, commit, push e pull request.

## Fatto quando

- Le cinque pagine sono scure con i colori di F, anche con il sistema in tema chiaro, e funzionano come prima (accesso, schede della Gestione, portale, cruscotto con reale e simulato, scansione).
- `node contrasto-tema-f.mjs` (da `api/arcade/`) dice che tutte le coppie sono sopra il minimo, e il controllo sulle pagine vere non trova testi sotto 4,5:1.
- Il focus si vede (bianco, 3 px) su ogni elemento che si raggiunge con la tastiera.
- Nessuno scorrimento orizzontale a 360 px.
- `bash prova.sh` passa tutto, con i test nuovi.
- Lo storico c'è, con le schermate e l'esito del contrasto pagina per pagina.
- Dopo il merge in `main` il ramo `m9-t28-tema-f-per-le-pagine-interne` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova:** da `api/arcade/`, `bash prova.sh` passa tutto e `node contrasto-tema-f.mjs` esce con 0.

**Prova a mano:** con l'API locale, entra con un amministratore, uno staff e un espositore di prova e apri le loro pagine a 360 e 1280 px; prova anche `accedi.html` con una password sbagliata e `scansione.html?stand=P1-A12`.

## Cosa NON fare

- Non modificare `css/arcade.css`, gli script, l'API, la sicurezza o i test esistenti.
- Non toccare `index.html`, `css/affollamento.css`, `js/affollamento.js`.
- Non aggiungere animazioni, macchie, `backdrop-filter`, caratteri da internet o librerie.
- Non usare Azure: utenti e letture di prova solo nel database locale, tolti alla fine.

## Dati

Nessun dato nuovo: le pagine leggono quello che leggevano. Utenti e letture di prova solo nel database **locale**, tolti alla fine. Nelle schermate non ci sono nomi, email o telefoni di contatti o visitatori.

## Consegna

- **Ramo:** `m9-t28-tema-f-per-le-pagine-interne`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Le pagine interne hanno la grafica scura della home pubblica, con le stesse funzioni di prima`
- **Pull request:** titolo `M9 - T28 · Tema F per le pagine interne`, con `Closes #325`.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T28** …` e aggiungi `· fatto il …`.
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`).
