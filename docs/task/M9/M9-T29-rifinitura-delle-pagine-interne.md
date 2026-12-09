# M9 - T29 · Rifinitura delle pagine interne

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 3 (ASSUNZIONE dell'assistente AI, confermata da Firas il 7/12) |
| **Entro** | martedì 8/12, ore 20:00 (ultimo margine: mercoledì 9/12, ore 9:00) |
| **Ramo** | `m9-t29-rifinitura-delle-pagine-interne` |
| **Dipende da** | M9 - T28 |
| **Sblocca** | M9 - T25, M9 - T31 |

## Obiettivo

Rifinire l'aspetto delle cinque pagine interne (accesso, Gestione, portale, cruscotto, scansione) partendo da `static/css/tema-f.css`, perché siano belle, leggibili anche dal telefono e coerenti con la home pubblica (variante F). **Cambia solo l'aspetto: ogni funzione resta identica.**

## Contesto

- Issue #326.
- **Nota dell'8/12.** Anticipata da mercoledì ore 12 a martedì sera: M9 - T25 costruisce il pacchetto mercoledì e deve partire entro le 11:00, e il jar deve contenere questa rifinitura. Se alle 9:00 di mercoledì la pull request non è unita, scrivi a Firas: la rifinitura resta fuori dal pacchetto e si decide cosa tenere.
- **Cosa ha fatto M9 - T28** (storico in `docs/lavoro-svolto/M9/tema-f-pagine-interne.md`):
  - un file nuovo, `api/arcade/src/main/resources/static/css/tema-f.css`, caricato da ogni pagina interna **per ultimo**, dopo `arcade.css` e dopo `cruscotto.css`, `gestione.css`, `scansione.css`;
  - ridefinisce le variabili di quei file con i colori di F (`--bg`, `--surface`, `--soft`, `--line`, `--ink`, `--muted`, `--accent`, `--crit`, `--p1`…`--p3`, `--ok`, `--warn`, `--su-stato`), così le regole di `arcade.css` restano le stesse;
  - solo tema scuro (`color-scheme: dark`, anche con il sistema in tema chiaro);
  - caratteri di sistema (`system-ui`) per titoli e testo;
  - P1, P2 e P3 del cruscotto in azzurro, rosa e viola (le macchie di F);
  - focus bianco di 3 px su tutto;
  - niente animazioni e niente `backdrop-filter`;
  - `tema-f.css` è diviso in sezioni commentate: variabili, fondo e superfici, testo, moduli e pulsanti, tabelle, cruscotto, scansione, focus. Le modifiche vanno nella sezione giusta.
- **Le decisioni da leggere:** `docs/decisioni/2026-12-07-grafica-della-pagina-pubblica.md` e `docs/decisioni/2026-12-07-tema-f-per-le-pagine-interne.md` (che aggiorna la prima per le pagine interne).
- **Il riferimento grafico** è la variante F: `mockup/sito/variante-f.html` (si apre con un doppio clic) e la home vera, `http://localhost:8080/` con l'API avviata in locale.
- **Cosa ha visto T28 da rifinire** (sono spunti, il piano lo fai tu):
  - i pulsanti piccoli («Esci», «Scarica») sono alti 31 px: sopra i 24 px chiesti, ma sul telefono sono stretti;
  - la Gestione a 360 px ha moduli in riga che vanno a capo;
  - i titoli con `system-ui` sono più pesanti di quelli della home.
- **Il contrasto** si misura in due modi:
  1. `node contrasto-tema-f.mjs` (da `api/arcade/`): legge le variabili di `tema-f.css` e calcola il contrasto di ogni coppia testo/fondo; esce con 0 se sono tutte sopra il minimo. Solo Node, già installato con il progetto, senza librerie;
  2. sulle pagine vere, con Chrome: strumenti per sviluppatori (F12) → menu `⋮` → «More tools» → «CSS overview» → «Capture overview» → sezione «Contrast issues». Deve essere vuota su ogni pagina.

## Input

| Cosa | Dove |
|---|---|
| Le regole del team | `AGENTS.md` |
| Questa task | `docs/task/M9/M9-T29-rifinitura-delle-pagine-interne.md` |
| Il tema da rifinire | `api/arcade/src/main/resources/static/css/tema-f.css` |
| Le regole che il tema colora (da **NON** modificare) | `api/arcade/src/main/resources/static/css/arcade.css` |
| I CSS delle pagine (si possono ritoccare se serve) | `static/css/cruscotto.css`, `static/css/gestione.css`, `static/css/scansione.css` |
| Le cinque pagine | `static/accedi.html`, `static/gestione.html`, `static/portale.html`, `static/cruscotto.html`, `static/scansione.html` |
| Il calcolo del contrasto | `api/arcade/contrasto-tema-f.mjs` |
| Lo storico di T28, con le schermate e l'esito del contrasto | `docs/lavoro-svolto/M9/tema-f-pagine-interne.md` e `docs/lavoro-svolto/M9/immagini/tema-f-*.png` |
| Come si avvia e si prova l'API | `api/arcade/LEGGIMI.md` |

## Cosa produrre

- Le modifiche a `api/arcade/src/main/resources/static/css/tema-f.css`, nella sezione giusta; se serve, a `cruscotto.css`, `gestione.css`, `scansione.css`.
- Un colore nuovo si scrive **solo** come variabile nella sezione «Variabili» di `tema-f.css`. Se è un colore di testo o di fondo, aggiungi la sua coppia in `coppie` di `contrasto-tema-f.mjs` (con il minimo e dove si vede).
- `docs/lavoro-svolto/M9/rifinitura-pagine-interne.md`: cosa hai cambiato in ogni pagina e perché, come l'hai provato, cosa resta aperto. Con le schermate prima/dopo in `docs/lavoro-svolto/M9/immagini/`, con nomi come `rifinitura-prima-cruscotto-360.png` e `rifinitura-dopo-cruscotto-360.png`. Nello storico gli utenti di prova si scrivono senza dominio (`admin.t29`, non l'indirizzo): niente indirizzi email, nemmeno finti, perché il file va nel Word per il cliente.

