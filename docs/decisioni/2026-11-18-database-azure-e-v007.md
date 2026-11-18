# Database condiviso su Azure e correzione di V007

Deciso il 18/11/2026. Firas Yousfi ha detto di correggere `V007` «in modo da avere sempre tutto allineato e corretto» (comunicato da Andrea Asselle). Stato: `[DECISO]`. Persone, ore e date delle task non cambiano.

Completa `docs/decisioni/2026-11-02-hosting-dell-api-e-del-database.md` e `docs/decisioni/2026-11-16-regione-e-pubblicazione-dell-api-vera.md`, che non si riscrivono: quest'ultima lasciava il database «non deciso» (sezione 4). Qui si scrive cosa è stato creato e cosa è cambiato in `V007`.

## 1. Cosa è stato creato (18/11/2026)

- **Server:** Azure Database for PostgreSQL Flexible Server `arcade-keystone-pg`, nel resource group `arcade-keystone` (abbonamento Azure for Students di Albert), regione Norway East come l'API, PostgreSQL 18, Burstable `Standard_B1ms`, 32 GiB. Indirizzo `arcade-keystone-pg.postgres.database.azure.com`, porta 5432, SSL obbligatorio. Database `arcade`, amministratore `arcade_admin`. Le password non sono nel repository: stanno in `db/.env` di chi lavora e nello spazio del Cloud Shell, e si danno in privato.
- **Firewall:** i servizi Azure e tre indirizzi della scuola (`ip-andrea`, `ip-albert`, `ip-scuola-3`). La rete della scuola esce su internet con almeno tre indirizzi: con uno solo aperto il collegamento andava in timeout una volta su cinque; con tutti e tre aperti è riuscito 10 volte su 10. Da casa o da un'altra rete serve una regola per ogni indirizzo, e le regole per i computer del BID si aggiungono su richiesta.
- **L'API vera** è pubblicata da Andrea Comin sull'App Service `arcade-keystone-vera` (Norway East) e si collega al database con `ruolo_api`. La password di `ruolo_api` nell'App Service non coincideva con quella del database (HTTP 500 nelle prime chiamate): il 18/11 Andrea Asselle l'ha reimpostata e l'app è stata riavviata. Le prove del connettore sull'API vera sono in `docs/lavoro-svolto/M3/connettore-prove.md`.
- **Permessi su `arcade-keystone`:** Owner ad Albert e ad Andrea Asselle, Contributor agli altri. Vanno assegnati da riga di comando (`az role assignment create`): dal portale l'assegnazione di un ruolo a Andrea Comin falliva con «The Role assignment already exists» senza comparire nell'elenco.

## 2. Migrazioni applicate

Da Cloud Shell con `psql`, perché l'Azure CLI da Docker è bloccata dalla policy dell'istituto e da Docker la porta 5432 non si raggiungeva: `V001`–`V006`, `V007` (nella forma corretta qui sotto), `V008`–`V010`, e `V011` dopo il sì di Firas. Verifica con `ruolo_analisi`: legge le quattro viste di `kpi` e non legge `pulito.biglietto` né `commerciale.contratto` (`permission denied`, codice 42501). Dopo il 18/11 sera Vincenzo Angellotti ha applicato anche `V012` (M2 - T12) e `V013` (M2 - T16), come racconta `docs/lavoro-svolto/M2/caricamento-su-azure.md`.

I dati sono stati caricati il 18/11 con gli adattatori, nell'ordine biglietteria, tornelli, commerciale: biglietteria e tornelli da Vincenzo Angellotti, il commerciale lanciato da Andrea Asselle quando i tornelli erano pronti, visite e contatti 2025 da Vincenzo Angellotti dopo `V012`. Le quattro viste KPI di `V011` danno i valori attesi (visitatori unici 41.434 e 49.441, presenze 45.670 e 54.619, saturazione 66,1% e 70,8%, ricavo per m² 159,15 € e 170,79 €), controllati in sola lettura con `ruolo_analisi`.

Le prove di M3 - T10 hanno creato quattro contratti 2026 di prova (`C2026-0002` … `C2026-0005`): la sera del 18/11 sono stati cancellati dal database condiviso, che ora ha di nuovo i 198 contratti storici (88 del 2024 e 110 del 2025). Il database e l'API vera sono tutti e due in Norway East.

## 3. La correzione di V007

- **Il problema.** Le due righe `ALTER ROLE … WITH LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE PASSWORD …` su Azure danno `permission denied to alter role`: l'amministratore di Azure non è superutente e PostgreSQL rifiuta anche `NOSUPERUSER` a chi non lo è.
- **La correzione.** Le tre parole sono tolte: `ALTER ROLE … WITH LOGIN PASSWORD …`. Un ruolo creato con `CREATE ROLE … LOGIN` le ha già spente, quindi il risultato è lo stesso. Il commento in testa al file dice il perché.
- **Cosa si perde.** Se un ruolo con quel nome esistesse già con poteri in più, la migrazione non li toglierebbe più. Non succede nei nostri database: i ruoli li crea questo file.
- **Eccezione dichiarata.** `V008` scrive che `V001`–`V007` non si riscrivono. Qui si fa per istruzione esplicita di Firas, e non cambia lo schema: le istruzioni SQL sono le stesse applicate su Azure.
- **Come è stata provata.** (1) PostgreSQL 18 vuoto e temporaneo in Docker, con amministratore superutente: `V001`–`V011` si applicano in ordine senza errori, `V007` si può rilanciare, e `ruolo_analisi` e `ruolo_api` hanno `rolsuper`, `rolcreatedb` e `rolcreaterole` a falso. (2) Le istruzioni SQL del file corretto sono identiche a quelle applicate su Azure (confronto senza i commenti).

## 4. Scelte dichiarate

- **Password dell'amministratore.** La password di `arcade_admin` resta di 8 caratteri, per scelta di Andrea Asselle (18/11/2026). Il server è raggiungibile da internet, ma solo dai servizi Azure e dagli indirizzi aperti nel firewall, e i dati sono inventati e il repository è privato. Il rischio è accettato e dichiarato qui; se qualcuno vuole una password più lunga, si cambia con `az postgres flexible-server update --admin-password` e si aggiorna `DB_PASSWORD_AMMINISTRATORE` di chi carica i dati.
- **Accesso da tutti i servizi Azure.** La regola `AllowAllAzureServicesAndResourcesWithinAzureIps` (indirizzo `0.0.0.0`) è attiva dalla creazione del server e resta così, per scelta di Andrea Asselle (18/11/2026): serve all'API pubblicata su App Service, i cui indirizzi in uscita cambiano. Apre il server ai servizi Azure anche di altri abbonamenti; per entrare servono comunque utente e password. Se si vuole restringerla, si aprono solo gli indirizzi in uscita dell'App Service o si collega l'API al database con una rete privata.

## 5. Cosa resta aperto

1. **`V013` su Azure**: l'ha applicata Vincenzo Angellotti, ma `qualita.riepilogo_fonti` e `qualita.rapporto` aspettano ancora il sì di Firas (`docs/lavoro-svolto/M2/rapporto-qualita.md`, punto 2).
2. **Gratuito per 12 mesi**: non verificato per questo server. Il credito di Albert resta il paracadute; il controllo è in «Gestione costi».
