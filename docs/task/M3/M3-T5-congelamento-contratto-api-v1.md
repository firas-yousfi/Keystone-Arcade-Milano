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
| **Sblocca** | M3 - T8 |

## Obiettivo

Dopo il SAL 1 fissare la versione 1 del contratto API: la specifica OpenAPI 2.0 con le correzioni del SAL e il numero di versione. Da qui si cambia solo con l'accordo di Firas.

## Contesto

- Al SAL 1 del 6/11 schema e contratto API vengono congelati (commessa p. 2). Il contratto è la specifica OpenAPI 2.0 (M3 - T4).
- Dopo il congelamento il connector (M3 - T7), l'API (M3 - T8, T9), il Power Apps (M4) e i flussi (M5) la usano: cambiarla costa lavoro a tre persone del BAD.
- Se il docente non conferma la strada A (D1), tutta M3 e M4 cambiano: la decisione va scritta con la risposta.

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
4. Fai rivedere a Andrea Comin che il file si importa ancora nel connector.
5. Scrivi il documento: versione, correzioni, regola «si cambia solo con il sì di Firas e aumentando la versione».
6. Scrivi `docs/lavoro-svolto/M3/congelamento-contratto-api-v1.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Avvisa Andrea Comin, Vincenzo (API finta) e Andrea Asselle (Power Apps) del congelamento. Commit, push e pull request.

## Fatto quando

- La specifica ha `info.version` = `1.0.0` e pesa meno di 1 MB.
- Il documento di congelamento ha data, versione, correzioni e regola di modifica.
- Andrea Comin ha confermato che il file si importa.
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
