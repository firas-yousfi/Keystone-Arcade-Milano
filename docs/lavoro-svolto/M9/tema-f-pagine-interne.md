# M9 - T28 · Tema F per le pagine interne

Autore: Vincenzo Angellotti (BID) · fatto il 7/12/2026 · ramo `m9-t28-tema-f-per-le-pagine-interne`

## Cosa ho fatto

- **`static/css/tema-f.css`**, un file nuovo. Ogni pagina interna lo carica **per ultimo**: `accedi.html` e `portale.html` dopo `arcade.css`; `gestione.html`, `cruscotto.html` e `scansione.html` dopo il loro CSS. Ridefinisce in un `:root` senza media le variabili di `arcade.css`, `cruscotto.css` e `scansione.css`, quindi vince sia sul tema chiaro sia su quello scuro dei file caricati prima, e mette `color-scheme: dark`: le pagine sono scure anche con il sistema in tema chiaro. Le sezioni commentate (variabili, fondo e superfici, testo, moduli e pulsanti, tabelle, cruscotto, scansione, focus) sono il posto dove M9 - T29 rifinisce.
- **L'HTML** cambia solo per la riga `<link rel="stylesheet" href="css/tema-f.css">`. Script, API, sicurezza, `arcade.css`, `index.html` e `affollamento.css` non sono cambiati.
- **I valori:**

| Variabile | Prima (tema scuro di `arcade.css`) | Tema F |
|---|---|---|
| `--bg` | `#0E141A` | `#0D0720`, il fondo di F |
| `--surface` | `#17202A` | `#1C1238`, il «vetro» di F reso pieno |
| `--soft` | `#1F2A35` | `#2A1F4A` |
| `--line` | `#2A3541` | `#7A6E9E` (i bordi dei campi arrivano a 3:1) |
| `--ink` | `#E5EBF0` | `#F6F0FF` |
| `--muted` | `#98A5B1` | `#C9BEE3` |
| `--accent` / `--accent-strong` / `--on-accent` | `#F0733D` / `#F0733D` / `#0E141A` | `#FF2E93` / `#FF7DBE` / `#0D0720` |
| `--crit` | `#EC5B51` | `#FF6A4D`, il «pieno» di F |
| `--f-disp`, `--f-body` | Archivo, IBM Plex Sans (non installati: si vedevano Arial e Segoe UI) | `system-ui`, come la home |
| `--p1`, `--p2`, `--p3` | `#3DB2BC`, `#D873AF`, `#9B8EF2` | `#18C8FF`, `#FF7DBE`, `#A98BFF`: azzurro, rosa e viola delle macchie di F |
| `--ok`, `--warn` | `#4DB873`, `#E2AA33` | `#34E0A1`, `#FFC83D`: «regolare» e «affollato» di F |
| `--su-stato` | `#0E141A` | `#0D0720` |

- **Oltre alle variabili**, solo quattro regole:
  - il focus bianco di 3 px (`:focus-visible`);
  - il focus della scelta «Dati reali / Simulati» del cruscotto: bianco dentro il pulsante, con un anello scuro sotto, perché si veda anche sulla scelta attiva, che è chiara;
  - il riflesso del vetro come ombra interna su riquadri e numeri;
  - `accent-color` magenta sulle caselle di spunta.
- **Colori scritti a mano.** Ho cercato colori in CSS, HTML e JS:
  - gli script non ne hanno: `cruscotto.js` assegna `--colore: var(--p1…)` e il resto sono larghezze e posizioni;
  - nessuno stile inline nelle pagine;
  - l'unico colore fisso è il nero del riquadro della fotocamera (`scansione.css`), che resta.
- **`api/arcade/contrasto-tema-f.mjs`**: legge i colori da `tema-f.css` e calcola con la formula WCAG 2.2 il contrasto delle 19 coppie testo/fondo (e bordo/fondo) che le pagine usano. Solo Node, senza librerie; esce con 1 se una coppia è sotto il minimo.
- **Tre test nuovi** in `PagineStaticheTest`:
  - `lePagineInterne_caricanoIlTemaF_perUltimo`: `arcade.css` primo e `tema-f.css` ultimo, una volta sola, nelle cinque pagine;
  - `ilTemaF_eSoloScuro_eSenzaAnimazioni`: `color-scheme: dark`, niente `prefers-color-scheme`, `@keyframes`, `animation`, `transition`, `backdrop-filter`, `@import` né `url(`;
  - `laHomePubblica_nonUsaIlTemaDellePagineInterne`.

  In più, `tema-f.css` è entrato nell'elenco dei file pubblici senza dati e senza indirizzi esterni.
