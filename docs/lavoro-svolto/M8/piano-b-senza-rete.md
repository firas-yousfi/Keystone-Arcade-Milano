# Piano B senza rete per la demo del 4/12/2026

Autore: Vincenzo Angellotti (BID). Prova da zero del 2/12/2026.

Se il 4/12 manca internet, o Azure non risponde, la parte web della demo gira tutta su un PC Windows:
- il database PostgreSQL in Docker;
- l'API e le pagine su `http://localhost:8090`;
- il simulatore in locale.

Power Apps, i flussi e Power BI online **non** funzionano senza rete (vedi «Cosa non funziona senza rete»).
È il livello 1 del piano B del copione (`copione-demo.md`, sezione 3).

La procedura è stata provata da zero il 2/12/2026 su un PC Windows 11 (non quello della demo) con il commit
`3d807ec` di `main` e le migrazioni V001–V021: un clone nuovo, un progetto Docker separato e un database nuovo.
Esiti e tempi sono in fondo.

## In breve

| | |
|---|---|
| API e pagine | `http://localhost:8090` (solo da questo PC) |
| Database | `127.0.0.1:5433`, progetto Docker `arcade-pianob` (contenitori `arcade-pianob-db` e `arcade-pianob-api`) |
| Fase 1, con la rete (il giorno prima) | circa 3 minuti, più il download delle immagini Docker (circa 1,3 GB) |
| Fase 2, senza rete (il giorno della demo) | avvio in 13–20 s; simulatore 09:30–14:00 a 5× in 54 minuti |
| Credenziali | nuove, solo per il database locale, nel file `piano-b.env`, che si passa in privato |

Le porte 5433 e 8090 sono diverse da quelle dello sviluppo (5432 e 8080). Il piano B convive con un `arcade-db`
già presente sul PC e non lo tocca.

## Prerequisiti

Versioni con cui è stato provato. Vanno bene anche versioni uguali o più nuove; i minimi sono tra parentesi.

| Cosa | Versione |
|---|---|
| Sistema | Windows 11 Pro |
| Docker Desktop, motore Linux (WSL 2) | Docker Engine 29.6.1, Docker Compose v5.3.0 (Compose v2 o successivo) |
| Git per Windows, con Git Bash | 2.55 |
| Node.js e npm | 24.21.0 e 11.19.0 (minimo Node 20.12) |
| Browser | Chrome o Edge |
| Immagini Docker | `postgres:18` (676 MB, provato PostgreSQL 18.7) e `eclipse-temurin:25-jdk` (616 MB, Java 25.0.5.1) |

Altri prerequisiti:
- **Repository:** accesso in lettura al repository GitHub con il proprio account (solo per la fase 1).
- **Disco:** circa 2,5 GB liberi, per le immagini, i dati del database (circa 290 MB), le librerie Maven (circa
  85 MB) e il clone (30 MB).
- **Porte:** 5433 e 8090 libere su `127.0.0.1`.

Java e Maven non si installano: girano nel contenitore `eclipse-temurin:25-jdk`, con il Maven Wrapper del progetto.
Tutti i comandi sono per **Git Bash**, non per PowerShell.

Prima di cominciare:

```bash
docker --version ; docker compose version ; git --version ; node --version ; npm --version
docker ps -a --format "{{.Names}}" | grep arcade-pianob    # deve essere vuoto: niente piano B già presente
```

## Credenziali

Valgono **solo** per il database locale del piano B: non sono quelle di Azure né quelle dello sviluppo. Sono già
scritte nel file `piano-b.env`, che **si passa in privato** (chiavetta). Non va nel repository, in chat o per email
e non si mostra a schermo durante la presentazione.

