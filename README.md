# ARCADE Milano

ARCADE Milano è una piattaforma realizzata dal team Keystone per supportare la gestione commerciale degli stand e il monitoraggio dei visitatori di un evento organizzato da Factory Studios, che è il cliente.

Il sistema copre tre momenti:

1. **Prima dell'evento:** gestione di espositori, listino, stand, preventivi, contratti, approvazioni e pagamenti.
2. **Durante l'evento:** gestione di biglietti, ingressi, passaggi ai varchi e visite agli stand.
3. **Dopo l'evento:** consultazione dei risultati, confronto tra edizioni e gestione dei rinnovi.

Il progetto è stato sviluppato come prototipo dimostrativo. Le condizioni di licenza, hosting e gestione necessarie per un eventuale utilizzo continuativo devono essere definite dal cliente.

## Architettura

L'architettura separa l'interfaccia, la logica applicativa e la conservazione dei dati.

- **Interfacce:** applicazione Power Apps, pagine web e strumenti di consultazione.
- **API:** applicazione Spring Boot che centralizza le operazioni e l'accesso ai dati.
- **Database:** PostgreSQL, che conserva i dati e mette a disposizione le viste utilizzate per le verifiche e le analisi.
- **Adattatori e simulatori:** strumenti per caricare dati e simulare eventi.
- **Report:** Power BI per la consultazione e il confronto degli indicatori.

```mermaid
flowchart TD
    subgraph Prima["PRIMA - Vendita degli stand"]
        A["Commerciale"] --> B["Power Apps - Back-office"]
        B --> C["Connettore personalizzato"]
        C --> D["API Spring Boot"]
        D --> DB[("PostgreSQL")]
    end

    subgraph Durante["DURANTE - Ingressi e visite"]
        E["Biglietteria e adattatori"] --> D
        F["Varchi e simulatore"] --> D
        D --> G["Pagine web e cruscotto"]
    end

    subgraph Stand["STAND - Gestione operativa"]
        H["Planimetria e listino"] --> B
        D --> I["Gestione e portale web"]
    end

    subgraph Dopo["DOPO - Analisi e rinnovi"]
        DB --> J["Viste SQL e indicatori"]
        J --> K["Power BI"]
        DB --> B
    end
```

### Percorsi dei dati

I dati acquisiti dal sistema attraversano un processo di elaborazione e controllo prima di essere utilizzati dalle funzionalità applicative e dagli indicatori.

1. **Dati grezzi:** le informazioni provenienti dalle diverse fonti vengono acquisite e conservate nello schema `grezzo`, mantenendo il riferimento alla fonte di origine.
2. **Regole di validazione:** gli adattatori e le procedure di caricamento applicano controlli di formato, coerenza e qualità sui dati ricevuti.
3. **Dati puliti:** i record che superano i controlli vengono registrati nello schema `pulito`, utilizzato dall'API, dalle interfacce e dalle viste SQL.
4. **Quarantena:** i record che non superano le verifiche vengono isolati nello schema `quarantena`, conservando le informazioni necessarie per identificarne la provenienza e la causa dello scarto.

I contatori di qualità consentono di monitorare i risultati delle elaborazioni e di individuare eventuali anomalie. La separazione tra dati grezzi, dati puliti e quarantena permette di evitare che record non validi vengano utilizzati nelle funzionalità applicative e negli indicatori.

I percorsi applicativi principali sono:

- **Prima:** il personale commerciale gestisce le operazioni tramite Power Apps; le richieste passano dal connettore personalizzato all'API e vengono registrate nel database.
- **Durante:** i dati di biglietteria, ingressi e visite vengono acquisiti tramite gli adattatori e l'API; le interfacce web permettono di consultare le informazioni operative.
- **Stand:** listino e planimetria supportano la gestione commerciale e operativa degli stand attraverso l'applicazione e le pagine web.
- **Dopo:** le viste SQL del database alimentano gli indicatori e il report Power BI; l'applicazione supporta anche la gestione dei rinnovi.

## Ruoli e responsabilità

Il lavoro è suddiviso tra il gruppo BAD, responsabile degli aspetti applicativi e gestionali, e il gruppo BID, responsabile dei dati, del database e dei servizi API. I ruoli indicano le responsabilità previste e non costituiscono un'assegnazione nominale ai singoli componenti.

