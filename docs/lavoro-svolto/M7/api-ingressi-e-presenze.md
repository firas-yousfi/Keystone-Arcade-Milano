# M7 - T4 · API fiera: ingressi e presenze

Autore: Vincenzo Angellotti (BID) · fatto il 23/11/2026 (entro 23/11) · ramo `m7-t4-api-fiera-ingressi-e-presenze`

Aggiornato il 29/11 (raccolta di M7) con le risposte del cliente del 26/11.

Due operazioni nel progetto `api/arcade/`: `POST /api/ingressi` (i varchi e il simulatore mandano le letture, una o a blocchi) e `GET /api/presenze` (le presenze stimate di un giorno per padiglione, il picco e il confronto con la soglia). Il contratto è quello delle schede 12 e 13 di `docs/lavoro-svolto/M1/operazioni-api.md` e, per `leggiPresenze`, la specifica 1.2.0: non l'ho cambiato. Nessuna migrazione nuova.

## 1. Cosa ho fatto

- **`POST /api/ingressi`** (`ingressi/`): salva il grezzo, lascia fuori le letture già viste, applica le regole dei tornelli, scrive il pulito o la quarantena. Un blocco è una transazione sola.
- **`GET /api/presenze`** (`presenze/`): legge la vista `kpi.presenze_stimate` (M2 - T13); permanenza, capienze e soglia vengono dal database.
- **Accesso dei varchi** (`FiltroChiaveVarchi`): la chiave `ARCADE_CHIAVE_VARCHI` in `X-Api-Key`, confrontata a tempo costante, apre solo `POST /api/ingressi`. Il confronto è in `ChiaveSegreta`, usata anche da `FiltroChiaveApi` (prima era dentro quel filtro).
- **Test**: 69 prove nuove (`IngressiTest` 44, `PresenzeTest` 15, `LettureInRitardoTest` 5, `ServizioPresenzeTest` 3, `ConfigurazioneTest` 2). In `RuoliWebTest` e `PasswordWebTest` ho cambiato un codice atteso: `GET /api/presenze` senza il giorno ora dà `422` e non più `404`.
- **`prova.sh` e `avvia.sh`** montano in sola lettura `caricamento/tornelli` e passano la chiave dei varchi; `avvia.sh` accetta `ARCADE_DB_BASE` per un altro database.

### Un solo codice per le regole

Le regole `Q-TOR-…` non sono scritte in Java. L'API esegue **lo stesso file** dell'adattatore di M2 - T7, `caricamento/tornelli/sql/03-regole.sql`: Maven lo copia nel pacchetto (`pom.xml`, `regole-tornelli/03-regole.sql`) e `RegoleTornelli` lo lancia nella transazione del blocco. Nel file ho aggiunto solo tre righe di commento. Un test controlla che il file del pacchetto sia identico e che la finestra delle doppie letture sia quella di `carica.mjs` (10 secondi).

| Pezzo | Adattatore (file 2024 e 2025) | API |
|---|---|---|
| Preparare `t_lettura` | `02-prepara.sql`: legge i due formati dei file | `RepositoryIngressi.preparaLeRegole`: legge `grezzo.ingressi_api` e aggiunge le letture già salvate degli stessi biglietti |
| **Regole** | **`03-regole.sql`** | **`03-regole.sql`, lo stesso file** |
| Scrivere | `04-scrivi.sql`: aggiorna e cancella per rifare il file intero | solo `INSERT` delle letture nuove: `ruolo_api` non può aggiornare né cancellare |