| Variabile | Cosa è |
|---|---|
| `DB_NOME`, `DB_AMMINISTRATORE`, `DB_PASSWORD_AMMINISTRATORE` | Database e suo proprietario |
| `DB_PASSWORD_ANALISI` | `ruolo_analisi` (sola lettura sullo schema `kpi`) |
| `DB_PASSWORD_API` | `ruolo_api`, l'utente con cui l'API si collega |
| `DB_PORTA` | 5433 |
| `ARCADE_PASSWORD_UTENTE` | Password dei sei utenti demo (login delle pagine) |
| `ARCADE_CHIAVE_API` | Chiave del connector (`X-Api-Key`) |
| `ARCADE_CHIAVE_VARCHI` | Chiave dei varchi e del simulatore (`POST /api/ingressi`) |
| `ARCADE_API_PORTA`, `ARCADE_API_URL` | 8090 e `http://localhost:8090` |
| `ARCADE_COOKIE_SICURO` | `false`: in locale si va su `http`. Con `true` il login dalle pagine non funziona |

Utenti demo, con indirizzi finti `@esempio.test` e tutti con la password `ARCADE_PASSWORD_UTENTE`:
- `demo.staff`
- `demo.espositore1` e `demo.espositore2`
- `demo.amministrazione`, `demo.approvatore` e `demo.commerciale`

Per leggere la password al momento del login, aprire `piano-b.env` con il Blocco note sul PC della demo, non a
schermo condiviso.

## Fase 1 · Con la rete (il giorno prima)

Nei comandi ci sono due percorsi da adattare, `KIT` e `CLONE`. Niente spazi nei percorsi.

```bash
KIT=/c/arcade-demo          # dove è stato copiato piano-b.env
CLONE=/c/arcade-pianob      # dove va il clone del piano B (cartella che non esiste ancora)
```

### 1. Clone di `main` e librerie Node

```bash
git clone https://github.com/firas-yousfi/Keystone-Arcade-Milano.git "$CLONE"
cd "$CLONE" && git log --oneline -1          # annotare il commit
ls db/migrazioni | tail -1                   # l'ultima migrazione di main (il 2/12: V021__gestione.sql)
cd "$CLONE/caricamento" && npm ci            # librerie solo dentro caricamento/
```

### 2. Credenziali e progetto Docker separato

```bash
cp "$KIT/piano-b.env" "$CLONE/db/.env"
cat > "$CLONE/db/docker-compose.override.yml" <<'EOF'
# Piano B senza rete: progetto Docker separato da quello di sviluppo (arcade-db), con porte e contenitori propri.
# Docker Compose lo unisce da solo a docker-compose.yml. Non va nel repository.
name: arcade-pianob
services:
  db:
    container_name: arcade-pianob-db
  api:
    image: eclipse-temurin:25-jdk
    container_name: arcade-pianob-api
    restart: "no"
    depends_on:
      db:
        condition: service_healthy
    working_dir: /app
    command: ["java", "-jar", "/app/arcade-0.0.1-SNAPSHOT.jar"]
    volumes:
      - ../api/arcade/target:/app:ro
    environment:
      ARCADE_DB_URL: jdbc:postgresql://db:5432/${DB_NOME}
      ARCADE_DB_UTENTE: ruolo_api
      ARCADE_DB_PASSWORD: ${DB_PASSWORD_API}
      ARCADE_CHIAVE_API: ${ARCADE_CHIAVE_API}
      ARCADE_CHIAVE_VARCHI: ${ARCADE_CHIAVE_VARCHI}
      ARCADE_COOKIE_SICURO: ${ARCADE_COOKIE_SICURO}
    ports:
      - "127.0.0.1:${ARCADE_API_PORTA}:8080"
    healthcheck:
      test: ["CMD", "bash", "-c", "exec 3<>/dev/tcp/127.0.0.1/8080"]
      interval: 3s
      timeout: 3s
      retries: 60
EOF
cd "$CLONE/db" && docker compose config --services     # deve stampare db e api
```

I due file restano solo nel clone: `db/.env` è già ignorato da Git, e l'override non si aggiunge.

Il progetto si chiama `arcade-pianob`, quindi:
- i contenitori sono `arcade-pianob-db` e `arcade-pianob-api`;
- il volume dei dati è `arcade-pianob_arcade-dati`.

Non si usano `api/arcade/avvia.sh` e `crea-utente.sh`: hanno scritti dentro `arcade-db`, la porta 8080 e il
volume `arcade-m2` dello sviluppo.

### 3. Immagini Docker

