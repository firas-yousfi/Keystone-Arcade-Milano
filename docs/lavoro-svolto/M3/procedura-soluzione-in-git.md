# Procedura per esportare la soluzione ARCADE in Git

## 1. Obiettivo

Mantenere la soluzione Power Platform `ARCADE` nel repository Git in formato non compresso e leggibile, così da poterla versionare, consultare, confrontare e ripristinare nel tempo.

L'ambiente di riferimento è `ARCADE-dev`. La soluzione deve essere esportata in formato non gestito.

La procedura comprende anche l'estrazione del sorgente della Canvas App in formato YAML.

## 2. Prerequisiti

- Accesso all'ambiente Power Platform `ARCADE-dev`.
- Soluzione `ARCADE` presente nell'ambiente.
- Repository Git aggiornato e branch dedicato al task.
- .NET SDK installato.
- Power Platform CLI (PAC) installata tramite il manifest locale `dotnet-tools.json` nella cartella principale del repository.
- Autorizzazione per accedere all'ambiente Developer.

Versioni utilizzate durante il lavoro:

- .NET SDK: `10.0.404`
- Power Platform CLI: `2.15.1`

## 3. Preparazione dell'ambiente

Prima di esportare:

1. Accedere all'ambiente `ARCADE-dev`.
2. Verificare che le modifiche alla soluzione siano state salvate.
3. Pubblicare tutte le personalizzazioni.
4. Verificare che la soluzione da esportare sia `ARCADE`.
5. Verificare di lavorare sul branch Git dedicato al task.

Non esportare modifiche non salvate o non pubblicate.

## 4. Aggiornamento del repository

Aprire PowerShell nella cartella principale del repository:

```powershell
git pull
```

Verificare di essere sul branch dedicato a M3-T11.

## 5. Verifica e selezione dell'ambiente Power Platform

Nel progetto è stata installata PAC tramite manifest locale. Per richiamarla, è stato utilizzato il percorso completo di .NET:

```powershell
& "C:\Program Files\dotnet\dotnet.exe" tool run pac -- auth list
```

Per visualizzare gli ambienti disponibili:

```powershell
& "C:\Program Files\dotnet\dotnet.exe" tool run pac -- env list
```

Per autenticarsi nell'ambiente `ARCADE-dev`, se necessario:

```powershell
& "C:\Program Files\dotnet\dotnet.exe" tool run pac -- auth create --environment b3056cae-63e4-e944-95ec-bdf6ac38e255
```

Per selezionare l'ambiente:

```powershell
& "C:\Program Files\dotnet\dotnet.exe" tool run pac -- env select --environment b3056cae-63e4-e944-95ec-bdf6ac38e255
```

Verificare che l'ambiente selezionato sia `ARCADE-dev`.

## 6. Esportazione della soluzione

Eseguire:

```powershell
& "C:\Program Files\dotnet\dotnet.exe" tool run pac -- solution export --name ARCADE --path ARCADE.zip --overwrite
```

Il comando esporta la soluzione `ARCADE` nell'archivio temporaneo `ARCADE.zip`.

L'esportazione deve terminare con esito positivo.

Durante il lavoro il comando è stato eseguito correttamente sull'ambiente `ARCADE-dev`.

## 7. Estrazione della soluzione

Convertire l'archivio ZIP nel formato non compresso:

```powershell
& "C:\Program Files\dotnet\dotnet.exe" tool run pac -- solution unpack --zipfile ARCADE.zip --folder power-platform/ARCADE --allowWrite
```

I componenti estratti vengono salvati nella cartella:

`power-platform/ARCADE/`

L'esportazione comprende i componenti della soluzione, tra cui:

- Canvas App;
- connettore personalizzato;
- riferimenti alle connessioni;
- flusso di approvazione degli sconti;
- controllo personalizzato della planimetria;
- file XML e JSON di configurazione.

L'estrazione è stata eseguita correttamente tramite PAC.

## 8. Estrazione del sorgente Canvas App

La soluzione contiene la Canvas App `ARCADE Back-office`, identificata dal nome:

`key_arcadebackoffice_310e8`

Il file `.msapp` è presente in:

`power-platform/ARCADE/CanvasApps/`

Per ottenere i file sorgente leggibili in YAML, utilizzare:

```powershell
& "C:\Program Files\dotnet\dotnet.exe" tool run pac -- canvas unpack --msapp power-platform/ARCADE/CanvasApps/key_arcadebackoffice_310e8_DocumentUri.msapp --sources power-platform/ARCADE/CanvasApps-sorgenti --layout SourceCode --overwrite
```

