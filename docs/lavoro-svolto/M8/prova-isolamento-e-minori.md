# M8 - T5 · Prova di isolamento e minori

Autore: Babacar Sy. Data: 29/11/2026.

## Obiettivo e perimetro

Verifica controllata sull'ambiente Azure (`https://arcade-keystone-vera-dfhka4edf9hnfne9.norwayeast-01.azurewebsites.net`) e sullo schema PostgreSQL (`V001`–`V021`) dell'isolamento tra ruoli/espositori, del blocco delle richieste non autenticate o con credenziali non valide e della protezione dei dati personali e dei minori (14–17 anni e fasce protette). I controlli sui passaporti/timbri sono esclusi dal perimetro.

## Riepilogo dei tentativi eseguiti

| # | Livello | Tentativo / Controllo | Esito atteso | Esito ottenuto | Stato |
|---|---|---|---|---|---|
| 1 | API / Portale | `GET /api/espositori/me/visite` senza sessione | Blocco `401` | `401 Non autorizzato` | OK |
| 2 | Login web | `POST /web/login` con email inesistente (`prova.inesistente@esempio.test`) | Blocco login | `403 Non consentito` | OK |
| 3 | API / Portale | `GET /api/espositori` senza sessione | Blocco `401` | `401 Non autorizzato` | OK |
| 4 | API Commerciale | `GET /api/contratti` senza sessione | Blocco `401` | `401 Non autorizzato` | OK |
| 5 | API Staff | `GET /api/presenze` senza sessione | Blocco `401` | `401 Non autorizzato` | OK |
| 6 | API Quarantena | `GET /api/anomalie` senza sessione | Blocco `401` | `401 Non autorizzato` | OK |
| 7 | API Connector | `GET /api/io` con header `X-Api-Key` non valido | Blocco `401` | `401 Non autorizzato` | OK |
| 8 | API Gestione | `GET /api/listino`, `/api/stand`, `/api/preventivi` senza sessione | Blocco `401` | `401 Non autorizzato` | OK |
| 9 | Isolamento Espositore | Query di `GET /api/espositori/me/visite` per `ESP9001` vs `ESP9002` (riferimento `dati-di-prova.md`) | Solo stand proprio | `ESP9001` vede solo `P1-Z91` (1.102 visite); `ESP9002` solo `P1-Z92` (729 visite) | OK |
| 10 | Database / Ruoli | Verifica permessi `ruolo_api` e `ruolo_analisi` in `V007__ruoli_database.sql` | Principio del minimo privilegio | `ruolo_api` non può creare utenti (`UPDATE` limitato a `password_hash`, `deve_cambiare_password`); `ruolo_analisi` in sola lettura sulle viste KPI | OK |
| 11 | Protezione Minori | Verifica vincoli `V003__pulito.sql` su `pulito.biglietto` | Nessun dato personale per minori | Vincoli `ck_biglietto_minore` e `ck_biglietto_adulto` forzano `trattato_come_minore = true` su fasce `0-7`, `8-13`, `14-17`, `famiglia`, `non indicata` senza dati personali associati | OK |
| 12 | Contatti & Quarantena | Verifica isolamento `grezzo.contatti_stand_2025` e schema `quarantena` (`V001`, `V002`, Swagger) | Nessuna esposizione contatti/minori agli espositori | `grezzo.contatti_stand_2025` confinata nello schema `grezzo` non esposto da API/portale; `quarantena.riga_quarantena` accessibile solo ai ruoli interni | OK |

## Conclusioni

Tutte le 12 verifiche sono state superate senza alcuna fuga di dati personali, contatti storici o informazioni relative ai minori.