```bash
docker pull postgres:18
docker pull eclipse-temurin:25-jdk
```

### 4. L'API costruita una volta per tutte

Si costruisce un jar che poi parte con `java -jar`, senza Maven e senza rete:

```bash
cd "$CLONE"
MSYS_NO_PATHCONV=1 docker run --rm -v "$(pwd -W):/lavoro" -v arcade-pianob-m2:/root/.m2 \
  -w /lavoro/api/arcade eclipse-temurin:25-jdk ./mvnw -B -ntp -DskipTests package
ls -la api/arcade/target/arcade-0.0.1-SNAPSHOT.jar     # circa 28 MB, con dentro le pagine e le regole dei tornelli
```

I test dell'API non si lanciano qui: li copre `bash api/arcade/prova.sh` sul database di sviluppo.

### 5. Database con le migrazioni fino all'ultima di `main`

```bash
cd "$CLONE/db" && docker compose up -d --wait db && bash applica.sh     # finisce con «Fatto.»
```

### 6. Dati 2024-25 con gli adattatori, edizione 2027 e dati demo

L'ordine è obbligato:

```bash
cd "$CLONE/caricamento" && set -a && . ../db/.env && set +a
npm run biglietteria && npm run tornelli && npm run commerciale && npm run visite && npm run contatti \
  && node edizione-2027/carica.mjs && npm run demo
```

L'ultima riga di `npm run demo` elenca i sei utenti nuovi. Se un passo si ferma, quelli dopo non partono: si
rilancia dal passo fermo. Ogni adattatore si può rilanciare senza creare doppioni.

### 7. Controlli sulle viste

```bash
cd "$CLONE/db" && set -a && . ./.env && set +a
docker compose exec -T db psql -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < "$KIT/controlli-piano-b.sql"
```

`controlli-piano-b.sql` è il primo blocco della sezione «I due file SQL», salvato nella cartella `KIT`, fuori dal
repository. Le righe 1–9 devono dire `ok`; prima della demo le righe 10–12 sono a 0.

### 8. Prova di avvio dell'API, poi si spegne

```bash
cd "$CLONE/db" && docker compose up -d --wait
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8090/accedi.html      # 200
docker compose stop
```

Prima dello `stop`, aprire `http://localhost:8090/accedi.html` ed entrare con `demo.staff`: deve aprirsi il cruscotto.

Da qui in poi il PC non ha più bisogno di internet. Prima della demo non cancellare il volume `arcade-pianob-m2`:
serve solo a ricostruire il jar, ma è la rete di sicurezza se la cartella `target/` si cancella per sbaglio.

## Fase 2 · Senza rete (il giorno della demo)

### 1. Avvio (13–20 secondi)

1. Avviare Docker Desktop e aspettare «Engine running».
2. Senza rete Docker Desktop può non riuscire ad accedere all'account. Non serve: si chiude l'avviso.
3. Avviare database e API:

```bash
CLONE=/c/arcade-pianob ; KIT=/c/arcade-demo
cd "$CLONE/db" && set -a && . ./.env && set +a && docker compose up -d --wait
docker compose exec -T db psql -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < "$KIT/controlli-piano-b.sql"
```

Deve finire con `arcade-pianob-db Healthy` e `arcade-pianob-api Healthy`.

### 2. Indirizzi

Le pagine si aprono solo da questo PC.

| Pagina | Indirizzo |
|---|---|
| Accesso | `http://localhost:8090/accedi.html` |
| Cruscotto staff, giornata simulata | `http://localhost:8090/cruscotto.html?giorno=2025-12-20&origine=simulatore` |
| Cruscotto staff, dati veri dello stesso giorno | `http://localhost:8090/cruscotto.html?giorno=2025-12-20&origine=reale` |
| Portale espositore | `http://localhost:8090/portale.html` (dopo il login di `demo.espositore1`) |
| Gestione | `http://localhost:8090/gestione.html` (dopo il login di `demo.amministrazione`) |
| Scansione dello stand | `http://localhost:8090/scansione.html?stand=P1-Z91` (senza login) |
| Database | `127.0.0.1:5433` |