Il sorgente viene estratto nella cartella:

`power-platform/ARCADE/CanvasApps-sorgenti/`

I file principali sono contenuti in:

`power-platform/ARCADE/CanvasApps-sorgenti/Src/`

Durante il lavoro sono stati generati i file YAML dell'applicazione, tra cui `App.pa.yaml` e le schermate:

- `HomeScreen.pa.yaml`
- `PlanimetriaScreen.pa.yaml`
- `ListinoScreen.pa.yaml`
- `AnomalieScreen.pa.yaml`
- `ContrattiScreen.pa.yaml`
- `PagamentiScreen.pa.yaml`
- `PreventiviScreen.pa.yaml`
- `RinnoviScreen.pa.yaml`

È presente anche `_EditorState.pa.yaml`.

La verifica effettuata ha confermato la presenza di contenuti e controlli nelle schermate. Le schermate più semplici contengono principalmente intestazione, titolo e pulsante per tornare alla schermata precedente.

Il formato YAML consente di consultare e confrontare il sorgente. I file esportati contengono inoltre un avviso Microsoft: per creare e modificare l'applicazione è preferibile utilizzare Power Apps Studio.

Durante l'estrazione PAC può generare un file intermedio `.msapr`. Nel lavoro svolto questo file è stato rimosso dopo l'estrazione e non è stato inserito tra i file da versionare.

## 9. Esclusione dell'archivio temporaneo

L'archivio ZIP non deve essere versionato.

Nel file `.gitignore` deve essere presente:

```gitignore
# Esportazione temporanea della soluzione Power Platform
ARCADE.zip
```

Verificare che Git ignori correttamente il file:

```powershell
git check-ignore -v ARCADE.zip
```

Il comando deve mostrare la regola `.gitignore` che esclude l'archivio.

Durante il lavoro la regola è stata verificata correttamente.

## 10. Controlli prima del commit

Verificare le modifiche:

```powershell
git status --short
git diff --check
```

Verificare che i file JSON estratti siano validi:

```powershell
Get-ChildItem .\power-platform\ARCADE -Recurse -Filter *.json | ForEach-Object {
    try {
        Get-Content $_.FullName -Raw | ConvertFrom-Json | Out-Null
        Write-Host "OK - $($_.Name)"
    }
    catch {
        Write-Host "ERRORE - $($_.Name)"
    }
}
```

Verificare che i file XML siano leggibili e ben formati.

Controllare che non siano presenti credenziali o segreti reali nei file esportati. Non pubblicare chiavi API, token, password o informazioni riservate.

La presenza di uno schema di autenticazione, di un nome di intestazione o di un parametro di connessione non significa necessariamente che sia presente una credenziale effettiva: verificare sempre i valori.

Durante il lavoro è stata effettuata anche una ricerca preliminare di stringhe riconducibili a credenziali e segreti. La ricerca non ha restituito corrispondenze, ma non sostituisce una verifica di sicurezza completa.

È stato inoltre verificato che `git diff --check` non restituisse errori durante i controlli iniziali.

## 11. File da includere e da escludere

### Da includere

- La soluzione estratta in `power-platform/ARCADE/`.
- Il sorgente Canvas App in `power-platform/ARCADE/CanvasApps-sorgenti/`.
- Il manifest locale `dotnet-tools.json`, per rendere riproducibile l'installazione dello strumento PAC.
- Il file `.gitignore` aggiornato.
- La presente procedura.

### Da non includere

- `ARCADE.zip`, perché è un archivio temporaneo.
- File intermedi `.msapr` generati durante l'estrazione.
- Chiavi API effettive, token, password o altri segreti.
- File locali di autenticazione e configurazioni personali.

Il connettore già presente in `power-platform/connettore/` deve essere mantenuto e non sostituito dalla nuova esportazione.

## 12. Test della procedura

Per verificare che la procedura sia ripetibile:

1. Salvare e pubblicare le modifiche nell'ambiente `ARCADE-dev`.
2. Eseguire nuovamente l'esportazione della soluzione.
3. Eseguire nuovamente l'estrazione.
4. Estrarre nuovamente il sorgente Canvas App.
5. Controllare le differenze con Git.
6. Effettuare una piccola modifica controllata nell'ambiente Developer, se autorizzata.
7. Salvare e pubblicare la modifica.
8. Ripetere esportazione ed estrazione.
9. Verificare che Git mostri la modifica attesa e non modifiche estranee.