- La decisione `docs/decisioni/2026-12-07-tema-f-per-le-pagine-interne.md`, che aggiorna senza riscriverla la riga sulle pagine interne di `2026-12-07-grafica-della-pagina-pubblica.md`.
- **Le task:**
  - `M9-T28` e la task di Alessio, `M9-T29` (rifinitura delle pagine interne), con le loro righe in `README-STATO.md`;
  - in M9 - T25 «Dipende da» ora ha anche M9 - T28 e M9 - T29.
- **`api/arcade/LEGGIMI.md`**: la riga sulle pagine dice di `tema-f.css` e dello script del contrasto.

## Come l'ho provato

Tutto in locale: API con `bash avvia.sh`, database `arcade` in Docker. Niente Azure.

**Gli utenti di prova:**
- `admin.t28` (amministratore), `staff.t28` (staff) ed `espositore.t28` (espositore `ESP010`, che ha visite nel 2025), con indirizzi di prova del dominio `esempio.test`, creati con `crea-utente.sh`;
- le password sono generate a caso in un file della cartella temporanea, mai mostrate, e cancellate alla fine con gli utenti.

**Cosa c'era nel database:**
- il cruscotto ha usato le letture di prova di T24 già presenti (P1 regolare, P2 affollato, P3 oltre la soglia) e le letture reali del 20/12/2025;
- nessuna lettura nuova.

**Una cosa trovata e sistemata.** Il database locale non aveva la migrazione `V021__gestione.sql`, già in `main`: l'amministratore di prova non si poteva creare. L'ho applicata, con il sì di Vincenzo, con `bash applica.sh migrazioni/V021__gestione.sql`; lo schema locale ora è allineato a `main`.

**Come ho controllato.** Uno script Node fuori dal repository guida Chrome headless con il protocollo DevTools:
- entra con ogni ruolo e apre ogni pagina a 360 e 1280 px;
- fa la schermata della pagina intera;
- per **ogni testo visibile** prende il colore e lo sfondo effettivo, risalendo i genitori, e calcola il contrasto: minimo 4,5:1, oppure 3:1 per il testo grande;
- guarda se c'è scorrimento orizzontale e se ci sono errori JavaScript;
- scorre ogni pagina con `Tab` per vedere il focus.

Le schermate «prima» sono di `main`, con Chrome headless in tema chiaro (quello che vedeva chi ha il sistema in chiaro).

| Controllo | Esito |
|---|---|
| `node contrasto-tema-f.mjs` | 19 coppie su 19 sopra il minimo; la più bassa è il bordo dei campi sui riquadri, 3,82:1 (minimo 3); per il testo, il magenta sui riquadri, 5,08:1 |
| `accedi.html` (anche dopo una password sbagliata), 360 e 1280 px | prima: 0 testi sotto il minimo (il più basso 6,16:1); dopo: 0 (il più basso 10,02:1); niente scorrimento orizzontale |
| `scansione.html?stand=P1-A12`, 360 e 1280 px | prima 0 (5,48:1), dopo 0 (10,02:1); niente scorrimento |
| `gestione.html`, schede Listino, Contratti e Date, 360 e 1280 px | prima 0 (5,48:1), dopo 0 (10,02:1); niente scorrimento |
| `portale.html` (espositore `ESP010`), 360 e 1280 px | prima 0 (5,48:1), dopo 0 (10,02:1); niente scorrimento |
| `cruscotto.html` di oggi e del 20/12/2025 (dati reali), 360 e 1280 px | **prima: 2 testi sotto il minimo**, «● regolare» 4,27:1 e «▲ affollato» 3,52:1 (verde e ocra su bianco); **dopo: 0**, il più basso 6,95:1 («! soglia superata», scuro sul rosso); niente scorrimento |
| Errori JavaScript in console | nessuno, su tutte le pagine, prima e dopo |
| Le funzioni | accesso e cambio della password, schede della Gestione, portale con i grafici, cruscotto con le curve e l'avviso di soglia, scansione: tutto come prima |
| Focus con la tastiera | bianco, 3 px, su ogni elemento raggiunto con `Tab` in accesso, scansione, Gestione e portale. Nel cruscotto, «Dati reali» raggiunto con `Maiusc+Tab`: bordo bianco di 3 px dentro il pulsante, con l'anello scuro, e si vede sulla scelta attiva chiara |
| Bersagli | il più piccolo è «Esci» / «Scarica», 48 × 31 px: sopra 24 × 24 |
| Un difetto rimesso apposta | con `tema-f.css` prima di `gestione.css` in `gestione.html`, `lePagineInterne_caricanoIlTemaF_perUltimo` fallisce (`/gestione.html`, «expected: css/tema-f.css»); rimesso a posto |
| `bash prova.sh` | `Tests run: 401, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` (398 prima, più i 3 nuovi) |
| Pulizia del database locale | cancellati i 3 utenti `*.t28` (0 utenti in `accesso.utente`, come prima) e le 5.500 letture di prova di T24: 102.746 letture reali, nessuna di fonte `api` |