Note:
- Senza `?giorno=...` il cruscotto apre la giornata di oggi con i dati reali e mostra «Nessun dato per il giorno
  richiesto».
- Dopo il login su `accedi.html` ogni utente arriva da solo sulla sua pagina. Per cambiare utente si usa «Esci».

### 3. Simulatore 09:30–14:00 a 5×

Dura circa 54 minuti: va avviato 50 minuti prima della fase «Durante». Si lancia in una finestra di Git Bash a
parte, che resta aperta:

```bash
cd "$CLONE/caricamento"
npm run simulatore -- --giorno=2025-12-20 --velocita=5 --da=09:30 --a=14:00
```

- **All'avvio** stampa: «verso http://localhost:8090: circa 54 min 0 s» e «da mandare: 19970 letture, 9198 visite».
- **Durante** stampa una riga ogni 10 minuti della fiera, sempre con «scartate 0».
- **Per fermarlo:** Ctrl+C. Quello che è già partito resta nel database.

Indirizzo dell'API e chiave dei varchi li legge da `db/.env`: non serve esportare niente.

### 4. Ingressi di oggi

I due passaggi di oggi di `T25000001` e `T25000002` servono perché la visita digitata a mano conti. Gli `id_evento`
cominciano con `S-`, quindi `--azzera` li toglie con il resto della simulazione.

```bash
cd "$CLONE/caricamento" && node --env-file=../db/.env --input-type=module <<'EOF'
const api = process.env.ARCADE_API_URL?.replace(/\/$/, '');
const chiave = process.env.ARCADE_CHIAVE_VARCHI;
if (!api || !chiave) throw new Error('Mancano ARCADE_API_URL o ARCADE_CHIAVE_VARCHI.');
const adesso = new Date(Date.now() + 60 * 60 * 1000).toISOString().replace('Z', '+01:00'); // dicembre: +01:00
const eventi = ['1', '2'].map((n) => ({ id_evento: `S-PROVA-${n}`, codice_biglietto: `T2500000${n}`, varco: 'P1-Nord', istante: adesso, esito: 'OK', origine: 'simulatore' }));
console.log('Istante mandato:', adesso, JSON.stringify(eventi.map((e) => e.id_evento + '/' + e.codice_biglietto)));
const r = await fetch(`${api}/api/ingressi`, { method: 'POST', headers: { 'Content-Type': 'application/json', 'X-Api-Key': chiave }, body: JSON.stringify({ eventi }) });
console.log('HTTP', r.status, await r.text());
EOF
```

Risposta attesa: `HTTP 200 {"ricevute":2,"accettate":2,"gia_viste":0,"scartate":[]}`.

### 5. Visita digitata a mano

1. Aprire `http://localhost:8090/scansione.html?stand=P1-Z91`.
2. In «Oppure digita il codice del biglietto» scrivere `T25000001`.
3. Premere «Registra la visita».

Atteso: il riquadro verde «Visita registrata», con l'ora del server. Il portale di `demo.espositore1` passa da 1.102 a
1.103 visite. La fotocamera funziona solo su `localhost` dello stesso PC: dal telefono non si può (vedi «Cosa non
funziona senza rete»).

### 6. Login da browser

Su `accedi.html`, con la password `ARCADE_PASSWORD_UTENTE`:

| Utente | Pagina | Cosa si vede |
|---|---|---|
| `demo.staff` | Cruscotto | Aprire l'indirizzo del 20/12/2025. Alle 13:30: 19.243 presenti (P1 13.406, P2 3.893, P3 1.944), banda rossa «Soglia del 90% superata: P1 al 95,8% · P2 al 92,7%», 7.544 persone entrate dalle 10:00 |
| `demo.espositore1` | Portale | Stand P1-Z91: 1.102 visite in 3 giorni (1.103 dopo la visita a mano) |
| `demo.amministrazione` | Gestione | Listino, utenti, contratti, indirizzi, date |

### 7. Azzeramento (dopo la demo, o tra una prova e l'altra)

Dura circa 5 secondi.

