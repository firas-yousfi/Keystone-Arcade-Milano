# M9 - T24 · Pagina pubblica dell'affollamento

Autore: Vincenzo Angellotti (BID) · fatto il 7/12/2026 · ramo `m9-t24-pagina-pubblica-dell-affollamento`

## Cosa ho fatto

- **`index.html`** è la home pubblica: la variante F di M9 - T23 (`mockup/sito/variante-f.html`) senza la barra delle
  prove e senza i dati d'esempio. Dall'alto:
  - la riga di stato con «Ferma animazioni» e l'avviso del simulatore;
  - «Dove andare ora», la mappa dei tre padiglioni con i pulsanti P1/P2/P3 e il dettaglio;
  - la legenda;
  - sopra il piede, l'«Area riservata» con i quattro link di M9 - T15 (accesso, Gestione, portale, cruscotto), con la
    loro riga su chi li usa.
  Carica solo `css/affollamento.css` e `js/affollamento.js`, non `arcade.css`. La nota di T15 sulla pagina di
  scansione non c'è più: è per il personale degli stand, non per il pubblico.
- **`css/affollamento.css`** è `variante-f.css` così com'è, meno le regole della barra delle prove e dei link del piede,
  più due correzioni:
  - «Vai al contenuto» alto almeno 44 px (era 43);
  - il pallino della riga di stato che non si schiaccia quando il testo va a capo (`flex: none`).
- **`js/affollamento.js`** è `variante-f.js` come modulo, senza la barra delle prove:
  - chiama `GET /api/affollamento` all'apertura e poi ogni 60 secondi (`setTimeout` dopo ogni risposta, come
    `cruscotto.js`), con `giorno` e `origine` dell'indirizzo se ci sono;
  - di `api.js` usa solo `chiama` e `messaggioDi`: `chiama` non cambia mai pagina (il rimando all'accesso su un `401`
    sta in `cruscotto.js`), e nessuna risposta manda all'accesso.
- **Cosa mostra la pagina:**

  | Risposta | Cosa si vede |
  |---|---|
  | `200` reale | «LIVE · DATI DELLE hh:mm», i livelli |
  | `200` reale con `ora_dati` più vecchia di 15 minuti rispetto all'ora del browser (fiera chiusa) | «ULTIMI DATI DELLE hh:mm» e il riquadro «La fiera ora è chiusa o i dati non sono aggiornati.» con «Ultimo aggiornamento alle hh:mm.», senza mappa, livelli né «Dove andare ora» |
  | `200` simulatore (solo staff e amministratore) | «SIMULATO · DATI DELLE hh:mm» e l'avviso giallo «Anteprima con dati simulati, non è la situazione reale» |
  | `404` | «Oggi non ci sono ancora dati sull'affollamento» (con un `giorno` nell'indirizzo: «Per questo giorno non ci sono dati sull'affollamento»), senza mappa e senza «Dove andare ora»: mai padiglioni a zero |
  | altro errore, server che non risponde, con dati già a schermo | i livelli restano; la riga di stato dice «DATI DELLE hh:mm, NON AGGIORNATI · » e il motivo |
  | altro errore senza dati | «Adesso non riusciamo a leggere l'affollamento» con il motivo; la pagina riprova ogni minuto |

- **Il piede** dice «Questa pagina non usa cookie e non raccoglie dati personali.» e «ARCADE Milano · organizzato da
  Factory Studios». Un'icona vuota (`<link rel="icon" href="data:,">`) evita la richiesta a `/favicon.ico`, che non c'è
  e lasciava un `404` nella console.
