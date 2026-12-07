# API di ARCADE Milano

L'API Spring Boot è l'unico ingresso ai dati per le app (Power Apps, flussi, pagine web). Ha il controllo dell'accesso, con le due strade per entrare (il connector con la chiave e il login web con email e password: M7 - T3), le prime quattro operazioni di lettura (M3 - T8) e le cinque operazioni di vendita (M3 - T9). Il contratto è la specifica OpenAPI 2.0 congelata, `api/specifica/arcade-openapi-2.0.json` (versione 1.3.0).

## Versioni

| Cosa | Versione | Perché |
|---|---|---|
| Java | 25 (LTS), Eclipse Temurin | L'ultima LTS offerta da Spring Initializr (la 17 e la 21 sono le precedenti). Spring Boot 4.1 vuole Java 17 o successivo, fino al 26 |
| Spring Boot | 4.1.2 | L'ultima versione stabile offerta da start.spring.io il 6/11/2026 (la task citava la 4.1.0) |
| Maven | 3.10.0, con il Maven Wrapper (`mvnw`) | È quella del wrapper generato da Spring Initializr; Spring Boot vuole Maven 3.6.3 o successivo |
| Database | PostgreSQL 18, quello di `db/` | Schema v1 (`db/migrazioni/V001`–`V008`) |

Accesso al database con **JDBC** (`JdbcClient`) e non con JPA: lo schema lo scrivono le migrazioni SQL di `db/`, non l'applicazione, e queste quattro operazioni sono letture con join e calcoli in SQL (lo stato di uno stand, i pacchetti venduti). Con JPA avremmo scritto entità che ripetono lo schema senza guadagnarci niente.

## Come si avvia

Serve solo Docker (acceso) e `db/.env` (vedi `db/LEGGIMI.md`). Java e Maven girano dentro un contenitore: sul computer non si installa niente. Dalla cartella `api/arcade/`:

```
bash avvia.sh
```

Accende il database di `db/` se è spento, scrive una chiave del connector e una dei varchi per questa esecuzione (o usa `ARCADE_CHIAVE_API` e `ARCADE_CHIAVE_VARCHI` se le hai esportate) e avvia l'API su `http://localhost:8080`, raggiungibile solo da questo computer. Si ferma con Ctrl+C. Poi, da un altro terminale:

```
curl -s -H 'X-Api-Key: <la chiave scritta da avvia.sh>' -H 'X-Utente-Email: <email di un utente di accesso.utente>' http://localhost:8080/api/listino | head -c 300
```

Gli utenti stanno in `accesso.utente` (i quattro ruoli sono già in `accesso.ruolo`). Il primo amministratore si crea con `bash crea-utente.sh` (vedi «Il login web»); gli altri utenti si aggiungono dalla pagina Gestione. Amministratore e commerciale entrano dal connector con la chiave e la loro email, la password serve solo per il web. Gli utenti per la demo li prepara M8 - T11.

### Variabili d'ambiente

