# Correzioni dopo il controllo di M2 - T3, M1 - T7 e M3 - T4

Fatto il 4/11/2026 da Firas Yousfi, dopo aver controllato le tre consegne dei colleghi unite dopo la pull request 121: M2 - T3 (Alessio, pull request 131), M1 - T7 (Albert, 132) e M3 - T4 (Andrea Comin, 133). Stato: `[DECISO]` le correzioni della sezione 1; la sezione 2 elenca quello che non si è toccato e perché. Persone, ore e date delle task non cambiano.

Le decisioni e le analisi già scritte (`docs/analisi/`, le altre note di `docs/decisioni/`) non si riscrivono: dove dicono cose diverse vale questa nota.

## 1. Cosa si è corretto

| # | Task | Errore | Correzione |
|---|---|---|---|
| 1 | M3 - T4 | `api/specifica/arcade-openapi-2.0.json` e `api/specifica/LEGGIMI.md` cominciavano con un BOM (3 byte `EF BB BF`). PowerShell (`ConvertFrom-Json`) lo ignora, per questo la prova di Andrea era verde; `JSON.parse` di Node e `json.load` di Python no. L'API finta di M3 - T6 e il congelamento di M3 - T5 leggono questo file | Tolto il BOM dai due file |
| 2 | M3 - T4 | `docs/lavoro-svolto/M3/specifica-openapi-2-0-12-operazioni.md` aveva gli accenti rotti in 9 righe (ogni «à» e ogni «·» diventava due caratteri strani): era scritto in UTF-8 e riletto come Windows-1252. Sarebbe finito nel Word di M3 - T12 | Ripristinati gli accenti, con la conversione inversa; in fondo c'è la sezione «Correzioni del 4/11/2026» |
| 3 | M3 - T4 | `quantita` era un numero decimale; `operazioni-api.md` (chiamata 5) dice «intero, almeno 1» | `RigaPreventivo.quantita`: intero, minimo 1. `RigaContratto.quantita`: intero |
| 4 | M3 - T4 | `Contratto.stato` e il filtro `stato` di `elencoContratti` erano stringhe libere: Power Apps non vedeva i valori ammessi | Elenco dei sei stati di `operazioni-api.md`: `in approvazione`, `da firmare`, `firmato`, `acconto pagato`, `saldato`, `annullato`. `bozza` esiste solo nell'app e non c'è |
| 5 | M3 - T4 | `Contratto.chiusore` e `Anomalia.gestita_da` erano numeri (la colonna `id_utente` del database). `operazioni-api.md` dice «l'utente dell'header» e nella chiamata 8 mostra `"chiusore": "(email dell'utente)"` | Tutti e due sono l'email (stringa). Il numero resta nel database: chi scrive l'API (M3 - T9) fa la conversione |
| 6 | M1 - T7 | Albert ha corretto la riga da 912 scansioni: è 63 volte la media delle altre righe di `P1-A02` (14,59), non «circa 10 volte». La correzione era entrata solo nelle schede dei KPI | Allineati `operazioni-api.md` (esempio del `motivo`, chiamata 10) e `M2-T12` (Contesto e tabella dei dati). La soglia della regola, 10 volte, non cambia |
| 7 | M1 - T7 | Albert ha tolto dalle schede il 19.954 del picco, perché non si riproduce. In `M2-T5` restava, con 15.516, 19.088 e 20.364 | `M2-T5` cita il ricalcolo del 4/11, istante per istante: 15.532–15.534, 19.146, 20.039 e 20.442 con permanenza di 2, 3, 4 e 5 ore (finestra chiusa o mezza aperta), differenze sotto lo 0,2% dai valori dell'analisi. I 20.038 dell'analisi e delle schede tornano alle 13:30 in punto con la finestra (T − 4 ore, T] (P1 13.936, P2 4.063, P3 2.039); con l'altro estremo, o cercando il massimo istante per istante (13:29:59), sono 20.039 |
| 8 | tutte | `docs/task/README-STATO.md` diceva «Aggiornato al 3 novembre» con tre caselle spuntate il 4/11 | «Aggiornato al 4 novembre 2026» |

