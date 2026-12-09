# La home pubblica con l'aspetto del prototipo di Alessio

Decisa da Firas Yousfi e Vincenzo Angellotti l'8/12/2026, durante M9 - T27 (issue #317). Stato: `[DECISO]`.
Aggiorna `2026-12-07-grafica-della-pagina-pubblica.md` (la variante F), che resta com'è: là c'è la scelta del 7/12 e il
suo perché, qui quello che cambia dall'8/12.

## La scelta

La home pubblica vera (`index.html`, `css/affollamento.css`, `js/affollamento.js`) prende l'**aspetto** del prototipo
di Alessio Bonina (`sito-arcade-milano.html`, una pagina sola, fuori dal repository). Il comportamento resta quello di
M9 - T24.

**Si prende:**
- lo sfondo vivo: tre macchie di colore che si muovono, la griglia, le particelle (nel prototipo un `canvas` con 64
  pixel; nella home venti puntini in solo CSS);
- la testata con il gamepad e il logo «ARCADE·MILANO», «Ferma animazioni» e un solo pulsante **Accedi** (verso
  `accedi.html`), con sotto la riga sfumata magenta → azzurro;
- la mappa 3D dei padiglioni fatta di stand, colorati e alti secondo il livello del padiglione, ogni padiglione nella
  sua «scatola di vetro» (tetto e quattro pareti trasparenti del colore del padiglione), quello scelto più luminoso;
- le schede P1/P2/P3 come nel prototipo: codice grande colorato, «Padiglione n» a destra, nome, pillola del livello
  **piena** (con i segni ●, ▲, !), frase del livello e barretta a tre tacche;
- la disposizione: da 1000 px «Dove andare ora» e legenda a sinistra, padiglioni a destra, in un rettangolo senza buchi;
- «Dove andare ora» sul gradiente magenta e viola, la legenda, il «vetro», i caratteri Orbitron, Chakra Petch e
  Press Start 2P.

**Non si prende:**
- l'orologio con il cursore e la curva simulata: livelli e ora sono sempre quelli di `GET /api/affollamento`;
- l'accesso a profili e le viste finte di Gestione, Portale e Cruscotto: i link portano alle pagine vere;
- i link vuoti del piede (Privacy, Accessibilità, Contatti): nel piede restano le due frasi su cookie e Factory Studios;
- gli easter egg, i messaggi nella console, le immagini;
- la striscia che scorre sotto la testata (tolta il 9/12): ripeteva i livelli delle schede e lo stato della riga di stato;
- il difetto del prototipo per cui il titolo di «Dove andare ora» usciva dalla scheda: qui va a capo o si rimpicciolisce;
- la comparsa dei blocchi allo scorrimento, la luce che segue il puntatore e la barra di avanzamento: senza scorrere,
  la pagina resterebbe vuota (provato a 360 px), e non servono a leggere l'affollamento.

**«Accedi» una volta sola**, come nei siti veri: in testata. L'area riservata ha tre schede: Gestione, Portale degli
espositori, Cruscotto dello staff.

## Cosa non cambia

- Il comportamento di M9 - T24: anteprima del simulatore solo per staff e amministratore con l'avviso giallo, regola
  della fiera chiusa (dati reali più vecchi di 15 minuti), `404` «nessun dato», errori con e senza dati, aggiornamento
  ogni 60 secondi, nessun cookie, nessun rimando ad `accedi.html` dallo script.
- I testi, le parole e i segni dei livelli (M9 - T21, M9 - T24): «Regolare», «Affollato», «Pieno», «Livello non
  disponibile».
- `GET /api/affollamento`, la sicurezza, il connector, `css/arcade.css` e `mockup/sito/`. Delle pagine interne
  cambia solo l'aspetto (sotto, «Aggiornamento del 9/12»): script, id, classi lette dagli script e API restano come sono.
- Le regole di accessibilità (WCAG 2.2 AA) della decisione del 7/12.

## Cosa si è tenuto delle pagine interne

Per non avere due palette, la home usa i colori di `css/tema-f.css` e non quelli del prototipo: i livelli
(`#34E0A1`, `#FFC83D`, `#FF6A4D`), il magenta `#FF2E93` e i colori dei padiglioni (`#18C8FF`, `#FF7DBE`, `#A98BFF`).
Le differenze che restano fra home, pagine interne e app sono in `docs/lavoro-svolto/M9/rifinitura-frontend.md`.

## Aggiornamento del 9/12: le pagine interne coerenti con la home

Chiesto da Vincenzo il 9/12, dentro M9 - T27. Le cinque pagine interne (accesso, Gestione con tutte le schede, portale
degli espositori, cruscotto, scansione) prendono l'aspetto della home, e la coerenza è garantita da **un file solo**:

- `css/comune.css` (nuovo) ha le parti uguali per tutte le pagine, prese dalla home: variabili dei colori, caratteri,
  sfondo (macchie, griglia, pallini), testata (fondo sfumato e riga magenta → azzurro con il bagliore), logo, schede in
  vetro, pulsanti a pillola, pillole dei livelli piene, focus. Dove una pagina interna ha una sua classe per la stessa
  cosa (`.btn`, le schede della Gestione, «Dati reali / Simulati», i riquadri, gli stati del cruscotto) la classe sta
  nella stessa regola di quella della home.
- `css/affollamento.css` tiene solo quello che è della home (mappa, schede dei padiglioni, disposizione e movimento);
  `css/tema-f.css` solo gli adattamenti delle pagine interne (tabelle, moduli, grafici, scansione).
- La home carica `comune.css` e `affollamento.css`; le pagine interne `arcade.css`, il loro CSS, `comune.css` e
  per ultimo `tema-f.css`. Lo controllano i test.
- Nelle pagine interne lo sfondo è quello della home ma **fermo**: `comune.css` non ha animazioni (anche questo è un
  test). Il testo è in Chakra Petch, titoli e numeri grandi in Orbitron.
- **La testata delle pagine interne** ha fondo, riga, logo e altezza della home, ma il suo contenuto resta allineato a
  quello della pagina (900 px, 1080 nella Gestione, tutta la larghezza nel cruscotto), come nella home testata e
  pagina sono larghe uguali. Confermato da Vincenzo il 9/12.

Restano diverse, volutamente, le parole del livello più alto: «Pieno» nella home (visitatori), «soglia superata» nelle
pagine interne e nell'app (staff).

## Caratteri

I tre caratteri sono file `.woff2` nel repository, dichiarati in `css/comune.css` per tutte le pagine (`api/arcade/src/main/resources/static/css/caratteri/`), ricavati
dal prototipo senza modificarli, con la licenza SIL Open Font License 1.1 e gli autori in `OFL.txt` accanto. Non si
scarica niente da internet. Sono ridotti ai caratteri latini: ● e ▲ (e in Orbitron · « ») li disegna il carattere di
sistema.

## Rischi

- **La mappa 3D sul telefono.** È fatta di 130 stand in CSS 3D. Per evitare lo sfarfallio non sta mai sotto un
  `backdrop-filter`, e gli stand si alzano una volta sola all'apertura, senza animazioni continue. Va provata su un
  telefono vero in M9 - T25.
- **Il piano B** della decisione del 7/12 resta: se la home nuova non va, si torna alla variante F di M9 - T24
  (commit `f79665e` di `main`, da cui parte questa task). Lo decide Firas.