```bash
cd "$CLONE/db" && set -a && . ./.env && set +a
docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < "$KIT/togli-visite-di-oggi.sql"
cd "$CLONE/caricamento"
npm run simulatore -- --azzera --senza-salvare     # dice cosa toglierebbe
npm run simulatore -- --azzera                     # toglie letture e visite simulate, S-PROVA-1 e S-PROVA-2
cd "$CLONE/db" && docker compose exec -T db psql -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < "$KIT/controlli-piano-b.sql"
```

Dopo l'azzeramento le righe 1–9 dicono `ok` e le righe 10–12 sono a 0. `togli-visite-di-oggi.sql` è il secondo
blocco della sezione «I due file SQL». È solo per questo database locale: **mai su Azure**.

### 8. Spegnere

```bash
cd "$CLONE/db" && docker compose stop        # spegne API e database; i dati restano per la prossima volta
```

Poi chiudere la finestra del simulatore (Ctrl+C, se gira ancora) e Docker Desktop.

## I due file SQL

Si salvano fuori dal repository, accanto a `piano-b.env` (per esempio nella cartella `KIT`), e si lanciano con i
comandi qui sopra.

### `controlli-piano-b.sql` (sola lettura)

```sql
-- ARCADE Milano - Piano B senza rete: controlli di sola lettura sul database locale.
-- Uso (Git Bash, dalla cartella db/ del clone, dopo set -a; . ./.env; set +a):
--   docker compose exec -T db psql -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < /percorso/controlli-piano-b.sql
-- Ogni riga: controllo, atteso, ottenuto, esito (ok / DIVERSO).
BEGIN READ ONLY;
WITH c(ordine, controllo, atteso, ottenuto) AS (
  SELECT 1, 'Presenze 2024', '45670', (SELECT sum(presenze)::text FROM kpi.presenze_giornaliere WHERE edizione = 2024)
  UNION ALL SELECT 2, 'Presenze 2025', '54619', (SELECT sum(presenze)::text FROM kpi.presenze_giornaliere WHERE edizione = 2025)
  UNION ALL SELECT 3, 'Visitatori unici 2024', '41434', (SELECT visitatori_unici::text FROM kpi.visitatori_unici WHERE edizione = 2024)
  UNION ALL SELECT 4, 'Visitatori unici 2025', '49441', (SELECT visitatori_unici::text FROM kpi.visitatori_unici WHERE edizione = 2025)
  UNION ALL SELECT 5, 'Presenze stimate 20/12/2025 13:30 (reale)', '19243',
    (SELECT sum(presenze)::text FROM kpi.presenze_stimate WHERE edizione = 2025 AND origine = 'reale' AND giorno = '2025-12-20' AND ora = '13:30')
  UNION ALL SELECT 6, 'Entrati in un''ora 20/12/2025 (reale, picco)', '7544',
    (SELECT valore::text FROM kpi.picco_presenza WHERE origine = 'reale' AND ambito = 'giorno' AND giorno = '2025-12-20' AND misura = 'entrati_in_un_ora' AND codice_padiglione = 'TUTTI')
  UNION ALL SELECT 7, 'Visite P1-A12 (2025)', '1005', (SELECT sum(visite)::text FROM pulito.visite_per_ora WHERE codice_stand = 'P1-A12' AND edizione = 2025)
  UNION ALL SELECT 8, 'Visite P1-Z91 (2026, demo, senza scansioni di oggi)', '1102',
    (SELECT sum(visite)::text FROM pulito.visite_per_ora WHERE codice_stand = 'P1-Z91' AND edizione = 2026 AND data BETWEEN '2026-12-18' AND '2026-12-20')
  UNION ALL SELECT 9, 'Utenti demo attivi con password', '6',
    (SELECT count(*)::text FROM accesso.utente WHERE email LIKE 'demo.%@esempio.test' AND password_hash LIKE '{bcrypt}%')
  UNION ALL SELECT 10, 'Presenze stimate 20/12/2025 13:30 (simulatore; 0 prima del simulatore)', '19243 dopo il simulatore',
    (SELECT coalesce(sum(presenze), 0)::text FROM kpi.presenze_stimate WHERE edizione = 2025 AND origine = 'simulatore' AND giorno = '2025-12-20' AND ora = '13:30')
  UNION ALL SELECT 11, 'Letture e visite simulate nel database (0 dopo --azzera)', '0 prima e dopo la demo',
    (SELECT ((SELECT count(*) FROM pulito.ingresso WHERE origine = 'simulatore') + (SELECT count(*) FROM pulito.visita WHERE origine = 'simulatore'))::text)
  UNION ALL SELECT 12, 'Visite singole di oggi su P1-Z91 (0 dopo la pulizia)', '0 prima e dopo la demo',
    (SELECT count(*)::text FROM pulito.visita WHERE codice_stand = 'P1-Z91' AND giorno = (now() AT TIME ZONE 'Europe/Rome')::date)
)
SELECT controllo, atteso, ottenuto,
       CASE WHEN ottenuto = atteso THEN 'ok' WHEN ordine >= 10 THEN 'vedi atteso' ELSE 'DIVERSO' END AS esito
FROM c ORDER BY ordine;
COMMIT;
```