| Gruppo | Ruolo | Responsabilità |
|---|---|---|
| BAD | BAD 1 – Power Apps | Gestione del listino, planimetria, preventivi, contratti, pagamenti, rinnovi e anomalie. |
| BAD | BAD 2 – Integrazione | Ambiente Power Platform, integrazione con le API e gestione del connettore personalizzato. |
| BAD | BAD 3 – Power BI | Report gestionali, indicatori, verifiche dei dati commerciali e analisi delle edizioni. |
| BAD | BAD 4 – Power Automate | Flussi per approvazioni, scadenze, solleciti, rinnovi e avvisi. |
| BID | BID 1 – Data engineer | Adattatori, acquisizione dei dati, regole di qualità, quarantena e report delle anomalie. |
| BID | BID 2 – Database e KPI | Schema PostgreSQL, viste SQL, catalogo degli indicatori e tutela dei dati. |
| BID | BID 3 – API e web | API REST, autenticazione, specifica OpenAPI, dashboard e portale web. |

La collaborazione tra i gruppi riguarda in particolare il modello dei dati, la definizione degli indicatori, il contratto API, la qualità dei dati e le verifiche finali.

## Tecnologie utilizzate

| Componente | Tecnologia |
|---|---|
| Database | PostgreSQL 18 |
| API | Java 25, Spring Boot 4.1.2 |
| Accesso ai dati | JdbcClient |
| Build API | Maven Wrapper |
| Applicazione gestionale | Microsoft Power Apps |
| Integrazione | Connettore personalizzato e flussi Power Automate |
| Report | Power BI |
| Adattatori e simulatore | Node.js |

## Avvio dell'ambiente di sviluppo

Le procedure seguenti sono destinate allo sviluppo e alle prove. Non devono essere considerate istruzioni per la messa in produzione.

### Cosa serve e come si scarica

- Git. Su Windows tutti i comandi di questa pagina si danno da **Git Bash**, che si installa con Git.
- Docker Desktop, avviato.
- Node.js 20.12 o successivo.
- Solo per le app e per il report: un ambiente Power Platform e Power BI Desktop.

Il repository è privato: serve un account GitHub che vi abbia accesso.

```bash
git clone https://github.com/firas-yousfi/Keystone-Arcade-Milano.git
cd Keystone-Arcade-Milano
```

I passi da 1 a 6 si fanno in ordine.

### 1. Database

Requisiti: PostgreSQL tramite Docker e ambiente Bash.

Dalla cartella `db/`:

```bash
cp .env.example .env
```

Configurare le credenziali locali nel file `.env`, senza condividerlo o inserirlo nel repository.

Avviare il database:

```bash
docker compose up -d --wait
```

Applicare le migrazioni:

```bash
bash applica.sh
```

Il comando `bash da-zero.sh` ricrea il database da zero e può cancellare i dati: usarlo esclusivamente in un ambiente di sviluppo quando è previsto.

Istruzioni: `db/LEGGIMI.md`.

### 2. API

Requisiti: Docker Desktop avviato, ambiente Bash e file `db/.env` configurato. Java 25 Temurin viene eseguito nel container Docker: non serve installarlo sul computer.

Dalla cartella `api/arcade/`:

```bash
bash avvia.sh
```

L'applicazione utilizza il database e rende disponibili le operazioni tramite API e pagine web. In ambiente locale l'indirizzo base è:

```text
http://localhost:8080
```

La prima volta scarica Java e le librerie, quindi ci mette di più. All'avvio scrive due chiavi: quella dei varchi serve al simulatore (passo 6). Lasciare aperto questo terminale e continuare in un secondo.

Per interrompere l'applicazione usare `Ctrl+C`. Se il browser non mantiene l'accesso su `http://localhost`, avviare con `ARCADE_COOKIE_SICURO=false bash avvia.sh`.

I test dell'API si lanciano dalla stessa cartella con `bash prova.sh`: usano un database di prova a parte.

Le chiavi e le credenziali devono essere configurate nell'ambiente e non inserite nei file del repository.

Istruzioni: `api/arcade/LEGGIMI.md`.

### 3. Caricamento dei dati

Il database appena creato è vuoto. Dalla cartella `caricamento/`, in quest'ordine, perché ogni caricamento usa quello che hanno scritto i precedenti:

```bash
npm ci
npm run biglietteria
npm run tornelli
npm run commerciale
npm run visite
npm run contatti
node edizione-2027/carica.mjs
```

I file di partenza sono quelli di `dati/originali/`, che non vengono modificati. Ogni adattatore ha il suo `LEGGIMI.md`.

### 4. Utenti e dati dimostrativi

Il primo amministratore si crea dalla cartella `api/arcade/`:

```bash
bash crea-utente.sh admin@esempio.test "Amministratore" amministratore
```

