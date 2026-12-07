# M9 - T21 · Decisione: livelli di affollamento

Autore: Vincenzo Angellotti (BID) · fatto il 7/12/2026 · ramo `m9-t21-decisione-livelli-di-affollamento`

## Cosa ho fatto

- Ho scritto `docs/decisioni/2026-12-07-livelli-di-affollamento.md`: una sola definizione dei livelli di
  affollamento di un padiglione per la pagina pubblica, l'app e il cruscotto dello staff, con le tre opzioni su dove
  tenere la regola (A, B, C), i loro pro e contro, il lavoro prima dell'11/12 e chi toccano, e la raccomandazione
  (B per l'11/12, A dopo la consegna).
- La definizione è quella che il cruscotto usa già, letta nell'ordine: padiglione senza capienza → «livello non
  disponibile»; `soglia_superata` vero → soglia superata; `percentuale` al 70% o più → affollato; altrimenti
  regolare. Ho scritto i confini uno per uno: il 70% esatto, l'arrotondamento a 4 decimali, la soglia raggiunta e
  la soglia dell'edizione al 70% o sotto.
- Ho portato la decisione al team il 7/12 e, dopo la scelta, ho compilato la sezione 5 («Scelta del team») e messo
  lo stato `[DECISO]`.
- Non ho toccato API, specifica, connector, schema né `cruscotto.js`: li toccano M9 - T22 e M9 - T26.

## Come l'ho provato

Ho controllato nel codice ogni riferimento scritto nella decisione, sul ramo aggiornato con `origin/main` del 7/12.

| Controllo | Esito |
|---|---|
| `cruscotto.js`: costante e regola del livello | `AFFOLLATO = 0.7` (riga 9); `statoDi` (righe 64–66): prima `soglia_superata`, poi `percentuale >= AFFOLLATO`, altrimenti regolare |
| `cruscotto.js`: padiglione senza capienza | `statoDi` non si chiama (riga 73) e l'etichetta del livello non si mostra: la pagina scrive «capienza non indicata» |
| `ServizioPresenze.java`, `perPadiglione` | senza capienza (`null` o `<= 0`) mancano capienza, percentuale e soglia (riga 145); `percentuale` con 4 decimali, `HALF_UP` (riga 149); soglia superata se `persone >= soglia × capienza`, sulle persone e non sulla percentuale arrotondata (riga 151) |
| `Presenze.java` | `capienza` e `sogliaSuperata` sono oggetti (`Integer`, `Boolean`): possono mancare nella risposta |
| `V008__correzioni_v1.sql` | `soglia_avviso_presenze` predefinita 0,90 (riga 24), con il vincolo `> 0 AND <= 1` (riga 28): la soglia può scendere sotto il 70% |
| Specifica e connector | specifica alla versione 1.3.0; nessun campo `livello` né nella specifica né in `ARCADE-Milano.swagger.json` |
| Flusso «Allerta soglia padiglione» | la soglia viene dalla variabile d'ambiente `key_Sogliaallertapadiglione` (predefinita 0,9 nella soluzione), non da `soglia_superata`; il confronto è `presenti / capienza >= soglia` (`greaterOrEquals`) |

## Cosa ho deciso

Il team ha scelto il 7/12 l'**opzione B** (sezione 5 della decisione):

- il livello sta solo nella nuova `GET /api/affollamento` (M9 - T22), fuori da connector e specifica, che restano
  alla 1.3.0;
- l'app (M9 - T26) calcola il livello con `soglia_superata` più il 70% scritto nella decisione, in un posto solo;
- il cruscotto resta com'è;
- la definizione della sezione 3 è confermata, con i suoi confini.

Il 70% resta scritto in tre posti (chiamata pubblica, `cruscotto.js`, app): lo tengono allineati il test ai confini
di M9 - T22 e il confronto con la pagina pubblica di M9 - T26, e ognuno dei tre rimanda alla decisione.

## Cosa resta aperto

1. **La soglia del flusso di allerta.** Il 90% vive anche nella variabile d'ambiente `key_Sogliaallertapadiglione`
   del flusso «Allerta soglia padiglione». Oggi coincide con il database e il calcolo è lo stesso; se il cliente
   cambia la soglia di un'edizione dalla pagina Gestione, il flusso non la segue. Va scritto fra i limiti noti
   della consegna (M9 - T4); allineare il flusso a `soglia_superata` è un'evoluzione.
2. **L'opzione A dopo la consegna:** il campo `livello` anche in `GET /api/presenze` (specifica 1.4.0 e connector
   aggiornato) porterebbe la regola in un posto solo.
