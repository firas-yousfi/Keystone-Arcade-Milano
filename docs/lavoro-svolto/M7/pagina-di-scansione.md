# M7 - T9 · Pagina di scansione

Autore: Vincenzo Angellotti (BID). Data: 25/11/2026. Prova sui telefoni: 26/11/2026.

Il personale dello stand apre la pagina sul telefono, inquadra il QR del biglietto del visitatore (o ne digita il codice) e la visita è registrata con l'ora del server. È la variante del personale (`docs/decisioni/2026-11-16-variante-pagina-di-scansione.md`), con le correzioni della Novità del 21/11 nella task. La pagina è `scansione.html`, nell'applicazione dell'API.

| Visita registrata | Permesso negato | Scelta dello stand | Rifiutata, tema scuro |
|---|---|---|---|
| ![Visita registrata](immagini/scansione-registrata.png) | ![Permesso della fotocamera negato](immagini/scansione-permesso-negato.png) | ![Scelta dello stand](immagini/scansione-scelta-stand.png) | ![Visita rifiutata, tema scuro](immagini/scansione-rifiutata-scuro.png) |

## Come si usa

1. Si apre `…/scansione.html?stand=P1-A12`: un segnalibro per stand sul telefono dello staff. Senza `stand` la pagina chiede il codice e lo ricorda su quel telefono. L'indirizzo vince sulla memoria. «Cambia stand» lo dimentica.
2. Si tocca «Attiva la fotocamera» e si inquadra il QR del biglietto. In alternativa si digita il codice stampato.
3. Si legge l'esito e si tocca «Prossimo biglietto».

| Risposta di `POST /api/visite` | Cosa legge lo staff |
|---|---|
| `201` | «Visita registrata», con stand, biglietto e ora del server |
| `200` | «Già registrata oggi»: non si conta due volte. Vale anche per il Family, che ha un codice solo: una visita per stand e giorno |
| `422` | «Visita non registrata», con il motivo del server (per esempio «il biglietto non è entrato oggi») |
| `404` | Lo stand non esiste: la pagina chiede di nuovo il codice dello stand |
| Nessuna risposta entro 10 secondi | «Il server non ha risposto»: la visita potrebbe non essere registrata, si riprova |

Un biglietto venduto in giornata e non ancora nel database dà `201` «registrata», come gli altri: va in quarantena (`Q-API-02`) e non conta come visita finché il biglietto non arriva.

## Se la fotocamera non parte

La pagina dice perché, in italiano, e mette il cursore nel campo del codice, che è sempre visibile.

| Cosa succede | Cosa dice la pagina |
|---|---|
| Permesso negato | Il permesso è negato e come si dà |
| Nessuna fotocamera | Non ne trova una |
| Fotocamera occupata | Forse la sta usando un'altra applicazione |
| Pagina aperta in `http` | La fotocamera funziona solo in `https` (o su `localhost`) |
| Browser senza fotocamera per le pagine, libreria non caricata | Lo dice |

Fuori da un contesto sicuro `navigator.mediaDevices` non esiste (MDN, «MediaDevices: getUserMedia()», consultata il 25/11/2026). La fotocamera si spegne quando la pagina è nascosta (telefono bloccato, altra scheda).

## I dati

- **Cosa parte:** `codice_stand`, `codice_biglietto` e `scansionato_da = stand`. Nessuna ora, nessun nome, nessuna email. Le immagini della fotocamera restano nel telefono e non si salvano.
- **Cosa resta sul telefono:** il codice dello stand scelto a mano, e nient'altro.
- **L'ora** registrata è quella del database. Quella mostrata è l'intestazione `Date` della risposta: il corpo non la contiene e il contratto non è cambiato. Mai l'ora del telefono.
- **Un QR che non è di un biglietto** non si manda e non si mostra. Senza questo controllo l'API lo accetterebbe (`201`) e lo salverebbe nel grezzo, anche se contenesse i contatti di una persona.
- **Anomalie:** nessuna da gestire nei file del cliente. Le chiamate rifiutate o da verificare le mette in quarantena l'API (`Q-API-01`, `Q-API-02`).

## Cosa c'è

| File | Cosa fa |
|---|---|
| `scansione.html`, `css/scansione.css`, `js/scansione.js` | La pagina. Da `js/api.js`, che non è cambiato, usa le chiamate e i messaggi |
| `js/librerie/jsQR.js`, `js/librerie/jsQR-LICENSE.txt` | jsQR 1.4.0, la libreria che legge il QR, e la sua licenza (Apache 2.0), copiate dal pacchetto npm senza modifiche |
| `api/arcade/.gitattributes` | Una riga: Git non cambia i fine riga di `jsQR.js`, che resta uguale all'originale |
| `PagineStaticheTest` | Le pagine pubbliche comprendono la scansione; una prova nuova controlla la libreria e la licenza |
| `api/arcade/LEGGIMI.md` | La pagina nell'elenco |

