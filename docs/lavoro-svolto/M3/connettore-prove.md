# M3 - T10 · Stato delle prove del connector sull'API vera

**Autore:** Andrea Comin · **Data:** 18/11/2026 · **Ramo:** `m3-t10-connector-sull-api-vera`

**Stato: prove parzialmente eseguite.** L'API vera è stata pubblicata su Azure e sono state effettuate verifiche tramite il connector Power Platform. Alcune operazioni di lettura e creazione hanno restituito risposte positive; altre hanno evidenziato errori di autorizzazione o di risorsa. Le operazioni che avrebbero modificato contratti, pagamenti o anomalie non sono state eseguite su dati reali.

## Attività svolte

- Verificata la consegna di M3-T10 e le regole del repository.
- Verificata la disponibilità dell'API commerciale vera, sviluppata nelle task M3-T8 e M3-T9.
- Pubblicata l'API vera sull'Azure App Service `arcade-keystone-vera`.
- Verificato che l'App Service risulti in esecuzione e che il pacchetto JAR sia stato distribuito.
- Scaricati i log dell'App Service per l'analisi degli errori.
- Individuato un problema nella password di accesso al database configurata nell'App Service.
- Configurato e utilizzato il connector personalizzato `ARCADE Milano` in Power Apps.
- Eseguite prove sulle operazioni di lettura e creazione disponibili nel connector.
- Consultata la specifica OpenAPI 2.0 per verificare i parametri e i vincoli delle operazioni non eseguite.

## Ambiente pubblicato

- **App Service:** `arcade-keystone-vera`
- **Gruppo di risorse:** `arcade-keystone`
- **Regione:** Norway East
- **Database:** `arcade`
- **Server PostgreSQL:** `arcade-keystone-pg.postgres.database.azure.com`
- **Porta:** `5432`
- **Connessione:** SSL obbligatorio
- **Indirizzo API:**

  `https://arcade-keystone-vera-dfhka4edf9hnfne9.norwayeast-01.azurewebsites.net`

La pubblicazione è stata eseguita da Azure Cloud Shell con Azure CLI. Il pacchetto distribuito è `target/arcade-0.0.1-SNAPSHOT.jar`.

## Problema di configurazione

Durante le prime chiamate all'API si sono verificati errori HTTP 500. Dall'analisi dei log e delle comunicazioni ricevute è emerso un problema con la password del database configurata nell'App Service.

Successivamente è stato comunicato che:
- la password dell'App Service era errata;
- la password è stata corretta;
- l'applicazione è stata riavviata.

La correzione è stata comunicata da chi gestisce la configurazione Azure.

## Risultati delle prove sul connector

| Operazione | Risultato | Note |
|---|---|---|
| `chiSonoIo` | Positivo | Identificazione dell'utente `commerciale@esempio.test`, ruolo `commerciale`. |
| `leggiListino` | Positivo | Lettura del listino commerciale. |
| `elencoStand` | Positivo | Lettura degli stand. |
| `elencoEspositori` | Positivo | Lettura degli espositori. |
| `creaPreventivo` | Positivo | Risposta HTTP 201; l'operazione ha creato un preventivo reale. |
| `elencoContratti` | Positivo | Restituisce l'elenco dei contratti, tra cui `C2024-0001`. |
| `registraEsitoApprovazione` | Negativo | Restituito errore di autorizzazione: `Il tuo ruolo non può fare questa operazione.` |
| `firmaContratto` | Non eseguita | Specifica verificata; non è stata registrata una firma su un contratto reale. |
| `registraPagamento` | Non eseguita | Specifica verificata; non sono stati registrati pagamenti fittizi. |
| `elencoAnomalie` | Negativo | Restituito errore di risorsa non trovata (404), anche riprovando con il filtro `stato=da_gestire`. |
| `aggiornaAnomalia` | Non eseguita | Specifica verificata; non sono state modificate anomalie reali. |
| `leggiPresenze` | Negativo | Restituito errore di autorizzazione (403): `Il tuo ruolo non può fare questa operazione.` |

### Dettagli delle verifiche

**`creaPreventivo`**

È stata effettuata una chiamata con:
- edizione: `2026`;
- codice stand: `P1-A01`;
- espositore: `ESP001`;
- voce: `EX-ARR`;
- quantità: `36`.

L'API ha restituito HTTP 201. La chiamata ha quindi creato un preventivo reale e non deve essere considerata una prova priva di effetti sui dati.

**`registraEsitoApprovazione`**

La specifica OpenAPI prevede:
- `esito`: `approvato` oppure `rifiutato`;
- `commento`: obbligatorio;
- `approvato_da`: facoltativo.

L'operazione ha restituito un errore di autorizzazione. Non sono state effettuate ulteriori modifiche allo stato dei contratti.

**`firmaContratto`**

La specifica prevede:
- `id_contratto`: obbligatorio;
- `data_firma`: facoltativa, formato `AAAA-MM-GG`;
- se la data non viene indicata, il sistema utilizza la data corrente.

L'operazione non è stata eseguita per evitare di modificare lo stato di un contratto reale.

**`registraPagamento`**

La specifica prevede:
- `tipo`: `acconto` oppure `saldo`;
- `pagato_il`: obbligatorio, formato `AAAA-MM-GG`;
- `importo_eur`: facoltativo.

L'operazione non è stata eseguita per evitare di registrare pagamenti fittizi.

**`elencoAnomalie`**

La chiamata ha restituito un errore di risorsa non trovata (404), anche dopo aver provato il filtro `stato=da_gestire`. La causa non è stata individuata.

**`aggiornaAnomalia`**

La specifica prevede un identificativo numerico dell'anomalia e uno stato (`corretta` oppure `esclusa`). L'operazione non è stata eseguita perché avrebbe modificato un'anomalia reale.

**`leggiPresenze`**

È stata provata con:
- giorno: `2026-11-18`;
- origine: `simulatore`.

L'API ha restituito un errore 403 per ruolo non autorizzato.

## Condivisione del connector

È stata tentata la condivisione del connettore da Power Apps. La piattaforma restituisce il messaggio:

`La condivisione non è supportata negli ambienti di sviluppo.`

Il connettore personalizzato risulta comunque presente nell'ambiente Developer.

## Sicurezza e credenziali

Le credenziali non devono essere inserite nei file esportati del connector, nei documenti del repository o nei commit.

La chiave API di sviluppo e le eventuali credenziali devono essere comunicate privatamente e conservate fuori dal repository.

## Prove ancora da completare

- Individuare la causa del 404 restituito da `elencoAnomalie`.
- Verificare i permessi necessari per `registraEsitoApprovazione` e `leggiPresenze`.
- Eseguire le prove delle operazioni di modifica solo con dati di test dedicati e autorizzati.
- Verificare il preventivo end-to-end sullo stand `P1-A07`, con arredo base, allaccio 6 kW e sconto 10%.
- Verificare l'imponibile atteso di **30.704,40 €**.
- Riprodurre gli errori previsti: `409` per stand già occupato, `422` per sconto del 25% e `403` per utente senza ruolo.
- Aggiornare ed esportare i file del connector in `power-platform/connettore/`.
- Controllare che nei file esportati non siano presenti chiavi o credenziali.

## Stato della consegna

La task M3-T10 rimane aperta.

La pubblicazione dell'API vera e le prove effettuate sul connector rappresentano un avanzamento, ma non equivalgono al completamento di tutti i criteri previsti dalla consegna.

La casella M3-T10 in `docs/task/README-STATO.md` non viene spuntata fino al completamento delle verifiche richieste.
