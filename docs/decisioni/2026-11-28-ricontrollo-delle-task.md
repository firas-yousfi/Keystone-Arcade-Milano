# Ricontrollo delle task aperte del 28/11/2026, prima di mandare l'ordine al team

Preparato il 28/11/2026 notte da Firas Yousfi con l'assistente AI. Stato: `[DECISO]` il 28/11/2026 da Firas Yousfi con
l'unione di questa modifica. Persone, ore e scadenze di `README-STATO.md` non cambiano.

Le 13 task aperte sono state rilette per intero contro il codice, la specifica e i documenti, dopo il ricontrollo di
`2026-11-28-raccolta-m4.md`.

## 1. Cosa non tornava

| Task | Cosa non tornava | Correzione |
|---|---|---|
| M8 - T6, T7, T8 e `dati-di-prova.md` | `npm run demo -- --togli`, consigliato per pulire, toglie **tutti** gli utenti e gli espositori di prova, i loro stand, i contratti firmati da loro e `C2026-9001` e `-9002`: fermerebbe le prove degli altri e le chiamate di app e flussi | Vietato su Azure fino alla demo; si toglie contratto per contratto |
| M8 - T6 | Disdetta, `422` e `409` non si provano come scritto: l'app non li lascia fare, e una disdetta sul contratto sbagliato toglie il portale alle altre prove | Contratto nuovo per la disdetta; errori dal Test del connector |
| M7 - T5 | Il comando di prova non diceva `origine=simulatore`: dava il picco vero anche con il simulatore fermo | Corretto il comando |
| M8 - T4 | Il controllo «destinatari = 0» è superato | Nota |
| M8 - T5 | Dava due utenti senza password; 5 password sbagliate bloccano l'email per 15 minuti | Solo fatti nuovi, nessun lavoro in più |
| M8 - T7 | Il flusso dell'allerta non è di chi prova | Nota |
| M8 - T8 | L'anteprima dell'app usa i prezzi 2026 anche per il 2027: il prezzo cambiato sembrava non valere | Si guarda il valore dell'API |
| M9 - T2 | Niente diceva di lasciare spenti i flussi, né dell'interruttore `inProva` e degli utenti di prova scritti nei flussi | Va nelle istruzioni |
| M9 - T3 | Nell'ambiente nuovo mancano utenti, indirizzi, utente del portale di `P1-A12` e passaggio di oggi | Nota |

Per il codice: `caricamento/demo/demo.mjs`, funzione `togli`; `ServizioPresenze` (senza `origine` vale `reale`);
`TentativiDiAccesso`.

M7 - T14, M8 - T9, M8 - T12 e M9 - T4 restano come sono.

## 2. Cosa ha deciso Firas

**La pulizia dopo le due prove della demo (M8 - T10) la fa Andrea Asselle.** Le prove creano contratti e preventivi:
se restassero, il 4/12 `P1-A07` risulterebbe venduto e «Rinnova» sparirebbe. L'elenco di cosa togliere e rimettere è in
M8 - T6; M8 - T10 lo dice a chi fa le prove, senza lavoro in più.

## 3. Aperto

- Password dei due ruoli del database da cambiare dal 18/11 e script dei dati demo che non aggiorna le password:
  nessuna task.

## 4. Non verificato

Il database di Azure, l'app e i flussi non sono stati aperti: lo stato dei dati viene dai documenti. Che
`npm run demo -- --togli` toglie quelle righe è letto nel codice, non provato.