## Passi

Tutti i comandi partono dalla cartella del repository, in Git Bash.

**a) Controlla che T28 sia finita.** In `docs/task/README-STATO.md` la riga di M9 - T28 deve essere `- [x] **M9 - T28** …`:

```
git fetch origin
git show origin/main:docs/task/README-STATO.md | grep "M9 - T28"
```

Se la riga comincia con `- [ ]`, **fermati** e chiedi a Vincenzo o a Firas.

**b) Crea il ramo** da `origin/main` e spingilo. Mai `git checkout -b`, mai lavorare su `main`:

```
git fetch origin
git switch -c m9-t29-rifinitura-delle-pagine-interne --no-track origin/main
git push -u origin m9-t29-rifinitura-delle-pagine-interne
```

**c) Avvia l'API in locale** con Docker Desktop acceso:

```
cd api/arcade
bash avvia.sh
```

Quando il terminale dice che l'applicazione è partita, apri `http://localhost:8080` nel browser: è la home pubblica, il riferimento grafico. Lascia il terminale aperto; per fermarla, `Ctrl+C` oppure `docker stop arcade-api`. Le pagine si leggono all'avvio: **dopo ogni modifica al CSS ferma e riavvia** `bash avvia.sh`, poi ricarica la pagina con `Ctrl+F5`.

**d) Crea gli utenti di prova**, solo nel database **locale** (`avvia.sh` usa quello di `db/`, mai Azure). Prima conta gli utenti che ci sono, per controllare alla fine che il database torni com'era:

```
cd db
set -a; . ./.env; set +a
docker compose exec -T db psql -At -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -c "SELECT count(*) FROM accesso.utente"
cd ..
```

Scrivi il numero nello storico. Poi, **in un terminale tuo, non attraverso l'assistente AI**, perché lo script mostra la password temporanea:

```
cd api/arcade
bash crea-utente.sh admin.t29@esempio.test "Prova T29" amministratore
bash crea-utente.sh staff.t29@esempio.test "Prova T29" staff
bash crea-utente.sh espositore.t29@esempio.test "Prova T29" espositore ESP010
```

Entra con ognuno da `http://localhost:8080/accedi.html` (meglio da tre finestre private diverse) e scegli una password nuova quando la pagina la chiede. Le password non si scrivono **mai** in chat, nei file o nello storico. `ESP010` ha visite nel 2025, quindi il portale mostra dei grafici.

**e) Fai le schermate «prima»** a 360 e 1280 px di ogni pagina:

