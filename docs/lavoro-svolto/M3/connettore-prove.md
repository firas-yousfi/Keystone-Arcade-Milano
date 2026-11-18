# M3 - T10 · Stato delle prove del connector sull'API vera

**Autore:** Andrea Comin · **Data:** 18/11/2026 · **Ramo:** `m3-t10-connector-sull-api-vera`

**Stato: prove parzialmente eseguite.** L'API vera è stata pubblicata su Azure e sono state effettuate alcune verifiche tramite il connector Power Platform. L'identificazione dell'utente e la lettura dei contratti funzionano. L'operazione `registraEsitoApprovazione` restituisce un errore di autorizzazione. La condivisione del connettore non è supportata nell'ambiente Developer. La task non è ancora dichiarata completata.
## Attività svolte

- Verificata la consegna di M3-T10 e le regole del repository.
- Verificata la disponibilità dell'API commerciale vera, sviluppata nelle task M3-T8 e M3-T9.
- Pubblicata l'API vera sull'Azure App Service `arcade-keystone-vera`.
- Verificato che l'App Service risulti in esecuzione e che il pacchetto JAR sia stato distribuito.
- Scaricati i log dell'App Service per l'analisi degli errori.
- Individuato un problema nella password di accesso al database configurata nell'App Service.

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

Questa correzione è stata comunicata da chi gestisce la configurazione Azure. Al momento della stesura non è ancora stata verificata nuovamente con una chiamata API riuscita.

## Dati necessari per proseguire

Per eseguire le prove servono:

1. La chiave API di sviluppo corrispondente alla configurazione `ARCADE_CHIAVE_API`, da ricevere privatamente e non inserire nel repository.
2. L'indirizzo email esatto dell'utente attivo nel database, con ruolo `amministratore` o `commerciale`, utilizzato dal criterio del connector tramite `X-Utente-Email`.
3. La conferma che le migrazioni necessarie e i dati commerciali siano disponibili nel database Azure.

Le credenziali non devono essere inserite nei file esportati del connector, nei documenti del repository o nei commit.

## Prove ancora da eseguire

Una volta ricevuti i dati necessari e verificato l'accesso all'API:

- verificare `GET /api/io`;
- verificare le nove operazioni commerciali del connector;
- verificare il preventivo end-to-end sullo stand `P1-A07`, con arredo base, allaccio 6 kW e sconto 10%;
- verificare l'imponibile atteso di **30.704,40 €**;
- riprodurre gli errori previsti: `409` per stand già occupato, `422` per sconto del 25% e `403` per utente senza ruolo;
- segnare come «da riprovare» le tre operazioni di M7: `elencoAnomalie`, `aggiornaAnomalia` e `leggiPresenze`;
- aggiornare ed esportare i file del connector in `power-platform/connettore/`;
- controllare che nei file esportati non siano presenti chiavi o credenziali.

## Risultati delle prove sul connector

Sono state effettuate le seguenti verifiche:

- `chiSonoIo`: esito positivo. L'API identifica l'utente `commerciale@esempio.test` con ruolo `commerciale`.
- `elencoContratti`: esito positivo. La risposta contiene i contratti commerciali, tra cui `C2024-0001`.
- `registraEsitoApprovazione`: esito negativo. L'API restituisce `Il tuo ruolo non può fare questa operazione.`
- Il contratto utilizzato per la prova è `C2024-0001`, con stato `saldato`.
- Tentata la condivisione del connettore da Power Apps. La piattaforma restituisce il messaggio: `La condivisione non è supportata negli ambienti di sviluppo.`

La causa precisa del mancato permesso per `registraEsitoApprovazione` non è stata ancora individuata. Non è stata dichiarata superata questa operazione.

## Stato della consegna

La task rimane aperta. La pubblicazione dell'API vera è stata eseguita, ma non equivale al completamento delle prove richieste da M3-T10.

Non sono state dichiarate superate le nove operazioni commerciali, il preventivo end-to-end o le prove degli errori. La casella M3-T10 in `docs/task/README-STATO.md` non viene spuntata fino al completamento dei criteri previsti dalla consegna.

