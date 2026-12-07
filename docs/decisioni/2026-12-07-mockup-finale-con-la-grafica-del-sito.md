# Il mockup finale usa la grafica del sito

Decisione di Firas Yousfi del 7/12/2026 (sera), scritta con l'assistente AI. Stato: `[DECISO]`.
Riguarda M9 - T17 (mockup finale) e completa `2026-12-07-grafica-della-pagina-pubblica.md`.

## La scelta

- Il mockup finale (`Presentazione finale/mockup-finale.html`, M9 - T17) usa la **grafica della pagina pubblica**, la
  variante F di `mockup/sito/` (`variante-f.html`, `variante-f.css`, `variante-f.js`), e non più quella dei mockup dei
  SAL (`SAL 1/keystone-arcade-milano.html`).
- **Struttura e contenuti non cambiano**: sono quelli di M9 - T16 e T17 (chi siamo con tutto il team, cosa abbiamo fatto,
  tecnologie, decisioni, errori e come li abbiamo risolti, come funziona l'applicazione, per il 2027). Cambia solo come
  si vede.
- Il file resta uno solo, con foto del team e logo dentro, che si apre anche su un altro computer.

## Perché

- La grafica c'è già, è stata provata a 320, 360, 768 e 1280 px (`docs/lavoro-svolto/M9/prove-di-grafica.md`) e M9 - T27
  la rifinisce con le regole di accessibilità: rifarla per il mockup vorrebbe dire disegnarla due volte.
- Chi guarda la presentazione finale vede la stessa grafica del prodotto che gli si mostra, non quella di una fase
  precedente del progetto.

## Cosa cambia

| Dove | Cosa |
|---|---|
| M9 - T17 | La grafica è la variante F; dipende anche da M9 - T23. **Non aspetta M9 - T27**: parte da F così com'è e a fine lavoro porta le correzioni dei componenti che usa. BAD e BID hanno due colori presi dalle variabili di F, con contrasto del testo di almeno 4,5:1 |
| M9 - T18 | Non dipende più da M9 - T17: lo speech segue la scaletta (M9 - T16), e il mockup le mostra nello stesso ordine |
| `AGENTS.md` | Una riga per `mockup/sito/` e la riga di `Presentazione finale/` con la grafica del sito |

## Cosa non cambia

- Le pagine interne (accesso, Gestione, portale, cruscotto, scansione) restano con `css/arcade.css`.
- `SAL 1/` e `SAL 2/` non si toccano.
- Il piano B della pagina pubblica (grafica del SAL 1, `2026-12-07-grafica-della-pagina-pubblica.md`) vale per la pagina
  vera di M9 - T24, non per il mockup.

## Cosa supera

La sezione 1 della decisione del 3/12 (`2026-12-03-presentazione-finale-e-ordine-di-m9.md`) diceva che la pagina
pubblica con l'affollamento si cita solo come proposta per il 2027. Dopo le decisioni del 7/12 (M9 - T21…T27) è una
funzione, ma **solo se M9 - T25 è online il 9/12**: se lo è, M9 - T16, T17, T18, T19 e T20 la presentano come funzione,
con la nota che fino al 18/12, senza accesso, la pagina dice «nessun dato» (la fiera è il 18–20/12 e non ci sono
letture vere) e che i livelli si vedono con lo staff e il simulatore. Se non lo è, si dice «pronta, non ancora online».
