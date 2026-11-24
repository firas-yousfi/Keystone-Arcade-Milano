# M5 - T3 · Campagna di rinnovo

## Obiettivo
Realizzare un flusso cloud manuale nella soluzione **ARCADE** (ambiente `ARCADE-dev`) per avviare la campagna di rinnovo e prelazione stand verso la nuova edizione della fiera, includendo una conferma esplicita prima dell'invio per prevenire esecuzioni accidentali.

## Componenti implementati

### Flusso Power Automate: `Campagna di rinnovo`
* **Ambiente / Soluzione:** `ARCADE-dev` → Soluzione `ARCADE`
* **Trigger manuale (`Attiva un flusso manualmente`):**
  * `EdizioneRinnovo` (Testo, valore predefinito `2027`): anno dell'edizione oggetto del rinnovo.
  * `ConfermaInvio` (Sì/No booleano): interruttore di sicurezza obbligatorio per autorizzare l'invio massivo.
* **Controllo anti-errore (`Condizione`):**
  * Verifica `ConfermaInvio è uguale a true` (espressione booleana `true`).
  * **Ramo `Se no`:** termina immediatamente il flusso senza leggere dati né inviare comunicazioni.
  * **Ramo `Se sì`:** procede con l'estrazione dei dati e l'invio degli inviti.
* **Lettura dati (Connettore personalizzato `ARCADE Milano`):**
  * **`Legge il listino`:** recupera le tariffe e le condizioni economiche per l'edizione `2027`.
  * **`Elenca i contratti`:** filtra i contratti dell'edizione precedente (`edizione = 2026`, `stato = firmato`) per individuare gli espositori aventi diritto alla prelazione.
* **Notifica agli espositori (`Applica a ogni` → `Invia un messaggio di posta elettronica (v2)`):**
  * Iterazione sui contratti firmati restituiti da `Elenca i contratti`.
  * **Destinatari in fase di test:** indirizzi interni del team (`babacar.sy@edu-its.it; firas.yousfi@edu-its.it`) al posto degli indirizzi reali dei clienti.
  * **Contenuto dinamico:** ragione sociale (`ragione_sociale`), codice stand attuale (`codice_stand`), edizione di riferimento (`EdizioneRinnovo`) e condizioni di prelazione.

## Verifiche eseguite
1. **Verifica flusso (Flow Checker):** `0` errori e `0` avvisi.
2. **Prova 1 — Esecuzione senza conferma (`ConfermaInvio = No`):** flusso terminato correttamente in `0s` nel ramo `Se no`, nessuna e-mail inviata.
3. **Prova 2 — Esecuzione con conferma (`ConfermaInvio = Sì`, `EdizioneRinnovo = 2027`):** condizione valutata `true`, esecuzione completa di `Legge il listino`, `Elenca i contratti` e invio delle e-mail di prova esclusivamente agli indirizzi del team.
