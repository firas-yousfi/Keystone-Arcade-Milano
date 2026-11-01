# Correzioni dopo il controllo delle task

Deciso il 1/11/2026 da Firas Yousfi, dopo un controllo automatico delle 94 task (date, dipendenze, file usati, numeri). Completa `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md` e `docs/decisioni/2026-11-01-correzione-data-limite-saldi-e-approvazione.md`, che non si riscrivono: dove i testi dicono cose diverse vale questo.

Stato: `[DECISO]` le correzioni dei punti 1, 2 e 3. `[APERTO]` i revisori e il numero delle operazioni (punto 4).

## 1. M9-T1: la scadenza torna al 13/11

Il 31/10 M9-T1 era stata spostata dal 13/11 al 20/11 «per alleggerire Comin». Ma il testo della task (6 punti) chiede la scelta **prima del 15/11**, quando finisce la possibilità di creare ambienti Developer nuovi. Il 15/11 è una domenica: l'ultimo giorno utile è venerdì 13/11.

- Scadenza: 13/11 (era 20/11). Cambia anche la riga «fatto il …» della Consegna e la riga in README-STATO.
- Carico: Comin passa da −4 a −6 nella settimana del 9/11 (+2 ore). Dalla settimana del 16/11 il margine non cambia. Resta il piano B della decisione del 31/10 per la catena del SAL 2.
- M9-T1 dipende ora anche da M3-T1: la scelta dell'hosting è un suo ingresso.

## 2. M5-T4: la prova non aspetta il simulatore

M5-T4 (27/11) provava l'allerta con il simulatore di M7-T5, che il 31/10 era stato spostato dal 20/11 al 30/11. Il simulatore arrivava dopo la scadenza di M5-T4 e dopo il congelamento delle funzioni (27/11).

- Ora M5-T4 prova su giorni già caricati: `GET /api/presenze?giorno=2025-12-20` (M7-T4, già una sua dipendenza, 23/11) legge le letture del 2025 che sono nel database da M2-T7. Con una soglia bassa l'avviso arriva e, se il flusso gira più volte di seguito, non si ripete; su un giorno sotto soglia si riarma.
- Limite dichiarato: così non si prova l'arrivo delle letture durante la giornata. Quella prova è la «durante» con il simulatore (M8-T7, 2/12).

## 3. Correzioni senza scelta

- **Nove raccolte** (M1-T11, M2-T17, M3-T12, M4-T8, M5-T5, M6-T6, M7-T14, M8-T12, M9-T4): il passo 1 diceva «Crea il ramo `m1-raccolta`», ma il campo Ramo e le regole di `AGENTS.md` dicono `m1-t11-raccolta-m1`. Ora il passo 1 usa il nome del campo Ramo. M0-T5 è già fatta e non si tocca.
- **README-STATO:** la descrizione di M6-T5 era solo «Facoltativo.» (ora la frase intera); la data di aggiornamento era ferma al 31 ottobre; la scadenza di M9-T1 (punto 1).
- **12 dipendenze che mancavano** (la task usa un file prodotto da un'altra, ma non la elencava; ora la elenca, e la task che produce il file la elenca in «Sblocca»):

| Task | Dipende anche da | File che usa |
|---|---|---|
| M3-T1 | M1-T5 | `docs/lavoro-svolto/M1/operazioni-api.md` |
| M3-T2 | M1-T5 | `docs/lavoro-svolto/M1/operazioni-api.md` |
| M3-T4 | M2-T1 | `docs/lavoro-svolto/M2/dizionario-dati.md` |
| M4-T1 | M3-T4 | `api/specifica/arcade-openapi-2.0.json` |
| M8-T1, M8-T2 | M1-T10 | `docs/decisioni/*esito-sal1.md` |
| M8-T9, M8-T10 | M8-T3 | `docs/decisioni/*congelamento-delle-funzioni.md` |
| M9-T1 | M3-T1 | `docs/decisioni/*hosting-dell-api-e-del-database.md` |
| M9-T2 | M2-T3, M3-T9 | `db/LEGGIMI.md`, `api/arcade/LEGGIMI.md` |
| M9-T3 | M8-T6 | `docs/lavoro-svolto/M8/prova-prima.md` |

## 4. Ancora aperto

- **Revisori.** Il piano del 29/10 assegna a 38 task un revisore dell'altra squadra («Rev.»), dove si toccano schema, contratto API, KPI o qualità dei dati. Nelle task e in README-STATO non c'è: solo M3-T5 dice di far rivedere a Comin. Da decidere se e dove scriverli (per esempio una riga «Revisore» nella tabella di ogni task). Alcuni revisori del piano oggi coincidono con l'autore (per esempio M1-T6, passata a Firas) e vanno cambiati.
- **Il numero «9 operazioni».** È scritto nei titoli, nei nomi dei rami e nei titoli delle pull request di M3-T4 e M3-T7. M1-T5 (4/11) prevede già che le operazioni possano essere più di nove, perché M4-T4, M4-T5, M5-T1, M5-T2 e M5-T3 leggono dati che le nove non coprono. Se dopo M1-T5 il numero cambia, vanno rinominate le task che lo riportano, le loro issue su GitHub e la specifica, prima che Comin cominci M3-T4.
- **Carico.** Margini negativi che restano: Comin −6 (settimana del 9/11), Albert −2 (23/11), Alessio −1 (9/11 e 16/11), Firas −1 (9/11 e 23/11). Babacar è a 0 nelle settimane del 23/11 e del 30/11.

## Task e documenti toccati

M1-T5, M1-T10, M2-T1, M2-T3, M3-T1, M3-T2, M3-T4, M3-T9, M4-T1, M5-T4, M8-T1, M8-T2, M8-T3, M8-T6, M8-T9, M8-T10, M9-T1, M9-T2, M9-T3, le nove raccolte e `docs/task/README-STATO.md`.
