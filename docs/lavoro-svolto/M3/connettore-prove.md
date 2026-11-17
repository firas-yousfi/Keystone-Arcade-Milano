# Connettore ARCADE Milano: prove delle dodici operazioni (M3-T7)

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