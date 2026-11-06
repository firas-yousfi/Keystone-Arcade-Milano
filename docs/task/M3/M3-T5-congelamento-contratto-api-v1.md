# M3 - T5 · Congelamento contratto API v1

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Firas Yousfi |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | venerdì 6/11 |
| **Ramo** | `m3-t5-congelamento-contratto-api-v1` |
| **Dipende da** | M1 - T5, M3 - T4 |
| **Sblocca** | M3 - T6, M3 - T7, M3 - T8 |

## Obiettivo

Dopo il SAL 1 fissare la versione 1 del contratto API: la specifica OpenAPI 2.0 con le correzioni del SAL e il numero di versione. Da qui si cambia solo con l'accordo di Firas.

## Contesto

- Al SAL 1 del 6/11 schema e contratto API vengono congelati (commessa p. 2). Il contratto è la specifica OpenAPI 2.0 (M3 - T4).
- Dopo il congelamento il connector (M3 - T7), l'API (M3 - T8, T9), il Power Apps (M4) e i flussi (M5) la usano: cambiarla costa lavoro a tre persone del BAD.
- Se il docente non conferma la strada A (D1), tutta M3 e M4 cambiano: la decisione va scritta con la risposta.
- **Novità del 5/11 (risposte del cliente, `docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).** Il contratto v1 deve avere queste correzioni. `GET /api/listino` restituisce anche i parametri dell'edizione `data_limite_vendite` (3/12/2026 per il 2026), `validita_preventivo_giorni` (30), `soglia_sconto_senza_approvazione` (0,10) e `aliquota_iva` (0,22, da confermare). La risposta di `creaPreventivo` ha `valido_fino_al`, `iva_eur` e `totale_con_iva_eur` (contratti e pagamenti restano sull'imponibile); la firma di un preventivo scaduto dà `409` «Preventivo scaduto». Uno sconto oltre il 10% e fino al 20% nasce `in approvazione`; fino al 10% nasce `da firmare`. Le presenze usano la regola nuova (ogni lettura valida è una persona), e capienza e soglia di avviso vengono dal database. `POST /api/visite` ha `scansionato_da = stand`. `GET /api/classifica` e `GET /api/passaporto/{codice_biglietto}` non entrano nella v1 (passaporto non approvato). **Nessuna operazione nuova:** il connector resta a 12. Se la specifica di M3 - T4 non ha questi campi, si aggiungono qui, prima di fissare `1.0.0`.
- **Novità del 6/11.** Al SAL 1 il cliente e il docente hanno confermato le scelte del team (comunicato da Firas): nessuna osservazione da accogliere o scartare sul contratto. Il commento dell'approvazione è obbligatorio sempre (`422` senza commento). La prova di importazione nel connector e l'avviso a Vincenzo e Andrea Asselle sono nelle note delle loro task (M3 - T7, M3 - T6, M4 - T2).

**Domande collegate** (testo intero, dall'analisi §11):

- **D1** (nell'elenco al docente del mockup: n. 1): «Conferma della strada A: Power Apps → custom connector → API Spring Boot → PostgreSQL.»
- **D2** (nell'elenco al docente del mockup: n. 2): «Il brief completo non esiste: possiamo definire noi endpoint e criteri di accettazione e dichiararli al SAL 1?»

## Input

| Cosa | Dove |
|---|---|
| Specifica | `api/specifica/arcade-openapi-2.0.json` (M3 - T4) |
| Operazioni | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Osservazioni del SAL 1 | appunti presi il 6/11; esito completo in M1 - T10 |

## Cosa produrre

- `docs/decisioni/<data>-congelamento-contratto-api-v1.md`: numero di versione (`1.0.0`), correzioni rispetto alla bozza, regola di modifica.
- `api/specifica/arcade-openapi-2.0.json` con `info.version` = `1.0.0`.
- `docs/lavoro-svolto/M3/congelamento-contratto-api-v1.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m3-t5-congelamento-contratto-api-v1` da `origin/main` e spingilo.
2. Raccogli le osservazioni del SAL 1 sul contratto e sulla strada A.
3. Correggi la specifica; scrivi `info.version` = `1.0.0`.
4. L'importazione nel connector la prova Andrea Comin in M3 - T7 (decisione di Firas, 6/11): la sua nota dice cosa fare.
5. Scrivi il documento: versione, correzioni, regola «si cambia solo con il sì di Firas e aumentando la versione».
6. Scrivi `docs/lavoro-svolto/M3/congelamento-contratto-api-v1.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. L'avviso del congelamento a Andrea Comin, Vincenzo (API finta) e Andrea Asselle (Power Apps) sta nelle loro task: M3 - T7, M3 - T6 e M4 - T2 (nota del 6/11). Commit, push e pull request.

## Fatto quando

- La specifica ha `info.version` = `1.0.0` e pesa meno di 1 MB.
- La specifica ha i campi e gli errori del 5/11 (Contesto).
- Il documento di congelamento ha data, versione, correzioni e regola di modifica.
- La prova di importazione è affidata a Andrea Comin in M3 - T7 e l'avviso a Vincenzo e Andrea Asselle è scritto nelle loro task (nota del 6/11).
- Il file `docs/lavoro-svolto/M3/congelamento-contratto-api-v1.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c '"version": "1.0.0"' api/specifica/arcade-openapi-2.0.json   # almeno 1
ls -l api/specifica/arcade-openapi-2.0.json   # meno di 1048576 byte
```

## Cosa NON fare

- Non cambiare il contratto dopo il congelamento senza il sì di Firas.
- Non togliere operazioni già usate.
- Non rinominare gli `operationId`.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m3-t5-congelamento-contratto-api-v1`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Il contratto dell'API è congelato alla versione 1.0.0 dopo il SAL 1`
- **Pull request:** titolo `M3 - T5 Congelamento contratto API v1`. Nel testo scrivi cosa è cambiato rispetto alla bozza e quali osservazioni del SAL 1 non hai accolto.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M3 - T5** …` e aggiungi in fondo alla riga `· fatto il 6/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