### Test effettuato il 23 novembre 2026

Il test è stato concordato e autorizzato da Firas.

Nella Canvas App `ARCADE Back-office`, schermata `Anomalie`, è stato selezionato il controllo `lblAnomTitolo`.

La proprietà `Text` è stata modificata temporaneamente da:

`"Anomalie"`

a:

`"Anomalie - TEST M3-T11"`

Successivamente:

1. La modifica è stata salvata in Power Apps Studio.
2. L'applicazione è stata pubblicata.
3. È stata eseguita una nuova esportazione della soluzione tramite PAC.
4. La soluzione è stata nuovamente estratta.
5. Il sorgente Canvas App è stato nuovamente estratto in formato YAML.

Il confronto Git ha mostrato la modifica attesa nel file:

`power-platform/ARCADE/CanvasApps-sorgenti/Src/AnomalieScreen.pa.yaml`

La riga relativa al titolo è risultata modificata da:

```yaml
- Text: ="Anomalie"
```

a:

```yaml
- Text: ="Anomalie - TEST M3-T11"
```

Questo ha confermato che la modifica effettuata in Power Apps Studio è stata riportata nel sorgente YAML.

Al termine del test, il titolo è stato ripristinato a `Anomalie`, salvato e pubblicato nuovamente in Power Apps Studio.

La modifica temporanea non deve essere mantenuta come modifica funzionale del progetto.

### Differenze aggiuntive rilevate

Durante il confronto della seconda esportazione sono state rilevate anche altre differenze nei file Canvas, tra cui:

- modifiche in `App.pa.yaml`;
- differenze in alcuni file delle schermate;
- variazione delle dimensioni del file `.msapp`.

Le differenze non sono state analizzate singolarmente e non è stato stabilito se derivino dalla modifica di prova, dalla pubblicazione dell'applicazione o dalla procedura di estrazione.

Come concordato, non sono state effettuate correzioni manuali sui sorgenti Canvas. Le differenze restano da sottoporre alla revisione di Firas.

Il test ha quindi confermato il trasferimento della modifica testuale nel sorgente YAML, ma la verifica completa della ripetibilità e dell'assenza di differenze estranee resta aperta.

## 13. Gestione delle anomalie

- Non esportare modifiche non salvate o non pubblicate.
- Non inserire l'archivio ZIP nel repository.
- Non inserire credenziali o segreti nei file versionati.
- In caso di conflitti sui file della Canvas App, non risolverli manualmente: contattare Firas.
- In caso di problemi di autenticazione o permessi, verificare il profilo PAC e l'ambiente selezionato.
- In caso di differenze inattese nei file del connettore o nei riferimenti alle connessioni, chiedere conferma al responsabile prima di inserirle nel repository.
- In caso di dubbi sulla configurazione o sulla sicurezza, chiedere supporto al responsabile del progetto.

### Configurazione dell'identità del connettore

Durante la prima esportazione è stata rilevata una differenza nel file:

`power-platform/ARCADE/Connectors/key_arcade-20milano_policytemplateinstances.json`

Il valore presente nell'ambiente `ARCADE-dev` era:

`amministratore@esempio.test`

mentre la versione già presente nel repository riportava:

`commerciale@esempio.test`

La differenza è stata sottoposta a Firas, che ha confermato di mantenere il valore `amministratore@esempio.test` presente nell'ambiente Developer. Il valore precedente era residuo di test sui ruoli.

Firas ha inoltre chiarito che l'intestazione fissa rappresenta una soluzione provvisoria. L'evoluzione prevista è l'aggiornamento del connettore alla versione 1.2.0, con `X-Utente-Email` gestito come parametro delle singole operazioni anziché come intestazione fissa.

Questo aggiornamento dovrà essere coordinato con Firas, perché richiede modifiche alle chiamate dell'applicazione. Non deve essere effettuato autonomamente nell'ambito di M3-T11.

## 14. Versionamento e consegna

Le modifiche devono essere gestite su un branch dedicato al task M3-T11.

Prima del commit:

```powershell
git status --short
git diff --check
```

Aggiungere soltanto i file verificati:

```powershell
git add .gitignore dotnet-tools.json power-platform/ARCADE docs/lavoro-svolto/M3/procedura-soluzione-in-git.md
```

Verificare i file in staging:

```powershell
git status --short
git diff --cached --check
```

Creare il commit con il messaggio:

```powershell
git commit -m "La soluzione della Power Platform è nel repository in formato leggibile, con la procedura per aggiornarla"
```