M1 - T7: la riga «Scelta:» della decisione sulle definizioni dei KPI (`2026-11-04-definizioni-dei-kpi.md`) è del team. Firas lo conferma il 4/11; il modello aveva una riga «Presenti» che nella versione unita non c'è più. La scelta non cambia: costo per contatto 18,90 €, con 18,43 € in nota.

## 2. Cosa non si è toccato

- **M2 - T3, prova su Docker.** Le prove di Alessio sono su PostgreSQL 16.15; `docker-compose.yml` (PostgreSQL 18), `applica.sh` nel modo normale e `da-zero.sh` non sono provati. La prova la fa chi ha Docker, dalla cartella del repository: `bash db/prove/schema-uguale.sh`, poi `db/prove/vincoli.sql` come dice `db/LEGGIMI.md`. Resta da chiedere ad Alessio dove era installato quel PostgreSQL: la task vieta di installarlo sul computer.
- **Ruolo `direzione` e righe di `accesso.ruolo`.** `matrice-ruolo-dato.md` (righe 23, 140 e 143) cita un ruolo `direzione`; schema, specifica e `operazioni-api.md` hanno quattro ruoli. Le quattro righe di `accesso.ruolo` non sono in nessuna migrazione. Sono scelte da fare prima del congelamento dello schema (M2 - T4, 6/11).
- **Validazione della specifica.** Il «Fatto quando» di M3 - T4 chiede uno strumento che legge la documentazione, oppure l'importazione nella procedura guidata del connector. Non è stato fatto né l'uno né l'altro (il file lo dice). Restano a M3 - T5 (passo 4) e a M3 - T7. Il controllo del 4/11 è solo strutturale, fatto con uno script fuori dal repository: ogni `$ref` si risolve, ogni parametro di percorso è dichiarato, nessuna parola chiave di OpenAPI 3.
- **Lo scarto «96,4%»** (persone entrate su persone con biglietto, 2025): sono 96,45%, quindi 96,5%. È un arrotondamento dell'analisi §7, ripreso da schede, decisione e M8 - T4. Non cambia nessun valore e l'analisi non si riscrive.
- **Fuori dal repository:** il titolo della pull request 133 («Le dM3 - T4 …») e il nome con cui Alessio firma i commit (`BoninaBID2527`, con la sua email).
- **`Stand.mq` e `prezzo_unitario_eur`** sono numeri decimali nella specifica e interi negli esempi: un numero decimale li contiene, non si cambia.

## 3. Come si è controllato

- Uno script legge i 157 file di testo del repository (esclusi `dati/` e `_fuori-repository/`) e cerca BOM e accenti rotti; poi controlla la specifica contro `operazioni-api.md`: JSON valido senza togliere niente, dodici `operationId` unici, i sei stati letti dal documento, quantità, `chiusore` e `gestita_da`. Sulle correzioni dà 0 problemi.
- Prova del difetto: su `origin/main` trova i due BOM, gli accenti rotti e il JSON che non si apre. In una copia con le correzioni, rimessi sei difetti (stati del contratto, `quantita`, `chiusore`, valori vecchi di `M2-T5`, «circa 10 volte» in `M2-T12`, data dello stato), li trova tutti e sei.
- `verifica-coerenza.mjs` resta a 91 problemi, tutti «la raccolta non è elencata in Sblocca». Il controllo strutturale della specifica dà 0 problemi su 74 `$ref`. I 71 nomi di campo della specifica sono tutti nei documenti di M1 e M2.
- Il ricalcolo del picco e della riga da 912 viene dai file del cliente (`dati/originali/`), in sola lettura.

## Cosa resta aperto

- La prova su Docker di M2 - T3 e la risposta di Alessio sul PostgreSQL 16.
- Le due scelte prima del 6/11: ruolo `direzione` e righe di `accesso.ruolo`.
- La validazione con uno strumento Swagger/OpenAPI e l'importazione nel connector (M3 - T5, M3 - T7).
- I punti 4 e 5 della sezione 1 cambiano il contratto prima del congelamento: Andrea Comin li vede in M3 - T5 (passo 4) e Vincenzo li trova nella specifica per l'API finta di M3 - T6.