Il comando scrive una password temporanea, visibile solo in quel momento: si entra da `http://localhost:8080/accedi.html` e se ne sceglie una propria. Gli altri utenti si aggiungono dalla pagina Gestione.

Per creare i dati inventati delle dimostrazioni, con i loro utenti, dalla cartella `caricamento/`:

```bash
npm run demo
```

Per controllare i dati senza modificarli:

```bash
npm run demo -- --stato
```

Per rimuovere i dati di prova:

```bash
npm run demo -- --togli
```

Lo script richiede un database di sviluppo con le migrazioni previste. La password dimostrativa può essere impostata tramite `ARCADE_PASSWORD_UTENTE`; se manca, viene generata automaticamente e mostrata una sola volta. Non utilizzare password reali.

Istruzioni: `caricamento/demo/LEGGIMI.md`.

### 5. Pagine web

Le pagine web sono distribuite con l'API e vengono servite dall'applicazione.

Tra gli indirizzi disponibili nell'ambiente locale:

| Pagina | Percorso |
|---|---|
| Affollamento dei padiglioni, pubblica | `/` |
| Accesso | `/accedi.html` |
| Gestione | `/gestione.html` |
| Portale espositore | `/portale.html` |
| Cruscotto | `/cruscotto.html` |
| Scansione stand | `/scansione.html?stand=P1-A12` |

Per utilizzarle, avviare prima l'API.

### 6. Simulatore

Simula ingressi e visite di una giornata. Con API accesa e dati caricati, dalla cartella `caricamento/`, mettendo al posto del segnaposto la chiave dei varchi scritta da `avvia.sh`:

```bash
export ARCADE_CHIAVE_VARCHI=chiave-dei-varchi
npm run simulatore -- --giorno=2025-12-20 --velocita=5 --da=13:00 --a=13:30
```

`--velocita` può essere 1, 2 o 5: a 5 i trenta minuti dell'esempio durano sei minuti. Non avviare simulazioni su ambienti utilizzati per l'evento senza autorizzazione.

Istruzioni: `caricamento/simulatore/LEGGIMI.md`.

Configurazione dell'ambiente:

| Variabile | Funzione |
|---|---|
| `ARCADE_API_URL` | Indirizzo dell'API; se assente viene utilizzato `http://localhost:8080`. |
| `ARCADE_CHIAVE_VARCHI` | Chiave richiesta per inviare gli ingressi all'API. |
| `DB_HOST` | Indirizzo del server PostgreSQL. |
| `DB_NOME` | Nome del database. |
| `DB_AMMINISTRATORE` | Utente amministratore del database. |
| `DB_PASSWORD_AMMINISTRATORE` | Password dell'amministratore del database. |
| `DB_SSL` | Abilita la connessione SSL; su Azure impostare `true`. |

Le chiavi e le password devono essere configurate nell'ambiente e non inserite nei file del repository.

### 7. Power Apps e flussi

L'applicazione gestionale e i flussi fanno parte della soluzione Power Platform presente in `power-platform/ARCADE/`.

La cartella contiene, tra gli altri elementi:

- `CanvasApps/` e `CanvasApps-sorgenti/`: applicazione e relativi sorgenti;
- `Connectors/`: connettori;
- `Workflows/`: flussi;
- `Entities/`, `Controls/` e `environmentvariabledefinitions/`: componenti della soluzione.

Questi elementi non si avviano con un comando locale: vengono gestiti nell'ambiente Power Platform in cui la soluzione è importata e configurata.

Il connettore personalizzato è documentato in `power-platform/connettore/`.

I passi per importare la soluzione in un ambiente nuovo e rifare le connessioni sono in `docs/lavoro-svolto/M9/trasloco.md`, sezione 4.5: non sono mai stati eseguiti in un ambiente pulito.

### 8. Report Power BI

Il report è disponibile in:

```text
power-bi/arcade-direzione.pbix
```

Per consultarlo o aggiornarlo:

1. Aprire il file con Power BI Desktop.
2. Configurare le connessioni e le credenziali richieste dall'ambiente.
3. Eseguire l'aggiornamento dei dati.
4. Verificare gli indicatori e le pagine del report.

Il report è collegato al database di Azure (`docs/lavoro-svolto/M6/collegamento-power-bi.md`). Per usarlo sul database locale si cambia l'origine dati in Power BI Desktop: server `localhost`, database `arcade`, utente `ruolo_analisi` e password `DB_PASSWORD_ANALISI` di `db/.env` (passaggio non provato).

L'aggiornamento dipende dalla disponibilità del database e delle relative credenziali. Il file PBIX nel repository non garantisce da solo la disponibilità di un report pubblicato o condiviso.

