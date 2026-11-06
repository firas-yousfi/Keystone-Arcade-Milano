# API di ARCADE Milano

L'API Spring Boot è l'unico ingresso ai dati per le app (Power Apps, flussi, pagine web). Questa è la parte 1 (M3 - T8): il controllo dell'accesso e quattro operazioni di lettura. Il contratto è la specifica OpenAPI 2.0 congelata, `api/specifica/arcade-openapi-2.0.json` (versione 1.1.0).

## Versioni

| Cosa | Versione | Perché |
|---|---|---|
| Java | 25 (LTS), Eclipse Temurin | L'ultima LTS offerta da Spring Initializr (la 17 e la 21 sono le precedenti). Spring Boot 4.1 vuole Java 17 o successivo, fino al 26 |
| Spring Boot | 4.1.2 | L'ultima versione stabile offerta da start.spring.io il 6/11/2026 (la task citava la 4.1.0) |
| Maven | 3.10.0, con il Maven Wrapper (`mvnw`) | È quella del wrapper generato da Spring Initializr; Spring Boot vuole Maven 3.6.3 o successivo |
| Database | PostgreSQL 18, quello di `db/` | Schema v1 (`db/migrazioni/V001`–`V008`) |

Accesso al database con **JDBC** (`JdbcClient`) e non con JPA: lo schema lo scrivono le migrazioni SQL di `db/`, non l'applicazione, e queste quattro operazioni sono letture con join e calcoli in SQL (lo stato di uno stand, i pacchetti venduti). Con JPA avremmo scritto entità che ripetono lo schema senza guadagnarci niente.

## Come si avvia

Serve solo Docker (acceso) e `db/.env` (vedi `db/LEGGIMI.md`). Java e Maven girano dentro un contenitore: sul computer non si installa niente. Dalla cartella `api/arcade/`:

```
bash avvia.sh
```

