# Procedura per esportare la soluzione ARCADE in Git

## 1. Obiettivo

Mantenere la soluzione Power Platform `ARCADE` nel repository Git in formato non compresso, così da poterla versionare, consultare e confrontare nel tempo.

L'ambiente di riferimento è `ARCADE-dev`. La soluzione deve essere esportata in formato non gestito.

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

## 5. Verifica e selezione dell'ambiente Power Platform

Nel progetto è stata installata PAC tramite manifest locale. Per richiamarla, è stato utilizzato il percorso completo di .NET:

```powershell
& "C:\Program Files\dotnet\dotnet.exe" tool run pac -- auth list
```

Per visualizzare gli ambienti disponibili:

```powershell
& "C:\Program Files\dotnet\dotnet.exe" tool run pac -- env list
```

Per selezionare l'ambiente `ARCADE-dev`:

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

## 7. Estrazione della soluzione

Convertire l'archivio ZIP nel formato non compresso:

```powershell
& "C:\Program Files\dotnet\dotnet.exe" tool run pac -- solution unpack --zipfile ARCADE.zip --folder power-platform/ARCADE
```

I componenti estratti vengono salvati nella cartella:

`power-platform/ARCADE/`

La cartella contiene i componenti della soluzione, tra cui Canvas App, connettore e file XML/JSON.

## 8. Esclusione dell'archivio temporaneo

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

## 9. Controlli prima del commit

Verificare le modifiche:

```powershell
git status --short
git diff --check
```

Verificare che tutti i file JSON estratti siano validi:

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

Controllare che non siano presenti credenziali o segreti reali nei file esportati. Non pubblicare chiavi API, token, password o informazioni riservate.

La presenza di uno schema di autenticazione, di un nome di intestazione o di un parametro di connessione non significa necessariamente che sia presente una credenziale effettiva: verificare sempre i valori.

## 10. File da includere e da escludere

### Da includere

- La soluzione estratta in `power-platform/ARCADE/`.
- Il manifest locale `dotnet-tools.json`, per rendere riproducibile l'installazione dello strumento PAC.
- Il file `.gitignore` aggiornato.
- La presente procedura.

### Da non includere

- `ARCADE.zip`, perché è un archivio temporaneo.
- Chiavi API effettive, token, password o altri segreti.
- File locali di autenticazione e configurazioni personali.

Il connettore già presente in `power-platform/connettore/` deve essere mantenuto e non sostituito dalla nuova esportazione.

## 11. Test della procedura

Per verificare che la procedura sia ripetibile:

1. Salvare e pubblicare le modifiche nell'ambiente `ARCADE-dev`.
2. Eseguire nuovamente l'esportazione della soluzione.
3. Eseguire nuovamente l'estrazione.
4. Controllare le differenze con Git.
5. Effettuare una piccola modifica controllata alla Canvas App nell'ambiente Developer, se autorizzata.
6. Salvare e pubblicare la modifica.
7. Ripetere esportazione ed estrazione.
8. Verificare che Git mostri la modifica attesa e non modifiche estranee.

La modifica di prova deve essere concordata e successivamente gestita in modo da non lasciare cambiamenti indesiderati nell'ambiente.

## 12. Gestione delle anomalie

- Non esportare modifiche non salvate o non pubblicate.
- Non inserire l'archivio ZIP nel repository.
- Non inserire credenziali o segreti nei file versionati.
- In caso di conflitti sui file della Canvas App, non risolverli manualmente: contattare Firas.
- In caso di problemi di autenticazione o permessi, verificare il profilo PAC e l'ambiente selezionato.
- In caso di dubbi sulla configurazione o sulla sicurezza, chiedere supporto al responsabile del progetto.

## 13. Versionamento e consegna

Dopo aver completato i controlli:

```powershell
git add .gitignore dotnet-tools.json power-platform/ARCADE docs/lavoro-svolto/M3/procedura-soluzione-in-git.md
git commit -m "La soluzione della Power Platform è nel repository in formato leggibile, con la procedura per aggiornarla"
git push
```

La consegna deve essere effettuata tramite Pull Request verso `main`.

Non effettuare direttamente il merge: il merge deve essere gestito dal responsabile del progetto.

## 14. Ambiente utilizzato durante il task

- Ambiente: `ARCADE-dev`
- Soluzione: `ARCADE`
- Tipo di soluzione: non gestita
- Power Platform CLI: `2.15.1`
- Cartella di destinazione: `power-platform/ARCADE/`
- Archivio temporaneo: `ARCADE.zip`
