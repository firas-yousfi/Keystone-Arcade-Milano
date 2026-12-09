# M9 - T30 · Link all'app commerciale dalla Gestione

Vincenzo Angellotti (BID) · 9/12/2026 · issue #345 · ramo `m9-t30-link-all-app-commerciale`.
Task: `docs/task/M9/M9-T30-link-all-app-commerciale.md`.

## In breve

Nella testata della pagina Gestione, accanto a «Esci», c'è un pulsante a pillola «Apri l'app commerciale (planimetria 3D)».
Apre l'app commerciale in una nuova scheda; l'indirizzo è il **link «Riproduci» dell'app ARCADE** di Power Apps. La home
pubblica non cambia. Firas ha dato il sì il 9/12, compresa l'**eccezione al congelamento di Azure** per ripubblicare
oggi.

## Cosa ho fatto

- **`static/gestione.html`**, una riga. Il link sta dentro `#chi`, tra il nome di chi è entrato e «Esci»:
  - classi `pulsante app-commerciale`: `.pulsante` è la pillola di `comune.css`, `app-commerciale` la usano il CSS e la
    prova, e nessuno script la legge;
  - `target="_blank"` e `rel="noopener"`: la scheda aperta non può comandare la Gestione;
  - `aria-label` «Apri l'app commerciale (planimetria 3D), si apre in una nuova scheda», che contiene esattamente il
    testo visibile (WCAG 2.5.3: chi usa i comandi vocali dice quello che vede);
  - il testo visibile è diviso in due `span` senza classi né id, «Apri l'app commerciale» e «(planimetria 3D)», così sui
    telefoni stretti va a capo solo lì.

  Lo script mostra `#chi` solo dopo l'accesso: chi non è entrato non vede il link. JavaScript, id, API e sicurezza non
  sono cambiati.
- **`static/css/gestione.css`**, 12 righe, solo per questa pagina:
  - la pillola non si stringe: se manca spazio va a capo il nome;
  - sotto i 640 px il nome sta su una riga sua e sotto ci sono il link e «Esci»;
  - il link cresce al massimo fino alla larghezza del suo testo, e va su due righe solo quando non c'è spazio.
- **`PagineStaticheTest`**, due prove nuove e un controllo cambiato (sotto).

## L'eccezione agli indirizzi esterni

La prova `lePagine_siApronoSenzaEntrare_eNonContengonoDati` vieta `http://` e `https://` nelle pagine statiche. Viene
dalla decisione sulle pagine web (`docs/decisioni/2026-11-06-tecnologia-delle-pagine-web.md`, M7 - T3): «non caricare
nulla da indirizzi esterni a runtime». Il link all'app non carica niente nella pagina, apre un'altra scheda. Per
questo, con il sì di Vincenzo del 9/12, l'eccezione è **stretta**:
- vale solo per `gestione.html`;
- vale solo per l'`href` del link con classe `pulsante app-commerciale`;
- vale solo se l'indirizzo comincia con `https://apps.powerapps.com/`.

Ogni altro `https://` resta vietato, anche nello stesso link o subito dopo. La prova
`lEccezioneDegliIndirizziEsterni_valeSoloPerPowerAppsNelLinkDellAppCommerciale` lo controlla con quattro casi:
- l'indirizzo di Power Apps nel link si toglie;
- un altro dominio nel link resta, anche se contiene `apps.powerapps.com/` più avanti;
- un link di Power Apps senza la classe `app-commerciale` resta;
- un altro `https://` dopo il link resta.

La prova `laGestione_apreLAppCommerciale_inUnaNuovaScheda_eLaHomeNo` controlla:
- che nella Gestione ci sia un solo link all'app;
- che punti a `https://apps.powerapps.com/play/`;
- che abbia `target="_blank"`, `rel="noopener"` e l'`aria-label`;
- che il testo visibile sia esattamente «Apri l'app commerciale (planimetria 3D)»;
- che `index.html` non abbia il link.

## Come l'ho provato

