# M9 - T31 · Rifinitura CSS del sito

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 3 |
| **Entro** | mercoledì 9/12, in serata (l'ora la dice Firas) |
| **Ramo** | `m9-t31-rifinitura-css-del-sito` |
| **Dipende da** | M9 - T27, M9 - T29, M9 - T30 |
| **Sblocca** | M9 - T4 |

## Obiettivo

Rifinire **solo con CSS** la grafica e gli effetti della home pubblica e delle cinque pagine interne (accesso, Gestione,
portale, cruscotto, scansione): scrollbar, ombre e bordi dei riquadri, effetti al passaggio del mouse, pulsanti, titoli e
l'ingresso della home. **Cambia solo l'aspetto: nessuna funzione cambia, JavaScript, Java e API non si toccano.**

A task finita il sito rifinito si pubblica su Azure. La pubblicazione non è di questa task: la fanno Andrea Asselle o
Andrea Comin, col sì di Firas. Il messaggio per loro è già scritto in fondo a questa scheda (sezione «Consegna»).

## Contesto

- Nessuna issue: la task nasce da una richiesta di Firas del 9/12.
- **Il punto di partenza.** La home è di M9 - T27, le pagine interne di M9 - T28 e M9 - T29, il link all'app commerciale
  nella Gestione di M9 - T30. Il sito è online su Azure dal 9/12 (M9 - T25 e M9 - T30). Questa è l'ultima rifinitura
  della grafica.
- **Chi carica cosa** (lo controlla `PagineStaticheTest`):
  - la home, `index.html`: `css/comune.css` e poi `css/affollamento.css`;
  - le cinque pagine interne: `css/arcade.css` per primo, poi il CSS della pagina (dove c'è), `css/comune.css` e per
    ultimo `css/tema-f.css`.

  Quindi `comune.css` arriva su tutte le pagine, `affollamento.css` solo sulla home, `tema-f.css` solo sulle interne.
- **Dove può stare il movimento (scelta di Firas del 9/12).** Il movimento, cioè `animation`, `transition` e
  `@keyframes`, può stare **solo in `affollamento.css`**, cioè nella home. `comune.css` e `tema-f.css` restano fermi, per
  due motivi:
  - due prove di `PagineStaticheTest` fanno fallire la costruzione se li trovano: `ilTemaF_eSoloScuro_eSenzaAnimazioni`
    (in `tema-f.css` niente `prefers-color-scheme`, `@keyframes`, `animation`, `transition`, `backdrop-filter`,
    `@import`, `url(`, indirizzi `http://` o `https://`) e `ilCssComune_eFermo_eUsaSoloCaratteriDelProgetto` (in
    `comune.css` niente `prefers-color-scheme`, `@keyframes`, `animation`, `transition`, `@import`, indirizzi, e
    **esattamente sette** `url()`, i file `.woff2` del progetto);
  - le decisioni dicono pagine interne ferme: `docs/decisioni/2026-12-07-tema-f-per-le-pagine-interne.md` («niente
    animazioni, niente macchie, niente `backdrop-filter`») e
    `docs/decisioni/2026-12-08-home-pubblica-come-il-prototipo-di-alessio.md` (`comune.css` non ha animazioni).

  Nelle pagine interne gli «effetti al passaggio del mouse» sono quindi **cambi immediati** di colore, bordo e ombra, e
  «l'ingresso delle pagine» è solo della home. Se serve altro, questa scelta non la cambi tu: si ferma e si chiede a
  Firas.
- **La home ha già «Ferma animazioni»** e la regola `prefers-reduced-motion` (in `affollamento.css`, la classe `fermo`):
  ogni movimento nuovo sta sotto quelle regole, e col pulsante premuto o con «riduci il movimento» del sistema le
  animazioni in corso devono essere **0**. La mappa 3D non sta mai sotto un `backdrop-filter`.
- **La Gestione ha il pulsante di M9 - T30.** Il link «Apri l'app commerciale (planimetria 3D)» usa `.pulsante` di
  `comune.css`: se ritocchi i pulsanti lo tocchi anche lui. M9 - T30 ha provato la testata da 320 a 1440 px, con il nome
  demo più lungo (storico: `docs/lavoro-svolto/M9/link-app-commerciale.md`): la ricontrolli.
- **Il congelamento di Azure.** Dopo le 12:00 di mercoledì 9/12 Azure non si cambia più fino all'11/12
  (`docs/decisioni/2026-12-07-ordine-di-m9-dall-8-al-10-12.md`); M9 - T30 ebbe un'eccezione di Firas, valida solo per il
  suo jar. **Decide Firas** se concederne una anche per il jar di questa task, e lo fa a task finita, dopo aver visto il
  risultato. Senza il suo sì non si pubblica e il messaggio non parte; cosa fare della pull request in quel caso lo
  decide lui.
- **Il contrasto** si misura come in M9 - T29: `node contrasto-tema-f.mjs` (da `api/arcade/`, legge i colori di
  `comune.css` e `tema-f.css`) e, sulle pagine vere, Chrome → strumenti per sviluppatori (F12) → menu `⋮` → «More tools» →
  «CSS overview» → «Capture overview» → «Contrast issues», che deve essere vuota su ogni pagina.

## Input

| Cosa | Dove |
|---|---|
| Le regole del team | `AGENTS.md` |
| Questa task | `docs/task/M9/M9-T31-rifinitura-css-del-sito.md` |
| I tre CSS da rifinire | `api/arcade/src/main/resources/static/css/comune.css`, `affollamento.css`, `tema-f.css` |
| La home e le cinque pagine | `api/arcade/src/main/resources/static/index.html`, `accedi.html`, `gestione.html`, `portale.html`, `cruscotto.html`, `scansione.html` |
| Le prove sui CSS | `api/arcade/src/test/java/it/keystone/arcade/PagineStaticheTest.java` (le due citate sopra) |
| Il calcolo del contrasto | `api/arcade/contrasto-tema-f.mjs` |
| Il riferimento grafico | `mockup/sito/variante-f.html` (doppio clic) e la home vera, `http://localhost:8080/` con l'API in locale |
| Le decisioni | `docs/decisioni/2026-12-07-grafica-della-pagina-pubblica.md`, `docs/decisioni/2026-12-07-tema-f-per-le-pagine-interne.md`, `docs/decisioni/2026-12-08-home-pubblica-come-il-prototipo-di-alessio.md` |
| Cosa hanno fatto le task di prima | `docs/lavoro-svolto/M9/rifinitura-frontend.md` (M9 - T27), `docs/lavoro-svolto/M9/rifinitura-pagine-interne.md` (M9 - T29), `docs/lavoro-svolto/M9/link-app-commerciale.md` (M9 - T30) |
| Come si costruisce, si pubblica e si controlla l'impronta | `docs/lavoro-svolto/M9/pagina-pubblica-online.md` (M9 - T25) |
| Come si avvia e si prova l'API | `api/arcade/LEGGIMI.md` |

## Cosa produrre

- Le modifiche a `comune.css`, `affollamento.css` e `tema-f.css`, e **solo** a quelli. Un colore nuovo si scrive come
  variabile; se è un colore di testo o di fondo, aggiungi la sua coppia in `coppie` di `contrasto-tema-f.mjs` (l'unico altro
  file di codice che puoi toccare).
- `docs/lavoro-svolto/M9/rifinitura-css-del-sito.md`: cosa hai cambiato in ogni file e perché, come l'hai provato (numero
  esatto dei test, contrasto minimo, animazioni in corso con «Ferma animazioni»), cosa resta aperto. Con le schermate
  prima e dopo in `docs/lavoro-svolto/M9/immagini/`, con nomi come `css-prima-home-360.png` e `css-dopo-home-360.png`. Gli
  utenti di prova si scrivono senza dominio (`admin.t31`): niente indirizzi email, nemmeno finti.
- Dopo l'unione: il jar costruito da `main`, con dimensione e SHA-256 scritti nello storico.
- Il messaggio per la pubblicazione (in «Consegna»), compilato con la dimensione e l'impronta del jar.

## Passi

Tutti i comandi partono dalla cartella del repository, in Git Bash.

1. **Controlla le task di prima.** In `docs/task/README-STATO.md` le righe di M9 - T27, T29 e T30 devono essere `- [x]`:

   ```
   git fetch origin
   git show origin/main:docs/task/README-STATO.md | grep -E "M9 - T(27|29|30)"
   ```

   Se una comincia con `- [ ]`, **fermati** e chiedi a Firas.
2. **Prendi il ramo.** Esiste già su `origin`, creato con questa scheda:

   ```
   git switch m9-t31-rifinitura-css-del-sito
   ```

3. **Avvia l'API in locale** con Docker Desktop acceso (`cd api/arcade`, `bash avvia.sh`) e apri `http://localhost:8080`. Le
   pagine si leggono all'avvio: **dopo ogni modifica al CSS ferma e riavvia**, poi ricarica con `Ctrl+F5`.
4. **Crea gli utenti di prova** per le pagine interne, solo nel database **locale**, come in M9 - T29 (passo d), con la
   sigla `t31` al posto di `t29`: prima conta gli utenti, poi `crea-utente.sh` in un terminale tuo, non attraverso
   l'assistente AI, perché mostra la password temporanea. Le password non si scrivono mai in chat, nei file o nello storico.
5. **Fai le schermate «prima»** a 360 e 1280 px: la home (con i dati), `accedi.html`, `scansione.html?stand=P1-A12`, la
   scheda «Listino» della Gestione, `portale.html`, `cruscotto.html` con il giorno `20/12/2025` e «Dati reali». **Niente dati
   personali:** le schede «Utenti» e «Contratti» della Gestione mostrano email e ragioni sociali, non fotografarle.
6. **Scrivi il piano e aspetta il sì.** Prima di cambiare il CSS scrivi cosa cambia in ogni file e perché, e fallo leggere
   ad Alessio: l'assistente AI aspetta il suo sì.
7. **Cambia il CSS** un file per volta, nell'ordine `comune.css`, `tema-f.css`, `affollamento.css`; dopo ognuno riavvia e
   guarda la home e le cinque pagine. Il movimento solo in `affollamento.css`.
8. **Controlla e lancia i test**, da `api/arcade/`:

   ```
   node contrasto-tema-f.mjs
   bash prova.sh
   ```

   Poi «Contrast issues» di Chrome su ogni pagina, il focus con `Tab` e `Maiusc+Tab`, «Ferma animazioni» e
   `prefers-reduced-motion` sulla home (nella console del browser `document.getAnimations().length` deve dare 0), e la
   testata della Gestione a 320 px.
9. **Fai le schermate «dopo»** a 320, 360, 768, 1280 e 1440 px, con nomi come `css-dopo-home-360.png`.
10. **Cancella gli utenti di prova** e controlla che il database sia com'era (M9 - T29, passo l, con `t31`).
11. **Storico, casella, commit e push** (messaggio e casella in «Consegna»). Controlla con
    `git diff --name-only origin/main`: solo i tre CSS, `contrasto-tema-f.mjs` se l'hai cambiato, e file in `docs/`.
12. **Dopo l'unione:** costruisci il jar da `main` (`bash prova.sh package` da `api/arcade/`, `target/arcade-0.0.1-SNAPSHOT.jar`),
    scrivi nello storico dimensione e SHA-256, compila il messaggio qui sotto. **Firas decide se concedere l'eccezione al
    congelamento**: solo col suo sì il messaggio va ad Andrea Asselle o ad Andrea Comin.

## Fatto quando

- Cambiano solo `comune.css`, `affollamento.css` e `tema-f.css` (e, se serve, `contrasto-tema-f.mjs`): `git diff --name-only
  origin/main` non elenca HTML, JavaScript, Java né altri CSS.
- Nelle pagine interne non c'è movimento: `comune.css` e `tema-f.css` non hanno `animation`, `transition` né `@keyframes`,
  e le due prove di `PagineStaticheTest` sono verdi senza essere state toccate.
- Da 320 a 1440 px, sulla home e sulle cinque pagine, nessun testo è sovrapposto o tagliato e non c'è scorrimento
  orizzontale; a 1280 px con lo zoom al 200% lo stesso.
- Il contrasto del testo è almeno 4,5:1 (3:1 per il testo grande e per i bordi dei campi): `node contrasto-tema-f.mjs`
  esce con 0 e «Contrast issues» di Chrome è vuota su ogni pagina.
- Il focus si vede su ogni elemento cliccabile con la sola tastiera. Sulla home nessun comando sotto 44 × 44 px; nelle
  pagine interne nessun bersaglio sotto 24 × 24 px.
- Sulla home «Ferma animazioni» e «riduci il movimento» del sistema portano a 0 le animazioni in corso; il pulsante dice
  `aria-pressed="true"`.
- La testata della Gestione a 320 px non scorre di lato e il pulsante «Apri l'app commerciale (planimetria 3D)» è ancora
  alto almeno 44 px e a capo solo dove c'è poco spazio.
- Le funzioni sono quelle di prima, provate a mano: l'accesso con la password giusta e sbagliata, le cinque schede della
  Gestione, il portale con il cambio del giorno, il cruscotto con «Dati reali» e «Simulati», la scansione con un codice
  scritto a mano, la home con il cambio di padiglione.
- `bash prova.sh` dà BUILD SUCCESS con almeno **405** test (quelli di M9 - T30) e 0 falliti; il numero esatto è nello
  storico.
- Lo storico `docs/lavoro-svolto/M9/rifinitura-css-del-sito.md` c'è, con le schermate prima e dopo.
- Gli utenti `*.t31` non sono più nel database locale.
- Dopo l'unione il ramo è cancellato, su GitHub e in locale (`git branch -d`, mai `-D`).

**Comandi di prova** (da `api/arcade/`):

```
node contrasto-tema-f.mjs
bash prova.sh
```

**Prova a mano:** con `bash avvia.sh` e gli utenti di prova, apri la home e ogni pagina interna a 320, 360, 768, 1280 e
1440 px; scorri tutto con `Tab`; passa il mouse su riquadri, pulsanti e link; premi «Ferma animazioni»; prova le funzioni
elencate sopra.

## Cosa NON fare

- Non toccare HTML, JavaScript (`static/js/`), Java, l'API, la sicurezza, i test esistenti, `arcade.css`, `cruscotto.css`,
  `gestione.css`, `scansione.css` e niente in `mockup/`. Non nascondere né spostare con `display` o `visibility` un elemento
  che uno script legge: sarebbe una funzione che cambia.
- Niente movimento in `comune.css` e `tema-f.css`: né `animation`, né `transition`, né `@keyframes`. Se ti sembra
  necessario, ti fermi e lo chiedi a Firas.
- Niente `backdrop-filter` nelle pagine interne (decisione del 7/12) e mai sopra la mappa 3D della home.
- Niente `url()` nuovi in `comune.css` (le prove ne vogliono esattamente sette) né in `tema-f.css`; niente caratteri
  scaricati da internet, immagini, librerie, `@import` o indirizzi `http://` e `https://`.
- Non togliere né indebolire «Ferma animazioni», `prefers-reduced-motion`, il focus bianco di 3 px, il contrasto minimo o
  i bersagli minimi.
- Non pubblicare su Azure: non è di questa task. La fanno Andrea Asselle o Andrea Comin col sì di Firas, mai durante una
  prova generale o una demo.
- Niente Azure per utenti e prove: solo il database locale.
- Niente dati personali nelle schermate; nello storico niente password, chiavi, indirizzi email né l'indirizzo di Azure.
- Non creare file di istruzioni per un assistente specifico né cartelle di configurazione suoi nel repository: le regole
  stanno solo in `AGENTS.md`. L'assistente AI non compare mai come autore: niente `Co-Authored-By` né «generated with»
  nel commit o nella pull request.

## Dati

Nessun dato nuovo. Le pagine leggono quello che c'è già nel database locale: le letture del 18–20/12/2025 per il
cruscotto e le visite del 2025 per il portale. Gli utenti di prova si creano al passo 4 e si tolgono al passo 10. Nelle
schermate non ci sono nomi, email o telefoni di contatti o visitatori.

## Consegna

- **Ramo:** `m9-t31-rifinitura-css-del-sito`, staccato da `origin/main` come in `AGENTS.md` (già creato e spinto).
- **Messaggio di commit** (una riga, in italiano, senza firme): `La home e le pagine interne hanno riquadri, pulsanti, titoli e scrollbar più curati, senza cambiare nessuna funzione`
- **Pull request:** titolo `M9 - T31 Rifinitura CSS del sito`. Nel testo: cosa cambia in ogni file, come si prova (i due
  comandi e le prove a mano) e le scelte fatte. Nessuna issue: se Firas ne apre una, in fondo `Closes #<numero>`.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M9 - T31** …` e aggiungi in fondo
  alla riga `· fatto il G/M` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale
  (regola 6 di `AGENTS.md`).

### Messaggio già pronto per la pubblicazione

Si manda a **Andrea Asselle o Andrea Comin** (chi dei due ha l'accesso ad Azure ed è libero) **solo dopo** che la pull
request è unita, il jar è costruito da `main` e Firas ha dato il sì, anche per il congelamento. Si compilano i tre segni
`<…>`; il resto resta com'è.

> Ciao Andrea, M9 - T31 (rifinitura CSS del sito) è unita in `main`. Firas ha dato il sì a pubblicarla il `<giorno e ora del
> sì di Firas>`, con l'eccezione al congelamento di Azure solo per questo jar. Puoi pubblicare su Azure il jar costruito da
> `main`?
>
> - **Il jar:** `target/arcade-0.0.1-SNAPSHOT.jar` (`bash prova.sh package` da `api/arcade/`), `<byte>` byte, SHA-256
>   `<impronta>`, come nello storico `docs/lavoro-svolto/M9/rifinitura-css-del-sito.md`.
> - **Prima di cominciare** tieni una copia del jar che gira ora, per tornare indietro (alla data di questa scheda è quello
>   di M9 - T30: 28.689.712 byte, SHA-256 `E2AA295C…381A`; controllalo da Kudu).
> - **Dopo il deploy:** `app.jar` letto da Kudu deve avere la stessa dimensione e lo stesso SHA-256; `/`,
>   `/accedi.html`, `/gestione.html`, `/portale.html` e `/cruscotto.html` rispondono `200` e `/api/` risponde `401`. Se il
>   controllo dello stato va in timeout, rileggilo prima di considerare il deploy fallito.
> - **Non pubblicare** durante una prova generale o una demo.
> - Quando hai finito scrivi a me e, se non sei tu, ad Andrea Comin: il jar del pacchetto di consegna (M9 - T2) va
>   aggiornato con questo, con dimensione e SHA-256, come dopo M9 - T25.
>
> Grazie!