## Verifica dei dati

La verifica dei risultati confronta le informazioni mostrate dalle interfacce con quelle restituite dalle viste SQL del database, utilizzando la stessa edizione, lo stesso perimetro e le stesse definizioni.

Per eseguire la riconciliazione, dalla cartella `db/`, con Docker avviato e il file `.env` configurato, usare Bash:

```bash
set -a; . ./.env; set +a
docker compose exec -T db psql -v ON_ERROR_STOP=1 -U "$DB_AMMINISTRATORE" -d "$DB_NOME" -f - < prove/riconciliazione.sql
```

Eseguire il controllo quando il database non contiene contratti di prova.

Per i risultati e i controlli effettuati si rimanda a:

- `docs/lavoro-svolto/M8/riconciliazione-numeri.md`
- `db/LEGGIMI.md`
- `db/prove/riconciliazione.sql`

Un valore visualizzato in un report non deve essere considerato automaticamente corretto: occorre verificare la definizione dell'indicatore e la corrispondente fonte dati.

## Scelte architetturali

Le decisioni progettuali sono documentate nella cartella `docs/decisioni/`.

Le principali scelte architetturali e le relative motivazioni sono:

- **API centralizzata:** concentra nella stessa applicazione la logica di accesso ai dati e i controlli sulle operazioni. In questo modo le interfacce condividono le stesse regole applicative.
- **PostgreSQL:** mantiene i dati applicativi in un unico database relazionale. Le viste SQL forniscono definizioni condivise per gli indicatori e le verifiche.
- **Power Platform e «strada A» (tutto passa dall'API):** Power Apps e Power Automate utilizzano il connettore personalizzato per raggiungere l'API, senza collegarsi direttamente al database. La scelta permette di centralizzare nell'API i controlli sulle operazioni.
- **Power BI:** legge direttamente le viste SQL per consultare gli indicatori, utilizzando le stesse definizioni dei dati adottate dal sistema.
- **Separazione degli ambienti:** sviluppo, dimostrazione e utilizzo operativo sono distinti. La separazione limita le interferenze delle prove sui dati e sull'ambiente destinato alla consegna.

Riferimenti:

- `docs/decisioni/2026-10-24-decisioni-architettura-e-ruoli.md`
- `docs/decisioni/2026-11-06-congelamento-contratto-api-v1.md`
- `docs/decisioni/2026-11-16-regione-e-pubblicazione-dell-api-vera.md`
- `docs/decisioni/2026-11-23-dove-vive-la-soluzione-dopo-il-15-12.md`
- `docs/decisioni/2026-11-26-congelamento-delle-funzioni.md`

### Pubblicazione e continuità dell'ambiente

L'API e il database sono ospitati su Azure nella regione Norway East, nella sottoscrizione Azure for Students utilizzata durante lo sviluppo.

Il sistema viene consegnato a Factory Studios l'11 dicembre 2026. Dopo la consegna, sarà Factory Studios a decidere se e come proseguirne l'utilizzo. Non è prevista l'installazione in un altro ambiente del team.

L'ambiente Power Platform Developer condiviso è utilizzato per lo sviluppo e le prove. Dal 15 dicembre 2026 le app e i flussi ospitati in tale ambiente non saranno più raggiungibili; la sua successiva eliminazione è prevista dal 15 gennaio 2027.

L'API e il database restano su Azure. Dopo la consegna li paga e li gestisce Factory Studios; come avviene il passaggio dall'abbonamento attuale si concorda con il cliente (`docs/decisioni/2026-12-08-azure-pc-della-presentazione-e-righe-del-cruscotto.md`). Eventuali trasferimenti nel tenant del cliente saranno valutati separatamente.

Il pacchetto di consegna comprende:
- soluzione Power Platform esportata;
- API;
- database con le relative migrazioni;
- adattatori;
- report Power BI;
- istruzioni per ricostruire e utilizzare il sistema.

## Licenze e costi

La soluzione utilizza servizi e componenti Microsoft con requisiti di licenza differenti.

- **Power Apps:** l'ambiente Developer è adatto allo sviluppo e ai test, non all'utilizzo in produzione. L'applicazione gestionale richiede licenze Power Apps Premium per gli utenti, secondo le condizioni applicabili.
- **Power Automate:** i flussi devono essere eseguiti da un'identità con le licenze e le autorizzazioni necessarie. Per un utilizzo continuativo è opportuno definire un account di servizio e verificarne i requisiti.
- **Power BI:** la condivisione dei report richiede licenze adeguate. In generale, Power BI Pro o Premium Per User sono necessarie per gli scenari di condivisione ordinari; la consultazione da parte di utenti Free può essere prevista in capacità Fabric F64 o superiore, secondo le condizioni Microsoft.
- **Azure:** hosting dell'API e database possono generare costi al di fuori dei servizi Microsoft inclusi negli ambienti di sviluppo.
- **PostgreSQL:** il software è open source, ma l'infrastruttura su cui viene eseguito può avere un costo.

Non sono indicati importi complessivi perché non è stata verificata una configurazione definitiva di licenze, risorse, utenti e durata del servizio.

La scelta delle licenze e la titolarità dei costi devono essere confermate prima di un utilizzo in produzione.

## Limiti noti e aspetti da completare

- L'ambiente Power Platform Developer utilizzato per lo sviluppo non è un ambiente di produzione permanente.
- Il passaggio di Azure dall'abbonamento Azure for Students a Factory Studios, che dopo la consegna lo paga e lo gestisce, è ancora da concordare.
- La chiave condivisa utilizzata per l'integrazione del connettore è meno sicura di un sistema basato su credenziali personali.
- La permanenza media dei visitatori pari a quattro ore è una stima dichiarata e non una misurazione individuale certificata.
- Il cliente ha riferito al SAL 2 (4 dicembre 2026) che il QR del biglietto viene letto sia all'entrata sia all'uscita, ma i dati delle uscite non sono stati messi a disposizione del team e il sistema non le usa: ogni lettura valida conta come ingresso e le persone presenti restano una stima con permanenza di quattro ore. Con i dati delle uscite la presenza potrebbe diventare una misura (ingressi meno uscite: opzione B in `docs/decisioni/2026-11-08-presenze-permanenza-capienze.md`).
- Le date dell'edizione 2027 (venerdì 17, sabato 18 e domenica 19 dicembre 2027) e il listino 2027 sono provvisori: il cliente non ha risposto alle domande del SAL 2, quindi il sistema usa le date segnate come non confermate e le 20 voci con i prezzi del 2026. Quando saranno definitivi, l'amministratore cambia le date e l'ufficio commerciale carica il listino dalla pagina di gestione, senza modificare il codice (`docs/lavoro-svolto/M9/esito-sal2.md`).
- Il portale visitatore è un mockup dimostrativo e non rappresenta una funzionalità completa pronta per la produzione.
- Il blocco dopo cinque tentativi di password errati è gestito in memoria: chi conosce l'indirizzo e-mail di un amministratore può provocare un blocco temporaneo dell'accesso.
- Il controllo dei biglietti 2026 non scarta automaticamente un biglietto del giorno sbagliato individuato soltanto a fine giornata.
- Lo scanner dei biglietti 2026 presume il formato dei codici che iniziano con `T` seguito da cifre.
- Le vendite del giorno non interrompono automaticamente il conteggio delle presenze: il passaggio accettato viene conteggiato subito e il completamento avviene successivamente.
- Il caricamento del listino è gestito dall'ufficio commerciale; la gestione degli utenti è riservata agli amministratori tramite la pagina di gestione.
- I crediti aperti relativi a edizioni passate senza invio di solleciti rappresentano una scelta concordata con il cliente, non un malfunzionamento.
- Il titolare del trattamento dei dati dei visitatori è Factory Studios.
- Il passaporto visitatore con QR code è una proposta progettuale e non è stato implementato; il relativo inquadramento legale è ancora da chiarire.

Questi limiti devono essere considerati nella valutazione di un eventuale passaggio all'utilizzo operativo.


## Documentazione

La documentazione del progetto è organizzata nelle seguenti cartelle:

| Percorso | Contenuto |
|---|---|
| `docs/decisioni/` | Decisioni architetturali e organizzative |
| `docs/task/` | Task e stato di avanzamento |
| `docs/lavoro-svolto/` | Attività completate e verifiche |
| `docs/lavoro-svolto/Mn/README-Mn.docx` | Documento di avanzamento in Word di ogni macrotask, da M0 a M9 |
| `docs/lavoro-svolto/M9/trasloco.md` | Contenuto della consegna e istruzioni per ricostruire ARCADE Milano |
| `db/` | Database e migrazioni |
| `api/` | API, specifiche e pagine web |
| `caricamento/` | Adattatori, importazioni e simulatori |
| `power-platform/` | Soluzione Power Platform e connettore |
| `power-bi/` | Report e file Power BI |

Per ulteriori dettagli operativi, fare riferimento ai file `LEGGIMI.md` presenti nelle singole cartelle.
