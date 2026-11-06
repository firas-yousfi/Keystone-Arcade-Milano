# M3 - T5 · Congelamento contratto API v1

**Responsabile:** Firas Yousfi
**Data:** 6/11/2026
**Ramo:** `m3-t5-congelamento-contratto-api-v1`
**Decisione:** `docs/decisioni/2026-11-06-congelamento-contratto-api-v1.md`

## Cosa è stato fatto

- Portate nella specifica `api/specifica/arcade-openapi-2.0.json` le correzioni delle risposte del cliente del 5/11: parametri dell'edizione nel listino (`validita_preventivo_giorni`, `soglia_sconto_senza_approvazione`, `aliquota_iva`; `data_limite_vendite` c'era già), scadenza, IVA e totale con IVA nel preventivo, errore `409` «Preventivo scaduto» alla firma, sconto massimo 0.2 senza «provvisorio», importo del pagamento facoltativo, descrizioni delle presenze (stima, capienze e soglia dal database).
- **Commento dell'approvazione obbligatorio sempre**, anche quando si approva (`required` e `minLength` in `EsitoApprovazione`; `422` senza commento). Aggiornate di conseguenza M3 - T9 (l'API) e M5 - T1 (il flusso di approvazione).
- `info.version` era già `1.0.0` nella bozza del 4/11 e resta `1.0.0`. La descrizione generale dice ora la versione e la regola di modifica.
- Aggiornata la guida `api/specifica/LEGGIMI.md`: sezione «Versione e regola di modifica» e le verifiche in più.
- Scritta la decisione `docs/decisioni/2026-11-06-congelamento-contratto-api-v1.md`: cosa si congela, le correzioni con la risposta del cliente da cui vengono, cosa non cambia, cosa non è nel file, regola di modifica, punti chiusi il 6/11.
- **Note nelle task di chi usa il contratto:** Andrea Comin (M3 - T7: importa la 1.0.0 e scrive l'esito, poi avvisa Vincenzo e Andrea Asselle), Vincenzo (M3 - T6: l'API finta risponde secondo la 1.0.0), Andrea Asselle (M4 - T2: i campi del preventivo sono nel contratto), Babacar (M5 - T1: il commento si chiede sempre). M3 - T6 e M3 - T7 ora dipendono anche da M3 - T5, che le sblocca.
- Il file della specifica è stato modificato con sostituzioni di testo, senza riscriverlo: la formattazione non cambia e la differenza in git mostra solo i punti toccati.

## Come è stato provato

- Controllo strutturale con lo script `_fuori-repository/strumenti-di-controllo/controlla-specifica.mjs`. Sul file nuovo passano tutti i 24 controlli: JSON valido, senza BOM, `swagger` 2.0, versione 1.0.0, meno di 1 MB, dodici operazioni con gli `operationId` concordati e unici, nessun percorso di classifica o passaporto, tutti i `$ref` risolti, nessuna definizione inutilizzata, il commento obbligatorio e i campi del 5/11 al loro posto.
- Lo stesso script sul file della bozza (`origin/main`) ne boccia dieci: i campi del 5/11 e il commento.
- Con otto difetti inseriti a mano su una copia (campo tolto, riferimento rotto, versione 1.0.1, tredicesima operazione, `operationId` doppio, sconto massimo 0.3, importo del pagamento obbligatorio, commento di nuovo facoltativo) lo script trova ogni difetto. Sulla copia riscritta senza difetti non dà falsi allarmi.

## Cosa è stato deciso

- Al SAL 1 il cliente e il docente hanno confermato le scelte del team (comunicato da Firas il 6/11): nessuna osservazione da accogliere o scartare sul contratto; la strada A vale come confermata.
- I tre campi del preventivo (`valido_fino_al`, `iva_eur`, `totale_con_iva_eur`) stanno nel `Contratto`, non in un oggetto a parte. È una scelta nostra e non è provata: l'importazione si prova in M3 - T7.
- La prova di importazione nel connector non si fa in questa task ma in M3 - T7, da Andrea Comin (decisione di Firas, 6/11).
- Commento dell'approvazione obbligatorio sempre, per la risposta del cliente («approva o rifiuta con un commento»).

## Cosa resta aperto

- **Importazione nel connector:** la prova e il suo esito sono in M3 - T7 (Andrea Comin). Non è stata fatta in questa task.
- **Avvisi:** Andrea Comin avvisa Vincenzo e Andrea Asselle quando l'importazione è riuscita; le note con i campi nuovi sono già nelle loro task.
- **Aliquota IVA** (0.22) e **capienze** dei padiglioni: provvisorie, stanno nel database e non cambiano la versione del contratto.

## Cosa non è stato fatto

- Nessuna validazione con uno strumento Swagger/OpenAPI: non c'è nel progetto e non si installa niente sul computer. Il controllo è strutturale.
- Nessuna modifica allo schema dei dati (M2 - T4) né alle tre chiamate fuori dal connector (`POST /api/ingressi`, `POST /api/visite`, `GET /api/espositori/me/visite`): non sono in questo file.