Impronta SHA-256 di `jsQR.js`: `bc40c8a15196236b2314db0856f72ca0b49980cd5413b8c852a7349f5fee0859`. L'impronta SHA-512 del pacchetto scaricato coincide con quella del registro npm.

Java dell'applicazione, migrazioni e contratto dell'API: nessuna modifica.

## Come l'ho provato

**Prove automatiche**, da `api/arcade/`: `bash prova.sh`. Esito del 25/11: 327 prove, 0 fallite. Una è nuova e una è estesa; le ho viste fallire tutte e due prima di scrivere la pagina.

**Nel browser**, su `http://localhost:8080` (contesto sicuro), sul PC, senza finestra e con profili temporanei. Il database era a parte (`arcade_scansione`, in Docker): migrazioni, poi gli adattatori di biglietteria, tornelli e commerciale, e un ingresso di prova di oggi per `T25000001` e per il Family `T25000011`.

| Browser | Fotocamera | Esito |
|---|---|---|
| Chrome 158 | Finta del browser, con un video del QR; permesso negato dal browser | 35 controlli su 35 |
| Edge 158 | Come Chrome | 35 su 35 |
| Firefox 160 | Il QR arriva da una tela al posto della fotocamera; permesso negato dal browser | 13 su 13 |

Le prove principali:

| Prova | Esito |
|---|---|
| QR di `T25000001` su `?stand=P1-A12` | «Visita registrata»; in `pulito.visita` una riga con `scansionato_da = stand` e l'ora del server |
| Stesso QR di nuovo; Family di nuovo | «Già registrata oggi» |
| Fotocamera ferma sul QR | Un solo invio finché non si tocca «Prossimo biglietto» |
| Permesso negato, poi codice digitato in minuscolo con spazi | Messaggio, poi «Visita registrata» |
| `T25000002`, non entrato oggi | Il motivo del server; quarantena `Q-API-01` |
| `T26000001`, non nel database | «Visita registrata»; quarantena `Q-API-02`, niente in `pulito.visita` |
| QR con un indirizzo web; un nome, un'email, un telefono digitati | Avviso; nessuna chiamata |
| Stand mancante, scritto male, senza trattino (`p1a12`), inesistente | Chiesto, spiegato, capito, richiesto |
| Cookie di una sessione senza token CSRF | La pagina prende il token e riprova una volta |
| Senza rete; pagina in `http` | Messaggio |
| Telefono da 375 px, chiaro e scuro | Nessuno scorrimento di lato |
| Richieste fuori dal server | Nessuna |

Fotocamera assente e fotocamera occupata sono simulate: ho fatto rispondere al browser quegli errori. La prova in Firefox ha trovato un errore nel pulsante «Prossimo biglietto», corretto; dopo la correzione ho rilanciato tutti e tre i browser.

Sul PC non si potevano provare una fotocamera vera, un telefono vero, Safari e la pagina in HTTPS: li prova la parte che segue.

**Sui telefoni**, il 26/11, sull'API vera in HTTPS<!-- solo team --> (`arcade-keystone-vera-…azurewebsites.net/scansione.html?stand=P1-A12`)<!-- fine solo team -->, sullo stand `P1-A12`, con la fotocamera vera.

| Controllo | Esito |
|---|---|
| iPhone, Safari: QR di `T26000001` | «Visita registrata» alle 19:50 (ora del server) |
| iPhone, Safari: QR di `T25000001` | «Visita non registrata: il biglietto non è entrato oggi» (`422`) |
| iPhone, Safari: fotocamera negata | La pagina spiega come ridare il permesso |
| iPhone, Safari: `T26000001` digitato a mano | «Visita registrata» alle 19:53 |
| Galaxy S25, Samsung Internet: QR di `T25000001` | `422`, come su iPhone |
| Galaxy S25, Samsung Internet: QR di `T26000001` | «Visita registrata» alle 19:58 |

`T26000001` è un codice inventato, non nel database: dà `201` e va in quarantena `Q-API-02`, come deciso il 21/11.<!-- solo team --> Le tre righe di prova (19:50, 19:53, 19:58) sono nella coda anomalie e le esclude l'ufficio: nessuna cancellazione a mano.<!-- fine solo team -->

| iPhone, registrata (19:50) | iPhone, rifiutata | iPhone, permesso negato |
|---|---|---|
| ![iPhone con Safari, visita registrata](immagini/iphone-safari-registrata.png) | ![iPhone con Safari, visita rifiutata](immagini/iphone-safari-rifiutata.png) | ![iPhone con Safari, permesso della fotocamera negato](immagini/iphone-safari-permesso-negato.png) |