Pubblicare il branch:

```powershell
git push
```

Aprire una Pull Request verso `main` e attendere la revisione e l'integrazione da parte di Firas.

Non effettuare commit direttamente su `main`.

Prima di aggiungere i file al commit, verificare che non siano presenti modifiche temporanee del test o file generati non destinati al versionamento.

## 15. Ambiente utilizzato

- Ambiente: `ARCADE-dev`
- URL: `https://orgaf0347f8.crm4.dynamics.com`
- Soluzione: `ARCADE`
- Nome univoco della Canvas App: `key_arcadebackoffice_310e8`
- Formato soluzione: non gestito
- Strumenti: .NET SDK `10.0.404`, PAC `2.15.1`
- Data delle operazioni e del test controllato: 23 novembre 2026

## 16. Cosa resta aperto

Al termine delle operazioni di esportazione, estrazione e test:

- La soluzione ARCADE è stata esportata dall'ambiente `ARCADE-dev` e i componenti sono stati estratti nel repository.
- Il sorgente Canvas App è stato estratto in formato YAML e sono state controllate le schermate principali.
- Il test controllato ha confermato che una modifica testuale effettuata in Power Apps Studio viene riportata nel corrispondente file YAML dopo la nuova esportazione e l'estrazione.
- Il titolo della schermata Anomalie è stato ripristinato al valore originale, salvato e pubblicato.
- La seconda esportazione ha evidenziato ulteriori differenze nei sorgenti Canvas, in particolare in `App.pa.yaml` e in alcune schermate, oltre a una variazione del file `.msapp`. Queste differenze non sono state analizzate e restano da sottoporre alla revisione di Firas.
- Firas ha confermato che il valore `amministratore@esempio.test` presente nell'ambiente Developer è quello da mantenere. Il valore `commerciale@esempio.test` presente nella versione precedente del repository era residuo di precedenti test sui ruoli.
- L'aggiornamento del connettore alla versione 1.2.0 e la modifica delle chiamate dell'applicazione restano fuori da questa attività e dovranno essere coordinati con Firas.
- Prima della consegna occorre completare la revisione delle differenze Canvas, verificare nuovamente lo stato Git, completare i controlli finali, creare il commit e aprire la Pull Request.
- Il controllo `git diff --cached --check` ha segnalato spazi finali in alcuni commenti dei file YAML Canvas e nel file `bundle.js` del controllo personalizzato. Il controllo `git diff --check` sulle modifiche successive non ha invece segnalato errori di spazi finali. Le segnalazioni dello staging sono documentate per la revisione, senza modificare manualmente i sorgenti generati.
- Il file intermedio `.msapr` generato durante l'estrazione è stato eliminato e non è presente tra i file da versionare.

La procedura di esportazione e di estrazione è stata eseguita. Il test controllato ha confermato il trasferimento della modifica testuale nel sorgente YAML; la validazione completa della ripetibilità resta da concludere dopo la revisione delle ulteriori differenze Canvas.

### Verifica di ripetibilità del 7 dicembre 2026

Il 7 dicembre 2026 sono state eseguite due esportazioni ed estrazioni consecutive della soluzione `ARCADE` dall'ambiente `ARCADE-dev` tramite `pac solution export` e `pac solution unpack` (PAC CLI `2.16.1`). Il confronto tra le due esportazioni consecutive ha confermato che tutti i sorgenti applicativi della soluzione (`Solution.xml`, flussi, entità, controllo PCF e pacchetto binario `.msapp`) restano identici, mentre variano esclusivamente i riferimenti dinamici generati dall'esportazione (`workflowName` in `<ConnectionReferences>` di `key_arcadebackoffice_310e8.meta.xml` e istanza in `key_arcade-20milano_policytemplateinstances.json`). Resta aperta la ripetizione del test controllato di modifica minima in Power Apps Studio.

### Ultima esportazione e prova della modifica minima dell'8 dicembre 2026 (M9 - T2)

Fatta da Andrea Asselle dall'ambiente `ARCADE-dev`, dopo che l'app con le modifiche di M9 - T26 era stata salvata e pubblicata. Strumenti: .NET SDK `10.0.201` e PAC CLI **`2.14.1`**, quella già installata sul PC. Il PAC fissato in `dotnet-tools.json` (`2.15.1`) non era scaricato su quel PC (serviva `dotnet tool restore`): per le esportazioni si è usata la 2.14.1; la 2.15.1 è stata messa solo in una cartella temporanea fuori dal repository, per il confronto qui sotto. I comandi sono quelli delle sezioni 6, 7 e 8, con `pac` al posto di `dotnet tool run pac --`.

