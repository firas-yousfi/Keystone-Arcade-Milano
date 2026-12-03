# M9 - T7 · Prova «approva» e pulizia dei contratti di prova

Autore: Andrea Asselle · Squadra: BAD · Data: 3/12/2026

Dopo le prove del 3/12 ho provato l'approvazione con chi approverà alla demo e ho tolto dal database di Azure i contratti creati per provare, così che per il SAL del 4/12 restino solo i due dimostrativi. Il documento dice cosa ho fatto, come l'ho provato, cosa ho deciso e cosa resta aperto. Chiude la bozza `docs/lavoro-svolto/M8/preparazione-prove-demo.md`.

## Cosa ho fatto

- **Prova «approva».** Sul preventivo `C2026-9007` (stand `P2-B07`) è partita la richiesta di approvazione e Firas ha risposto «approva» il 3/12; richiesta e risposta sono avvenute fra le 10:19 e le 10:21. Il contratto è risultato «da firmare» nell'elenco del database letto prima della pulizia.
- **Pulizia.** Dal database `arcade` di Azure ho tolto cinque contratti di prova, con le loro righe e i loro pagamenti: `C2026-9003`, `C2026-9004`, `C2026-9005`, `C2026-9006` e `C2026-9007`. Ho lavorato da Azure Cloud Shell con `psql` e l'utente `arcade_admin`, perché la macchina virtuale del lavoro non era raggiungibile.
- **Controllo finale.** Ho riletto i contratti del 2026 e del 2027 con una `SELECT`.
- **Messaggi.** A pulizia fatta, il 3/12, ho scritto ad Andrea Comin (per M9 - T11, prima del SAL), a Babacar (per M9 - T9, dopo il SAL) e a Firas per dirgli che ho finito. Ad Andrea Comin ho scritto che nel 2027 non c'è nessun contratto, perché `C2027-0001` non esisteva.

## Come l'ho provato

Prima di cancellare ho letto l'elenco dei contratti del 2026 e del 2027 e ho contato le righe da togliere. Le `DELETE` sono state fatte in una transazione, nell'ordine di `docs/lavoro-svolto/M4/contratto.md` («Cosa resta aperto», punto 2): pagamenti, righe di contratto, contratti. Il `COMMIT` è venuto dopo aver confrontato i numeri.

| Tabella | Righe contate prima | Righe tolte dalla `DELETE` |
|---|---|---|
| `commerciale.pagamento` | 2 | 2 |
| `commerciale.riga_contratto` | 11 | 11 |
| `commerciale.contratto` | 5 | 5 |

I contratti tolti:

| Contratto | Stand | Stato prima della pulizia | Origine |
|---|---|---|---|
| `C2026-9003` | `P1-A09` | firmato (firma del 1/12) | prova del 1/12 |
| `C2026-9004` | `P1-A10` | annullato | prova del 1/12 |
| `C2026-9005` | `P1-C07` | annullato | prova di approvazione del 2/12 |
| `C2026-9006` | `P1-A14` | da firmare | secondo preventivo del 2/12 |
| `C2026-9007` | `P2-B07` | da firmare | prova «approva» del 3/12 |

Dopo il `COMMIT` la `SELECT` sui contratti del 2026 e del 2027 ha dato due righe: `C2026-9001` (`P1-Z91`, firmato) e `C2026-9002` (`P1-Z92`, firmato). Nel 2027 non c'è nessun contratto.

## Cosa ho deciso

- **La lista dei contratti da togliere.** `C2026-9003…9006` sono quelli della tabella di `preparazione-prove-demo.md`. `C2026-9007` era l'unico altro contratto del 2026 e l'ho tolto dopo aver controllato che fosse quello della mia prova «approva».
- **Il contratto 2027.** La task dice che nel 2027 deve restare `C2027-0001`, ma nel database non c'era: nel 2027 non c'è nessun contratto. Non ho creato niente. La situazione coincide con `istruzioni-demo.md` (sezione 2, punto 2: «nessun contratto 2027»). La descrizione della task andrebbe corretta.
- **Gli stand.** Il loro stato viene dai contratti (`contratto.md`), quindi gli stand dei contratti tolti tornano liberi. Non l'ho controllato nell'app.

## Cosa resta aperto

1. **`npm run demo -- --stato` non è stato lanciato.** Il passo 5 della task lo chiede, ma non avevo Node.js e la macchina virtuale non era raggiungibile. Va lanciato prima del SAL da chi ha l'ambiente (conta anche gli eventi del simulatore e le righe di stato dell'allerta, che la `SELECT` non guarda).
2. **Power BI.** Dopo «Aggiorna» il report deve tornare a 2 stand: lo controlla Andrea Comin in M9 - T11.
3. **Direttore commerciale.** Per la prova ha approvato Firas, con il suo indirizzo scritto in Gestione. Alla demo approva Andrea Comin, non Firas come scrivevano la task e `istruzioni-demo.md`: dopo la prova ho rimesso il suo indirizzo come `direttore_commerciale`. Il 4/12, a T − 25 minuti, si controlla soltanto che ci sia ancora. Con Andrea Comin l'«approva» non è stato provato (solo il rifiuto, il 2/12).
4. **Altre prove prima del SAL.** Ogni contratto creato da ora in poi nel 2026 va tolto di nuovo con la stessa sequenza.
