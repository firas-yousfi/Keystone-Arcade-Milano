# Un preventivo rifiutato dal direttore commerciale si annulla

Deciso il 10/11/2026 da Firas Yousfi, scrivendo M3 - T9. Stato: `[DECISO]`. Non cambia lo schema (V001–V009) né il contratto API (1.1.0). Persone, ore e date delle task non cambiano.

## 1. Il problema

La task M3 - T9 dice che l'esito `rifiutato` «riapre» il preventivo, e `docs/lavoro-svolto/M1/operazioni-api.md` (§3, chiamata 7) precisa: il preventivo «resta modificabile (stato `bozza` nell'app) e lo stand resta `in preventivo`». Scrivendo l'API ho trovato tre cose che non stanno insieme:

- La specifica 1.1.0 non ha `bozza` fra gli stati di `Contratto.stato` («`bozza` esiste solo nell'app»): l'API non può restituire un contratto in quello stato senza uscire dal contratto.
- `RegoleContratto` (M3 - T8) tratta la bozza come uno stato che non occupa niente: `GET /api/stand` mostra libero uno stand con una bozza.
- L'indice univoco `uq_contratto_edizione_stand` conta invece ogni contratto non `annullato`, bozza compresa: con una bozza sullo stand, un preventivo nuovo darebbe un errore del database.

## 2. Le strade

| | Cosa | Pro | Contro |
|---|---|---|---|
| **A** | Il rifiuto mette il contratto `annullato`, con il commento e l'approvatore registrati. Lo stand torna libero; l'app riapre il preventivo come bozza (la bozza esiste solo nell'app) e ne crea uno nuovo con `POST /api/preventivi` | Nessuna modifica al contratto né allo schema. Lo stato è uno di quelli della specifica. Per `GET /api/stand` e per l'indice il rifiuto libera lo stand nello stesso modo: nessun caso speciale | Fra il rifiuto e il preventivo nuovo lo stand è libero e un altro potrebbe prenderlo. `operazioni-api.md` diceva «resta `in preventivo`» |
| B | Aggiungere `bozza` a `Contratto.stato` (versione 1.2.0): il rifiuto porta il contratto a `bozza` | Lo stand resta «in preventivo» come nel documento | Serve il sì di Firas e un aumento di versione, da riportare in connector (M3 - T7) e API finta (M3 - T6). `GET /api/stand` mostrerebbe comunque libero lo stand con una bozza: andrebbe cambiata anche `RegoleContratto` |

**Scelta: A.** Raccomandata da chi ha scritto M3 - T9 e confermata da Firas il 10/11/2026.

## 3. Cosa cambia

- **API** (M3 - T9): `POST /api/contratti/{id}/approvazione` con `rifiutato` porta il preventivo da `in approvazione` a `annullato` e registra il commento e chi ha deciso (`approvato_da`, `commento_approvazione`). Con `approvato` lo porta a `da firmare`. Il commento resta obbligatorio in tutti e due i casi (decisione del 6/11).
- **Una bozza già presente nel database** (nessuna ne nasce dall'API) non occupa lo stand: un preventivo nuovo sullo stesso stand la annulla, come fa con un preventivo scaduto, nella stessa transazione.
- **Chi deve saperlo**, nelle loro task: Babacar (flusso di approvazione, M5 - T1: dopo il rifiuto il preventivo risulta `annullato`, con il suo commento nel database), Andrea Asselle (app, M4 - T2 e M4 - T3: «riapri» un preventivo rifiutato vuol dire crearne uno nuovo con gli stessi dati) e Vincenzo (API finta, M3 - T6: l'esito `rifiutato` deve restituire `annullato`). Le note «Novità del 10/11» sono scritte nelle loro task (M5 - T1, M4 - T2, M4 - T3 e M3 - T6).
- **Non si riscrive** `operazioni-api.md` (documento già consegnato): lo supera questa nota.

## 4. Come è stato controllato

`bash api/arcade/prova.sh`: `ApprovazioneTest` prova il rifiuto (stato `annullato`, commento e approvatore scritti, stand `libero` nell'elenco degli stand, preventivo nuovo creabile subito, il preventivo rifiutato non si firma), e `PreventiviTest` prova che un preventivo nuovo annulla una bozza e un preventivo scaduto.

## 5. Cosa resta aperto

- **Il commento dell'approvatore non si legge dall'API.** Sta nel database (`commento_approvazione`, `approvato_da`), ma la specifica 1.1.0 non ha campi per restituirlo: chi vuole mostrarlo (M4 - T3, M5 - T1) deve chiederlo con una versione 1.2.0 (due campi facoltativi in `Contratto`), solo con il sì di Firas.
- **Lo stand libero fra rifiuto e nuovo preventivo.** Se in prova capita davvero che un altro lo prenda, si può rimettere la strada B.
