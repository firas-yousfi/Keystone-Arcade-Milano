# M8 - T13 · Istruzioni per avviare la demo (SAL del 4/12)

Autore: Firas Yousfi, con l'assistente AI. Data: 2/12/2026. File interno: non va nel Word. Nessuna password o chiave: le password dei
utenti `demo.*` le dà Alessio in privato, i valori delle variabili stanno in un file fuori dal repository.

La demo dura circa 7 minuti e la fanno **tre persone**: Babacar (Prima), Andrea Comin (Durante) e Albert Buche Spinu (Dopo). Firas non parla e decide il piano B; lo sconto lo approva Andrea Comin dal telefono (cambiato il 3/12: prima era Firas).
Chi parla, minuto per minuto, è in `speech-sal.md`; le istruzioni per chi porta il PC, con dentro il piano B senza rete di Vincenzo (`piano-b-senza-rete.md`), sono in `istruzioni-pc-demo.md`. In questo file c'è cosa preparare, in che ordine, e cosa fare se qualcosa non risponde.
`T` è l'ora in cui comincia il SAL.

## 1. Chi fa cosa

| Persona | Cosa fa |
|---|---|
| Firas Yousfi | Non parla. Decide se passare al piano B. Dà il sì per aprire un IP nel firewall di Azure. Guida i tempi e la logistica del giorno |
| Babacar Sy | Presenta la slide 4 e la fase «Prima» (la parte era di Andrea Asselle, passata a lui il 2/12). Usa l'app del back-office: deve poterla aprire con il suo account |
| Andrea Asselle | Non parla. Scrive in Gestione l'utente che approva. Accende e spegne l'allerta e fa la pulizia dei contratti di prova. Mostra a Babacar l'app prima delle prove |
| Andrea Comin | Presenta le slide 1, 2, 5 e 6, il saluto e la fase «Durante» (cruscotto, avvisi, scansione). Prepara il telefono per la scansione. **Approva** lo sconto dalla fase «Prima», dall'app Approvazioni con il suo utente: in Gestione è lui il direttore commerciale |
| Albert Buche Spinu | Presenta la slide 3, la fase «Dopo» (portale, Power BI, rinnovi) e la slide 7 |
| Vincenzo Angellotti | Fa partire e azzera il simulatore (può farlo anche da casa: non serve nella sala). Prepara il piano B in locale |
| Alessio Bonina | Dà le password degli utenti `demo.*` in privato |

## 2. Il giorno prima (3/12)

1. **Prove.** Una prova intera con slide e demo (12–15 minuti con il cronometro) e una in piano B senza rete. Nella prova si registrano tre video brevi dello schermo (Prima, Durante, Dopo) sul PC della demo: servono se qualcosa non risponde.
2. **Database pulito.** Controllo con `npm run demo -- --stato` (conta e non cambia niente): nel 2026 devono esserci solo i contratti `C2026-9001` e `C2026-9002`, nessun contratto 2027, nessun evento del simulatore. Allerta spenta, variabili vuote, le tre righe di stato dell'allerta a «non avvisato».
3. **Accessi.** Provare dal PC della demo il login di `demo.commerciale` (app), `demo.staff` (cruscotto) e `demo.espositore1` (portale), e che l'account di chi approva riceva le richieste in Approvazioni.
4. **PC.** Carico, cavo e adattatore per il proiettore, notifiche spente, schermo a 1920 × 1080, zoom del browser al 100%. Le slide in PDF e i tre video di riserva anche sul telefono.
5. **Piano B in locale** (Vincenzo): database e API sul PC della demo, con la fase 1 di `piano-b-senza-rete.md`, e una prova della fase 2 con il Wi-Fi spento davvero. Vedi la sezione 6.
6. **Rete.** Se si può, provare la rete della sede il giorno prima: vedi la sezione 4.

## 3. La mattina del 4/12: l'ordine

