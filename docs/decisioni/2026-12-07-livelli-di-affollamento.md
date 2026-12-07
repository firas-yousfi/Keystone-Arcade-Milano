# Livelli di affollamento: una sola definizione per pagina pubblica, app e cruscotto

Preparata da Vincenzo Angellotti il 7/12/2026 (M9 - T21, issue #308), partendo da `origin/main`.
Stato: `[DECISO]` dal team il 7/12/2026: opzione B, con la definizione della sezione 3. La scelta è scritta nella
sezione 5.

## 1. Perché serve

Le task del sito pubblico e dell'app (M9 - T22…T26, decise con Firas il 7/12) mostrano per ogni padiglione un livello
di affollamento: **regolare**, **affollato**, **soglia superata**. Oggi quei livelli esistono solo nel cruscotto dello
staff, e una parte della regola vive solo nel browser. Prima di scrivere la chiamata pubblica (M9 - T22) e la
schermata dell'app (M9 - T26) serve una definizione sola, scritta in un posto solo, che dia lo stesso livello su
pagina pubblica, app e cruscotto alla stessa ora.

## 2. Com'è oggi

| Dove | Cosa c'è | Riferimento |
|---|---|---|
| Database | La soglia dell'avviso, per edizione: `pulito.edizione.soglia_avviso_presenze`, predefinita 0,90, con il vincolo `> 0 AND <= 1` | `db/migrazioni/V008__correzioni_v1.sql` |
| API, `GET /api/presenze` (`leggiPresenze`) | Per ogni padiglione `presenti`, `capienza`, `percentuale` (4 decimali, arrotondata) e `soglia_superata`; in cima `soglia_pct`. **Non c'è il livello.** Senza capienza mancano `capienza`, `percentuale` e `soglia_superata` | `api/arcade/src/main/java/it/keystone/arcade/presenze/Presenze.java` |
| API, calcolo della soglia | Sulle persone, non sulla percentuale arrotondata: superata se `presenti >= soglia × capienza` («raggiunta vuol dire superata») | `ServizioPresenze.java`, `perPadiglione` |
| Cruscotto dello staff | `AFFOLLATO = 0.7`, «quello del mockup, solo per il colore». `statoDi`: `soglia_superata` vero → soglia; altrimenti `percentuale >= 0.7` → affollato; altrimenti regolare. Senza capienza non mostra nessuna etichetta e scrive «capienza non indicata» | `api/arcade/src/main/resources/static/js/cruscotto.js` |
| Connector e specifica | `leggiPresenze` come sopra, specifica 1.3.0: nessun livello | `api/specifica/arcade-openapi-2.0.json`, `power-platform/connettore/ARCADE-Milano.swagger.json` |
| Flusso «Allerta soglia padiglione» | Usa `leggiPresenze`, ma la soglia la prende dalla sua variabile d'ambiente `key_Sogliaallertapadiglione` (0,9), non da `soglia_superata`: confronta `presenti / capienza >= soglia` | `power-platform/ARCADE/Workflows/Allertasogliapadiglione-*.json` |

**Da sapere (non cambia con questa decisione).** Il 90% vive in due posti: nel database (cruscotto, API e da qui pagina
pubblica e app) e nella variabile d'ambiente del flusso. Oggi sono uguali e il calcolo è lo stesso, quindi l'avviso
per email e la «soglia superata» coincidono. Se il cliente cambia la soglia di un'edizione dalla pagina Gestione, il
flusso non la segue finché qualcuno non cambia anche la variabile. Va scritto fra i limiti noti della consegna;
allineare il flusso a `soglia_superata` è un'evoluzione.

## 3. La definizione proposta

Vale per la chiamata pubblica (M9 - T22), la pagina pubblica (M9 - T24), l'app (M9 - T26) e il cruscotto (che già la
usa). Le regole si leggono **in quest'ordine**, e la prima che vale decide:

| # | Livello | Quando | Come si mostra |
|---|---|---|---|
| 1 | **livello non disponibile** | il padiglione non ha una capienza nel database (nella risposta di `leggiPresenze` manca `capienza`) | testo «livello non disponibile», senza colore di livello; mai «regolare» |
| 2 | **soglia superata** | `soglia_superata` è vero: il server ha calcolato `presenti >= soglia × capienza`, con la soglia dell'edizione | `! soglia superata` |
| 3 | **affollato** | `percentuale >= 0,70`, dove `percentuale` è il campo dell'API (4 decimali, come la restituisce) | `▲ affollato` |
| 4 | **regolare** | tutti gli altri casi | `● regolare` |

Il livello non si mostra mai **solo** con il colore: c'è sempre il testo, con il suo segno.

**I confini, scritti uno per uno.**

