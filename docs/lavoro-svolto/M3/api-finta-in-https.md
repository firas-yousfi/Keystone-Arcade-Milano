# API finta in HTTPS

**Task:** M3 - T6 · **Autore:** Firas Yousfi · **Data:** 8/11/2026 · **Ramo:** `m3-t6-api-finta-in-https`

**Stato: l'API finta è pronta e provata in locale e in Docker; non è ancora pubblicata.** L'indirizzo HTTPS non esiste ancora, Andrea Comin non l'ha ancora chiamata, e per questo la casella di M3 - T6 in `docs/task/README-STATO.md` **non è spuntata** (la riga resta com'è, anche nella persona indicata). I passi per pubblicarla sono in `api/finta/LEGGIMI.md`, sezione «Come si pubblica su Azure».

## Aggiornamento del 16/11/2026: pubblicata

Scritto da Andrea Asselle, che ha pubblicato l'API finta. Lo stato scritto sopra era quello dell'8/11.

- **Online.** `https://arcade-keystone-finta-azahhhech3hhbdfm.norwayeast-01.azurewebsites.net` (Azure App Service, Linux, Free F1, abbonamento di Albert, gruppo `arcade-keystone`, app `arcade-keystone-finta`). `node prova.mjs <indirizzo>` dal computer di Andrea Asselle: **27 controlli su 27**, HTTPS con certificato valido compreso.
- **Come.** Azure era vuoto (gruppo, piano e app non esistevano: sono stati creati dal portale). L'accesso da riga di comando è bloccato dalla policy dell'istituto («flusso di autenticazione limitato dall'amministratore»), quindi `pubblica.sh pubblica` non si è usato. Si è pubblicato dal portale con Cloud Shell: caricato `dist/finta.zip` (da `pubblica.sh pacchetto`), poi `az webapp config set`, `az webapp update --https-only true` e `az webapp deploy --type zip`, gli stessi tre comandi dello script. Il deploy è finito con `RuntimeSuccessful`, 1 istanza avviata su 1.
- **Indirizzo diverso dal previsto.** Azure ha aggiunto un codice e la regione: non è `<nome>-finta.azurewebsites.net`.
- **Regione Norway East, non UE.** L'abbonamento consente `francecentral`, `polandcentral`, `germanywestcentral`, `norwayeast` e `switzerlandnorth`; nelle tre UE la quota F1 era 0 e l'app non si è potuta creare. Per l'API finta non conta (nessun dato vero). Per l'API vera la regione e il livello li ha decisi Andrea Asselle il 16/11, con carta bianca di Firas (`docs/decisioni/2026-11-16-regione-e-pubblicazione-dell-api-vera.md`: si parte da F1 in Norway East, anche se la decisione del 2/11 chiedeva la regione UE); il database è ancora da verificare.
- **Chiuso del «Cosa resta aperto».** Il punto 1 (pubblicare) è fatto. Restano il 2 (la chiamata di Andrea Comin dal suo computer, e solo allora si spunta la casella) e gli altri.
- **Da sapere per M3 - T8, T9 e T10.** Lo stesso blocco dell'accesso da riga di comando varrà per l'API vera: si pubblica dal portale (Cloud Shell), come deciso il 16/11 nello stesso file di decisione; non si aspetta uno sblocco dell'istituto.

La task era scaduta il 6/11. La specifica da servire è la **1.1.0**, non la 1.0.0 scritta nella tabella «Input» della task: lo dice la nota del 6/11 nel «Contesto» e lo conferma `api/specifica/arcade-openapi-2.0.json` (`info.version`). La task non si riscrive.

## Cosa ho fatto

- **`api/finta/`**, tutta nuova:
  - `package.json` e `package-lock.json`: Prism (`@stoplight/prism-cli`) **5.16.0**, versione fissata, come dipendenza di sviluppo solo di questa cartella (`npm install --save-dev --save-exact`, mai `-g`). `node_modules/` e `dist/` sono ignorati da Git.
  - `avvia.mjs`: lo script di avvio. Lancia `prism mock -d` (`-d` = risposte dinamiche) sulla specifica di `api/specifica/`. Legge `PORT` (Azure la imposta) e `HOST`; se c'è `PORT` ascolta su tutte le interfacce, altrimenti solo su `127.0.0.1`.
  - `prova.mjs`: la prova, senza librerie oltre a Node (26 controlli, 27 con l'HTTPS). Si lancia contro l'API avviata da sé, contro un indirizzo qualunque (`node prova.mjs https://…`) o con `--difetti`.
  - `prova.sh`: la stessa prova su Linux con Node 24 dentro Docker.
  - `pubblica.sh`: costruisce `dist/finta.zip`, fa l'accesso ad Azure con il codice e pubblica. L'Azure CLI gira in un contenitore Docker: sul computer non si installa niente.
  - `LEGGIMI.md`: come si avvia, cosa risponde e cosa no, come si prova, i passi esatti per Azure, le versioni.
- **Nessun cambiamento** alla specifica, a `README-STATO.md`, a `docs/decisioni/` o ad altro fuori da `api/finta/` e da questo file.

## Come l'ho provato

Tutte le prove sono dell'8/11/2026. Il confronto è sempre con `api/specifica/arcade-openapi-2.0.json` (1.1.0), mai con una copia.

1. **Le dodici operazioni rispondono.** `node prova.mjs` (Windows, Node 24.18.1, Prism 5.16.0): **26 controlli su 26**. Per ognuna delle dodici operazioni una chiamata valida, con le due intestazioni, deve dare il primo codice 2xx dichiarato (200 o 201) e un corpo `application/json` che rispetta lo schema: tipi, formati di data e di email, valori ammessi, nessun campo non dichiarato. Il primo controllo conta le operazioni dalla specifica (12) e verifica che la prova le conosca tutte.
2. **I campi nuovi ci sono.** Nel listino `validita_preventivo_giorni`, `soglia_sconto_senza_approvazione` e `aliquota_iva`; in almeno una di 40 chiamate la `percentuale` nelle voci (1.1.0); in `creaPreventivo` `valido_fino_al`, `iva_eur` e `totale_con_iva_eur`. Il tentativo ripetuto serve perché gli elenchi di Prism sono a volte vuoti (vedi sotto).
3. **Gli errori.** Senza `X-Api-Key` e senza `X-Utente-Email` tutte e dodici le operazioni rispondono `401`. `422` se manca il commento dell'approvazione e se il commento è vuoto, se manca `id_espositore` nel preventivo, se `tipo` del pagamento non esiste, se manca `giorno` nelle presenze, se lo stato delle anomalie è fuori elenco. `409` alla firma con `Prefer: code=409`. Il testo «Preventivo scaduto» c'è nella descrizione del 409 della specifica: la prova controlla che ci sia ancora, ma l'API finta non può restituirlo (vedi «Cosa resta aperto»).
4. **Rimetti il difetto.** `node prova.mjs --difetti` prima fa la prova sulla specifica vera (verde), poi rimette dieci difetti uno alla volta in una copia della specifica nella cartella temporanea (mai nel repository): manca `valido_fino_al`, manca `iva_eur`, manca `totale_con_iva_eur`, manca `percentuale`, manca `aliquota_iva`, `valido_fino_al` diventa un intero, il commento dell'approvazione non è più obbligatorio, la firma non dichiara più il 409, `X-Utente-Email` non è più richiesta, sparisce `elencoAnomalie`. **Tutti e dieci sono stati rilevati**, ognuno con almeno un controllo che diventa rosso.
5. **Stabile.** La prova normale ripetuta 15 volte di fila: 15 verdi, 0 rosse. Gli elenchi di Prism hanno lunghezza casuale, quindi era la cosa da guardare.
6. **Su Linux, come Azure.** `bash prova.sh` (immagine `node:24`, Node 24.22.2, `npm ci` dal `package-lock.json`): **26 su 26**. E `bash prova.sh --difetti`: prova verde, poi **tutti e dieci i difetti rilevati**, con gli stessi controlli rossi che su Windows.
7. **Il pacchetto che andrà su Azure.** `bash pubblica.sh pacchetto` ha costruito `dist/finta.zip` (14 MB, con `node_modules` e la copia della specifica). L'ho scompattato in un contenitore `node:24` pulito, con `PORT=8080` e senza `HOST` e il comando `node avvia.mjs`, come lo vedrà l'app su Azure: ha usato la specifica copiata (`/home/site/wwwroot/specifica/…`), ha ascoltato su `0.0.0.0:8080`, e `node prova.mjs http://127.0.0.1:18080` dal mio computer ha dato **26 su 26**.
8. **Le opzioni dell'Azure CLI** (versione 2.92.0 nell'immagine) usate da `pubblica.sh` esistono: `--startup-file`, `--https-only`, `--use-device-code`, `--tenant`, `webapp deploy --type zip`. Senza accesso lo script si ferma al primo comando con «Please run 'az login'».

**Misurato, non copiato dalla task.** Su 100 chiamate a `GET /api/listino`, 15 avevano `voci` vuoto; su 100 chiamate a `creaPreventivo`, 18 avevano `righe` vuote. Le dodici operazioni sono state contate dalla specifica, non dalla task.

## Cosa ho deciso

- **Prism fisso a 5.16.0** (ultima versione sul registro npm l'8/11/2026; vuole Node ≥ 24.18). `--save-exact` perché l'API finta non cambi senza che nessuno se ne accorga.
- **Modalità dinamica sulla specifica vera.** I dati sono quelli inventati da Prism dagli schemi: la specifica non ha esempi e non l'ho cambiata. Costo: valori senza senso, elenchi a volte vuoti, errori con testo casuale (tabella nel `LEGGIMI.md`). La modalità statica avrebbe dato valori fissi, ma la task e Firas hanno chiesto la dinamica.
- **Il pacchetto per Azure ha `node_modules` dentro**, costruito su Linux. Sia la documentazione di App Service sia l'Azure CLI avvertono che lo zip non compila niente da solo (serve `SCM_DO_BUILD_DURING_DEPLOYMENT=true`), e Prism è una dipendenza di sviluppo: preferisco un pacchetto che ho già provato a una compilazione su Azure che non posso provare da qui.
- **Si pubblica con `az webapp deploy` in un contenitore Docker**, non con la pagina «Zip Push Deploy» di Kudu: la documentazione dice che quella pagina non funziona su App Service per Linux. Non uso «Deployment Center» con GitHub: per configurare l'identità serve il permesso `Microsoft.Authorization/roleAssignments/write`, che il ruolo Collaboratore non ha (documentazione di App Service, «Continuous deployment»), e in più commetterebbe un file di flusso nel repository.
- **La specifica viaggia nel pacchetto come copia fatta al momento**, mai salvata nel repository: su Azure `api/specifica/` non c'è e una copia fissa nel repository potrebbe invecchiare. `avvia.mjs` usa la copia solo se c'è, altrimenti la specifica di `api/specifica/`.
- **Le credenziali di Azure non passano da me né dai file.** `pubblica.sh accedi` usa l'accesso con codice: scrivi tu il codice e l'account nel browser, il token resta in un volume di Docker che `pubblica.sh esci` cancella.
- **Se l'invito di Albert non funziona, mi fermo.** Non ho creato account né cercato altri posti; il piano B (Render più Neon) lo decide Firas.

## Cosa resta aperto

1. **Pubblicare.** Serve l'invito di Albert (decisione del 5/11), l'app `<nome>-finta` creata nel portale sul piano F1 già esistente, poi i tre comandi di `pubblica.sh`. Non ho potuto provare dal vivo `accedi`, `config set`, `update` e `deploy`: so che le opzioni esistono, non so se il tuo account ospite le accetta. Va scritto l'indirizzo nel `LEGGIMI.md` (sezione «Indirizzo»), che oggi dice «da pubblicare».
2. **Prova sull'indirizzo pubblicato**: `node prova.mjs https://<nome>-finta.azurewebsites.net` deve dare 27 su 27 (26 più il controllo dell'HTTPS). Poi **Andrea Comin** la chiama dal suo computer. Solo allora si spunta la casella di M3 - T6, con la data vera.
3. **Il `409` «Preventivo scaduto» non può uscire dall'API finta.** Prism genera il testo a caso perché la specifica non ha esempi, e non si cambia la specifica per il mock. Nemmeno il codice `409` si raggiunge dal connector: lo dà solo con `Prefer: code=409` o `?__code=409`, che il connector non può aggiungere. Dal connector si provano 200, 201 e 422; il 409 con `curl` o Postman. Il testo vero lo controlla l'API vera (M3 - T8, T9).
4. **Elenchi a volte vuoti e dati senza senso**: Andrea Comin deve saperlo (è nel `LEGGIMI.md`) o penserà che il connector sbagli. Ogni voce del listino ha sia il prezzo sia la percentuale, mentre l'API vera darà solo uno dei due.
5. **La versione di Node su Azure.** Prism chiede 24.18 o successivo. Non so quale patch di «Node 24 LTS» abbia App Service: se è più vecchia, `npm` avvisa e Prism potrebbe non partire. Lo si vede al primo avvio, nel flusso di log.
6. **`npm audit`**: 8 avvisi (7 alti, 1 moderato) nelle dipendenze di Prism (`lodash`, `uuid`, `@faker-js/faker`, `postman-collection`, pacchetti di Stoplight). La correzione che propone npm è scendere a Prism 5.6.0 e non l'ho fatta. L'API finta è pubblica senza controllo delle chiavi e senza dati veri.
7. **Livello gratuito F1**: nessun «Always On» (prima chiamata lenta dopo una pausa), 60 minuti di CPU al giorno. Chiunque conosca l'indirizzo può consumarli.
8. **Spegnerla.** L'API finta non deve restare online dopo lo sviluppo senza dirlo: quando arriva l'API vera (M3 - T8, T9) si decide se tenerla come piano B del SAL 2 o cancellare l'app.
9. **`docs/lavoro-svolto/M1/operazioni-api.md`** non è stato toccato (come dice la decisione dell'1.1.0); l'API finta segue la specifica, non quel documento.

## Fonti (consultate l'8/11/2026)

- Prism, documentazione ufficiale (`docs/getting-started/03-cli.md`, `docs/guides/06-errors.md`, FAQ del README): `-d`, `-h 0.0.0.0` per Docker, `Prefer: code=…` e `?__code=…`, il `422` generato dalla validazione della richiesta, il `401` quando manca una chiave di sicurezza. <https://github.com/stoplightio/prism>
- Registro npm, `@stoplight/prism-cli`: versione 5.16.0, `engines.node` ≥ 24.18.0 (`npm view`).
- App Service, Node.js su Linux (porta dalla variabile `PORT`, comando di avvio, build automation): <https://learn.microsoft.com/en-us/azure/app-service/configure-language-nodejs>
- App Service, distribuzione con zip (senza build automation lo zip si esegue com'è; la pagina «Zip Push Deploy» di Kudu non funziona su Linux): <https://learn.microsoft.com/en-us/azure/app-service/deploy-zip>
- App Service, distribuzione continua (permessi per l'identità di GitHub Actions): <https://learn.microsoft.com/en-us/azure/app-service/deploy-continuous-deployment>
- Domande frequenti su App Service per Linux (porta nei contenitori integrati): <https://learn.microsoft.com/en-us/troubleshoot/azure/app-service/faqs-app-service-linux-new>
- Azure CLI 2.92.0 (`az webapp deploy --help`, `az webapp config set --help`, `az webapp update --help`, `az login --help`), dall'immagine `mcr.microsoft.com/azure-cli`.
