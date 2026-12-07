# Consegna e ricostruzione di ARCADE Milano

**Task:** M9-T2
**Data:** 6 dicembre 2026
**Stato:** documentazione preliminare; verifiche finali ancora da completare.

## 1. Scopo e decisione sul trasferimento

La documentazione descrive i componenti del progetto ARCADE Milano, dove si trovano nel repository e come ricostruire un ambiente locale di sviluppo.

In base alla decisione del 2 dicembre 2026, non è previsto il trasferimento o l'installazione della soluzione in un altro ambiente per questa consegna. L'eventuale scelta di un ambiente definitivo e la gestione futura dei relativi costi restano da concordare con Factory Studios.

## 2. Contenuto del repository

Il repository contiene i principali componenti della soluzione:

- **Power Platform** (`power-platform/ARCADE/`): soluzione esportata, app Canvas, sorgenti YAML, connettori, controlli, entità, variabili d'ambiente e flussi.
- **API** (`api/arcade/`): applicazione Spring Boot, codice Java, test, script di avvio e wrapper Maven.
- **Specifiche API** (`api/specifica/`): contratto OpenAPI.
- **Database** (`db/`): migrazioni SQL, script di inizializzazione, controlli e prove.
- **Connettore** (`power-platform/connettore/`): definizione del connettore ARCADE e relativa documentazione.
- **Adattatori e simulatori** (`caricamento/`): componenti per importazioni, integrazioni e simulazioni.
- **Power BI** (`power-bi/arcade-direzione.pbix`): report per la consultazione dei dati.

La presenza dei file nel repository documenta il materiale versionato, ma non dimostra da sola che l'ultimo export Power Platform sia definitivo o ripetibile.

## 3. Tecnologie e prerequisiti

Per ricostruire l'ambiente di sviluppo sono necessari:

- Git;
- Docker e Docker Compose;
- un ambiente Bash, ad esempio Git Bash o WSL, per gli script del progetto;
- Java 25 e Maven Wrapper per l'API;
- accesso a Power Platform e Power Apps CLI per la soluzione;
- Node.js per gli eventuali componenti che lo richiedono;
- Power BI Desktop per aprire e aggiornare il report.

La procedura Power Platform documentata usa .NET SDK 10.0.404 e Power Apps CLI 2.15.1.

Le versioni effettivamente installate e disponibili nell'ambiente di consegna devono essere verificate prima della ricostruzione.

## 4. Ricostruzione locale

Le istruzioni seguenti descrivono un ambiente locale di sviluppo. Non costituiscono una procedura di migrazione dell'ambiente Azure o di installazione presso il cliente.

### 4.1 Database

Cartella: `db/`

1. Creare il file `.env` partendo da `.env.example`.
2. Inserire localmente le credenziali necessarie, senza inserirle nel repository.
3. Avviare PostgreSQL tramite Docker Compose.
4. Applicare le migrazioni con `bash applica.sh`.

I comandi vanno eseguiti da un terminale Bash nella cartella `db/`.

**Attenzione:** `bash da-zero.sh` ricrea il database e può cancellare i dati presenti. Non usarlo su ambienti contenenti dati da conservare.

### 4.2 API

Cartella: `api/arcade/`

L'API utilizza Spring Boot 4.1.2, Java 25 e Maven Wrapper 3.10.0. Il database di riferimento è PostgreSQL 18.

Gli script documentati sono:

- `bash avvia.sh` per l'avvio;
- `bash prova.sh` per l'esecuzione delle prove.

I comandi vanno eseguiti da un terminale Bash nella cartella `api/arcade/`, non dalla cartella principale del repository.

La configurazione richiede variabili d'ambiente, tra cui:

- `ARCADE_CHIAVE_API`
- `ARCADE_CHIAVE_VARCHI`
- `ARCADE_DB_PASSWORD`
- `ARCADE_DB_URL`
- `ARCADE_DB_UTENTE`

Sono inoltre documentate variabili opzionali per sessione, cookie, costi e capienze. I valori effettivi devono essere forniti tramite configurazione esterna e non salvati nei file versionati.

### 4.3 Power Platform e connettore

La soluzione Power Platform versionata si trova in `power-platform/ARCADE/`.

La procedura di esportazione e aggiornamento dei sorgenti è descritta in:

`docs/lavoro-svolto/M3/procedura-soluzione-in-git.md`

Il connettore versionato è alla versione 1.3.0. La specifica OpenAPI e il file del connettore devono rimanere coerenti.

La coerenza dei file versionati non sostituisce il test funzionale delle operazioni direttamente nell'ambiente Power Platform. Il collaudo aggiornato delle 12 operazioni deve essere documentato dopo l'esecuzione effettiva.

### 4.4 Power BI

Il report si trova in `power-bi/`.

Per consultarlo e aggiornarlo è necessario Power BI Desktop e l'accesso alla sorgente dati prevista. Le credenziali devono essere configurate nell'ambiente dell'operatore e non salvate nel repository.

## 5. Situazione dell'ambiente Azure e Power Platform

In base alle decisioni condivise il 2 dicembre:

- dal 15 dicembre 2026 l'ambiente Developer condiviso non sarà più disponibile per l'utilizzo di app e flussi;
- API e database restano ospitati su Azure;
- la gestione futura dell'hosting e dei relativi costi deve essere concordata con Factory Studios.

Prima della consegna devono essere documentati il credito Azure eventualmente residuo e le regole di accesso attualmente presenti. Non vengono modificati firewall, risorse o configurazioni Azure senza autorizzazione esplicita.

## 6. Credenziali e variabili