- Al 70% esatto (`percentuale` = 0,7000) il padiglione è **affollato**; a 0,6999 è **regolare**.
- **Arrotondamento.** Il 70% si confronta con la `percentuale` arrotondata a 4 decimali; la soglia si confronta con le
  persone. Ai margini c'è una differenza piccolissima (per esempio 69,996% arrotondato a 0,7000 diventa
  «affollato»). La si tiene così di proposito: pagina pubblica, app e cruscotto leggono **lo stesso campo**
  `percentuale`, e così danno lo stesso livello. Calcolare il 70% sulle persone solo in un posto li farebbe
  divergere.
- Con la soglia raggiunta il padiglione è **soglia superata**, anche se la percentuale arrotondata sembra appena
  sotto: decide `soglia_superata`, non la percentuale.
- **Soglia al 70% o sotto: comportamento voluto.** La soglia è un parametro dell'edizione e il cliente può abbassarla
  (il vincolo accetta qualunque valore sopra 0 e fino a 1). Siccome la soglia si guarda prima, con una soglia uguale o
  inferiore al 70% il livello «affollato» non compare mai: sotto la soglia è «regolare», dalla soglia in su è
  «soglia superata». È voluto: la soglia è l'avviso vero, deciso dal cliente; «affollato» è solo un segnale
  intermedio e non deve mai contraddirla.
- **Senza accesso** (regola già decisa il 7/12, non in discussione): la pagina pubblica mostra solo i dati reali di
  oggi, mai il simulatore né un altro giorno.

## 4. Le opzioni: dove sta la regola

| | Cosa | Pro | Contro | Lavoro prima dell'11/12 | Chi tocca |
|---|---|---|---|---|---|
| **A** | Campo `livello` anche in `GET /api/presenze`, calcolato dal server | Una regola sola, nel server: app, cruscotto e pagina pubblica leggono lo stesso campo; il 70% sta in un posto solo | Cambia il contratto dell'API congelato il 6/11: specifica 1.4.0, connector da aggiornare nell'ambiente, soluzione da riesportare, prove di app e flusso da rifare; tutto questo dopo il congelamento delle funzioni (27/11) e con il pacchetto di M9 - T2 già fatto | Alto: API e test, specifica, connector, riesportazione, pacchetto di M9 - T2 da rifare; rischio sulla demo dell'11/12 | Vincenzo (API, specifica), chi ha il connector, Andrea Asselle (app), Andrea Comin (pacchetto) |
| **B** | Livello solo nella nuova `GET /api/affollamento` (M9 - T22), fuori da connector e specifica; l'app (M9 - T26) usa `soglia_superata` più il 70% scritto in questa decisione; il cruscotto resta com'è | Non tocca contratto, connector, specifica né schema; la regola è scritta qui, e il test di M9 - T22 la controlla ai confini; M9 - T26 confronta i livelli dell'app con la pagina pubblica alla stessa ora | Il 70% resta scritto in tre posti (chiamata pubblica, `cruscotto.js`, app): se cambia, si cambia in tre posti, guidati da questa decisione | Basso: è già il lavoro di M9 - T22 e M9 - T26 | Vincenzo (M9 - T22), Andrea Asselle (M9 - T26) |
| **C** | Il 70% come parametro in `pulito.edizione`, accanto alla soglia | Il cliente lo cambia come la soglia; un valore solo nel database | Cambia lo schema congelato il 6/11 (migrazione nuova); per arrivare ad app e cruscotto serve comunque un campo nuovo nella risposta, cioè anche A; andrebbe aggiunto alla pagina Gestione delle edizioni | Il più alto: migrazione, API, Gestione, più tutto A | Vincenzo, chi ha il database di Azure, più chi tocca A |

**Raccomandazione: B per l'11/12, A come evoluzione dopo la consegna.** B è l'unica che non tocca niente di congelato
e non obbliga a rifare connector e pacchetto a due giorni dalla consegna; il rischio dei tre posti si tiene sotto
controllo con il test ai confini di M9 - T22 e con il confronto di M9 - T26. Dopo la consegna, A porta la regola in un
posto solo; C serve solo se il cliente chiede di cambiare il 70% da solo.

**Se il team sceglie B**, ogni posto che calcola il livello ha un commento che rimanda a questo file:
`cruscotto.js` (già con il 70%: si aggiunge solo il rimando, se e quando una task lo tocca), la chiamata di
M9 - T22 e la formula di M9 - T26.

## 5. Scelta del team

- **Data:** 7/12/2026
- **Presenti:** Vincenzo Angellotti; team Keystone, messaggio nel gruppo del 7/12
- **Opzione scelta:** B. Il livello sta solo nella nuova `GET /api/affollamento` (M9 - T22), fuori da connector e
  specifica; l'app (M9 - T26) usa `soglia_superata` più il 70% scritto in questa decisione; il cruscotto resta com'è.
- **Definizione dei livelli (sezione 3):** confermata, con i suoi confini (padiglione senza capienza «livello non
  disponibile», arrotondamento come oggi, soglia al 70% o sotto come comportamento voluto).
- **Note:** A (il campo `livello` anche in `GET /api/presenze`) resta come evoluzione dopo la consegna.