### `togli-visite-di-oggi.sql` (solo database locale)

```sql
-- ARCADE Milano - Piano B senza rete: toglie dal database LOCALE le visite fatte a mano oggi da scansione.html
-- (codice digitato o QR). Non tocca le visite simulate (le toglie --azzera del simulatore), né le visite orarie
-- (dati veri 2025 e dati demo 2026), né le altre fonti. Una transazione sola; si ferma se le righe sono più di 50.
-- Uso (Git Bash, cartella db/ del clone, dopo set -a; . ./.env; set +a):
--   docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < /percorso/togli-visite-di-oggi.sql
-- Solo per il database locale del piano B: MAI su Azure.
BEGIN;
CREATE TEMP TABLE da_togliere ON COMMIT DROP AS
  SELECT g.id_ricezione, g.codice_stand, g.codice_biglietto, g.ricevuto_il
  FROM grezzo.visite_api g
  WHERE g.origine IS DISTINCT FROM 'simulatore'
    AND (g.ricevuto_il AT TIME ZONE 'Europe/Rome')::date = (now() AT TIME ZONE 'Europe/Rome')::date;

SELECT codice_stand, codice_biglietto, to_char(ricevuto_il AT TIME ZONE 'Europe/Rome', 'HH24:MI:SS') AS ora
FROM da_togliere ORDER BY ricevuto_il;

DO $$ BEGIN
  IF (SELECT count(*) FROM da_togliere) > 50 THEN
    RAISE EXCEPTION 'Più di 50 visite di oggi: non tolgo niente, controlla a mano.';
  END IF;
END $$;

DELETE FROM quarantena.riga_quarantena q USING da_togliere d
  WHERE q.tabella_grezza = 'grezzo.visite_api' AND q.riga_grezza::text = d.id_ricezione::text;
DELETE FROM pulito.visita v USING da_togliere d WHERE v.id_ricezione = d.id_ricezione;
DELETE FROM grezzo.visite_api g USING da_togliere d WHERE g.id_ricezione = d.id_ricezione;
COMMIT;
```

## Risultati attesi

| Controllo | Valore |
|---|---|
| Presenze 2024 / 2025 | 45.670 / 54.619 |
| Visitatori unici 2024 / 2025 | 41.434 / 49.441 |
| Presenze stimate alle 13:30 del 20/12/2025 (reale) | 19.243 (P1 13.406, P2 3.893, P3 1.944) |
| Persone entrate in un'ora il 20/12/2025 (picco) | 7.544, dalle 10:00 |
| Visite P1-A12 (2025) | 1.005 (268, 412, 325) |
| Visite P1-Z91 (demo 2026) | 1.102 (1.103 dopo la visita a mano di oggi) |
| Utenti demo con password | 6, login `200` per tutti e sei |
| Dopo il simulatore, origine `simulatore` alle 13:30 | 19.243, uguale a `reale` |
| Dopo l'azzeramento | 0 letture e 0 visite simulate, 0 visite di oggi |

## Cosa non funziona senza rete

