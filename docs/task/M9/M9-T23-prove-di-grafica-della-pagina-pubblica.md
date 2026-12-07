# M9 - T23 · Prove di grafica della pagina pubblica

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | martedì 8/12 |
| **Ramo** | `m9-t23-prove-di-grafica-della-pagina-pubblica` |
| **Dipende da** | nessuna (usa la forma della risposta di M9 - T22) |
| **Sblocca** | M9 - T24 |

> **Scartata il 7/12/2026 (Firas Yousfi): non si fa.** Vincenzo: nessun ramo e nessun lavoro; la casella resta vuota e le ore non contano nel carico. La pagina pubblica ha una sola grafica, quella del mockup mostrato al cliente (`SAL 1/keystone-arcade-milano.html` e `css/arcade.css`), e la disegna Vincenzo dentro M9 - T24. Quello che segue resta solo come storia.

## Obiettivo

Preparare due o tre varianti statiche della pagina pubblica dell'affollamento, da far scegliere al team prima di scrivere la pagina vera (M9 - T24).

## Contesto

- Issue #310. Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.
- Le task del sito pubblico e dell'app (M9 - T21…T26) sono state decise con Firas il 7/12.
- La pagina pubblica mostra, senza accesso, il livello di affollamento di ogni padiglione di oggi (regolare, affollato, soglia superata) e l'ora dei dati, **senza numeri**; sotto, l'«Area riservata» con i link della pagina d'ingresso di M9 - T15 (accesso, Gestione, portale, cruscotto).
- I dati arrivano da `GET /api/affollamento` (M9 - T22) in questa forma: `{"giorno","ora_dati","origine","per_padiglione":[{"padiglione","nome","livello"}]}`. Le varianti non chiamano l'API: leggono un file di dati d'esempio con la stessa forma, così si provano senza aspettare T22.
- La grafica si prende da `SAL 1/keystone-arcade-milano.html` (il mockup mostrato al cliente) e da `api/arcade/src/main/resources/static/css/arcade.css`, che ha già le variabili dei colori e il tema scuro (`prefers-color-scheme: dark`).
- Il livello non si dice mai solo con il colore: colore più testo più forma (come `cruscotto.js`: `● regolare`, `▲ affollato`, `! soglia superata`).
- **Prima il telefono.** La pagina deve funzionare bene sul telefono: ogni variante si disegna prima per una larghezza di 360–400 px e poi si allarga al computer.
- Le varianti **non vanno online**: restano nel repository come prova, la pagina vera è M9 - T24.

## Input

| Cosa | Dove |
|---|---|
| Forma della risposta | M9 - T22 (`docs/task/M9/M9-T22-api-pubblica-dell-affollamento.md`, «Contesto») |
| Grafica di riferimento | `SAL 1/keystone-arcade-milano.html` |
| Colori, caratteri e tema scuro | `api/arcade/src/main/resources/static/css/arcade.css` |
| Etichette e simboli dei livelli | `api/arcade/src/main/resources/static/js/cruscotto.js` (costante `STATI`) |
| Link dell'area riservata | `api/arcade/src/main/resources/static/index.html` (M9 - T15) |

## Cosa produrre

- Nella cartella `mockup/sito/` (nasce con questa task):
  - `variante-a.html`, `variante-b.html` (ed eventualmente `variante-c.html`): la mappa o l'elenco dei tre padiglioni con il livello, l'ora dei dati e l'«Area riservata» con i quattro link;
  - un file di dati d'esempio nella forma di T22, con i tre livelli presenti (un padiglione per livello). Meglio un `.js` che assegna i dati a una costante: un `.json` letto con `fetch` non si apre facendo doppio clic sul file;
  - il CSS di `arcade.css` collegato con un percorso relativo o copiato nella cartella (scrivi quale delle due nello storico).
- `docs/lavoro-svolto/M9/prove-di-grafica.md`: le varianti con una riga ciascuna su cosa le distingue, come le hai provate (browser, larghezza di telefono, tema chiaro e scuro), la variante scelta dal team, con data e chi ha scelto, e cosa passa a M9 - T24. Per ogni variante due screenshot, uno a **375 px** e uno a **1280 px** di larghezza, in `docs/lavoro-svolto/M9/immagini/` e richiamati nel file.

## Passi

1. Crea il ramo `m9-t23-prove-di-grafica-della-pagina-pubblica` da `origin/main` e spingilo.
2. Scrivi il file di dati d'esempio nella forma di T22: niente numeri di persone, solo livelli.
3. Scrivi due o tre varianti, ognuna in un file solo, che si apre facendo doppio clic, senza server. Disegna ognuna prima per il telefono (360–400 px), con `<meta name="viewport" content="width=device-width, initial-scale=1">`, poi allargala al computer.
4. Prova ogni variante con gli strumenti del browser a 375 px e a 1280 px, in tema chiaro e scuro, e controlla che ogni livello si capisca anche in bianco e nero. Fai i due screenshot per variante (375 e 1280 px).
5. Mostra le varianti al team (bastano le schermate o i file): **la variante la sceglie il team**.
6. Scrivi la scelta in `docs/lavoro-svolto/M9/prove-di-grafica.md`. Commit, push e pull request.

## Fatto quando

- In `mockup/sito/` ci sono almeno due varianti che si aprono con un doppio clic e mostrano i tre livelli, l'ora dei dati e i quattro link.
- Nessuna variante carica librerie, caratteri o immagini da internet: controlla con `git grep -n -E "https?://" -- mockup/sito/`, che non deve trovare niente (o solo testo che non si carica).
- Ogni variante è disegnata prima per il telefono: a 375 px si legge senza zoom e senza scorrimento orizzontale, e si allarga bene a 1280 px; si legge anche in tema scuro, e nessun livello è detto solo con il colore.
- In `prove-di-grafica.md` ci sono, per ogni variante, lo screenshot a 375 px e quello a 1280 px.
- Il team ha scelto la variante, e la scelta è scritta in `docs/lavoro-svolto/M9/prove-di-grafica.md` con la data.
- Dopo il merge in `main` il ramo `m9-t23-prove-di-grafica-della-pagina-pubblica` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** apri ogni variante facendo doppio clic, poi con gli strumenti del browser a 375 px e a 1280 px di larghezza, e con il tema scuro del sistema.

## Cosa NON fare

- Non pubblicare le varianti online e non metterle in `api/arcade/src/main/resources/static/`: la pagina vera è M9 - T24.
- Non usare librerie, font esterni o immagini scaricate da internet.
- Non mettere numeri di persone, capienze o percentuali nei dati d'esempio né nelle varianti.
- Non scegliere la variante da solo: la sceglie il team.

## Dati

Non lavora sui dati del cliente: i dati d'esempio sono inventati, solo livelli e nomi dei padiglioni. Nessun dato personale, nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t23-prove-di-grafica-della-pagina-pubblica`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il team può scegliere fra più varianti della pagina pubblica dell'affollamento, da aprire senza server`
- **Pull request:** titolo `M9 - T23 Prove di grafica della pagina pubblica`. Nel testo scrivi le varianti, come le hai provate e quale ha scelto il team.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T23** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