| Quando | Cosa | Chi |
|---|---|---|
| T − 90 min | PC acceso e collegato al proiettore e alla rete; schede aperte (sezione 5) | Firas |
| T − 70 min | **Prova della rete:** `node --env-file=<file variabili> demo/demo.mjs --stato` dalla cartella `caricamento/`. Se stampa i conteggi, il database risponde. Se dà errore o va in timeout: sezione 4 | Firas |
| T − 50 min | **Simulatore.** Da `caricamento/`: `node --env-file=<file variabili> simulatore/simula.mjs --giorno=2025-12-20 --velocita=5 --da=09:30 --a=14:00 --non-locale`. Dura 54 minuti | Vincenzo |
| T − 50 min | **Allerta.** `origineDiProva` = `simulatore`, `giornoDiProva` = `2025-12-20`, `sogliaDiProva` = `0,8` e flusso acceso. Gli avvisi arrivano ai 3 padiglioni circa 30 minuti dopo (a T − 21, T − 19 e T − 14) | Andrea Asselle |
| T − 25 min | Due passaggi di oggi per la scansione: `POST /api/ingressi` con la chiave dei varchi, `S-PROVA-1` / `T25000001` e `S-PROVA-2` / `T25000002`, varco `P1-Nord`, esito `OK`, `origine = simulatore` (come in M8 - T7, passo 3) | Vincenzo |
| T − 25 min | **Approvatore.** In Gestione, `direttore_commerciale` è l'utente di chi approva (Andrea Comin, messo il 3/12: si controlla soltanto che ci sia ancora). Sul suo telefono c'è l'app Approvazioni e la casella aperta | Andrea Asselle, Andrea Comin |
| T − 20 min | Login in tutte le schede. Cruscotto: giorno 20/12/2025 e «Simulati», oppure l'indirizzo con `?giorno=2025-12-20&origine=simulatore` | Andrea Comin |
| T − 15 min | Telefono per la scansione: pagina `scansione.html?stand=P1-Z91`, fotocamera consentita; il QR di `T25000001` su un secondo schermo o stampato | Andrea Comin |
| T − 10 min | Prova secca di 1 minuto: cruscotto con 19.243, portale con 1.102 visite, Power BI aperto **senza premere «Aggiorna»** | Firas |
| T − 5 min | Silenzio notifiche, slide 1 in presentazione, schede in ordine | tutti |

Il simulatore, a T, ha già finito la giornata fino alle 14:00: il cruscotto mostra il picco del giorno, **19.243 alle 13:30**. Il numero chiave è quello.

## 4. La rete: scuola, poi hotspot

Il simulatore e Power BI Desktop si collegano **direttamente** al database di Azure. Il firewall del database accetta i servizi Azure e tre indirizzi della scuola (provati il 18/11: 10 collegamenti su 10). Cruscotto, portale, scansione e app passano dall'API e non dal firewall: servono solo internet. Per il 4/12 la rete della sede non è verificata.

1. **Rete della sede.** Prova di T − 70 min. Se risponde, si va avanti.
2. **Hotspot del telefono.** Se non risponde (blocco della rete o un indirizzo non fra i tre), collega il PC all'hotspot e rifai la prova. L'hotspot supera un blocco della rete, ma il suo indirizzo pubblico **non** è nel firewall: va aperto prima.
3. **Aprire l'IP dell'hotspot** (solo con il sì di Firas; lo fa chi ha accesso ad Azure, per esempio Andrea Comin o Andrea Asselle). Si legge l'indirizzo pubblico del PC su un sito che lo mostra e si aggiunge una regola al server `arcade-keystone-pg` del gruppo `arcade-keystone`, dal portale (rete → aggiungi indirizzo) o con `az postgres flexible-server firewall-rule create`. L'indirizzo cambia a ogni connessione: si apre la mattina stessa. **A fine SAL la regola si toglie.**
4. **Se nemmeno così:** il simulatore parte dal PC di Vincenzo e il resto della demo funziona senza il database diretto; Power BI si mostra con i dati già salvati (sezione 7).

## 5. Le schede e gli schermi

Il PC lo guida chi parla: ci si scambia il posto fra una fase e l'altra. Staff ed espositore si collegano allo **stesso indirizzo**: nello stesso browser il secondo login prende il posto del primo. Usa due profili del browser, oppure una finestra privata per il portale.

| # | Cosa | Utente |
|---|---|---|
| 1 | Slide (PowerPoint, presentazione) | |
| 2 | App del back-office (Power Apps) | `demo.commerciale` |
| 3 | Cruscotto: `cruscotto.html` | `demo.staff` |
| 4 | Portale: `portale.html`, **finestra privata** | `demo.espositore1` |
| 5 | Power BI Desktop: pagina del confronto 2024–2025, **senza «Aggiorna»** | |
| 6 | Casella con i 3 avvisi dell'allerta (può stare sul telefono) | |
| Telefono 1 | `scansione.html?stand=P1-Z91` | |
| Telefono 2 (Andrea Comin) | Approvazioni e casella | l'utente di chi approva |

## 6. Piano B: senza rete o con Azure che non risponde

**Regola dei 30 secondi.** Se un passo non risponde in 30 secondi, chi sta parlando dice «passiamo alla registrazione», si manda il video della fase e si riprende dalla fase dopo. Firas decide.