| iPhone, codice a mano (19:53) | S25, registrata (19:58) | S25, rifiutata |
|---|---|---|
| ![iPhone con Safari, codice digitato a mano e visita registrata](immagini/iphone-safari-codice-a-mano.png) | ![Galaxy S25 con Samsung Internet, visita registrata](immagini/s25-samsung-registrata.png) | ![Galaxy S25 con Samsung Internet, visita rifiutata](immagini/s25-samsung-rifiutata.png) |

**Ancora non provato:** Android con Chrome, e sui telefoni una visita che conta davvero. Serve un passaggio accettato del giorno, che il simulatore non crea (rimanda le giornate del 2025): si prova in M8 - T7.

## Cosa ho deciso

<!-- solo team -->
- **La casella di M7 - T9 in `README-STATO.md` non si spunta nella prima pull request.** «Fatto quando» chiede due telefoni e due browser. La spunta è arrivata il 26/11, con un'altra pull request, dopo la prova su due telefoni sull'API in HTTPS.
<!-- fine solo team -->
- **Lo stand si digita.** `GET /api/stand` è solo per amministratore e commerciale, e nelle pagine non si scrivono codici di stand: non c'è un elenco da mostrare. Che lo stand esista lo dice la prima scansione.
- **Forma del codice: `T` e da 6 a 12 cifre**, con le minuscole e gli spazi sistemati. È un'ASSUNZIONE (vedi sotto).
- **jsQR 1.4.0**: un file solo, senza dipendenze e senza compilazione. Legge un'immagine e basta; la fotocamera la gestisce `scansione.js`. È ferma al 2021. Scartate: `BarcodeDetector` del browser (manca in Firefox e in Chrome su Windows, e in Safari è dietro un'opzione: MDN), `@zxing/browser` (441 kB minificata, legge molti altri codici), `qr-scanner` (deriva da jsQR, ferma al 2022).
- **Dopo una lettura la pagina si ferma** finché non si tocca «Prossimo biglietto»: così lo stesso QR non parte più volte.
- **`js/api.js` non cambia**, perché lo usano cruscotto e portale: `scansione.js` fa la sua chiamata per leggere `Date`.

## Cosa resta aperto

1. **Il formato dei codici 2026 è un'ASSUNZIONE.** Nel 2024 e nel 2025 tutti i codici (78.275) sono `T` e 8 cifre; per il 2026 nel repository non c'è niente. Va chiesto al cliente prima della consegna dell'11/12. Se cambia si corregge una riga (`FORMA_BIGLIETTO` in `js/scansione.js`) e si ripubblica; altrimenti la pagina rifiuterebbe i biglietti.
2. **Il limite alle chiamate.** `POST /api/visite` è aperta a chi conosce uno stand e un biglietto, e non ha un limite. M7 - T7 lo lasciava «da decidere con M7 - T9»: serve cambiare l'API, quindi decide il team.
<!-- solo team -->
3. **La demo: senza un ingresso di quel giorno la scansione dà `422`** («il biglietto non è entrato oggi»). M7 - T5 così com'è scritta non lo copre: rimanda gli ingressi del 19–21/12/2025, e le visite simulate sono anonime. Servono ingressi con la data della demo e `origine = simulatore`. **Provato il 25/11:** non basta la data. `POST /api/ingressi` con la data di oggi rifiuta `T25000001` («Codice biglietto sconosciuto», `Q-TOR-06`), perché i biglietti 2025 non sono dell'edizione più vicina, la 2026. Con un biglietto 2026 inventato nel database di prova, un abbonamento, l'ingresso è accettato e la visita è `201`; un giornaliero 2026 valido un altro giorno è rifiutato (`Q-TOR-07`). Quindi serve anche un biglietto 2026 di prova che valga quel giorno. M7 - T5 e M8 - T7 sono di Vincenzo, che decide la soluzione quando fa M7 - T5.
4. **Le visite di prova e della demo.** La pagina non manda `origine`, quindi una scansione fatta alla demo si salva come `reale`, nell'edizione 2026, e si vede nel portale. Dopo la demo va tolta, dal pulito e dal grezzo.
<!-- fine solo team -->
5. **Biglietto non nel database.** La risposta è uguale a quella di una visita valida, quindi la pagina non può dire allo staff che è «da verificare». Servirebbe un campo in più nella risposta.
6. **Biglietto non nel database scansionato due volte<!-- solo team --> (per M7 - T7, Alessio)<!-- fine solo team -->.** Lo stesso giorno dà due volte `201` e due righe in quarantena, invece di «già registrata oggi». Non conta nelle visite, ma raddoppia le righe nella coda anomalie.
