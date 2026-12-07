# M9 - T22 · API pubblica dell'affollamento

Autore: Vincenzo Angellotti (BID) · fatto il 7/12/2026 · ramo `m9-t22-api-pubblica-dell-affollamento`

## Cosa ho fatto

- **`GET /api/affollamento`**, pubblica, per la pagina pubblica (M9 - T24) e l'app (M9 - T26). Risponde così:

  ```json
  {"giorno": "2026-12-18", "ora_dati": "2026-12-18T14:30:00+01:00", "origine": "reale",
   "per_padiglione": [{"padiglione": "P1", "nome": "Console & PC", "livello": "affollato"}, …]}
  ```

  `livello` vale `regolare`, `affollato`, `soglia_superata` o `non_disponibile`, come in
  `mockup/sito/esempio-affollamento.js` (M9 - T23). Non ci sono numeri: né persone, né capienze, né percentuali, né
  la soglia o il picco. `ora_dati` è l'istante che mostra anche `GET /api/presenze`: oggi l'ultimo passo di 5 minuti,
  un giorno passato il picco, il simulatore l'ultima lettura.
- **Chi vede cosa.** Senza il ruolo di amministratore o staff (chi non ha l'accesso, il commerciale, l'espositore,
  chi deve ancora cambiare la password) la risposta è sempre quella dei dati reali di oggi: `giorno` e `origine`
  dell'indirizzo si ignorano, anche se non sono validi (mai un `422`). Amministratore e staff, gli stessi ruoli di
  `GET /api/presenze`, dal login web o con la chiave del connector, scelgono `giorno` e `origine`, con gli stessi
  errori di `GET /api/presenze`; senza `giorno` vale oggi. Senza letture nel giorno: `404` «Nessun dato per il
  giorno richiesto.», mai padiglioni a zero.
- **Classi nuove** in `presenze/`: `ControllerAffollamento` (la chiamata e la scelta di giorno e origine secondo il
  ruolo), `Affollamento` (la risposta) e `LivelloAffollamento` (la regola di M9 - T21, in un posto solo, con un
  commento che rimanda alla decisione e a `cruscotto.js`).
- **`ServizioPresenze`**: il metodo nuovo `affollamento` usa gli stessi dati e lo stesso istante di `leggi`, senza
  query nuove. Il pezzo che calcola i padiglioni all'istante mostrato ora lo usano tutti e due i metodi.
- **`ConfigurazioneSicurezza`**: `permitAll` solo sulla GET di `/api/affollamento`, con il commento su perché è
  pubblica e cosa non mostra.
- **Test**: `AffollamentoTest` (11 casi, su `ProvaFiera`) e `LivelloAffollamentoTest` (5 casi, senza database).
- **`api/arcade/LEGGIMI.md`**: la riga della chiamata, la riga nella tabella «Chi può chiamare cosa», i test della
  fiera e la struttura del pacchetto.
- Non sono cambiati la specifica OpenAPI, il connector, lo schema dei dati, `GET /api/presenze` né `cruscotto.js`.

## Come l'ho provato

