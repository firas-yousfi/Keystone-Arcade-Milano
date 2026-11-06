# Contratto API 1.1.0: la percentuale delle maggiorazioni nel listino

Deciso il 6/11/2026 da Firas Yousfi, scrivendo M3 - T8. Stato: `[DECISO]`. Completa `docs/decisioni/2026-11-06-congelamento-contratto-api-v1.md`, che non si riscrive: la 1.0.0 resta com'è e la 1.1.0 aggiunge un campo. Persone, ore e date delle task non cambiano.

## 1. Il problema

Le tre maggiorazioni di posizione (`MAGG-ANGOLO`, `MAGG-PENISOLA`, `MAGG-ISOLA`) non sono un prezzo in euro: sono una percentuale sul prezzo dell'area (0,10, 0,15 e 0,25; unità «% su area»). Nel database stanno in `commerciale.voce_listino.percentuale`; nel foglio `Listino_2026` stanno invece nella colonna del prezzo, «che non sono euro». La definizione `VoceListino` della specifica 1.0.0 ha soltanto `prezzo_unitario_eur`: per le maggiorazioni non c'è nessun posto dove mettere il valore, e `GET /api/listino` non poteva dirlo. L'anteprima del preventivo in Power Apps (M4 - T2) deve mostrare la maggiorazione e i parametri non devono stare nel codice dell'app.

## 2. Le strade

| | Cosa | Pro | Contro |
|---|---|---|---|
| **A** | Un campo facoltativo `percentuale` in `VoceListino`, solo per le maggiorazioni. Versione 1.1.0 | Il valore sta nel database e arriva all'app dal listino. È compatibile: chi usa la 1.0.0 non vede differenze | Va riportato nel connector, nell'API finta e nell'app |
| B | Lasciare la 1.0.0 e mettere le tre percentuali dentro Power Apps | Nessuna modifica al contratto | Un parametro del listino sta nel codice dell'app e va tenuto uguale a mano al database |
| C | Mettere la frazione in `prezzo_unitario_eur`, come nel foglio | Nessuna modifica al contratto | Un campo in euro con un valore che non è in euro: chi somma i prezzi sbaglia |

**Scelta: A.** Raccomandata da chi ha scritto M3 - T8 e confermata da Firas il 6/11/2026. Si fa subito perché il connector (M3 - T7) e l'API finta (M3 - T6) non hanno ancora consumato la specifica e l'app (M4 - T2) non ha ancora letto il listino.

## 3. Cosa cambia

- **Specifica** (`api/specifica/arcade-openapi-2.0.json`): `info.version` da `1.0.0` a `1.1.0`; in `VoceListino` il nuovo campo `percentuale` (numero, frazione: 0.10 equivale al 10%), solo per le maggiorazioni; `prezzo_unitario_eur` dice a parole che per le maggiorazioni manca. Nient'altro: dodici operazioni, percorsi, `operationId`, header e tutti gli altri campi restano quelli della 1.0.0. Numerazione secondo la regola del 6/11: `1.1.0` perché si aggiunge un campo facoltativo.
- **API** (M3 - T8): `GET /api/listino` restituisce `percentuale` per le tre maggiorazioni e non restituisce `prezzo_unitario_eur` per loro; le altre voci non hanno `percentuale`.
- **Chi deve fare qualcosa**, con una nota «Novità del 6/11» nelle loro task: Vincenzo (API finta, M3 - T6: il campo facoltativo), Andrea Comin (connector, M3 - T7: importare la 1.1.0 e non la 1.0.0) e Andrea Asselle (preventivo, M4 - T2: leggere la percentuale dal listino). M3 - T9 (mia) usa le percentuali dal database per calcolare il preventivo.

## 4. Come è stato controllato

- Lo strumento di M3 - T5 (`_fuori-repository/strumenti-di-controllo/controlla-specifica.mjs`) sulla specifica nuova: 23 controlli su 24 passano; l'unico che fallisce è quello che pretende `info.version` uguale a `1.0.0`. Con la versione attesa portata a `1.1.0` in una copia, passano tutti e 24.
- `bash api/arcade/prova.sh`: 40 test su 40. Il test di conformità controlla il listino contro la specifica.
- Rimetti il difetto: con l'API che non restituisce la percentuale i test falliscono (2); con la specifica rimessa alla 1.0.0 e l'API che restituisce la percentuale i test falliscono (7), con il motivo `$.voci[1].percentuale: campo non previsto dalla specifica`: il test di conformità si accorge del campo in più.

## 5. Cosa resta aperto

- **Lo strumento di controllo** `controlla-specifica.mjs` sta fuori dal repository e aspetta ancora la versione `1.0.0`: va aggiornato da chi lo usa.
- **L'importazione nel connector** con la 1.1.0 la prova Andrea Comin in M3 - T7: se non si importa, lo dice a Firas. Il campo è facoltativo, quindi è un rischio basso.
- **`docs/lavoro-svolto/M1/operazioni-api.md`** (esempio del listino) resta com'è, come dice la regola per i documenti già consegnati: lo supera questa nota.