- `accedi.html` (senza accesso);
- `scansione.html?stand=P1-A12` (senza accesso);
- `gestione.html`, scheda «Listino» (amministratore);
- `portale.html` (espositore);
- `cruscotto.html` con il giorno `20/12/2025` e «Dati reali» (staff).

In Chrome: F12 → icona del telefono («Toggle device toolbar», `Ctrl+Shift+M`) → larghezza `360` (poi `1280`) → `Ctrl+Shift+P` → scrivi «Capture full size screenshot» → Invio. Salva in `docs/lavoro-svolto/M9/immagini/` con nomi come `rifinitura-prima-portale-360.png`.

**Niente dati personali nelle schermate:** le schede «Utenti» e «Contratti» della Gestione mostrano email e ragioni sociali, quindi non fotografarle. Se ti serve una vista con un nome o un'email, copri quella parte con un riquadro pieno prima di salvare l'immagine, e scrivilo nello storico.

**f) Scrivi il piano e aspetta il sì.** Prima di cambiare il CSS scrivi il piano: cosa cambia in ogni pagina e perché, e in quale sezione di `tema-f.css`. Fallo leggere ad Alessio: l'assistente AI aspetta il suo sì.

**g) Cambia il CSS** come da piano: `tema-f.css`, e se serve `cruscotto.css`, `gestione.css`, `scansione.css`. Dopo ogni gruppo di modifiche riavvia l'API (passo c) e guarda la pagina.

**h) Controlla il contrasto e lancia i test:**

```
cd api/arcade
node contrasto-tema-f.mjs
bash prova.sh
```

`node contrasto-tema-f.mjs` deve finire con «Tutte le … coppie sono sopra il minimo.» (uscita 0). Poi, su ogni pagina, Chrome → «CSS overview» → «Contrast issues» vuota (vedi «Contesto»). `bash prova.sh` deve finire con `BUILD SUCCESS`: scrivi nello storico il numero esatto dei test della riga `Tests run: …, Failures: 0, Errors: 0, Skipped: 0`. Sono almeno **401**, quelli di M9 - T28.

**i) Fai le schermate «dopo»** delle stesse viste a **320, 360, 768, 1280 e 1440 px**, come al passo e), con nomi come `rifinitura-dopo-portale-320.png`.

**l) Cancella gli utenti di prova** e controlla che il database sia come prima:

```
cd db
set -a; . ./.env; set +a
docker compose exec -T db psql -At -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -c "DELETE FROM accesso.utente WHERE email LIKE '%.t29@esempio.test'"
docker compose exec -T db psql -At -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -c "SELECT count(*) FROM accesso.utente"
cd ..
```

Il `DELETE` deve dire `DELETE 3` e il conteggio deve essere quello del passo d). Ferma l'API (`docker stop arcade-api`).

**m) Scrivi lo storico, spunta la casella, fai commit e push:**

```
git add api/arcade/src/main/resources/static/css docs/lavoro-svolto/M9 docs/task/README-STATO.md
git status
git commit -m "Le pagine interne hanno la grafica F rifinita e leggibile anche da telefono"
git push
```

Aggiungi `api/arcade/contrasto-tema-f.mjs` solo se l'hai cambiato. In `git status` non deve comparire niente fuori da quello che hai cambiato tu.

## Fatto quando

- Da 320 a 1440 px nessun testo è sovrapposto o tagliato e non c'è scorrimento orizzontale, su tutte e cinque le pagine.
- Il contrasto del testo è almeno 4,5:1 (almeno 3:1 per il testo grande e per i bordi dei campi): `node contrasto-tema-f.mjs` esce con 0 e «Contrast issues» di Chrome è vuota su ogni pagina.
- Il focus si vede su ogni elemento cliccabile usando solo la tastiera (`Tab` e `Maiusc+Tab`), compresa la scelta «Dati reali / Simulati» del cruscotto.
- Ogni bersaglio da toccare (pulsanti, link, campi, scelte) è almeno 24 × 24 px.
- Ogni stato ha sempre la parola, non solo il colore (cruscotto: «● regolare», «▲ affollato», «! soglia superata»; scansione: «registrata», «rifiutata»).
- `bash prova.sh` è verde, con il numero esatto dei test nello storico (almeno 401).
- Le pagine funzionano come prima, provate a mano: l'accesso con la password giusta e sbagliata; le cinque schede della Gestione; il portale con il cambio del giorno; il cruscotto con «Dati reali» e «Simulati» e un giorno diverso; la scansione con un codice scritto a mano.
- Lo storico `docs/lavoro-svolto/M9/rifinitura-pagine-interne.md` c'è, con le schermate prima/dopo.
- Gli utenti `*.t29@esempio.test` non sono più nel database locale.

