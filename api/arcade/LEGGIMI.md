# API di ARCADE Milano

L'API Spring Boot è l'unico ingresso ai dati per le app (Power Apps, flussi, pagine web). Ha il controllo dell'accesso, con le due strade per entrare (il connector con la chiave e il login web con email e password: M7 - T3), e le prime quattro operazioni di lettura (M3 - T8). Il contratto è la specifica OpenAPI 2.0 congelata, `api/specifica/arcade-openapi-2.0.json` (versione 1.1.0).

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

Gli utenti stanno in `accesso.utente` (i quattro ruoli sono già in `accesso.ruolo`). Per le prove: amministratore e commerciale (connector, senza password) si inseriscono con un `INSERT`; staff ed espositori (login web) si creano con `bash crea-utente.sh` (vedi «Il login web»). Gli utenti per la demo li prepara M8 - T11.

### Variabili d'ambiente

| Variabile | Cosa è | Se manca |
|---|---|---|
| `ARCADE_CHIAVE_API` | La chiave condivisa del connector (header `X-Api-Key`) | L'API non parte |
| `ARCADE_DB_PASSWORD` | La password di `ruolo_api` nel database | L'API non parte |
| `ARCADE_DB_URL` | Indirizzo JDBC del database | `jdbc:postgresql://localhost:5432/arcade` |
| `ARCADE_DB_UTENTE` | Utente del database | `ruolo_api` (quello con i permessi pensati per l'API, `db/migrazioni/V007`) |
| `ARCADE_PASSWORD_COSTO` | Costo di bcrypt per le password nuove (da 4 a 16): ogni punto in più raddoppia il tempo di un controllo | 12 |
| `ARCADE_COOKIE_SICURO` | `true`: i cookie viaggiano solo su HTTPS. Si mette `false` solo per provare in locale su `http` | `true` |
| `ARCADE_SESSIONE_DURATA` | Durata di una sessione del login web dall'ultima richiesta (per esempio `12h`) | `12h` |

Chiave e password non hanno un valore predefinito e non stanno mai nel repository. Le legge `ProprietaArcade`, che rifiuta il valore vuoto. `avvia.sh` passa all'API `ARCADE_COOKIE_SICURO`, `ARCADE_PASSWORD_COSTO` e `ARCADE_SESSIONE_DURATA` se le hai esportate. Per provare il login web con `curl` su `http://localhost` serve `ARCADE_COOKIE_SICURO=false bash avvia.sh`: un cookie «solo HTTPS» su `http` non viene rimandato.

## Come si provano i test

```
bash prova.sh
```

È il `./mvnw test` della task, dentro Docker. Accende il database di `db/` se serve, crea un database di prova `arcade_test` con le migrazioni, lancia i test con una chiave casuale e alla fine cancella `arcade_test`: il database `arcade` non si tocca. Argomenti in più vanno a Maven (`bash prova.sh -Dtest=ListinoTest`). Le librerie scaricate stanno in un volume di Docker, `arcade-m2`, che si cancella con `docker volume rm arcade-m2`.

I test sono di questi tipi, tutti su un database vero:
- **Accesso del connector** (`AccessoTest`): senza chiave 401; con la chiave sbagliata 401 (senza interrogare il database); con la chiave giusta ma senza email 401; con un'email sconosciuta, disattivata o di staff o di un espositore 403.
- **Login web** (`LoginWebTest`, `PasswordWebTest`, `RuoliWebTest`, `PagineStaticheTest`): login giusto, password sbagliata, utente sconosciuto o disattivato, impronte senza bcrypt rifiutate, token CSRF, identificatore di sessione che cambia al login, uscita, nessuna sessione per le chiamate del connector, password temporanea e cambio della password, la matrice dei ruoli (l'espositore A che chiede gli stand riceve 403), pagine statiche pubbliche. Le password di prova si inventano a ogni esecuzione dei test.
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

## Il login web (staff ed espositori)

Decisione del 3/11 (M7 - T1, `docs/decisioni/2026-11-03-autenticazione-staff-ed-espositori.md`): `amministratore` e `commerciale` entrano dal **connector** con la chiave e l'email e non hanno password; `staff` ed `espositore` entrano dal **web** con email e password. Le due strade non si mescolano: con la chiave e l'email di uno staff o di un espositore si riceve `403` (come per un'email sconosciuta), e amministratore e commerciale non possono fare il login web. I percorsi che seguono non fanno parte delle dodici operazioni del connector.

| Percorso | Cosa fa |
|---|---|
| `GET /web/sessione` | Chi sono, con la sessione: `nome`, `email`, `ruolo`, `id_espositore` (solo per l'espositore) e `deve_cambiare_password`. Senza sessione `401`. Fa nascere anche il cookie `XSRF-TOKEN` |
| `POST /web/login` | Modulo (`application/x-www-form-urlencoded`) con `email` e `password`, più l'intestazione `X-XSRF-TOKEN`. Giusto: `200` con la stessa risposta di `/web/sessione` e il cookie di sessione. Sbagliato: `401` «Email o password sbagliate.», uguale per password errata, email sconosciuta, utente disattivato e utente senza password |
| `POST /web/logout` | `204`; chiude la sessione |
| `POST /web/password` | JSON `{"password_attuale": "...", "password_nuova": "..."}`. `204` se riesce. `422` con il motivo se la password attuale non è giusta, se la nuova ha meno di 10 caratteri, più di 72 o è uguale all'attuale. Dopo il cambio l'utente ha di nuovo il suo ruolo |

**Come funziona**
- **Password.** Nel database c'è solo l'impronta bcrypt, nel formato `{bcrypt}…`. È l'unico formato accettato: un'impronta con un altro prefisso (per esempio `{noop}`, la password in chiaro) non entra mai. Il costo (`ARCADE_PASSWORD_COSTO`, 12) si regola in modo che un controllo richieda circa un secondo sul computer che ospita l'API. Con un utente sconosciuto il controllo fa lo stesso lavoro, così il tempo di risposta non dice quali email esistono.
- **Sessione.** Un cookie `ARCADE_SESSIONE`: `HttpOnly` (JavaScript non lo legge), `Secure` (solo HTTPS), `SameSite=Strict`, mai nell'indirizzo. Al login l'identificatore cambia (protezione dal furto di sessione). Dura 12 ore dall'ultima richiesta. Le chiamate del connector e le risposte `401` non creano sessioni.
- **CSRF.** Chi si identifica con il cookie deve mandare, in ogni richiesta che cambia qualcosa, il token del cookie `XSRF-TOKEN` nell'intestazione `X-XSRF-TOKEN`. Non serve a chi manda la chiave del connector né a chi non ha il cookie di sessione. Il login lo richiede sempre: la pagina chiama prima `GET /web/sessione`.
- **Password temporanea.** Un utente creato da `crea-utente.sh` ha `deve_cambiare_password` vero: dopo il login può solo chiedere chi è (`/web/sessione`, `/api/io`), cambiare la password e uscire; ogni altra chiamata riceve `403` «Devi cambiare la password prima di continuare.».
- **Limiti noti** (decisione del 3/11): il recupero della password è manuale (l'amministratore ne scrive una temporanea nuova); nella prima versione non c'è un blocco dopo i tentativi sbagliati; i cookie viaggiano solo su HTTPS (in locale su `http` servono `ARCADE_COOKIE_SICURO=false`).

**Chi può chiamare cosa** (matrice ruolo × dato, M1 - T3, e `docs/lavoro-svolto/M1/operazioni-api.md`). Le regole sono scritte per tutte le operazioni, anche per quelle che arrivano dopo (rispondono `404` finché non esistono):

| Chiamata | amministratore | commerciale | staff | espositore |
|---|---|---|---|---|
| `GET /api/io` | sì | sì | sì | sì |
| listino, stand, espositori, preventivi, contratti, firma, pagamenti, anomalie | sì | sì | no | no |
| `POST /api/contratti/{id}/approvazione` | sì | no | no | no |
| `GET /api/presenze` | sì | no | sì | no |
| `GET /api/espositori/me/visite` | no | no | no | sì |
| `POST /web/password`, `GET /web/sessione` | solo chi è entrato dal web | | sì | sì |

Un ruolo non ammesso riceve `403` «Il tuo ruolo non può fare questa operazione.». Un **espositore** vede soltanto le visite del proprio stand, e lo stand è sempre quello del login (`id_espositore` della sua riga di `accesso.utente`): `GET /api/espositori/me/visite` non ha un parametro che scelga lo stand (criterio CA-42). Qualsiasi altra chiamata che lasci chiedere uno stand (per esempio `GET /api/stand`) è dei ruoli commerciali e per lui è `403`. Il percorso `POST /api/ingressi` (la chiave dei varchi, un'altra chiave) e `POST /api/visite` (senza login) li configurano M7 - T4 e M7 - T7: oggi non hanno regole proprie e vanno incontro a `anyRequest().authenticated()`.

**Pagine statiche.** `/`, `/*.html`, `/css/**`, `/js/**` e `/immagini/**` sono pubblici (solo `GET`): non contengono dati. Come si costruiscono le pagine: `docs/decisioni/2026-11-06-tecnologia-delle-pagine-web.md`.

**Come si crea un utente di prova**

```
bash crea-utente.sh staff@esempio.test "Staff di prova" staff
bash crea-utente.sh espositore@esempio.test "Espositore di prova" espositore ESP001
```

Scrive l'utente in `accesso.utente` con la password temporanea (la dice una volta sola sul terminale) e l'obbligo di cambiarla. Gli indirizzi di prova sono finti (`@esempio.test`), mai email vere. Serve che sia già girato `prova.sh` o `avvia.sh` (scaricano le librerie). Per un altro database: `ARCADE_DB_BASE=nome bash crea-utente.sh …`.

## Come è fatto

```
src/main/java/it/keystone/arcade/
  ArcadeApplication, ProprietaArcade      avvio e impostazioni (segreti, costo di bcrypt, cookie)
  accesso/    FiltroChiaveApi (chiave + email, solo amministratore e commerciale),
              ConfigurazioneSicurezza (matrice dei ruoli, CSRF, login, logout, password bcrypt),
              ControllerAccessoWeb (/web/sessione, /web/password), FiltroCookieCsrf,
              ServizioUtentiWeb + RepositoryUtenti (utenti), UtenteAutenticato
  commerciale/ Edizioni (edizione predefinita), RegoleContratto (quando un contratto occupa uno stand)
  errori/     GestoreErrori: ogni errore diventa {"errore": "..."}
  io/ listino/ stand/ espositori/        un controller e un repository per operazione
strumenti/Impronta.java                   calcola un'impronta bcrypt (la usa crea-utente.sh)
src/test/                                 test e scenario di prova; SessioneWeb è un browser finto con cookie e token
```

Le altre operazioni del connector arrivano con M3 - T9 e M7 - T8; la presenza degli ingressi e delle visite con M7 - T4 e M7 - T7.
