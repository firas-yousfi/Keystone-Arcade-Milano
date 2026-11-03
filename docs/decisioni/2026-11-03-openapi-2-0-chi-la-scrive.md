# Decisione: chi scrive l'OpenAPI 2.0 del custom connector

- **Task:** M3-T2
- **Data:** 3 novembre 2026
- **Preparato da:** Andrea Comin (team BAD)
- **Decisione finale:** Firas Yousfi
- **Scelta:** A. La specifica OpenAPI 2.0 si scrive a mano (Firas Yousfi, 3 novembre 2026).

## Contesto

Il progetto prevede un custom connector per Microsoft Power Platform, che permette alle app e ai flussi di chiamare l'API di Arcade Milano. Per crearlo serve una specifica OpenAPI nel formato accettato da Microsoft. Bisogna quindi decidere come ottenerla.

Questo documento confronta le due strade possibili e contiene una raccomandazione. La scelta di Firas è in fondo, nella sezione «Decisione».

## Vincoli di Microsoft

Secondo la documentazione ufficiale di Microsoft Learn:

- il custom connector richiede una specifica OpenAPI 2.0 (Swagger);
- OpenAPI 3.0 non è supportato direttamente;
- il file deve essere inferiore a 1 MB.

## Cosa genera springdoc

Secondo la documentazione ufficiale di springdoc:

- il formato predefinito è OpenAPI 3.1;
- si può configurare per generare OpenAPI 3.0;
- non genera direttamente Swagger/OpenAPI 2.0.

Di conseguenza la specifica generata da springdoc non è importabile così com'è nel custom connector. Serve scriverla a mano oppure convertirla.

Nota: la stima precedente di mezza giornata per importare il file non è più valida.

## Perimetro: le 12 operazioni del connector

Il documento di riferimento è `docs/lavoro-svolto/M1/operazioni-api.md` (scritto il 2 novembre 2026). Distingue:

- 17 chiamate API complessive;
- 12 operazioni previste per il custom connector;
- 2 operazioni proposte al cliente ma non incluse nel connector (`GET /api/classifica` e `GET /api/passaporto/{codice_biglietto}`).

Le 12 operazioni previste per il connector sono:

1. `GET /api/io` - chiSonoIo
2. `GET /api/listino` - leggiListino
3. `GET /api/stand` - elencoStand
4. `GET /api/espositori` - elencoEspositori
5. `POST /api/preventivi` - creaPreventivo
6. `GET /api/contratti` - elencoContratti
7. `POST /api/contratti/{id_contratto}/approvazione` - registraEsitoApprovazione
8. `POST /api/contratti/{id_contratto}/firma` - firmaContratto
9. `POST /api/contratti/{id_contratto}/pagamenti` - registraPagamento
10. `GET /api/anomalie` - elencoAnomalie
11. `PATCH /api/anomalie/{id}` - aggiornaAnomalia
12. `GET /api/presenze?giorno=` - leggiPresenze

Rispetto alle nove operazioni inizialmente previste ne sono state aggiunte tre: elencoEspositori, elencoContratti e registraEsitoApprovazione.

**Nota:** il perimetro di 12 operazioni è stato deciso da Firas Yousfi il 2 novembre 2026 (`docs/decisioni/2026-11-02-connector-a-12-operazioni.md`, stato `[DECISO]`). Il documento `operazioni-api.md`, scritto prima di quella decisione, indicava la conferma come ancora aperta.

Il contratto API è previsto in freeze al SAL1 del 6 novembre 2026. Dopo tale data, le modifiche richiedono l'accordo di Firas e l'aggiornamento della versione.

## Alternativa A: scrittura manuale

Si scrive direttamente una specifica OpenAPI 2.0 per le 12 operazioni del connector.

**Vantaggi**

- controllo diretto sulla specifica;
- nessuna dipendenza da strumenti di conversione;
- perimetro relativamente limitato (12 operazioni);
- ogni endpoint può essere verificato con precisione.

**Svantaggi**

- la specifica va mantenuta allineata alla vera API;
- esiste il rischio di avere due rappresentazioni da aggiornare;
- ogni modifica agli endpoint va riportata anche nella specifica.

**Stima oraria preliminare:** 2-3 ore per realizzazione e verifica, da confermare quando verrà svolto M3-T4.

