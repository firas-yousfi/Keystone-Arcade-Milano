# M2 - T14 · Accesso per espositore e minori

Autore: Alessio Bonina (BID). Data: 20/11/2026.

Ogni espositore vede nel database solo le visite del suo stand, e i dati dei minori non compaiono in nessuna vista esposta. La regola sta nel database e non dipende dall'API. È nella migrazione `db/migrazioni/V016__accesso_espositore.sql`, che cambia lo schema dopo il congelamento del 6/11 e ha avuto il sì di Firas (applicata su Azure il 20/11/2026). La prova è `db/prove/isolamento.sql`.

## Cosa ho fatto

- Uno schema nuovo, `portale`, con una sola vista: `portale.visite_mio_stand` (edizione, stand, data, ora, scansioni, origine). Sono i conteggi orari di `pulito.visita_oraria` degli stand che l'espositore ha nei suoi contratti non annullati.
- Un ruolo di gruppo `ruolo_espositore` (senza login), che ha il permesso di leggere solo quella vista e nient'altro.
- Una tabella `accesso.ruolo_database_espositore` che dice quale ruolo del database è di quale espositore (`espositore_esp011` → `ESP011`). La vista cerca qui il ruolo con cui è collegato chi la legge.
- Un ruolo del database per ogni espositore, membro di `ruolo_espositore`. Le righe e i ruoli non sono nella migrazione (i ruoli esistono per tutto il server e non si scrivono i nomi degli espositori veri nei file): li crea chi prepara il portale, come qui sotto.

```sql
CREATE ROLE espositore_esp011 LOGIN PASSWORD '…' IN ROLE ruolo_espositore;
INSERT INTO accesso.ruolo_database_espositore (nome_ruolo, id_espositore) VALUES ('espositore_esp011', 'ESP011');
```

## Il meccanismo scelto e perché

Ho scelto **una vista filtrata con un ruolo del database per espositore**, non la sicurezza a livello di riga (RLS) di PostgreSQL. Ho letto la documentazione ufficiale («Row Security Policies», «CREATE VIEW» e «Rules and Privileges» su postgresql.org). I motivi:

1. **Nessun accesso alle tabelle.** La task vieta di dare agli espositori l'accesso a tabelle. Con la RLS il ruolo dell'espositore dovrebbe avere `SELECT` su `pulito.visita_oraria` e la sola policy decide quali righe vede: se una policy salta per un errore, legge tutta la tabella. Con la vista il ruolo non ha nessun permesso sulle tabelle: se il filtro della vista salta, per le tabelle resta «permesso negato». Lo dimostra la prova (sezione 5 e 6).
2. **Il proprietario salta la RLS.** Secondo la documentazione il proprietario di una tabella e i superutenti (o chi ha `BYPASSRLS`) non sono soggetti alle policy, a meno di `FORCE ROW LEVEL SECURITY` (che i superutenti saltano comunque). Chi carica i dati è il proprietario: sarebbe un'altra cosa da tenere sotto controllo. Con una vista il proprietario legge le tabelle con i suoi permessi e non c'è niente da forzare.
3. **Il ruolo con cui sei collegato non si può cambiare.** La vista riconosce l'espositore da `current_user` (la documentazione dice che dentro una vista restituisce chi interroga, non il proprietario). Un filtro basato su un parametro di sessione (`SET app.espositore = 'ESP011'`) sarebbe stato più comodo per un'API che usa un solo accesso, ma chiunque sia collegato può cambiare il proprio parametro e leggere l'espositore che vuole.

Il prezzo è un ruolo per espositore (135 nel 2025): è la strada che lascia il database a rifiutare davvero. L'alternativa più leggera (un solo ruolo e un parametro di sessione, impostato dall'API) lascerebbe l'isolamento a carico dell'API, che la task vieta.

**`security_barrier`.** La vista è dichiarata `WITH (security_barrier = true)`. La documentazione («Rules and Privileges») spiega che senza questa opzione il pianificatore può far girare prima del filtro una funzione scelta da chi interroga, che vedrebbe anche le righe degli altri. Ho verificato che è vero qui: con `security_barrier` spento una funzione temporanea scritta dall'espositore A, a costo bassissimo e con il pianificatore spinto a leggere prima le visite, ha visto 5 valori di altri stand (100, 200 e 99 inclusi); con l'opzione accesa ne ha visti zero. È un caso della prova.

## Cosa è protetto

| Cosa | Come |
|---|---|
| Visite degli stand degli altri | La vista restituisce zero righe. Anche con la domanda diretta (`WHERE codice_stand = '…'` di un altro stand) e con una funzione scritta apposta |
| Stand di un contratto annullato | Non compaiono: contano solo i contratti non annullati |
| Un ruolo di espositore senza riga in `ruolo_database_espositore`, o chi non è un espositore | Zero righe |
| Tabelle, `kpi`, `grezzo`, `quarantena`, `accesso` | «permesso negato». `ruolo_espositore` non ha nessun permesso su tabelle o viste a parte quella, né su altri schemi |
| Scrivere | Nessun permesso di scrittura; la vista non è nemmeno modificabile |
| Diventare un altro ruolo | `ruolo_espositore` non è membro di nessun altro ruolo: non può diventare l'altro espositore, l'API o l'analisi |

**Minori e dati personali.** Le visite sono conteggi anonimi per stand e ora: la vista non ha nessuna colonna su persone. La prova controlla anche tutte le viste degli schemi `portale` e `kpi` (le uniche esposte: gli espositori leggono `portale`, Power BI e l'API leggono `kpi`) e fallisce se una colonna ha un nome come `email`, `nome`, `referente`, `fascia`, `provincia`, `minore`, `nascita`, `password` o `telefono` (l'unica eccezione è `nome_padiglione`, che è il padiglione). Oggi non ce n'è nessuna. I contatti 2025 sono in `pulito.contatto` senza e-mail e senza i 14–17 (che stanno solo in quarantena, M2 - T12) e escono solo aggregati per stand nel costo per contatto (M2 - T13).