| Variabile | Cosa è | Se manca |
|---|---|---|
| `ARCADE_CHIAVE_API` | La chiave condivisa del connector (header `X-Api-Key`) | L'API non parte |
| `ARCADE_CHIAVE_VARCHI` | La chiave dei varchi e del simulatore per `POST /api/ingressi` (header `X-Api-Key`), diversa da quella del connector | L'API non parte (e non parte se le due chiavi sono uguali) |
| `ARCADE_DB_PASSWORD` | La password di `ruolo_api` nel database | L'API non parte |
| `ARCADE_DB_URL` | Indirizzo JDBC del database | `jdbc:postgresql://localhost:5432/arcade` |
| `ARCADE_DB_UTENTE` | Utente del database | `ruolo_api` (quello con i permessi pensati per l'API, `db/migrazioni/V007`) |
| `ARCADE_PASSWORD_COSTO` | Costo di bcrypt per le password nuove (da 4 a 16): ogni punto in più raddoppia il tempo di un controllo | 12 |
| `ARCADE_COOKIE_SICURO` | `true`: i cookie viaggiano solo su HTTPS. Si mette `false` solo per provare in locale su `http` | `true` |
| `ARCADE_SESSIONE_DURATA` | Durata di una sessione del login web dall'ultima richiesta (per esempio `12h`) | `12h` |
| `ARCADE_FINESTRA_DOPPIE_SECONDI` | La finestra delle doppie letture ai varchi (Q-TOR-09), la stessa dell'adattatore dei tornelli | 10 |
| `ARCADE_CAPIENZE_PROVVISORIE` | `true` solo se le capienze tornano provvisorie: dal 26/11 sono ufficiali (`capienze_provvisorie` di `GET /api/presenze`) | `false` |

Chiavi e password non hanno un valore predefinito e non stanno mai nel repository. Le legge `ProprietaArcade`, che rifiuta il valore vuoto. `avvia.sh` passa all'API le ultime cinque della tabella se le hai esportate; con `ARCADE_DB_BASE=nome` usa un altro database. Il pacchetto si costruisce dal repository intero: le regole dei tornelli arrivano da `caricamento/tornelli/sql/03-regole.sql` (vedi `pom.xml`) e senza quel file l'API non parte. Per provare il login web con `curl` su `http://localhost` serve `ARCADE_COOKIE_SICURO=false bash avvia.sh`: un cookie «solo HTTPS» su `http` non viene rimandato.

## Come si provano i test

```
bash prova.sh
```

È il `./mvnw test` della task, dentro Docker. Accende il database di `db/` se serve, crea un database di prova `arcade_test` con le migrazioni, lancia i test con una chiave casuale e alla fine cancella `arcade_test`: il database `arcade` non si tocca. Argomenti in più vanno a Maven (`bash prova.sh -Dtest=ListinoTest`). Le librerie scaricate stanno in un volume di Docker, `arcade-m2`, che si cancella con `docker volume rm arcade-m2`.

I test sono di questi tipi, tutti su un database vero:
- **Accesso del connector** (`AccessoTest`): senza chiave 401; con la chiave sbagliata 401 (senza interrogare il database); con la chiave giusta ma senza email 401; con un'email sconosciuta, disattivata o di staff o di un espositore 403.
- **Login web** (`LoginWebTest`, `PasswordWebTest`, `RuoliWebTest`, `PagineStaticheTest`): login giusto, password sbagliata, utente sconosciuto o disattivato, impronte senza bcrypt rifiutate, token CSRF, identificatore di sessione che cambia al login, uscita, nessuna sessione per le chiamate del connector, password temporanea e cambio della password, la matrice dei ruoli (l'espositore A che chiede gli stand riceve 403), pagine statiche pubbliche. Le password di prova si inventano a ogni esecuzione dei test.
- **Le quattro operazioni di lettura** (`IoTest`, `ListinoTest`, `StandTest`, `EspositoriTest`): il contenuto delle risposte su uno scenario di dati inventati (`src/test/resources/scenario.sql`), compresi i casi di un preventivo scaduto, annullato o in bozza.
- **Le operazioni di vendita** (`PreventiviTest`, `ApprovazioneTest`, `FirmaTest`, `PagamentiTest`, `ContrattiTest`, tutte sulla base `ProvaVendita`): lo scenario di base più `src/test/resources/scenario-vendite.sql` (altri due stand, il resto del listino, tre contratti 2025). Provano le cifre (il preventivo di controllo su `P1-A07`), ogni errore, la transazione (una riga che fallisce non lascia niente nel database, nemmeno l'annullamento di un preventivo scaduto), le scadenze, i ritardi e i ruoli. `CalcoloPreventivoTest` e `RegolePagamentiTest` provano i calcoli da soli, senza database.
- **Conformità alla specifica** (`ValidatoreSpecifica`): ogni risposta, anche gli errori, si controlla contro `api/specifica/arcade-openapi-2.0.json` (la 1.2.0). Il codice deve essere fra quelli dichiarati per l'operazione e ogni campo deve essere dichiarato, con il tipo giusto: un campo di troppo (per esempio un'email) o un nome sbagliato fa fallire la prova.
- **La fiera** (`IngressiTest`, `PresenzeTest`, `AffollamentoTest`, sulla base `ProvaFiera`; `LettureInRitardoTest`, `ServizioPresenzeTest` e `LivelloAffollamentoTest` senza database): la lettura rinviata, il codice sconosciuto, le regole dei tornelli anche a cavallo di due blocchi, il blocco da 1.000, le due origini, le letture in ritardo, la chiave dei varchi, le presenze e la soglia, i livelli di affollamento ai confini e chi può scegliere giorno e origine. Regole e varchi li scrive il file SQL dell'adattatore dei tornelli; i dati sono in `scenario-ingressi.sql`.
- **Configurazione** (`ConfigurazioneTest`): chiavi e password vuote, o due chiavi uguali, sono rifiutate.

I test scrivono i dati dello scenario con l'utente amministratore del database di prova (`ARCADE_TEST_ADMIN_*`), mentre l'API gira come `ruolo_api`, come in esercizio. Lo scenario comincia cancellando le tabelle: per questo si rifiuta di lavorare su un database il cui nome non finisce con `_test`.

## Le operazioni

Tutte rispondono `application/json`. Un errore ha sempre il corpo `{"errore": "testo in italiano"}`.

| Operazione | Chi può chiamarla | Cosa restituisce |
|---|---|---|
| `GET /api/io` (`chiSonoIo`) | Ogni utente noto | Nome, email, ruolo ed eventuale `id_espositore` |
| `GET /api/listino?edizione=` (`leggiListino`) | `amministratore`, `commerciale` | Parametri dell'edizione, le voci vendibili e le condizioni. Per le sponsorizzazioni anche `disponibilita`, `venduti` e `disponibili`; per le maggiorazioni la `percentuale` al posto del prezzo |
| `GET /api/stand?edizione=&padiglione=` (`elencoStand`) | `amministratore`, `commerciale` | Gli stand dell'edizione con lo stato `libero`, `in preventivo` o `venduto` e il contratto che li occupa |
| `GET /api/espositori` (`elencoEspositori`) | `amministratore`, `commerciale` | L'anagrafica: codice, ragione sociale, partita IVA, settore, città. Mai il referente né l'email |
| `POST /api/preventivi` (`creaPreventivo`) | `amministratore`, `commerciale` | `201` con il preventivo intero, salvato in una sola transazione: stato `da firmare` (sconto fino al 10%) o `in approvazione` (oltre il 10% e fino al 20%), righe, `imponibile_listino_eur`, `imponibile_eur`, `iva_eur`, `totale_con_iva_eur`, `valido_fino_al`. Il corpo ha stand, espositore, sconto ed eventuali extra e sponsorizzazioni: i totali li calcola il server |
| `GET /api/contratti?edizione=&stato=&id_espositore=&codice_stand=&id_contratto=` (`elencoContratti`) | `amministratore`, `commerciale` | Contratti e preventivi con le righe, i pagamenti, le scadenze, `in_ritardo` e `giorni_di_ritardo`. I filtri si combinano; senza filtri escono tutti, per edizione e codice |
| `POST /api/contratti/{id}/approvazione` (`registraEsitoApprovazione`) | solo `amministratore` | `200` con il contratto: `approvato` lo porta a `da firmare`, `rifiutato` lo annulla. Il commento è obbligatorio sempre |
| `POST /api/contratti/{id}/firma` (`firmaContratto`) | `amministratore`, `commerciale` | `200` con il contratto `firmato`: `data_firma` (oggi se manca), `chiusore` (l'utente che chiama) e i due pagamenti con le scadenze |
| `POST /api/contratti/{id}/pagamenti` (`registraPagamento`) | `amministratore`, `commerciale` | `201` con `{pagamento, contratto}`: la data di pagamento di un acconto o di un saldo; il contratto passa a `acconto pagato` e poi a `saldato` |
| `POST /api/ingressi` (`registraIngressi`, non è nel connector) | chi ha la chiave dei varchi | `200` con `ricevute`, `accettate`, `gia_viste` e le `scartate` con il motivo. Fino a 1.000 letture; una lettura rinviata non conta due volte. Le regole sono quelle dell'adattatore dei tornelli, lo stesso file SQL |
| `GET /api/presenze?giorno=&origine=` (`leggiPresenze`) | `amministratore`, `staff` | Le presenze stimate per padiglione con capienza e soglia, il picco e l'ora con più ingressi. Dettagli delle due operazioni: `docs/lavoro-svolto/M7/api-ingressi-e-presenze.md` |
| `GET /api/affollamento?giorno=&origine=` (pubblica, non è nel connector né nella specifica) | chiunque, anche senza accesso | Il livello di affollamento di ogni padiglione per la pagina pubblica (M9 - T22): `regolare`, `affollato`, `soglia_superata` o `non_disponibile`, con l'ora dei dati e mai un numero. Senza il ruolo di `amministratore` o `staff` sempre i dati reali di oggi (`giorno` e `origine` si ignorano); con quei ruoli come `GET /api/presenze`, e senza `giorno` vale oggi. La regola dei livelli: `docs/decisioni/2026-12-07-livelli-di-affollamento.md`; i dettagli: `docs/lavoro-svolto/M9/api-affollamento.md` |

`edizione` vale 2026 se manca (non nei filtri di `GET /api/contratti`, dove manca = tutte). Errori comuni: `401` «Non autenticato: manca la chiave o l'utente.»; `403` «Utente non riconosciuto: non ha un ruolo.» (email sconosciuta o utente disattivato) oppure «Il tuo ruolo non può fare questa operazione.»; `404` «Non c'è un listino per l'edizione 2025.» (listino), «Edizione non trovata.» e «Padiglione non trovato.» (stand), «Risorsa non trovata.» (percorso sconosciuto); `405` per un metodo non ammesso.

**Errori delle operazioni di vendita.** Hanno sempre questo ordine: prima il contratto, lo stand o l'espositore non c'è (`404`), poi i dati della richiesta non sono validi (`422`), poi la richiesta contrasta con lo stato (`409`). Un corpo che non è JSON o ha un campo del tipo sbagliato dà `422` («Il corpo della richiesta non è valido…»): le pagine web, per il cambio della password, restano sul `400`.

| Operazione | `404` | `409` | `422` |
|---|---|---|---|
| `POST /api/preventivi` | «Stand o espositore non trovato.»; «Non c'è un listino per l'edizione 2025.» | «Stand già venduto nell'edizione 2026.» (venduto, o con un preventivo ancora valido); «Sponsorizzazione esaurita: SP-STAGE disponibile 1, già venduto 1.» | «Sconto oltre il 20%: non ammesso.»; «Sconto non valido.»; «Codice voce non valido: SPAZIO-P1.» (anche area e maggiorazione, che il client non manda); «Quantità non valida.»; «Un solo allaccio elettrico per preventivo.»; «Codice voce ripetuto: EX-PASS.»; «Manca il campo obbligatorio: edizione.» (anche `codice_stand`, `id_espositore`) |
| `POST …/approvazione` | «Contratto non trovato.» | «Il preventivo non è in approvazione.»; «Preventivo scaduto» | «Il commento è obbligatorio.» (con `approvato` e con `rifiutato`); «Esito non valido: approvato o rifiutato.»; «Indirizzo dell'approvatore non valido.» |
| `POST …/firma` | «Contratto non trovato.» | «Preventivo scaduto»; «Il preventivo è in approvazione: non si può firmare.»; «Contratto già firmato.»; «Il contratto è annullato: non si può firmare.»; «Vendite chiuse: la data limite è passata.» | «Data di firma non valida.» |
| `POST …/pagamenti` | «Contratto non trovato.» | «Il contratto non è firmato.»; «Il pagamento di questo tipo è già registrato.»; «Il contratto non ha le scadenze dei pagamenti.» | «Tipo di pagamento non valido: acconto o saldo.»; «Manca la data di pagamento.»; «Data di pagamento non valida.»; «Importo non valido.» |
| `GET /api/contratti` | «Contratto non trovato.» (solo con `id_contratto`); «Edizione non trovata.» (`edizione` non numerica) | | |

### Regole di calcolo

- **Stato di uno stand.** Non è una colonna: si ricava dai contratti dell'edizione (`RegoleContratto`). Un contratto `firmato` lo rende `venduto`. Un preventivo `in approvazione` o `da firmare` lo rende `in preventivo` finché è valido, cioè per `validita_preventivo_giorni` (30) dalla data `creato_il`; dopo, lo stand torna `libero` (risposta del cliente del 5/11). `bozza` e `annullato` non occupano niente. Un preventivo senza `creato_il` non può scadere e occupa lo stand.
- **Sponsorizzazioni.** `venduti` è la somma delle quantità delle righe dei contratti che occupano il pacchetto, con la stessa regola; `disponibili` è `disponibilita` meno `venduti`.
- **Scadenza del saldo.** `primo_giorno` meno 30 giorni, calcolata e non salvata.
- **Stand per edizione.** Un'edizione ha gli stand con `attivo_dal` non dopo quell'anno.
- **Il preventivo** (`CalcoloPreventivo`). L'area è `mq` × il prezzo del padiglione dello stand (`SPAZIO-P1`, `-P2`, `-P3`); la maggiorazione è l'area × la `percentuale` della posizione (`MAGG-ANGOLO`, `-PENISOLA`, `-ISOLA`; in linea non c'è), sul solo costo dell'area; extra e sponsorizzazioni sono quantità × prezzo. Il totale a listino li somma, l'imponibile è il totale × (1 − sconto) e l'IVA è l'imponibile × l'aliquota, arrotondati a metà verso l'alto al centesimo. L'IVA si mostra a parte: contratti e pagamenti restano sull'imponibile. Il client manda solo extra e sponsorizzazioni, ognuna una volta, con quantità intera; i totali che manda non si leggono. Per lo stand `P1-A07` (144 m², angolo) con arredo base, allaccio da 6 kW e sconto 10%: 27.360 + 2.736 + 3.600 + 420 = 34.116,00 € a listino, 30.704,40 € di imponibile, 6.754,97 € di IVA.
- **I parametri non stanno nel codice.** Soglia dello sconto senza approvazione (0,10), validità del preventivo (30 giorni), aliquota IVA (0,22, da confermare) e data limite delle vendite (3/12/2026) vengono da `pulito.edizione`; prezzi, percentuali delle maggiorazioni e acconto (`COND-ACCONTO`, 0,30) da `commerciale.voce_listino`. Nel programma non c'è nessuna cifra del listino. Restano nel codice solo il tetto dello sconto (20%, lo stesso del vincolo della colonna `sconto_pct`) e i due scarti delle scadenze (15 giorni dopo la firma, 30 prima del primo giorno di fiera, in `RegolePagamenti`): l'edizione non ha colonne per questi.
- **Sconti.** Fino alla soglia (compresa) il preventivo nasce `da firmare`; oltre la soglia e fino al 20% `in approvazione` e non si può firmare finché non c'è l'approvazione; oltre il 20% non si salva (`422`).
- **Stato dei contratti.** `acconto pagato` e `saldato` non si salvano: si ricavano dalle date di `commerciale.pagamento` (`saldato` se il saldo ha la data di pagamento, altrimenti `acconto pagato` se ce l'ha l'acconto). `bozza` non si mostra mai. Un preventivo scaduto resta nel database con il suo stato finché qualcuno non lo annulla: `GET /api/contratti` lo mostra com'è scritto, e non si approva né si firma (`409` «Preventivo scaduto»).
- **Preventivo nuovo su uno stand con un contratto vecchio.** Venduto o con un preventivo ancora valido: `409`. Con un preventivo scaduto o una bozza (che non occupano niente) il preventivo nuovo li annulla, nella stessa transazione, prima di scriversi: l'indice univoco del database vale per tutti i contratti non annullati.
- **Tutto o niente.** Testata e righe di un preventivo sono una transazione. Si scrivono prima la testata e le righe e poi si conta la disponibilità delle sponsorizzazioni, comprese le righe appena scritte: se un pacchetto è esaurito la transazione si annulla e non resta niente, nemmeno l'annullamento di un preventivo scaduto. Un solo preventivo alla volta (avviso del database `pg_advisory_xact_lock`), così due preventivi sullo stesso stand o due numeri di contratto uguali non si incrociano.
- **Il numero del contratto** è il successivo dell'edizione: `C2026-0006` dopo `C2026-0005`. **`rinnovo`** è vero se lo stesso espositore ha un contratto firmato nell'edizione precedente.
- **Approvazione.** Solo l'amministratore. `approvato` porta il preventivo da `in approvazione` a `da firmare`; `rifiutato` lo annulla (`docs/decisioni/2026-11-10-preventivo-rifiutato-si-annulla.md`): lo stand torna libero e l'app ne crea uno nuovo. Il commento è obbligatorio sempre (decisione del 6/11) e si scrive con chi ha deciso (`approvato_da`: l'email del corpo, o quella di chi chiama). Dalla 1.2.0 il contratto li mostra, `approvato_da` e `commento_approvazione`, anche dopo un rifiuto (`GET /api/contratti` e la risposta dell'approvazione).
- **Firma.** Registra la data (oggi con la data di Milano se manca) e `chiusore`, l'utente che chiama. Non si firma dopo la data limite delle vendite dell'edizione (il giorno stesso sì); se la data limite è vuota non ci sono limiti. La data limite si confronta con la data di firma; le date non si confrontano con oggi.
- **Scadenze e importi.** L'acconto è il 30% dell'imponibile dopo lo sconto, il saldo è il resto. L'acconto scade 15 giorni dopo la firma, il saldo 30 giorni prima del primo giorno di fiera (18/11/2026); se l'acconto cadrebbe dopo il saldo scadono entrambi 15 giorni dopo la firma (risposta C8 del 5/11: firma il 13/11 → entrambi il 28/11). Si registrano solo le date: l'importo pagato è facoltativo. Un pagamento dopo la scadenza si registra comunque.
- **`in_ritardo`.** Vero quando la scadenza è passata e manca la data di pagamento (da sollecitare, fino a oggi), oppure quando il pagamento è arrivato dopo la scadenza. `giorni_di_ritardo` ci sono solo se in ritardo. «Oggi» è la data del database nel fuso di Milano, la stessa per firma, ritardi e scadenze dei preventivi.

### Dove l'API si discosta dal contratto

- I campi vuoti si **omettono** (per esempio `id_espositore` per chi non è espositore, `disponibilita` per le voci che non sono sponsorizzazioni): la specifica non dichiara campi nulli.
- Le **maggiorazioni** (`MAGG-…`) non hanno `prezzo_unitario_eur`: sono una percentuale sull'area e non un prezzo in euro. Per questo la specifica è passata dalla 1.0.0 alla **1.1.0**, che aggiunge il campo facoltativo `percentuale` (frazione, 0,10 = 10%) a `VoceListino` (`docs/decisioni/2026-11-06-contratto-api-1-1-0-percentuale-delle-maggiorazioni.md`).
- La risposta di `registraPagamento` ha la forma della specifica, `{pagamento, contratto}`, e non quella piatta con `stato_contratto` di `operazioni-api.md`. Il contratto, in tutte le risposte, porta anche `id_espositore` ed `espositore` (con l'email del referente: serve ai flussi di M5); dalla 1.3.0 `aliquota_iva`, `iva_eur` e `totale_con_iva_eur` (con l'aliquota del contratto, o quella dell'edizione) e, per un contratto disdetto, `disdetto_il` e `dovuto_disdetta_eur`; `valido_fino_al` solo nei preventivi non firmati.
- `bozza` non c'è nel contratto: l'API non la mostra e un preventivo rifiutato diventa `annullato` (`docs/decisioni/2026-11-10-preventivo-rifiutato-si-annulla.md`). Il commento dell'approvatore si legge dalla 1.2.0 (`commento_approvazione`, con `approvato_da`). Sempre dalla 1.2.0 `valido_fino_al` c'è in ogni preventivo non firmato (`in approvazione` o `da firmare`), anche quando la data è già passata: l'app riconosce un preventivo scaduto senza provare ad approvarlo.
- Un corpo non valido risponde `422` e non `400` (la specifica prevede il 422 per i dati non validi). Un `stato` sconosciuto in `GET /api/contratti` dà un elenco vuoto.

## Prelazione, ingressi senza biglietto, disdetta

Risposte del cliente del 26/11 (`docs/decisioni/2026-11-26-risposte-del-cliente-e-pagina-gestione.md`):

- **Prelazione.** `POST /api/preventivi` dà `409` «Stand in prelazione fino al …» su uno stand che nell'edizione precedente era firmato a un altro espositore, finché oggi non supera `scadenza_prelazione`.
- **Ingressi.** Una lettura accettata con un codice che non è ancora in biglietteria conta subito; una respinta resta in quarantena. A fine giornata il caricatore della biglietteria completa i dati e segnala quelle senza biglietto (`caricamento/biglietteria/sql/05-completa.sql`).
- **Disdetta.** Dalla pagina Gestione: il contratto passa a `disdetto`, lo stand torna libero e il contratto esce da KPI e solleciti. Si registra ancora l'acconto, e il saldo solo se è dovuto tutto.

## Il login web

Decisione del 3/11 (M7 - T1, `docs/decisioni/2026-11-03-autenticazione-staff-ed-espositori.md`), cambiata il 26/11: `amministratore` e `commerciale` entrano dal **connector** con la chiave e l'email, e se hanno una password anche dal **web**, per la pagina Gestione; `staff` ed `espositore` entrano solo dal web. Con la chiave e l'email di uno staff o di un espositore si riceve `403` (come per un'email sconosciuta), e la chiave del connector non apre mai la pagina Gestione. I percorsi che seguono non fanno parte delle dodici operazioni del connector.

| Percorso | Cosa fa |
|---|---|
| `GET /web/sessione` | Chi sono, con la sessione: `nome`, `email`, `ruolo`, `id_espositore` (solo per l'espositore) e `deve_cambiare_password`. Senza sessione `401`. Fa nascere anche il cookie `XSRF-TOKEN` |
| `POST /web/login` | Modulo (`application/x-www-form-urlencoded`) con `email` e `password`, più l'intestazione `X-XSRF-TOKEN`. Giusto: `200` con la stessa risposta di `/web/sessione` e il cookie di sessione. Sbagliato: `401` «Email o password sbagliate.», uguale per password errata, email sconosciuta, utente disattivato e utente senza password |
| `POST /web/logout` | `204`; chiude la sessione |
| `POST /web/password` | JSON `{"password_attuale": "...", "password_nuova": "..."}`. `204` se riesce. `422` con il motivo se la password attuale non è giusta, se la nuova ha meno di 10 caratteri, più di 72 o è uguale all'attuale. Dopo il cambio l'utente ha di nuovo il suo ruolo |

**Come funziona**
- **Password.** Nel database c'è solo l'impronta bcrypt, nel formato `{bcrypt}…`. È l'unico formato accettato: un'impronta con un altro prefisso (per esempio `{noop}`, la password in chiaro) non entra mai. Il costo (`ARCADE_PASSWORD_COSTO`, 12) si regola in modo che un controllo richieda circa un secondo sul computer che ospita l'API. Con un utente sconosciuto il controllo fa lo stesso lavoro, così il tempo di risposta non dice quali email esistono.
- **Sessione.** Un cookie `ARCADE_SESSIONE`: `HttpOnly` (JavaScript non lo legge), `Secure` (solo HTTPS), `SameSite=Strict`, mai nell'indirizzo. Al login l'identificatore cambia (protezione dal furto di sessione). Dura 12 ore dall'ultima richiesta. Le chiamate del connector e le risposte `401` non creano sessioni.
- **CSRF.** Chi si identifica con il cookie deve mandare, in ogni richiesta che cambia qualcosa, il token del cookie `XSRF-TOKEN` nell'intestazione `X-XSRF-TOKEN`. Non serve a chi manda la chiave del connector né a chi non ha il cookie di sessione. Il login lo richiede sempre: la pagina chiama prima `GET /web/sessione`.
- **Password temporanea.** Un utente creato da `crea-utente.sh` ha `deve_cambiare_password` vero: dopo il login può solo chiedere chi è (`/web/sessione`, `/api/io`), cambiare la password e uscire; ogni altra chiamata riceve `403` «Devi cambiare la password prima di continuare.».
- **Limiti noti** (decisione del 3/11): il recupero della password è manuale (l'amministratore ne scrive una temporanea nuova); dopo 5 password sbagliate in 15 minuti la stessa email aspetta 15 minuti (`429`; il conto sta in memoria, un riavvio lo azzera); i cookie viaggiano solo su HTTPS (in locale su `http` servono `ARCADE_COOKIE_SICURO=false`).

**Chi può chiamare cosa** (matrice ruolo × dato, M1 - T3, e `docs/lavoro-svolto/M1/operazioni-api.md`). Le regole sono scritte per tutte le operazioni:

| Chiamata | amministratore | commerciale | staff | espositore |
|---|---|---|---|---|
| `GET /api/io` | sì | sì | sì | sì |
| listino, stand, espositori, preventivi, contratti, firma, pagamenti, anomalie | sì | sì | no | no |
| `POST /api/contratti/{id}/approvazione` | sì | no | no | no |
| `GET /api/presenze`, `GET /api/presenze/andamento` | sì | no | sì | no |
| `GET /api/affollamento` (pubblica: anche senza accesso) | sì, con `giorno` e `origine` | sì, solo oggi e reale | sì, con `giorno` e `origine` | sì, solo oggi e reale |
| `GET /api/espositori/me/visite` | no | no | no | sì |
| `POST /web/password`, `GET /web/sessione` | se è entrato dal web | se è entrato dal web | sì | sì |
| `/web/gestione/listino/{edizione}` (scarica e carica) | solo dal web | solo dal web | no | no |
| `/web/gestione/utenti`, `contratti`, `destinatari`, `edizioni` | solo dal web | no | no | no |

Un ruolo non ammesso riceve `403` «Il tuo ruolo non può fare questa operazione.». Un **espositore** vede soltanto le visite del proprio stand, e lo stand è sempre quello del login (`id_espositore` della sua riga di `accesso.utente`): `GET /api/espositori/me/visite` non ha un parametro che scelga lo stand (criterio CA-42). Qualsiasi altra chiamata che lasci chiedere uno stand (per esempio `GET /api/stand`) è dei ruoli commerciali e per lui è `403`. `POST /api/ingressi` vuole la chiave dei varchi (M7 - T4, `FiltroChiaveVarchi`), che non è di un utente e apre solo quella chiamata: senza, `401`; con la chiave del connector e un'email, o con il login web, `403`. `POST /api/visite` è senza login (M7 - T7, `permitAll` in `ConfigurazioneSicurezza`): il controllo è nell'operazione, e senza cookie di sessione la CSRF non si applica.

**Pagine statiche.** `/`, `/*.html`, `/css/**`, `/js/**` e `/immagini/**` sono pubblici (solo `GET`): non contengono dati. Come si costruiscono le pagine: `docs/decisioni/2026-11-06-tecnologia-delle-pagine-web.md`.

**La pagina Gestione** (`/gestione.html`). Quello che il cliente cambia da solo, senza toccare il sistema: listino in CSV, utenti e ruoli, aliquota IVA di un contratto, disdetta, indirizzi dei messaggi automatici e date delle edizioni.

| Percorso | Cosa fa |
|---|---|
| `GET /web/gestione/listino/{edizione}` | Il listino in CSV (`;`, virgola decimale, BOM), colonne come il foglio `Listino_2026`; per le percentuali la frazione nella colonna del prezzo |
| `POST /web/gestione/listino/{edizione}` | Corpo `text/csv`: sostituisce il listino dell'edizione (dal 2026). `422` con la riga sbagliata, `409` se toglie una voce usata da un contratto |
| `GET`, `POST /web/gestione/utenti`; `PATCH /web/gestione/utenti/{id}`; `POST …/{id}/password` | Elenco, aggiunta (la password temporanea torna una volta sola), ruolo e disattivazione, password nuova |
| `PATCH /web/gestione/contratti/{id}/iva` | `{"aliquota_iva": 0.10}`, o `null` per quella dell'edizione |
| `POST /web/gestione/contratti/{id}/disdetta` | `{"data": "aaaa-mm-gg"}` (oggi se manca): quanto è dovuto, pagato, da incassare e da rimborsare |
| `GET`, `PUT /web/gestione/destinatari` | `amministrazione`, `ufficio_commerciale`, `direttore_commerciale` (anche in `GET /api/listino`) |
| `GET /web/gestione/edizioni`; `PUT /web/gestione/edizioni/{anno}` | Date dell'edizione; ricalcola la fine delle vendite e i saldi non pagati |

Le chiamate di Gestione vogliono la sessione del login web e il token CSRF; il database si rilegge a ogni richiesta, così chi viene disattivato perde subito la pagina.

**Le pagine che ci sono** (in `src/main/resources/static/`): `/accedi.html`, l'accesso con il cambio della password temporanea; `/gestione.html`, la pagina Gestione descritta sopra; `/portale.html`, le visite del proprio stand (M7 - T10, `docs/lavoro-svolto/M7/portale-espositori.md`); `/cruscotto.html`, le presenze dello staff (M7 - T6, `docs/lavoro-svolto/M7/cruscotto-staff.md`), con la curva da `GET /api/presenze/andamento`, che non è nel connector né nella specifica; `/scansione.html?stand=P1-A12`, senza login, con cui il personale dello stand registra le visite dal QR del biglietto (M7 - T9, `docs/lavoro-svolto/M7/pagina-di-scansione.md`): la libreria che legge il QR è `js/librerie/jsQR.js`, copiata nel progetto con la sua licenza. La pagina di ogni ruolo è scritta in `static/js/api.js`. Queste cinque pagine caricano per ultimo `css/tema-f.css` (M9 - T28, `docs/lavoro-svolto/M9/tema-f-pagine-interne.md`): il tema scuro della variante F, che ridefinisce le variabili di `arcade.css` senza cambiarne le regole; il contrasto dei suoi colori si controlla con `node contrasto-tema-f.mjs` (solo Node, esce con 1 se una coppia testo/fondo è sotto il minimo). `/` è la home pubblica (`index.html`, M9 - T24, `docs/lavoro-svolto/M9/pagina-pubblica.md`): l'affollamento dei padiglioni di oggi da `GET /api/affollamento`, aggiornato ogni minuto, e sotto l'«Area riservata» con i link di M9 - T15 ad accesso, Gestione, portale e cruscotto. Ha la grafica della variante F, con `css/affollamento.css` e `js/affollamento.js`, e non usa `arcade.css`; nessuna risposta la manda all'accesso. Lo staff ci vede l'anteprima del simulatore con `/?origine=simulatore&giorno=2025-12-20`. Un percorso `/api/…` sconosciuto risponde ancora `404` in JSON («Risorsa non trovata.»).

**Come si crea un utente di prova**

```
bash crea-utente.sh admin@esempio.test "Amministratore di prova" amministratore
bash crea-utente.sh staff@esempio.test "Staff di prova" staff
bash crea-utente.sh espositore@esempio.test "Espositore di prova" espositore ESP001
```

Scrive l'utente in `accesso.utente` con la password temporanea (la dice una volta sola sul terminale) e l'obbligo di cambiarla. Gli indirizzi di prova sono finti (`@esempio.test`), mai email vere. Serve che sia già girato `prova.sh` o `avvia.sh` (scaricano le librerie). Per un altro database: `ARCADE_DB_BASE=nome bash crea-utente.sh …`.

## Come è fatto

```
src/main/java/it/keystone/arcade/
  ArcadeApplication, ProprietaArcade      avvio e impostazioni (segreti, costo di bcrypt, cookie)
  accesso/    FiltroChiaveApi (chiave + email, solo amministratore e commerciale), FiltroChiaveVarchi (solo POST /api/ingressi),
              ChiaveSegreta (il confronto a tempo costante),
              ConfigurazioneSicurezza (matrice dei ruoli, CSRF, login, logout, password bcrypt),
              ControllerAccessoWeb (/web/sessione, /web/password), FiltroCookieCsrf, TentativiDiAccesso + FiltroTentativi,
              ServizioUtentiWeb + RepositoryUtenti (utenti), UtenteAutenticato
  commerciale/ Edizioni (edizione predefinita), RegoleContratto (quando un contratto occupa uno stand o è scaduto),
              CalcoloPreventivo (i conti del preventivo, senza database), RegolePagamenti (importi e scadenze di acconto e saldo)
  contratti/  GET /api/contratti, approvazione, firma e pagamenti: controller, servizio con le transazioni, repository, Contratto (la risposta)
  preventivi/ POST /api/preventivi: controller, servizio (una transazione sola), repository, NuovoPreventivo (il corpo)
  ingressi/   POST /api/ingressi: controller, servizio (un blocco, una transazione), repository, RegoleTornelli (lancia il file SQL
              dell'adattatore), LettureInRitardo
  presenze/   GET /api/presenze e /andamento: controller, servizio, repository (legge kpi.presenze_stimate), Presenze e Andamento (le risposte);
              GET /api/affollamento (M9 - T22): ControllerAffollamento, Affollamento (la risposta), LivelloAffollamento (la regola)
  gestione/   le chiamate della pagina Gestione: listino in CSV (ListinoCsv), utenti, contratti (IVA e disdetta,
              RegoleDisdetta), destinatari e date
  errori/     GestoreErrori: ogni errore diventa {"errore": "..."}
  io/ listino/ stand/ espositori/        un controller e un repository per operazione
strumenti/Impronta.java                   calcola un'impronta bcrypt (la usa crea-utente.sh)
src/test/                                 test e scenario di prova; SessioneWeb è un browser finto con cookie e token
```

`POST /api/ingressi` (M7 - T4) non è nella specifica OpenAPI, come le visite: il suo contratto è la scheda 13 di `docs/lavoro-svolto/M1/operazioni-api.md`. Le visite (`POST /api/visite` e `GET /api/espositori/me/visite`, M7 - T7) non sono nella specifica OpenAPI per scelta: il loro contratto è in `docs/lavoro-svolto/M1/operazioni-api.md` (schede 14 e 15) e la descrizione dell'implementazione in `docs/lavoro-svolto/M7/api-visite-e-portale.md`.