- **Test**: in `AccessoTest` il test di T15 resta com'è (i quattro link), più tre test nuovi:
  1. `/index.html` ha la riga `viewport`, collega `css/affollamento.css` e `js/affollamento.js`, ha il testo
     dell'avviso, non collega `arcade.css` e non ha link a `#`; i due file rispondono `200`;
  2. `js/affollamento.js` chiama `/api/affollamento` e non contiene `accedi.html`, `PAGINA_DI_ACCESSO`,
     `location.replace`, `location.href` né `location.assign`;
  3. `/`, `/index.html`, il CSS e i due script, senza accesso, non scrivono cookie.
  In `AffollamentoTest` ho aggiunto un controllo: anche `GET /api/affollamento` senza accesso non scrive cookie. Così
  la frase del piede è provata (il cookie CSRF nasce solo sui percorsi `/web/`).
- **`api/arcade/LEGGIMI.md`**: la riga sulle pagine dice che `/` è la home pubblica con l'affollamento e l'area
  riservata.
- Non sono cambiati `GET /api/affollamento`, `GET /api/presenze`, la sicurezza, il connector né `arcade.css`.

## Come l'ho provato

**I test.** `bash prova.sh -Dtest='AccessoTest,AffollamentoTest,PagineStaticheTest'`: 34 test verdi. Poi
`bash prova.sh`: **398 test, 0 falliti, 0 errori** (395 prima di questa task, più i tre nuovi di `AccessoTest`).

**A mano, sull'API in locale** (`bash avvia.sh`, database `arcade` in Docker, mai Azure). Ho usato Chrome headless con
il protocollo DevTools e uno script fuori dal repository: larghezza emulata, schermate della pagina intera, chiamate
contate nella scheda di rete, server spento simulato rifiutando le chiamate a `/api/affollamento`.

**Le letture di oggi.** Nel database locale oggi non ci sono letture. Per il caso con i dati ho scritto in
`pulito.ingresso`, con uno script SQL fuori dal repository, letture con `fonte 'api'` e `id_evento` che comincia con
`T24-`:
- reali di oggi, 10 minuti prima: P1 400 su 14.000 (`regolare`), P2 3.000 su 4.200 (`affollato`), P3 2.100 su 2.300
  (`soglia_superata`);
- simulate del 20/12/2025 alle 11:00: P1 11.000 (`affollato`), P2 500 (`regolare`), P3 2.200 (`soglia_superata`).

Per l'anteprima ho creato con `crea-utente.sh` lo staff di prova `staff.t24` (dominio `esempio.test`) e gli ho cambiato la password
temporanea. Le password erano generate a caso in un file, mai scritte a schermo. Alla fine ho cancellato le 19.200
letture (`DELETE … WHERE fonte = 'api' AND id_evento LIKE 'T24-%'`), l'utente e il file. Il database locale è tornato
com'era: 102.746 letture reali, nessuna di fonte `api`, nessun utente. Per il caso della fiera chiusa ho spostato per
qualche minuto `kpi.parametro.chiusura` del database locale a mezz'ora prima e l'ho rimessa alle 19:00: alla fine
chiusura 19:00 e permanenza 240 minuti, come prima.

