# Rifinitura del frontend della pagina pubblica (M9 - T27)

Vincenzo Angellotti (BID), 8–9/12/2026, issue #317. Task: `docs/task/M9/M9-T27-rifinitura-del-frontend-della-pagina-pubblica.md`.

## In breve

La home pubblica (`/`, `index.html`) ha ora l'**aspetto del prototipo di Alessio**. Gli elementi sono:
- lo sfondo vivo;
- la testata con il gamepad, «ARCADE·MILANO» e un solo «Accedi»;
- la mappa 3D dei padiglioni, ognuno nella sua scatola di vetro;
- le schede P1/P2/P3 con la pillola piena del livello e la barretta;
- «Dove andare ora» e la legenda;
- i caratteri Orbitron, Chakra Petch e Press Start 2P, come file nel repository.

Il **comportamento** resta quello di M9 - T24:
- gli stessi dati di `GET /api/affollamento`;
- le stesse parole dei livelli;
- gli stessi sei casi;
- l'aggiornamento ogni 60 secondi;
- nessun cookie.

Durante la task anche le **cinque pagine interne** (accesso, Gestione, portale degli espositori, cruscotto, scansione)
hanno preso l'aspetto della home. La coerenza è garantita da un file solo, `css/comune.css`, che caricano tutte le pagine.

Il cambio di direzione è dell'8/12 sera (Firas e Vincenzo). La decisione è in
`docs/decisioni/2026-12-08-home-pubblica-come-il-prototipo-di-alessio.md`, con un «Aggiornamento del 9/12» per le
pagine interne. I 14 problemi trovati prima sulla variante F sono diventati i controlli da rifare sulla versione nuova:
**tutti e 14 sono risolti** (tabella sotto).

Provato nei sei casi a 320, 360, 768, 1024 e 1440 px:
- nessuno scorrimento orizzontale e nessun testo tagliato;
- contrasto minimo misurato **4,95:1** nella home e **5,46:1** nelle pagine interne;
- comandi di almeno 44 × 44 px e focus visibile;
- zoom al 200% senza perdite;
- animazioni ferme con «Ferma animazioni» e con `prefers-reduced-motion`;
- `bash prova.sh` verde, con 403 test.

## File toccati

| File | Cosa cambia |
|---|---|
| `static/index.html` | Struttura nuova: sfondo, testata con gamepad, «Ferma animazioni» e **Accedi** (unico link ad `accedi.html`), mappa, schede, «Dove andare ora» con la pillola del livello, legenda, area riservata con **tre** schede (Gestione, Portale degli espositori, Cruscotto dello staff), piede con le due frasi. Carica `css/comune.css` e poi `css/affollamento.css`. |
| `static/css/comune.css` | **Nuovo.** Le parti uguali in tutte le pagine (sotto, «Pagine interne»). |
| `static/css/affollamento.css` | Riscritto. Tiene solo quello che è della home: movimento dello sfondo, mappa, schede dei padiglioni, disposizione. Nessun colore scritto a mano: usa le variabili di `comune.css`. |
| `static/js/affollamento.js` | Solo la parte che disegna la pagina (sotto). La lettura dei dati e le regole sono quelle di T24. |
| `static/css/caratteri/` | Nuova: sette file `.woff2` (70 KB in tutto) e `OFL.txt`. |
| `static/css/tema-f.css` | Riscritto: riporta le variabili di `arcade.css` a quelle di `comune.css` e tiene solo gli adattamenti delle pagine interne (tabelle, moduli, grafici, cruscotto, portale, scansione). |
| `static/accedi.html`, `gestione.html`, `portale.html`, `cruscotto.html`, `scansione.html` | Solo l'aspetto: il collegamento a `comune.css` (prima di `tema-f.css`), lo sfondo della home (fermo, `aria-hidden`) e il logo della home (`<span class="logo">` con il gamepad); il nome della pagina resta accanto. |
| `src/test/.../AccessoTest.java` | Un test in più: i caratteri si leggono senza accesso, non scrivono cookie, la licenza c'è. Controllato anche che `comune.css` li dichiari senza puntare a internet, e che la home lo carichi senza cookie. |
| `src/test/.../PagineStaticheTest.java` | La home carica solo `comune.css` e `affollamento.css`. Le pagine interne caricano `arcade.css` per primo, poi `comune.css` e `tema-f.css` per ultimi, con lo sfondo e il logo della home. `comune.css` non ha animazioni e usa solo i `.woff2` del repository. `tema-f.css` non ha né animazioni né `url(`. |
| `api/arcade/contrasto-tema-f.mjs` | Legge i colori da `comune.css` e `tema-f.css` (anche le variabili che rimandano ad altre) e controlla le coppie nuove: pulsante magenta e pillole piene. |