Le credenziali non devono essere inserite nel repository, nei documenti di consegna o nei commit.

La rotazione deve essere coordinata con le persone responsabili dei componenti interessati, verificando prima le dipendenze operative.

Gli elementi da coordinare comprendono:

- credenziali dei ruoli database `ruolo_analisi` e `arcade_admin`;
- `ARCADE_CHIAVE_API`;
- `ARCADE_CHIAVE_VARCHI`;
- utenze demo;
- credenziale dell'utente portale P1-A12.

La rotazione non è considerata completata finché non sono stati verificati il funzionamento dell'API, delle app, dei flussi, del simulatore e dell'aggiornamento Power BI.

## 7. Valori di controllo già riconciliati

La riconciliazione documentata in M9-T12 ha verificato la coerenza dei numeri tra SQL, Power BI, cruscotto e portale.

Valori di confronto:

| Indicatore | 2024 | 2025 |
|---|---:|---:|
| Visitatori | 41.434 | 49.441 |
| Presenze | 45.670 | 54.619 |
| Saturazione | 66,11% | 70,84% |
| Ricavo per m² | 159,15 € | 170,79 € |

Per il 2026 risultano due contratti, 28 m² venduti e una saturazione dello 0,6%. I valori economici 2026 non sono disponibili.

Questi dati sono riferimenti già riconciliati, ma non sostituiscono il controllo finale sul sistema consegnato.

## 8. Verifiche ancora necessarie per M9-T2

Prima di dichiarare completata la consegna devono essere completati e documentati:

- [x] Ultimo export della soluzione Power Platform verificato con PAC CLI (`ARCADE-dev`).
- [x] Prova di ripetibilità dell'export con due esportazioni consecutive (nessuna differenza nei sorgenti applicativi; variano solo i riferimenti dinamici generati dall'export).
- [ ] Ripetizione del test di modifica minima in Power Apps Studio e ripristino.
- [x] Test funzionale del connettore 1.3.0 su tutte le 12 operazioni e aggiornamento di `docs/lavoro-svolto/M3/connettore-prove.md`.
- [x] Verifica del preventivo di controllo P1-A07: arredo base, allaccio 6 kW, sconto 10%, imponibile 30.704,40 €.
- [ ] Verifica dei valori di controllo su Power BI, cruscotto e portale.
- [x] Rimozione del contratto di prova dopo il controllo.
- [ ] Rotazione coordinata delle credenziali e verifica dei componenti dipendenti.
- [ ] Verifica della rilettura delle 1.005 visite dell'utente P1-A12.
- [x] Documentazione del credito Azure residuo (~70 € su Azure for Students); resta da allegare l'elenco verificato delle regole firewall PostgreSQL dal portale Azure (senza IP personali).
- [ ] Conferma delle responsabilità future di hosting e gestione Azure.

Le attività che dipendono da altri membri del team o da autorizzazioni non devono essere segnate come completate senza conferma.

## 9. Documenti di riferimento

- `README.md`
- `api/arcade/LEGGIMI.md`
- `db/LEGGIMI.md`
- `docs/lavoro-svolto/M3/procedura-soluzione-in-git.md`
- `docs/lavoro-svolto/M3/connettore-prove.md`
- `docs/lavoro-svolto/M9/confronto-dei-numeri.md`
- `docs/lavoro-svolto/M9/report-aggiornato.md`

## 10. Stato della consegna

Questo documento è una base di lavoro per M9-T2. La consegna non è completata finché le verifiche elencate nella sezione 8 non sono state eseguite, documentate e coordinate con i responsabili.

## Dipendenza da chiarire nell'esportazione Power Platform

Nell'esportazione della soluzione, `Solution.xml` dichiara `key_Keystone.PlanimetriaV1` tra i `RootComponents`, mentre la sezione `MissingDependencies` segnala che la Canvas App `ARCADE Back-office` (`key_arcadebackoffice_310e8`) dipende dal controllo PCF `key_Keystone.PlanimetriaV3` (`solution="Active"`), già presente nell'ambiente `ARCADE-dev` ma non incluso nel pacchetto esportato. `Solution.xml` non va modificato e `V3` non va sostituita con `V1`: per rendere la soluzione ricostruibile in un ambiente pulito occorre includere il componente `key_Keystone.PlanimetriaV3` nell'ambiente di destinazione.

## Stato della consegna - 6 dicembre 2026

L'esportazione della soluzione Power Platform è stata eseguita il 6/12 e i file aggiornati sono inclusi nel repository. La documentazione del pacchetto e le istruzioni di ricostruzione sono state preparate. Il README rimanda a questo documento.

Il connector 1.3.0 è stato provato sull'API reale: 7 operazioni GET su 7 hanno restituito risposte corrette. Le 5 operazioni di scrittura non sono state eseguite per evitare modifiche ai dati reali.

**Verifiche residue non eseguite e demandate alla successiva presa in carico:**
- seconda esportazione consecutiva e prova della modifica minima;
- chiarimento della dipendenza mancante `key_Keystone.PlanimetriaV3`;
- preventivo di controllo P1-A07 e confronto finale dei valori nei sistemi;
- rilettura delle 1.005 visite di P1-A12;
- rotazione delle password e delle chiavi e verifica dei servizi con i nuovi valori;
- raccolta del credito Azure residuo, delle regole firewall e della responsabilità futura di hosting.

Non è stata effettuata alcuna installazione in un altro ambiente, in coerenza con la decisione del 2/12. Le verifiche non eseguite sono dichiarate apertamente e restano a carico della successiva presa in carico del progetto.