- **Power Apps** (l'app del commerciale e del direttore) è un servizio cloud. Le parti «Prima» si mostrano con le
  registrazioni dello schermo (livello 2 del copione): preventivo `P1-A07`, approvazione, firma, rinnovo 2027.
- **Flussi Power Automate:** niente allerta di soglia per email, niente email ai referenti.
- **Connettore personalizzato:** punta all'API di Azure. L'API locale accetta la chiave del connector, ma l'app non
  ci arriva.
- **Power BI** online. Power BI Desktop con il `.pbix` **non** è stato provato: il report è collegato al database
  di Azure, quindi senza rete mostra solo i dati già importati nel file e non si aggiorna. Se lo si vuole usare, va
  aperto e controllato il giorno prima, con la rete.
- **Scansione da telefono:**
  - senza rete il telefono non ha una rete in comune con il PC;
  - la fotocamera del browser funziona solo su `https` o su `localhost`, e sull'indirizzo `http` del PC il
    telefono la blocca.

  Senza rete si digita il codice a mano su `scansione.html` dal PC.
- **Servizi esterni:** l'API e il database di Azure, GitHub, npm, Docker Hub e Maven Central (tutto quello della
  fase 1).

**Funziona senza rete:**
- il database e l'API;
- le pagine accedi, cruscotto, portale, gestione e scansione con il codice a mano;
- il simulatore e i controlli SQL.

Le pagine non caricano niente da internet: nessun font, script o immagine esterna.

## Spegnimento e pulizia

- **Spegnere dopo una prova o la demo:** `docker compose stop` dalla cartella `db/` del clone (fase 2, passo 8). I
  dati restano.
- **Pulizia finale**, quando il piano B non serve più:

```bash
cd "$CLONE/db" && docker compose down -v           # toglie contenitori, rete e volume dei dati del piano B
docker volume rm arcade-pianob-m2                  # librerie Maven del piano B
cd / && rm -rf "$CLONE"                            # il clone, con db/.env e l'override
```

Poi:
- cancellare `piano-b.env` dalla chiavetta e dal PC della demo;
- togliere le immagini (`docker image rm eclipse-temurin:25-jdk postgres:18`) solo se nessun altro progetto le usa.

**Mai** `docker compose down -v` nella cartella `db/` del repository di sviluppo: toglierebbe `arcade-db` con i suoi
dati.

## Prova del 2/12/2026

### Come l'ho provata

- **Ambiente:** Windows 11 Pro, Docker Engine 29.6.1, Compose v5.3.0, Git 2.55, Node 24.21.0, npm 11.19.0.
- **Da zero:** un clone nuovo e il progetto Docker `arcade-pianob` (porte 5433 e 8090), con un database nuovo e un
  volume Maven nuovo, quindi le librerie Maven scaricate da zero.
- **Credenziali:** quelle di `piano-b.env`.
- **Sviluppo non toccato:** il database `arcade-db` (5432) è rimasto com'era.
- **Pulizia:** alla fine ho tolto tutto quello della prova (contenitori, volumi, rete e clone).

### Tempi

