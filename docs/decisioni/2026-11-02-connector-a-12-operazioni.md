# Il connector ha 12 operazioni

Deciso il 2/11/2026 da Firas Yousfi, dopo aver letto `docs/lavoro-svolto/M1/operazioni-api.md` (M1 - T5). Stato: `[DECISO]`.

## Cosa si decide

Il connector della Power Platform passa da 9 a **12 operazioni**. Le 3 in più sono le minime che coprono le schermate e i flussi delle task, che con le 9 previste non potevano lavorare:

| Operazione | `operationId` | Serve a |
|---|---|---|
| `GET /api/espositori` | `elencoEspositori` | M4 - T2: scegliere l'espositore dall'anagrafica |
| `GET /api/contratti` | `elencoContratti` | M4 - T3, T4, T5 (elenco, scadenze, rinnovi) e flussi M5 - T1, T2, T3 |
| `POST /api/contratti/{id_contratto}/approvazione` | `registraEsitoApprovazione` | M5 - T1: scrivere l'esito dell'approvazione di uno sconto |

Le chiamate dell'API sono 17 (12 nel connector, 5 fuori: ingressi, visite, visite dell'espositore, classifica e passaporto, le ultime due proposte al cliente).

## Cosa cambia nelle task

- **M3 - T4** e **M3 - T7** si chiamano «(12 operazioni)»: titolo, ramo, nome del file della task e, per M3 - T4, del documento in `docs/lavoro-svolto/M3/`. Gli `operationId` di M3 - T4 sono 12.
- **M3 - T1, T2, T6, T10, M7 - T3, M9 - T3, M5 - T1, T2, T3, M4 - T4** dicono «dodici» o puntano alle operazioni nuove al posto di «se manca, fermati».
- **Chi scrive le 3 operazioni nuove:** `GET /api/espositori` in M3 - T8 (parte 1); `GET /api/contratti` e `POST /api/contratti/{id_contratto}/approvazione` in M3 - T9 (parte 2). Sull'API vera, il 12/11, ci sono le 9 operazioni commerciali; le altre 3 le scrivono M7 - T4 e T8 (M3 - T10 le segna «da riprovare»).

## Cosa resta aperto

- **Le ore di M3 - T8 e T9** non sono cambiate: il lavoro in più è circa 1 ora in M3 - T8 e 2 in M3 - T9, ed è di Firas, che nella settimana del 9/11 ha già un margine di −2.
- **Andrea Comin** è avvisato nelle sue task (M3 - T2, T4, T7 e T10), nel punto «Novità del 2/11».
- Su GitHub vanno aggiornati i titoli di M3 - T4 e M3 - T7 (lo script che allinea le issue lo fa).
