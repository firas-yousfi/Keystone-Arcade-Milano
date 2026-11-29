# M7 - T6 · Cruscotto staff

Autore: Firas Yousfi (BID). Data: 25/11/2026.

Lo staff entra con email e password e vede su una schermata le presenze stimate per padiglione, il picco, la soglia e la curva della giornata. La pagina è `cruscotto.html`, nell'applicazione dell'API.

![Il cruscotto sul 20/12/2025, dati veri](immagini/cruscotto-20-12.png)

## Cosa mostra

| Parte | Cosa c'è |
|---|---|
| Testata | Scelta del giorno e dei dati (reali, predefiniti, o simulati), nome utente, «Esci» |
| Quattro numeri | Presenti in fiera (stima), picco del giorno con l'ora, più persone entrate in un'ora, ora dei dati e dell'ultimo aggiornamento |
| Avviso | Fascia rossa quando un padiglione arriva alla soglia (90%, dal database), con le quote |
| Tre padiglioni | Presenti, quota della capienza, stato (regolare, affollato, soglia superata), capienza (ufficiale dal 26/11), barra con il segno della soglia, curva della giornata con la linea della soglia |
| Curva del totale | Presenze stimate in fiera lungo la giornata, con il picco segnato |

Le diciture sono quelle di M2 - T5 (§7): ogni numero di presenze è detto «stima», per padiglione sono le persone «entrate da qui nelle ultime 4 ore», le persone entrate in un'ora (una misura) stanno in un riquadro a parte. Nessun dato di singole persone.

Un giorno senza letture mostra «Nessun dato per il giorno richiesto.», mai zeri:

![Un giorno senza dati](immagini/cruscotto-nessun-dato.png)

Con il tema scuro del computer:

![Il cruscotto con il tema scuro](immagini/cruscotto-scuro.png)

## Aggiornamento

La pagina richiede i dati ogni 5 secondi; la richiesta successiva parte quando la precedente è finita. Se il server non risponde restano gli ultimi numeri, con scritto da che ora non sono aggiornati. Sui dati veri ogni chiamata dura circa 0,35 secondi.

La sessione resta quella di M7 - T3 (12 ore dall'ultima richiesta): con lo schermo acceso non scade, quindi non serve una durata diversa per l'utente dello schermo.

La scelta di giorno e origine sta nell'indirizzo (`cruscotto.html?giorno=2025-12-20&origine=reale`): lo schermo si può aprire già sul giorno giusto. Senza, parte da oggi con i dati reali.

## Cosa c'è

| File | Cosa fa |
|---|---|
| `cruscotto.html`, `css/cruscotto.css`, `js/cruscotto.js` | La pagina |
| `js/curve.js` | Le curve in SVG, senza librerie, con ora e valore al passaggio del mouse; c'è anche una tabella per ora per i lettori di schermo |
| `js/api.js` | Dopo l'accesso lo staff va al cruscotto |
| `presenze/` (Java) | `GET /api/presenze/andamento`, la curva (`docs/decisioni/2026-11-25-andamento-delle-presenze-per-il-cruscotto.md`) |
| `ConfigurazioneSicurezza` | La regola di accesso copre `/api/presenze/**` |

## Come si prova

Le prove automatiche, da `api/arcade/`:

```
bash prova.sh
```

Esito del 25/11: 326 prove, 0 fallite. Cinque sono nuove (`AndamentoPresenzeTest`), viste fallire prima di scrivere il codice; quella delle pagine pubbliche ora comprende il cruscotto. Rimettendo la regola di accesso com'era (solo `/api/presenze`) la prova dei ruoli fallisce.

A mano, con i dati veri del 2025 (il database di `docs/lavoro-svolto/M7/portale-espositori.md`) e un utente staff:

```
ARCADE_DB_BASE=arcade_anteprima bash crea-utente.sh <email> "<nome>" staff
ARCADE_COOKIE_SICURO=false ARCADE_DB_BASE=arcade_anteprima bash avvia.sh
```

Poi `http://localhost:8080/accedi.html`, e il giorno 20/12/2025. Provato in Firefox (senza finestra, profilo temporaneo):

| Prova | Esito |
|---|---|
| 20/12/2025 | La curva sale; picco 19.243 alle 13:30. P1 13.406 (95,8%), P2 3.893 (92,7%), P3 1.944 (84,5%); più persone in un'ora 7.544 dalle 10:00. Sono le cifre di M2 - T5 |
| 19/12/2025 | Nessun avviso; picco 14.464 alle 13:10 (M2 - T5 scrive 14.424 alle 13:00 perché guardava ogni mezz'ora, la vista ogni 5 minuti) |
| 1920×1080 e 1366×768, chiaro e scuro | Nessuno scorrimento, nessun testo tagliato |
| Dati simulati del 20/12 (non ce ne sono) | «Nessun dato per il giorno richiesto.» |
| Espositore che apre `cruscotto.html` | La pagina non mostra numeri; `/api/presenze` e `/api/presenze/andamento` rispondono `403` |
| Console del browser | Nessun errore |

Nella stessa occasione è stato riprovato in Firefox anche il portale (M7 - T10), che lì mancava.

## Cosa ho deciso

- **Una curva per padiglione, nel suo riquadro, e non tre linee insieme:** il verde acqua di P1 e il magenta di P2 non si distinguono per chi è daltonico. Ogni curva ha come asse la capienza: la stessa altezza vuol dire la stessa quota.
- **«Affollato» dal 70%:** è il livello intermedio del mockup, cambia solo il colore ed è scritto nella pagina. L'avviso al 90% lo decide il server con la soglia del database.
- **Totale** = somma dei presenti stimati dei tre padiglioni all'ora dei dati.
- **Senza logo e con i caratteri di sistema**, come il portale.

## Cosa resta aperto

<!-- solo team -->
1. **Azure:** il cruscotto si vede all'indirizzo https solo dopo la ripubblicazione dell'API (Andrea Comin, 27/11), con un utente staff che là va controllato o creato.
<!-- fine solo team -->
2. **Letture in diretta:** il simulatore c'è dal 28/11 (`simulatore.md`); la curva che cresce con le sue letture si prova in M8 - T7, scegliendo «Simulati».
3. **Amministratore:** dal 26/11 può avere una password, per la pagina Gestione, e con quella apre anche il cruscotto.
4. **Capienze:** ufficiali dal 26/11 (risposta del cliente). Si cambiano nel database, senza toccare la pagina. Le schermate di questa pagina sono state rifatte il 29/11.
5. **Firefox e le password salvate:** il salvataggio e la compilazione automatica non sono provati (il profilo era nuovo).
