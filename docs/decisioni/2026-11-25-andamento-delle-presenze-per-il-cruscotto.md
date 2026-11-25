# La curva della giornata per il cruscotto (M7 - T6)

Preparata il 25/11/2026 per Firas Yousfi, costruendo M7 - T6. Stato: `[DECISO]` il 25/11/2026: Firas ha chiesto di scegliere quello che conviene al progetto ed è la **A**.

## La domanda

M7 - T6 chiede, in «Fatto quando», che sul 20/12/2025 si veda la curva delle presenze che sale. `GET /api/presenze` restituisce un solo istante (per un giorno passato, il picco): non c'è una serie da disegnare. Il servizio le stime di tutta la giornata le calcola già, e ne restituisce una.

## Le opzioni

| Opzione | Cosa comporta |
|---|---|
| **A · Un'operazione solo web**, `GET /api/presenze/andamento` | La specifica congelata e il connector non cambiano |
| B · Un campo in più in `GET /api/presenze` | È una delle dodici operazioni del connector: versione nuova della specifica (regola del 6/11, §5), connector da ricontrollare, a due giorni dalla ripubblicazione |
| C · Nessuna curva | Nessun lavoro sull'API, e «Fatto quando» resta a metà |

## La scelta

**A**, perché a quattro giorni dalla demo e a due dal congelamento non tocca il lavoro di nessun altro: né il connector, né i flussi, né l'app. È la stessa strada delle visite (`POST /api/visite`, `GET /api/espositori/me/visite`), che non sono nella specifica.

- Stessi parametri, errori e ruoli di `GET /api/presenze`; la regola di accesso ora copre `/api/presenze/**`. Senza questa riga il percorso nuovo sarebbe stato aperto a ogni utente entrato, espositori compresi: c'è una prova che lo controlla.
- La risposta porta anche quello che al cruscotto serve e `GET /api/presenze` non ha: i nomi dei padiglioni, l'istante dei dati e l'ora di chiusura, tutti dal database.
- Il contratto è scritto sotto la scheda 12 di `docs/lavoro-svolto/M1/operazioni-api.md`.

Se un giorno la curva servisse al connector, si aggiunge alla specifica con la sua versione.
