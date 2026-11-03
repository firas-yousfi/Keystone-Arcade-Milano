# M3 - T4 · Specifica OpenAPI 2.0 (12 operazioni)

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Andrea Comin |
| **Squadra** | BAD |
| **Ore** | 5 |
| **Entro** | giovedì 5/11 |
| **Ramo** | `m3-t4-specifica-openapi-2-0-12-operazioni` |
| **Dipende da** | M1 - T5, M2 - T1, M3 - T2 |
| **Sblocca** | M3 - T5, M3 - T6, M3 - T7, M4 - T1 |

## Obiettivo

Scrivere la specifica OpenAPI 2.0 delle dodici operazioni che la Power Platform usa, sotto 1 MB e validata. È il contratto che si congela dopo il SAL 1.

## Contesto

- **Novità del 2/11 per Andrea Comin.** Il connector ha 12 operazioni e non 9: Firas le ha confermate dopo M1 - T5 (`docs/decisioni/2026-11-02-connector-a-12-operazioni.md`). Le tre in più sono `elencoEspositori`, `elencoContratti` e `registraEsitoApprovazione`, descritte in `docs/lavoro-svolto/M1/operazioni-api.md`. Per questo il titolo e il ramo di questa task dicono «12 operazioni».
- Il custom connector accetta solo OpenAPI 2.0 e il file deve pesare meno di 1 MB (documentazione Microsoft, «define OpenAPI definition»; analisi §5.3). springdoc genera OpenAPI 3.1 per impostazione predefinita (si può scegliere 3.0, non 2.0).
- Le dodici operazioni nel connector (`docs/lavoro-svolto/M1/operazioni-api.md`, confermate da Firas il 2/11): chi sono io, leggere il listino, stand con stato, anagrafica degli espositori, creare un preventivo con le righe, elenco dei contratti, esito dell'approvazione di uno sconto, firmare un contratto, registrare un acconto o un saldo, `GET /api/anomalie`, `PATCH /api/anomalie/{id}`, `GET /api/presenze`. Vale `operazioni-api.md`. `GET /api/presenze` ha i parametri `giorno` e `origine` (facoltativo: `reale` o `simulatore`, predefinito `reale`).
- Autenticazione del connector: una chiave condivisa più l'email dell'utente in un header; il ruolo lo decide l'API (decisioni §5, DA CONFERMARE). Proposta di nomi degli header: `X-Api-Key` e `X-Utente-Email`.
- Il brief completo con gli endpoint non esiste: li definiamo noi e li dichiariamo al SAL 1 (analisi §4.1 n. 10).
- La decisione su chi scrive la specifica (a mano o convertita) è in M3 - T2.

**Domande collegate** (testo intero, dall'analisi §11):

- **D2** (nell'elenco al docente del mockup: n. 2): «Il brief completo non esiste: possiamo definire noi endpoint e criteri di accettazione e dichiararli al SAL 1?»

## Input

| Cosa | Dove |
|---|---|
| Elenco delle operazioni | `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Decisione | `docs/decisioni/*openapi-2-0-chi-la-scrive.md` (M3 - T2) |
| Limiti del connector | documentazione Microsoft «Create a custom connector from an OpenAPI definition» |
| Nomi dei campi | `docs/lavoro-svolto/M2/dizionario-dati.md` (stesse parole per gli stessi campi) |

## Cosa produrre

- `api/specifica/arcade-openapi-2.0.json`: `swagger: "2.0"`, host e schema `https` segnaposto, dodici operazioni con `operationId` e descrizioni in italiano, modelli di risposta, errori 401/403/404/409/422, sicurezza con i due header.
- `api/specifica/LEGGIMI.md`: come si valida, come si importa nel connector, come si tiene allineata all'API.
- `docs/lavoro-svolto/M3/specifica-openapi-2-0-12-operazioni.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m3-t4-specifica-openapi-2-0-12-operazioni` da `origin/main` e spingilo.
2. Parti da `docs/lavoro-svolto/M1/operazioni-api.md` e scrivi un percorso per ogni operazione del connector, con `operationId` in italiano senza spazi, `summary` in italiano e i parametri con tipo. Gli `operationId` delle dodici operazioni sono questi (le schermate e i flussi dei task successivi li citano): `chiSonoIo`, `leggiListino`, `elencoStand`, `elencoEspositori`, `creaPreventivo`, `elencoContratti`, `registraEsitoApprovazione`, `firmaContratto`, `registraPagamento`, `elencoAnomalie`, `aggiornaAnomalia`, `leggiPresenze`.
3. Scrivi i modelli (`definitions`) di richiesta e risposta con gli stessi nomi di campi del dizionario dati. Il preventivo ha testata e righe in un solo body.
4. Dichiara gli errori per ogni operazione e la sicurezza con i due header.
5. Controlla il peso: `ls -l` deve dire meno di 1 MB (di solito poche decine di KB).
6. Validala con uno strumento che legge la documentazione e installato **solo dentro il progetto** (per esempio una dipendenza npm in una cartella di prova, non globale), oppure importandola nella procedura guidata del connector in M3 - T7 (provvisoria). Scrivi quale hai usato.
7. Commit, push e pull request. La bozza si congela in M3 - T5 dopo il SAL 1.

## Fatto quando

- Il file è OpenAPI 2.0 (`swagger: "2.0"`) e pesa meno di 1 MB.
- Ci sono le dodici operazioni, ognuna con `operationId`, parametri, risposta e errori.
- Lo strumento di validazione non segnala errori.
- I nomi dei campi coincidono con quelli del dizionario dati.
- Il file `docs/lavoro-svolto/M3/specifica-openapi-2-0-12-operazioni.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
ls -l api/specifica/arcade-openapi-2.0.json   # meno di 1048576 byte
grep -c '"operationId"' api/specifica/arcade-openapi-2.0.json   # 12
grep -c '"swagger": "2.0"' api/specifica/arcade-openapi-2.0.json   # 1
```

## Cosa NON fare

- Non usare OpenAPI 3.x: il connector non lo accetta.
- Non mettere chiavi o indirizzi veri nel file.
- Non installare strumenti sul computer fuori dal progetto.
- Non aggiungere operazioni che non sono in `operazioni-api.md` senza avvisare Firas.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m3-t4-specifica-openapi-2-0-12-operazioni`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Le dodici operazioni dell'API sono descritte in una specifica OpenAPI 2.0 che il connector può importare`
- **Pull request:** titolo `M3 - T4 Specifica OpenAPI 2.0 (12 operazioni)`. Nel testo scrivi come hai validato il file, quanto pesa e cosa hai dovuto adattare rispetto a `operazioni-api.md`.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M3 - T4** …` e aggiungi in fondo alla riga `· fatto il 5/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