| Controllo | Esito |
|---|---|
| `bash prova.sh -Dtest='AffollamentoTest,LivelloAffollamentoTest'` | 16 test, tutti verdi |
| Difetto rimesso: il 70% con `> 0` invece di `>= 0` | 4 test rossi (due di `AffollamentoTest`, due di `LivelloAffollamentoTest`: «7 su 10: 70% esatto», «0,69995 diventa 0,7000»); poi tolto |
| Difetto rimesso: il controller passa `giorno` e `origine` a tutti | 2 test rossi (senza accesso con i parametri; commerciale, espositore e password da cambiare); poi tolto |
| `bash prova.sh` (tutti i test dell'API) | 395 test, 0 falliti, 0 errori |
| `git diff origin/main -- api/specifica power-platform` | vuoto |
| API in locale (`bash avvia.sh`), senza accesso: `/api/affollamento` e `/api/affollamento?origine=simulatore&giorno=2025-12-20` | `404` «Nessun dato per il giorno richiesto.» tutte e due: nel database locale oggi non ci sono letture, e i parametri si ignorano (il 20/12/2025 reale ha dati, ma senza accesso non si chiede) |
| API in locale, senza accesso: `/api/presenze?giorno=2025-12-20` | `401` |

I casi di `AffollamentoTest`:

1. senza accesso: `200`, giorno di oggi, `reale`, i tre padiglioni con nome e livello (un padiglione senza capienza
   è `non_disponibile`);
2. senza accesso con `?giorno=2025-12-20&origine=simulatore`, con il solo giorno passato e con `?giorno=abc&origine=finta`:
   la stessa risposta di oggi, mai `422`;
3. la risposta ha solo `giorno`, `ora_dati`, `origine`, `per_padiglione`, e ogni padiglione solo `padiglione`,
   `nome`, `livello`;
4. lo staff dal web e l'amministratore con la chiave del connector vedono l'anteprima del simulatore; lo staff senza
   parametri vede oggi, come chi non ha l'accesso;
5. commerciale (connector), espositore (web) e staff con la password da cambiare: come chi non ha l'accesso;
6. i confini con capienza 10: 6 → `regolare`, 7 (70% esatto) → `affollato`, 9 (soglia del 90% raggiunta) →
   `soglia_superata`, capienza mancante → `non_disponibile`;
7. soglia dell'edizione al 50%: `affollato` non compare;
8. il livello coincide con la regola del cruscotto applicata a `GET /api/presenze` dello stesso giorno, e `ora_dati`
   è il picco di `GET /api/presenze`;
9. lo staff con giorno o origine non validi: `422` con i messaggi di `GET /api/presenze`;
10. nessuna lettura oggi: `404`; lo staff su un giorno senza letture: `404`;
11. `GET /api/presenze` e `/api/presenze/andamento` senza accesso: `401`; anche `POST /api/affollamento`: `401`.

Le letture di prova si scrivono direttamente in `pulito.ingresso` del database di prova: per oggi nessun biglietto
dello scenario passerebbe le regole di `POST /api/ingressi`. Quelle di oggi sono alle 9:00, con capienza 10 e 3
persone: il livello è `regolare` a qualunque ora si lancino i test. Se lo scenario non ha l'edizione dell'anno di
oggi, il test la aggiunge (la soglia si legge da lì).

## Cosa ho deciso

Le tre scelte confermate da Vincenzo il 7/12, prima di scrivere il codice:

- con amministratore o staff, un `giorno` mancante vale oggi (`GET /api/presenze` darebbe `422`): così la pagina
  pubblica aperta dallo staff senza parametri funziona;
- `giorno` e `origine` li sceglie chi ha le autorità di `hasAnyRole("amministratore", "staff")`, la regola di
  `/api/presenze`: anche la chiave del connector con l'email di un amministratore. Commerciale ed espositore sono
  come chi non ha l'accesso;
- nei test le letture si scrivono in `pulito.ingresso` del database di prova.

Altre scelte:

- il livello si calcola sulla `percentuale` arrotondata a 4 decimali, come fa `cruscotto.js`: 0,69995 è
  `affollato`. La soglia resta sulle persone, come in `GET /api/presenze`;
- l'ordine dei padiglioni è quello di `GET /api/presenze` (per codice);
- un padiglione con capienza 0 è come uno senza capienza: `non_disponibile`, perché `GET /api/presenze` non gli dà
  percentuale.

## Cosa resta aperto

- **La pubblicazione su Azure** è di M9 - T25.
- **La prova a mano con un `200`** l'ho fatta solo nei test: nel database locale oggi non ci sono letture e non c'è
  nessun utente per la chiave del connector. La prova con lo staff e il simulatore si rifà in M9 - T24 (con
  `crea-utente.sh`) e online in M9 - T25.
- **La chiave del connector con un'email sconosciuta** riceve `403` «Utente non riconosciuto» anche qui: lo decide
  `FiltroChiaveApi` prima delle regole, come per ogni chiamata. La pagina pubblica non manda la chiave, quindi non la
  riguarda.
- **La soglia del flusso «Allerta soglia padiglione»** resta nella variabile d'ambiente (aperta in M9 - T21).