## Come l'ho provato

Su un database PostgreSQL 16 ricreato da zero con V001–V016 e i dati veri caricati dagli adattatori.

- **`db/prove/isolamento.sql`** (nessun errore e «TUTTE LE PROVE SONO RIUSCITE» in fondo = l'isolamento regge). Crea dentro una transazione due espositori d'esempio (`ESP9001` con lo stand P1-Z91, `ESP9002` con P1-Z92, più un contratto annullato su P1-Z93; visite inventate) e tre ruoli, e alla fine fa `ROLLBACK`: non usa nessun espositore vero e non lascia niente nel database. 32 controlli: A vede solo le sue 3 righe (15 visite); A chiede lo stand di B e ottiene 0 righe; B all'inverso (2 righe, 300 visite); un ruolo non collegato vede 0; una funzione di A non vede le righe di B; 16 operazioni negate (tabelle e scrittura) e la verifica che A non possa diventare un altro ruolo; nessun permesso a `ruolo_espositore` fuori dalla vista; nessuna colonna personale nelle viste esposte.
- **Difetti rimessi** (ognuno in una transazione poi annullata, e la prova li ha visti tutti): la vista senza il filtro sul ruolo (A trova 2.456 righe invece di 3); un `GRANT SELECT` sulla tabella delle visite (`ruolo_espositore ha permessi su: pulito.visita_oraria`); una vista in `kpi` con una colonna `email`; il filtro senza l'esclusione dei contratti annullati (A trova 4 righe invece di 3); `security_barrier` spento (la funzione di A vede 5 valori che non sono suoi). Senza difetti la prova passa.
- **Collegamento vero.** Con un ruolo di login creato per l'occasione e collegato all'espositore dello stand P1-A12 (poi cancellato) ho aperto una sessione vera: la vista dà 30 righe e 1.005 visite, uguali alle visite di quello stand nella tabella; per gli altri stand 0 righe; `SELECT` su `pulito.visita_oraria` dà «permission denied for schema pulito»; `SET ROLE ruolo_api` dà «permission denied to set role».
- Non provato su Azure (V011, V014, V015 e V016 ci sono dal 20/11/2026, ma la prova non è stata eseguita lì) né sul database di Firas e di Andrea. Su Azure l'amministratore non è superutente: la prova usa `GRANT … TO CURRENT_USER` per poter assumere i ruoli, ma non l'ho potuta eseguire lì.

## Cosa ho deciso

- Schema `portale` a parte, e non `kpi`: i privilegi di default di V007 danno a Power BI e all'API la lettura di tutto ciò che nasce in `kpi`, e questa vista deve restare riservata.
- Una riga per ruolo, un ruolo per espositore (`UNIQUE` su `id_espositore`).
- La vista mostra anche `origine`: nel portale le visite del simulatore (demo) si distinguono da quelle vere.
- Non ho deciso la soglia dei minori (14 o 18 anni): resta ASSUNZIONE in attesa di D7. Questa task non la usa.

## Cosa resta aperto

1. **V016** (schema congelato): Firas ha dato il sì e l'ho applicata su Azure il 20/11/2026.
2. **Come si collega il portale.** L'isolamento nel database vale per chi si collega con un ruolo di espositore. Se il portale passa dall'API, che si collega con `ruolo_api` (legge tutto), la regola 2 della matrice (M1 - T3) è rispettata solo se l'API passa all'espositore con `SET ROLE espositore_…` per ogni richiesta (richiede di dare a `ruolo_api` l'appartenenza a quei ruoli, non fatto qui) oppure applica lei il filtro: la regola 1 della matrice e le prove di M8 - T5 restano necessarie. Decidono M7 - T3 e M7 - T7 con Vincenzo.
3. **Chi crea i ruoli.** I 135 ruoli e le righe di `accesso.ruolo_database_espositore` vanno creati con uno script, con password non scritte nel repository. Non l'ho scritto (non è nella task).
4. **Minori nelle tabelle che l'API legge.** Nessuna vista esposta ha dati di minori, ma `ruolo_api` legge ancora `pulito.biglietto` (`fascia_eta`, `provincia`, `trattato_come_minore`), `pulito.contatto` e `grezzo.contatti_2025` (fascia e provincia, senza e-mail). La regola «nessun dato di un titolare minore esce» (matrice, regola 6) oggi è garantita solo dall'API. Si potrebbe togliere a `ruolo_api` la lettura di queste colonne: non l'ho fatto perché può rompere una lettura dell'API di M7 - T3 e serve la decisione di Firas.
5. **Classifica.** Il passaporto non si realizza (risposta del cliente del 5/11): non c'è nessuna classifica da proteggere e non ho scritto nessuna vista per la posizione.
6. **Contatti per stand.** L'espositore non vede il numero di contatti del suo stand (matrice, riga 19, ASSUNZIONE): se serve nel portale va aggiunta una colonna o una vista, con il sì di Firas.
7. **I conteggi dei dati reali** (`origine = 'reale'`) e del simulatore sono nella stessa vista: se il portale deve mostrare solo i reali basta filtrare.
8. **`TEMP` a tutti.** Di default ogni ruolo può creare tabelle e funzioni temporanee nel database (permesso di `PUBLIC`). Non è un problema per l'isolamento (lo dimostra la prova con la funzione temporanea) ma è l'unico modo in cui un espositore può scrivere qualcosa; si può togliere con `REVOKE TEMPORARY ON DATABASE … FROM PUBLIC`, che però vale per tutti i ruoli e non l'ho toccato.
