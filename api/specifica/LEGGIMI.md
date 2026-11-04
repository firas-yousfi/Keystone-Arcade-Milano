# Specifica OpenAPI 2.0 – ARCADE Milano

## Contenuto

Il file `arcade-openapi-2.0.json` descrive le dodici operazioni previste per l'API ARCADE Milano.

La specifica utilizza OpenAPI 2.0 (Swagger) ed è predisposta per l'importazione in un custom connector di Microsoft Power Platform.

## Autenticazione

Le operazioni utilizzano due header HTTP:

- `X-Api-Key`: chiave API.
- `X-Utente-Email`: email dell'utente autenticato.

Entrambi gli header sono obbligatori. Le chiavi reali non devono essere inserite nella specifica o nella documentazione.

## Verifica

La sintassi JSON è stata verificata con PowerShell tramite `ConvertFrom-Json`.

È stato inoltre verificato che:

- il documento dichiari `swagger: "2.0"`;
- siano presenti esattamente dodici operazioni;
- gli identificativi `operationId` corrispondano alle operazioni concordate;
- la dimensione del file sia inferiore a 1 MB.

La verifica di importazione nel custom connector Power Platform è prevista nell'attività M3-T7. La validazione sintattica JSON non sostituisce tale verifica.

## Importazione nel custom connector

1. Aprire Power Apps e accedere alla sezione relativa ai custom connector.
2. Creare un nuovo custom connector scegliendo l'importazione da file OpenAPI.
3. Selezionare `arcade-openapi-2.0.json`.
4. Verificare le operazioni, i parametri, gli schemi delle richieste e le risposte.
5. Configurare gli header di autenticazione richiesti.
6. Completare la configurazione e verificare il connector nell'ambiente previsto.

L'importazione e il test effettivo devono essere svolti nell'ambiente autorizzato, utilizzando credenziali valide fornite dal responsabile del progetto.

## Manutenzione

Quando cambia il contratto dell'API:

1. aggiornare la specifica OpenAPI insieme alle modifiche dell'API;
2. mantenere coerenti percorsi, metodi HTTP e `operationId`;
3. aggiornare parametri, schemi e risposte;
4. verificare nuovamente la sintassi JSON e il numero delle operazioni;
5. ripetere il test di importazione nel custom connector.

Le decisioni ancora provvisorie devono essere confermate prima di essere considerate definitive.

## Note

- Host e indirizzo utilizzati nella specifica sono segnaposto.
- Le date utilizzano il formato `AAAA-MM-GG`.
- Gli importi sono espressi in euro.
- Le percentuali sono rappresentate come frazioni: `0.10` equivale al 10%.
- I campi e le denominazioni seguono il dizionario dati e la documentazione delle operazioni API.
