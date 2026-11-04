# M3 - T4 Â· Specifica OpenAPI 2.0 (12 operazioni)

**Responsabile:** Andrea Comin
**Data:** 04/11/2026
**Ramo:** `m3-t4-specifica-openapi-2-0-12-operazioni`

## AttivitÃ  svolte

- Realizzata manualmente la specifica OpenAPI 2.0 per l'API ARCADE Milano, secondo la modalitÃ  confermata da Firas.
- Descritte le dodici operazioni concordate, con relativi metodi HTTP, percorsi e identificativi `operationId`.
- Definiti i parametri di percorso, query e body previsti dalle operazioni.
- Descritti gli schemi delle richieste e delle risposte.
- Inserite le risposte di errore previste: 401, 403, 404, 409 e 422, secondo l'applicabilitÃ  delle singole operazioni.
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

La verifica eseguita conferma la validitÃ  sintattica del JSON. Non Ã¨ stata ancora eseguita una validazione completa con uno strumento specifico Swagger/OpenAPI nÃ© l'importazione effettiva nel custom connector.

## Decisioni e aspetti da confermare

- La modalitÃ  di redazione manuale Ã¨ stata confermata da Firas.
- L'host `api.example.invalid` Ã¨ un segnaposto e dovrÃ  essere sostituito con l'indirizzo effettivo dell'API.
- Alcuni aspetti del contratto dati e delle regole commerciali restano provvisori, in attesa delle conferme progettuali giÃ  documentate.
- L'importazione e il test del custom connector sono previsti nell'attivitÃ  M3-T7.

## Esito

La specifica OpenAPI 2.0 contenente le dodici operazioni e il relativo documento di istruzioni sono stati creati. Restano da eseguire la verifica d'importazione nel custom connector e le eventuali correzioni conseguenti.
