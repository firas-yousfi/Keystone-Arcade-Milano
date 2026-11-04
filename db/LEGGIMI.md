# Database di ARCADE Milano

PostgreSQL 18 (ultima versione stabile secondo la documentazione ufficiale, 18.6 a novembre 2026) in Docker. Un solo database con sette schemi: `grezzo`, `pulito`, `quarantena`, `qualita`, `commerciale`, `accesso`, `kpi`. Qui c'è solo la struttura: nessun dato.

## Come si avvia

Serve Docker. Dalla cartella `db/`:

```
cp .env.example .env      # poi cambia le password in .env
docker compose up -d --wait
bash applica.sh
```

`db/.env` è nel `.gitignore` e non va mai nel repository. Nel `.env` scrivi una riga `NOME=valore` per variabile, senza spazi né virgolette.

| Variabile | Cosa è |
|---|---|
| `DB_NOME` | Nome del database |
| `DB_AMMINISTRATORE`, `DB_PASSWORD_AMMINISTRATORE` | Utente che crea lo schema (proprietario) |
| `DB_PASSWORD_ANALISI` | Password del ruolo `ruolo_analisi`: sola lettura, solo sullo schema `kpi` (Power BI) |
| `DB_PASSWORD_API` | Password del ruolo `ruolo_api`: i permessi che servono all'API |
| `DB_PORTA` | Porta sul tuo computer (predefinita 5432). Il database ascolta solo su `127.0.0.1` |

## Come si applicano le migrazioni

`bash applica.sh` applica in ordine i file di `migrazioni/`, ognuno in una sola transazione: se un file ha un errore, quel file non lascia niente a metà e lo script si ferma. Si può anche indicare solo qualche file: `bash applica.sh migrazioni/V003__pulito.sql`.

| File | Contenuto |
|---|---|
| `V001__schemi.sql` | I sette schemi |
| `V002__grezzo.sql` | Le 13 tabelle del grezzo (copia fedele dei file, tutto testo) |
| `V003__pulito.sql` | Edizioni, padiglioni, varchi, biglietti, ingressi, visite e la vista `pulito.visite_per_ora` |
| `V004__quarantena_e_qualita.sql` | Regole di qualità e righe in quarantena |
| `V005__commerciale.sql` | Espositori, stand, listino, contratti, righe, pagamenti, prelazione e aggancio 2024 |
| `V006__accesso.sql` | Ruoli e utenti (con `password_hash` e `deve_cambiare_password`) |
| `V007__ruoli_database.sql` | `ruolo_analisi` e `ruolo_api`, con le password prese da `DB_PASSWORD_ANALISI` e `DB_PASSWORD_API` |

Non si modifica mai una migrazione già unita: una correzione è una migrazione nuova (`V008__…`). Fino al congelamento del 6/11 (M2 - T4) le correzioni dello schema v0 si fanno nelle migrazioni stesse, da zero.

## Come si riparte da zero

```
bash da-zero.sh
```

Cancella il contenitore **e i dati** (`docker compose down -v`), lo ricrea e applica tutte le migrazioni. Usalo solo sul database di sviluppo.

## Provarle

- `bash prove/schema-uguale.sh`: ricrea il database da zero due volte e confronta lo schema (`pg_dump --schema-only`); deve essere identico.
- `prove/vincoli.sql`: prova che i vincoli scattano e quali permessi hanno i ruoli. Gira dentro una transazione che alla fine viene annullata, quindi non lascia dati. Si lancia su un database con le migrazioni già applicate:

```
docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < prove/vincoli.sql
```

Ogni riga dell'esito dice `ok` oppure `ERRORE`; l'ultima riga è «TUTTE LE PROVE SONO RIUSCITE».

## Perché uno script `psql` e non Flyway

1. Le migrazioni sono già file SQL numerati (`V001__…`, anche nel formato di Flyway): se M3 sceglierà Flyway basta metterlo accanto, senza riscrivere niente.
2. Le password dei due ruoli arrivano dall'ambiente con `\getenv` di `psql`, cosa che con un file SQL di Flyway richiederebbe segnaposto in più.
3. Non c'è niente da installare oltre a Docker: `psql` è già nell'immagine di PostgreSQL.

## Limiti noti

- Le prove sono state eseguite su PostgreSQL 16 (non su Docker e non sulla 18): `docker-compose.yml`, `applica.sh` e `da-zero.sh` vanno provati su un computer con Docker. Le migrazioni usano solo funzioni di PostgreSQL 15 o successivo (`UNIQUE NULLS NOT DISTINCT`, `\getenv`).
- Le quattro righe di `accesso.ruolo` non sono nelle migrazioni v0 (qui non ci sono dati): le scrive M2 - T4 in una migrazione nuova.
- I vincoli che guardano più tabelle insieme non sono in SQL: sono elencati nel dizionario, «Cosa resta aperto».