| Controllo | Esito |
|---|---|
| Senza letture di oggi, a 320, 360, 768 e 1280 px | «Oggi non ci sono ancora dati sull'affollamento», nessuna mappa, nessuno scorrimento orizzontale |
| Con le letture di oggi, da una sessione senza accesso, a 320, 360, 768 e 1280 px | «LIVE · DATI DELLE 17:30»; P1 `● regolare`, P2 `▲ affollato`, P3 `! pieno`; nessuno scorrimento orizzontale |
| Livello leggibile | testo del livello e dei pulsanti a 16 px |
| Comandi di almeno 44 × 44 px | nessun link o pulsante più piccolo, a tutte le larghezze |
| Zoom al 200% (1280 px che diventano 640) | nessuno scorrimento orizzontale |
| Aggiornamento | in due minuti tre chiamate a `/api/affollamento`, a 61 secondi l'una dall'altra, senza ricaricare la pagina; l'ora è passata da 17:30 a 17:35 da sola |
| Senza accesso, `/?origine=simulatore&giorno=2025-12-20` | dati reali di oggi, «LIVE», nessun avviso |
| Staff, `/?origine=simulatore&giorno=2025-12-20`, a 360, 768 e 1280 px | avviso giallo, «SIMULATO · DATI DELLE 11:00», P1 `▲ affollato`, P2 `● regolare`, P3 `! pieno` |
| Staff senza parametri | i dati reali di oggi |
| Staff, `/?giorno=2025-12-22` (nessuna lettura) | «Per questo giorno non ci sono dati sull'affollamento» |
| Fiera aperta: letture reali di 10 minuti fa | `ora_dati` 17:40, mappa e livelli visibili |
| Letture reali di 30 minuti fa | `ora_dati` resta 17:40 e la mappa si vede: con la permanenza di 4 ore quelle persone contano ancora, e `ora_dati` è il passo di 5 minuti di adesso. Queste letture da sole non fanno scattare la regola |
| Fiera chiusa: chiusura locale portata a 30 minuti prima (17:09, poi rimessa alle 19:00) | `ora_dati` 17:05; «ULTIMI DATI DELLE 17:05», «La fiera ora è chiusa o i dati non sono aggiornati.», «Ultimo aggiornamento alle 17:05.», nessuna mappa |
| Chiusura rimessa alle 19:00 con la pagina aperta | entro un minuto, senza ricaricare, la mappa torna: «LIVE · DATI DELLE 17:45» |
| Staff, anteprima del simulatore (dati delle 11:00 del 20/12/2025) | la regola dei 15 minuti non vale: avviso e mappa come prima |
| Server che non risponde con i dati a schermo | mappa e livelli restano; «DATI DELLE 17:35, NON AGGIORNATI · Non riesco a contattare il server. Controlla la rete e riprova.» |
| Server che non risponde all'apertura | «Adesso non riusciamo a leggere l'affollamento» con il motivo |
| Rimando all'accesso | in nessun caso: la pagina resta sempre su `/` |
| Cookie | senza accesso `document.cookie` è vuoto |
| I quattro link | `accedi.html`, `gestione.html`, `portale.html`, `cruscotto.html` rispondono `200` |
| Console del browser | con i dati, nessun errore. Restano solo i messaggi del browser per le risposte non riuscite, che qui sono volute: il `404` dell'API in un giorno senza dati e il rifiuto della connessione quando il server è spento |
| Tema | la pagina è solo scura (variante F) e si legge; il contrasto era già controllato in M9 - T23 |

Le schermate (nessun dato personale, solo livelli e nomi dei padiglioni):

| Caso | 360 px | 768 px | 1280 px |
|---|---|---|---|
| Dati reali di oggi | ![](immagini/pagina-pubblica-reale-360.png) | ![](immagini/pagina-pubblica-reale-768.png) | ![](immagini/pagina-pubblica-reale-1280.png) |
| Anteprima del simulatore con lo staff | ![](immagini/pagina-pubblica-simulatore-staff-360.png) | ![](immagini/pagina-pubblica-simulatore-staff-768.png) | ![](immagini/pagina-pubblica-simulatore-staff-1280.png) |
| Nessun dato oggi | ![](immagini/pagina-pubblica-nessun-dato-360.png) | ![](immagini/pagina-pubblica-nessun-dato-768.png) | ![](immagini/pagina-pubblica-nessun-dato-1280.png) |
| Fiera chiusa (dati più vecchi di 15 minuti) | ![](immagini/pagina-pubblica-chiusa-360.png) | | |
| Server che non risponde, con i dati a schermo | ![](immagini/pagina-pubblica-errore-con-dati-360.png) | | |
| Server che non risponde, all'apertura | ![](immagini/pagina-pubblica-errore-senza-dati-360.png) | | |

## Cosa ho deciso

Scelte confermate da Vincenzo il 7/12, prima di scrivere la pagina:

