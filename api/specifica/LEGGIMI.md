# Specifica OpenAPI 2.0 – ARCADE Milano

## Contenuto

Il file `arcade-openapi-2.0.json` descrive le dodici operazioni previste per l'API ARCADE Milano.

La specifica utilizza OpenAPI 2.0 (Swagger) ed è predisposta per l'importazione in un custom connector di Microsoft Power Platform.

## Versione e regola di modifica

La versione è la `1.3.0` (`info.version`). La 1.0.0 è stata congelata il 6/11/2026 dopo il SAL 1 (M3 - T5; decisione in `docs/decisioni/2026-11-06-congelamento-contratto-api-v1.md`); la 1.1.0, dello stesso giorno, aggiunge il campo facoltativo `percentuale` alle voci del listino, per le maggiorazioni (decisione in `docs/decisioni/2026-11-06-contratto-api-1-1-0-percentuale-delle-maggiorazioni.md`); la 1.2.0, del 21/11/2026, dichiara l'utente che chiama (`X-Utente-Email`) come parametro obbligatorio di ogni operazione, e fa dire al contratto chi ha deciso lo sconto (`approvato_da`), il suo commento (`commento_approvazione`) e fino a quando vale il preventivo (`valido_fino_al`, anche nell'elenco) (decisione in `docs/decisioni/2026-11-21-contratto-1-2-0.md`); la 1.3.0, del 26/11/2026, aggiunge lo stato `disdetto`, in ogni contratto `aliquota_iva`, `iva_eur`, `totale_con_iva_eur`, `disdetto_il` e `dovuto_disdetta_eur`, e nel listino i `destinatari` dei messaggi automatici (decisione in `docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`). Da qui si cambia solo con il sì di Firas Yousfi e aumentando la versione: `1.0.1` se cambiano solo le descrizioni, `1.1.0` se si aggiungono campi o parametri facoltativi, `2.0.0` se cambia o sparisce qualcosa che già funziona. Ogni cambio va riportato nel connector, nell'API, in Power Apps e nei flussi.

Questo file descrive solo le dodici operazioni del connector. Le altre chiamate dell'API (ingressi ai varchi, visite agli stand, visite dell'espositore, login delle pagine web) non passano dal connector e non sono qui: la loro forma è in `docs/lavoro-svolto/M1/operazioni-api.md`.

## Autenticazione

Le operazioni utilizzano due header HTTP:

- `X-Api-Key`: chiave API.
- `X-Utente-Email`: email dell'utente che chiama. Dalla 1.2.0 non è più una definizione di sicurezza ma un parametro obbligatorio (`in: header`) di ognuna delle dodici operazioni: il connector di Power Platform accetta una sola chiave nella sicurezza, e con un valore fisso nel criterio tutti gli utenti dell'app risultavano lo stesso. L'app e i flussi lo passano a ogni chiamata, con l'email di chi usa l'app o di chi ha avviato il flusso.

Entrambi gli header sono obbligatori. Le chiavi reali non devono essere inserite nella specifica o nella documentazione.

## Verifica

La sintassi JSON è stata verificata con PowerShell tramite `ConvertFrom-Json`.

È stato inoltre verificato che:

- il documento dichiari `swagger: "2.0"`;
- siano presenti esattamente dodici operazioni;
- gli identificativi `operationId` corrispondano alle operazioni concordate;
- la dimensione del file sia inferiore a 1 MB;
- tutti i riferimenti `$ref` si risolvano, gli `operationId` siano unici e non ci siano definizioni inutilizzate;
- ci siano i campi delle risposte del cliente del 5/11: parametri dell'edizione nel listino, scadenza, IVA e totale con IVA nel preventivo, errore `409` «Preventivo scaduto» alla firma.

La verifica di importazione nel custom connector Power Platform è prevista nell'attività M3-T7. La validazione sintattica JSON non sostituisce tale verifica.

## Validazione con uno strumento

`bash valida.sh` valida la specifica con openapi-generator-cli (versione 7.21.0) dentro Docker: sul computer non si installa niente. Deve finire con «ok: la specifica è valida». Lo strumento segnala come errore, per esempio, un parametro di percorso non dichiarato; un riferimento `$ref` rotto lo segnala invece solo come avviso («Unused model») e finirebbe con uscita 0: per questo lo script pretende la frase «No validation issues detected.» e non si fida dell'uscita da sola. Provata l'8/11/2026 sulla versione 1.1.0: nessun problema.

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
