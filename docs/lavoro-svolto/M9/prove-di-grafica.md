# M9 - T23 · Prove di grafica della pagina pubblica

Autore: Vincenzo Angellotti (BID) · 7/12/2026 · ramo `m9-t23-prove-di-grafica-della-pagina-pubblica` · issue #310

## Cosa ho fatto

Quattro varianti statiche della pagina pubblica dell'affollamento, in `mockup/sito/`, pensate prima per il telefono
(360–400 px) e poi allargate al computer. Non vanno online: la pagina vera è M9 - T24.

| Variante | Com'è | Esito |
|---|---|---|
| A | Tre blocchi grandi uno sotto l'altro, colorati per livello, con un consiglio per padiglione | scartata, resta come prova |
| B | Una piantina semplificata, non in scala: P1 grande, P2 e P3 piccoli; sul telefono P1 sopra e P2 e P3 affiancati sotto | scartata, resta come prova |
| C | Un riquadro «Dove andare adesso» e una lista compatta con una barra a tre tacche per padiglione | scartata, resta come prova |
| **F** | Solo tema scuro, «vetro liquido» sopra tre macchie di colore, marchio magenta `#FF2E93`; «Dove andare ora», mappa dei padiglioni in prospettiva (solo CSS) con tre pulsanti P1/P2/P3 e il dettaglio, legenda in parole, «Area riservata» con i quattro link di M9 - T15, piede con cookie e P.IVA | **scelta** |

**La scelta.** Il 7/12 il team ha scelto la variante F, disegnata da Vincenzo con il team sul mockup. A, B e C restano
in `mockup/sito/` come prove scartate.

I file:

- `esempio-affollamento.js`: i dati d'esempio inventati, quattro scenari nella forma di `GET /api/affollamento`
  (M9 - T22): oggi con i tre livelli diversi, un padiglione senza capienza (`non_disponibile`), l'anteprima con il
  simulatore e il `404` di un giorno senza dati. È un `.js` (`window.ESEMPIO_AFFOLLAMENTO = {…}`) e non un `.json`,
  perché il browser non legge un `.json` da un file aperto con il doppio clic.
- `variante-f.html`, `variante-f.css`, `variante-f.js`: la variante scelta. I colori sono variabili in
  `variante-f.css`; `arcade.css` non è usato né toccato. `variante-f.js` disegna tutto da una risposta nella forma di
  T22: in M9 - T24 basta passargli la risposta della chiamata vera.
- `variante-a.html`, `variante-b.html`, `variante-c.html`, con `comune.css` e `prove.js` in comune; usano
  `arcade.css` della pagina vera con un percorso relativo.

In ogni variante c'è in cima una barra «Solo per le prove», con il bordo tratteggiato: l'elenco degli scenari e
l'interruttore «Dati simulati» che mostra l'avviso. Lo scenario resta nell'indirizzo (`#reale`, `#senza_capienza`,
`#simulatore`, `#nessun_dato`), così una schermata si rifà uguale. Nessuna libreria, nessun carattere né immagine da
internet: `git grep -n -E "https?://" -- mockup/sito/` non trova niente.

## Le schermate

Scenario «Oggi, dati reali». Dati inventati, nessun dato personale.

| Variante | 375 px | 1280 px |
|---|---|---|
| A | ![A a 375 px](immagini/prove-grafica-a-375.png) | ![A a 1280 px](immagini/prove-grafica-a-1280.png) |
| B | ![B a 375 px](immagini/prove-grafica-b-375.png) | ![B a 1280 px](immagini/prove-grafica-b-1280.png) |
| C | ![C a 375 px](immagini/prove-grafica-c-375.png) | ![C a 1280 px](immagini/prove-grafica-c-1280.png) |
| F | ![F a 375 px](immagini/prove-grafica-f-375.png) | ![F a 1280 px](immagini/prove-grafica-f-1280.png) |

Le schermate sono fatte con Chrome senza finestra, aprendo i file da `file://` e impostando la larghezza con gli
strumenti di sviluppo di Chrome (la finestra di Chrome da sola non scende sotto circa 500 px).

## Come l'ho provato

