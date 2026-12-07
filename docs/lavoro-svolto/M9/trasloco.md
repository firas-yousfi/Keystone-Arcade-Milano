# Consegna e ricostruzione di ARCADE Milano

**Task:** M9-T2
**Data:** 6 dicembre 2026, aggiornato il 7 dicembre 2026
**Stato:** consegna non completata; restano le verifiche della sezione 8 e i passi da zero (sezione 10).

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

La procedura Power Platform documentata usa .NET SDK 10.0.404 e Power Apps CLI 2.15.1; le esportazioni di prova del 7/12 sono state fatte con la 2.16.1.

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

**Al 7/12/2026.** Il credito residuo di Azure for Students è di circa 70 € (comunicato da Albert dal portale Azure); che basti fino al 20/12 non è verificato. Le regole del firewall del server PostgreSQL (solo i nomi, senza indirizzi) sono cinque: `ip-albert`, `ip-andrea`, `ip-vincenzo`, `ip-scuola-3` e `ClientIPAddress_2026-12-2_17-35-42` (aperta il 2/12); è attiva anche l'opzione che consente l'accesso dai servizi di Azure, che serve all'API e ai flussi e non si tocca. Le regole si tolgono solo col sì di Firas e non prima dell'11/12: per la presentazione può servire un indirizzo in più.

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
- [ ] Test funzionale del connettore 1.3.0 su tutte le 12 operazioni: dichiarato riuscito il 7/12 (Babacar Sy) ma da ripetere dopo la pulizia dei contratti di prova, perché data di firma e contratti usati non sono scritti (`docs/lavoro-svolto/M3/connettore-prove.md`).
- [x] Verifica del preventivo di controllo P1-A07: arredo base, allaccio 6 kW, sconto 10%, imponibile 30.704,40 €. Fatta il 7/12 da Andrea Asselle con lo stand libero: preventivo `C2026-9003`, 30.704,40 €, poi tolto (`docs/lavoro-svolto/M9/pulizia-e-prova-di-controllo-7-12.md`).
- [ ] Verifica dei valori di controllo su Power BI, cruscotto e portale. Il 7/12, dopo la pulizia, Power BI («Contratti 2026», dopo «Aggiorna») mostra 2 stand, 28 m² e 0,6%; restano cruscotto e portale e gli altri valori di controllo.
- [x] Rimozione dei contratti di prova: la sera del 7/12 erano tre oltre ai due dimostrativi (`C2026-9005`, `C2026-9006`, `C2026-9008`); tolti il 7/12 con la sequenza di `docs/lavoro-svolto/M4/contratto.md`, col sì di Firas (0 pagamenti, 9 righe, 3 contratti). Controllato da admin: restano solo `C2026-9001` e `C2026-9002`.
- [ ] Rotazione coordinata delle credenziali e verifica dei componenti dipendenti. Fatta il 7/12 da Andrea Asselle per le due chiavi, le password di `ruolo_analisi` e `arcade_admin`, le sue connessioni al connector e gli utenti `demo.*` e di `P1-A12` della pagina Gestione (`docs/lavoro-svolto/M9/rotazione-password-e-chiavi-7-12.md`); restano la connessione di Babacar Sy e i flussi, il simulatore, Power BI su ogni PC e `ARCADE_DB_PASSWORD`, non ruotata.
- [ ] Verifica della rilettura delle 1.005 visite dell'utente P1-A12.
- [x] Credito Azure residuo (circa 70 €, sezione 5) ed elenco dei nomi delle regole del firewall (sezione 5), senza indirizzi.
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

## 10. Stato della consegna e limiti noti

La consegna non è completata finché le verifiche della sezione 8 non sono state eseguite, documentate e coordinate con i responsabili. Mancano anche i passi per rifare tutto da zero che la sezione 4 non scrive ancora: come si crea il primo amministratore con la password, gli indirizzi veri dei destinatari dalla pagina Gestione, i flussi «Allerta» e «Scadenze» spenti, l'interruttore `inProva`, gli utenti `demo.*` usati dai flussi, le connessioni da rifare e chi paga e gestisce Azure dopo la consegna.

**Limiti noti**

- La soluzione non si ricostruisce in un ambiente pulito senza il componente `key_Keystone.PlanimetriaV3` (vedi la sezione sulla dipendenza): oggi sta solo nell'ambiente `ARCADE-dev`.
- Nessuna installazione in un altro ambiente è stata provata (scelta del 2/12): le istruzioni di questo documento non sono eseguite da zero e l'importazione con i connettori premium non è mai provata.
- Per il 2026 la data limite delle vendite è il 3/12/2026 (risposta del cliente C8): dopo quella data l'API risponde «Vendite chiuse» alla firma di un contratto 2026 con una data di firma successiva (anche quella di oggi, se la data non è indicata). Il 2027 ha la data limite al 2/12/2027, con date dell'edizione provvisorie.
- Dal 15/12 app e flussi dell'ambiente Developer non sono più raggiungibili e dopo l'11/12 decide Factory Studios.

## Dipendenza da chiarire nell'esportazione Power Platform

Nell'esportazione della soluzione, `Solution.xml` dichiara `key_Keystone.PlanimetriaV1` tra i `RootComponents`, mentre la sezione `MissingDependencies` segnala che la Canvas App `ARCADE Back-office` (`key_arcadebackoffice_310e8`) dipende dal controllo PCF `key_Keystone.PlanimetriaV3` (`solution="Active"`), già presente nell'ambiente `ARCADE-dev` ma non incluso nel pacchetto esportato. `Solution.xml` non va modificato e `V3` non va sostituita con `V1`: per rendere la soluzione ricostruibile in un ambiente pulito occorre includere il componente `key_Keystone.PlanimetriaV3` nell'ambiente di destinazione.

## Stato della consegna - 7 dicembre 2026

L'ultima esportazione della soluzione Power Platform è del 6/12 e sta in `power-platform/ARCADE/`. Il 7/12 sono state ripetute due esportazioni di prova, senza nuovi file nel repository: varia solo qualche riferimento generato dall'esportazione. La documentazione del pacchetto è pronta e il README rimanda a questo documento.

Il connector 1.3.0 è stato provato il 6/12 sull'API reale con le 7 operazioni di lettura. Il 7/12 sono state dichiarate riuscite anche le 5 di scrittura, ma i dettagli non sono scritti e il database dopo le prove non coincide con la pulizia dichiarata: la prova si ripete dopo la pulizia (sezione 8), che è stata fatta il 7/12.

**Ancora da fare:** una nuova esportazione dopo l'ultima modifica dell'app (M9 - T26) con la prova della modifica minima; i valori di controllo in cruscotto e portale (Power BI controllato il 7/12 sulla pagina «Contratti 2026»); la prova del connector 1.3.0 da ripetere a database pulito; la verifica della rotazione di password e chiavi (fatta il 7/12, restano i componenti degli altri: vedi sezione 8); le 1.005 visite di `P1-A12`; i passi da zero della sezione 10; la conferma di chi gestisce e paga Azure dopo la consegna.

Non è stata effettuata alcuna installazione in un altro ambiente, in coerenza con la decisione del 2/12. Le verifiche non eseguite sono dichiarate apertamente e restano a carico di chi chiude M9 - T2.
