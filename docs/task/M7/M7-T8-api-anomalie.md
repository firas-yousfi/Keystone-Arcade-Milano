# M7 - T8 · API anomalie

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 4 |
| **Entro** | martedì 24/11 |
| **Ramo** | `m7-t8-api-anomalie` |
| **Dipende da** | M2 - T10, M3 - T8, M7 - T3 |
| **Sblocca** | M4 - T6 |

## Obiettivo

Scrivere le due operazioni della coda delle anomalie: `GET /api/anomalie` e `PATCH /api/anomalie/{id}`.

## Contesto

- La coda delle anomalie è il punto in cui l'ufficio gestisce le righe in quarantena (M4 - T6). Le due operazioni sono nel connector (analisi §5.3).
- Stati: `da_gestire`, `corretta`, `esclusa`, con chi e quando (M2 - T10). Un'azione cambia lo stato nella coda, mai il file del cliente.
- Solo amministratore e utente commerciale (matrice di M1 - T3).
- **Novità del 6/11 per Alessio, da M7 - T3 (ruoli già scritti).** Le regole di ruolo di `GET /api/anomalie` e `PATCH /api/anomalie/{id}` ci sono già in `ConfigurazioneSicurezza`: amministratore e commerciale con la chiave del connector, staff ed espositore `403`. Tu scrivi le due operazioni. Per i test degli accessi usa `chiama(...)` di `ProvaBase` con `COMMERCIALE` e `AMMINISTRATORE` e `accedi(STAFF)`, `accedi(ESPOSITORE)` per i `403` (`api/arcade/src/test`).

## Input

| Cosa | Dove |
|---|---|
| Contratto | `api/specifica/arcade-openapi-2.0.json` e `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5) |
| Quarantena | `docs/lavoro-svolto/M2/regole-e-quarantena.md` e `quarantena.riga` (M2 - T10) |
| Accessi | `docs/lavoro-svolto/M7/login-ruoli-accessi.md` (M7 - T3) |

## Cosa produrre

- Nel progetto `api/arcade/`: le due operazioni, conformi al contratto.
- Test automatici.
- `docs/lavoro-svolto/M7/api-anomalie.md`: filtri, corpo delle richieste, stati, esempi.

## Passi

1. Crea il ramo `m7-t8-api-anomalie` da `origin/main` e spingilo.
2. `GET /api/anomalie`: elenco con filtri per stato e fonte; ogni riga ha fonte, riga grezza, regola, motivo, proposta, stato.
3. `PATCH /api/anomalie/{id}`: cambia lo stato (e il valore corretto o il motivo dell'esclusione), registra chi e quando.
4. Controlla i ruoli: staff ed espositore ricevono 403.
5. Scrivi i test, compreso il tentativo di cambiare una riga già esclusa. Rimetti il difetto: togli il controllo del ruolo e controlla che il test fallisca.
6. Scrivi `docs/lavoro-svolto/M7/api-anomalie.md`. Commit, push e pull request.

## Fatto quando

- L'elenco restituisce le righe in quarantena note (riga da 912 scansioni, pagamenti anomali…) con il motivo.
- Il `PATCH` cambia lo stato e registra chi e quando; nessun file del cliente viene toccato.
- Staff ed espositore ricevono 403.
- `./mvnw test` passa.
- Il file `docs/lavoro-svolto/M7/api-anomalie.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
cd api/arcade && ./mvnw test
```

## Cosa NON fare

- Non cancellare righe dalla quarantena: si cambia lo stato.
- Non toccare i dati grezzi né i file del cliente.
- Non cambiare il contratto.

## Dati

Grezzo, pulito e quarantena. Lavora sulla quarantena. Anomalie in coda: quelle che le regole di analisi §9.3 mandano in quarantena

## Consegna

- **Ramo:** `m7-t8-api-anomalie`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `L'ufficio può leggere e aggiornare le righe in quarantena dall'API, con chi e quando`
- **Pull request:** titolo `M7 - T8 API anomalie`. Nel testo scrivi come hai provato i ruoli e i test.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M7 - T8** …` e aggiungi in fondo alla riga `· fatto il 24/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
