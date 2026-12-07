# La grafica della pagina pubblica: la variante F

Preparata da Vincenzo Angellotti il 7/12/2026. Stato: `[DECISO]`, scelta confermata da Firas Yousfi il 7/12/2026.
Riprende M9 - T23, che il 7/12 era stata scartata (PR #315).

## La scelta

- **La pagina pubblica** (la home di `GET /`, M9 - T24) usa la **variante F** di M9 - T23: `mockup/sito/variante-f.html`,
  `variante-f.css` e `variante-f.js`, sul ramo `m9-t23-prove-di-grafica-della-pagina-pubblica`, commit `5e218f7`.
  Ha un CSS suo, con i colori come variabili, e **solo il tema scuro**. Prima la rifinisce M9 - T27, poi M9 - T24 la
  porta nella pagina vera con `css/affollamento.css` e `js/affollamento.js`.
- **Le pagine interne** (accesso, Gestione, portale, cruscotto, scansione) restano con `css/arcade.css`, che **non si
  tocca**.
- **I quattro link** della pagina d'ingresso (M9 - T15) restano, nel blocco «Area riservata» di F.

## Perché

- **Un pubblico diverso.** La pagina pubblica la apre chi va alla fiera, quasi sempre dal telefono; le pagine
  interne le usano l'ufficio vendite, gli espositori e lo staff. Una grafica a parte per il pubblico non cambia niente
  per chi lavora con le pagine interne.
- **Il lavoro è già fatto e provato.** F c'è, con i quattro scenari dei dati e le prove a 320, 360, 768 e 1280 px
  scritte in `docs/lavoro-svolto/M9/prove-di-grafica.md`. Ripartire dalla grafica del SAL 1 vorrebbe dire rifarla.
- **Accessibilità (WCAG 2.2 AA).** F è stata scritta con queste regole: contrasto del testo almeno 4,5:1, focus
  visibile, comandi di almeno 44 × 44 px, livelli mai solo con il colore, animazioni ferme con «riduci il movimento»
  e con un pulsante, nessuno scorrimento orizzontale a 320 px. M9 - T27 lo ricontrolla.

## Piano B

Se **il 9/12** F non è pronta (M9 - T27 non finita o M9 - T24 non riesce a portarla nella pagina vera), M9 - T24 usa
la grafica del mockup del SAL 1 (`SAL 1/keystone-arcade-milano.html`) con le variabili di `css/arcade.css`, come
diceva la task prima di questa decisione. Lo decide Firas, e si scrive in `docs/lavoro-svolto/M9/pagina-pubblica.md`.

## L'ordine delle task

M9 - T23 (le varianti, fatta) → M9 - T27 (rifinitura di F) → M9 - T24 (pagina vera) → M9 - T25 (pubblicazione e
prova online).