| Controllo | Esito |
|---|---|
| Le quattro varianti aperte da `file://` (come con il doppio clic), in Chrome senza finestra | i dati si caricano e i padiglioni si disegnano in tutte |
| Scorrimento orizzontale di F a 320, 360, 768 e 1280 px, nei quattro scenari | nessuno: la larghezza del contenuto è uguale a quella della pagina |
| A, B e C a 360 e 1280 px | nessuno scorrimento orizzontale; in B a 360 px le parole andavano a capo a metà nei riquadri di P2 e P3: corretto mettendo P1 sopra e P2 e P3 affiancati sotto |
| Comandi di F (link, pulsanti, elenco, interruttore) | tutti alti almeno 44 px; P1/P2/P3 almeno 60 px |
| «Ferma animazioni» in F | ferma tutte e 5 le animazioni (macchie, pallino, padiglione pieno); premuto di nuovo le fa ripartire; `aria-pressed` cambia, il testo resta «Ferma animazioni», cambia solo l'icona (❚❚ / ▶) |
| «Riduci il movimento» del sistema, simulato con gli strumenti di sviluppo di Chrome | la pagina parte con 0 animazioni e `aria-pressed="true"`; il pulsante le riattiva |
| Scelta di un padiglione in F | cambiano il dettaglio e il blocco evidenziato; «Dove andare ora» non cambia |
| Titoli di F | un `h1` («La fiera adesso»), poi solo `h2` |
| Tastiera in F | il primo Tab mostra «Vai al contenuto» con il bordo bianco; l'ordine del Tab (letto dalla pagina) è prove, «Area riservata», «Ferma animazioni», P1, P2, P3, i quattro link, il piede |
| Contrasto del testo di F | calcolato a mano sui casi peggiori (testo sopra le macchie di colore, livelli sul pulsante scelto, bianco sul gradiente di «Dove andare ora»): sempre almeno 4,5:1 |

## Cosa ho deciso (con il team, 7/12)

- **Riga di stato:** con i dati simulati dice «SIMULATO · DATI DELLE hh:mm» e non «LIVE», per non contraddire
  l'avviso giallo.
- **«Dove andare ora» nei casi che il disegno non aveva:** tutti i padiglioni pieni → «Tutti pieni»; nessun livello
  → «Nessun consiglio»; più padiglioni pari merito → «Padiglioni 2 e 3».
- **La legenda** ha anche «Livello non disponibile»; i simboli ● ▲ ! sono nascosti ai lettori di schermo, che
  altrimenti leggono «punto esclamativo».
- **L'area riservata:** la pillola in alto porta a `accedi.html`; sopra il piede c'è il blocco «Area riservata» con i
  quattro link di M9 - T15 (`accedi.html`, `gestione.html`, `portale.html`, `cruscotto.html`) e la riga su chi li usa,
  perché `AccessoTest` li cerca e M9 - T24 li chiede. Nel mockup i link non portano da nessuna parte.
- **Il pulsante delle animazioni** ha il testo fisso «Ferma animazioni» e il solo `aria-pressed`: un testo che cambia
  insieme ad `aria-pressed` si legge male con un lettore di schermo.
- **Niente server:** i dati sono in un `.js` e gli script sono normali, non moduli, così le pagine si aprono con il
  doppio clic.
- **Segnaposto che restano:** i link Privacy, Accessibilità e Contatti puntano a `#`; restano `[P.IVA]` e
  `[ORA DI APERTURA]`.

## Cosa non ho provato

- **Il doppio clic a mano:** le pagine le ho aperte da `file://` in Chrome senza finestra, non con un doppio clic in
  Esplora file. Va ripetuto a mano.
- **Il lettore di schermo** (NVDA, VoiceOver): non provato.
- **Un telefono vero:** solo la larghezza simulata in Chrome.
- **Safari e Firefox:** non provati. Per Safari il vetro ha anche il prefisso `-webkit-backdrop-filter`.
- **Il ripiego del vetro** senza `backdrop-filter` (sfondo quasi pieno): scritto ma non visto in un browser che non lo
  supporta.
- **Il contrasto con uno strumento:** calcolato a mano, non misurato.

## Cosa resta aperto

1. **M9 - T27** rifinisce il frontend di F (spazi, raggi, a capo, ripiego del vetro, zoom al 200%) prima che M9 - T24
   la porti nella pagina vera. Nelle schermate senza finestra le macchie di colore si vedono poco: da guardare lì.
2. **M9 - T24** porta F in `index.html` e collega `variante-f.js` alla chiamata vera, ogni minuto.
3. I segnaposto `[P.IVA]`, `[ORA DI APERTURA]` e i link del piede: li deve dare il cliente o il team.
4. La casella di M9 - T23 in `docs/task/README-STATO.md` si spunta dopo che la pull request #314 (le task del sito
   pubblico) è unita in `main`.
