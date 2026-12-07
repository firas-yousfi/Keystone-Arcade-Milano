# M9 - T24 · Pagina pubblica dell'affollamento

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | mercoledì 9/12 |
| **Ramo** | `m9-t24-pagina-pubblica-dell-affollamento` |
| **Dipende da** | M9 - T22, M9 - T23 (M9 - T27 non è più una dipendenza: nota dell'8/12) |
| **Sblocca** | M9 - T25, M9 - T4 |

## Obiettivo

La pagina d'ingresso dell'API (`index.html`, M9 - T15) diventa la home pubblica di ARCADE Milano: in alto la mappa dei tre padiglioni con il livello di affollamento di oggi, sotto l'«Area riservata» con i quattro link di sempre.

## Contesto

- **Nota dell'8/12.** Fatta il 7/12 prima di M9 - T27: è partita da `mockup/sito/variante-f.*` così com'è (`docs/lavoro-svolto/M9/pagina-pubblica.md`). La rifinitura di M9 - T27 si fa ora direttamente sulla pagina vera (`css/affollamento.css`) e non è più una dipendenza di questa task.
- Issue #311. Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.
- Le task del sito pubblico e dell'app (M9 - T21…T26) sono state decise con Firas il 7/12.
- **I dati** vengono da `GET /api/affollamento` (M9 - T22): giorno, ora dei dati, origine e un livello per padiglione, senza numeri. Senza accesso l'API dà sempre i dati reali di oggi; con la sessione dello staff accetta `giorno` e `origine` (anteprima con il simulatore).
- **La grafica** è la variante F di M9 - T23, rifinita in M9 - T27 (`mockup/sito/variante-f.html`, `.css`, `.js`): solo tema scuro, con un CSS suo. Scelta confermata da Firas il 7/12 (`docs/decisioni/2026-12-07-grafica-della-pagina-pubblica.md`). La porti nella pagina vera con `css/affollamento.css` e `js/affollamento.js`. `css/arcade.css` resta alle pagine interne e **non si tocca**.
- **Piano B.** Se il 9/12 F non è pronta, la pagina usa la grafica del mockup del SAL 1 (`SAL 1/keystone-arcade-milano.html`) con le variabili di `css/arcade.css`. Lo decide Firas; scrivilo in `pagina-pubblica.md`.
- **I livelli** sono quelli decisi in M9 - T21 (`docs/decisioni/2026-12-07-livelli-di-affollamento.md`) e si mostrano con colore **più** testo **più** forma, mai solo con il colore (come `cruscotto.js`: `● regolare`, `▲ affollato`, `! soglia superata`).
- **Il 401 non porta all'accesso.** `chiama` di `js/api.js` è pensata per le pagine con l'accesso: controlla cosa fa con un `401` prima di usarla. La home è pubblica e non deve mai mandare chi la apre su `accedi.html`; se l'API risponde con un errore, la pagina lo dice e resta lì.
- **La pagina d'ingresso di M9 - T15** ha un test in `AccessoTest.java` (`GET /` risponde 200 e contiene i quattro link): deve passare ancora.
- **Il telefono prima di tutto.** La pagina deve funzionare bene sul telefono, dove la apre il pubblico della fiera: la variante F è già disegnata prima per il telefono (360–400 px) e poi allargata al computer.
- **Oggi non ci sono letture vere.** «Reale di oggi» sono solo i passaggi dei tornelli veri e la fiera è il 18–20/12: fino ad allora, senza accesso, `GET /api/affollamento` risponde `404` (M9 - T22 l'ha già visto in locale) e la pagina deve dire «Oggi non ci sono ancora dati sull'affollamento», mai padiglioni a zero. Per provare in locale il caso con i dati, inserisci nel database **locale** (mai Azure) letture reali di oggi, come fa `AffollamentoTest`, e togli lo script alla fine; scrivi nello storico come hai fatto. Con lo staff e il simulatore i livelli si vedono comunque.
- **Azure.** Questa task non pubblica niente: la pagina va online in M9 - T25.

## Input

| Cosa | Dove |
|---|---|
| La chiamata e la forma della risposta | M9 - T22 e `docs/lavoro-svolto/M9/api-affollamento.md` |
| La grafica | `mockup/sito/variante-f.html`, `variante-f.css`, `variante-f.js` (rifinita in M9 - T27); piano B: `SAL 1/keystone-arcade-milano.html` e `css/arcade.css` |
| La decisione sulla grafica | `docs/decisioni/2026-12-07-grafica-della-pagina-pubblica.md` |
| La definizione dei livelli | `docs/decisioni/2026-12-07-livelli-di-affollamento.md` (M9 - T21) |
| Pagina d'ingresso di oggi e il suo test | `api/arcade/src/main/resources/static/index.html`, `api/arcade/src/test/java/it/keystone/arcade/AccessoTest.java` |
| Come sono scritti gli script delle pagine | `js/cruscotto.js` (aggiornamento con `setTimeout`), `js/api.js` |
| Come si provano i test dell'API | `api/arcade/LEGGIMI.md` (`bash prova.sh`, con Docker) |

## Cosa produrre

- In `api/arcade/src/main/resources/static/`:
  - `index.html`: la variante F senza la barra delle prove: in alto la mappa dei tre padiglioni con il livello di ciascuno e l'ora dei dati; sopra il piede il blocco «Area riservata» con i quattro link di M9 - T15 (accesso, Gestione, portale, cruscotto), con la loro riga su chi li usa;
  - `css/affollamento.css`: `variante-f.css` rifinito in M9 - T27, senza le regole della barra delle prove; solo tema scuro, colori come variabili. `index.html` non carica `arcade.css`;
  - `js/affollamento.js`: `variante-f.js` senza la barra delle prove e i dati d'esempio, senza librerie. Chiama `GET /api/affollamento` all'apertura e poi **ogni 60 secondi**; passa `giorno` e `origine` dell'indirizzo della pagina, se ci sono (l'API li usa solo per lo staff).
- Cosa mostra la pagina in ogni caso:
  - **dati reali:** il livello di ogni padiglione e l'ora dei dati;
  - **origine `simulatore`:** in più, un avviso ben visibile «Anteprima con dati simulati, non è la situazione reale»;
  - **`404` (nessun dato oggi):** un messaggio chiaro (per esempio «Oggi non ci sono ancora dati sull'affollamento»), **mai** padiglioni a zero o tutti «regolare»;
  - **altro errore o API che non risponde:** un messaggio, senza rimandare all'accesso; i dati vecchi, se restano a schermo, hanno la loro ora.
- La riga di `api/arcade/LEGGIMI.md` sulle pagine: `/` è la home pubblica con l'affollamento e l'area riservata.
- Il test di `AccessoTest.java` aggiornato se serve (i quattro link ci sono ancora) e un controllo che `/` contiene il collegamento a `js/affollamento.js`.
- `docs/lavoro-svolto/M9/pagina-pubblica.md`: cosa hai fatto, come l'hai provato (con le schermate dei casi, senza dati personali), cosa hai deciso e cosa resta aperto.

## Passi

1. Controlla che M9 - T22 sia unita (lo è dal 7/12). Se M9 - T27 non è ancora unita puoi cominciare da `mockup/sito/variante-f.*` così com'è e riprendere il suo CSS appena è unita; se il 9/12 non lo è, vale il piano B (lo decide Firas).
2. Crea il ramo `m9-t24-pagina-pubblica-dell-affollamento` da `origin/main` e spingilo.
3. Porta la variante F rifinita in `index.html` e `css/affollamento.css`, togliendo la barra delle prove; `arcade.css` non si tocca.
4. Scrivi `js/affollamento.js` partendo da `variante-f.js`: chiamata, aggiornamento ogni 60 secondi, avviso del simulatore, messaggio per il `404` e per gli errori, nessun rimando all'accesso.
5. Avvia l'API in locale come dice il `LEGGIMI.md` e prova a mano (sotto), anche con gli strumenti del browser a 360, 768 e 1280 px di larghezza.
6. Lancia i test dell'API (`bash prova.sh`): passano tutti, compreso quello di M9 - T15.
7. Aggiorna `LEGGIMI.md`, scrivi `docs/lavoro-svolto/M9/pagina-pubblica.md`. Commit, push e pull request.

## Fatto quando

- Su un'API avviata in locale, con letture reali di oggi nel database locale (vedi «Contesto»), `/` aperta da una finestra privata mostra i tre padiglioni con il livello e l'ora dei dati, e i quattro link portano alle pagine giuste.
- Ogni livello si capisce anche senza colori (testo e forma).
- La pagina si aggiorna da sola ogni 60 secondi, senza ricaricarsi.
- Con lo staff e `?origine=simulatore&giorno=2025-12-20` compare l'avviso «Anteprima con dati simulati, non è la situazione reale»; senza accesso gli stessi parametri mostrano i dati reali di oggi, senza avviso.
- Con un giorno senza dati la pagina dice che non ci sono dati, mai zero.
- Nessun errore porta su `accedi.html`.
- In tema scuro la pagina si legge.
- **Sul telefono:**
  - in `index.html` c'è `<meta name="viewport" content="width=device-width, initial-scale=1">`;
  - a 360 px di larghezza non c'è scorrimento orizzontale;
  - la mappa dei padiglioni si legge senza zoom (i tre padiglioni uno sotto l'altro o in griglia);
  - il livello è leggibile, con testo di almeno 16 px;
  - i link e i pulsanti sono grandi almeno 44 × 44 px;
  - provata con gli strumenti del browser a 360, 768 e 1280 px, con l'esito scritto nello storico.
- I test dell'API passano, compreso quello di M9 - T15 in `AccessoTest`.
- Il file `docs/lavoro-svolto/M9/pagina-pubblica.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.
- Dopo il merge in `main` il ramo `m9-t24-pagina-pubblica-dell-affollamento` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Comando di prova:** da `api/arcade/`, `bash prova.sh` passa tutto.

**Prova a mano:** con le letture di oggi nel database locale, apri `/` da una finestra privata e lasciala aperta due minuti: nella scheda «Rete» degli strumenti del browser la chiamata a `/api/affollamento` parte ogni 60 secondi senza ricaricare la pagina (l'ora dei dati cambia ogni 5 minuti). Senza letture di oggi vedi il messaggio «nessun dato». Poi entra con un utente staff del database locale (se manca, crealo con `crea-utente.sh`, come dice il `LEGGIMI.md`) e apri `/?origine=simulatore&giorno=2025-12-20`: compare l'avviso.

## Cosa NON fare

- Non usare librerie, font esterni o immagini scaricate da internet.
- Non mostrare numeri di persone, capienze o percentuali, nemmeno allo staff: per quelli c'è il cruscotto.
- Non rimandare all'accesso con un `401` o con un altro errore.
- Non cambiare `GET /api/affollamento`, `GET /api/presenze`, la sicurezza o il connector.
- Non toccare `css/arcade.css`: lo usano le pagine interne.
- Non pubblicare l'API su Azure: lo fa M9 - T25.

## Dati

Lavora sul **pulito** attraverso `GET /api/affollamento` (M9 - T22), in sola lettura: nessuna anomalia nuova da gestire. Nella pagina e nelle schermate dello storico non ci sono dati personali.

## Consegna

- **Ramo:** `m9-t24-pagina-pubblica-dell-affollamento`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Chi apre l'indirizzo base vede l'affollamento dei padiglioni di oggi e, sotto, l'area riservata`
- **Pull request:** titolo `M9 - T24 Pagina pubblica dell'affollamento`. Nel testo scrivi come hai provato i casi (reale, simulatore con lo staff, nessun dato, errore) e la grafica da cui parti.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T24** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
