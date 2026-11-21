# API finta di ARCADE Milano

Un'API che risponde come il contratto, per provare il custom connector (M3 - T7) senza aspettare l'API vera (`api/arcade/`). È [Prism](https://github.com/stoplightio/prism) in modalità dinamica: legge la specifica `api/specifica/arcade-openapi-2.0.json` (versione 1.2.0) e a ogni chiamata inventa una risposta con i campi e i tipi dello schema. **Serve solo per lo sviluppo e non contiene nessun dato vero.**

## Indirizzo

**Pubblicata il 16/11/2026** su Azure App Service (Linux, livello gratuito F1), nell'abbonamento di Albert:

> Indirizzo: `https://arcade-keystone-finta-azahhhech3hhbdfm.norwayeast-01.azurewebsites.net`

- **Nomi su Azure.** Gruppo di risorse `arcade-keystone`, app `arcade-keystone-finta`, piano `ASP-arcadekeystone-b47f` (Free F1). L'indirizzo non è `<nome>-finta.azurewebsites.net` come scritto in M3 - T1: Azure aggiunge un codice e la regione al nome. Nel connector (M3 - T7) vale l'indirizzo qui sopra, come host senza `https://`.
- **Regione: Norway East.** L'abbonamento Azure for Students consente solo `francecentral`, `polandcentral`, `germanywestcentral`, `norwayeast` e `switzerlandnorth`. Nelle tre dell'Unione Europea la quota del livello gratuito F1 era 0 («Current Limit (F1 VMs): 0»); Norway East è l'unica in cui l'app si è potuta creare. Per l'API finta non conta, perché non ha dati veri; per l'API vera la regione e il livello sono decisi in `docs/decisioni/2026-11-16-regione-e-pubblicazione-dell-api-vera.md` (si parte da F1 in Norway East); il database è ancora da verificare.
- **Prova.** `node prova.mjs <indirizzo>` ha dato **27 controlli su 27** il 16/11/2026 (con la specifica 1.1.0), HTTPS con certificato valido compreso. **L'API finta pubblicata su Azure è ancora quella della 1.1.0**: con la 1.2.0 (21/11/2026) si ripubblica con `pubblica.sh`, ma il connector ora parla con l'API vera, quindi serve solo se si torna al piano B. La casella di M3 - T6 in `docs/task/README-STATO.md` si spunta quando Andrea Comin l'ha chiamata dal suo computer.

## Cosa risponde (e cosa no)

- Le **dodici operazioni** della specifica, con le intestazioni `X-Api-Key` e `X-Utente-Email`. Senza la chiave la risposta è `401`; senza l'email è `422`, perché dalla 1.2.0 l'email è un parametro obbligatorio di ogni operazione e Prism lo controlla come ogni altro (l'API vera risponde `401` a tutte e due). **Il valore non si controlla**: qualunque chiave e qualunque email vanno bene, quindi non scrivere mai qui una chiave vera.
- Le risposte hanno i campi della specifica, **compresi quelli nuovi**: nel listino `validita_preventivo_giorni`, `soglia_sconto_senza_approvazione`, `aliquota_iva` e la `percentuale` delle voci (1.1.0); in `creaPreventivo` `valido_fino_al`, `iva_eur`, `totale_con_iva_eur`.
- Una richiesta che non rispetta la specifica riceve `422`: per esempio `registraEsitoApprovazione` senza `commento` (o con il commento vuoto), `creaPreventivo` senza `id_espositore`, `leggiPresenze` senza `giorno`, `elencoAnomalie` con uno stato che non esiste.
- Il `409` (per esempio «Preventivo scaduto» alla firma) **non nasce da solo**: Prism lo dà solo se glielo chiedi, con l'intestazione `Prefer: code=409` oppure con `?__code=409` in fondo all'indirizzo. Il connector non ha un modo per aggiungerle: dal connector si provano `200`, `201` e `422` (con un corpo non valido); il `409` si prova con `curl` o con Postman (esempio sotto).

**Limiti che non dipendono da noi** (sono come lavora Prism, e la specifica non si cambia per farlo funzionare):

| Cosa succede | Perché | Cosa fare |
|---|---|---|
| I valori sono casuali: testi in latino, numeri negativi, date del 1900, `stato` e `ruolo` presi a caso dall'elenco ammesso | È la modalità dinamica: genera dagli schemi, la specifica non ha esempi | Servono per provare la forma delle risposte, non per costruire una schermata |
| Gli elenchi sono lunghi da 0 a 5 elementi e ogni tanto **vuoti**. Misurato l'8/11/2026 su 100 chiamate a `GET /api/listino`: 15 con `voci` vuoto | Prism sceglie la lunghezza a caso | Se un elenco è vuoto, ripeti la chiamata |
| Ogni voce del listino ha **sia** `prezzo_unitario_eur` **sia** `percentuale` | Sono due campi facoltativi e Prism genera tutti i campi dichiarati. L'API vera darà solo uno dei due (le maggiorazioni hanno solo la percentuale) | Non fidarti di questo mock per capire quale voce è una maggiorazione |
| Il testo degli errori è casuale (`{"errore": "ut laboris…"}`), e in più ci sono campi senza senso | Lo schema `Errore` ha un campo obbligatorio e Prism riempie l'oggetto con proprietà inventate. Il testo «Preventivo scaduto» c'è nella descrizione del `409` ma non può uscire dal mock | Il testo vero lo controlla l'API vera (M3 - T8, T9) |
| Nessuna logica: una `firma` riuscita non cambia il contratto | È un mock | — |

## Come si avvia sul tuo computer

Serve Node 24.18 o successivo (è quello che vuole Prism). Dalla cartella `api/finta/`:

```
npm install
npm start
```

Ascolta su `http://127.0.0.1:4010`, raggiungibile solo da questo computer. Ctrl+C per fermarlo. Prism è in `node_modules/` di questa cartella e non altrove: per toglierlo si cancella la cartella.

Una chiamata di esempio (Git Bash):

```
curl -s -H 'X-Api-Key: una-qualunque' -H 'X-Utente-Email: prova@example.invalid' 'http://127.0.0.1:4010/api/listino?edizione=2026' | head -c 300
```

Un `409` alla firma:

```
curl -s -i -X POST -H 'X-Api-Key: una-qualunque' -H 'X-Utente-Email: prova@example.invalid' -H 'Content-Type: application/json' -H 'Prefer: code=409' -d '{}' http://127.0.0.1:4010/api/contratti/C-2026-001/firma
```

`avvia.mjs` legge `PORT` (la porta; Azure la imposta da solo), `HOST` (l'indirizzo; se c'è `PORT` ascolta su tutte le interfacce, altrimenti solo su `127.0.0.1`) e `SPECIFICA` (un'altra specifica, solo per le prove).

## Come si prova

| Comando | Cosa fa |
|---|---|
| `npm run prova` | Avvia l'API finta su una porta libera, la prova e la spegne. Serve solo Node |
| `bash prova.sh` | La stessa prova su Linux con Node 24, dentro Docker (come su Azure): copia la cartella, fa `npm ci` e lancia la prova |
| `node prova.mjs https://<nome>-finta.azurewebsites.net` | Prova un'API già in funzione: **è il comando per l'indirizzo pubblicato** (28 controlli: i 27 di sempre più l'HTTPS) |
| `node prova.mjs --difetti` (anche `bash prova.sh --difetti`) | Rimette dodici difetti uno alla volta, in una copia della specifica fuori dal repository, e controlla che la prova se ne accorga |

I 27 controlli: la specifica ha le dodici operazioni e la prova le conosce tutte; ognuna risponde col codice giusto e con i campi dello schema (tipi, formati di data e di email, valori ammessi, nessun campo non dichiarato); i campi nuovi ci sono; senza `X-Api-Key` tutte e dodici rispondono `401` e senza `X-Utente-Email` `422`; il contratto ha `approvato_da` e `commento_approvazione` (1.2.0); i `422` e il `409` sopra. Il confronto è sempre con `api/specifica/arcade-openapi-2.0.json`, mai con una copia.

## Come si pubblica su Azure

> **Com'è andata il 16/11/2026.** Su Azure non c'era ancora niente: gruppo di risorse, piano e app sono stati creati dal portale con l'account di Albert (abbonamento Azure for Students), da Andrea Asselle. L'accesso da riga di comando (`pubblica.sh accedi`, accesso con codice) è stato **bloccato dalla policy di accesso dell'istituto** («Non si è autorizzati ad accedere a… flusso di autenticazione limitato dall'amministratore»), quindi `pubblica.sh pubblica` non si è potuto usare. Si è pubblicato dal portale con **Cloud Shell** (Bash, «No storage account required»): caricato `dist/finta.zip` (costruito con `bash pubblica.sh pacchetto`, che non tocca Azure) e lanciati gli stessi tre comandi dello script (`az webapp config set --startup-file "node avvia.mjs"`, `az webapp update --https-only true`, `az webapp deploy --type zip`). Il passo A e il passo B qui sotto restano la traccia di come si prepara Azure; i passi C e D valgono come sono, con questa differenza.

Chi pubblica: **Firas** (la task era di Vincenzo, scaduta il 6/11, la fa Firas). Le risorse sono nell'abbonamento di Albert (decisione del 5/11, `docs/decisioni/2026-11-05-abbonamento-azure-di-albert.md`): Albert ha creato il gruppo di risorse e il piano App Service (Linux, F1), e ha invitato Firas come ospite con il ruolo **Collaboratore** sul gruppo. Serve Docker acceso; l'Azure CLI gira in un contenitore e non si installa. **Se un passo non riesce, ti fermi e lo dici a Firas: il piano B (Render più Neon) non si cerca da soli.**

_(Il paragrafo sopra è quello scritto l'8/11, prima della pubblicazione; per quello che è successo davvero vale la nota del 16/11.)_

**A. Controllare l'invito**
I nomi dei menu sono quelli del portale in italiano, con l'inglese fra parentesi.

1. Apri la mail di invito di Microsoft e accetta. Nel portale (<https://portal.azure.com>), in alto a destra «Cambia directory» (Switch directory) e scegli quella di Albert.
2. «Gruppi di risorse» (Resource groups): deve comparire il gruppo di ARCADE. Aprilo, «Controllo di accesso (IAM)», «Verifica accesso» (Check access), «Visualizza il mio accesso» (View my access): deve dire **Collaboratore** (Contributor).
3. Se il gruppo non si vede o il ruolo non c'è, l'invito non funziona: **fermati**.

**B. Creare l'app web**
1. «Crea una risorsa» (Create a resource), «App Web» (Web App). Scheda «Informazioni di base» (Basics):
   - Gruppo di risorse: quello di ARCADE. Nome: `<nome>-finta`, per esempio `arcade-keystone-finta` (deve essere unico in tutto Azure, solo `a-z`, `0-9`, `-`). Il nome finisce nell'indirizzo e nel connector: sceglilo una volta.
   - Pubblica: **Codice**. Stack di runtime: **Node 24 LTS**. Sistema operativo: **Linux**. Area geografica: la stessa del piano di Albert.
   - Piano di servizio: **il piano che c'è già** (Free F1). Se il portale propone di crearne uno nuovo perché non vede quello di Albert, **fermati**.
2. Scheda «Distribuzione»: lascia tutto com'è (niente GitHub). Scheda «Monitoraggio»: Application Insights «No». «Rivedi e crea», «Crea».
3. Quando ha finito, in «Panoramica» copia l'indirizzo («Dominio predefinito»): `https://<nome>-finta.azurewebsites.net`.

**C. Pubblicare** (Git Bash, dalla cartella `api/finta/`)

```
bash pubblica.sh pacchetto
```

Costruisce `dist/finta.zip` su Linux con Node 24: ha dentro `node_modules` e una copia della specifica (su Azure `api/specifica/` non c'è). Non tocca Azure.

```
bash pubblica.sh accedi <directory>
```

`<directory>` è l'ID tenant (o il dominio) di Albert: portale, «Microsoft Entra ID», «Panoramica». Lo script scrive un codice e un indirizzo: aprilo nel browser, scrivi il codice e accedi **tu** con l'account invitato. Alla fine elenca le sottoscrizioni che vedi. Poi:

```
bash pubblica.sh pubblica <gruppo-di-risorse> <nome>-finta
```

Imposta il comando di avvio (`node avvia.mjs`), il solo HTTPS e carica lo zip. Se vedi più di una sottoscrizione aggiungi l'ID di quella di Albert come terzo argomento. La prima chiamata dopo la pubblicazione può metterci un minuto.

**D. Provare**

```
node prova.mjs https://<nome>-finta.azurewebsites.net
```

Deve finire con «28 controlli su 28 passano». Poi scrivi l'indirizzo e la data nella sezione «Indirizzo» sopra, avvisa Andrea Comin (che può chiamarla dal suo computer con qualunque chiave) e chiudi l'accesso:

```
bash pubblica.sh esci
```

Cancella anche il volume di Docker con il token di accesso.

**Se qualcosa non va.** Nel portale, nell'app: «Monitoraggio», «Flusso di log». `Application Error` o `503` subito dopo la pubblicazione: aspetta due minuti e riprova (il livello gratuito è lento ad avviarsi). Un errore di autorizzazione dal comando `pubblica`: il ruolo non basta, fermati. Un avviso `EBADENGINE` sulla versione di Node nei log: Prism chiede Node 24.18 e lo stack di Azure potrebbe averne una più vecchia; se l'app non parte per questo, fermati e dillo a Firas.

### Limiti del livello gratuito

Niente «Always On»: dopo un po' di inattività il processo si ferma e la prima chiamata è lenta. 60 minuti di CPU al giorno: se finiscono, l'app non risponde fino al giorno dopo (decisione del 2/11, §2). Chiunque conosca l'indirizzo può chiamarla, perché il valore delle chiavi non si controlla: per questo non ci sono dati veri.

## Versioni

| Cosa | Versione | Dove si è letta |
|---|---|---|
| Prism (`@stoplight/prism-cli`) | 5.16.0, fissata in `package.json` | Registro npm, 8/11/2026 |
| Node | 24.18 o successivo (`engines` di Prism). Provata con 24.18.1 (Windows) e 24.22.2 (Linux, Docker) | `npm view`, 8/11/2026 |
| Stack di Azure | Node 24 LTS (`NODE:24-lts`) | Documentazione di App Service |
| Azure CLI | immagine `mcr.microsoft.com/azure-cli`, versione 2.92.0 il 8/11/2026 | `az --version` |

`npm audit` segnala 8 avvisi (7 alti, 1 moderato) nelle dipendenze di Prism. La correzione proposta da npm è tornare a Prism 5.6.0, una versione più vecchia, e non si fa. L'API finta non ha dati veri e va spenta quando finisce lo sviluppo.

## Cosa NON fare

- Non mettere dati veri, chiavi vere o password nell'API finta o in questa cartella.
- Non cambiare la specifica per far funzionare il mock: se serve una modifica al contratto si chiede a Firas (`api/specifica/LEGGIMI.md`).
- Non installare Prism fuori da questa cartella.
- Non lasciare l'API finta online dopo la fine dello sviluppo senza dirlo: si ferma o si cancella l'app dal portale.
