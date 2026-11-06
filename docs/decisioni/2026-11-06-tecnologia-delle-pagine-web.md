# Come si costruiscono le pagine web (M7 - T3)

Preparata il 6/11/2026 per Firas Yousfi, scrivendo M7 - T3. Stato: `[DECISO]` il 6/11/2026: Firas ha scelto la **B** (sezione «Scelta»), come raccomandato. La scelta è di Firas (task M7 - T3, «lo sceglie Firas») e vale per M7 - T6 (cruscotto), M7 - T9 (pagina di scansione) e M7 - T10 (portale). Persone, ore e date delle task non cambiano.

## 1. La domanda

Le pagine web stanno nella stessa applicazione Spring Boot dell'API (`api/arcade/`, decisioni del 24/10 §2) e sono in italiano. Le pagine sono tre: il **cruscotto dello staff** (lo schermo unico che si legge da lontano), il **portale degli espositori** e la **pagina di scansione** sul telefono. Come si costruiscono: generate dal server a ogni richiesta, oppure file statici con JavaScript che chiamano l'API?

## 2. Cosa fanno le tre pagine

- **Cruscotto** (M7 - T6): numeri che cambiano ogni pochi secondi (`GET /api/presenze`), colori a soglie, ora dei dati. Una pagina generata dal server servirebbe solo il guscio: i numeri li deve comunque aggiornare JavaScript, perché lo schermo resta acceso tutto il giorno e non si ricarica a mano.
- **Portale** (M7 - T10): login, poi il grafico delle visite per ora con un selettore del giorno (`GET /api/espositori/me/visite`) e il riepilogo. Anche qui i dati arrivano da una chiamata all'API e il grafico lo disegna JavaScript.
- **Pagina di scansione** (M7 - T9): sul telefono, legge il codice del biglietto con la fotocamera e chiama `POST /api/visite`. È JavaScript dall'inizio alla fine.

Le tre pagine, cioè, chiamano già l'API con JavaScript. La grafica di partenza è nel mockup mostrato al cliente (`SAL 1/keystone-arcade-milano.html`): una pagina HTML con il suo CSS.

## 3. Le opzioni

| | **A · Pagine generate dal server** (Thymeleaf) | **B · Pagine statiche con JavaScript** | C · Un'applicazione JavaScript con framework (per esempio React) |
|---|---|---|---|
| Come funziona | Il server compone l'HTML con un motore di modelli; JavaScript aggiorna i numeri | File HTML, CSS e JavaScript in `api/arcade/src/main/resources/static/`, serviti così come sono; la pagina chiede i dati all'API | Come B, ma il codice si scrive in un framework e si compila |
| Cosa serve in più | Una dipendenza (il motore di modelli) e un secondo linguaggio di modelli da imparare | Niente | Node.js e una fase di compilazione nella build: strumenti da installare |
| La grafica del mockup | Va riscritta come modello | Si riusa: HTML e CSS del mockup con pochi cambi | Va riscritta in componenti |
| Login e CSRF | Il modello mette da solo il token nei moduli | La pagina legge il cookie del token e lo rimanda in un'intestazione (la ricetta della documentazione di Spring Security per le pagine JavaScript) | Come B |
| Prove | Il server compone la pagina: si prova anche l'HTML | Le chiamate dell'API si provano già con i test; la pagina è un file | Come B, più la prova del framework |
| Chi può metterci le mani | Chi sa Java e il motore di modelli | Chi sa HTML e JavaScript, quindi anche il BAD | Chi conosce il framework |

## 4. Raccomandazione: B

- **Non si guadagna niente dalle pagine generate dal server.** Le tre pagine mostrano dati che arrivano dall'API e cambiano nel tempo: l'HTML del server sarebbe un guscio, e il lavoro vero resta in JavaScript.
- **Si riusa la grafica del mockup** che il cliente ha già visto, invece di riscriverla in un linguaggio di modelli.
- **Zero strumenti in più.** Nessuna dipendenza nuova nel progetto, nessuna fase di compilazione, nessun Node.js da installare (regola «si installa solo dentro il progetto»).
- **La sicurezza non cambia.** I dati escono solo dalle chiamate dell'API, e le chiamate hanno i loro controlli di ruolo (M7 - T3); le pagine statiche sono pubbliche perché non contengono dati. Un espositore che apre a mano l'indirizzo di un'altra pagina vede solo il guscio, e le chiamate lo respingono.
- **Si cambia idea a basso costo.** Se un giorno una pagina dovesse essere generata dal server, il login e le chiamate dell'API non cambiano.

## 5. Cosa vuol dire per le task

- **Dove stanno le pagine:** `api/arcade/src/main/resources/static/`. L'API le serve così come sono: `accedi.html` (il login), `cruscotto.html`, `portale.html`, `scansione.html`. I file CSS, JavaScript e immagini stanno in `css/`, `js/` e `immagini/`: sono pubblici (`ConfigurazioneSicurezza`).
- **Come una pagina entra:** chiede `GET /web/sessione`. Con `401` mostra il login; il login manda `POST /web/login` (email e password, in un modulo) con l'intestazione `X-XSRF-TOKEN` presa dal cookie `XSRF-TOKEN`. La risposta dice ruolo e se la password è temporanea. Se lo è, la pagina chiede subito la nuova password con `POST /web/password`.
- **Come una pagina cambia qualcosa:** ogni `POST`, `PATCH` o `DELETE` porta `X-XSRF-TOKEN`. Una richiesta che non lo porta riceve `403`.
- **Se una chiamata risponde `401`:** la sessione è finita, la pagina torna al login.
- **Nessun dato nelle pagine.** Nessun numero, nome o email scritto nel file HTML: arriva tutto dalle chiamate.
- **La pagina di scansione non ha login.** Chiama `POST /api/visite` senza sessione: non ha il cookie di sessione e la CSRF non si applica. Se chi scansiona avesse anche una sessione aperta (per esempio lo staff che prova la pagina sullo stesso telefono), la chiamata vorrebbe il token come le altre.

## 6. Cosa resta aperto

- Il grafico (M7 - T10) può essere un piccolo `<canvas>` scritto a mano o una libreria JavaScript caricata dal progetto; lo decide chi fa la pagina, con la regola di non caricare nulla da indirizzi esterni a runtime.
- Le intestazioni di sicurezza per le pagine (per esempio una `Content-Security-Policy`) non sono in M7 - T3.

## Scelta

**Scelta:** B. Pagine statiche con JavaScript, servite dall'applicazione `api/arcade/` (Firas Yousfi, 6/11/2026).

Da fare dopo la scelta: M7 - T6, M7 - T9 e M7 - T10 costruiscono le loro pagine in `api/arcade/src/main/resources/static/`, come nella sezione 5. Le note «Novità del 6/11» nelle tre task lo dicono.
