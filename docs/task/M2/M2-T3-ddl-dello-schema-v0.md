# M2 - T3 · DDL dello schema v0

**Prima di iniziare leggi `AGENTS.md`.**

| | |
|---|---|
| **Chi** | Alessio Bonina |
| **Squadra** | BID |
| **Ore** | 5 |
| **Entro** | giovedì 5/11 |
| **Ramo** | `m2-t3-ddl-dello-schema-v0` |
| **Dipende da** | M2 - T1, M2 - T2, M1 - T3, M1 - T4 |
| **Sblocca** | M2 - T4, M2 - T6, M7 - T3, M9 - T2 |

## Obiettivo

Scrivere lo schema v0 in SQL, con migrazioni che si applicano da zero e danno sempre lo stesso risultato: dati grezzi, puliti, quarantena, commerciale, utenti e ruoli. Un PostgreSQL di sviluppo che si crea con un comando.

## Contesto

- Un solo database PostgreSQL. Power BI e le web app leggono le viste dello schema `kpi`, non le tabelle (analisi §5.2).
- Strati: grezzo → regole di qualità → pulito oppure quarantena. Schemi proposti: `grezzo`, `pulito`, `quarantena`, `qualita`, `commerciale`, `accesso`, `kpi` (le viste arrivano in M2 - T11 e T13).
- Lo schema v0 è pronto il 5/11, si discute al SAL 1 del 6/11 e si congela in M2 - T4. Dove vive il database condiviso lo decide M3 - T1; per ora un PostgreSQL in Docker sul computer di ognuno.
- **Password degli utenti web** (decisione del 3/11, `docs/decisioni/2026-11-03-autenticazione-staff-ed-espositori.md`). Staff ed espositori entrano dal web con login e password, quindi `accesso.utente` ha delle colonne in più, che il dizionario di oggi non ha. La prima è `password_hash`, di tipo testo: obbligatoria se `codice_ruolo` è `staff` o `espositore`, vuota per `amministratore` e `commerciale`, che usano il connector con chiave più email (è un `CHECK`). La seconda è `deve_cambiare_password`, booleano obbligatorio con predefinito vero. Mai password in chiaro. Vanno in `V006__accesso.sql`, prima del congelamento del 6/11. Ore e data di questa task non cambiano.
- Docker è già sul computer di Firas; se manca sul tuo, chiedi a Firas (`AGENTS.md`: niente installazioni senza chiedere). Le password del database di sviluppo non vanno nel repository.

## Input

| Cosa | Dove |
|---|---|
| Modello | `docs/lavoro-svolto/M2/diagramma-er.md` e `dizionario-dati.md` (M2 - T1) |
| Tabelle commerciali | `docs/lavoro-svolto/M2/tabelle-commerciali.md` (M2 - T2) |
| Regole di qualità | `docs/lavoro-svolto/M1/regole-di-qualita.md` (M1 - T4) |
| Ruoli e accessi | `docs/lavoro-svolto/M1/matrice-ruolo-dato.md` (M1 - T3) |

## Cosa produrre

- `db/docker-compose.yml` per un PostgreSQL di sviluppo; `db/.env.example` (senza password vere) e `.env` in `.gitignore`.
- `db/migrazioni/`: file SQL numerati e applicabili in ordine (`V001__schemi.sql`, `V002__grezzo.sql`, `V003__pulito.sql`, `V004__quarantena_e_qualita.sql`, `V005__commerciale.sql`, `V006__accesso.sql`).
- `db/LEGGIMI.md`: come si avvia, come si applicano le migrazioni, come si riparte da zero.
- `docs/lavoro-svolto/M2/dizionario-dati.md` aggiornato con le correzioni emerse.

## Passi