I percorsi `static/` stanno sotto `api/arcade/src/main/resources/`.

Non toccati: `GET /api/affollamento` e le altre API, la sicurezza, `css/arcade.css`, i CSS delle pagine
(`cruscotto.css`, `gestione.css`, `scansione.css`), gli script delle pagine interne, `mockup/sito/` e l'app. Niente
Azure: letture e utenti di prova solo nel database locale.

## Prima / dopo

Le «prima» sono della variante F di M9 - T24 (commit `f79665e`); nel repository ci sono solo quelle che mostrano un
problema. Le «dopo» sono della versione nuova.

| # | Dove | Prima | Dopo |
|---|---|---|---|
| 1 | Sfondo | Le tre macchie non si vedevano: le copriva lo sfondo del `body`, e il vetro stava su un fondo piatto (`rifinitura-home-prima-fondo-coperto-360.png`; scoprendolo: `…-fondo-scoperto-360.png`) | Il `body` non ha sfondo: macchie, griglia e pallini si vedono a tutte le larghezze |
| 2 | Padiglione P3 scelto | «! pieno» sul fondo magenta del pulsante scelto: **4,14:1** (`rifinitura-home-prima-simulatore-staff-360.png`) | La scheda scelta ha il bordo e un alone del colore del padiglione e il fondo resta scuro. La pillola «! pieno» è bianca su rosso scuro: 5,46:1 |
| 3 | Pulsanti P1/P2/P3 | A 320 px il segno andava a capo da solo, «●» sopra «regolare» (`rifinitura-home-prima-reale-320.png`) | Pillola su una riga sola, segno e parola sempre insieme, a tutte le larghezze (misurato) |
| 4 | Mappa | A 320 e 360 px il blocco di P3 era tagliato a destra (`rifinitura-home-prima-reale-320.png`) | La misura degli stand si calcola dalla larghezza del riquadro (`cqi`): disegno sempre dentro il riquadro, scatole di vetro comprese, misurato alle cinque larghezze |
| 5 | Dettaglio del padiglione | Cambiando padiglione legenda e area riservata saltavano fino a 50 px (320, 360) | Il dettaglio riserva le righe del testo più lungo che può mostrare: un'altezza sola per ogni larghezza (fra 114 e 184 px), provata con tutti i nomi e tutti i testi; **nessun salto** e nessuno spazio in più |
| 6 | Testata | A 320 px «Area riservata» andava su due righe nella pillola (`rifinitura-home-prima-reale-320.png`) | In testata ci sono solo gamepad, logo, «Ferma animazioni» e «Accedi», su una riga da 300 a 1440 px (misurato a dieci larghezze); sotto i 600 px «Ferma animazioni» diventa un'icona da 44 × 44 px con il nome per i lettori di schermo |
| 7 | Pulsanti | Due stili (pillola e rettangolo da 12 px) | Uno stile solo, la pillola; «Accedi» è il pulsante pieno magenta |
| 8 | Schede | Raggi di 24, 18 e 14 px e distanze interne di 20, 16, 14 e 12 px | Tre misure: `--raggio` 22 px (schede), `--raggio-interno` 14 px, `--pillola`; una distanza interna per tutte le schede |
| 9 | Area riservata | Titoli dei link non allineati a 1024 e 1440 px (`rifinitura-home-prima-reale-1440.png`) | Contenuto allineato in alto, titoli sulla stessa riga |
| 10 | Piede | A 1440 px partiva 24 px più a sinistra della pagina (`rifinitura-home-prima-reale-1440.png`) | Piede centrato sulla stessa larghezza utile (1240 px) della pagina e della testata |
| 11 | Senza dati, fiera chiusa, errore senza dati | Messaggio e legenda affiancati con altezze diverse a 1024 e 1440 px (`rifinitura-home-prima-nessun-dato-1024.png`) | Due colonne uguali con la stessa altezza |
| 12 | Riga di stato | Con l'errore su più righe il pallino restava a metà (`rifinitura-home-prima-errore-con-dati-320.png`) | Pallino sulla prima riga |
| 13 | Vetro senza `backdrop-filter` | Il ripiego coprente valeva solo per alcune schede | Il ripiego (`@supports not (backdrop-filter …)`) vale per tutte; misurato forzandolo: nessun testo sotto 4,5:1 |
| 14 | Colori | Circa 25 colori scritti nelle regole | Zero fuori dalle variabili, che ora stanno in cima a `comune.css` (controllato con un comando sui file) |