**Le schermate** sono in `immagini/`. Non mostrano nomi, email o telefoni di contatti o visitatori:
- le schede «Utenti» e «Contratti» della Gestione, che mostrano email e ragioni sociali, non le ho fotografate: la Gestione è sulla scheda «Listino»;
- nelle testate si vede solo il nome dell'utente di prova, «Prova T28»;
- il cruscotto di oggi mostra le letture di prova di T24.

| Pagina | Prima | Dopo |
|---|---|---|
| Accesso, 360 px | ![](immagini/tema-f-prima-accedi-360.png) | ![](immagini/tema-f-dopo-accedi-360.png) |
| Accesso, 1280 px | ![](immagini/tema-f-prima-accedi-1280.png) | ![](immagini/tema-f-dopo-accedi-1280.png) |
| Gestione, 360 px | ![](immagini/tema-f-prima-gestione-360.png) | ![](immagini/tema-f-dopo-gestione-360.png) |
| Gestione, 1280 px | ![](immagini/tema-f-prima-gestione-1280.png) | ![](immagini/tema-f-dopo-gestione-1280.png) |
| Portale, 360 px | ![](immagini/tema-f-prima-portale-360.png) | ![](immagini/tema-f-dopo-portale-360.png) |
| Portale, 1280 px | ![](immagini/tema-f-prima-portale-1280.png) | ![](immagini/tema-f-dopo-portale-1280.png) |
| Cruscotto, 360 px | ![](immagini/tema-f-prima-cruscotto-360.png) | ![](immagini/tema-f-dopo-cruscotto-360.png) |
| Cruscotto, 1280 px | ![](immagini/tema-f-prima-cruscotto-1280.png) | ![](immagini/tema-f-dopo-cruscotto-1280.png) |
| Scansione, 360 px | ![](immagini/tema-f-prima-scansione-360.png) | ![](immagini/tema-f-dopo-scansione-360.png) |
| Scansione, 1280 px | ![](immagini/tema-f-prima-scansione-1280.png) | ![](immagini/tema-f-dopo-scansione-1280.png) |

## Cosa ho deciso

- **`tema-f.css` per ultimo, non solo dopo `arcade.css`.** `cruscotto.css` e `scansione.css` definiscono variabili loro, anche nel tema scuro: per vincere su quelle il tema deve arrivare dopo tutti. Lo controlla il test.
- **Pulsanti chiari con il testo scuro** (15,78:1) e non magenta: il bianco sul magenta sarebbe 3,46:1, sotto 4,5:1. Il magenta resta per le colonne del portale, la scheda scelta della Gestione e le caselle.
- **`--line` più chiaro di prima** (`#7A6E9E`): serve anche da bordo dei campi, che deve arrivare a 3:1 sul fondo; le linee di griglia del cruscotto sono un po' più visibili.
- **Caratteri di sistema** (`system-ui`) e i tre colori delle macchie di F per i padiglioni: scelte di Vincenzo del 7/12.
- **Lo script del contrasto nel repository, il controllo con Chrome no:** lo script è piccolo, senza librerie, e lo riusa M9 - T29; il controllo headless resta fuori (scelta di Vincenzo del 7/12). In T29 il controllo sulle pagine vere si fa con la «CSS overview» di Chrome.

## Cosa resta aperto

- La rifinitura (spazi, pulsanti piccoli da telefono come «Esci», moduli in riga della Gestione a 360 px, peso dei titoli con `system-ui`) è di M9 - T29.
- Il cruscotto a 1920 × 1080, lo schermo vero dello staff, l'ho guardato solo a 1280 px: lo riguarda M9 - T29 o la prova generale.
