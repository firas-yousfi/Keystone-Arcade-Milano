# M5-T1 · Flusso Power Automate: Approvazione sconti

## Obiettivo
Automazione del processo di approvazione commerciale per i preventivi che applicano uno sconto superiore alla soglia standard del 10%, garantendo il rispetto dei limiti aziendali (nessuna approvazione fino al 10%, richiesta di approvazione con commento obbligatorio tra il 10% e il 20%, blocco automatico oltre il 20%) e l'aggiornamento diretto dell'esito sul preventivo.

## Collocazione nell'ambiente
* **Ambiente:** `ARCADE-dev`
* **Soluzione:** `ARCADE`
* **Nome flusso:** `Approvazione sconti`
* **Tipo:** Flusso cloud istantaneo / automatizzato su richiesta preventivo (connesso a *ARCADE Milano* e *Standard approvals*)

## Logica implementata
1. **Verifica soglia di sconto (Condizione su percentuale sconto):**
   * **Sconto ≤ 10%:** approvato automaticamente senza intervento manuale del direttore commerciale.
   * **Sconto > 20%:** non ammesso; il flusso interrompe la richiesta e restituisce immediatamente esito negativo al preventivo secondo le regole commerciali.
   * **10% < Sconto ≤ 20%:** attiva l'iter di autorizzazione gerarchica.
2. **Richiesta di approvazione (*Start and wait for an approval* — connettore Standard approvals):**
   * Invia la richiesta di approvazione al direttore commerciale (indirizzata all'account di test `babacar.sy@edu-its.it` durante il collaudo in `ARCADE-dev`) riportando i dettagli del preventivo (cliente, importo, percentuale di sconto richiesta).
   * Richiede l'inserimento di un **commento** da parte dell'approvatore.
3. **Aggiornamento esito sul preventivo (Condizione su *Outcome* + connettore *ARCADE Milano*):**
   * Se approvato (`Approve`), aggiorna lo stato del preventivo come approvato registrando il commento del direttore commerciale.
   * Se rifiutato (`Reject`), aggiorna lo stato del preventivo come rifiutato riportando la motivazione nel campo note/commento.

## Casi provati e stima esecuzioni
* **Caso 1 — Sconto entro il 10% (es. 8%):** il flusso bypassa la richiesta di approvazione e conferma direttamente la validità del preventivo senza blocchi.
* **Caso 2 — Sconto tra il 10% e il 20% (es. 15%):** il flusso genera la richiesta di approvazione su Approvals/Outlook; a seguito dell'approvazione con commento, l'esito e la nota vengono salvati correttamente sul preventivo.
* **Caso 3 — Sconto oltre il 20% (es. 25%):** il flusso blocca la richiesta segnalando il superamento della soglia massima consentita senza inviare richieste di approvazione superflue.
* **Stima esecuzioni mensili:** circa **20–40 esecuzioni/mese** nei picchi della campagna commerciale (ben al di sotto della soglia di attenzione del piano).
* **Dipendenze da C7:** l'attivazione definitiva verso l'utente reale del direttore commerciale dipende dalla conferma dell'indirizzo e-mail definitivo del referente commerciale in produzione (in `ARCADE-dev` è configurato il destinatario di verifica).

## Esito dei test
Esecuzioni di verifica completate con esito positivo sui tre scenari previsti (`L'esecuzione del flusso è riuscita`, `0 errori` e `0 avvisi`).
