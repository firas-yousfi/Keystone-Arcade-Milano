# Istruzioni per chi porta il PC della demo

Autore: Firas Yousfi, con l'assistente AI. Data: 2/12/2026. File interno: non va nel Word del cliente. Unisce le istruzioni della demo con il piano B senza rete di Vincenzo Angellotti (`piano-b-senza-rete.md`, provato da zero il 2/12): i comandi sono quelli del suo documento, e se cambia uno dei due va cambiato anche l'altro. Il Word si crea con `_fuori-repository/presentazione-sal/crea-word.mjs`.

Tutta la demo gira sul tuo PC (più due telefoni): i tre relatori, Andrea Comin, Albert e Babacar, si passano la tastiera. Lo speech è nell'altro Word.

**Due strade.** La **strada normale** usa internet e Azure: sezioni 1–5. Il **piano B** gira tutto sul PC, senza internet: sezioni 6 e 7, e l'allegato con i due file SQL. Al piano B si passa solo se internet manca davvero, anche con l'hotspot, o se Azure non risponde: decide Firas (sezione 5).

## 1. Il giorno prima (3/12): cosa preparare

- [ ] **Piano B preparato** sul PC della demo (fase 1, sezione 7): la fa Vincenzo, con una rete veloce e non in sede, perché le immagini di Docker pesano circa 1,3 GB
- [ ] **Prova del piano B con il Wi-Fi spento davvero**, sul PC della demo: tutta la sezione 6, dall'avvio di Docker al login dei tre utenti. Vincenzo la rete non l'ha staccata (l'ha simulata con una rete Docker senza uscita), quindi restano da verificare Docker Desktop che si avvia scollegato e Windows senza nessuna scheda di rete
- [ ] **Tre video dello schermo** registrati sul PC, e il PDF delle slide: copiali anche sul telefono. Servono se qualcosa non risponde. I nomi sono `01-prima-preventivo-approvazione.mp4`, `02-durante-cruscotto-scansione.mp4`, `03-dopo-portale-isolamento-bi.mp4`
- [ ] **Due profili del browser** (sezione 3) con le pagine nei preferiti: accedi a tutte dal PC della demo per provare che funzionano
- [ ] **Le password di Azure** degli utenti `demo.*`: le dà Alessio in privato. Nel gestore di password o su un foglio, mai in un file e mai in chat
- [ ] **Il file `piano-b.env`** di Vincenzo, che si passa in privato (chiavetta): ha solo le password del database locale, che su Azure non valgono. Sta fuori dal repository, non si mostra a schermo e si cancella dopo la demo
- [ ] **Power BI Desktop** con `arcade-direzione.pbix`, aggiornato una volta e salvato: il giorno della demo non si aggiorna. Senza rete mostra solo i dati già salvati e Vincenzo non l'ha provato così: aprilo anche con il Wi-Fi spento e guarda che si apra
- [ ] **PowerPoint** con `presentazione-sal.pptx`: guardala una volta (sono 7 slide), poi chiudila
- [ ] **Il PC**: notifiche spente (non disturbare), aggiornamenti sospesi, schermo a 1920 × 1080, zoom del browser al 100%, salvaschermo e blocco automatico spenti, batteria al 100%

## 2. La mattina del 4/12: come si avvia tutto, in ordine

| Cosa fai | Come sai che va bene |
|---|---|
| Accendi il PC e collegalo al proiettore, alla rete e al mouse (la firma del contratto si disegna con il mouse) | L'immagine è sullo schermo grande e internet funziona |
| **Prova della rete:** dai preferiti apri l'accesso, il cruscotto, il portale e l'app | Si aprono in pochi secondi. Se una no: sezione 5, hotspot. Se non si apre niente nemmeno con l'hotspot: piano B, sezione 6 |
| **Apri e accedi**, in quest'ordine: Profilo 1 (app, poi cruscotto), Profilo 2 o finestra privata (portale), Power BI Desktop, per ultimo PowerPoint. Utenti nella sezione 3 | Ogni scheda mostra la pagina giusta con l'utente giusto |
| Il simulatore parte dal PC di Vincenzo, 50 minuti prima dell'inizio: per te non c'è niente da fare | Circa 30 minuti dopo arriva il primo avviso sul telefono 2 |
| Nel cruscotto scegli il giorno **20/12/2025** e **«Simulati»** | Il picco del giorno è 19.243, alle 13:30 |
| Telefono 1: apri la pagina di scansione dello stand `P1-Z91` e consenti la fotocamera. Metti il QR del biglietto `T25000001` su un secondo schermo | La fotocamera si accende. **Non scansionare**: una scansione in più cambia le visite da 1.102 a 1.103 |
| Prova secca di un minuto, solo guardare: cruscotto con 19.243, portale con 1.102 visite, Power BI sul confronto 2024–2025 **senza premere «Aggiorna»** | Tutti i numeri sono quelli giusti |
| Silenzio alle notifiche. Metti la slide 1 in presentazione (F5) e lascia aperte le altre schede nell'ordine della demo | Nessuna notifica sullo schermo |
| Si parte | |

## 3. Le schede e i profili del browser

Staff ed espositore si collegano allo **stesso indirizzo**: nello stesso browser il secondo accesso cancella il primo. Il portale va in un profilo diverso, o in una finestra privata. Non cambiare profilo a metà demo. Vale anche per il piano B, dove tutto sta su `localhost`.

| # | Cosa | Dove | Utente |
|---|---|---|---|
| 1 | Slide | PowerPoint, in presentazione | |
| 2 | App del back-office (Planimetria) | Profilo 1 | L'account dell'organizzazione di chi la usa (Babacar): il 3/12 va provato che l'app si apra con il suo account. L'app lavora con il ruolo di prova `demo.commerciale` |
| 3 | Cruscotto: 20/12/2025 e «Simulati» | Profilo 1 | `demo.staff` |
| 4 | Portale dell'espositore | **Profilo 2 o finestra privata** | `demo.espositore1` |
| 5 | Power BI Desktop: confronto 2024–2025, già aggiornato | Programma | |
| Telefono 1 | Scansione dello stand `P1-Z91` | Browser del telefono | |
| Telefono 2 | La casella con i 3 avvisi dell'allerta | | |
| Telefono di Andrea Comin | Approvazioni: approva lo sconto | | l'utente dell'organizzazione di Andrea Comin |

## 4. Durante la presentazione: cosa fai e cosa apri

Il PC lo guida chi parla: ci si scambia il posto fra una parte e l'altra. Per passare dalle slide alle schede usa Alt + Tab, senza chiudere la presentazione. Le parti sono quelle dello speech; la presentazione dura circa 12–13 minuti. Con il piano B le parti cambiano: vedi la sezione 6.

| Parte e chi parla | Cosa apri | Cosa fai tu |
|---|---|---|
| **Slide 1–5**: Andrea Comin, Albert, Babacar, di nuovo Andrea Comin | PowerPoint, in presentazione | Niente: le slide avanzano con la tastiera. Alla slide 5 tieni pronta la scheda 2 |
| **Demo «Prima»**: Babacar | **Scheda 2**: l'app, Planimetria; poi la scheda Anomalie, dentro l'app | Il mouse serve per la firma. Andrea Comin approva dal suo telefono: la richiesta la manda Babacar **una volta sola** |
| **Demo «Durante»**: Andrea Comin | **Scheda 3**: il cruscotto, 20/12/2025 e «Simulati»; **telefono 2** con i 3 avvisi; **telefono 1** sulla scansione di `P1-Z91` | Un solo passaggio: la scansione del QR di `T25000001`. Il picco è 19.243 alle 13:30 |
| **Demo «Dopo»**: Albert | **Scheda 4**: il portale, `demo.espositore1`, con 1.103 visite; **scheda 5**: Power BI sul confronto 2024–2025, poi la pagina dei rinnovi | Nel portale si aggiunge `?codice_stand=P1-Z92` all'indirizzo. In Power BI **non premere «Aggiorna»**. Alla fine Albert dice «Torniamo alle slide» |
| **Slide 6 e 7, saluto e domande**: Andrea Comin, Albert, Andrea Comin | **Scheda 1**: PowerPoint, di nuovo in presentazione | Niente. Le schede restano aperte per le domande |

- **Regola dei 30 secondi.** Se un passo non risponde in 30 secondi, chi parla dice «passiamo alla registrazione» e tu avvii il video della parte; poi si riprende dalla parte dopo. Decide Firas.
- Se compare una richiesta di accesso o una finestra che non conosci, non rispondere a caso: passa al video.
- Non premere «Aggiorna» in Power BI e non chiudere le slide.

## 5. Se qualcosa non va

| Cosa | Cosa fai |
|---|---|
| Una pagina non si apre | Attiva l'hotspot del telefono, collega il PC e ricarica le pagine. Per le pagine web basta: non serve aprire altro |
| Nemmeno con l'hotspot si apre niente, o Azure non risponde | **Piano B**, sezione 6. Decide Firas. Si accende in 13–20 secondi, ma prima bisogna avviare Docker Desktop |
| L'app Power Apps non risponde | Video della parte «Prima» |
| «Visita non registrata: il biglietto non è entrato oggi» | Dillo a Vincenzo: manda di nuovo il passaggio di oggi per `T25000001` |
| La richiesta di approvazione non arriva | Controlla con Andrea Asselle l'utente scritto in Gestione; intanto video |
| Il cruscotto è vuoto | È sul giorno di oggi: scegli 20/12/2025 e «Simulati» |
| Gli avvisi non arrivano | Controlla la cartella Spam; altrimenti mostra le immagini della prova |
| Login rifiutato più volte | Dopo 5 password sbagliate l'email aspetta 15 minuti: usa un altro utente |
| Il PC non parte | Apri il PDF delle slide e i video dal telefono |

L'hotspot supera un blocco della rete della sede, ma il suo indirizzo non è fra quelli che il database di Azure accetta: serve solo se qualcuno deve lanciare il simulatore o aggiornare Power BI da questo PC. In quel caso l'indirizzo lo apre chi ha accesso ad Azure, **solo con il sì di Firas**.

## 6. Piano B senza rete: il giorno della demo

Database, API e pagine girano sul PC, in Docker. Si apre tutto su `http://localhost:8090`, solo da questo PC. Si accende in 13–20 secondi, dopo che il piano B è stato preparato il giorno prima (sezione 7).

**Cosa funziona senza rete:** il database e l'API; le pagine accedi, cruscotto, portale, gestione e scansione con il codice scritto a mano; il simulatore e i controlli SQL. Le pagine non caricano niente da internet.

**Cosa non funziona:**
- **Power Apps** (l'app del commerciale e del direttore): è un servizio cloud. La parte «Prima» si mostra con il video 1: preventivo `P1-A07`, approvazione, firma, rinnovo 2027.
- **I flussi di Power Automate**: niente avviso di soglia per email, niente email ai referenti.
- **Il connettore personalizzato**: punta all'API di Azure, e l'app non arriva a quella locale.
- **Power BI online.** Power BI Desktop con il `.pbix` mostra solo i dati già salvati e non si aggiorna.
- **La scansione dal telefono**: senza rete il telefono non ha una rete in comune con il PC, e la fotocamera del browser funziona solo su `https` o su `localhost` dello stesso PC. Il codice si scrive a mano dal PC.

### La mattina, in ordine

| Cosa fai | Come sai che va bene |
|---|---|
| Accendi il PC e collegalo al proiettore. Avvia Docker Desktop e aspetta «Engine running». Senza rete può non riuscire ad accedere all'account: non serve, chiudi l'avviso | Docker Desktop è acceso |
| Avvia database e API con i comandi qui sotto (13–20 secondi) | `arcade-pianob-db` e `arcade-pianob-api` dicono `Healthy`. Nei controlli le righe 1–9 dicono `ok` e le righe 10–12 sono a 0 |
| Apri `http://localhost:8090/accedi.html` e accedi: Profilo 1 con `demo.staff`, Profilo 2 o finestra privata con `demo.espositore1`. La password è `ARCADE_PASSWORD_UTENTE` di `piano-b.env`: aprilo con il Blocco note, non a schermo condiviso | Dopo il login ogni utente arriva da solo sulla sua pagina |
| Fai partire il simulatore, 50 minuti prima dell'inizio, in una finestra di Git Bash a parte che resta aperta (comando sotto). Dura circa 54 minuti | All'avvio stampa «verso http://localhost:8090: circa 54 min 0 s» e «da mandare: 19970 letture, 9198 visite» |
| Manda i due passaggi di oggi, circa 25 minuti prima dell'inizio (comando sotto) | `HTTP 200` e `"accettate":2` |
| Nel cruscotto apri l'indirizzo del 20/12/2025 simulato | Alle 13:30 ci sono 19.243 presenti |
| Prova secca di un minuto, solo guardare: cruscotto, portale con 1.102 visite, Power BI. **Non registrare nessuna visita** | I numeri sono quelli giusti |
| Silenzio alle notifiche. Slide 1 in presentazione (F5) | |
| Si parte | |

**Avvio di database e API**, da Git Bash:

```bash
CLONE=/c/arcade-pianob ; KIT=/c/arcade-demo
cd "$CLONE/db" && set -a && . ./.env && set +a && docker compose up -d --wait
docker compose exec -T db psql -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < "$KIT/controlli-piano-b.sql"
```

**Simulatore** 09:30–14:00 a 5×. Va avviato 50 minuti prima dell'inizio della demo, come da copione. Per fermarlo: Ctrl+C. Quello che è già partito resta nel database. L'indirizzo dell'API e la chiave dei varchi li legge da `db/.env`: non serve esportare niente.

```bash
cd "$CLONE/caricamento"
npm run simulatore -- --giorno=2025-12-20 --velocita=5 --da=09:30 --a=14:00
```

Durante stampa una riga ogni 10 minuti della fiera, sempre con «scartate 0».

**Ingressi di oggi.** I due passaggi di oggi di `T25000001` e `T25000002` servono perché la visita digitata a mano conti: senza, la pagina risponde «il biglietto non è entrato oggi». Gli `id_evento` cominciano con `S-`, quindi `--azzera` li toglie con il resto della simulazione.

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

Risposta attesa: `HTTP 200 {"ricevute":2,"accettate":2,"gia_viste":0,"scartate":[]}`. Questo comando, scritto così, Vincenzo non l'ha rilanciato contro l'API: nella sua prova era un file a parte con lo stesso codice. Provalo il 3/12.

### Gli indirizzi

| Pagina | Indirizzo |
|---|---|
| Accesso | `http://localhost:8090/accedi.html` |
| Cruscotto staff, giornata simulata | `http://localhost:8090/cruscotto.html?giorno=2025-12-20&origine=simulatore` |
| Cruscotto staff, dati veri dello stesso giorno | `http://localhost:8090/cruscotto.html?giorno=2025-12-20&origine=reale` |
| Portale espositore | `http://localhost:8090/portale.html` (dopo il login di `demo.espositore1`) |
| Gestione | `http://localhost:8090/gestione.html` (dopo il login di `demo.amministrazione`) |
| Scansione dello stand | `http://localhost:8090/scansione.html?stand=P1-Z91` (senza login) |

Senza `?giorno=…` il cruscotto apre la giornata di oggi con i dati reali e mostra «Nessun dato per il giorno richiesto». Per cambiare utente si usa «Esci». Se il simulatore non ha fatto in tempo a partire, l'indirizzo con `origine=reale` mostra gli stessi numeri del 20/12/2025 (19.243 alle 13:30), senza la giornata che sale.

### Cosa cambia nelle tre parti

| Parte | Cosa fai con il piano B |
|---|---|
| **Prima** (Babacar) | Power Apps non c'è: parla sopra il **video 1**. Andrea Comin non ha niente da approvare |
| **Durante** (Andrea Comin) | Il cruscotto è quello simulato: 19.243 presenti alle 13:30 (P1 13.406, P2 3.893, P3 1.944), banda rossa «Soglia del 90% superata: P1 al 95,8% · P2 al 92,7%», 7.544 persone entrate dalle 10:00. Gli avvisi per email non arrivano: si mostrano le immagini della prova. La scansione si fa **dal PC**: apri `scansione.html?stand=P1-Z91`, scrivi `T25000001` in «Oppure digita il codice del biglietto» e premi «Registra la visita». Esce il riquadro verde «Visita registrata», con l'ora del server. Il telefono 1 non serve |
| **Dopo** (Albert) | Il portale di `demo.espositore1` mostra lo stand `P1-Z91` con 1.103 visite dopo la visita a mano. Il controllo con `?codice_stand=P1-Z92` dovrebbe rispondere come su Azure, perché l'API è la stessa, ma con il piano B non è stato provato. Power BI Desktop solo con i dati già salvati: se non si apre, **video 3** |

I login e cosa si vede:

| Utente | Pagina | Cosa si vede |
|---|---|---|
| `demo.staff` | Cruscotto | L'indirizzo del 20/12/2025: i numeri della riga «Durante» qui sopra |
| `demo.espositore1` | Portale | Stand `P1-Z91`: 1.102 visite in 3 giorni (1.103 dopo la visita a mano) |
| `demo.amministrazione` | Gestione | Listino, utenti, contratti, indirizzi, date |

Gli altri utenti demo sono `demo.espositore2`, `demo.approvatore` e `demo.commerciale`. Tutti e sei hanno la stessa password, `ARCADE_PASSWORD_UTENTE`.

## 7. Piano B: come si prepara (fase 1, il 3/12, con la rete)

La fa Vincenzo, sul PC della demo. Dura circa 3 minuti, più il download delle immagini di Docker (circa 1,3 GB: con una rete lenta, 10–20 minuti in più). Tutti i comandi sono per **Git Bash**, non per PowerShell. Nei percorsi niente spazi.

### Cosa serve

| Cosa | Versione con cui è stato provato |
|---|---|
| Sistema | Windows 11 Pro |
| Docker Desktop, motore Linux (WSL 2) | Docker Engine 29.6.1, Compose v5.3.0 (basta Compose v2 o successivo) |
| Git per Windows, con Git Bash | 2.55 |
| Node.js e npm | 24.21.0 e 11.19.0 (minimo Node 20.12) |
| Browser | Chrome o Edge |
| Immagini Docker | `postgres:18` (676 MB) e `eclipse-temurin:25-jdk` (616 MB, Java 25) |

- **Repository:** accesso in lettura al repository GitHub con il proprio account (solo per questa fase).
- **Disco:** circa 2,5 GB liberi.
- **Porte:** 5433 e 8090 libere su `127.0.0.1`. Sono diverse da quelle dello sviluppo (5432 e 8080): il piano B convive con un `arcade-db` già presente e non lo tocca.
- Java e Maven non si installano: girano nel contenitore, con il Maven Wrapper del progetto.

Prima di cominciare:

```bash
docker --version ; docker compose version ; git --version ; node --version ; npm --version
docker ps -a --format "{{.Names}}" | grep arcade-pianob    # deve essere vuoto: niente piano B già presente
```

### Le credenziali

Valgono **solo** per il database locale: non sono quelle di Azure né quelle dello sviluppo. Stanno nel file `piano-b.env`, che si passa in privato e non va nel repository, in chat o per email. Le variabili sono: `DB_NOME`, `DB_AMMINISTRATORE`, `DB_PASSWORD_AMMINISTRATORE`, `DB_PASSWORD_ANALISI`, `DB_PASSWORD_API`, `DB_PORTA` (5433), `ARCADE_PASSWORD_UTENTE` (la password dei sei utenti demo), `ARCADE_CHIAVE_API`, `ARCADE_CHIAVE_VARCHI`, `ARCADE_API_PORTA` (8090), `ARCADE_API_URL` e `ARCADE_COOKIE_SICURO`. Quest'ultima deve essere `false`: in locale si va su `http`, e con `true` il login dalle pagine non funziona.

### I passi

```bash
KIT=/c/arcade-demo          # dove è stato copiato piano-b.env
CLONE=/c/arcade-pianob      # dove va il clone del piano B (cartella che non esiste ancora)
```

**1. Clone di `main` e librerie.**

```bash
git clone https://github.com/firas-yousfi/Keystone-Arcade-Milano.git "$CLONE"
cd "$CLONE" && git log --oneline -1          # annotare il commit
ls db/migrazioni | tail -1                   # l'ultima migrazione di main (il 2/12: V021__gestione.sql)
cd "$CLONE/caricamento" && npm ci            # librerie solo dentro caricamento/
```

**2. Credenziali e progetto Docker separato.** I due file restano solo nel clone: `db/.env` è già ignorato da Git, e l'override non si aggiunge.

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

Il progetto si chiama `arcade-pianob`: i contenitori sono `arcade-pianob-db` e `arcade-pianob-api`, il volume dei dati è `arcade-pianob_arcade-dati`. **Non si usano** `api/arcade/avvia.sh` e `crea-utente.sh`: hanno scritti dentro `arcade-db`, la porta 8080 e il volume `arcade-m2` dello sviluppo.

**3. Immagini Docker.**

```bash
docker pull postgres:18
docker pull eclipse-temurin:25-jdk
```

**4. L'API costruita una volta per tutte.** Si costruisce un jar che poi parte con `java -jar`, senza Maven e senza rete. I test dell'API non si lanciano qui.

```bash
cd "$CLONE"
MSYS_NO_PATHCONV=1 docker run --rm -v "$(pwd -W):/lavoro" -v arcade-pianob-m2:/root/.m2 \
  -w /lavoro/api/arcade eclipse-temurin:25-jdk ./mvnw -B -ntp -DskipTests package
ls -la api/arcade/target/arcade-0.0.1-SNAPSHOT.jar     # circa 28 MB, con dentro le pagine e le regole dei tornelli
```

**5. Database con le migrazioni fino all'ultima di `main`.**

```bash
cd "$CLONE/db" && docker compose up -d --wait db && bash applica.sh     # finisce con «Fatto.»
```

**6. Dati 2024-25, edizione 2027 e dati demo.** L'ordine è obbligato. Se un passo si ferma, quelli dopo non partono: si rilancia dal passo fermo (ogni adattatore si può rilanciare senza creare doppioni). L'ultima riga di `npm run demo` elenca i sei utenti nuovi.

```bash
cd "$CLONE/caricamento" && set -a && . ../db/.env && set +a
npm run biglietteria && npm run tornelli && npm run commerciale && npm run visite && npm run contatti \
  && node edizione-2027/carica.mjs && npm run demo
```

**7. Controlli sulle viste.** Prima salva i due file SQL dell'allegato nella cartella `KIT`, accanto a `piano-b.env`. Le righe 1–9 devono dire `ok`; prima della demo le righe 10–12 sono a 0.

```bash
cd "$CLONE/db" && set -a && . ./.env && set +a
docker compose exec -T db psql -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < "$KIT/controlli-piano-b.sql"
```

**8. Prova di avvio dell'API, poi si spegne.** Prima dello `stop`, apri `http://localhost:8090/accedi.html` ed entra con `demo.staff`: deve aprirsi il cruscotto.

```bash
cd "$CLONE/db" && docker compose up -d --wait
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8090/accedi.html      # 200
docker compose stop
```

Da qui in poi il PC non ha più bisogno di internet. Prima della demo **non cancellare** il volume `arcade-pianob-m2`: serve solo a ricostruire il jar, ma è la rete di sicurezza se la cartella `target/` si cancella per sbaglio.

## 8. Dopo la demo

**Strada normale (Azure):**
- Esci da tutte le sessioni e chiudi le schede.
- Avvisa **Andrea Asselle** (toglie i contratti e i preventivi di prova e spegne l'allerta) e **Vincenzo** (azzera il simulatore e toglie la visita registrata con il telefono e i due passaggi `S-PROVA`).
- Firas fa togliere l'eventuale regola del firewall dell'hotspot.

**Piano B:** l'azzeramento dura circa 5 secondi e vale **solo per il database locale: mai su Azure**. Il primo comando toglie le visite fatte a mano oggi (usa `togli-visite-di-oggi.sql`, secondo blocco dell'allegato); il simulatore con `--senza-salvare` dice cosa toglierebbe, poi con `--azzera` lo toglie.

```bash
cd "$CLONE/db" && set -a && . ./.env && set +a
docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < "$KIT/togli-visite-di-oggi.sql"
cd "$CLONE/caricamento"
npm run simulatore -- --azzera --senza-salvare     # dice cosa toglierebbe
npm run simulatore -- --azzera                     # toglie letture e visite simulate, S-PROVA-1 e S-PROVA-2
cd "$CLONE/db" && docker compose exec -T db psql -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < "$KIT/controlli-piano-b.sql"
```

Dopo l'azzeramento le righe 1–9 dicono `ok` e le righe 10–12 sono a 0. Poi si spegne, e i dati restano per la prossima volta:

```bash
cd "$CLONE/db" && docker compose stop
```

Chiudi anche la finestra del simulatore (Ctrl+C, se gira ancora) e Docker Desktop.

**Pulizia finale del piano B**, quando non serve più:

```bash
cd "$CLONE/db" && docker compose down -v           # toglie contenitori, rete e volume dei dati del piano B
docker volume rm arcade-pianob-m2                  # librerie Maven del piano B
cd / && rm -rf "$CLONE"                            # il clone, con db/.env e l'override
```

Poi cancella `piano-b.env` dalla chiavetta e dal PC della demo, e togli le immagini (`docker image rm eclipse-temurin:25-jdk postgres:18`) solo se nessun altro progetto le usa. **Mai** `docker compose down -v` nella cartella `db/` del repository di sviluppo: toglierebbe `arcade-db` con i suoi dati.

## Cosa non fare

- Non premere «Aggiorna» in Power BI davanti al pubblico.
- Non fare scansioni di prova.
- Non lanciare `npm run demo -- --togli` su Azure e non ripristinare il database: toglierebbe gli utenti di prova che servono ai flussi.
- Non scrivere le password di Azure sul PC, nei preferiti o in un file. Il `piano-b.env` ha solo quelle del database locale, e non si mostra a schermo.
- Non lanciare contro Azure i comandi del piano B: `togli-visite-di-oggi.sql` e `simulatore --azzera` della sezione 8 sono solo per il database locale.
- Non cambiare profilo del browser a metà demo.

## Allegato · I due file SQL e i risultati attesi

Si salvano fuori dal repository, accanto a `piano-b.env` (per esempio nella cartella `KIT`), e si lanciano con i comandi delle sezioni 6, 7 e 8.

**`controlli-piano-b.sql`** (sola lettura):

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

**`togli-visite-di-oggi.sql`** (solo database locale):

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

**Risultati attesi** sul database del piano B:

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
