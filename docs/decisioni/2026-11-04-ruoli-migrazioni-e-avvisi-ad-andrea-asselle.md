# Ruoli, numeri delle migrazioni e avvisi ad Andrea Asselle

Deciso il 4/11/2026 da Firas Yousfi, dopo aver unito le correzioni della pull request 135. Completa `docs/decisioni/2026-11-04-correzioni-dopo-il-controllo-di-m2-t3-m1-t7-m3-t4.md`, che non si riscrive: dove i due testi dicono cose diverse vale questo. Stato: `[DECISO]`. Persone, ore e date delle task non cambiano.

## 1. `direzione` non è un ruolo

- **Cosa non combaciava.** La tabella dei ruoli di `matrice-ruolo-dato.md` (M1 - T3) dice «Direzione, Power BI, ruolo: Nessuno, non passa dall'API». La riga 23 dello stesso file diceva che l'«osservatore» della demo è un utente `direzione`. Alessio (M2 - T3) l'ha segnalato nel dizionario come «da decidere».
- **Cosa si è scelto.** I ruoli sono quattro: `amministratore`, `commerciale`, `staff`, `espositore`. Lo dicono `operazioni-api.md` («Non ci sono altri ruoli»), la specifica, `V006__accesso.sql` e la tabella della matrice. La direzione guarda il report Power BI con un utente di sola lettura sullo schema `kpi` e non ha un utente nell'API. In tutta la demo l'approvatore è un utente `amministratore`; l'osservatore è la persona che guarda, senza utente.
- **Scartato:** un quinto ruolo `direzione`. Cambierebbe schema, specifica, matrice e M7 - T3 per una persona che non chiama l'API.
- **Cosa cambia:** `matrice-ruolo-dato.md` (righe 23, 140 e 143), `operazioni-api.md` (riga 655), `M8 - T11` (Obiettivo, passo 2 e la riga uguale di `README-STATO.md`), il dizionario dati (voce «Ruolo `direzione`»).

## 2. Le quattro righe di `accesso.ruolo` le scrive M2 - T4

- **Il problema.** `accesso.ruolo` non ha righe e nessuna task le scrive. `accesso.utente.codice_ruolo` ha una chiave esterna sul ruolo, quindi il primo utente creato (M2 - T14, M7 - T3, M8 - T11) darebbe errore. Il dizionario diceva che le inserisce «chi carica i dati (M2 - T9, M2 - T10, M8 - T11)», ma nessuno di quei testi lo dice.
- **Cosa si è scelto.** M2 - T4 (Alessio, 6/11, 1 ora) scrive le quattro righe, con la descrizione del dizionario (§6), in una migrazione nuova, e aggiorna il `COMMENT ON TABLE accesso.ruolo`, che oggi dice che le righe non sono nelle migrazioni.
- **Scartato:** correggere `V006` (M2 - T4 dice di non riscrivere i file già dati agli altri); uno script di avvio (un database nuovo resterebbe senza ruoli finché qualcuno non lo lancia).
- **Cosa cambia:** `M2-T4` (Contesto, Cosa produrre, passo 3, Fatto quando e comando di prova), il dizionario dati (decisione 6 e voce «Quattro righe di `accesso.ruolo`»), `db/LEGGIMI.md` (limiti noti).

## 3. Numeri delle migrazioni

`M2-T4` chiedeva `V007__correzioni_v1.sql`, ma `V007` è già `V007__ruoli_database.sql` (M2 - T3). Ora M2 - T4 usa il numero successivo all'ultima migrazione di `db/migrazioni/`, cioè `V008`. `M2-T16` diceva `V008__vista_rinnovi.sql`: ora dice «o il numero successivo», come già `M2-T11`.

## 4. Avvisi ad Andrea Asselle

Scritti nelle sue task, perché li legga e li risolva lui:

| Task | Cosa mancava o era vecchio | Cosa dice ora |
|---|---|---|
| M4 - T1 | Due punti della Contesto erano attaccati sulla stessa riga. Il ramo di Andrea è stato staccato prima della pull request 134, che ha cambiato questa task. Non c'era cosa fa l'app con un utente che non è `amministratore` né `commerciale` | Punti separati. «Novità del 4/11»: porta nel ramo `origin/main` e rileggi la specifica. Con `staff`, `espositore` o `403` di `chiSonoIo` l'app non mostra pulsanti ma un messaggio: richiesta nuova, aggiunta a passo 4, «Fatto quando» e prova a mano |
| M4 - T2 | Non diceva che `quantita` è intera e che lo sconto va come frazione (0,10 e non 10) | «Novità del 4/11» nella Contesto |
| M4 - T3 | Elencava gli stati «preventivo, in approvazione, firmato»: `preventivo` non è uno stato dell'API, e mancavano gli altri. Non diceva che `chiusore` è l'email | I sei stati dell'API e `chiusore` in testo |
| M8 - T6 | Il passo 2 faceva preparare a lui persone e utenti, ma dal 31/10 li crea M8 - T11, da cui la task dipende | Usa gli utenti di M8 - T11; chi osserva non ha un utente; i dati di prova si ripuliscono come dice quel documento |

La richiesta nuova di M4 - T1 (messaggio per chi non ha il ruolo) è una scelta di Firas, non un errore: se per 4 ore pesa troppo, Andrea lo dice a Firas.

## 5. Come si è controllato

- Lo script del 4/11 ora cerca anche: nessun «utente `direzione`» nella matrice, M8 - T11 senza «osservatore» tra gli utenti, le quattro righe di `accesso.ruolo` in M2 - T4, `V008` al posto di `V007` in M2 - T4, i sei stati in M4 - T3, la `quantita` in M4 - T2 e gli avvisi in M4 - T1 e M8 - T6. Sui file corretti dà 0 problemi.
- Rimessi i difetti in una copia, li trova tutti.
- La riga di M8 - T11 in `README-STATO.md` è uguale all'Obiettivo della task: `analizza-task.mjs` (sezione K) non segnala differenze. `verifica-coerenza.mjs` resta a 91 problemi, tutti «la raccolta non è elencata in Sblocca».

## Cosa resta aperto

- M8 - T11 toglie utenti e dati di prova, ma non dice nulla dei contratti che M8 - T6 crea durante la prova: chi li ripulisce lo decide Alessio con Andrea Asselle quando arriva M8 - T11.
- Il resto dei punti aperti della nota «Correzioni dopo il controllo di M2 - T3, M1 - T7 e M3 - T4» (prova su Docker, validazione e importazione della specifica) resta com'è. Le due scelte sui ruoli sono chiuse qui.
