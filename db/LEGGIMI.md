# Database di ARCADE Milano

PostgreSQL 18 (ultima versione stabile secondo la documentazione ufficiale, 18.6 a novembre 2026) in Docker. Un solo database con sette schemi: `grezzo`, `pulito`, `quarantena`, `qualita`, `commerciale`, `accesso`, `kpi` (e l'ottavo, `portale`, dalla V016: le viste degli espositori). Qui ci sono la struttura e le quattro righe di `accesso.ruolo` (V008): gli altri dati li caricano gli adattatori. Dal 6/11/2026 lo schema è congelato alla **versione schema v1** (V001–V008); la V009 (8/11/2026, con il sì di Firas) vi aggiunge i contatori delle regole di qualità e rende la chiave della quarantena specifica per fonte.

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
| `V007__ruoli_database.sql` | `ruolo_analisi` e `ruolo_api`, con le password prese da `DB_PASSWORD_ANALISI` e `DB_PASSWORD_API`; vale in Docker e su Azure (nessun `NOSUPERUSER` scritto: Azure lo rifiuta e un ruolo nuovo non è superutente comunque) |
| `V008__correzioni_v1.sql` | Le correzioni dopo il SAL 1 (schema v1): `persone_contate` a 1 per `ingresso` e `componente_gruppo`, i parametri dell'edizione (validità del preventivo, soglia dello sconto, soglia dell'avviso, aliquota IVA), `contratto.creato_il`, il metodo `conferma_cliente` dell'aggancio, e le quattro righe di `accesso.ruolo` |
| `V009__contatori_e_chiave_quarantena.sql` | Aggiunta dopo il congelamento (M2 - T6): la tabella `qualita.conteggio_regola` (righe viste, corrette e in quarantena per fonte e regola) e la chiave unica della quarantena che comprende `fonte`, perché `grezzo.biglietteria` tiene due file con gli stessi numeri di riga |
| `V012__contatti_2025_e_stand_senza_dati.sql` | Aggiunta dopo il congelamento (M2 - T12): `grezzo.contatti_2025` (il file dei contatti senza la colonna `email`) e `pulito.contatto` con `primo_contatto_in_fiera` (scelta B del 16/11, sì di Firas), il testo di Q-CON-01…04 come nella nota del 16/11, e la vista `kpi.stand_senza_dati` (confermata da Firas il 18/11). La decisione la chiama `V011`, ma `V011` c'era già (viste KPI di M2 - T11) |
| `V013__rapporto_qualita_e_rinnovi.sql` | Aggiunta dopo il congelamento (M2 - T16): tre viste, nessuna tabella. `qualita.riepilogo_fonti` (per ogni fonte grezzo, pulito, quarantena, escluse, da gestire e se grezzo = pulito + quarantena) e `qualita.rapporto` (per fonte e regola i contatori degli adattatori): aspettano il sì di Firas. `kpi.rinnovi` (espositori tornati, persi e nuovi; sì di Firas nella decisione del 2/11) |
| `V014__viste_kpi_ricavo_in_euro.sql` | Aggiunta dopo il congelamento (M2 - T11, richiesta di M6 - T2): `kpi.ricavo_per_mq` ha in più `contratti`, `imponibile_eur`, `ricavo_extra_eur` e `ricavo_sponsorizzazioni_eur`. Con il sì di Firas, applicata su Azure il 20/11/2026 |
| `V015__viste_kpi_2.sql` | Aggiunta dopo il congelamento (M2 - T13): la tabella `kpi.parametro` (permanenza 240 minuti e chiusura 19:00) e le viste `kpi.presenze_stimate`, `kpi.picco_presenza` e `kpi.costo_per_contatto`. Con il sì di Firas, applicata su Azure il 20/11/2026 |
| `V016__accesso_espositore.sql` | Aggiunta dopo il congelamento (M2 - T14): lo schema `portale` con la vista `portale.visite_mio_stand` (ogni espositore vede solo le visite del suo stand), il ruolo di gruppo `ruolo_espositore` e la tabella `accesso.ruolo_database_espositore`. Con il sì di Firas, applicata su Azure il 20/11/2026 |
| `V017__quarantena_visite_api.sql` | Aggiunta dopo il congelamento (M7 - T7): le regole `Q-API-01` (scansione rifiutata) e `Q-API-02` (biglietto non ancora nel database, «da verificare») in `qualita.regola` e il permesso `INSERT` su `quarantena.riga_quarantena` a `ruolo_api`, per `POST /api/visite`. Con il sì di Firas, applicata su Azure il 20/11/2026. |
| `V018__kpi_solo_contratti_firmati.sql` | Aggiunta dopo il congelamento (decisione di Firas del 21/11): `kpi.saturazione` e `kpi.ricavo_per_mq` contano come venduto solo un contratto firmato, e non più ogni contratto non annullato (un preventivo non firmato o scaduto non è un contratto venduto). Stesse colonne, solo il filtro; sul 2024 e sul 2025 i valori non cambiano. Con il sì di Firas; da applicare anche sul database di Azure (Cloud Shell) |
| `V019__kpi_solo_letture_reali.sql` | `kpi.presenze_giornaliere` e `kpi.visitatori_unici` contano solo le letture `reale` |
| `V020__ingressi_senza_biglietto_e_contatti.sql` | Risposte del cliente del 26/11, con il sì di Firas: il costo per contatto della fiera conta un indirizzo per espositore (`Q-CON-05`); una lettura accettata conta anche se il biglietto non è ancora in elenco (si toglie la chiave esterna di `pulito.ingresso`, le viste delle presenze usano l'anno della lettura, regola `Q-ING-01`); le capienze sono ufficiali. Da applicare anche su Azure |
| `V021__gestione.sql` | Quello che serve alla pagina Gestione, con il sì di Firas: password anche per amministratore e commerciale, aliquota IVA e disdetta sui contratti (stato `disdetto`), `commerciale.destinatario`, e i permessi di `ruolo_api` su utenti, listino (l'unica tabella in cui cancella) e date delle edizioni. Da applicare anche su Azure |

Non si modifica mai una migrazione già unita. Dal 6/11 lo schema è v1 e si cambia solo con una migrazione nuova (`V010__…`) e il sì di Firas: la regola è in `docs/decisioni/2026-11-06-congelamento-schema-v1.md`. Una capienza, una data o una soglia sono dati, non schema: si cambiano con un aggiornamento dei dati.

## Come si riparte da zero

```
bash da-zero.sh
```

Cancella il contenitore **e i dati** (`docker compose down -v`), lo ricrea e applica tutte le migrazioni. Usalo solo sul database di sviluppo.

## Provarle

- `bash prove/schema-uguale.sh`: ricrea il database da zero due volte e confronta lo schema (`pg_dump --schema-only`); deve essere identico. Dopo ogni ricreazione controlla anche che `accesso.ruolo` abbia 4 righe (il confronto dello schema non vede i dati).
- `prove/vincoli.sql`: prova che i vincoli scattano, che le correzioni di V008 valgono e quali permessi hanno i ruoli. Gira dentro una transazione che alla fine viene annullata: restano solo le quattro righe di `accesso.ruolo`. Si lancia su un database con le migrazioni già applicate e **senza dati caricati** (se gli adattatori hanno già caricato qualcosa, prima `bash da-zero.sh`: le righe di prova si scontrerebbero con quelle vere e alla fine la prova controlla che non resti niente):

```
docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < prove/vincoli.sql
```

Ogni riga dell'esito dice `ok` oppure `ERRORE`; l'ultima riga è «TUTTE LE PROVE SONO RIUSCITE».
- `prove/isolamento.sql`: prova che un espositore vede solo le visite del suo stand e che il ruolo degli espositori non legge nessuna tabella (M2 - T14). Crea dentro una transazione due espositori d'esempio e tre ruoli e alla fine annulla tutto: si può lanciare anche con i dati caricati. Si lancia come la precedente, con `prove/isolamento.sql`; nessun errore e «TUTTE LE PROVE SONO RIUSCITE» in fondo = l'isolamento regge.

- `prove/kpi_solo_firmati.sql` (V018): prova che un preventivo «da firmare» o «in approvazione» non conta come venduto in `kpi.saturazione` e in `kpi.ricavo_per_mq` e che un contratto firmato sì. Crea dentro una transazione quattro stand e quattro contratti 2026 inventati e alla fine annulla tutto: si lancia con o senza i dati caricati, con lo stesso comando delle altre (`… -f - < prove/kpi_solo_firmati.sql`). Prima di V018 fallisce («kpi.saturazione conta come venduti i preventivi non firmati»).

## Perché uno script `psql` e non Flyway

1. Le migrazioni sono già file SQL numerati (`V001__…`, anche nel formato di Flyway): se M3 sceglierà Flyway basta metterlo accanto, senza riscrivere niente.
2. Le password dei due ruoli arrivano dall'ambiente con `\getenv` di `psql`, cosa che con un file SQL di Flyway richiederebbe segnaposto in più.
3. Non c'è niente da installare oltre a Docker: `psql` è già nell'immagine di PostgreSQL.

## Limiti noti

- Le prove dello schema v1 sono state eseguite il 6/11/2026 con `docker-compose.yml`, `applica.sh` e `da-zero.sh` su PostgreSQL 18.6 in Docker (Docker 29.9.2, Windows). Le migrazioni usano solo funzioni di PostgreSQL 15 o successivo (`UNIQUE NULLS NOT DISTINCT`, `\getenv`).
- La tabella dei contatti 2025 nel pulito è `pulito.contatto` (V012, M2 - T12): la forma l'ha scelta M2 - T15 il 16/11, senza e-mail.
- I vincoli che guardano più tabelle insieme non sono in SQL: sono elencati nel dizionario, «Cosa resta aperto».