| Passo | Tempo |
|---|---|
| **Fase 1, totale** (16:44:27–16:47:32) | **3 min 05 s** |
| Clone / `npm ci` | 3 s / 3 s |
| Costruzione del jar, compreso il download Maven | 41 s |
| Database / migrazioni | 6 s / 7 s |
| Adattatori (biglietteria 7, tornelli 9, commerciale 1, visite 1, contatti < 1) | 18 s |
| Edizione 2027 e dati demo | 2 s |
| Primo avvio dell'API | 7 s |
| Download delle immagini Docker | **non misurato**: erano già sul PC della prova. Circa 1,3 GB; con una rete lenta contare 10–20 minuti in più |
| **Fase 2:** avvio di database e API | 13–20 s (l'API parte in circa 4 s) |
| Simulatore 09:30–14:00 a 5× (16:50:10–17:44:11) | 54 min 0 s |
| Azzeramento (visite a mano e `--azzera`) | 5 s |
| Spegnimento | 1 s |

### Esiti

| Controllo | Esito |
|---|---|
| Migrazioni V001–V021 applicate | ✅ |
| Adattatori: il commerciale dice «Tutto torna» (135 espositori, 130 stand, 198 contratti) | ✅ |
| Dati demo: 6 utenti, 2 espositori, 2 stand, 2 contratti, 54 conteggi | ✅ |
| Presenze 45.670 e 54.619; visitatori unici 41.434 e 49.441 | ✅ |
| 19.243 alle 13:30 e 7.544 in un'ora il 20/12/2025 (reale) | ✅ |
| P1-A12 1.005; P1-Z91 1.102 | ✅ |
| Login web dei sei utenti demo: `200` per tutti | ✅ |
| Connector: chiave giusta `200` (listino, stand), chiave sbagliata `401` | ✅ |
| `accedi.html` con `demo.staff` → cruscotto del 20/12/2025: 19.243 e banda rossa P1 95,8% · P2 92,7%, 7.544 | ✅ |
| `demo.espositore1` → portale di P1-Z91 con 1.102 visite | ✅ |
| `demo.amministrazione` → `gestione.html`, scheda Utenti | ✅ |
| Ingressi di oggi (`S-PROVA-1`, `S-PROVA-2`): `200`, 2 accettati | ✅ |
| Scansione con il codice `T25000001` digitato a mano su P1-Z91: «Visita registrata», P1-Z91 a 1.103 | ✅ |
| Simulatore: 19.970 letture accettate, 0 scartate; 9.198 visite registrate | ✅ |
| Simulato = reale: 19.243 alle 13:30, 7.544, curva 09:30–13:55 identica (0 punti diversi) | ✅ |
| Azzeramento: 0 simulati, 0 visite di oggi, numeri veri invariati | ✅ |

Il comando degli ingressi di oggi nella prova era un file `.mjs` a parte, con lo stesso codice. Nel documento è
scritto direttamente nel comando (sezione «Fase 2», passo 4). Ho verificato che legge le variabili e prepara gli
stessi due eventi, ma in questa forma non l'ho rilanciato contro l'API.

### Senza rete: cosa ho verificato e cosa no

Non ho staccato davvero la rete del PC: avrei interrotto la sessione di lavoro. L'ho simulata così:
- **API e database senza internet.** Li ho messi su una rete Docker `internal`, senza uscita verso internet. Ho
  verificato che dal contenitore dell'API e da quello del database internet non si raggiunge, né per nome né per
  indirizzo IP.
- **Il ponte verso Windows.** Un ponte TCP (`alpine/socat`) portava a Windows solo le due porte, su 18090 e 15433.
  Le porte diverse valevano solo per la prova.

Su Docker Desktop togliere il NAT alla rete non basta: i contenitori escono lo stesso. Con una rete `internal`,
invece, la porta pubblicata non arriva a Windows: per questo serviva il ponte.

Cosa ho verificato con questa rete:
- **L'API parte senza rete.** Gira con `java -jar` in circa 4 s, senza errori: non usa Maven e all'avvio non chiede
  la rete.
- **Anche `./mvnw spring-boot:run`** (il modo di `avvia.sh`) risolve tutto senza rete, con la cache Maven appena
  riempita. La procedura comunque non lo usa.
- **Tutto il resto funziona:** simulatore, ingressi, login, cruscotto, portale, gestione e scansione.
- **Il browser ha chiamato solo `localhost`:** 59 richieste controllate, nessuna verso internet.

Cosa non ho verificato:
- Docker Desktop che si avvia con il PC davvero scollegato (per esempio l'avviso di accesso all'account);
- Windows senza nessuna scheda di rete attiva.

Il 3/12 conviene fare la fase 2 sul PC della demo con il Wi-Fi spento davvero.

## Cosa resta aperto

1. **Il copione va corretto.** Nella sezione 3 di `docs/lavoro-svolto/M8/copione-demo.md` (Piano B, livello 1),
   l'indirizzo dell'ambiente locale va cambiato da `http://localhost:3000` a `http://localhost:8090`. Non l'ho
   modificato io: è il documento della task M8 - T10.
2. **Prova sul PC della demo** con la rete staccata davvero, il 3/12.
3. **Power BI Desktop senza rete:** il `.pbix` non è stato provato.
