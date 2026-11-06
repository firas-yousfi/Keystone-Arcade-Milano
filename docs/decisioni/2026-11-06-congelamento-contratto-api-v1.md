# Congelamento del contratto API v1 (M3 - T5)

Preparata il 6/11/2026 per Firas Yousfi. Stato: `[DECISO]` il 6/11/2026 da Firas Yousfi, dopo il SAL 1: la versione 1.0.0 è congelata. Le fonti delle correzioni sono le risposte scritte del cliente del 5/11 (`SAL 1/risposte-del-cliente-sal1.md`) e la nota `2026-11-05-risposte-del-cliente-al-sal-1.md`, sezione 4.

## 1. Cosa si congela

- **Versione:** `1.0.0`, in `info.version` di `api/specifica/arcade-openapi-2.0.json`.
- **Il contratto è questo file**, OpenAPI 2.0 (M3 - T4), con le dodici operazioni del connector: `chiSonoIo`, `leggiListino`, `elencoStand`, `elencoEspositori`, `creaPreventivo`, `elencoContratti`, `registraEsitoApprovazione`, `firmaContratto`, `registraPagamento`, `elencoAnomalie`, `aggiornaAnomalia`, `leggiPresenze`. Percorsi, metodi, `operationId` e header di autenticazione (`X-Api-Key`, `X-Utente-Email`) non cambiano rispetto alla bozza del 4/11.
- **Lo schema dei dati v1 si congela a parte**, in M2 - T4 (migrazione V008).

## 2. Cosa è cambiato rispetto alla bozza

| Cosa | Dove nella specifica | Fonte (risposta del cliente) |
|---|---|---|
| Il listino restituisce anche `validita_preventivo_giorni` (30), `soglia_sconto_senza_approvazione` (0.10) e `aliquota_iva` (0.22, da confermare). `data_limite_vendite` (3/12/2026 per il 2026) c'era già: ora ha la descrizione | `Listino.parametri_edizione` | 10 (C7), 11d (C8), 12 (N3), 14a (N8) |
| La risposta di `creaPreventivo` ha `valido_fino_al`, `iva_eur` e `totale_con_iva_eur`. Contratti e pagamenti restano sull'imponibile | `Contratto` (campi presenti solo nel preventivo) e testo di `creaPreventivo` | 12 (N3), 14a (N8) |
| Un preventivo con sconto fino al 10% nasce «da firmare»; oltre il 10% e fino al 20% nasce «in approvazione» | testo di `creaPreventivo` e di `Contratto.stato` | 10 (C7) |
| La firma di un preventivo scaduto risponde `409` «Preventivo scaduto» | `firmaContratto`: risposta `409` con la sua descrizione | 14a (N8) |
| Lo sconto massimo è 0.2 e non è più «provvisorio»; fino a 0.10 decide chi vende, oltre serve il direttore commerciale | `NuovoPreventivo.sconto_pct` | 10 (C7) |
| **Il commento dell'approvazione è obbligatorio sempre**, anche quando si approva: senza commento l'API risponde `422` | `EsitoApprovazione` (`required` e `minLength`) e testo di `registraEsitoApprovazione` | 10 (C7) |
| `importo_eur` del pagamento resta facoltativo: bastano le date, gli importi si ricavano da acconto e saldo | `NuovoPagamento.importo_eur` | 11b (C8) |
| Le presenze sono una stima (ogni lettura valida è una persona, permanenza regolabile); capienze e soglia di avviso vengono dal database; le capienze sono provvisorie finché il cliente non comunica quelle ufficiali | `leggiPresenze`, `Presenze.soglia_pct`, `Presenze.capienze_provvisorie` | 6 (C1), 7 (C2), 20 (N5) |
| La descrizione generale dice la versione e la regola di modifica, non più «valori provvisori» in generale | `info.description` | — |

**Scelta di forma.** I tre campi del preventivo sono nel `Contratto`, che è già la risposta di `creaPreventivo`, e non in un oggetto a parte: uno schema solo è più semplice per il connector. È una scelta nostra, non provata: l'importazione si prova in M3 - T7.

