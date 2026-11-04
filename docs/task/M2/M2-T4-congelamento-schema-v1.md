# M2 - T4 · Congelamento schema v1

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 1 |
| **Entro** | venerdì 6/11 |
| **Ramo** | `m2-t4-congelamento-schema-v1` |
| **Dipende da** | M2 - T3 |
| **Sblocca** | M2 - T6, M2 - T7, M2 - T8, M2 - T9, M2 - T12, M2 - T14, M3 - T8 |

## Obiettivo

Dopo il SAL 1 correggere lo schema con le osservazioni di cliente e docente e fissarne la versione v1. Da qui si cambia solo con migrazioni nuove e con l'accordo di Firas.

## Contesto

- Al SAL 1 del 6/11 schema e contratto API vengono congelati (commessa p. 2).
- Questa task chiude il giorno del SAL: durante l'incontro annota le osservazioni sullo schema; l'esito completo è scritto in M1 - T10 solo il 9/11.
- Dopo il congelamento lo schema lo usano gli adattatori (M2 - T6, T7, T9, T12), le viste (M2 - T11, T13) e l'API (M3 - T8): cambiarlo costa lavoro a tutti.
- **Novità del 4/11 per Alessio** (`docs/decisioni/2026-11-04-ruoli-migrazioni-e-avvisi-ad-andrea-asselle.md`). `accesso.ruolo` non ha righe e nessuna task le scrive, ma `accesso.utente.codice_ruolo` ha la chiave esterna sul ruolo: il primo utente creato (M2 - T14, M7 - T3, M8 - T11) darebbe errore. I ruoli sono quattro: `amministratore`, `commerciale`, `staff`, `espositore`, con la descrizione del dizionario (§6). `direzione` non è un ruolo: la direzione guarda Power BI e non ha un utente. Scrivi le quattro righe e aggiorna il `COMMENT ON TABLE accesso.ruolo`, che oggi dice che le righe non sono nelle migrazioni. La migrazione non può chiamarsi `V007`: quel numero è già `V007__ruoli_database.sql`. Ore e data di questa task non cambiano.

## Input

| Cosa | Dove |
|---|---|
| Schema v0 | `db/migrazioni/` (M2 - T3) |
| Modello | `docs/lavoro-svolto/M2/diagramma-er.md` e `docs/lavoro-svolto/M2/dizionario-dati.md` |
| Osservazioni | appunti presi durante il SAL 1 del 6/11 |

## Cosa produrre

- `docs/decisioni/<data>-congelamento-schema-v1.md`: cosa cambia rispetto a v0, il numero di versione (`schema v1`) e la regola di modifica.
- Una migrazione nuova col numero successivo all'ultima di `db/migrazioni/` (oggi `V007__ruoli_database.sql`, quindi `V008__correzioni_v1.sql`), con le correzioni se servono e con le quattro righe di `accesso.ruolo`: non si riscrivono le migrazioni già date agli altri.
- Diagramma e dizionario aggiornati.
- `docs/lavoro-svolto/M2/congelamento-schema-v1.md`: cosa hai fatto in questa task, come l'hai provato (con l'esito dei controlli), cosa hai deciso e cosa resta aperto. Scritto in italiano, per chi lo legge dopo di te.

## Passi

1. Crea il ramo `m2-t4-congelamento-schema-v1` da `origin/main` e spingilo.
2. Raccogli le osservazioni del SAL 1 che toccano lo schema.
3. Per ogni correzione scrivi una migrazione nuova; non cambiare i file già pubblicati. Aggiungi le quattro righe di `accesso.ruolo` (Contesto, «Novità del 4/11»).
4. Rifai la prova da zero di M2 - T3: stesso schema su due ricreazioni.
5. Aggiorna diagramma e dizionario. Scrivi il file della decisione: versione `schema v1`, elenco delle correzioni, regola «si cambia solo con una migrazione nuova e il sì di Firas».
6. Scrivi `docs/lavoro-svolto/M2/congelamento-schema-v1.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
7. Avvisa Vincenzo e Andrea Comin (adattatori e dati commerciali) del congelamento. Commit, push e pull request.

## Fatto quando

- Lo schema v1 si applica da zero e due ricreazioni danno lo stesso schema.
- `accesso.ruolo` ha le quattro righe e un utente `staff` o `espositore` di prova si crea senza errori di chiave esterna.
- Diagramma e dizionario coincidono con lo schema.
- La decisione è scritta con data, versione e regola di modifica.
- Il file `docs/lavoro-svolto/M2/congelamento-schema-v1.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
grep -c 'schema v1' docs/decisioni/*congelamento-schema-v1.md   # almeno 1
docker exec arcade-db psql -U <DB_AMMINISTRATORE> -d <DB_NOME> -tAc "select count(*) from accesso.ruolo"   # 4
```

## Cosa NON fare

- Non cambiare lo schema dopo il congelamento senza il sì di Firas.
- Non cancellare tabelle usate dagli adattatori.
- Non rinominare tabelle o colonne.

## Dati

Non lavora sui dati del cliente: nessuna anomalia da gestire.

## Consegna

- **Ramo:** `m2-t4-congelamento-schema-v1`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Lo schema dei dati è congelato alla versione 1 dopo il SAL 1`
- **Pull request:** titolo `M2 - T4 Congelamento schema v1`. Nel testo scrivi cosa è cambiato rispetto a v0 e quali osservazioni del SAL 1 non hai accolto.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T4** …` e aggiungi in fondo alla riga `· fatto il 6/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