- **Il testo senza dati non ha date né ore:** «Quando la fiera è aperta qui vedi come sono i padiglioni, aggiornati ogni
  minuto.», al posto di «La fiera apre il 18 dicembre alle [ORA DI APERTURA]» del mockup. Così non invecchia e non
  dipende dall'edizione.
- **Il piede** perde i tre link a `#` (Privacy, Accessibilità, Contatti) e «P.IVA [P.IVA]» del mockup.
- **«Pieno»**: la pagina pubblica usa le parole della variante F. «Pieno» è lo stesso livello di `soglia_superata`
  nell'API e di «soglia superata» nel cruscotto dello staff (decisione di M9 - T21).
- **L'avviso** è quello della task, con la virgola: «Anteprima con dati simulati, non è la situazione reale» (il
  mockup aveva i due punti).

Regola chiesta da Vincenzo il 7/12, dopo la prima versione:

- **A fiera chiusa la pagina non consiglia dove andare.** Dopo la chiusura delle 19:00 `GET /api/affollamento` dà le
  presenze azzerate delle 19:00, e tutti i padiglioni risulterebbero «regolare». Per questo, se l'origine è `reale` e
  `ora_dati` è più vecchia di 15 minuti rispetto all'ora del browser (`VECCHI_DOPO_MS` in `js/affollamento.js`), la
  pagina nasconde mappa, livelli e «Dove andare ora». Mostra invece, nello stile del messaggio «nessun dato», «La fiera
  ora è chiusa o i dati non sono aggiornati.» e «Ultimo aggiornamento alle hh:mm.».
  - Con l'anteprima del simulatore (staff) la regola non vale.
  - La pagina continua a chiamare l'API ogni 60 secondi: appena arrivano dati freschi, la mappa torna.
  - L'API non è cambiata.
  - Durante la fiera `ora_dati` di oggi è il passo di 5 minuti di adesso, anche senza letture nuove: la regola scatta
    dopo la chiusura, oppure se l'orologio del telefono è avanti di più di 15 minuti.
  - Lo staff che apre un giorno passato reale (`/?giorno=2025-12-20`) vede lo stesso messaggio: quei dati non dicono
    dove andare adesso.

Altre scelte:

- **La grafica** parte da `mockup/sito/variante-f.*` così com'è: M9 - T27 (la rifinitura di Alessio) non è ancora
  unita. Le uniche modifiche al CSS sono le due correzioni sopra, segnate nel file.
- **Con un `giorno` nell'indirizzo** il `404` dice «Per questo giorno…»: allo staff che sceglie un giorno «Oggi»
  sarebbe sbagliato. Per chi non ha l'accesso il giorno è comunque oggi.
- **L'aggiornamento** riparte 60 secondi dopo ogni risposta, anche dopo un errore: la pagina si rimette a posto da sola
  quando il server torna.
- **Il piano B** (la grafica del SAL 1 con `arcade.css`, se il 9/12 F non è pronta) non è servito: F funziona. Lo
  decide comunque Firas.

## Cosa resta aperto

1. **Il CSS di M9 - T27.** Quando la rifinitura di Alessio è unita, il suo `variante-f.css` si riporta in
   `css/affollamento.css` (senza la barra delle prove), insieme alle due correzioni di questa task se T27 non le ha
   già. Lo stesso vale per eventuali ritocchi di testi o struttura in `variante-f.html` e `variante-f.js`.
2. **Privacy, Accessibilità, Contatti e P.IVA** si aggiungono al piede quando arrivano gli indirizzi e la partita IVA
   veri.
3. **La pubblicazione su Azure** è di M9 - T25: lì si riprova anche da un telefono vero.
4. **Non provati:** un telefono vero, Safari e Firefox, un lettore di schermo, il doppio clic da una finestra privata a
   mano (le prove sono in Chrome headless con una sessione nuova, che non ha cookie come una finestra privata).
5. **Il piede** dice che la pagina non usa cookie: è vero per chi non ha l'accesso. Lo staff entrato ha i cookie della
   sessione, che vengono dal login e non dalla home.
