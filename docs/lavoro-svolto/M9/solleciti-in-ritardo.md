# M9 - T9 · Il secondo messaggio dei solleciti arriva in ritardo

Analisi: Babacar Sy (BAD), 6/12/2026 · Messa in ordine e revisione: 7/12/2026

Questo è il problema **P7** di `docs/lavoro-svolto/M8/prova-prima.md`: in due esecuzioni su tre di «Scadenze e solleciti» il secondo messaggio è arrivato circa quindici minuti dopo il primo, anche se il flusso finiva in pochi secondi.

## Cosa è stato fatto

Sono state lette le tre esecuzioni della prova «prima» del 30/11/2026: il flusso «Scadenze e solleciti» con `inProva` acceso, due contratti dimostrativi (`C2026-9004` e `C2026-9005`), messaggi «[PROVA]» solo alla casella del team. Per ogni messaggio si sono guardati, nel messaggio ricevuto («Mostra originale» in Gmail), l'ora di creazione su Exchange (intestazione `Date`), l'ora di arrivo (`Received` di Google) e l'esito di SPF e DMARC. Dalla cronologia del flusso si è letta la durata dell'esecuzione.

Il flusso non è stato rilanciato il 6/12: le misure sono quelle del 30/11. La colonna «Ora di invio» è l'ora di creazione del messaggio su Exchange, non quella della cronologia del flusso, che non è stata rilevata.

## Le misure

| Esecuzione | Ora di invio | Ora di arrivo | Ritardo |
|---|---|---|---|
| Prova 1 (promemoria), `C2026-9005` | 21:46:55 | 21:46:59 | 4 s |
| Prova 1 (promemoria), `C2026-9004` | 21:46:51 | 22:01:50 | **899 s (circa 15 min)** |
| Prova 2 (sollecito), `C2026-9005` | 22:09:51 | 22:09:55 | 4 s |
| Prova 2 (sollecito), `C2026-9004` | 22:09:51 | 22:25:22 | **931 s (circa 15 min 31 s)** |
| Prova 3 (passaggio all'amministrazione), `C2026-9004` | 22:29:11 | 22:29:14 | 3 s |
| Prova 3 (passaggio all'amministrazione), `C2026-9005` | 22:29:10 | 22:29:14 | 4 s |

Tutti e sei i messaggi risultano con SPF «softfail» e DMARC «fail». Le esecuzioni nella cronologia durano da 1 a 4 secondi e finiscono «Riuscito».

## Cosa dicono le misure

1. **Il ritardo non è nel flusso.** Il flusso finisce in pochi secondi e i due messaggi di ogni prova sono presi in carico da Exchange nello stesso secondo o a quattro secondi di distanza. Il ritardo si forma dopo l'invio.
2. **«Il secondo messaggio» è il secondo ad arrivare, non il secondo spedito.** Nella prova 1 il messaggio in ritardo è stato creato per primo, quattro secondi prima dell'altro. Nelle prove 1 e 2 il messaggio in ritardo è lo stesso contratto, `C2026-9004`. Nella prova 3, mandata venti minuti dopo, nessuno dei due ha ritardo.
3. **Tutti i messaggi partono da un account personale non autenticato** per il dominio del mittente (P6): è il motivo di SPF e DMARC non superati.

## Causa

**Non è stata trovata.** L'ipotesi più probabile è un rinvio temporaneo, da parte del server che riceve, di un messaggio di un mittente non autenticato: un ritardo di circa quindici minuti è compatibile con un nuovo tentativo di consegna. **Non è provata**, e ci sono due fatti che non tornano con la spiegazione «due messaggi nello stesso secondo, il secondo viene fermato»: è sempre lo stesso contratto a ritardare, e nella prova 1 è quello creato per primo. Mancano le intestazioni `Received` intermedie, che direbbero dove il messaggio si è fermato, e una prova con un mittente autenticato.

## Cosa dire al cliente

Finché i messaggi dei flussi partono da un account personale, possono finire in Spam o arrivare con un ritardo fino a circa quindici minuti. La correzione è un account di servizio con SPF, DKIM e DMARC allineati: la scelta e la gestione sono di Factory Studios, e sono la stessa cosa di P6. È un **limite noto**.

## Stato del flusso dopo la verifica

Il flusso «Scadenze e solleciti» è spento e `giornoDiProva` è senza valore. Il 7/12 lo si è controllato anche nell'esportazione della soluzione del 6/12: il flusso è in bozza, `giornoDiProva` non ha valore e `inProva` è acceso. Il flusso non è stato cambiato, quindi non serve avvisare chi fa l'esportazione.

## Cosa resta aperto

- Le intestazioni `Received` intermedie dei due messaggi in ritardo: chi ha la casella del team le può raccogliere se serve capire dove si sono fermati.
- Una prova con un account di servizio, quando Factory Studios ne avrà uno: dirà se il ritardo sparisce.
- Il limite noto resta dichiarato in «Cosa resta aperto» di `docs/lavoro-svolto/M8/prova-prima.md` (P6 e P7).

## Come è stato rimesso in ordine il 7/12

L'analisi del 6/12 era stata scritta sopra il file della task (`docs/task/M9/`) e aveva aggiunto un paragrafo a `docs/task/M8/M8-T6-prova-prima.md`. Il 7/12 la descrizione della task e il file di M8 sono stati rimessi come prima; l'analisi è qui; gli indirizzi email sono tolti; la causa, scritta come certa, è ora un'ipotesi con ciò che la contraddice; P7 è aggiornato in `prova-prima.md`.
