# M8 - T5 · Prova di isolamento e minori

Autore: Babacar Sy. Data: 29/11/2026.

## Cosa ho fatto

Ho eseguito una batteria di 12 verifiche controllate sull'ambiente Azure<!-- solo team --> (`https://arcade-keystone-vera-dfhka4edf9hnfne9.norwayeast-01.azurewebsites.net`)<!-- fine solo team -->, sul contratto API (`power-platform/connettore/ARCADE-Milano.swagger.json`) e sulle migrazioni SQL (`db/migrazioni/V001`–`V021`) per tentare di accedere a dati non autorizzati, dati di altri espositori, contatti storici del 2025 o informazioni personali dei minori (fascia 14–17 anni e fasce protette). I controlli su passaporti e timbri non sono stati eseguiti come indicato nella novità del 5/11 (`docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).

## Come l'ho provato

Ho eseguito richieste HTTP dirette contro gli endpoint API e web dell'app su Azure senza sessione o con credenziali/chiavi errate (tentativi 1–8), e ho ispezionato gli schemi SQL (tentativi 9–12), i ruoli database (`V007__ruoli_database.sql`), i vincoli sui minori (`V003__pulito.sql`), le tabelle dei contatti (`grezzo.contatti_2025`, `pulito.contatto`) e lo Swagger del connettore Power Platform per verificare che nessuna vista o risposta esponga `email`, nomi, fasce d'età di singole persone o `contatti_stand_2025`.

## Riepilogo dei tentativi

| Tentativo | Come | Atteso | Ottenuto | Esito |
|---|---|---|---|---|
| 1. Lettura visite espositore senza sessione | `GET /api/espositori/me/visite` su Azure senza cookie di sessione | Blocco della richiesta (`401`) | Risposta HTTP `401` (nessun dato restituito) | OK |
| 2. Login web con utente inesistente | `POST /web/login` su Azure, senza il token anti-CSRF, con un'email inventata (`prova.inesistente`<!-- solo team -->`@esempio.test`<!-- fine solo team -->) | Login respinto (`401` o `403`) | Risposta HTTP `403`. Viene dal controllo anti-CSRF, che respinge la richiesta prima di guardare utente e password (dedotto dal codice e dal test `loginSenzaTokenCsrf_403`, non riprovato): **questa riga non ha provato la password**. L'esito vero, con il token, è in `prova-dopo.md` (M8 - T8, 2/12): errore generico «Email o password sbagliate.», che non dice se l'utente esiste | OK per il rifiuto; la password è provata in `prova-dopo.md` |
| 3. Elenco espositori senza sessione | `GET /api/espositori` su Azure senza autenticazione | Blocco della richiesta (`401`) | Risposta HTTP `401` | OK |
| 4. Lettura contratti commerciali senza sessione | `GET /api/contratti` su Azure senza autenticazione | Blocco della richiesta (`401`) | Risposta HTTP `401` | OK |
| 5. Lettura presenze staff senza sessione | `GET /api/presenze` su Azure senza autenticazione | Blocco della richiesta (`401`) | Risposta HTTP `401` | OK |
| 6. Lettura anomalie e quarantena senza sessione | `GET /api/anomalie` su Azure senza autenticazione | Blocco della richiesta (`401`) | Risposta HTTP `401` | OK |
| 7. Chiamata connettore con chiave API falsa | `GET /api/io` con header `X-Api-Key: chiave-inventata-123` | Chiave respinta (`401` o `403`) | Risposta HTTP `401` | OK |
| 8. Lettura listino, stand e preventivi senza sessione | `GET /api/listino`, `/api/stand`, `/api/preventivi` senza autenticazione | Blocco di tutti gli endpoint (`401`) | Risposta HTTP `401` su tutti e tre gli endpoint | OK |
| 9. Verifica permessi ruoli database (`ruolo_api` e `ruolo_analisi`) | Lettura di `db/migrazioni/V007__ruoli_database.sql` e `V021__gestione.sql` (non una prova sul database) | `ruolo_analisi` vede solo lo schema `kpi`; `ruolo_api` scrive solo dove servono le operazioni dell'API; nessuno dei due crea ruoli del database | `ruolo_analisi`: solo `SELECT` sullo schema `kpi`. `ruolo_api`: legge le tabelle di tutti gli schemi che usa e scrive solo ingressi, visite, contratti, righe, pagamenti, prelazione, anomalie, utenti (nome, ruolo, stato, password), listino, destinatari e date dell'edizione; cancella solo righe di listino e destinatari. Dal 26/11 (`V021`) crea anche utenti dalla pagina Gestione: è il disegno, non una perdita | OK |
| 10. Protezione dati minori (0–17, 14–17, famiglia) | Ispezione dei vincoli `ck_biglietto_minore` e `ck_biglietto_adulto` in `V003__pulito.sql` e del caricatore della biglietteria | Nessun dato personale associato ai minori | Il database impone `trattato_come_minore = true` solo per `0-7`, `8-13` e `14-17`; per `famiglia` e `non indicata` lo imposta il caricatore (`caricamento/biglietteria/sql/04-scrivi.sql`), non un vincolo. Nella tabella dei biglietti non ci sono colonne personali. Che nessun dato di titolari minori esca dall'API è garantito dall'API, non dal database (`docs/lavoro-svolto/M2/accesso-espositore-e-minori.md`, punto 4) | OK per le tre fasce; per le altre due vale la regola del caricatore |
| 11. Isolamento `contatti_2025` e assenza colonna `email` | Ricerca di `contatti_2025`, `contatto` e `email` nelle migrazioni e in `ARCADE-Milano.swagger.json` | Nessuna colonna `email` nelle tabelle contatti e nessuna esposizione agli espositori | `grezzo.contatti_2025` e `pulito.contatto` non hanno colonna `email` e non sono esposte da nessuna API | OK |
| 12. Blocco tentativi ripetuti di password (rate limit login) | Lettura della regola nel codice (`TentativiDiAccesso`) e dei test automatici (`GestioneAccessoTest`) | Blocco temporaneo dopo 5 tentativi errati in 15 minuti | Nel codice: 5 errori in 15 minuti bloccano l'email per 15 minuti; ci sono test automatici, ma la regola non è stata riprovata sull'ambiente pubblicato | OK da codice e test, non provato su Azure |

## Cosa ho deciso

Tutti i tentativi non autorizzati sono stati respinti con codice `401` o `403` e nessuna vista o API espone dati personali di minori, colonne `email` nei contatti o record di `contatti_stand_2025`. Non si sono verificate perdite di dati che richiedano blocco immediato del team.

## Cosa resta aperto

- **Test con sessione autenticata fra `demo.espositore1` (`ESP9001`) e `demo.espositore2` (`ESP9002`):** fatti il 2/12 su Azure (`prova-dopo.md`, riga «Isolamento espositori»): ognuno vede solo il suo stand, un `codice_stand` aggiunto all'indirizzo è ignorato e `/api/stand`, `/api/presenze` e `/api/contratti` rispondono `403`. Restano non controllati: cosa vedono staff e ufficio, una sessione chiusa dopo il login e il contenuto (non solo i nomi delle colonne) delle risposte.