| Passo | Cosa si è visto |
|---|---|
| 1ª esportazione ed estrazione | I sorgenti contengono M9 - T26 (`AffollamentoScreen`, `SogliaAffollato` in `App.pa.yaml`, «Letti alle»). Rispetto al ramo cambia **più della sola T26**: i YAML nel repository erano più vecchi dello stesso `.msapp` già nel ramo (mancavano la grafica del 1/12 e `ApprovazioneScreen`). Cambiano anche il `.msapp`, `Solution.xml`, i flussi «Approvazione sconti» e «Campagna di rinnovo» e `Controls/` (`PlanimetriaV1` modificato, `PlanimetriaV5` nuovo). Messa in staging, senza commit |
| 2ª esportazione, stessi comandi | Cambia **una sola riga**, in `key_arcadebackoffice_310e8.meta.xml`: i due `workflowName`. Il `.msapp` è identico. `key_arcade-20milano_policytemplateinstances.json` stavolta non varia |
| Modifica minima: `lblAnomTitolo`, `Text` da «Anomalie» a «Anomalie - TEST M9-T2», salvata e pubblicata; 3ª esportazione | La riga di prova arriva in `AnomalieScreen.pa.yaml`. Nel confronto compaiono anche larghezza e altezza del titolo e posizione e dimensioni del sottotitolo, che Andrea Asselle aveva cambiato a mano in Studio perché il testo lungo si leggesse. Cambia anche l'impostazione della creazione condivisa dell'app, risultata `false` perché era stata spenta per scollegare l'assistente AI dalla sessione. In più i riferimenti dinamici: `AppVersion`, `workflowName`, gli identificativi di `key_arcadebackoffice_310e8_AdditionalUris0_identity.json` |
| Ripristino: titolo e sottotitolo riportati ai valori di prima (`Text` «Anomalie», larghezza 170; sottotitolo `X` 420, `Y` 70, altezza 22, larghezza `Parent.Width - 448`), creazione condivisa riattivata, salvato e pubblicato; 4ª esportazione | **Nessuna riga «TEST M9-T2» in `power-platform/`.** `AnomalieScreen.pa.yaml` è identico a quello della prima esportazione e la creazione condivisa è tornata `true`. Restano solo riferimenti dinamici: `AppVersion`, i due `workflowName`, il messaggio di pubblicazione (nullo, perché la pubblicazione è stata fatta senza descrizione), 15 identificativi in `identity.json` e il `.msapp` binario, diverso a ogni pubblicazione |

**Controlli della sezione 10 sullo stato finale.** `git diff --check`: 8 segnalazioni di spazi finali nello staging, nei commenti dei YAML generati di `AffollamentoScreen` e `ApprovazioneScreen` (non corretti a mano); nessuna sul resto. JSON: 8 validi. XML: 30 ben formati. Nessun `ARCADE.zip` né `.msapr` in Git. Nessun valore che somigli a una password o a una chiave. Nelle righe aggiunte ci sono 6 indirizzi, tutti di prova, con il dominio `@esempio.test`; le altre righe con la chiocciola sono Power Fx (`[@Tabella]`).

**Dipendenza `key_Keystone.PlanimetriaV3`.** Non c'è più: in `Solution.xml` `MissingDependencies` è vuota, `PlanimetriaV5` è tra i `RootComponents` e nessun file di `power-platform/` cita `PlanimetriaV3`. `Solution.xml` non è stato modificato a mano.

**Prova nell'app pubblicata (8/12).** La planimetria si vede, gli stand sono 132 e funziona anche la vista 3D.

