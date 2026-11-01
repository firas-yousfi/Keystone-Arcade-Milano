# Correzione: data limite delle vendite, 8 saldi senza data e attesa dell'approvazione

Deciso il 1/11/2026 da Firas Yousfi, dopo la lettura di M1 - T1 (Andrea Asselle, pull request 104). Corregge e completa `docs/decisioni/2026-10-31-correzioni-al-piano-e-passaporto.md`, che non si riscrive: dove i due testi dicono cose diverse vale questo.

Stato: `[DECISO]` le tre correzioni. `[DA CONFERMARE]` con il cliente, al SAL 1 del 6/11, C8 (data limite, pagamenti dopo il saldo, 8 saldi senza data). C7 non cambia.

## 1. Data limite delle vendite: la formula al posto del 5/11

Il §3 della decisione del 31/10 e la task M1 - T1 dicevano «proposta 5/11, come nel 2025». Non torna:

- Con apertura il 18/12 (C3, da confermare) il saldo scade il 18/11, 30 giorni prima.
- Chi firma il 5/11 ha l'acconto (firma + 15 giorni) il 20/11, due giorni dopo il saldo. Dal 20/11 all'apertura passano 28 giorni, non 30.
- Il 5/11 era copiato dal 2025: l'ultima firma fu il 6/11, 13 giorni prima del saldo. Ma 13 giorni sono meno dei 15 che servono all'acconto: è il caso di `C2025-0120`.

**Decisione.** La data limite è un parametro dell'edizione (`data_limite_vendite`) e si scrive come formula: **scadenza del saldo − 15 giorni**. Per il 2026 dà il **3/11**, come esempio e non come data decisa: IN ATTESA (C8). Applicata ai dati dà il 5/11/2024 e il 4/11/2025; secondo il calcolo di M1 - T1, 197 contratti su 198 sono firmati in tempo e l'unico fuori è `C2025-0120`.

- Nel 2026 il parametro resta **vuoto** finché il cliente non risponde a C8. Se fosse impostato, il contratto del SAL 2 (13/11) e le prove di dicembre (M8 - T6) prenderebbero l'errore 409 «vendite chiuse».
- Resta la regola di sicurezza della decisione del 31/10: la scadenza dell'acconto è firma + 15 giorni ma mai dopo quella del saldo. Se la supera, si taglia al giorno del saldo e le due scadenze possono coincidere (M4 - T4 e M5 - T2 lo gestiscono già).
- Il resto del §3 non cambia: le due frasi aggiunte a C8, l'errore 409 e `data_limite_vendite` nell'edizione.

## 2. Gli 8 saldi senza data

L'analisi (§8.2) li chiama «veri importi aperti»; M1 - T1 li tratta come date mancanti (ASSUNZIONE dichiarata). I dati non permettono di scegliere: con l'acconto pagato e il saldo senza data, il saldo potrebbe non essere stato pagato.

**Decisione.** Finché C8 non risponde non si sceglie, e il trattamento è lo stesso in tutte le task: i pagamenti senza data vanno in quarantena con il motivo (M2 - T9), non si registrano dall'app (M4 - T4) e non generano solleciti (M5 - T2). Le task dicono «forse crediti aperti, lo dice C8», non «veri importi aperti». L'analisi non si riscrive: su questo punto vale questa nota.

## 3. Attesa dell'approvazione degli sconti

Nessun documento definisce tempi di risposta, promemoria o sostituto dell'approvatore. C7 non li chiede (chiede chi approva, se lo sconto vale su extra e sponsorizzazioni, se la griglia va bene): non sono «IN ATTESA (C7)», perché il cliente non risponderebbe.

**Decisione.** Nessuna frase in più a C7: il suo testo è copiato com'è in nove file e il SAL 1 è il 6/11; le richieste sono circa 23 all'anno; il docente dice che l'approvazione non è il cuore della richiesta. Nella prima versione non ci sono tempi di risposta, promemoria né sostituto: se l'approvatore non risponde, il preventivo resta «in approvazione» e lo stand «in preventivo», e il commerciale può ripiegare su uno sconto fino al 5%, che non richiede approvazione. È un limite noto, scritto in M5 - T1.

## Task e documenti toccati

M1 - T1 (la task e `docs/lavoro-svolto/M1/processo-di-vendita.md`), M4 - T4, M5 - T1, M5 - T2.
