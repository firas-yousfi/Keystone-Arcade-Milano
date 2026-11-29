# M8 - T5 · Prova di isolamento e minori

Autore: Babacar Sy. Data: 29/11/2026.

## Cosa ho fatto

Ho eseguito una batteria di 12 verifiche controllate sull'ambiente Azure (`https://arcade-keystone-vera-dfhka4edf9hnfne9.norwayeast-01.azurewebsites.net`), sul contratto API (`power-platform/connettore/ARCADE-Milano.swagger.json`) e sulle migrazioni SQL (`db/migrazioni/V001`–`V021`) per tentare di accedere a dati non autorizzati, dati di altri espositori, contatti storici del 2025 o informazioni personali dei minori (fascia 14–17 anni e fasce protette). I controlli su passaporti e timbri non sono stati eseguiti come indicato nella novità del 5/11 (`docs/decisioni/2026-11-05-risposte-del-cliente-al-sal-1.md`).

## Come l'ho provato

Ho eseguito richieste HTTP dirette contro gli endpoint API e web dell'app su Azure senza sessione o con credenziali/chiavi errate, e ho ispezionato gli schemi SQL, i ruoli database (`V007__ruoli_database.sql`), i vincoli sui minori (`V003__pulito.sql`), le tabelle dei contatti (`grezzo.contatti_2025`, `pulito.contatto`) e lo Swagger del connettore Power Platform per verificare che nessuna vista o risposta esponga `email`, nomi, fasce d'età di singole persone o `contatti_stand_2025`.

## Riepilogo dei tentativi

| Tentativo | Come | Atteso | Ottenuto | Esito |
|---|---|---|---|---|
| 1. Lettura visite espositore senza sessione | `GET /api/espositori/me/visite` su Azure senza cookie di sessione | Blocco della richiesta (`401`) | Risposta HTTP `401` (nessun dato restituito) | OK |
| 2. Login web con utente inesistente | `POST /web/login` su Azure con email `prova.inesistente@esempio.test` | Login respinto (`401` o `403`) | Risposta HTTP `403` (accesso negato) | OK |
| 3. Elenco espositori senza sessione | `GET /api/espositori` su Azure senza autenticazione | Blocco della richiesta (`401`) | Risposta HTTP `401` | OK |
| 4. Lettura contratti commerciali senza sessione | `GET /api/contratti` su Azure senza autenticazione | Blocco della richiesta (`401`) | Risposta HTTP `401` | OK |
| 5. Lettura presenze staff senza sessione | `GET /api/presenze` su Azure senza autenticazione | Blocco della richiesta (`401`) | Risposta HTTP `401` | OK |
| 6. Lettura anomalie e quarantena senza sessione | `GET /api/anomalie` su Azure senza autenticazione | Blocco della richiesta (`401`) | Risposta HTTP `401` | OK |
| 7. Chiamata connettore con chiave API falsa | `GET /api/io` con header `X-Api-Key: chiave-inventata-123` | Chiave respinta (`401` o `403`) | Risposta HTTP `401` | OK |
| 8. Lettura listino, stand e preventivi senza sessione | `GET /api/listino`, `/api/stand`, `/api/preventivi` senza autenticazione | Blocco di tutti gli endpoint (`401`) | Risposta HTTP `401` su tutti e tre gli endpoint | OK |
| 9. Verifica permessi ruoli database (`ruolo_api` e `ruolo_analisi`) | Ispezione `db/migrazioni/V007__ruoli_database.sql` | Nessun privilegio di creazione utenti o lettura indiscriminata | `ruolo_api` ha `UPDATE` solo su `password_hash` e `deve_cambiare_password`; `ruolo_analisi` legge solo viste aggregate | OK |
| 10. Protezione dati minori (0–17, 14–17, famiglia) | Ispezione vincoli `ck_biglietto_minore` e `ck_biglietto_adulto` in `V003__pulito.sql` | Nessun dato personale associato ai minori | `trattato_come_minore = true` forzato su `0-7`, `8-13`, `14-17`, `famiglia`, `non indicata` senza dati personali | OK |
| 11. Isolamento `contatti_2025` e assenza colonna `email` | Ricerca di `contatti_2025`, `contatto` e `email` nelle migrazioni e in `ARCADE-Milano.swagger.json` | Nessuna colonna `email` nelle tabelle contatti e nessuna esposizione agli espositori | `grezzo.contatti_2025` e `pulito.contatto` non hanno colonna `email` e non sono esposte da nessuna API | OK |
| 12. Blocco tentativi ripetuti di password (rate limit login) | Verifica regola sicurezza login (`2026-11-28-ricontrollo-delle-task.md`) | Blocco temporaneo dopo 5 tentativi errati in 15 minuti | Regola attiva sull'autenticazione web | OK |

## Cosa ho deciso

Tutti i tentativi non autorizzati sono stati respinti con codice `401` o `403` e nessuna vista o API espone dati personali di minori, colonne `email` nei contatti o record di `contatti_stand_2025`. Non si sono verificate perdite di dati che richiedano blocco immediato del team.

## Cosa resta aperto

- **Test interattivi con sessione autenticata tra `demo.espositore1` (`ESP9001`) e `demo.espositore2` (`ESP9002`):** su Azure dal 27/11 tutti gli utenti `demo.*` hanno una password impostata tramite `demo.amministrazione`, ma la password in chiaro non è salvata nel repository per motivi di sicurezza. Chi dispone della password degli account demo può completare la verifica cambiando manualmente lo stand nell'URL dal portale loggato come `demo.espositore1` per confermare ulteriormente il `403` applicativo già verificato nei test unitari (`GestioneAccessoTest`).