**Cosa resta aperto.** Il confronto del primo passo non era «solo T26» per il ritardo dei sorgenti: va riferito a Firas. In `docs/lavoro-svolto/M9/trasloco.md` restano frasi sulla dipendenza da `PlanimetriaV3` (sezione 10 e paragrafo «Dipendenza da chiarire nell'esportazione Power Platform») che ora sono superate.

**Confronto fra le versioni di PAC (2.14.1 contro 2.15.1, 8/12).** La 2.15.1 è stata installata con `dotnet tool install --tool-path` in una cartella temporanea, senza installazioni globali. Lo stesso `ARCADE.zip` della quarta esportazione, estratto con la 2.15.1, dà gli stessi 57 file, uguali byte per byte (compreso il `.msapp`) a quelli estratti con la 2.14.1. Una nuova esportazione con la 2.15.1, estratta in una cartella a parte, differisce dal repository solo nei due `workflowName` di `key_arcadebackoffice_310e8.meta.xml`. Con questi dati la versione di PAC non cambia il risultato.

### Esportazione del 14 dicembre 2026, vigilia della sospensione di `ARCADE-dev`

Fatta da Andrea Asselle con l'assistente AI, perché il 15/12 l'ambiente Developer viene sospeso (`docs/lavoro-svolto/M9/decisione-dove-vive-la-soluzione-dopo-il-15-12.md`). Strumento: PAC CLI **`2.14.1`**, quella già installata sul PC. L'accesso è stato rifatto con `pac auth create --environment b3056cae-63e4-e944-95ec-bdf6ac38e255` perché la verifica a più fattori era scaduta (errore `AADSTS50078`); `pac org who` ha confermato `ARCADE-dev` prima di esportare.

**Come.** Comandi delle sezioni 6, 7 e 8, con `pac` al posto di `dotnet tool run pac --`. L'esportazione e la prima estrazione sono state fatte **in una cartella temporanea fuori dal repository**, per vedere le differenze con `git diff --no-index power-platform/ARCADE <cartella estratta>` prima di toccare il ramo. Poi, sul ramo, la stessa `ARCADE.zip` è stata estratta in `power-platform/ARCADE` e il `.msapp` in `CanvasApps-sorgenti` (il `.msapr` intermedio è stato tolto).

| Cosa si è visto | Dettaglio |
|---|---|
| File cambiati | 8, nessuno aggiunto o tolto: `ContrattiScreen.pa.yaml`, `PagamentiScreen.pa.yaml`, `ApprovazioneScreen.pa.yaml`, `key_arcadebackoffice_310e8_DocumentUri.msapp`, `key_arcadebackoffice_310e8.meta.xml`, `key_arcadebackoffice_310e8_AdditionalUris0_identity.json`, `Other/Solution.xml`, `Other/Customizations.xml` |
| Modifiche vere all'app | `AppVersion` dal 2026-12-08T18:27:39Z al 2026-12-09T18:33:29Z. In `Contratti` c'è il filtro «Edizione» (`drpContrEdizione`) e l'elenco carica anche l'edizione `EdizioneRinnovo` (2027); in `Pagamenti` l'elenco delle edizioni è `[EdizioneRinnovo, Edizione, 2025, 2024]` e la sola lettura vale per le edizioni prima di `Edizione`; in `Approvazione sconti` le richieste si leggono anche per `EdizioneRinnovo`; l'intestazione dice «Edizioni 2026 · 2027» |
| Riferimenti dinamici | In `meta.xml` solo i due `workflowName` (oltre ad `AppVersion`); in `Solution.xml` e `Customizations.xml` solo il numero di versione del servizio (`9.2.26111.159` → `9.2.26112.164`); `identity.json` e `.msapp` cambiano a ogni pubblicazione |
| Invariati | `Workflows/`, `Controls/`, `Entities/`, `Connectors/`, `environmentvariabledefinitions/` e gli altri file del sorgente dell'app |

**Controlli della sezione 10.** JSON: tutti validi. XML: i 3 modificati sono ben formati. Ricerca di password, chiavi e token nei file estratti: nessuna corrispondenza. `git diff --check`: nessun errore di spazi, solo l'avviso di Git sulla conversione dei fine riga (LF in CRLF) per i tre YAML. Nessun `ARCADE.zip` né `.msapr` in Git. In `Solution.xml` `MissingDependencies` è vuota e i `RootComponents` di tipo controllo sono `PlanimetriaV1` e `PlanimetriaV5`.

**Confronto con l'app in esecuzione.** Aperta in sola esecuzione, l'app mostra ciò che dice il sorgente: «Edizioni 2026 · 2027» in Contratti, Pagamenti e Approvazione sconti, il filtro «Edizione» in Contratti, le edizioni 2027, 2026, 2025 e 2024 in Pagamenti.

**Cosa resta aperto.** L'importazione in un ambiente pulito non è provata (scelta del 2/12). Lo ZIP è stato salvato solo sul PC di Andrea Asselle. Le schermate dell'app e dell'ambiente (35 immagini, con una banda nera sull'email e sui nomi veri) sono in `docs/lavoro-svolto/M9/immagini/` e descritte in `docs/lavoro-svolto/M9/schermate-app-14-12.md`. I sorgenti del controllo `PlanimetriaV5` non sono nel repository.