**Prerequisiti**

- documentazione delle operazioni API (`docs/lavoro-svolto/M1/operazioni-api.md`) come riferimento;
- perimetro delle 12 operazioni confermato;
- nessuna installazione di software.

## Alternativa B: generazione con springdoc e conversione

Si genera la specifica con springdoc (configurato per OpenAPI 3.0) e poi la si converte in OpenAPI 2.0 con uno strumento.

Lo strumento individuato è **api-spec-converter**:

- supporta la conversione da OpenAPI 3.0.x a Swagger/OpenAPI 2.0;
- licenza MIT;
- il progetto segnala di essere alla ricerca di un nuovo maintainer;
- la versione disponibile su npm è piuttosto datata.

Questi ultimi due aspetti vanno considerati nella valutazione: un progetto poco mantenuto può avere limiti o bug non corretti.

**Vantaggi**

- la specifica parte dall'API reale, quindi il rischio di disallineamento iniziale è minore;
- meno lavoro di scrittura a mano.

**Svantaggi**

- si introduce una dipendenza esterna datata e con maintainer da cercare;
- la conversione può essere incompleta o non compatibile, quindi servono verifica ed eventuali correzioni manuali;
- servono Node.js e npm;
- il risultato va comunque testato con l'importazione nel custom connector.

**Stima oraria preliminare:** 3-5 ore, comprese configurazione, installazione locale, conversione, correzioni e verifica.

**Prerequisiti**

- Node.js e npm;
- configurazione di springdoc per generare OpenAPI 3.0;
- installazione locale del convertitore nel progetto;
- conversione, verifica della specifica prodotta ed eventuali correzioni manuali;
- test di importazione nel custom connector.

Nel task M3-T2 il convertitore **non** viene installato: lo strumento viene solo valutato.

## Rischio di disallineamento con la vera API

Il rischio riguarda soprattutto l'alternativa A: la specifica scritta a mano può diventare diversa dall'API reale se il contratto cambia.

Per gestirlo:

- usare la documentazione delle operazioni API come riferimento;
- aggiornare la specifica ogni volta che cambia il contratto;
- ricordare che dopo il freeze del 6 novembre 2026 (SAL1) le modifiche richiedono l'accordo di Firas e l'aggiornamento della versione.

Anche con l'alternativa B il rischio non sparisce del tutto: la conversione può produrre una specifica da correggere a mano, e dopo le correzioni manuali va comunque tenuta allineata.

## Raccomandazione di Andrea

Si raccomanda l'**alternativa A: scrittura manuale**.

Motivazioni:

- il numero di operazioni è limitato (12);
- non si introduce una dipendenza aggiuntiva;
- si mantiene il controllo sulla specifica;
- si evita il rischio di conversioni incomplete o non compatibili.

Questa è una raccomandazione, non una decisione definitiva.

## Decisione

**Scelta:** A. La specifica OpenAPI 2.0 si scrive a mano (Firas Yousfi, 3 novembre 2026).

**Responsabile della realizzazione (M3-T4):** Andrea Comin, come nel piano (Firas Yousfi, 3 novembre 2026).

**Motivo.** Oltre a quelli della raccomandazione, uno di tempo: la conversione parte dal codice dell'API, che nasce in M3 - T8 (10/11), mentre la specifica serve prima, in M3 - T4 (5/11), per l'API finta di M3 - T6 e per il congelamento del contratto in M3 - T5 (6/11).

**Allineamento con l'API.** Vale quanto scritto in «Rischio di disallineamento»: la specifica si aggiorna a ogni cambio del contratto e, dopo il congelamento del 6/11 (SAL 1), cambia solo con l'accordo di Firas e un nuovo numero di versione.

## Fonti consultate

Data di consultazione: 3 novembre 2026.

- Microsoft Learn, definizione OpenAPI per i custom connector: https://learn.microsoft.com/en-us/connectors/custom-connectors/define-openapi-definition
- springdoc, documentazione ufficiale: https://springdoc.org/
- api-spec-converter, repository: https://github.com/lucybot-inc/api-spec-converter
- api-spec-converter, pacchetto npm: https://www.npmjs.com/package/api-spec-converter
- Analisi interna: `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md`
- Operazioni API: `docs/lavoro-svolto/M1/operazioni-api.md`