![Prima, 320 px: segno a capo, P3 tagliato, «Area riservata» su due righe](immagini/rifinitura-home-prima-reale-320.png)

## Cosa è stato chiesto durante la task (8–9/12)

Dopo il cambio di direzione, guardando le schermate, Vincenzo ha chiesto:

1. **Via la striscia che scorreva sotto la testata.** Ripeteva i livelli delle schede e lo stato della riga di stato.
   Al suo posto non c'è niente: controllato che non resti spazio vuoto né salti.
2. **Il gamepad nella testata**, come nel prototipo: magenta con il bagliore, `aria-hidden="true"`. A 320 px logo e
   pulsanti restano su una riga.
3. **I padiglioni uguali al prototipo:**
   - ogni padiglione nella sua scatola di vetro 3D (tetto e quattro pareti, bordi e bagliore del suo colore: P1
     azzurro, P2 rosa, P3 viola), quello scelto più luminoso;
   - pillole dei livelli **piene**, con ●, ▲ e ! (schede, dettaglio, «Dove andare ora», legenda);
   - schede con il codice grande colorato, «Padiglione n» a destra, il nome, la pillola, la frase e la barretta a tre
     tacche.

   Il difetto del prototipo non è stato copiato: il titolo di «Dove andare ora» non esce mai dalla scheda (va a capo o
   si rimpicciolisce, provato con ogni testo possibile da 320 a 1440 px).
4. **La disposizione a rettangolo**: da 1000 px «Dove andare ora» e legenda a sinistra, padiglioni a destra, stessa riga
   in alto e stesso bordo in basso, con la legenda che si allunga. Sotto i 1000 px tutto in colonna. Provato nei sei
   casi: senza mappa (nessun dato, fiera chiusa, errore senza dati) sono due colonne uguali.
5. **Le pagine interne coerenti con la home**, garantito da un file comune (sotto).

## Cosa cambia nel JavaScript

`js/affollamento.js` cambia solo dove disegna. Restano quelli di M9 - T24:
- `caricaDati`;
- la regola della fiera chiusa (15 minuti);
- il `404`;
- gli errori con e senza dati;
- l'aggiornamento ogni 60 secondi;
- «Ferma animazioni».

Lo script continua a non contenere `accedi.html` né rimandi (`location`): il test di T24 lo controlla.

- **`costruisciMappa`** disegna una sola volta i tre padiglioni con la loro scatola di vetro (tetto e quattro pareti) e
  gli stand (5, 4 e 4 file), e li rifà solo se cambiano i codici dei padiglioni.
  - Le altezze degli stand variano con un generatore con seme fisso, così la mappa è la stessa a ogni aggiornamento e
    non «salta» ogni minuto.
  - Colore e altezza vengono dal livello del padiglione, che è l'unico dato: gli stand non sono stand veri e la mappa
    non mostra dati degli stand (lo dice anche la legenda).
  - Un clic su un padiglione della mappa lo sceglie, come la scheda.
- **«Dove andare ora»** mostra anche la pillola del livello del padiglione consigliato. Se sono tutti pieni, mostra
  «! Pieno».