Accende il database di `db/` se è spento, scrive una chiave per questa esecuzione (o usa `ARCADE_CHIAVE_API` se l'hai esportata) e avvia l'API su `http://localhost:8080`, raggiungibile solo da questo computer. Si ferma con Ctrl+C. Poi, da un altro terminale:

```
curl -s -H 'X-Api-Key: <la chiave scritta da avvia.sh>' -H 'X-Utente-Email: <email di un utente di accesso.utente>' http://localhost:8080/api/listino | head -c 300
```

Gli utenti stanno in `accesso.utente` (i quattro ruoli sono già in `accesso.ruolo`). Gli utenti di prova li prepara M8 - T11.

### Variabili d'ambiente

| Variabile | Cosa è | Se manca |
|---|---|---|
| `ARCADE_CHIAVE_API` | La chiave condivisa del connector (header `X-Api-Key`) | L'API non parte |
| `ARCADE_DB_PASSWORD` | La password di `ruolo_api` nel database | L'API non parte |
| `ARCADE_DB_URL` | Indirizzo JDBC del database | `jdbc:postgresql://localhost:5432/arcade` |
| `ARCADE_DB_UTENTE` | Utente del database | `ruolo_api` (quello con i permessi pensati per l'API, `db/migrazioni/V007`) |

Chiave e password non hanno un valore predefinito e non stanno mai nel repository. Le legge `ProprietaArcade`, che rifiuta il valore vuoto.

## Come si provano i test

```
bash prova.sh
```

È il `./mvnw test` della task, dentro Docker. Accende il database di `db/` se serve, crea un database di prova `arcade_test` con le migrazioni, lancia i test con una chiave casuale e alla fine cancella `arcade_test`: il database `arcade` non si tocca. Argomenti in più vanno a Maven (`bash prova.sh -Dtest=ListinoTest`). Le librerie scaricate stanno in un volume di Docker, `arcade-m2`, che si cancella con `docker volume rm arcade-m2`.

I test sono di tre tipi, tutti su un database vero:
- **Accesso** (`AccessoTest`): senza chiave 401; con la chiave sbagliata 401 (senza interrogare il database); con la chiave giusta ma senza email 401; con un'email di un utente sconosciuto o disattivato 403; staff ed espositore sul listino, sugli stand e sugli espositori 403.
- **Le quattro operazioni** (`IoTest`, `ListinoTest`, `StandTest`, `EspositoriTest`): il contenuto delle risposte su uno scenario di dati inventati (`src/test/resources/scenario.sql`), compresi i casi di un preventivo scaduto, annullato o in bozza.
- **Conformità alla specifica** (`ValidatoreSpecifica`): ogni risposta, anche gli errori, si controlla contro `api/specifica/arcade-openapi-2.0.json` (la 1.1.0). Il codice deve essere fra quelli dichiarati per l'operazione e ogni campo deve essere dichiarato, con il tipo giusto: un campo di troppo (per esempio un'email) o un nome sbagliato fa fallire la prova.
- **Configurazione** (`ConfigurazioneTest`): chiave e password vuote sono rifiutate.

I test scrivono i dati dello scenario con l'utente amministratore del database di prova (`ARCADE_TEST_ADMIN_*`), mentre l'API gira come `ruolo_api`, come in esercizio. Lo scenario comincia cancellando le tabelle: per questo si rifiuta di lavorare su un database il cui nome non finisce con `_test`.

## Le operazioni

Tutte rispondono `application/json`. Un errore ha sempre il corpo `{"errore": "testo in italiano"}`.

| Operazione | Chi può chiamarla | Cosa restituisce |
|---|---|---|
| `GET /api/io` (`chiSonoIo`) | Ogni utente noto | Nome, email, ruolo ed eventuale `id_espositore` |
| `GET /api/listino?edizione=` (`leggiListino`) | `amministratore`, `commerciale` | Parametri dell'edizione, le voci vendibili e le condizioni. Per le sponsorizzazioni anche `disponibilita`, `venduti` e `disponibili`; per le maggiorazioni la `percentuale` al posto del prezzo |
| `GET /api/stand?edizione=&padiglione=` (`elencoStand`) | `amministratore`, `commerciale` | Gli stand dell'edizione con lo stato `libero`, `in preventivo` o `venduto` e il contratto che li occupa |
| `GET /api/espositori` (`elencoEspositori`) | `amministratore`, `commerciale` | L'anagrafica: codice, ragione sociale, partita IVA, settore, città. Mai il referente né l'email |

`edizione` vale 2026 se manca. Errori: `401` «Non autenticato: manca la chiave o l'utente.»; `403` «Utente non riconosciuto: non ha un ruolo.» (email sconosciuta o utente disattivato) oppure «Il tuo ruolo non può fare questa operazione.»; `404` «Non c'è un listino per l'edizione 2025.» (listino), «Edizione non trovata.» e «Padiglione non trovato.» (stand), «Risorsa non trovata.» (percorso sconosciuto); `405` per un metodo non ammesso.

### Regole di calcolo

- **Stato di uno stand.** Non è una colonna: si ricava dai contratti dell'edizione (`RegoleContratto`). Un contratto `firmato` lo rende `venduto`. Un preventivo `in approvazione` o `da firmare` lo rende `in preventivo` finché è valido, cioè per `validita_preventivo_giorni` (30) dalla data `creato_il`; dopo, lo stand torna `libero` (risposta del cliente del 5/11). `bozza` e `annullato` non occupano niente. Un preventivo senza `creato_il` non può scadere e occupa lo stand.
- **Sponsorizzazioni.** `venduti` è la somma delle quantità delle righe dei contratti che occupano il pacchetto, con la stessa regola; `disponibili` è `disponibilita` meno `venduti`.
- **Scadenza del saldo.** `primo_giorno` meno 30 giorni, calcolata e non salvata.
- **Stand per edizione.** Un'edizione ha gli stand con `attivo_dal` non dopo quell'anno.

### Dove l'API si discosta dal contratto

- I campi vuoti si **omettono** (per esempio `id_espositore` per chi non è espositore, `disponibilita` per le voci che non sono sponsorizzazioni): la specifica non dichiara campi nulli.
- Le **maggiorazioni** (`MAGG-…`) non hanno `prezzo_unitario_eur`: sono una percentuale sull'area e non un prezzo in euro. Per questo la specifica è passata dalla 1.0.0 alla **1.1.0**, che aggiunge il campo facoltativo `percentuale` (frazione, 0,10 = 10%) a `VoceListino` (`docs/decisioni/2026-11-06-contratto-api-1-1-0-percentuale-delle-maggiorazioni.md`).

## Come è fatto

```
src/main/java/it/keystone/arcade/
  ArcadeApplication, ProprietaArcade      avvio e segreti dell'ambiente
  accesso/    FiltroChiaveApi (chiave + email), ConfigurazioneSicurezza (senza sessioni, ruoli per percorso),
              RepositoryUtenti, UtenteAutenticato
  commerciale/ Edizioni (edizione predefinita), RegoleContratto (quando un contratto occupa uno stand)
  errori/     GestoreErrori: ogni errore diventa {"errore": "..."}
  io/ listino/ stand/ espositori/        un controller e un repository per operazione
src/test/                                 test e scenario di prova
```

Il login delle pagine web (staff ed espositori) e le altre operazioni arrivano con M3 - T9 e M7 - T3.
