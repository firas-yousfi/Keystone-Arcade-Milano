# Database condiviso su Azure e correzione di V007

Deciso il 18/11/2026. Firas Yousfi ha detto di correggere `V007` «in modo da avere sempre tutto allineato e corretto» (comunicato da Andrea Asselle). Stato: `[DECISO]`. Persone, ore e date delle task non cambiano.

Completa `docs/decisioni/2026-11-02-hosting-dell-api-e-del-database.md` e `docs/decisioni/2026-11-16-regione-e-pubblicazione-dell-api-vera.md`, che non si riscrivono: quest'ultima lasciava il database «non deciso» (sezione 4). Qui si scrive cosa è stato creato e cosa è cambiato in `V007`.

## 1. Cosa è stato creato (18/11/2026)

- **Server:** Azure Database for PostgreSQL Flexible Server `arcade-keystone-pg`, nel resource group `arcade-keystone` (abbonamento Azure for Students di Albert), regione Norway East come l'API, PostgreSQL 18, Burstable `Standard_B1ms`, 32 GiB. Indirizzo `arcade-keystone-pg.postgres.database.azure.com`, porta 5432, SSL obbligatorio. Database `arcade`, amministratore `arcade_admin`. Le password non sono nel repository: stanno in `db/.env` di chi lavora e nello spazio del Cloud Shell, e si danno in privato.
- **Firewall:** i servizi Azure e tre indirizzi della scuola (`ip-andrea`, `ip-albert`, `ip-scuola-3`). La rete della scuola esce su internet con almeno tre indirizzi: con uno solo aperto il collegamento andava in timeout una volta su cinque; con tutti e tre aperti è riuscito 10 volte su 10. Da casa o da un'altra rete serve una regola per ogni indirizzo.
- **Permessi su `arcade-keystone`:** Owner ad Albert e ad Andrea Asselle, Contributor agli altri. Vanno assegnati da riga di comando (`az role assignment create`): dal portale l'assegnazione di un ruolo a Andrea Comin falliva con «The Role assignment already exists» senza comparire nell'elenco.

## 2. Migrazioni applicate

Da Cloud Shell con `psql`, perché l'Azure CLI da Docker è bloccata dalla policy dell'istituto e da Docker la porta 5432 non si raggiungeva: `V001`–`V006`, `V007` (nella forma corretta qui sotto), `V008`–`V010`, e `V011` dopo il sì di Firas. Verifica con `ruolo_analisi`: legge le quattro viste di `kpi` (vuote) e non legge `pulito.biglietto` né `commerciale.contratto` (`permission denied`, codice 42501). Il database è vuoto: nessun dato è stato caricato.

## 3. La correzione di V007

- **Il problema.** Le due righe `ALTER ROLE … WITH LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE PASSWORD …` su Azure danno `permission denied to alter role`: l'amministratore di Azure non è superutente e PostgreSQL rifiuta anche `NOSUPERUSER` a chi non lo è.
- **La correzione.** Le tre parole sono tolte: `ALTER ROLE … WITH LOGIN PASSWORD …`. Un ruolo creato con `CREATE ROLE … LOGIN` le ha già spente, quindi il risultato è lo stesso. Il commento in testa al file dice il perché.
- **Cosa si perde.** Se un ruolo con quel nome esistesse già con poteri in più, la migrazione non li toglierebbe più. Non succede nei nostri database: i ruoli li crea questo file.
- **Eccezione dichiarata.** `V008` scrive che `V001`–`V007` non si riscrivono. Qui si fa per istruzione esplicita di Firas, e non cambia lo schema: le istruzioni SQL sono le stesse applicate su Azure.
- **Come è stata provata.** (1) PostgreSQL 18 vuoto e temporaneo in Docker, con amministratore superutente: `V001`–`V011` si applicano in ordine senza errori, `V007` si può rilanciare, e `ruolo_analisi` e `ruolo_api` hanno `rolsuper`, `rolcreatedb` e `rolcreaterole` a falso. (2) Le istruzioni SQL del file corretto sono identiche a quelle applicate su Azure (confronto senza i commenti).

## 4. Cosa resta aperto

1. **Caricamento dei dati**: lo fa il BID con gli adattatori. Il collegamento con `PGSSLMODE=require` funziona (provato con `caricamento/comune/database.mjs`); se serve, l'SSL si può scrivere nel file.
2. **Password di `arcade_admin`**: oggi è di 8 caratteri, per scelta di Andrea Asselle. Da cambiare quando il caricamento è finito.
3. **«Allow public access from any Azure service»**: apre il server ai servizi Azure di altri abbonamenti, non solo ai nostri (lo segnala Albert). Serve all'API pubblicata su App Service; da riconsiderare con Firas.
4. **Regione**: Norway East è nello Spazio economico europeo ma non nell'UE (decisione del 16/11).
5. **Gratuito per 12 mesi**: non verificato per questo server. Il credito di Albert resta il paracadute; il controllo è in «Gestione costi».