1. Crea il ramo `m2-t3-ddl-dello-schema-v0` da `origin/main` e spingilo.
2. Scegli come applicare le migrazioni: uno strumento (per esempio Flyway, che si integra con Spring Boot) oppure uno script con `psql` che applica i file in ordine. Leggi la documentazione ufficiale e scrivi la scelta in tre righe nel `LEGGIMI.md`. L'installazione sta solo dentro il progetto (immagine Docker o dipendenza).
3. Scrivi `db/docker-compose.yml` con l'ultima versione stabile di PostgreSQL indicata dalla documentazione ufficiale: scrivi nel `LEGGIMI.md` quale.
4. Scrivi le migrazioni, una per area, con chiavi primarie, chiavi esterne, `NOT NULL`, `CHECK` e `COMMENT ON` in italiano. Vincoli da non dimenticare: un solo contratto per stand ed edizione; sconto fra 0 e 20%; importi `numeric(12,2)`; istanti di ingressi e visite `timestamptz`; `origine` di ingressi e visite (`reale` o `simulatore`, predefinita `reale`). Nessun `CHECK` che obbliga la scadenza dell'acconto a venire prima di quella del saldo: nel 2025 c'è un caso contrario (`C2025-0120`, C8).
5. Crea il ruolo di sola lettura per l'analisi (`SELECT` solo sullo schema `kpi`) e il ruolo dell'API: ognuno con la sua password presa dall'ambiente.
6. Prova da zero: butta giù il database e ricrealo con le migrazioni. Poi ripeti e confronta lo schema (`pg_dump --schema-only`) prima e dopo: deve essere identico.
7. Prova i vincoli: due contratti per lo stesso stand e la stessa edizione devono fallire; uno sconto del 25% deve fallire; un utente `staff` o `espositore` senza `password_hash` deve fallire.
8. Scrivi `docs/lavoro-svolto/M2/dizionario-dati.md`: cosa hai fatto, come l'hai provato, cosa hai deciso e cosa resta aperto. Va nella stessa pull request.
9. Aggiorna il dizionario dati e confrontalo con lo schema: stesse tabelle, stesse colonne. Commit, push e pull request.

## Fatto quando

- Da un database vuoto, un solo comando applica tutte le migrazioni senza errori.
- Le tabelle sono quelle del dizionario dati e viceversa.
- Due contratti per lo stesso stand e la stessa edizione falliscono; uno sconto del 25% fallisce.
- `accesso.utente` ha `password_hash` e `deve_cambiare_password`: un utente `staff` o `espositore` senza `password_hash` fallisce, mentre uno `commerciale` senza `password_hash` è accettato.
- Due ricreazioni da zero danno lo stesso schema.
- Nel repository non ci sono password: `git ls-files | grep -i env` mostra solo `db/.env.example`.
- Il file `docs/lavoro-svolto/M2/dizionario-dati.md` c'è e dice cosa hai fatto, come l'hai provato e cosa resta aperto.

**Comando di prova** (Git Bash, dalla cartella del repository):

```
# i comandi esatti sono nel LEGGIMI.md di db/ (dipendono dallo strumento scelto)
docker compose -f db/docker-compose.yml down -v   # cancella solo i dati di sviluppo
docker compose -f db/docker-compose.yml up -d
# applica le migrazioni come da LEGGIMI.md, poi:
git ls-files | grep -i env
```

## Cosa NON fare

- Non caricare dati nello schema: solo struttura.
- Non salvare password nel repository.
- Non usare nomi in inglese.
- Non cambiare lo schema dopo il 6/11 senza Firas (congelamento).
- Non installare PostgreSQL sul computer: gira in Docker.

## Dati

Grezzo e pulito. Costruisci la struttura dei tre livelli; non carichi dati. Le anomalie di M1 - T4 diventano colonne e vincoli

## Consegna

- **Ramo:** `m2-t3-ddl-dello-schema-v0`, staccato da `origin/main` come in `AGENTS.md`.
- **Messaggio di commit** (una riga): `Lo schema del database si crea da zero con un comando e ha le tabelle per grezzo, pulito, quarantena e vendite`
- **Pull request:** titolo `M2 - T3 DDL dello schema v0`. Nel testo scrivi lo strumento scelto per le migrazioni, i vincoli che hai aggiunto e cosa hai provato.
- **Casella:** nella stessa pull request, in `docs/task/README-STATO.md`, spunta `- [x] **M2 - T3** …` e aggiungi in fondo alla riga `· fatto il 5/11` (la data vera).
- **Unione:** la pull request la apri e la unisci tu quando la task è finita, poi cancelli il ramo su GitHub e in locale (regola 6 di `AGENTS.md`; i comandi sono in `docs/lavoro-svolto/M0/git-per-il-bad.md`).
