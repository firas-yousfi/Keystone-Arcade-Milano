# Lavoro svolto: decisione su chi scrive l'OpenAPI 2.0

- **Task:** M3-T2
- **Data:** 3 novembre 2026
- **Autore:** Andrea Comin (team BAD)
- **Documento di decisione:** `docs/decisioni/2026-11-03-openapi-2-0-chi-la-scrive.md`
- **Decisione finale:** Firas Yousfi, 3 novembre 2026: alternativa A, specifica scritta a mano.

## Cosa è stato analizzato

Il custom connector di Microsoft Power Platform accetta solo una specifica OpenAPI 2.0, mentre springdoc genera di norma OpenAPI 3.1. Bisogna quindi scegliere come ottenere la specifica compatibile. Si sono confrontate due alternative:

- **A.** scrivere a mano la specifica OpenAPI 2.0;
- **B.** generarla con springdoc (configurato per OpenAPI 3.0) e convertirla in OpenAPI 2.0 con uno strumento.

Il confronto riguarda le 12 operazioni previste per il connector, come descritte in `docs/lavoro-svolto/M1/operazioni-api.md`.

## Fonti consultate

Le fonti sono state consultate il 3 novembre 2026. Non sono state ricontrollate durante la stesura di questo documento.

- Microsoft Learn, definizione OpenAPI per i custom connector: https://learn.microsoft.com/en-us/connectors/custom-connectors/define-openapi-definition
- springdoc, documentazione ufficiale: https://springdoc.org/
- api-spec-converter, repository: https://github.com/lucybot-inc/api-spec-converter
- api-spec-converter, pacchetto npm: https://www.npmjs.com/package/api-spec-converter
- Analisi interna: `docs/analisi/2026-10-28-analisi-requisiti-kpi-dati-roadmap.md`
- Operazioni API: `docs/lavoro-svolto/M1/operazioni-api.md`

## Alternative confrontate

**Alternativa A: scrittura manuale.** Dà controllo diretto sulla specifica e non richiede strumenti di conversione. Lo svantaggio è che la specifica va mantenuta allineata alla vera API. Stima preliminare: 2-3 ore, da confermare quando verrà svolto M3-T4.

**Alternativa B: conversione da springdoc.** Parte dall'API reale, ma richiede Node.js e npm, la configurazione di springdoc per OpenAPI 3.0, l'installazione locale del convertitore, la verifica del risultato, eventuali correzioni manuali e un test di importazione nel connector. Lo strumento individuato, api-spec-converter, ha licenza MIT, ma il progetto cerca un nuovo maintainer e la versione npm è datata. Stima preliminare: 3-5 ore.

Vantaggi, svantaggi, prerequisiti e rischio di disallineamento sono descritti per esteso nel documento di decisione.

## Verifiche eseguite

- Letto `docs/lavoro-svolto/M1/operazioni-api.md`: distingue 17 chiamate complessive, 12 operazioni nel connector e 2 proposte al cliente non incluse. La parte "Cosa resta aperto" riportava la conferma delle 12 operazioni come aperta; questa informazione è superata dalla decisione di Firas del 2 novembre 2026.
- Controllato con `findstr` il documento di analisi: conferma che il connector accetta solo OpenAPI 2.0, che il file deve essere sotto 1 MB, che springdoc genera 3.1 di default (configurabile a 3.0) e che serve convertire o scrivere a mano la specifica. Conferma anche che la vecchia stima di mezza giornata per l'importazione non è più valida.
- Controllata la cartella `docs/decisioni`: il documento di decisione non esisteva prima di questo lavoro.
- Controllata la cartella `docs/lavoro-svolto/M3`: conteneva solo `.gitkeep` e `decisione-hosting-dell-api-in-https.md`. Questo documento non esisteva.
- Controllato con `findstr` che il documento di decisione contenga il campo "Scelta:" (righe 7 e 153). Il 3 novembre il campo diceva "In attesa della decisione di Firas Yousfi"; ora dice la scelta A, compilata da Firas.

## Risultati

- Per questo task, la scrittura a mano risulta l'alternativa più semplice: 12 operazioni sono un perimetro limitato e non si introduce una dipendenza esterna.
- La conversione è più costosa in tempo e dipende da uno strumento poco mantenuto.
- Il documento di decisione contiene quindi una **raccomandazione** di Andrea Comin per l'alternativa A. Non è una decisione.

## Cosa resta aperto

- Niente da decidere: la scelta è l'alternativa A (Firas Yousfi, 3 novembre 2026) e il responsabile della realizzazione è Andrea Comin, come nel piano.
- Resta da fare M3-T4: scrivere la specifica OpenAPI 2.0 delle 12 operazioni, sotto 1 MB, e validarla.
- Il perimetro delle 12 operazioni è già stato confermato da Firas Yousfi il 2 novembre 2026, come riportato in `docs/decisioni/2026-11-02-connector-a-12-operazioni.md`. Non resta quindi da confermare il perimetro.

## Cosa non è stato fatto

- Non è stato installato nessun convertitore (né api-spec-converter né altri strumenti).
- Non è stata ancora scritta la specifica OpenAPI.
- Non è stata fatta nessuna prova di conversione o di importazione nel custom connector.
- Non è stata presa nessuna decisione al posto di Firas.
- Non è stato modificato nessun documento esistente nel repository