- **Le schede P1/P2/P3 non si ricreano più** a ogni scelta e a ogni aggiornamento: si aggiornano al loro posto. Era un
  **difetto visibile di T24**: scegliendo un padiglione con la tastiera il pulsante spariva e il focus tornava
  all'inizio della pagina. Ora, dopo Invio o Spazio su P2, il focus resta su P2 con `aria-pressed="true"` (provato).
- Tolti `aggiornaStriscia` (la striscia non c'è più), `alto` da `LIVELLI` e `ombra()`, che servivano alla mappa di
  prima.

## Pagine interne: un file comune

Le cinque pagine interne (accesso; Gestione con le schede Listino, Utenti, Contratti, Indirizzi e Date; portale degli
espositori; cruscotto; scansione) hanno l'aspetto della home. Per garantirlo:

- **`css/comune.css`** contiene le parti uguali per tutte le pagine, prese dalla home:
  - variabili dei colori e caratteri (`@font-face`);
  - sfondo (macchie, griglia, pallini);
  - testata (fondo sfumato e riga sotto con il gradiente magenta → azzurro e il bagliore);
  - logo e schede in vetro (raggi, bordi, ombre);
  - pulsanti a pillola, pillole dei livelli piene e focus.

  Dove una pagina interna ha una sua classe per la stessa cosa, la classe sta **nella stessa regola** di quella della
  home, quindi l'aspetto non può essere diverso:
  - `.btn` e `.btn.sec` come `.pulsante` e `.pulsante.primario`;
  - le schede della Gestione e «Dati reali / Simulati» come i pulsanti, con la scelta attiva piena;
  - `.panel`, `.kp`, i numeri e i padiglioni del cruscotto e l'esito della scansione come `.vetro`;
  - gli stati del cruscotto (`.stato`) come le pillole dei livelli.
- **`css/affollamento.css`** tiene solo quello che è della home. **`css/tema-f.css`** tiene solo gli adattamenti delle
  pagine interne:
  - riporta le variabili di `arcade.css` a quelle di `comune.css` (un solo posto per ogni colore);
  - campi dei moduli e giorno tutti uguali (fondo scuro pieno, bordo, raggio, 44 px);
  - tabelle su fondo scuro pieno;
  - grafici e barre del cruscotto, barre e colonne del portale, esito e fotocamera della scansione.
- **Sfondo identico alla home ma fermo**: `comune.css` non ha animazioni, e il movimento della home sta in
  `affollamento.css`. Il testo è in Chakra Petch, titoli e numeri grandi in Orbitron.
- **Testata**: fondo, riga, logo e altezza (64 px) come nella home. Il contenuto resta allineato a quello della pagina
  (900 px, 1080 nella Gestione, tutta la larghezza nel cruscotto), come nella home dove testata e pagina sono larghe
  uguali. Allineandolo a 1240 px, il logo usciva dall'asse dei riquadri sotto. Confermato da Vincenzo il 9/12.

Non cambiano: script, id, classi lette dagli script, API, sicurezza, `arcade.css` e i CSS delle pagine.

**Problemi trovati con le misure e corretti:**
- **Cruscotto a 320 px**: i numeri in Orbitron, più larghi del carattere di prima, andavano a capo una cifra per riga e
  la pagina scorreva di lato. Ora un numero non va mai a capo; sul telefono i numeri in testa vanno uno per riga e la
  percentuale del padiglione scende sotto il numero.
- **Gestione, scheda Utenti, a 320 e 360 px**: la pagina scorreva di lato. Le etichette per i lettori di schermo dentro
  la tabella (assolute) uscivano dal riquadro che scorre. C'era già prima: ora il riquadro della tabella le tiene
  dentro (`position: relative`).
- **Campo «Cerca» dei contratti**: il suggerimento «contratto, stand o azienda» era tagliato. Ora il campo è largo
  abbastanza.

Verifica fianco a fianco a 1440 px, pagina per pagina: sfondo, riga della testata, logo, caratteri, schede, pulsanti e
pillole sono uguali alla home (`rifinitura-coerenza-home-e-<pagina>-1440.jpg`, nove schermate). Nelle schermate nome
ed email degli utenti di prova sono sfocati.

![La home e il cruscotto, 1440 px](immagini/rifinitura-coerenza-home-e-cruscotto-1440.jpg)

## Caratteri

I file `.woff2` sono quelli del prototipo, estratti senza modificarli (`css/caratteri/`), e li dichiara `comune.css`
per tutte le pagine. Autori e licenza sono stati letti dentro i file (tabella `name`) e scritti in `OFL.txt` con il
testo completo della SIL Open Font License 1.1:

| Carattere | Pesi | Copyright | Uso |
|---|---|---|---|
| Orbitron | 700, 900 | 2018 The Orbitron Project Authors (Reserved Font Name «Orbitron») | logo, titoli, P1/P2/P3, numeri grandi delle pagine interne |
| Chakra Petch | 400, 500, 600, 700 | 2018 The Chakra Petch Project Authors | testo di tutte le pagine |
| Press Start 2P | 400 | 2012 The Press Start 2P Project Authors (Reserved Font Name) | etichette della home («Dove andare ora», «Come leggere i livelli») |

La OFL permette di usarli e ridistribuirli dentro un'applicazione, con la licenza accanto. Non si vendono da soli e,
se modificati, non possono tenere il nome riservato. Noi non li modifichiamo. Nessun carattere si scarica da internet.

### Controllo delle lettere

Con uno script (fuori dal repository) ho raccolto tutte le lettere non ASCII scritte nelle sei pagine e nei loro
script (librerie escluse). Le lettere usate sono: « ² · » È à è ò ù – — … € ▲ ▶ ● ❚. Ognuna l'ho cercata nella tabella
`cmap` di ogni file:

| File | Ci sono | Mancano |
|---|---|---|
| `chakra-petch-400/500/600/700.woff2` | tutte le lettere accentate, « ² · » – — … € | ▲ ▶ ● ❚ |
| `orbitron-700/900.woff2` | le lettere accentate, – — … € | « ² · » ▲ ▶ ● ❚ |
| `press-start-2p-400.woff2` | tutte le lettere accentate, « ² · » – — … € | ▲ ▶ ● ❚ |

Le lettere che mancano il browser le prende dal carattere di sistema: le pile di caratteri finiscono con
`system-ui, sans-serif`. Quindi si vedono, con un disegno un po' diverso. Lo si vede nelle schermate: «● regolare»,
«▲ affollato», il punto di «ARCADE·MILANO», ▶ e ❚ di «Ferma animazioni». Il testo normale è in Chakra Petch, che ha
tutte le lettere, «²» di «m²» compreso.

## Coerenza fra home, pagine interne e app

| | Home pubblica | Pagine interne (`comune.css` + `tema-f.css`) | App Power Apps (T26) |
|---|---|---|---|
| Sfondo | macchie, griglia e pallini, che si muovono | **lo stesso**, fermo | fondo chiaro |
| Testata | fondo sfumato, riga magenta → azzurro con il bagliore, 64 px | **la stessa** (contenuto allineato alla pagina) | barra dell'app |
| Logo | gamepad magenta con il bagliore + «ARCADE·MILANO» in Orbitron 900, punto magenta | **lo stesso**, con accanto il nome della pagina | «ARCADE» (Lato) |
| Caratteri | Orbitron, Chakra Petch, Press Start 2P | Orbitron (logo, titoli, numeri grandi), Chakra Petch (testo) | Lato |
| Schede | vetro, raggio 22 px, bordo e ombra | **le stesse** (riquadri, numeri, padiglioni del cruscotto, esito della scansione) | schede dell'app |
| Pulsanti | pillola; principale pieno magenta con testo scuro | **gli stessi** (Entra, Salva…; «Esci», «Dati reali / Simulati» e le schede della Gestione, con la scelta attiva piena) | pulsanti dell'app |
| Pillole dei livelli | **piene**: verde e giallo con testo scuro, rosso scuro con testo bianco | **piene, le stesse** (stati del cruscotto) | testo colorato con il segno |
| Parole dei livelli | «● regolare», «▲ affollato», «! pieno», «Livello non disponibile» (legenda con la maiuscola) | «● regolare», «▲ affollato», «! soglia superata» | «● regolare», «▲ affollato», «! soglia superata», «livello non disponibile» |
| Segni | ● ▲ ! | ● ▲ ! | ● ▲ ! |
| Colori dei livelli | `#34E0A1`, `#FFC83D`, `#FF6A4D` (`#C3342D` sotto il bianco), `#B8AED0` | gli stessi | tema chiaro: verde `RGBA(46,139,78)`, ambra `RGBA(184,125,5)`, rosso `RGBA(195,52,45)` |
| Magenta | `#FF2E93`, `#FF7DBE` per i link e P2 | gli stessi | non c'è: l'accento è arancio scuro `RGBA(184,66,15)` |
| Colori dei padiglioni | `#18C8FF`, `#FF7DBE`, `#A98BFF` | gli stessi | non usati |
| Focus | bianco, 3 px | lo stesso | quello dell'app |
| Avviso dati simulati | barra gialla | — | barra ambra |

**Differenze che restano, e perché:**
- **«Pieno» contro «soglia superata».** È voluto: la pagina pubblica parla ai visitatori (M9 - T21 e T24), le pagine
  interne e l'app parlano allo staff. Stesso dato (`soglia_superata`), stesso segno e stesso colore.
- **Sfondo fermo nelle pagine interne.** Sono pagine di lavoro: si leggono tabelle e numeri, il movimento distrarrebbe.
- **L'app.** Ha il fondo chiaro: con i colori della home sul bianco il contrasto non arriverebbe a 4,5:1. Usa la stessa
  famiglia di colore per lo stesso livello. L'app non si tocca.

## Come l'ho provato

### I sei casi della home

Preparati come in M9 - T24, nel database **locale**: letture di prova con `id_evento` che comincia con `T27-`.

| Caso | Come | Cosa si vede |
|---|---|---|
| Dati reali | letture `T27-` di oggi, 5 minuti prima di adesso | «LIVE · DATI DELLE 02:05»; «Dove andare ora»: Padiglione 1, «● Regolare»; P2 e P3 «! pieno»; mappa con le tre scatole |
| Fiera chiusa | le stesse letture, con l'orologio della pagina 30 minuti avanti (dati più vecchi di 15 minuti) | «ULTIMI DATI DELLE 02:05», «La fiera ora è chiusa o i dati non sono aggiornati.», legenda; mappa e schede nascoste |
| Simulatore (staff) | `/?origine=simulatore&giorno=2025-12-20` con lo staff entrato | avviso giallo «Anteprima con dati simulati, non è la situazione reale», «SIMULATO · DATI DELLE 11:00», P1 affollato, P2 regolare, P3 pieno |
| Nessun dato | oggi senza letture: `404` | «IN ATTESA DEI DATI», «Oggi non ci sono ancora dati sull'affollamento», «Quando la fiera è aperta qui vedi come sono i padiglioni, aggiornati ogni minuto.», legenda |
| Errore con i dati | la seconda chiamata all'API fallisce (bloccata con gli strumenti del browser) | «DATI DELLE 02:05, NON AGGIORNATI · Non riesco a contattare il server. Controlla la rete e riprova.»; mappa e schede restano |
| Errore senza dati | la prima chiamata fallisce | «IN ATTESA DEI DATI», «Adesso non riusciamo a leggere l'affollamento», «Non riesco a contattare il server. Controlla la rete e riprova. La pagina riprova da sola ogni minuto.», legenda |

### Misure della home, alle cinque larghezze e nei sei casi

Le ho fatte con uno script che guida Chrome (fuori dal repository) e misura la pagina vera:

| Controllo | Esito |
|---|---|
| Scorrimento orizzontale | nessuno |
| Testi che escono dalla loro scheda, tagliati o sovrapposti | nessuno |
| Disegno della mappa dentro il suo riquadro | sì, scatole comprese, a tutte le larghezze (a 320 px: riquadro 250 × 217, disegno da 9 a 241 in larghezza) |
| Salti cambiando padiglione | nessuno |
| Titolo di «Dove andare ora» | mai fuori dalla scheda e mai una parola spezzata, con ogni testo possibile, da 320 a 1440 px |
| Disposizione da 1000 px | rettangolo: «Dove andare ora» e padiglioni allineati in alto, legenda e padiglioni in basso (differenza 0 px) |
| Comandi sotto 44 × 44 px | nessuno |
| Console | pulita, a parte i messaggi voluti del `404` e del server spento |
| Cookie senza accesso | nessuno |

### Accessibilità

- **Contrasto, misurato sui pixel.** Lo script nasconde ogni testo, fotografa lo schermo e prende il fondo **più
  chiaro** dietro ogni riga (sopra le macchie, con le animazioni ferme). Poi calcola il rapporto WCAG con il colore del
  testo. Così il «vetro» semitrasparente è misurato su quello che c'è davvero dietro.
  - **Home**, nei casi con dati: minimo **4,95:1** (la sigla «P2» sopra la mappa, a 320 px). La pillola «! pieno»
    (bianco su `#C3342D`) è 5,46:1. Forzando il ripiego senza `backdrop-filter`: nessun testo sotto 4,5:1.
  - Una prima misura aveva «Dove andare ora» a 4,64:1 a 1440 px: il gradiente della scheda era troppo chiaro sopra la
    macchia. L'ho scurito (`--consiglio`) e ho reso il vetro meno trasparente (`--vetro` 0,8).
  - Dopo il passaggio a `comune.css`, che cambia la testata, l'ho rimisurata senza dati a 320, 360 e 1440 px: minimo
    **5,46:1**.
  - **Pagine interne**, a 1440 e 320 px: accesso, cruscotto, scansione, portale e le cinque schede della Gestione, con
    gli utenti di prova. Nessun testo sotto la soglia; minimo **5,46:1** («! soglia superata» del cruscotto), pulsanti
    magenta 5,56–5,68:1.
  - `node contrasto-tema-f.mjs`: tutte le 23 coppie dei colori sopra il minimo.
- **Focus.** Con Tab nella home si passa, in ordine, per «Vai al contenuto», «Ferma animazioni», «Accedi», P1, P2, P3 e
  i tre link dell'area riservata. Il bordo bianco di 3 px si vede su tutti, anche nelle pagine interne. Invio e Spazio
  scelgono il padiglione e il focus resta lì.
- **Bersagli.** Il più piccolo è «Ferma animazioni» sul telefono: 44 × 44 px.
- **Livelli mai solo col colore.** Ogni livello ha parola e segno (schede, dettaglio, «Dove andare ora», legenda, stati
  del cruscotto). Nella mappa conta anche l'altezza degli stand.
- **Zoom al 200% a 1280 px.** Niente tagliato né sovrapposto, niente scorrimento orizzontale
  (`rifinitura-home-zoom200-1280.jpg`).
- **Animazioni.** «Ferma animazioni» le ferma tutte: da 35 in corso a 0. Il pulsante dice `aria-pressed="true"` e
  mostra ▶. Con `prefers-reduced-motion: reduce` non ne parte nessuna, a 360 e 1440 px (`rifinitura-home-ridotto-*.jpg`).
  Le pagine interne non ne hanno per costruzione.
- **Mappa sul telefono.** Non sta sotto un `backdrop-filter`, perché lo sfoco sopra il 3D è quello che sfarfalla.
  Scatole e stand si alzano una volta sola all'apertura. Sopra i 900 px di larghezza e i 600 di altezza la testata
  resta in alto con lo sfoco; sul telefono scorre con la pagina.

### Pagine interne, da 320 a 1440 px

Con tre utenti di prova creati con `crea-utente.sh` nel database locale (`staff.t27`, `amministratore.t27`,
`espositore.t27` sull'espositore ESP001, che ha visite nel 2025), a 320, 360, 768, 1024 e 1440 px:
- nessuna pagina e nessuna scheda della Gestione scorre di lato;
- nessun testo tagliato e nessun numero spezzato;
- logo e nome della pagina su una riga in tutte e cinque le testate.

### Test e comandi

- `bash prova.sh` da `api/arcade/`: **403 test, 0 falliti, BUILD SUCCESS**.
- I test di T15 (link della home) e di T24 (testi, script, niente cookie) sono rimasti verdi. Quelli sui CSS sono
  aggiornati come nella tabella «File toccati».
- `git grep -n -E "https?://"` su `index.html`, `css/comune.css`, `css/affollamento.css` e `js/affollamento.js`: non
  trova niente.

### Giro delle pagine

Con Chrome e la console aperta, con gli utenti di prova:

| Pagina | Cosa ho provato | Esito |
|---|---|---|
| `/` (home) | i sei casi | come sopra; console pulita, a parte il `404` e il server spento voluti |
| `accedi.html` | entrata con i tre utenti, cambio della password temporanea | porta al cruscotto, alla Gestione e al portale; senza accesso, in console il `401` di `/web/sessione`, come prima |
| `cruscotto.html` | «Dati reali / Simulati», cambio di giorno (20/12/2025) | i tre padiglioni con «● regolare», «▲ affollato», «! soglia superata» e l'avviso di soglia; con «Simulati» oggi l'API risponde `404` (nessun dato simulato oggi), come prima; il 20/12/2025 mostra i dati del giorno; console pulita |
| `scansione.html` | scelta dello stand P1-C01 | «Stand P1-C01»; la fotocamera non si può provare senza uno schermo vero |
| `portale.html` | stand, visite per giorno e per ora, scelta di un giorno | P1-C01, 3 giorni, 10 fasce orarie; console pulita |
| `gestione.html` | le cinque schede, contratti del 2025 | 110 contratti; nessuna azione che scrive dati; console pulita |

## Schermate

In `docs/lavoro-svolto/M9/immagini/`, in JPEG perché le PNG pesavano 19 MB:
- le 30 «dopo» della home (sei casi, cinque larghezze), `rifinitura-home-<caso>-<larghezza>.jpg`, con `<caso>` fra
  `reale`, `chiusa`, `simulatore-staff`, `nessun-dato`, `errore-con-dati`, `errore-senza-dati`;
- `rifinitura-home-zoom200-1280.jpg` e `rifinitura-home-ridotto-360.jpg` / `-1440.jpg`;
- le nove `rifinitura-coerenza-home-e-<pagina>-1440.jpg`: la home accanto a ogni pagina interna e a ogni scheda della
  Gestione;
- le «prima» con un problema, `rifinitura-home-prima-*.png` (sette).

Nelle schermate della home ci sono solo livelli e nomi dei padiglioni. In quelle delle pagine interne nome ed email
degli utenti di prova sono sfocati: nessun dato personale.

![Dopo, simulatore con lo staff, 1024 px](immagini/rifinitura-home-simulatore-staff-1024.jpg)

![Dopo, dati reali, 360 px](immagini/rifinitura-home-reale-360.jpg)

## Il database locale, prima e dopo

| | Prima della task | Con i casi di prova | Dopo la pulizia (9/12) |
|---|---|---|---|
| Letture reali (`pulito.ingresso`, fonte diversa da `api`) | 102.746 | 102.746 | **102.746** |
| Letture di fonte `api` | 0 | fino a 35.700 (`T27-`) | **0** |
| Utenti (`accesso.utente`) | 0 | 3 (`staff.t27`, `amministratore.t27`, `espositore.t27`) | **0** |
| Chiusura della fiera (`kpi.parametro`) | 19:00 | 19:00 | **19:00** |

## Cosa non ho potuto provare

- **Un telefono vero**: le larghezze sono quelle degli strumenti di Chrome. La mappa 3D va guardata su un telefono in
  M9 - T25, anche per lo sfarfallio.
- **Safari e Firefox**: solo Chrome. Il ripiego senza `backdrop-filter` è provato forzandolo in Chrome.
- **Un lettore di schermo**: ho controllato a mano nomi, ruoli, `aria-pressed`, `aria-hidden` sulla mappa e sullo
  sfondo, e l'ordine del focus.
- **La fotocamera della scansione**: senza uno schermo vero il browser non la apre.
- **I dati veri di Azure**: niente Azure in questa task (M9 - T25).

## Cosa resta aperto

1. **M9 - T25** porta la home nuova e le pagine interne su Azure e le guarda su un telefono vero.
2. Il piano B resta quello della decisione: la variante F di M9 - T24 (commit `f79665e`). Tornare indietro vuol dire
   anche togliere `comune.css` dalle pagine interne: stesso commit.