- **Livello 1: una cosa non risponde** (un flusso, l'app). Si mostra il video di quella fase.
- **Livello 2: internet o Azure non vanno.** Database e API in locale, in Docker, preparati da Vincenzo con la procedura di `piano-b-senza-rete.md` (provata da zero il 2/12). Le pagine sono su `http://localhost:8090`: `accedi.html`, `cruscotto.html`, `portale.html`, `gestione.html`, `scansione.html`. Il simulatore parte dal PC della demo. **Non si usano** `avvia.sh` e `crea-utente.sh`: toccherebbero `arcade-db` e la porta 8080 dello sviluppo. La **scansione da telefono non funziona** (la fotocamera va solo su `localhost` dello stesso PC): il codice si scrive a mano dal PC. L'app Power Apps e i flussi non girano in locale: video. Power BI Desktop si apre con i dati già salvati. Il passo per passo, i comandi e i file SQL sono in `istruzioni-pc-demo.md` (sezioni 6 e 7, e allegato).
- **Livello 3: il PC non parte.** PDF delle slide e video dal telefono.

Il piano B si prepara il 3/12 con la rete (fase 1) e si prova con il Wi-Fi spento (fase 2). Il file `piano-b.env`, con le password del database locale, si passa in privato e non va nel repository.

## 7. Power BI

Il file `power-bi/arcade-direzione.pbix` si apre **già aggiornato**, sulla pagina del confronto 2024–2025. **Non si preme «Aggiorna» davanti al pubblico**: l'aggiornamento passa dal firewall e il 1/12 due interrogazioni sono andate in timeout. L'aggiornamento lo fa Andrea Comin prima del SAL (M8 - T9) e salva il file.

## 8. Dopo la demo: la pulizia (la stessa sera)

1. **Andrea Asselle:** toglie i preventivi e il contratto creati (sequenza di `docs/lavoro-svolto/M4/contratto.md`, una riga alla volta), spegne l'allerta, rimette vuote le variabili e le tre righe di stato a «non avvisato».
2. **Vincenzo:** azzera il simulatore (`simulatore/simula.mjs --azzera --non-locale`) e toglie per id la visita registrata col telefono e i due passaggi `S-PROVA` (come M8 - T7, passo 8). Se si è usato il piano B, l'azzeramento e la pulizia sono quelli del database locale: `istruzioni-pc-demo.md`, sezione 8.
3. **Firas:** esce da tutte le sessioni e fa togliere la regola del firewall dell'hotspot, se è stata aperta.
4. **Mai** `npm run demo -- --togli` e mai ripristinare il database: toglierebbero gli utenti e gli espositori di prova che servono ai flussi.
5. Controllo finale: `npm run demo -- --stato`; nel 2026 restano solo `C2026-9001` e `C2026-9002`.

## 9. Se si rompe qualcosa: i casi già visti

| Cosa | Perché | Cosa si fa |
|---|---|---|
| «Visita non registrata: il biglietto non è entrato oggi» (`422`) | Il biglietto non ha un passaggio di oggi | Mandare il passaggio `S-PROVA` del punto T − 25 |
| La richiesta di approvazione non arriva | L'utente scritto in Gestione non è dell'organizzazione, o il flusso è spento | Controllare `direttore_commerciale` in Gestione; video |
| Gli avvisi non arrivano | Allerta spenta o variabili vuote; la posta può finire in Spam | Controllare le variabili e la cartella Spam; si mostrano le immagini della prova |
| Cruscotto sul giorno di oggi, vuoto | La giornata va scelta a mano | 20/12/2025 e «Simulati» |
| Login rifiutato più volte | Dopo 5 password sbagliate l'email aspetta 15 minuti | Aspettare; usare un altro utente |
| Power BI chiede le credenziali | La password si salva solo sul computer di chi si collega | Non premere «Aggiorna»; usare i dati salvati |

## Cosa ho fatto, come l'ho provato, cosa ho deciso, cosa resta aperto

- **Fatto.** Scritte le istruzioni dai documenti di M8 (copione, prove «prima», «durante», «dopo», dati di prova) e dal codice (opzioni del simulatore, `ARCADE_COOKIE_SICURO`, pagine web). La sezione 6 (piano B) è stata riscritta il 2/12 sera sul documento di Vincenzo, che sostituisce la prima versione (`avvia.sh`, porta 8080).
- **Provato.** Non ancora: nessuna persona che non le ha scritte le ha seguite. I comandi del simulatore e di `demo.mjs` sono quelli dei documenti di M8 - T7 e M8 - T11, non rilanciati.
- **Deciso.** I relatori sono Andrea Comin, Albert Buche Spinu e Babacar Sy (Firas, 2/12 sera): ognuno prende una fase. La parte «Prima» era di Andrea Asselle ed è passata a Babacar. Il simulatore parte a T − 50 minuti (da copione). L'approvazione la dà Andrea Comin (cambiato il 3/12: il 2/12 era Firas). Power BI non si aggiorna davanti al pubblico.
- **Aperto.** Prove del 3/12 con i tempi; chi prepara il piano B sul PC della demo (la procedura è di Vincenzo); il sì di Firas per l'IP dell'hotspot; il risultato di T4 e T9 (Power BI aggiornato); Albert, Andrea Comin e Babacar non hanno mai provato la demo: le prove servono soprattutto a loro; Babacar deve prima provare che l'app si apra con il suo account.