**Comandi di prova** (da `api/arcade/`):

```
node contrasto-tema-f.mjs
bash prova.sh
```

**Prova a mano:** con `bash avvia.sh` e i tre utenti di prova, apri ogni pagina a 320, 360, 768, 1280 e 1440 px; scorri tutta la pagina con `Tab`; prova le funzioni elencate sopra.

## Cosa NON fare

- Non toccare JavaScript (`static/js/`), Java, l'API, la sicurezza, i test esistenti, `css/arcade.css`, `index.html`, `css/affollamento.css`, `js/affollamento.js` e niente in `mockup/`.
- Nell'HTML non cambiare `id`, `name`, `for`, `aria-*`, `data-*`, `type`, `action`, `value` né le classi che gli script leggono o scrivono. Sono queste (cercate nei file `.js`):
  - `accedi.js`: gli `id` `avviso`, `modulo-entra`, `modulo-cambia`, `entra`, `cambia`, `senza-pagina`; `[type=submit]`, `[data-esci]`;
  - `cruscotto.js`: `pad`, `pad-numero`, `quota`, `stato`, `che-cosa`, `barra-capienza`, `grafico`, `numeri`, `soglia`, `vuoto`; `data-padiglione`, `data-stato`; `[name=origine]`;
  - `curve.js`: `fumetto`, `griglia`, `area`, `linea`, `limite`, `segno`, `forte`, `mirino`;
  - `gestione.js`: `scheda`, `azioni`, `destra`, `spento`, `note`, `edizione`, `riga-campi`, `spunta`; `data-sezione`, `data-solo-amministratore`; `aria-current`;
  - `portale.js`: `t`, `colonna`, `punta`, `nessun-dato`, `giorni`, `ore`;
  - `scansione.js`: `esito`, `registrata`, `rifiutata`; `[type=submit]`;
  - in tutte: ogni `id` letto con `elemento('…')` o `getElementById('…')`.

  Se un dubbio resta, cerca il nome con `grep -rn "nome" api/arcade/src/main/resources/static/js/`: se compare, non si cambia.
- Niente animazioni, macchie animate, `backdrop-filter`, caratteri scaricati da internet, librerie o installazioni: il test `ilTemaF_eSoloScuro_eSenzaAnimazioni` di `PagineStaticheTest` lo controlla per `tema-f.css`.
- Niente Azure: utenti e prove solo nel database locale.
- Niente dati personali nelle schermate: coprili o scegli viste senza.
- Non creare file di istruzioni per un assistente specifico né sue cartelle di configurazione nel repository: le regole stanno solo in `AGENTS.md`.
- L'assistente AI non compare mai come autore: niente `Co-Authored-By` né «generated with» nel commit o nella pull request.

## Dati

Nessun dato nuovo. Le pagine leggono quello che c'è già nel database locale: le letture del 18–20/12/2025 per il cruscotto e le visite del 2025 per il portale. Gli utenti di prova si creano al passo d) e si tolgono al passo l). Nelle schermate non ci sono nomi, email o telefoni di contatti o visitatori.

## Consegna

- **Ramo:** `m9-t29-rifinitura-delle-pagine-interne`, staccato da `origin/main` come al passo b).
- **Messaggio di commit** (una riga, in italiano, senza firme): `Le pagine interne hanno la grafica F rifinita e leggibile anche da telefono`
- **Pull request:** titolo `M9 - T29 · Rifinitura delle pagine interne`. Nel testo: cosa cambia in ogni pagina, come si prova (i due comandi e le prove a mano), le scelte fatte, e in fondo `Closes #326`.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T29** …` e aggiungi in fondo alla riga `· fatto il G/M` (la data vera).
- **Unione:** la fa Firas. Dopo l'unione cancelli il ramo su GitHub («Delete branch») e in locale (`git switch main`, `git pull --ff-only`, `git branch -d m9-t29-rifinitura-delle-pagine-interne`, mai `-D`).