## 3. Cosa non cambia

- Le operazioni restano dodici: **nessuna operazione nuova**.
- `GET /api/classifica` e `GET /api/passaporto/{codice_biglietto}` non entrano nella v1: per questa edizione il cliente non realizza il passaporto (risposta 16).
- Gli stati del contratto, i filtri di `elencoContratti` e la gestione delle anomalie non cambiano.

## 4. Cosa non è in questo file

Le chiamate che non passano dal connector non sono nella specifica: `POST /api/ingressi`, `POST /api/visite` (con `scansionato_da = stand` e l'ora del server), `GET /api/espositori/me/visite` e il login delle pagine web. La loro forma è in `docs/lavoro-svolto/M1/operazioni-api.md` e la fissano M7 - T4, M7 - T7 e M7 - T3.

## 5. Regola di modifica

Da qui si cambia solo con il sì di Firas e aumentando la versione. Numerazione: `1.0.1` se cambiano solo le descrizioni; `1.1.0` se si aggiungono campi o parametri facoltativi; `2.0.0` se cambia o sparisce qualcosa che già funziona (un percorso, un `operationId`, il nome di un campo, un campo obbligatorio nuovo). Ogni cambio va riportato nel connector (M3 - T7), nell'API (M3 - T8 e T9), in Power Apps (M4) e nei flussi (M5): costa lavoro a tre persone del BAD.

## 6. Punti chiusi il 6/11

1. **Osservazioni del SAL 1 e risposta del docente (D1, D2).** Al SAL 1 il cliente e il docente hanno confermato le scelte del team (comunicato da Firas il 6/11). Nessuna osservazione sul contratto da accogliere o scartare. La strada A (D1) vale come confermata dal docente: M3 e M4 restano come da piano.
2. **Prova di importazione nel connector.** La fa Andrea Comin in M3 - T7 (decisione di Firas, 6/11), con una nota nella sua task che dice cosa fare e di avvisare Vincenzo (API finta, M3 - T6) e Andrea Asselle (Power Apps, M4 - T2) quando è riuscita. Vincenzo e Andrea Asselle hanno già una nota con i campi nuovi nelle loro task. L'esito lo scrive Andrea Comin in `docs/lavoro-svolto/M3/connettore-prove.md`; se l'importazione si lamenta, avvisa Firas.
3. **Commento dell'approvazione: obbligatorio sempre.** Nella bozza `commento` era obbligatorio solo se l'esito era «rifiutato». Il cliente ha scritto che il direttore commerciale «approva o rifiuta con un commento» e il mockup dice «un solo passaggio, con un commento»: per questo il commento si chiede in tutti e due i casi. Non cambia la forma del contratto, solo la regola. Aggiornate M3 - T9 (l'API risponde `422` senza commento) e M5 - T1 (il flusso chiede il commento anche quando si approva).
4. **Valori provvisori che non sono nel contratto:** aliquota IVA (0.22, da confermare con il cliente) e capienze dei padiglioni (P1 14.000, P2 4.200, P3 2.300). Stanno nel database e si cambiano senza cambiare la versione.

## 7. Come è stata controllata

Uno script fuori dal repository (`_fuori-repository/strumenti-di-controllo/controlla-specifica.mjs`) verifica: JSON valido e senza BOM, `swagger` 2.0, versione 1.0.0, meno di 1 MB, dodici operazioni con gli `operationId` concordati e unici, nessun percorso di classifica o passaporto, tutti i `$ref` risolti, nessuna definizione inutilizzata, il commento obbligatorio e i campi della sezione 2. Sul file nuovo passano tutti i 24 controlli; sul file della bozza ne falliscono dieci, quelli del 5/11 e del commento; con otto difetti inseriti a mano (campo tolto, riferimento rotto, versione sbagliata, tredicesima operazione, `operationId` doppio, sconto massimo al 30%, importo del pagamento obbligatorio, commento di nuovo facoltativo) ogni difetto è trovato. Non è una validazione con uno strumento Swagger e non sostituisce l'importazione nel connector (M3 - T7).
