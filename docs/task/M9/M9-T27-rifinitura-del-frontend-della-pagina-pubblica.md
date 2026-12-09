# M9 - T27 · Rifinitura del frontend della pagina pubblica

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Vincenzo Angellotti |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | martedì 8/12, sera (M9 - T25 costruisce il pacchetto mercoledì 9/12 e deve partire entro le 11:00) |
| **Ramo** | `m9-t27-rifinitura-del-frontend-della-pagina-pubblica` |
| **Dipende da** | M9 - T23, M9 - T24 |
| **Sblocca** | M9 - T25, M9 - T31, M9 - T4 |

## Obiettivo

Rifinire il frontend della home pubblica vera (`index.html`, `css/affollamento.css` e, solo se un difetto che si vede lo chiede, `js/affollamento.js`, in `api/arcade/src/main/resources/static/`): è quella che M9 - T25 pubblica. Cambia solo l'aspetto.

## Contesto

- **Nota dell'8/12: cosa è cambiato.** La task era di Alessio e rifiniva `mockup/sito/variante-f.*` perché M9 - T24 la portasse nella pagina vera. M9 - T24 è stata fatta il 7/12 prima, partendo da F così com'è (`docs/lavoro-svolto/M9/pagina-pubblica.md`, «Cosa resta aperto», punto 1): rifinire il mockup non cambierebbe la pagina che si pubblica. Per questo (Firas, 7/12 sera, `docs/decisioni/2026-12-07-ordine-di-m9-dall-8-al-10-12.md`) la task passa a Vincenzo, che ha scritto la home, e si fa direttamente sulla pagina vera. `mockup/sito/` non si tocca più: è lo storico di M9 - T23 e la base di M9 - T17.
- **Nota dell'8/12 sera: cambio di direzione.** Dopo le schermate «prima» (14 problemi della variante F, nello
  storico), Firas e Vincenzo hanno deciso che la home pubblica non si rifinisce: prende l'**aspetto** del prototipo di
  Alessio (`sito-arcade-milano.html`, fuori dal repository) e tiene il **comportamento** di M9 - T24
  (`docs/decisioni/2026-12-08-home-pubblica-come-il-prototipo-di-alessio.md`). Cambiano quindi anche `index.html` e
  `js/affollamento.js` (struttura, mappa 3D, schede, striscia in testata) e arrivano i caratteri in `css/caratteri/`
  con la loro licenza. «Accedi» resta solo in testata e l'area riservata ha tre schede. I 14 problemi di prima restano
  i controlli da rifare sulla versione nuova. Il resto di questa task (sei casi, cinque larghezze, accessibilità,
  `prova.sh`, pulizia del database, storico) vale come prima.
- **Nota del 9/12: pagine interne e striscia.** Su richiesta di Vincenzo, durante la task: la striscia che scorreva
  sotto la testata è stata tolta (ripeteva livelli e stato), e le cinque pagine interne hanno preso l'aspetto della home
  con un file comune, `css/comune.css`. Per questo, diversamente da quanto scritto sotto, `css/tema-f.css` e i cinque
  HTML interni cambiano, ma solo nell'aspetto: script, id, classi lette dagli script, API e sicurezza restano come sono,
  e `css/arcade.css` non si tocca. La decisione dell'8/12 ha un «Aggiornamento del 9/12» con il perché.
