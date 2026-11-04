# M3 - T4 · Specifica OpenAPI 2.0 (12 operazioni)

**Responsabile:** Andrea Comin
**Data:** 04/11/2026
**Ramo:** `m3-t4-specifica-openapi-2-0-12-operazioni`

## Attività svolte

- Realizzata manualmente la specifica OpenAPI 2.0 per l'API ARCADE Milano, secondo la modalità confermata da Firas.
- Descritte le dodici operazioni concordate, con relativi metodi HTTP, percorsi e identificativi `operationId`.
- Definiti i parametri di percorso, query e body previsti dalle operazioni.
- Descritti gli schemi delle richieste e delle risposte.
- Inserite le risposte di errore previste: 401, 403, 404, 409 e 422, secondo l'applicabilità delle singole operazioni.
- Configurati gli header di autenticazione `X-Api-Key` e `X-Utente-Email`.
- Creato il documento di istruzioni per la verifica e l'importazione nel custom connector.

## File prodotti

- `api/specifica/arcade-openapi-2.0.json`
- `api/specifica/LEGGIMI.md`

## Operazioni documentate

| Metodo | Percorso | operationId |
|---|---|---|
| GET | `/api/io` | `chiSonoIo` |
| GET | `/api/listino` | `leggiListino` |
| GET | `/api/stand` | `elencoStand` |
| GET | `/api/espositori` | `elencoEspositori` |
| POST | `/api/preventivi` | `creaPreventivo` |
| GET | `/api/contratti` | `elencoContratti` |
| POST | `/api/contratti/{id_contratto}/approvazione` | `registraEsitoApprovazione` |
| POST | `/api/contratti/{id_contratto}/firma` | `firmaContratto` |
| POST | `/api/contratti/{id_contratto}/pagamenti` | `registraPagamento` |
| GET | `/api/anomalie` | `elencoAnomalie` |
| PATCH | `/api/anomalie/{id}` | `aggiornaAnomalia` |
| GET | `/api/presenze` | `leggiPresenze` |

## Verifiche effettuate

- Parsing del file JSON tramite PowerShell `ConvertFrom-Json`: esito positivo.
- Conteggio delle operazioni: 12.
- Controllo degli identificativi `operationId`: tutti corrispondenti all'elenco previsto.
- Dimensione del file JSON: 25.088 byte, inferiore al limite di 1 MB.

La verifica eseguita conferma la validità sintattica del JSON. Non è stata ancora eseguita una validazione completa con uno strumento specifico Swagger/OpenAPI né l'importazione effettiva nel custom connector.

## Decisioni e aspetti da confermare

- La modalità di redazione manuale è stata confermata da Firas.
- L'host `api.example.invalid` è un segnaposto e dovrà essere sostituito con l'indirizzo effettivo dell'API.
- Alcuni aspetti del contratto dati e delle regole commerciali restano provvisori, in attesa delle conferme progettuali già documentate.
- L'importazione e il test del custom connector sono previsti nell'attività M3-T7.

## Esito

La specifica OpenAPI 2.0 contenente le dodici operazioni e il relativo documento di istruzioni sono stati creati. Restano da eseguire la verifica d'importazione nel custom connector e le eventuali correzioni conseguenti.

## Correzioni del 4/11/2026

Dopo il controllo di Firas (`docs/decisioni/2026-11-04-correzioni-dopo-il-controllo-di-m2-t3-m1-t7-m3-t4.md`):

- Tolto il BOM (3 byte all'inizio) da `arcade-openapi-2.0.json` e da `LEGGIMI.md`: PowerShell lo ignora, `JSON.parse` di Node e `json.load` di Python no.
- Ripristinati gli accenti di questo file, che era stato salvato con la codifica sbagliata.
- La specifica è allineata a `operazioni-api.md`: `quantita` è un intero (almeno 1 nel preventivo), `Contratto.stato` e il filtro `stato` di `elencoContratti` hanno i sei stati, `chiusore` e `gestita_da` sono l'email dell'utente.
- Il controllo è strutturale, fatto con uno script fuori dal repository. Restano da fare, come scritto sopra, la validazione con uno strumento Swagger/OpenAPI e l'importazione nel custom connector (M3 - T5, passo 4, e M3 - T7).
