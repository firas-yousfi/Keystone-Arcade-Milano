# Connettore ARCADE Milano: prove delle dodici operazioni (M3-T7 e M3-T10)

Data delle prove: 17/11/2026. Ambiente Power Apps: `ARCADE-dev`. Connettore personalizzato: **ARCADE Milano**, costruito sul contratto OpenAPI 2.0 versione 1.1.0 (`api/specifica/arcade-openapi-2.0.json`), che non è stato modificato.

## Cosa ho fatto

- Ho creato il connettore importando la specifica OpenAPI, senza riscriverla, e ho sostituito l'host con quello dell'API finta pubblicata su Azure (M3-T6).
- Sicurezza: chiave API nell'intestazione `X-Api-Key`. L'API finta non controlla il valore, quindi nella connessione di prova ho usato un valore qualsiasi.
- Ho aggiunto un criterio (scheda Definizione, sezione Criteri, modello «Set HTTP header») che invia `X-Utente-Email` con un valore fisso di prova su tutte le operazioni.
- Ho scaricato la definizione del connettore da Power Apps e l'ho salvata in `power-platform/connettore/` (vedi `LEGGIMI.md` nella stessa cartella).

## Come l'ho provato

Ho provato una per una le dodici operazioni dalla scheda **Test** di Power Apps, con una connessione creata sul connettore, e ho controllato che la risposta fosse quella attesa dall'API finta. I dati restituiti dall'API finta sono di esempio e casuali: la prova verifica che la chiamata arrivi e che lo schema sia rispettato, non i valori.

| N. | Operazione | Valori usati | Esito |
|---|---|---|---|
| 1 | `chiSonoIo` | nessun parametro | positivo |
| 2 | `leggiListino` | `edizione` vuota (usa 2026) | positivo |
| 3 | `elencoStand` | filtri vuoti | positivo |
| 4 | `elencoEspositori` | nessun parametro | positivo |
| 5 | `creaPreventivo` | `edizione` 2026, `codice_stand` P1-01, `id_espositore` E001, `codice_voce` AREA, `quantita` 1 | positivo |
| 6 | `elencoContratti` | filtri vuoti | positivo |
| 7 | `registraEsitoApprovazione` | `id_contratto` C001, `esito` approvato, `commento` «Test connettore» | positivo |
| 8 | `firmaContratto` | `id_contratto` C001, `data_firma` facoltativa | positivo |
| 9 | `registraPagamento` | `id_contratto` C001, `tipo` acconto, `pagato_il` 2026-11-17 | positivo |
| 10 | `elencoAnomalie` | filtri vuoti | positivo |
| 11 | `aggiornaAnomalia` | `id` 1, `stato` corretta, `nota` «Test connettore» | positivo |
| 12 | `leggiPresenze` | `giorno` di prova in formato AAAA-MM-GG, `origine` vuota (usa reale) | positivo |

## Cosa ho deciso

- Il primo tentativo su `chiSonoIo` dava 401 con il messaggio «Invalid security scheme used». Ho chiamato l'API finta direttamente da PowerShell: con `X-Api-Key` e `X-Utente-Email` risponde, con la sola `X-Api-Key` rifiuta la richiesta. La causa era quindi l'intestazione `X-Utente-Email`, che il connettore non inviava perché non è dichiarata nel contratto.
- Per non toccare il contratto congelato ho aggiunto il criterio che invia l'intestazione, invece di modificare le operazioni.

## Cosa resta aperto

- `X-Utente-Email` ha un valore fisso di prova. Per l'uso reale l'intestazione deve identificare chi chiama: Firas Yousfi deve decidere se dichiararla come parametro delle operazioni, con una nuova versione del contratto (1.2.0).
- Il file salvato in `power-platform/connettore/` è solo la definizione OpenAPI: il criterio non è incluso e va rifatto a mano, come descritto in `LEGGIMI.md`.
- Il connettore non è ancora nella soluzione `ARCADE`, quindi manca un'esportazione completa della soluzione. Va deciso con Firas se aggiungerlo e se usare `pac`, che non è installato senza la sua approvazione.

---

# M3 - T10 · Il connettore sull'API vera

Data delle prove: 18/11/2026. Stesso connettore **ARCADE Milano** (ambiente `ARCADE-dev`), ora con l'indirizzo dell'API vera. Il contratto OpenAPI non è stato modificato.

## Chi ha fatto cosa (18/11/2026)