- **La testata da 320 a 1440 px:**
  - **Come:** `gestione.html` servita in locale e aperta con Chrome senza finestra, con lo script della pagina spento e
    `#chi` mostrato a mano; nessun utente e nessun database.
  - **Larghezze e nomi:** otto larghezze (320, 360, 390, 414, 600, 768, 1024, 1440), con il nome demo più lungo («Demo
    Approvatore (direttore commerciale)») e con uno corto.
  - **Prima della correzione del CSS:** il link era largo 297 px e non andava a capo. Fino a 414 px la pagina scorreva
    di lato, e a 600 px il testo usciva dalla pillola.
  - **Dopo, a tutte le larghezze:** nessuno scorrimento di lato e nessun testo fuori dalla pillola. Pillola alta 44 px
    (il bersaglio minimo).
  - **Da 320 a 390 px:** il nome su una riga, sotto il link su due righe («Apri l'app commerciale» / «(planimetria 3D)»)
    accanto a «Esci».
  - **Da 414 a 600 px:** il link è su una riga.
  - **Da 768 px in su:** con un nome corto tutto sta su una riga accanto al logo; con il nome lungo, fino a 1024 px
    escluso, nome, link ed «Esci» stanno su una riga sotto il logo.
  - Le schermate sono rimaste fuori dal repository.
- **Le prove:** `bash prova.sh package` (da `api/arcade/`) dà **405 test**, 0 falliti, 0 errori, 0 saltati, BUILD
  SUCCESS. Sono i 403 di M9 - T25 più le due prove nuove.
- **Il pacchetto:** `target/arcade-0.0.1-SNAPSHOT.jar`, **28.689.712 byte**, SHA-256
  `E2AA295CF4DAFCA919FF112701C2D934543EAFA77256952920323A5DB065381A`. Dentro ci sono:
  - `static/gestione.html` con il link e `static/css/gestione.css`;
  - `static/index.html`, `static/js/affollamento.js` e `static/css/comune.css`;
  - `regole-tornelli/03-regole.sql`.

  È costruito dal ramo di questa task, che parte da `main` al commit `cd45c35` (lo stesso del jar di M9 - T25) e cambia
  solo questa pagina.
- **La pubblicazione su Azure e i controlli online**, il 9/12, con l'ok di Firas:

  | Controllo | Esito |
  |---|---|
  | Deploy | 9/12 dalle 15:24:45 alle 15:26:56 ora italiana (14:24:45–14:26:56 UTC), fatto da Andrea Asselle (BAD): `RuntimeSuccessful`, 1 istanza riuscita e 0 fallite, sito `Running` |
  | `app.jar` letto da Kudu | 28.689.712 byte, SHA-256 `E2AA295CF4DAFCA919FF112701C2D934543EAFA77256952920323A5DB065381A`: uguale al jar costruito dal ramo |
  | Il jar di prima | quello di M9 - T25 (28.689.211 byte, SHA-256 `5DA1788F…BBF1`): Andrea Asselle ne tiene una copia per tornare indietro |
  | Pagine online | `/`, `/accedi.html`, `/gestione.html`, `/portale.html` e `/cruscotto.html` rispondono `200`; `/api/` risponde `401`, come prima |
  | Il link nella Gestione | dopo il login il pulsante «Apri l'app commerciale (planimetria 3D)» compare accanto a «Esci» e apre l'app ARCADE in una nuova scheda |

## Chi può aprire l'app

- Il link apre l'app di Power Apps. **Serve una licenza Power Apps**, e chi la apre deve essere un utente abilitato
  all'app nell'ambiente: senza, Microsoft chiede l'accesso e poi rifiuta. Vincenzo la licenza non ce l'ha.
- **Provato il 9/12 da Andrea Asselle**, con la sua licenza: il link si apre sull'app ARCADE e da lì si arriva alla
  Planimetria 3D.
- **Chi presenta l'11/12 deve essere un utente abilitato**, con la licenza, collegato sul PC della presentazione prima
  di cominciare.
- Il link si vede anche a staff ed espositori che aprono la Gestione e trovano «Questa pagina è per amministratori e
  commerciali.». Va bene così (Vincenzo, 9/12): l'app chiede comunque l'accesso Microsoft.

## La pubblicazione

Si pubblica il jar qui sopra, con il sì di Firas e la sua eccezione al congelamento del 9/12. Pubblica Andrea Asselle,
come per M9 - T25.

**Si pubblica il jar del ramo, non uno costruito da `main`.** La scheda della task chiedeva il jar costruito da `main` dopo
l'unione. Il 9/12 alle 14:44 **Firas ha dato l'ok a pubblicare quello già costruito dal ramo** (SHA-256 `E2AA295C…381A`),
senza ricostruirlo:
- il ramo partiva da `cd45c35`, il commit del jar di M9 - T25;
- dopo il jar nel ramo è entrata solo l'unione di M9 - T25 (`6833d72`), che cambia due file in `docs/` e niente di quello
  che va nel jar;
- quindi un jar costruito da `main` avrebbe lo stesso contenuto, e ricostruirlo non serve.

Pubblicato il 9/12 alle 15:26: l'esito e i controlli online sono nella tabella di «Come l'ho provato».

Per tornare indietro si ripubblica il jar di M9 - T25 (`docs/lavoro-svolto/M9/pagina-pubblica-online.md`).

## Cosa resta aperto

1. **Il controllo dello stato a fine deploy:** il comando `az` è andato in timeout mentre controllava lo stato
   (`BuildSuccessful` con 0 istanze). Riletto subito dopo, era `RuntimeSuccessful`. Nella prossima pubblicazione, se
   capita di nuovo, si rilegge lo stato prima di considerare il deploy fallito.
2. **Presentazione dell'11/12** (M9 - T19 e M9 - T20): chi presenta dev'essere un utente abilitato all'app con la
   licenza; da scrivere nelle istruzioni della demo.
3. **Il link dipende dall'app:** se l'app ARCADE si importa in un altro ambiente (`docs/lavoro-svolto/M9/trasloco.md`),
   il link «Riproduci» cambia e va aggiornato in `gestione.html`.