- Issue #317. Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.
- La grafica e le regole della variante F le ha decise il team, e Firas le ha confermate il 7/12 (`docs/decisioni/2026-12-07-grafica-della-pagina-pubblica.md`): marchio magenta `#FF2E93`, «vetro liquido» sopra tre macchie di colore, mappa dei padiglioni in prospettiva, solo tema scuro. Si rifinisce, non si ridisegna.
- Cosa c'è già e come è stato provato: `docs/lavoro-svolto/M9/prove-di-grafica.md` (M9 - T23) e `docs/lavoro-svolto/M9/pagina-pubblica.md` (M9 - T24: tabella dei casi, schermate a 360, 768 e 1280 px). Non provati finora: telefono vero (lo prova M9 - T25), Safari e Firefox, lettore di schermo.
- **I casi da guardare** sono sei: dati reali, dati reali a fiera chiusa (più vecchi di 15 minuti), anteprima del simulatore con lo staff (avviso giallo), nessun dato oggi, errore con i dati ancora a schermo, errore senza dati. In locale si preparano come in M9 - T24 (`pagina-pubblica.md`, «Come l'ho provato»): letture di prova nel database **locale**, mai Azure, con `id_evento` che comincia con `T27-`, e un utente staff di prova creato con `crea-utente.sh`; alla fine si tolgono e il database torna com'era. Come riferimento dell'aspetto di ogni caso c'è la barra delle prove di `mockup/sito/variante-f.html`.
- Niente librerie né font esterni. `css/arcade.css` e `css/tema-f.css` non si toccano: le pagine interne sono di M9 - T29.
- I colori stanno come variabili in cima a `css/affollamento.css`: si usano solo quelle.
- Nello storico gli utenti di prova si scrivono senza dominio (`staff.t27`): niente indirizzi email, nemmeno finti, perché il file va nel Word per il cliente.

## Input

| Cosa | Dove |
|---|---|
| La pagina da rifinire | `api/arcade/src/main/resources/static/index.html`, `css/affollamento.css`, `js/affollamento.js` |
| Cosa è già stato provato e cosa no | `docs/lavoro-svolto/M9/pagina-pubblica.md` e `prove-di-grafica.md` |
| Il riferimento di aspetto dei casi | `mockup/sito/variante-f.html` (non si modifica) |
| La decisione sulla grafica | `docs/decisioni/2026-12-07-grafica-della-pagina-pubblica.md` |
| I livelli e le loro parole | `docs/decisioni/2026-12-07-livelli-di-affollamento.md` (M9 - T21) |
| La forma dei dati | M9 - T22 (`docs/task/M9/M9-T22-api-pubblica-dell-affollamento.md`) |
| Come si avvia e si prova l'API | `api/arcade/LEGGIMI.md` |

## Cosa produrre

- Le modifiche a `css/affollamento.css` e, se serve, a `index.html` e `js/affollamento.js`.
- `docs/lavoro-svolto/M9/rifinitura-frontend.md`: cosa hai cambiato, con una tabella **prima / dopo** (un problema per riga: dove, cosa si vedeva, cosa hai cambiato), come l'hai provato, cosa non hai potuto provare e cosa resta aperto. Con le schermate a **320, 360, 768, 1024 e 1440 px** in `docs/lavoro-svolto/M9/immagini/` (nomi come `rifinitura-home-reale-320.png`), richiamate nel file.

## Passi

1. Controlla che M9 - T24 e M9 - T28 siano unite: `git fetch origin`, poi `git show origin/main:docs/task/README-STATO.md | grep -E "M9 - T24|M9 - T28"` deve mostrare `- [x]` su tutte e due. Se no, fermati e chiedi.
2. Crea il ramo `m9-t27-rifinitura-del-frontend-della-pagina-pubblica` da `origin/main` e spingilo.
3. Avvia l'API in locale (`bash avvia.sh` da `api/arcade/`, con Docker acceso) e prepara i sei casi come dice «Contesto». Le pagine statiche si leggono all'avvio: dopo ogni modifica ferma e riavvia l'API e ricarica con `Ctrl+F5`.
4. Guarda la home a 320, 360, 768, 1024 e 1440 px (F12, poi `Ctrl+Shift+M`) in ogni caso. Scrivi ogni problema nella tabella prima / dopo, con la schermata «prima».
5. Correggi, soprattutto in `css/affollamento.css`, e ripeti il passo 4 dopo ogni gruppo di correzioni.
6. Fai le prove di accessibilità (sotto), le schermate «dopo» e lancia `bash prova.sh`.
7. Togli le letture e l'utente di prova e controlla che il database locale sia com'era (conta le letture reali e gli utenti prima e dopo, e scrivi i numeri nello storico).
8. Scrivi `docs/lavoro-svolto/M9/rifinitura-frontend.md`. Commit, push e pull request; scrivi a Firas che M9 - T25 può partire.

## Fatto quando

Ogni punto è provato a **320, 360, 768, 1024 e 1440 px**, in tutti e sei i casi del «Contesto»:

- **Responsive:** nessuno scorrimento orizzontale; a 320 px tutto si legge senza zoom.
- **Nessun testo sovrapposto o tagliato:** titoli, etichette dei livelli, pulsanti P1/P2/P3, riga di stato, avvisi e piede vanno a capo bene; niente esce dalla sua scheda; la mappa in prospettiva non copre testi né pulsanti.
- **Coerente:** stesse distanze, raggi, caratteri e colori in tutte le schede; un solo stile di pulsante; colori solo dalle variabili di `css/affollamento.css`.
- **Nessun errore visivo:** niente salti di layout quando cambia il padiglione scelto o arriva un avviso; niente bordi doppi; il vetro ha il suo ripiego senza `backdrop-filter`; con «Ferma animazioni» e con `prefers-reduced-motion` è tutto fermo.
- **Accessibilità (WCAG 2.2 AA):** contrasto del testo almeno 4,5:1; focus visibile; comandi di almeno 44 × 44 px; livelli mai solo con il colore; con lo zoom del browser al 200% non si perde niente.
- **Funziona come prima:** stessi testi, stessi livelli, aggiornamento ogni 60 secondi, nessun rimando all'accesso, nessun cookie; `bash prova.sh` dà `BUILD SUCCESS` con almeno 401 test e 0 falliti.
- **Nessun errore nella console** del browser, a parte i messaggi voluti per il `404` e per il server spento (`pagina-pubblica.md`).
- Il file `docs/lavoro-svolto/M9/rifinitura-frontend.md` c'è, con la tabella prima / dopo e le schermate alle cinque larghezze.
- La pull request è unita **entro martedì 8/12 sera** (al più tardi mercoledì 9/12 alle 9:00), perché M9 - T25 costruisce il pacchetto da `main`.
- Dopo il merge in `main` il ramo `m9-t27-rifinitura-del-frontend-della-pagina-pubblica` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** con l'API in locale apri `/` da una finestra privata; con gli strumenti del browser prova le cinque larghezze nei sei casi; poi zoom al 200% (Ctrl e +) a 1280 px; poi F12 → Rendering → `prefers-reduced-motion: reduce` e controlla che niente si muova; la scheda Console resta senza errori.

**Comandi di prova:** `bash prova.sh` da `api/arcade/`; e, dalla cartella del repository, `git grep -n -E "https?://" -- api/arcade/src/main/resources/static/index.html api/arcade/src/main/resources/static/css/affollamento.css api/arcade/src/main/resources/static/js/affollamento.js` non trova niente (nessuna risorsa da internet).

## Cosa NON fare

- Non cambiare testi, livelli o forma dei dati: sono di M9 - T21, M9 - T22 e M9 - T24.
- Non toccare `GET /api/affollamento`, la sicurezza, il connector, `css/arcade.css`, `css/tema-f.css`, le pagine interne e `mockup/sito/`.
- Non cambiare `js/affollamento.js` se non per un difetto che si vede; se lo fai, scrivilo nello storico e i test che c'erano restano verdi.
- Non usare librerie, font esterni o immagini da internet.
- Non ridisegnare la pagina: colori, ordine dei blocchi e mappa restano quelli decisi.
- Non pubblicare niente su Azure: lo fa M9 - T25. Letture e utenti di prova solo nel database locale.

## Dati

Non lavora sui dati del cliente: usa letture e un utente di prova nel database locale, tolti alla fine. Nelle schermate niente dati personali, solo livelli e nomi dei padiglioni.

## Consegna

- **Ramo:** `m9-t27-rifinitura-del-frontend-della-pagina-pubblica`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La home pubblica si legge bene da 320 a 1440 px, senza testi tagliati e con le regole di accessibilità`
- **Pull request:** titolo `M9 - T27 Rifinitura del frontend della pagina pubblica`. Nel testo scrivi la tabella prima / dopo in breve, le larghezze provate e cosa non hai potuto provare.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T27** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
