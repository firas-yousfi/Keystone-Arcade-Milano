# M8 - Preparazione alle prove del 3/12 e alla demo del 4/12

Autore: Andrea Asselle · Squadra: BAD · Data: 2/12/2026, completato il 3/12/2026 con la pulizia dei dati e la prova di approvazione (M9 - T7: `docs/lavoro-svolto/M9/pulizia-dopo-le-prove.md`).

Il documento dice cosa è stato fatto per il messaggio di Firas del 2/12, come è stato provato, cosa è stato deciso e cosa resta aperto. Il messaggio aveva quattro punti: l'approvatore della demo, l'allerta col simulatore e la pulizia, il blocco di app e flussi fino al SAL, i messaggi che finiscono in Spam.

## Cosa ho fatto

- **Approvatore (punto 1).** In Gestione, scheda «Indirizzi», il «Direttore commerciale» era Alessio Bonina: l'ho sostituito con Andrea Comin, utente dell'organizzazione (con un indirizzo esterno la richiesta non nasce, `docs/lavoro-svolto/M4/chiedi-approvazione.md`). Per la demo `istruzioni-demo.md` (sezione 3, riga T − 25) prevedeva che approvasse Firas; il 3/12 si è deciso che alla demo approva Andrea Comin, quindi il campo resta Andrea Comin.
- **Prova della richiesta.** Dall'app ho creato un preventivo con sconto del 15% sullo stand `P1-C07` (contratto `C2026-9005`, «in approvazione») e ho premuto «Chiedi approvazione» **una volta sola**. Ho poi creato un secondo preventivo sullo stand `P1-A14` (contratto `C2026-9006`, «da firmare»).
- **Spam (punto 4).** «Ufficio commerciale» e «Amministrazione» in Gestione hanno la stessa casella Gmail del team. Dentro c'erano messaggi dei flussi finiti in Spam: li ho segnati tutti «non spam».
- **Allerta (punto 2).** Ho letto in sola lettura lo stato dei flussi in `ARCADE-dev`. Non ho acceso né modificato niente.
- **App e flussi (punto 3).** Non toccati.
- **Esportazione della soluzione.** Nessuna task chiede un'altra esportazione prima del 4/12: l'ultima è del 29/11 alle 16:36, la finale è in M9 - T2 (entro l'8/12).

## Come l'ho provato

| Prova | Esito |
|---|---|
| Richiesta di approvazione su `C2026-9005` | Il flusso «Approvazione sconti» è partito alle 16:44 e finito alle 16:46 (ora italiana), «Riuscito», senza azioni fallite. |
| Risposta di Andrea Comin | Ha rifiutato dalla pagina di Power Automate dove si scrive il commento. Dopo «Conferma» è comparso «L'approvazione non è più attiva», a flusso già concluso: compatibile con una risposta già registrata. Non l'ho trovato scritto nella documentazione Microsoft. |
| Esito sul contratto | `C2026-9005` risulta «annullato», con la nota dell'app «Preventivo rifiutato dal direttore commerciale: non si può firmare». |
| Stato dei flussi alle 17:00 circa | «Allerta soglia padiglione» spenta, con `giornoDiProva` vuota, `sogliaDiProva` a 0 e `origineDiProva` vuota. «Scadenze e solleciti» spenta. «Approvazione sconti» accesa. «Campagna di rinnovo» accesa, ma parte solo a mano. |
| Prova «approva» del 3/12 (M9 - T7) | Firas ha approvato la richiesta sul contratto `C2026-9007` (stand `P2-B07`), tra le 10:19 e le 10:21. Il contratto risultava «da firmare» nel database prima della pulizia. |

**Non provato** (il percorso «approva» è stato provato il 3/12: vedi l'ultima riga della tabella): il commento della risposta salvato nell'API; il confronto fra i flussi veri e la copia in Git (il 2/12 sera l'accesso di Azure era scaduto); se i prossimi messaggi arrivano in Posta in arrivo.

## Cosa ho deciso

- **Allerta per la prova del 3/12:** non la riaccendo, perché è già stata provata il 1/12 con il simulatore (3 avvisi, `prova-durante.md`). Se Vincenzo la vuole provare comunque, la accendo con `origineDiProva` = `simulatore`, `giornoDiProva` = `2025-12-20` e `sogliaDiProva` = `0,8`.
- **Allerta per la demo del 4/12:** resta come in `istruzioni-demo.md`, accesa a T − 50 minuti. La decisione sopra non vale per la demo.
- **Questo documento** si unisce dopo le prove, in una pull request sola.

## Dati di prova da togliere

Prima della demo il database deve avere solo `C2026-9001` e `C2026-9002` nel 2026 (`istruzioni-demo.md`, sezione 2, punto 2).

| Contratto | Stand | Stato | Origine |
|---|---|---|---|
| `C2026-9003` | `P1-A09` | firmato | prova del 1/12 |
| `C2026-9004` | `P1-A10` | annullato | prova del 1/12 |
| `C2026-9005` | `P1-C07` | annullato | prova di approvazione del 2/12 |
| `C2026-9006` | `P1-A14` | da firmare | secondo preventivo del 2/12 |

Si tolgono con la sequenza di `docs/lavoro-svolto/M4/contratto.md` («Cosa resta aperto», punto 2): prima `commerciale.pagamento`, poi `commerciale.riga_contratto`, poi `commerciale.contratto`, in una transazione, contando le righe prima. **Mai** `C2026-9001`, `C2026-9002` e `C2027-0001`, e mai `npm run demo -- --togli`.

**Esito della pulizia (3/12/2026).** Nel database di Azure ho tolto `C2026-9003`, `C2026-9004`, `C2026-9005` e `C2026-9006` della tabella e `C2026-9007` (stand `P2-B07`, «da firmare»), nato il 3/12 con la prova «approva». Prima ho contato le righe: 2 pagamenti, 11 righe di contratto e 5 contratti. Le tre `DELETE`, in una transazione e nell'ordine di `contratto.md`, ne hanno tolte 2, 11 e 5, poi ho fatto `COMMIT`. Dopo, nel 2026 restano solo `C2026-9001` e `C2026-9002`, e nel 2027 non c'è nessun contratto (come dice `istruzioni-demo.md`). Il dettaglio è in `docs/lavoro-svolto/M9/pulizia-dopo-le-prove.md`.

## Cosa resta aperto

1. **Approvazione:** provata il 3/12 con Firas (M9 - T7), con il suo indirizzo come direttore commerciale. Alla demo approva Andrea Comin: dopo la prova ho rimesso il suo indirizzo in Gestione. Il 4/12, a T − 25 minuti, controllare soltanto che `direttore_commerciale` sia ancora Andrea Comin. Con lui è stato provato il rifiuto (2/12) ma non l'«approva».
2. **Allerta del 4/12:** accenderla a T − 50 minuti e spegnerla a fine demo, con variabili e tre righe di stato rimesse a posto.
3. **Pulizia dei dati:** fatta il 3/12. Resta il controllo con `npm run demo -- --stato`, non ancora lanciato: lo fa chi ha Node.js e `db/.env`, prima del SAL.
4. **Spam:** controllare Posta in arrivo e Spam alla prima allerta. Il mittente vero dei messaggi (P6) resta aperto.
5. **Dopo il SAL, in M9 - T5:** P3, P5, P8 e il messaggio dell'allerta.
