# Il tema F anche per le pagine interne

Preparata da Vincenzo Angellotti il 7/12/2026. Stato: `[DECISO]`, scelta di Firas Yousfi del 7/12/2026 (M9 - T28,
issue #325).

Aggiorna `2026-12-07-grafica-della-pagina-pubblica.md`, che resta com'è: la riga «Le pagine interne (accesso,
Gestione, portale, cruscotto, scansione) restano con `css/arcade.css`» non vale più. Il resto di quella decisione
(la home con la variante F, il piano B, l'ordine delle task) non cambia.

## La scelta

- **Anche le pagine interne** (accesso, Gestione, portale, cruscotto, scansione) usano la palette della variante F:
  fondo `#0D0720`, superfici «vetro» scure rese piene, accento magenta `#FF2E93`, testo chiaro, focus bianco di 3 px.
- **Solo tema scuro**, come la home: le pagine sono scure anche con il sistema in tema chiaro.
- **Il modo:** un solo file nuovo, `static/css/tema-f.css`, caricato da ogni pagina interna per ultimo. Ridefinisce
  le variabili di `css/arcade.css`, `cruscotto.css` e `scansione.css`. `css/arcade.css` **non si modifica**; l'HTML
  cambia solo per la riga `<link>`; script, API, sicurezza e test esistenti non si toccano.
- **Caratteri:** quelli di sistema (`system-ui`) per titoli e testo, come la home.
- **Cruscotto:** P1, P2 e P3 prendono l'azzurro, il rosa e il viola delle macchie di F; gli stati «regolare» e
  «affollato» i colori dei livelli di F. Ogni stato ha sempre anche la parola e il segno.
- **Niente animazioni**, niente macchie, niente `backdrop-filter` nelle pagine interne.
- La home (`index.html`, `css/affollamento.css`) non cambia.

## Perché

- **Una grafica sola.** Chi passa dalla home all'area riservata non cambia «sito»: stessi colori, stessi caratteri,
  stesso focus.
- **Il rischio è basso.** Le regole di `arcade.css` erano già scritte con le variabili: cambiano i valori, non le
  regole. Le funzioni restano le stesse, e lo dicono i test che c'erano già.
- **Accessibilità (WCAG 2.2 AA).** Ogni coppia testo/fondo del tema è almeno 4,5:1, i bordi dei campi almeno 3:1:
  lo calcola `api/arcade/contrasto-tema-f.mjs`. Con `arcade.css` il cruscotto in tema chiaro aveva due stati sotto
  4,5:1 («regolare» 4,27, «affollato» 3,52); con il tema F non più.
- **Senza animazioni e sfocature** le pagine di lavoro restano leggere anche sul telefono dello stand e sullo schermo
  del cruscotto, acceso tutto il giorno.

## Cosa resta aperto

- La rifinitura (spazi, dettagli da telefono, bersagli da toccare) la fa M9 - T29, partendo dalle sezioni commentate
  di `tema-f.css`.