- **Andrea Comin:** ha pubblicato l'API vera su Azure (`arcade-keystone-vera`), ha provato dal connettore `chiSonoIo`, le letture (`leggiListino`, `elencoStand`, `elencoEspositori`, `elencoContratti`) e `creaPreventivo`, e ha individuato l'errore di password dell'App Service.
- **Andrea Asselle:** ha corretto la password di `ruolo_api` nell'App Service, ha creato i due utenti di prova e ha verificato l'API direttamente con `curl`. **Ha eseguito dal connettore le prove che chiudono la task**: l'email dell'amministratore nel criterio, le quattro letture riprovate, i casi 422, 409 e 403 (ruolo non ammesso e utente senza ruolo), approvazione, rifiuto, firma, pagamento e il preventivo su `P1-A07` con imponibile 30.704,40 € (da un flusso di Power Automate, perché il modulo della scheda Test accetta una sola riga).
- **Documento e file del connettore** aggiornati il 18/11 da Andrea Asselle sul ramo della task.

## Cosa è stato fatto

- **L'API vera è pubblicata** sull'App Service `arcade-keystone-vera` (gruppo di risorse `arcade-keystone`, Norway East), con il pacchetto `target/arcade-0.0.1-SNAPSHOT.jar` da Azure Cloud Shell. Indirizzo: `https://arcade-keystone-vera-dfhka4edf9hnfne9.norwayeast-01.azurewebsites.net`. Il database è `arcade` sul server `arcade-keystone-pg.postgres.database.azure.com`, porta 5432, SSL obbligatorio.
- **Il connettore punta all'API vera**: scheda Generale, Host `arcade-keystone-vera-…`; sicurezza con la chiave nell'intestazione `X-Api-Key` (la chiave è nell'impostazione `ARCADE_CHIAVE_API` dell'App Service e si passa in privato).
- **Il criterio «Set HTTP header»** manda `X-Utente-Email` con un valore di prova su tutte le dodici operazioni: `amministratore@esempio.test` (solo l'amministratore può chiamare `registraEsitoApprovazione`). Per le due prove di ruolo il valore è stato cambiato in `commerciale@esempio.test` e in `nessuno@esempio.test` e poi rimesso.
- **Due utenti di prova** in `accesso.utente`, senza password: `commerciale@esempio.test` (ruolo `commerciale`) e `amministratore@esempio.test` (ruolo `amministratore`).
- **Il flusso di prova** usato per il preventivo su `P1-A07` e i suoi due riferimenti di connessione, creati nella soluzione `ARCADE`, sono stati cancellati dopo le prove, per non portarli nella soluzione esportata in M3 - T11.
- **I contratti di prova** creati nel database condiviso dalle prove (`C2026-0002`, `C2026-0003`, `C2026-0004` e `C2026-0005`, edizione 2026) sono stati cancellati la sera del 18/11: restano i 198 contratti storici (88 del 2024 e 110 del 2025).
- **I file del connettore** in `power-platform/connettore/` sono stati riesportati con l'indirizzo vero. Controllati: dodici operazioni, versione del contratto 1.1.0, nessuna chiave o password, identici a quelli del 17/11 tranne l'host.

## Come l'ho provato

Dalla scheda **Test** del connettore (connessione con la chiave vera), salvo dove indicato. I testi nel modulo si scrivono **senza virgolette**: con le virgolette l'API riceve il codice con le virgolette dentro e risponde 404.

| Operazione | Dati usati | Esito |
|---|---|---|
| `chiSonoIo` | nessun parametro | **200**, `amministratore@esempio.test`, ruolo `amministratore` |
| `leggiListino`, `elencoStand`, `elencoEspositori`, `elencoContratti` | senza filtri | **200** (provate da Andrea Comin il 18/11 con l'email del commerciale e riprovate da Andrea Asselle con quella dell'amministratore) |
| `creaPreventivo` | edizione 2026, `P1-A07`, `ESP001`, sconto 0.10, righe `EX-ARR` ×144 e `EX-EL6` ×1 (da un flusso) | **201**, contratto `C2026-0005`, stato «da firmare», imponibile listino 34.116,00 €, **imponibile 30.704,40 €**, IVA 6.754,97 € |
| `creaPreventivo` | `P1-A04`, sconto 0.25 | **422** «Sconto oltre il 20%: non ammesso.» |
| `creaPreventivo` | `P1-A04`, sconto 0.15 | **201**, contratto `C2026-0003`, «in approvazione», imponibile 23.468,50 € |
| `creaPreventivo` | lo stesso stand, una seconda volta | **409** «Stand già venduto nell'edizione 2026.» |
| `creaPreventivo` | `P1-A05`, sconto 0.15 | **201**, contratto `C2026-0004`, «in approvazione» |
| `registraEsitoApprovazione` | `C2026-0003`, `approvato`, commento, come amministratore | **200**, «da firmare» |
| `firmaContratto` | `C2026-0003` | **200**, «firmato», `chiusore` = `amministratore@esempio.test`, acconto 7.040,55 € e saldo 16.427,95 € con scadenza 3/12/2026 |
| `registraPagamento` | `C2026-0003`, `acconto`, `pagato_il` 2026-11-18 | **201**, stato «acconto pagato» |
| `registraEsitoApprovazione` | `C2026-0004`, `approvato`, come commerciale | **403** «Il tuo ruolo non può fare questa operazione.» |
| `chiSonoIo` | email inesistente (`nessuno@esempio.test`) | **403** «Utente non riconosciuto: non ha un ruolo.» |
| `registraEsitoApprovazione` | `C2026-0004`, `rifiutato`, commento, come amministratore | **200**, «annullato»: lo stand `P1-A05` torna libero |
| `elencoAnomalie`, `aggiornaAnomalia`, `leggiPresenze` | | **da riprovare**: sono le operazioni di M7 (l'API non c'è ancora); il 18/11 Andrea Comin ha ottenuto 404 su `elencoAnomalie` e 403 su `leggiPresenze`, e non ha eseguito `aggiornaAnomalia` |

**Prova diretta dell'API** (non passa dal connettore): uno script `curl` da Cloud Shell, con le stesse email, ha dato 13 prove riuscite su 13 (accesso e ruoli, 201, 409, 422, approvazione, 403 per ruolo, 422 senza commento, firma, pagamento, rifiuto). Lo script non è nel repository.

## Cosa ho deciso

- **Il preventivo su `P1-A07` si fa da un flusso.** Nel modulo della scheda Test il blocco `righe` ha una sola riga e non c'è modo di aggiungerne: con il solo arredo l'imponibile è 30.326,40 € (manca l'allaccio da 420 €). Un contratto così, creato prima dal modulo, è stato cancellato dal database per liberare lo stand. Nel flusso le righe si passano come elenco intero.
- **L'email di prova è `amministratore@esempio.test`** su tutte le operazioni: l'amministratore può fare tutto quello che fa il commerciale, e solo lui può approvare.
- **La password di `ruolo_api`** nell'App Service era diversa da quella del database (errori HTTP 500 nelle prime chiamate, dal documento di Andrea Comin). Il database era a posto: la password corretta si collega. È stata reimpostata nell'App Service e l'app riavviata.
- **La condivisione del connettore non è possibile negli ambienti Developer** («La condivisione non è supportata negli ambienti di sviluppo.»). Il connettore sta nella soluzione `ARCADE`; chi non lo vede può importare la propria copia dal file `ARCADE-Milano.swagger.json` seguendo il `LEGGIMI.md` (il criterio dell'email si rifà a mano).

## Cosa resta aperto

1. **L'email è un valore fisso nel connettore.** In Power Apps tutti gli utenti risultano lo stesso utente (ruolo e `chiusore` non si distinguono). Per l'uso reale serve la versione 1.2.0 del contratto, con `X-Utente-Email` come parametro delle operazioni: la decisione è di Firas Yousfi, prima del congelamento delle funzioni del 27/11.
2. **Le tre operazioni di M7** vanno riprovate quando le API di M7 saranno pronte.
3. **Dati personali:** le risposte dell'API contengono l'email del referente di un espositore (inventata, ma trattata come dato personale): non è riportata in questo documento.

---

# Aggiornamento 27/11/2026 - Ripubblicazione dell'API vera

## Pacchetto e pubblicazione

- Il pacchetto dell'API è stato ricostruito in locale con Maven: `clean package` si è concluso con `BUILD SUCCESS`.
- Nel JAR sono stati verificati entrambi i contenuti necessari: `regole-tornelli/03-regole.sql` e `static/gestione.html`.
- Il pacchetto `arcade-0.0.1-SNAPSHOT.jar` è stato pubblicato sull'App Service Azure `arcade-keystone-vera`, nel gruppo di risorse `arcade-keystone`.
- Runtime dell'App Service: Java 25 (`JAVA|25-java25`).
- Azure ha riportato `RuntimeSuccessful`, con una istanza avviata correttamente e nessuna istanza non riuscita.
- Verifica HTTPS della pagina di gestione: `GET /gestione.html` ha restituito **HTTP 200**.

## Cosa resta da verificare

- L'aggiornamento del connettore alla versione 1.3.0 e le prove delle dodici operazioni devono essere eseguiti dopo il coordinamento con Andrea Asselle e Babacar.
- La nuova pubblicazione dell'API non costituisce, da sola, una prova del connettore aggiornato.
- La chiusura di M3-T11 resta subordinata al completamento delle prove e degli aggiornamenti previsti.

*Nota: in questo documento non vengono riportate chiavi API, password o altri valori segreti.*

## Verifica connettore 1.3.0 - 6 dicembre 2026

Test eseguiti sull'API reale con identità demo amministratore.

**7 operazioni GET riuscite:**
- `chiSonoIo`
- `leggiListino`
- `elencoStand`
- `elencoEspositori`
- `elencoContratti`
- `elencoAnomalie`
- `leggiPresenze` (origine `reale`, giorno `2024-12-20`)

**5 operazioni di scrittura non eseguite**, per evitare modifiche ai dati reali:
- `creaPreventivo`
- `registraEsitoApprovazione`
- `firmaContratto`
- `registraPagamento`
- `aggiornaAnomalia`

Le cinque scritture sono state eseguite il 7/12: vedi sotto.

Verifica del 7/12/2026 (ambiente ARCADE-dev, identità demo di amministratore), come dichiarata da Babacar Sy: la verifica funzionale del connettore è completa, 12 operazioni su 12 riuscite, incluse le 5 operazioni di scrittura (creaPreventivo, registraEsitoApprovazione, firmaContratto, registraPagamento, aggiornaAnomalia) e il preventivo di controllo multi-riga su P1-A07 (arredo base, allaccio 6 kW, sconto 10%: imponibile 30.704,40 €). Al termine delle prove sono stati eliminati i flussi temporanei e ripulito il database PostgreSQL (rimosso contratto di prova e ripristinata la riga 1 in quarantena.riga_quarantena a da_gestire).

### Prova ripetuta l'8 dicembre 2026, con la chiave nuova

La dichiarazione del 7/12 qui sopra non diceva i dati usati, e il database dopo quelle prove non coincideva con la pulizia dichiarata (restavano tre contratti di prova, tolti la sera stessa). Per questo le cinque scritture sono state ripetute l'8/12, dopo il cambio delle chiavi (`docs/lavoro-svolto/M9/rotazione-password-e-chiavi-7-12.md`) e a database pulito, da Babacar Sy, dalla scheda Test del connector 1.3.0 (ambiente `ARCADE-dev`, identità demo di amministratore, nessuna modifica a mano al database):

| # | Operazione | Dati usati | Esito |
|---|---|---|---|
| 1 | `creaPreventivo` | stand `P1-A07`, espositore `ESP001`, sconto 15%, voce `EX-EL3` | 201, preventivo `C2026-9003` |
| 2 | `registraEsitoApprovazione` | `C2026-9003`, esito «approvato» con un commento | 200 |
| 3 | `firmaContratto` | `C2026-9003`, `data_firma` 2026-12-01 | 200 |
| 4 | `registraPagamento` | `C2026-9003`, acconto di 7.738,23 €, pagato l'8/12 | 200, stato «acconto pagato» |
| 5 | `aggiornaAnomalia` | riga 1 (`tornelli_2024`), da `da_gestire` a «corretta» | 200 |

La firma è stata fatta con `data_firma` 2026-12-01, perché la data limite delle vendite 2026 è il 3/12 (risposta del cliente C8) e senza data l'API usa quella di oggi e risponde «Vendite chiuse». Le sette letture sono del 6/12 (con la chiave di prima); con la chiave nuova sono state usate dall'app (la planimetria con 132 stand) e dal flusso «Campagna di rinnovo» (`leggiListino` ed `elencoContratti`), ma non sono state rilanciate una per una dalla scheda Test.

La pulizia l'ha fatta Andrea Asselle l'8/12, in una sola transazione: tolti `C2026-9003` e `C2026-9004` (quest'ultimo creato dall'app da Andrea Comin per provare «Approvazione sconti»), con 2 pagamenti e 4 righe di contratto; la riga 1 della quarantena è tornata a `da_gestire`, con `gestita_da`, `gestita_il` e `nota` vuoti. Controllato in sola lettura: restano solo `C2026-9001` e `C2026-9002`, `P1-A07` e `P1-A01` sono libere, nessun pagamento dal 2026 in poi, e nelle 7 tabelle con `id_contratto` non resta nessuna riga dei contratti tolti.
