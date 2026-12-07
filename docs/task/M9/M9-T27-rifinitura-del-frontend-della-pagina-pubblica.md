# M9 - T27 · Rifinitura del frontend della pagina pubblica

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | martedì 8/12 |
| **Ramo** | `m9-t27-rifinitura-del-frontend-della-pagina-pubblica` |
| **Dipende da** | M9 - T23 |
| **Sblocca** | M9 - T24, M9 - T4 |

## Obiettivo

Rifinire il frontend della variante F di M9 - T23 (`mockup/sito/variante-f.html`, `variante-f.css`, `variante-f.js`), così M9 - T24 porta nella pagina vera una versione già pulita.

## Contesto

- Issue #317. Le ore sono una ASSUNZIONE dell'assistente AI: Firas le conferma.
- La grafica e le regole della variante F le ha decise il team, e Firas le ha confermate il 7/12 (`docs/decisioni/2026-12-07-grafica-della-pagina-pubblica.md`): marchio magenta `#FF2E93`, «vetro liquido» sopra tre macchie di colore, mappa dei padiglioni in prospettiva, solo tema scuro. Si rifinisce, non si ridisegna.
- Cosa c'è già e come è stato provato: `docs/lavoro-svolto/M9/prove-di-grafica.md` (M9 - T23), con le schermate a 375 e 1280 px e l'elenco di cosa non è stato provato (doppio clic a mano, lettore di schermo, telefono vero, Safari e Firefox, ripiego del vetro).
- Le pagine si aprono con un doppio clic: i dati d'esempio sono in `mockup/sito/esempio-affollamento.js`. In cima c'è la barra delle prove con tre scenari (oggi, un padiglione senza capienza, nessun dato) e l'interruttore «Dati simulati», che mostra l'avviso. Lo scenario resta nell'indirizzo (`#reale`, `#senza_capienza`, `#simulatore`, `#nessun_dato`).
- Niente librerie né font esterni. `css/arcade.css` resta alle pagine interne e non si tocca.
- I colori stanno come variabili in cima a `variante-f.css`: si usano solo quelle.

## Input

| Cosa | Dove |
|---|---|
| La variante da rifinire | `mockup/sito/variante-f.html`, `variante-f.css`, `variante-f.js`, `esempio-affollamento.js` |
| Cosa è già stato provato e cosa no | `docs/lavoro-svolto/M9/prove-di-grafica.md` |
| La decisione sulla grafica | `docs/decisioni/2026-12-07-grafica-della-pagina-pubblica.md` |
| I livelli e le loro parole | `docs/decisioni/2026-12-07-livelli-di-affollamento.md` (M9 - T21) |
| La forma dei dati | M9 - T22 (`docs/task/M9/M9-T22-api-pubblica-dell-affollamento.md`) |

## Cosa produrre

- Le modifiche a `mockup/sito/variante-f.*`, soprattutto al CSS.
- `docs/lavoro-svolto/M9/rifinitura-frontend.md`: cosa hai cambiato, con una tabella **prima / dopo** (un problema per riga: dove, cosa si vedeva, cosa hai cambiato), come l'hai provato, cosa non hai potuto provare e cosa resta aperto. Con le schermate a **320, 360, 768, 1024 e 1440 px** in `docs/lavoro-svolto/M9/immagini/`, richiamate nel file.

## Passi

1. Controlla che M9 - T23 sia unita e che `mockup/sito/variante-f.*` ci sia su `origin/main`. Se manca, fermati e chiedi.
2. Crea il ramo `m9-t27-rifinitura-del-frontend-della-pagina-pubblica` da `origin/main` e spingilo.
3. Apri `variante-f.html` con un doppio clic e guardala con gli strumenti del browser (F12, poi Ctrl+Shift+M) a 320, 360, 768, 1024 e 1440 px, in tutti gli scenari della barra delle prove e con «Dati simulati». Scrivi ogni problema nella tabella prima / dopo.
4. Correggi i problemi, soprattutto in `variante-f.css`. Ripeti il passo 3 dopo ogni gruppo di correzioni.
5. Fai le prove di accessibilità (sotto), poi le schermate.
6. Scrivi `docs/lavoro-svolto/M9/rifinitura-frontend.md`. Commit, push e pull request; avvisa Vincenzo (M9 - T24).

## Fatto quando

Ogni punto è provato a **320, 360, 768, 1024 e 1440 px**, in tutti gli scenari della barra delle prove e con l'avviso dei dati simulati:

- **Responsive:** nessuno scorrimento orizzontale; a 320 px tutto si legge senza zoom.
- **Nessun testo sovrapposto o tagliato:** titoli, etichette dei livelli, pulsanti P1/P2/P3, riga di stato e piede vanno a capo bene; niente esce dalla sua scheda; la mappa in prospettiva non copre testi né pulsanti.
- **Coerente:** stesse distanze, raggi, caratteri e colori in tutte le schede; un solo stile di pulsante; colori solo dalle variabili di `variante-f.css`.
- **Nessun errore visivo:** niente salti di layout quando cambia il padiglione scelto o arriva l'avviso; niente bordi doppi; il vetro ha il suo ripiego senza `backdrop-filter`; con «Ferma animazioni» e con `prefers-reduced-motion` è tutto fermo.
- **Accessibilità (WCAG 2.2 AA):** contrasto del testo almeno 4,5:1; focus visibile; comandi di almeno 44 × 44 px; livelli mai solo con il colore; con lo zoom del browser al 200% non si perde niente.
- **Nessun errore nella console** del browser.
- Il file `docs/lavoro-svolto/M9/rifinitura-frontend.md` c'è, con la tabella prima / dopo e le schermate alle cinque larghezze.
- Dopo il merge in `main` il ramo `m9-t27-rifinitura-del-frontend-della-pagina-pubblica` è cancellato, su GitHub («Delete branch») e in locale (`git branch -d`, mai `-D`): dopo `git fetch origin --prune`, `git branch -r` non lo elenca più. Se è ancora su `origin`, la task non è finita (regola 6 di `AGENTS.md`).

**Prova a mano:** apri `variante-f.html` con un doppio clic; con gli strumenti del browser prova le cinque larghezze in ogni scenario; poi zoom al 200% (Ctrl e +) a 1280 px; poi F12 → Rendering → `prefers-reduced-motion: reduce` e controlla che niente si muova; la scheda Console resta senza errori.

**Comando di prova:** `git grep -n -E "https?://" -- mockup/sito/` non trova niente (nessuna risorsa da internet).

## Cosa NON fare

- Non cambiare testi, livelli o forma dei dati: sono di M9 - T21 e M9 - T22.
- Non toccare i file della pagina vera (`api/arcade/src/main/resources/static/`): sono di M9 - T24.
- Non toccare `css/arcade.css`.
- Non usare librerie, font esterni o immagini da internet.
- Non ridisegnare la variante: colori, ordine dei blocchi e mappa restano quelli decisi.

## Dati

Non lavora sui dati del cliente: usa i dati d'esempio inventati di `mockup/sito/esempio-affollamento.js`. Nessun dato personale, nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m9-t27-rifinitura-del-frontend-della-pagina-pubblica`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `La variante F della pagina pubblica si legge bene da 320 a 1440 px, senza testi tagliati e con le regole di accessibilità`
- **Pull request:** titolo `M9 - T27 Rifinitura del frontend della pagina pubblica`. Nel testo scrivi la tabella prima / dopo in breve, le larghezze provate e cosa non hai potuto provare.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T27** …` e aggiungi in fondo alla riga `· fatto il …` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
