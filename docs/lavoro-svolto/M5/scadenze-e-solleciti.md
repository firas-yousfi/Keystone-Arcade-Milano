# M5-T2 · Flusso Power Automate: Scadenze e solleciti

## Obiettivo
Automazione giornaliera che verifica i contratti firmati dell'edizione corrente (`2026`) e invia notifiche e-mail mirate per le rate di acconto e saldo non ancora saldate in corrispondenza delle tre finestre temporali previste dal processo commerciale.

## Collocazione nell'ambiente
- **Ambiente:** `ARCADE-dev`
- **Soluzione:** `ARCADE`
- **Nome flusso:** `Scadenze e solleciti`
- **Tipo:** Flusso cloud pianificato (*Recurrence* — esecuzione giornaliera ogni `1 giorno` alle `08:30`)

## Logica implementata
1. **Lettura contratti (`Elenca i contratti` — connector `ARCADE Milano`):**
   - Recupera i contratti filtrati per `edizione = 2026` e `stato = firmato`.
2. **Calcolo delle date bersaglio (`Componi`):**
   - `ScadenzaFra7Giorni`: `formatDateTime(addDays(utcNow(), 7), 'yyyy-MM-dd')` → promemoria preventivo (`-7 giorni`).
   - `ScadutaDa1Giorno`: `formatDateTime(addDays(utcNow(), -1), 'yyyy-MM-dd')` → primo sollecito di pagamento (`+1 giorno`).
   - `ScadutaDa16Giorni`: `formatDateTime(addDays(utcNow(), -16), 'yyyy-MM-dd')` → segnalazione per passaggio all'amministrazione (`+16 giorni`).
3. **Iterazione su contratti e rate (`Applica a ogni` → `Applica a ogni 2`):**
   - Cicla sui contratti restituiti (`body`) e sul relativo elenco `pagamenti`.
   - Verifica tramite blocco `Condizione` (operatore `O`) se la `scadenza` della rata coincide con una delle tre date bersaglio (`-7`, `+1`, `+16` giorni).
   - Verifica tramite condizione `Rata non pagata` che il campo `data_pagamento` sia `null`.
4. **Invio notifica (`Invia un messaggio di posta elettronica (v2)` — Office 365 Outlook):**
   - Compone dinamicamente l'oggetto distinguendo la fase (`Promemoria scadenza (-7 gg)`, `Sollecito pagamento scaduto (+1 gg)`, `Passaggio Amministrazione (+16 gg)`) e riporta nel corpo ragione sociale, codice stand, tipo rata, data di scadenza e importo previsto.
   - Durante i test in `ARCADE-dev` il destinatario è vincolato esclusivamente all'indirizzo interno di verifica (`babacar.sy@edu-its.it`).

## Esito dei test
- Esecuzione manuale avviata con esito positivo (`L'esecuzione del flusso è riuscita`, 0 errori e 0 avvisi).
