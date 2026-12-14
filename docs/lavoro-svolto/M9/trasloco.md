# Consegna e ricostruzione di ARCADE Milano

**Task:** M9-T2
**Data:** 6 dicembre 2026, aggiornato il 14 dicembre 2026
**Stato:** l'ultima esportazione della soluzione è del 14/12, il giorno prima della sospensione di `ARCADE-dev` (sezione 8). I passi da zero sono nella sezione 4.5 e non sono stati eseguiti in un ambiente pulito.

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

Per un database in rete (per esempio Azure) gli script di `caricamento/` vogliono anche `DB_HOST` e `DB_SSL=true` nell'ambiente o in `db/.env`: senza, il server rifiuta la connessione (errore 28000, trovato l'8/12).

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

### 4.5 Passi da zero

Scritti l'8/12/2026 da quello che è stato fatto e provato in `ARCADE-dev` e su Azure. **Nessuno è stato eseguito in un ambiente pulito** (scelta del 2/12): chi li segue per la prima volta corregge qui dove non bastano. Nessun valore segreto va in un file, in un messaggio di gruppo o nel repository: si passano a chi serve, in privato.

1. **Database.** Come nella sezione 4.1, poi le migrazioni fino alla `V021` (`db/LEGGIMI.md`). I tre ruoli sono l'amministratore (`arcade_admin`), `ruolo_api` (usato dall'API) e `ruolo_analisi` (usato da Power BI). Le password sono lunghe e casuali.
2. **API.** Le variabili della sezione 4.2, con valori nuovi: `ARCADE_CHIAVE_API` (usata dal connector e dall'app), `ARCADE_CHIAVE_VARCHI` (usata dai varchi e dal simulatore) e la password di `ruolo_api` in `ARCADE_DB_PASSWORD`.
3. **Primo amministratore.** Senza almeno un amministratore la pagina Gestione non si apre. `bash api/arcade/crea-utente.sh <email> "<nome>" amministratore` lavora solo sul database di sviluppo in Docker. Per un database in rete (Azure) non c'è uno script che crei un solo utente: si usa l'adattatore dei dati demo (`caricamento/demo`, `npm run demo`, con `DB_SSL=true` e `ARCADE_PASSWORD_UTENTE`), che crea anche gli utenti demo, due dei quali sono amministratori (`demo.approvatore` e `demo.amministrazione`). Con uno di loro si entra in Gestione e si creano gli utenti veri («utenti e ruoli»). La password iniziale è temporanea: chi entra la deve cambiare subito (almeno 10 caratteri). Il passo non è provato su un database vuoto.
4. **Power Platform e connessioni.** Si importa la soluzione `ARCADE` (sezione 4.3): dall'esportazione dell'8/12 contiene i controlli `key_Keystone.PlanimetriaV1` e `key_Keystone.PlanimetriaV5` e non ha più dipendenze mancanti (sezione «Dipendenza da `PlanimetriaV3`», in fondo a questo documento); l'importazione in un ambiente pulito non è provata. Dopo l'importazione le connessioni si rifanno: ogni persona che usa l'app ha le sue connessioni al connector «ARCADE Milano», ciascuna con la sua copia della chiave dell'API, e i flussi usano la connessione di chi li ha creati più quella di Outlook. **Dopo ogni cambio di chiave si aggiornano tutte** (in make.powerapps.com, «Connessioni», menu della connessione, «Modifica»): una connessione con la chiave vecchia fa dire all'app «Non autenticato: manca la chiave o l'utente» e la planimetria resta vuota (visto il 7/12 e l'8/12).
5. **Pagina Gestione.** Qui si scrivono, e non nei flussi, gli indirizzi dei destinatari: direttore commerciale (è l'approvatore degli sconti), amministrazione e ufficio commerciale; il listino, le date dell'edizione (le date 2027 sono provvisorie) e l'aliquota IVA. L'approvatore deve essere un utente dell'organizzazione Microsoft: con un indirizzo esterno la richiesta di approvazione non nasce (`docs/lavoro-svolto/M4/chiedi-approvazione.md`). La richiesta arriva in «Approvazioni» e per email; si risponde con un commento, che è obbligatorio.
6. **Stato dei flussi.** «Approvazione sconti» acceso (parte dal pulsante «Chiedi approvazione»). «Campagna di rinnovo» acceso, parte solo a mano dal pulsante, con edizione e conferma «Sì». «Scadenze e solleciti» **spento**. «Allerta soglia padiglione» **spento**: si accende solo nelle ore di apertura dei giorni della fiera (acceso tutto il giorno fa 288 esecuzioni al giorno e il limite è di 750 al mese). Le tre variabili di prova dell'allerta (`giornoDiProva`, `sogliaDiProva`, `origineDiProva`) restano vuote, a 0 e vuote.
7. **Interruttore `inProva`.** È nei flussi «Scadenze e solleciti» e «Campagna di rinnovo». Acceso, i messaggi restano al team e la campagna invita solo i due espositori demo (`ESP9001` e `ESP9002`), con «[PROVA]» nell'oggetto. Si spegne solo dopo aver scritto gli indirizzi veri in Gestione e dopo aver deciso da quale casella partono gli inviti (oggi dall'account di chi ha creato il flusso, e le risposte arrivano a quella casella).
8. **Utenti.** I flussi chiamano l'API con utenti demo di amministratore e di commerciale: nell'ambiente nuovo vanno creati (passo 3) o cambiati nei flussi. Gli utenti `demo.*` e quello del portale di `P1-A12` hanno una password temporanea; chi serve alla demo la cambia una volta prima, e la password definitiva si passa in privato.
9. **Power BI.** «Modifica autorizzazioni» dell'origine dati con la password di `ruolo_analisi`, su ogni PC che aggiorna il report. Il PC deve poter raggiungere la porta 5432 del server: il suo indirizzo deve essere tra le regole del firewall di Azure (si aggiunge solo con il sì di chi gestisce Azure).
10. **Simulatore.** Dalla cartella `caricamento/`, con `--non-locale`, `ARCADE_API_URL`, la chiave dei varchi e le variabili `DB_HOST`, `DB_NOME`, `DB_AMMINISTRATORE`, `DB_PASSWORD_AMMINISTRATORE` e `DB_SSL=true` (`caricamento/simulatore/LEGGIMI.md`, sezione «Su Azure»). A prove finite, `--azzera --non-locale`.
11. **Chi paga e gestisce Azure.** Il database e l'API stanno nell'abbonamento Azure for Students di Albert Buche Spinu; il credito residuo al 7/12 è di circa 70 €. Dopo la consegna li paga e li gestisce il cliente (decisione di Firas dell'8/12, `docs/decisioni/2026-12-08-azure-pc-della-presentazione-e-righe-del-cruscotto.md`). Come avviene il passaggio (chi apre l'abbonamento nuovo e quando si sposta il database) non è deciso: si concorda con il cliente.
12. **Dopo un cambio di chiavi o password.** Si aggiornano, nell'ordine: le impostazioni dell'App Service (chiavi e `ARCADE_DB_PASSWORD`), il database (le password dei ruoli), le connessioni di ogni persona, le connessioni dei flussi, il file delle variabili del simulatore, Power BI e le password degli utenti dalla pagina Gestione. Poi si prova ogni pezzo: `docs/lavoro-svolto/M9/rotazione-password-e-chiavi-7-12.md` dice come è stato fatto e provato il 7 e l'8/12.

## 5. Situazione dell'ambiente Azure e Power Platform

In base alle decisioni condivise il 2 dicembre:

- dal 15 dicembre 2026 l'ambiente Developer condiviso non sarà più disponibile per l'utilizzo di app e flussi;
- API e database restano ospitati su Azure;
- la gestione futura dell'hosting e dei relativi costi spetta al cliente (decisione dell'8/12); le modalità del passaggio si concordano con Factory Studios.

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
- [x] Ultima esportazione dopo M9 - T26 e ripetizione del test di modifica minima in Power Apps Studio con ripristino: fatta l'8/12 da Andrea Asselle (PAC 2.14.1). Due esportazioni di fila uguali salvo i due `workflowName`; la modifica di prova è arrivata in `AnomalieScreen.pa.yaml`; dopo il ripristino nessun testo di prova nel sorgente; la planimetria si vede, 132 stand, e funziona anche il 3D. In `Solution.xml` la dipendenza da `PlanimetriaV3` non c'è più (`docs/lavoro-svolto/M3/procedura-soluzione-in-git.md`, sezione 16).
- [x] Esportazione del 14/12, il giorno prima della sospensione di `ARCADE-dev`, fatta da Andrea Asselle con l'assistente AI (PAC 2.14.1). Rispetto a quella dell'8/12 cambiano solo l'app e i riferimenti dinamici: da `Contratti`, `Pagamenti` e `Approvazione sconti` l'app legge e mostra anche l'edizione 2027 (`EdizioneRinnovo`). `Workflows/`, `Controls/`, `Entities/`, il connettore e le variabili d'ambiente sono identici. `MissingDependencies` è vuota (`docs/lavoro-svolto/M3/procedura-soluzione-in-git.md`, sezione 16).
- [x] Test funzionale del connettore 1.3.0 su tutte le 12 operazioni: le 7 letture il 6/12; le 5 scritture ripetute l'8/12 con la chiave nuova e a database pulito, con i dati usati e gli esiti scritti (`docs/lavoro-svolto/M3/connettore-prove.md`).
- [x] Verifica del preventivo di controllo P1-A07: arredo base, allaccio 6 kW, sconto 10%, imponibile 30.704,40 €. Fatta il 7/12 da Andrea Asselle con lo stand libero: preventivo `C2026-9003`, 30.704,40 €, poi tolto (`docs/lavoro-svolto/M9/pulizia-e-prova-di-controllo-7-12.md`).
- [x] Verifica dei valori di controllo su Power BI, cruscotto e portale. L'8/12, dopo la pulizia e «Aggiorna», Power BI mostra «Contratti 2026» con 2 stand, 28 m² e 0,6% e tutti gli indicatori 2024 e 2025 della pagina «Confronto» uguali ai valori attesi (Andrea Asselle). Cruscotto: picchi 15.859 (21/12/2024) e 19.243 (20/12/2025) alle 13:30, uguali alla riconciliazione; i totali annuali non ci sono (`docs/lavoro-svolto/M9/confronto-dei-numeri.md`, correzione dell'8/12). Portale di `P1-A12`: 1.005 visite. Costo per contatto e rinnovi non sono stati riletti uno per uno: Andrea Asselle dice che la pagina «Confronto» ha tutti i valori attesi.
- [x] Rimozione dei contratti di prova: la sera del 7/12 erano tre oltre ai due dimostrativi (`C2026-9005`, `C2026-9006`, `C2026-9008`); tolti il 7/12 con la sequenza di `docs/lavoro-svolto/M4/contratto.md`, col sì di Firas (0 pagamenti, 9 righe, 3 contratti). Controllato da admin: restano solo `C2026-9001` e `C2026-9002`. Tolti allo stesso modo l'8/12 anche `C2026-9003` e `C2026-9004`, creati dalle prove di quel giorno.
- [x] Rotazione coordinata delle credenziali e verifica dei componenti dipendenti. Fatta il 7/12 da Andrea Asselle (le due chiavi, le password di `ruolo_analisi` e `arcade_admin`, gli utenti `demo.*` e di `P1-A12`) e riprovata l'8/12: connessioni di tutti, flussi accesi, connector, simulatore e Power BI dal PC di Andrea Asselle funzionano con i valori nuovi (`docs/lavoro-svolto/M9/rotazione-password-e-chiavi-7-12.md`). Restano scritti come limiti: Power BI dal PC di Andrea Comin non si collega, i due flussi spenti non sono provati e `ARCADE_DB_PASSWORD` non è stata cambiata.
- [x] Verifica della rilettura delle 1.005 visite dell'utente P1-A12: l'8/12 con la password nuova, 268 + 412 + 325.
- [x] Credito Azure residuo (circa 70 €, sezione 5) ed elenco dei nomi delle regole del firewall (sezione 5), senza indirizzi.
- [x] Responsabilità future di hosting e gestione Azure: ci pensa il cliente (decisione di Firas dell'8/12); le modalità del passaggio si concordano con Factory Studios.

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

L'ultima esportazione della soluzione è del 14/12 (sezione 8); quella dell'8/12 non aveva le modifiche dell'app fatte il 9/12. I passi per rifare tutto da zero sono nella sezione 4.5; nessuno è stato eseguito in un ambiente pulito.

**Limiti noti**

- La dipendenza dal controllo `key_Keystone.PlanimetriaV3`, che le esportazioni precedenti segnalavano come mancante (e per cui la soluzione non si ricostruiva in un ambiente pulito), non c'è più nell'esportazione dell'8/12: `MissingDependencies` è vuota (vedi la sezione sulla dipendenza). Resta il limite della riga seguente: la soluzione non è mai stata importata in un ambiente pulito.
- Nessuna installazione in un altro ambiente è stata provata (scelta del 2/12): le istruzioni di questo documento non sono eseguite da zero e l'importazione con i connettori premium non è mai provata.
- Per il 2026 la data limite delle vendite è il 3/12/2026 (risposta del cliente C8): dopo quella data l'API risponde «Vendite chiuse» alla firma di un contratto 2026 con una data di firma successiva (anche quella di oggi, se la data non è indicata). Il 2027 ha la data limite al 2/12/2027, con date dell'edizione provvisorie.
- Dal 15/12 app e flussi dell'ambiente Developer non sono più raggiungibili e dopo l'11/12 decide Factory Studios.
- Power BI dal PC di Andrea Comin non si collega al database (porta 5432 non raggiungibile: il suo indirizzo non è tra le regole del firewall di Azure). Il report si aggiorna da un PC raggiunto dal firewall. Per la presentazione chi porta il PC riceve la guida di avvio (M9 - T19, `docs/lavoro-svolto/M9/istruzioni-demo-finale.md`), che dice come far partire tutto, compresa la rete; il collegamento si prova su quel PC.
- I flussi «Scadenze e solleciti» e «Allerta soglia padiglione» sono spenti e non sono stati provati con la chiave nuova: si provano quando si accendono.
- `ARCADE_DB_PASSWORD` (password di `ruolo_api`, usata dall'API) non è stata cambiata nella rotazione.
- Ogni persona che usa l'app ha le sue connessioni al connector, ciascuna con la sua copia della chiave: dopo ogni cambio di chiave vanno aggiornate tutte (sezione 4.5, passo 4).
- Per un database in rete non c'è uno script che crei solo il primo amministratore (sezione 4.5, passo 3).

## Dipendenza da `PlanimetriaV3`: risolta nell'esportazione dell'8/12

Nelle esportazioni precedenti all'8/12, `Solution.xml` dichiarava `key_Keystone.PlanimetriaV1` tra i `RootComponents`, mentre la sezione `MissingDependencies` segnalava che la Canvas App `ARCADE Back-office` (`key_arcadebackoffice_310e8`) dipendeva dal controllo PCF `key_Keystone.PlanimetriaV3` (`solution="Active"`), presente nell'ambiente `ARCADE-dev` ma non incluso nel pacchetto esportato.

Nell'ultima esportazione (8/12, `docs/lavoro-svolto/M3/procedura-soluzione-in-git.md`, sezione 16) l'app usa `key_Keystone.PlanimetriaV5`. In `Solution.xml` i `RootComponents` di tipo controllo sono `key_Keystone.PlanimetriaV1` e `key_Keystone.PlanimetriaV5`, `MissingDependencies` è vuota, la cartella `Controls/` contiene le due versioni e nessun file di `power-platform/` cita `PlanimetriaV3`. `Solution.xml` non è stato modificato a mano e non va modificato. Non è provata l'importazione della soluzione in un ambiente pulito (scelta del 2/12).

## Stato della consegna - 8 dicembre 2026

**Fatto e provato.** Il 7 e l'8/12 sono state cambiate le due chiavi e le password di `ruolo_analisi`, `arcade_admin`, degli utenti `demo.*` e dell'utente del portale di `P1-A12`, e ogni pezzo è stato riprovato (`docs/lavoro-svolto/M9/rotazione-password-e-chiavi-7-12.md`). Il connector 1.3.0 ha provato le 12 operazioni (le 7 letture il 6/12, le 5 scritture l'8/12 con la chiave nuova: `docs/lavoro-svolto/M3/connettore-prove.md`). «Approvazione sconti» e «Campagna di rinnovo» sono state provate dall'app con la chiave nuova. Il simulatore è stato provato su Azure e ripulito. I contratti di prova sono stati tolti: restano `C2026-9001` e `C2026-9002`, e Power BI mostra 2 stand, 28 m² e 0,6%. L'8/12 Andrea Asselle ha fatto l'ultima esportazione della soluzione Power Platform, dopo la chiusura di M9 - T26, con PAC 2.14.1 (confrontata con la 2.15.1: stesso risultato), e la prova della modifica minima: la dipendenza da `PlanimetriaV3` in `Solution.xml` non c'è più (`docs/lavoro-svolto/M3/procedura-soluzione-in-git.md`, sezione 16). I passi per rifare tutto da zero sono nella sezione 4.5.

**Ancora da fare.** Il collegamento di Power BI dal PC della presentazione lo copre la guida di M9 - T19 per chi porta il PC. Azure lo paga e lo gestisce il cliente (decisione dell'8/12). L'importazione della soluzione in un ambiente pulito non è provata (scelta del 2/12).

Non è stata effettuata alcuna installazione in un altro ambiente, in coerenza con la decisione del 2/12. Le verifiche non eseguite sono dichiarate nei limiti noti della sezione 10.

## Aggiornamento del 14 dicembre 2026 (vigilia della sospensione di `ARCADE-dev`)

**Perché.** Il 15/12 l'ambiente Developer viene sospeso (sezione 5). Nel portale l'app risultava cambiata dopo l'esportazione dell'8/12: il confronto con il repository l'ha confermato (`AppVersion` dal 2026-12-08T18:27:39Z al 2026-12-09T18:33:29Z).

**Cosa è stato fatto.** Andrea Asselle, con l'assistente AI, ha esportato la soluzione `ARCADE` con PAC 2.14.1 e l'ha estratta nel repository con i comandi della procedura (`docs/lavoro-svolto/M3/procedura-soluzione-in-git.md`, sezione 16). Sono cambiati 8 file: le schermate `ContrattiScreen`, `PagamentiScreen` e `ApprovazioneScreen` (filtro per edizione in Contratti, Pagamenti con 2027 e 2026, richieste di approvazione anche del 2027), il `.msapp` e i riferimenti dinamici (`meta.xml`, `identity.json`, `Solution.xml` e `Customizations.xml` con il numero di versione del servizio). I flussi non sono cambiati. Il confronto con l'app in esecuzione l'ha confermato: intestazione «Edizioni 2026 · 2027», filtro «Edizione» in Contratti, elenco 2027, 2026, 2025, 2024 in Pagamenti.

**Copie di sicurezza.** Lo ZIP della soluzione sta solo sul PC di Andrea Asselle (non si versiona). Le schermate dell'app e dell'ambiente (35 immagini) sono nel repository, con il via libera di Firas riferito da Andrea Asselle, e sono descritte in `docs/lavoro-svolto/M9/schermate-app-14-12.md`. I dati dell'app sono inventati ma si trattano come dati personali (AGENTS.md), quindi le immagini non vanno in documenti per il cliente. In sei immagini ci sono anche dati veri (l'email di chi ha approvato gli sconti di prova e i nomi dei proprietari dei flussi): sono coperti da una banda nera, e le immagini originali senza banda restano solo sul PC di Andrea Asselle.

**Stato dei flussi a quella data (dal portale).** «Approvazione sconti» e «Campagna di rinnovo» accesi; «Scadenze e solleciti» e «Allerta soglia padiglione» spenti, come al passo 6 della sezione 4.5. I proprietari dei flussi sono nel portale e non nell'esportazione.

**Non fatto.** Nessuna importazione in un altro ambiente. I sorgenti del controllo `PlanimetriaV5` non sono nel repository, che contiene solo il pacchetto già costruito (`Controls/key_Keystone.PlanimetriaV5/bundle.js`): chi dovesse modificare il 3D deve ripartire da lì o dai sorgenti di chi l'ha scritto.