Le altre strade, scartate: le regole in una funzione del database (serviva una migrazione, il sì di Firas e l'applicazione su Azure prima del 25/11); riscriverle in Java con un test di confronto (due codici: la task lo vieta); lanciare Node dall'API (Node anche su App Service).

## 2. `POST /api/ingressi`

Intestazione `X-Api-Key` con la chiave dei varchi. Nessuna email, nessuna sessione, nessun token CSRF. Corpo: da 1 a 1.000 letture.

| Campo | Obbligatorio | Valori |
|---|---|---|
| `id_evento` | sì | identificatore della lettura, unico fra tutte le letture (anche fra le due origini) |
| `codice_biglietto` | sì | il codice letto |
| `varco` | sì | `P1-Nord`, `P1-Sud`, `P2-Ovest`, `P3-Est` (quelli di `pulito.varco`) |
| `istante` | sì | ISO 8601 con il fuso |
| `esito` | sì | `OK` o `KO` |
| `origine` | no | `reale` (predefinita) o `simulatore` |

```
curl -s -X POST http://localhost:8080/api/ingressi -H 'X-Api-Key: <chiave dei varchi>' -H 'Content-Type: application/json' -d '{"eventi":[
  {"id_evento":"V-0001","codice_biglietto":"T25041075","varco":"P1-Sud","istante":"2025-12-19T09:00:05+01:00","esito":"OK","origine":"simulatore"},
  {"id_evento":"V-0002","codice_biglietto":"T25999999","varco":"P1-Sud","istante":"2025-12-19T09:00:09+01:00","esito":"KO","origine":"simulatore"}]}'
```

```json
{ "ricevute": 2, "accettate": 1, "gia_viste": 0,
  "scartate": [ { "id_evento": "V-0002", "motivo": "Codice biglietto sconosciuto: in quarantena." } ] }
```

`ricevute` = `accettate` + `gia_viste` + le scartate. `accettate` sono le letture scritte nel pulito, anche quelle che non portano una persona (rifiutate, doppie, rientri).

| Caso | Cosa succede |
|---|---|
| `id_evento` già arrivato (in un'altra chiamata o più su nello stesso blocco) | conta in `gia_viste`; resta nel grezzo, non va nel pulito né di nuovo in quarantena. Vale la prima arrivata |
| Codice che non è fra i biglietti dell'edizione dell'anno della lettura, respinto dal varco (`KO`) | quarantena `Q-TOR-06` |
| Lo stesso codice sconosciuto, accettato dal varco (`OK`) | entra nel pulito e conta subito (risposta del cliente del 26/11, `V020`). La sera si completa con il file della biglietteria: una lettura vera il cui codice lì non c'è va fra le anomalie (`Q-ING-01`) e continua a contare. Finché il biglietto non c'è non è un Family |
| Giornaliero nel giorno sbagliato; Business Day fuori dal venerdì fino alle 12:00 | quarantena `Q-TOR-07`, `Q-TOR-08` |
| `KO` di un biglietto noto | nel pulito come `rifiutato`, 0 persone |
| Doppia lettura, rientro, componente del gruppo | nel pulito con il loro tipo, come in M2 - T7; si cercano solo fra letture della stessa origine, anche a cavallo di due blocchi |
| Una lettura che non si legge (campo mancante, varco sconosciuto, istante senza fuso…) | `422` «Lettura non valida: la numero N del blocco, …» e del blocco non resta niente |
| Più di 1.000 letture | `422` «Troppe letture in una chiamata: al massimo 1.000.» |
| Chiave dei varchi mancante o sbagliata | `401`; con la chiave del connector e un'email, o con il login web, `403` |

**Le letture rinviate.** Il controllo è sul grezzo: una lettura si conta solo se il suo `id_evento` non c'era prima. Un blocco alla volta (`pg_advisory_xact_lock`, lo stesso avviso dell'adattatore), così due rinvii insieme non passano tutti e due. Sotto resta il vincolo `uq_ingresso_id_evento` del database.

## 3. `GET /api/presenze`

Parametri `giorno` (obbligatorio, `AAAA-MM-GG`) e `origine` (`reale` se manca). Amministratore (dal connector o, dal 26/11, dal login web) e staff (dal login web). Risposta vera per il 20/12/2025:

```json
{ "giorno": "2025-12-20", "origine": "reale", "permanenza_ore": 4,
  "per_padiglione": [
    { "padiglione": "P1", "presenti": 13406, "capienza": 14000, "percentuale": 0.9576, "soglia_superata": true },
    { "padiglione": "P2", "presenti": 3893, "capienza": 4200, "percentuale": 0.9269, "soglia_superata": true },
    { "padiglione": "P3", "presenti": 1944, "capienza": 2300, "percentuale": 0.8452, "soglia_superata": false } ],
  "capienze_provvisorie": false, "soglia_pct": 0.9000,
  "picco": { "istante": "2025-12-20T13:30:00+01:00", "presenti": 19243 },
  "picco_persone_ora": { "ora": "2025-12-20T10:00:00+01:00", "persone": 7544 } }
```

- **Che istante sono i `presenti`** (il contratto non lo dice; **ASSUNZIONE** mia del 23/11): per un giorno reale passato il momento del picco (come nell'esempio della scheda 12); per oggi, adesso; per il simulatore, il momento dell'ultima lettura valida arrivata.
- **Soglia.** `soglia_superata` è vero quando le persone raggiungono o superano soglia × capienza, senza arrotondare. Un padiglione senza capienza nel database non ha `capienza`, `percentuale` né `soglia_superata`.
- **Da dove vengono i valori.** Permanenza: `kpi.parametro`. Capienze: `pulito.padiglione`. Soglia: `pulito.edizione`. `capienze_provvisorie` non ha una colonna nel database: è l'impostazione `ARCADE_CAPIENZE_PROVVISORIE` dell'API, predefinita a falso dal 26/11, perché le capienze sono quelle ufficiali.
- **Errori:** `404` «Nessun dato per il giorno richiesto.»; `422` «Giorno non valido.» e «Origine non valida: reale o simulatore.»; `401`, `403`.

## 4. Come l'ho provato

PostgreSQL 18.7 in Docker, solo in locale. Prima ho portato il mio database da V013 a V018.

1. **`bash prova.sh`** (`./mvnw test` in Docker): **319 test, 0 falliti** (erano 250).
2. **Il 20/12/2025 intero**, su una copia del database (`CREATE DATABASE … TEMPLATE arcade`, poi cancellata), con uno script di prova fuori dal repository che manda le letture di `tornelli_2025.csv` con `origine = simulatore`:

| | Atteso | Trovato |
|---|---|---|
| Letture mandate (22 blocchi da 1.000) | 21.823 | 21.823: 21.809 accettate, 14 scartate (codice sconosciuto) |
| Presenze stimate alle 13:30, 4 ore | circa 19.200 | **19.243** |
| Picco di persone entrate in un'ora (ore 10) | 7.544 | **7.544** |
| Letture simulate diverse da quelle reali (istante, varco, esito, tipo, persone) | 0 | **0** su 21.809 |
| Risposta con `origine = reale` prima e dopo | uguale | **identica** |
| Il primo blocco mandato di nuovo | niente di nuovo | 1.000 in `gia_viste` |

3. **Fuori ordine.** Lo stesso giorno, su altre due copie: un varco intero dopo l'altro (112 blocchi da 200) e 437 blocchi da 50 in ordine casuale. Stesse persone (21.313), stessi tipi di passaggio, 19.243 e 7.544.
4. **L'adattatore dei tornelli** (`npm run tornelli` e `tornelli:prova -- --tutto`) sulla copia con le letture simulate: tutti i controlli riusciti, 45.670 e 54.619 presenze.
5. **Difetti rimessi**, uno alla volta, con i file poi ripristinati:
   - tolto il controllo dell'identificatore: 7 prove falliscono (la lettura rinviata dà `500` per il vincolo del database, quella in quarantena ci va due volte);
   - tolte le letture già salvate: 7 prove (doppie, rientri e Family a cavallo dei blocchi);
   - tolta la sistemazione dei ritardi: 3 prove;
   - origini mescolate: 3 prove.
6. **Tempi in locale:** un blocco da 1.000 circa 0,9 secondi, da 200 circa 0,16; `GET /api/presenze` circa 0,55 secondi.
7. **Il pacchetto** (`./mvnw package`) contiene `regole-tornelli/03-regole.sql`.

Non provato: Azure, e la permanenza o il fuso con letture vere del 2026.

## 5. Cosa ho deciso

1. **Letture in ritardo (limite noto).** `ruolo_api` può aggiungere righe a `pulito.ingresso` ma non cambiarle (V007). Se una lettura arriva in ritardo e le regole cambierebbero una già salvata, la lettura nuova prende il tipo che l'altra lascerebbe (`LettureInRitardo`): la persona non si conta due volte. **Resta un caso impreciso, raro:** una lettura in ritardo che rende doppia una già contata come persona in più (un Family letto due volte allo stesso varco a più di 10 secondi, con la lettura in mezzo arrivata dopo). Lì la persona resta contata. Per toglierlo servirebbe il permesso `UPDATE` su due colonne, cioè una migrazione e il sì di Firas. Una lettura in ritardo di due ore può anche avere il tipo `ingresso` sulla riga più tarda: cambia l'ora della persona, non il numero.
2. **Un blocco con una lettura illeggibile si rifiuta intero** (`422` del contratto), come l'adattatore con i file: nessuna regola di M1 dice come trattarla e nel grezzo non resta mezzo blocco.
3. **L'anno della lettura dice l'edizione** del biglietto, come nell'adattatore: un biglietto 2026 letto nel 2025 è un codice sconosciuto.
4. **Il picco di persone in un'ora** si calcola su `pulito.ingresso` con la stessa definizione di `kpi.picco_presenza`, e non si legge da quella vista: la vista ricalcola ogni volta tutte le edizioni (2,5 secondi) e il cruscotto chiama ogni pochi secondi. Un test controlla che i due valori siano uguali.
5. **Le due chiavi devono essere diverse**: con la stessa chiave l'API non parte.
6. **Nessun contatore** in `qualita.conteggio_regola` per l'API: `ruolo_api` non ci scrive e i contatori sono di un file intero.

## 6. Cosa resta aperto

1. **Chiuso il 25/11: le letture del simulatore non si sommano a quelle vere.** Le viste delle presenze e dei visitatori contano solo le letture `reale` (`V019`). Prima, un 20/12/2025 simulato portava il 2025 da 54.619 a 75.932 presenze (misurato su una copia).
2. **Chiuso il 26/11: i biglietti venduti in giornata.** Un passaggio accettato conta subito, anche se il codice non è ancora nel database (risposta del cliente, `V020`, tabella della sezione 2). Resta un limite: un biglietto che si scopre del giorno sbagliato solo la sera non viene scartato.
<!-- solo team -->
3. **Andrea Comin: `ARCADE_CHIAVE_VARCHI` su Azure.** Va impostata sull'App Service quando ripubblica (25/11), diversa da `ARCADE_CHIAVE_API`: senza, l'API non parte. Il pacchetto si costruisce dal repository intero, non dalla sola `api/arcade/`: senza `caricamento/tornelli/sql/` Maven non dà errore ma l'API non parte («Manca regole-tornelli/03-regole.sql»). Su Azure va anche controllato che `ruolo_api` possa creare tabelle temporanee (in PostgreSQL è il permesso predefinito di ogni database).
4. **M7 - T5 (simulatore).** `id_evento` è unico anche fra le origini: serve un prefisso proprio (per esempio `S-`). Per azzerare la simulazione bisogna togliere le righe anche da `grezzo.ingressi_api`, altrimenti le letture rimandate risultano `gia_viste`.
<!-- fine solo team -->
5. **L'istante dei `presenti`** è un'ASSUNZIONE (sezione 3): la dicono M5 - T4 e M7 - T6 quando la usano. Con il simulatore l'allerta segue l'ultima lettura, con un giorno reale passato vede il picco.
<!-- solo team -->
6. **`GET /api/presenze` su Azure** può essere più lenta di qui: il cruscotto (M7 - T6) scelga l'intervallo dopo averla misurata.
<!-- fine solo team -->
7. **`grezzo.ingressi_api` non ha un indice su `id_evento`**: con le letture di un'edizione non serve; con molte di più i blocchi rallentano.
